/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import model.Client; // Importa el modelo de cliente
import util.DatabaseConnection; // Importa la clase de conexión a la BD
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {
    
    /**
     * Inserta un nuevo cliente en la base de datos.
     *
     * @param client El objeto Client a insertar.
     * @return El ID generado para el nuevo cliente, o -1 si falla.
     */
    public int addClient(Client client) {
        // Usamos los nombres de columna de tu tabla: Nombre, apPaterno, apMaterno
        String SQL = "INSERT INTO Cliente(Nombre, apPaterno, apMaterno) VALUES(?, ?, ?)";
        int generatedId = -1;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, client.getNombre());
            pstmt.setString(2, client.getApPaterno());
            pstmt.setString(3, client.getApMaterno());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        generatedId = rs.getInt(1);
                        client.setIdCliente(generatedId); // Asigna el ID generado al objeto Client
                        System.out.println("Cliente añadido con ID: " + generatedId);
                    }
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al añadir cliente: " + ex.getMessage());
            ex.printStackTrace();
        }
        return generatedId;
    }

    /**
     * Obtiene un cliente por su ID.
     *
     * @param idCliente El ID del cliente a buscar.
     * @return Un objeto Client si se encuentra, o null si no.
     */
    public Client getClientById(int idCliente) {
        // Usamos los nombres de columna de tu tabla: idCliente, Nombre, apPaterno, apMaterno
        String SQL = "SELECT idCliente, Nombre, apPaterno, apMaterno FROM Cliente WHERE idCliente = ?";
        Client client = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {

            pstmt.setInt(1, idCliente);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                client = new Client(
                    rs.getInt("idCliente"),
                    rs.getString("Nombre"),
                    rs.getString("apPaterno"),
                    rs.getString("apMaterno")
                );
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener cliente por ID: " + ex.getMessage());
            ex.printStackTrace();
        }
        return client;
    }

    /**
     * Obtiene todos los clientes de la base de datos.
     *
     * @return Una lista de objetos Client.
     */
    public List<Client> getAllClients() {
        // Usamos los nombres de columna de tu tabla: idCliente, Nombre, apPaterno, apMaterno
        String SQL = "SELECT idCliente, Nombre, apPaterno, apMaterno FROM Cliente";
        List<Client> clients = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL)) {

            while (rs.next()) {
                Client client = new Client(
                    rs.getInt("idCliente"),
                    rs.getString("Nombre"),
                    rs.getString("apPaterno"),
                    rs.getString("apMaterno")
                );
                clients.add(client);
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener todos los clientes: " + ex.getMessage());
            ex.printStackTrace();
        }
        return clients;
    }

    /**
     * Actualiza la información de un cliente existente.
     *
     * @param client El objeto Client con la información actualizada (el idCliente debe existir).
     * @return true si la actualización fue exitosa, false en caso contrario.
     */
    public boolean updateClient(Client client) {
        // Usamos los nombres de columna de tu tabla: Nombre, apPaterno, apMaterno, idCliente
        String SQL = "UPDATE Cliente SET Nombre = ?, apPaterno = ?, apMaterno = ? WHERE idCliente = ?";
        boolean success = false;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {

            pstmt.setString(1, client.getNombre());
            pstmt.setString(2, client.getApPaterno());
            pstmt.setString(3, client.getApMaterno());
            pstmt.setInt(4, client.getIdCliente());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                success = true;
                System.out.println("Cliente con ID " + client.getIdCliente() + " actualizado con éxito.");
            }
        } catch (SQLException ex) {
            System.err.println("Error al actualizar cliente: " + ex.getMessage());
            ex.printStackTrace();
        }
        return success;
    }

    /**
     * Elimina un cliente de la base de datos por su ID.
     *
     * @param idCliente El ID del cliente a eliminar.
     * @return true si la eliminación fue exitosa, false en caso contrario.
     */
    public boolean deleteClient(int idCliente) {
        // Usamos el nombre de columna de tu tabla: idCliente
        String SQL = "DELETE FROM Cliente WHERE idCliente = ?";
        boolean success = false;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {

            pstmt.setInt(1, idCliente);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) { // Si se afectó al menos una fila, la eliminación fue exitosa
                success = true;
                System.out.println("Cliente con ID " + idCliente + " eliminado con éxito.");
            } else {
                System.out.println("No se encontró ningún cliente con ID " + idCliente + " para eliminar.");
            }
        } catch (SQLException ex) {
            System.err.println("Error al eliminar cliente (SQL Exception): " + ex.getMessage());
            ex.printStackTrace(); // <-- ¡Esta es la clave! Revisa el stack trace completo
        }
        return success;
    }
}
