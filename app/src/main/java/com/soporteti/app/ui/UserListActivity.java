package com.soporteti.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.soporteti.app.R;
import com.soporteti.app.dto.ApiUser;
import com.soporteti.app.net.ApiClient;
import com.soporteti.app.net.ApiService;
import com.soporteti.app.util.RoleStore;
import com.soporteti.app.util.TokenStore;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserListActivity extends AppCompatActivity {

    private View progress;
    private UserAdapter adapter;
    private DrawerLayout drawer;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_list);

        // Toolbar + menú logout
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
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

        // Drawer + navegación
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
            if (item.getItemId() == R.id.nav_users) return true;
            if (item.getItemId() == R.id.nav_tickets) {
                startActivity(new Intent(this, TicketListActivity.class));
                return true;
            }
            return false;
        });

        // Lista
        progress = findViewById(R.id.progress);

        RecyclerView rv = findViewById(R.id.rvUsers);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UserAdapter(new ArrayList<>(), u -> {
            Intent i = new Intent(this, UserDetailActivity.class);
            i.putExtra("id", u.id);
            startActivity(i);
        });
        rv.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAddUser);
        fab.setOnClickListener(v -> startActivity(new Intent(this, CreateUserActivity.class)));
    }

    @Override protected void onResume() {
        super.onResume();
        loadUsers();
    }

    private void setLoading(boolean b){
        if (progress != null) progress.setVisibility(b ? View.VISIBLE : View.GONE);
    }

    private void loadUsers(){
        setLoading(true);
        ApiService api = ApiClient.service(this);
        api.adminListUsers(null).enqueue(new Callback<List<ApiUser>>() {
            @Override public void onResponse(Call<List<ApiUser>> call, Response<List<ApiUser>> resp) {
                setLoading(false);
                if (resp.isSuccessful() && resp.body() != null) {
                    adapter.setItems(resp.body());
                } else {
                    Toast.makeText(UserListActivity.this, "no se pudieron cargar usuarios (code "+resp.code()+")", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<List<ApiUser>> call, Throwable t) {
                setLoading(false);
                Toast.makeText(UserListActivity.this, "error de red: "+t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
