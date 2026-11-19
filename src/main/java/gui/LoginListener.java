package gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JFrame;

public class LoginListener implements ActionListener {

	private JFrame origem;

	public LoginListener() {
	}

	public LoginListener(JFrame origem) {
		this.origem = origem;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (origem != null) {
			origem.setVisible(false);
			TelaLogin.paraOJogo(origem).setVisible(true);
		} else {
			TelaLogin.paraOJogo(null).setVisible(true);
		}
	}
}
