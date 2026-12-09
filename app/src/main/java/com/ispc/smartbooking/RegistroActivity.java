
package com.ispc.smartbooking;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.ispc.smartbooking.api.ApiClient;
import com.ispc.smartbooking.api.ApiService;
import com.ispc.smartbooking.api.RegistroRequest;
import com.ispc.smartbooking.api.RegistroResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegistroActivity extends AppCompatActivity {

    private EditText edtNombre;
    private EditText edtApellido;
    private EditText edtCorreoRegistro;
    private EditText edtContrasenaRegistro;
    private Button btnRegistrarse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        edtNombre = findViewById(R.id.edtNombre);
        edtApellido = findViewById(R.id.edtApellido);
        edtCorreoRegistro = findViewById(R.id.edtCorreoRegistro);
        edtContrasenaRegistro = findViewById(R.id.edtContrasenaRegistro);
        btnRegistrarse = findViewById(R.id.btnRegistrarse);

        TextView txtVolverLogin = findViewById(R.id.txtVolverLogin);

        btnRegistrarse.setOnClickListener(v -> registrarUsuario());

        txtVolverLogin.setOnClickListener(v -> {
            Intent intent = new Intent(
                    RegistroActivity.this,
                    LoginActivity.class
            );
            startActivity(intent);
            finish();
        });
    }

    private void registrarUsuario() {

        String nombre = edtNombre.getText().toString().trim();
        String apellido = edtApellido.getText().toString().trim();
        String correo = edtCorreoRegistro.getText().toString().trim();
        String contrasena = edtContrasenaRegistro.getText().toString();

        if (nombre.isEmpty() || apellido.isEmpty()
                || correo.isEmpty() || contrasena.isEmpty()) {

            Toast.makeText(this,
                    "Completá todos los campos",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!validarContrasena(contrasena)) {

            Toast.makeText(this,
                    "La contraseña debe tener al menos 9 caracteres, "
                            + "una letra, un número y un carácter especial.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        RegistroRequest registro = new RegistroRequest(
                nombre,
                apellido,
                correo,
                contrasena
        );

        ApiService apiService =
                ApiClient.getClient(this).create(ApiService.class);

        btnRegistrarse.setEnabled(false);

        apiService.registrarUsuario(registro)
                .enqueue(new Callback<RegistroResponse>() {

                    @Override
                    public void onResponse(
                            Call<RegistroResponse> call,
                            Response<RegistroResponse> response) {

                        btnRegistrarse.setEnabled(true);

                        if (response.isSuccessful()) {

                            Toast.makeText(
                                    RegistroActivity.this,
                                    "¡Registro exitoso! Ya podés iniciar sesión.",
                                    Toast.LENGTH_LONG
                            ).show();

                            Intent intent = new Intent(
                                    RegistroActivity.this,
                                    LoginActivity.class
                            );

                            startActivity(intent);
                            finish();

                        } else {

                            Toast.makeText(
                                    RegistroActivity.this,
                                    "No se pudo completar el registro. "
                                            + "Verificá los datos e intentá nuevamente.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<RegistroResponse> call,
                            Throwable t) {

                        btnRegistrarse.setEnabled(true);

                        Toast.makeText(
                                RegistroActivity.this,
                                "No se pudo conectar con el servidor. "
                                        + "Intentá nuevamente.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private boolean validarContrasena(String contrasena) {

        if (contrasena.length() < 9) {
            return false;
        }

        boolean tieneLetra = false;
        boolean tieneNumero = false;
        boolean tieneCaracterEspecial = false;

        for (char caracter : contrasena.toCharArray()) {

            if (Character.isLetter(caracter)) {
                tieneLetra = true;

            } else if (Character.isDigit(caracter)) {
                tieneNumero = true;

            } else if (!Character.isWhitespace(caracter)) {
                tieneCaracterEspecial = true;
            }
        }

        return tieneLetra && tieneNumero && tieneCaracterEspecial;
    }
}
