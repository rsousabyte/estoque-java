package com.rafaelgalvao.estoque.service;

import com.rafaelgalvao.estoque.dao.CategoriaDao;
import com.rafaelgalvao.estoque.dao.Database;
import com.rafaelgalvao.estoque.dao.MovimentacaoDao;
import com.rafaelgalvao.estoque.dao.ProdutoDao;
import com.rafaelgalvao.estoque.exception.RegraDeNegocioException;
import com.rafaelgalvao.estoque.model.Categoria;
import com.rafaelgalvao.estoque.model.Movimentacao;
import com.rafaelgalvao.estoque.model.Produto;
import com.rafaelgalvao.estoque.model.RankingMovimentacao;
import com.rafaelgalvao.estoque.model.ValorTotalEstoque;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RelatorioServiceTest {

    @TempDir
    Path tempDir;

    private CategoriaDao categoriaDao;
    private ProdutoDao produtoDao;
    private MovimentacaoDao movimentacaoDao;
    private CategoriaService categoriaService;
    private ProdutoService produtoService;
    private MovimentacaoService movimentacaoService;
    private RelatorioService relatorioService;

    @BeforeEach
    void setUp() {
        Database database = new Database("jdbc:sqlite:" + tempDir.resolve("teste-relatorio.db"));
        database.inicializar();
        categoriaDao = new CategoriaDao(database);
        produtoDao = new ProdutoDao(database);
        movimentacaoDao = new MovimentacaoDao(database);
        categoriaService = new CategoriaService(categoriaDao);
        produtoService = new ProdutoService(produtoDao, categoriaDao);
        movimentacaoService = new MovimentacaoService(database, produtoDao, movimentacaoDao);
        relatorioService = new RelatorioService(produtoDao, movimentacaoDao, tempDir.resolve("exports"));
    }

    @Test
    void deveCalcularValorTotalDoEstoqueAtivoNoSql() {
        Categoria cat = categoriaService.cadastrar("Informática");
        Produto p1 = cadastrar("SKU-1", "Teclado", cat.getId(), "100.00", "200.00", 2, 1);
        Produto p2 = cadastrar("SKU-2", "Mouse", cat.getId(), "50.00", "90.00", 4, 2);
        Produto inativo = cadastrar("SKU-3", "Item Inativo", cat.getId(), "500.00", "900.00", 10, 1);
        produtoService.desativar(inativo.getId());

        ValorTotalEstoque total = relatorioService.calcularValorTotalEstoque();

        // Ativos: p1 (2*100=200 custo, 2*200=400 venda) + p2 (4*50=200 custo, 4*90=360 venda)
        assertEquals(2, total.getQuantidadeProdutosAtivos());
        assertEquals(6, total.getQuantidadeTotalItens());
        assertEquals(new BigDecimal("400.00"), total.getValorTotalCusto());
        assertEquals(new BigDecimal("760.00"), total.getValorTotalVenda());
        assertTrue(p1.getId() > 0 && p2.getId() > 0);
    }

    @Test
    void deveListarProdutosComEstoqueBaixo() {
        Categoria cat = categoriaService.cadastrar("Cabos");
        cadastrar("CAB-1", "Cabo HDMI", cat.getId(), "20.00", "45.00", 3, 5);
        cadastrar("CAB-2", "Cabo DP", cat.getId(), "30.00", "60.00", 4, 4); // Igual ao mínimo também alerta
        cadastrar("CAB-3", "Cabo USB", cat.getId(), "10.00", "25.00", 10, 3);

        List<Produto> baixos = relatorioService.listarEstoqueBaixo();

        assertEquals(2, baixos.size());
        assertEquals("CAB-1", baixos.get(0).getSku());
        assertEquals("CAB-2", baixos.get(1).getSku());
    }

    @Test
    void deveGerarCsvComBomUtf8EEscapeDeCaracteresEspeciais() throws IOException {
        Categoria cat = categoriaService.cadastrar("Acessórios");
        cadastrar("ACE-1", "Suporte; \"Dobrável\"", cat.getId(), "35.50", "79.90", 3, 2);
        Produto comQuebra = new Produto();
        comQuebra.setSku("ACE-2");
        comQuebra.setNome("Cabo Especial");
        comQuebra.setDescricao("Linha 1\nLinha 2");
        comQuebra.setCategoriaId(cat.getId());
        comQuebra.setPrecoCusto(new BigDecimal("10.00"));
        comQuebra.setPrecoVenda(new BigDecimal("25.00"));
        comQuebra.setQuantidade(5);
        comQuebra.setEstoqueMinimo(1);
        produtoService.cadastrar(comQuebra);

        Path csv = relatorioService.exportarProdutosCsv();
        assertTrue(Files.exists(csv));

        byte[] bytes = Files.readAllBytes(csv);
        // Confere os 3 bytes do BOM UTF-8 (EF BB BF)
        assertEquals((byte) 0xEF, bytes[0]);
        assertEquals((byte) 0xBB, bytes[1]);
        assertEquals((byte) 0xBF, bytes[2]);

        String conteudo = Files.readString(csv, StandardCharsets.UTF_8);
        assertTrue(conteudo.contains("\"Suporte; \"\"Dobrável\"\"\""));
        assertTrue(conteudo.contains("\"Linha 1\nLinha 2\""));
        assertTrue(conteudo.contains(";35,50;"));
    }

    @Test
    void deveRetornarHistoricoMaisRecentePrimeiroERankingTop5() {
        Categoria cat = categoriaService.cadastrar("Geral");
        Produto p1 = cadastrar("G-1", "Item 1", cat.getId(), "10.00", "20.00", 10, 2);
        Produto p2 = cadastrar("G-2", "Item 2", cat.getId(), "10.00", "20.00", 10, 2);

        movimentacaoService.registrarEntrada(p1.getId(), 5, "Primeira");
        movimentacaoService.registrarSaida(p1.getId(), 2, "Segunda");
        movimentacaoService.registrarEntrada(p2.getId(), 3, "Única");

        List<Movimentacao> historico = relatorioService.historicoPorProduto(p1.getId());
        assertEquals(2, historico.size());
        assertEquals("Segunda", historico.get(0).getMotivo());
        assertEquals("Primeira", historico.get(1).getMotivo());

        List<RankingMovimentacao> ranking = relatorioService.rankingTop5MaisMovimentados();
        assertEquals(2, ranking.size());
        assertEquals("G-1", ranking.get(0).getSku());
        assertEquals(2, ranking.get(0).getTotalMovimentacoes());
    }

    @Test
    void deveCarregarDadosDeDemonstracaoSomenteQuandoBancoEstiverVazio() {
        DadosDemonstracaoService demo = new DadosDemonstracaoService(
                categoriaDao, produtoDao, movimentacaoDao,
                categoriaService, produtoService, movimentacaoService);

        demo.carregarSeVazio();

        assertEquals(3, categoriaDao.contar());
        assertEquals(10, produtoDao.contar());
        assertTrue(movimentacaoDao.contar() > 0);
        assertFalse(relatorioService.listarEstoqueBaixo().isEmpty());

        assertThrows(RegraDeNegocioException.class, demo::carregarSeVazio);
    }

    private Produto cadastrar(String sku, String nome, Long categoriaId,
                              String custo, String venda, int quantidade, int minimo) {
        Produto produto = new Produto();
        produto.setSku(sku);
        produto.setNome(nome);
        produto.setCategoriaId(categoriaId);
        produto.setPrecoCusto(new BigDecimal(custo));
        produto.setPrecoVenda(new BigDecimal(venda));
        produto.setQuantidade(quantidade);
        produto.setEstoqueMinimo(minimo);
        return produtoService.cadastrar(produto);
    }
}
