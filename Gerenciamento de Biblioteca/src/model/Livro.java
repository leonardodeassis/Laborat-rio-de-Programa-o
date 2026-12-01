package model;

/**
 * Representa um livro do acervo da biblioteca.
 */
public class Livro {
    /** Valor usado enquanto o livro ainda nao foi gravado e, portanto, nao tem ID. */
    public static final int SEM_ID = 0;

    private final int id;
    private String titulo;
    private String autor;
    private String editora;
    private int anoPublicacao;
    private String isbn;
    private int quantidade;

    public Livro(int id, String titulo, String autor, String editora,
                 int anoPublicacao, String isbn, int quantidade) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.editora = editora;
        this.anoPublicacao = anoPublicacao;
        this.isbn = isbn;
        this.quantidade = quantidade;
    }

    /** Construtor para livros novos, cujo ID ainda sera gerado pelo banco. */
    public Livro(String titulo, String autor, String editora,
                 int anoPublicacao, String isbn, int quantidade) {
        this(SEM_ID, titulo, autor, editora, anoPublicacao, isbn, quantidade);
    }

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getEditora() {
        return editora;
    }

    public void setEditora(String editora) {
        this.editora = editora;
    }

    public int getAnoPublicacao() {
        return anoPublicacao;
    }

    public void setAnoPublicacao(int anoPublicacao) {
        this.anoPublicacao = anoPublicacao;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }
}
