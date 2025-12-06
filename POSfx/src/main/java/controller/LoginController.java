package controller;

import com.mycompany.posfx.App; // Importa la clase principal para cambiar de escena
import dao.UserDAO;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import java.io.IOException;

/**
 * Controlador para la interfaz de inicio de sesión (LoginView.fxml). Maneja la
 * lógica de autenticación de usuarios y la navegación entre vistas.
 */
public class LoginController {

    @FXML
    private TextField usernameField; // Campo de texto para el nombre de usuario
    @FXML
    private PasswordField passwordField; // Campo de contraseña para la contraseña
    @FXML
    private Label messageLabel; // Etiqueta para mostrar mensajes al usuario

    private UserDAO userDAO; // Instancia del DAO para interactuar con la tabla de usuarios

    /**
     * Constructor del controlador. Se ejecuta antes de que se carguen los
     * elementos FXML. Inicializa el UserDAO.
     */
    public LoginController() {
        this.userDAO = new UserDAO();
    }

    /**
     * Maneja la acción del botón de "Ingresar". Verifica las credenciales del
     * usuario y, si son válidas, cambia a la vista principal. Si las
     * credenciales son incorrectas, muestra un mensaje de error.
     */
    @FXML
    private void handleLoginButtonAction() {
        // Obtenemos el texto de los campos de usuario y contraseña
        String ingresoUser = usernameField.getText(); // Usamos 'ingresoUser' para que coincida con el modelo
        String ingresoPass = passwordField.getText(); // Usamos 'ingresoPass' para que coincida con el modelo

        // Validamos que los campos no estén vacíos
        if (ingresoUser.isEmpty() || ingresoPass.isEmpty()) {
            messageLabel.setText("Por favor, ingrese usuario y contraseña.");
            return;
        }

        // Verificamos las credenciales usando el UserDAO y los nuevos nombres de campo
        if (userDAO.authenticateUser(ingresoUser, ingresoPass)) {
            System.out.println("Login exitoso para: " + ingresoUser);
            messageLabel.setText(""); // Limpia cualquier mensaje anterior
            try {
                // ¡IMPORTANTE! Asegúrate de que "MainDashboardView" coincida exactamente
                // con el nombre de tu archivo FXML del dashboard (MainDashboardView.fxml)
                App.setRoot("MainDashboardView"); // Cambia a la vista del dashboard principal
            } catch (IOException e) {
                System.err.println("Error al cargar la vista principal del dashboard: " + e.getMessage());
                e.printStackTrace();
                messageLabel.setText("Error interno al cargar la aplicación.");
            }
        } else {
            messageLabel.setText("Usuario o contraseña incorrectos.");
        }
    }

    /**
     * Maneja la acción del botón de "Registrarse". Cambia la vista a la
     * pantalla de registro.
     */
    @FXML
    private void handleRegisterButtonAction() {
        try {
            App.setRoot("RegisterView"); // Cambia a la vista de registro
        } catch (IOException e) {
            System.err.println("Error al cargar la vista de registro: " + e.getMessage());
            e.printStackTrace();
            messageLabel.setText("Error interno al cargar la pantalla de registro.");
        }
    }
}
