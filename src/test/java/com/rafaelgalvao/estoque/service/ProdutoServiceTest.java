package com.rafaelgalvao.estoque.service;

import com.rafaelgalvao.estoque.dao.CategoriaDao;
import com.rafaelgalvao.estoque.dao.Database;
import com.rafaelgalvao.estoque.dao.ProdutoDao;
import com.rafaelgalvao.estoque.exception.RegraDeNegocioException;
import com.rafaelgalvao.estoque.exception.ValidacaoException;
import com.rafaelgalvao.estoque.model.Categoria;
import com.rafaelgalvao.estoque.model.Produto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProdutoServiceTest {

    @TempDir
    Path tempDir;

    private Categoria categoria;
    private ProdutoService produtoService;

    @BeforeEach
    void setUp() {
        Database database = new Database("jdbc:sqlite:" + tempDir.resolve("teste-produto.db"));
        database.inicializar();
        CategoriaDao categoriaDao = new CategoriaDao(database);
        ProdutoDao produtoDao = new ProdutoDao(database);
        CategoriaService categoriaService = new CategoriaService(categoriaDao);
        produtoService = new ProdutoService(produtoDao, categoriaDao);
        categoria = categoriaService.cadastrar("Periféricos");
    }

    @Test
    void deveCadastrarProdutoValidoECalcularValorEmEstoque() {
        Produto novo = criarProdutoBase("PER-001", "Mouse Óptico", "50.00", "95.00", 10, 3);

        Produto salvo = produtoService.cadastrar(novo);

        assertNotNull(salvo.getId());
        assertNotNull(salvo.getCriadoEm());
        assertTrue(salvo.isAtivo());
        assertEquals("Periféricos", salvo.getCategoriaNome());
        assertEquals(new BigDecimal("500.00"), salvo.calcularValorEmEstoque());
        assertFalse(salvo.isEstoqueBaixo());
    }

    @Test
    void deveRecusarSkuDuplicadoSemDiferenciarMaiusculas() {
        produtoService.cadastrar(criarProdutoBase("per-100", "Teclado ABNT2", "100.00", "180.00", 5, 2));

        Produto duplicado = criarProdutoBase("PER-100", "Outro Teclado", "90.00", "160.00", 3, 1);

        assertThrows(RegraDeNegocioException.class, () -> produtoService.cadastrar(duplicado));
    }

    @Test
    void deveRecusarPrecoNegativo() {
        Produto custoNegativo = criarProdutoBase("NEG-001", "Item Inválido", "-1.00", "20.00", 5, 1);
        Produto vendaNegativa = criarProdutoBase("NEG-002", "Item Inválido 2", "10.00", "-0.01", 5, 1);

        assertThrows(ValidacaoException.class, () -> produtoService.cadastrar(custoNegativo));
        assertThrows(ValidacaoException.class, () -> produtoService.cadastrar(vendaNegativa));
    }

    @Test
    void deveDesativarEReativarProdutoPreservandoRegistro() {
        Produto salvo = produtoService.cadastrar(
                criarProdutoBase("PER-200", "Webcam HD", "90.00", "170.00", 4, 2));

        produtoService.desativar(salvo.getId());
        assertFalse(produtoService.buscarPorId(salvo.getId()).isAtivo());

        produtoService.reativar(salvo.getId());
        assertTrue(produtoService.buscarPorId(salvo.getId()).isAtivo());
    }

    private Produto criarProdutoBase(String sku, String nome, String custo, String venda,
                                     int quantidade, int minimo) {
        Produto produto = new Produto();
        produto.setSku(sku);
        produto.setNome(nome);
        produto.setDescricao("Descrição teste");
        produto.setCategoriaId(categoria.getId());
        produto.setPrecoCusto(new BigDecimal(custo));
        produto.setPrecoVenda(new BigDecimal(venda));
        produto.setQuantidade(quantidade);
        produto.setEstoqueMinimo(minimo);
        return produto;
    }
}
