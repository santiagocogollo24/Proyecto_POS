/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controller;

import dao.ClientDAO;
import dao.InvoiceDAO;
import dao.InvoiceDetailDAO;
import dao.ProductDAO;
import model.Client;
import model.Invoice;
import model.InvoiceDetail;
import model.Product;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Collectors;
import java.text.DecimalFormat;

/**
 * Controlador para la interfaz de ventas (SalesView.fxml).
 * Permite seleccionar clientes y productos, añadir productos a una venta,
 * calcular totales, y registrar la factura en la base de datos.
 */
public class SalesController {

    // --- Componentes de la UI ---
    // Clientes
    @FXML private TextField clientSearchField;
    @FXML private TableView<Client> clientTable;
    @FXML private TableColumn<Client, Integer> clientIdColumn;
    @FXML private TableColumn<Client, String> clientNameColumn;
    @FXML private TableColumn<Client, String> clientApPaternoColumn;
    @FXML private TableColumn<Client, String> clientApMaternoColumn;
    @FXML private TextField selectedClientIdField;
    @FXML private TextField selectedClientNameField;
    @FXML private TextField selectedClientApPaternoField;

    // Productos
    @FXML private TextField productSearchField;
    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, Integer> productIdColumn;
    @FXML private TableColumn<Product, String> productNameColumn;
    @FXML private TableColumn<Product, Double> productPriceColumn;
    @FXML private TableColumn<Product, Integer> productStockColumn;
    @FXML private TextField selectedProductIdField;
    @FXML private TextField selectedProductNameField;
    @FXML private TextField selectedProductPriceField;

    // Detalle de selección y añadir a venta
    @FXML private TextField salePriceField;
    @FXML private TextField quantityField;
    @FXML private Label selectionMessageLabel;

    // Resumen de venta
    @FXML private TableView<InvoiceDetail> saleDetailTable;
    @FXML private TableColumn<InvoiceDetail, Integer> colDetailProductId;
    @FXML private TableColumn<InvoiceDetail, String> colDetailProductName;
    @FXML private TableColumn<InvoiceDetail, Double> colDetailPrice;
    @FXML private TableColumn<InvoiceDetail, Integer> colDetailQuantity;
    @FXML private TableColumn<InvoiceDetail, Double> colDetailSubtotal;
    @FXML private Label lastInvoiceLabel; // Etiqueta para la última factura creada
    @FXML private Label ivaLabel;
    @FXML private Label totalLabel;
    @FXML private Label saleMessageLabel;

    // --- DAOs y Listas de Datos ---
    private ClientDAO clientDAO;
    private ProductDAO productDAO;
    private InvoiceDAO invoiceDAO;
    private InvoiceDetailDAO invoiceDetailDAO;

    private ObservableList<Client> allClients; // Lista completa de clientes
    private ObservableList<Product> allProducts; // Lista completa de productos
    private ObservableList<InvoiceDetail> currentSaleDetails; // Detalles temporales para la venta actual

    private Client selectedClient;
    private Product selectedProduct;

    private final double IVA_RATE = 0.19; // 19% de IVA
    private DecimalFormat currencyFormat = new DecimalFormat("#,##0.00"); // Formato de moneda

    /**
     * Constructor del controlador.
     * Inicializa los DAOs.
     */
    public SalesController() {
        clientDAO = new ClientDAO();
        productDAO = new ProductDAO();
        invoiceDAO = new InvoiceDAO();
        invoiceDetailDAO = new InvoiceDetailDAO();
    }

    /**
     * Método initialize se llama automáticamente después de que el FXML ha sido cargado.
     * Configura las columnas de las tablas, carga datos iniciales y listeners.
     */
    @FXML
    private void initialize() {
        // Configuración de las tablas y listas
        setupClientTable();
        setupProductTable();
        setupSaleDetailTable();

        // Inicializar la lista de detalles de la venta actual
        currentSaleDetails = FXCollections.observableArrayList();
        saleDetailTable.setItems(currentSaleDetails);

        // Cargar datos iniciales
        loadClients();
        loadProducts();
        loadLastInvoiceId(); // Cargar la última factura al iniciar

        // Limpiar campos iniciales y totales
        clearSaleFields();
        calculateTotals();
    }

    // --- Métodos de Configuración de Tablas ---

