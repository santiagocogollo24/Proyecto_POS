/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controller;


import dao.ClientDAO;
import dao.InvoiceDAO;
import dao.InvoiceDetailDAO;
import model.Client;
import model.Invoice;
import model.InvoiceDetail;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import java.text.DecimalFormat;

/**
 * FXML Controller class
 *
 * @author trynd
 */
public class SearchInvoiceController {

    @FXML private TextField invoiceIdField;
    @FXML private Label displayInvoiceIdLabel;
    @FXML private Label invoiceDateLabel;
    @FXML private Label clientNameLabel;
    @FXML private Label clientApPaternoLabel;
    @FXML private Label clientApMaternoLabel;
    @FXML private TableView<InvoiceDetail> invoiceDetailTable;
    @FXML private TableColumn<InvoiceDetail, Integer> colProductId;
    @FXML private TableColumn<InvoiceDetail, String> colProductName;
    @FXML private TableColumn<InvoiceDetail, Double> colProductPrice;
    @FXML private TableColumn<InvoiceDetail, Integer> colProductQuantity;
    @FXML private TableColumn<InvoiceDetail, Double> colProductSubtotal;
    @FXML private Label ivaLabel;
    @FXML private Label totalLabel;
    @FXML private Label messageLabel;

    private InvoiceDAO invoiceDAO;
    private InvoiceDetailDAO invoiceDetailDAO;
    private ClientDAO clientDAO;
    private ObservableList<InvoiceDetail> invoiceDetailsList;

    private final double IVA_RATE = 0.19; // 19% de IVA
    private DecimalFormat currencyFormat = new DecimalFormat("#,##0.00"); // Formato de moneda

    /**
     * Constructor del controlador.
     * Inicializa los DAOs.
     */
    public SearchInvoiceController() {
        invoiceDAO = new InvoiceDAO();
        invoiceDetailDAO = new InvoiceDetailDAO();
        clientDAO = new ClientDAO();
    }

    /**
     * Método initialize se llama automáticamente después de que el FXML ha sido cargado.
     * Configura las columnas de la tabla de detalles de factura.
     */
    @FXML
    private void initialize() {
        // Configurar las celdas de la tabla para que se mapeen a las propiedades del modelo InvoiceDetail
        colProductId.setCellValueFactory(new PropertyValueFactory<>("fkProducto"));
        colProductName.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colProductPrice.setCellValueFactory(new PropertyValueFactory<>("precioVenta"));
        colProductQuantity.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colProductSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));

        invoiceDetailsList = FXCollections.observableArrayList();
        invoiceDetailTable.setItems(invoiceDetailsList);

        clearInputAndDisplayFields(); // Limpiar todos los campos al iniciar
    }

    /**
     * Maneja la acción de buscar una factura por su ID.
     */
    @FXML
    private void handleSearchInvoice() {
        messageLabel.setText(""); // Limpiar mensajes anteriores
        clearDisplayFields(); // Limpiar solo los campos de visualización antes de una nueva búsqueda

        String invoiceIdText = invoiceIdField.getText();
        if (invoiceIdText.isEmpty()) {
            messageLabel.setText("Por favor, ingrese un número de factura.");
            return;
        }

        try {
            int idFactura = Integer.parseInt(invoiceIdText);
            Invoice invoice = invoiceDAO.getInvoiceById(idFactura);

            if (invoice != null) {
                // Mostrar datos de la factura
                displayInvoiceIdLabel.setText(String.valueOf(invoice.getIdFactura()));
                invoiceDateLabel.setText(invoice.getFecha().toString()); // LocalDate a String

                // Obtener y mostrar datos del cliente
                Client client = clientDAO.getClientById(invoice.getFkCliente());
                if (client != null) {
                    clientNameLabel.setText(client.getNombre());
                    clientApPaternoLabel.setText(client.getApPaterno());
                    clientApMaternoLabel.setText(client.getApMaterno());
                } else {
                    clientNameLabel.setText("Cliente no encontrado");
                    clientApPaternoLabel.setText("---");
                    clientApMaternoLabel.setText("---");
                }

                // Obtener y mostrar los detalles de la factura (productos)
                invoiceDetailsList.clear();
                invoiceDetailsList.addAll(invoiceDetailDAO.getInvoiceDetailsByInvoiceId(idFactura));
                calculateTotals(); // Calcular totales para la factura encontrada

                messageLabel.setText("Factura encontrada.");

            } else {
                messageLabel.setText("Factura con ID " + idFactura + " no encontrada.");
                // clearDisplayFields(); // Opcional: limpiar si no se encontró
            }
        } catch (NumberFormatException e) {
            messageLabel.setText("El número de factura debe ser un número entero válido.");
            clearDisplayFields(); // Limpiar campos si el formato es incorrecto
        } catch (Exception e) {
            messageLabel.setText("Ocurrió un error al buscar la factura: " + e.getMessage());
            e.printStackTrace();
            clearDisplayFields(); // Limpiar campos en caso de otro error inesperado
        }
    }

    /**
     * Calcula el IVA y el Total de la factura mostrada.
     */
    private void calculateTotals() {
        double subtotal = 0;
        for (InvoiceDetail detail : invoiceDetailsList) {
            subtotal += detail.getSubtotal();
        }

        double iva = subtotal * IVA_RATE;
        double total = subtotal + iva;

        ivaLabel.setText(String.format("C$ %s", currencyFormat.format(iva)));
        totalLabel.setText(String.format("C$ %s", currencyFormat.format(total)));
    }

    /**
     * Limpia solo los campos de visualización de la interfaz (sin afectar el campo de entrada de ID).
     */
    private void clearDisplayFields() {
        displayInvoiceIdLabel.setText("---");
        invoiceDateLabel.setText("---");
        clientNameLabel.setText("---");
        clientApPaternoLabel.setText("---");
        clientApMaternoLabel.setText("---");
        invoiceDetailsList.clear();
        ivaLabel.setText("---");
        totalLabel.setText("---");
        // No se limpia invoiceIdField aquí
    }

    /**
     * Limpia todos los campos de la interfaz, incluyendo el campo de entrada de ID.
     */
    private void clearInputAndDisplayFields() {
        invoiceIdField.clear();
        clearDisplayFields();
        messageLabel.setText("");
    }
}
