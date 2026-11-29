package rede;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;

import modelo.Carta;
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
    private boolean naSala;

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

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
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
        this.finalizado = false;
    }

    public String getNomeJogador() {
        return (usuario != null && usuario.getNome() != null) ? usuario.getNome() : "Jogador";
    }

    @Override
    public void run() {
        try {
            enviar(Protocolo.INFO + "Conectado ao servidor VinteUm!");
            enviar(Protocolo.INFO + "Jogadores na mesa: "
                    + gerenciador.getQuantidade() + "/" + Protocolo.MAXIMO);

            String linha;
            while ((linha = entrada.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty()) continue;

                System.out.printf("[%s] %s%n", socket.getRemoteSocketAddress(), linha);

                if (linha.equals(Protocolo.CRIAR_SALA)) {
                    if (!servidor.processarCriarSala(this)) {
                        break;
                    }
                    naSala = true;
                } else if (linha.equals(Protocolo.ENTRAR_SALA)) {
                    if (!servidor.processarEntrarSala(this)) {
                        break;
                    }
                    naSala = true;
                } else if (linha.startsWith(Protocolo.NOME)) {
                    if (!naSala) {
                        if (!servidor.entrarOuCriarSalaLegado(this)) {
                            break;
                        }
                        naSala = true;
                    }
                    processarNome(linha);
                } else if (linha.startsWith(Protocolo.SALDO)) {
                    processarSaldo(linha);
                } else if (linha.startsWith(Protocolo.APOSTAR)) {
                    processarAposta(linha);
                } else if (linha.equals(Protocolo.INICIAR)) {
                    servidor.processarIniciar(this);
                } else if (linha.equals(Protocolo.PUXAR)) {
                    servidor.processarPuxar(this);
                } else if (linha.equals(Protocolo.FICAR)) {
                    servidor.processarFicar(this);
                } else if (linha.equals(Protocolo.REVANCHE)) {
                    servidor.processarRevanche(this);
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

        this.usuario = servidor.autenticarOuRegistrarJogador(nome, gerenciador.getQuantidade());

        gerenciador.broadcastTodos(Protocolo.INFO + nome + " sentou na mesa! ("
                + gerenciador.getQuantidade() + "/" + Protocolo.MAXIMO + ")");
        servidor.registrarLog("[SALA] " + nome + " entrou ("
                + gerenciador.getQuantidade() + "/" + Protocolo.MAXIMO + ")"
                + (nome.equals(servidor.getNomeHost()) ? " [Host]" : ""));
        enviar(Protocolo.INFO + "Bem-vindo, " + nome + "! Saldo: " + usuario.getFichas() + " fichas.");

        servidor.atualizarLobby();
    }

    private void processarSaldo(String linha) {
        if (usuario == null) return;
        try {
            int saldoCliente = Integer.parseInt(linha.substring(Protocolo.SALDO.length()).trim());
            if (saldoCliente >= 0) {
                int atual = usuario.getFichas();
                if (saldoCliente > atual) {
                    usuario.adicionarFichas(saldoCliente - atual);
                } else if (saldoCliente < atual) {
                    usuario.removerFichas(atual - saldoCliente);
                }
            }
            servidor.atualizarLobby();
        } catch (NumberFormatException ignored) {}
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

            enviar(Protocolo.INFO + "Aposta confirmada: " + valor + " fichas.");
            gerenciador.broadcast(Protocolo.INFO + usuario.getNome() + " apostou " + valor + " fichas.", this);

            servidor.atualizarLobby();

        } catch (NumberFormatException e) {
            enviar(Protocolo.ERRO + "Formato de aposta invalido. Exemplo: APOSTAR:50");
        }
    }

    private void processarChat(String linha) {
        String texto = linha.substring(Protocolo.CHAT.length());
        gerenciador.broadcast(Protocolo.CHAT + getNomeJogador() + ": " + texto, this);
    }

    public void encerrarSocket() {
        try {
            if (!socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {}
    }

    private void fechar() {
        boolean estavaNaSala = gerenciador.remover(this);
        if (estavaNaSala) {
            String nome = getNomeJogador();
            gerenciador.broadcastTodos(Protocolo.INFO + nome + " saiu da mesa. ("
                    + gerenciador.getQuantidade() + "/" + Protocolo.MAXIMO + ")");
            System.out.printf("[-] %s desconectou (%s). Restam %d jogador(es)%n",
                    nome, socket.getRemoteSocketAddress(), gerenciador.getQuantidade());

            servidor.tratarDesconexao(this);
        }
        encerrarSocket();
    }
}
