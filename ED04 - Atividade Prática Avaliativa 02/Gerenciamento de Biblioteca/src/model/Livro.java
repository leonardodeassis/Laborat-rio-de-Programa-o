package model;

import exception.RegraDeNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa um livro do acervo da biblioteca e e mapeado para a tabela livro.
 *
 * O campo quantidade guarda os exemplares DISPONIVEIS: ele diminui a cada
 * emprestimo e aumenta a cada devolucao.
 */
@Entity
@Table(name = "livro")
public class Livro {

    /** O ID e nulo enquanto o livro nao foi gravado; o banco gera o valor (AUTO_INCREMENT). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "titulo", nullable = false, length = 150)
    private String titulo;

    @Column(name = "autor", nullable = false, length = 100)
    private String autor;

    @Column(name = "editora", nullable = false, length = 100)
    private String editora;

    @Column(name = "ano_publicacao", nullable = false)
    private int anoPublicacao;

    @Column(name = "isbn", nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(name = "quantidade", nullable = false)
    private int quantidade;

    /** Lado inverso do relacionamento: a chave estrangeira fica na tabela emprestimo. */
    @OneToMany(mappedBy = "livro")
    private List<Emprestimo> emprestimos = new ArrayList<>();

    /** Exigido pelo JPA: o Hibernate usa este construtor ao montar os livros lidos do banco. */
    protected Livro() {
    }

    public Livro(Integer id, String titulo, String autor, String editora,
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
        this(null, titulo, autor, editora, anoPublicacao, isbn, quantidade);
    }

    // ----- Regras do acervo -----

    public boolean temExemplarDisponivel() {
        return quantidade > 0;
    }

    /** Tira um exemplar do acervo. Chamado quando um emprestimo e registrado. */
    public void emprestarUmExemplar() {
        if (!temExemplarDisponivel()) {
            throw new RegraDeNegocioException(
                    "Não há exemplares disponíveis do livro \"" + titulo + "\".");
        }
        quantidade--;
    }

    /** Devolve um exemplar ao acervo. Chamado quando uma devolucao e registrada. */
    public void receberDevolucao() {
        quantidade++;
    }

    /** Copia os dados editaveis de outro livro (usado na atualizacao pelo JPA). */
    public void atualizarDadosCadastrais(Livro dados) {
        this.titulo = dados.titulo;
        this.autor = dados.autor;
        this.editora = dados.editora;
        this.anoPublicacao = dados.anoPublicacao;
        this.isbn = dados.isbn;
        this.quantidade = dados.quantidade;
    }

    // ----- Getters e setters -----

    public Integer getId() {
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

    public List<Emprestimo> getEmprestimos() {
        return Collections.unmodifiableList(emprestimos);
    }
}
