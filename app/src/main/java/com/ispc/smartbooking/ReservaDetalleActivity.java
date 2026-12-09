
package com.ispc.smartbooking;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.ispc.smartbooking.api.ApiClient;
import com.ispc.smartbooking.api.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReservaDetalleActivity extends AppCompatActivity {

    private TextView txtDetalleSala;
    private TextView txtDetalleInicio;
    private TextView txtDetalleFin;
    private TextView txtDetalleEstado;
    private TextView txtDetalleMotivo;

    private Button btnModificar;
    private Button btnCancelar;
    private Button btnVolver;

    private int idReserva;
    private int salaId;

    private String inicio;
    private String fin;
    private String motivo;
    private String estado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reserva_detalle);

        txtDetalleSala = findViewById(R.id.txtDetalleSala);
        txtDetalleInicio = findViewById(R.id.txtDetalleInicio);
        txtDetalleFin = findViewById(R.id.txtDetalleFin);
        txtDetalleEstado = findViewById(R.id.txtDetalleEstado);
        txtDetalleMotivo = findViewById(R.id.txtDetalleMotivo);

        btnModificar = findViewById(R.id.btnModificar);
        btnCancelar = findViewById(R.id.btnCancelar);
        btnVolver = findViewById(R.id.btnVolver);

        idReserva = getIntent().getIntExtra("id", -1);
        salaId = getIntent().getIntExtra("sala_id", -1);

        String sala = getIntent().getStringExtra("sala");
        inicio = getIntent().getStringExtra("fecha_inicio");
        fin = getIntent().getStringExtra("fecha_fin");
        estado = getIntent().getStringExtra("estado");
        motivo = getIntent().getStringExtra("motivo");

        txtDetalleSala.setText("Sala: " + sala);
        txtDetalleInicio.setText("Fecha y hora de inicio: " + inicio);
        txtDetalleFin.setText("Fecha y hora de finalización: " + fin);
        txtDetalleEstado.setText("Estado: " + estado);

        if (motivo == null || motivo.trim().isEmpty()) {
            txtDetalleMotivo.setText("Sin motivo especificado");
        } else {
            txtDetalleMotivo.setText(motivo);
        }

        if ("CANCELADA".equalsIgnoreCase(estado)) {
            btnModificar.setVisibility(View.GONE);
            btnCancelar.setVisibility(View.GONE);
        }

        btnModificar.setOnClickListener(v -> modificarReserva());

        btnCancelar.setOnClickListener(v -> confirmarCancelacion());

        btnVolver.setOnClickListener(v -> finish());
    }

    private void modificarReserva() {
        Intent intent = new Intent(
                ReservaDetalleActivity.this,
                NuevaReservaActivity.class
        );

        intent.putExtra("modo_edicion", true);
        intent.putExtra("id", idReserva);
        intent.putExtra("sala_id", salaId);
        intent.putExtra("fecha_inicio", inicio);
        intent.putExtra("fecha_fin", fin);
        intent.putExtra("motivo", motivo);

        startActivity(intent);
        finish();
    }

    private void confirmarCancelacion() {

        new AlertDialog.Builder(this)
                .setTitle("Cancelar reserva")
                .setMessage("¿Estás segura de que querés cancelar esta reserva?")
                .setPositiveButton("Sí, cancelar", (dialog, which) -> cancelarReserva())
                .setNegativeButton("No", null)
                .show();
    }

    private void cancelarReserva() {

        if (idReserva == -1) {
            Toast.makeText(this, "No se encontró la reserva.", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences preferencias =
                getSharedPreferences("SmartBooking", MODE_PRIVATE);

        String token = preferencias.getString("access_token", null);

        if (token == null || token.isEmpty()) {
            Toast.makeText(this, "No se encontró la sesión. Iniciá sesión nuevamente.", Toast.LENGTH_LONG).show();
            return;
        }

        ApiService apiService = ApiClient.getClient(this).create(ApiService.class);

        btnCancelar.setEnabled(false);

        apiService.cancelarReserva("Bearer " + token, idReserva)
                .enqueue(new Callback<Void>() {

                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {

                        btnCancelar.setEnabled(true);

                        if (response.isSuccessful()) {
                            Toast.makeText(
                                    ReservaDetalleActivity.this,
                                    "Reserva cancelada correctamente.",
                                    Toast.LENGTH_LONG
                            ).show();

                            finish();

                        } else {
                            Toast.makeText(
                                    ReservaDetalleActivity.this,
                                    "No se pudo cancelar la reserva. Código: " + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {

                        btnCancelar.setEnabled(true);

                        Toast.makeText(
                                ReservaDetalleActivity.this,
                                "Error de conexión: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}

