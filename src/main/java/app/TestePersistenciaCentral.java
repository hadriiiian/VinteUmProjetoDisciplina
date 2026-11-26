package app;
import dados.Persistencia;
import modelo.Central;
import modelo.Partida;
import modelo.Resultado;
import modelo.Usuario;

public class TestePersistenciaCentral {

    public static void main(String[] args) {
        Persistencia persistencia = new Persistencia(); // usa central.json

        Central central = persistencia.carregarCentral();

        Usuario ana = central.buscarPorId(1);
        if (ana == null) {
            ana = new Usuario(1, "Ana", 0, 0, 0, 200, "26/11/2026", "hash1");
            central.adicionarUsuario(ana);
        }

        ana.adicionarFichas(50);
        central.adicionarPartida(new Partida(
                central.getProximoIdPartida(),
                ana.getId(),
                ana.getNome(),
                "26/11/2026 18:07",
                50,
                21,
                18,
                Resultado.VITORIA,
                50
        ));

        boolean salvou = persistencia.salvarCentral(central);
        System.out.println("Salvou no JSON? " + salvou);

        // Recarrega numa nova instância para provar que veio do disco
        Central recarregada = persistencia.carregarCentral();
        System.out.println("Partidas após recarregar: " + recarregada.getPartidas().size());
        System.out.println("Pontos Solo da Ana: " + recarregada.calcularPontosSolo(ana.getId()));
        System.out.println("Vitórias Solo da Ana: " + recarregada.contarVitoriasSolo(ana.getId()));
    }
}