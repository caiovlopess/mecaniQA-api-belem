package br.com.mecaniQA.api.dto;

/**
 * Corpo da requisicao para cadastrar ou atualizar um servico.
 */
public record ServicoRequest(
        String nome,
        Integer tempoEstimadoMinutos,
        Double custo) {
}
