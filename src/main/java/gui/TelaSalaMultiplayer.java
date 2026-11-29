package gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.net.InetAddress;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import logica.AuthService;
import modelo.Usuario;
import rede.ClienteRede;
import rede.ClienteRede.OuvinteRede;
import rede.EstadoLobby;
import rede.EstadoMesa;
import rede.Protocolo;
import rede.Servidor;

public class TelaSalaMultiplayer extends TelaMesa implements OuvinteRede {

    private static final long serialVersionUID = 1L;

    private final Usuario usuario;

    private JPanel painelConexao;
    private JPanel painelLobby;

    private JTextField tfIp;
    private JTextField tfPorta;
    private JTextField tfNickname;
    private JTextField tfAposta;

    private JButton btnVoltar;
    private JButton btnCriarSala;
    private JButton btnEntrarSala;
    private JLabel lblStatusConexao;

    private JLabel lblInfoSala;
    private JLabel lblContagemLobby;
    private JTextArea taJogadores;
    private JLabel lblStatusLobby;
    private JButton btnIniciarPartida;
    private JButton btnSairSala;

    private Servidor servidorHost;
    private ClienteRede clienteRede;
    private boolean souHost;
    private boolean transicionandoParaJogo;

    private String nickAtual;
    private int apostaAtual;
    private int portaAtual;

    public TelaSalaMultiplayer() {
        this(null);
    }

    public TelaSalaMultiplayer(Usuario usuario) {
        super(AuthService.padrao(), "Sala Multiplayer", 580, 480);
        this.usuario = usuario;

        cabecalho();
        montarPainelConexao();
        montarPainelLobby();
        eventos();
        setVisible(true);
    }

    private void cabecalho() {
        btnVoltar = new JButton("Voltar");
        btnVoltar.setFont(new Font(FONTE, Font.PLAIN, 16));
        btnVoltar.setBounds(16, 16, 96, 36);
        btnVoltar.setBackground(Cores.DOURADO);
        btnVoltar.setForeground(Cores.MARROM_ESCURO);
        btnVoltar.setFocusPainted(false);
        btnVoltar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        painelMesaFundo.add(btnVoltar);

        rotuloMesa("Mesa Multiplayer", 120, 14, 300, 36, 26, Font.BOLD, SwingConstants.CENTER);

        int fichas = usuario != null ? usuario.getFichas() : 1000;
        rotuloMesa("Saldo disponível: " + fichas + " fichas",
                20, 52, 480, 22, 15, Font.PLAIN, SwingConstants.CENTER);
    }

    private void montarPainelConexao() {
        painelConexao = new JPanel(null);
        painelConexao.setOpaque(false);
        painelConexao.setBounds(0, 82, 520, 428);
        painelMesaFundo.add(painelConexao);

        criarRotuloLocal(painelConexao, "IP do Servidor", 50, 12, 260, 24, 16, SwingConstants.LEFT);
        tfIp = criarCampo("localhost", 50, 38, 260);
        painelConexao.add(tfIp);

        criarRotuloLocal(painelConexao, "Porta", 330, 12, 140, 24, 16, SwingConstants.LEFT);
        tfPorta = criarCampo(String.valueOf(Protocolo.PORTA), 330, 38, 140);
        painelConexao.add(tfPorta);

        criarRotuloLocal(painelConexao, "Nickname", 50, 84, 420, 24, 16, SwingConstants.LEFT);
        String nickInicial = (usuario != null && usuario.getNome() != null && !usuario.getNome().isEmpty())
                ? usuario.getNome() : "";
        tfNickname = criarCampo(nickInicial, 50, 110, 420);
        painelConexao.add(tfNickname);

        criarRotuloLocal(painelConexao, "Aposta (fichas)", 50, 156, 420, 24, 16, SwingConstants.LEFT);
        int saldo = usuario != null ? usuario.getFichas() : 1000;
        int sugestaoAposta = Math.min(50, Math.max(1, saldo));
        tfAposta = criarCampo(String.valueOf(sugestaoAposta), 50, 182, 420);
        painelConexao.add(tfAposta);

        JLabel lblDica = criarRotuloLocal(painelConexao,
                "Crie uma sala para ser o host ou entre pelo IP do host",
                30, 230, 460, 22, 13, SwingConstants.CENTER);
        lblDica.setForeground(Cores.DOURADO_CLARO);

        btnCriarSala = criarBotaoLocal("Criar Sala (Host)", 50, 268, 200);
        painelConexao.add(btnCriarSala);

        btnEntrarSala = criarBotaoLocal("Entrar na Sala", 270, 268, 200);
        painelConexao.add(btnEntrarSala);

        lblStatusConexao = criarRotuloLocal(painelConexao, "", 30, 330, 460, 28, 14, SwingConstants.CENTER);
        lblStatusConexao.setForeground(Cores.CREME);
    }

