package com.rafaelgalvao.estoque.service;

import com.rafaelgalvao.estoque.dao.MovimentacaoDao;
import com.rafaelgalvao.estoque.dao.ProdutoDao;
import com.rafaelgalvao.estoque.exception.RecursoNaoEncontradoException;
import com.rafaelgalvao.estoque.exception.ValidacaoException;
import com.rafaelgalvao.estoque.model.Movimentacao;
import com.rafaelgalvao.estoque.model.Produto;
import com.rafaelgalvao.estoque.model.RankingMovimentacao;
import com.rafaelgalvao.estoque.model.ValorTotalEstoque;
import com.rafaelgalvao.estoque.util.ExportadorCsv;
import com.rafaelgalvao.estoque.util.FormatadorBr;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Gera relatórios gerenciais de estoque e realiza exportações CSV compatíveis com Excel em pt-BR.
 */
public class RelatorioService {

    /** Pasta padrão onde os arquivos CSV exportados são gravados. */
    public static final Path PASTA_EXPORTS_PADRAO = Path.of("exports");

    private static final int LIMITE_RANKING_PADRAO = 5;
    private static final DateTimeFormatter FORMATO_NOME_ARQUIVO =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private final ProdutoDao produtoDao;
    private final MovimentacaoDao movimentacaoDao;
    private final Path pastaExports;

    /**
     * Cria o serviço de relatórios gravando arquivos CSV na pasta padrão {@code exports/}.
     *
     * @param produtoDao DAO de produtos
     * @param movimentacaoDao DAO de movimentações
     */
    public RelatorioService(ProdutoDao produtoDao, MovimentacaoDao movimentacaoDao) {
        this(produtoDao, movimentacaoDao, PASTA_EXPORTS_PADRAO);
    }

    /**
     * Cria o serviço de relatórios com diretório de exportação configurável (útil para testes).
     *
     * @param produtoDao DAO de produtos
     * @param movimentacaoDao DAO de movimentações
     * @param pastaExports diretório onde os arquivos CSV serão salvos
     */
    public RelatorioService(ProdutoDao produtoDao, MovimentacaoDao movimentacaoDao, Path pastaExports) {
        this.produtoDao = produtoDao;
        this.movimentacaoDao = movimentacaoDao;
        this.pastaExports = pastaExports;
    }

    /**
     * Lista os produtos ativos cujo saldo atual está igual ou abaixo do estoque mínimo.
     *
     * @return lista de produtos que precisam de reposição
     */
    public List<Produto> listarEstoqueBaixo() {
        return produtoDao.listarEstoqueBaixo();
    }

    /**
     * Calcula o valor total do estoque ativo (a preço de custo e venda) diretamente no SQL.
     *
     * @return consolidado financeiro e quantitativo do estoque ativo
     */
    public ValorTotalEstoque calcularValorTotalEstoque() {
        return produtoDao.calcularValorTotalEstoque();
    }

    /**
     * Retorna o histórico de movimentações de um produto específico, da mais recente para a mais antiga.
     *
     * @param produtoId identificador do produto
     * @return lista ordenada do registro mais recente ao mais antigo
     */
    public List<Movimentacao> historicoPorProduto(long produtoId) {
        produtoDao.buscarPorId(produtoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Produto não encontrado para o ID: " + produtoId));
        return movimentacaoDao.listarPorProduto(produtoId);
    }

    /**
     * Retorna o ranking dos 5 produtos com maior quantidade de movimentações registradas.
     *
     * @return lista com até 5 produtos ordenados por movimentações
     */
    public List<RankingMovimentacao> rankingTop5MaisMovimentados() {
        return rankingMaisMovimentados(LIMITE_RANKING_PADRAO);
    }

    /**
     * Retorna o ranking dos produtos mais movimentados respeitando o limite informado.
     *
     * @param limite quantidade máxima de itens no ranking (deve ser maior que zero)
     * @return lista ordenada pelos produtos mais movimentados
     */
    public List<RankingMovimentacao> rankingMaisMovimentados(int limite) {
        if (limite <= 0) {
            throw new ValidacaoException("O limite do ranking deve ser maior que zero.");
        }
        return movimentacaoDao.listarTopMaisMovimentados(limite);
    }

    /**
     * Exporta todos os produtos cadastrados para um arquivo CSV na pasta {@code exports/}.
     *
     * @return caminho do arquivo CSV gerado
     */
    public Path exportarProdutosCsv() {
        String nomeArquivo = "estoque-produtos-" + LocalDateTime.now().format(FORMATO_NOME_ARQUIVO) + ".csv";
        Path destino = pastaExports.resolve(nomeArquivo);

        String[] cabecalho = {
                "ID", "SKU", "Nome", "Descrição", "Categoria",
                "Preço Custo", "Preço Venda", "Quantidade", "Estoque Mínimo",
                "Valor Estoque (Custo)", "Status", "Criado Em"
        };

        List<Produto> produtos = produtoDao.listarTodos(false);
        List<String[]> linhas = new ArrayList<>(produtos.size());
        for (Produto produto : produtos) {
            linhas.add(new String[]{
                    String.valueOf(produto.getId()),
                    produto.getSku(),
                    produto.getNome(),
                    produto.getDescricao(),
                    produto.getCategoriaNome(),
                    FormatadorBr.formatarDecimal(produto.getPrecoCusto()),
                    FormatadorBr.formatarDecimal(produto.getPrecoVenda()),
                    String.valueOf(produto.getQuantidade()),
                    String.valueOf(produto.getEstoqueMinimo()),
                    FormatadorBr.formatarDecimal(produto.calcularValorEmEstoque()),
                    produto.isAtivo() ? "Ativo" : "Inativo",
                    FormatadorBr.formatarDataHora(produto.getCriadoEm())
            });
        }

        return ExportadorCsv.escrever(destino, cabecalho, linhas);
    }

    /**
     * Exporta todo o histórico de movimentações para um arquivo CSV na pasta {@code exports/}.
     *
     * @return caminho do arquivo CSV gerado
     */
    public Path exportarMovimentacoesCsv() {
        String nomeArquivo = "movimentacoes-" + LocalDateTime.now().format(FORMATO_NOME_ARQUIVO) + ".csv";
        Path destino = pastaExports.resolve(nomeArquivo);

        String[] cabecalho = {
                "ID", "Data/Hora", "SKU", "Produto", "Tipo",
                "Quantidade", "Saldo Anterior", "Saldo Posterior", "Motivo"
        };

        List<Movimentacao> movimentacoes = movimentacaoDao.listarTodas();
        List<String[]> linhas = new ArrayList<>(movimentacoes.size());
        for (Movimentacao mov : movimentacoes) {
            linhas.add(new String[]{
                    String.valueOf(mov.getId()),
                    FormatadorBr.formatarDataHora(mov.getDataHora()),
                    mov.getProdutoSku(),
                    mov.getProdutoNome(),
                    mov.getTipo().getDescricao(),
                    String.valueOf(mov.getQuantidade()),
                    String.valueOf(mov.getQuantidadeAnterior()),
                    String.valueOf(mov.getQuantidadePosterior()),
                    mov.getMotivo()
            });
        }

        return ExportadorCsv.escrever(destino, cabecalho, linhas);
    }
}
