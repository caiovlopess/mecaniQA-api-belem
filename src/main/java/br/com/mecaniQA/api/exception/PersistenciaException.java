package br.com.mecaniQA.api.exception;

/**
 * Envolve uma SQLException do JDBC, para que as camadas de cima nao dependam de java.sql (HTTP 500).
 */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
