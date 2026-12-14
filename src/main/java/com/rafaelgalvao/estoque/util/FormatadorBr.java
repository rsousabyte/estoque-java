package com.rafaelgalvao.estoque.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formata valores monetários e datas no padrão brasileiro ({@code pt-BR}) para exibição e exportação.
 */
public final class FormatadorBr {

    /** Localidade padrão brasileira para formatação de moeda e números. */
    public static final Locale LOCALE_PT_BR = Locale.of("pt", "BR");

    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss", LOCALE_PT_BR);

    private FormatadorBr() {
    }

    /**
     * Formata um valor {@link BigDecimal} como moeda brasileira (ex.: {@code R$ 12,50}).
     *
     * @param valor valor monetário em reais
     * @return texto formatado em padrão pt-BR
     */
    public static String formatarMoeda(BigDecimal valor) {
        BigDecimal seguro = valor == null ? BigDecimal.ZERO : valor;
        NumberFormat formatador = NumberFormat.getCurrencyInstance(LOCALE_PT_BR);
        return formatador.format(seguro);
    }

    /**
     * Formata um número decimal com duas casas e vírgula decimal (ex.: {@code 12,50}) para planilhas.
     *
     * @param valor valor monetário em reais
     * @return número formatado sem símbolo de moeda
     */
    public static String formatarDecimal(BigDecimal valor) {
        BigDecimal seguro = valor == null ? BigDecimal.ZERO : valor;
        NumberFormat formatador = NumberFormat.getNumberInstance(LOCALE_PT_BR);
        formatador.setMinimumFractionDigits(2);
        formatador.setMaximumFractionDigits(2);
        formatador.setGroupingUsed(false);
        return formatador.format(seguro);
    }

    /**
     * Formata uma data e hora no padrão {@code dd/MM/yyyy HH:mm:ss}.
     *
     * @param dataHora data e hora a formatar
     * @return texto formatado ou string vazia se {@code null}
     */
    public static String formatarDataHora(LocalDateTime dataHora) {
        if (dataHora == null) {
            return "";
        }
        return dataHora.format(FORMATO_DATA_HORA);
    }
}
