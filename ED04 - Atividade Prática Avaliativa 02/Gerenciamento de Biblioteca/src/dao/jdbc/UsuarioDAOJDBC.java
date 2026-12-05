package dao.jdbc;

import dao.UsuarioDAO;
import database.DatabaseConnection;
import exception.PersistenciaException;
import model.Usuario;
import util.SenhaUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Implementacao JDBC do acesso a tabela usuario.
 */
public class UsuarioDAOJDBC implements UsuarioDAO {
    private static final String SQL_BUSCAR_POR_EMAIL =
            "SELECT id, nome, email, senha FROM usuario WHERE email = ?";

    @Override
    public Optional<Usuario> autenticar(String email, String senha) throws PersistenciaException {
        try (Connection conexao = DatabaseConnection.getInstance().getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_BUSCAR_POR_EMAIL)) {
            comando.setString(1, email);

            try (ResultSet resultado = comando.executeQuery()) {
                if (!resultado.next()) {
                    return Optional.empty();
                }

                Usuario usuario = converterParaUsuario(resultado);
                boolean senhaCorreta = SenhaUtil.senhaConfere(senha, usuario.getSenha());
                return senhaCorreta ? Optional.of(usuario) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao autenticar o usuário.", e);
        }
    }

    private Usuario converterParaUsuario(ResultSet resultado) throws SQLException {
        return new Usuario(
                resultado.getInt("id"),
                resultado.getString("nome"),
                resultado.getString("email"),
                resultado.getString("senha"));
    }
}
