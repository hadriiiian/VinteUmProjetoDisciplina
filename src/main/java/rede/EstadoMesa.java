package rede;

import java.util.ArrayList;
import java.util.List;

import modelo.Carta;

public class EstadoMesa {

    private int qtdJogadores;
    private int meuIndice;
    private int vez;
    private boolean fim;
    private int votosRevanche;
    private int totalJogadoresRevanche;
    private String codigoSincronizacao;
    private String dataHora;
    private int maiorAposta;
    private List<JogadorEstado> jogadores = new ArrayList<>();

    public EstadoMesa() {
    }

    public int getQtdJogadores() {
        return qtdJogadores;
    }

    public void setQtdJogadores(int qtdJogadores) {
        this.qtdJogadores = qtdJogadores;
    }

    public int getMeuIndice() {
        return meuIndice;
    }

    public void setMeuIndice(int meuIndice) {
        this.meuIndice = meuIndice;
    }

    public int getVez() {
        return vez;
    }

    public void setVez(int vez) {
        this.vez = vez;
    }

    public boolean isFim() {
        return fim;
    }

    public void setFim(boolean fim) {
        this.fim = fim;
    }

    public int getVotosRevanche() {
        return votosRevanche;
    }

    public void setVotosRevanche(int votosRevanche) {
        this.votosRevanche = votosRevanche;
    }

    public int getTotalJogadoresRevanche() {
        return totalJogadoresRevanche;
    }

    public void setTotalJogadoresRevanche(int totalJogadoresRevanche) {
        this.totalJogadoresRevanche = totalJogadoresRevanche;
    }

    public String getCodigoSincronizacao() {
        return codigoSincronizacao;
    }

    public void setCodigoSincronizacao(String codigoSincronizacao) {
        this.codigoSincronizacao = codigoSincronizacao;
    }

    public String getDataHora() {
        return dataHora;
    }

    public void setDataHora(String dataHora) {
        this.dataHora = dataHora;
    }

    public int getMaiorAposta() {
        return maiorAposta;
    }

    public void setMaiorAposta(int maiorAposta) {
        this.maiorAposta = maiorAposta;
    }

    public List<JogadorEstado> getJogadores() {
        return jogadores;
    }

    public void setJogadores(List<JogadorEstado> jogadores) {
        this.jogadores = jogadores;
    }

    public static class JogadorEstado {
        private int id;
        private String nome;
        private int fichas;
        private int aposta;
        private int pontos;
        private boolean parou;
        private String resultadoTexto;
        private List<Carta> cartas = new ArrayList<>();

        public JogadorEstado() {
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getNome() {
            return nome;
        }

        public void setNome(String nome) {
            this.nome = nome;
        }

        public int getFichas() {
            return fichas;
        }

        public void setFichas(int fichas) {
            this.fichas = fichas;
        }

        public int getAposta() {
            return aposta;
        }

        public void setAposta(int aposta) {
            this.aposta = aposta;
        }

        public int getPontos() {
            return pontos;
        }

        public void setPontos(int pontos) {
            this.pontos = pontos;
        }

        public boolean isParou() {
            return parou;
        }

        public void setParou(boolean parou) {
            this.parou = parou;
        }

        public String getResultadoTexto() {
            return resultadoTexto;
        }

        public void setResultadoTexto(String resultadoTexto) {
            this.resultadoTexto = resultadoTexto;
        }

        public List<Carta> getCartas() {
            return cartas;
        }

        public void setCartas(List<Carta> cartas) {
            this.cartas = cartas;
        }
    }
}
