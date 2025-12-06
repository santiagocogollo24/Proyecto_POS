/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author trynd
 */
public class Client {
        private int idCliente;
    private String Nombre;
    private String apPaterno; // Apellido Paterno
    private String apMaterno; // Apellido Materno

    /**
     * Constructor vacío.
     */
    public Client() {
    }

    /**
     * Constructor para crear un nuevo cliente (sin idCliente, ya que la BD lo generaría).
     * @param Nombre Nombre del cliente.
     * @param apPaterno Apellido paterno del cliente.
     * @param apMaterno Apellido materno del cliente.
     */
    public Client(String Nombre, String apPaterno, String apMaterno) {
        this.Nombre = Nombre;
        this.apPaterno = apPaterno;
        this.apMaterno = apMaterno;
    }

    /**
     * Constructor para recuperar un cliente de la base de datos (con idCliente).
     * @param idCliente ID único del cliente.
     * @param Nombre Nombre del cliente.
     * @param apPaterno Apellido paterno del cliente.
     * @param apMaterno Apellido materno del cliente.
     */
    public Client(int idCliente, String Nombre, String apPaterno, String apMaterno) {
        this.idCliente = idCliente;
        this.Nombre = Nombre;
        this.apPaterno = apPaterno;
        this.apMaterno = apMaterno;
    }

    // --- Getters y Setters ---

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombre() {
        return Nombre;
    }

    public void setNombre(String Nombre) {
        this.Nombre = Nombre;
    }

    public String getApPaterno() {
        return apPaterno;
    }

    public void setApPaterno(String apPaterno) {
        this.apPaterno = apPaterno;
    }

    public String getApMaterno() {
        return apMaterno;
    }

    public void setApMaterno(String apMaterno) {
        this.apMaterno = apMaterno;
    }

    @Override
    public String toString() {
        return "Client{" +
               "idCliente=" + idCliente +
               ", Nombre='" + Nombre + '\'' +
               ", apPaterno='" + apPaterno + '\'' +
               ", apMaterno='" + apMaterno + '\'' +
               '}';
    }
}
