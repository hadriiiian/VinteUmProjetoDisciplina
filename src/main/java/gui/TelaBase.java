package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.LayoutManager;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URL;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import logica.AuthService;

public abstract class TelaBase extends JFrame {

	private static final long serialVersionUID = 1L;

	protected static final String FONTE = "Henny Penny";

	protected final AuthService auth;
	protected final TelaLogin login; // null na própria TelaLogin
	protected final int largura;
	protected final int altura;
	private LayoutManager layout;

	protected JPanel painelTitulo;
	protected JPanel painelRodape;
	protected JButton botaoPrincipal; // desabilitado enquanto uma tarefa em segundo plano roda
	
	//construtor com possibilidade de existir um rodapé ou não, com possibilidade de existir um titulo ou nao e layout específico
	protected TelaBase(AuthService auth, TelaLogin login, String titulo, int largura, int altura, boolean rodapeExiste, boolean tituloExiste, LayoutManager layout) {
			this.auth = auth;
			this.login = login;
			this.largura = largura;
			this.altura = altura;
			this.layout = layout;

			desenhar();
			if (tituloExiste)
				titulo(titulo);
			if (rodapeExiste)
				rodape();
			fechamento();
	}

	//construtor com possibilidade de existir um rodapé ou não, com configuração da posição vertical do título, adicional da posição horizontal do título e layout específico
	protected TelaBase(AuthService auth, TelaLogin login, String titulo, int largura, int altura, boolean rodapeExiste, int xAdicionalTitulo, int yTitulo, LayoutManager layout) {
			this.auth = auth;
			this.login = login;
			this.largura = largura;
			this.altura = altura;
			this.layout = layout;

			desenhar();
			titulo(titulo, xAdicionalTitulo, yTitulo);
			if (rodapeExiste)
				rodape();
			fechamento();
		}
		
	//construtor com possibilidade de existir um rodapé ou não, com configuração da posição vertical do título e adicional da posição horizontal do título
	protected TelaBase(AuthService auth, TelaLogin login, String titulo, int largura, int altura, boolean rodapeExiste, int xAdicionalTitulo, int yTitulo) {
		this.auth = auth;
		this.login = login;
		this.largura = largura;
		this.altura = altura;

		desenhar();
		titulo(titulo, xAdicionalTitulo, yTitulo);
		if (rodapeExiste)
			rodape();
		fechamento();
	}
	
	//construtor com possibilidade de existir um rodapé ou não e com configuração da posição vertical do título
	protected TelaBase(AuthService auth, TelaLogin login, String titulo, int largura, int altura, boolean rodapeExiste, int yTitulo) {
		this.auth = auth;
		this.login = login;
		this.largura = largura;
		this.altura = altura;

		desenhar();
		titulo(titulo, yTitulo);
		if (rodapeExiste)
			rodape();
		fechamento();
	}
		
	//construtor com possibilidade de existir um rodapé ou não
	protected TelaBase(AuthService auth, TelaLogin login, String titulo, int largura, int altura, boolean rodapeExiste) {
		this.auth = auth;
		this.login = login;
		this.largura = largura;
		this.altura = altura;

		desenhar();
		titulo(titulo);
		if (rodapeExiste)
			rodape();
		fechamento();
	}
	
	//construtor convencional
	protected TelaBase(AuthService auth, TelaLogin login, String titulo, int largura, int altura) {
		this.auth = auth;
		this.login = login;
		this.largura = largura;
		this.altura = altura;

		desenhar();
		titulo(titulo);
		rodape();
		fechamento();
	}
	
	//desenhar() convencional
	protected void desenhar() {
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setResizable(false);
		getContentPane().setPreferredSize(new Dimension(largura, altura));
		getContentPane().setBackground(Cores.VERDE);
		setLayout(layout);
		URL url = getClass().getResource("/icone_vinteum_transparente.png");
		if (url != null) {
		    setIconImage(new ImageIcon(url).getImage());
		}
		pack();
		setLocationRelativeTo(null);
	}

	//titulo() convencional
	protected void titulo(String texto) {
		painelTitulo = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
		painelTitulo.setBounds((largura - 380) / 2, 20, 380, 60);
		painelTitulo.setBackground(Cores.DOURADO);
		painelTitulo.setOpaque(true);

		JLabel lblTitulo = new JLabel(texto);
		lblTitulo.setFont(new Font(FONTE, Font.BOLD, 34));
		lblTitulo.setForeground(Cores.MARROM_ESCURO);
		lblTitulo.setVerticalAlignment(JLabel.CENTER);
		painelTitulo.add(lblTitulo);
		add(painelTitulo);
	}
	
