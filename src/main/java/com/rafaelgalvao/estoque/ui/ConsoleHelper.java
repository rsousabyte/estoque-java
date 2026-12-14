package com.rafaelgalvao.estoque.ui;

import com.rafaelgalvao.estoque.model.Categoria;
import com.rafaelgalvao.estoque.model.Movimentacao;
import com.rafaelgalvao.estoque.model.Produto;
import com.rafaelgalvao.estoque.util.FormatadorBr;

import java.util.List;

/**
 * Centraliza a formatação visual de títulos, mensagens e tabelas alinhadas no terminal.
 */
final class ConsoleHelper {

    private ConsoleHelper() {
    }

    static void exibirCabecalho(String titulo) {
        System.out.println();
        System.out.println("================================================================================");
        System.out.println(" " + titulo);
        System.out.println("================================================================================");
    }

    static void exibirSucesso(String mensagem) {
        System.out.println("\n[Sucesso] " + mensagem);
    }

    static void exibirErro(String mensagem) {
        System.out.println("\n[Erro] " + mensagem);
    }

    static void exibirCategorias(List<Categoria> categorias) {
        if (categorias.isEmpty()) {
            System.out.println("Nenhuma categoria cadastrada.");
            return;
        }
        String formato = "%-5s | %-45s%n";
        System.out.printf(formato, "ID", "Nome");
        System.out.println("------+----------------------------------------------");
        for (Categoria c : categorias) {
            System.out.printf(formato, c.getId(), limitar(c.getNome(), 45));
        }
    }

    static void exibirProdutos(List<Produto> produtos) {
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto encontrado.");
            return;
        }
        String formato = "%-4s | %-10s | %-26s | %-15s | %12s | %12s | %5s | %4s | %-7s%n";
        System.out.printf(formato,
                "ID", "SKU", "Nome", "Categoria", "Custo", "Venda", "Saldo", "Min", "Status");
        System.out.println("-----+------------+----------------------------+-----------------+--------------+--------------+-------+------+--------");
        for (Produto p : produtos) {
            System.out.printf(formato,
                    p.getId(),
                    limitar(p.getSku(), 10),
                    limitar(p.getNome(), 26),
                    limitar(p.getCategoriaNome(), 15),
                    FormatadorBr.formatarMoeda(p.getPrecoCusto()),
                    FormatadorBr.formatarMoeda(p.getPrecoVenda()),
                    p.getQuantidade(),
                    p.getEstoqueMinimo(),
                    p.isAtivo() ? "Ativo" : "Inativo");
        }
    }

    static void exibirMovimentacoes(List<Movimentacao> movimentacoes) {
        if (movimentacoes.isEmpty()) {
            System.out.println("Nenhuma movimentação registrada.");
            return;
        }
        String formato = "%-4s | %-19s | %-10s | %-20s | %-8s | %5s | %5s | %5s | %-25s%n";
        System.out.printf(formato,
                "ID", "Data/Hora", "SKU", "Produto", "Tipo", "Qtd", "Ant.", "Post.", "Motivo");
        System.out.println("-----+---------------------+------------+----------------------+----------+-------+-------+-------+--------------------------");
        for (Movimentacao m : movimentacoes) {
            System.out.printf(formato,
                    m.getId(),
                    FormatadorBr.formatarDataHora(m.getDataHora()),
                    limitar(m.getProdutoSku(), 10),
                    limitar(m.getProdutoNome(), 20),
                    m.getTipo().getDescricao(),
                    m.getQuantidade(),
                    m.getQuantidadeAnterior(),
                    m.getQuantidadePosterior(),
                    limitar(m.getMotivo(), 25));
        }
    }

    static String limitar(String texto, int maximo) {
        if (texto == null) {
            return "";
        }
        if (texto.length() <= maximo) {
            return texto;
        }
        return texto.substring(0, maximo - 3) + "...";
    }
}
