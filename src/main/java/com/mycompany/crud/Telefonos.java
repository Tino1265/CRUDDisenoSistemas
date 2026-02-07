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
public class Telefonos {
    private int id;
    private ArrayList<String> telefonos = new ArrayList<>();
    public Telefonos(){}
    public ArrayList<String> getTelefonos(){
        return this.telefonos;
    }
    public void setTelefonos(ArrayList<String> x){
        this.telefonos.clear();
        this.telefonos.addAll(x);
    }
    public int getId(){
        return this.id;
    }   
    public void setId(int x){
        this.id = x;
    }
    
    @Override
    public String toString(){
        return String.join(",\n", this.telefonos);
    }
}
