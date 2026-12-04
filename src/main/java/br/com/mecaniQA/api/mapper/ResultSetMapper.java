package br.com.mecaniQA.api.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Contrato dos Mappers: converte a linha atual de um ResultSet em um objeto de modelo.
 */
public interface ResultSetMapper<T> {

    T map(ResultSet rs) throws SQLException;
}
