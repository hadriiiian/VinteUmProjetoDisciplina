package gui;

import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import dados.Persistencia;
import logica.Sessao;
import modelo.Central;
import modelo.PartidaMultiplayer;
import modelo.Resultado;
import modelo.Usuario;
import rede.ClienteRede;
import rede.ClienteRede.OuvinteRede;
import rede.EstadoMesa;
import rede.EstadoMesa.JogadorEstado;
import rede.Servidor;

public class ControladorJogoRede implements OuvinteRede {

    private final JFrame janela;
    private final ClienteRede cliente;
    private final Servidor servidorHost;
    private Usuario usuario;
    private final Persistencia persistencia = new Persistencia();

    private final JButton botaoPuxar;
    private final JButton botaoFicar;
    private final JButton botaoRevanche;
    private final JPanel painelBotoes;
    private final JLabel lblResultado;
    private final Runnable aoRenderizar;

    private EstadoMesa estadoAtual;
    private boolean jaVoteiRevanche;
    private boolean fimProcessado;
    private boolean saindo;

    public ControladorJogoRede(JFrame janela, ClienteRede cliente, Servidor servidorHost,
                               Usuario usuario, EstadoMesa estadoInicial,
                               JButton botaoPuxar, JButton botaoFicar, JButton botaoRevanche,
                               JPanel painelBotoes, JLabel lblResultado, Runnable aoRenderizar) {
        this.janela = janela;
        this.cliente = cliente;
        this.servidorHost = servidorHost;
        this.usuario = usuario;
        this.estadoAtual = estadoInicial;
        this.botaoPuxar = botaoPuxar;
        this.botaoFicar = botaoFicar;
        this.botaoRevanche = botaoRevanche;
        this.painelBotoes = painelBotoes;
        this.lblResultado = lblResultado;
        this.aoRenderizar = aoRenderizar;

        this.cliente.setOuvinte(this);
    }

    public void iniciar() {
        if (estadoAtual != null) {
            aplicarEstado(estadoAtual);
        }
    }

    public EstadoMesa getEstadoAtual() {
        return estadoAtual;
    }

    public void puxar() {
        if (estadoAtual != null && !estadoAtual.isFim()
                && estadoAtual.getVez() == estadoAtual.getMeuIndice()) {
            botaoPuxar.setEnabled(false);
            botaoFicar.setEnabled(false);
            cliente.enviarPuxar();
        }
    }

    public void ficar() {
        if (estadoAtual != null && !estadoAtual.isFim()
                && estadoAtual.getVez() == estadoAtual.getMeuIndice()) {
            botaoPuxar.setEnabled(false);
            botaoFicar.setEnabled(false);
            cliente.enviarFicar();
        }
    }

    public void revanche() {
        if (estadoAtual != null && estadoAtual.isFim() && !jaVoteiRevanche) {
            jaVoteiRevanche = true;
            botaoRevanche.setEnabled(false);
            cliente.enviarRevanche();
        }
    }

    public void sairParaMenu() {
        if (saindo) return;
        saindo = true;
        cliente.desconectar();
        if (servidorHost != null) {
            servidorHost.parar();
        }
        janela.dispose();
        new TelaModosDeJogo(usuario).setVisible(true);
    }

