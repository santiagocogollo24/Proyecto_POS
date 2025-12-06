package model;

public class User {
    private int idUsuario; // Cambiado de 'id' a 'idUsuario'
    private String ingresoUser; // Cambiado de 'username' a 'ingresoUser'
    private String ingresoPass; // Cambiado de 'password' a 'ingresoPass' // NOTA: En una aplicación real, las contraseñas se deben hashear.

    public User() {
    }

    public User(String ingresoUser, String ingresoPass) {
        this.ingresoUser = ingresoUser;
        this.ingresoPass = ingresoPass;
    }

    public User(int idUsuario, String ingresoUser, String ingresoPass) {
        this.idUsuario = idUsuario;
        this.ingresoUser = ingresoUser;
        this.ingresoPass = ingresoPass;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getIngresoUser() {
        return ingresoUser;
    }

    public void setIngresoUser(String ingresoUser) {
        this.ingresoUser = ingresoUser;
    }

    public String getIngresoPass() {
        return ingresoPass;
    }

    public void setIngresoPass(String ingresoPass) {
        this.ingresoPass = ingresoPass;
    }

    @Override
    public String toString() {
        return "User{" +
               "idUsuario=" + idUsuario +
               ", ingresoUser='" + ingresoUser + '\'' +
               ", ingresoPass='[PROTECTED]'" + // No imprimir la contraseña real
               '}';
    }
}
