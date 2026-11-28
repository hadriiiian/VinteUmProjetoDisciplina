package app;

import java.util.List;
import modelo.Central;
import modelo.PartidaMultiplayer;
import modelo.Resultado;
import modelo.Usuario;

public class TesteRankingMultiplayer {

    public static void main(String[] args) {
        Central central = new Central();

        int aposta = 50;

        
        Usuario ana = new Usuario(1, "Ana", 0, 0, 0, 200, "26/11/2026", "hash1");
        Usuario bruno = new Usuario(2, "Bruno", 0, 0, 0, 350, "26/11/2026", "hash2");
        Usuario carla = new Usuario(3, "Carla", 0, 0, 0, 100, "26/11/2026", "hash3");

        central.adicionarUsuario(ana);
        central.adicionarUsuario(bruno);
        central.adicionarUsuario(carla);

        // Partida 1: Ana vence (+3 pts e +aposta fichas), Bruno perde (-aposta fichas)
        ana.registrar(Resultado.VITORIA);
        ana.adicionarFichas(aposta);

        bruno.registrar(Resultado.DERROTA);
        bruno.removerFichas(aposta);

        PartidaMultiplayer p1 = new PartidaMultiplayer(
                central.getProximoIdPartidaMultiplayer(),
                "26/11/2026 17:50",
                aposta,
                List.of(ana, bruno)
        );
        p1.registrarPontuacao(ana.getId(), 20);
        p1.registrarPontuacao(bruno.getId(), 17);
        p1.adicionarVencedor(ana.getId());
        central.adicionarPartidaMultiplayer(p1);

        // Partida 2: Bruno e Carla empatam (+1 pt cada, sem mexer em fichas)
        bruno.registrar(Resultado.EMPATE);
        carla.registrar(Resultado.EMPATE);

        PartidaMultiplayer p2 = new PartidaMultiplayer(
                central.getProximoIdPartidaMultiplayer(),
                "26/11/2026 17:55",
                aposta,
                List.of(bruno, carla)
        );
        p2.registrarPontuacao(bruno.getId(), 19);
        p2.registrarPontuacao(carla.getId(), 19);
        p2.adicionarVencedor(bruno.getId());
        p2.adicionarVencedor(carla.getId());
        central.adicionarPartidaMultiplayer(p2);

        System.out.println("Partidas multiplayer salvas: " + central.getPartidasMultiplayer().size());
        for (Usuario u : central.getRankingCompetitivo()) {
            System.out.printf(
                    "%s | Pontos: %d | V: %d | E: %d | D: %d | Fichas: %d%n",
                    u.getNome(),
                    central.calcularPontosCompetitivos(u),
                    u.getVitorias(),
                    u.getEmpates(),
                    u.getDerrotas(),
                    u.getFichas()
            );
        }
    }
}