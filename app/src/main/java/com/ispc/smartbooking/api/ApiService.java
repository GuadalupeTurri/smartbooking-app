
package com.ispc.smartbooking.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {

    @POST("api/usuarios/registro/")
    Call<RegistroResponse> registrarUsuario(
            @Body RegistroRequest registro
    );

    @POST("api/usuarios/login/")
    Call<LoginResponse> iniciarSesion(
            @Body LoginRequest login
    );
}