    private void montarPainelLobby() {
        painelLobby = new JPanel(null);
        painelLobby.setOpaque(false);
        painelLobby.setBounds(0, 82, 520, 428);
        painelLobby.setVisible(false);
        painelMesaFundo.add(painelLobby);

        lblInfoSala = criarRotuloLocal(painelLobby, "", 20, 10, 480, 26, 15, SwingConstants.CENTER);
        lblContagemLobby = criarRotuloLocal(painelLobby, "Jogadores: 0/" + Protocolo.MAXIMO,
                20, 40, 480, 24, 16, SwingConstants.CENTER);

        taJogadores = new JTextArea();
        taJogadores.setEditable(false);
        taJogadores.setFont(new Font(FONTE, Font.PLAIN, 16));
        taJogadores.setBackground(Cores.CREME);
        taJogadores.setForeground(Cores.MARROM_ESCURO);
        taJogadores.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JScrollPane scroll = new JScrollPane(taJogadores);
        scroll.setBounds(50, 74, 420, 195);
        scroll.setBorder(BorderFactory.createLineBorder(Cores.MARROM_ESCURO, 2));
        painelLobby.add(scroll);

        lblStatusLobby = criarRotuloLocal(painelLobby, "Aguardando jogadores...",
                20, 280, 480, 24, 14, SwingConstants.CENTER);
        lblStatusLobby.setForeground(Cores.DOURADO_CLARO);

        btnIniciarPartida = criarBotaoLocal("Iniciar Partida", 50, 316, 200);
        btnIniciarPartida.setEnabled(false);
        painelLobby.add(btnIniciarPartida);

        btnSairSala = criarBotaoLocal("Sair da Sala", 270, 316, 200);
        painelLobby.add(btnSairSala);
    }

    private JLabel criarRotuloLocal(JPanel destino, String texto, int x, int y, int w, int h,
                                    int tamanho, int alinhamento) {
        JLabel l = new JLabel(texto, alinhamento);
        l.setFont(new Font(FONTE, Font.PLAIN, tamanho));
        l.setForeground(Cores.DOURADO);
        l.setBounds(x, y, w, h);
        destino.add(l);
        return l;
    }

    private JTextField criarCampo(String valorInicial, int x, int y, int w) {
        JTextField tf = new JTextField(valorInicial);
        tf.setFont(new Font(FONTE, Font.PLAIN, 16));
        tf.setBounds(x, y, w, 34);
        tf.setBackground(Cores.CREME);
        tf.setForeground(Cores.MARROM_ESCURO);
        return tf;
    }

    private JButton criarBotaoLocal(String texto, int x, int y, int w) {
        JButton b = new JButton(texto);
        b.setFont(new Font(FONTE, Font.PLAIN, 18));
        b.setBounds(x, y, w, 46);
        b.setBackground(Cores.DOURADO);
        b.setForeground(Cores.MARROM_ESCURO);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }

    private void eventos() {
        btnVoltar.addActionListener(e -> voltarParaModos());
        btnCriarSala.addActionListener(e -> criarSalaHost());
        btnEntrarSala.addActionListener(e -> entrarEmSala());
        btnIniciarPartida.addActionListener(e -> {
            btnIniciarPartida.setEnabled(false);
            if (clienteRede != null) {
                clienteRede.enviarIniciar();
            }
        });
        btnSairSala.addActionListener(e -> sairDoLobby());
    }

    private boolean validarCampos(boolean exigeIp) {
        String ip = tfIp.getText().trim();
        if (exigeIp && ip.isEmpty()) {
            erro("Informe o IP do servidor.");
            return false;
        }

        try {
            portaAtual = Integer.parseInt(tfPorta.getText().trim());
            if (portaAtual < 1 || portaAtual > 65535) {
                erro("Porta inválida (1 a 65535).");
                return false;
            }
        } catch (NumberFormatException e) {
            erro("Digite uma porta numérica válida.");
            return false;
        }

        nickAtual = tfNickname.getText().trim();
        if (nickAtual.isEmpty()) {
            erro("Informe um nickname para entrar na mesa.");
            return false;
        }

        try {
            apostaAtual = Integer.parseInt(tfAposta.getText().trim());
            if (apostaAtual <= 0) {
                erro("A aposta deve ser maior que zero.");
                return false;
            }
        } catch (NumberFormatException e) {
            erro("Digite um valor inteiro válido para a aposta.");
            return false;
        }

        if (usuario != null && !usuario.temFichas(apostaAtual)) {
            erro("Saldo insuficiente para apostar " + apostaAtual + " fichas. Saldo atual: " + usuario.getFichas());
            return false;
        }

        return true;
    }

    private void definirBotoesConexaoHabilitados(boolean habilitado) {
        btnCriarSala.setEnabled(habilitado);
        btnEntrarSala.setEnabled(habilitado);
    }

    private void criarSalaHost() {
        if (!validarCampos(false)) return;

        souHost = true;
        definirBotoesConexaoHabilitados(false);
        lblStatusConexao.setText("Abrindo servidor na porta " + portaAtual + "...");

        servidorHost = new Servidor(portaAtual);
        CompletableFuture<Void> pronto = new CompletableFuture<>();
        servidorHost.iniciarEmSegundoPlano(pronto);

        pronto.whenComplete((ok, ex) -> SwingUtilities.invokeLater(() -> {
            if (ex != null) {
                servidorHost = null;
                souHost = false;
                definirBotoesConexaoHabilitados(true);
                lblStatusConexao.setText("");
                erro("Não foi possível abrir a porta " + portaAtual + ": " + ex.getMessage());
                return;
            }
            lblStatusConexao.setText("Conectando como host...");
            conectarCliente("127.0.0.1");
        }));
    }

