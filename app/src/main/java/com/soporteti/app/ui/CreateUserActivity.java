package com.soporteti.app.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.soporteti.app.R;
import com.soporteti.app.dto.ApiUser;
import com.soporteti.app.dto.CreateUserRequest;
import com.soporteti.app.net.ApiClient;
import com.soporteti.app.net.ApiService;
import com.soporteti.app.util.RoleStore;
import com.soporteti.app.util.TokenStore;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateUserActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private EditText etName;
    private EditText etLast;
    private Spinner spRole;
    private MaterialButton btnSave;
    private View progress;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_user);

        MaterialToolbar tb = findViewById(R.id.toolbar);
        if (tb != null) {
            setSupportActionBar(tb);
            getSupportActionBar().setTitle("Crear usuario");
        }

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etName     = findViewById(R.id.etName);
        etLast     = findViewById(R.id.etLast);
        spRole     = findViewById(R.id.spRole);
        btnSave    = findViewById(R.id.btnSave);
        progress   = findViewById(R.id.progress);

        spRole.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"ADMIN", "TECH", "USER"}
        ));

        btnSave.setOnClickListener(v -> doSave());
    }

    // menú logout
    @Override public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_main, menu);
        return true;
    }
    @Override public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            TokenStore.clear(this);
            RoleStore.clear(this);
            startActivity(new android.content.Intent(this, LoginActivity.class)
                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!loading);
        etUsername.setEnabled(!loading);
        etPassword.setEnabled(!loading);
        etName.setEnabled(!loading);
        etLast.setEnabled(!loading);
        spRole.setEnabled(!loading);
    }

    private void doSave() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String name     = etName.getText().toString().trim();
        String last     = etLast.getText().toString().trim();
        String role     = (String) spRole.getSelectedItem();

        if (TextUtils.isEmpty(username) || username.length() < 3) {
            Toast.makeText(this, "usuario mínimo 3 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 3) {
            Toast.makeText(this, "contraseña mínima 3 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(last)) {
            Toast.makeText(this, "nombres y apellidos son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        CreateUserRequest body = new CreateUserRequest();
        body.username  = username;
        body.password  = password;
        body.full_name = name + " " + last;
        body.role      = role;
        body.email  = null;
        body.phone  = null;
        body.active = true;

        setLoading(true);

        ApiService api = ApiClient.service(this);
        api.adminCreateUser(body).enqueue(new Callback<ApiUser>() {
            @Override
            public void onResponse(Call<ApiUser> call, Response<ApiUser> resp) {
                setLoading(false);
                if (resp.isSuccessful() && resp.body() != null) {
                    Toast.makeText(CreateUserActivity.this, "usuario creado", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    int code = resp.code();
                    Toast.makeText(CreateUserActivity.this, "no se pudo crear (code " + code + ")", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiUser> call, Throwable t) {
                setLoading(false);
                Toast.makeText(CreateUserActivity.this, "error de red: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
