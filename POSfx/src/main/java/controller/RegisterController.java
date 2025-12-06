// src/main/java/com/mycompany/posfx/controller/RegisterController.java
package controller;

import com.mycompany.posfx.App;
import dao.UserDAO;
import model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import java.io.IOException;

/**
 * Controlador para la interfaz de registro de usuarios (RegisterView.fxml).
 * Gestiona la creación de nuevas cuentas de usuario.
 */
public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label messageLabel;

    private UserDAO userDAO;

    /**
     * Constructor del controlador.
     * Se llama antes del método initialize().
     */
    public RegisterController() {
        userDAO = new UserDAO();
    }

    /**
     * Método initialize se llama automáticamente después de que el FXML ha sido cargado.
     */
    @FXML
    private void initialize() {
        messageLabel.setText(""); // Limpiar cualquier mensaje al inicio
    }

    /**
     * Maneja la acción del botón de registro.
     * Intenta registrar un nuevo usuario con las credenciales proporcionadas.
     */
    @FXML
    private void handleRegisterButtonAction() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            messageLabel.setText("Todos los campos son obligatorios.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            messageLabel.setText("Las contraseñas no coinciden.");
            return;
        }

        if (userDAO.userExists(username)) {
            messageLabel.setText("El nombre de usuario ya existe. Intente con otro.");
            return;
        }

        // Si todas las validaciones pasan, procede al registro
        User newUser = new User(username, password); // NOTA: Las contraseñas deben ser hasheadas en una aplicación real
        if (userDAO.registerUser(newUser)) {
            messageLabel.setText("¡Registro exitoso! Por favor, inicia sesión.");
            clearFields(); // Limpiar campos después del registro
            // Opcional: Podrías redirigir directamente al login
            // try {
            //     App.setRoot("LoginView");
            // } catch (IOException e) {
            //     e.printStackTrace();
            // }
        } else {
            messageLabel.setText("Error al registrar el usuario. Intente de nuevo.");
        }
    }

    /**
     * Maneja la acción del botón "Sign in" (ya tienes una cuenta).
     * Ahora navega a la vista de inicio de sesión.
     */
    @FXML
    private void handleSignInButtonAction() {
        try {
            App.setRoot("LoginView"); // CAMBIO: Ahora redirige a LoginView
        } catch (IOException e) {
            System.err.println("Error al cargar la vista de Login: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Limpia los campos de texto del formulario de registro.
     */
    private void clearFields() {
        usernameField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
    }
}
