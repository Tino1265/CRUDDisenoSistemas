/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.crud;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*; // Esto importa assertTrue, assertEquals, etc.
import java.sql.*;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
/**
 *
 * @author NEW OWNER
 */
public class DBTest {
    private Connection con;
    @BeforeEach
    public void setUp() throws SQLException {
        ConnectionDB k = new ConnectionDB();
        con = k.conectarDB();
    }
    @Test
    public void testInsertarPersonaYVinculo() throws SQLException {
        crearPersona("Test JUnit","Alvaro Obregon","68653350509");
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM personas WHERE nombre = 'Test JUnit'");
        
        assertTrue(rs.next(), "La persona debería existir en la base de datos");
        assertEquals("Test JUnit", rs.getString("nombre"));
    }
    @Test
    public void testObtenerPersonas() throws SQLException {
        crearPersona("Test JUnit","Alvaro Obregon","68653350509");
        crearPersona("Test JUnit","Alvaro Obregon","68653350509");
        ArrayList<Persona> k = GetAll();
        assertEquals(2,k.size());
    }
    @Test
    public void testActualizar() throws SQLException{
        crearPersona("Andres","Alvaro Obregon","68653350509");
        ArrayList<Persona> arr = GetAll();
        ActualizarPersona(arr.get(0).getId(),"Test JUnit","independencia","6864536798");
        Statement k = con.createStatement();
        ResultSet res = k.executeQuery("select * from personas where nombre = 'Test JUnit'");
        assertTrue(res.next(),"La persona deberia llamarse Test JUnit");
        assertEquals("Test JUnit",res.getString("nombre"));
    } 
    @Test
    public void testBorrar() throws SQLException {
        crearPersona("Andres","Alvaro Obregon","68653350509");
        ArrayList<Persona> arr = GetAll();
        borrarPersona(arr.get(0).getId());
        arr = GetAll();
        assertTrue(arr.isEmpty(),"no deberia haber ninguna persona");
    }
    @AfterEach
    public void tearDown() throws SQLException {
        // Limpiar los datos de prueba para dejar la DB como estaba
        Statement stmt = con.createStatement();
        ResultSet g = stmt.executeQuery("select * from personas where nombre = 'Test JUnit';");
        while(g.next()){
            int j = g.getInt("id");
            Statement l = con.createStatement();
            l.executeUpdate("delete from tiene_una where idPersona ="+j+";");
            Statement k = con.createStatement();
            k.executeUpdate("delete from telefonos where personaid="+j+";");
        }
        stmt.executeUpdate("DELETE FROM personas WHERE nombre = 'Test JUnit'");
        con.close();
    }
    public static void crearPersona(String n, String dFull, String t){
        
        ConnectionDB k= new ConnectionDB();
        Connection j = k.conectarDB();
        Statement stmt = null;
        ResultSet rs = null;
        
        String sqlPersona = "INSERT INTO personas (nombre) VALUES (?)";
        String sqlInsertTel = "INSERT INTO telefonos (personaid,telefono) VALUES (?, ?)";
        String sqlGetDir = "SELECT id FROM direcciones WHERE direccion = ?";
        String sqlRelacion = "INSERT INTO tiene_una (idPersona, idDireccion) VALUES (?, ?)";
        
        try{
        PreparedStatement psPersona = j.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS);
        psPersona.setString(1, n);
        psPersona.executeUpdate();

        ResultSet rsPersona = psPersona.getGeneratedKeys();
        int idPersona = -1;
        if (rsPersona.next()) {
            idPersona = rsPersona.getInt(1);
        }

        String[] direcciones = dFull.split(",");

        for (String direccionIndividual : direcciones) {
            String dirLimpia = direccionIndividual.trim(); 
            
            if (dirLimpia.isEmpty()) continue; 

            PreparedStatement psDir = j.prepareStatement(sqlGetDir);
            psDir.setString(1, dirLimpia);
            ResultSet rsDir = psDir.executeQuery();
            
            if (rsDir.next()) {
                int idDireccion = rsDir.getInt("id");

                PreparedStatement psRel = j.prepareStatement(sqlRelacion);
                psRel.setInt(1, idPersona);
                psRel.setInt(2, idDireccion);
                psRel.executeUpdate();
                
                System.out.println("Vinculada dirección: " + dirLimpia);
            } else {
                    PreparedStatement adir = j.prepareStatement("INSERT INTO direcciones (direccion) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
                    adir.setString(1, dirLimpia);
                    adir.executeUpdate();

                    ResultSet rsGen = adir.getGeneratedKeys();
                    if (rsGen.next()) {
                        int idDireccion = rsGen.getInt(1); //

                        PreparedStatement psRel = j.prepareStatement(sqlRelacion);
                        psRel.setInt(1, idPersona);
                        psRel.setInt(2, idDireccion);
                        psRel.executeUpdate();
    
                        System.out.println("Dirección creada y vinculada: " + dirLimpia);
                    }
                }
            }
        String[] telefonos =t.split(",");
        for(String telInd : telefonos){
            String telLim = telInd.trim();
            if(telLim.isEmpty()) continue;
            PreparedStatement psTel = j.prepareStatement(sqlInsertTel);
            psTel.setInt(1, idPersona);
            psTel.setString(2, telLim); 
            psTel.executeUpdate();
            
        }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (j != null) j.close();
            } catch (SQLException se) {
                se.printStackTrace();
            }
        }
    }
    public static void borrarPersona(int id){
        String deleteDireccion = "delete from tiene_una where idpersona = ?";
        String deleteTelefonos = "delete from telefonos where personaid = ?";
        String deletePersona = "delete from personas where id = ?";
        PreparedStatement stnt = null;
                    ResultSet rs = null;
                    ConnectionDB j = new ConnectionDB();
                    Connection k = j.conectarDB();
                    try {
                        stnt = k.prepareStatement(deleteDireccion);
                        stnt.setInt(1, id);
                        stnt.executeUpdate();
                        PreparedStatement teldel = k.prepareStatement(deleteTelefonos);
                        teldel.setInt(1,id);
                        teldel.executeUpdate();
                        PreparedStatement perDel = k.prepareStatement(deletePersona);
                        perDel.setInt(1,id);
                        perDel.executeUpdate();
                    } catch (SQLException ex) {
                        Logger.getLogger(InterfazPrincipal.class.getName()).log(Level.SEVERE, null, ex);
                    }
    }
    public static ArrayList<Persona> GetAll() throws SQLException {
        ArrayList<Persona> personas = new ArrayList<>();
        personas.clear();
        Statement stmt = null;
        ArrayList<String> telefonos = new ArrayList<>();
        ArrayList<String> direcciones = new ArrayList<>();
        ResultSet rs = null;
        ConnectionDB j = new ConnectionDB();
        Connection k = j.conectarDB();
        try{
            stmt = k.createStatement();
            rs = stmt.executeQuery("select * from personas");
            while(rs.next()){
                direcciones.clear();
                telefonos.clear();
                Persona p = new Persona();
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                
                p.setId(id);
                p.setNombre(nombre);
                Statement stmtTelefonos = k.createStatement();
                ResultSet rsTelefonos = stmtTelefonos.executeQuery(
                    "SELECT telefono FROM Telefonos WHERE personaId = " + id);
                while(rsTelefonos.next()){
                    String tel = rsTelefonos.getString("telefono");
                    telefonos.add(tel);
                }
                Statement stmtDirecciones = k.createStatement();
                String conDir = "select direcciones.direccion from personas,direcciones,tiene_una where personas.id="+id+ "&& personas.id=tiene_una.idpersona&& direcciones.id=tiene_una.idDireccion;";
                ResultSet rsDirecciones = stmtDirecciones.executeQuery(conDir);
                while(rsDirecciones.next()){
                    String dir =rsDirecciones.getString("direccion");
                    direcciones.add(dir);
                }
                p.setDirecciones(direcciones);
                p.setTelefonos(telefonos);
                personas.add(p);
            }
            return personas;
        }catch(SQLException e){
            System.out.println("Error al conectar: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (k != null) k.close();
            } catch (SQLException se) {
                se.printStackTrace();
            }
        }
        return null;
    }
    public static void ActualizarPersona(int id,String nuevoNombre,String nuevaDirs, String nuevosTels){
        String actNombre = "update personas set nombre=? where id=?;";
        String deleteDir = "delete from tiene_una where idPersona = ?";
        String buscarDirecciones = "select id from direcciones where direccion=?";
        String sqlRelacion = "INSERT INTO tiene_una (idPersona, idDireccion) VALUES (?, ?)";
        String deleteTel  = "delete from telefonos where personaId = ?";
        String sqlInsertTel = "INSERT INTO telefonos (personaid,telefono) VALUES (?, ?)";
        ConnectionDB k = new ConnectionDB();
        Connection j = k.conectarDB();
        try {
            if(!nuevoNombre.isEmpty()){
                PreparedStatement stmn = j.prepareStatement(actNombre);
                stmn.setString(1, nuevoNombre);
                stmn.setInt(2, id);
                stmn.executeUpdate();
            }
            
            if(!nuevaDirs.isEmpty()){
            PreparedStatement h = j.prepareStatement(deleteDir);
            h.setInt(1, id);
            h.executeUpdate();
            String[] dirs = nuevaDirs.split(",");
            System.out.println(dirs);
            for(String dir: dirs){
                String dirLimpia = dir.trim();
                if(dirLimpia.isEmpty()) continue;
                
                PreparedStatement psDir = j.prepareStatement(buscarDirecciones);
                psDir.setString(1, dirLimpia);
                ResultSet rsDir = psDir.executeQuery();
                
                if (rsDir.next()) {
                int idDireccion = rsDir.getInt("id");

                PreparedStatement psRel = j.prepareStatement(sqlRelacion);
                psRel.setInt(1, id);
                psRel.setInt(2, idDireccion);
                psRel.executeUpdate();
                
                System.out.println("Vinculada dirección: " + dirLimpia);
            } else {
                    PreparedStatement adir = j.prepareStatement("INSERT INTO direcciones (direccion) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
                    adir.setString(1, dirLimpia);
                    adir.executeUpdate();

                    ResultSet rsGen = adir.getGeneratedKeys();
                    if (rsGen.next()) {
                        int idDireccion = rsGen.getInt(1); //

                        PreparedStatement psRel = j.prepareStatement(sqlRelacion);
                        psRel.setInt(1, id);
                        psRel.setInt(2, idDireccion);
                        psRel.executeUpdate();
    
                        System.out.println("Dirección creada y vinculada: " + dirLimpia);
                    }
                }
            }
            }
            if(!nuevosTels.isEmpty()){
            PreparedStatement u = j.prepareStatement(deleteTel);
            u.setInt(1, id);
            u.executeUpdate();
            String[] tels = nuevosTels.split(",");
            for(String tel : tels){
                String telLimpio = tel.trim();
                if (telLimpio.isEmpty()) continue;
                PreparedStatement psTel = j.prepareStatement(sqlInsertTel);
                psTel.setInt(1, id);
                psTel.setString(2, telLimpio); 
                psTel.executeUpdate();
            }
            }
        } catch (SQLException ex) {
            Logger.getLogger(InterfazPrincipal.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}

