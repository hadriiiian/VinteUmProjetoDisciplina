package rede;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ConnectException;
import java.net.Socket;

public class ClienteTeste {

    public static void main(String[] args) {
        String host = "localhost";
        int porta = Protocolo.PORTA;

        if (args.length > 0) {
            host = args[0];
        }

        System.out.println("Conectando ao servidor VinteUm em " + host + ":" + porta + "...");

        try (Socket socket = new Socket(host, porta)) {
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), "UTF-8"));
            PrintWriter saida = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
            BufferedReader console = new BufferedReader(
                    new InputStreamReader(System.in, "UTF-8"));

            Thread receptor = new Thread(() -> {
                try {
                    String linha;
                    while ((linha = entrada.readLine()) != null) {
                        System.out.println(">> " + linha);
                    }
                } catch (IOException e) {
                    System.out.println("[Conexao com o servidor encerrada]");
                }
            });
            receptor.setDaemon(true);
            receptor.start();

            System.out.println("==================================================");
            System.out.println(" Conectado! Comandos disponiveis:");
            System.out.println("   NOME:<seu nome>      -> Cadastra seu nome");
            System.out.println("   APOSTAR:<valor>      -> Faz a aposta da rodada");
            System.out.println("   PUXAR                -> Compra mais uma carta");
            System.out.println("   FICAR                -> Encerra sua vez");
            System.out.println("   CHAT:<mensagem>      -> Fala com outros jogadores");
            System.out.println("==================================================");

            String texto;
            while ((texto = console.readLine()) != null) {
                texto = texto.trim();
                if (!texto.isEmpty()) {
                    saida.println(texto);
                }
            }

        } catch (ConnectException e) {
            System.err.println("Nao foi possivel conectar ao servidor em " + host + ":" + porta);
        } catch (IOException e) {
            System.err.println("Erro na comunicacao: " + e.getMessage());
        }
    }
}
