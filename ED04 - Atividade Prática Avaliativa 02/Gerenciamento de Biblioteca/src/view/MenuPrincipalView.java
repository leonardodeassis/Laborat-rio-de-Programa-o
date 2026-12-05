package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;

/**
 * Tela principal exibida apos o login, com o acesso aos modulos do sistema.
 */
public class MenuPrincipalView extends JFrame {
    private final JButton botaoGerenciarLivros = new JButton("Gerenciar livros");
    private final JButton botaoGerenciarEmprestimos = new JButton("Gerenciar empréstimos");
    private final JButton botaoSair = new JButton("Sair");

    public MenuPrincipalView(String nomeDoUsuario) {
        super("Biblioteca Conhecimento para Todos");
        montarTela(nomeDoUsuario);
    }

    private void montarTela(String nomeDoUsuario) {
        JLabel rotuloBoasVindas = new JLabel("Bem-vindo(a), " + nomeDoUsuario + "!", JLabel.CENTER);

        JPanel painelBotoes = new JPanel(new GridLayout(3, 1, 0, 10));
        painelBotoes.add(botaoGerenciarLivros);
        painelBotoes.add(botaoGerenciarEmprestimos);
        painelBotoes.add(botaoSair);

        JPanel painel = new JPanel(new BorderLayout(0, 20));
        painel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        painel.add(rotuloBoasVindas, BorderLayout.NORTH);
        painel.add(painelBotoes, BorderLayout.CENTER);

        add(painel);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
    }

    public void addGerenciarLivrosListener(ActionListener listener) {
        botaoGerenciarLivros.addActionListener(listener);
    }

    public void addGerenciarEmprestimosListener(ActionListener listener) {
        botaoGerenciarEmprestimos.addActionListener(listener);
    }

    public void addSairListener(ActionListener listener) {
        botaoSair.addActionListener(listener);
    }

    public void exibir() {
        setVisible(true);
    }
}
