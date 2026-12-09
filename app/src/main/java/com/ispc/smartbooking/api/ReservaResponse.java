
package com.ispc.smartbooking.api;

public class ReservaResponse {

    private int id;
    private int usuario;
    private int sala;
    private String fecha_inicio;
    private String fecha_fin;
    private String estado;
    private String creada;
    private String motivo;

    public int getId() {
        return id;
    }

    public int getUsuario() {
        return usuario;
    }

    public int getSala() {
        return sala;
    }

    public String getFecha_inicio() {
        return fecha_inicio;
    }

    public String getFecha_fin() {
        return fecha_fin;
    }

    public String getEstado() {
        return estado;
    }

    public String getCreada() {
        return creada;
    }

    public String getMotivo() {
        return motivo;
    }
}
