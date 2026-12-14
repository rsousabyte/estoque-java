package com.rafaelgalvao.estoque.dao;

import com.rafaelgalvao.estoque.exception.PersistenciaException;
import com.rafaelgalvao.estoque.model.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Responsável pelo acesso aos dados da tabela {@code categoria} via JDBC.
 */
public class CategoriaDao {

    private static final String SQL_INSERIR =
            "INSERT INTO categoria (nome) VALUES (?)";

    private static final String SQL_ATUALIZAR =
            "UPDATE categoria SET nome = ? WHERE id = ?";

    private static final String SQL_EXCLUIR =
            "DELETE FROM categoria WHERE id = ?";

    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id, nome FROM categoria WHERE id = ?";

    private static final String SQL_BUSCAR_POR_NOME =
            "SELECT id, nome FROM categoria WHERE LOWER(nome) = LOWER(?)";

    private static final String SQL_LISTAR_TODAS =
            "SELECT id, nome FROM categoria ORDER BY nome ASC";

    private static final String SQL_POSSUI_PRODUTOS =
            "SELECT 1 FROM produto WHERE categoria_id = ? LIMIT 1";

    private static final String SQL_CONTAR =
            "SELECT COUNT(*) FROM categoria";

    private final Database database;

    /**
     * Cria o DAO conectado à instância de banco informada.
     *
     * @param database gerenciador de conexões SQLite
     */
    public CategoriaDao(Database database) {
        this.database = database;
    }

    /**
     * Insere uma nova categoria no banco e preenche seu identificador gerado.
     *
     * @param categoria categoria a ser persistida
     * @return a própria categoria com {@code id} preenchido
     */
    public Categoria inserir(Categoria categoria) {
        try (Connection conexao = database.abrirConexao()) {
            return inserir(conexao, categoria);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao cadastrar categoria.", e);
        }
    }

    /**
     * Insere uma nova categoria utilizando uma conexão existente (para transações).
     *
     * @param conexao conexão JDBC ativa
     * @param categoria categoria a ser persistida
     * @return a própria categoria com {@code id} preenchido
     * @throws SQLException em caso de falha SQL
     */
    public Categoria inserir(Connection conexao, Categoria categoria) throws SQLException {
        try (PreparedStatement stmt = conexao.prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, categoria.getNome());
            stmt.executeUpdate();
            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next()) {
                    categoria.setId(chaves.getLong(1));
                }
            }
            return categoria;
        }
    }

    /**
     * Atualiza o nome de uma categoria existente.
     *
     * @param categoria categoria com {@code id} e novo nome
     * @return {@code true} se o registro existia e foi atualizado
     */
    public boolean atualizar(Categoria categoria) {
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_ATUALIZAR)) {
            stmt.setString(1, categoria.getNome());
            stmt.setLong(2, categoria.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar categoria.", e);
        }
    }

    /**
     * Remove fisicamente uma categoria pelo identificador.
     *
     * @param id identificador da categoria
     * @return {@code true} se a categoria foi removida
     */
    public boolean excluir(long id) {
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_EXCLUIR)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir categoria.", e);
        }
    }

    /**
     * Busca uma categoria pelo seu identificador.
     *
     * @param id identificador da categoria
     * @return {@link Optional} contendo a categoria, se encontrada
     */
    public Optional<Categoria> buscarPorId(long id) {
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_BUSCAR_POR_ID)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar categoria por ID.", e);
        }
    }

    /**
     * Busca uma categoria pelo nome sem diferenciar maiúsculas e minúsculas ASCII.
     *
     * @param nome nome da categoria
     * @return {@link Optional} contendo a categoria, se encontrada
     */
    public Optional<Categoria> buscarPorNome(String nome) {
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_BUSCAR_POR_NOME)) {
            stmt.setString(1, nome);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar categoria por nome.", e);
        }
    }

    /**
     * Verifica se já existe alguma categoria cadastrada com o nome informado.
     *
     * @param nome nome a verificar
     * @return {@code true} se o nome já estiver em uso
     */
    public boolean existePorNome(String nome) {
        return buscarPorNome(nome).isPresent();
    }

    /**
     * Verifica se existe ao menos um produto vinculado à categoria informada.
     *
     * @param categoriaId identificador da categoria
     * @return {@code true} se houver produtos associados
     */
    public boolean possuiProdutos(long categoriaId) {
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_POSSUI_PRODUTOS)) {
            stmt.setLong(1, categoriaId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao verificar produtos da categoria.", e);
        }
    }

    /**
     * Lista todas as categorias cadastradas em ordem alfabética.
     *
     * @return lista de categorias
     */
    public List<Categoria> listarTodas() {
        List<Categoria> categorias = new ArrayList<>();
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_LISTAR_TODAS);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                categorias.add(mapear(rs));
            }
            return categorias;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar categorias.", e);
        }
    }

    /**
     * Conta o total de categorias cadastradas.
     *
     * @return quantidade de registros na tabela {@code categoria}
     */
    public long contar() {
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_CONTAR);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao contar categorias.", e);
        }
    }

    private Categoria mapear(ResultSet rs) throws SQLException {
        return new Categoria(rs.getLong("id"), rs.getString("nome"));
    }
}
