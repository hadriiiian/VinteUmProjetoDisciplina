package gui;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import logica.AuthException;
import logica.AuthService;
import modelo.Usuario;

public class TelaSaldo extends TelaBase {
	private static final long serialVersionUID = 1L;

	private final Usuario usuario;
	private final JButton botaoSaldoOrigem;

	private JPanel painelMesaFundo;
	private JLabel lblSaldo;
	private JTextField tfDeposito;
	private JTextField tfSaque;

	public TelaSaldo(Usuario usuario) {
		this(AuthService.padrao(), usuario, null);
	}

	public TelaSaldo(Usuario usuario, JButton botaoSaldoOrigem) {
		this(AuthService.padrao(), usuario, botaoSaldoOrigem);
	}

	public TelaSaldo(AuthService auth, Usuario usuario, JButton botaoSaldoOrigem) {
		super(auth, null, "", 560, 520, false, false, new BorderLayout());
		this.usuario = usuario;
		this.botaoSaldoOrigem = botaoSaldoOrigem;
		setTitle("Saldo");

		painelMesaFundo = criarPainelMesa(20);
		botaoVoltar();
		painelSaldoAtual();
		tfDeposito = criarColunaOperacao("Depositar", 30, true);
		tfSaque = criarColunaOperacao("Sacar", 260, false);
		atualizarSaldo();
	}

	private void botaoVoltar() {
		JButton botaoVoltar = new JButton("Voltar");
		botaoVoltar.setFont(new Font(FONTE, Font.PLAIN, 16));
		botaoVoltar.setBounds(16, 16, 96, 36);
		botaoVoltar.setBackground(Cores.DOURADO);
		botaoVoltar.setForeground(Cores.MARROM_ESCURO);
		botaoVoltar.setFocusPainted(false);
		botaoVoltar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		botaoVoltar.addActionListener(e -> dispose());
		painelMesaFundo.add(botaoVoltar);
	}

	private void painelSaldoAtual() {
		criarRotuloMesa(painelMesaFundo, "Saldo atual", 120, 48, 260, 34, 24, Font.BOLD, SwingConstants.CENTER);

		JPanel painelSaldo = new JPanel(new BorderLayout());
		painelSaldo.setBounds(120, 88, 260, 62);
		painelSaldo.setBackground(Cores.DOURADO);
		painelMesaFundo.add(painelSaldo);

		lblSaldo = new JLabel("", SwingConstants.CENTER);
		lblSaldo.setFont(new Font(FONTE, Font.BOLD, 32));
		lblSaldo.setForeground(Cores.MARROM_ESCURO);
		painelSaldo.add(lblSaldo, BorderLayout.CENTER);
	}

	private JTextField criarColunaOperacao(String titulo, int xColuna, boolean deposito) {
		JButton botaoAcao = new JButton(titulo);
		botaoAcao.setFont(new Font(FONTE, Font.BOLD, 24));
		botaoAcao.setBounds(xColuna, 196, 210, 48);
		botaoAcao.setBackground(Cores.DOURADO);
		botaoAcao.setForeground(Cores.MARROM_ESCURO);
		botaoAcao.setFocusPainted(false);
		botaoAcao.setCursor(new Cursor(Cursor.HAND_CURSOR));
		painelMesaFundo.add(botaoAcao);

		JLabel lblPrefixo = new JLabel("R$");
		lblPrefixo.setFont(new Font(FONTE, Font.BOLD, 18));
		lblPrefixo.setForeground(Cores.DOURADO);
		lblPrefixo.setBounds(xColuna - 7, 256, 32, 36);
		painelMesaFundo.add(lblPrefixo);

		JTextField tf = new JTextField();
		tf.setFont(new Font(FONTE, Font.PLAIN, 16));
		tf.setBounds(xColuna + 27, 256, 156, 36);
		painelMesaFundo.add(tf);

		botaoAcao.addActionListener(e -> executarTf(tf, deposito));
		tf.addActionListener(e -> executarTf(tf, deposito));

		int[] atalhos = { 5, 10, 20 };
		for (int i = 0; i < atalhos.length; i++) {
			int valor = atalhos[i];
			int y = 304 + (i * 40);

			JButton botaoAtalho = new JButton(String.format("R$ %d,00", valor));
			botaoAtalho.setFont(new Font(FONTE, Font.BOLD, 15));
			botaoAtalho.setBounds(xColuna + 40, y, 130, 32);
			botaoAtalho.setBackground(Cores.DOURADO);
			botaoAtalho.setForeground(Cores.MARROM_ESCURO);
			botaoAtalho.setFocusPainted(false);
			botaoAtalho.setCursor(new Cursor(Cursor.HAND_CURSOR));
			botaoAtalho.addActionListener(e -> executarDepositarOuSacar(valor, deposito));
			painelMesaFundo.add(botaoAtalho);
		}

		return tf;
	}

	private void executarTf(JTextField tf, boolean deposito) {
		String texto = tf.getText().trim().replace("R$", "").replace(",00", "").replace(".00", "").trim();
		int valor;
		try {
			valor = Integer.parseInt(texto);
		} catch (NumberFormatException e) {
			erro("Digite um valor inteiro válido.");
			return;
		}
		if (executarDepositarOuSacar(valor, deposito)) {
			tf.setText("");
		}
	}

	private boolean executarDepositarOuSacar(int valor, boolean deposito) {
		//augusto faz isso pelo amor de deus 😭
		return true;
	}

	private void atualizarSaldo() {
		int fichas = usuario != null ? usuario.getFichas() : 0;
		String textoSaldo = String.format("R$ %d,00", fichas);
		lblSaldo.setText(textoSaldo);
		if (botaoSaldoOrigem != null) {
			botaoSaldoOrigem.setText(textoSaldo);
		}
	}

	public static void main(String[] args) {
		Usuario u = new Usuario(1, "João Silva", "joao.silva@email.com", 12, 8, 5, 250, "15/03/2025", "hash_senha_teste");
		new TelaSaldo(u).setVisible(true);
	}
}
