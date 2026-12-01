package controller;

import dao.LivroDAO;
import view.LivroView;
import view.MenuPrincipalView;

/**
 * Controla o menu principal: abre os modulos do sistema e encerra a aplicacao.
 */
public class MenuPrincipalController {
    private final MenuPrincipalView view;
    private LivroView livroView;

    public MenuPrincipalController(MenuPrincipalView view) {
        this.view = view;
        this.view.addGerenciarLivrosListener(evento -> abrirGerenciamentoDeLivros());
        this.view.addSairListener(evento -> System.exit(0));
    }

    private void abrirGerenciamentoDeLivros() {
        // Evita abrir varias janelas de livros ao clicar mais de uma vez.
        if (livroView != null && livroView.isDisplayable()) {
            livroView.toFront();
            return;
        }

        livroView = new LivroView();
        new LivroController(livroView, new LivroDAO());
        livroView.exibir();
    }
}
