package com.rafaelgalvao.estoque.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Representa o registro histórico de uma alteração de quantidade em estoque.
 * Permite rastrear entradas, saídas e ajustes de inventário ao longo do tempo.
 */
public class Movimentacao {

    private Long id;
    private Long produtoId;
    private String produtoSku;
    private String produtoNome;
    private TipoMovimentacao tipo;
    private int quantidade;
    private int quantidadeAnterior;
    private int quantidadePosterior;
    private String motivo;
    private LocalDateTime dataHora;

    /**
     * Cria uma movimentação vazia para preenchimento posterior.
     */
    public Movimentacao() {
    }

    /**
     * Cria uma movimentação com todos os atributos persistidos.
     *
     * @param id identificador único do registro
     * @param produtoId identificador do produto movimentado
     * @param tipo tipo da movimentação (entrada, saída ou ajuste)
     * @param quantidade quantidade movimentada (sempre positiva, representando o delta)
     * @param quantidadeAnterior saldo antes da movimentação
     * @param quantidadePosterior saldo após a movimentação
     * @param motivo justificativa ou origem da operação
     * @param dataHora data e hora exatas da movimentação
     */
    public Movimentacao(Long id, Long produtoId, TipoMovimentacao tipo, int quantidade,
                        int quantidadeAnterior, int quantidadePosterior,
                        String motivo, LocalDateTime dataHora) {
        this.id = id;
        this.produtoId = produtoId;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.quantidadeAnterior = quantidadeAnterior;
        this.quantidadePosterior = quantidadePosterior;
        this.motivo = motivo;
        this.dataHora = dataHora;
    }

    /**
     * Retorna o identificador único da movimentação.
     *
     * @return id da movimentação
     */
    public Long getId() {
        return id;
    }

    /**
     * Define o identificador único da movimentação.
     *
     * @param id id gerado pelo banco
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Retorna o identificador do produto associado.
     *
     * @return id do produto
     */
    public Long getProdutoId() {
        return produtoId;
    }

    /**
     * Define o identificador do produto associado.
     *
     * @param produtoId id do produto
     */
    public void setProdutoId(Long produtoId) {
        this.produtoId = produtoId;
    }

    /**
     * Retorna o SKU do produto para exibição em históricos e relatórios.
     *
     * @return código SKU do produto
     */
    public String getProdutoSku() {
        return produtoSku;
    }

    /**
     * Define o SKU do produto para exibição.
     *
     * @param produtoSku código SKU do produto
     */
    public void setProdutoSku(String produtoSku) {
        this.produtoSku = produtoSku;
    }

    /**
     * Retorna o nome do produto para exibição em históricos e relatórios.
     *
     * @return nome do produto
     */
    public String getProdutoNome() {
        return produtoNome;
    }

    /**
     * Define o nome do produto para exibição.
     *
     * @param produtoNome nome do produto
     */
    public void setProdutoNome(String produtoNome) {
        this.produtoNome = produtoNome;
    }

    /**
     * Retorna o tipo da movimentação.
     *
     * @return tipo da movimentação
     */
    public TipoMovimentacao getTipo() {
        return tipo;
    }

    /**
     * Define o tipo da movimentação.
     *
     * @param tipo tipo da movimentação
     */
    public void setTipo(TipoMovimentacao tipo) {
        this.tipo = tipo;
    }

    /**
     * Retorna a quantidade absoluta movimentada na operação.
     *
     * @return quantidade movimentada (sempre maior que zero)
     */
    public int getQuantidade() {
        return quantidade;
    }

    /**
     * Define a quantidade absoluta movimentada na operação.
     *
     * @param quantidade quantidade movimentada
     */
    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    /**
     * Retorna o saldo existente antes da movimentação.
     *
     * @return saldo anterior
     */
    public int getQuantidadeAnterior() {
        return quantidadeAnterior;
    }

    /**
     * Define o saldo existente antes da movimentação.
     *
     * @param quantidadeAnterior saldo anterior
     */
    public void setQuantidadeAnterior(int quantidadeAnterior) {
        this.quantidadeAnterior = quantidadeAnterior;
    }

    /**
     * Retorna o saldo resultante após a movimentação.
     *
     * @return saldo posterior
     */
    public int getQuantidadePosterior() {
        return quantidadePosterior;
    }

    /**
     * Define o saldo resultante após a movimentação.
     *
     * @param quantidadePosterior saldo posterior
     */
    public void setQuantidadePosterior(int quantidadePosterior) {
        this.quantidadePosterior = quantidadePosterior;
    }

    /**
     * Retorna a justificativa da movimentação.
     *
     * @return motivo informado
     */
    public String getMotivo() {
        return motivo;
    }

    /**
     * Define a justificativa da movimentação.
     *
     * @param motivo motivo informado
     */
    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    /**
     * Retorna a data e hora do registro da movimentação.
     *
     * @return timestamp da movimentação
     */
    public LocalDateTime getDataHora() {
        return dataHora;
    }

    /**
     * Define a data e hora do registro da movimentação.
     *
     * @param dataHora timestamp da movimentação
     */
    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Movimentacao outra)) {
            return false;
        }
        return Objects.equals(id, outra.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Movimentacao{id=" + id + ", produtoId=" + produtoId + ", tipo=" + tipo
                + ", quantidade=" + quantidade + ", dataHora=" + dataHora + "}";
    }
}
