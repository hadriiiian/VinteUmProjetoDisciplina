package gui;

import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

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
    private final Usuario usuario;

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
                sincronizarUsuarioLocal(meuEstado);
            }
        }

        painelBotoes.revalidate();
        painelBotoes.repaint();
        aoRenderizar.run();
    }

    private void sincronizarUsuarioLocal(JogadorEstado meuEstado) {
        if (usuario == null || meuEstado == null) return;

        int saldoServidor = meuEstado.getFichas();
        int saldoLocal = usuario.getFichas();
        if (saldoServidor > saldoLocal) {
            usuario.adicionarFichas(saldoServidor - saldoLocal);
        } else if (saldoServidor < saldoLocal) {
            usuario.removerFichas(saldoLocal - saldoServidor);
        }

        String res = meuEstado.getResultadoTexto();
        if (res != null) {
            if (res.equalsIgnoreCase("Você Ganhou!")) {
                usuario.registrar(Resultado.VITORIA);
            } else if (res.equalsIgnoreCase("Empate")) {
                usuario.registrar(Resultado.EMPATE);
            } else {
                usuario.registrar(Resultado.DERROTA);
            }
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
