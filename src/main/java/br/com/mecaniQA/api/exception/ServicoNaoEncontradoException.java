package br.com.mecaniQA.api.exception;

/**
 * Lancada quando o servico procurado nao existe no banco (HTTP 404).
 */
public class ServicoNaoEncontradoException extends RuntimeException {

    public ServicoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
