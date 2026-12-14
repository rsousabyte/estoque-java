package com.rafaelgalvao.estoque.ui;

import com.rafaelgalvao.estoque.exception.EstoqueException;
import com.rafaelgalvao.estoque.model.Categoria;
import com.rafaelgalvao.estoque.service.CategoriaService;
import com.rafaelgalvao.estoque.util.LeitorTerminal;

import java.util.List;

/**
 * Interface de terminal para gerenciamento de categorias de produtos.
 */
public class CategoriaMenu {

    private final LeitorTerminal leitor;
    private final CategoriaService categoriaService;

    /**
     * Cria o submenu de categorias.
     *
     * @param leitor utilitário de leitura de entrada do terminal
     * @param categoriaService serviço com as regras de negócio de categorias
     */
    public CategoriaMenu(LeitorTerminal leitor, CategoriaService categoriaService) {
        this.leitor = leitor;
        this.categoriaService = categoriaService;
    }

    /**
     * Exibe o loop interativo do menu de categorias até o usuário escolher voltar.
     */
    public void exibir() {
        while (!leitor.isFimDeEntrada()) {
            ConsoleHelper.exibirCabecalho("MENU DE CATEGORIAS");
            System.out.println("1 - Cadastrar categoria");
            System.out.println("2 - Listar categorias");
            System.out.println("3 - Renomear categoria");
            System.out.println("4 - Excluir categoria");
            System.out.println("0 - Voltar");

            int opcao = leitor.lerOpcao("Escolha uma opção: ", 0, 4);
            if (leitor.isFimDeEntrada() || opcao == 0) {
                return;
            }

            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> listar();
                    case 3 -> renomear();
                    case 4 -> excluir();
                    default -> ConsoleHelper.exibirErro("Opção inválida.");
                }
            } catch (EstoqueException e) {
                ConsoleHelper.exibirErro(e.getMessage());
            }
        }
    }

    private void cadastrar() {
        String nome = leitor.lerTexto("Nome da categoria: ");
        if (leitor.isFimDeEntrada()) {
            return;
        }
        Categoria criada = categoriaService.cadastrar(nome);
        ConsoleHelper.exibirSucesso("Categoria cadastrada com ID " + criada.getId() + ": " + criada.getNome());
    }

    private void listar() {
        List<Categoria> categorias = categoriaService.listarTodas();
        ConsoleHelper.exibirCabecalho("LISTA DE CATEGORIAS");
        ConsoleHelper.exibirCategorias(categorias);
    }

    private void renomear() {
        listar();
        int id = leitor.lerInteiro("ID da categoria para renomear: ");
        String novoNome = leitor.lerTexto("Novo nome da categoria: ");
        if (leitor.isFimDeEntrada()) {
            return;
        }
        Categoria atualizada = categoriaService.atualizar(id, novoNome);
        ConsoleHelper.exibirSucesso("Categoria atualizada para: " + atualizada.getNome());
    }

    private void excluir() {
        listar();
        int id = leitor.lerInteiro("ID da categoria para excluir: ");
        if (leitor.isFimDeEntrada()) {
            return;
        }
        Categoria categoria = categoriaService.buscarPorId(id);
        if (leitor.lerSimNao("Confirma a exclusão da categoria '" + categoria.getNome() + "'?")) {
            categoriaService.excluir(id);
            ConsoleHelper.exibirSucesso("Categoria excluída com sucesso.");
        } else {
            System.out.println("Operação cancelada.");
        }
    }
}
