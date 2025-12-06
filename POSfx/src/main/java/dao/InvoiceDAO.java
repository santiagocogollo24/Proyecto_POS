/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import model.Invoice;
import util.DatabaseConnection;
import java.sql.Connection;
import java.sql.Date; // Para mapear LocalDate a java.sql.Date
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAO {

    private final double IVA_RATE = 0.19; // Tasa de IVA, para calcular el total de la factura

    /**
     * Inserta una nueva factura en la base de datos.
     *
     * @param invoice El objeto Invoice a insertar.
     * @return El ID generado para el nuevo factura, o -1 si falla.
     */
    public int addInvoice(Invoice invoice) {
        String SQL = "INSERT INTO Factura(Fecha, fkCliente) VALUES(?, ?)";
        int generatedId = -1;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL, Statement.RETURN_GENERATED_KEYS)) {

            // Convertir LocalDate a java.sql.Date para la base de datos
            pstmt.setDate(1, Date.valueOf(invoice.getFecha()));
            pstmt.setInt(2, invoice.getFkCliente());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        generatedId = rs.getInt(1);
                        invoice.setIdFactura(generatedId); // Asigna el ID generado al objeto Invoice
                        System.out.println("Factura añadida con ID: " + generatedId);
                    }
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al añadir factura: " + ex.getMessage());
            ex.printStackTrace();
        }
        return generatedId;
    }

    /**
     * Obtiene una factura por su ID.
     *
     * @param idFactura El ID de la factura a buscar.
     * @return Un objeto Invoice si se encuentra, o null si no.
     */
    public Invoice getInvoiceById(int idFactura) {
        // Realizamos un JOIN para obtener el nombre del cliente y calculamos el total
        String SQL = "SELECT f.idFactura, f.Fecha, f.fkCliente, " +
                     "c.Nombre AS ClientNombre, c.apPaterno AS ClientApPaterno, c.apMaterno AS ClientApMaterno, " +
                     "SUM(d.Cantidad * d.PrecioVenta) AS SubtotalFactura " +
                     "FROM Factura f " +
                     "JOIN Cliente c ON f.fkCliente = c.idCliente " +
                     "LEFT JOIN Detalle d ON f.idFactura = d.fkFactura " + // LEFT JOIN para facturas sin detalles
                     "WHERE f.idFactura = ? GROUP BY f.idFactura";

        Invoice invoice = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {

            pstmt.setInt(1, idFactura);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                double subtotal = rs.getDouble("SubtotalFactura");
                // Si la factura no tiene detalles, SubtotalFactura será 0.0 o null. Manejar null para evitar errores.
                if (rs.wasNull()) subtotal = 0.0;

                double totalCalculated = subtotal * (1 + IVA_RATE);
                String clientFullName = rs.getString("ClientNombre") + " " +
                                        rs.getString("ClientApPaterno") + " " +
                                        rs.getString("ClientApMaterno");

                invoice = new Invoice(
                    rs.getInt("idFactura"),
                    rs.getDate("Fecha").toLocalDate(), // Convertir java.sql.Date a LocalDate
                    rs.getInt("fkCliente"),
                    clientFullName,
                    totalCalculated
                );
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener factura por ID con detalles: " + ex.getMessage());
            ex.printStackTrace();
        }
        return invoice;
    }

    /**
     * Obtiene todas las facturas de la base de datos.
     *
     * @return Una lista de objetos Invoice.
     */
    public List<Invoice> getAllInvoices() {
        // Realiza JOIN para obtener nombre del cliente y el total calculado
        String SQL = "SELECT f.idFactura, f.Fecha, f.fkCliente, " +
                     "c.Nombre AS ClientNombre, c.apPaterno AS ClientApPaterno, c.apMaterno AS ClientApMaterno, " +
                     "SUM(d.Cantidad * d.PrecioVenta) AS SubtotalFactura " +
                     "FROM Factura f " +
                     "JOIN Cliente c ON f.fkCliente = c.idCliente " +
                     "LEFT JOIN Detalle d ON f.idFactura = d.fkFactura " +
                     "GROUP BY f.idFactura, c.Nombre, c.apPaterno, c.apMaterno"; // GROUP BY todos los campos no agregados

        List<Invoice> invoices = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL)) {

            while (rs.next()) {
                double subtotal = rs.getDouble("SubtotalFactura");
                if (rs.wasNull()) subtotal = 0.0; // Manejar facturas sin detalles

                double totalCalculated = subtotal * (1 + IVA_RATE);
                 String clientFullName = rs.getString("ClientNombre") + " " +
                                        rs.getString("ClientApPaterno") + " " +
                                        rs.getString("ClientApMaterno");

                Invoice invoice = new Invoice(
                    rs.getInt("idFactura"),
                    rs.getDate("Fecha").toLocalDate(),
                    rs.getInt("fkCliente"),
                    clientFullName, // Pasa el nombre completo del cliente
                    totalCalculated // Pasa el total calculado
                );
                invoices.add(invoice);
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener todas las facturas: " + ex.getMessage());
            ex.printStackTrace();
        }
        return invoices;
    }

    /**
     * Actualiza la información de una factura existente.
     *
     * @param invoice El objeto Invoice con la información actualizada (el idFactura debe existir).
     * @return true si la actualización fue exitosa, false en caso contrario.
     */
    public boolean updateInvoice(Invoice invoice) {
        String SQL = "UPDATE Factura SET Fecha = ?, fkCliente = ? WHERE idFactura = ?";
        boolean success = false;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {

            pstmt.setDate(1, Date.valueOf(invoice.getFecha()));
            pstmt.setInt(2, invoice.getFkCliente());
            pstmt.setInt(3, invoice.getIdFactura());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                success = true;
                System.out.println("Factura con ID " + invoice.getIdFactura() + " actualizada con éxito.");
            }
        } catch (SQLException ex) {
            System.err.println("Error al actualizar factura: " + ex.getMessage());
            ex.printStackTrace();
        }
        return success;
    }

    /**
     * Elimina una factura de la base de datos por su ID.
     *
     * @param idFactura El ID de la factura a eliminar.
     * @return true si la eliminación fue exitosa, false en caso contrario.
     */
    public boolean deleteInvoice(int idFactura) {
        String SQL = "DELETE FROM Factura WHERE idFactura = ?";
        boolean success = false;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {

            pstmt.setInt(1, idFactura);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                success = true;
                System.out.println("Factura con ID " + idFactura + " eliminada con éxito.");
            } else {
                System.out.println("No se encontró ninguna factura con ID " + idFactura + " para eliminar.");
            }
        } catch (SQLException ex) {
            System.err.println("Error al eliminar factura (SQL Exception): " + ex.getMessage());
            ex.printStackTrace();
        }
        return success;
    }

    /**
     * Obtiene el ID de la última factura creada en la base de datos.
     * @return El ID de la última factura, o -1 si no hay facturas o ocurre un error.
     */
    public int getLastInvoiceId() {
        String SQL = "SELECT MAX(idFactura) AS UltimaFactura FROM Factura";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL)) {

            if (rs.next()) {
                int lastId = rs.getInt("UltimaFactura");
                if (rs.wasNull()) {
                    return 0;
                }
                return lastId;
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener el último ID de factura: " + ex.getMessage());
            ex.printStackTrace();
        }
        return -1;
    }

    /**
     * Obtiene facturas dentro de un rango de fechas especificado, incluyendo el nombre completo del cliente
     * y el total calculado (Subtotal + IVA).
     *
     * @param startDate Fecha de inicio del rango (inclusive).
     * @param endDate Fecha de fin del rango (inclusive).
     * @return Una lista de objetos Invoice con los datos extendidos.
     */
    public List<Invoice> getInvoicesByDateRangeWithClientAndTotal(LocalDate startDate, LocalDate endDate) {
        List<Invoice> invoices = new ArrayList<>();
        // Calcula la suma de Cantidad * PrecioVenta de los detalles de cada factura
        // y une con la tabla Cliente para obtener el nombre.
        String SQL = "SELECT f.idFactura, f.Fecha, f.fkCliente, " +
                     "c.Nombre AS ClientNombre, c.apPaterno AS ClientApPaterno, c.apMaterno AS ClientApMaterno, " +
                     "SUM(d.Cantidad * d.PrecioVenta) AS SubtotalFactura " +
                     "FROM Factura f " +
                     "JOIN Cliente c ON f.fkCliente = c.idCliente " +
                     "LEFT JOIN Detalle d ON f.idFactura = d.fkFactura " + // LEFT JOIN para incluir facturas sin detalles
                     "WHERE f.Fecha BETWEEN ? AND ? " +
                     "GROUP BY f.idFactura, f.Fecha, f.fkCliente, c.Nombre, c.apPaterno, c.apMaterno " +
                     "ORDER BY f.Fecha DESC, f.idFactura DESC"; // Ordenar para mejor visualización

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {

            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                double subtotal = rs.getDouble("SubtotalFactura");
                if (rs.wasNull()) subtotal = 0.0; // Manejar caso donde no hay detalles (SUBTOTAL es NULL)

                double totalCalculated = subtotal * (1 + IVA_RATE);
                String clientFullName = rs.getString("ClientNombre") + " " +
                                        rs.getString("ClientApPaterno") + " " +
                                        rs.getString("ClientApMaterno");

                Invoice invoice = new Invoice(
                    rs.getInt("idFactura"),
                    rs.getDate("Fecha").toLocalDate(),
                    rs.getInt("fkCliente"),
                    clientFullName,
                    totalCalculated
                );
                invoices.add(invoice);
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener facturas por rango de fecha: " + ex.getMessage());
            ex.printStackTrace();
        }
        return invoices;
    }
}
