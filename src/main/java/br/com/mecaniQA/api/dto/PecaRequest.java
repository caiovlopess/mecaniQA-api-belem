package br.com.mecaniQA.api.dto;

/**
 * Corpo da requisicao para cadastrar ou atualizar uma peca.
 */
public record PecaRequest(
        String codigoBarras,
        String fornecedor,
        Integer quantidadeEstoque,
        Double precoCusto,
        Double precoVenda,
        String tamanho,
        String cor,
        String categoria) {
}
