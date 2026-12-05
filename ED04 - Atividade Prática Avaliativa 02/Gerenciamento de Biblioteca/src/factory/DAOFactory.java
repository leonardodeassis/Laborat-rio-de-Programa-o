package factory;

import dao.EmprestimoDAO;
import dao.LivroDAO;
import dao.UsuarioDAO;
import dao.jdbc.LivroDAOJDBC;
import dao.jdbc.UsuarioDAOJDBC;
import dao.jpa.EmprestimoDAOJPA;
import dao.jpa.LivroDAOJPA;
import dao.jpa.UsuarioDAOJPA;

/**
 * Padrao Factory: decide qual implementacao de DAO a aplicacao usa.
 *
 * Por padrao a persistencia e feita com JPA/Hibernate. Para comparar com a entrega 1,
 * defina a variavel de ambiente BIBLIOTECA_PERSISTENCIA=jdbc e os livros e usuarios
 * passam a ser acessados por JDBC, sem nenhuma mudanca em controllers ou views.
 *
 * O modulo de emprestimos existe apenas na versao JPA.
 */
public final class DAOFactory {
    private static final String VARIAVEL_PERSISTENCIA = "BIBLIOTECA_PERSISTENCIA";
    private static final String VALOR_JDBC = "jdbc";

    private DAOFactory() {
    }

    public static LivroDAO criarLivroDAO() {
        return usarJdbc() ? new LivroDAOJDBC() : new LivroDAOJPA();
    }

    public static UsuarioDAO criarUsuarioDAO() {
        return usarJdbc() ? new UsuarioDAOJDBC() : new UsuarioDAOJPA();
    }

    public static EmprestimoDAO criarEmprestimoDAO() {
        return new EmprestimoDAOJPA();
    }

    private static boolean usarJdbc() {
        return VALOR_JDBC.equalsIgnoreCase(System.getenv(VARIAVEL_PERSISTENCIA));
    }
}
