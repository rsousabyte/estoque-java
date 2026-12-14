package com.rafaelgalvao.estoque.ui;

import com.rafaelgalvao.estoque.exception.EstoqueException;
import com.rafaelgalvao.estoque.model.Categoria;
import com.rafaelgalvao.estoque.model.Produto;
import com.rafaelgalvao.estoque.service.CategoriaService;
import com.rafaelgalvao.estoque.service.ProdutoService;
import com.rafaelgalvao.estoque.util.FormatadorBr;
import com.rafaelgalvao.estoque.util.LeitorTerminal;

import java.math.BigDecimal;
import java.util.List;

/**
 * Interface de terminal para cadastro, consulta, edição e ativação/desativação de produtos.
 */
public class ProdutoMenu {

    private final LeitorTerminal leitor;
    private final ProdutoService produtoService;
    private final CategoriaService categoriaService;

    /**
     * Cria o submenu de produtos.
     *
     * @param leitor utilitário de leitura de entrada do terminal
     * @param produtoService serviço de regras de negócio de produtos
     * @param categoriaService serviço de categorias para listagem no cadastro/edição
     */
    public ProdutoMenu(LeitorTerminal leitor, ProdutoService produtoService, CategoriaService categoriaService) {
        this.leitor = leitor;
        this.produtoService = produtoService;
        this.categoriaService = categoriaService;
    }

