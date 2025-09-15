package com.soporteti.app.ui;

import android.content.Intent;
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
import com.soporteti.app.dto.SetPasswordRequest;
import com.soporteti.app.dto.UpdateUserRequest;
import com.soporteti.app.net.ApiClient;
import com.soporteti.app.net.ApiService;
import com.soporteti.app.util.RoleStore;
import com.soporteti.app.util.TokenStore;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserDetailActivity extends AppCompatActivity {

    private View progress;
    private EditText etUsername, etFirstName, etLastName, etNewPass;
    private Spinner spRole;
    private MaterialButton btnSave, btnChangePass;

    private long userId;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_detail);

        MaterialToolbar tb = findViewById(R.id.toolbar);
        if (tb != null) {
            setSupportActionBar(tb);
            getSupportActionBar().setTitle("Editar usuario");
        }

        userId = getIntent().getLongExtra("id", -1L);
        if (userId <= 0) { Toast.makeText(this, "id inválido", Toast.LENGTH_SHORT).show(); finish(); return; }

        progress = findViewById(R.id.progress);
        etUsername = findViewById(R.id.etUsername);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName  = findViewById(R.id.etLastName);
        etNewPass   = findViewById(R.id.etNewPass);
        spRole = findViewById(R.id.spRole);
        btnSave = findViewById(R.id.btnSave);
        btnChangePass = findViewById(R.id.btnChangePass);

        String[] roles = new String[]{"ADMIN","TECH","USER"};
        spRole.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roles));

        btnSave.setOnClickListener(v -> doSave());
        btnChangePass.setOnClickListener(v -> doChangePass());

        loadDetail();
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
            startActivity(new Intent(this, LoginActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setLoading(boolean b){
        progress.setVisibility(b? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!b);
        btnChangePass.setEnabled(!b);
    }

    private void loadDetail(){
        setLoading(true);
        ApiService api = ApiClient.service(this);
        api.adminGetUser(userId).enqueue(new Callback<ApiUser>() {
            @Override public void onResponse(Call<ApiUser> call, Response<ApiUser> resp) {
                setLoading(false);
                if (resp.isSuccessful() && resp.body()!=null) {
                    bind(resp.body());
                } else {
                    Toast.makeText(UserDetailActivity.this,
                            "no se pudo cargar (code "+resp.code()+")", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
            @Override public void onFailure(Call<ApiUser> call, Throwable t) {
                setLoading(false);
                Toast.makeText(UserDetailActivity.this, "error de red: "+t.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void bind(ApiUser u){
        etUsername.setText(u.username!=null?u.username:"");

        String fn = u.full_name!=null?u.full_name:"";
        String first = fn, last = "";
        int idx = fn.indexOf(' ');
        if(idx>0){ first = fn.substring(0,idx); last = fn.substring(idx+1); }
        etFirstName.setText(first);
        etLastName.setText(last);

        int pos = 0;
        if("TECH".equalsIgnoreCase(u.role)) pos = 1;
        else if("USER".equalsIgnoreCase(u.role)) pos = 2;
        spRole.setSelection(pos);
    }

    private void doSave(){
        String username = etUsername.getText().toString().trim();
        String first = etFirstName.getText().toString().trim();
        String last  = etLastName.getText().toString().trim();
        String role  = (String) spRole.getSelectedItem();
        if(TextUtils.isEmpty(username) || TextUtils.isEmpty(first)){
            Toast.makeText(this, "usuario y nombres son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }
        UpdateUserRequest body = new UpdateUserRequest();
        body.username = username;
        body.full_name = (last.isEmpty()? first : first+" "+last);
        body.role = role;
        body.email = null;

        setLoading(true);
        ApiService api = ApiClient.service(this);
        api.adminUpdateUser(userId, body).enqueue(new Callback<ApiUser>() {
            @Override public void onResponse(Call<ApiUser> call, Response<ApiUser> resp) {
                setLoading(false);
                if (resp.isSuccessful()) {
                    Toast.makeText(UserDetailActivity.this, "guardado", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(UserDetailActivity.this, "no se pudo guardar (code "+resp.code()+")", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<ApiUser> call, Throwable t) {
                setLoading(false);
                Toast.makeText(UserDetailActivity.this, "error de red: "+t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void doChangePass(){
        String np = etNewPass.getText().toString().trim();
        if(TextUtils.isEmpty(np)){
            Toast.makeText(this, "ingresa la nueva contraseña", Toast.LENGTH_SHORT).show();
            return;
        }
        setLoading(true);
        ApiService api = ApiClient.service(this);
        api.adminSetPassword(userId, new SetPasswordRequest(np)).enqueue(new Callback<ApiUser>() {
            @Override public void onResponse(Call<ApiUser> call, Response<ApiUser> resp) {
                setLoading(false);
                if (resp.isSuccessful()) {
                    Toast.makeText(UserDetailActivity.this, "contraseña actualizada", Toast.LENGTH_SHORT).show();
                    etNewPass.setText("");
                } else {
                    Toast.makeText(UserDetailActivity.this, "no se pudo actualizar (code "+resp.code()+")", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<ApiUser> call, Throwable t) {
                setLoading(false);
                Toast.makeText(UserDetailActivity.this, "error de red: "+t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
