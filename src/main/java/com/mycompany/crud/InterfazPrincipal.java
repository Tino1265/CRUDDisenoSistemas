package com.mycompany.crud;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.util.Callback;

public class InterfazPrincipal implements Initializable {
    @FXML
    private TextField nombreForm;
    @FXML
    private TextArea DomForm;
    @FXML
    private TextArea TelForm;
    @FXML
    private  TableView<Persona> tablaPersonas; // El modelo es la clase Persona

    @FXML
    private TableColumn<Persona, Integer> colId;

    @FXML
    private TableColumn<Persona, String> colNombre;

    @FXML
    private TableColumn<Persona, String> colDirecciones; 
    @FXML
    private TableColumn<Persona, Void> colAcciones;
    @FXML
    private TableColumn<Persona, String> colTelefonos;
    private CrudController cont = new CrudController();
    private static ArrayList<Persona> personas = new ArrayList<>();
    @FXML
    private void switchToSecondary() throws IOException, SQLException {
        personas.clear();
        personas.addAll(cont.GetAll());
        App.setRoot("secondary");
    }
    @FXML
    public void initialize(URL url, ResourceBundle rb)  {
        configurarBotones();
        try {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        
        colDirecciones.setCellValueFactory(new PropertyValueFactory<>("direcciones"));
        colTelefonos.setCellValueFactory(new PropertyValueFactory<>("telefonos"));
        
        cargarDatos();
        System.out.println("Initialize ejecutado con éxito");
        } catch (Exception e) {
        System.out.println("Error al inicializar: " + e.getMessage());
        e.printStackTrace();
        }
    }
    public void cargarDatos() {
        try {
            
        List<Persona> lista = cont.GetAll();
        if (lista != null) {
            ObservableList<Persona> data = FXCollections.observableArrayList(lista);
            tablaPersonas.setItems(data);
        } else {
            tablaPersonas.getItems().clear();
            System.out.println("No se encontraron registros para cargar.");
        }
    } catch (Exception e) {
        System.err.println("Error al cargar los datos: " + e.getMessage());
    }
    }
    private void configurarBotones() {
        String deleteDireccion = "delete from tiene_una where idpersona = ?";
        String deleteTelefonos = "delete from telefonos where personaid = ?";
        String deletePersona = "delete from personas where id = ?";
    Callback<TableColumn<Persona, Void>, TableCell<Persona, Void>> cellFactory = (final TableColumn<Persona, Void> param) -> {
        final TableCell<Persona, Void> cell = new TableCell<>() {
            private final Button btnEditar = new Button("Actualizar");
            private final Button btnEliminar = new Button("Eliminar");
            private final HBox pane = new HBox(btnEditar, btnEliminar);

            {
                pane.setSpacing(10);
                btnEditar.setStyle("-fx-background-color: #00bcd4; -fx-text-fill: white;");
                btnEliminar.setStyle("-fx-background-color: #ff5252; -fx-text-fill: white;");

                btnEditar.setOnAction(event -> {
                    Persona persona = getTableView().getItems().get(getIndex());
                    
                    Persona personaSeleccionada = getTableView().getItems().get(getIndex());
                    mostrarVentanaActualizar(personaSeleccionada);
                });

                btnEliminar.setOnAction(event -> {
                    Persona persona = getTableView().getItems().get(getIndex());
                    System.out.println("Eliminando ID: " + persona.getId());
                    cont.borrarPersona(persona.getId());
                    cargarDatos();
                });
            }

            @Override
            public void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(pane);
                }
            }
        };
        return cell;
    };

    colAcciones.setCellFactory(cellFactory);
}
    private void mostrarVentanaActualizar(Persona persona) {
    Dialog<ButtonType> dialog = new Dialog<>();
    dialog.setTitle("Actualizar Datos de " + persona.getNombre());
    dialog.setHeaderText("Modifica la información necesaria:");

    TextField txtNombre = new TextField(persona.getNombre());
    
    TextArea areaDirecciones = new TextArea(); 
    TextArea areaTelefonos = new TextArea();   
    
    areaDirecciones.setPrefRowCount(3);
    areaTelefonos.setPrefRowCount(3);

    GridPane grid = new GridPane();
    grid.setHgap(10);
    grid.setVgap(10);
    grid.setPadding(new Insets(20, 150, 10, 10));

    grid.add(new Label("Nombre:"), 0, 0);
    grid.add(txtNombre, 1, 0);
    grid.add(new Label("Direcciones (comas):"), 0, 1);
    grid.add(areaDirecciones, 1, 1);
    grid.add(new Label("Teléfonos (comas):"), 0, 2);
    grid.add(areaTelefonos, 1, 2);

    dialog.getDialogPane().setContent(grid);

    ButtonType btnActualizar = new ButtonType("Actualizar", ButtonBar.ButtonData.OK_DONE);
    dialog.getDialogPane().getButtonTypes().addAll(btnActualizar, ButtonType.CANCEL);

    dialog.showAndWait().ifPresent(response -> {
        if (response == btnActualizar) {
            String nuevoNombre = txtNombre.getText();
            String nuevasDirs = areaDirecciones.getText();
            String nuevosTels = areaTelefonos.getText();
            ActualizarPersona(persona.getId(),nuevoNombre,nuevasDirs,nuevosTels);
        }
    });
}
    public void crearPersona(){
        String n = nombreForm.getText();
        String dFull = DomForm.getText();
        String t = TelForm.getText();
        cont.crearPersona(n, dFull, t);
        cargarDatos();
        nombreForm.setText("");
        TelForm.setText("");
        DomForm.setText("");
    }
    public void ActualizarPersona(int id,String nuevoNombre,String nuevaDirs, String nuevosTels){
        cont.ActualizarPersona(id, nuevoNombre, nuevaDirs, nuevosTels);
        cargarDatos();
    }
}