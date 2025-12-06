package com.mycompany.posfx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;


public class App extends Application {

    private static Scene scene;

    
    @Override
    public void start(Stage stage) throws IOException {
        // Inicialmente carga la vista de login
        scene = new Scene(loadFXML("LoginView"), 640, 480); // Carga LoginView.fxml
        stage.setScene(scene);
        stage.setTitle("POS FX - Inicio de Sesión"); // Título de la ventana
        stage.show();
    }

 
    public static void setRoot(String fxml) throws IOException { // ¡IMPORTANTE: DEBE SER PUBLIC!
        scene.setRoot(loadFXML(fxml));
    }

   
    private static Parent loadFXML(String fxml) throws IOException {
   
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

  
    public static void main(String[] args) {
        launch();
    }
}