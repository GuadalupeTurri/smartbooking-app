
package com.ispc.smartbooking;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.ispc.smartbooking.api.AdminUsuarioResponse;
import com.ispc.smartbooking.api.ApiClient;
import com.ispc.smartbooking.api.ApiService;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UsuariosActivity extends AppCompatActivity {

    private TextView txtCantidadUsuarios;
    private TextView txtListaUsuarios;
    private Button btnVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usuarios);

        txtCantidadUsuarios = findViewById(R.id.txtCantidadUsuarios);
        txtListaUsuarios = findViewById(R.id.txtListaUsuarios);
        btnVolver = findViewById(R.id.btnVolver);

        btnVolver.setOnClickListener(v -> finish());

        cargarUsuarios();
    }

    private void cargarUsuarios() {

        SharedPreferences preferencias =
                getSharedPreferences("SmartBooking", MODE_PRIVATE);

        String accessToken =
                preferencias.getString("access_token", null);

        if (accessToken == null || accessToken.isEmpty()) {
            txtListaUsuarios.setText("No hay una sesión iniciada.");
            return;
        }

        ApiService apiService =
                ApiClient.getClient().create(ApiService.class);

        apiService.obtenerUsuariosAdmin("Bearer " + accessToken)
                .enqueue(new Callback<List<AdminUsuarioResponse>>() {

                    @Override
                    public void onResponse(
                            Call<List<AdminUsuarioResponse>> call,
                            Response<List<AdminUsuarioResponse>> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            List<AdminUsuarioResponse> usuarios = response.body();

                            txtCantidadUsuarios.setText(
                                    "Usuarios registrados: " + usuarios.size()
                            );

                            StringBuilder lista = new StringBuilder();

                            for (AdminUsuarioResponse usuario : usuarios) {

                                lista.append("ID: ")
                                        .append(usuario.getId())
                                        .append("\nNombre: ")
                                        .append(usuario.getFirstName())
                                        .append(" ")
                                        .append(usuario.getLastName())
                                        .append("\nUsuario: ")
                                        .append(usuario.getUsername())
                                        .append("\nCorreo: ")
                                        .append(usuario.getEmail())
                                        .append("\nRol: ")
                                        .append(usuario.getRol())
                                        .append("\nEstado: ")
                                        .append(usuario.isActivo() ? "Activo" : "Inactivo")
                                        .append("\n\n----------------------\n\n");
                            }

                            if (usuarios.isEmpty()) {
                                lista.append("Todavía no hay usuarios registrados.");
                            }

                            txtListaUsuarios.setText(lista.toString());

                        } else if (response.code() == 403) {

                            txtListaUsuarios.setText(
                                    "Acceso denegado. Esta sección es exclusiva para administradores."
                            );

                        } else if (response.code() == 401) {

                            txtListaUsuarios.setText(
                                    "La sesión venció. Volvé a iniciar sesión."
                            );

                        } else {

                            txtListaUsuarios.setText(
                                    "No se pudieron cargar los usuarios. Código: "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<AdminUsuarioResponse>> call,
                            Throwable t) {

                        txtListaUsuarios.setText(
                                "Error de conexión: " + t.getMessage()
                        );
                    }
                });
    }
}


