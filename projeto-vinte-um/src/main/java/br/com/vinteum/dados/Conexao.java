package br.com.vinteum.dados;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Conexao {

    private static final String URL_BANCO = "jdbc:sqlite:Jogo_Vinte_Um_db.db";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL_BANCO);
    }

    public static void inicializarBanco() {
        String sqlJogadores = """
            CREATE TABLE IF NOT EXISTS jogadores (
                id_jogadores INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL UNIQUE,
                vitorias INTEGER NOT NULL DEFAULT 0,
                derrotas INTEGER NOT NULL DEFAULT 0,
                empates INTEGER NOT NULL DEFAULT 0,
                fichas INTEGER NOT NULL DEFAULT 1000,
                data_cadastro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                senha TEXT NOT NULL DEFAULT ''
            );
        """;

        String sqlConquistas = """
            CREATE TABLE IF NOT EXISTS conquistas (
                id_conquistas INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL UNIQUE,
                descricao TEXT NOT NULL,
                chave_condicao TEXT NOT NULL
            );
        """;

        String sqlJogadoresConquistas = """
            CREATE TABLE IF NOT EXISTS jogadores_conquistas (
                id_jogadores INTEGER NOT NULL,
                id_conquistas INTEGER NOT NULL,
                data_desbloqueio DATETIME DEFAULT CURRENT_TIMESTAMP,
                PRIMARY KEY (id_jogadores, id_conquistas),
                FOREIGN KEY (id_jogadores) REFERENCES jogadores(id_jogadores) ON DELETE CASCADE,
                FOREIGN KEY (id_conquistas) REFERENCES conquistas(id_conquistas) ON DELETE CASCADE
            );
        """;

        String sqlPartidas = """
            CREATE TABLE IF NOT EXISTS partidas (
                id_partida INTEGER PRIMARY KEY AUTOINCREMENT,
                id_jogadores INTEGER NOT NULL,
                aposta INTEGER NOT NULL,
                pontos_jogador INTEGER NOT NULL,
                pontos_maquina INTEGER NOT NULL,
                resultado TEXT NOT NULL,
                valor_ganho INTEGER NOT NULL,
                data_partida DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (id_jogadores) REFERENCES jogadores(id_jogadores)
            );
        """;

        String sqlPopularConquistas = """
            INSERT OR IGNORE INTO conquistas (nome, descricao, chave_condicao) VALUES
            ('Primeira Vitória', 'Vencer sua primeira partida', 'PRIMEIRA_VITORIA'),
            ('Vinte e Um Natural', 'Conseguir 21 pontos com 2 cartas', 'BLACKJACK_NATURAL'),
            ('Mão Cheia', 'Acumular 5 cartas na mão sem estourar os 21 pontos', 'CINCO_CARTAS'),
            ('High Roller', 'Aposta 500 ou mais ficha numa unica rodada', 'APOSTA_ALTA'),
            ('No Limite', 'Atingir 21 pontos após pedir uma ou mais cartas', 'PONTOS_EXATOS_21'),
            ('Rei das Fichas', 'Alcançar um saldo de 1.000 fichas ou mais', 'SALDO_1000');
        """;

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sqlJogadores);
            stmt.execute(sqlConquistas);
            stmt.execute(sqlJogadoresConquistas);
            stmt.execute(sqlPartidas);
            stmt.execute(sqlPopularConquistas);

            System.out.println("✅ Banco de dados inicializado e populado com sucesso!");

        } catch (SQLException e) {
            System.err.println("❌ Erro ao inicializar o banco de dados: " + e.getMessage());
        }
    }
}