    public static JLabel criarEtiquetaMesa(String texto, int x, int y, int w, int h,
                                           int tamanhoFonte, java.awt.Color cor) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(new Font("Henny Penny", Font.PLAIN, tamanhoFonte));
        l.setForeground(cor);
        l.setBounds(x, y, w, h);
        return l;
    }

    public String textoJogador(int indiceReal, boolean souEu) {
        if (estadoAtual == null || indiceReal < 0 || indiceReal >= estadoAtual.getJogadores().size()) {
            return "";
        }
        JogadorEstado j = estadoAtual.getJogadores().get(indiceReal);
        StringBuilder sb = new StringBuilder();
        sb.append(j.getNome());
        if (souEu) {
            sb.append(" (Você)");
        }
        if (estadoAtual.isFim()) {
            sb.append(" — ").append(j.getPontos()).append(" pts");
        } else if (estadoAtual.getVez() == indiceReal) {
            sb.append(" [Jogando]");
        } else if (j.isParou()) {
            sb.append(" [Parou]");
        }
        return sb.toString();
    }

    public String textoStatusTurno() {
        if (estadoAtual == null) return "";
        if (estadoAtual.isFim()) {
            JogadorEstado eu = estadoAtual.getJogadores().get(estadoAtual.getMeuIndice());
            return "Saldo atual: " + eu.getFichas() + " fichas | Aposta: " + eu.getAposta();
        }
        if (estadoAtual.getVez() == estadoAtual.getMeuIndice()) {
            return "Sua vez! Escolha Puxar ou Ficar";
        }
        JogadorEstado jogadorVez = estadoAtual.getJogadores().get(estadoAtual.getVez());
        return "Vez de " + jogadorVez.getNome() + "...";
    }

    private void aplicarEstado(EstadoMesa estado) {
        this.estadoAtual = estado;

        if (!estado.isFim()) {
            fimProcessado = false;
            jaVoteiRevanche = false;
            lblResultado.setText("");
            botaoRevanche.setText("Revanche");
            botaoRevanche.setEnabled(false);

            boolean minhaVez = (estado.getVez() == estado.getMeuIndice());
            botaoPuxar.setEnabled(minhaVez);
            botaoFicar.setEnabled(minhaVez);
        } else {
            botaoPuxar.setEnabled(false);
            botaoFicar.setEnabled(false);
            botaoRevanche.setEnabled(!jaVoteiRevanche);

            if (estado.getVotosRevanche() > 0) {
                botaoRevanche.setText("Revanche (" + estado.getVotosRevanche()
                        + "/" + estado.getTotalJogadoresRevanche() + ")");
            } else {
                botaoRevanche.setText("Revanche");
            }

            JogadorEstado meuEstado = estado.getJogadores().get(estado.getMeuIndice());
            if (meuEstado.getResultadoTexto() != null) {
                lblResultado.setText(meuEstado.getResultadoTexto());
            }

            if (!fimProcessado) {
                fimProcessado = true;
                sincronizarUsuarioLocal(estado, meuEstado);
            }
        }

        painelBotoes.revalidate();
        painelBotoes.repaint();
        aoRenderizar.run();
    }

    private void sincronizarUsuarioLocal(EstadoMesa estado, JogadorEstado meuEstado) {
        if (estado == null || meuEstado == null) return;

        Central central = persistencia.carregarCentral();
        String codigoSync = estado.getCodigoSincronizacao();

        boolean jaRegistradaLocalmente = false;
        if (codigoSync != null && !codigoSync.isBlank()) {
            for (PartidaMultiplayer pm : central.getPartidasMultiplayer()) {
                if (pm != null && codigoSync.equals(pm.getCodigoSincronizacao())) {
                    jaRegistradaLocalmente = true;
                    break;
                }
            }
        }

        if (jaRegistradaLocalmente) {
            // Cliente compartilha o mesmo central.json do servidor dedicado: apenas atualiza o objeto em memoria
            if (usuario != null) {
                Usuario atualizado = central.buscarPorId(usuario.getId());
                if (atualizado == null && usuario.getNome() != null) {
                    atualizado = central.buscarPorNome(usuario.getNome());
                }
                if (atualizado != null) {
                    this.usuario = atualizado;
                    Sessao.entrar(atualizado);
                }
            }
            return;
        }

        List<JogadorEstado> jogadoresEstado = estado.getJogadores();
        if (jogadoresEstado == null || jogadoresEstado.isEmpty()) {
            return;
        }

        List<Usuario> participantesLocais = new ArrayList<>();
        int maiorAposta = estado.getMaiorAposta();

        for (int i = 0; i < jogadoresEstado.size(); i++) {
            JogadorEstado je = jogadoresEstado.get(i);
            Usuario local = null;

            if (i == estado.getMeuIndice() && usuario != null) {
                local = central.buscarPorId(usuario.getId());
                if (local == null && usuario.getNome() != null) {
                    local = central.buscarPorNome(usuario.getNome());
                }
            }
            if (local == null && je.getNome() != null) {
                local = central.buscarPorNome(je.getNome());
            }
            if (local == null) {
                String nome = (je.getNome() != null && !je.getNome().isBlank()) ? je.getNome() : ("Jogador" + (i + 1));
                String email = nome.toLowerCase().replaceAll("\\s+", "") + "@vinteum.com";
                local = new Usuario(
                        central.getProximoIdUsuario(),
                        nome,
                        email,
                        0, 0, 0,
                        Math.max(0, je.getFichas()),
                        LocalDate.now().toString(),
                        ""
                );
                central.adicionarUsuario(local);
            }

            if (je.getAposta() > maiorAposta) {
                maiorAposta = je.getAposta();
            }
            participantesLocais.add(local);
        }

        String dataHora = (estado.getDataHora() != null && !estado.getDataHora().isBlank())
                ? estado.getDataHora()
                : LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        PartidaMultiplayer partidaLocal = new PartidaMultiplayer(
                central.getProximoIdPartidaMultiplayer(),
                dataHora,
                maiorAposta,
                participantesLocais
        );
        partidaLocal.setCodigoSincronizacao(codigoSync);

        for (int i = 0; i < jogadoresEstado.size(); i++) {
            JogadorEstado je = jogadoresEstado.get(i);
            Usuario local = participantesLocais.get(i);

            int saldoServidor = Math.max(0, je.getFichas());
            int saldoAtual = local.getFichas();
            if (saldoServidor > saldoAtual) {
                local.adicionarFichas(saldoServidor - saldoAtual);
            } else if (saldoServidor < saldoAtual) {
                local.removerFichas(saldoAtual - saldoServidor);
            }

            String res = je.getResultadoTexto();
            if (res != null) {
                if (res.equalsIgnoreCase("Você Ganhou!")) {
                    local.registrar(Resultado.VITORIA);
                    partidaLocal.adicionarVencedor(local.getId());
                } else if (res.equalsIgnoreCase("Empate")) {
                    local.registrar(Resultado.EMPATE);
                } else {
                    local.registrar(Resultado.DERROTA);
                }
            }

            partidaLocal.registrarPontuacao(local.getId(), je.getPontos());
        }

        central.adicionarPartidaMultiplayer(partidaLocal);
        persistencia.salvarCentral(central);

        if (estado.getMeuIndice() >= 0 && estado.getMeuIndice() < participantesLocais.size()) {
            Usuario meuAtualizado = participantesLocais.get(estado.getMeuIndice());
            this.usuario = meuAtualizado;
            Sessao.entrar(meuAtualizado);
        }
    }

    @Override
    public void aoAtualizarEstado(EstadoMesa estado) {
        aplicarEstado(estado);
    }

    @Override
    public void aoAtualizarRevanche(int votos, int total) {
        if (estadoAtual != null) {
            estadoAtual.setVotosRevanche(votos);
            estadoAtual.setTotalJogadoresRevanche(total);
        }
        botaoRevanche.setText("Revanche (" + votos + "/" + total + ")");
        botaoRevanche.setEnabled(!jaVoteiRevanche);
        painelBotoes.revalidate();
        painelBotoes.repaint();
    }

    @Override
    public void aoReceberErro(String msg) {
        JOptionPane.showMessageDialog(janela, msg, "Atenção", JOptionPane.WARNING_MESSAGE);
        if (estadoAtual != null && !estadoAtual.isFim()) {
            boolean minhaVez = (estadoAtual.getVez() == estadoAtual.getMeuIndice());
            botaoPuxar.setEnabled(minhaVez);
            botaoFicar.setEnabled(minhaVez);
        }
    }

    @Override
    public void aoEncerrarSala(String motivo) {
        if (saindo) return;
        saindo = true;
        JOptionPane.showMessageDialog(janela, motivo, "Sala encerrada", JOptionPane.INFORMATION_MESSAGE);
        cliente.desconectar();
        if (servidorHost != null) {
            servidorHost.parar();
        }
        janela.dispose();
        new TelaModosDeJogo(usuario).setVisible(true);
    }

    @Override
    public void aoDesconectar(String motivo) {
        if (saindo) return;
        saindo = true;
        JOptionPane.showMessageDialog(janela, motivo, "Desconectado", JOptionPane.WARNING_MESSAGE);
        if (servidorHost != null) {
            servidorHost.parar();
        }
        janela.dispose();
        new TelaModosDeJogo(usuario).setVisible(true);
    }
}
