package logica;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;


public class EmailService {

	private final String host;
	private final String porta;
	private final String usuario;
	private final String senha;

	public EmailService() {
		Properties p = carregarConfiguracao();
		this.host = p.getProperty("host", "smtp.gmail.com");
		this.porta = p.getProperty("porta", "587");
		this.usuario = p.getProperty("usuario");
		this.senha = p.getProperty("senha");
	}

	public boolean isConfigurado() {
		return usuario != null && !usuario.isBlank() && senha != null && !senha.isBlank();
	}

	public void enviar(String destino, String assunto, String corpo) throws AuthException {
		if (!isConfigurado()) {
			System.out.printf("%n[EMAIL - MODO DEV] Para: %s%nAssunto: %s%n%s%n%n", destino, assunto, corpo);
			return;
		}

		Properties props = new Properties();
		props.put("mail.smtp.auth", "true");
		props.put("mail.smtp.starttls.enable", "true");
		props.put("mail.smtp.host", host);
		props.put("mail.smtp.port", porta);

		Session sessao = Session.getInstance(props, new Authenticator() {
			protected PasswordAuthentication getPasswordAuthentication() {
				return new PasswordAuthentication(usuario, senha);
			}
		});

		try {
			MimeMessage msg = new MimeMessage(sessao);
			msg.setFrom(new InternetAddress(usuario));
			msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destino));
			msg.setSubject(assunto, "UTF-8");
			msg.setText(corpo, "UTF-8");
			Transport.send(msg);
		} catch (MessagingException e) {
			throw new AuthException("Não foi possível enviar o e-mail: " + e.getMessage(), e);
		}
	}

	private static Properties carregarConfiguracao() {
	    Properties p = new Properties();
	    try (InputStream embutido = EmailService.class.getResourceAsStream("/email.properties")) {
	        if (embutido != null) {
	            p.load(embutido);
	        }
	    } catch (IOException e) {
	        System.err.println("Aviso: nao foi possivel ler o email.properties embutido: " + e.getMessage());
	    }
	    Path arquivo = Path.of("email.properties");
	    
		sobrescrever(p, "usuario", "EMAIL_USUARIO");
		sobrescrever(p, "senha", "EMAIL_SENHA");
		sobrescrever(p, "host", "EMAIL_HOST");
		sobrescrever(p, "porta", "EMAIL_PORTA");
		return p;
	}

	private static void sobrescrever(Properties p, String chave, String variavel) {
		String v = System.getenv(variavel);
		if (v != null && !v.isBlank()) {
			p.setProperty(chave, v);
		}
	}
}
