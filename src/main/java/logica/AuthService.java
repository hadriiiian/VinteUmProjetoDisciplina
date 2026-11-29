package logica;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import dados.Persistencia;
import modelo.Central;
import modelo.Usuario;

public class AuthService {
	
	private static final int VALIDADE_MINUTOS = 10;
	private static final int MAX_TENTATIVAS = 5;
	private static final int SENHA_MIN = 6;
	private static final int FICHAS_INICIAIS = 1000;
	
	// Guarda os dados de quem está esperando confirmar o e-mail
	private static class Pendente {
		String codigo;
		long expira; // tempo limite em milissegundos
		int tentativas = 0;
		String nome;
		String senhaHash;
		Pendente(String codigo) {
			this.codigo = codigo;
			this.expira = System.currentTimeMillis() + (VALIDADE_MINUTOS * 60 * 1000);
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
	private final Random random = new Random();
	private final Map<String, Pendente> cadastrosPendentes = new HashMap<>();
	private final Map<String, Pendente> recuperacoesPendentes = new HashMap<>();
	public AuthService(Persistencia persistencia, EmailService email) {
		this.persistencia = persistencia;
		this.email = email;
	}
	
	public synchronized boolean isPrimeiroAcesso() {
		return persistencia.carregarCentral().getUsuarios().isEmpty();
	}
	
	// ---- cadastro ----
	public synchronized void iniciarCadastro(String nome, String emailUsuario, String senha) throws AuthException {
		nome = nome == null ? "" : nome.trim();
		String mail = normalizarEmail(emailUsuario);
		Central central = persistencia.carregarCentral();
		
		if (nome.length() < 3) {
			throw new AuthException("O nome deve ter pelo menos 3 caracteres.");
		}
		if (!mail.contains("@") || !mail.contains(".")) {
			throw new AuthException("E-mail inválido.");
		}
		validarSenha(senha);
		if (central.buscarPorNome(nome) != null) {
			throw new AuthException("Esse nome de usuário já está em uso.");
		}
		if (central.buscarPorEmail(mail) != null) {
			throw new AuthException("Esse e-mail já está cadastrado.");
		}
		
		Pendente p = new Pendente(gerarCodigo());
		p.nome = nome;
		p.senhaHash = gerarHash(senha);
		email.enviar(mail, "Black Jack - Confirme seu cadastro",
				"Olá, " + nome + "!\n\nSeu código de verificação é: " + p.codigo
				+ "\nEle vale por " + VALIDADE_MINUTOS + " minutos.\n\n"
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
	
	// login:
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
		if (u == null || !gerarHash(senha).equals(u.getSenhaHash())) {
			throw new AuthException("Usuário ou senha incorretos.");
		}
		if (!u.isAtivo()) {
			throw new AuthException("Esta conta foi desativada pelo administrador.");
		}
		return u;
	}
	//RECUPERAÇÃODESENHA:  
	public synchronized void solicitarRecuperacao(String emailUsuario) throws AuthException {
		String mail = normalizarEmail(emailUsuario);
		Usuario u = persistencia.carregarCentral().buscarPorEmail(mail);
		if (u == null) return; // não revela se o e-mail existe
		Pendente p = new Pendente(gerarCodigo());
		email.enviar(mail, "Black Jack - Recuperação de senha",
				"Olá, " + u.getNome() + "!\n\nSeu código para redefinir a senha é: " + p.codigo
				+ "\nEle vale por " + VALIDADE_MINUTOS + " minutos.\n\n"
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
	// PERFIL:
	public synchronized void alterarNome(Usuario usuario, String novoNome) throws AuthException {
		String nome = novoNome == null ? "" : novoNome.trim();
		if (nome.length() < 3) {
			throw new AuthException("O nome deve ter pelo menos 3 caracteres.");
		}
		Central central = persistencia.carregarCentral();
		Usuario existente = central.buscarPorNome(nome);
		if (existente != null && existente.getId() != usuario.getId()) {
			throw new AuthException("Esse nome de usuário já está em uso.");
		}
		Usuario noBanco = central.buscarPorEmail(normalizarEmail(usuario.getEmail()));
		if (noBanco == null) {
			noBanco = central.buscarPorNome(usuario.getNome());
		}
		if (noBanco != null) {
			noBanco.setNome(nome);
			salvar(central);
		}
		usuario.setNome(nome);
	}
	public synchronized void alterarSenha(Usuario usuario, String senhaAtual, String novaSenha) throws AuthException {
		if (senhaAtual == null || senhaAtual.isEmpty()) {
			throw new AuthException("Digite sua senha atual.");
		}
		validarSenha(novaSenha);
		Central central = persistencia.carregarCentral();
		Usuario noBanco = central.buscarPorEmail(normalizarEmail(usuario.getEmail()));
		if (noBanco == null) {
			noBanco = central.buscarPorNome(usuario.getNome());
		}
		if (noBanco == null || !gerarHash(senhaAtual).equals(noBanco.getSenhaHash())) {
			throw new AuthException("Senha atual incorreta.");
		}
		String novoHash = gerarHash(novaSenha);
		noBanco.setSenhaHash(novoHash);
		salvar(central);
		usuario.setSenhaHash(novoHash);
	}
	
	// MÉTODOS AUXIALIARES
	private Pendente validarCodigo(Map<String, Pendente> mapa, String mail, String codigo) throws AuthException {
		Pendente p = mapa.get(mail);
		if (p == null) {
			throw new AuthException("Nenhum código pendente para este e-mail. Solicite um novo.");
		}
		if (System.currentTimeMillis() > p.expira) {
			mapa.remove(mail);
			throw new AuthException("Código expirado. Solicite um novo.");
		}
		if (p.tentativas >= MAX_TENTATIVAS) {
			mapa.remove(mail);
			throw new AuthException("Muitas tentativas erradas. Solicite um novo código.");
		}
		String informado = codigo == null ? "" : codigo.trim();
		if (!informado.equals(p.codigo)) {
			p.tentativas++;
			throw new AuthException("Código incorreto. Tentativas restantes: " + (MAX_TENTATIVAS - p.tentativas));
		}
		return p;
	}
	
	
	private String gerarCodigo() {
		return String.format("%06d", random.nextInt(1000000));
	}
	
	private void salvar(Central central) throws AuthException {
		if (!persistencia.salvarCentral(central)) {
			throw new AuthException("Não foi possível salvar os dados. Tente novamente.");
		}
	}
	
	private void validarSenha(String senha) throws AuthException {
		if (senha == null || senha.length() < SENHA_MIN) {
			throw new AuthException("A senha deve ter pelo menos " + SENHA_MIN + " caracteres.");
		}
	}
	
	private String gerarHash(String senha) throws AuthException {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] bytes = md.digest(senha.getBytes());
			StringBuilder resultado = new StringBuilder();
			for (byte b : bytes) {
				resultado.append(String.format("%02x", b));
			}
			return resultado.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new AuthException("Erro interno ao processar a senha.");
		}
	}
	
	private static String normalizarEmail(String e) {
		return e == null ? "" : e.trim().toLowerCase();
	}
	
	
	// SALDO E FICHA AQUI:
	public synchronized void depositar(Usuario usuario, int valor) throws AuthException {
		
		if (valor <= 0) {
			throw new AuthException("O valor deve ser maior que zero.");
		}
		
		Central central = persistencia.carregarCentral();
		Usuario noBanco = central.buscarPorEmail(normalizarEmail(usuario.getEmail()));
		
		if (noBanco == null) {
			throw new AuthException("Usuário não encontrado.");
		}
		
		noBanco.adicionarFichas(valor);
		usuario.adicionarFichas(valor);
		salvar(central);
		
	}

	public synchronized void sacar(Usuario usuario, int valor) throws AuthException {
		
		if (valor <= 0) {
			throw new AuthException("O valor deve ser maior que zero");
		}
		
		if (!usuario.temFichas(valor)) {
			throw new AuthException("Saldo insuficiente");
		}
		
		Central central = persistencia.carregarCentral();
		Usuario noBanco = central.buscarPorEmail(normalizarEmail(usuario.getEmail()));
		
		if (noBanco == null) {
			throw new AuthException("Usuário não encontrado");
		}
		
		noBanco.removerFichas(valor);
		usuario.removerFichas(valor);
		salvar(central);
		
	}
}