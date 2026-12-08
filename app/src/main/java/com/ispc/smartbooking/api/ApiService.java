
package com.ispc.smartbooking.api;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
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

    @GET("api/reservas/")
    Call<List<ReservaResponse>> obtenerReservas(
            @Header("Authorization") String token
    );

    @GET("api/salas/")
    Call<List<SalaResponse>> obtenerSalas(
            @Header("Authorization") String token
    );

    @POST("api/reservas/")
    Call<ReservaResponse> crearReserva(
            @Header("Authorization") String token,
            @Body ReservaRequest reserva
    );

    @GET("api/usuarios/perfil/")
    Call<PerfilResponse> obtenerPerfil(
            @Header("Authorization") String token
    );

    @GET("api/usuarios/admin/usuarios/")
    Call<List<AdminUsuarioResponse>> obtenerUsuariosAdmin(
            @Header("Authorization") String token
    );
}
