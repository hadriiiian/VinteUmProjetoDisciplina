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

public class TelaDificuldadesJogoSolo extends TelaPrincipal {
	private static final long serialVersionUID = 1L;

	public TelaDificuldadesJogoSolo(Usuario usuario) {
		super(150, 140, 700, 560, usuario, false, true);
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
		pBotoes.setBounds(235, 265, 185, 190);
		pBotoes.setOpaque(true);
		pBotoes.setBackground(new Color(0x35644C));
		pBotoes.setLayout(new FlowLayout(FlowLayout.CENTER));
		add(pBotoes);
		
		int tamanhoFonte = 26;
		
		JButton facil = new JButton("Fácil");
		facil.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		facil.setForeground(new Color(0x33220D));
		facil.setBackground(new Color(0xFFD54F));
		facil.setFocusPainted(false);
		facil.setCursor(new Cursor(Cursor.HAND_CURSOR));
		facil.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
				new TelaJogoSolo(TelaJogoSolo.FACIL);
			}
		});
		pBotoes.add(facil);
		
		JButton medio = new JButton("Médio");
		medio.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		medio.setForeground(new Color(0x33220D));
		medio.setBackground(new Color(0xFFD54F));
		medio.setFocusPainted(false);
		medio.setCursor(new Cursor(Cursor.HAND_CURSOR));
		medio.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
				new TelaJogoSolo(TelaJogoSolo.MEDIO);
			}
		});
		pBotoes.add(medio);
		
		JButton dificil = new JButton("Difícil");
		dificil.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
		dificil.setForeground(new Color(0x33220D));
		dificil.setBackground(new Color(0xFFD54F));
		dificil.setFocusPainted(false);
		dificil.setCursor(new Cursor(Cursor.HAND_CURSOR));
		dificil.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
				new TelaJogoSolo(TelaJogoSolo.DIFICIL);
			}
		});
		pBotoes.add(dificil);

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
	
	public static void main(String[] args) {
		new TelaDificuldadesJogoSolo(null);
	}
}
