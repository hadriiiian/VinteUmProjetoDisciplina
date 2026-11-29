package gui;

import java.awt.FlowLayout;
import javax.swing.JPanel;
import java.awt.Dimension;
import javax.swing.JLabel;
import java.awt.Font;
import javax.swing.JButton;

public class TelaPrincipalDeslogada extends TelaPrincipal {
	private static final long serialVersionUID = 1L;

	public TelaPrincipalDeslogada() {
		super(150, 140, 700, 390, null, false, true);
	}
	
	protected void labels() {
		pTexto = new JPanel(new FlowLayout(FlowLayout.CENTER));
		pTexto.setBounds(0, 230, 700, 40);
		pTexto.setBackground(Cores.VERDE);
		JLabel texto = new JLabel("Sente-se à mesa e tente chegar nos 21!");
		texto.setFont(new Font("Henny Penny", Font.PLAIN, 18));
		texto.setForeground(Cores.DOURADO);
		pTexto.add(texto);
		add(pTexto);
	}
	
	protected void botoes() {
		JButton cadastrar = new JButton("Cadastrar");
		cadastrar.setFont(new Font("Henny Penny", Font.PLAIN, 18));
		cadastrar.setPreferredSize(new Dimension(120, 50));
		cadastrar.setBackground(Cores.DOURADO);
		cadastrar.setOpaque(true);
		cadastrar.addActionListener(new CadastrarListener(this));
		pRodape.add(cadastrar);
		
		JButton login = new JButton("Login");
		login.setFont(new Font("Henny Penny", Font.PLAIN, 20));
		login.setForeground(Cores.VERMELHO_ESCURO);
		login.setPreferredSize(new Dimension(110, 50));
		login.setBackground(Cores.DOURADO);
		login.setOpaque(true);
		login.addActionListener(new LoginListener(this));
		pRodape.add(login);
	}
}
