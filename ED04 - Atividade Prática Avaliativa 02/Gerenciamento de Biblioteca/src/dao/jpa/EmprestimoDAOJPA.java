package dao.jpa;

import dao.EmprestimoDAO;
import exception.PersistenciaException;
import exception.RegraDeNegocioException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import model.Emprestimo;
import model.Livro;
import model.SituacaoEmprestimo;
import model.Usuario;

import java.time.LocalDate;
import java.util.List;

/**
 * Persistencia dos emprestimos com JPA/Hibernate.
 *
 * O emprestimo e o ajuste de estoque do livro acontecem na mesma transacao: ou as duas
 * coisas sao gravadas, ou nenhuma. As regras em si ficam nas entidades (Livro e Emprestimo).
 */
public class EmprestimoDAOJPA extends DAOJPABase implements EmprestimoDAO {
    /** JOIN FETCH traz livro e usuario na mesma consulta, evitando LazyInitializationException na tela. */
    private static final String JPQL_LISTAR =
            "SELECT e FROM Emprestimo e JOIN FETCH e.livro JOIN FETCH e.usuario "
                    + "ORDER BY e.dataEmprestimo DESC, e.id DESC";
    private static final String JPQL_LISTAR_POR_SITUACAO =
            "SELECT e FROM Emprestimo e JOIN FETCH e.livro JOIN FETCH e.usuario "
                    + "WHERE e.situacao = :situacao ORDER BY e.dataEmprestimo DESC, e.id DESC";

    @Override
    public Emprestimo registrarEmprestimo(int livroId, int usuarioId,
                                          LocalDate dataEmprestimo, LocalDate dataPrevistaDevolucao)
            throws PersistenciaException {
        return executarEmTransacao(gerenciador -> {
            Livro livro = buscarLivroComBloqueio(gerenciador, livroId);
            Usuario usuario = gerenciador.find(Usuario.class, usuarioId);
            if (usuario == null) {
                throw new RegraDeNegocioException("O usuário responsável pelo empréstimo não foi encontrado.");
            }

            Emprestimo emprestimo = Emprestimo.registrar(livro, usuario, dataEmprestimo, dataPrevistaDevolucao);
            gerenciador.persist(emprestimo);
            // A quantidade do livro mudou: o Hibernate grava o UPDATE junto com o INSERT, no commit.
            return emprestimo;
        });
    }

    @Override
    public void registrarDevolucao(int emprestimoId, LocalDate dataDevolucao) throws PersistenciaException {
        executarEmTransacaoSemRetorno(gerenciador -> {
            Emprestimo emprestimo = gerenciador.find(Emprestimo.class, emprestimoId);
            if (emprestimo == null) {
                throw new RegraDeNegocioException("O empréstimo não foi encontrado.");
            }

            buscarLivroComBloqueio(gerenciador, emprestimo.getLivro().getId());
            emprestimo.registrarDevolucao(dataDevolucao);
        });
    }

    @Override
    public List<Emprestimo> listar() throws PersistenciaException {
        return executarConsulta(gerenciador ->
                gerenciador.createQuery(JPQL_LISTAR, Emprestimo.class).getResultList());
    }

    @Override
    public List<Emprestimo> listarPorSituacao(SituacaoEmprestimo situacao) throws PersistenciaException {
        return executarConsulta(gerenciador -> gerenciador
                .createQuery(JPQL_LISTAR_POR_SITUACAO, Emprestimo.class)
                .setParameter("situacao", situacao)
                .getResultList());
    }

    /**
     * Le o livro travando a linha no banco (SELECT ... FOR UPDATE). Assim, dois emprestimos
     * simultaneos do ultimo exemplar nao passam juntos pela verificacao de estoque.
     */
    private Livro buscarLivroComBloqueio(EntityManager gerenciador, int livroId) {
        Livro livro = gerenciador.find(Livro.class, livroId, LockModeType.PESSIMISTIC_WRITE);
        if (livro == null) {
            throw new RegraDeNegocioException("O livro não foi encontrado. Ele pode ter sido excluído.");
        }
        return livro;
    }
}
