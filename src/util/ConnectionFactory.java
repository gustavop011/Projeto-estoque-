
package util;

import config.DatabaseConfig;
import exception.AppExeption;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionFactory {
    private ConnectionFactory() {}

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(DatabaseConfig.getUrl(), DatabaseConfig.getUser(), DatabaseConfig.getPassword());
        } catch (SQLException e) {
            throw new AppExeption("Erro ao conectar com o banco de dados.", e);
        }
    }
}

