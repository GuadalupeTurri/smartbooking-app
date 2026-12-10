
package com.ispc.smartbooking.api;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.ispc.smartbooking.LoginActivity;

import okhttp3.Authenticator;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.Route;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import okhttp3.MediaType;

import java.io.IOException;

public class TokenAuthenticator implements Authenticator {

    private final Context context;

    public TokenAuthenticator(Context context) {
        this.context = context.getApplicationContext();
    }

    @Override
    public Request authenticate(Route route, Response response) throws IOException {

        String ruta = response.request().url().encodedPath();

        if (ruta.equals("/api/usuarios/login/")
                || ruta.equals("/api/usuarios/registro/")
                || ruta.equals("/api/usuarios/token/refresh/")
                || ruta.equals("/api/usuarios/logout/")) {
            return null;
        }

        if (responseCount(response) >= 2) {
            cerrarSesionLocal();
            return null;
        }

        SharedPreferences preferencias =
                context.getSharedPreferences("SmartBooking", Context.MODE_PRIVATE);

        String tokenUsado = response.request().header("Authorization");

        if (tokenUsado != null && tokenUsado.startsWith("Bearer ")) {
            tokenUsado = tokenUsado.substring(7);
        }

        String accessActual = preferencias.getString("access_token", null);

        // Si otra solicitud ya renovó el token, utilizar el nuevo.
        if (accessActual != null
                && !accessActual.isEmpty()
                && !accessActual.equals(tokenUsado)) {

            return response.request().newBuilder()
                    .header("Authorization", "Bearer " + accessActual)
                    .build();
        }

        String refreshToken = preferencias.getString("refresh_token", null);

        if (refreshToken == null || refreshToken.isEmpty()) {
            cerrarSesionLocal();
            return null;
        }

        MediaType JSON = MediaType.parse("application/json; charset=utf-8");

        String json = new Gson().toJson(new RefreshRequest(refreshToken));

        RequestBody body = RequestBody.create(JSON, json);

        Request solicitud = new Request.Builder()
                .url("https://smartbooking-backend-production.up.railway.app/api/usuarios/token/refresh/")
                .post(body)
                .build();

        OkHttpClient cliente = new OkHttpClient();

        try (Response respuesta = cliente.newCall(solicitud).execute()) {

            if (!respuesta.isSuccessful() || respuesta.body() == null) {

                if (respuesta.code() == 400 || respuesta.code() == 401) {
                    cerrarSesionLocal();
                }

                return null;
            }

            RefreshResponse datos = new Gson().fromJson(
                    respuesta.body().string(),
                    RefreshResponse.class
            );

            if (datos == null
                    || datos.getAccess() == null
                    || datos.getAccess().isEmpty()
                    || datos.getRefresh() == null
                    || datos.getRefresh().isEmpty()) {

                cerrarSesionLocal();
                return null;
            }

            // Guardar ambos tokens porque el backend renueva también el refresh.
            preferencias.edit()
                    .putString("access_token", datos.getAccess())
                    .putString("refresh_token", datos.getRefresh())
                    .apply();

            return response.request().newBuilder()
                    .header("Authorization", "Bearer " + datos.getAccess())
                    .build();
        }
    }

    private void cerrarSesionLocal() {

        SharedPreferences preferencias =
                context.getSharedPreferences("SmartBooking", Context.MODE_PRIVATE);

        preferencias.edit()
                .remove("access_token")
                .remove("refresh_token")
                .apply();

        Intent intent = new Intent(context, LoginActivity.class);
        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        context.startActivity(intent);
    }

    private int responseCount(Response response) {

        int count = 1;

        while ((response = response.priorResponse()) != null) {
            count++;
        }

        return count;
    }
}
