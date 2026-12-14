package com.rafaelgalvao.estoque.model;

import java.math.BigDecimal;

/**
 * Representa o consolidado financeiro e quantitativo do estoque ativo.
 */
public class ValorTotalEstoque {

    private final BigDecimal valorTotalCusto;
    private final BigDecimal valorTotalVenda;
    private final int quantidadeProdutosAtivos;
    private final int quantidadeTotalItens;

    /**
     * Cria o resumo consolidado com os totais calculados no banco de dados.
     *
     * @param valorTotalCusto soma de {@code quantidade * precoCusto} dos produtos ativos
     * @param valorTotalVenda soma de {@code quantidade * precoVenda} dos produtos ativos
     * @param quantidadeProdutosAtivos quantidade de SKUs ativos cadastrados
     * @param quantidadeTotalItens soma das unidades disponíveis em estoque ativo
     */
    public ValorTotalEstoque(BigDecimal valorTotalCusto, BigDecimal valorTotalVenda,
                             int quantidadeProdutosAtivos, int quantidadeTotalItens) {
        this.valorTotalCusto = valorTotalCusto;
        this.valorTotalVenda = valorTotalVenda;
        this.quantidadeProdutosAtivos = quantidadeProdutosAtivos;
        this.quantidadeTotalItens = quantidadeTotalItens;
    }

    /**
     * Retorna o valor total em estoque a preço de custo.
     *
     * @return total a preço de custo
     */
    public BigDecimal getValorTotalCusto() {
        return valorTotalCusto;
    }

    /**
     * Retorna o valor potencial total em estoque a preço de venda.
     *
     * @return total a preço de venda
     */
    public BigDecimal getValorTotalVenda() {
        return valorTotalVenda;
    }

    /**
     * Retorna a quantidade de produtos ativos considerados no cálculo.
     *
     * @return número de produtos ativos
     */
    public int getQuantidadeProdutosAtivos() {
        return quantidadeProdutosAtivos;
    }

    /**
     * Retorna a soma de todas as unidades disponíveis dos produtos ativos.
     *
     * @return total de unidades em estoque
     */
    public int getQuantidadeTotalItens() {
        return quantidadeTotalItens;
    }
}
