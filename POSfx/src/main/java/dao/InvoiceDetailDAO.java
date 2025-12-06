/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import model.InvoiceDetail;
import util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDetailDAO {
    /**
     * Inserta un nuevo detalle de factura en la base de datos.
     *
     * @param detail El objeto InvoiceDetail a insertar.
     * @return El ID generado para el nuevo detalle, o -1 si falla.
     */
    public int addInvoiceDetail(InvoiceDetail detail) {
        String SQL = "INSERT INTO Detalle(fkFactura, fkProducto, Cantidad, PrecioVenta) VALUES(?, ?, ?, ?)";
        int generatedId = -1;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, detail.getFkFactura());
            pstmt.setInt(2, detail.getFkProducto());
            pstmt.setInt(3, detail.getCantidad());
            pstmt.setDouble(4, detail.getPrecioVenta());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        generatedId = rs.getInt(1);
                        detail.setIdDetalle(generatedId); // Asigna el ID generado al objeto InvoiceDetail
                        System.out.println("Detalle de factura añadido con ID: " + generatedId);
                    }
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al añadir detalle de factura: " + ex.getMessage());
            ex.printStackTrace();
        }
        return generatedId;
    }

    /**
     * Obtiene los detalles de una factura específica.
     *
     * @param fkFactura El ID de la factura para la que se buscan los detalles.
     * @return Una lista de objetos InvoiceDetail.
     */
    public List<InvoiceDetail> getInvoiceDetailsByInvoiceId(int fkFactura) {
        // Realizamos un JOIN con la tabla Producto para obtener el nombre del producto
        String SQL = "SELECT d.idDetalle, d.fkFactura, d.fkProducto, d.Cantidad, d.PrecioVenta, p.Nombre AS NombreProducto " +
                     "FROM Detalle d JOIN Producto p ON d.fkProducto = p.idProducto WHERE d.fkFactura = ?";
        List<InvoiceDetail> details = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {

            pstmt.setInt(1, fkFactura);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                InvoiceDetail detail = new InvoiceDetail(
                    rs.getInt("idDetalle"),
                    rs.getInt("fkFactura"),
                    rs.getInt("fkProducto"),
                    rs.getInt("Cantidad"),
                    rs.getDouble("PrecioVenta")
                );
                detail.setNombreProducto(rs.getString("NombreProducto")); // Asignar el nombre del producto
                details.add(detail);
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener detalles de factura por ID de factura: " + ex.getMessage());
            ex.printStackTrace();
        }
        return details;
    }

    /**
     * Actualiza la información de un detalle de factura existente.
     *
     * @param detail El objeto InvoiceDetail con la información actualizada (el idDetalle debe existir).
     * @return true si la actualización fue exitosa, false en caso contrario.
     */
    public boolean updateInvoiceDetail(InvoiceDetail detail) {
        String SQL = "UPDATE Detalle SET fkFactura = ?, fkProducto = ?, Cantidad = ?, PrecioVenta = ? WHERE idDetalle = ?";
        boolean success = false;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {

            pstmt.setInt(1, detail.getFkFactura());
            pstmt.setInt(2, detail.getFkProducto());
            pstmt.setInt(3, detail.getCantidad());
            pstmt.setDouble(4, detail.getPrecioVenta());
            pstmt.setInt(5, detail.getIdDetalle());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                success = true;
                System.out.println("Detalle de factura con ID " + detail.getIdDetalle() + " actualizado con éxito.");
            }
        } catch (SQLException ex) {
            System.err.println("Error al actualizar detalle de factura: " + ex.getMessage());
            ex.printStackTrace();
        }
        return success;
    }

    /**
     * Elimina un detalle de factura de la base de datos por su ID.
     *
     * @param idDetalle El ID del detalle a eliminar.
     * @return true si la eliminación fue exitosa, false en caso contrario.
     */
    public boolean deleteInvoiceDetail(int idDetalle) {
        String SQL = "DELETE FROM Detalle WHERE idDetalle = ?";
        boolean success = false;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {

            pstmt.setInt(1, idDetalle);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                success = true;
                System.out.println("Detalle de factura con ID " + idDetalle + " eliminado con éxito.");
            } else {
                System.out.println("No se encontró ningún detalle con ID " + idDetalle + " para eliminar.");
            }
        } catch (SQLException ex) {
            System.err.println("Error al eliminar detalle de factura (SQL Exception): " + ex.getMessage());
            ex.printStackTrace();
        }
        return success;
    }
}
