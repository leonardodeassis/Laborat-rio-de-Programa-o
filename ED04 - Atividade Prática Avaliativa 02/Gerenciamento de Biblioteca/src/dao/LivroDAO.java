package dao;

import exception.IsbnDuplicadoException;
import exception.LivroEmUsoException;
import exception.PersistenciaException;
import model.Livro;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acesso aos livros. Controllers dependem apenas desta interface,
 * entao nao sabem se os dados vem de JDBC (LivroDAOJDBC) ou de JPA (LivroDAOJPA).
 */
public interface LivroDAO {

    /**
     * Grava um livro novo.
     *
     * @return o livro ja com o ID gerado pelo banco
     * @throws IsbnDuplicadoException se ja existir um livro com o mesmo ISBN
     */
    Livro inserir(Livro livro) throws PersistenciaException;

    List<Livro> listar() throws PersistenciaException;

    /** Lista apenas os livros que ainda possuem exemplares para emprestar. */
    List<Livro> listarDisponiveis() throws PersistenciaException;

    Optional<Livro> buscarPorId(int id) throws PersistenciaException;

    /** Busca livros cujo titulo ou autor contenham o termo informado. */
    List<Livro> pesquisarPorTituloOuAutor(String termo) throws PersistenciaException;

    /**
     * @return true se o livro existia e foi atualizado
     * @throws IsbnDuplicadoException se o novo ISBN ja pertencer a outro livro
     */
    boolean atualizar(Livro livro) throws PersistenciaException;

    /**
     * @return true se o livro existia e foi excluido
     * @throws LivroEmUsoException se o livro possuir emprestimos registrados
     */
    boolean excluir(int id) throws PersistenciaException;
}
