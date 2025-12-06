/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import model.User; // Importa el modelo de usuario
import util.DatabaseConnection; // Importa la clase de conexión a la BD
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Clase Data Access Object (DAO) para la entidad User.
 * Se encarga de todas las operaciones de base de datos relacionadas con los usuarios,
 * incluyendo autenticación y registro en la tabla 'Usuarios'.
 *
 * NOTA: Para una aplicación real, las contraseñas DEBEN ser hasheadas
 * (por ejemplo, con BCrypt) antes de ser almacenadas o comparadas.
 * Este ejemplo usa texto plano SÓLO para simplificar la demostración.
 */
public class UserDAO {

    /**
     * Autentica un usuario verificando sus credenciales en la base de datos.
     * Utiliza 'ingresoUser' y 'ingresoPass' para la comparación.
     *
     * @param ingresoUser El nombre de usuario a autenticar.
     * @param ingresoPass La contraseña a verificar (texto plano en este ejemplo).
     * @return true si las credenciales son válidas, false en caso contrario.
     */
    public boolean authenticateUser(String ingresoUser, String ingresoPass) {
        String SQL = "SELECT idUsuario, ingresoUser, ingresoPass FROM Usuarios WHERE ingresoUser = ? AND ingresoPass = ?";
        // En una aplicación real, la comparación de contraseña se haría con un hash.

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {

            pstmt.setString(1, ingresoUser);
            pstmt.setString(2, ingresoPass); // Comparando contraseña en texto plano
            ResultSet rs = pstmt.executeQuery();

            return rs.next(); // Retorna true si se encuentra un registro (usuario y contraseña coinciden)

        } catch (SQLException ex) {
            System.err.println("Error al autenticar usuario: " + ex.getMessage());
            ex.printStackTrace();
            return false;
        }
    }

    /**
     * Registra un nuevo usuario en la base de datos 'Usuarios'.
     *
     * @param user El objeto User a registrar. Los campos ingresoUser e ingresoPass serán usados.
     * @return true si el registro fue exitoso, false en caso contrario.
     */
    public boolean registerUser(User user) {
        // Usa los nombres de columna de tu tabla: ingresoUser, ingresoPass
        String SQL = "INSERT INTO Usuarios(ingresoUser, ingresoPass) VALUES(?, ?)";
        boolean success = false;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, user.getIngresoUser()); // Obtiene el nombre de usuario desde el modelo
            pstmt.setString(2, user.getIngresoPass()); // Obtiene la contraseña desde el modelo

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setIdUsuario(rs.getInt(1)); // Asigna el ID generado al objeto User
                        success = true;
                        System.out.println("Usuario '" + user.getIngresoUser() + "' registrado con ID: " + user.getIdUsuario());
                    }
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al registrar usuario: " + ex.getMessage());
            // Para depuración:
            // if (ex.getSQLState().startsWith("23")) { // SQLState for integrity constraint violation (e.g., duplicate username)
            //     System.err.println("Posible duplicado de nombre de usuario.");
            // }
            ex.printStackTrace();
        }
        return success;
    }

    /**
     * Verifica si un nombre de usuario ya existe en la base de datos 'Usuarios'.
     *
     * @param ingresoUser El nombre de usuario a verificar.
     * @return true si el usuario ya existe, false en caso contrario.
     */
    public boolean userExists(String ingresoUser) {
        String SQL = "SELECT COUNT(*) FROM Usuarios WHERE ingresoUser = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {

            pstmt.setString(1, ingresoUser);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            System.err.println("Error al verificar si el usuario existe: " + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }
}