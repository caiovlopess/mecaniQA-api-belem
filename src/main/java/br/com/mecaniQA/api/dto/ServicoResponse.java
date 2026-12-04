package br.com.mecaniQA.api.dto;

import java.time.LocalDateTime;

/**
 * Resposta devolvida pela API para um servico, com o custo por hora calculado na camada de Service.
 */
public record ServicoResponse(
        Long codigo,
        String nome,
        Integer tempoEstimadoMinutos,
        Double custo,
        Double custoPorHora,
        LocalDateTime dataCriacao,
        LocalDateTime ultimaAtualizacao) {
}
