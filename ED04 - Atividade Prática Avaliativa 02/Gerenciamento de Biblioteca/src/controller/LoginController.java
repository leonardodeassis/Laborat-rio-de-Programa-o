package controller;

import dao.UsuarioDAO;
import exception.PersistenciaException;
import model.Usuario;
import view.LoginView;
import view.MenuPrincipalView;

import java.util.Optional;

/**
 * Controla a tela de login: valida os campos, pede a autenticacao ao DAO
 * e, se as credenciais estiverem corretas, abre o menu principal.
 */
public class LoginController {
    private final LoginView view;
    private final UsuarioDAO usuarioDAO;

    public LoginController(LoginView view, UsuarioDAO usuarioDAO) {
        this.view = view;
        this.usuarioDAO = usuarioDAO;
        this.view.addEntrarListener(evento -> realizarLogin());
    }

    private void realizarLogin() {
        String email = view.getEmail();
        String senha = view.getSenha();

        if (email.isEmpty() || senha.isEmpty()) {
            view.exibirMensagemErro("Informe o e-mail e a senha.");
            return;
        }

        try {
            Optional<Usuario> usuario = usuarioDAO.autenticar(email, senha);
            if (usuario.isPresent()) {
                abrirMenuPrincipal(usuario.get());
            } else {
                view.exibirMensagemErro("E-mail ou senha inválidos.");
                view.limparSenha();
            }
        } catch (PersistenciaException e) {
            view.exibirMensagemErro("Não foi possível acessar o banco de dados.");
            e.printStackTrace();
        }
    }

    private void abrirMenuPrincipal(Usuario usuario) {
        MenuPrincipalView menuView = new MenuPrincipalView(usuario.getNome());
        new MenuPrincipalController(menuView, usuario);

        view.fechar();
        menuView.exibir();
    }
}
