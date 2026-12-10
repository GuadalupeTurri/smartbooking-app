
package com.ispc.smartbooking;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.ispc.smartbooking.api.ApiClient;
import com.ispc.smartbooking.api.ApiService;
import com.ispc.smartbooking.api.PerfilResponse;
import com.ispc.smartbooking.api.RefreshRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private SharedPreferences preferencias;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        preferencias = getSharedPreferences("SmartBooking", MODE_PRIVATE);

        Button btnMisReservas = findViewById(R.id.btnMisReservas);
        Button btnReservarSala = findViewById(R.id.btnReservarSala);
        Button btnPerfil = findViewById(R.id.btnPerfil);
        Button btnContacto = findViewById(R.id.btnContacto);
        Button btnSalaMultimedia = findViewById(R.id.btnSalaMultimedia);
        Button btnAdministrarUsuarios = findViewById(R.id.btnAdministrarUsuarios);
        Button btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        btnMisReservas.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ReservasActivity.class)));

        btnReservarSala.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, NuevaReservaActivity.class)));

        btnPerfil.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, PerfilActivity.class)));

        btnContacto.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ContactoActivity.class)));

        btnSalaMultimedia.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SalaMultimediaActivity.class)));

        btnAdministrarUsuarios.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, UsuariosActivity.class)));

        btnCerrarSesion.setOnClickListener(v -> cerrarSesion(btnCerrarSesion));

        cargarRolUsuario(btnAdministrarUsuarios);
    }

    private void cargarRolUsuario(Button btnAdministrarUsuarios) {

        String token = preferencias.getString("access_token", null);

        if (token == null || token.isEmpty()) {
            btnAdministrarUsuarios.setVisibility(View.GONE);
            return;
        }

        btnAdministrarUsuarios.setVisibility(View.GONE);

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);

        apiService.obtenerPerfil("Bearer " + token)
                .enqueue(new Callback<PerfilResponse>() {

                    @Override
                    public void onResponse(
                            Call<PerfilResponse> call,
                            Response<PerfilResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            String rol = response.body().getRol();

                            if (rol != null && rol.equalsIgnoreCase("ADMIN")) {
                                btnAdministrarUsuarios.setVisibility(View.VISIBLE);
                            } else {
                                btnAdministrarUsuarios.setVisibility(View.GONE);
                            }
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<PerfilResponse> call,
                            Throwable t) {

                        Toast.makeText(
                                MainActivity.this,
                                "No se pudo verificar el rol del usuario.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }

    private void cerrarSesion(Button btnCerrarSesion) {

        String accessToken = preferencias.getString("access_token", null);
        String refreshToken = preferencias.getString("refresh_token", null);

        if (accessToken == null || refreshToken == null) {
            borrarTokensYVolverLogin();
            return;
        }

        btnCerrarSesion.setEnabled(false);

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);

        apiService.cerrarSesion(
                "Bearer " + accessToken,
                new RefreshRequest(refreshToken)
        ).enqueue(new Callback<Void>() {

            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {

                borrarTokensYVolverLogin();

                if (response.isSuccessful()) {
                    Toast.makeText(
                            MainActivity.this,
                            "Sesión cerrada correctamente.",
                            Toast.LENGTH_SHORT
                    ).show();
                } else {
                    Toast.makeText(
                            MainActivity.this,
                            "Sesión cerrada localmente. No se pudo confirmar en el servidor.",
                            Toast.LENGTH_LONG
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {

                borrarTokensYVolverLogin();

                Toast.makeText(
                        MainActivity.this,
                        "Sesión cerrada localmente. No hubo conexión con el servidor.",
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void borrarTokensYVolverLogin() {

        preferencias.edit()
                .remove("access_token")
                .remove("refresh_token")
                .apply();

        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}

