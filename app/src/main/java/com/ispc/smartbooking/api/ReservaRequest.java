
package com.ispc.smartbooking.api;

public class ReservaRequest {

    private int sala;
    private String fecha_inicio;
    private String fecha_fin;

    public ReservaRequest(int sala, String fecha_inicio, String fecha_fin) {
        this.sala = sala;
        this.fecha_inicio = fecha_inicio;
        this.fecha_fin = fecha_fin;
    }
}
