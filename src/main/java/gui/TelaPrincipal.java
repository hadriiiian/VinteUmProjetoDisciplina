package gui;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Font;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class TelaPrincipal extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					TelaPrincipal frame = new TelaPrincipal();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public TelaPrincipal() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 900, 700);
		setLocationRelativeTo(null);
		contentPane = new JPanel();
		contentPane.setBackground(new Color(38, 49, 79));
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JLabel lblNewLabel_2 = new JLabel("Black Jack");
		lblNewLabel_2.setForeground(new Color(19, 26, 40));
		lblNewLabel_2.setFont(new Font("Times New Normal", Font.PLAIN, 70));
		lblNewLabel_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_2.setBounds(283, 69, 320, 70);
		contentPane.add(lblNewLabel_2);
		
		JButton btnNewButton = new JButton("Jogar");
		btnNewButton.setFont(new Font("Times New Normal", Font.PLAIN, 40));
		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
			}
		});
		btnNewButton.setBounds(355, 205, 176, 74);
		contentPane.add(btnNewButton);
		
		JButton btnNewButton_1_1 = new JButton("Entrar");
		btnNewButton_1_1.setFont(new Font("Times New Normal", Font.PLAIN, 30));
		btnNewButton_1_1.setBounds(380, 315, 127, 52);
		contentPane.add(btnNewButton_1_1);
		
		JButton btnNewButton_1_1_1 = new JButton("Cadastrar");
		btnNewButton_1_1_1.setFont(new Font("Times New Normal", Font.PLAIN, 30));
		btnNewButton_1_1_1.setBounds(359, 403, 169, 52);
		contentPane.add(btnNewButton_1_1_1);

	}
}
