/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controller;


import dao.InvoiceDAO;
import model.Invoice;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
import java.text.DecimalFormat; // Para formato de moneda
import java.util.List;
/**
 * FXML Controller class
 *
 * @author trynd
 */
public class DateQueryController {
    
   
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private TableView<Invoice> invoiceTable;
    @FXML private TableColumn<Invoice, Integer> colInvoiceId;
    @FXML private TableColumn<Invoice, LocalDate> colInvoiceDate;
    @FXML private TableColumn<Invoice, String> colClientName; // Para mostrar el nombre del cliente
    @FXML private TableColumn<Invoice, Double> colInvoiceTotal; // Para mostrar el total de la factura
    @FXML private Label totalIncomeLabel;
    @FXML private Label messageLabel;

    private InvoiceDAO invoiceDAO;
    private ObservableList<Invoice> invoiceList;
    private DecimalFormat currencyFormat = new DecimalFormat("C$ #,##0.00"); // Formato de moneda

    /**
     * Constructor del controlador.
     * Inicializa el InvoiceDAO.
     */
    public DateQueryController() {
        invoiceDAO = new InvoiceDAO();
    }

    /**
     * Método initialize se llama automáticamente después de que el FXML ha sido cargado.
     * Configura las columnas de la tabla de facturas.
     */
    @FXML
    private void initialize() {
        colInvoiceId.setCellValueFactory(new PropertyValueFactory<>("idFactura"));
        colInvoiceDate.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        // Para el nombre del cliente y el total, necesitamos un valor computed o un DTO
        // Por ahora, solo usaremos los campos disponibles en Invoice si son suficientes.
        // Después actualizaremos esto para mostrar nombre de cliente y total calculado.
        colClientName.setCellValueFactory(new PropertyValueFactory<>("fkCliente")); // Placeholder, será mejorado
        colInvoiceTotal.setCellValueFactory(new PropertyValueFactory<>("calculatedTotal")); // Placeholder, será mejorado

        invoiceList = FXCollections.observableArrayList();
        invoiceTable.setItems(invoiceList);

        clearFields(); // Limpiar campos al iniciar
    }

    /**
     * Maneja la acción de buscar facturas por rango de fechas.
     */
    @FXML
    private void handleSearchByDate() {
        messageLabel.setText("");
        totalIncomeLabel.setText("---");
        invoiceList.clear(); // Limpiar tabla antes de nueva búsqueda

        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        if (startDate == null || endDate == null) {
            messageLabel.setText("Por favor, seleccione una fecha de inicio y una fecha de fin.");
            return;
        }

        if (startDate.isAfter(endDate)) {
            messageLabel.setText("La fecha de inicio no puede ser posterior a la fecha de fin.");
            return;
        }

        try {
            // Obtener facturas por rango de fecha, con el nombre del cliente y el total
            // Este método será añadido/modificado en InvoiceDAO
            List<Invoice> fetchedInvoices = invoiceDAO.getInvoicesByDateRangeWithClientAndTotal(startDate, endDate);

            if (fetchedInvoices != null && !fetchedInvoices.isEmpty()) {
                invoiceList.addAll(fetchedInvoices);
                calculateTotalIncome(); // Calcular el ingreso total de las facturas mostradas
                messageLabel.setText("Se encontraron " + fetchedInvoices.size() + " facturas.");
            } else {
                messageLabel.setText("No se encontraron facturas en el rango de fechas seleccionado.");
            }
        } catch (Exception e) {
            messageLabel.setText("Ocurrió un error al buscar facturas: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Calcula el ingreso total de las facturas mostradas en la tabla.
     */
    private void calculateTotalIncome() {
        double totalIncome = 0;
        for (Invoice invoice : invoiceList) {
            // Asumimos que el modelo Invoice ahora tiene un campo para el total calculado
            totalIncome += invoice.getCalculatedTotal();
        }
        totalIncomeLabel.setText(currencyFormat.format(totalIncome));
    }

    /**
     * Limpia los campos de fecha y la tabla.
     */
    private void clearFields() {
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        invoiceList.clear();
        totalIncomeLabel.setText("---");
        messageLabel.setText("");
    }
}