	//titulo() com configuração de posição vertical
	protected void titulo(String texto, int yTitulo) {
		painelTitulo = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
		painelTitulo.setBounds((largura - 380) / 2, yTitulo, 380, 60);
		painelTitulo.setBackground(Cores.DOURADO);
		painelTitulo.setOpaque(true);

		JLabel lblTitulo = new JLabel(texto);
		lblTitulo.setFont(new Font(FONTE, Font.BOLD, 34));
		lblTitulo.setForeground(Cores.MARROM_ESCURO);
		lblTitulo.setVerticalAlignment(JLabel.CENTER);
		painelTitulo.add(lblTitulo);
		add(painelTitulo);
	}
	
	//titulo() com configuração de posição vertical e adicional da posição horizontal
	protected void titulo(String texto, int xAdicionalTitulo, int yTitulo) {
		painelTitulo = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
		painelTitulo.setBounds(((largura - 380) / 2) + xAdicionalTitulo, yTitulo, 380, 60);
		painelTitulo.setBackground(Cores.DOURADO);
		painelTitulo.setOpaque(true);

		JLabel lblTitulo = new JLabel(texto);
		lblTitulo.setFont(new Font(FONTE, Font.BOLD, 34));
		lblTitulo.setForeground(Cores.MARROM_ESCURO);
		lblTitulo.setVerticalAlignment(JLabel.CENTER);
		painelTitulo.add(lblTitulo);
		add(painelTitulo);
	}

	//metodo pra enfeitar um painel com uma borda de mesa
	protected void bordaMesa(JPanel painelAlvo) {
		JPanel pBordaEscura = new JPanel(new BorderLayout());
		pBordaEscura.setBackground(Cores.MARROM_ESCURO);
		
		JPanel pBordaClara = new JPanel(new BorderLayout());
		pBordaClara.setBackground(Cores.MARROM_CLARO);
		pBordaEscura.add(pBordaClara, BorderLayout.CENTER);
		
		JLabel a = new JLabel("a");
		a.setBackground(Cores.MARROM_ESCURO);
		a.setPreferredSize(new Dimension(5, 5));
		a.setForeground(Cores.MARROM_ESCURO);
		pBordaEscura.add(a, BorderLayout.NORTH);
		
		JLabel b = new JLabel("b");
		b.setBackground(Cores.MARROM_ESCURO);
		b.setPreferredSize(new Dimension(5, 5));
		b.setForeground(Cores.MARROM_ESCURO);
		pBordaEscura.add(b, BorderLayout.SOUTH);
		
		JLabel c = new JLabel("c");
		c.setBackground(Cores.MARROM_ESCURO);
		c.setPreferredSize(new Dimension(5, 5));
		c.setForeground(Cores.MARROM_ESCURO);
		pBordaEscura.add(c, BorderLayout.EAST);
		
		JLabel d = new JLabel("d");
		d.setBackground(Cores.MARROM_ESCURO);
		d.setForeground(Cores.MARROM_ESCURO);
		d.setPreferredSize(new Dimension(5, 5));
		pBordaEscura.add(d, BorderLayout.WEST);

		pBordaClara.add(painelAlvo, BorderLayout.CENTER);
		
		JLabel aa = new JLabel("a");
		aa.setBackground(Cores.MARROM_CLARO);
		aa.setForeground(Cores.MARROM_CLARO);
		aa.setPreferredSize(new Dimension(5, 5));
		pBordaClara.add(aa, BorderLayout.NORTH);
		
		JLabel bb = new JLabel("b");
		bb.setBackground(Cores.MARROM_CLARO);
		bb.setForeground(Cores.MARROM_CLARO);
		bb.setPreferredSize(new Dimension(5, 5));
		pBordaClara.add(bb, BorderLayout.SOUTH);
		
		JLabel cc = new JLabel("c");
		cc.setBackground(Cores.MARROM_CLARO);
		cc.setForeground(Cores.MARROM_CLARO);
		cc.setPreferredSize(new Dimension(5, 5));
		pBordaClara.add(cc, BorderLayout.EAST);
		
		JLabel dd = new JLabel("d");
		dd.setBackground(Cores.MARROM_CLARO);
		dd.setForeground(Cores.MARROM_CLARO);
		dd.setPreferredSize(new Dimension(5, 5));
		pBordaClara.add(dd, BorderLayout.WEST);
		
		if (layout instanceof BorderLayout)
			add(pBordaEscura, BorderLayout.CENTER);
		else
			add(pBordaEscura);
	}

