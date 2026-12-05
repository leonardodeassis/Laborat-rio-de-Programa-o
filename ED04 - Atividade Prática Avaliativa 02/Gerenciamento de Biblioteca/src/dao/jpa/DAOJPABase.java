package dao.jpa;

import exception.PersistenciaException;
import factory.JPAFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Base dos DAOs JPA: cuida do ciclo de vida do EntityManager e das transacoes,
 * para que cada DAO escreva apenas o que e especifico da sua entidade.
 *
 * Um EntityManager novo e criado a cada operacao e sempre fechado no final.
 * Nas gravacoes, a transacao recebe commit se tudo der certo e rollback se algo falhar.
 */
abstract class DAOJPABase {

    /** Executa uma consulta (sem transacao) e fecha o EntityManager. */
    protected <T> T executarConsulta(Function<EntityManager, T> consulta) throws PersistenciaException {
        EntityManager gerenciador = null;
        try {
            gerenciador = JPAFactory.criarEntityManager();
            return consulta.apply(gerenciador);
        } catch (PersistenceException e) {
            throw new PersistenciaException("Erro ao consultar o banco de dados (JPA).", e);
        } finally {
            fechar(gerenciador);
        }
    }

    /** Executa uma gravacao dentro de uma transacao e devolve o resultado da operacao. */
    protected <T> T executarEmTransacao(Function<EntityManager, T> operacao) throws PersistenciaException {
        EntityManager gerenciador = null;
        try {
            gerenciador = JPAFactory.criarEntityManager();
            gerenciador.getTransaction().begin();
            T resultado = operacao.apply(gerenciador);
            gerenciador.getTransaction().commit();
            return resultado;
        } catch (PersistenceException e) {
            throw new PersistenciaException("Erro ao gravar no banco de dados (JPA).", e);
        } finally {
            desfazerTransacaoPendente(gerenciador);
            fechar(gerenciador);
        }
    }

    /** Versao de executarEmTransacao para operacoes que nao devolvem nada. */
    protected void executarEmTransacaoSemRetorno(Consumer<EntityManager> operacao) throws PersistenciaException {
        executarEmTransacao(gerenciador -> {
            operacao.accept(gerenciador);
            return null;
        });
    }

    /** Se a operacao falhou antes do commit, a transacao ainda esta ativa e precisa de rollback. */
    private void desfazerTransacaoPendente(EntityManager gerenciador) {
        if (gerenciador != null && gerenciador.getTransaction().isActive()) {
            gerenciador.getTransaction().rollback();
        }
    }

    private void fechar(EntityManager gerenciador) {
        if (gerenciador != null && gerenciador.isOpen()) {
            gerenciador.close();
        }
    }
}
