package com.rafaelgalvao.estoque.dao;

import com.rafaelgalvao.estoque.exception.PersistenciaException;
import com.rafaelgalvao.estoque.model.Movimentacao;
import com.rafaelgalvao.estoque.model.RankingMovimentacao;
import com.rafaelgalvao.estoque.model.TipoMovimentacao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Responsável pelo acesso aos dados da tabela {@code movimentacao} via JDBC.
 */
public class MovimentacaoDao {

    private static final String COLUNAS_SELECT = """
            SELECT m.id, m.produto_id, p.sku AS produto_sku, p.nome AS produto_nome,
                   m.tipo, m.quantidade, m.quantidade_anterior, m.quantidade_posterior,
                   m.motivo, m.data_hora
            FROM movimentacao m
            INNER JOIN produto p ON p.id = m.produto_id
            """;

    private static final String SQL_INSERIR = """
            INSERT INTO movimentacao (
                produto_id, tipo, quantidade, quantidade_anterior,
                quantidade_posterior, motivo, data_hora
            ) VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_LISTAR_POR_PRODUTO =
            COLUNAS_SELECT + " WHERE m.produto_id = ? ORDER BY m.data_hora DESC, m.id DESC";

    private static final String SQL_LISTAR_TODAS =
            COLUNAS_SELECT + " ORDER BY m.data_hora DESC, m.id DESC";

    private static final String SQL_CONTAR =
            "SELECT COUNT(*) FROM movimentacao";

    private static final String SQL_RANKING_MAIS_MOVIMENTADOS = """
            SELECT p.id AS produto_id, p.sku, p.nome,
                   COUNT(m.id) AS total_movimentacoes,
                   COALESCE(SUM(m.quantidade), 0) AS total_unidades
            FROM movimentacao m
            INNER JOIN produto p ON p.id = m.produto_id
            GROUP BY p.id, p.sku, p.nome
            ORDER BY total_movimentacoes DESC, total_unidades DESC, p.nome ASC
            LIMIT ?
            """;

    private final Database database;

    /**
     * Cria o DAO conectado à instância de banco informada.
     *
     * @param database gerenciador de conexões SQLite
     */
    public MovimentacaoDao(Database database) {
        this.database = database;
    }

    /**
     * Registra uma movimentação utilizando uma conexão transacional já aberta.
     *
     * @param conexao conexão JDBC da transação
     * @param movimentacao movimentação a ser inserida
     * @return a própria movimentação com {@code id} preenchido
     * @throws SQLException em caso de falha SQL
     */
    public Movimentacao inserir(Connection conexao, Movimentacao movimentacao) throws SQLException {
        try (PreparedStatement stmt = conexao.prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, movimentacao.getProdutoId());
            stmt.setString(2, movimentacao.getTipo().name());
            stmt.setInt(3, movimentacao.getQuantidade());
            stmt.setInt(4, movimentacao.getQuantidadeAnterior());
            stmt.setInt(5, movimentacao.getQuantidadePosterior());
            stmt.setString(6, movimentacao.getMotivo());
            stmt.setString(7, movimentacao.getDataHora().toString());
            stmt.executeUpdate();
            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next()) {
                    movimentacao.setId(chaves.getLong(1));
                }
            }
            return movimentacao;
        }
    }

    /**
     * Lista o histórico de movimentações de um produto específico, das mais recentes às mais antigas.
     *
     * @param produtoId identificador do produto
     * @return lista ordenada da mais recente para a mais antiga
     */
    public List<Movimentacao> listarPorProduto(long produtoId) {
        List<Movimentacao> movimentacoes = new ArrayList<>();
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_LISTAR_POR_PRODUTO)) {
            stmt.setLong(1, produtoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    movimentacoes.add(mapear(rs));
                }
            }
            return movimentacoes;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar histórico de movimentações do produto.", e);
        }
    }

    /**
     * Lista todas as movimentações registradas no sistema, da mais recente para a mais antiga.
     *
     * @return lista completa de movimentações
     */
    public List<Movimentacao> listarTodas() {
        List<Movimentacao> movimentacoes = new ArrayList<>();
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_LISTAR_TODAS);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                movimentacoes.add(mapear(rs));
            }
            return movimentacoes;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar movimentações.", e);
        }
    }

    /**
     * Lista os produtos com maior número de movimentações registradas.
     *
     * @param limite quantidade máxima de itens no ranking
     * @return ranking ordenado do produto mais movimentado para o menos movimentado
     */
    public List<RankingMovimentacao> listarTopMaisMovimentados(int limite) {
        List<RankingMovimentacao> ranking = new ArrayList<>();
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_RANKING_MAIS_MOVIMENTADOS)) {
            stmt.setInt(1, limite);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ranking.add(new RankingMovimentacao(
                            rs.getLong("produto_id"),
                            rs.getString("sku"),
                            rs.getString("nome"),
                            rs.getInt("total_movimentacoes"),
                            rs.getInt("total_unidades")
                    ));
                }
            }
            return ranking;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao gerar ranking de produtos mais movimentados.", e);
        }
    }

    /**
     * Conta o total de movimentações registradas.
     *
     * @return quantidade de registros na tabela {@code movimentacao}
     */
    public long contar() {
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_CONTAR);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao contar movimentações.", e);
        }
    }

    private Movimentacao mapear(ResultSet rs) throws SQLException {
        Movimentacao movimentacao = new Movimentacao();
        movimentacao.setId(rs.getLong("id"));
        movimentacao.setProdutoId(rs.getLong("produto_id"));
        movimentacao.setProdutoSku(rs.getString("produto_sku"));
        movimentacao.setProdutoNome(rs.getString("produto_nome"));
        movimentacao.setTipo(TipoMovimentacao.valueOf(rs.getString("tipo")));
        movimentacao.setQuantidade(rs.getInt("quantidade"));
        movimentacao.setQuantidadeAnterior(rs.getInt("quantidade_anterior"));
        movimentacao.setQuantidadePosterior(rs.getInt("quantidade_posterior"));
        movimentacao.setMotivo(rs.getString("motivo"));
        movimentacao.setDataHora(LocalDateTime.parse(rs.getString("data_hora")));
        return movimentacao;
    }
}
