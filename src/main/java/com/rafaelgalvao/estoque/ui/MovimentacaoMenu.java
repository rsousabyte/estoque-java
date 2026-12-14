package com.rafaelgalvao.estoque.ui;

import com.rafaelgalvao.estoque.exception.EstoqueException;
import com.rafaelgalvao.estoque.model.Movimentacao;
import com.rafaelgalvao.estoque.model.Produto;
import com.rafaelgalvao.estoque.service.MovimentacaoService;
import com.rafaelgalvao.estoque.service.ProdutoService;
import com.rafaelgalvao.estoque.util.LeitorTerminal;

import java.util.List;

/**
 * Interface de terminal para registrar entradas, saídas e ajustes de estoque e consultar históricos.
 */
public class MovimentacaoMenu {

    private final LeitorTerminal leitor;
    private final MovimentacaoService movimentacaoService;
    private final ProdutoService produtoService;

    /**
     * Cria o submenu de movimentações.
     *
     * @param leitor utilitário de leitura de entrada do terminal
     * @param movimentacaoService serviço transacional de movimentações
     * @param produtoService serviço de produtos para listagem de apoio
     */
    public MovimentacaoMenu(LeitorTerminal leitor,
                            MovimentacaoService movimentacaoService,
                            ProdutoService produtoService) {
        this.leitor = leitor;
        this.movimentacaoService = movimentacaoService;
        this.produtoService = produtoService;
    }

    /**
     * Exibe o loop interativo do menu de movimentações até o usuário escolher voltar.
     */
    public void exibir() {
        while (!leitor.isFimDeEntrada()) {
            ConsoleHelper.exibirCabecalho("MENU DE MOVIMENTAÇÕES");
            System.out.println("1 - Registrar entrada");
            System.out.println("2 - Registrar saída");
            System.out.println("3 - Registrar ajuste de inventário");
            System.out.println("4 - Consultar movimentações por produto");
            System.out.println("5 - Listar todas as movimentações");
            System.out.println("0 - Voltar");

            int opcao = leitor.lerOpcao("Escolha uma opção: ", 0, 5);
            if (leitor.isFimDeEntrada() || opcao == 0) {
                return;
            }

            try {
                switch (opcao) {
                    case 1 -> registrarEntrada();
                    case 2 -> registrarSaida();
                    case 3 -> registrarAjuste();
                    case 4 -> listarPorProduto();
                    case 5 -> listarTodas();
                    default -> ConsoleHelper.exibirErro("Opção inválida.");
                }
            } catch (EstoqueException e) {
                ConsoleHelper.exibirErro(e.getMessage());
            }
        }
    }

    private void registrarEntrada() {
        exibirProdutosAtivos();
        int produtoId = leitor.lerInteiro("ID do produto: ");
        int quantidade = leitor.lerInteiro("Quantidade de entrada: ");
        String motivo = leitor.lerTexto("Motivo da entrada: ");
        if (leitor.isFimDeEntrada()) {
            return;
        }
        Movimentacao mov = movimentacaoService.registrarEntrada(produtoId, quantidade, motivo);
        ConsoleHelper.exibirSucesso("Entrada registrada! Saldo: "
                + mov.getQuantidadeAnterior() + " -> " + mov.getQuantidadePosterior() + ".");
    }

    private void registrarSaida() {
        exibirProdutosAtivos();
        int produtoId = leitor.lerInteiro("ID do produto: ");
        int quantidade = leitor.lerInteiro("Quantidade de saída: ");
        String motivo = leitor.lerTexto("Motivo da saída: ");
        if (leitor.isFimDeEntrada()) {
            return;
        }
        Movimentacao mov = movimentacaoService.registrarSaida(produtoId, quantidade, motivo);
        ConsoleHelper.exibirSucesso("Saída registrada! Saldo: "
                + mov.getQuantidadeAnterior() + " -> " + mov.getQuantidadePosterior() + ".");
    }

    private void registrarAjuste() {
        exibirProdutosAtivos();
        int produtoId = leitor.lerInteiro("ID do produto: ");
        int contagemReal = leitor.lerInteiro("Quantidade real contada no estoque: ");
        String motivo = leitor.lerTexto("Motivo do ajuste: ");
        if (leitor.isFimDeEntrada()) {
            return;
        }
        Movimentacao mov = movimentacaoService.registrarAjuste(produtoId, contagemReal, motivo);
        ConsoleHelper.exibirSucesso("Ajuste registrado! Diferença movimentada: " + mov.getQuantidade()
                + " (saldo: " + mov.getQuantidadeAnterior() + " -> " + mov.getQuantidadePosterior() + ").");
    }

    private void listarPorProduto() {
        int produtoId = leitor.lerInteiro("ID do produto: ");
        if (leitor.isFimDeEntrada()) {
            return;
        }
        List<Movimentacao> lista = movimentacaoService.listarPorProduto(produtoId);
        ConsoleHelper.exibirCabecalho("MOVIMENTAÇÕES DO PRODUTO ID " + produtoId);
        ConsoleHelper.exibirMovimentacoes(lista);
    }

    private void listarTodas() {
        ConsoleHelper.exibirCabecalho("TODAS AS MOVIMENTAÇÕES");
        ConsoleHelper.exibirMovimentacoes(movimentacaoService.listarTodas());
    }

    private void exibirProdutosAtivos() {
        List<Produto> ativos = produtoService.listarTodos(true);
        ConsoleHelper.exibirCabecalho("PRODUTOS ATIVOS");
        ConsoleHelper.exibirProdutos(ativos);
    }
}
