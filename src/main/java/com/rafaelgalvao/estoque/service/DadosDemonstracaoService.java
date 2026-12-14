package com.rafaelgalvao.estoque.service;

import com.rafaelgalvao.estoque.dao.CategoriaDao;
import com.rafaelgalvao.estoque.dao.MovimentacaoDao;
import com.rafaelgalvao.estoque.dao.ProdutoDao;
import com.rafaelgalvao.estoque.exception.RegraDeNegocioException;
import com.rafaelgalvao.estoque.model.Categoria;
import com.rafaelgalvao.estoque.model.Produto;

import java.math.BigDecimal;

/**
 * Carrega um conjunto realista de categorias, produtos e movimentações para demonstração.
 * Só permite a carga quando o banco de dados ainda está completamente vazio.
 */
public class DadosDemonstracaoService {

    private final CategoriaDao categoriaDao;
    private final ProdutoDao produtoDao;
    private final MovimentacaoDao movimentacaoDao;
    private final CategoriaService categoriaService;
    private final ProdutoService produtoService;
    private final MovimentacaoService movimentacaoService;

    /**
     * Cria o serviço de carga inicial de demonstração.
     *
     * @param categoriaDao DAO de categorias
     * @param produtoDao DAO de produtos
     * @param movimentacaoDao DAO de movimentações
     * @param categoriaService serviço de categorias
     * @param produtoService serviço de produtos
     * @param movimentacaoService serviço de movimentações
     */
    public DadosDemonstracaoService(CategoriaDao categoriaDao,
                                    ProdutoDao produtoDao,
                                    MovimentacaoDao movimentacaoDao,
                                    CategoriaService categoriaService,
                                    ProdutoService produtoService,
                                    MovimentacaoService movimentacaoService) {
        this.categoriaDao = categoriaDao;
        this.produtoDao = produtoDao;
        this.movimentacaoDao = movimentacaoDao;
        this.categoriaService = categoriaService;
        this.produtoService = produtoService;
        this.movimentacaoService = movimentacaoService;
    }

