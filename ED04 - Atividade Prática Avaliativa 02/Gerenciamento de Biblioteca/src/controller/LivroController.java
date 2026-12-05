package controller;

import dao.LivroDAO;
import exception.PersistenciaException;
import exception.ValidacaoException;
import model.Livro;
import view.LivroView;

import java.time.Year;
import java.util.List;
import java.util.Optional;

/**
 * Controla a tela de livros: recebe as acoes do usuario, valida os dados,
 * aciona o LivroDAO e atualiza a LivroView com o resultado.
 */
public class LivroController {
    private static final int TAMANHO_MAXIMO_TITULO = 150;
    private static final int TAMANHO_MAXIMO_AUTOR = 100;
    private static final int TAMANHO_MAXIMO_EDITORA = 100;
    private static final int TAMANHO_MAXIMO_ISBN = 20;
    private static final int ANO_MINIMO_DE_PUBLICACAO = 1000;

    private final LivroView view;
    private final LivroDAO livroDAO;
    private final ExecutorDeOperacoes executor;

    public LivroController(LivroView view, LivroDAO livroDAO) {
        this.view = view;
        this.livroDAO = livroDAO;
        this.executor = new ExecutorDeOperacoes(view);

        registrarEventos();
        executor.executar(this::listarTodos);
    }

    private void registrarEventos() {
        view.addCadastrarListener(evento -> executor.executar(this::cadastrar));
        view.addAtualizarListener(evento -> executor.executar(this::atualizar));
        view.addExcluirListener(evento -> executor.executar(this::excluir));
        view.addPesquisarListener(evento -> executor.executar(this::pesquisar));
        view.addConsultarPorIdListener(evento -> executor.executar(this::consultarPorId));
        view.addListarTodosListener(evento -> executor.executar(this::listarTodos));
        view.addLimparListener(evento -> view.limparFormulario());
    }

    // ----- Acoes do usuario -----

    private void cadastrar() throws PersistenciaException {
        Livro novoLivro = lerLivroDoFormulario(null);
        livroDAO.inserir(novoLivro);

        view.mostrarInformacao("Livro cadastrado com sucesso.");
        listarTodos();
    }

    private void atualizar() throws PersistenciaException {
        Livro selecionado = exigirLivroSelecionado("atualizar");
        Livro livroAtualizado = lerLivroDoFormulario(selecionado.getId());

        if (livroDAO.atualizar(livroAtualizado)) {
            view.mostrarInformacao("Livro atualizado com sucesso.");
        } else {
            view.mostrarAviso("O livro não foi encontrado. Ele pode ter sido excluído.");
        }
        listarTodos();
    }

    private void excluir() throws PersistenciaException {
        Livro selecionado = exigirLivroSelecionado("excluir");
        if (!view.confirmarExclusao(selecionado.getTitulo())) {
            return;
        }

        if (livroDAO.excluir(selecionado.getId())) {
            view.mostrarInformacao("Livro excluído com sucesso.");
        } else {
            view.mostrarAviso("O livro não foi encontrado. Ele pode já ter sido excluído.");
        }
        listarTodos();
    }

    private void listarTodos() throws PersistenciaException {
        exibirLivros(livroDAO.listar());
    }

    private void pesquisar() throws PersistenciaException {
        String termo = view.getTermoDeBusca();
        if (termo.isEmpty()) {
            listarTodos();
            return;
        }

        List<Livro> encontrados = livroDAO.pesquisarPorTituloOuAutor(termo);
        exibirLivros(encontrados);
        if (encontrados.isEmpty()) {
            view.mostrarInformacao("Nenhum livro encontrado para \"" + termo + "\".");
        }
    }

    private void consultarPorId() throws PersistenciaException {
        int id = converterParaInteiro(view.getIdParaConsulta(), "ID");

        Optional<Livro> livro = livroDAO.buscarPorId(id);
        if (livro.isPresent()) {
            exibirLivros(List.of(livro.get()));
        } else {
            view.mostrarInformacao("Nenhum livro encontrado com o ID " + id + ".");
        }
    }

    private void exibirLivros(List<Livro> livros) {
        view.exibirLivros(livros);
        view.limparFormulario();
    }

    // ----- Validacao dos dados -----

    private Livro exigirLivroSelecionado(String acao) {
        Livro selecionado = view.getLivroSelecionado();
        if (selecionado == null) {
            throw new ValidacaoException("Selecione um livro na tabela para " + acao + ".");
        }
        return selecionado;
    }

    private Livro lerLivroDoFormulario(Integer id) {
        String titulo = exigirTexto(view.getTitulo(), "Título", TAMANHO_MAXIMO_TITULO);
        String autor = exigirTexto(view.getAutor(), "Autor", TAMANHO_MAXIMO_AUTOR);
        String editora = exigirTexto(view.getEditora(), "Editora", TAMANHO_MAXIMO_EDITORA);
        String isbn = exigirTexto(view.getIsbn(), "ISBN", TAMANHO_MAXIMO_ISBN);
        int anoPublicacao = lerAnoDePublicacao(view.getAnoPublicacao());
        int quantidade = lerQuantidade(view.getQuantidade());

        return new Livro(id, titulo, autor, editora, anoPublicacao, isbn, quantidade);
    }

    private String exigirTexto(String valor, String nomeDoCampo, int tamanhoMaximo) {
        if (valor.isEmpty()) {
            throw new ValidacaoException("O campo " + nomeDoCampo + " é obrigatório.");
        }
        if (valor.length() > tamanhoMaximo) {
            throw new ValidacaoException("O campo " + nomeDoCampo
                    + " deve ter no máximo " + tamanhoMaximo + " caracteres.");
        }
        return valor;
    }

    private int lerAnoDePublicacao(String texto) {
        int ano = converterParaInteiro(texto, "Ano de publicação");
        int anoAtual = Year.now().getValue();

        if (ano < ANO_MINIMO_DE_PUBLICACAO || ano > anoAtual) {
            throw new ValidacaoException("O ano de publicação deve estar entre "
                    + ANO_MINIMO_DE_PUBLICACAO + " e " + anoAtual + ".");
        }
        return ano;
    }

    private int lerQuantidade(String texto) {
        int quantidade = converterParaInteiro(texto, "Quantidade");
        if (quantidade < 0) {
            throw new ValidacaoException("A quantidade não pode ser negativa.");
        }
        return quantidade;
    }

    private int converterParaInteiro(String texto, String nomeDoCampo) {
        if (texto.isEmpty()) {
            throw new ValidacaoException("O campo " + nomeDoCampo + " é obrigatório.");
        }

        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new ValidacaoException("O campo " + nomeDoCampo + " deve conter apenas números inteiros.");
        }
    }
}
