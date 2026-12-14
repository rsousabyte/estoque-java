package com.rafaelgalvao.estoque.ui;

import com.rafaelgalvao.estoque.exception.EstoqueException;
import com.rafaelgalvao.estoque.service.DadosDemonstracaoService;
import com.rafaelgalvao.estoque.util.LeitorTerminal;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Orquestra o loop principal do menu no terminal e trata exceções de negócio e falhas inesperadas.
 */
public class MenuPrincipal {

    private final LeitorTerminal leitor;
    private final ProdutoMenu produtoMenu;
    private final CategoriaMenu categoriaMenu;
    private final MovimentacaoMenu movimentacaoMenu;
    private final RelatorioMenu relatorioMenu;
    private final DadosDemonstracaoService dadosDemonstracaoService;
    private final Logger logger;

    /**
     * Cria o menu principal conectando todos os submenus e serviços necessários.
     *
     * @param leitor utilitário de leitura de entrada do terminal
     * @param produtoMenu submenu de produtos
     * @param categoriaMenu submenu de categorias
     * @param movimentacaoMenu submenu de movimentações
     * @param relatorioMenu submenu de relatórios
     * @param dadosDemonstracaoService serviço de carga inicial de demonstração
     * @param logger logger gravado em {@code logs/estoque.log}
     */
    public MenuPrincipal(LeitorTerminal leitor,
                         ProdutoMenu produtoMenu,
                         CategoriaMenu categoriaMenu,
                         MovimentacaoMenu movimentacaoMenu,
                         RelatorioMenu relatorioMenu,
                         DadosDemonstracaoService dadosDemonstracaoService,
                         Logger logger) {
        this.leitor = leitor;
        this.produtoMenu = produtoMenu;
        this.categoriaMenu = categoriaMenu;
        this.movimentacaoMenu = movimentacaoMenu;
        this.relatorioMenu = relatorioMenu;
        this.dadosDemonstracaoService = dadosDemonstracaoService;
        this.logger = logger;
    }

    /**
     * Inicia o loop interativo do sistema até que o usuário escolha sair ou a entrada termine (EOF).
     */
    public void exibir() {
        while (!leitor.isFimDeEntrada()) {
            ConsoleHelper.exibirCabecalho("SISTEMA DE CONTROLE DE ESTOQUE");
            System.out.println("1 - Produtos");
            System.out.println("2 - Categorias");
            System.out.println("3 - Movimentações");
            System.out.println("4 - Relatórios");
            System.out.println("5 - Carregar dados de demonstração");
            System.out.println("0 - Sair");

            int opcao = leitor.lerOpcao("Escolha uma opção: ", 0, 5);
            if (leitor.isFimDeEntrada() || opcao == 0) {
                System.out.println("\nEncerrando o sistema. Até logo!");
                return;
            }

            try {
                switch (opcao) {
                    case 1 -> produtoMenu.exibir();
                    case 2 -> categoriaMenu.exibir();
                    case 3 -> movimentacaoMenu.exibir();
                    case 4 -> relatorioMenu.exibir();
                    case 5 -> carregarDemonstracao();
                    default -> ConsoleHelper.exibirErro("Opção inválida.");
                }
            } catch (EstoqueException e) {
                ConsoleHelper.exibirErro(e.getMessage());
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Erro inesperado durante a execução do menu principal", e);
                System.out.println("\nErro inesperado. Consulte o arquivo logs/estoque.log para mais detalhes.");
            }
        }
    }

    private void carregarDemonstracao() {
        dadosDemonstracaoService.carregarSeVazio();
        ConsoleHelper.exibirSucesso("Dados de demonstração carregados (3 categorias, 10 produtos e movimentações iniciais).");
    }
}
