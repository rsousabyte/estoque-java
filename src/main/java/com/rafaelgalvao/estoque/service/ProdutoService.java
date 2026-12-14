package com.rafaelgalvao.estoque.service;

import com.rafaelgalvao.estoque.dao.CategoriaDao;
import com.rafaelgalvao.estoque.dao.ProdutoDao;
import com.rafaelgalvao.estoque.exception.RecursoNaoEncontradoException;
import com.rafaelgalvao.estoque.exception.RegraDeNegocioException;
import com.rafaelgalvao.estoque.exception.ValidacaoException;
import com.rafaelgalvao.estoque.model.Produto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Concentra as validações e regras de negócio para cadastro, edição, consulta e inativação de produtos.
 */
public class ProdutoService {

    /** Tamanho máximo permitido para o código SKU. */
    public static final int TAMANHO_MAXIMO_SKU = 30;

    /** Tamanho máximo permitido para o nome do produto. */
    public static final int TAMANHO_MAXIMO_NOME = 100;

    /** Tamanho máximo permitido para a descrição do produto. */
    public static final int TAMANHO_MAXIMO_DESCRICAO = 255;

    private final ProdutoDao produtoDao;
    private final CategoriaDao categoriaDao;

    /**
     * Cria o serviço de produtos com os DAOs necessários.
     *
     * @param produtoDao DAO de produtos
     * @param categoriaDao DAO de categorias para validação de vínculo
     */
    public ProdutoService(ProdutoDao produtoDao, CategoriaDao categoriaDao) {
        this.produtoDao = produtoDao;
        this.categoriaDao = categoriaDao;
    }

    /**
     * Valida e cadastra um novo produto no estoque.
     *
     * @param produto dados do produto a cadastrar
     * @return produto persistido com identificador e categoria carregados
     */
    public Produto cadastrar(Produto produto) {
        if (produto == null) {
            throw new ValidacaoException("Os dados do produto são obrigatórios.");
        }
        validarCamposComuns(produto);
        if (produto.getQuantidade() < 0) {
            throw new ValidacaoException("A quantidade inicial não pode ser negativa.");
        }
        garantirSkuUnico(produto.getSku(), null);

        produto.setAtivo(true);
        if (produto.getCriadoEm() == null) {
            produto.setCriadoEm(LocalDateTime.now());
        }

        Produto salvo = produtoDao.inserir(produto);
        return buscarPorId(salvo.getId());
    }

    /**
     * Atualiza os dados cadastrais de um produto existente, preservando seu saldo e situação.
     *
     * @param produto produto com identificador e novos dados
     * @return produto atualizado
     */
    public Produto atualizar(Produto produto) {
        if (produto == null || produto.getId() == null) {
            throw new ValidacaoException("O identificador do produto é obrigatório para atualização.");
        }
        buscarPorId(produto.getId());
        validarCamposComuns(produto);
        garantirSkuUnico(produto.getSku(), produto.getId());

        produtoDao.atualizar(produto);
        return buscarPorId(produto.getId());
    }

    /**
     * Desativa logicamente um produto sem apagá-lo, preservando o histórico de movimentações.
     *
     * @param id identificador do produto
     */
    public void desativar(long id) {
        Produto produto = buscarPorId(id);
        if (!produto.isAtivo()) {
            throw new RegraDeNegocioException("Este produto já está desativado.");
        }
        produtoDao.atualizarAtivo(id, false);
    }

    /**
     * Reativa um produto anteriormente desativado para que possa voltar a ser movimentado.
     *
     * @param id identificador do produto
     */
    public void reativar(long id) {
        Produto produto = buscarPorId(id);
        if (produto.isAtivo()) {
            throw new RegraDeNegocioException("Este produto já está ativo.");
        }
        produtoDao.atualizarAtivo(id, true);
    }

