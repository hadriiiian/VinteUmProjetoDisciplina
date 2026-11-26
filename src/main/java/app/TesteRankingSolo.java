package app;

import modelo.Central;
import modelo.Partida;
import modelo.Resultado;
import modelo.Usuario;

public class TesteRankingSolo {

    public static void main(String[] args) {
        Central central = new Central();

        Usuario ana = new Usuario(1, "Ana", 0, 0, 0, 200, "26/11/2026", "hash1");
        Usuario bruno = new Usuario(2, "Bruno", 0, 0, 0, 350, "26/11/2026", "hash2");

        central.adicionarUsuario(ana);
        central.adicionarUsuario(bruno);

        // Partida 1: Ana ganha (20 pts) e ganha 50 fichas
        ana.adicionarFichas(50);
        central.adicionarPartida(new Partida(
                central.getProximoIdPartida(),
                ana.getId(),
                ana.getNome(),
                "26/11/2026 18:00",
                50,
                20,
                18,
                Resultado.VITORIA,
                50
        ));

        // Partida 2: Ana perde (estourou com 24 pts) e perde 50 fichas
        ana.removerFichas(50);
        central.adicionarPartida(new Partida(
                central.getProximoIdPartida(),
                ana.getId(),
                ana.getNome(),
                "26/11/2026 18:05",
                50,
                24,
                19,
                Resultado.DERROTA,
                -50
        ));

        // Partida 3: Bruno empata com 19 pts
        central.adicionarPartida(new Partida(
                central.getProximoIdPartida(),
                bruno.getId(),
                bruno.getNome(),
                "26/11/2026 18:10",
                40,
                19,
                19,
                Resultado.EMPATE,
                0
        ));

        System.out.println("Partidas solo salvas: " + central.getPartidas().size());
        for (Usuario u : central.getRankingSolo()) {
            int id = u.getId();
            System.out.printf(
                    "%s | Pontos Solo: %d | V: %d | E: %d | D: %d | Fichas: %d | V_Comp: %d%n",
                    u.getNome(),
                    central.calcularPontosSolo(id),
                    central.contarVitoriasSolo(id),
                    central.contarEmpatesSolo(id),
                    central.contarDerrotasSolo(id),
                    u.getFichas(),
                    u.getVitorias()
            );
        }
    }
}