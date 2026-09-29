package rede;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerJogo {
	
	public static void main(String[] args) throws IOException {
		ServerSocket server = new ServerSocket(8439);
		System.out.printf("Servidor iniciado! (Porta: %d)%n", 8439);
		
		Socket socketCliente = server.accept();
		System.out.printf("Cliente %s conectado!", socketCliente.getInetAddress().getHostAddress());
		
		
	}
}
