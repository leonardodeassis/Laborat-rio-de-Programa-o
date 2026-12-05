package exception;

/**
 * Lancada pelos DAOs ao tentar excluir um livro que possui emprestimos registrados.
 */
public class LivroEmUsoException extends RegraDeNegocioException {

    public LivroEmUsoException(Throwable causa) {
        super("Não é possível excluir o livro porque existem empréstimos registrados para ele.", causa);
    }
}
