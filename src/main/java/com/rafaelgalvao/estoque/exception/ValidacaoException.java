package com.rafaelgalvao.estoque.exception;

/**
 * Indica que os dados fornecidos violam validações de formato, obrigatoriedade ou faixa de valores.
 */
public class ValidacaoException extends EstoqueException {

    /**
     * Cria uma exceção de validação com a mensagem explicativa.
     *
     * @param mensagem motivo da rejeição dos dados informados
     */
    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
