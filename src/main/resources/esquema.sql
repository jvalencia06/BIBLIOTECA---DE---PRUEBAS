-- Estructura de la base de datos Biblioteca
CREATE TABLE libros (
    id_libro    INT PRIMARY KEY,
    titulo      VARCHAR(150) NOT NULL,
    disponibles INT NOT NULL CHECK (disponibles >= 0)
);

CREATE TABLE usuarios (
    id_usuario INT PRIMARY KEY,
    nombre     VARCHAR(100) NOT NULL
);

CREATE TABLE prestamos (
    id_prestamo      INT AUTO_INCREMENT PRIMARY KEY,
    id_libro         INT  NOT NULL,
    id_usuario       INT  NOT NULL,
    fecha_prestamo   DATE NOT NULL,
    fecha_limite     DATE NOT NULL,
    fecha_devolucion DATE,          -- NULL = el libro no se ha devuelto
    FOREIGN KEY (id_libro)   REFERENCES libros (id_libro),
    FOREIGN KEY (id_usuario) REFERENCES usuarios (id_usuario)
);