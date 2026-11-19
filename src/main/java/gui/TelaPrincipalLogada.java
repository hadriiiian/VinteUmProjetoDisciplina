package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import modelo.Usuario;

public class TelaPrincipalLogada extends TelaPrincipal {
	private static final long serialVersionUID = 1L;

	public TelaPrincipalLogada(Usuario usuario) {
		super(150, 140, 700, 600, usuario, false);
	}

	@Override
	protected void labels() {
		pTexto = new JPanel(new FlowLayout(FlowLayout.CENTER));
		pTexto.setBounds(0, 225, wJanela, 40);
		pTexto.setOpaque(false);
		
		JLabel texto = new JLabel("Sente-se à mesa e tente chegar nos 21!");
		texto.setFont(new Font("Henny Penny", Font.PLAIN, 20));
		texto.setForeground(new Color(0xFFD54F));
		pTexto.add(texto);
		add(pTexto);

		addComponentListener(new ComponentAdapter() {
			public void componentResized(ComponentEvent e) {
				pTexto.setBounds(0, 225, getContentPane().getWidth(), 40);
			}
		});
	}

	@Override
	protected void botoes() {
		JButton jogar = new JButton("Jogar");
		jogar.setFont(new Font("Henny Penny", Font.PLAIN, 32));
		jogar.setForeground(new Color(0x33220D));
		jogar.setBackground(new Color(0xFFD54F));
		jogar.setFocusPainted(false);
		jogar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		jogar.setBounds((wJanela - 250) / 2, 275, 250, 55);
		add(jogar);

		JButton buscar = new JButton("Buscar jogadores");
		buscar.setFont(new Font("Henny Penny", Font.PLAIN, 20));
		buscar.setForeground(new Color(0x33220D));
		buscar.setBackground(new Color(0xFFD54F));
		buscar.setFocusPainted(false);
		buscar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		buscar.setBounds((wJanela - 230) / 2, 345, 230, 44);
		add(buscar);

		JButton ranking = new JButton("Ranking");
		ranking.setFont(new Font("Henny Penny", Font.PLAIN, 20));
		ranking.setForeground(new Color(0x33220D));
		ranking.setBackground(new Color(0xFFD54F));
		ranking.setFocusPainted(false);
		ranking.setCursor(new Cursor(Cursor.HAND_CURSOR));
		ranking.setBounds((wJanela - 230) / 2, 402, 230, 44);
		add(ranking);

		jogar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
			}
		});

		buscar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
			}
		});

		ranking.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
			}
		});

		pRodape.removeAll();
		pRodape.setLayout(new BorderLayout());

		JPanel pUsuario = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
		pUsuario.setOpaque(false);
		String nomeUser = (usuario != null && usuario.getNome() != null && !usuario.getNome().isEmpty()) 
				? usuario.getNome() : "Fulano";
		JLabel lblUsuario = new JLabel("" + nomeUser);
		lblUsuario.setFont(new Font("Henny Penny", Font.PLAIN, 20));
		lblUsuario.setForeground(new Color(0xFFD54F));
		pUsuario.add(lblUsuario);
		pRodape.add(pUsuario, BorderLayout.WEST);

		JPanel pSaldo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
		pSaldo.setOpaque(false);
		int fichas = usuario != null ? usuario.getFichas() : 50;
		JButton saldo = new JButton(String.format("R$ %d,00", fichas));
		saldo.setFont(new Font("Henny Penny", Font.PLAIN, 18));
		saldo.setForeground(new Color(0x33220D));
		saldo.setBackground(new Color(0xFFD54F));
		saldo.setFocusPainted(false);
		saldo.setCursor(new Cursor(Cursor.HAND_CURSOR));
		saldo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
			}
		});
		pSaldo.add(saldo);
		pRodape.add(pSaldo, BorderLayout.EAST);

		addComponentListener(new ComponentAdapter() {
			public void componentResized(ComponentEvent e) {
				int w = getContentPane().getWidth();
				jogar.setLocation((w - 250) / 2, 275);
				buscar.setLocation((w - 230) / 2, 345);
				ranking.setLocation((w - 230) / 2, 402);
			}
		});
	}

	public static void main(String[] args) {
		Usuario u = new Usuario();
		u.setNome("hádrian");
		u.adicionarFichas(50);
		new TelaPrincipalLogada(u);
	}
}
