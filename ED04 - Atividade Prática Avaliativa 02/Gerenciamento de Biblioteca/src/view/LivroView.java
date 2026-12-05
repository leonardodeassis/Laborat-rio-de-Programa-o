package view;

import model.Livro;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Tela de gerenciamento do acervo. Nao acessa o banco nem valida regras:
 * so mostra os dados e avisa o controller quando o usuario clica em um botao.
 */
public class LivroView extends JFrame implements ExibidorDeMensagens {
    private static final String[] COLUNAS_DA_TABELA =
            {"ID", "Título", "Autor", "Editora", "Ano", "ISBN", "Qtd."};

    // Busca
    private final JTextField campoBusca = new JTextField(18);
    private final JButton botaoPesquisar = new JButton("Pesquisar");
    private final JTextField campoConsultaId = new JTextField(5);
    private final JButton botaoConsultarId = new JButton("Consultar por ID");
    private final JButton botaoListarTodos = new JButton("Listar todos");

    // Formulario
    private final JTextField campoId = new JTextField();
    private final JTextField campoTitulo = new JTextField();
    private final JTextField campoAutor = new JTextField();
    private final JTextField campoEditora = new JTextField();
    private final JTextField campoAnoPublicacao = new JTextField();
    private final JTextField campoIsbn = new JTextField();
    private final JTextField campoQuantidade = new JTextField();

    // Acoes
    private final JButton botaoCadastrar = new JButton("Cadastrar");
    private final JButton botaoAtualizar = new JButton("Atualizar");
    private final JButton botaoExcluir = new JButton("Excluir");
    private final JButton botaoLimpar = new JButton("Limpar formulário");

    private final DefaultTableModel modeloDaTabela = criarModeloDaTabela();
    private final JTable tabelaDeLivros = new JTable(modeloDaTabela);

    /** Livros exibidos na tabela, na mesma ordem das linhas. */
    private final List<Livro> livrosExibidos = new ArrayList<>();
    private Livro livroSelecionado;

    public LivroView() {
        super("Gerenciamento de Livros");
        montarTela();
        registrarSelecaoDaTabela();
    }

