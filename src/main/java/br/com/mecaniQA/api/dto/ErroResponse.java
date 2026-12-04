package br.com.mecaniQA.api.dto;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Corpo padrao das respostas de erro da API.
 */
public record ErroResponse(int status, String erro, String mensagem, LocalDateTime timestamp) {

    public static ErroResponse de(int status, String erro, String mensagem) {
        return new ErroResponse(status, erro, mensagem, LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
    }
}
