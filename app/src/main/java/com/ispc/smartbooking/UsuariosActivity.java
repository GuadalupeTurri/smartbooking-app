
package com.ispc.smartbooking;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.ispc.smartbooking.api.AdminUsuarioRequest;
import com.ispc.smartbooking.api.AdminUsuarioResponse;
import com.ispc.smartbooking.api.ApiClient;
import com.ispc.smartbooking.api.ApiService;
import com.ispc.smartbooking.api.PerfilResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UsuariosActivity extends AppCompatActivity {

    private TextView txtCantidadUsuarios;
    private LinearLayout layoutListaUsuarios;

    private ApiService apiService;
    private String accessToken;
    private int idAdministrador = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usuarios);

        txtCantidadUsuarios = findViewById(R.id.txtCantidadUsuarios);
        layoutListaUsuarios = findViewById(R.id.layoutListaUsuarios);

        Button btnVolver = findViewById(R.id.btnVolver);
        btnVolver.setOnClickListener(v -> finish());

        SharedPreferences preferencias =
                getSharedPreferences("SmartBooking", MODE_PRIVATE);

        accessToken = preferencias.getString("access_token", null);

        if (accessToken == null || accessToken.isEmpty()) {
            txtCantidadUsuarios.setText("Sesión no disponible");
            return;
        }

        apiService = ApiClient.getClient(this).create(ApiService.class);

        cargarPerfilAdministrador();
    }

    private void cargarPerfilAdministrador() {

        apiService.obtenerPerfil("Bearer " + accessToken)
                .enqueue(new Callback<PerfilResponse>() {

                    @Override
                    public void onResponse(
                            Call<PerfilResponse> call,
                            Response<PerfilResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            PerfilResponse perfil = response.body();

                            if (!"ADMIN".equalsIgnoreCase(perfil.getRol())) {
                                txtCantidadUsuarios.setText("Acceso denegado");
                                Toast.makeText(
                                        UsuariosActivity.this,
                                        "Esta sección es exclusiva para administradores.",
                                        Toast.LENGTH_LONG
                                ).show();
                                return;
                            }

                            idAdministrador = perfil.getId();
                            cargarUsuarios();

                        } else {
                            txtCantidadUsuarios.setText(
                                    "No se pudo verificar la sesión."
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<PerfilResponse> call,
                            Throwable t) {

                        txtCantidadUsuarios.setText(
                                "Error de conexión al verificar el perfil."
                        );
                    }
                });
    }

    private void cargarUsuarios() {

        txtCantidadUsuarios.setText("Cargando...");
        layoutListaUsuarios.removeAllViews();

        apiService.obtenerUsuariosAdmin("Bearer " + accessToken)
                .enqueue(new Callback<List<AdminUsuarioResponse>>() {

                    @Override
                    public void onResponse(
                            Call<List<AdminUsuarioResponse>> call,
                            Response<List<AdminUsuarioResponse>> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            List<AdminUsuarioResponse> usuarios = response.body();

                            txtCantidadUsuarios.setText(
                                    "Total: " + usuarios.size()
                            );

                            if (usuarios.isEmpty()) {
                                agregarTexto("Todavía no hay usuarios registrados.");
                                return;
                            }

                            for (AdminUsuarioResponse usuario : usuarios) {
                                agregarTarjetaUsuario(usuario);
                            }

                        } else if (response.code() == 403) {

                            txtCantidadUsuarios.setText("Acceso denegado");

                        } else if (response.code() == 401) {

                            txtCantidadUsuarios.setText("Sesión vencida");

                        } else {

                            txtCantidadUsuarios.setText(
                                    "Error al cargar usuarios: " + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<AdminUsuarioResponse>> call,
                            Throwable t) {

                        txtCantidadUsuarios.setText("Error de conexión");
                    }
                });
    }

    private void agregarTarjetaUsuario(AdminUsuarioResponse usuario) {

        LinearLayout tarjeta = new LinearLayout(this);
        tarjeta.setOrientation(LinearLayout.VERTICAL);
        tarjeta.setPadding(20, 20, 20, 20);

        GradientDrawable fondo = new GradientDrawable();
        fondo.setColor(Color.WHITE);
        fondo.setCornerRadius(24);
        tarjeta.setBackground(fondo);

        LinearLayout.LayoutParams parametrosTarjeta =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parametrosTarjeta.setMargins(0, 0, 0, 20);
        tarjeta.setLayoutParams(parametrosTarjeta);

        tarjeta.addView(crearTexto(
                usuario.getFirstName() + " " + usuario.getLastName(),
                19,
                true
        ));

        tarjeta.addView(crearTexto(
                "ID: " + usuario.getId(),
                13,
                false
        ));

        tarjeta.addView(crearTexto(
                "Usuario: " + usuario.getUsername(),
                15,
                false
        ));

        tarjeta.addView(crearTexto(
                "Correo: " + usuario.getEmail(),
                15,
                false
        ));

        tarjeta.addView(crearTexto(
                "Rol: " + usuario.getRol(),
                15,
                true
        ));

        tarjeta.addView(crearTexto(
                "Estado: " + (usuario.isActivo() ? "Activo" : "Inactivo"),
                15,
                true
        ));

        boolean esAdministradorActual =
                usuario.getId() == idAdministrador;

        if (esAdministradorActual) {

            TextView aviso = crearTexto(
                    "Tu cuenta de administrador está protegida.",
                    13,
                    true
            );

            tarjeta.addView(aviso);

        } else {

            Button btnCambiarRol = new Button(this);
            btnCambiarRol.setText("Cambiar rol");
            btnCambiarRol.setOnClickListener(v ->
                    mostrarDialogoRol(usuario)
            );

            tarjeta.addView(btnCambiarRol);

            Button btnEstado = new Button(this);
            btnEstado.setText(
                    usuario.isActivo() ? "Desactivar usuario" : "Activar usuario"
            );

            btnEstado.setOnClickListener(v ->
                    confirmarCambioEstado(usuario)
            );

            tarjeta.addView(btnEstado);
        }

        layoutListaUsuarios.addView(tarjeta);
    }

    private TextView crearTexto(
            String contenido,
            int tamanio,
            boolean negrita) {

        TextView texto = new TextView(this);
        texto.setText(contenido);
        texto.setTextColor(Color.rgb(38, 58, 89));
        texto.setTextSize(tamanio);
        texto.setPadding(0, 6, 0, 6);

        if (negrita) {
            texto.setTypeface(null, Typeface.BOLD);
        }

        return texto;
    }

    private void agregarTexto(String contenido) {
        TextView texto = crearTexto(contenido, 16, false);
        layoutListaUsuarios.addView(texto);
    }

    private void mostrarDialogoRol(AdminUsuarioResponse usuario) {

        String[] roles = {"USUARIO", "ADMIN"};

        new AlertDialog.Builder(this)
                .setTitle("Cambiar rol de " + usuario.getUsername())
                .setItems(roles, (dialog, posicion) -> {

                    String nuevoRol = roles[posicion];

                    if (nuevoRol.equalsIgnoreCase(usuario.getRol())) {
                        return;
                    }

                    actualizarUsuario(
                            usuario,
                            new AdminUsuarioRequest(nuevoRol, null),
                            "Rol actualizado correctamente."
                    );
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmarCambioEstado(AdminUsuarioResponse usuario) {

        boolean nuevoEstado = !usuario.isActivo();

        String mensaje = nuevoEstado
                ? "¿Querés activar este usuario?"
                : "¿Querés desactivar este usuario?";

        new AlertDialog.Builder(this)
                .setTitle("Confirmar acción")
                .setMessage(mensaje)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Confirmar", (dialog, which) -> {

                    actualizarUsuario(
                            usuario,
                            new AdminUsuarioRequest(null, nuevoEstado),
                            nuevoEstado
                                    ? "Usuario activado correctamente."
                                    : "Usuario desactivado correctamente."
                    );
                })
                .show();
    }

    private void actualizarUsuario(
            AdminUsuarioResponse usuario,
            AdminUsuarioRequest datos,
            String mensajeExito) {

        apiService.actualizarUsuarioAdmin(
                "Bearer " + accessToken,
                usuario.getId(),
                datos
        ).enqueue(new Callback<AdminUsuarioResponse>() {

            @Override
            public void onResponse(
                    Call<AdminUsuarioResponse> call,
                    Response<AdminUsuarioResponse> response) {

                if (response.isSuccessful()) {

                    Toast.makeText(
                            UsuariosActivity.this,
                            mensajeExito,
                            Toast.LENGTH_SHORT
                    ).show();

                    cargarUsuarios();

                } else {

                    Toast.makeText(
                            UsuariosActivity.this,
                            "No se pudo actualizar. Código: " + response.code(),
                            Toast.LENGTH_LONG
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    Call<AdminUsuarioResponse> call,
                    Throwable t) {

                Toast.makeText(
                        UsuariosActivity.this,
                        "Error de conexión: " + t.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }
}
