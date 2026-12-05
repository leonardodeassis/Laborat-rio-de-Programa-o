package model;

import exception.RegraDeNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Emprestimo de um livro a um usuario responsavel.
 *
 * Um livro pode ter varios emprestimos ao longo do tempo e um usuario pode
 * responder por varios emprestimos, por isso os dois lados sao @ManyToOne.
 * As regras de abertura e devolucao ficam aqui (e em Livro), e nao nos DAOs.
 */
@Entity
@Table(name = "emprestimo")
public class Emprestimo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    /** LAZY: o livro so e buscado no banco quando alguem realmente precisar dele. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "data_emprestimo", nullable = false)
    private LocalDate dataEmprestimo;

    @Column(name = "data_prevista_devolucao", nullable = false)
    private LocalDate dataPrevistaDevolucao;

    /** Fica nula enquanto o livro nao for devolvido. */
    @Column(name = "data_efetiva_devolucao")
    private LocalDate dataEfetivaDevolucao;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao", nullable = false, length = 20)
    private SituacaoEmprestimo situacao;

    /** Exigido pelo JPA. */
    protected Emprestimo() {
    }

    private Emprestimo(Livro livro, Usuario usuario,
                       LocalDate dataEmprestimo, LocalDate dataPrevistaDevolucao) {
        this.livro = livro;
        this.usuario = usuario;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevistaDevolucao = dataPrevistaDevolucao;
        this.situacao = SituacaoEmprestimo.EM_ANDAMENTO;
    }

    /**
     * Abre um emprestimo: valida o prazo e retira um exemplar do acervo.
     *
     * @throws RegraDeNegocioException se o prazo for anterior ao emprestimo ou nao houver exemplar
     */
    public static Emprestimo registrar(Livro livro, Usuario usuario,
                                       LocalDate dataEmprestimo, LocalDate dataPrevistaDevolucao) {
        if (dataPrevistaDevolucao.isBefore(dataEmprestimo)) {
            throw new RegraDeNegocioException(
                    "A data prevista de devolução não pode ser anterior à data do empréstimo.");
        }

        livro.emprestarUmExemplar();
        return new Emprestimo(livro, usuario, dataEmprestimo, dataPrevistaDevolucao);
    }

    /**
     * Fecha o emprestimo e devolve o exemplar ao acervo.
     *
     * @throws RegraDeNegocioException se o emprestimo ja tiver sido devolvido
     */
    public void registrarDevolucao(LocalDate dataDevolucao) {
        if (situacao == SituacaoEmprestimo.DEVOLVIDO) {
            throw new RegraDeNegocioException("Este empréstimo já foi devolvido.");
        }

        this.dataEfetivaDevolucao = dataDevolucao;
        this.situacao = SituacaoEmprestimo.DEVOLVIDO;
        livro.receberDevolucao();
    }

    /** Um emprestimo esta atrasado se ainda nao foi devolvido e o prazo ja passou. */
    public boolean estaAtrasado(LocalDate hoje) {
        return situacao == SituacaoEmprestimo.EM_ANDAMENTO && hoje.isAfter(dataPrevistaDevolucao);
    }

    public Integer getId() {
        return id;
    }

    public Livro getLivro() {
        return livro;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public LocalDate getDataEfetivaDevolucao() {
        return dataEfetivaDevolucao;
    }

    public SituacaoEmprestimo getSituacao() {
        return situacao;
    }
}
