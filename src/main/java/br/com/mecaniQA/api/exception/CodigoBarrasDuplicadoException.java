package br.com.mecaniQA.api.exception;

/**
 * Lancada quando ja existe uma peca com o mesmo codigo de barras (HTTP 409).
 */
public class CodigoBarrasDuplicadoException extends RuntimeException {

    public CodigoBarrasDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