    /**
     * Popula o banco com 3 categorias, 10 produtos realistas e movimentações iniciais
     * caso todas as tabelas estejam vazias.
     */
    public void carregarSeVazio() {
        boolean bancoVazio = categoriaDao.contar() == 0
                && produtoDao.contar() == 0
                && movimentacaoDao.contar() == 0;
        if (!bancoVazio) {
            throw new RegraDeNegocioException(
                    "Os dados de demonstração só podem ser carregados quando o banco de dados estiver vazio.");
        }

        Categoria perifericos = categoriaService.cadastrar("Periféricos");
        Categoria audioVideo = categoriaService.cadastrar("Áudio e Vídeo");
        Categoria redesCabos = categoriaService.cadastrar("Redes e Cabos");

        Produto mouse = cadastrarProduto("PER-001", "Mouse Sem Fio Logitech M170",
                "Mouse óptico sem fio 2.4GHz preto", perifericos.getId(), "45.90", "89.90", 5);
        Produto teclado = cadastrarProduto("PER-002", "Teclado Mecânico Compacto ABNT2",
                "Teclado com switches marrons e layout brasileiro", perifericos.getId(), "165.00", "299.90", 4);
        Produto suporte = cadastrarProduto("PER-003", "Suporte Articulado para Notebook",
                "Alumínio dobrável com 6 níveis de altura", perifericos.getId(), "38.00", "79.90", 6);
        Produto mousePad = cadastrarProduto("PER-004", "Mousepad Gamer 80x30cm",
                "Superfície speed com borda costurada", perifericos.getId(), "24.50", "54.90", 8);

        Produto headset = cadastrarProduto("AUD-001", "Headset USB com Microfone",
                "Cancelamento de ruído para reuniões e aulas", audioVideo.getId(), "85.00", "169.90", 5);
        Produto webcam = cadastrarProduto("AUD-002", "Webcam Full HD 1080p",
                "Lente grande angular com microfone integrado", audioVideo.getId(), "110.00", "219.00", 4);
        Produto caixaSom = cadastrarProduto("AUD-003", "Caixa de Som Estéreo USB",
                "Potência 6W RMS para desktop", audioVideo.getId(), "42.00", "89.00", 3);

        Produto caboCat6 = cadastrarProduto("RED-001", "Cabo de Rede Cat6 5m",
                "Patch cord RJ45 gigabit azul", redesCabos.getId(), "14.90", "34.90", 10);
        Produto switch8p = cadastrarProduto("RED-002", "Switch Gigabit 8 Portas",
                "Plug and play metálico 10/100/1000 Mbps", redesCabos.getId(), "95.00", "189.90", 3);
        Produto adaptadorUsb = cadastrarProduto("RED-003", "Adaptador USB-C para RJ45",
                "Placa de rede externa gigabit em alumínio", redesCabos.getId(), "39.90", "84.90", 5);

        // Movimentações realistas gerando histórico e deixando alguns itens com estoque baixo.
        movimentacaoService.registrarEntrada(mouse.getId(), 25, "Compra fornecedor NF 1041");
        movimentacaoService.registrarSaida(mouse.getId(), 8, "Venda pedido #301");
        movimentacaoService.registrarSaida(mouse.getId(), 5, "Venda pedido #309");

        movimentacaoService.registrarEntrada(teclado.getId(), 10, "Compra fornecedor NF 1041");
        movimentacaoService.registrarSaida(teclado.getId(), 7, "Venda pedido #302"); // Saldo 3 <= min 4 (baixo)

        movimentacaoService.registrarEntrada(suporte.getId(), 15, "Reposição de estoque");
        movimentacaoService.registrarSaida(suporte.getId(), 3, "Venda balcão");

        movimentacaoService.registrarEntrada(mousePad.getId(), 20, "Compra fornecedor NF 1050");
        movimentacaoService.registrarAjuste(mousePad.getId(), 18, "Conferência de inventário mensal");

        movimentacaoService.registrarEntrada(headset.getId(), 12, "Compra fornecedor NF 1052");
        movimentacaoService.registrarSaida(headset.getId(), 8, "Venda corporativa #315"); // Saldo 4 <= min 5 (baixo)

        movimentacaoService.registrarEntrada(webcam.getId(), 8, "Compra fornecedor NF 1052");
        movimentacaoService.registrarSaida(webcam.getId(), 2, "Uso interno equipe suporte");

        movimentacaoService.registrarEntrada(caixaSom.getId(), 9, "Compra fornecedor NF 1060");

        movimentacaoService.registrarEntrada(caboCat6.getId(), 30, "Compra lote cabos");
        movimentacaoService.registrarSaida(caboCat6.getId(), 14, "Instalação escritório cliente");
        movimentacaoService.registrarSaida(caboCat6.getId(), 8, "Venda pedido #320"); // Saldo 8 <= min 10 (baixo)

        movimentacaoService.registrarEntrada(switch8p.getId(), 6, "Compra distribuidor");
        movimentacaoService.registrarSaida(switch8p.getId(), 1, "Venda pedido #321");

        movimentacaoService.registrarEntrada(adaptadorUsb.getId(), 14, "Compra importadora");
        movimentacaoService.registrarAjuste(adaptadorUsb.getId(), 12, "Avaria identificada na conferência");
    }

    private Produto cadastrarProduto(String sku, String nome, String descricao, Long categoriaId,
                                     String precoCusto, String precoVenda, int estoqueMinimo) {
        Produto produto = new Produto();
        produto.setSku(sku);
        produto.setNome(nome);
        produto.setDescricao(descricao);
        produto.setCategoriaId(categoriaId);
        produto.setPrecoCusto(new BigDecimal(precoCusto));
        produto.setPrecoVenda(new BigDecimal(precoVenda));
        produto.setQuantidade(0);
        produto.setEstoqueMinimo(estoqueMinimo);
        return produtoService.cadastrar(produto);
    }
}
