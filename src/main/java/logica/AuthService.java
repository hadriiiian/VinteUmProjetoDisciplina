package logica;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import dados.Persistencia;
import modelo.Central;
import modelo.Usuario;

public class AuthService {

	private static final Duration VALIDADE_CODIGO = Duration.ofMinutes(10);
	private static final int MAX_TENTATIVAS = 5;
	private static final int SENHA_MIN = 6;
	private static final int ITERACOES = 120_000;
	private static final int FICHAS_INICIAIS = 1000;
	private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

	private static class Pendente {
		final String codigo;
		final Instant expira;
		int tentativas = 0;
		String nome;
		String senhaHash;

		Pendente(String codigo) {
			this.codigo = codigo;
			this.expira = Instant.now().plus(VALIDADE_CODIGO);
		}
	}

	private static AuthService instancia;

	public static synchronized AuthService padrao() {
		if (instancia == null) {
			instancia = new AuthService(new Persistencia(), new EmailService());
		}
		return instancia;
	}

	private final Persistencia persistencia;
	private final EmailService email;
	private final SecureRandom random = new SecureRandom();
	private final Map<String, Pendente> cadastrosPendentes = new HashMap<>();
	private final Map<String, Pendente> recuperacoesPendentes = new HashMap<>();

	public AuthService(Persistencia persistencia, EmailService email) {
		this.persistencia = persistencia;
		this.email = email;
	}

	public synchronized boolean isPrimeiroAcesso() {
		return persistencia.carregarCentral().getUsuarios().isEmpty();
	}

	// -- cadastro

	public synchronized void iniciarCadastro(String nome, String emailUsuario, String senha) throws AuthException {
		nome = nome == null ? "" : nome.trim();
		String mail = normalizarEmail(emailUsuario);
		Central central = persistencia.carregarCentral();

		if (nome.length() < 3) throw new AuthException("O nome deve ter pelo menos 3 caracteres.");
		if (!EMAIL.matcher(mail).matches()) throw new AuthException("E-mail inválido.");
		validarSenha(senha);
		if (central.buscarPorNome(nome) != null) throw new AuthException("Esse nome de usuário já está em uso.");
		if (central.buscarPorEmail(mail) != null) throw new AuthException("Esse e-mail já está cadastrado.");

		Pendente p = new Pendente(gerarCodigo());
		p.nome = nome;
		p.senhaHash = gerarHash(senha);

		email.enviar(mail, "Black Jack - Confirme seu cadastro",
				"Olá, " + nome + "!\n\nSeu código de verificação é: " + p.codigo
				+ "\nEle vale por " + VALIDADE_CODIGO.toMinutes() + " minutos.\n\n"
				+ "Se você não solicitou este cadastro, ignore este e-mail.");
		cadastrosPendentes.put(mail, p);
	}

	public synchronized Usuario confirmarCadastro(String emailUsuario, String codigo) throws AuthException {
		String mail = normalizarEmail(emailUsuario);
		Pendente p = validarCodigo(cadastrosPendentes, mail, codigo);
		Central central = persistencia.carregarCentral();

		if (central.buscarPorNome(p.nome) != null) {
			cadastrosPendentes.remove(mail);
			throw new AuthException("Esse nome já foi cadastrado enquanto você confirmava o código.");
		}
		if (central.buscarPorEmail(mail) != null) {
			cadastrosPendentes.remove(mail);
			throw new AuthException("Esse e-mail já foi cadastrado.");
		}

		boolean primeiroUsuario = central.getUsuarios().isEmpty();
		int novoId = central.getProximoIdUsuario();

		Usuario novo = new Usuario(novoId, p.nome, mail, 0, 0, 0, FICHAS_INICIAIS,
				LocalDate.now().toString(), p.senhaHash);

		if (primeiroUsuario) {
			novo.setAdmin(true);
		}

		central.adicionarUsuario(novo);
		salvar(central);
		cadastrosPendentes.remove(mail);
		return novo;
	}

	//---- login

	public synchronized Usuario login(String usuarioOuEmail, String senha) throws AuthException {
		String termo = usuarioOuEmail == null ? "" : usuarioOuEmail.trim();
		if (termo.isEmpty() || senha == null || senha.isEmpty()) {
			throw new AuthException("Preencha usuário e senha.");
		}

		Central central = persistencia.carregarCentral();
		Usuario u = central.buscarPorNome(termo);
		if (u == null) {
			u = central.buscarPorEmail(normalizarEmail(termo));
		}
		if (u == null || !conferirSenha(senha, u.getSenhaHash())) {
			throw new AuthException("Usuário ou senha incorretos.");
		}
		if (!u.isAtivo()) {
			throw new AuthException("Esta conta foi desativada pelo administrador.");
		}
		return u;
	}

