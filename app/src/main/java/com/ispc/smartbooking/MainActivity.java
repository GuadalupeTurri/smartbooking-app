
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

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnMisReservas = findViewById(R.id.btnMisReservas);
        Button btnReservarSala = findViewById(R.id.btnReservarSala);
        Button btnPerfil = findViewById(R.id.btnPerfil);
        Button btnContacto = findViewById(R.id.btnContacto);
        Button btnSalaMultimedia = findViewById(R.id.btnSalaMultimedia);
        Button btnAdministrarUsuarios = findViewById(R.id.btnAdministrarUsuarios);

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

        cargarRolUsuario(btnAdministrarUsuarios);
    }

    private void cargarRolUsuario(Button btnAdministrarUsuarios) {

        SharedPreferences preferencias =
                getSharedPreferences("SmartBooking", MODE_PRIVATE);

        String token = preferencias.getString("access_token", null);

        if (token == null || token.isEmpty()) {
            return;
        }

        ApiService apiService =
                ApiClient.getClient().create(ApiService.class);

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
}

