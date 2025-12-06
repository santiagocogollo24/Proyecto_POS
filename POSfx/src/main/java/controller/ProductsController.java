/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controller;

import dao.ProductDAO;
import model.Product;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.cell.PropertyValueFactory;
import java.util.Optional;

/**
 * Controlador para la interfaz de gestión de productos (ProductsView.fxml).
 * Permite agregar, actualizar, eliminar y ver productos.
 */
public class ProductsController {

    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private TextField priceField;
    @FXML private TextField stockField;
    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, Integer> idColumn;
    @FXML private TableColumn<Product, String> nameColumn;
    @FXML private TableColumn<Product, Double> priceColumn;
    @FXML private TableColumn<Product, Integer> stockColumn;
    @FXML private Label messageLabel;

    private ProductDAO productDAO;
    private ObservableList<Product> productList;

    /**
     * Constructor del controlador.
     * Inicializa el ProductDAO.
     */
    public ProductsController() {
        productDAO = new ProductDAO();
    }

    /**
     * Método initialize se llama automáticamente después de que el FXML ha sido cargado.
     * Configura las columnas de la tabla y carga los productos iniciales.
     */
    @FXML
    private void initialize() {
        // Configurar las celdas de la tabla para que se mapeen a las propiedades del modelo Product
        idColumn.setCellValueFactory(new PropertyValueFactory<>("idProducto")); // Corregido para idProducto
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("nombre")); // Corregido para Nombre
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("precioProducto")); // Corregido para PrecioProducto
        stockColumn.setCellValueFactory(new PropertyValueFactory<>("stock")); // Corregido para stock

        // Inicializar la lista observable
        productList = FXCollections.observableArrayList();
        productTable.setItems(productList);

        // Cargar productos al iniciar la vista
        loadProducts();

        // Escuchar selecciones de fila en la tabla
        productTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> showProductDetails(newValue));
    }

    /**
     * Carga todos los productos de la base de datos y los muestra en la tabla.
     */
    private void loadProducts() {
        productList.clear();
        productList.addAll(productDAO.getAllProducts());
    }

    /**
     * Muestra los detalles del producto seleccionado en los campos de texto.
     * @param product El producto seleccionado en la tabla.
     */
    private void showProductDetails(Product product) {
        if (product != null) {
            idField.setText(String.valueOf(product.getIdProducto()));
            nameField.setText(product.getNombre());
            priceField.setText(String.valueOf(product.getPrecioProducto()));
            stockField.setText(String.valueOf(product.getStock()));
        } else {
            clearFields(); // Limpiar campos si no hay selección
        }
    }

    /**
     * Limpia todos los campos de entrada.
     */
    @FXML
    private void handleClearFields() {
        clearFields();
        messageLabel.setText(""); // Limpiar mensaje de estado
    }

    private void clearFields() {
        idField.clear();
        nameField.clear();
        priceField.clear();
        stockField.clear();
        productTable.getSelectionModel().clearSelection(); // Deseleccionar la fila de la tabla
    }

    /**
     * Maneja la acción de guardar un nuevo producto.
     */
    @FXML
    private void handleAddProduct() {
        if (areFieldsValid()) {
            try {
                // El ID se genera en la base de datos, así que no lo pasamos al constructor
                Product newProduct = new Product(
                    nameField.getText(),
                    Double.parseDouble(priceField.getText()),
                    Integer.parseInt(stockField.getText())
                );
                int generatedId = productDAO.addProduct(newProduct);
                if (generatedId != -1) {
                    messageLabel.setText("Producto '" + newProduct.getNombre() + "' añadido con éxito.");
                    loadProducts(); // Recargar la tabla para mostrar el nuevo producto
                    clearFields();
                } else {
                    messageLabel.setText("Error al añadir el producto.");
                }
            } catch (NumberFormatException e) {
                messageLabel.setText("Error: Precio y Stock deben ser números válidos.");
            }
        }
    }

    /**
     * Maneja la acción de actualizar un producto existente.
     */
    @FXML
    private void handleUpdateProduct() {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct != null && areFieldsValid()) {
            try {
                selectedProduct.setIdProducto(Integer.parseInt(idField.getText())); // Obtener el ID del campo
                selectedProduct.setNombre(nameField.getText());
                selectedProduct.setPrecioProducto(Double.parseDouble(priceField.getText()));
                selectedProduct.setStock(Integer.parseInt(stockField.getText()));

                if (productDAO.updateProduct(selectedProduct)) {
                    messageLabel.setText("Producto '" + selectedProduct.getNombre() + "' actualizado con éxito.");
                    loadProducts();
                    clearFields();
                } else {
                    messageLabel.setText("Error al actualizar el producto.");
                }
            } catch (NumberFormatException e) {
                messageLabel.setText("Error: Precio y Stock deben ser números válidos.");
            }
        } else {
            messageLabel.setText("Seleccione un producto de la tabla para actualizar y asegúrese de que los campos sean válidos.");
        }
    }

    /**
     * Maneja la acción de eliminar un producto.
     */
    @FXML
    private void handleDeleteProduct() {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmar Eliminación");
            alert.setHeaderText(null);
            alert.setContentText("¿Está seguro de que desea eliminar el producto '" + selectedProduct.getNombre() + "'?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                if (productDAO.deleteProduct(selectedProduct.getIdProducto())) {
                    messageLabel.setText("Producto '" + selectedProduct.getNombre() + "' eliminado con éxito.");
                    loadProducts();
                    clearFields();
                } else {
                    messageLabel.setText("Error al eliminar el producto.");
                }
            }
        } else {
            messageLabel.setText("Seleccione un producto de la tabla para eliminar.");
        }
    }

    /**
     * Valida que los campos Nombre, Precio y Stock no estén vacíos y que Precio y Stock sean números.
     * @return true si los campos son válidos, false en caso contrario.
     */
    private boolean areFieldsValid() {
        String name = nameField.getText();
        String priceText = priceField.getText();
        String stockText = stockField.getText();

        if (name.isEmpty() || priceText.isEmpty() || stockText.isEmpty()) {
            messageLabel.setText("Todos los campos (Nombre, Precio, Stock) son obligatorios.");
            return false;
        }

        try {
            Double.parseDouble(priceText);
            Integer.parseInt(stockText);
        } catch (NumberFormatException e) {
            messageLabel.setText("Precio y Stock deben ser números válidos.");
            return false;
        }
        messageLabel.setText(""); // Limpia el mensaje si todo es válido
        return true;
    }
}