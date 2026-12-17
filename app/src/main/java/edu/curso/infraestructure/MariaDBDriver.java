package edu.curso.infraestructure;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import io.github.cdimascio.dotenv.Dotenv;

public class MariaDBDriver {

    private static final Dotenv dotenv = Dotenv.load();
    
    private static final String DB_URI = "jdbc:mariadb://" 
        + dotenv.get("DB_HOST") + ":" 
        + dotenv.get("DB_PORT") + "/" 
        + dotenv.get("DB_NAME");
    private static final String DB_USER = dotenv.get("DB_USER");
    private static final String DB_PASS = dotenv.get("DB_PASS");

    private static MariaDBDriver instance;
    private Connection connection;

    private MariaDBDriver() {
        try {
            Class.forName("org.mariadb.jdbc.Driver");
            this.connection = DriverManager.getConnection(DB_URI, DB_USER, DB_PASS);
            System.out.println("Conectado ao banco de dados");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver MariaDB não encontrado", e);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao conectar ao banco", e);
        }
    }

    public static synchronized MariaDBDriver getInstance() {
        if (instance == null) {
            instance = new MariaDBDriver();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            // Reconecta se a conexão caiu
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URI, DB_USER, DB_PASS);
            }
            return connection;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao obter conexão", e);
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
