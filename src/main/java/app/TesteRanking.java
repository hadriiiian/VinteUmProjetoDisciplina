package app;

import dados.Persistencia;
import logica.AdminController;
import modelo.Central;
import modelo.Usuario;

public class TesteRanking {

    public static void main(String[] args) {
        Persistencia persistencia = new Persistencia();
        Central central = persistencia.carregarCentral();

        // id, nome, vitorias, derrotas, empates, fichas, dataCadastro, senhaHash
        central.adicionarUsuario(new Usuario(90001, "Ana", 1, 2, 0, 100, "24/11/2026", "x"));
        central.adicionarUsuario(new Usuario(90002, "Bia", 0, 1, 3, 500, "24/11/2026", "x"));
        central.adicionarUsuario(new Usuario(90003, "Caio", 1, 0, 0, 300, "24/11/2026", "x"));
        central.adicionarUsuario(new Usuario(90004, "Davi", 0, 4, 0, 900, "24/11/2026", "x"));
        central.adicionarUsuario(new Usuario(90005, "Edu", 2, 0, 0, 50, "24/11/2026", "x"));

        boolean salvou = persistencia.salvarCentral(central);
        System.out.println("Salvou no central.json? " + salvou);

        AdminController controller = new AdminController();
        System.out.println(controller.tabelaRankingSolo());
    }
}