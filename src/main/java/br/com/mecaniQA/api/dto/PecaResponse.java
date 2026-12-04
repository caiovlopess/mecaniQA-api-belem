package br.com.mecaniQA.api.dto;

import java.time.LocalDateTime;

import br.com.mecaniQA.model.CategoriaPeca;

/**
 * Resposta devolvida pela API para uma peca, com os valores calculados na camada de Service.
 */
public record PecaResponse(
        Long codigo,
        String codigoBarras,
        String fornecedor,
        Integer quantidadeEstoque,
        Double precoCusto,
        Double precoVenda,
        Double margemLucroPercentual,
        Double valorEmEstoque,
        String tamanho,
        String cor,
        CategoriaPeca categoria,
        LocalDateTime dataCadastro,
        LocalDateTime ultimaAtualizacao) {
}
