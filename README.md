# Sistema de Controle de Estoque (Terminal + Java + JDBC + SQLite)

Aplicação de linha de comando (CLI) desenvolvida em **Java 21** e **JDBC puro** com **SQLite**, estruturada em camadas sem uso de frameworks externos. O projeto foi criado com foco didático e qualidade profissional, aplicando transações atômicas, precisão monetária com `BigDecimal` e testes automatizados com JUnit 5.

---

## Funcionalidades

- **Gestão de Categorias**: cadastro, listagem, renomeação e exclusão (bloqueando exclusão se houver produtos vinculados).
- **Gestão de Produtos**: cadastro, listagem (ativos ou todos), busca por ID, SKU (sem diferenciar maiúsculas/minúsculas) ou nome parcial, edição, desativação lógica e reativação.
- **Movimentações Atômicas de Estoque**:
  - **Entrada**: soma unidades ao saldo do produto.
  - **Saída**: subtrai unidades com validação na camada de serviço e proteção adicional diretamente no `UPDATE` SQL (`quantidade >= ?`), impedindo saldo negativo.
  - **Ajuste de Inventário**: recebe a contagem física real, calcula a diferença absoluta, recusa ajustes com diferença zero e registra o histórico completo (`quantidade_anterior` e `quantidade_posterior`).
- **Relatórios Gerenciais e Exportação**:
  - Produtos ativos com estoque baixo (`quantidade <= estoque_minimo`).
  - Valor total do estoque ativo a preço de custo e de venda (calculado via `SUM` no SQL).
  - Histórico de movimentações por produto (mais recentes primeiro).
  - Ranking dos 5 produtos mais movimentados.
  - Exportação de produtos e movimentações para arquivos CSV na pasta `exports/` (separador `;`, UTF-8 com BOM para abrir acentos corretamente no Excel em pt-BR e escape RFC 4180).
- **Carga de Dados de Demonstração**: popula 3 categorias, 10 produtos realistas e movimentações iniciais quando o banco está vazio.

---

## Tecnologias Utilizadas

- **Java 21** (`java.time`, `java.math.BigDecimal`, `java.sql`, `java.util.logging`)
- **Maven** (gerenciamento de dependências, compilação, testes e empacotamento)
- **SQLite JDBC** (`org.xerial:sqlite-jdbc:3.55.0.0` em escopo `runtime`)
- **JUnit 5** (`org.junit.jupiter:junit-jupiter:5.11.4` com `@TempDir`)
- **Maven Shade Plugin** (`3.6.2`) para geração de JAR executável autossuficiente

---

## Arquitetura em Camadas

```text
+-------------------------------------------------------------------+
|                           UI (Terminal)                           |
|  MenuPrincipal | ProdutoMenu | CategoriaMenu | MovimentacaoMenu   |
|                        RelatorioMenu | ConsoleHelper              |
+---------------------------------+---------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                        Service (Regras)                           |
|  ProdutoService | CategoriaService | MovimentacaoService          |
|           RelatorioService | DadosDemonstracaoService             |
+---------------------------------+---------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                      DAO (Persistência JDBC)                      |
|     Database | ProdutoDao | CategoriaDao | MovimentacaoDao        |
+---------------------------------+---------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                     Banco SQLite (data/estoque.db)                |
+-------------------------------------------------------------------+

Camadas transversais:
- model/     -> Entidades de domínio e objetos de relatório
- exception/ -> Hierarquia EstoqueException para tratamento uniforme
- util/      -> ConversorMonetario, FormatadorBr, ExportadorCsv,
                LeitorTerminal e ConfiguradorLog
```

---

## Modelo de Dados

