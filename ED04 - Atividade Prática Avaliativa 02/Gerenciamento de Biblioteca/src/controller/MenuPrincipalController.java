package controller;

import factory.DAOFactory;
import model.Usuario;
import view.EmprestimoView;
import view.LivroView;
import view.MenuPrincipalView;

/**
 * Controla o menu principal: abre os modulos do sistema e encerra a aplicacao.
 */
public class MenuPrincipalController {
    private final MenuPrincipalView view;
    private final Usuario usuarioLogado;
    private LivroView livroView;
    private EmprestimoView emprestimoView;

    public MenuPrincipalController(MenuPrincipalView view, Usuario usuarioLogado) {
        this.view = view;
        this.usuarioLogado = usuarioLogado;
        this.view.addGerenciarLivrosListener(evento -> abrirGerenciamentoDeLivros());
        this.view.addGerenciarEmprestimosListener(evento -> abrirGerenciamentoDeEmprestimos());
        this.view.addSairListener(evento -> System.exit(0));
    }

    private void abrirGerenciamentoDeLivros() {
        // Evita abrir varias janelas de livros ao clicar mais de uma vez.
        if (livroView != null && livroView.isDisplayable()) {
            livroView.toFront();
            return;
        }

        livroView = new LivroView();
        new LivroController(livroView, DAOFactory.criarLivroDAO());
        livroView.exibir();
    }

    private void abrirGerenciamentoDeEmprestimos() {
        if (emprestimoView != null && emprestimoView.isDisplayable()) {
            emprestimoView.toFront();
            return;
        }

        emprestimoView = new EmprestimoView(usuarioLogado.getNome());
        new EmprestimoController(emprestimoView, DAOFactory.criarEmprestimoDAO(),
                DAOFactory.criarLivroDAO(), usuarioLogado);
        emprestimoView.exibir();
    }
}
