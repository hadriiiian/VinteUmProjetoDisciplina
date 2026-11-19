package logica;

import modelo.Usuario;

/** Guarda quem está logado no programa (qualquer tela pode consultar com Sessao.getUsuario()). */
public class Sessao {

	private static Usuario usuarioLogado;

	private Sessao() {
	}

	public static synchronized void entrar(Usuario usuario) {
		usuarioLogado = usuario;
	}

	public static synchronized void sair() {
		usuarioLogado = null;
	}

	public static synchronized Usuario getUsuario() {
		return usuarioLogado;
	}

	public static synchronized boolean estaLogado() {
		return usuarioLogado != null;
	}

	public static synchronized boolean isAdmin() {
		return usuarioLogado != null && usuarioLogado.isAdmin();
	}
}
