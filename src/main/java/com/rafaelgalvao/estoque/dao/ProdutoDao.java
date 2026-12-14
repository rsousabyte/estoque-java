package com.rafaelgalvao.estoque.dao;

import com.rafaelgalvao.estoque.exception.PersistenciaException;
import com.rafaelgalvao.estoque.model.Produto;
import com.rafaelgalvao.estoque.model.ValorTotalEstoque;
import com.rafaelgalvao.estoque.util.ConversorMonetario;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Responsável pelo acesso aos dados da tabela {@code produto} via JDBC.
 * Inclui métodos transacionais que recebem uma {@link Connection} externa para operações atômicas.
 */
public class ProdutoDao {

    private static final String COLUNAS_SELECT = """
            SELECT p.id, p.sku, p.nome, p.descricao, p.categoria_id, c.nome AS categoria_nome,
                   p.preco_custo_centavos, p.preco_venda_centavos, p.quantidade, p.estoque_minimo,
                   p.ativo, p.criado_em
            FROM produto p
            INNER JOIN categoria c ON c.id = p.categoria_id
            """;

    private static final String SQL_INSERIR = """
            INSERT INTO produto (
                sku, nome, descricao, categoria_id,
                preco_custo_centavos, preco_venda_centavos,
                quantidade, estoque_minimo, ativo, criado_em
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_ATUALIZAR = """
            UPDATE produto
            SET sku = ?, nome = ?, descricao = ?, categoria_id = ?,
                preco_custo_centavos = ?, preco_venda_centavos = ?, estoque_minimo = ?
            WHERE id = ?
            """;

    private static final String SQL_ATUALIZAR_ATIVO =
            "UPDATE produto SET ativo = ? WHERE id = ?";

    private static final String SQL_SOMAR_ESTOQUE =
            "UPDATE produto SET quantidade = quantidade + ? WHERE id = ?";

    private static final String SQL_BAIXAR_ESTOQUE =
            "UPDATE produto SET quantidade = quantidade - ? WHERE id = ? AND quantidade >= ?";

    private static final String SQL_AJUSTAR_ESTOQUE =
            "UPDATE produto SET quantidade = ? WHERE id = ?";

    private static final String SQL_BUSCAR_POR_ID =
            COLUNAS_SELECT + " WHERE p.id = ?";

    private static final String SQL_BUSCAR_POR_SKU =
            COLUNAS_SELECT + " WHERE LOWER(p.sku) = LOWER(?)";

    private static final String SQL_BUSCAR_POR_NOME =
            COLUNAS_SELECT + " WHERE LOWER(p.nome) LIKE LOWER(?) ORDER BY p.nome ASC";

    private static final String SQL_LISTAR_TODOS =
            COLUNAS_SELECT + " ORDER BY p.nome ASC";

    private static final String SQL_LISTAR_ATIVOS =
            COLUNAS_SELECT + " WHERE p.ativo = 1 ORDER BY p.nome ASC";

    private static final String SQL_LISTAR_ESTOQUE_BAIXO =
            COLUNAS_SELECT + " WHERE p.ativo = 1 AND p.quantidade <= p.estoque_minimo ORDER BY p.quantidade ASC, p.nome ASC";

    private static final String SQL_TOTAIS_ESTOQUE = """
            SELECT COALESCE(SUM(quantidade * preco_custo_centavos), 0) AS total_custo,
                   COALESCE(SUM(quantidade * preco_venda_centavos), 0) AS total_venda,
                   COUNT(*) AS total_produtos,
                   COALESCE(SUM(quantidade), 0) AS total_itens
            FROM produto
            WHERE ativo = 1
            """;

    private static final String SQL_CONTAR =
            "SELECT COUNT(*) FROM produto";

    private final Database database;

    /**
     * Cria o DAO conectado à instância de banco informada.
     *
     * @param database gerenciador de conexões SQLite
     */
    public ProdutoDao(Database database) {
        this.database = database;
    }

    /**
     * Insere um novo produto no banco e preenche seu identificador gerado.
     *
     * @param produto produto a ser cadastrado
     * @return o próprio produto com {@code id} preenchido
     */
    public Produto inserir(Produto produto) {
        try (Connection conexao = database.abrirConexao()) {
            return inserir(conexao, produto);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao cadastrar produto.", e);
        }
    }

    /**
     * Insere um novo produto utilizando uma conexão existente (para transações ou carga inicial).
     *
     * @param conexao conexão JDBC ativa
     * @param produto produto a ser cadastrado
     * @return o próprio produto com {@code id} preenchido
     * @throws SQLException em caso de falha SQL
     */
    public Produto inserir(Connection conexao, Produto produto) throws SQLException {
        try (PreparedStatement stmt = conexao.prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, produto.getSku());
            stmt.setString(2, produto.getNome());
            stmt.setString(3, produto.getDescricao() == null ? "" : produto.getDescricao());
            stmt.setLong(4, produto.getCategoriaId());
            stmt.setLong(5, ConversorMonetario.paraCentavos(produto.getPrecoCusto()));
            stmt.setLong(6, ConversorMonetario.paraCentavos(produto.getPrecoVenda()));
            stmt.setInt(7, produto.getQuantidade());
            stmt.setInt(8, produto.getEstoqueMinimo());
            stmt.setInt(9, produto.isAtivo() ? 1 : 0);
            stmt.setString(10, produto.getCriadoEm().toString());
            stmt.executeUpdate();
            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next()) {
                    produto.setId(chaves.getLong(1));
                }
            }
            return produto;
        }
    }

    /**
     * Atualiza os dados cadastrais de um produto (sem alterar o saldo em estoque diretamente).
     *
     * @param produto produto com dados atualizados
     * @return {@code true} se o produto existia e foi atualizado
     */
    public boolean atualizar(Produto produto) {
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_ATUALIZAR)) {
            stmt.setString(1, produto.getSku());
            stmt.setString(2, produto.getNome());
            stmt.setString(3, produto.getDescricao() == null ? "" : produto.getDescricao());
            stmt.setLong(4, produto.getCategoriaId());
            stmt.setLong(5, ConversorMonetario.paraCentavos(produto.getPrecoCusto()));
            stmt.setLong(6, ConversorMonetario.paraCentavos(produto.getPrecoVenda()));
            stmt.setInt(7, produto.getEstoqueMinimo());
            stmt.setLong(8, produto.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar produto.", e);
        }
    }

    /**
     * Atualiza o indicador de atividade de um produto (exclusão lógica ou reativação).
     *
     * @param id identificador do produto
     * @param ativo {@code true} para ativo; {@code false} para desativado
     * @return {@code true} se o produto foi encontrado e atualizado
     */
    public boolean atualizarAtivo(long id, boolean ativo) {
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_ATUALIZAR_ATIVO)) {
            stmt.setInt(1, ativo ? 1 : 0);
            stmt.setLong(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao alterar situação do produto.", e);
        }
    }

    /**
     * Incrementa a quantidade em estoque dentro de uma transação ativa.
     *
     * @param conexao conexão JDBC da transação
     * @param produtoId identificador do produto
     * @param quantidade quantidade positiva a somar
     * @return {@code true} se o registro foi atualizado
     * @throws SQLException em caso de falha SQL
     */
    public boolean somarEstoque(Connection conexao, long produtoId, int quantidade) throws SQLException {
        try (PreparedStatement stmt = conexao.prepareStatement(SQL_SOMAR_ESTOQUE)) {
            stmt.setInt(1, quantidade);
            stmt.setLong(2, produtoId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Realiza a baixa atômica no SQL somente se houver saldo suficiente.
     *
     * @param conexao conexão JDBC da transação
     * @param produtoId identificador do produto
     * @param quantidade quantidade positiva a subtrair
     * @return {@code true} se havia saldo suficiente e a baixa foi efetuada
     * @throws SQLException em caso de falha SQL
     */
    public boolean baixarEstoque(Connection conexao, long produtoId, int quantidade) throws SQLException {
        try (PreparedStatement stmt = conexao.prepareStatement(SQL_BAIXAR_ESTOQUE)) {
            stmt.setInt(1, quantidade);
            stmt.setLong(2, produtoId);
            stmt.setInt(3, quantidade);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Atualiza o saldo do produto para a quantidade apurada em contagem física.
     *
     * @param conexao conexão JDBC da transação
     * @param produtoId identificador do produto
     * @param novaQuantidade novo saldo absoluto em estoque
     * @return {@code true} se o registro foi atualizado
     * @throws SQLException em caso de falha SQL
     */
    public boolean ajustarEstoque(Connection conexao, long produtoId, int novaQuantidade) throws SQLException {
        try (PreparedStatement stmt = conexao.prepareStatement(SQL_AJUSTAR_ESTOQUE)) {
            stmt.setInt(1, novaQuantidade);
            stmt.setLong(2, produtoId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Busca um produto pelo identificador.
     *
     * @param id identificador do produto
     * @return {@link Optional} contendo o produto, se encontrado
     */
    public Optional<Produto> buscarPorId(long id) {
        try (Connection conexao = database.abrirConexao()) {
            return buscarPorId(conexao, id);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar produto por ID.", e);
        }
    }

    /**
     * Busca um produto pelo identificador reutilizando uma conexão transacional.
     *
     * @param conexao conexão JDBC ativa
     * @param id identificador do produto
     * @return {@link Optional} contendo o produto, se encontrado
     * @throws SQLException em caso de falha SQL
     */
    public Optional<Produto> buscarPorId(Connection conexao, long id) throws SQLException {
        try (PreparedStatement stmt = conexao.prepareStatement(SQL_BUSCAR_POR_ID)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        }
    }

    /**
     * Busca um produto pelo código SKU (sem diferenciar maiúsculas e minúsculas).
     *
     * @param sku código SKU do produto
     * @return {@link Optional} contendo o produto, se encontrado
     */
    public Optional<Produto> buscarPorSku(String sku) {
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_BUSCAR_POR_SKU)) {
            stmt.setString(1, sku);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar produto por SKU.", e);
        }
    }

    /**
     * Verifica se já existe um produto cadastrado com o SKU informado.
     *
     * @param sku código SKU a verificar
     * @return {@code true} se já existir
     */
    public boolean existePorSku(String sku) {
        return buscarPorSku(sku).isPresent();
    }

    /**
     * Busca produtos cujo nome contenha o texto informado (busca parcial case-insensitive).
     *
     * @param termo trecho do nome a pesquisar
     * @return lista de produtos correspondentes
     */
    public List<Produto> buscarPorNome(String termo) {
        List<Produto> produtos = new ArrayList<>();
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_BUSCAR_POR_NOME)) {
            stmt.setString(1, "%" + termo + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    produtos.add(mapear(rs));
                }
            }
            return produtos;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar produtos por nome.", e);
        }
    }

    /**
     * Lista os produtos cadastrados, podendo filtrar apenas os ativos.
     *
     * @param apenasAtivos {@code true} para omitir produtos desativados
     * @return lista ordenada por nome
     */
    public List<Produto> listarTodos(boolean apenasAtivos) {
        String sql = apenasAtivos ? SQL_LISTAR_ATIVOS : SQL_LISTAR_TODOS;
        List<Produto> produtos = new ArrayList<>();
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                produtos.add(mapear(rs));
            }
            return produtos;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar produtos.", e);
        }
    }

    /**
     * Lista os produtos ativos cujo saldo atual está igual ou abaixo do estoque mínimo.
     *
     * @return lista ordenada pelo menor saldo
     */
    public List<Produto> listarEstoqueBaixo() {
        List<Produto> produtos = new ArrayList<>();
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_LISTAR_ESTOQUE_BAIXO);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                produtos.add(mapear(rs));
            }
            return produtos;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar produtos com estoque baixo.", e);
        }
    }

    /**
     * Calcula diretamente no SQL os valores totais do estoque ativo a preço de custo e venda.
     *
     * @return consolidado com totais financeiros e quantitativos do estoque ativo
     */
    public ValorTotalEstoque calcularValorTotalEstoque() {
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_TOTAIS_ESTOQUE);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                BigDecimal totalCusto = ConversorMonetario.deCentavos(rs.getLong("total_custo"));
                BigDecimal totalVenda = ConversorMonetario.deCentavos(rs.getLong("total_venda"));
                int totalProdutos = rs.getInt("total_produtos");
                int totalItens = rs.getInt("total_itens");
                return new ValorTotalEstoque(totalCusto, totalVenda, totalProdutos, totalItens);
            }
            return new ValorTotalEstoque(BigDecimal.ZERO, BigDecimal.ZERO, 0, 0);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao calcular valor total do estoque.", e);
        }
    }

    /**
     * Conta o total de produtos cadastrados (ativos e inativos).
     *
     * @return quantidade total de registros
     */
    public long contar() {
        try (Connection conexao = database.abrirConexao();
             PreparedStatement stmt = conexao.prepareStatement(SQL_CONTAR);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao contar produtos.", e);
        }
    }

    private Produto mapear(ResultSet rs) throws SQLException {
        Produto produto = new Produto();
        produto.setId(rs.getLong("id"));
        produto.setSku(rs.getString("sku"));
        produto.setNome(rs.getString("nome"));
        produto.setDescricao(rs.getString("descricao"));
        produto.setCategoriaId(rs.getLong("categoria_id"));
        produto.setCategoriaNome(rs.getString("categoria_nome"));
        produto.setPrecoCusto(ConversorMonetario.deCentavos(rs.getLong("preco_custo_centavos")));
        produto.setPrecoVenda(ConversorMonetario.deCentavos(rs.getLong("preco_venda_centavos")));
        produto.setQuantidade(rs.getInt("quantidade"));
        produto.setEstoqueMinimo(rs.getInt("estoque_minimo"));
        produto.setAtivo(rs.getInt("ativo") == 1);
        produto.setCriadoEm(LocalDateTime.parse(rs.getString("criado_em")));
        return produto;
    }
}
