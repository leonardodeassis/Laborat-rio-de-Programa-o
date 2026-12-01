package factory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Padrao Factory: centraliza a criacao e a configuracao das conexoes com o MySQL.
 * Nenhuma outra classe do projeto conhece a URL, o usuario ou a senha do banco.
 *
 * Os valores padrao servem para um MySQL local. Para usar outro ambiente, defina as
 * variaveis de ambiente BIBLIOTECA_DB_URL, BIBLIOTECA_DB_USUARIO e BIBLIOTECA_DB_SENHA.
 */
public final class ConnectionFactory {
    private static final String URL = lerConfiguracao("BIBLIOTECA_DB_URL",
            "jdbc:mysql://localhost:3306/biblioteca_db?useSSL=false&allowPublicKeyRetrieval=true");
    private static final String USUARIO = lerConfiguracao("BIBLIOTECA_DB_USUARIO", "root");
    private static final String SENHA = lerConfiguracao("BIBLIOTECA_DB_SENHA", "");

    private ConnectionFactory() {
    }

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    private static String lerConfiguracao(String nomeVariavel, String valorPadrao) {
        String valor = System.getenv(nomeVariavel);
        return valor != null ? valor : valorPadrao;
    }
}
