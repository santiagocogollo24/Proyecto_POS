/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import config.DatabaseConfig; // Importa la clase de configuración
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase de utilidad para establecer y gestionar la conexión a la base de datos MySQL.
 * Proporciona un método estático para obtener una conexión.
 */
public class DatabaseConnection {

    private static Connection connection = null;

    /**
     * Constructor privado para evitar la instanciación de esta clase,
     * ya que está diseñada para ser utilizada estáticamente.
     */
    private DatabaseConnection() {
        // No se permite la instanciación
    }

    /**
     * Establece y retorna una conexión a la base de datos.
     * Si la conexión ya existe y es válida, la reutiliza.
     * Si no existe o está cerrada, intenta establecer una nueva.
     *
     * @return Un objeto Connection si la conexión es exitosa, o null en caso de error.
     */
    public static Connection getConnection() {
        try {
            // Si la conexión es nula o está cerrada, intenta crear una nueva.
            if (connection == null || connection.isClosed()) {
                // Class.forName("com.mysql.cj.jdbc.Driver"); // Puede ser necesario para versiones antiguas de JDBC o algunos entornos

                connection = DriverManager.getConnection(
                    DatabaseConfig.DB_URL,
                    DatabaseConfig.DB_USERNAME,
                    DatabaseConfig.DB_PASSWORD
                );
                System.out.println("Conexión a la base de datos establecida con éxito.");
            }
        } catch (SQLException e) {
            System.err.println("Error al conectar a la base de datos: " + e.getMessage());
            e.printStackTrace();
            connection = null;
        }
        return connection;
    }

    /**
     * Cierra la conexión a la base de datos si está abierta.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("Conexión a la base de datos cerrada.");
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión a la base de datos: " + e.getMessage());
                e.printStackTrace();
            } finally {
                connection = null;
            }
        }
    }
}
