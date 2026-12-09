
package com.ispc.smartbooking.api;

public class ReservaRequest {

    private int sala;
    private String fecha_inicio;
    private String fecha_fin;
    private String motivo;

    public ReservaRequest(int sala, String fecha_inicio, String fecha_fin, String motivo) {
        this.sala = sala;
        this.fecha_inicio = fecha_inicio;
        this.fecha_fin = fecha_fin;
        this.motivo = motivo;
    }
}
