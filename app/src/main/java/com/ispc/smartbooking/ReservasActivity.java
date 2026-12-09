
package com.ispc.smartbooking;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.ispc.smartbooking.api.ApiClient;
import com.ispc.smartbooking.api.ApiService;
import com.ispc.smartbooking.api.ReservaResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReservasActivity extends AppCompatActivity {

    private RecyclerView rvReservas;
    private TextView txtDescripcionReservas;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservas);

        rvReservas = findViewById(R.id.rvReservas);
        txtDescripcionReservas = findViewById(R.id.txtDescripcionReservas);

        rvReservas.setLayoutManager(new LinearLayoutManager(this));

        Button btnNuevaReserva = findViewById(R.id.btnNuevaReserva);

        btnNuevaReserva.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ReservasActivity.this,
                    NuevaReservaActivity.class
            );
            startActivity(intent);
        });

        apiService = ApiClient.getClient(this).create(ApiService.class);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarReservas();
    }

    private void cargarReservas() {

        SharedPreferences preferencias =
                getSharedPreferences("SmartBooking", MODE_PRIVATE);

        String token = preferencias.getString("access_token", null);

        if (token == null || token.isEmpty()) {
            txtDescripcionReservas.setText(
                    "Tenés que iniciar sesión para ver tus reservas."
            );
            return;
        }

        txtDescripcionReservas.setText("Cargando reservas...");

        apiService.obtenerReservas("Bearer " + token)
                .enqueue(new Callback<List<ReservaResponse>>() {

                    @Override
                    public void onResponse(
                            Call<List<ReservaResponse>> call,
                            Response<List<ReservaResponse>> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            List<ReservaResponse> reservas = response.body();

                            ReservaAdapter adapter = new ReservaAdapter(reservas);
                            rvReservas.setAdapter(adapter);

                            if (reservas.isEmpty()) {
                                txtDescripcionReservas.setText(
                                        "Todavía no tenés reservas."
                                );
                            } else {
                                txtDescripcionReservas.setText(
                                        "Estas son tus reservas:"
                                );
                            }

                        } else {
                            txtDescripcionReservas.setText(
                                    "No se pudieron cargar las reservas."
                            );

                            Toast.makeText(
                                    ReservasActivity.this,
                                    "Error del servidor: " + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<ReservaResponse>> call,
                            Throwable t) {

                        txtDescripcionReservas.setText(
                                "No se pudo conectar con el servidor."
                        );

                        Toast.makeText(
                                ReservasActivity.this,
                                "Error de conexión: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}
