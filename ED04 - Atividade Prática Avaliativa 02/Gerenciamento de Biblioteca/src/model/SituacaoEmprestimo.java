package model;

/**
 * Situacao de um emprestimo. O atraso nao e uma situacao gravada: ele e calculado
 * a partir da data prevista (veja Emprestimo.estaAtrasado).
 */
public enum SituacaoEmprestimo {
    EM_ANDAMENTO("Em andamento"),
    DEVOLVIDO("Devolvido");

    private final String descricao;

    SituacaoEmprestimo(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
