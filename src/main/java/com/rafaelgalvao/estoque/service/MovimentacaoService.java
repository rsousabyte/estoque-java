package com.rafaelgalvao.estoque.service;

import com.rafaelgalvao.estoque.dao.Database;
import com.rafaelgalvao.estoque.dao.MovimentacaoDao;
import com.rafaelgalvao.estoque.dao.ProdutoDao;
import com.rafaelgalvao.estoque.exception.EstoqueException;
import com.rafaelgalvao.estoque.exception.PersistenciaException;
import com.rafaelgalvao.estoque.exception.RecursoNaoEncontradoException;
import com.rafaelgalvao.estoque.exception.RegraDeNegocioException;
import com.rafaelgalvao.estoque.exception.ValidacaoException;
import com.rafaelgalvao.estoque.model.Movimentacao;
import com.rafaelgalvao.estoque.model.Produto;
import com.rafaelgalvao.estoque.model.TipoMovimentacao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Gerencia as operações de entrada, saída e ajuste de estoque de forma atômica.
 * Cada movimentação atualiza o saldo do produto e registra o histórico em uma única transação JDBC.
 */
public class MovimentacaoService {

    /** Tamanho máximo permitido para o motivo da movimentação. */
    public static final int TAMANHO_MAXIMO_MOTIVO = 200;

    private final Database database;
    private final ProdutoDao produtoDao;
    private final MovimentacaoDao movimentacaoDao;

    /**
     * Cria o serviço utilizando os DAOs padrão conectados ao banco informado.
     *
     * @param database gerenciador de conexões SQLite
     */
    public MovimentacaoService(Database database) {
        this(database, new ProdutoDao(database), new MovimentacaoDao(database));
    }

    /**
     * Cria o serviço com dependências explícitas (útil para testes de rollback e isolamento).
     *
     * @param database gerenciador de conexões SQLite
     * @param produtoDao DAO de produtos
     * @param movimentacaoDao DAO de movimentações
     */
    public MovimentacaoService(Database database, ProdutoDao produtoDao, MovimentacaoDao movimentacaoDao) {
        this.database = database;
        this.produtoDao = produtoDao;
        this.movimentacaoDao = movimentacaoDao;
    }

    /**
     * Registra uma entrada de estoque, somando a quantidade informada ao saldo do produto.
     *
     * @param produtoId identificador do produto
     * @param quantidade quantidade a adicionar (deve ser maior que zero)
     * @param motivo justificativa da entrada (ex.: compra, devolução)
     * @return movimentação registrada
     */
    public Movimentacao registrarEntrada(long produtoId, int quantidade, String motivo) {
        if (quantidade <= 0) {
            throw new ValidacaoException("A quantidade de entrada deve ser maior que zero.");
        }
        String motivoLimpo = validarMotivo(motivo);

        return executarEmTransacao(conexao -> {
            Produto produto = buscarProdutoAtivo(conexao, produtoId);
            int quantidadeAnterior = produto.getQuantidade();
            int quantidadePosterior;
            try {
                quantidadePosterior = Math.addExact(quantidadeAnterior, quantidade);
            } catch (ArithmeticException e) {
                throw new ValidacaoException("A quantidade resultante ultrapassa o limite permitido.");
            }

            produtoDao.somarEstoque(conexao, produtoId, quantidade);

            Movimentacao movimentacao = criarMovimentacao(
                    produtoId, TipoMovimentacao.ENTRADA, quantidade,
                    quantidadeAnterior, quantidadePosterior, motivoLimpo);
            return movimentacaoDao.inserir(conexao, movimentacao);
        });
    }

    /**
     * Registra uma saída de estoque com proteção transacional e no próprio SQL contra saldo negativo.
     *
     * @param produtoId identificador do produto
     * @param quantidade quantidade a retirar (deve ser maior que zero)
     * @param motivo justificativa da saída (ex.: venda, consumo interno)
     * @return movimentação registrada
     */
    public Movimentacao registrarSaida(long produtoId, int quantidade, String motivo) {
        if (quantidade <= 0) {
            throw new ValidacaoException("A quantidade de saída deve ser maior que zero.");
        }
        String motivoLimpo = validarMotivo(motivo);

        return executarEmTransacao(conexao -> {
            Produto produto = buscarProdutoAtivo(conexao, produtoId);
            int quantidadeAnterior = produto.getQuantidade();

            boolean baixado = produtoDao.baixarEstoque(conexao, produtoId, quantidade);
            if (!baixado) {
                throw new RegraDeNegocioException(
                        "Estoque insuficiente para saída. Saldo atual: " + quantidadeAnterior + " unidade(s).");
            }

            int quantidadePosterior = quantidadeAnterior - quantidade;
            Movimentacao movimentacao = criarMovimentacao(
                    produtoId, TipoMovimentacao.SAIDA, quantidade,
                    quantidadeAnterior, quantidadePosterior, motivoLimpo);
            return movimentacaoDao.inserir(conexao, movimentacao);
        });
    }

