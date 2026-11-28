package gui;

import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.net.URL;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import modelo.Usuario;

public abstract class TelaPrincipal extends JFrame {
	private static final long serialVersionUID = 1L;
	
	protected int wJanela;
	protected int hJanela;
	protected int wTitulo = 400;
	protected int hTitulo = 75;
	protected int wCartas = 120;
	protected int hCartas = 120;

	protected JPanel pTexto;
	protected JPanel pTitulo;
	protected JLabel lblCartas;
	protected JPanel pRodape;
	
	protected Usuario usuario;
	protected boolean resizable;
	
	public TelaPrincipal() {
		this(150, 140, 700, 500, null, false, true);
	}

	public TelaPrincipal(int xTitulo, int yTitulo, int wJanela, int hJanela, Usuario usuario, boolean resizable, boolean visible) {
		this.usuario = usuario;
		this.resizable = resizable;
		desenhar(wJanela, hJanela, resizable);
		cartas(xTitulo, yTitulo);
		titulo(xTitulo, yTitulo);
		rodape();
		botoes();
		labels();
		setVisible(visible);
	}

	protected abstract void labels();

	protected abstract void botoes();

	protected void cartas() {
		cartas((getContentPane().getWidth() - wTitulo) / 2, 140);
	}

	protected void cartas(int xTitulo, int yTitulo) {
		int yCartas = yTitulo - hCartas - 5;

		// se o titulo tiver alto demais e a carta sair do limite de visao da tela nao desenha
		if (yCartas < 0) {
			return;
		}

		URL urlCartas = getClass().getResource("/icone_vinteum_transparente.png");
		if (urlCartas != null) {
			Image img = new ImageIcon(urlCartas).getImage().getScaledInstance(wCartas, hCartas, Image.SCALE_SMOOTH);
			lblCartas = new JLabel(new ImageIcon(img));
			lblCartas.setBounds(xTitulo + (wTitulo - wCartas) / 2, yCartas, wCartas, hCartas);
			add(lblCartas);

			addComponentListener(new ComponentAdapter() {
				public void componentResized(ComponentEvent e) {
					int novoX = (getContentPane().getWidth() - wTitulo) / 2;
					lblCartas.setLocation(novoX + (wTitulo - wCartas) / 2, yCartas);
				}
			});
		}
	}

	protected void titulo(int xTitulo, int yTitulo) {
		pTitulo = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
		pTitulo.setBounds(xTitulo, yTitulo, wTitulo, hTitulo);
		pTitulo.setBackground(Cores.DOURADO);
		pTitulo.setOpaque(true);
		
		Font fonte = new Font("Henny Penny", Font.BOLD, 46);
		
		JLabel black = new JLabel("Black");
		black.setFont(fonte);
		black.setVerticalAlignment(JLabel.CENTER);
		black.setForeground(Cores.MARROM_ESCURO);
		
		JLabel jack = new JLabel("Jack");
		jack.setFont(fonte);
		jack.setForeground(Cores.VERMELHO_ESCURO);
		pTitulo.add(black);
		pTitulo.add(jack);
		add(pTitulo);

		addComponentListener(new ComponentAdapter() {
			public void componentResized(ComponentEvent e) {
				pTitulo.setLocation((getContentPane().getWidth() - wTitulo) / 2, yTitulo);
			}
		});
	}

	protected void rodape() {
		pRodape = new JPanel(new FlowLayout(FlowLayout.CENTER));
		pRodape.setOpaque(true);
		pRodape.setBackground(Cores.MARROM_CLARO);
		pRodape.setBounds(0, hJanela - 100, wJanela, 60);
		add(pRodape);

		addComponentListener(new ComponentAdapter() {
			public void componentResized(ComponentEvent e) {
				int w = getContentPane().getWidth();
				int h = getContentPane().getHeight();
				pRodape.setBounds(0, h - 60, w, 60);
			}
		});
	}

	protected void desenhar(int wJanela, int hJanela, boolean resizable) {
		this.wJanela = wJanela;
		this.hJanela = hJanela;
		setSize(wJanela, hJanela);
		setResizable(resizable);
		setLayout(null);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setTitle("BlackJack");
		URL url = getClass().getResource("/icone_vinteum_transparente.png");
		if (url != null) {
		    setIconImage(new ImageIcon(url).getImage());
		}
		getContentPane().setBackground(Cores.VERDE);
	}

	protected JButton botaoVoltar() {
		JButton voltar = new JButton("Voltar");
		voltar.setFont(new Font("Henny Penny", Font.PLAIN, 16));
		voltar.setForeground(Cores.MARROM_ESCURO);
		voltar.setBackground(Cores.DOURADO);
		voltar.setFocusPainted(false);
		voltar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		voltar.setBounds(20, 20, 96, 36);
		add(voltar);
		return voltar;
	}

}
