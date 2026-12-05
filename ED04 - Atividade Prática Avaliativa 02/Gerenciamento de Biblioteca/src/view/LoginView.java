package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ActionListener;

/**
 * Tela de autenticacao. Apenas exibe os campos e repassa os eventos ao controller.
 */
public class LoginView extends JFrame {
    private final JTextField campoEmail = new JTextField(20);
    private final JPasswordField campoSenha = new JPasswordField(20);
    private final JButton botaoEntrar = new JButton("Entrar");
    private final JLabel rotuloMensagem = new JLabel(" ", JLabel.CENTER);

    public LoginView() {
        super("Biblioteca Conhecimento para Todos - Login");
        montarTela();
    }

    private void montarTela() {
        JPanel painel = new JPanel(new GridLayout(0, 1, 0, 8));
        painel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        rotuloMensagem.setForeground(Color.RED);

        painel.add(new JLabel("E-mail:"));
        painel.add(campoEmail);
        painel.add(new JLabel("Senha:"));
        painel.add(campoSenha);
        painel.add(botaoEntrar);
        painel.add(rotuloMensagem);

        add(painel);
        getRootPane().setDefaultButton(botaoEntrar);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(380, 330);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    public String getEmail() {
        return campoEmail.getText().trim();
    }

    public String getSenha() {
        return new String(campoSenha.getPassword());
    }

    public void addEntrarListener(ActionListener listener) {
        botaoEntrar.addActionListener(listener);
    }

    public void exibirMensagemErro(String mensagem) {
        rotuloMensagem.setText(mensagem);
    }

    public void limparSenha() {
        campoSenha.setText("");
    }

    public void exibir() {
        setVisible(true);
    }

    public void fechar() {
        dispose();
    }
}
