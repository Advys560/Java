package Biblioteca.Modelos;

import Biblioteca.ConexionDB;
import Biblioteca.InicializarDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Year;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

public class Main {
    private static final int MAX_INTENTOS = 3;
    private static Usuario usuarioActivo;

    private Main() {
    }

    public static void main(String[] args) {
        if (!InicializarDB.iniciar()) {
            return;
        }

        while (true) {
            int opcion = mostrarMenuAcceso();
            if (opcion == 0) {
                if (!autenticarUsuario() || !mostrarMenuPrincipal()) {
                    return;
                }
            } else if (opcion == 1) {
                registrarUsuario();
            } else {
                return;
            }
        }
    }

    private static int mostrarMenuAcceso() {
        String[] opciones = {"Iniciar sesión", "Registrar usuario", "Salir"};
        return JOptionPane.showOptionDialog(null,
                "SISTEMA DE BIBLIOTECA DIGITAL\n\nSeleccione una opción:",
                "Acceso a la biblioteca",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]);
    }

    private static boolean autenticarUsuario() {
        for (int intento = 1; intento <= MAX_INTENTOS; intento++) {
            String usuario = pedirTexto(
                    "INICIO DE SESION - BIBLIOTECA\n"
                            + "(Intento " + intento + " de " + MAX_INTENTOS + ")\n\n"
                            + "Ingrese su usuario:",
                    false);
            if (usuario == null) {
                return false;
            }

            String password = pedirTexto("Ingrese su contraseña:", true);
            if (password == null) {
                return false;
            }

            String sql = "SELECT id, username FROM usuarios "
                    + "WHERE username = ? AND password = ?";
            try (Connection conn = ConexionDB.getConexion();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, usuario);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        usuarioActivo = new Usuario(rs.getString("username"));
                        usuarioActivo.setId(rs.getInt("id"));
                        mostrarMensaje("¡Bienvenido al sistema, " + usuarioActivo.getUsername() + "!");
                        return true;
                    }
                }
            } catch (SQLException e) {
                mostrarError("Error en la consulta de inicio de sesión.", e);
                return false;
            }

            int restantes = MAX_INTENTOS - intento;
            mostrarAdvertencia("Credenciales incorrectas. Intentos restantes: " + restantes);
        }

        mostrarAdvertencia("Has superado el máximo de 3 intentos. El programa se cerrará.");
        return false;
    }

    private static void registrarUsuario() {
        String username = pedirTextoObligatorio("Nombre de usuario:");
        if (username == null) return;

        String password = pedirTexto("Contraseña:", true);
        if (password == null) return;
        if (password.isBlank()) {
            mostrarAdvertencia("La contraseña no puede estar vacía.");
            return;
        }

        String confirmacion = pedirTexto("Confirme la contraseña:", true);
        if (confirmacion == null) return;
        if (!password.equals(confirmacion)) {
            mostrarAdvertencia("Las contraseñas no coinciden.");
            return;
        }

        String sql = "INSERT INTO usuarios (username, password) VALUES (?, ?)";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            if (ps.executeUpdate() == 1) {
                mostrarMensaje("Usuario registrado exitosamente. Ya puede iniciar sesión.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 19) {
                mostrarAdvertencia("Ese nombre de usuario ya está registrado.");
            } else {
                mostrarError("Error al registrar el usuario.", e);
            }
        }
    }

    private static boolean mostrarMenuPrincipal() {
        while (usuarioActivo != null) {
            String menu = "SISTEMA DE BIBLIOTECA DIGITAL\n"
                    + "Usuario activo: " + usuarioActivo.getUsername() + "\n\n"
                    + "1. Agregar nuevo libro\n"
                    + "2. Ver todos los libros\n"
                    + "3. Actualizar libro\n"
                    + "4. Eliminar libro\n"
                    + "5. Cerrar sesión\n"
                    + "0. Salir completamente del programa\n\n"
                    + "Seleccione una opción:";

            String entrada = pedirTexto(menu, false);
            if (entrada == null) {
                usuarioActivo = null;
                return true;
            }

            try {
                switch (Integer.parseInt(entrada)) {
                    case 1:
                        agregarLibro();
                        break;
                    case 2:
                        verTodosLosLibros();
                        break;
                    case 3:
                        actualizarLibro();
                        break;
                    case 4:
                        eliminarLibro();
                        break;
                    case 5:
                        usuarioActivo = null;
                        mostrarMensaje("Sesión cerrada correctamente.");
                        return true;
                    case 0:
                        mostrarMensaje("Saliendo del sistema. ¡Hasta pronto!");
                        usuarioActivo = null;
                        return false;
                    default:
                        mostrarAdvertencia("Opción no válida. Elige entre 0 y 5.");
                }
            } catch (NumberFormatException e) {
                mostrarAdvertencia("Debes ingresar un número válido.");
            }
        }
        return true;
    }

    private static void agregarLibro() {
        String titulo = pedirTextoObligatorio("Título del libro:");
        if (titulo == null) return;

        String autor = pedirTextoObligatorio("Autor del libro:");
        if (autor == null) return;

        Integer anio = pedirAnio("Año de publicación:");
        if (anio == null) return;

        String genero = pedirTextoObligatorio("Género literario:");
        if (genero == null) return;

        Libro nuevoLibro = new Libro(titulo, autor, anio, genero);
        String sql = "INSERT INTO libros (titulo, autor, anio, genero) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoLibro.getTitulo());
            ps.setString(2, nuevoLibro.getAutor());
            ps.setInt(3, nuevoLibro.getAnio());
            ps.setString(4, nuevoLibro.getGenero());
            if (ps.executeUpdate() == 1) {
                mostrarMensaje("¡Libro registrado exitosamente!");
            }
        } catch (SQLException e) {
            mostrarError("Error al guardar el libro.", e);
        }
    }

    private static void verTodosLosLibros() {
        String sql = "SELECT id, titulo, autor, anio, genero FROM libros ORDER BY id";
        StringBuilder lista = new StringBuilder("--- CATÁLOGO DE LIBROS ---\n\n");
        boolean hayRegistros = false;

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hayRegistros = true;
                lista.append("ID: ").append(rs.getInt("id"))
                        .append(" | Título: ").append(rs.getString("titulo"))
                        .append("\n    Autor: ").append(rs.getString("autor"))
                        .append(" | Año: ").append(rs.getInt("anio"))
                        .append(" | Género: ").append(rs.getString("genero"))
                        .append("\n--------------------------------------------------\n");
            }

            if (!hayRegistros) {
                mostrarMensaje("No hay libros registrados en la base de datos.");
            } else {
                mostrarMensaje(lista.toString());
            }
        } catch (SQLException e) {
            mostrarError("Error al consultar los libros.", e);
        }
    }

    private static void actualizarLibro() {
        Integer id = pedirEntero("Ingrese el ID del libro que desea actualizar:");
        if (id == null) return;

        String checkSql = "SELECT titulo, autor, anio, genero FROM libros WHERE id = ?";
        String tituloActual;
        String autorActual;
        int anioActual;
        String generoActual;
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setInt(1, id);
            try (ResultSet rs = checkPs.executeQuery()) {
                if (!rs.next()) {
                    mostrarAdvertencia("No existe ningún libro con el ID: " + id);
                    return;
                }
                tituloActual = rs.getString("titulo");
                autorActual = rs.getString("autor");
                anioActual = rs.getInt("anio");
                generoActual = rs.getString("genero");
            }
        } catch (SQLException e) {
            mostrarError("Error al actualizar el libro.", e);
            return;
        }

        String titulo = pedirTextoObligatorio("Nuevo título:", tituloActual);
        if (titulo == null) return;
        String autor = pedirTextoObligatorio("Nuevo autor:", autorActual);
        if (autor == null) return;
        Integer anio = pedirAnio("Nuevo año:", anioActual);
        if (anio == null) return;
        String genero = pedirTextoObligatorio("Nuevo género:", generoActual);
        if (genero == null) return;

        String updateSql = "UPDATE libros SET titulo = ?, autor = ?, anio = ?, genero = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
            updatePs.setString(1, titulo);
            updatePs.setString(2, autor);
            updatePs.setInt(3, anio);
            updatePs.setString(4, genero);
            updatePs.setInt(5, id);

            if (updatePs.executeUpdate() == 1) {
                mostrarMensaje("¡Libro actualizado correctamente!");
            } else {
                mostrarAdvertencia("El libro ya no existe.");
            }
        } catch (SQLException e) {
            mostrarError("Error al actualizar el libro.", e);
        }
    }

    private static void eliminarLibro() {
        Integer id = pedirEntero("Ingrese el ID del libro que desea eliminar:");
        if (id == null) return;

        String titulo;
        String checkSql = "SELECT titulo FROM libros WHERE id = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setInt(1, id);
            try (ResultSet rs = checkPs.executeQuery()) {
                if (!rs.next()) {
                    mostrarAdvertencia("No se encontró un libro con el ID: " + id);
                    return;
                }
                titulo = rs.getString("titulo");
            }
        } catch (SQLException e) {
            mostrarError("Error al consultar el libro.", e);
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(null,
                "¿Estás seguro de eliminar el libro:\n\""
                        + titulo + "\" (ID: " + id + ")?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        String deleteSql = "DELETE FROM libros WHERE id = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement deletePs = conn.prepareStatement(deleteSql)) {
            deletePs.setInt(1, id);
            if (deletePs.executeUpdate() == 1) {
                mostrarMensaje("Libro eliminado permanentemente.");
            } else {
                mostrarAdvertencia("El libro ya no existe.");
            }
        } catch (SQLException e) {
            mostrarError("Error al eliminar el libro.", e);
        }
    }

    private static Integer pedirEntero(String mensaje) {
        String texto = pedirTexto(mensaje, false);
        if (texto == null) return null;
        try {
            int valor = Integer.parseInt(texto);
            if (valor < 1) {
                mostrarAdvertencia("Debe ingresar un número entero positivo.");
                return null;
            }
            return valor;
        } catch (NumberFormatException e) {
            mostrarAdvertencia("Debe ingresar un número entero válido.");
            return null;
        }
    }

    private static Integer pedirAnio(String mensaje) {
        return pedirAnio(mensaje, null);
    }

    private static Integer pedirAnio(String mensaje, Integer valorInicial) {
        String texto = pedirTexto(mensaje,
                valorInicial == null ? null : String.valueOf(valorInicial),
                false);
        if (texto == null) return null;
        try {
            int anio = Integer.parseInt(texto);
            int anioActual = Year.now().getValue();
            if (anio < 1 || anio > anioActual) {
                mostrarAdvertencia("El año debe estar entre 1 y " + anioActual + ".");
                return null;
            }
            return anio;
        } catch (NumberFormatException e) {
            mostrarAdvertencia("El año debe ser un número entero válido.");
            return null;
        }
    }

    private static String pedirTextoObligatorio(String mensaje) {
        return pedirTextoObligatorio(mensaje, null);
    }

    private static String pedirTextoObligatorio(String mensaje, String valorInicial) {
        String texto = pedirTexto(mensaje, valorInicial, false);
        if (texto == null) return null;
        if (texto.isBlank()) {
            mostrarAdvertencia("Este campo no puede estar vacío.");
            return null;
        }
        return texto;
    }

    private static String pedirTexto(String mensaje, boolean contrasena) {
        return pedirTexto(mensaje, null, contrasena);
    }

    private static String pedirTexto(String mensaje, String valorInicial, boolean contrasena) {
        String texto;
        if (contrasena) {
            JPasswordField campo = new JPasswordField();
            int resultado = JOptionPane.showConfirmDialog(null, campo, mensaje,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            texto = resultado == JOptionPane.OK_OPTION
                    ? new String(campo.getPassword())
                    : null;
        } else if (valorInicial == null) {
            texto = JOptionPane.showInputDialog(null, mensaje);
        } else {
            texto = (String) JOptionPane.showInputDialog(null, mensaje, "Biblioteca",
                    JOptionPane.QUESTION_MESSAGE, null, null, valorInicial);
        }
        if (texto == null) return null;
        if (contrasena) {
            return texto;
        }
        String limpio = texto.trim();
        return limpio.isEmpty() ? "" : limpio;
    }

    private static void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(null, mensaje);
    }

    private static void mostrarAdvertencia(String mensaje) {
        JOptionPane.showMessageDialog(null, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private static void mostrarError(String mensaje, SQLException e) {
        JOptionPane.showMessageDialog(null,
                mensaje + "\nDetalle: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
