package factory;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

/**
 * Padrao Factory (versao JPA): cria os EntityManagers usados pelos DAOs.
 *
 * O EntityManagerFactory e pesado de criar (le o persistence.xml, mapeia as entidades e
 * abre o pool de conexoes), entao existe um unico para toda a aplicacao, criado na primeira
 * utilizacao. Ja o EntityManager e leve e deve ser criado a cada operacao.
 *
 * As configuracoes do persistence.xml podem ser sobrescritas pelas mesmas variaveis de
 * ambiente usadas pelo JDBC (BIBLIOTECA_DB_URL, BIBLIOTECA_DB_USUARIO, BIBLIOTECA_DB_SENHA).
 */
public final class JPAFactory {
    private static final String UNIDADE_DE_PERSISTENCIA = "bibliotecaPU";
    private static final String PROPRIEDADE_URL = "jakarta.persistence.jdbc.url";
    private static final String PROPRIEDADE_USUARIO = "jakarta.persistence.jdbc.user";
    private static final String PROPRIEDADE_SENHA = "jakarta.persistence.jdbc.password";

    private static EntityManagerFactory fabrica;

    private JPAFactory() {
    }

    public static EntityManager criarEntityManager() {
        return obterFabrica().createEntityManager();
    }

    /** Libera o pool de conexoes. Tambem e chamado automaticamente quando a JVM encerra. */
    public static synchronized void fechar() {
        if (fabrica != null && fabrica.isOpen()) {
            fabrica.close();
        }
        fabrica = null;
    }

    private static synchronized EntityManagerFactory obterFabrica() {
        if (fabrica == null) {
            fabrica = Persistence.createEntityManagerFactory(UNIDADE_DE_PERSISTENCIA, lerConfiguracoesDoAmbiente());
            Runtime.getRuntime().addShutdownHook(new Thread(JPAFactory::fechar));
        }
        return fabrica;
    }

    private static Map<String, String> lerConfiguracoesDoAmbiente() {
        Map<String, String> configuracoes = new HashMap<>();
        sobrescreverSeDefinida(configuracoes, PROPRIEDADE_URL, ConnectionFactory.VARIAVEL_URL);
        sobrescreverSeDefinida(configuracoes, PROPRIEDADE_USUARIO, ConnectionFactory.VARIAVEL_USUARIO);
        sobrescreverSeDefinida(configuracoes, PROPRIEDADE_SENHA, ConnectionFactory.VARIAVEL_SENHA);
        return configuracoes;
    }

    private static void sobrescreverSeDefinida(Map<String, String> configuracoes,
                                               String propriedade, String variavelDeAmbiente) {
        String valor = System.getenv(variavelDeAmbiente);
        if (valor != null) {
            configuracoes.put(propriedade, valor);
        }
    }
}
