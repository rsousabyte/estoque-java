package com.rafaelgalvao.estoque.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Configura o sistema de log da aplicação usando {@link java.util.logging} gravado em arquivo.
 * Desativa o envio para o console para evitar que stack traces sejam expostos ao usuário final.
 */
public final class ConfiguradorLog {

    private static final String PASTA_LOGS = "logs";
    private static final String ARQUIVO_LOG = "logs/estoque.log";

    private ConfiguradorLog() {
    }

    /**
     * Cria e configura um {@link Logger} direcionado exclusivamente ao arquivo {@code logs/estoque.log}.
     *
     * @param nomeLogger nome identificador do logger (normalmente o nome da classe)
     * @return instância configurada de {@link Logger}
     */
    public static Logger criarLogger(String nomeLogger) {
        Logger logger = Logger.getLogger(nomeLogger);
        logger.setUseParentHandlers(false);
        logger.setLevel(Level.INFO);

        if (logger.getHandlers().length == 0) {
            try {
                Files.createDirectories(Path.of(PASTA_LOGS));
                FileHandler fileHandler = new FileHandler(ARQUIVO_LOG, true);
                fileHandler.setEncoding("UTF-8");
                fileHandler.setFormatter(new SimpleFormatter());
                logger.addHandler(fileHandler);
            } catch (IOException ignored) {
                // Caso não seja possível abrir o arquivo de log, a aplicação segue sem derrubar o terminal.
            }
        }
        return logger;
    }
}
