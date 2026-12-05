package view;

/**
 * Mensagens que uma tela sabe exibir ao usuario. Permite que o controller trate erros
 * de forma padronizada sem conhecer a tela concreta.
 */
public interface ExibidorDeMensagens {

    void mostrarInformacao(String mensagem);

    void mostrarAviso(String mensagem);

    void mostrarErro(String mensagem);
}
