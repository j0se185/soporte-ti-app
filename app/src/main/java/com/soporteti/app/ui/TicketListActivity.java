package com.soporteti.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.navigation.NavigationView;
import com.soporteti.app.R;
import com.soporteti.app.dto.TicketSummary;
import com.soporteti.app.net.ApiClient;
import com.soporteti.app.net.ApiService;
import com.soporteti.app.util.RoleStore;
import com.soporteti.app.util.TokenStore;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TicketListActivity extends AppCompatActivity {

    private TicketTableAdapter adapter;
    private DrawerLayout drawer;
    private String role = "USER";
    private boolean showTrash = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket_list);

        role = RoleStore.get(this);  // ADMIN | TECH | USER

        // Toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        // 👇 Manejo directo del click de menú (porque lo definimos en XML con app:menu)
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                TokenStore.clear(this);
                RoleStore.clear(this);
                Intent i = new Intent(this, LoginActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                return true;
            }
            return false;
        });

        // Drawer + hamburguesa
        drawer = findViewById(R.id.drawer);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar,
                R.string.nav_open, R.string.nav_close
        );
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView nav = findViewById(R.id.navView);
        nav.setNavigationItemSelectedListener(item -> {
            drawer.closeDrawers();
            if (item.getItemId() == R.id.nav_tickets) return true;
            if (item.getItemId() == R.id.nav_users) {
                startActivity(new Intent(this, UserListActivity.class));
                return true;
            }
            return false;
        });

        // Recycler (tabla)
        RecyclerView rv = findViewById(R.id.rvTickets);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TicketTableAdapter(item -> {
            Intent i = new Intent(this, TicketDetailActivity.class);
            i.putExtra("id", item.id);
            startActivity(i);
        }, item -> Toast.makeText(this, "Seleccionado ID " + item.id, Toast.LENGTH_SHORT).show());
        rv.setAdapter(adapter);

        // FAB crear (solo ADMIN)
        boolean isAdmin = "ADMIN".equalsIgnoreCase(role);
        View fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> startActivity(new Intent(this, CreateTicketActivity.class)));
        fab.setScaleX(isAdmin ? 1f : 0f);
        fab.setScaleY(isAdmin ? 1f : 0f);
        fab.setEnabled(isAdmin);

        // Switch Papelera
        SwitchCompat swTrash = findViewById(R.id.swTrash);
        swTrash.setShowText(false);
        swTrash.setTextOn("");
        swTrash.setTextOff("");
        swTrash.setOnCheckedChangeListener((btn, checked) -> {
            showTrash = checked;
            adapter.clearSelection();
            loadTickets();
        });

        // Botón Acciones
        MaterialButton btnActions = findViewById(R.id.btnActions);
        btnActions.setOnClickListener(v -> doAction());
    }

    @Override protected void onResume() {
        super.onResume();
        loadTickets();
    }

    private void loadTickets() {
        ApiService api = ApiClient.service(this);
        if ("TECH".equalsIgnoreCase(role)) {
            api.myAssigned(null, null, null, showTrash).enqueue(cb);
        } else {
            api.listTickets(showTrash).enqueue(cb);
        }
    }

    private final Callback<List<TicketSummary>> cb = new Callback<List<TicketSummary>>() {
        @Override public void onResponse(Call<List<TicketSummary>> call, Response<List<TicketSummary>> resp) {
            if (resp.isSuccessful() && resp.body() != null) {
                adapter.setItems(resp.body());
            } else {
                Toast.makeText(TicketListActivity.this,
                        "no se pudo cargar la lista (code " + resp.code() + ")",
                        Toast.LENGTH_SHORT).show();
            }
        }
        @Override public void onFailure(Call<List<TicketSummary>> call, Throwable t) {
            Toast.makeText(TicketListActivity.this, "error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
        }
    };

    private void doAction() {
        Long id = adapter.getSelectedId();
        if (id == null) {
            Toast.makeText(this, "Mantén presionado un ticket para seleccionarlo", Toast.LENGTH_SHORT).show();
            return;
        }
        boolean isAdmin = "ADMIN".equalsIgnoreCase(role);
        if (!isAdmin) {
            Toast.makeText(this, "Solo ADMIN puede mover/restaurar", Toast.LENGTH_SHORT).show();
            return;
        }
        ApiService api = ApiClient.service(this);
        Call<Void> call = showTrash ? api.restore(id) : api.trash(id);
        call.enqueue(new Callback<Void>() {
            @Override public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(TicketListActivity.this,
                            showTrash ? "Restaurado" : "Enviado a papelera",
                            Toast.LENGTH_SHORT).show();
                    adapter.clearSelection();
                    loadTickets();
                } else {
                    Toast.makeText(TicketListActivity.this,
                            "Acción no realizada (code " + response.code() + ")",
                            Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(TicketListActivity.this, "error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
