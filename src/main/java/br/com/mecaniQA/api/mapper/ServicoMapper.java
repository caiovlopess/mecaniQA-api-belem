package br.com.mecaniQA.api.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import br.com.mecaniQA.model.Servico;

/**
 * Converte uma linha da tabela "servico" em um objeto Servico.
 */
@Component
public class ServicoMapper implements ResultSetMapper<Servico> {

    @Override
    public Servico map(ResultSet rs) throws SQLException {
        Servico servico = new Servico();
        servico.setCodigo(rs.getLong("codigo"));
        servico.setNome(rs.getString("nome"));
        servico.setTempoEstimadoMinutos(rs.getObject("tempo_estimado_minutos", Integer.class));
        servico.setCusto(rs.getObject("custo", Double.class));
        servico.setDataCriacao(paraLocalDateTime(rs.getTimestamp("data_criacao")));
        servico.setUltimaAtualizacao(paraLocalDateTime(rs.getTimestamp("ultima_atualizacao")));
        return servico;
    }

    private LocalDateTime paraLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
