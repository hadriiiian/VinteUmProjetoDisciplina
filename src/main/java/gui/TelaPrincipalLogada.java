package gui;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import logica.Sessao;
import modelo.Usuario;

public class TelaPrincipalLogada extends TelaPrincipal {
	private static final long serialVersionUID = 1L;

	public TelaPrincipalLogada(Usuario usuario) {
		super(150, 140, 700, 560, usuario, false, true);
	}

	@Override
	protected void labels() {
		pTexto = new JPanel(new FlowLayout(FlowLayout.CENTER));
		pTexto.setBounds(0, 225, wJanela, 40);
		pTexto.setOpaque(false);
		
		JLabel texto = new JLabel("Sente-se à mesa e tente chegar nos 21!");
		texto.setFont(new Font("Henny Penny", Font.PLAIN, 20));
		texto.setForeground(Cores.DOURADO);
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
		jogar.setForeground(Cores.MARROM_ESCURO);
		jogar.setBackground(Cores.DOURADO);
		jogar.setFocusPainted(false);
		jogar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		jogar.setBounds((wJanela - 250) / 2, 275, 250, 55);
		jogar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
				new TelaModosDeJogo(usuario).setVisible(true);
			}
		});
		add(jogar);

		JButton buscar = new JButton("Buscar jogadores");
		buscar.setFont(new Font("Henny Penny", Font.PLAIN, 20));
		buscar.setForeground(Cores.MARROM_ESCURO);
		buscar.setBackground(Cores.DOURADO);
		buscar.setFocusPainted(false);
		buscar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		buscar.setBounds((wJanela - 230) / 2, 345, 230, 44);
		buscar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
				new TelaBuscarJogadores(usuario).setVisible(true);
			}
		});
		add(buscar);

		JButton ranking = new JButton("Ranking");
		ranking.setFont(new Font("Henny Penny", Font.PLAIN, 20));
		ranking.setForeground(Cores.MARROM_ESCURO);
		ranking.setBackground(Cores.DOURADO);
		ranking.setFocusPainted(false);
		ranking.setCursor(new Cursor(Cursor.HAND_CURSOR));
		ranking.setBounds((wJanela - 230) / 2, 402, 230, 44);
		ranking.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new TelaRank(false).setVisible(true);
			}
		});
		add(ranking);

		pRodape.removeAll();
		pRodape.setLayout(new BorderLayout());

		JPanel pSaldo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
		pSaldo.setOpaque(false);
		int fichas = usuario != null ? usuario.getFichas() : 50;
		JButton saldo = new JButton(String.format("R$ %d,00", fichas));
		saldo.setFont(new Font("Henny Penny", Font.PLAIN, 18));
		saldo.setForeground(Cores.MARROM_ESCURO);
		saldo.setBackground(Cores.DOURADO);
		saldo.setFocusPainted(false);
		saldo.setCursor(new Cursor(Cursor.HAND_CURSOR));
		saldo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new TelaSaldo(usuario, saldo).setVisible(true);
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
		botaoUsuario.setForeground(Cores.DOURADO);
		botaoUsuario.setBackground(Cores.MARROM_CLARO);
		botaoUsuario.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
				new TelaPerfil(usuario).setVisible(true);
			}
		});
		pUsuario.add(botaoUsuario);
		pRodape.add(pUsuario, BorderLayout.WEST);
		
		JButton sair = new JButton("Sair");
		sair.setFont(new Font("Henny Penny", Font.PLAIN, 16));
		sair.setForeground(Cores.MARROM_ESCURO);
		sair.setBackground(Cores.DOURADO);
		sair.setFocusPainted(false);
		sair.setCursor(new Cursor(Cursor.HAND_CURSOR));
		sair.setBounds(20, 20, 96, 36);
		sair.addActionListener(e -> {
			Sessao.sair();
			dispose();
			new TelaPrincipalDeslogada();
		});
		add(sair);

		if (usuario != null && usuario.isAdmin()) {
			JButton btnAdmin = new JButton("Painel Admin");
			btnAdmin.setFont(new Font("Henny Penny", Font.PLAIN, 15));
			btnAdmin.setForeground(Cores.MARROM_ESCURO);
			btnAdmin.setBackground(Cores.DOURADO);
			btnAdmin.setFocusPainted(false);
			btnAdmin.setCursor(new Cursor(Cursor.HAND_CURSOR));
			btnAdmin.setBounds(wJanela - 160, 20, 140, 36);
			btnAdmin.addActionListener(e -> {
				dispose();
				new TelaPainelAdmin(usuario);
			});
			add(btnAdmin);
		}

		addComponentListener(new ComponentAdapter() {
			public void componentResized(ComponentEvent e) {
				int w = getContentPane().getWidth();
				jogar.setLocation((w - 250) / 2, 275);
				buscar.setLocation((w - 230) / 2, 345);
				ranking.setLocation((w - 230) / 2, 402);
			}
		});
	}
	
}
