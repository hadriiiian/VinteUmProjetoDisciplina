package gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JFrame;

public class CadastrarListener implements ActionListener {

	private JFrame origem;

	public CadastrarListener() {
	}

	public CadastrarListener(JFrame origem) {
		this.origem = origem;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (origem != null) {
			origem.setVisible(false);
			TelaLogin.paraOJogo(origem).abrirCadastro();
		} else {
			TelaLogin.paraOJogo(null).abrirCadastro();
		}
	}
}
