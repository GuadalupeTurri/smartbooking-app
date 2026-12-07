
package com.ispc.smartbooking;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class SalaMultimediaActivity extends AppCompatActivity {

    private TextView txtTitulo;
    private TextView txtDescripcion;
    private TextView txtEquipamiento;
    private TextView txtDisponibilidad;
    private Button btnVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sala_multimedia);

        txtTitulo = findViewById(R.id.txtTitulo);
        txtDescripcion = findViewById(R.id.txtDescripcion);
        txtEquipamiento = findViewById(R.id.txtEquipamiento);
        txtDisponibilidad = findViewById(R.id.txtDisponibilidad);
        btnVolver = findViewById(R.id.btnVolver);

        txtTitulo.setText("Sala multimedia");
        txtDescripcion.setText(
                "Espacio equipado para reuniones, presentaciones y capacitaciones."
        );
        txtEquipamiento.setText(
                "Equipamiento:\n\n" +
                        "• Pantalla de proyección\n" +
                        "• Proyector multimedia\n" +
                        "• Sistema de sonido\n" +
                        "• Conexión Wi-Fi\n" +
                        "• Mesa de reuniones"
        );
        txtDisponibilidad.setText(
                "Para reservar este espacio, ingresá en la sección Reservar sala."
        );

        btnVolver.setOnClickListener(v -> finish());
    }
}
