package co.edu.konradlorenz.biblioteca;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.ResultSet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Prueba simple: confirma que el entorno quedó bien configurado. */
class ConexionBDTest {

    @Test
    @DisplayName("CP-00 El entorno crea la base y carga 3 libros")
    void entornoConfigurado() throws Exception {
        try (Connection conexion = ConexionBD.abrir()) {
            ConexionBD.ejecutarScript(conexion, "esquema.sql");
            ConexionBD.ejecutarScript(conexion, "datos_prueba.sql");

            ResultSet rs = conexion.createStatement().executeQuery("SELECT COUNT(*) FROM libros");
            rs.next();
            assertEquals(3, rs.getInt(1));
        }
    }
}