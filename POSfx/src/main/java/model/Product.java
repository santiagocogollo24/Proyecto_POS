/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author trynd
 */
public class Product {
     private int idProducto;
    private String Nombre;
    private Double PrecioProducto; // Usamos Double para que coincida con el tipo de la tabla
    private int stock;

    /**
     * Constructor vacío.
     */
    public Product() {
    }

    /**
     * Constructor para crear un nuevo producto (sin idProducto, ya que la BD lo generará).
     * @param Nombre Nombre del producto.
     * @param PrecioProducto Precio del producto.
     * @param stock Cantidad en stock del producto.
     */
    public Product(String Nombre, Double PrecioProducto, int stock) {
        this.Nombre = Nombre;
        this.PrecioProducto = PrecioProducto;
        this.stock = stock;
    }

    /**
     * Constructor para recuperar un producto de la base de datos (con idProducto).
     * @param idProducto ID único del producto.
     * @param Nombre Nombre del producto.
     * @param PrecioProducto Precio del producto.
     * @param stock Cantidad en stock del producto.
     */
    public Product(int idProducto, String Nombre, Double PrecioProducto, int stock) {
        this.idProducto = idProducto;
        this.Nombre = Nombre;
        this.PrecioProducto = PrecioProducto;
        this.stock = stock;
    }

    // --- Getters y Setters ---

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombre() {
        return Nombre;
    }

    public void setNombre(String Nombre) {
        this.Nombre = Nombre;
    }

    public Double getPrecioProducto() { // Usamos Double aquí también
        return PrecioProducto;
    }

    public void setPrecioProducto(Double PrecioProducto) { // Usamos Double aquí también
        this.PrecioProducto = PrecioProducto;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    @Override
    public String toString() {
        return "Product{" +
               "idProducto=" + idProducto +
               ", Nombre='" + Nombre + '\'' +
               ", PrecioProducto=" + PrecioProducto +
               ", stock=" + stock +
               '}';
    }
}
