package com.rafaelgalvao.estoque.ui;

import com.rafaelgalvao.estoque.exception.EstoqueException;
import com.rafaelgalvao.estoque.model.Movimentacao;
import com.rafaelgalvao.estoque.model.Produto;
import com.rafaelgalvao.estoque.model.RankingMovimentacao;
import com.rafaelgalvao.estoque.model.ValorTotalEstoque;
import com.rafaelgalvao.estoque.service.RelatorioService;
import com.rafaelgalvao.estoque.util.FormatadorBr;
import com.rafaelgalvao.estoque.util.LeitorTerminal;

import java.nio.file.Path;
import java.util.List;

/**
 * Interface de terminal para exibição de relatórios gerenciais e exportação em CSV.
 */
public class RelatorioMenu {

    private final LeitorTerminal leitor;
    private final RelatorioService relatorioService;

    /**
     * Cria o submenu de relatórios.
     *
     * @param leitor utilitário de leitura de entrada do terminal
     * @param relatorioService serviço responsável pelas consultas e exportações
     */
    public RelatorioMenu(LeitorTerminal leitor, RelatorioService relatorioService) {
        this.leitor = leitor;
        this.relatorioService = relatorioService;
    }

    /**
     * Exibe o loop interativo do menu de relatórios até o usuário escolher voltar.
     */
    public void exibir() {
        while (!leitor.isFimDeEntrada()) {
            ConsoleHelper.exibirCabecalho("MENU DE RELATÓRIOS");
            System.out.println("1 - Produtos com estoque baixo");
            System.out.println("2 - Valor total do estoque (custo e venda)");
            System.out.println("3 - Histórico de movimentações por produto");
            System.out.println("4 - Ranking dos 5 produtos mais movimentados");
            System.out.println("5 - Exportar produtos para CSV");
            System.out.println("6 - Exportar movimentações para CSV");
            System.out.println("0 - Voltar");

            int opcao = leitor.lerOpcao("Escolha uma opção: ", 0, 6);
            if (leitor.isFimDeEntrada() || opcao == 0) {
                return;
            }

            try {
                switch (opcao) {
                    case 1 -> exibirEstoqueBaixo();
                    case 2 -> exibirValorTotal();
                    case 3 -> exibirHistoricoProduto();
                    case 4 -> exibirRankingTop5();
                    case 5 -> exportarProdutos();
                    case 6 -> exportarMovimentacoes();
                    default -> ConsoleHelper.exibirErro("Opção inválida.");
                }
            } catch (EstoqueException e) {
                ConsoleHelper.exibirErro(e.getMessage());
            }
        }
    }

    private void exibirEstoqueBaixo() {
        List<Produto> produtos = relatorioService.listarEstoqueBaixo();
        ConsoleHelper.exibirCabecalho("PRODUTOS COM ESTOQUE BAIXO (SALDO <= MÍNIMO)");
        ConsoleHelper.exibirProdutos(produtos);
    }

    private void exibirValorTotal() {
        ValorTotalEstoque resumo = relatorioService.calcularValorTotalEstoque();
        ConsoleHelper.exibirCabecalho("VALOR TOTAL DO ESTOQUE ATIVO");
        System.out.println("Produtos ativos cadastrados: " + resumo.getQuantidadeProdutosAtivos());
        System.out.println("Total de unidades em estoque:" + " " + resumo.getQuantidadeTotalItens());
        System.out.println("Valor total a preço de custo:" + " " + FormatadorBr.formatarMoeda(resumo.getValorTotalCusto()));
        System.out.println("Valor total a preço de venda:" + " " + FormatadorBr.formatarMoeda(resumo.getValorTotalVenda()));
    }

    private void exibirHistoricoProduto() {
        int produtoId = leitor.lerInteiro("ID do produto: ");
        if (leitor.isFimDeEntrada()) {
            return;
        }
        List<Movimentacao> historico = relatorioService.historicoPorProduto(produtoId);
        ConsoleHelper.exibirCabecalho("HISTÓRICO DO PRODUTO ID " + produtoId + " (MAIS RECENTES PRIMEIRO)");
        ConsoleHelper.exibirMovimentacoes(historico);
    }

    private void exibirRankingTop5() {
        List<RankingMovimentacao> ranking = relatorioService.rankingTop5MaisMovimentados();
        ConsoleHelper.exibirCabecalho("TOP 5 PRODUTOS MAIS MOVIMENTADOS");
        if (ranking.isEmpty()) {
            System.out.println("Nenhuma movimentação registrada ainda.");
            return;
        }
        String formato = "%-4s | %-10s | %-30s | %13s | %16s%n";
        System.out.printf(formato, "Pos", "SKU", "Produto", "Movimentações", "Total Unidades");
        System.out.println("-----+------------+--------------------------------+---------------+-----------------");
        for (int i = 0; i < ranking.size(); i++) {
            RankingMovimentacao item = ranking.get(i);
            System.out.printf(formato,
                    (i + 1) + "º",
                    ConsoleHelper.limitar(item.getSku(), 10),
                    ConsoleHelper.limitar(item.getNome(), 30),
                    item.getTotalMovimentacoes(),
                    item.getTotalUnidadesMovimentadas());
        }
    }

    private void exportarProdutos() {
        Path arquivo = relatorioService.exportarProdutosCsv();
        ConsoleHelper.exibirSucesso("Produtos exportados para: " + arquivo.toString());
    }

    private void exportarMovimentacoes() {
        Path arquivo = relatorioService.exportarMovimentacoesCsv();
        ConsoleHelper.exibirSucesso("Movimentações exportadas para: " + arquivo.toString());
    }
}