    /**
     * Registra um ajuste de inventário a partir da contagem física informada pelo usuário.
     * O sistema grava a diferença absoluta como quantidade movimentada e recusa se não houver diferença.
     *
     * @param produtoId identificador do produto
     * @param contagemReal quantidade física apurada em inventário
     * @param motivo justificativa do ajuste
     * @return movimentação registrada
     */
    public Movimentacao registrarAjuste(long produtoId, int contagemReal, String motivo) {
        if (contagemReal < 0) {
            throw new ValidacaoException("A contagem real do ajuste não pode ser negativa.");
        }
        String motivoLimpo = validarMotivo(motivo);

        return executarEmTransacao(conexao -> {
            Produto produto = buscarProdutoAtivo(conexao, produtoId);
            int quantidadeAnterior = produto.getQuantidade();
            int diferenca = Math.abs(contagemReal - quantidadeAnterior);

            if (diferenca == 0) {
                throw new RegraDeNegocioException(
                        "A contagem informada já é igual ao saldo atual (" + quantidadeAnterior + "). Ajuste não necessário.");
            }

            produtoDao.ajustarEstoque(conexao, produtoId, contagemReal);

            Movimentacao movimentacao = criarMovimentacao(
                    produtoId, TipoMovimentacao.AJUSTE, diferenca,
                    quantidadeAnterior, contagemReal, motivoLimpo);
            return movimentacaoDao.inserir(conexao, movimentacao);
        });
    }

    /**
     * Lista o histórico de movimentações de um produto específico, da mais recente para a mais antiga.
     *
     * @param produtoId identificador do produto
     * @return lista de movimentações do produto
     */
    public List<Movimentacao> listarPorProduto(long produtoId) {
        produtoDao.buscarPorId(produtoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Produto não encontrado para o ID: " + produtoId));
        return movimentacaoDao.listarPorProduto(produtoId);
    }

    /**
     * Lista todas as movimentações registradas no sistema, da mais recente para a mais antiga.
     *
     * @return lista de movimentações
     */
    public List<Movimentacao> listarTodas() {
        return movimentacaoDao.listarTodas();
    }

    private Produto buscarProdutoAtivo(Connection conexao, long produtoId) throws SQLException {
        Produto produto = produtoDao.buscarPorId(conexao, produtoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Produto não encontrado para o ID: " + produtoId));
        if (!produto.isAtivo()) {
            throw new RegraDeNegocioException(
                    "Não é possível movimentar o produto '" + produto.getNome() + "' porque ele está inativo.");
        }
        return produto;
    }

    private String validarMotivo(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new ValidacaoException("O motivo da movimentação é obrigatório.");
        }
        String motivoLimpo = motivo.trim();
        if (motivoLimpo.length() > TAMANHO_MAXIMO_MOTIVO) {
            throw new ValidacaoException(
                    "O motivo deve ter no máximo " + TAMANHO_MAXIMO_MOTIVO + " caracteres.");
        }
        return motivoLimpo;
    }

    private Movimentacao criarMovimentacao(long produtoId, TipoMovimentacao tipo, int quantidade,
                                           int quantidadeAnterior, int quantidadePosterior, String motivo) {
        return new Movimentacao(
                null,
                produtoId,
                tipo,
                quantidade,
                quantidadeAnterior,
                quantidadePosterior,
                motivo,
                LocalDateTime.now()
        );
    }

    private <T> T executarEmTransacao(OperacaoTransacional<T> operacao) {
        try (Connection conexao = database.abrirConexao()) {
            boolean autoCommitOriginal = conexao.getAutoCommit();
            conexao.setAutoCommit(false);
            try {
                T resultado = operacao.executar(conexao);
                conexao.commit();
                return resultado;
            } catch (EstoqueException e) {
                desfazerTransacao(conexao);
                throw e;
            } catch (SQLException e) {
                desfazerTransacao(conexao);
                throw new PersistenciaException("Erro ao executar operação transacional de estoque.", e);
            } catch (RuntimeException e) {
                desfazerTransacao(conexao);
                throw e;
            } finally {
                restaurarAutoCommit(conexao, autoCommitOriginal);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao abrir conexão para operação de estoque.", e);
        }
    }

    private void desfazerTransacao(Connection conexao) {
        try {
            conexao.rollback();
        } catch (SQLException ignored) {
            // O erro principal será propagado para o chamador.
        }
    }

    private void restaurarAutoCommit(Connection conexao, boolean autoCommitOriginal) {
        try {
            if (!conexao.isClosed()) {
                conexao.setAutoCommit(autoCommitOriginal);
            }
        } catch (SQLException ignored) {
            // A conexão será fechada logo em seguida pelo try-with-resources.
        }
    }

    @FunctionalInterface
    private interface OperacaoTransacional<T> {
        T executar(Connection conexao) throws SQLException;
    }
}