	// monta a borda verde externa + painel vermelho interno com bordaMesa (usado com BorderLayout no JFrame)
	protected JPanel criarPainelMesa(int espacoVerde) {
		String[] posicoes = { BorderLayout.NORTH, BorderLayout.SOUTH, BorderLayout.EAST, BorderLayout.WEST };
		String[] letras = { "a", "b", "c", "d" };
		for (int i = 0; i < posicoes.length; i++) {
			JLabel espacador = new JLabel(letras[i]);
			espacador.setBackground(Cores.VERDE);
			espacador.setForeground(Cores.VERDE);
			espacador.setPreferredSize(new Dimension(espacoVerde, espacoVerde));
			add(espacador, posicoes[i]);
		}

		JPanel painelMesa = new JPanel(null);
		painelMesa.setBackground(Cores.VERMELHO_CLARO);
		bordaMesa(painelMesa);
		return painelMesa;
	}

	protected JLabel criarRotuloMesa(JPanel painelMesa, String texto, int x, int y, int larguraRotulo, int alturaRotulo, int tamanhoFonte, int estilo, int alinhamento) {
		JLabel l = new JLabel(texto, alinhamento);
		l.setFont(new Font(FONTE, estilo, tamanhoFonte));
		l.setForeground(Cores.DOURADO);
		l.setBounds(x, y, larguraRotulo, alturaRotulo);
		painelMesa.add(l);
		return l;
	}

	protected JButton criarBotaoMesa(JPanel painelMesa, String texto, int x, int y, int larguraBotao) {
		JButton b = new JButton(texto);
		b.setFont(new Font(FONTE, Font.PLAIN, 18));
		b.setBounds(x, y, larguraBotao, 44);
		b.setBackground(Cores.DOURADO);
		b.setForeground(Cores.MARROM_ESCURO);
		b.setOpaque(true);
		painelMesa.add(b);
		return b;
	}

	protected void rodape() {
		painelRodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
		painelRodape.setOpaque(true);
		painelRodape.setBackground(Cores.MARROM_CLARO);
		painelRodape.setBounds(0, altura - 60, largura, 60);
		add(painelRodape);
	}

	// fechar pelo x de uma tela filha também devolve o usuário ao login.
	protected void fechamento() {
		addWindowListener(new WindowAdapter() {
			public void windowClosing(WindowEvent e) {
				aoFecharJanela();
			}
		});
	}

	protected void aoFecharJanela() {
		if (login != null) {
			login.reexibir(null);
		}
	}

	// texto de aviso centralizado em dourado
	protected JLabel aviso(String texto, int y) {
		JLabel l = new JLabel(texto, SwingConstants.CENTER);
		l.setFont(new Font(FONTE, Font.PLAIN, 14));
		l.setForeground(Cores.DOURADO);
		l.setBounds(20, y, largura - 40, 22);
		add(l);
		return l;
	}
	
	protected JLabel aviso(String texto, int x, int y) {
		JLabel l = new JLabel(texto, SwingConstants.CENTER);
		l.setFont(new Font(FONTE, Font.PLAIN, 14));
		l.setForeground(Cores.DOURADO);
		l.setBounds(x, y, largura - 40, 22);
		add(l);
		return l;
	}

	protected JLabel rotulo(String texto, int y) {
		JLabel l = new JLabel(texto);
		l.setFont(new Font(FONTE, Font.PLAIN, 18));
		l.setForeground(Cores.DOURADO);
		l.setBounds(60, y, largura - 120, 24);
		add(l);
		return l;
	}

	// campo de texto em y (a posição do campo nao a do rotulo
	protected JTextField campoTexto(int y) {
		JTextField c = new JTextField();
		c.setFont(new Font(FONTE, Font.PLAIN, 16));
		c.setBounds(60, y, largura - 120, 32);
		add(c);
		return c;
	}

	protected JPasswordField campoSenha(int y) {
		JPasswordField c = new JPasswordField();
		c.setFont(new Font(FONTE, Font.PLAIN, 16));
		c.setBounds(60, y, largura - 120, 32);
		add(c);
		return c;
	}

	// botao do rodape
	protected JButton botaoRodape(String texto, int larguraBotao, boolean principal) {
		JButton b = new JButton(texto);
		b.setFont(new Font(FONTE, Font.PLAIN, 18));
		b.setPreferredSize(new Dimension(larguraBotao, 50));
		b.setBackground(Cores.DOURADO);
		if (principal) {
			b.setForeground(Cores.VERMELHO_ESCURO);
		}
		b.setOpaque(true);
		painelRodape.add(b);
		return b;
	}

	//fecha essa tela e mostra o login (opcionalmente jas com o usuario preenchido)
	protected void voltarAoLogin(String usuarioParaPreencher) {
		dispose();
		login.reexibir(usuarioParaPreencher);
	}

	protected void erro(String msg) {
		JOptionPane.showMessageDialog(this, msg, "Atenção", JOptionPane.WARNING_MESSAGE); // centralizada em cima da janela atual.
	}

	protected void info(String msg) {
		JOptionPane.showMessageDialog(this, msg);
	}
}
