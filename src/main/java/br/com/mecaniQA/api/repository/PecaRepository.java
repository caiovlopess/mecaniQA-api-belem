package br.com.mecaniQA.api.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import br.com.mecaniQA.api.config.ConnectionFactory;
import br.com.mecaniQA.api.exception.PersistenciaException;
import br.com.mecaniQA.api.mapper.PecaMapper;
import br.com.mecaniQA.model.Peca;

/**
 * Repositorio JDBC da entidade Peca. Todas as queries sao escritas manualmente.
 */
@Component
public class PecaRepository implements Repository<Peca, Long> {

    private static final String INSERT = """
            INSERT INTO peca (codigo_barras, fornecedor, quantidade_estoque, preco_custo, preco_venda,
                              data_cadastro, ultima_atualizacao, tamanho, cor, categoria)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String SELECT_POR_ID = "SELECT * FROM peca WHERE codigo = ?";
    private static final String SELECT_TODOS = "SELECT * FROM peca ORDER BY codigo";
    private static final String UPDATE = """
            UPDATE peca SET codigo_barras = ?, fornecedor = ?, quantidade_estoque = ?, preco_custo = ?,
                            preco_venda = ?, data_cadastro = ?, ultima_atualizacao = ?, tamanho = ?,
                            cor = ?, categoria = ?
            WHERE codigo = ?
            """;
    private static final String DELETE = "DELETE FROM peca WHERE codigo = ?";
    private static final String EXISTE_POR_ID = "SELECT 1 FROM peca WHERE codigo = ?";
    private static final String EXISTE_CODIGO_BARRAS = "SELECT 1 FROM peca WHERE codigo_barras = ? AND codigo <> ?";

    private final ConnectionFactory connectionFactory;
    private final PecaMapper mapper;

    public PecaRepository(ConnectionFactory connectionFactory, PecaMapper mapper) {
        this.connectionFactory = connectionFactory;
        this.mapper = mapper;
    }

    @Override
    public Peca save(Peca peca) {
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            preencherCampos(ps, peca);
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    peca.setCodigo(chaves.getLong(1));
                }
            }
            return peca;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar a peça", e);
        }
    }

    @Override
    public Optional<Peca> findById(Long codigo) {
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_POR_ID)) {
            ps.setLong(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper.map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar a peça " + codigo, e);
        }
    }

    @Override
    public List<Peca> findAll() {
        List<Peca> pecas = new ArrayList<>();
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pecas.add(mapper.map(rs));
            }
            return pecas;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar as peças", e);
        }
    }

    @Override
    public Peca update(Peca peca) {
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            preencherCampos(ps, peca);
            ps.setLong(11, peca.getCodigo());
            ps.executeUpdate();
            return peca;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar a peça " + peca.getCodigo(), e);
        }
    }

    @Override
    public void deleteById(Long codigo) {
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setLong(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir a peça " + codigo, e);
        }
    }

    @Override
    public boolean existsById(Long codigo) {
        return existe(EXISTE_POR_ID, ps -> ps.setLong(1, codigo));
    }

    /** Verifica se outro registro (codigo diferente) ja usa o codigo de barras. */
    public boolean existsByCodigoBarras(String codigoBarras, Long codigoIgnorado) {
        return existe(EXISTE_CODIGO_BARRAS, ps -> {
            ps.setString(1, codigoBarras);
            ps.setLong(2, codigoIgnorado == null ? 0L : codigoIgnorado);
        });
    }

    private boolean existe(String sql, Parametros parametros) {
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            parametros.aplicar(ps);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao consultar peças", e);
        }
    }

    private void preencherCampos(PreparedStatement ps, Peca peca) throws SQLException {
        ps.setString(1, peca.getCodigoBarras());
        ps.setString(2, peca.getFornecedor());
        ps.setInt(3, peca.getQuantidadeEstoque());
        ps.setDouble(4, peca.getPrecoCusto());
        ps.setDouble(5, peca.getPrecoVenda());
        ps.setTimestamp(6, Timestamp.valueOf(peca.getDataCadastro()));
        ps.setTimestamp(7, Timestamp.valueOf(peca.getUltimaAtualizacao()));
        if (peca.getTamanho() == null) ps.setNull(8, Types.VARCHAR); else ps.setString(8, peca.getTamanho());
        if (peca.getCor() == null) ps.setNull(9, Types.VARCHAR); else ps.setString(9, peca.getCor());
        ps.setString(10, peca.getCategoria().name());
    }

    @FunctionalInterface
    private interface Parametros {
        void aplicar(PreparedStatement ps) throws SQLException;
    }
}
