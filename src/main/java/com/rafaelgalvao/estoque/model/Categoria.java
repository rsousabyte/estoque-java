package com.rafaelgalvao.estoque.model;

import java.util.Objects;

/**
 * Representa uma categoria utilizada para agrupar produtos do estoque.
 */
public class Categoria {

    private Long id;
    private String nome;

    /**
     * Cria uma categoria vazia para preenchimento posterior.
     */
    public Categoria() {
    }

    /**
     * Cria uma nova categoria ainda não persistida.
     *
     * @param nome nome identificador da categoria
     */
    public Categoria(String nome) {
        this.nome = nome;
    }

    /**
     * Cria uma categoria já existente no banco de dados.
     *
     * @param id identificador único da categoria
     * @param nome nome identificador da categoria
     */
    public Categoria(Long id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    /**
     * Retorna o identificador único da categoria.
     *
     * @return id da categoria ou {@code null} se ainda não salva
     */
    public Long getId() {
        return id;
    }

    /**
     * Define o identificador único da categoria.
     *
     * @param id id gerado pelo banco de dados
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Retorna o nome da categoria.
     *
     * @return nome da categoria
     */
    public String getNome() {
        return nome;
    }

    /**
     * Define o nome da categoria.
     *
     * @param nome nome da categoria
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Categoria outra)) {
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
        return "Categoria{id=" + id + ", nome='" + nome + "'}";
    }
}
