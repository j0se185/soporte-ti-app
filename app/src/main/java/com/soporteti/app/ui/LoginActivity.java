package com.soporteti.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.soporteti.app.R;
import com.soporteti.app.dto.LoginRequest;
import com.soporteti.app.dto.LoginResponse;
import com.soporteti.app.net.ApiClient;
import com.soporteti.app.net.ApiService;
import com.soporteti.app.util.RoleStore;
import com.soporteti.app.util.TokenStore;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etUser, etPass;
    private MaterialButton btnLogin;
    private View progress;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Si ya hay token guardado, vamos directo a la app
        if (TokenStore.isLoggedIn(this)) {
            startActivity(new Intent(this, TicketListActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        etUser = findViewById(R.id.etUser);
        etPass = findViewById(R.id.etPass);
        btnLogin = findViewById(R.id.btnLogin);
        progress = findViewById(R.id.progress);

        btnLogin.setOnClickListener(v -> doLogin());
    }

    private void setLoading(boolean b) {
        if (btnLogin != null) btnLogin.setEnabled(!b);
        if (progress != null) progress.setVisibility(b ? View.VISIBLE : View.GONE);
    }

    private void doLogin() {
        String u = etUser.getText() != null ? etUser.getText().toString().trim() : "";
        String p = etPass.getText() != null ? etPass.getText().toString().trim() : "";

        if (u.isEmpty() || p.isEmpty()) {
            Toast.makeText(this, "Ingresa usuario y contraseña", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);
        ApiService api = ApiClient.service(this);
        api.login(new LoginRequest(u, p)).enqueue(new Callback<LoginResponse>() {
            @Override public void onResponse(Call<LoginResponse> call, Response<LoginResponse> resp) {
                setLoading(false);

                if (!resp.isSuccessful()) {
                    int code = resp.code();
                    String msg = (code == 401) ? "credenciales inválidas (401)"
                            : (code == 404) ? "endpoint no encontrado (404) — revisa baseUrl"
                            : ("error HTTP " + code);
                    Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_LONG).show();
                    return;
                }

                LoginResponse body = resp.body();
                if (body == null || body.token == null || body.token.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "respuesta inválida del servidor", Toast.LENGTH_SHORT).show();
                    return;
                }

                TokenStore.saveToken(LoginActivity.this, body.token);

                String role = "USER";
                try {
                    if (body.user != null && body.user.role != null && !body.user.role.trim().isEmpty()) {
                        role = body.user.role.trim().toUpperCase();
                    }
                } catch (Throwable ignore) {}
                RoleStore.save(LoginActivity.this, role);

                startActivity(new Intent(LoginActivity.this, TicketListActivity.class));
                finish();
            }

            @Override public void onFailure(Call<LoginResponse> call, Throwable t) {
                setLoading(false);
                Toast.makeText(LoginActivity.this, "error de red: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
