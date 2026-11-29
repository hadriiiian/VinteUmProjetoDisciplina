package gui;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.net.URL;

import javax.swing.*;

public abstract class TelaJogoGrande extends JFrame {

	private static final long serialVersionUID = 1L;

	protected JPanel fundo;
	protected JPanel painelBotoes;
	protected JButton botaoPuxar;
	protected JButton botaoFicar;
	protected JButton botaoRevanche;
	protected JPanel painelJogo;
	protected JLabel resultado;

	protected static final String VERSO = "/baralho_PT_110x154/Verso Vermelho.png";

	protected TelaJogoGrande(String titulo, int largura, int altura,
							 int painelW, int painelH, int painelX, int painelY,
							 int rodapeY, int rodapeH) {
		ToolTipManager.sharedInstance().setInitialDelay(200);
		desenhar(titulo, largura, altura);
		fundo();
		rodape(rodapeY, rodapeH, largura);
		painelJogo(painelW, painelH, painelX, painelY);
	}

	private void desenhar(String titulo, int largura, int altura) {
		setBackground(Cores.VERDE_BOTAO_DESABILITADO);
		setTitle(titulo);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(largura, altura);
		setLocationRelativeTo(null);
		setResizable(false);
		URL url = getClass().getResource("/icone_vinteum_transparente.png");
		if (url != null) {
			setIconImage(new ImageIcon(url).getImage());
		}
	}

	private void fundo() {
		fundo = new JPanel();
		fundo.setBackground(corFundo());
		setContentPane(fundo);
		fundo.setLayout(null);
	}

	private void rodape(int y, int h, int largura) {
		painelBotoes = new JPanel();
		painelBotoes.setBackground(Cores.MARROM_CLARO);
		painelBotoes.setBounds(0, y, largura, h);
		painelBotoes.setLayout(new FlowLayout(FlowLayout.CENTER, 50, 5));
		criarBotoes();
		fundo.add(painelBotoes);
	}

	private void painelJogo(int w, int h, int x, int y) {
		painelJogo = new JPanel();
		painelJogo.setOpaque(false);
		painelJogo.setBounds(x, y, w, h);
		painelJogo.setLayout(null);
		criarLabelResultado();
		fundo.add(painelJogo);
		fundo.setComponentZOrder(painelJogo, 0);
	}

	protected Color corFundo() {
		return Cores.VERDE;
	}

	protected Rectangle boundsResultado() {
		return new Rectangle(100, 218, 466, 60);
	}

	private void criarLabelResultado() {
		resultado = new JLabel("");
		resultado.setForeground(Cores.DOURADO);
		resultado.setFont(new Font("Henny Penny", Font.BOLD, 42));
		resultado.setHorizontalAlignment(SwingConstants.CENTER);
		Rectangle r = boundsResultado();
		resultado.setBounds(r.x, r.y, r.width, r.height);
	}

	private void criarBotoes() {
		int tamanhoFonte = 16;

		botaoPuxar = criarBotao("Puxar", tamanhoFonte);
		botaoPuxar.addActionListener(e -> aoClicarPuxar());
		painelBotoes.add(botaoPuxar);

		botaoRevanche = criarBotao("Revanche", tamanhoFonte);
		botaoRevanche.addActionListener(e -> aoClicarRevanche());
		painelBotoes.add(botaoRevanche);

		botaoFicar = criarBotao("Ficar", tamanhoFonte);
		botaoFicar.addActionListener(e -> aoClicarFicar());
		painelBotoes.add(botaoFicar);
	}

	private JButton criarBotao(String texto, int fontSize) {
		JButton btn = new JButton(texto);
		btn.setFont(new Font("Henny Penny", Font.PLAIN, fontSize));
		btn.setBackground(Cores.DOURADO);
		btn.setForeground(Cores.MARROM_ESCURO);
		btn.setFocusable(false);
		return btn;
	}

	protected abstract void aoClicarPuxar();
	protected abstract void aoClicarFicar();
	protected abstract void aoClicarRevanche();

	protected JLabel criarLabelCarta(String caminho) {
		URL url = getClass().getResource(caminho);
		if (url == null) return new JLabel();
		return new JLabel(new ImageIcon(url));
	}

	protected JLabel criarLabelCartaGirada(String caminho, boolean horario) {
		URL url = getClass().getResource(caminho);
		if (url == null) return new JLabel();

		Image img = new ImageIcon(url).getImage();
		int w = img.getWidth(null);
		int h = img.getHeight(null);

		BufferedImage girada = new BufferedImage(h, w, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = girada.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
						   RenderingHints.VALUE_INTERPOLATION_BILINEAR);

		if (horario) {
			g.translate(h, 0);
			g.rotate(Math.PI / 2);
		} else {
			g.translate(0, w);
			g.rotate(-Math.PI / 2);
		}

		g.drawImage(img, 0, 0, null);
		g.dispose();

		return new JLabel(new ImageIcon(girada));
	}

	protected void adicionarImagemFundo(String recurso, int x, int y, int w, int h,
										 boolean escalar) {
		URL url = getClass().getResource(recurso);
		if (url == null) return;

		ImageIcon imgIcon = new ImageIcon(url);
		Image imagem = escalar
				? imgIcon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH)
				: imgIcon.getImage();

		JLabel lbl = new JLabel(new ImageIcon(imagem));
		lbl.setBounds(x, y, w, h);
		fundo.add(lbl);
	}

	protected void desenharMonte(int centroX, int centroY) {
		for (int i = 2; i >= 0; i--) {
			JLabel monte = criarLabelCarta(VERSO);
			monte.setBounds(centroX + i * 2, centroY + i * 2, 110, 154);
			painelJogo.add(monte);
		}
	}

	protected void bloquearBotoes() {
		botaoPuxar.setEnabled(false);
		botaoFicar.setEnabled(false);
		botaoRevanche.setEnabled(true);
	}

	protected void desbloquearBotoes() {
		botaoPuxar.setEnabled(true);
		botaoFicar.setEnabled(true);
		botaoRevanche.setEnabled(false);
	}

	protected void configurarModoRede(Runnable aoSair) {
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				aoSair.run();
			}
		});

		JButton botaoSair = criarBotao("Sair", 16);
		botaoSair.addActionListener(e -> aoSair.run());
		painelBotoes.add(botaoSair);
		painelBotoes.revalidate();
		painelBotoes.repaint();
	}
}
