

package com.ispc.smartbooking.api;

import android.content.Context;
import android.content.SharedPreferences;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static final String BASE_URL =
            "https://smartbooking-backend-production.up.railway.app/";

    private static Retrofit retrofit;

    public static Retrofit getClient(Context context) {

        if (retrofit == null) {

            OkHttpClient cliente = new OkHttpClient.Builder()
                    .addInterceptor(chain -> {

                        Request original = chain.request();
                        String ruta = original.url().encodedPath();

                        // Estas solicitudes no deben enviar el token anterior.
                        boolean requiereTokenAutomatico =
                                !ruta.equals("/api/usuarios/login/")
                                        && !ruta.equals("/api/usuarios/registro/")
                                        && !ruta.equals("/api/usuarios/token/refresh/");

                        Request.Builder request = original.newBuilder();

                        // No reemplazar un Authorization enviado explícitamente.
                        if (requiereTokenAutomatico
                                && original.header("Authorization") == null) {

                            SharedPreferences preferencias =
                                    context.getApplicationContext()
                                            .getSharedPreferences(
                                                    "SmartBooking",
                                                    Context.MODE_PRIVATE
                                            );

                            String token = preferencias.getString(
                                    "access_token",
                                    null
                            );

                            if (token != null && !token.isEmpty()) {
                                request.header(
                                        "Authorization",
                                        "Bearer " + token
                                );
                            }
                        }

                        return chain.proceed(request.build());
                    })
                    .authenticator(new TokenAuthenticator(context))
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(cliente)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofit;
    }
}
