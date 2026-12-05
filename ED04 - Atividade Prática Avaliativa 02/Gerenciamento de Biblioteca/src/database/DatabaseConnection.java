package database;

import factory.ConnectionFactory;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Padrao Singleton: existe um unico gerenciador de conexao em toda a aplicacao.
 *
 * Esta classe nao mantem uma conexao JDBC aberta. Ela e o ponto de acesso unico
 * e, quando alguem pede uma conexao, delega a criacao para a ConnectionFactory.
 * Cada DAO fecha a conexao recebida com try-with-resources.
 */
public final class DatabaseConnection {
    private static DatabaseConnection instancia;

    private DatabaseConnection() {
    }

    /** synchronized garante que duas threads nao criem duas instancias ao mesmo tempo. */
    public static synchronized DatabaseConnection getInstance() {
        if (instancia == null) {
            instancia = new DatabaseConnection();
        }
        return instancia;
    }

    public Connection getConnection() throws SQLException {
        return ConnectionFactory.conectar();
    }
}
