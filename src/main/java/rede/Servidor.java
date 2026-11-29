package rede;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import com.google.gson.Gson;

import dados.Persistencia;
import gui.FonteLoader;
import gui.TelaServidorDedicado;
import logica.JogoMultiplayer;
import modelo.Carta;
import modelo.Central;
import modelo.Mao;
import modelo.Partida;
import modelo.PartidaMultiplayer;
import modelo.Resultado;
import modelo.Usuario;
import rede.EstadoMesa.JogadorEstado;

public class Servidor {

    public static final String NOME_MESA = "Mesa Oficial VinteUm";

    private final int porta;
    private final GerenciadorClientes gerenciador = new GerenciadorClientes();
    private final Persistencia persistencia = new Persistencia();
    private final Gson gson = new Gson();
    private final Set<ClienteHandler> votosRevanche = new HashSet<>();

    private ServerSocket serverSocket;
    private volatile boolean rodando = false;
    private volatile boolean salaAberta = false;
    private volatile boolean rodadaEmAndamento = false;
    private JogoMultiplayer jogo;
    private ClienteHandler hostHandler;
    private Consumer<String> logListener;
    private String codigoSincronizacaoAtual;
    private String dataHoraAtualRodada;
    private int maiorApostaAtual;

    public Servidor() {
        this(Protocolo.PORTA);
    }

    public Servidor(int porta) {
        this.porta = porta;
    }

    public static void main(String[] args) {
        int porta = Protocolo.PORTA;
        boolean console = false;
        if (args != null) {
            for (String arg : args) {
                if ("--console".equalsIgnoreCase(arg) || "--headless".equalsIgnoreCase(arg)) {
                    console = true;
                } else {
                    try {
                        porta = Integer.parseInt(arg.trim());
                    } catch (NumberFormatException ignored) {}
                }
            }
        }
        if (console) {
            new Servidor(porta).iniciar();
            return;
        }
        int portaFinal = porta;
        FonteLoader.carregar();
        javax.swing.SwingUtilities.invokeLater(() -> new TelaServidorDedicado(true, portaFinal));
    }

    public int getPorta() {
        return porta;
    }

    public boolean isRodando() {
        return rodando;
    }

    public boolean isSalaAberta() {
        return salaAberta;
    }

    public int getQuantidadeJogadores() {
        return gerenciador.getQuantidade();
    }

    public String getNomeHost() {
        return hostHandler != null ? hostHandler.getNomeJogador() : "";
    }

    public void setLogListener(Consumer<String> logListener) {
        this.logListener = logListener;
    }

    void registrarLog(String msg) {
        System.out.println(msg);
        Consumer<String> listener = this.logListener;
        if (listener != null) {
            listener.accept(msg);
        }
    }

    public boolean isRodadaEmAndamento() {
        return rodadaEmAndamento;
    }

    public synchronized Central carregarCentralAtualizada() {
        Central c = persistencia.carregarCentral();
        return (c != null) ? c : new Central();
    }

    public synchronized void salvarCentral(Central central) {
        persistencia.salvarCentral(central);
    }

    public synchronized Usuario autenticarOuRegistrarJogador(String nome, int fallbackId) {
        Central central = carregarCentralAtualizada();
        Usuario existente = central.buscarPorNome(nome);
        if (existente != null) {
            return existente;
        }
        String email = nome.toLowerCase().replaceAll("\\s+", "") + "@vinteum.com";
        int novoId = central.getProximoIdUsuario();
        if (novoId <= 0) {
            novoId = fallbackId;
        }
        Usuario novo = new Usuario(novoId, nome, email, 0, 0, 0, 1000,
                java.time.LocalDate.now().toString(), "");
        central.adicionarUsuario(novo);
        salvarCentral(central);
        return novo;
    }

    public void iniciarEmSegundoPlano(CompletableFuture<Void> pronto) {
        Thread t = new Thread(() -> executarServidor(pronto), "Servidor-VinteUm");
        t.setDaemon(true);
        t.start();
    }

    public void iniciar() {
        executarServidor(null);
    }

