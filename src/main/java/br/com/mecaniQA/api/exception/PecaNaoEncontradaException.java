package br.com.mecaniQA.api.exception;

/**
 * Lancada quando a peca procurada nao existe no banco (HTTP 404).
 */
public class PecaNaoEncontradaException extends RuntimeException {

    public PecaNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}
