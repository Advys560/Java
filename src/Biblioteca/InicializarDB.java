package Biblioteca;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;

public class InicializarDB {

    private InicializarDB() {
    }

    public static boolean iniciar() {
        String sqlUsuarios = "CREATE TABLE IF NOT EXISTS usuarios ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL UNIQUE, "
                + "password TEXT NOT NULL);";

        String sqlLibros = "CREATE TABLE IF NOT EXISTS libros ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "titulo TEXT NOT NULL, "
                + "autor TEXT NOT NULL, "
                + "anio INTEGER NOT NULL, "
                + "genero TEXT NOT NULL);";

        try (Connection conn = ConexionDB.getConexion();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sqlUsuarios);
            stmt.execute(sqlLibros);

            insertarDatosIniciales(conn);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al inicializar la base de datos: " + e.getMessage());
            return false;
        }
        return true;
    }

    private static void insertarDatosIniciales(Connection conn) throws SQLException {
        // 1. Insertar usuarios obligatorios si no existen
        insertarUsuarioSiNoExiste(conn, "admin", "admin123");
        insertarUsuarioSiNoExiste(conn, "empleado", "emp456");

        // 2. Insertar 3 libros de prueba solo si la tabla libros está vacía
        String checkLibros = "SELECT COUNT(*) FROM libros";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkLibros)) {
            if (rs.next() && rs.getInt(1) == 0) {
                insertarLibro(conn, "Cien años de soledad", "Gabriel García Márquez", 1967, "Realismo mágico");
                insertarLibro(conn, "Clean Code", "Robert C. Martin", 2008, "Tecnología / Programación");
                insertarLibro(conn, "El Principito", "Antoine de Saint-Exupéry", 1943, "Fábula");
            }
        }
    }

    private static void insertarUsuarioSiNoExiste(Connection conn, String user, String pass) throws SQLException {
        String sql = "INSERT OR IGNORE INTO usuarios (username, password) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, pass);
            ps.executeUpdate();
        }
    }

    private static void insertarLibro(Connection conn, String titulo, String autor, int anio, String genero) throws SQLException {
        String sql = "INSERT INTO libros (titulo, autor, anio, genero) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, titulo);
            ps.setString(2, autor);
            ps.setInt(3, anio);
            ps.setString(4, genero);
            ps.executeUpdate();
        }
    }
}