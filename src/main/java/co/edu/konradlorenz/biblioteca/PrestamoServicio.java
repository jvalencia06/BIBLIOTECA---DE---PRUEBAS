package co.edu.konradlorenz.biblioteca;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Operaciones sobre los préstamos de la biblioteca. */
public class PrestamoServicio {

    private static final int DIAS_PRESTAMO = 14;
    private final Connection conexion;

    public PrestamoServicio(Connection conexion) {
        this.conexion = conexion;
    }

    /** Registra un préstamo y descuenta una unidad del libro. */
    public void registrarPrestamo(int idLibro, int idUsuario, LocalDate fecha) throws SQLException {
                // Solo descuenta si queda al menos una unidad
        String descontar = """
                UPDATE libros SET disponibles = disponibles - 1
                WHERE id_libro = ? AND disponibles > 0""";
        try (PreparedStatement ps = conexion.prepareStatement(descontar)) {
            ps.setInt(1, idLibro);
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("No hay unidades disponibles del libro " + idLibro);
            }
        }

        String insertar = """
                INSERT INTO prestamos (id_libro, id_usuario, fecha_prestamo, fecha_limite)
                VALUES (?, ?, ?, ?)""";
        try (PreparedStatement ps = conexion.prepareStatement(insertar)) {
            ps.setInt(1, idLibro);
            ps.setInt(2, idUsuario);
            ps.setDate(3, Date.valueOf(fecha));
            ps.setDate(4, Date.valueOf(fecha.plusDays(DIAS_PRESTAMO)));
            ps.executeUpdate();
        }
    }

    /** Títulos cuyo plazo ya pasó y que no se han devuelto. */
    public List<String> consultarVencidos(LocalDate hoy) throws SQLException {
        String sql = """
                SELECT l.titulo
                FROM prestamos p
                INNER JOIN libros l ON l.id_libro = p.id_libro
                WHERE p.fecha_devolucion = NULL
                  AND p.fecha_limite < ?
                ORDER BY l.titulo""";
        List<String> titulos = new ArrayList<>();
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(hoy));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    titulos.add(rs.getString("titulo"));
                }
            }
        }
        return titulos;
    }

    /** Cantidad de préstamos de cada libro del catálogo. */
    public Map<String, Integer> contarPrestamosPorLibro() throws SQLException {
        String sql = """
                SELECT l.titulo, COUNT(p.id_prestamo) AS total
                FROM libros l
                INNER JOIN prestamos p ON p.id_libro = l.id_libro
                GROUP BY l.id_libro, l.titulo
                ORDER BY l.titulo""";
        Map<String, Integer> conteo = new LinkedHashMap<>();
        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                conteo.put(rs.getString("titulo"), rs.getInt("total"));
            }
        }
        return conteo;
    }
}