    private static DefaultTableModel criarModeloDaTabela() {
        return new DefaultTableModel(COLUNAS_DA_TABELA, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    private void montarTela() {
        tabelaDeLivros.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ajustarLarguraDasColunas();
        campoId.setEditable(false);

        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painel.add(criarPainelDeBusca(), BorderLayout.NORTH);
        painel.add(new JScrollPane(tabelaDeLivros), BorderLayout.CENTER);
        painel.add(criarPainelInferior(), BorderLayout.SOUTH);

        add(painel);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
    }

    /** Colunas numericas ficam estreitas para sobrar espaco para titulo, autor e editora. */
    private void ajustarLarguraDasColunas() {
        int[] larguras = {50, 260, 160, 160, 60, 130, 50};
        for (int coluna = 0; coluna < larguras.length; coluna++) {
            tabelaDeLivros.getColumnModel().getColumn(coluna).setPreferredWidth(larguras[coluna]);
        }
    }

    private JPanel criarPainelDeBusca() {
        JPanel painelDeBusca = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        painelDeBusca.add(new JLabel("Título ou autor:"));
        painelDeBusca.add(campoBusca);
        painelDeBusca.add(botaoPesquisar);
        painelDeBusca.add(new JLabel("   ID:"));
        painelDeBusca.add(campoConsultaId);
        painelDeBusca.add(botaoConsultarId);
        painelDeBusca.add(botaoListarTodos);
        return painelDeBusca;
    }

    private JPanel criarPainelInferior() {
        JPanel painelDosBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        painelDosBotoes.add(botaoCadastrar);
        painelDosBotoes.add(botaoAtualizar);
        painelDosBotoes.add(botaoExcluir);
        painelDosBotoes.add(botaoLimpar);

        JPanel painelInferior = new JPanel(new BorderLayout(0, 10));
        painelInferior.add(criarPainelDoFormulario(), BorderLayout.CENTER);
        painelInferior.add(painelDosBotoes, BorderLayout.SOUTH);
        return painelInferior;
    }

    private JPanel criarPainelDoFormulario() {
        JPanel formulario = new JPanel(new GridLayout(0, 4, 10, 8));
        formulario.setBorder(BorderFactory.createTitledBorder("Dados do livro"));

        adicionarCampo(formulario, "ID:", campoId);
        adicionarCampo(formulario, "ISBN:", campoIsbn);
        adicionarCampo(formulario, "Título:", campoTitulo);
        adicionarCampo(formulario, "Autor:", campoAutor);
        adicionarCampo(formulario, "Editora:", campoEditora);
        adicionarCampo(formulario, "Ano de publicação:", campoAnoPublicacao);
        adicionarCampo(formulario, "Quantidade:", campoQuantidade);
        return formulario;
    }

    private void adicionarCampo(JPanel painel, String rotulo, JTextField campo) {
        painel.add(new JLabel(rotulo));
        painel.add(campo);
    }

    /** Ao clicar em uma linha da tabela, os dados do livro vao para o formulario. */
    private void registrarSelecaoDaTabela() {
        tabelaDeLivros.getSelectionModel().addListSelectionListener(evento -> {
            int linha = tabelaDeLivros.getSelectedRow();
            if (evento.getValueIsAdjusting() || linha < 0) {
                return;
            }
            preencherFormulario(livrosExibidos.get(linha));
        });
    }

    // ----- Leitura dos campos (o controller valida e converte) -----

    public String getTermoDeBusca() {
        return campoBusca.getText().trim();
    }

    public String getIdParaConsulta() {
        return campoConsultaId.getText().trim();
    }

    public String getTitulo() {
        return campoTitulo.getText().trim();
    }

    public String getAutor() {
        return campoAutor.getText().trim();
    }

    public String getEditora() {
        return campoEditora.getText().trim();
    }

    public String getAnoPublicacao() {
        return campoAnoPublicacao.getText().trim();
    }

    public String getIsbn() {
        return campoIsbn.getText().trim();
    }

    public String getQuantidade() {
        return campoQuantidade.getText().trim();
    }

    /** @return o livro selecionado na tabela ou null se nenhum estiver selecionado */
    public Livro getLivroSelecionado() {
        return livroSelecionado;
    }

    // ----- Atualizacao da tela -----

    public void exibirLivros(List<Livro> livros) {
        livrosExibidos.clear();
        livrosExibidos.addAll(livros);

        modeloDaTabela.setRowCount(0);
        for (Livro livro : livros) {
            modeloDaTabela.addRow(new Object[]{
                    livro.getId(), livro.getTitulo(), livro.getAutor(), livro.getEditora(),
                    livro.getAnoPublicacao(), livro.getIsbn(), livro.getQuantidade()});
        }
    }

    public void preencherFormulario(Livro livro) {
        livroSelecionado = livro;
        campoId.setText(String.valueOf(livro.getId()));
        campoTitulo.setText(livro.getTitulo());
        campoAutor.setText(livro.getAutor());
        campoEditora.setText(livro.getEditora());
        campoAnoPublicacao.setText(String.valueOf(livro.getAnoPublicacao()));
        campoIsbn.setText(livro.getIsbn());
        campoQuantidade.setText(String.valueOf(livro.getQuantidade()));
    }

    public void limparFormulario() {
        livroSelecionado = null;
        tabelaDeLivros.clearSelection();
        campoId.setText("");
        campoTitulo.setText("");
        campoAutor.setText("");
        campoEditora.setText("");
        campoAnoPublicacao.setText("");
        campoIsbn.setText("");
        campoQuantidade.setText("");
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

    public boolean confirmarExclusao(String tituloDoLivro) {
        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir o livro \"" + tituloDoLivro + "\"?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return resposta == JOptionPane.YES_OPTION;
    }

    // ----- Registro dos eventos pelo controller -----

    public void addCadastrarListener(ActionListener listener) {
        botaoCadastrar.addActionListener(listener);
    }

    public void addAtualizarListener(ActionListener listener) {
        botaoAtualizar.addActionListener(listener);
    }

    public void addExcluirListener(ActionListener listener) {
        botaoExcluir.addActionListener(listener);
    }

    public void addLimparListener(ActionListener listener) {
        botaoLimpar.addActionListener(listener);
    }

    public void addPesquisarListener(ActionListener listener) {
        botaoPesquisar.addActionListener(listener);
        campoBusca.addActionListener(listener);
    }

    public void addConsultarPorIdListener(ActionListener listener) {
        botaoConsultarId.addActionListener(listener);
        campoConsultaId.addActionListener(listener);
    }

    public void addListarTodosListener(ActionListener listener) {
        botaoListarTodos.addActionListener(listener);
    }

    public void exibir() {
        setVisible(true);
    }
}
