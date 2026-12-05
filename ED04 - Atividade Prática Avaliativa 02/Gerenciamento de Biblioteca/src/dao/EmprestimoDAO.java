package dao;

import exception.PersistenciaException;
import exception.RegraDeNegocioException;
import model.Emprestimo;
import model.SituacaoEmprestimo;

import java.time.LocalDate;
import java.util.List;

/**
 * Contrato de acesso aos emprestimos. Cada operacao que muda o estoque
 * (emprestar e devolver) acontece em uma unica transacao.
 */
public interface EmprestimoDAO {

    /**
     * Registra o emprestimo e diminui em um a quantidade disponivel do livro.
     *
     * @throws RegraDeNegocioException se o livro ou o usuario nao existirem,
     *                                 se nao houver exemplar ou se o prazo for invalido
     */
    Emprestimo registrarEmprestimo(int livroId, int usuarioId,
                                   LocalDate dataEmprestimo, LocalDate dataPrevistaDevolucao)
            throws PersistenciaException;

    /**
     * Registra a devolucao e aumenta em um a quantidade disponivel do livro.
     *
     * @throws RegraDeNegocioException se o emprestimo nao existir ou ja tiver sido devolvido
     */
    void registrarDevolucao(int emprestimoId, LocalDate dataDevolucao) throws PersistenciaException;

    /** Todos os emprestimos, dos mais recentes para os mais antigos. */
    List<Emprestimo> listar() throws PersistenciaException;

    List<Emprestimo> listarPorSituacao(SituacaoEmprestimo situacao) throws PersistenciaException;
}
