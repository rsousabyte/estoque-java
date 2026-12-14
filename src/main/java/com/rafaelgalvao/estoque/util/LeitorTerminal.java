package com.rafaelgalvao.estoque.util;

import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Utilitário robusto para leitura de entradas pelo terminal utilizando sempre {@code nextLine()}.
 * Evita problemas clássicos de quebra de linha no buffer do {@link Scanner} e trata fim de entrada (EOF).
 */
public class LeitorTerminal {

    private final Scanner scanner;
    private boolean fimDeEntrada;

    /**
     * Cria o leitor conectado à entrada padrão ({@code System.in}) em UTF-8.
     */
    public LeitorTerminal() {
        this(System.in);
    }

    /**
     * Cria o leitor conectado a um fluxo de entrada específico (útil para testes automatizados).
     *
     * @param entrada fluxo de entrada de dados
     */
    public LeitorTerminal(InputStream entrada) {
        this.scanner = new Scanner(entrada, StandardCharsets.UTF_8);
        this.fimDeEntrada = false;
    }

    /**
     * Indica se o fluxo de entrada chegou ao fim (EOF).
     *
     * @return {@code true} quando não há mais linhas disponíveis para leitura
     */
    public boolean isFimDeEntrada() {
        return fimDeEntrada;
    }

    /**
     * Lê um texto obrigatório, repetindo a pergunta até que seja informado um valor não vazio.
     *
     * @param prompt mensagem exibida ao usuário
     * @return texto informado sem espaços nas extremidades, ou string vazia em caso de EOF
     */
    public String lerTexto(String prompt) {
        while (true) {
            System.out.print(prompt);
            String linha = lerProximaLinha();
            if (linha == null) {
                return "";
            }
            String limpo = linha.trim();
            if (!limpo.isEmpty()) {
                return limpo;
            }
            System.out.println("Entrada inválida: este campo é obrigatório.");
        }
    }

    /**
     * Lê um texto opcional (permite pressionar Enter para deixar em branco).
     *
     * @param prompt mensagem exibida ao usuário
     * @return texto informado sem espaços nas extremidades, ou string vazia
     */
    public String lerTextoOpcional(String prompt) {
        System.out.print(prompt);
        String linha = lerProximaLinha();
        return linha == null ? "" : linha.trim();
    }

    /**
     * Lê um número inteiro válido, repetindo a pergunta até receber um valor numérico.
     *
     * @param prompt mensagem exibida ao usuário
     * @return número inteiro informado, ou {@code 0} em caso de EOF
     */
    public int lerInteiro(String prompt) {
        while (true) {
            System.out.print(prompt);
            String linha = lerProximaLinha();
            if (linha == null) {
                return 0;
            }
            try {
                return Integer.parseInt(linha.trim());
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida: digite um número inteiro válido.");
            }
        }
    }

    /**
     * Lê uma opção numérica dentro do intervalo informado (inclusive).
     *
     * @param prompt mensagem exibida ao usuário
     * @param minimo menor opção aceita
     * @param maximo maior opção aceita
     * @return opção escolhida, ou {@code minimo} em caso de EOF
     */
    public int lerOpcao(String prompt, int minimo, int maximo) {
        while (true) {
            System.out.print(prompt);
            String linha = lerProximaLinha();
            if (linha == null) {
                return minimo;
            }
            try {
                int opcao = Integer.parseInt(linha.trim());
                if (opcao >= minimo && opcao <= maximo) {
                    return opcao;
                }
                System.out.println("Opção inválida: escolha um número entre " + minimo + " e " + maximo + ".");
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida: digite o número correspondente à opção desejada.");
            }
        }
    }

    /**
     * Lê um valor decimal em {@link BigDecimal}, aceitando separador com vírgula ({@code 12,50})
     * ou ponto ({@code 12.50}).
     *
     * @param prompt mensagem exibida ao usuário
     * @return valor decimal lido, ou {@link BigDecimal#ZERO} em caso de EOF
     */
    public BigDecimal lerDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String linha = lerProximaLinha();
            if (linha == null) {
                return BigDecimal.ZERO;
            }
            String normalizado = normalizarNumeroDecimal(linha);
            if (normalizado != null) {
                try {
                    return new BigDecimal(normalizado);
                } catch (NumberFormatException ignored) {
                    // Cai na mensagem amigável abaixo.
                }
            }
            System.out.println("Entrada inválida: digite um valor numérico (ex.: 12,50 ou 12.50).");
        }
    }

    /**
     * Lê uma confirmação do tipo Sim/Não ({@code S/N}).
     *
     * @param prompt pergunta exibida ao usuário
     * @return {@code true} para Sim, {@code false} para Não ou EOF
     */
    public boolean lerSimNao(String prompt) {
        while (true) {
            System.out.print(prompt + " (S/N): ");
            String linha = lerProximaLinha();
            if (linha == null) {
                return false;
            }
            String resposta = linha.trim().toLowerCase(FormatadorBr.LOCALE_PT_BR);
            if ("s".equals(resposta) || "sim".equals(resposta)) {
                return true;
            }
            if ("n".equals(resposta) || "nao".equals(resposta) || "não".equals(resposta)) {
                return false;
            }
            System.out.println("Resposta inválida: digite S para Sim ou N para Não.");
        }
    }

    private String lerProximaLinha() {
        if (fimDeEntrada || !scanner.hasNextLine()) {
            fimDeEntrada = true;
            return null;
        }
        return scanner.nextLine();
    }

    private String normalizarNumeroDecimal(String entrada) {
        String limpo = entrada.trim().replace(" ", "");
        if (limpo.isEmpty()) {
            return null;
        }
        if (limpo.contains(",") && limpo.contains(".")) {
            // Trata formato brasileiro com separador de milhar (ex.: 1.250,50 -> 1250.50).
            limpo = limpo.replace(".", "").replace(",", ".");
        } else if (limpo.contains(",")) {
            limpo = limpo.replace(",", ".");
        }
        return limpo;
    }
}
