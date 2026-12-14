package com.rafaelgalvao.estoque.model;

/**
 * Define os tipos permitidos de movimentação de estoque.
 */
public enum TipoMovimentacao {

    ENTRADA("Entrada"),
    SAIDA("Saída"),
    AJUSTE("Ajuste");

    private final String descricao;

    TipoMovimentacao(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Retorna a descrição legível do tipo de movimentação em português.
     *
     * @return descrição amigável para exibição ao usuário
     */
    public String getDescricao() {
        return descricao;
    }
}
