package com.rafaelgalvao.estoque.service;

import com.rafaelgalvao.estoque.dao.CategoriaDao;
import com.rafaelgalvao.estoque.exception.RecursoNaoEncontradoException;
import com.rafaelgalvao.estoque.exception.RegraDeNegocioException;
import com.rafaelgalvao.estoque.exception.ValidacaoException;
import com.rafaelgalvao.estoque.model.Categoria;

import java.util.List;

/**
 * Concentra as regras de negócio e validações referentes às categorias de produtos.
 */
public class CategoriaService {

    /** Tamanho máximo permitido para o nome de uma categoria. */
    public static final int TAMANHO_MAXIMO_NOME = 60;

    private final CategoriaDao categoriaDao;

    /**
     * Cria o serviço de categorias com o DAO informado.
     *
     * @param categoriaDao objeto de acesso a dados de categorias
     */
    public CategoriaService(CategoriaDao categoriaDao) {
        this.categoriaDao = categoriaDao;
    }

    /**
     * Valida e cadastra uma nova categoria garantindo unicidade de nome sem diferenciar maiúsculas.
     *
     * @param nome nome da nova categoria
     * @return categoria cadastrada com seu identificador gerado
     */
    public Categoria cadastrar(String nome) {
        String nomeLimpo = validarNome(nome);
        garantirNomeUnico(nomeLimpo, null);
        return categoriaDao.inserir(new Categoria(nomeLimpo));
    }

    /**
     * Renomeia uma categoria existente após validar obrigatoriedade, tamanho e unicidade.
     *
     * @param id identificador da categoria
     * @param novoNome novo nome desejado
     * @return categoria atualizada
     */
    public Categoria atualizar(long id, String novoNome) {
        String nomeLimpo = validarNome(novoNome);
        Categoria existente = buscarPorId(id);
        garantirNomeUnico(nomeLimpo, id);
        existente.setNome(nomeLimpo);
        categoriaDao.atualizar(existente);
        return existente;
    }

    /**
     * Exclui uma categoria somente se ela não possuir nenhum produto vinculado.
     *
     * @param id identificador da categoria
     */
    public void excluir(long id) {
        buscarPorId(id);
        if (categoriaDao.possuiProdutos(id)) {
            throw new RegraDeNegocioException(
                    "Não é possível excluir a categoria porque existem produtos vinculados a ela.");
        }
        categoriaDao.excluir(id);
    }

    /**
     * Busca uma categoria pelo identificador, lançando exceção se não existir.
     *
     * @param id identificador da categoria
     * @return categoria encontrada
     */
    public Categoria buscarPorId(long id) {
        return categoriaDao.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria não encontrada para o ID: " + id));
    }

    /**
     * Lista todas as categorias cadastradas ordenadas por nome.
     *
     * @return lista de categorias
     */
    public List<Categoria> listarTodas() {
        return categoriaDao.listarTodas();
    }

    private String validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("O nome da categoria é obrigatório.");
        }
        String nomeLimpo = nome.trim();
        if (nomeLimpo.length() > TAMANHO_MAXIMO_NOME) {
            throw new ValidacaoException(
                    "O nome da categoria deve ter no máximo " + TAMANHO_MAXIMO_NOME + " caracteres.");
        }
        return nomeLimpo;
    }

    private void garantirNomeUnico(String nomeLimpo, Long idIgnorar) {
        // Comparação em Java garante tratamento correto mesmo para letras acentuadas em português.
        for (Categoria existente : categoriaDao.listarTodas()) {
            boolean mesmoId = idIgnorar != null && idIgnorar.equals(existente.getId());
            if (!mesmoId && existente.getNome().equalsIgnoreCase(nomeLimpo)) {
                throw new RegraDeNegocioException(
                        "Já existe uma categoria cadastrada com o nome '" + nomeLimpo + "'.");
            }
        }
    }
}
