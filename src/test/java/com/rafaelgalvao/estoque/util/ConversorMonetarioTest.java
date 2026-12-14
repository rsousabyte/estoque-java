package com.rafaelgalvao.estoque.util;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConversorMonetarioTest {

    @Test
    void deveConverterReaisParaCentavosEVoltarComPrecisao() {
        assertEquals(1250L, ConversorMonetario.paraCentavos(new BigDecimal("12.50")));
        assertEquals(1L, ConversorMonetario.paraCentavos(new BigDecimal("0.01")));
        assertEquals(0L, ConversorMonetario.paraCentavos(BigDecimal.ZERO));
        assertEquals(19999L, ConversorMonetario.paraCentavos(new BigDecimal("199.99")));

        assertEquals(new BigDecimal("12.50"), ConversorMonetario.deCentavos(1250L));
        assertEquals(new BigDecimal("0.01"), ConversorMonetario.deCentavos(1L));
        assertEquals(new BigDecimal("0.00"), ConversorMonetario.deCentavos(0L));
    }

    @Test
    void deveLerDecimalComVirgulaEPontoETratarEofSemExcecao() {
        String entradaSimulada = "invalido\n12,50\n34.90\n";
        LeitorTerminal leitor = new LeitorTerminal(
                new ByteArrayInputStream(entradaSimulada.getBytes(StandardCharsets.UTF_8)));

        assertEquals(new BigDecimal("12.50"), leitor.lerDecimal("Valor 1: "));
        assertEquals(new BigDecimal("34.90"), leitor.lerDecimal("Valor 2: "));
        assertFalse(leitor.isFimDeEntrada());

        // Ao atingir EOF, não trava nem lança exceção.
        assertEquals("", leitor.lerTexto("Texto: "));
        assertTrue(leitor.isFimDeEntrada());
        assertEquals(0, leitor.lerOpcao("Opção: ", 0, 5));
        assertFalse(leitor.lerSimNao("Confirma?"));
    }
}
