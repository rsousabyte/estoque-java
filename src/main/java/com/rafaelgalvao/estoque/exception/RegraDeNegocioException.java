package com.rafaelgalvao.estoque.exception;

/**
 * Indica violação de uma regra de negócio do controle de estoque, como saldo insuficiente ou SKU duplicado.
 */
public class RegraDeNegocioException extends EstoqueException {

    /**
     * Cria uma exceção de regra de negócio com a mensagem explicativa.
     *
     * @param mensagem descrição da regra violada
     */
    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
