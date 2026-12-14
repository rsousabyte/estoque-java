package com.rafaelgalvao.estoque.exception;

/**
 * Indica que um registro solicitado (como produto ou categoria) não foi encontrado no banco de dados.
 */
public class RecursoNaoEncontradoException extends EstoqueException {

    /**
     * Cria uma exceção de recurso não encontrado.
     *
     * @param mensagem identificação do recurso ausente
     */
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
