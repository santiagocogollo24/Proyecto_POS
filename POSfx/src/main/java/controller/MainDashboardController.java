/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controller;

import com.mycompany.posfx.App; // Importa la clase principal para cambiar de escena
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader; // Necesario para cargar FXMLs en AnchorPane
import javafx.scene.layout.AnchorPane; // Para cargar otras vistas dentro del dashboard
import java.io.IOException;


public class MainDashboardController {

    @FXML
    private AnchorPane contentPane; // Panel donde se cargará el contenido de las diferentes vistas

    /**
     * Inicializa el controlador. Se ejecuta después de que se cargan los elementos FXML.
     */
    @FXML
    public void initialize() {
        // Puedes cargar una vista por defecto aquí si lo deseas, por ejemplo, un resumen.
        // loadView("OverviewView.fxml"); // Si tuvieras una vista inicial llamada OverviewView.fxml
    }

    /**
     * Carga una vista FXML y la muestra en el contentPane del dashboard.
     * @param fxmlFileName El nombre del archivo FXML (ej. "ProductsView.fxml").
     */
    private void loadView(String fxmlFileName) {
        try {
            AnchorPane view = FXMLLoader.load(getClass().getResource("/com/mycompany/posfx/" + fxmlFileName));
            contentPane.getChildren().setAll(view);
        } catch (IOException e) {
            System.err.println("Error al cargar la vista " + fxmlFileName + ": " + e.getMessage());
            e.printStackTrace();
            // Opcional: mostrar un mensaje de error en la UI
        }
    }

    /**
     * Maneja la acción del botón "Gestión de Productos".
     * En el futuro, cargará la vista de gestión de productos.
     */
    @FXML
    private void handleProductsButton() {
        System.out.println("Navegando a Gestión de Productos...");       
        loadView("ProductsView.fxml"); // Asumiendo que tendrás un ProductsView.fxml
    }

    /**
     * Maneja la acción del botón "Nueva Venta".
     * En el futuro, cargará la vista de nueva venta.
     */
    @FXML
    private void handleSalesButton() {
        System.out.println("Navegando a Nueva Venta...");
        loadView("SalesView.fxml");
    }

    /**
     * Maneja la acción del botón "Gestión de Clientes".
     */
    @FXML
    private void handleClientsButton() {
        System.out.println("Navegando a Gestión de Clientes...");
        loadView("ClientView.fxml");
    }

    /**
     * Maneja la acción del botón "Buscar Factura".
     */
    @FXML
    private void handleSearchInvoiceButton() {
        System.out.println("Navegando a Buscar Factura...");
        loadView("SearchInvoiceView.fxml");
    }

    /**
     * Maneja la acción del botón "Consulta por Fecha".
     */
    @FXML
    private void handleDateQueryButton() {
        System.out.println("Navegando a Consulta por Fecha...");
        loadView("DateQueryView.fxml");
    }

    /**
     * Maneja la acción del botón "Reportes Generales".
     */
    @FXML
    private void handleReportsButton() {
        System.out.println("Navegando a Reportes Generales...");
        // loadView("ReportsView.fxml");
    }

    /**
     * Maneja la acción del botón "Cerrar Sesión".
     * Regresa a la pantalla de inicio de sesión.
     */
    @FXML
    private void handleLogoutButton() {
        System.out.println("Cerrando sesión...");
        try {
            App.setRoot("LoginView"); // Vuelve a la pantalla de login
        } catch (IOException e) {
            System.err.println("Error al cerrar sesión: " + e.getMessage());
            e.printStackTrace();
        }
    }
}