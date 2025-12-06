
package controller;


import dao.ClientDAO;
import model.Client;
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
 * Controlador para la interfaz de gestión de clientes (ClientsView.fxml).
 * Permite agregar, actualizar, eliminar y ver clientes.
 */
public class ClientController {

    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private TextField apPaternoField;
    @FXML private TextField apMaternoField;
    @FXML private TableView<Client> clientTable;
    @FXML private TableColumn<Client, Integer> idColumn;
    @FXML private TableColumn<Client, String> nameColumn;
    @FXML private TableColumn<Client, String> apPaternoColumn;
    @FXML private TableColumn<Client, String> apMaternoColumn;
    @FXML private Label messageLabel;

    private ClientDAO clientDAO;
    private ObservableList<Client> clientList;

    /**
     * Constructor del controlador.
     * Inicializa el ClientDAO.
     */
    public ClientController() {
        clientDAO = new ClientDAO();
    }

    /**
     * Método initialize se llama automáticamente después de que el FXML ha sido cargado.
     * Configura las columnas de la tabla y carga los clientes iniciales.
     */
    @FXML
    private void initialize() {
        // Configurar las celdas de la tabla para que se mapeen a las propiedades del modelo Client
        idColumn.setCellValueFactory(new PropertyValueFactory<>("idCliente"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("Nombre"));
        apPaternoColumn.setCellValueFactory(new PropertyValueFactory<>("apPaterno"));
        apMaternoColumn.setCellValueFactory(new PropertyValueFactory<>("apMaterno"));

        // Inicializar la lista observable
        clientList = FXCollections.observableArrayList();
        clientTable.setItems(clientList);

        // Cargar clientes al iniciar la vista
        loadClients();

        // Escuchar selecciones de fila en la tabla
        clientTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> showClientDetails(newValue));
    }

    /**
     * Carga todos los clientes de la base de datos y los muestra en la tabla.
     */
    private void loadClients() {
        clientList.clear();
        clientList.addAll(clientDAO.getAllClients());
    }

    /**
     * Muestra los detalles del cliente seleccionado en los campos de texto.
     * @param client El cliente seleccionado en la tabla.
     */
    private void showClientDetails(Client client) {
        if (client != null) {
            idField.setText(String.valueOf(client.getIdCliente()));
            nameField.setText(client.getNombre());
            apPaternoField.setText(client.getApPaterno());
            apMaternoField.setText(client.getApMaterno());
        } else {
            clearFields(); // Limpiar campos si no hay selección
        }
    }

    /**
     * Limpia todos los campos de entrada y la selección de la tabla.
     */
    @FXML
    private void handleClearFields() {
        clearFields();
        messageLabel.setText(""); // Limpiar mensaje de estado
    }

    private void clearFields() {
        idField.clear();
        nameField.clear();
        apPaternoField.clear();
        apMaternoField.clear();
        clientTable.getSelectionModel().clearSelection(); // Deseleccionar la fila de la tabla
    }

    /**
     * Maneja la acción de guardar un nuevo cliente.
     */
    @FXML
    private void handleAddClient() {
        if (areFieldsValid()) {
            // El ID se genera en la base de datos, así que no lo pasamos al constructor
            Client newClient = new Client(
                nameField.getText(),
                apPaternoField.getText(),
                apMaternoField.getText()
            );
            int generatedId = clientDAO.addClient(newClient);
            if (generatedId != -1) {
                messageLabel.setText("Cliente '" + newClient.getNombre() + "' añadido con éxito.");
                loadClients(); // Recargar la tabla para mostrar el nuevo cliente
                clearFields();
            } else {
                messageLabel.setText("Error al añadir el cliente.");
            }
        }
    }

    /**
     * Maneja la acción de actualizar un cliente existente.
     */
    @FXML
    private void handleUpdateClient() {
        Client selectedClient = clientTable.getSelectionModel().getSelectedItem();
        if (selectedClient != null && areFieldsValid()) {
            selectedClient.setIdCliente(Integer.parseInt(idField.getText())); // Obtener el ID del campo
            selectedClient.setNombre(nameField.getText());
            selectedClient.setApPaterno(apPaternoField.getText());
            selectedClient.setApMaterno(apMaternoField.getText());

            if (clientDAO.updateClient(selectedClient)) {
                messageLabel.setText("Cliente '" + selectedClient.getNombre() + "' actualizado con éxito.");
                loadClients();
                clearFields();
            } else {
                messageLabel.setText("Error al actualizar el cliente.");
            }
        } else {
            messageLabel.setText("Seleccione un cliente de la tabla para actualizar y asegúrese de que los campos sean válidos.");
        }
    }

    /**
     * Maneja la acción de eliminar un cliente.
     */
    @FXML
    private void handleDeleteClient() {
        Client selectedClient = clientTable.getSelectionModel().getSelectedItem();
        if (selectedClient != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmar Eliminación");
            alert.setHeaderText(null);
            alert.setContentText("¿Está seguro de que desea eliminar al cliente '" + selectedClient.getNombre() + " " + selectedClient.getApPaterno() + "'?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                if (clientDAO.deleteClient(selectedClient.getIdCliente())) {
                    messageLabel.setText("Cliente '" + selectedClient.getNombre() + "' eliminado con éxito.");
                    loadClients();
                    clearFields();
                } else {
                    messageLabel.setText("Error al eliminar el cliente.");
                }
            }
        } else {
            messageLabel.setText("Seleccione un cliente de la tabla para eliminar.");
        }
    }

    /**
     * Valida que los campos de nombre y apellidos no estén vacíos.
     * @return true si los campos son válidos, false en caso contrario.
     */
    private boolean areFieldsValid() {
        String nombre = nameField.getText();
        String apPaterno = apPaternoField.getText();
        String apMaterno = apMaternoField.getText();

        if (nombre.isEmpty() || apPaterno.isEmpty() || apMaterno.isEmpty()) {
            messageLabel.setText("Todos los campos (Nombre, Apellido Paterno, Apellido Materno) son obligatorios.");
            return false;
        }
        messageLabel.setText(""); // Limpia el mensaje si todo es válido
        return true;
    }
}