
package com.ispc.smartbooking.api;

import com.google.gson.annotations.SerializedName;

public class AdminUsuarioRequest {

    private String rol;

    @SerializedName("is_active")
    private Boolean activo;

    public AdminUsuarioRequest(String rol, Boolean activo) {
        this.rol = rol;
        this.activo = activo;
    }
}
