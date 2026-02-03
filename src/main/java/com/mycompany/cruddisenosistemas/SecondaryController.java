package com.mycompany.cruddisenosistemas;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class SecondaryController {
    private static final String URL = "jdbc:mariadb://localhost:3308/agenda";
    private static final String USER = "usuario1";
    private static final String PASSWORD = "superpassword";
    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtDireccion;

    @FXML
    private TextField txtTelefonos;
    @FXML
public void guardarPersona() throws IOException {
    String nombre = txtNombre.getText();
    String direccion = txtDireccion.getText();
    String listaTelsRaw = txtTelefonos.getText();
    
    if (!nombre.isEmpty() && !direccion.isEmpty() && !listaTelsRaw.isEmpty()) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            
            // 1. INSERTAR PERSONA y obtener el ID generado automáticamente
            String sqlPersona = "INSERT INTO PERSONAS (nombre, direccion) VALUES (?, ?)";
            var psPersona = conn.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS);
            psPersona.setString(1, nombre);
            psPersona.setString(2, direccion);
            psPersona.executeUpdate();

            var rs = psPersona.getGeneratedKeys();
            int idPersona = -1;
            if (rs.next()) {
                idPersona = rs.getInt(1); // Este es el ID de la persona creada
            }

            
            if (idPersona != -1) {
                
                String[] arrayTels = listaTelsRaw.split(",");
                
                String sqlTel = "INSERT INTO TELEFONOS (personaid, telefono) VALUES (?, ?)";
                var psTel = conn.prepareStatement(sqlTel);

                for (String tel : arrayTels) {
                    psTel.setInt(1, idPersona);
                    psTel.setString(2, tel.trim()); 
                    psTel.executeUpdate();
                }
            }
            
            System.out.println("Persona y teléfonos guardados con éxito.");
            
            PrimaryController nuevo = new PrimaryController();
            nuevo.switchToSecondary();
            ((javafx.stage.Stage) txtNombre.getScene().getWindow()).close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
    
}
