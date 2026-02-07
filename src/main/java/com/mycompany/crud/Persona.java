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
public class Persona {
    private int id;
    private String nombre;
    private Direccion direcciones = new Direccion();
    private Telefonos telefonos = new Telefonos();
    public Persona(){}
    public int getId(){
        return this.id;
    }
    public void setId(int x){
        this.id = x;
    }
    public Direccion getDirecciones(){
        return this.direcciones;
    }
    public void setDirecciones(ArrayList<String> x){
        this.direcciones.setDirecciones(x);
    }
    public Telefonos getTelefonos(){
        return this.telefonos;
    }
    public void setTelefonos(ArrayList<String> x){
        this.telefonos.setTelefonos(x);
    }
    public String getNombre(){
        return this.nombre;
    }
    public void setNombre(String x){
        this.nombre = x;
    }
}
