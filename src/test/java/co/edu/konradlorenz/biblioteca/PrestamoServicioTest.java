package co.edu.konradlorenz.biblioteca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.Connection;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PrestamoServicioTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 1);

    private Connection conexion;
    private PrestamoServicio servicio;

    @BeforeEach // Antes de cada prueba: base nueva con los mismos datos
    void preparar() throws Exception {
        conexion = ConexionBD.abrir();
        ConexionBD.ejecutarScript(conexion, "esquema.sql");
        ConexionBD.ejecutarScript(conexion, "datos_prueba.sql");
        servicio = new PrestamoServicio(conexion);
    }

    @AfterEach // Después de cada prueba: se cierra y la base desaparece
    void limpiar() throws Exception {
        conexion.close();
    }

    @Test
    @DisplayName("CP-01 Prestar un libro descuenta una unidad")
    void prestarDescuentaUnidad() throws Exception {
        servicio.registrarPrestamo(1, 2, HOY);
        assertEquals(1, consultarDisponibles(1));
    }

    @Test
    @DisplayName("CP-02 No se puede prestar un libro sin unidades")
    void noPrestaSinUnidades() {
        assertThrows(IllegalStateException.class,
                () -> servicio.registrarPrestamo(2, 1, HOY));
    }

    @Test
    @DisplayName("CP-03 Solo aparecen los préstamos vencidos sin devolver")
    void consultaVencidos() throws Exception {
        assertEquals(List.of("Cien años de soledad"), servicio.consultarVencidos(HOY));
    }

    @Test
    @DisplayName("CP-04 El reporte cuenta los préstamos de un libro")
    void reporteCuentaPrestamos() throws Exception {
        assertEquals(2, servicio.contarPrestamosPorLibro().get("Cien años de soledad"));
    }

    @Test
    @DisplayName("CP-05 El reporte incluye libros sin préstamos, con 0")
    void reporteIncluyeLibrosSinPrestamos() throws Exception {
        assertEquals(0, servicio.contarPrestamosPorLibro().get("María"));
    }

    private int consultarDisponibles(int idLibro) throws Exception {
        try (ResultSet rs = conexion.createStatement().executeQuery(
                "SELECT disponibles FROM libros WHERE id_libro = " + idLibro)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}