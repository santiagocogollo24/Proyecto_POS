// src/main/java/module-info.java
module com.mycompany.posfx { // Este es el nombre de tu módulo
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql; // Permite el acceso a las clases de JDBC
    requires java.base;

    // Abre el paquete principal para que JavaFX pueda acceder a sus recursos y clases
    opens com.mycompany.posfx to javafx.fxml;

    // Abre el paquete de controladores para que JavaFX pueda acceder a ellos vía FXML
    // y para que el propio módulo pueda referenciarlos (ej. en App.java)
    opens controller;

    // Abre el paquete 'config' para que sea accesible dentro de este mismo módulo
    opens config;

    // Abre el paquete 'util' para que sea accesible por JavaFX y este mismo módulo
    opens util;

    // Abre el paquete 'model' para que JavaFX (ej. FXML si usara modelos directamente)
    // y para el acceso interno del módulo (ej. DAOs)
    opens model;

    // Abre el paquete 'dao' para que los controladores y otras partes del módulo puedan usarlos
    opens dao;

    // Exporta los paquetes que otras partes de la aplicación (o módulos externos) necesitarán usar.
    // Aunque en tu caso actual no tienes otros módulos, es buena práctica exportar
    // las APIs públicas de tu módulo.
    exports com.mycompany.posfx;
    exports util;
    exports config;
    exports model;
    exports dao;
    exports controller;
}
