import controller.LoginController;
import factory.DAOFactory;
import view.LoginView;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Ponto de entrada da aplicacao: monta a tela de login e o seu controller.
 */
public class Main {

    public static void main(String[] args) {
        usarAparenciaDoSistema();
        SwingUtilities.invokeLater(Main::abrirTelaDeLogin);
    }

    private static void abrirTelaDeLogin() {
        LoginView loginView = new LoginView();
        new LoginController(loginView, DAOFactory.criarUsuarioDAO());
        loginView.exibir();
    }

    private static void usarAparenciaDoSistema() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Se falhar, o Swing usa a aparencia padrao e a aplicacao funciona normalmente.
            System.err.println("Nao foi possivel aplicar a aparencia do sistema: " + e.getMessage());
        }
    }
}
