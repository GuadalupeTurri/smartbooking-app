
package com.ispc.smartbooking;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnMisReservas = findViewById(R.id.btnMisReservas);
        Button btnReservarSala = findViewById(R.id.btnReservarSala);
        Button btnPerfil = findViewById(R.id.btnPerfil);
        Button btnContacto = findViewById(R.id.btnContacto);

        btnMisReservas.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ReservasActivity.class);
            startActivity(intent);
        });

        btnReservarSala.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, NuevaReservaActivity.class);
            startActivity(intent);
        });

        btnPerfil.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, PerfilActivity.class);
            startActivity(intent);
        });

        btnContacto.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ContactoActivity.class);
            startActivity(intent);
        });
    }
}
