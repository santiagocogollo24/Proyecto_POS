/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package config;


public class DatabaseConfig {

    // URL de conexión a la base de datos MySQL.
    // Asegúrate de reemplazar 'localhost:3306' con la dirección de tu servidor MySQL
    // y 'dbpos' con el nombre de tu base de datos.
    public static final String DB_URL = "jdbc:mysql://localhost:3306/dbpos?useSSL=false&serverTimezone=UTC";

    // Nombre de usuario para acceder a la base de datos.
    // Reemplaza 'root' con tu nombre de usuario si es diferente.
    public static final String DB_USERNAME = "root";

    // Contraseña para acceder a la base de datos.
    // ¡IMPORTANTE: Reemplaza 'tu_contraseña' con la contraseña real de tu usuario de MySQL!
    public static final String DB_PASSWORD = "root";

    /**
     * Constructor privado para evitar la instanciación de esta clase,
     * ya que solo contiene constantes estáticas.
     */
    private DatabaseConfig() {
        // No se permite la instanciación
    }
}
