package dao.jpa;

import dao.UsuarioDAO;
import exception.PersistenciaException;
import model.Usuario;
import util.SenhaUtil;

import java.util.Optional;

/**
 * Implementacao do acesso aos usuarios com JPA/Hibernate.
 */
public class UsuarioDAOJPA extends DAOJPABase implements UsuarioDAO {
    private static final String JPQL_BUSCAR_POR_EMAIL =
            "SELECT u FROM Usuario u WHERE u.email = :email";

    @Override
    public Optional<Usuario> autenticar(String email, String senha) throws PersistenciaException {
        Optional<Usuario> usuario = executarConsulta(gerenciador -> gerenciador
                .createQuery(JPQL_BUSCAR_POR_EMAIL, Usuario.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst());

        return usuario.filter(encontrado -> SenhaUtil.senhaConfere(senha, encontrado.getSenha()));
    }
}
