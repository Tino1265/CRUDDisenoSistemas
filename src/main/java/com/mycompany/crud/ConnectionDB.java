/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.crud;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author NEW OWNER
 */
public class ConnectionDB {
    private static final String URL = "jdbc:mariadb://localhost:3308/agenda";
    private static final String USER = "usuario1";
    private static final String PASSWORD = "superpassword";
    public ConnectionDB(){}
    public Connection conectarDB(){
        Connection cn = null;
        try{
            String url = "org.mariadb.jdbc.Driver";
            cn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Conectado Correctamente");
        }catch(SQLException e){
            System.out.println("Error al conectar: " + e.getMessage());
        }
        return cn;
    }
}
