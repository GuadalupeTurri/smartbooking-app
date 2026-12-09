
package com.ispc.smartbooking;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.ispc.smartbooking.api.ApiClient;
import com.ispc.smartbooking.api.ApiService;
import com.ispc.smartbooking.api.PerfilResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PerfilActivity extends AppCompatActivity {

    private TextView txtNombre;
    private TextView txtEmail;
    private TextView txtRol;

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        txtNombre = findViewById(R.id.txtNombre);
        txtEmail = findViewById(R.id.txtEmail);
        txtRol = findViewById(R.id.txtRol);

        apiService = ApiClient.getClient(this).create(ApiService.class);

        cargarPerfil();
    }

    private void cargarPerfil() {

        SharedPreferences preferencias =
                getSharedPreferences("SmartBooking", MODE_PRIVATE);

        String token = preferencias.getString("access_token", null);

        if (token == null || token.isEmpty()) {
            Toast.makeText(
                    this,
                    "Tenés que iniciar sesión.",
                    Toast.LENGTH_LONG
            ).show();
            finish();
            return;
        }

        apiService.obtenerPerfil("Bearer " + token)
                .enqueue(new Callback<PerfilResponse>() {

                    @Override
                    public void onResponse(
                            Call<PerfilResponse> call,
                            Response<PerfilResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            PerfilResponse perfil = response.body();

                            txtNombre.setText(
                                    perfil.getFirstName() + " " + perfil.getLastName()
                            );

                            txtEmail.setText(perfil.getEmail());
                            txtRol.setText(perfil.getRol());

                        } else {
                            Toast.makeText(
                                    PerfilActivity.this,
                                    "No se pudo cargar el perfil.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<PerfilResponse> call,
                            Throwable t) {

                        Toast.makeText(
                                PerfilActivity.this,
                                "Error de conexión: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}

