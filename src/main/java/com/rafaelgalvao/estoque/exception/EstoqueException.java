package com.rafaelgalvao.estoque.exception;

/**
 * Exceção base de todas as falhas controladas do sistema de controle de estoque.
 * Permite que a camada de interface trate erros conhecidos de forma uniforme sem expor detalhes técnicos.
 */
public class EstoqueException extends RuntimeException {

    /**
     * Cria uma exceção com mensagem amigável ao usuário.
     *
     * @param mensagem descrição clara do erro ocorrido
     */
    public EstoqueException(String mensagem) {
        super(mensagem);
    }

    /**
     * Cria uma exceção com mensagem amigável e causa raiz preservada para registro em log.
     *
     * @param mensagem descrição clara do erro ocorrido
     * @param causa exceção original que motivou a falha
     */
    public EstoqueException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
