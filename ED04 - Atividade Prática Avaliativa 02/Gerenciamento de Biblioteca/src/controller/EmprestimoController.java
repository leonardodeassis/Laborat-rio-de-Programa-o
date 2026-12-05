package controller;

import dao.EmprestimoDAO;
import dao.LivroDAO;
import exception.PersistenciaException;
import exception.ValidacaoException;
import model.Emprestimo;
import model.Livro;
import model.SituacaoEmprestimo;
import model.Usuario;
import util.DataUtil;
import view.EmprestimoView;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

/**
 * Controla a tela de emprestimos: le e valida os dados informados, aciona os DAOs
 * e atualiza a EmprestimoView. O usuario responsavel e sempre quem fez o login.
 */
public class EmprestimoController {
    private static final int PRAZO_PADRAO_EM_DIAS = 14;

    private final EmprestimoView view;
    private final EmprestimoDAO emprestimoDAO;
    private final LivroDAO livroDAO;
    private final Usuario responsavel;
    private final ExecutorDeOperacoes executor;

    public EmprestimoController(EmprestimoView view, EmprestimoDAO emprestimoDAO,
                                LivroDAO livroDAO, Usuario responsavel) {
        this.view = view;
        this.emprestimoDAO = emprestimoDAO;
        this.livroDAO = livroDAO;
        this.responsavel = responsavel;
        this.executor = new ExecutorDeOperacoes(view);

        registrarEventos();
        view.definirDataPrevistaDevolucao(DataUtil.formatar(LocalDate.now().plusDays(PRAZO_PADRAO_EM_DIAS)));
        executor.executar(this::atualizarTela);
    }

    private void registrarEventos() {
        view.addRegistrarEmprestimoListener(evento -> executor.executar(this::registrarEmprestimo));
        view.addRegistrarDevolucaoListener(evento -> executor.executar(this::registrarDevolucao));
        view.addConsultarListener(evento -> executor.executar(this::listarEmprestimos));
    }

    // ----- Acoes do usuario -----

    private void registrarEmprestimo() throws PersistenciaException {
        Livro livro = exigirLivroSelecionado();
        LocalDate dataPrevista = lerData(view.getDataPrevistaDevolucao(), "Devolução prevista");

        emprestimoDAO.registrarEmprestimo(livro.getId(), responsavel.getId(), LocalDate.now(), dataPrevista);

        view.mostrarInformacao("Empréstimo registrado com sucesso.\n"
                + "Devolução prevista para " + DataUtil.formatar(dataPrevista) + ".");
        atualizarTela();
    }

    private void registrarDevolucao() throws PersistenciaException {
        Emprestimo selecionado = exigirEmprestimoSelecionado();

        emprestimoDAO.registrarDevolucao(selecionado.getId(), LocalDate.now());

        view.mostrarInformacao("Devolução registrada com sucesso.");
        atualizarTela();
    }

    /** Recarrega as duas partes da tela: o estoque mudou, entao a lista de livros tambem. */
    private void atualizarTela() throws PersistenciaException {
        view.exibirLivrosDisponiveis(livroDAO.listarDisponiveis());
        listarEmprestimos();
    }

    private void listarEmprestimos() throws PersistenciaException {
        Optional<SituacaoEmprestimo> filtro = view.getSituacaoFiltrada();

        List<Emprestimo> emprestimos = filtro.isPresent()
                ? emprestimoDAO.listarPorSituacao(filtro.get())
                : emprestimoDAO.listar();
        view.exibirEmprestimos(emprestimos);
    }

    // ----- Validacao dos dados -----

    private Livro exigirLivroSelecionado() {
        Livro livro = view.getLivroSelecionado();
        if (livro == null) {
            throw new ValidacaoException("Não há livro disponível para empréstimo.");
        }
        return livro;
    }

    private Emprestimo exigirEmprestimoSelecionado() {
        Emprestimo emprestimo = view.getEmprestimoSelecionado();
        if (emprestimo == null) {
            throw new ValidacaoException("Selecione um empréstimo na tabela para registrar a devolução.");
        }
        return emprestimo;
    }

    private LocalDate lerData(String texto, String nomeDoCampo) {
        if (texto.isEmpty()) {
            throw new ValidacaoException("O campo " + nomeDoCampo + " é obrigatório.");
        }

        try {
            return DataUtil.converter(texto);
        } catch (DateTimeParseException e) {
            throw new ValidacaoException("O campo " + nomeDoCampo + " deve ser uma data válida no formato dd/mm/aaaa.");
        }
    }
}