	// ----- recuperação

	public synchronized void solicitarRecuperacao(String emailUsuario) throws AuthException {
		String mail = normalizarEmail(emailUsuario);
		Usuario u = persistencia.carregarCentral().buscarPorEmail(mail);
		if (u == null) return;

		Pendente p = new Pendente(gerarCodigo());
		email.enviar(mail, "Black Jack - Recuperação de senha",
				"Olá, " + u.getNome() + "!\n\nSeu código para redefinir a senha é: " + p.codigo
				+ "\nEle vale por " + VALIDADE_CODIGO.toMinutes() + " minutos.\n\n"
				+ "Se você não pediu isso, ignore este e-mail: sua senha continua a mesma.");
		recuperacoesPendentes.put(mail, p);
	}

	public synchronized void verificarCodigoRecuperacao(String emailUsuario, String codigo) throws AuthException {
		validarCodigo(recuperacoesPendentes, normalizarEmail(emailUsuario), codigo);
	}

	public synchronized void redefinirSenha(String emailUsuario, String codigo, String novaSenha) throws AuthException {
		String mail = normalizarEmail(emailUsuario);
		validarSenha(novaSenha);
		validarCodigo(recuperacoesPendentes, mail, codigo);

		Central central = persistencia.carregarCentral();
		Usuario u = central.buscarPorEmail(mail);
		if (u == null) {
			recuperacoesPendentes.remove(mail);
			throw new AuthException("Conta não encontrada.");
		}
		u.setSenhaHash(gerarHash(novaSenha));
		salvar(central);
		recuperacoesPendentes.remove(mail);
	}

	// --- validação de código

	private Pendente validarCodigo(Map<String, Pendente> mapa, String mail, String codigo) throws AuthException {
		Pendente p = mapa.get(mail);
		if (p == null) throw new AuthException("Nenhum código pendente para este e-mail. Solicite um novo.");

		if (Instant.now().isAfter(p.expira)) {
			mapa.remove(mail);
			throw new AuthException("Código expirado. Solicite um novo.");
		}
		if (p.tentativas >= MAX_TENTATIVAS) {
			mapa.remove(mail);
			throw new AuthException("Muitas tentativas erradas. Solicite um novo código.");
		}
		String informado = codigo == null ? "" : codigo.trim();
		if (!MessageDigest.isEqual(informado.getBytes(), p.codigo.getBytes())) {
			p.tentativas++;
			throw new AuthException("Código incorreto. Tentativas restantes: " + (MAX_TENTATIVAS - p.tentativas));
		}
		return p;
	}

	private String gerarCodigo() {
		return String.format("%06d", random.nextInt(1_000_000));
	}

	private void salvar(Central central) throws AuthException {
		if (!persistencia.salvarCentral(central)) {
			throw new AuthException("Não foi possível salvar os dados. Tente novamente.");
		}
	}

	// ------- hash de senha

	private void validarSenha(String senha) throws AuthException {
		if (senha == null || senha.length() < SENHA_MIN) {
			throw new AuthException("A senha deve ter pelo menos " + SENHA_MIN + " caracteres.");
		}
	}

	private String gerarHash(String senha) throws AuthException {
		byte[] salt = new byte[16];
		random.nextBytes(salt);
		byte[] hash = pbkdf2(senha, salt, ITERACOES);
		Base64.Encoder b64 = Base64.getEncoder();
		return ITERACOES + ":" + b64.encodeToString(salt) + ":" + b64.encodeToString(hash);
	}

	private boolean conferirSenha(String senha, String guardado) throws AuthException {
		if (guardado == null) return false;
		String[] partes = guardado.split(":");
		if (partes.length != 3) return false;
		byte[] salt = Base64.getDecoder().decode(partes[1]);
		byte[] esperado = Base64.getDecoder().decode(partes[2]);
		byte[] calculado = pbkdf2(senha, salt, Integer.parseInt(partes[0]));
		return MessageDigest.isEqual(esperado, calculado);
	}

	private byte[] pbkdf2(String senha, byte[] salt, int iteracoes) throws AuthException {
		try {
			PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), salt, iteracoes, 256);
			return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
		} catch (GeneralSecurityException e) {
			throw new AuthException("Erro interno ao processar a senha.", e);
		}
	}

	private static String normalizarEmail(String e) {
		return e == null ? "" : e.trim().toLowerCase();
	}
}
