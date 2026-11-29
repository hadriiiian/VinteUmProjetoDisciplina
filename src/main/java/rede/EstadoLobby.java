package rede;

import java.util.ArrayList;
import java.util.List;

public class EstadoLobby {

    private List<String> nomes = new ArrayList<>();
    private List<Integer> apostas = new ArrayList<>();
    private int quantidade;
    private int maximo;
    private String hostNome;
    private boolean podeIniciar;

    public EstadoLobby() {
    }

    public List<String> getNomes() {
        return nomes;
    }

    public void setNomes(List<String> nomes) {
        this.nomes = nomes;
    }

    public List<Integer> getApostas() {
        return apostas;
    }

    public void setApostas(List<Integer> apostas) {
        this.apostas = apostas;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public int getMaximo() {
        return maximo;
    }

    public void setMaximo(int maximo) {
        this.maximo = maximo;
    }

    public String getHostNome() {
        return hostNome;
    }

    public void setHostNome(String hostNome) {
        this.hostNome = hostNome;
    }

    public boolean isPodeIniciar() {
        return podeIniciar;
    }

    public void setPodeIniciar(boolean podeIniciar) {
        this.podeIniciar = podeIniciar;
    }
}
