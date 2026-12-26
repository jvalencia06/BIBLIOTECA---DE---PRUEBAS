package co.edu.konradlorenz.biblioteca;

import org.h2.tools.Console;

/** Abre la consola web de H2 para ejecutar consultas SQL a mano. */
public class ConsolaH2 {
    public static void main(String[] args) throws Exception {
        Console.main("-web", "-browser");
    }
}
