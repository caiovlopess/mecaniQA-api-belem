package br.com.mecaniQA.api.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Fabrica de conexoes JDBC nativas com o MySQL.
 * Os dados de acesso ficam no application.properties.
 */
@Component
public class ConnectionFactory {

    private final String url;
    private final String usuario;
    private final String senha;

    public ConnectionFactory(@Value("${mecaniqa.db.url}") String url,
                             @Value("${mecaniqa.db.usuario}") String usuario,
                             @Value("${mecaniqa.db.senha}") String senha) {
        this.url = url;
        this.usuario = usuario;
        this.senha = senha;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }
}
