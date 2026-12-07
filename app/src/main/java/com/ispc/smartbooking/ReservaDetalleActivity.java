
package com.ispc.smartbooking;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class ReservaDetalleActivity extends AppCompatActivity {

    private TextView txtDetalleSala;
    private TextView txtDetalleInicio;
    private TextView txtDetalleFin;
    private TextView txtDetalleEstado;
    private Button btnVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reserva_detalle);

        txtDetalleSala = findViewById(R.id.txtDetalleSala);
        txtDetalleInicio = findViewById(R.id.txtDetalleInicio);
        txtDetalleFin = findViewById(R.id.txtDetalleFin);
        txtDetalleEstado = findViewById(R.id.txtDetalleEstado);
        btnVolver = findViewById(R.id.btnVolver);

        String sala = getIntent().getStringExtra("sala");
        String inicio = getIntent().getStringExtra("fecha_inicio");
        String fin = getIntent().getStringExtra("fecha_fin");
        String estado = getIntent().getStringExtra("estado");

        txtDetalleSala.setText("Sala: " + sala);
        txtDetalleInicio.setText("Fecha y hora de inicio: " + inicio);
        txtDetalleFin.setText("Fecha y hora de finalización: " + fin);
        txtDetalleEstado.setText("Estado: " + estado);

        btnVolver.setOnClickListener(v -> finish());
    }
}

