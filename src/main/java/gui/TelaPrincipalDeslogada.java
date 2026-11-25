package gui;

import java.awt.FlowLayout;
import javax.swing.JPanel;
import java.awt.Color;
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
		pTexto.setBackground(new Color(0x35644C));
		JLabel texto = new JLabel("Sente-se à mesa e tente chegar nos 21!");
		texto.setFont(new Font("Henny Penny", Font.PLAIN, 18));
		texto.setForeground(new Color(0xFFD54F));
		pTexto.add(texto);
		add(pTexto);
	}
	
	protected void botoes() {
		JButton cadastrar = new JButton("Cadastrar");
		cadastrar.setFont(new Font("Henny Penny", Font.PLAIN, 18));
		cadastrar.setPreferredSize(new Dimension(120, 50));
		cadastrar.setBackground(new Color(0xFFD54F));
		cadastrar.setOpaque(true);
		cadastrar.addActionListener(new CadastrarListener());
		pRodape.add(cadastrar);
		
		JButton login = new JButton("Login");
		login.setFont(new Font("Henny Penny", Font.PLAIN, 20));
		login.setForeground(new Color(0xB5133A));
		login.setPreferredSize(new Dimension(110, 50));
		login.setBackground(new Color(0xFFD54F));
		login.setOpaque(true);
		login.addActionListener(new LoginListener());
		pRodape.add(login);
	}
}