    /**
     * Exibe o loop interativo do menu de produtos até o usuário escolher voltar.
     */
    public void exibir() {
        while (!leitor.isFimDeEntrada()) {
            ConsoleHelper.exibirCabecalho("MENU DE PRODUTOS");
            System.out.println("1 - Cadastrar produto");
            System.out.println("2 - Listar produtos ativos");
            System.out.println("3 - Listar todos os produtos (inclui inativos)");
            System.out.println("4 - Buscar produto por ID");
            System.out.println("5 - Buscar produto por SKU");
            System.out.println("6 - Buscar produtos por nome");
            System.out.println("7 - Editar produto");
            System.out.println("8 - Desativar produto");
            System.out.println("9 - Reativar produto");
            System.out.println("0 - Voltar");

            int opcao = leitor.lerOpcao("Escolha uma opção: ", 0, 9);
            if (leitor.isFimDeEntrada() || opcao == 0) {
                return;
            }

            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> listar(true);
                    case 3 -> listar(false);
                    case 4 -> buscarPorId();
                    case 5 -> buscarPorSku();
                    case 6 -> buscarPorNome();
                    case 7 -> editar();
                    case 8 -> desativar();
                    case 9 -> reativar();
                    default -> ConsoleHelper.exibirErro("Opção inválida.");
                }
            } catch (EstoqueException e) {
                ConsoleHelper.exibirErro(e.getMessage());
            }
        }
    }

    private void cadastrar() {
        List<Categoria> categorias = categoriaService.listarTodas();
        if (categorias.isEmpty()) {
            ConsoleHelper.exibirErro("Cadastre ao menos uma categoria antes de cadastrar produtos.");
            return;
        }

        ConsoleHelper.exibirCabecalho("CADASTRAR PRODUTO");
        String sku = leitor.lerTexto("SKU: ");
        String nome = leitor.lerTexto("Nome: ");
        String descricao = leitor.lerTextoOpcional("Descrição (opcional): ");

        System.out.println("\nCategorias disponíveis:");
        ConsoleHelper.exibirCategorias(categorias);
        long categoriaId = leitor.lerInteiro("ID da categoria: ");

        BigDecimal precoCusto = leitor.lerDecimal("Preço de custo (R$): ");
        BigDecimal precoVenda = leitor.lerDecimal("Preço de venda (R$): ");
        int quantidade = leitor.lerInteiro("Quantidade inicial: ");
        int estoqueMinimo = leitor.lerInteiro("Estoque mínimo: ");

        if (leitor.isFimDeEntrada()) {
            return;
        }

        Produto novo = new Produto();
        novo.setSku(sku);
        novo.setNome(nome);
        novo.setDescricao(descricao);
        novo.setCategoriaId(categoriaId);
        novo.setPrecoCusto(precoCusto);
        novo.setPrecoVenda(precoVenda);
        novo.setQuantidade(quantidade);
        novo.setEstoqueMinimo(estoqueMinimo);

        Produto salvo = produtoService.cadastrar(novo);
        ConsoleHelper.exibirSucesso("Produto cadastrado com ID " + salvo.getId() + " (SKU: " + salvo.getSku() + ").");
    }

    private void listar(boolean apenasAtivos) {
        String titulo = apenasAtivos ? "PRODUTOS ATIVOS" : "TODOS OS PRODUTOS";
        ConsoleHelper.exibirCabecalho(titulo);
        ConsoleHelper.exibirProdutos(produtoService.listarTodos(apenasAtivos));
    }

    private void buscarPorId() {
        int id = leitor.lerInteiro("ID do produto: ");
        if (leitor.isFimDeEntrada()) {
            return;
        }
        exibirDetalhesProduto(produtoService.buscarPorId(id));
    }

    private void buscarPorSku() {
        String sku = leitor.lerTexto("SKU do produto: ");
        if (leitor.isFimDeEntrada()) {
            return;
        }
        exibirDetalhesProduto(produtoService.buscarPorSku(sku));
    }

    private void buscarPorNome() {
        String termo = leitor.lerTexto("Parte do nome do produto: ");
        if (leitor.isFimDeEntrada()) {
            return;
        }
        List<Produto> encontrados = produtoService.buscarPorNome(termo);
        ConsoleHelper.exibirCabecalho("RESULTADOS DA BUSCA POR '" + termo + "'");
        ConsoleHelper.exibirProdutos(encontrados);
    }

    private void editar() {
        int id = leitor.lerInteiro("ID do produto para editar: ");
        if (leitor.isFimDeEntrada()) {
            return;
        }
        Produto atual = produtoService.buscarPorId(id);
        exibirDetalhesProduto(atual);

        System.out.println("\nInforme os novos dados (pressione Enter nos campos de texto para manter o atual):");
        String sku = leitor.lerTextoOpcional("SKU [" + atual.getSku() + "]: ");
        String nome = leitor.lerTextoOpcional("Nome [" + atual.getNome() + "]: ");
        String descricao = leitor.lerTextoOpcional("Descrição [" + atual.getDescricao() + "]: ");

        System.out.println("\nCategorias disponíveis:");
        ConsoleHelper.exibirCategorias(categoriaService.listarTodas());
        int categoriaId = leitor.lerInteiro("ID da categoria (atual " + atual.getCategoriaId() + "): ");

        BigDecimal precoCusto = leitor.lerDecimal("Preço de custo (atual " + FormatadorBr.formatarDecimal(atual.getPrecoCusto()) + "): ");
        BigDecimal precoVenda = leitor.lerDecimal("Preço de venda (atual " + FormatadorBr.formatarDecimal(atual.getPrecoVenda()) + "): ");
        int estoqueMinimo = leitor.lerInteiro("Estoque mínimo (atual " + atual.getEstoqueMinimo() + "): ");

        if (leitor.isFimDeEntrada()) {
            return;
        }

        atual.setSku(sku.isEmpty() ? atual.getSku() : sku);
        atual.setNome(nome.isEmpty() ? atual.getNome() : nome);
        atual.setDescricao(descricao.isEmpty() ? atual.getDescricao() : descricao);
        atual.setCategoriaId((long) categoriaId);
        atual.setPrecoCusto(precoCusto);
        atual.setPrecoVenda(precoVenda);
        atual.setEstoqueMinimo(estoqueMinimo);

        Produto atualizado = produtoService.atualizar(atual);
        ConsoleHelper.exibirSucesso("Produto atualizado: " + atualizado.getNome() + " (SKU: " + atualizado.getSku() + ").");
    }

    private void desativar() {
        int id = leitor.lerInteiro("ID do produto para desativar: ");
        if (leitor.isFimDeEntrada()) {
            return;
        }
        Produto produto = produtoService.buscarPorId(id);
        if (leitor.lerSimNao("Confirma a desativação do produto '" + produto.getNome() + "' (SKU: " + produto.getSku() + ")?")) {
            produtoService.desativar(id);
            ConsoleHelper.exibirSucesso("Produto desativado. O histórico de movimentações foi preservado.");
        } else {
            System.out.println("Operação cancelada.");
        }
    }

    private void reativar() {
        int id = leitor.lerInteiro("ID do produto para reativar: ");
        if (leitor.isFimDeEntrada()) {
            return;
        }
        produtoService.reativar(id);
        ConsoleHelper.exibirSucesso("Produto reativado com sucesso.");
    }

    private void exibirDetalhesProduto(Produto p) {
        ConsoleHelper.exibirCabecalho("DETALHES DO PRODUTO");
        System.out.println("ID:              " + p.getId());
        System.out.println("SKU:             " + p.getSku());
        System.out.println("Nome:            " + p.getNome());
        System.out.println("Descrição:       " + (p.getDescricao().isEmpty() ? "-" : p.getDescricao()));
        System.out.println("Categoria:       " + p.getCategoriaNome() + " (ID " + p.getCategoriaId() + ")");
        System.out.println("Preço de custo:  " + FormatadorBr.formatarMoeda(p.getPrecoCusto()));
        System.out.println("Preço de venda:  " + FormatadorBr.formatarMoeda(p.getPrecoVenda()));
        System.out.println("Saldo atual:     " + p.getQuantidade());
        System.out.println("Estoque mínimo:  " + p.getEstoqueMinimo() + (p.isEstoqueBaixo() ? " [ESTOQUE BAIXO]" : ""));
        System.out.println("Valor em estoque:" + " " + FormatadorBr.formatarMoeda(p.calcularValorEmEstoque()));
        System.out.println("Status:          " + (p.isAtivo() ? "Ativo" : "Inativo"));
        System.out.println("Criado em:       " + FormatadorBr.formatarDataHora(p.getCriadoEm()));
    }
}
