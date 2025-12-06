/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDate;

public class Invoice {
    private int idFactura;
    private LocalDate fecha; // Mapeado a 'Fecha' de la tabla Factura
    private int fkCliente;   // Clave foránea al ID del cliente

    // --- Campos adicionales para mostrar en la UI (no mapeados directamente a la BD) ---
    private String clientName; // Para mostrar el nombre completo del cliente
    private double calculatedTotal; // Para almacenar el total calculado de la factura (con IVA)

    /**
     * Constructor vacío.
     */
    public Invoice() {
    }

    /**
     * Constructor para crear una nueva factura (sin idFactura, ya que la BD lo generará).
     * @param fecha La fecha de la factura.
     * @param fkCliente El ID del cliente asociado a la factura.
     */
    public Invoice(LocalDate fecha, int fkCliente) {
        this.fecha = fecha;
        this.fkCliente = fkCliente;
    }

    /**
     * Constructor para recuperar una factura de la base de datos (con idFactura).
     * @param idFactura ID único de la factura.
     * @param fecha La fecha de la factura.
     * @param fkCliente El ID del cliente asociado a la factura.
     */
    public Invoice(int idFactura, LocalDate fecha, int fkCliente) {
        this.idFactura = idFactura;
        this.fecha = fecha;
        this.fkCliente = fkCliente;
    }

    /**
     * Constructor para consulta por fecha (incluye nombre de cliente y total calculado).
     * @param idFactura ID único de la factura.
     * @param fecha La fecha de la factura.
     * @param fkCliente El ID del cliente asociado a la factura.
     * @param clientName El nombre completo del cliente asociado.
     * @param calculatedTotal El total calculado de la factura (suma de subtotales + IVA).
     */
    public Invoice(int idFactura, LocalDate fecha, int fkCliente, String clientName, double calculatedTotal) {
        this.idFactura = idFactura;
        this.fecha = fecha;
        this.fkCliente = fkCliente;
        this.clientName = clientName;
        this.calculatedTotal = calculatedTotal;
    }

    // --- Getters y Setters ---

    public int getIdFactura() {
        return idFactura;
    }

    public void setIdFactura(int idFactura) {
        this.idFactura = idFactura;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public int getFkCliente() {
        return fkCliente;
    }

    public void setFkCliente(int fkCliente) {
        this.fkCliente = fkCliente;
    }

    // --- Getters y Setters para campos de UI adicionales ---
    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public double getCalculatedTotal() {
        return calculatedTotal;
    }

    public void setCalculatedTotal(double calculatedTotal) {
        this.calculatedTotal = calculatedTotal;
    }

    @Override
    public String toString() {
        return "Invoice{" +
               "idFactura=" + idFactura +
               ", fecha=" + fecha +
               ", fkCliente=" + fkCliente +
               ", clientName='" + clientName + '\'' +
               ", calculatedTotal=" + calculatedTotal +
               '}';
    }
}
