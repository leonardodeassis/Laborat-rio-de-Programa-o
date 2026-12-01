package dao;

import database.DatabaseConnection;
import model.Usuario;
import util.SenhaUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Acesso a tabela usuario. Nesta entrega a unica responsabilidade e autenticar.
 */
public class UsuarioDAO {
    private static final String SQL_BUSCAR_POR_EMAIL =
            "SELECT id, nome, email, senha FROM usuario WHERE email = ?";

    /**
     * Procura o usuario pelo e-mail e confere a senha informada com o hash salvo.
     *
     * @return o usuario autenticado ou Optional vazio se o e-mail nao existir ou a senha estiver errada
     */
    public Optional<Usuario> autenticar(String email, String senha) throws SQLException {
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
