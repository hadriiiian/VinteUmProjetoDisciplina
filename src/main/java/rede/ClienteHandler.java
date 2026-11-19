package rede;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalDate;

import modelo.Carta;
import modelo.Central;
import modelo.Mao;
import modelo.Usuario;

public class ClienteHandler implements Runnable {

    private final Socket socket;
    private final BufferedReader entrada;
    private final PrintWriter saida;
    private final GerenciadorClientes gerenciador;
    private final Servidor servidor;

    private Usuario usuario;
    private Mao mao;
    private int aposta;
    private boolean finalizado;

    public ClienteHandler(Socket socket, GerenciadorClientes gerenciador,
                          Servidor servidor) throws IOException {
        this.socket = socket;
        this.gerenciador = gerenciador;
        this.servidor = servidor;

        this.entrada = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), "UTF-8"));
        this.saida = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

        this.mao = new Mao();
        this.aposta = 0;
        this.finalizado = false;
    }

    public void enviar(String msg) {
        saida.println(msg);
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Mao getMao() {
        return mao;
    }

    public int getAposta() {
        return aposta;
    }

    public boolean isFinalizado() {
        return finalizado;
    }

    public void setFinalizado(boolean finalizado) {
        this.finalizado = finalizado;
    }

    public void receberCarta(Carta carta) {
        if (carta != null) {
            mao.addCartas(carta);
            enviar(Protocolo.CARTA + carta.toString());
            enviar(Protocolo.PONTOS + mao.totalDePontosAtual());
        }
    }

    public void resetarRodada() {
        this.mao = new Mao();
        this.aposta = 0;
        this.finalizado = false;
    }

    public String getNomeJogador() {
        return (usuario != null && usuario.getNome() != null) ? usuario.getNome() : "Jogador";
    }

    public void run() {
        try {
            enviar(Protocolo.INFO + "Conectado ao servidor VinteUm!");
            enviar(Protocolo.INFO + "Jogadores na mesa: "
                    + gerenciador.getQuantidade() + "/" + Protocolo.MAXIMO);
            enviar(Protocolo.INFO + "Para comecar, informe seu nome usando: "
                    + Protocolo.NOME + "<seu nome>");

            String linha;
            while ((linha = entrada.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty()) continue;

                System.out.printf("[%s] %s%n", socket.getRemoteSocketAddress(), linha);

                if (linha.startsWith(Protocolo.NOME)) {
                    processarNome(linha);
                } else if (linha.startsWith(Protocolo.APOSTAR)) {
                    processarAposta(linha);
                } else if (linha.equals(Protocolo.PUXAR)) {
                    servidor.processarPuxar(this);
                } else if (linha.equals(Protocolo.FICAR)) {
                    servidor.processarFicar(this);
                } else if (linha.startsWith(Protocolo.CHAT)) {
                    processarChat(linha);
                } else {
                    enviar(Protocolo.ERRO + "Comando desconhecido: " + linha);
                }
            }

        } catch (IOException e) {
        } finally {
            fechar();
        }
    }

    private void processarNome(String linha) {
        String nome = linha.substring(Protocolo.NOME.length()).trim();
        if (nome.isEmpty()) {
            enviar(Protocolo.ERRO + "Nome invalido.");
            return;
        }

        Central central = servidor.getCentral();
        Usuario existente = (central != null) ? central.buscarPorNome(nome) : null;

        if (existente != null) {
            this.usuario = existente;
        } else {
            String email = nome.toLowerCase() + "@email.com";
            int novoId = (central != null) ? central.getProximoIdUsuario() : gerenciador.getQuantidade();
            this.usuario = new Usuario(novoId, nome, email, 0, 0, 0, 1000, LocalDate.now().toString(), "");
            if (central != null) {
                central.adicionarUsuario(this.usuario);
                servidor.salvarDados();
            }
        }

        gerenciador.broadcastTodos(Protocolo.INFO + nome + " sentou na mesa! ("
                + gerenciador.getQuantidade() + "/" + Protocolo.MAXIMO + ")");
        enviar(Protocolo.INFO + "Bem-vindo, " + nome + "! Saldo: " + usuario.getFichas() + " fichas.");
        enviar(Protocolo.INFO + "Faca sua aposta usando: " + Protocolo.APOSTAR + "<valor>");

        servidor.verificarInicioRodada();
    }

    private void processarAposta(String linha) {
        if (usuario == null) {
            enviar(Protocolo.ERRO + "Informe seu nome primeiro usando " + Protocolo.NOME + "<seu nome>");
            return;
        }

        if (servidor.isRodadaEmAndamento()) {
            enviar(Protocolo.ERRO + "Aguarde a rodada atual terminar para apostar.");
            return;
        }

        try {
            int valor = Integer.parseInt(linha.substring(Protocolo.APOSTAR.length()).trim());

            if (valor <= 0) {
                enviar(Protocolo.ERRO + "O valor da aposta deve ser maior que 0.");
                return;
            }

            if (!usuario.temFichas(valor)) {
                enviar(Protocolo.ERRO + "Fichas insuficientes. Voce possui: " + usuario.getFichas());
                return;
            }

            this.aposta = valor;
            usuario.removerFichas(valor);
            servidor.salvarDados();

            enviar(Protocolo.INFO + "Aposta confirmada: " + valor + " fichas. Saldo restante: " + usuario.getFichas());
            gerenciador.broadcast(Protocolo.INFO + usuario.getNome() + " apostou " + valor + " fichas.", this);

            servidor.verificarInicioRodada();

        } catch (NumberFormatException e) {
            enviar(Protocolo.ERRO + "Formato de aposta invalido. Exemplo: APOSTAR:50");
        }
    }

    private void processarChat(String linha) {
        String texto = linha.substring(Protocolo.CHAT.length());
        gerenciador.broadcast(Protocolo.CHAT + getNomeJogador() + ": " + texto, this);
    }

    private void fechar() {
        gerenciador.remover(this);
        String nome = getNomeJogador();
        gerenciador.broadcastTodos(Protocolo.INFO + nome + " saiu da mesa. ("
                + gerenciador.getQuantidade() + "/" + Protocolo.MAXIMO + ")");
        System.out.printf("[-] %s desconectou (%s). Restam %d jogador(es)%n",
                nome, socket.getRemoteSocketAddress(), gerenciador.getQuantidade());

        servidor.tratarDesconexao(this);

        try {
            socket.close();
        } catch (IOException ignored) {}
    }
}
