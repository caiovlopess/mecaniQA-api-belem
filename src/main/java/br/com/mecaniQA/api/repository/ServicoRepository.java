package br.com.mecaniQA.api.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import br.com.mecaniQA.api.config.ConnectionFactory;
import br.com.mecaniQA.api.exception.PersistenciaException;
import br.com.mecaniQA.api.mapper.ServicoMapper;
import br.com.mecaniQA.model.Servico;

/**
 * Repositorio JDBC da entidade Servico. Todas as queries sao escritas manualmente.
 */
@Component
public class ServicoRepository implements Repository<Servico, Long> {

    private static final String INSERT = """
            INSERT INTO servico (nome, tempo_estimado_minutos, custo, data_criacao, ultima_atualizacao)
            VALUES (?, ?, ?, ?, ?)
            """;
    private static final String SELECT_POR_ID = "SELECT * FROM servico WHERE codigo = ?";
    private static final String SELECT_TODOS = "SELECT * FROM servico ORDER BY codigo";
    private static final String UPDATE = """
            UPDATE servico SET nome = ?, tempo_estimado_minutos = ?, custo = ?, data_criacao = ?,
                               ultima_atualizacao = ?
            WHERE codigo = ?
            """;
    private static final String DELETE = "DELETE FROM servico WHERE codigo = ?";
    private static final String EXISTE_POR_ID = "SELECT 1 FROM servico WHERE codigo = ?";

    private final ConnectionFactory connectionFactory;
    private final ServicoMapper mapper;

    public ServicoRepository(ConnectionFactory connectionFactory, ServicoMapper mapper) {
        this.connectionFactory = connectionFactory;
        this.mapper = mapper;
    }

    @Override
    public Servico save(Servico servico) {
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            preencherCampos(ps, servico);
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    servico.setCodigo(chaves.getLong(1));
                }
            }
            return servico;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar o serviço", e);
        }
    }

    @Override
    public Optional<Servico> findById(Long codigo) {
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_POR_ID)) {
            ps.setLong(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper.map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar o serviço " + codigo, e);
        }
    }

    @Override
    public List<Servico> findAll() {
        List<Servico> servicos = new ArrayList<>();
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                servicos.add(mapper.map(rs));
            }
            return servicos;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar os serviços", e);
        }
    }

    @Override
    public Servico update(Servico servico) {
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            preencherCampos(ps, servico);
            ps.setLong(6, servico.getCodigo());
            ps.executeUpdate();
            return servico;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar o serviço " + servico.getCodigo(), e);
        }
    }

    @Override
    public void deleteById(Long codigo) {
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setLong(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir o serviço " + codigo, e);
        }
    }

    @Override
    public boolean existsById(Long codigo) {
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXISTE_POR_ID)) {
            ps.setLong(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao consultar o serviço " + codigo, e);
        }
    }

    private void preencherCampos(PreparedStatement ps, Servico servico) throws SQLException {
        ps.setString(1, servico.getNome());
        ps.setInt(2, servico.getTempoEstimadoMinutos());
        ps.setDouble(3, servico.getCusto());
        ps.setTimestamp(4, Timestamp.valueOf(servico.getDataCriacao()));
        ps.setTimestamp(5, Timestamp.valueOf(servico.getUltimaAtualizacao()));
    }
}