    private void executarServidor(CompletableFuture<Void> pronto) {
        try (ServerSocket server = new ServerSocket(porta)) {
            this.serverSocket = server;
            this.rodando = true;
            if (pronto != null) {
                pronto.complete(null);
            }

            registrarLog("==================================================");
            registrarLog(" Servidor dedicado VinteUm ativo na porta " + porta);
            registrarLog(" Mesa: " + NOME_MESA + " (" + Protocolo.MINIMO + " a " + Protocolo.MAXIMO + " jogadores)");
            registrarLog(" Aguardando um jogador criar sala (Host)...");
            registrarLog("==================================================");

            while (rodando) {
                Socket socket = server.accept();

                if (rodadaEmAndamento) {
                    recusarConexao(socket, "Partida ja esta em andamento.");
                    continue;
                }

                ClienteHandler handler = new ClienteHandler(socket, gerenciador, this);
                new Thread(handler).start();

                registrarLog("[+] Conexao recebida: " + socket.getRemoteSocketAddress());
            }
        } catch (IOException e) {
            if (pronto != null && !pronto.isDone()) {
                pronto.completeExceptionally(e);
            }
            if (rodando) {
                registrarLog("[ERRO] Servidor: " + e.getMessage());
            }
        } finally {
            rodando = false;
        }
    }

    public synchronized boolean processarCriarSala(ClienteHandler solicitante) {
        if (rodadaEmAndamento) {
            solicitante.enviar(Protocolo.ERRO + "Partida ja esta em andamento.");
            return false;
        }
        if (salaAberta) {
            solicitante.enviar(Protocolo.ERRO + "Ja existe uma sala aberta neste servidor. Use 'Entrar na Sala'.");
            return false;
        }
        if (!gerenciador.adicionar(solicitante)) {
            solicitante.enviar(Protocolo.ERRO + "Mesa cheia! Maximo de " + Protocolo.MAXIMO + " jogadores.");
            return false;
        }
        salaAberta = true;
        hostHandler = solicitante;
        registrarLog("[SALA] Nova sala aberta. Aguardando identificacao do Host...");
        return true;
    }

    public synchronized boolean processarEntrarSala(ClienteHandler solicitante) {
        if (rodadaEmAndamento) {
            solicitante.enviar(Protocolo.ERRO + "Partida ja esta em andamento.");
            return false;
        }
        if (!salaAberta) {
            solicitante.enviar(Protocolo.ERRO + "Nenhuma sala aberta neste servidor. Crie uma sala primeiro.");
            return false;
        }
        if (!gerenciador.adicionar(solicitante)) {
            solicitante.enviar(Protocolo.ERRO + "Mesa cheia! Maximo de " + Protocolo.MAXIMO + " jogadores.");
            return false;
        }
        registrarLog("[SALA] Jogador conectou na sala (" + gerenciador.getQuantidade() + "/" + Protocolo.MAXIMO + ")");
        return true;
    }

    public synchronized boolean entrarOuCriarSalaLegado(ClienteHandler solicitante) {
        if (salaAberta) {
            return processarEntrarSala(solicitante);
        }
        return processarCriarSala(solicitante);
    }

    private void recusarConexao(Socket socket, String motivo) {
        try {
            PrintWriter recusa = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
            recusa.println(Protocolo.ERRO + motivo);
            socket.close();
        } catch (IOException ignored) {}
    }

