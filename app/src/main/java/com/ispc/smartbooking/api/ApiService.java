
package com.ispc.smartbooking.api;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PATCH;
import retrofit2.http.DELETE;
import retrofit2.http.Path;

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

    @PATCH("api/reservas/{id}/")
    Call<ReservaResponse> actualizarReserva(
            @Header("Authorization") String token,
            @Path("id") int id,
            @Body ReservaRequest reserva
    );

    @DELETE("api/reservas/{id}/")
    Call<Void> cancelarReserva(
            @Header("Authorization") String token,
            @Path("id") int id
    );

    @GET("api/usuarios/perfil/")
    Call<PerfilResponse> obtenerPerfil(
            @Header("Authorization") String token
    );

    @GET("api/usuarios/admin/usuarios/")
    Call<List<AdminUsuarioResponse>> obtenerUsuariosAdmin(
            @Header("Authorization") String token
    );

    @PATCH("api/usuarios/admin/usuarios/{id}/")
    Call<AdminUsuarioResponse> actualizarUsuarioAdmin(
            @Header("Authorization") String token,
            @Path("id") int id,
            @Body AdminUsuarioRequest datos
    );


    @POST("api/usuarios/token/refresh/")
    Call<RefreshResponse> renovarToken(
            @Body RefreshRequest refresh
    );

    @POST("api/usuarios/logout/")
    Call<Void> cerrarSesion(
            @Header("Authorization") String token,
            @Body RefreshRequest refresh
    );

}
