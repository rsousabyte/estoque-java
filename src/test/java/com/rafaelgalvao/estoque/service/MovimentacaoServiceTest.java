package com.rafaelgalvao.estoque.service;

import com.rafaelgalvao.estoque.dao.CategoriaDao;
import com.rafaelgalvao.estoque.dao.Database;
import com.rafaelgalvao.estoque.dao.MovimentacaoDao;
import com.rafaelgalvao.estoque.dao.ProdutoDao;
import com.rafaelgalvao.estoque.exception.PersistenciaException;
import com.rafaelgalvao.estoque.exception.RegraDeNegocioException;
import com.rafaelgalvao.estoque.model.Categoria;
import com.rafaelgalvao.estoque.model.Movimentacao;
import com.rafaelgalvao.estoque.model.Produto;
import com.rafaelgalvao.estoque.model.TipoMovimentacao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MovimentacaoServiceTest {

    @TempDir
    Path tempDir;

    private Database database;
    private ProdutoDao produtoDao;
    private MovimentacaoDao movimentacaoDao;
    private ProdutoService produtoService;
    private MovimentacaoService movimentacaoService;
    private Produto produto;

    @BeforeEach
    void setUp() {
        database = new Database("jdbc:sqlite:" + tempDir.resolve("teste-movimentacao.db"));
        database.inicializar();
        CategoriaDao categoriaDao = new CategoriaDao(database);
        produtoDao = new ProdutoDao(database);
        movimentacaoDao = new MovimentacaoDao(database);

        CategoriaService categoriaService = new CategoriaService(categoriaDao);
        produtoService = new ProdutoService(produtoDao, categoriaDao);
        movimentacaoService = new MovimentacaoService(database, produtoDao, movimentacaoDao);

        Categoria categoria = categoriaService.cadastrar("Áudio");
        Produto novo = new Produto();
        novo.setSku("AUD-001");
        novo.setNome("Headset USB");
        novo.setCategoriaId(categoria.getId());
        novo.setPrecoCusto(new BigDecimal("80.00"));
        novo.setPrecoVenda(new BigDecimal("150.00"));
        novo.setQuantidade(10);
        novo.setEstoqueMinimo(3);
        produto = produtoService.cadastrar(novo);
    }

    @Test
    void deveRegistrarEntradaESomarSaldo() {
        Movimentacao mov = movimentacaoService.registrarEntrada(produto.getId(), 5, "Compra fornecedor");

        assertEquals(TipoMovimentacao.ENTRADA, mov.getTipo());
        assertEquals(5, mov.getQuantidade());
        assertEquals(10, mov.getQuantidadeAnterior());
        assertEquals(15, mov.getQuantidadePosterior());
        assertEquals(15, produtoService.buscarPorId(produto.getId()).getQuantidade());
    }

    @Test
    void deveRecusarSaidaMaiorQueEstoqueEManterSaldoIgual() {
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> movimentacaoService.registrarSaida(produto.getId(), 15, "Venda grande"));

        assertTrue(ex.getMessage().contains("10"));
        assertEquals(10, produtoService.buscarPorId(produto.getId()).getQuantidade());
        assertEquals(0, movimentacaoService.listarPorProduto(produto.getId()).size());
    }

    @Test
    void deveRegistrarAjusteGravandoDiferencaEAtualizandoSaldo() {
        Movimentacao mov = movimentacaoService.registrarAjuste(produto.getId(), 7, "Contagem mensal");

        assertEquals(TipoMovimentacao.AJUSTE, mov.getTipo());
        assertEquals(3, mov.getQuantidade());
        assertEquals(10, mov.getQuantidadeAnterior());
        assertEquals(7, mov.getQuantidadePosterior());
        assertEquals(7, produtoService.buscarPorId(produto.getId()).getQuantidade());
    }

    @Test
    void deveRecusarAjusteSemDiferenca() {
        assertThrows(RegraDeNegocioException.class,
                () -> movimentacaoService.registrarAjuste(produto.getId(), 10, "Contagem idêntica"));
        assertEquals(0, movimentacaoService.listarPorProduto(produto.getId()).size());
    }

    @Test
    void deveRecusarMovimentacaoEmProdutoInativo() {
        produtoService.desativar(produto.getId());

        assertThrows(RegraDeNegocioException.class,
                () -> movimentacaoService.registrarEntrada(produto.getId(), 2, "Tentativa entrada"));
        assertThrows(RegraDeNegocioException.class,
                () -> movimentacaoService.registrarSaida(produto.getId(), 2, "Tentativa saída"));
        assertThrows(RegraDeNegocioException.class,
                () -> movimentacaoService.registrarAjuste(produto.getId(), 5, "Tentativa ajuste"));
    }

    @Test
    void deveFazerRollbackQuandoFalhaRegistroDeMovimentacaoNaTransacao() {
        MovimentacaoDao daoComFalha = new MovimentacaoDao(database) {
            @Override
            public Movimentacao inserir(Connection conexao, Movimentacao movimentacao) throws SQLException {
                throw new SQLException("Falha simulada ao gravar histórico");
            }
        };
        MovimentacaoService serviceComFalha = new MovimentacaoService(database, produtoDao, daoComFalha);

        assertThrows(PersistenciaException.class,
                () -> serviceComFalha.registrarEntrada(produto.getId(), 20, "Entrada com falha"));

        // Como a transação sofreu rollback, a quantidade do produto deve permanecer exatamente em 10.
        assertEquals(10, produtoService.buscarPorId(produto.getId()).getQuantidade());
        assertEquals(0, movimentacaoDao.contar());
    }
}
