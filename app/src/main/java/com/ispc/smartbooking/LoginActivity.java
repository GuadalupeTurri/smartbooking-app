
package com.ispc.smartbooking;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.ispc.smartbooking.api.ApiClient;
import com.ispc.smartbooking.api.ApiService;
import com.ispc.smartbooking.api.LoginRequest;
import com.ispc.smartbooking.api.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText edtCorreo, edtContrasena;
    private Button btnIngresar;
    private TextView txtRegistrarse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtCorreo = findViewById(R.id.edtCorreo);
        edtContrasena = findViewById(R.id.edtContrasena);
        btnIngresar = findViewById(R.id.btnIngresar);
        txtRegistrarse = findViewById(R.id.txtRegistrarse);

        txtRegistrarse.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegistroActivity.class);
            startActivity(intent);
        });

        btnIngresar.setOnClickListener(v -> iniciarSesion());
    }

    private void iniciarSesion() {

        String email = edtCorreo.getText().toString().trim();
        String password = edtContrasena.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this,
                    "Completá todos los campos",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btnIngresar.setEnabled(false);

        LoginRequest login = new LoginRequest(email, password);

        ApiService apiService = ApiClient.getClient().create(ApiService.class);

        apiService.iniciarSesion(login).enqueue(new Callback<LoginResponse>() {

            @Override
            public void onResponse(Call<LoginResponse> call,
                                   Response<LoginResponse> response) {

                btnIngresar.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {

                    String token = response.body().getAccess();

                    if (token == null || token.isEmpty()) {
                        Toast.makeText(LoginActivity.this,
                                "No se recibió el token de acceso",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    SharedPreferences preferences = getSharedPreferences(
                            "SmartBooking",
                            MODE_PRIVATE
                    );

                    preferences.edit()
                            .putString("access_token", token)
                            .putString("refresh_token", response.body().getRefresh())
                            .apply();

                    Toast.makeText(LoginActivity.this,
                            "Inicio de sesión exitoso",
                            Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();

                } else {

                    String error = "Error al iniciar sesión. Código: " + response.code();

                    try {
                        if (response.errorBody() != null) {
                            error += "\n" + response.errorBody().string();
                        }
                    } catch (Exception e) {
                        error += "\nNo se pudo leer el error";
                    }

                    Toast.makeText(LoginActivity.this,
                            error,
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {

                btnIngresar.setEnabled(true);

                Toast.makeText(LoginActivity.this,
                        "Error de conexión: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
