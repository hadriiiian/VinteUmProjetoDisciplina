package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import logica.AuthService;

public abstract class TelaMesa extends TelaBase {

	private static final long serialVersionUID = 1L;

	protected JPanel painelMesaFundo;

	protected TelaMesa(AuthService auth, String tituloJanela, int largura, int altura) {
		this(auth, tituloJanela, largura, altura, 20);
	}

	protected TelaMesa(AuthService auth, String tituloJanela, int largura, int altura, int espacoVerde) {
		super(auth, null, largura, altura, new BorderLayout());
		if (tituloJanela != null && !tituloJanela.isEmpty()) {
			setTitle(tituloJanela);
		}
		painelMesaFundo = painelMesa(espacoVerde);
	}

	protected JPanel painelMesa(int espacoVerde) {
		adicionarEspacadores(this, espacoVerde, Cores.VERDE);

		JPanel painelMesa = new JPanel(null);
		painelMesa.setBackground(Cores.VERMELHO_CLARO);
		bordaMesa(painelMesa);
		return painelMesa;
	}

	protected void bordaMesa(JPanel painelAlvo) {
		JPanel pBordaEscura = new JPanel(new BorderLayout());
		pBordaEscura.setBackground(Cores.MARROM_ESCURO);
		adicionarEspacadores(pBordaEscura, 5, Cores.MARROM_ESCURO);

		JPanel pBordaClara = new JPanel(new BorderLayout());
		pBordaClara.setBackground(Cores.MARROM_CLARO);
		adicionarEspacadores(pBordaClara, 5, Cores.MARROM_CLARO);
		pBordaClara.add(painelAlvo, BorderLayout.CENTER);

		pBordaEscura.add(pBordaClara, BorderLayout.CENTER);
		add(pBordaEscura, BorderLayout.CENTER);
	}

	private void adicionarEspacadores(Container destino, int tamanho, Color cor) {
		String[] posicoes = { BorderLayout.NORTH, BorderLayout.SOUTH, BorderLayout.EAST, BorderLayout.WEST };
		String[] letras = { "a", "b", "c", "d" };
		for (int i = 0; i < posicoes.length; i++) {
			JLabel espacador = new JLabel(letras[i]);
			espacador.setBackground(cor);
			espacador.setForeground(cor);
			espacador.setPreferredSize(new Dimension(tamanho, tamanho));
			destino.add(espacador, posicoes[i]);
		}
	}

	protected JLabel rotuloMesa(String texto, int x, int y, int larguraRotulo, int alturaRotulo,
			int tamanhoFonte, int estilo, int alinhamento) {
		JLabel l = new JLabel(texto, alinhamento);
		l.setFont(new Font(FONTE, estilo, tamanhoFonte));
		l.setForeground(Cores.DOURADO);
		l.setBounds(x, y, larguraRotulo, alturaRotulo);
		painelMesaFundo.add(l);
		return l;
	}

	protected JButton botaoMesa(String texto, int x, int y, int larguraBotao) {
		JButton b = new JButton(texto);
		b.setFont(new Font(FONTE, Font.PLAIN, 18));
		b.setBounds(x, y, larguraBotao, 44);
		b.setBackground(Cores.DOURADO);
		b.setForeground(Cores.MARROM_ESCURO);
		b.setFocusPainted(false);
		b.setCursor(new Cursor(Cursor.HAND_CURSOR));
		b.setOpaque(true);
		painelMesaFundo.add(b);
		return b;
	}
	
	protected JButton botaoMesa(String texto) {
		JButton b = new JButton(texto);
		b.setFont(new Font(FONTE, Font.PLAIN, 18));
		b.setBackground(Cores.DOURADO);
		b.setForeground(Cores.MARROM_ESCURO);
		b.setFocusPainted(false);
		b.setCursor(new Cursor(Cursor.HAND_CURSOR));
		b.setOpaque(true);
		return b;
	}
}
