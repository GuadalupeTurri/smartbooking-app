
package com.ispc.smartbooking;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ispc.smartbooking.api.ApiClient;
import com.ispc.smartbooking.api.ApiService;
import com.ispc.smartbooking.api.ReservaRequest;
import com.ispc.smartbooking.api.ReservaResponse;
import com.ispc.smartbooking.api.SalaResponse;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NuevaReservaActivity extends AppCompatActivity {

    private Spinner spSala;
    private EditText etMotivo;
    private Button btnFechaInicio, btnHoraInicio;
    private Button btnFechaFin, btnHoraFin;
    private Button btnConfirmarReserva;

    private Calendar inicio = Calendar.getInstance();
    private Calendar fin = Calendar.getInstance();

    private List<SalaResponse> salas = new ArrayList<>();
    private String token;
    private ApiService apiService;

    private boolean modoEdicion = false;
    private int idReserva = -1;
    private int salaOriginalId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nueva_reserva);

        spSala = findViewById(R.id.spSala);
        etMotivo = findViewById(R.id.etMotivo);
        btnFechaInicio = findViewById(R.id.btnFechaInicio);
        btnHoraInicio = findViewById(R.id.btnHoraInicio);
        btnFechaFin = findViewById(R.id.btnFechaFin);
        btnHoraFin = findViewById(R.id.btnHoraFin);
        btnConfirmarReserva = findViewById(R.id.btnConfirmarReserva);

        SharedPreferences preferencias =
                getSharedPreferences("SmartBooking", MODE_PRIVATE);

        token = preferencias.getString("access_token", null);

        apiService = ApiClient.getClient(this).create(ApiService.class);

        // Detectar si se abrió para editar una reserva.
        modoEdicion = getIntent().getBooleanExtra("modo_edicion", false);

        if (modoEdicion) {
            idReserva = getIntent().getIntExtra("id", -1);
            salaOriginalId = getIntent().getIntExtra("sala_id", -1);

            if (idReserva == -1) {
                Toast.makeText(this,
                        "No se pudo identificar la reserva.",
                        Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            btnConfirmarReserva.setText("Guardar cambios");

            cargarDatosOriginales();
        }

        btnFechaInicio.setOnClickListener(
                v -> seleccionarFecha(inicio, btnFechaInicio)
        );

        btnHoraInicio.setOnClickListener(
                v -> seleccionarHora(inicio, btnHoraInicio)
        );

        btnFechaFin.setOnClickListener(
                v -> seleccionarFecha(fin, btnFechaFin)
        );

        btnHoraFin.setOnClickListener(
                v -> seleccionarHora(fin, btnHoraFin)
        );

        btnConfirmarReserva.setOnClickListener(v -> guardarReserva());

        cargarSalas();
    }

    private void cargarDatosOriginales() {

        String fechaInicio = getIntent().getStringExtra("fecha_inicio");
        String fechaFin = getIntent().getStringExtra("fecha_fin");
        String motivo = getIntent().getStringExtra("motivo");

        if (fechaInicio != null) {
            cargarFecha(fechaInicio, inicio);
            actualizarBotonesFechaHora(inicio, btnFechaInicio, btnHoraInicio);
        }

        if (fechaFin != null) {
            cargarFecha(fechaFin, fin);
            actualizarBotonesFechaHora(fin, btnFechaFin, btnHoraFin);
        }

        if (motivo != null) {
            etMotivo.setText(motivo);
        }
    }

    private void cargarFecha(String fechaTexto, Calendar calendario) {

        try {
            String fechaCorta = fechaTexto.substring(0, 19);

            SimpleDateFormat formato = new SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ss",
                    Locale.getDefault()
            );

            Date fecha = formato.parse(fechaCorta);

            if (fecha != null) {
                calendario.setTime(fecha);
            }

        } catch (ParseException | StringIndexOutOfBoundsException e) {
            Toast.makeText(this,
                    "No se pudo interpretar una fecha de la reserva.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void actualizarBotonesFechaHora(
            Calendar calendario,
            Button botonFecha,
            Button botonHora) {

        SimpleDateFormat formatoFecha =
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        botonFecha.setText(formatoFecha.format(calendario.getTime()));

        botonHora.setText(String.format(
                Locale.getDefault(),
                "%02d:%02d",
                calendario.get(Calendar.HOUR_OF_DAY),
                calendario.get(Calendar.MINUTE)
        ));
    }

    private void seleccionarFecha(Calendar calendario, Button boton) {

        new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    calendario.set(year, month, day);
                    actualizarFecha(calendario, boton);
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void seleccionarHora(Calendar calendario, Button boton) {

        new TimePickerDialog(
                this,
                (view, hour, minute) -> {
                    calendario.set(Calendar.HOUR_OF_DAY, hour);
                    calendario.set(Calendar.MINUTE, minute);
                    calendario.set(Calendar.SECOND, 0);

                    boton.setText(String.format(
                            Locale.getDefault(),
                            "%02d:%02d",
                            hour,
                            minute
                    ));
                },
                calendario.get(Calendar.HOUR_OF_DAY),
                calendario.get(Calendar.MINUTE),
                true
        ).show();
    }

    private void actualizarFecha(Calendar calendario, Button boton) {

        SimpleDateFormat formato =
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        boton.setText(formato.format(calendario.getTime()));
    }

    private void cargarSalas() {

        if (token == null || token.isEmpty()) {
            Toast.makeText(this,
                    "Tenés que iniciar sesión.",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        apiService.obtenerSalas("Bearer " + token)
                .enqueue(new Callback<List<SalaResponse>>() {

                    @Override
                    public void onResponse(
                            Call<List<SalaResponse>> call,
                            Response<List<SalaResponse>> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            salas = response.body();

                            List<String> nombres = new ArrayList<>();

                            for (SalaResponse sala : salas) {
                                nombres.add(sala.getNombre());
                            }

                            ArrayAdapter<String> adaptador =
                                    new ArrayAdapter<>(
                                            NuevaReservaActivity.this,
                                            android.R.layout.simple_spinner_item,
                                            nombres
                                    );

                            adaptador.setDropDownViewResource(
                                    android.R.layout.simple_spinner_dropdown_item
                            );

                            spSala.setAdapter(adaptador);

                            if (modoEdicion) {
                                seleccionarSalaOriginal();
                            }

                            if (salas.isEmpty()) {
                                Toast.makeText(
                                        NuevaReservaActivity.this,
                                        "No hay salas disponibles.",
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } else {
                            Toast.makeText(
                                    NuevaReservaActivity.this,
                                    "No se pudieron cargar las salas.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<SalaResponse>> call,
                            Throwable t) {

                        Toast.makeText(
                                NuevaReservaActivity.this,
                                "Error de conexión: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void seleccionarSalaOriginal() {

        for (int i = 0; i < salas.size(); i++) {

            if (salas.get(i).getId() == salaOriginalId) {
                spSala.setSelection(i);
                return;
            }
        }
    }

    private void guardarReserva() {

        if (salas.isEmpty()) {
            Toast.makeText(this,
                    "No hay salas disponibles.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String motivo = etMotivo.getText().toString().trim();

        if (motivo.isEmpty()) {
            etMotivo.setError("Ingresá el motivo de la reserva.");
            etMotivo.requestFocus();
            return;
        }

        if (fin.getTimeInMillis() <= inicio.getTimeInMillis()) {
            Toast.makeText(
                    this,
                    "La finalización debe ser posterior al inicio.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        int posicion = spSala.getSelectedItemPosition();

        if (posicion < 0 || posicion >= salas.size()) {
            Toast.makeText(this,
                    "Seleccioná una sala.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        int idSala = salas.get(posicion).getId();

        SimpleDateFormat formato = new SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss",
                Locale.getDefault()
        );

        String fechaInicio = formato.format(inicio.getTime());
        String fechaFin = formato.format(fin.getTime());

        ReservaRequest reserva = new ReservaRequest(
                idSala,
                fechaInicio,
                fechaFin,
                motivo
        );

        btnConfirmarReserva.setEnabled(false);

        if (modoEdicion) {
            actualizarReserva(reserva);
        } else {
            crearReserva(reserva);
        }
    }

    private void crearReserva(ReservaRequest reserva) {

        apiService.crearReserva("Bearer " + token, reserva)
                .enqueue(new Callback<ReservaResponse>() {

                    @Override
                    public void onResponse(
                            Call<ReservaResponse> call,
                            Response<ReservaResponse> response) {

                        btnConfirmarReserva.setEnabled(true);

                        if (response.isSuccessful()) {

                            Toast.makeText(
                                    NuevaReservaActivity.this,
                                    "¡Reserva creada correctamente!",
                                    Toast.LENGTH_LONG
                            ).show();

                            finish();

                        } else {
                            Toast.makeText(
                                    NuevaReservaActivity.this,
                                    "No se pudo crear la reserva. Error: "
                                            + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ReservaResponse> call,
                            Throwable t) {

                        btnConfirmarReserva.setEnabled(true);

                        Toast.makeText(
                                NuevaReservaActivity.this,
                                "Error de conexión: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void actualizarReserva(ReservaRequest reserva) {

        apiService.actualizarReserva(
                "Bearer " + token,
                idReserva,
                reserva
        ).enqueue(new Callback<ReservaResponse>() {

            @Override
            public void onResponse(
                    Call<ReservaResponse> call,
                    Response<ReservaResponse> response) {

                btnConfirmarReserva.setEnabled(true);

                if (response.isSuccessful()) {

                    Toast.makeText(
                            NuevaReservaActivity.this,
                            "¡Reserva modificada correctamente!",
                            Toast.LENGTH_LONG
                    ).show();

                    finish();

                } else {
                    Toast.makeText(
                            NuevaReservaActivity.this,
                            "No se pudo modificar la reserva. Error: "
                                    + response.code(),
                            Toast.LENGTH_LONG
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    Call<ReservaResponse> call,
                    Throwable t) {

                btnConfirmarReserva.setEnabled(true);

                Toast.makeText(
                        NuevaReservaActivity.this,
                        "Error de conexión: " + t.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }
}

