package cl.duoc.maquinaria.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class InicializadorBD {

    private static final String URL_SERVIDOR =
            "jdbc:mysql://localhost:3306/";

    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    public static void inicializar() throws SQLException {

        try (Connection conexion = DriverManager.getConnection(
                URL_SERVIDOR, USUARIO, CLAVE);git --version
             Statement sentencia = conexion.createStatement()) {

            sentencia.executeUpdate(
                    "CREATE DATABASE IF NOT EXISTS maquinaria " +
                            "CHARACTER SET utf8mb4 " +
                            "COLLATE utf8mb4_spanish_ci"
            );
        }

        String urlBD = "jdbc:mysql://localhost:3306/maquinaria";

        try (Connection conexion = DriverManager.getConnection(
                urlBD, USUARIO, CLAVE);
             Statement sentencia = conexion.createStatement()) {

            sentencia.executeUpdate("""
                CREATE TABLE IF NOT EXISTS tipo_maquina (
                    id_tipo INT NOT NULL,
                    descripcion VARCHAR(30) NOT NULL,
                    CONSTRAINT pk_tipo_maquina PRIMARY KEY (id_tipo),
                    CONSTRAINT uq_tipo_maquina_descripcion UNIQUE (descripcion)
                )
                """);

            sentencia.executeUpdate("""
                CREATE TABLE IF NOT EXISTS maquina (
                    id INT NOT NULL AUTO_INCREMENT,
                    id_tipo INT NOT NULL,
                    codigo VARCHAR(80) NOT NULL,
                    horas_uso INT NOT NULL,
                    potencia DECIMAL(10,2) NOT NULL,
                    peso_toneladas DECIMAL(10,2) NULL,
                    mantencion_al_dia BOOLEAN NULL,
                    certificacion BOOLEAN NULL,
                    capacidad_balde DECIMAL(10,2) NULL,
                    CONSTRAINT pk_maquina PRIMARY KEY (id),
                    CONSTRAINT fk_maquina_tipo FOREIGN KEY (id_tipo)
                        REFERENCES tipo_maquina (id_tipo),
                    CONSTRAINT ck_maquina_horas_uso
                        CHECK (horas_uso BETWEEN 0 AND 20000),
                    CONSTRAINT ck_maquina_potencia CHECK (potencia > 0),
                    CONSTRAINT ck_maquina_peso_toneladas
                        CHECK (peso_toneladas > 0),
                    CONSTRAINT ck_maquina_capacidad_balde
                        CHECK (capacidad_balde > 0)
                )
                """);

            sentencia.executeUpdate("""
                INSERT IGNORE INTO tipo_maquina (id_tipo, descripcion)
                VALUES (1, 'Excavadora'), (2, 'Cargador Frontal')
                """);
        }
    }
}
