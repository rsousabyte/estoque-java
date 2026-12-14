package com.rafaelgalvao.estoque.service;

import com.rafaelgalvao.estoque.dao.CategoriaDao;
import com.rafaelgalvao.estoque.dao.Database;
import com.rafaelgalvao.estoque.dao.ProdutoDao;
import com.rafaelgalvao.estoque.exception.RegraDeNegocioException;
import com.rafaelgalvao.estoque.model.Categoria;
import com.rafaelgalvao.estoque.model.Produto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CategoriaServiceTest {

    @TempDir
    Path tempDir;

    private Database database;
    private CategoriaService categoriaService;
    private ProdutoService produtoService;

    @BeforeEach
    void setUp() {
        database = new Database("jdbc:sqlite:" + tempDir.resolve("teste-categoria.db"));
        database.inicializar();
        CategoriaDao categoriaDao = new CategoriaDao(database);
        ProdutoDao produtoDao = new ProdutoDao(database);
        categoriaService = new CategoriaService(categoriaDao);
        produtoService = new ProdutoService(produtoDao, categoriaDao);
    }

    @Test
    void deveCadastrarCategoriaValidaEAtivarForeignKeysNaConexao() throws SQLException {
        Categoria criada = categoriaService.cadastrar("Periféricos");

        assertNotNull(criada.getId());
        assertEquals("Periféricos", criada.getNome());

        try (Connection conn = database.abrirConexao();
             PreparedStatement stmt = conn.prepareStatement("PRAGMA foreign_keys");
             ResultSet rs = stmt.executeQuery()) {
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
        }
    }

    @Test
    void deveRecusarCategoriaComNomeDuplicadoSemDiferenciarMaiusculas() {
        categoriaService.cadastrar("Eletrônicos");

        assertThrows(RegraDeNegocioException.class,
                () -> categoriaService.cadastrar("eletrônicos"));
    }

    @Test
    void deveProibirExcluirCategoriaComProdutosEPermitirQuandoVazia() {
        Categoria catComProduto = categoriaService.cadastrar("Redes");
        Categoria catVazia = categoriaService.cadastrar("Cabos");

        Produto produto = new Produto();
        produto.setSku("RED-001");
        produto.setNome("Switch 8 Portas");
        produto.setCategoriaId(catComProduto.getId());
        produto.setPrecoCusto(new BigDecimal("80.00"));
        produto.setPrecoVenda(new BigDecimal("150.00"));
        produto.setQuantidade(5);
        produto.setEstoqueMinimo(2);
        produtoService.cadastrar(produto);

        assertThrows(RegraDeNegocioException.class,
                () -> categoriaService.excluir(catComProduto.getId()));

        categoriaService.excluir(catVazia.getId());
        assertEquals(1, categoriaService.listarTodas().size());
    }
}
