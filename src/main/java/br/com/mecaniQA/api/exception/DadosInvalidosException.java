package br.com.mecaniQA.api.exception;

/**
 * Lancada quando os dados recebidos violam uma regra de negocio (HTTP 400).
 */
public class DadosInvalidosException extends RuntimeException {

    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}
