package exception;

import java.sql.SQLIntegrityConstraintViolationException;

/**
 * Erro tecnico de persistencia (banco fora do ar, SQL invalido, falha de transacao...).
 *
 * Existe para que o resto da aplicacao nao precise conhecer SQLException (JDBC)
 * nem PersistenceException (JPA): os DAOs convertem o erro original nesta excecao.
 */
public class PersistenciaException extends Exception {

    public PersistenciaException(String mensagem) {
        super(mensagem);
    }

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    /**
     * Percorre a cadeia de causas procurando uma violacao de restricao do banco
     * (UNIQUE, FOREIGN KEY...). Serve tanto para o JDBC quanto para o Hibernate,
     * que embrulha a excecao do driver dentro de outras.
     */
    public boolean foiViolacaoDeIntegridade() {
        Throwable causa = getCause();
        while (causa != null) {
            if (causa instanceof SQLIntegrityConstraintViolationException) {
                return true;
            }
            causa = causa.getCause();
        }
        return false;
    }
}