    private void entrarEmSala() {
        if (!validarCampos(true)) return;

        souHost = false;
        definirBotoesConexaoHabilitados(false);
        String ip = tfIp.getText().trim();
        lblStatusConexao.setText("Conectando em " + ip + ":" + portaAtual + "...");
        conectarCliente(ip);
    }

    private void conectarCliente(String ip) {
        clienteRede = new ClienteRede();
        clienteRede.conectar(ip, portaAtual, this);
    }

    private void mostrarLobby() {
        painelConexao.setVisible(false);
        painelLobby.setVisible(true);

        if (souHost) {
            String ipLocal = obterIpLocal();
            lblInfoSala.setText("Host ativo | IP na rede: " + ipLocal + " | Porta: " + portaAtual);
            btnIniciarPartida.setVisible(true);
            btnSairSala.setBounds(270, 316, 200, 46);
        } else {
            lblInfoSala.setText("Conectado em " + tfIp.getText().trim() + ":" + portaAtual);
            btnIniciarPartida.setVisible(false);
            btnSairSala.setBounds(160, 316, 200, 46);
        }
    }

    private String obterIpLocal() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "localhost";
        }
    }

    private void sairDoLobby() {
        encerrarConexoes();
        painelLobby.setVisible(false);
        painelConexao.setVisible(true);
        definirBotoesConexaoHabilitados(true);
        lblStatusConexao.setText("");
        taJogadores.setText("");
    }

    private void encerrarConexoes() {
        if (clienteRede != null) {
            clienteRede.desconectar();
            clienteRede = null;
        }
        if (servidorHost != null) {
            servidorHost.parar();
            servidorHost = null;
        }
    }

    private void voltarParaModos() {
        encerrarConexoes();
        dispose();
        new TelaModosDeJogo(usuario).setVisible(true);
    }

    @Override
    protected void aoFecharJanela() {
        if (!transicionandoParaJogo) {
            encerrarConexoes();
            if (usuario != null) {
                new TelaModosDeJogo(usuario).setVisible(true);
            }
        }
    }

    @Override
    public void aoConectar() {
        int saldo = usuario != null ? usuario.getFichas() : 1000;
        clienteRede.enviarIdentificacao(nickAtual, saldo, apostaAtual);
        mostrarLobby();
    }

    @Override
    public void aoAtualizarLobby(EstadoLobby lobby) {
        lblContagemLobby.setText("Jogadores na sala: " + lobby.getQuantidade() + "/" + lobby.getMaximo());

        StringBuilder sb = new StringBuilder();
        List<String> nomes = lobby.getNomes();
        List<Integer> apostas = lobby.getApostas();
        for (int i = 0; i < nomes.size(); i++) {
            String tagHost = (i == 0) ? " [Host]" : "";
            int ap = i < apostas.size() ? apostas.get(i) : 0;
            sb.append(i + 1).append(". ").append(nomes.get(i))
              .append(tagHost)
              .append(" — Aposta: ").append(ap).append(" fichas\n");
        }
        taJogadores.setText(sb.toString());

        if (souHost) {
            boolean pode = lobby.isPodeIniciar();
            btnIniciarPartida.setEnabled(pode);
            lblStatusLobby.setText(pode
                    ? "Tudo pronto! Clique em Iniciar Partida."
                    : "Aguardando pelo menos " + Protocolo.MINIMO + " jogadores...");
        } else {
            lblStatusLobby.setText("Aguardando o host iniciar a partida...");
        }
    }

    @Override
    public void aoIniciarJogo(EstadoMesa estado) {
        transicionandoParaJogo = true;
        dispose();

        int qtd = estado.getQtdJogadores();
        if (qtd == 2) {
            new TelaJogo1v1(clienteRede, servidorHost, usuario, estado);
        } else if (qtd == 3) {
            new TelaJogo1v1v1(clienteRede, servidorHost, usuario, estado);
        } else {
            new TelaJogo1v1v1v1(clienteRede, servidorHost, usuario, estado);
        }
    }

    @Override
    public void aoReceberErro(String msg) {
        erro(msg);
        if (!painelLobby.isVisible()) {
            definirBotoesConexaoHabilitados(true);
            lblStatusConexao.setText("");
        } else if (souHost) {
            btnIniciarPartida.setEnabled(true);
        }
    }

    @Override
    public void aoEncerrarSala(String motivo) {
        erro(motivo);
        sairDoLobby();
    }

    @Override
    public void aoDesconectar(String motivo) {
        if (!transicionandoParaJogo && isDisplayable()) {
            if (painelLobby.isVisible()) {
                erro(motivo);
                sairDoLobby();
            } else {
                definirBotoesConexaoHabilitados(true);
                lblStatusConexao.setText("");
            }
        }
    }

    public static void main(String[] args) {
        new TelaSalaMultiplayer(null);
    }
}
