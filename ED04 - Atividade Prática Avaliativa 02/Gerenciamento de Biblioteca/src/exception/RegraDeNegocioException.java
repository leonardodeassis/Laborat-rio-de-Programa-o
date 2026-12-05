package exception;

/**
 * Lancada quando uma regra do negocio da biblioteca e desrespeitada, por exemplo
 * emprestar um livro sem exemplares disponiveis. A mensagem ja e escrita para a tela.
 */
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }

    public RegraDeNegocioException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
