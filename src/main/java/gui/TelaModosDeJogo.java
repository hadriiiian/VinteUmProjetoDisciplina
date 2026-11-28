package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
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
import javax.swing.SwingConstants;

import modelo.Usuario;

public class TelaModosDeJogo extends TelaPrincipal {
	private static final long serialVersionUID = 1L;

	public TelaModosDeJogo(Usuario usuario) {
		super(150, 140, 700, 490, usuario, false, true);
	}

	@Override
	protected void labels() {
		pTexto = new JPanel(new FlowLayout(FlowLayout.CENTER));
		pTexto.setBounds(0, 225, wJanela, 40);
		pTexto.setOpaque(false);
		
		JLabel texto = new JLabel("Qual modo de jogo você deseja jogar? ");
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
		JPanel pBotoes = new JPanel();
		pBotoes.setBounds(215, 265, 250, 115);
		pBotoes.setOpaque(true);
		pBotoes.setBackground(new Color(0x35644C));
		pBotoes.setLayout(new FlowLayout(FlowLayout.CENTER));
		add(pBotoes);
		
		int tamanhoFonte = 22;
		
		JButton singleplayer = new JButton("Singleplayer");
		singleplayer.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		singleplayer.setForeground(new Color(0x33220D));
		singleplayer.setBackground(new Color(0xFFD54F));
		singleplayer.setFocusPainted(false);
		singleplayer.setCursor(new Cursor(Cursor.HAND_CURSOR));
		singleplayer.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
			}
		});
		pBotoes.add(singleplayer);
		
		JButton multiplayer = new JButton("Multiplayer");
		multiplayer.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		multiplayer.setForeground(new Color(0x33220D));
		multiplayer.setBackground(new Color(0xFFD54F));
		multiplayer.setFocusPainted(false);
		multiplayer.setCursor(new Cursor(Cursor.HAND_CURSOR));
		multiplayer.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(null, "WIP!", "Não implementado", JOptionPane.WARNING_MESSAGE);
			}
		});
		pBotoes.add(multiplayer);

		pRodape.removeAll();
		pRodape.setLayout(new BorderLayout());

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

		JPanel pUsuario = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
		pUsuario.setOpaque(false);
		
		String nomeUser = (usuario != null && usuario.getNome() != null && !usuario.getNome().isEmpty()) 
				? usuario.getNome() : "Fulano";
		JButton botaoUsuario = new JButton("" + nomeUser);
		botaoUsuario.setFont(new Font("Henny Penny", Font.PLAIN, 20));
		botaoUsuario.setForeground(new Color(0xFFD54F));
		botaoUsuario.setBackground(new Color(0x502E1D));
		botaoUsuario.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
				new TelaPerfil(usuario).setVisible(true);
			}
		});
		pUsuario.add(botaoUsuario);
		pRodape.add(pUsuario, BorderLayout.WEST);
	}
	
}
