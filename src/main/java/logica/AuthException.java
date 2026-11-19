package logica;

/** Erro de regra de negócio da autenticação; a mensagem já é amigável para mostrar ao usuário. */
public class AuthException extends Exception {

	private static final long serialVersionUID = 1L;

	public AuthException(String mensagem) {
		super(mensagem);
	}

	public AuthException(String mensagem, Throwable causa) {
		super(mensagem, causa);
	}
}
