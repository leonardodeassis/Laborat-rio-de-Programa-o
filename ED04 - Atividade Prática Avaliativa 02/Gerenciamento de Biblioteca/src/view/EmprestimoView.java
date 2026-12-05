package view;

import model.Emprestimo;
import model.Livro;
import model.SituacaoEmprestimo;
import util.DataUtil;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Tela de emprestimos e devolucoes. Nao acessa o banco nem valida regras:
 * so mostra os dados e avisa o controller quando o usuario clica em um botao.
 */
public class EmprestimoView extends JFrame implements ExibidorDeMensagens {
    private static final String[] COLUNAS_DA_TABELA =
            {"ID", "Livro", "Responsável", "Empréstimo", "Devolução prevista", "Devolvido em", "Situação"};
    private static final String OPCAO_TODOS = "Todos";
    private static final String TEXTO_EM_ATRASO = " (em atraso)";

    // Novo emprestimo
    private final JComboBox<Livro> comboLivros = new JComboBox<>();
    private final JTextField campoDataPrevista = new JTextField(10);
    private final JButton botaoRegistrarEmprestimo = new JButton("Registrar empréstimo");

    // Consulta e devolucao
    private final JComboBox<String> comboFiltroSituacao = criarComboDeFiltro();
    private final JButton botaoAtualizarLista = new JButton("Atualizar lista");
    private final JButton botaoRegistrarDevolucao = new JButton("Registrar devolução");

    private final DefaultTableModel modeloDaTabela = criarModeloDaTabela();
    private final JTable tabelaDeEmprestimos = new JTable(modeloDaTabela);

    /** Emprestimos exibidos na tabela, na mesma ordem das linhas. */
    private final List<Emprestimo> emprestimosExibidos = new ArrayList<>();

    public EmprestimoView(String nomeDoResponsavel) {
        super("Gerenciamento de Empréstimos");
        montarTela(nomeDoResponsavel);
    }

    private static DefaultTableModel criarModeloDaTabela() {
        return new DefaultTableModel(COLUNAS_DA_TABELA, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    /** O primeiro item e "Todos"; os demais seguem a ordem do enum SituacaoEmprestimo. */
    private static JComboBox<String> criarComboDeFiltro() {
        JComboBox<String> combo = new JComboBox<>();
        combo.addItem(OPCAO_TODOS);
        for (SituacaoEmprestimo situacao : SituacaoEmprestimo.values()) {
            combo.addItem(situacao.getDescricao());
        }
        return combo;
    }

    private void montarTela(String nomeDoResponsavel) {
        tabelaDeEmprestimos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ajustarLarguraDasColunas();
        comboLivros.setRenderer(criarRenderizadorDeLivros());

        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painel.add(criarPainelDoNovoEmprestimo(nomeDoResponsavel), BorderLayout.NORTH);
        painel.add(new JScrollPane(tabelaDeEmprestimos), BorderLayout.CENTER);
        painel.add(criarPainelDeConsulta(), BorderLayout.SOUTH);

        add(painel);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(980, 560);
        setLocationRelativeTo(null);
    }

    private void ajustarLarguraDasColunas() {
        int[] larguras = {40, 260, 150, 90, 120, 100, 150};
        for (int coluna = 0; coluna < larguras.length; coluna++) {
            tabelaDeEmprestimos.getColumnModel().getColumn(coluna).setPreferredWidth(larguras[coluna]);
        }
    }

    /** Mostra "Titulo (n disponiveis)" na lista de livros, sem mexer na classe Livro. */
    private DefaultListCellRenderer criarRenderizadorDeLivros() {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                          boolean selecionado, boolean comFoco) {
                super.getListCellRendererComponent(lista, valor, indice, selecionado, comFoco);
                if (valor instanceof Livro) {
                    Livro livro = (Livro) valor;
                    setText(livro.getTitulo() + " (" + livro.getQuantidade() + " disponíveis)");
                }
                return this;
            }
        };
    }

