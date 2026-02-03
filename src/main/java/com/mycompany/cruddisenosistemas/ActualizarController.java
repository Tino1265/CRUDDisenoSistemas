/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cruddisenosistemas;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ActualizarController {
    // Aquí irá tu lógica de actualización
    private String name;
    private String direction;
    private int id;
    private String telefonos;
    @FXML
        private TextField txtNombre;

        @FXML
        private TextField txtDireccion;

        @FXML
        private TextField txtTelefonos;
    private static final String URL = "jdbc:mariadb://localhost:3308/agenda";
    private static final String USER = "usuario1";
    private static final String PASSWORD = "superpassword";
    public ActualizarController(){}
    public ActualizarController(int x){
        this.id = x;
    }
    @FXML
    public void initialize() {
        // Código inicial
        System.out.print("hola");
    }
    @FXML 
    public void leerDatos () throws IOException, ClassNotFoundException, SQLException{
        
        Statement stmt = null;
        ResultSet rs = null;
        String nombre = txtNombre.getText();
        String direccion = txtDireccion.getText();
        String listaTelsRaw = txtTelefonos.getText();
        this.name = nombre;
        this.direction = direccion;
        this.telefonos = listaTelsRaw;
        // 1. Usa la variable con '?' en lugar de concatenar
        String sql = "UPDATE personas SET nombre = ?, direccion = ? WHERE id = ?";

        String updatePersona = "UPDATE personas SET nombre = ?, direccion = ? WHERE id = ?";
    String deleteTelefonos = "DELETE FROM telefonos WHERE personaid = ?";
    String insertTelefono = "INSERT INTO telefonos (personaid, telefono) VALUES (?, ?)";
    String rawTelefonos;
    try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
        conn.setAutoCommit(false); // Iniciamos una transacción por seguridad

        try {
            // 1. Actualizar datos básicos de la persona
            PreparedStatement psP = conn.prepareStatement(updatePersona);
            psP.setString(1, txtNombre.getText());
            psP.setString(2, txtDireccion.getText());
            psP.setInt(3, this.id); // El ID que recibiste del PrimaryController
            psP.executeUpdate();

            // 2. Borrar todos los teléfonos actuales de esta persona
            PreparedStatement psD = conn.prepareStatement(deleteTelefonos);
            psD.setInt(1, this.id);
            psD.executeUpdate();

            // 3. Procesar el texto de los teléfonos y reinsertar
            rawTelefonos = txtTelefonos.getText();
            if (rawTelefonos != null && !rawTelefonos.trim().isEmpty()) {
                // Separamos por coma y quitamos espacios en blanco
                String[] arrayTels = rawTelefonos.split(",");
                PreparedStatement psI = conn.prepareStatement(insertTelefono);
                
                for (String tel : arrayTels) {
                    psI.setInt(1, this.id);
                    psI.setString(2, tel.trim()); // .trim() quita espacios accidentales
                    psI.executeUpdate();
                }
            }

            conn.commit(); // Si todo salió bien, guardamos cambios en la BD
            System.out.println("Persona y teléfonos actualizados.");
            
            // Cerrar la ventana modal
            ((Stage) txtNombre.getScene().getWindow()).close();

        } catch (SQLException e) {
            conn.rollback(); // Si algo falla, deshacemos todo para no dejar datos corruptos
            e.printStackTrace();
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    }
    public void setPersona(Personas p) {
        this.id = p.getId();
        txtNombre.setText(p.getNombre());
        txtDireccion.setText(p.getDireccion());
        
        // Convertir la lista de teléfonos a una cadena separada por comas
        if (p.getTelefono() != null) {
            txtTelefonos.setText(String.join(",", p.getTelefono()));
        }
    }
}