/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.posfx;

import util.DatabaseConnection;
import java.sql.Connection;

/**
 * Clase de prueba para verificar la conexión a la base de datos.
 */
public class TestDBConnection {

    public static void main(String[] args) {
        System.out.println("Intentando conectar a la base de datos...");
        Connection conn = DatabaseConnection.getConnection();

        if (conn != null) {
            System.out.println("¡Conexión exitosa a la base de datos 'dbpos'!");
            DatabaseConnection.closeConnection();
        } else {
            System.err.println("Falló la conexión a la base de datos.");
            System.err.println("Posibles causas:");
            System.err.println("1. MySQL Server no está corriendo.");
            System.err.println("2. Credenciales (usuario/contraseña) incorrectas en DatabaseConfig.java.");
            System.err.println("3. La base de datos 'dbpos' no existe.");
            System.err.println("4. Problemas con el controlador JDBC (revisa tu pom.xml).");
        }
    }
}