    private JPanel criarPainelDoNovoEmprestimo(String nomeDoResponsavel) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        painel.setBorder(BorderFactory.createTitledBorder("Novo empréstimo"));
        painel.add(new JLabel("Responsável: " + nomeDoResponsavel + "   |   Livro:"));
        painel.add(comboLivros);
        painel.add(new JLabel("Devolução prevista (dd/mm/aaaa):"));
        painel.add(campoDataPrevista);
        painel.add(botaoRegistrarEmprestimo);
        return painel;
    }

    private JPanel criarPainelDeConsulta() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        painel.add(new JLabel("Situação:"));
        painel.add(comboFiltroSituacao);
        painel.add(botaoAtualizarLista);
        painel.add(botaoRegistrarDevolucao);
        return painel;
    }

    // ----- Leitura dos campos (o controller valida e converte) -----

    /** @return o livro escolhido na lista ou null se nao houver nenhum disponivel */
    public Livro getLivroSelecionado() {
        return (Livro) comboLivros.getSelectedItem();
    }

    public String getDataPrevistaDevolucao() {
        return campoDataPrevista.getText().trim();
    }

    /** @return o emprestimo da linha selecionada ou null se nenhuma linha estiver selecionada */
    public Emprestimo getEmprestimoSelecionado() {
        int linha = tabelaDeEmprestimos.getSelectedRow();
        return linha < 0 ? null : emprestimosExibidos.get(linha);
    }

    /** @return a situacao escolhida no filtro ou vazio quando a opcao e "Todos" */
    public Optional<SituacaoEmprestimo> getSituacaoFiltrada() {
        int indice = comboFiltroSituacao.getSelectedIndex();
        if (indice <= 0) {
            return Optional.empty();
        }
        return Optional.of(SituacaoEmprestimo.values()[indice - 1]);
    }

    // ----- Atualizacao da tela -----

    public void exibirLivrosDisponiveis(List<Livro> livros) {
        comboLivros.removeAllItems();
        for (Livro livro : livros) {
            comboLivros.addItem(livro);
        }
    }

    public void exibirEmprestimos(List<Emprestimo> emprestimos) {
        emprestimosExibidos.clear();
        emprestimosExibidos.addAll(emprestimos);

        modeloDaTabela.setRowCount(0);
        LocalDate hoje = LocalDate.now();
        for (Emprestimo emprestimo : emprestimos) {
            modeloDaTabela.addRow(new Object[]{
                    emprestimo.getId(),
                    emprestimo.getLivro().getTitulo(),
                    emprestimo.getUsuario().getNome(),
                    DataUtil.formatar(emprestimo.getDataEmprestimo()),
                    DataUtil.formatar(emprestimo.getDataPrevistaDevolucao()),
                    DataUtil.formatar(emprestimo.getDataEfetivaDevolucao()),
                    descreverSituacao(emprestimo, hoje)});
        }
    }

    private String descreverSituacao(Emprestimo emprestimo, LocalDate hoje) {
        String descricao = emprestimo.getSituacao().getDescricao();
        return emprestimo.estaAtrasado(hoje) ? descricao + TEXTO_EM_ATRASO : descricao;
    }

    public void definirDataPrevistaDevolucao(String data) {
        campoDataPrevista.setText(data);
    }

    // ----- Mensagens -----

    @Override
    public void mostrarInformacao(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void mostrarAviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    @Override
    public void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    // ----- Registro dos eventos pelo controller -----

    public void addRegistrarEmprestimoListener(ActionListener listener) {
        botaoRegistrarEmprestimo.addActionListener(listener);
    }

    public void addRegistrarDevolucaoListener(ActionListener listener) {
        botaoRegistrarDevolucao.addActionListener(listener);
    }

    /** Disparado ao clicar em "Atualizar lista" ou ao trocar o filtro de situacao. */
    public void addConsultarListener(ActionListener listener) {
        botaoAtualizarLista.addActionListener(listener);
        comboFiltroSituacao.addActionListener(listener);
    }

    public void exibir() {
        setVisible(true);
    }
}