    /**
     * Busca um produto pelo identificador.
     *
     * @param id identificador do produto
     * @return produto encontrado
     */
    public Produto buscarPorId(long id) {
        return produtoDao.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Produto não encontrado para o ID: " + id));
    }

    /**
     * Busca um produto pelo código SKU (sem diferenciar maiúsculas e minúsculas).
     *
     * @param sku código SKU do produto
     * @return produto encontrado
     */
    public Produto buscarPorSku(String sku) {
        if (sku == null || sku.isBlank()) {
            throw new ValidacaoException("Informe o SKU para realizar a busca.");
        }
        return produtoDao.buscarPorSku(sku.trim())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Nenhum produto encontrado com o SKU '" + sku.trim() + "'."));
    }

    /**
     * Busca produtos cujo nome contenha o termo informado.
     *
     * @param termo parte do nome a pesquisar
     * @return lista de produtos encontrados
     */
    public List<Produto> buscarPorNome(String termo) {
        if (termo == null || termo.isBlank()) {
            throw new ValidacaoException("Informe um termo para buscar por nome.");
        }
        return produtoDao.buscarPorNome(termo.trim());
    }

    /**
     * Lista produtos cadastrados, podendo filtrar apenas os ativos.
     *
     * @param apenasAtivos {@code true} para retornar somente produtos ativos
     * @return lista de produtos ordenada por nome
     */
    public List<Produto> listarTodos(boolean apenasAtivos) {
        return produtoDao.listarTodos(apenasAtivos);
    }

    private void validarCamposComuns(Produto produto) {
        produto.setSku(validarTextoObrigatorio(produto.getSku(), "SKU", TAMANHO_MAXIMO_SKU));
        produto.setNome(validarTextoObrigatorio(produto.getNome(), "nome do produto", TAMANHO_MAXIMO_NOME));

        String descricao = produto.getDescricao() == null ? "" : produto.getDescricao().trim();
        if (descricao.length() > TAMANHO_MAXIMO_DESCRICAO) {
            throw new ValidacaoException(
                    "A descrição deve ter no máximo " + TAMANHO_MAXIMO_DESCRICAO + " caracteres.");
        }
        produto.setDescricao(descricao);

        if (produto.getCategoriaId() == null) {
            throw new ValidacaoException("A categoria do produto é obrigatória.");
        }
        if (categoriaDao.buscarPorId(produto.getCategoriaId()).isEmpty()) {
            throw new RecursoNaoEncontradoException(
                    "Categoria não encontrada para o ID: " + produto.getCategoriaId());
        }

        validarPreco(produto.getPrecoCusto(), "preço de custo");
        validarPreco(produto.getPrecoVenda(), "preço de venda");

        if (produto.getEstoqueMinimo() < 0) {
            throw new ValidacaoException("O estoque mínimo não pode ser negativo.");
        }
    }

    private String validarTextoObrigatorio(String valor, String nomeCampo, int tamanhoMaximo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacaoException("O campo " + nomeCampo + " é obrigatório.");
        }
        String limpo = valor.trim();
        if (limpo.length() > tamanhoMaximo) {
            throw new ValidacaoException(
                    "O campo " + nomeCampo + " deve ter no máximo " + tamanhoMaximo + " caracteres.");
        }
        return limpo;
    }

    private void validarPreco(BigDecimal preco, String nomeCampo) {
        if (preco == null) {
            throw new ValidacaoException("O " + nomeCampo + " é obrigatório.");
        }
        if (preco.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidacaoException("O " + nomeCampo + " não pode ser negativo.");
        }
    }

    private void garantirSkuUnico(String sku, Long idIgnorar) {
        Optional<Produto> existente = produtoDao.buscarPorSku(sku);
        if (existente.isPresent() && (idIgnorar == null || !idIgnorar.equals(existente.get().getId()))) {
            throw new RegraDeNegocioException("Já existe um produto cadastrado com o SKU '" + sku + "'.");
        }
    }
}
