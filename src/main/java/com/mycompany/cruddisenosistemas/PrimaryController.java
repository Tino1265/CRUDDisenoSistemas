
package com.mycompany.cruddisenosistemas;
import java.sql.*;
import java.io.IOException;
import javafx.fxml.FXML;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.scene.control.TableView;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.fxml.FXMLLoader;     
import javafx.scene.Parent;        
import javafx.scene.Scene;        
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.stage.Modality;
public class PrimaryController {
    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtDireccion;

    @FXML
    private TextField txtTelefonos;
    @FXML private TableView<Personas> tablaid;
    @FXML
    private TableColumn<Personas, Void> colAcciones;
    @FXML private TableColumn<Personas, String> colId;
    @FXML private TableColumn<Personas, String> colNombre;
    @FXML private TableColumn<Personas, String> colDireccion;
    @FXML private TableColumn<Personas, String> colTelefonos;
    @FXML
    private  ObservableList<Personas> listaObservable = FXCollections.observableArrayList();
    private static final String URL = "jdbc:mariadb://localhost:3308/agenda";
    private static final String USER = "usuario1";
    private static final String PASSWORD = "superpassword";
    private static final ArrayList<Personas> personas = new ArrayList<>();
    @FXML
    public void initialize() throws IOException {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        colTelefonos.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        configurarColumnaAcciones();
        tablaid.setItems(listaObservable);
        switchToSecondary();
    }
    @FXML
    private void configurarColumnaAcciones() throws IOException{
    colAcciones.setCellFactory(param -> new TableCell<>() {
        private final Button btnBorrar = new Button("Borrar");
        private final Button btnEditar = new Button("Editar");
        private final HBox pane = new HBox(btnEditar, btnBorrar);
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        {
            pane.setSpacing(10);
            btnBorrar.setStyle("-fx-background-color: #ff4444; -fx-text-fill: white; -fx-cursor: hand;");
            btnEditar.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-cursor: hand;");

            btnBorrar.setOnAction(event -> {
                try {
                    Class.forName("org.mariadb.jdbc.Driver");
                    System.out.println("Conectando a la base de datos...");
                    conn = DriverManager.getConnection(URL, USER, PASSWORD);

                    System.out.println("\n=== LISTADO DE PERSONAS ===");
                    stmt = conn.createStatement();
                    Personas persona = getTableView().getItems().get(getIndex());
                    rs = stmt.executeQuery("delete from telefonos where personaid="+persona.getId());
                    stmt = conn.createStatement();
                    rs = stmt.executeQuery("delete from personas where id="+persona.getId());
                    switchToSecondary();
                } catch (ClassNotFoundException ex) {
                    Logger.getLogger(PrimaryController.class.getName()).log(Level.SEVERE, null, ex);
                } catch (SQLException ex) {
                    Logger.getLogger(PrimaryController.class.getName()).log(Level.SEVERE, null, ex);
                } catch (IOException ex) {
                    Logger.getLogger(PrimaryController.class.getName()).log(Level.SEVERE, null, ex);
                }
                
            });
            btnEditar.setOnAction(event -> {
    Personas personaSeleccionada = getTableView().getItems().get(getIndex());
    
    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("actualizar.fxml"));
        Parent root = loader.load();
        ActualizarController controller = loader.getController();

        controller.setPersona(personaSeleccionada);

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setTitle("Editar Persona: " + personaSeleccionada.getNombre());
        stage.showAndWait(); 

        switchToSecondary(); 

    } catch (IOException ex) {
        ex.printStackTrace();
    }
});
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            if (empty) {
                setGraphic(null);
            } else {
                setGraphic(pane);
            }
        }
    });
}
    @FXML
    public  void switchToSecondary() throws IOException {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        personas.clear();
        try {
            Class.forName("org.mariadb.jdbc.Driver");

            System.out.println("Conectando a la base de datos...");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println("\n=== LISTADO DE PERSONAS ===");
            stmt = conn.createStatement();
            rs = stmt.executeQuery("SELECT * FROM Personas");
            
            while (rs.next()) {
                Personas x = new Personas(); 
                ArrayList<String> tels = new ArrayList<>();
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String direccion = rs.getString("direccion");
                x.setId(id);
                x.setNombre(nombre);
                x.setDireccion(direccion);
                
                System.out.println("  Teléfonos:");
                Statement stmtTelefonos = conn.createStatement();
                ResultSet rsTelefonos = stmtTelefonos.executeQuery(
                    "SELECT telefono FROM Telefonos WHERE personaId = " + id);
                tels.clear();
                while (rsTelefonos.next()) {
                    String tel = rsTelefonos.getString("telefono");
                    tels.add(tel);
                }
                x.setTelefono(tels);
                personas.add(x);
                rsTelefonos.close();
                stmtTelefonos.close();
            }

        } catch (SQLException se) {
            se.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException se) {
                se.printStackTrace();
            }
        }
        System.out.println("\nConexión cerrada. Programa terminado.");
        listaObservable.setAll(personas);
    }
    @FXML
private void abrirVentanaEmergente() {
    try {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("emergente.fxml"));
        Parent root = fxmlLoader.load();
        
        Stage stage = new Stage();
        stage.setTitle("Nueva Persona");
        stage.setScene(new Scene(root));
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(tablaid.getScene().getWindow());

        // CAMBIO CLAVE: Usar showAndWait() en lugar de show()
        stage.showAndWait(); 

        // Esta línea se ejecutará JUSTO DESPUÉS de que cierres la ventana modal
        switchToSecondary(); // Recarga los datos de la BD a la tabla
        
    } catch (IOException e) {
        e.printStackTrace();
    }
}
    @FXML
private void abrirVentanaUpdate() {
    Personas seleccionada = tablaid.getSelectionModel().getSelectedItem();

    if (seleccionada == null) {
        System.out.println("Error: Selecciona una persona de la tabla primero.");
        return;
    }

    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("actualizar.fxml"));
        Parent root = loader.load(); 
        ActualizarController controller = loader.getController();
        
        controller.setPersona(seleccionada);

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.initModality(Modality.WINDOW_MODAL);
        stage.show();

    } catch (IOException e) {
        e.printStackTrace();
    }
}
}
