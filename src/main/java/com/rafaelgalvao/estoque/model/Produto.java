package com.rafaelgalvao.estoque.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Representa um item cadastrado no estoque.
 * Valores monetários utilizam {@link BigDecimal} em memória para preservar precisão financeira.
 */
public class Produto {

    private Long id;
    private String sku;
    private String nome;
    private String descricao;
    private Long categoriaId;
    private String categoriaNome;
    private BigDecimal precoCusto;
    private BigDecimal precoVenda;
    private int quantidade;
    private int estoqueMinimo;
    private boolean ativo;
    private LocalDateTime criadoEm;

    /**
     * Cria um produto vazio para preenchimento gradual.
     */
    public Produto() {
        this.ativo = true;
    }

    /**
     * Cria um produto com os dados principais para cadastro ou reconstrução do banco.
     *
     * @param id identificador único no banco (ou {@code null} para novo produto)
     * @param sku código único do produto
     * @param nome nome do produto
     * @param descricao descrição complementar
     * @param categoriaId identificador da categoria associada
     * @param precoCusto preço unitário de custo
     * @param precoVenda preço unitário de venda
     * @param quantidade saldo atual em estoque
     * @param estoqueMinimo quantidade mínima desejada antes de alertar reposição
     * @param ativo indica se o produto está ativo para movimentações
     * @param criadoEm data e hora de criação do registro
     */
    public Produto(Long id, String sku, String nome, String descricao, Long categoriaId,
                   BigDecimal precoCusto, BigDecimal precoVenda, int quantidade,
                   int estoqueMinimo, boolean ativo, LocalDateTime criadoEm) {
        this.id = id;
        this.sku = sku;
        this.nome = nome;
        this.descricao = descricao;
        this.categoriaId = categoriaId;
        this.precoCusto = precoCusto;
        this.precoVenda = precoVenda;
        this.quantidade = quantidade;
        this.estoqueMinimo = estoqueMinimo;
        this.ativo = ativo;
        this.criadoEm = criadoEm;
    }

    /**
     * Calcula o valor total deste produto em estoque com base no preço de custo.
     *
     * @return {@code precoCusto * quantidade}, ou zero caso o preço não esteja definido
     */
    public BigDecimal calcularValorEmEstoque() {
        if (precoCusto == null) {
            return BigDecimal.ZERO;
        }
        return precoCusto.multiply(BigDecimal.valueOf(quantidade));
    }

    /**
     * Calcula o valor potencial deste produto em estoque com base no preço de venda.
     *
     * @return {@code precoVenda * quantidade}, ou zero caso o preço não esteja definido
     */
    public BigDecimal calcularValorEmEstoqueVenda() {
        if (precoVenda == null) {
            return BigDecimal.ZERO;
        }
        return precoVenda.multiply(BigDecimal.valueOf(quantidade));
    }

    /**
     * Indica se o produto atingiu ou está abaixo do estoque mínimo configurado.
     *
     * @return {@code true} quando {@code quantidade <= estoqueMinimo}
     */
    public boolean isEstoqueBaixo() {
        return quantidade <= estoqueMinimo;
    }

    /**
     * Retorna o identificador único do produto.
     *
     * @return id do produto ou {@code null} se ainda não salvo
     */
    public Long getId() {
        return id;
    }

    /**
     * Define o identificador único do produto.
     *
     * @param id id gerado pelo banco
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Retorna o código SKU do produto.
     *
     * @return código SKU
     */
    public String getSku() {
        return sku;
    }

    /**
     * Define o código SKU do produto.
     *
     * @param sku código SKU
     */
    public void setSku(String sku) {
        this.sku = sku;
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
     * Define o nome do produto.
     *
     * @param nome nome do produto
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Retorna a descrição do produto.
     *
     * @return descrição complementar
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * Define a descrição do produto.
     *
     * @param descricao descrição complementar
     */
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Retorna o identificador da categoria à qual o produto pertence.
     *
     * @return id da categoria
     */
    public Long getCategoriaId() {
        return categoriaId;
    }

    /**
     * Define o identificador da categoria do produto.
     *
     * @param categoriaId id da categoria
     */
    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }

    /**
     * Retorna o nome da categoria carregado em consultas de exibição.
     *
     * @return nome da categoria ou {@code null} quando não carregado
     */
    public String getCategoriaNome() {
        return categoriaNome;
    }

    /**
     * Define o nome da categoria para exibição em listagens e relatórios.
     *
     * @param categoriaNome nome da categoria
     */
    public void setCategoriaNome(String categoriaNome) {
        this.categoriaNome = categoriaNome;
    }

    /**
     * Retorna o preço unitário de custo.
     *
     * @return preço de custo
     */
    public BigDecimal getPrecoCusto() {
        return precoCusto;
    }

    /**
     * Define o preço unitário de custo.
     *
     * @param precoCusto preço de custo
     */
    public void setPrecoCusto(BigDecimal precoCusto) {
        this.precoCusto = precoCusto;
    }

    /**
     * Retorna o preço unitário de venda.
     *
     * @return preço de venda
     */
    public BigDecimal getPrecoVenda() {
        return precoVenda;
    }

    /**
     * Define o preço unitário de venda.
     *
     * @param precoVenda preço de venda
     */
    public void setPrecoVenda(BigDecimal precoVenda) {
        this.precoVenda = precoVenda;
    }

    /**
     * Retorna a quantidade atual disponível em estoque.
     *
     * @return saldo em estoque
     */
    public int getQuantidade() {
        return quantidade;
    }

    /**
     * Define a quantidade em estoque.
     *
     * @param quantidade saldo em estoque
     */
    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    /**
     * Retorna o estoque mínimo configurado para alertas.
     *
     * @return quantidade mínima
     */
    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }

    /**
     * Define o estoque mínimo configurado para alertas.
     *
     * @param estoqueMinimo quantidade mínima
     */
    public void setEstoqueMinimo(int estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    /**
     * Indica se o produto está ativo.
     *
     * @return {@code true} se ativo; {@code false} se desativado
     */
    public boolean isAtivo() {
        return ativo;
    }

    /**
     * Define se o produto está ativo.
     *
     * @param ativo situação de atividade
     */
    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    /**
     * Retorna a data e hora de criação do produto.
     *
     * @return timestamp de criação
     */
    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    /**
     * Define a data e hora de criação do produto.
     *
     * @param criadoEm timestamp de criação
     */
    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Produto outro)) {
            return false;
        }
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Produto{id=" + id + ", sku='" + sku + "', nome='" + nome + "', quantidade=" + quantidade + "}";
    }
}
