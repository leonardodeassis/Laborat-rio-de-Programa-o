package dao;

import exception.PersistenciaException;
import model.Usuario;

import java.util.Optional;

/**
 * Contrato de acesso aos usuarios. Nesta entrega a unica responsabilidade e autenticar.
 */
public interface UsuarioDAO {

    /**
     * Procura o usuario pelo e-mail e confere a senha informada com o hash salvo.
     *
     * @return o usuario autenticado ou Optional vazio se o e-mail nao existir ou a senha estiver errada
     */
    Optional<Usuario> autenticar(String email, String senha) throws PersistenciaException;
}
