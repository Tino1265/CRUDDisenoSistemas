/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.crud;

import java.sql.SQLException;
import java.util.ArrayList;

/**
 *
 * @author NEW OWNER
 */
public interface Controller<T> {
    ArrayList<T> GetAll() throws SQLException;
    void crearPersona(String n, String dFull, String t);
    void borrarPersona(int id);
    void ActualizarPersona(int id,String nuevoNombre,String nuevaDirs, String nuevosTels);
}
