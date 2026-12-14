package com.rafaelgalvao.estoque.util;

import com.rafaelgalvao.estoque.exception.PersistenciaException;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Gera arquivos CSV compatíveis com o Microsoft Excel em português do Brasil.
 * Utiliza separador ponto e vírgula ({@code ;}), codificação UTF-8 com BOM e escape RFC 4180.
 */
public final class ExportadorCsv {

    private static final char BOM_UTF8 = '\uFEFF';
    private static final String SEPARADOR = ";";

    private ExportadorCsv() {
    }

    /**
     * Escreve o cabeçalho e as linhas fornecidas no arquivo CSV de destino.
     *
     * @param destino caminho completo do arquivo CSV a ser criado
     * @param cabecalho colunas da primeira linha
     * @param linhas linhas de dados a gravar
     * @return caminho do arquivo gerado
     */
    public static Path escrever(Path destino, String[] cabecalho, List<String[]> linhas) {
        try {
            Path pastaPai = destino.getParent();
            if (pastaPai != null) {
                Files.createDirectories(pastaPai);
            }

            try (BufferedWriter writer = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
                // O BOM orienta o Excel no Windows a abrir acentos UTF-8 corretamente sem importação manual.
                writer.write(BOM_UTF8);
                writer.write(montarLinha(cabecalho));
                writer.newLine();

                for (String[] linha : linhas) {
                    writer.write(montarLinha(linha));
                    writer.newLine();
                }
            }
            return destino;
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível exportar o arquivo CSV: " + destino, e);
        }
    }

    /**
     * Aplica o escape padrão de CSV em um campo quando contém separador, aspas ou quebra de linha.
     *
     * @param valor texto bruto da célula
     * @return texto seguro para gravação no CSV
     */
    public static String escaparCampo(String valor) {
        if (valor == null) {
            return "";
        }
        boolean precisaAspas = valor.contains(SEPARADOR)
                || valor.contains("\"")
                || valor.contains("\n")
                || valor.contains("\r");
        if (!precisaAspas) {
            return valor;
        }
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }

    private static String montarLinha(String[] campos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                sb.append(SEPARADOR);
            }
            sb.append(escaparCampo(campos[i]));
        }
        return sb.toString();
    }
}
