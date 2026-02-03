/*et
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cruddisenosistemas;
import java.util.ArrayList;
/**
 *
 * @author NEW OWNER
 */
public class Personas {
    private int id;
    private String nombre;
    private String direccion;
    private ArrayList<String> telefono = new ArrayList<>();
    public Personas(){}
    public Personas(int id, String nombre, String direccion, ArrayList<String> telefono) {
        this.id = id;
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
    }
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDireccion() { return direccion; }
    public String getTelefono() { 
        if(this.telefono== null||this.telefono.isEmpty()){
            return "";
        }
        return String.join("\n", this.telefono);
    }
    public void setId(int id) {this.id = id;}
    public void setNombre(String nombre){this.nombre = nombre;}
    public void setDireccion(String direccion){this.direccion=direccion;}
    public void setTelefono(ArrayList<String> tel){
        this.telefono.clear();
        this.telefono.addAll(tel);
    }
    @Override
    public String toString(){
        return "ID: " + this.id + " | Nombre: " + this.nombre+ "| Direccion: "+this.direccion;
    }
}
