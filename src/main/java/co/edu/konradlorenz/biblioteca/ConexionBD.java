package co.edu.konradlorenz.biblioteca;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import org.h2.tools.RunScript;

/** Abre la base de datos en memoria y ejecuta los scripts SQL. */
public final class ConexionBD {

    private static final String URL = "jdbc:h2:mem:";

    private ConexionBD() { }

    /** Cada llamada crea una base nueva y vacía. */
    public static Connection abrir() throws Exception {
        return DriverManager.getConnection(URL);
    }

    /** Ejecuta un archivo .sql ubicado en la carpeta resources. */
    public static void ejecutarScript(Connection conexion, String archivo) throws Exception {
        try (Reader lector = new InputStreamReader(
                ConexionBD.class.getResourceAsStream("/" + archivo), StandardCharsets.UTF_8)) {
            RunScript.execute(conexion, lector);
        }
    }
}