    private void setupClientTable() {
        clientIdColumn.setCellValueFactory(new PropertyValueFactory<>("idCliente"));
        clientNameColumn.setCellValueFactory(new PropertyValueFactory<>("Nombre"));
        clientApPaternoColumn.setCellValueFactory(new PropertyValueFactory<>("apPaterno"));
        clientApMaternoColumn.setCellValueFactory(new PropertyValueFactory<>("apMaterno"));

        clientTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                selectedClient = newValue;
                displaySelectedClient();
            });
    }

    private void setupProductTable() {
        productIdColumn.setCellValueFactory(new PropertyValueFactory<>("idProducto"));
        productNameColumn.setCellValueFactory(new PropertyValueFactory<>("Nombre"));
        productPriceColumn.setCellValueFactory(new PropertyValueFactory<>("precioProducto"));
        productStockColumn.setCellValueFactory(new PropertyValueFactory<>("stock"));

        productTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                selectedProduct = newValue;
                displaySelectedProduct();
            });
    }

    private void setupSaleDetailTable() {
        colDetailProductId.setCellValueFactory(new PropertyValueFactory<>("fkProducto"));
        colDetailProductName.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colDetailPrice.setCellValueFactory(new PropertyValueFactory<>("precioVenta"));
        colDetailQuantity.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colDetailSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
    }

    // --- Métodos de Carga de Datos ---

    private void loadClients() {
        allClients = FXCollections.observableArrayList(clientDAO.getAllClients());
        clientTable.setItems(allClients); // Mostrar todos al principio
    }

    private void loadProducts() {
        allProducts = FXCollections.observableArrayList(productDAO.getAllProducts());
        productTable.setItems(allProducts); // Mostrar todos al principio
    }

    /**
     * Carga y muestra el ID de la última factura creada.
     */
    private void loadLastInvoiceId() {
        int LastId = invoiceDAO.getLastInvoiceId(); // Asumiendo que invoiceDAO tiene este método
        if (LastId != -1) {
            lastInvoiceLabel.setText(String.valueOf(LastId));
        } else {
            lastInvoiceLabel.setText("N/A"); // O algún otro indicador
        }
    }

    // --- Métodos de Búsqueda (Adaptado de BuscarProducto y BuscarCliente) ---

    @FXML
    private void handleClientSearch() {
        String searchText = clientSearchField.getText().toLowerCase();
        if (searchText.isEmpty()) {
            clientTable.setItems(allClients); // Si el buscador está vacío, mostrar todos
        } else {
            ObservableList<Client> filteredClients = FXCollections.observableArrayList(
                allClients.stream()
                    .filter(client -> client.getNombre().toLowerCase().contains(searchText) ||
                                     client.getApPaterno().toLowerCase().contains(searchText) ||
                                     client.getApMaterno().toLowerCase().contains(searchText))
                    .collect(Collectors.toList())
            );
            clientTable.setItems(filteredClients);
        }
    }

    @FXML
    private void handleProductSearch() {
        String searchText = productSearchField.getText().toLowerCase();
        if (searchText.isEmpty()) {
            productTable.setItems(allProducts); // Si el buscador está vacío, mostrar todos
        } else {
            ObservableList<Product> filteredProducts = FXCollections.observableArrayList(
                allProducts.stream()
                    .filter(product -> product.getNombre().toLowerCase().contains(searchText))
                    .collect(Collectors.toList())
            );
            productTable.setItems(filteredProducts);
        }
    }

    // --- Métodos de Selección y Visualización (Adaptado de SeleccionarProductoventa y SeleccionarCliente) ---

    private void displaySelectedClient() {
        if (selectedClient != null) {
            selectedClientIdField.setText(String.valueOf(selectedClient.getIdCliente()));
            selectedClientNameField.setText(selectedClient.getNombre());
            selectedClientApPaternoField.setText(selectedClient.getApPaterno());
        } else {
            selectedClientIdField.clear();
            selectedClientNameField.clear();
            selectedClientApPaternoField.clear();
        }
        selectionMessageLabel.setText(""); // Limpiar mensaje de selección
    }

    private void displaySelectedProduct() {
        if (selectedProduct != null) {
            selectedProductIdField.setText(String.valueOf(selectedProduct.getIdProducto()));
            selectedProductNameField.setText(selectedProduct.getNombre());
            selectedProductPriceField.setText(currencyFormat.format(selectedProduct.getPrecioProducto()));
            salePriceField.setText(currencyFormat.format(selectedProduct.getPrecioProducto())); // Precio de venta por defecto
            quantityField.setText("1"); // Cantidad por defecto 1
        } else {
            selectedProductIdField.clear();
            selectedProductNameField.clear();
            selectedProductPriceField.clear();
            salePriceField.clear();
            quantityField.clear();
        }
        selectionMessageLabel.setText(""); // Limpiar mensaje de selección
    }

    // --- Funcionalidad de Precio de Venta ---

    @FXML
    private void handleEnablePriceEdit() {
        salePriceField.setEditable(true);
        salePriceField.setStyle("-fx-control-inner-background: #ffffff;"); // Fondo blanco para indicar que es editable
    }

    @FXML
    private void handleDisablePriceEdit() {
        salePriceField.setEditable(false);
        salePriceField.setStyle("-fx-control-inner-background: #e0e0e0;"); // Fondo gris para indicar que no es editable
        if (selectedProduct != null) {
            salePriceField.setText(currencyFormat.format(selectedProduct.getPrecioProducto())); // Restablecer precio original
        } else {
             salePriceField.clear();
        }
    }

    // --- Manejo de la Venta Actual (Adaptado de pasarProductosVenta y EliminarProSelecResumenVenta) ---

    @FXML
    private void handleAddItemToSale() {
        selectionMessageLabel.setText(""); // Limpiar mensajes anteriores
        saleMessageLabel.setText("");

        if (selectedClient == null) {
            selectionMessageLabel.setText("Por favor, seleccione un cliente.");
            return;
        }
        if (selectedProduct == null) {
            selectionMessageLabel.setText("Por favor, seleccione un producto.");
            return;
        }
        if (quantityField.getText().isEmpty()) {
            selectionMessageLabel.setText("Por favor, ingrese la cantidad.");
            return;
        }

        int quantity;
        double salePrice;
        try {
            quantity = Integer.parseInt(quantityField.getText());
            salePrice = currencyFormat.parse(salePriceField.getText()).doubleValue(); // Usar formato para parsear
            if (quantity <= 0 || salePrice <= 0) {
                selectionMessageLabel.setText("Cantidad y Precio de Venta deben ser números mayores a cero.");
                return;
            }
        } catch (Exception e) { // Capturar NumberFormatException y ParseException
            selectionMessageLabel.setText("Cantidad y Precio de Venta deben ser números válidos.");
            System.err.println("Error al parsear cantidad/precio: " + e.getMessage());
            return;
        }

        // Verificar stock disponible del producto seleccionado
        // Nota: Asegúrate de que selectedProduct.getStock() esté actualizado con el stock actual de la BD si es necesario.
        // Para este ejemplo, asumimos que productList (y por ende selectedProduct) ya tiene el stock actual.
        if (quantity > selectedProduct.getStock()) {
            selectionMessageLabel.setText("Stock insuficiente para el producto '" + selectedProduct.getNombre() + "'. Stock disponible: " + selectedProduct.getStock());
            return;
        }

        // Revisar si el producto ya está en la lista de venta para actualizar la cantidad
        boolean found = false;
        for (InvoiceDetail item : currentSaleDetails) {
            if (item.getFkProducto() == selectedProduct.getIdProducto()) {
                // Verificar stock combinado antes de actualizar
                int newTotalQuantity = item.getCantidad() + quantity;
                if (newTotalQuantity > selectedProduct.getStock()) {
                    selectionMessageLabel.setText("No se puede añadir más: Excede el stock disponible para '" + selectedProduct.getNombre() + "'. Stock disponible: " + selectedProduct.getStock());
                    return;
                }
                item.setCantidad(newTotalQuantity); // Actualiza la cantidad del item existente
                item.setPrecioVenta(salePrice); // Actualiza el precio de venta si fue modificado
                found = true;
                break;
            }
        }
        if (!found) {
            // Si no se encontró, añadir como nuevo detalle
            InvoiceDetail detail = new InvoiceDetail(
                selectedProduct.getIdProducto(), // fkProducto para la lógica
                selectedProduct.getNombre(),     // Nombre para mostrar en la UI
                quantity,
                salePrice
            );
            currentSaleDetails.add(detail);
        }

        // Refrescar la tabla y limpiar campos de selección de producto
        saleDetailTable.refresh();
        clearProductSelectionFields();
        calculateTotals();
    }

    @FXML
    private void handleRemoveItemFromSale() {
        InvoiceDetail selectedDetail = saleDetailTable.getSelectionModel().getSelectedItem();
        if (selectedDetail != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmar Eliminación");
            alert.setHeaderText(null);
            alert.setContentText("¿Está seguro de que desea eliminar '" + selectedDetail.getNombreProducto() + "' del resumen de venta?");
            Optional<ButtonType> result = alert.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.OK) {
                currentSaleDetails.remove(selectedDetail);
                saleDetailTable.refresh();
                calculateTotals();
                saleMessageLabel.setText("Producto eliminado del resumen de venta.");
            }
        } else {
            saleMessageLabel.setText("Seleccione un producto del resumen de venta para eliminar.");
        }
    }

    /**
     * Calcula el subtotal, IVA y total de la venta actual (Adaptado de calcularTotalPagar).
     */
    private void calculateTotals() {
        double subtotal = 0;
        for (InvoiceDetail detail : currentSaleDetails) {
            subtotal += detail.getSubtotal();
        }

        double iva = subtotal * IVA_RATE;
        double total = subtotal + iva;

        ivaLabel.setText(String.format("C$ %s", currencyFormat.format(iva))); // Formato de moneda
        totalLabel.setText(String.format("C$ %s", currencyFormat.format(total)));
    }

    /**
     * Maneja la acción de cobrar la venta. Persiste la factura y sus detalles (Adaptado de crearFactura y realizarVenta).
     */
    @FXML
    private void handleChargeSale() {
        saleMessageLabel.setText("");

        if (selectedClient == null) {
            saleMessageLabel.setText("No hay cliente seleccionado para la venta.");
            return;
        }
        if (currentSaleDetails.isEmpty()) {
            saleMessageLabel.setText("No hay productos en el resumen de venta para cobrar.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Venta");
        alert.setHeaderText(null);
        alert.setContentText(String.format("¿Desea confirmar la venta por un total de %s?", totalLabel.getText()));

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                // 1. Crear y añadir la Factura
                Invoice newInvoice = new Invoice(LocalDate.now(), selectedClient.getIdCliente());
                int invoiceId = invoiceDAO.addInvoice(newInvoice); // Este método ya devuelve el ID generado

                if (invoiceId != -1) {
                    // 2. Añadir los detalles de la factura y actualizar stock
                    boolean allDetailsProcessedSuccessfully = true;
                    for (InvoiceDetail detail : currentSaleDetails) {
                        detail.setFkFactura(invoiceId); // Asignar el ID de la factura recién generada

                        // Actualizar stock del producto antes de añadir el detalle
                        Product productToUpdate = productDAO.getProductById(detail.getFkProducto());
                        if (productToUpdate != null && productToUpdate.getStock() >= detail.getCantidad()) {
                            productToUpdate.setStock(productToUpdate.getStock() - detail.getCantidad());
                            if (!productDAO.updateProduct(productToUpdate)) {
                                System.err.println("Error crítico: No se pudo actualizar el stock para producto ID: " + productToUpdate.getIdProducto());
                                allDetailsProcessedSuccessfully = false;
                                break; // Salir si hay un fallo crítico de stock
                            }
                        } else {
                            System.err.println("Error crítico: Stock insuficiente o producto no encontrado para ID: " + detail.getFkProducto());
                            allDetailsProcessedSuccessfully = false;
                            break; // Salir si hay un problema de stock inesperado
                        }

                        // Añadir el detalle de la factura
                        int detailId = invoiceDetailDAO.addInvoiceDetail(detail);
                        if (detailId == -1) {
                            System.err.println("Error al añadir detalle para producto ID: " + detail.getFkProducto());
                            allDetailsProcessedSuccessfully = false;
                            // Considerar revertir la actualización de stock si el detalle falla
                        }
                    }

                    if (allDetailsProcessedSuccessfully) {
                        saleMessageLabel.setText("¡Venta realizada con éxito! Factura ID: " + invoiceId);
                        loadLastInvoiceId(); // Actualizar la etiqueta de la última factura
                        clearAllSaleData(); // Limpiar para una nueva venta
                    } else {
                        saleMessageLabel.setText("Venta parcial o con errores. Revise la consola para más detalles.");
                        // Aquí podrías implementar lógica de rollback de la factura si lo deseas.
                    }
                } else {
                    saleMessageLabel.setText("Error al crear la factura principal en la base de datos.");
                }
            } catch (Exception e) {
                saleMessageLabel.setText("Ocurrió un error inesperado al procesar la venta.");
                e.printStackTrace();
            }
        }
    }

    // --- Métodos de Limpieza (Adaptado de limpiarVenta) ---

    private void clearProductSelectionFields() {
        productTable.getSelectionModel().clearSelection();
        selectedProduct = null;
        selectedProductIdField.clear();
        selectedProductNameField.clear();
        selectedProductPriceField.clear();
        salePriceField.clear();
        quantityField.clear();
        handleDisablePriceEdit(); // Vuelve a deshabilitar la edición de precio
    }

    private void clearClientSelectionFields() {
        clientTable.getSelectionModel().clearSelection();
        selectedClient = null;
        selectedClientIdField.clear();
        selectedClientNameField.clear();
        selectedClientApPaternoField.clear();
    }

    private void clearSaleFields() {
        clearClientSelectionFields();
        clearProductSelectionFields();
        currentSaleDetails.clear();
        saleDetailTable.refresh();
        calculateTotals(); // Recalcular a cero
        selectionMessageLabel.setText("");
        saleMessageLabel.setText("");
    }

    /**
     * Limpia todos los datos de la venta actual y recarga listas si es necesario.
     * Llamado después de una venta exitosa.
     */
    private void clearAllSaleData() {
        clearSaleFields();
        loadProducts(); // Para reflejar el stock actualizado
        loadClients(); // Puede ser útil recargar por si hay algún cliente nuevo (menos frecuente)
    }
}