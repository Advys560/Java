package Biblioteca;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConexionDB {
    private static final String DB_PATH_PROPERTY = "biblioteca.db.path";

    private ConexionDB() {
    }

    public static Connection getConexion() throws SQLException {
        Path databasePath = getDatabasePath();
        try {
            Files.createDirectories(databasePath.getParent());
        } catch (IOException e) {
            throw new SQLException("No se pudo crear la carpeta de la base de datos.", e);
        }
        return DriverManager.getConnection("jdbc:sqlite:" + databasePath);
    }

    private static Path getDatabasePath() {
        String configuredPath = System.getProperty(DB_PATH_PROPERTY);
        if (configuredPath != null && !configuredPath.isBlank()) {
            return Path.of(configuredPath).toAbsolutePath();
        }

        Path directory = Path.of("").toAbsolutePath();
        while (directory != null) {
            Path databasePath = directory.resolve("src")
                    .resolve("Biblioteca")
                    .resolve("biblioteca.db");
            if (Files.isDirectory(databasePath.getParent())) {
                return databasePath;
            }
            directory = directory.getParent();
        }
        return Path.of("src", "Biblioteca", "biblioteca.db").toAbsolutePath();
    }
}