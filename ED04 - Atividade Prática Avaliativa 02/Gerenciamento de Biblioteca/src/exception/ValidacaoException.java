package exception;

/**
 * Lancada pelos controllers quando os dados informados pelo usuario sao invalidos.
 * A mensagem ja e escrita para ser exibida na tela.
 */
public class ValidacaoException extends RuntimeException {

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
