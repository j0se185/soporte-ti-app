package com.soporteti.app.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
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
import com.soporteti.app.dto.CreateTicketRequest;
import com.soporteti.app.dto.TicketDetail;
import com.soporteti.app.net.ApiClient;
import com.soporteti.app.net.ApiService;
import com.soporteti.app.util.RoleStore;
import com.soporteti.app.util.TokenStore;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateTicketActivity extends AppCompatActivity {

    private EditText etTitle, etLocation, etDescription; // <-- NUEVO etLocation
    private Spinner spPriority, spAssignee;
    private MaterialButton btnCreate;

    private final List<ApiUser> techs = new ArrayList<>();
    private ArrayAdapter<String> techAdapter;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_ticket);

        MaterialToolbar tb = findViewById(R.id.toolbar);
        if (tb != null) {
            setSupportActionBar(tb);
            getSupportActionBar().setTitle("Crear ticket");
        }

        etTitle       = findViewById(R.id.etTitle);
        etLocation    = findViewById(R.id.etLocation);   // <-- NUEVO
        etDescription = findViewById(R.id.etDescription);
        spPriority    = findViewById(R.id.spPriority);
        spAssignee    = findViewById(R.id.spAssignee);
        btnCreate     = findViewById(R.id.btnCreate);

        String[] priorities = new String[]{"LOW", "MEDIUM", "HIGH"};
        spPriority.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, priorities));

        techAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, new ArrayList<>());
        spAssignee.setAdapter(techAdapter);

        btnCreate.setOnClickListener(v -> doCreate());
        loadTechs();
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

    private void loadTechs() {
        ApiService api = ApiClient.service(this);
        api.adminListTechs().enqueue(new Callback<List<ApiUser>>() {
            @Override public void onResponse(Call<List<ApiUser>> call, Response<List<ApiUser>> resp) {
                techs.clear();
                techAdapter.clear();
                techAdapter.add("— Sin asignar —");
                if (resp.isSuccessful() && resp.body() != null) {
                    techs.addAll(resp.body());
                    for (ApiUser u : techs) techAdapter.add(u.full_name != null ? u.full_name : u.username);
                }
                techAdapter.notifyDataSetChanged();
            }
            @Override public void onFailure(Call<List<ApiUser>> call, Throwable t) { /* silencio */ }
        });
    }

    private void doCreate() {
        String token = TokenStore.getToken(this);
        if (token == null || token.isEmpty()) {
            Toast.makeText(this, "token no encontrado, inicia sesión", Toast.LENGTH_SHORT).show();
            finish(); return;
        }

        String title = etTitle.getText().toString().trim();
        String loc   = etLocation.getText().toString().trim();   // <-- NUEVO
        String desc  = etDescription.getText().toString().trim();
        String prio  = (String) spPriority.getSelectedItem();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(desc)) {
            Toast.makeText(this, "título y descripción son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        CreateTicketRequest body = new CreateTicketRequest();
        body.title = title;
        body.description = desc;
        body.priority = prio;
        body.location = loc.isEmpty() ? null : loc; // <-- NUEVO: manda "location" al backend

        int pos = spAssignee.getSelectedItemPosition();
        if (pos <= 0) {
            body.assignee_id = null;
        } else {
            ApiUser chosen = techs.get(pos - 1);
            body.assignee_id = chosen.id;
        }

        ApiService api = ApiClient.service(this);
        api.createTicket(body).enqueue(new Callback<TicketDetail>() {
            @Override public void onResponse(Call<TicketDetail> call, Response<TicketDetail> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(CreateTicketActivity.this, "error al crear", Toast.LENGTH_SHORT).show();
                    return;
                }
                Toast.makeText(CreateTicketActivity.this, "ticket creado", Toast.LENGTH_SHORT).show();
                finish();
            }
            @Override public void onFailure(Call<TicketDetail> call, Throwable t) {
                Toast.makeText(CreateTicketActivity.this, "error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
