package exception;

/**
 * Lancada pelos DAOs ao tentar gravar um livro cujo ISBN ja existe no acervo.
 */
public class IsbnDuplicadoException extends RegraDeNegocioException {

    public IsbnDuplicadoException(String isbn, Throwable causa) {
        super("Já existe um livro cadastrado com o ISBN " + isbn + ".", causa);
    }
}
