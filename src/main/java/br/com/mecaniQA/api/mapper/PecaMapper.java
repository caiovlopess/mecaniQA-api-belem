package br.com.mecaniQA.api.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import br.com.mecaniQA.model.CategoriaPeca;
import br.com.mecaniQA.model.Peca;

/**
 * Converte uma linha da tabela "peca" em um objeto Peca.
 */
@Component
public class PecaMapper implements ResultSetMapper<Peca> {

    @Override
    public Peca map(ResultSet rs) throws SQLException {
        Peca peca = new Peca();
        peca.setCodigo(rs.getLong("codigo"));
        peca.setCodigoBarras(rs.getString("codigo_barras"));
        peca.setFornecedor(rs.getString("fornecedor"));
        peca.setQuantidadeEstoque(rs.getObject("quantidade_estoque", Integer.class));
        peca.setPrecoCusto(rs.getObject("preco_custo", Double.class));
        peca.setPrecoVenda(rs.getObject("preco_venda", Double.class));
        peca.setDataCadastro(paraLocalDateTime(rs.getTimestamp("data_cadastro")));
        peca.setUltimaAtualizacao(
                paraLocalDateTime(rs.getTimestamp("ultima_atualizacao")));
        peca.setTamanho(rs.getString("tamanho"));
        peca.setCor(rs.getString("cor"));

        String categoria = rs.getString("categoria");
        peca.setCategoria(categoria == null ? null : CategoriaPeca.valueOf(categoria));
        return peca;
    }

    private LocalDateTime paraLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
