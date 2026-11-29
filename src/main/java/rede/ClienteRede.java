package rede;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;

import javax.swing.SwingUtilities;

import com.google.gson.Gson;

public class ClienteRede {

    public interface OuvinteRede {
        default void aoConectar() {}
        default void aoAtualizarLobby(EstadoLobby lobby) {}
        default void aoIniciarJogo(EstadoMesa estado) {}
        default void aoAtualizarEstado(EstadoMesa estado) {}
        default void aoAtualizarRevanche(int votos, int total) {}
        default void aoReceberInfo(String msg) {}
        default void aoReceberErro(String msg) {}
        default void aoEncerrarSala(String motivo) {}
        default void aoDesconectar(String motivo) {}
    }

    private final Gson gson = new Gson();
    private Socket socket;
    private BufferedReader entrada;
    private PrintWriter saida;
    private volatile OuvinteRede ouvinte;
    private volatile boolean conectado;
    private volatile boolean encerrandoVoluntariamente;

    public void setOuvinte(OuvinteRede ouvinte) {
        this.ouvinte = ouvinte;
    }

    public boolean isConectado() {
        return conectado && socket != null && !socket.isClosed();
    }

    public void conectar(String host, int porta, OuvinteRede ouvinteInicial) {
        this.ouvinte = ouvinteInicial;
        this.encerrandoVoluntariamente = false;

        Thread conexaoThread = new Thread(() -> {
            try {
                Socket s = new Socket();
                s.connect(new InetSocketAddress(host, porta), 5000);
                this.socket = s;
                this.entrada = new BufferedReader(new InputStreamReader(s.getInputStream(), "UTF-8"));
                this.saida = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), "UTF-8"), true);
                this.conectado = true;

                notificar(() -> {
                    if (ouvinte != null) ouvinte.aoConectar();
                });

                iniciarLeitura();
            } catch (IOException e) {
                this.conectado = false;
                if (!encerrandoVoluntariamente) {
                    notificar(() -> {
                        if (ouvinte != null) {
                            ouvinte.aoReceberErro("Não foi possível conectar em " + host + ":" + porta);
                            ouvinte.aoDesconectar("Falha na conexão");
                        }
                    });
                }
            }
        }, "ClienteRede-Conexao");
        conexaoThread.setDaemon(true);
        conexaoThread.start();
    }

    private void iniciarLeitura() {
        try {
            String linha;
            while ((linha = entrada.readLine()) != null) {
                processarLinha(linha);
            }
            if (!encerrandoVoluntariamente) {
                this.conectado = false;
                notificar(() -> {
                    if (ouvinte != null) ouvinte.aoDesconectar("Conexão encerrada pelo servidor.");
                });
            }
        } catch (IOException e) {
            if (!encerrandoVoluntariamente) {
                this.conectado = false;
                notificar(() -> {
                    if (ouvinte != null) ouvinte.aoDesconectar("Conexão perdida com o servidor.");
                });
            }
        }
    }

    private void processarLinha(String linha) {
        if (linha.startsWith(Protocolo.LOBBY)) {
            EstadoLobby lobby = gson.fromJson(linha.substring(Protocolo.LOBBY.length()), EstadoLobby.class);
            notificar(() -> {
                if (ouvinte != null && lobby != null) ouvinte.aoAtualizarLobby(lobby);
            });
        } else if (linha.startsWith(Protocolo.INICIO_JOGO)) {
            EstadoMesa estado = gson.fromJson(linha.substring(Protocolo.INICIO_JOGO.length()), EstadoMesa.class);
            notificar(() -> {
                if (ouvinte != null && estado != null) ouvinte.aoIniciarJogo(estado);
            });
        } else if (linha.startsWith(Protocolo.ESTADO)) {
            EstadoMesa estado = gson.fromJson(linha.substring(Protocolo.ESTADO.length()), EstadoMesa.class);
            notificar(() -> {
                if (ouvinte != null && estado != null) ouvinte.aoAtualizarEstado(estado);
            });
        } else if (linha.startsWith(Protocolo.REVANCHE_CONTAGEM)) {
            String[] partes = linha.substring(Protocolo.REVANCHE_CONTAGEM.length()).split(":");
            if (partes.length == 2) {
                try {
                    int votos = Integer.parseInt(partes[0].trim());
                    int total = Integer.parseInt(partes[1].trim());
                    notificar(() -> {
                        if (ouvinte != null) ouvinte.aoAtualizarRevanche(votos, total);
                    });
                } catch (NumberFormatException ignored) {}
            }
        } else if (linha.startsWith(Protocolo.SALA_ENCERRADA)) {
            String motivo = linha.substring(Protocolo.SALA_ENCERRADA.length());
            notificar(() -> {
                if (ouvinte != null) ouvinte.aoEncerrarSala(motivo);
            });
        } else if (linha.startsWith(Protocolo.ERRO)) {
            String erro = linha.substring(Protocolo.ERRO.length());
            notificar(() -> {
                if (ouvinte != null) ouvinte.aoReceberErro(erro);
            });
        } else if (linha.startsWith(Protocolo.INFO)) {
            String info = linha.substring(Protocolo.INFO.length());
            notificar(() -> {
                if (ouvinte != null) ouvinte.aoReceberInfo(info);
            });
        }
    }

    private void notificar(Runnable acao) {
        if (SwingUtilities.isEventDispatchThread()) {
            acao.run();
        } else {
            SwingUtilities.invokeLater(acao);
        }
    }

    public synchronized void enviar(String msg) {
        if (saida != null && isConectado()) {
            saida.println(msg);
        }
    }

    public void enviarIdentificacao(String nome, int fichas, int aposta) {
        enviarIdentificacao(false, nome, fichas, aposta);
    }

    public void enviarIdentificacao(boolean criarSala, String nome, int fichas, int aposta) {
        enviar(criarSala ? Protocolo.CRIAR_SALA : Protocolo.ENTRAR_SALA);
        enviar(Protocolo.NOME + nome);
        enviar(Protocolo.SALDO + fichas);
        enviar(Protocolo.APOSTAR + aposta);
    }

    public void enviarIniciar() {
        enviar(Protocolo.INICIAR);
    }

    public void enviarPuxar() {
        enviar(Protocolo.PUXAR);
    }

    public void enviarFicar() {
        enviar(Protocolo.FICAR);
    }

    public void enviarRevanche() {
        enviar(Protocolo.REVANCHE);
    }

    public void desconectar() {
        encerrandoVoluntariamente = true;
        conectado = false;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {}
    }
}
