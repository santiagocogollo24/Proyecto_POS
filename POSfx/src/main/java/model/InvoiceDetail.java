/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author trynd
 */
public class InvoiceDetail {
        private int idDetalle;
    private int fkFactura;  // Clave foránea al ID de la factura
    private int fkProducto; // Clave foránea al ID del producto
    private int cantidad;
    private double precioVenta; // Precio al que se vendió el producto en esta línea

    // Campos adicionales para mostrar en la tabla de resumen de venta (no en BD)
    private String nombreProducto;
    private double subtotal; // Cantidad * PrecioVenta

    /**
     * Constructor vacío.
     */
    public InvoiceDetail() {
    }

    /**
     * Constructor para crear un nuevo detalle de factura (sin idDetalle, ya que la BD lo generaría).
     * @param fkFactura ID de la factura a la que pertenece este detalle.
     * @param fkProducto ID del producto en este detalle.
     * @param cantidad Cantidad del producto vendido.
     * @param precioVenta Precio unitario de venta del producto.
     */
    public InvoiceDetail(int fkFactura, int fkProducto, int cantidad, double precioVenta) {
        this.fkFactura = fkFactura;
        this.fkProducto = fkProducto;
        this.cantidad = cantidad;
        this.precioVenta = precioVenta;
        this.subtotal = cantidad * precioVenta; // Calcular subtotal al crear
    }

    /**
     * Constructor para crear un detalle con ID (para recuperar de BD).
     * @param idDetalle ID único del detalle.
     * @param fkFactura ID de la factura a la que pertenece este detalle.
     * @param fkProducto ID del producto en este detalle.
     * @param cantidad Cantidad del producto vendido.
     * @param precioVenta Precio unitario de venta del producto.
     */
    public InvoiceDetail(int idDetalle, int fkFactura, int fkProducto, int cantidad, double precioVenta) {
        this.idDetalle = idDetalle;
        this.fkFactura = fkFactura;
        this.fkProducto = fkProducto;
        this.cantidad = cantidad;
        this.precioVenta = precioVenta;
        this.subtotal = cantidad * precioVenta; // Calcular subtotal al crear
    }

    /**
     * Constructor para usar en la tabla de UI (necesita nombre de producto y subtotal).
     * El fkFactura e idDetalle pueden ser 0 o ignorados si solo se usa para la vista previa.
     */
    public InvoiceDetail(int fkProducto, String nombreProducto, int cantidad, double precioVenta) {
        this.fkProducto = fkProducto;
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
        this.precioVenta = precioVenta;
        this.subtotal = cantidad * precioVenta;
    }


    // --- Getters y Setters ---

    public int getIdDetalle() {
        return idDetalle;
    }

    public void setIdDetalle(int idDetalle) {
        this.idDetalle = idDetalle;
    }

    public int getFkFactura() {
        return fkFactura;
    }

    public void setFkFactura(int fkFactura) {
        this.fkFactura = fkFactura;
    }

    public int getFkProducto() {
        return fkProducto;
    }

    public void setFkProducto(int fkProducto) {
        this.fkProducto = fkProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
        this.subtotal = this.cantidad * this.precioVenta; // Recalcular subtotal si cambia la cantidad
    }

    public double getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(double precioVenta) {
        this.precioVenta = precioVenta;
        this.subtotal = this.cantidad * this.precioVenta; // Recalcular subtotal si cambia el precio
    }

    // Getters y Setters para campos de UI
    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    @Override
    public String toString() {
        return "InvoiceDetail{" +
               "idDetalle=" + idDetalle +
               ", fkFactura=" + fkFactura +
               ", fkProducto=" + fkProducto +
               ", cantidad=" + cantidad +
               ", precioVenta=" + precioVenta +
               ", nombreProducto='" + nombreProducto + '\'' +
               ", subtotal=" + subtotal +
               '}';
    }
}
