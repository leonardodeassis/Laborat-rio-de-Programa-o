package controller;

import exception.PersistenciaException;
import exception.RegraDeNegocioException;
import exception.ValidacaoException;
import view.ExibidorDeMensagens;

/**
 * Ponto unico de tratamento de erros dos controllers, para nao repetir try/catch em cada acao.
 *
 * - ValidacaoException e RegraDeNegocioException: problema do usuario, exibido como aviso.
 * - PersistenciaException: problema tecnico com o banco, exibido como erro.
 */
class ExecutorDeOperacoes {

    /** Acao de tela que pode falhar por validacao, regra de negocio ou persistencia. */
    @FunctionalInterface
    interface Operacao {
        void executar() throws PersistenciaException;
    }

    private final ExibidorDeMensagens tela;

    ExecutorDeOperacoes(ExibidorDeMensagens tela) {
        this.tela = tela;
    }

    void executar(Operacao operacao) {
        try {
            operacao.executar();
        } catch (ValidacaoException | RegraDeNegocioException e) {
            tela.mostrarAviso(e.getMessage());
        } catch (PersistenciaException e) {
            tela.mostrarErro("Erro ao acessar o banco de dados:\n" + e.getMessage());
            e.printStackTrace();
        }
    }
}
