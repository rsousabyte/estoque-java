package com.rafaelgalvao.estoque.exception;

/**
 * Encapsula falhas técnicas da camada de persistência (como {@code SQLException} ou I/O)
 * para não vazar detalhes de SQL para as camadas superiores.
 */
public class PersistenciaException extends EstoqueException {

    /**
     * Cria uma exceção de persistência com mensagem amigável e causa original.
     *
     * @param mensagem descrição amigável da operação que falhou
     * @param causa exceção técnica subjacente
     */
    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    /**
     * Cria uma exceção de persistência apenas com mensagem explicativa.
     *
     * @param mensagem descrição da falha de persistência
     */
    public PersistenciaException(String mensagem) {
        super(mensagem);
    }
}