    public synchronized void parar() {
        rodando = false;
        salaAberta = false;
        rodadaEmAndamento = false;
        hostHandler = null;
        jogo = null;
        votosRevanche.clear();
        gerenciador.broadcastTodos(Protocolo.SALA_ENCERRADA + "O servidor dedicado foi encerrado.");
        gerenciador.fecharTodos();
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ignored) {}
        registrarLog("[SERVIDOR] Servidor encerrado.");
    }

    public synchronized void atualizarLobby() {
        if (rodadaEmAndamento) return;

        EstadoLobby lobby = new EstadoLobby();
        lobby.setMaximo(Protocolo.MAXIMO);
        lobby.setHostNome(hostHandler != null ? hostHandler.getNomeJogador() : "");

        List<ClienteHandler> lista = gerenciador.getClientes();
        synchronized (lista) {
            for (ClienteHandler c : lista) {
                if (c.getUsuario() != null) {
                    lobby.getNomes().add(c.getNomeJogador());
                    lobby.getApostas().add(c.getAposta());
                }
            }
        }

        lobby.setQuantidade(lobby.getNomes().size());
        lobby.setPodeIniciar(lobby.getQuantidade() >= Protocolo.MINIMO && gerenciador.todosApostaram());

        gerenciador.broadcastTodos(Protocolo.LOBBY + gson.toJson(lobby));
    }

    public synchronized void processarIniciar(ClienteHandler solicitante) {
        if (rodadaEmAndamento) {
            solicitante.enviar(Protocolo.ERRO + "A rodada ja esta em andamento.");
            return;
        }

        if (hostHandler != null && solicitante != hostHandler) {
            solicitante.enviar(Protocolo.ERRO + "Apenas o host pode iniciar a partida.");
            return;
        }

        if (gerenciador.getQuantidade() < Protocolo.MINIMO) {
            solicitante.enviar(Protocolo.ERRO + "Minimo de " + Protocolo.MINIMO + " jogadores para iniciar.");
            return;
        }

        if (!gerenciador.todosApostaram()) {
            solicitante.enviar(Protocolo.ERRO + "Todos os jogadores precisam definir suas apostas.");
            return;
        }

        iniciarRodada(true);
    }

    private synchronized void iniciarRodada(boolean primeiraRodada) {
        List<ClienteHandler> lista = gerenciador.getClientes();
        int qtd;
        synchronized (lista) {
            qtd = lista.size();
            for (ClienteHandler c : lista) {
                c.resetarRodada();
            }
        }

        if (qtd < Protocolo.MINIMO) {
            rodadaEmAndamento = false;
            return;
        }

        this.rodadaEmAndamento = true;
        this.votosRevanche.clear();
        this.jogo = new JogoMultiplayer(qtd);
        this.jogo.iniciar();

        gerenciador.broadcastTodos(Protocolo.INFO + "Rodada iniciada com " + qtd + " jogadores!");

        if (primeiraRodada) {
            enviarEstadoParaTodos(Protocolo.INICIO_JOGO);
            if (jogo.isFim()) {
                finalizarRodada();
            }
        } else {
            if (jogo.isFim()) {
                finalizarRodada();
            } else {
                enviarEstadoParaTodos(Protocolo.ESTADO);
            }
        }
    }

    public synchronized void processarPuxar(ClienteHandler jogador) {
        if (!rodadaEmAndamento || jogo == null) {
            jogador.enviar(Protocolo.ERRO + "Nenhuma rodada em andamento.");
            return;
        }

        List<ClienteHandler> lista = gerenciador.getClientes();
        int idx;
        synchronized (lista) {
            idx = lista.indexOf(jogador);
        }

        if (idx == -1 || !jogo.compra(idx)) {
            jogador.enviar(Protocolo.ERRO + "Nao e sua vez de jogar!");
            return;
        }

        if (jogo.isFim()) {
            finalizarRodada();
        } else {
            enviarEstadoParaTodos(Protocolo.ESTADO);
        }
    }

    public synchronized void processarFicar(ClienteHandler jogador) {
        if (!rodadaEmAndamento || jogo == null) {
            jogador.enviar(Protocolo.ERRO + "Nenhuma rodada em andamento.");
            return;
        }

        List<ClienteHandler> lista = gerenciador.getClientes();
        int idx;
        synchronized (lista) {
            idx = lista.indexOf(jogador);
        }

        if (idx == -1 || !jogo.ficar(idx)) {
            jogador.enviar(Protocolo.ERRO + "Nao e sua vez de jogar!");
            return;
        }

        if (jogo.isFim()) {
            finalizarRodada();
        } else {
            enviarEstadoParaTodos(Protocolo.ESTADO);
        }
    }

    public synchronized void processarRevanche(ClienteHandler jogador) {
        if (jogo == null || !jogo.isFim()) {
            jogador.enviar(Protocolo.ERRO + "A rodada atual ainda nao terminou.");
            return;
        }

        votosRevanche.add(jogador);
        int votos = votosRevanche.size();
        int total = gerenciador.getQuantidade();

        gerenciador.broadcastTodos(Protocolo.REVANCHE_CONTAGEM + votos + ":" + total);

        if (votos >= total && total >= Protocolo.MINIMO) {
            iniciarRodada(false);
        }
    }

    public synchronized void tratarDesconexao(ClienteHandler jogador) {
        votosRevanche.remove(jogador);

        List<ClienteHandler> lista = gerenciador.getClientes();
        boolean mudouHost = false;
        synchronized (lista) {
            if (jogador == hostHandler) {
                hostHandler = lista.isEmpty() ? null : lista.get(0);
                mudouHost = (hostHandler != null);
            }
        }

        int restantes = gerenciador.getQuantidade();
        if (restantes == 0) {
            salaAberta = false;
            rodadaEmAndamento = false;
            jogo = null;
            hostHandler = null;
            votosRevanche.clear();
            registrarLog("[SALA] Todos sairam. Sala fechada e servidor pronto para nova sala.");
            return;
        }

        if (!rodadaEmAndamento) {
            if (mudouHost) {
                registrarLog("[SALA] Host saiu. Novo host: " + hostHandler.getNomeJogador());
                gerenciador.broadcastTodos(Protocolo.INFO + "Novo host da sala: " + hostHandler.getNomeJogador());
            }
            atualizarLobby();
            return;
        }

        if (restantes < Protocolo.MINIMO || jogo == null || !jogo.isFim()) {
            rodadaEmAndamento = false;
            salaAberta = false;
            jogo = null;
            hostHandler = null;
            votosRevanche.clear();
            gerenciador.broadcastTodos(Protocolo.SALA_ENCERRADA
                    + jogador.getNomeJogador() + " desconectou durante a partida.");
            gerenciador.fecharTodos();
            registrarLog("[SALA] Partida encerrada por desconexao de " + jogador.getNomeJogador() + ". Servidor pronto para nova sala.");
            return;
        }

        // desconectou durante votacao de revanche
        int votos = votosRevanche.size();
        gerenciador.broadcastTodos(Protocolo.REVANCHE_CONTAGEM + votos + ":" + restantes);
        if (votos >= restantes) {
            iniciarRodada(false);
        }
    }

    private synchronized void finalizarRodada() {
        List<ClienteHandler> lista = gerenciador.getClientes();
        String dataHoraAtual = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        Central central = carregarCentralAtualizada();
        List<Usuario> participantesAtualizados = new ArrayList<>();
        int maiorAposta = 0;

        synchronized (lista) {
            for (ClienteHandler c : lista) {
                Usuario u = c.getUsuario();
                if (u == null) continue;

                Usuario persistido = central.buscarPorId(u.getId());
                if (persistido == null) {
                    persistido = central.buscarPorNome(u.getNome());
                }
                if (persistido == null) {
                    persistido = u;
                    central.adicionarUsuario(persistido);
                }
                c.setUsuario(persistido);
                participantesAtualizados.add(persistido);

                if (c.getAposta() > maiorAposta) {
                    maiorAposta = c.getAposta();
                }
            }

            this.codigoSincronizacaoAtual = UUID.randomUUID().toString();
            this.dataHoraAtualRodada = dataHoraAtual;
            this.maiorApostaAtual = maiorAposta;

            PartidaMultiplayer partidaMulti = new PartidaMultiplayer(
                    central.getProximoIdPartidaMultiplayer(),
                    dataHoraAtual,
                    maiorAposta,
                    participantesAtualizados
            );
            partidaMulti.setCodigoSincronizacao(codigoSincronizacaoAtual);

            int qtd = Math.min(jogo.getQtdJogadores(), lista.size());
            for (int i = 0; i < qtd; i++) {
                ClienteHandler c = lista.get(i);
                Usuario u = c.getUsuario();
                if (u == null) continue;

                int pontosJogador = jogo.getMao(i).totalDePontosAtual();
                int aposta = c.getAposta();
                String resTexto = jogo.resultado(i);

                Resultado resultado;
                int variacaoFichas;

                if (resTexto.equalsIgnoreCase("Você Ganhou!")) {
                    resultado = Resultado.VITORIA;
                    variacaoFichas = aposta;
                    u.adicionarFichas(aposta);
                    partidaMulti.adicionarVencedor(u.getId());
                } else if (resTexto.equalsIgnoreCase("Empate")) {
                    resultado = Resultado.EMPATE;
                    variacaoFichas = 0;
                } else {
                    resultado = Resultado.DERROTA;
                    int perdaReal = Math.min(aposta, Math.max(0, u.getFichas()));
                    variacaoFichas = -perdaReal;
                    if (perdaReal > 0) {
                        u.removerFichas(perdaReal);
                    }
                }

                u.registrar(resultado);
                partidaMulti.registrarPontuacao(u.getId(), pontosJogador);

                Partida partidaSolo = new Partida(
                        central.getProximoIdPartida(), u.getId(), u.getNome(), dataHoraAtual,
                        aposta, pontosJogador, 0, resultado, variacaoFichas
                );

                String sinal = variacaoFichas >= 0 ? "+" : "";
                c.enviar(Protocolo.RESULTADO + resultado.name() + ":" + sinal + variacaoFichas);
                c.enviar(Protocolo.INFO + partidaSolo.toString());
            }

            central.adicionarPartidaMultiplayer(partidaMulti);
            salvarCentral(central);
            registrarLog("[MULTIPLAYER] " + partidaMulti.toString());
        }

        enviarEstadoParaTodos(Protocolo.ESTADO);
    }

    private void enviarEstadoParaTodos(String prefixo) {
        if (jogo == null) return;
        List<ClienteHandler> lista = gerenciador.getClientes();
        synchronized (lista) {
            int qtd = Math.min(jogo.getQtdJogadores(), lista.size());
            for (int dest = 0; dest < qtd; dest++) {
                EstadoMesa estado = montarEstadoPara(dest, qtd, lista);
                lista.get(dest).enviar(prefixo + gson.toJson(estado));
            }
        }
    }

    private EstadoMesa montarEstadoPara(int meuIndice, int qtd, List<ClienteHandler> lista) {
        EstadoMesa estado = new EstadoMesa();
        estado.setQtdJogadores(qtd);
        estado.setMeuIndice(meuIndice);
        estado.setVez(jogo.getVez());
        estado.setFim(jogo.isFim());
        estado.setVotosRevanche(votosRevanche.size());
        estado.setTotalJogadoresRevanche(qtd);
        if (jogo.isFim()) {
            estado.setCodigoSincronizacao(codigoSincronizacaoAtual);
            estado.setDataHora(dataHoraAtualRodada);
            estado.setMaiorAposta(maiorApostaAtual);
        }

        for (int i = 0; i < qtd; i++) {
            ClienteHandler c = lista.get(i);
            Usuario u = c.getUsuario();
            Mao mao = jogo.getMao(i);

            JogadorEstado je = new JogadorEstado();
            je.setId(u != null ? u.getId() : i + 1);
            je.setNome(c.getNomeJogador());
            je.setFichas(u != null ? u.getFichas() : 0);
            je.setAposta(c.getAposta());
            je.setPontos(mao.totalDePontosAtual());
            je.setParou(jogo.isFim() || jogo.isParou(i));

            if (jogo.isFim()) {
                je.setResultadoTexto(jogo.resultado(i));
            }

            for (int k = 0; k < mao.getQtdCartas(); k++) {
                Carta carta = mao.getCarta(k);
                // esconde a carta virada dos adversarios enquanto a rodada rola
                if (!jogo.isFim() && i != meuIndice && k == 0) {
                    je.getCartas().add(null);
                } else {
                    je.getCartas().add(carta);
                }
            }

            estado.getJogadores().add(je);
        }

        return estado;
    }
}
