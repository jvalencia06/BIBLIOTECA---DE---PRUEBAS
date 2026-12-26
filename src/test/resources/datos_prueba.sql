-- Datos ficticios, pensados para cubrir cada caso de prueba
INSERT INTO libros VALUES
    (1, 'Cien años de soledad', 2),
    (2, 'La vorágine', 0),          -- sin unidades disponibles
    (3, 'María', 1);                -- nunca se ha prestado

INSERT INTO usuarios VALUES
    (1, 'Ana Torres'),
    (2, 'Luis Rojas');

INSERT INTO prestamos (id_libro, id_usuario, fecha_prestamo, fecha_limite, fecha_devolucion) VALUES
    (1, 1, '2026-11-01', '2026-11-15', NULL),          -- vencido
    (2, 2, '2026-11-25', '2026-12-09', NULL),          -- vigente
    (1, 2, '2026-10-01', '2026-10-15', '2026-10-14');  -- devuelto a tiempo