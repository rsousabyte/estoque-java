package com.rafaelgalvao.estoque.dao;

import com.rafaelgalvao.estoque.exception.PersistenciaException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Gerencia a conexão JDBC com o banco de dados SQLite e a criação do esquema inicial.
 * Recebe a URL JDBC no construtor para permitir que os testes utilizem bancos isolados.
 */
public class Database {

    /** URL JDBC padrão utilizada pela aplicação em execução normal. */
    public static final String URL_PADRAO = "jdbc:sqlite:data/estoque.db";

    private static final String PREFIXO_SQLITE = "jdbc:sqlite:";

    private static final String SQL_PRAGMA_FOREIGN_KEYS = "PRAGMA foreign_keys = ON";

    private static final String SQL_CRIAR_TABELA_CATEGORIA = """
            CREATE TABLE IF NOT EXISTS categoria (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL COLLATE NOCASE UNIQUE,
                CHECK (length(trim(nome)) > 0)
            )
            """;

    private static final String SQL_CRIAR_TABELA_PRODUTO = """
            CREATE TABLE IF NOT EXISTS produto (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                sku TEXT NOT NULL COLLATE NOCASE UNIQUE,
                nome TEXT NOT NULL,
                descricao TEXT NOT NULL DEFAULT '',
                categoria_id INTEGER NOT NULL,
                preco_custo_centavos INTEGER NOT NULL CHECK (preco_custo_centavos >= 0),
                preco_venda_centavos INTEGER NOT NULL CHECK (preco_venda_centavos >= 0),
                quantidade INTEGER NOT NULL CHECK (quantidade >= 0),
                estoque_minimo INTEGER NOT NULL CHECK (estoque_minimo >= 0),
                ativo INTEGER NOT NULL DEFAULT 1 CHECK (ativo IN (0, 1)),
                criado_em TEXT NOT NULL,
                CHECK (length(trim(sku)) > 0),
                CHECK (length(trim(nome)) > 0),
                FOREIGN KEY (categoria_id) REFERENCES categoria(id) ON DELETE RESTRICT
            )
            """;

    private static final String SQL_CRIAR_TABELA_MOVIMENTACAO = """
            CREATE TABLE IF NOT EXISTS movimentacao (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                produto_id INTEGER NOT NULL,
                tipo TEXT NOT NULL CHECK (tipo IN ('ENTRADA', 'SAIDA', 'AJUSTE')),
                quantidade INTEGER NOT NULL CHECK (quantidade > 0),
                quantidade_anterior INTEGER NOT NULL CHECK (quantidade_anterior >= 0),
                quantidade_posterior INTEGER NOT NULL CHECK (quantidade_posterior >= 0),
                motivo TEXT NOT NULL,
                data_hora TEXT NOT NULL,
                CHECK (length(trim(motivo)) > 0),
                FOREIGN KEY (produto_id) REFERENCES produto(id) ON DELETE RESTRICT
            )
            """;

    private final String urlJdbc;

    /**
     * Cria uma instância de acesso ao banco com a URL JDBC informada.
     *
     * @param urlJdbc endereço JDBC completo do banco SQLite
     */
    public Database(String urlJdbc) {
        if (urlJdbc == null || urlJdbc.isBlank()) {
            throw new IllegalArgumentException("A URL JDBC não pode ser vazia.");
        }
        this.urlJdbc = urlJdbc;
    }

    /**
     * Cria uma instância utilizando a URL padrão {@link #URL_PADRAO}.
     *
     * @return instância configurada para o banco padrão da aplicação
     */
    public static Database padrao() {
        return new Database(URL_PADRAO);
    }

    /**
     * Retorna a URL JDBC configurada para esta instância.
     *
     * @return URL JDBC
     */
    public String getUrlJdbc() {
        return urlJdbc;
    }

    /**
     * Garante a existência da pasta do banco e cria as tabelas do sistema caso ainda não existam.
     *
     * @throws PersistenciaException em caso de falha na comunicação ou criação do esquema no SQLite
     */
    public void inicializar() {
        try {
            garantirDiretorioDoBanco();
            try (Connection conexao = abrirConexao()) {
                executarDdl(conexao, SQL_CRIAR_TABELA_CATEGORIA);
                executarDdl(conexao, SQL_CRIAR_TABELA_PRODUTO);
                executarDdl(conexao, SQL_CRIAR_TABELA_MOVIMENTACAO);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível inicializar o banco de dados.", e);
        }
    }

    /**
     * Abre uma nova conexão com o SQLite e ativa a verificação de chaves estrangeiras.
     *
     * @return conexão JDBC pronta para uso
     * @throws SQLException caso ocorra erro ao abrir a conexão ou aplicar as PRAGMAs
     */
    public Connection abrirConexao() throws SQLException {
        garantirDiretorioDoBanco();
        Connection conexao = DriverManager.getConnection(urlJdbc);
        try {
            // O SQLite desativa chaves estrangeiras por padrão em cada nova conexão.
            try (PreparedStatement stmt = conexao.prepareStatement(SQL_PRAGMA_FOREIGN_KEYS)) {
                stmt.execute();
            }
            return conexao;
        } catch (SQLException e) {
            conexao.close();
            throw e;
        }
    }

    private void executarDdl(Connection conexao, String sql) throws SQLException {
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.execute();
        }
    }

    private void garantirDiretorioDoBanco() throws SQLException {
        if (!urlJdbc.startsWith(PREFIXO_SQLITE)) {
            return;
        }
        String caminhoArquivo = urlJdbc.substring(PREFIXO_SQLITE.length());
        int indiceParametro = caminhoArquivo.indexOf('?');
        if (indiceParametro >= 0) {
            caminhoArquivo = caminhoArquivo.substring(0, indiceParametro);
        }
        if (caminhoArquivo.isBlank() || ":memory:".equalsIgnoreCase(caminhoArquivo)) {
            return;
        }
        Path pai = Path.of(caminhoArquivo).getParent();
        if (pai != null) {
            try {
                Files.createDirectories(pai);
            } catch (IOException e) {
                throw new SQLException("Não foi possível criar o diretório do banco de dados: " + pai, e);
            }
        }
    }
}
