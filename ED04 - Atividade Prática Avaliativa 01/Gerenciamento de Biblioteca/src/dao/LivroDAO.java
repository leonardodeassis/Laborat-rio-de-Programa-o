package dao;

import database.DatabaseConnection;
import model.Livro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acesso a tabela livro. Todo o SQL do acervo fica concentrado nesta classe.
 */
public class LivroDAO {
    private static final String COLUNAS = "id, titulo, autor, editora, ano_publicacao, isbn, quantidade";

    private static final String SQL_INSERIR =
            "INSERT INTO livro (titulo, autor, editora, ano_publicacao, isbn, quantidade) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_LISTAR =
            "SELECT " + COLUNAS + " FROM livro ORDER BY titulo";
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT " + COLUNAS + " FROM livro WHERE id = ?";
    private static final String SQL_PESQUISAR =
            "SELECT " + COLUNAS + " FROM livro WHERE titulo LIKE ? OR autor LIKE ? ORDER BY titulo";
    private static final String SQL_ATUALIZAR =
            "UPDATE livro SET titulo = ?, autor = ?, editora = ?, ano_publicacao = ?, "
                    + "isbn = ?, quantidade = ? WHERE id = ?";
    private static final String SQL_EXCLUIR =
            "DELETE FROM livro WHERE id = ?";

    /** Grava o livro e devolve uma copia ja com o ID gerado pelo banco. */
    public Livro inserir(Livro livro) throws SQLException {
        try (Connection conexao = DatabaseConnection.getInstance().getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {
            preencherDadosDoLivro(comando, livro);
            comando.executeUpdate();

            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    return new Livro(chaves.getInt(1), livro.getTitulo(), livro.getAutor(),
                            livro.getEditora(), livro.getAnoPublicacao(), livro.getIsbn(),
                            livro.getQuantidade());
                }
            }
        }
        throw new SQLException("O livro foi inserido, mas o banco nao retornou o ID gerado.");
    }

    public List<Livro> listar() throws SQLException {
        try (Connection conexao = DatabaseConnection.getInstance().getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_LISTAR);
             ResultSet resultado = comando.executeQuery()) {
            return converterParaLista(resultado);
        }
    }

    public Optional<Livro> buscarPorId(int id) throws SQLException {
        try (Connection conexao = DatabaseConnection.getInstance().getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_BUSCAR_POR_ID)) {
            comando.setInt(1, id);

            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next()
                        ? Optional.of(converterParaLivro(resultado))
                        : Optional.empty();
            }
        }
    }

    /** Busca livros cujo titulo ou autor contenham o termo informado. */
    public List<Livro> pesquisarPorTituloOuAutor(String termo) throws SQLException {
        String padrao = "%" + termo + "%";

        try (Connection conexao = DatabaseConnection.getInstance().getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_PESQUISAR)) {
            comando.setString(1, padrao);
            comando.setString(2, padrao);

            try (ResultSet resultado = comando.executeQuery()) {
                return converterParaLista(resultado);
            }
        }
    }

    /** @return true se o livro existia e foi atualizado */
    public boolean atualizar(Livro livro) throws SQLException {
        try (Connection conexao = DatabaseConnection.getInstance().getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_ATUALIZAR)) {
            int proximoParametro = preencherDadosDoLivro(comando, livro);
            comando.setInt(proximoParametro, livro.getId());

            return comando.executeUpdate() > 0;
        }
    }

    /** @return true se o livro existia e foi excluido */
    public boolean excluir(int id) throws SQLException {
        try (Connection conexao = DatabaseConnection.getInstance().getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_EXCLUIR)) {
            comando.setInt(1, id);

            return comando.executeUpdate() > 0;
        }
    }

    /**
     * Preenche os seis parametros comuns ao INSERT e ao UPDATE.
     *
     * @return o indice do proximo parametro livre (usado pelo WHERE do UPDATE)
     */
    private int preencherDadosDoLivro(PreparedStatement comando, Livro livro) throws SQLException {
        comando.setString(1, livro.getTitulo());
        comando.setString(2, livro.getAutor());
        comando.setString(3, livro.getEditora());
        comando.setInt(4, livro.getAnoPublicacao());
        comando.setString(5, livro.getIsbn());
        comando.setInt(6, livro.getQuantidade());
        return 7;
    }

    private List<Livro> converterParaLista(ResultSet resultado) throws SQLException {
        List<Livro> livros = new ArrayList<>();
        while (resultado.next()) {
            livros.add(converterParaLivro(resultado));
        }
        return livros;
    }

    private Livro converterParaLivro(ResultSet resultado) throws SQLException {
        return new Livro(
                resultado.getInt("id"),
                resultado.getString("titulo"),
                resultado.getString("autor"),
                resultado.getString("editora"),
                resultado.getInt("ano_publicacao"),
                resultado.getString("isbn"),
                resultado.getInt("quantidade"));
    }
}