- **`categoria`**: `id` (PK), `nome` (`TEXT NOT NULL COLLATE NOCASE UNIQUE`)
- **`produto`**: `id` (PK), `sku` (`TEXT NOT NULL COLLATE NOCASE UNIQUE`), `nome`, `descricao`, `categoria_id` (FK -> `categoria.id` `ON DELETE RESTRICT`), `preco_custo_centavos` (`>= 0`), `preco_venda_centavos` (`>= 0`), `quantidade` (`>= 0`), `estoque_minimo` (`>= 0`), `ativo` (`0` ou `1`), `criado_em` (ISO-8601)
- **`movimentacao`**: `id` (PK), `produto_id` (FK -> `produto.id` `ON DELETE RESTRICT`), `tipo` (`ENTRADA | SAIDA | AJUSTE`), `quantidade` (`> 0`), `quantidade_anterior`, `quantidade_posterior`, `motivo`, `data_hora` (ISO-8601)

Todas as conexões executam `PRAGMA foreign_keys = ON` automaticamente.

---

## Requisitos

- JDK 21 ou superior
- Maven 3.9+ (ou o Maven embutido no IntelliJ IDEA)

---

## Como Executar

### 1. Pela IDE (IntelliJ IDEA)
1. Abra a pasta `estoque-java` como projeto Maven no IntelliJ IDEA.
2. Aguarde o download das dependências do `pom.xml`.
3. Execute a classe `com.rafaelgalvao.estoque.Main`.

### 2. Pelo Terminal (JAR executável)
Na pasta `estoque-java`:

```powershell
mvn clean package
java -jar target/estoque-java-1.0-SNAPSHOT.jar
```

### 3. Executar os Testes Automatizados

```powershell
mvn test
```

---

## Decisões Técnicas

1. **Valores monetários em `BigDecimal` + centavos `INTEGER` no SQLite**: evita imprecisões binárias de `double`/`float` mantendo cálculos exatos em `ConversorMonetario`.
2. **Transações JDBC explícitas nas movimentações**: `MovimentacaoService` desativa `autoCommit`, atualiza o saldo e grava o histórico na mesma `Connection`, realizando `commit()` ao final ou `rollback()` em qualquer falha, restaurando `autoCommit` no `finally`.
3. **Proteção contra estoque negativo em duas camadas**: validação de negócio no `MovimentacaoService` somada à cláusula `WHERE id = ? AND quantidade >= ?` no `ProdutoDao.baixarEstoque`.
4. **Exclusão lógica (`ativo`) em produtos**: produtos nunca são removidos fisicamente para preservar a integridade referencial do histórico de movimentações.
5. **Estoque inicial no cadastro de produto**: ao cadastrar um produto, o saldo inicial informado (`>= 0`) é salvo diretamente sem gerar uma movimentação automática de entrada, mantendo o histórico e o ranking de movimentações restritos às operações explícitas registradas pelo usuário.
6. **Valor total do estoque considerando apenas produtos ativos**: os totalizadores SQL (`SUM`) filtram `ativo = 1` para refletir apenas o inventário operacional vigente.
7. **Leitura robusta com `Scanner.nextLine()`**: `LeitorTerminal` evita resíduos de buffer, aceita decimais com vírgula ou ponto e trata EOF sem travar nem lançar exceção.
8. **CSV em UTF-8 com BOM e separador `;`**: facilita a abertura direta no Microsoft Excel em português sem desconfigurar acentos ou colunas.
9. **Logs em arquivo (`logs/estoque.log`)**: falhas inesperadas são registradas via `java.util.logging` sem exibir stack traces no terminal do usuário.

---

## Capturas de Tela

### Menu principal
![Menu principal](docs/img/menu-principal.png)

### Tabela de produtos ativos
![Tabela de produtos ativos](docs/img/tabela-produtos-ativos.png)

### Relatório de estoque
![Relatório de estoque](docs/img/relatorio-estoque.png)

### Dados no SQLite
![Dados no SQLite](docs/img/tabela-sqllite.png)

### Tratamento de erro
![Tratamento de erro](docs/img/tratamento-erro.png)

### Testes automatizados
![Testes automatizados](docs/img/teste.png)

---

## Possíveis Melhorias Futuras

- Filtro de movimentações por período (data inicial e final).
- Paginação nas listagens quando o catálogo crescer.
- Suporte a múltiplos usuários e perfis de acesso.
- Importação em lote de produtos via arquivo CSV.
