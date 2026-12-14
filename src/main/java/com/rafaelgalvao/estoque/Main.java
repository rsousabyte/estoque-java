package com.rafaelgalvao.estoque;

import com.rafaelgalvao.estoque.dao.CategoriaDao;
import com.rafaelgalvao.estoque.dao.Database;
import com.rafaelgalvao.estoque.dao.MovimentacaoDao;
import com.rafaelgalvao.estoque.dao.ProdutoDao;
import com.rafaelgalvao.estoque.exception.EstoqueException;
import com.rafaelgalvao.estoque.service.CategoriaService;
import com.rafaelgalvao.estoque.service.DadosDemonstracaoService;
import com.rafaelgalvao.estoque.service.MovimentacaoService;
import com.rafaelgalvao.estoque.service.ProdutoService;
import com.rafaelgalvao.estoque.service.RelatorioService;
import com.rafaelgalvao.estoque.ui.CategoriaMenu;
import com.rafaelgalvao.estoque.ui.MenuPrincipal;
import com.rafaelgalvao.estoque.ui.MovimentacaoMenu;
import com.rafaelgalvao.estoque.ui.ProdutoMenu;
import com.rafaelgalvao.estoque.ui.RelatorioMenu;
import com.rafaelgalvao.estoque.util.ConfiguradorLog;
import com.rafaelgalvao.estoque.util.LeitorTerminal;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Ponto de entrada da aplicação de controle de estoque por terminal.
 * Monta as dependências de infraestrutura, persistência, serviço e interface de usuário.
 */
public class Main {

    /**
     * Inicializa o banco de dados, instancia as camadas da aplicação e inicia o menu no terminal.
     *
     * @param args argumentos de linha de comando (não utilizados)
     */
    public static void main(String[] args) {
        Logger logger = ConfiguradorLog.criarLogger(Main.class.getName());

        try {
            Database database = Database.padrao();
            database.inicializar();

            CategoriaDao categoriaDao = new CategoriaDao(database);
            ProdutoDao produtoDao = new ProdutoDao(database);
            MovimentacaoDao movimentacaoDao = new MovimentacaoDao(database);

            CategoriaService categoriaService = new CategoriaService(categoriaDao);
            ProdutoService produtoService = new ProdutoService(produtoDao, categoriaDao);
            MovimentacaoService movimentacaoService = new MovimentacaoService(database, produtoDao, movimentacaoDao);
            RelatorioService relatorioService = new RelatorioService(produtoDao, movimentacaoDao);
            DadosDemonstracaoService dadosDemonstracaoService = new DadosDemonstracaoService(
                    categoriaDao, produtoDao, movimentacaoDao,
                    categoriaService, produtoService, movimentacaoService
            );

            LeitorTerminal leitor = new LeitorTerminal();
            CategoriaMenu categoriaMenu = new CategoriaMenu(leitor, categoriaService);
            ProdutoMenu produtoMenu = new ProdutoMenu(leitor, produtoService, categoriaService);
            MovimentacaoMenu movimentacaoMenu = new MovimentacaoMenu(leitor, movimentacaoService, produtoService);
            RelatorioMenu relatorioMenu = new RelatorioMenu(leitor, relatorioService);

            MenuPrincipal menuPrincipal = new MenuPrincipal(
                    leitor, produtoMenu, categoriaMenu, movimentacaoMenu,
                    relatorioMenu, dadosDemonstracaoService, logger
            );
            menuPrincipal.exibir();
        } catch (EstoqueException e) {
            logger.log(Level.SEVERE, "Falha controlada ao iniciar aplicação", e);
            System.out.println("Erro ao iniciar o sistema: " + e.getMessage());
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erro inesperado ao iniciar aplicação", e);
            System.out.println("Erro inesperado ao iniciar o sistema. Consulte logs/estoque.log.");
        }
    }
}
