
package com.ispc.smartbooking.api;

import com.google.gson.annotations.SerializedName;

public class AdminUsuarioResponse {

    private int id;
    private String username;
    private String email;

    @SerializedName("first_name")
    private String firstName;

    @SerializedName("last_name")
    private String lastName;

    private String rol;

    @SerializedName("is_active")
    private boolean activo;

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }
}

