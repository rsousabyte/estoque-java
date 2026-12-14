package com.rafaelgalvao.estoque.model;

/**
 * Representa uma linha do ranking de produtos com maior número de movimentações registradas.
 */
public class RankingMovimentacao {

    private final long produtoId;
    private final String sku;
    private final String nome;
    private final int totalMovimentacoes;
    private final int totalUnidadesMovimentadas;

    /**
     * Cria um item de ranking a partir da agregação SQL.
     *
     * @param produtoId identificador do produto
     * @param sku código SKU do produto
     * @param nome nome do produto
     * @param totalMovimentacoes quantidade de operações registradas
     * @param totalUnidadesMovimentadas soma das unidades movimentadas
     */
    public RankingMovimentacao(long produtoId, String sku, String nome,
                               int totalMovimentacoes, int totalUnidadesMovimentadas) {
        this.produtoId = produtoId;
        this.sku = sku;
        this.nome = nome;
        this.totalMovimentacoes = totalMovimentacoes;
        this.totalUnidadesMovimentadas = totalUnidadesMovimentadas;
    }

    /**
     * Retorna o identificador do produto.
     *
     * @return id do produto
     */
    public long getProdutoId() {
        return produtoId;
    }

    /**
     * Retorna o código SKU do produto.
     *
     * @return SKU do produto
     */
    public String getSku() {
        return sku;
    }

    /**
     * Retorna o nome do produto.
     *
     * @return nome do produto
     */
    public String getNome() {
        return nome;
    }

    /**
     * Retorna a quantidade de movimentações registradas para este produto.
     *
     * @return número de movimentações
     */
    public int getTotalMovimentacoes() {
        return totalMovimentacoes;
    }

    /**
     * Retorna o volume total de unidades movimentadas para este produto.
     *
     * @return soma das quantidades movimentadas
     */
    public int getTotalUnidadesMovimentadas() {
        return totalUnidadesMovimentadas;
    }
}
