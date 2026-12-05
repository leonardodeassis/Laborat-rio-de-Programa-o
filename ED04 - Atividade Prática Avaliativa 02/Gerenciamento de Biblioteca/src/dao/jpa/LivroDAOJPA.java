package dao.jpa;

import dao.LivroDAO;
import exception.IsbnDuplicadoException;
import exception.LivroEmUsoException;
import exception.PersistenciaException;
import model.Livro;

import java.util.List;
import java.util.Optional;

/**
 * Implementacao do acesso aos livros com JPA/Hibernate. Nao existe SQL aqui:
 * as gravacoes usam o EntityManager e as consultas usam JPQL, que fala em
 * entidades e atributos (Livro, titulo) em vez de tabelas e colunas.
 */
public class LivroDAOJPA extends DAOJPABase implements LivroDAO {
    private static final String JPQL_LISTAR =
            "SELECT l FROM Livro l ORDER BY l.titulo";
    private static final String JPQL_LISTAR_DISPONIVEIS =
            "SELECT l FROM Livro l WHERE l.quantidade > 0 ORDER BY l.titulo";
    private static final String JPQL_PESQUISAR =
            "SELECT l FROM Livro l WHERE l.titulo LIKE :padrao OR l.autor LIKE :padrao ORDER BY l.titulo";

    @Override
    public Livro inserir(Livro livro) throws PersistenciaException {
        try {
            // persist torna o livro "gerenciado" e preenche o ID gerado pelo banco no proprio objeto.
            return executarEmTransacao(gerenciador -> {
                gerenciador.persist(livro);
                return livro;
            });
        } catch (PersistenciaException e) {
            if (e.foiViolacaoDeIntegridade()) {
                throw new IsbnDuplicadoException(livro.getIsbn(), e);
            }
            throw e;
        }
    }

    @Override
    public List<Livro> listar() throws PersistenciaException {
        return executarConsulta(gerenciador ->
                gerenciador.createQuery(JPQL_LISTAR, Livro.class).getResultList());
    }

    @Override
    public List<Livro> listarDisponiveis() throws PersistenciaException {
        return executarConsulta(gerenciador ->
                gerenciador.createQuery(JPQL_LISTAR_DISPONIVEIS, Livro.class).getResultList());
    }

    @Override
    public Optional<Livro> buscarPorId(int id) throws PersistenciaException {
        return executarConsulta(gerenciador ->
                Optional.ofNullable(gerenciador.find(Livro.class, id)));
    }

    @Override
    public List<Livro> pesquisarPorTituloOuAutor(String termo) throws PersistenciaException {
        return executarConsulta(gerenciador -> gerenciador
                .createQuery(JPQL_PESQUISAR, Livro.class)
                .setParameter("padrao", "%" + termo + "%")
                .getResultList());
    }

    @Override
    public boolean atualizar(Livro livro) throws PersistenciaException {
        try {
            return executarEmTransacao(gerenciador -> {
                Livro gerenciado = gerenciador.find(Livro.class, livro.getId());
                if (gerenciado == null) {
                    return false;
                }
                // Nao ha UPDATE explicito: ao alterar um objeto gerenciado, o Hibernate
                // percebe a mudanca (dirty checking) e grava no commit.
                gerenciado.atualizarDadosCadastrais(livro);
                return true;
            });
        } catch (PersistenciaException e) {
            if (e.foiViolacaoDeIntegridade()) {
                throw new IsbnDuplicadoException(livro.getIsbn(), e);
            }
            throw e;
        }
    }

    @Override
    public boolean excluir(int id) throws PersistenciaException {
        try {
            return executarEmTransacao(gerenciador -> {
                Livro gerenciado = gerenciador.find(Livro.class, id);
                if (gerenciado == null) {
                    return false;
                }
                gerenciador.remove(gerenciado);
                return true;
            });
        } catch (PersistenciaException e) {
            if (e.foiViolacaoDeIntegridade()) {
                throw new LivroEmUsoException(e);
            }
            throw e;
        }
    }
}
