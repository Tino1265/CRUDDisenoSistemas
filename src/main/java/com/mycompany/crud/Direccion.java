/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.crud;

import java.util.ArrayList;

/**
 *
 * @author NEW OWNER
 */
public class Direccion {
    private int idPersona;
    private ArrayList<String> direcciones = new ArrayList<>();
    public Direccion(){}
    public ArrayList<String> getDirecciones(){
        return this.direcciones;
    }
    public void setDirecciones(ArrayList<String> x){
        this.direcciones.clear();
        this.direcciones.addAll(x);
    }
    public int getId(){
        return this.idPersona;
    }
    public void setId(int x){
        this.idPersona = x;
    }
    @Override
    public String toString(){
        return String.join(",\n", this.direcciones);
    }
}
