/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import model.Product; // Importa el modelo de producto
import util.DatabaseConnection; // Importa la clase de conexión a la BD
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    /**
     * Inserta un nuevo producto en la base de datos.
     *
     * @param product El objeto Product a insertar.
     * @return El ID generado para el nuevo producto, o -1 si falla.
     */
    public int addProduct(Product product) {
        // Usamos los nombres de columna de tu tabla: Nombre, PrecioProducto, stock
        String SQL = "INSERT INTO Producto(Nombre, PrecioProducto, stock) VALUES(?, ?, ?)";
        int generatedId = -1;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, product.getNombre());
            pstmt.setDouble(2, product.getPrecioProducto());
            pstmt.setInt(3, product.getStock());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        generatedId = rs.getInt(1);
                        product.setIdProducto(generatedId); // Asigna el ID generado al objeto Product
                        System.out.println("Producto añadido con ID: " + generatedId);
                    }
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al añadir producto: " + ex.getMessage());
            ex.printStackTrace();
        }
        return generatedId;
    }

    /**
     * Obtiene un producto por su ID.
     *
     * @param idProducto El ID del producto a buscar.
     * @return Un objeto Product si se encuentra, o null si no.
     */
    public Product getProductById(int idProducto) {
        // Usamos los nombres de columna de tu tabla: idProducto, Nombre, PrecioProducto, stock
        String SQL = "SELECT idProducto, Nombre, PrecioProducto, stock FROM Producto WHERE idProducto = ?";
        Product product = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {

            pstmt.setInt(1, idProducto);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                product = new Product(
                    rs.getInt("idProducto"),
                    rs.getString("Nombre"),
                    rs.getDouble("PrecioProducto"),
                    rs.getInt("stock")
                );
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener producto por ID: " + ex.getMessage());
            ex.printStackTrace();
        }
        return product;
    }

    /**
     * Obtiene todos los productos de la base de datos.
     *
     * @return Una lista de objetos Product.
     */
    public List<Product> getAllProducts() {
        // Usamos los nombres de columna de tu tabla: idProducto, Nombre, PrecioProducto, stock
        String SQL = "SELECT idProducto, Nombre, PrecioProducto, stock FROM Producto";
        List<Product> products = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL)) {

            while (rs.next()) {
                Product product = new Product(
                    rs.getInt("idProducto"),
                    rs.getString("Nombre"),
                    rs.getDouble("PrecioProducto"),
                    rs.getInt("stock")
                );
                products.add(product);
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener todos los productos: " + ex.getMessage());
            ex.printStackTrace();
        }
        return products;
    }

    /**
     * Actualiza la información de un producto existente.
     *
     * @param product El objeto Product con la información actualizada (el idProducto debe existir).
     * @return true si la actualización fue exitosa, false en caso contrario.
     */
    public boolean updateProduct(Product product) {
        // Usamos los nombres de columna de tu tabla: Nombre, PrecioProducto, stock, idProducto
        String SQL = "UPDATE Producto SET Nombre = ?, PrecioProducto = ?, stock = ? WHERE idProducto = ?";
        boolean success = false;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {

            pstmt.setString(1, product.getNombre());
            pstmt.setDouble(2, product.getPrecioProducto());
            pstmt.setInt(3, product.getStock());
            pstmt.setInt(4, product.getIdProducto());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                success = true;
                System.out.println("Producto con ID " + product.getIdProducto() + " actualizado con éxito.");
            }
        } catch (SQLException ex) {
            System.err.println("Error al actualizar producto: " + ex.getMessage());
            ex.printStackTrace();
        }
        return success;
    }

    /**
     * Elimina un producto de la base de datos por su ID.
     *
     * @param idProducto El ID del producto a eliminar.
     * @return true si la eliminación fue exitosa, false en caso contrario.
     */
    public boolean deleteProduct(int idProducto) {
        // Usamos el nombre de columna de tu tabla: idProducto
        String SQL = "DELETE FROM Producto WHERE idProducto = ?";
        boolean success = false;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {

            pstmt.setInt(1, idProducto);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) { // Si se afectó al menos una fila, la eliminación fue exitosa
                success = true;
                System.out.println("Producto con ID " + idProducto + " eliminado con éxito.");
            } else {
                System.out.println("No se encontró ningún producto con ID " + idProducto + " para eliminar.");
            }
        } catch (SQLException ex) {
            System.err.println("Error al eliminar producto (SQL Exception): " + ex.getMessage());
            ex.printStackTrace(); // <-- ¡Esta es la clave! Revisa el stack trace completo
        }
        return success;
    }
}
