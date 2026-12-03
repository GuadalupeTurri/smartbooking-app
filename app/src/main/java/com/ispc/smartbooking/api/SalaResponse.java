
package com.ispc.smartbooking.api;

public class SalaResponse {

    private int id;
    private String nombre;
    private String descripcion;
    private int capacidad;
    private boolean activa;

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public boolean isActiva() {
        return activa;
    }
}
