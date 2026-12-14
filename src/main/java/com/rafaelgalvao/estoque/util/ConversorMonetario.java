package com.rafaelgalvao.estoque.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Centraliza a conversão entre valores monetários em {@link BigDecimal} (reais)
 * e inteiros em centavos ({@code long}) armazenados no banco de dados.
 * Evita erros de arredondamento de ponto flutuante e mantém a conversão em um único ponto.
 */
public final class ConversorMonetario {

    private static final int ESCALA_CENTAVOS = 2;

    private ConversorMonetario() {
    }

    /**
     * Converte um valor em reais para centavos inteiros.
     *
     * @param valorEmReais valor monetário em reais (não pode ser {@code null})
     * @return quantidade equivalente em centavos
     */
    public static long paraCentavos(BigDecimal valorEmReais) {
        if (valorEmReais == null) {
            throw new IllegalArgumentException("O valor monetário não pode ser nulo.");
        }
        return valorEmReais
                .setScale(ESCALA_CENTAVOS, RoundingMode.HALF_UP)
                .movePointRight(ESCALA_CENTAVOS)
                .longValueExact();
    }

    /**
     * Converte uma quantidade inteira de centavos para {@link BigDecimal} com duas casas decimais.
     *
     * @param centavos valor em centavos armazenado no banco
     * @return valor equivalente em reais
     */
    public static BigDecimal deCentavos(long centavos) {
        return BigDecimal.valueOf(centavos, ESCALA_CENTAVOS);
    }
}
