package gui;

import java.awt.Cursor;
import java.awt.Font;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.concurrent.CompletableFuture;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import logica.AuthService;
import rede.Protocolo;
import rede.Servidor;

public class TelaServidorDedicado extends TelaMesa {

    private static final long serialVersionUID = 1L;

    private final boolean standalone;
    private final int portaInicial;

    private JButton btnVoltar;
    private JLabel lblIpRede;
    private JTextField tfPorta;
    private JLabel lblStatus;
    private JButton btnAlternarServidor;
    private JTextArea taLogs;

    private Servidor servidor;

    public TelaServidorDedicado() {
        this(false, Protocolo.PORTA);
    }

    public TelaServidorDedicado(boolean standalone, int portaInicial) {
        super(AuthService.padrao(), "Servidor Dedicado - VinteUm", 600, 560);
        this.standalone = standalone;
        this.portaInicial = portaInicial;
        montarTela();
        eventos();
        setVisible(true);
        if (standalone) {
            alternarServidor();
        }
    }

    private void montarTela() {
        btnVoltar = new JButton("Voltar");
        btnVoltar.setFont(new Font(FONTE, Font.PLAIN, 16));
        btnVoltar.setBounds(16, 16, 96, 36);
        btnVoltar.setBackground(Cores.DOURADO);
        btnVoltar.setForeground(Cores.MARROM_ESCURO);
        btnVoltar.setFocusPainted(false);
        btnVoltar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVoltar.setVisible(!standalone);
        painelMesaFundo.add(btnVoltar);

        rotuloMesa("Servidor Dedicado", 120, 14, 320, 36, 26, Font.BOLD, SwingConstants.CENTER);

        String ipLocal = obterIpRedeLocal();
        lblIpRede = rotuloMesa("IP na rede local: " + ipLocal, 20, 62, 500, 26, 16, Font.PLAIN, SwingConstants.CENTER);
        lblIpRede.setForeground(Cores.DOURADO_CLARO);

        JLabel lblPorta = rotuloMesa("Porta:", 130, 102, 70, 30, 16, Font.PLAIN, SwingConstants.RIGHT);
        lblPorta.setForeground(Cores.DOURADO);

        tfPorta = new JTextField(String.valueOf(portaInicial));
        tfPorta.setFont(new Font(FONTE, Font.PLAIN, 16));
        tfPorta.setBounds(210, 100, 100, 34);
        tfPorta.setBackground(Cores.CREME);
        tfPorta.setForeground(Cores.MARROM_ESCURO);
        painelMesaFundo.add(tfPorta);

        btnAlternarServidor = new JButton("Iniciar Servidor");
        btnAlternarServidor.setFont(new Font(FONTE, Font.PLAIN, 16));
        btnAlternarServidor.setBounds(325, 98, 175, 38);
        btnAlternarServidor.setBackground(Cores.DOURADO);
        btnAlternarServidor.setForeground(Cores.MARROM_ESCURO);
        btnAlternarServidor.setFocusPainted(false);
        btnAlternarServidor.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAlternarServidor.setOpaque(true);
        painelMesaFundo.add(btnAlternarServidor);

        lblStatus = rotuloMesa("Status: Parado (nenhuma porta aberta)", 20, 148, 500, 26, 15, Font.PLAIN, SwingConstants.CENTER);
        lblStatus.setForeground(Cores.CREME);

        taLogs = new JTextArea();
        taLogs.setEditable(false);
        taLogs.setFont(new Font("Monospaced", Font.PLAIN, 12));
        taLogs.setBackground(Cores.CREME);
        taLogs.setForeground(Cores.MARROM_ESCURO);
        taLogs.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane scroll = new JScrollPane(taLogs);
        scroll.setBounds(30, 186, 480, 280);
        scroll.setBorder(BorderFactory.createLineBorder(Cores.MARROM_ESCURO, 2));
        painelMesaFundo.add(scroll);
    }

    private void eventos() {
        btnAlternarServidor.addActionListener(e -> alternarServidor());
        btnVoltar.addActionListener(e -> {
            pararServidorSeAtivo();
            dispose();
            new TelaPrincipalDeslogada();
        });
    }

    private void alternarServidor() {
        if (servidor != null && servidor.isRodando()) {
            pararServidorSeAtivo();
            return;
        }

        int porta;
        try {
            porta = Integer.parseInt(tfPorta.getText().trim());
            if (porta < 1 || porta > 65535) {
                erro("Porta inválida (1 a 65535).");
                return;
            }
        } catch (NumberFormatException ex) {
            erro("Informe uma porta numérica válida.");
            return;
        }

        btnAlternarServidor.setEnabled(false);
        tfPorta.setEnabled(false);
        lblStatus.setText("Status: Iniciando na porta " + porta + "...");

        Servidor novo = new Servidor(porta);
        novo.setLogListener(this::adicionarLog);
        CompletableFuture<Void> pronto = new CompletableFuture<>();
        novo.iniciarEmSegundoPlano(pronto);

        pronto.whenComplete((ok, ex) -> SwingUtilities.invokeLater(() -> {
            btnAlternarServidor.setEnabled(true);
            if (ex != null) {
                tfPorta.setEnabled(true);
                lblStatus.setText("Status: Falha ao abrir porta " + porta);
                erro("Não foi possível iniciar o servidor: " + ex.getMessage());
                return;
            }
            this.servidor = novo;
            lblStatus.setText("Status: ATIVO em " + obterIpRedeLocal() + ":" + porta);
            btnAlternarServidor.setText("Parar Servidor");
        }));
    }

    private void pararServidorSeAtivo() {
        if (servidor != null) {
            servidor.parar();
            servidor = null;
        }
        tfPorta.setEnabled(true);
        btnAlternarServidor.setText("Iniciar Servidor");
        lblStatus.setText("Status: Parado");
    }

    private void adicionarLog(String msg) {
        SwingUtilities.invokeLater(() -> {
            taLogs.append(msg + "\n");
            taLogs.setCaretPosition(taLogs.getDocument().getLength());
        });
    }

    private String obterIpRedeLocal() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;
                Enumeration<InetAddress> enderecos = ni.getInetAddresses();
                while (enderecos.hasMoreElements()) {
                    InetAddress addr = enderecos.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "localhost";
        }
    }

    @Override
    protected void aoFecharJanela() {
        pararServidorSeAtivo();
        if (standalone) {
            System.exit(0);
        } else {
            new TelaPrincipalDeslogada();
        }
    }
}
