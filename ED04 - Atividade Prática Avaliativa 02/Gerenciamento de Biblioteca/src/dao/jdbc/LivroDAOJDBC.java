package dao.jdbc;

import dao.LivroDAO;
import database.DatabaseConnection;
import exception.IsbnDuplicadoException;
import exception.LivroEmUsoException;
import exception.PersistenciaException;
import model.Livro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacao JDBC do acesso a tabela livro (mantida da entrega 1 para fins de comparacao
 * com o LivroDAOJPA). Todo o SQL do acervo fica concentrado nesta classe.
 */
public class LivroDAOJDBC implements LivroDAO {
    private static final String COLUNAS = "id, titulo, autor, editora, ano_publicacao, isbn, quantidade";

    private static final String SQL_INSERIR =
            "INSERT INTO livro (titulo, autor, editora, ano_publicacao, isbn, quantidade) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_LISTAR =
            "SELECT " + COLUNAS + " FROM livro ORDER BY titulo";
    private static final String SQL_LISTAR_DISPONIVEIS =
            "SELECT " + COLUNAS + " FROM livro WHERE quantidade > 0 ORDER BY titulo";
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT " + COLUNAS + " FROM livro WHERE id = ?";
    private static final String SQL_PESQUISAR =
            "SELECT " + COLUNAS + " FROM livro WHERE titulo LIKE ? OR autor LIKE ? ORDER BY titulo";
    private static final String SQL_ATUALIZAR =
            "UPDATE livro SET titulo = ?, autor = ?, editora = ?, ano_publicacao = ?, "
                    + "isbn = ?, quantidade = ? WHERE id = ?";
    private static final String SQL_EXCLUIR =
            "DELETE FROM livro WHERE id = ?";

    @Override
    public Livro inserir(Livro livro) throws PersistenciaException {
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
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IsbnDuplicadoException(livro.getIsbn(), e);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir o livro.", e);
        }
        throw new PersistenciaException("O livro foi inserido, mas o banco não retornou o ID gerado.");
    }

    @Override
    public List<Livro> listar() throws PersistenciaException {
        return executarListagem(SQL_LISTAR);
    }

    @Override
    public List<Livro> listarDisponiveis() throws PersistenciaException {
        return executarListagem(SQL_LISTAR_DISPONIVEIS);
    }

    @Override
    public Optional<Livro> buscarPorId(int id) throws PersistenciaException {
        try (Connection conexao = DatabaseConnection.getInstance().getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_BUSCAR_POR_ID)) {
            comando.setInt(1, id);

            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next()
                        ? Optional.of(converterParaLivro(resultado))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar o livro pelo ID.", e);
        }
    }

    @Override
    public List<Livro> pesquisarPorTituloOuAutor(String termo) throws PersistenciaException {
        String padrao = "%" + termo + "%";

        try (Connection conexao = DatabaseConnection.getInstance().getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_PESQUISAR)) {
            comando.setString(1, padrao);
            comando.setString(2, padrao);

            try (ResultSet resultado = comando.executeQuery()) {
                return converterParaLista(resultado);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao pesquisar livros.", e);
        }
    }

    @Override
    public boolean atualizar(Livro livro) throws PersistenciaException {
        try (Connection conexao = DatabaseConnection.getInstance().getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_ATUALIZAR)) {
            int proximoParametro = preencherDadosDoLivro(comando, livro);
            comando.setInt(proximoParametro, livro.getId());

            return comando.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IsbnDuplicadoException(livro.getIsbn(), e);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar o livro.", e);
        }
    }

    @Override
    public boolean excluir(int id) throws PersistenciaException {
        try (Connection conexao = DatabaseConnection.getInstance().getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_EXCLUIR)) {
            comando.setInt(1, id);

            return comando.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new LivroEmUsoException(e);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir o livro.", e);
        }
    }

    private List<Livro> executarListagem(String sql) throws PersistenciaException {
        try (Connection conexao = DatabaseConnection.getInstance().getConnection();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            return converterParaLista(resultado);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar os livros.", e);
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
