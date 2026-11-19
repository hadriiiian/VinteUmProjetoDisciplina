package rede;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import dados.Persistencia;
import modelo.Baralho;
import modelo.Carta;
import modelo.Central;
import modelo.Mao;
import modelo.Partida;
import modelo.PartidaMultiplayer;
import modelo.Resultado;
import modelo.Usuario;

public class Servidor {

    public static final int PONTO_MINIMO_CROUPIER = 17;
    public static final String NOME_MESA = "Mesa Oficial VinteUm";

    private final GerenciadorClientes gerenciador = new GerenciadorClientes();
    private final Persistencia persistencia = new Persistencia();
    private final Central central;

    private Baralho baralho;
    private Mao maoCroupier;
    private boolean rodadaEmAndamento = false;
    private int turnoJogadorIndex = 0;

    public Servidor() {
        Central c = persistencia.carregarCentral();
        this.central = (c != null) ? c : new Central();
    }

    public Central getCentral() {
        return central;
    }

    public synchronized void salvarDados() {
        persistencia.salvarCentral(central);
    }

    public static void main(String[] args) {
        new Servidor().iniciar();
    }

    public boolean isRodadaEmAndamento() {
        return rodadaEmAndamento;
    }

    public void iniciar() {
        try (ServerSocket server = new ServerSocket(Protocolo.PORTA)) {
            System.out.println("==================================================");
            System.out.printf(" Servidor VinteUm inicializado na porta %d%n", Protocolo.PORTA);
            System.out.printf(" Mesa: %s (Croupier para em %d pts)%n",
                    NOME_MESA, PONTO_MINIMO_CROUPIER);
            System.out.printf(" Suporta: %d a %d jogadores simultaneos%n",
                    Protocolo.MINIMO, Protocolo.MAXIMO);
            System.out.println("==================================================");

            while (true) {
                Socket socket = server.accept();

                ClienteHandler handler = new ClienteHandler(socket, gerenciador, this);

                if (!gerenciador.adicionar(handler)) {
                    PrintWriter recusa = new PrintWriter(
                            new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
                    recusa.println(Protocolo.ERRO + "Mesa cheia! Maximo de "
                            + Protocolo.MAXIMO + " jogadores.");
                    socket.close();
                    continue;
                }

                new Thread(handler).start();

                System.out.printf("[+] Conexao aceita: %s | Total na mesa: %d/%d%n",
                        socket.getRemoteSocketAddress(),
                        gerenciador.getQuantidade(),
                        Protocolo.MAXIMO);
            }

        } catch (IOException e) {
            System.err.println("Erro no servidor: " + e.getMessage());
        }
    }

    public synchronized void verificarInicioRodada() {
        if (rodadaEmAndamento) return;

        int totalConectados = gerenciador.getQuantidade();
        if (totalConectados < Protocolo.MINIMO) {
            gerenciador.broadcastTodos(Protocolo.INFO + "Aguardando mais jogadores... ("
                    + totalConectados + "/" + Protocolo.MINIMO + " minimo)");
            return;
        }

        if (gerenciador.todosApostaram()) {
            iniciarRodada();
        } else {
            gerenciador.broadcastTodos(Protocolo.INFO + "Aguardando todos os jogadores apostarem...");
        }
    }

    private synchronized void iniciarRodada() {
        this.rodadaEmAndamento = true;
        this.baralho = new Baralho();
        this.maoCroupier = new Mao();

        gerenciador.broadcastTodos(Protocolo.INFO + "========================================");
        gerenciador.broadcastTodos(Protocolo.INFO + "         RODADA INICIADA!               ");
        gerenciador.broadcastTodos(Protocolo.INFO + "========================================");

        List<ClienteHandler> lista = gerenciador.getClientes();

        synchronized (lista) {
            for (int rodada = 1; rodada <= 2; rodada++) {
                for (ClienteHandler c : lista) {
                    Carta carta = baralho.puxarCarta();
                    c.receberCarta(carta);
                }
            }
        }

        Carta cartaAberta = baralho.puxarCarta();
        Carta cartaOculta = baralho.puxarCarta();
        maoCroupier.addCartas(cartaAberta);
        maoCroupier.addCartas(cartaOculta);

        gerenciador.broadcastTodos(Protocolo.CROUPIER + cartaAberta.toString());
        gerenciador.broadcastTodos(Protocolo.INFO + "Carta visivel do Croupier: " + cartaAberta.toString());

        turnoJogadorIndex = 0;
        notificarVezDoJogador();
    }

    private synchronized void notificarVezDoJogador() {
        List<ClienteHandler> lista = gerenciador.getClientes();
        synchronized (lista) {
            while (turnoJogadorIndex < lista.size()) {
                ClienteHandler atual = lista.get(turnoJogadorIndex);

                // blackjack natural ou estouro pula vez
                if (atual.getMao().totalDePontosAtual() >= 21) {
                    atual.setFinalizado(true);
                    turnoJogadorIndex++;
                    continue;
                }

                if (!atual.isFinalizado()) {
                    gerenciador.broadcastTodos(Protocolo.VEZ + atual.getNomeJogador());
                    atual.enviar(Protocolo.INFO + ">>> E SUA VEZ! Digite PUXAR ou FICAR <<<");
                    gerenciador.broadcast(Protocolo.INFO + "Vez de " + atual.getNomeJogador() + ". Aguarde...", atual);
                    return;
                }
                turnoJogadorIndex++;
            }
        }

        turnoCroupier();
    }

    public synchronized void processarPuxar(ClienteHandler jogador) {
        if (!rodadaEmAndamento) {
            jogador.enviar(Protocolo.ERRO + "Nenhuma rodada em andamento.");
            return;
        }

        List<ClienteHandler> lista = gerenciador.getClientes();
        synchronized (lista) {
            if (turnoJogadorIndex >= lista.size() || lista.get(turnoJogadorIndex) != jogador) {
                jogador.enviar(Protocolo.ERRO + "Nao e sua vez de jogar!");
                return;
            }
        }

        Carta carta = baralho.puxarCarta();
        if (carta != null) {
            jogador.receberCarta(carta);
            gerenciador.broadcast(Protocolo.INFO + jogador.getNomeJogador()
                    + " puxou uma carta (" + jogador.getMao().totalDePontosAtual() + " pts)", jogador);
        }

        int pontos = jogador.getMao().totalDePontosAtual();
        if (pontos > 21) {
            jogador.setFinalizado(true);
            jogador.enviar(Protocolo.INFO + "Voce ESTOUROU com " + pontos + " pontos!");
            gerenciador.broadcastTodos(Protocolo.INFO + jogador.getNomeJogador() + " ESTOUROU!");
            turnoJogadorIndex++;
            notificarVezDoJogador();
        } else if (pontos == 21) {
            jogador.setFinalizado(true);
            jogador.enviar(Protocolo.INFO + "21 pontos cravados!");
            turnoJogadorIndex++;
            notificarVezDoJogador();
        }
    }

    public synchronized void processarFicar(ClienteHandler jogador) {
        if (!rodadaEmAndamento) {
            jogador.enviar(Protocolo.ERRO + "Nenhuma rodada em andamento.");
            return;
        }

        List<ClienteHandler> lista = gerenciador.getClientes();
        synchronized (lista) {
            if (turnoJogadorIndex >= lista.size() || lista.get(turnoJogadorIndex) != jogador) {
                jogador.enviar(Protocolo.ERRO + "Nao e sua vez de jogar!");
                return;
            }
        }

        jogador.setFinalizado(true);
        jogador.enviar(Protocolo.INFO + "Voce parou com " + jogador.getMao().totalDePontosAtual() + " pontos.");
        gerenciador.broadcastTodos(Protocolo.INFO + jogador.getNomeJogador() + " FICOU com "
                + jogador.getMao().totalDePontosAtual() + " pontos.");

        turnoJogadorIndex++;
        notificarVezDoJogador();
    }

    public synchronized void tratarDesconexao(ClienteHandler jogador) {
        if (rodadaEmAndamento) {
            List<ClienteHandler> lista = gerenciador.getClientes();
            synchronized (lista) {
                if (lista.isEmpty() || gerenciador.todosFinalizaram()) {
                    turnoCroupier();
                } else if (turnoJogadorIndex < lista.size() && lista.get(turnoJogadorIndex) == jogador) {
                    notificarVezDoJogador();
                }
            }
        }
    }

    private synchronized void turnoCroupier() {
        gerenciador.broadcastTodos(Protocolo.INFO + "----------------------------------------");
        gerenciador.broadcastTodos(Protocolo.INFO + "           TURNO DO CROUPIER            ");
        gerenciador.broadcastTodos(Protocolo.INFO + "----------------------------------------");

        gerenciador.broadcastTodos(Protocolo.INFO + "Croupier revela mao: " + maoCroupier.toString());

        while (maoCroupier.totalDePontosAtual() < PONTO_MINIMO_CROUPIER) {
            Carta carta = baralho.puxarCarta();
            if (carta == null) break;
            maoCroupier.addCartas(carta);
            gerenciador.broadcastTodos(Protocolo.INFO + "Croupier puxou: " + carta.toString());
        }

        int pontosCroupier = maoCroupier.totalDePontosAtual();
        gerenciador.broadcastTodos(Protocolo.INFO + "Croupier encerrou com: " + pontosCroupier + " pontos");

        if (pontosCroupier > 21) {
            gerenciador.broadcastTodos(Protocolo.INFO + "O CROUPIER ESTOUROU!");
        }

        finalizarRodada(pontosCroupier);
    }

    private synchronized void finalizarRodada(int pontosCroupier) {
        gerenciador.broadcastTodos(Protocolo.INFO + "========================================");
        gerenciador.broadcastTodos(Protocolo.INFO + "          RESULTADOS DA RODADA          ");
        gerenciador.broadcastTodos(Protocolo.INFO + "========================================");

        List<ClienteHandler> lista = gerenciador.getClientes();
        String dataHoraAtual = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        List<Usuario> jogadoresPartida = new ArrayList<>();
        int maiorAposta = 0;

        synchronized (lista) {
            for (ClienteHandler c : lista) {
                if (c.getUsuario() != null) {
                    jogadoresPartida.add(c.getUsuario());
                    if (c.getAposta() > maiorAposta) {
                        maiorAposta = c.getAposta();
                    }
                }
            }
        }

        PartidaMultiplayer partidaMulti = new PartidaMultiplayer(
                central.getProximoIdPartidaMultiplayer(),
                dataHoraAtual,
                maiorAposta,
                jogadoresPartida
        );

        synchronized (lista) {
            for (ClienteHandler c : lista) {
                Usuario u = c.getUsuario();
                if (u == null) continue;

                int pontosJogador = c.getMao().totalDePontosAtual();
                int aposta = c.getAposta();

                Resultado resultado;
                int variacaoFichas;

                if (pontosJogador > 21) {
                    resultado = Resultado.DERROTA;
                    variacaoFichas = -aposta;
                } else if (pontosCroupier > 21) {
                    resultado = Resultado.VITORIA;
                    variacaoFichas = aposta;
                } else if (pontosJogador > pontosCroupier) {
                    resultado = Resultado.VITORIA;
                    variacaoFichas = aposta;
                } else if (pontosJogador < pontosCroupier) {
                    resultado = Resultado.DERROTA;
                    variacaoFichas = -aposta;
                } else {
                    resultado = Resultado.EMPATE;
                    variacaoFichas = 0;
                }

                if (resultado == Resultado.VITORIA) {
                    u.adicionarFichas(aposta * 2);
                    partidaMulti.adicionarVencedor(u.getId());
                } else if (resultado == Resultado.EMPATE) {
                    u.adicionarFichas(aposta);
                }

                u.registrar(resultado);
                partidaMulti.registrarPontuacao(u.getId(), pontosJogador);

                Partida partida = new Partida(
                        central.getProximoIdPartida(), u.getId(), u.getNome(), dataHoraAtual,
                        aposta, pontosJogador, pontosCroupier,
                        resultado, variacaoFichas
                );
                central.adicionarPartida(partida);

                String sinal = variacaoFichas >= 0 ? "+" : "";
                c.enviar(Protocolo.RESULTADO + resultado.name() + ":" + sinal + variacaoFichas);
                c.enviar(Protocolo.INFO + String.format("Seus pts: %d | Croupier: %d | Fichas: %d",
                        pontosJogador, pontosCroupier, u.getFichas()));
                c.enviar(Protocolo.INFO + partida.toString());

                System.out.println("[REGISTRO] " + partida.toString());

                c.resetarRodada();
            }
        }

        central.adicionarPartidaMultiplayer(partidaMulti);
        salvarDados();
        System.out.println("[MULTIPLAYER] " + partidaMulti.toString());

        this.rodadaEmAndamento = false;
        this.turnoJogadorIndex = 0;

        gerenciador.broadcastTodos(Protocolo.INFO + "========================================");
        gerenciador.broadcastTodos(Protocolo.INFO + "Facam suas apostas para a proxima rodada!");
        gerenciador.broadcastTodos(Protocolo.INFO + "Comando: " + Protocolo.APOSTAR + "<valor>");
    }
}
