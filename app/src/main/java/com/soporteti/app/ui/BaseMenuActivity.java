package com.soporteti.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.Gravity;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import com.soporteti.app.R;
import com.soporteti.app.util.RoleStore;
import com.soporteti.app.util.TokenStore;

public abstract class BaseMenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_main, menu);

        // --- Forzar tinte blanco del icono (soluciona "icono invisible") ---
        MenuItem user = menu.findItem(R.id.action_user);
        if (user != null) {
            var icon = AppCompatResources.getDrawable(this, R.drawable.ic_user);
            if (icon != null) {
                var wrapped = DrawableCompat.wrap(icon.mutate());
                DrawableCompat.setTint(wrapped, ContextCompat.getColor(this, R.color.white));
                user.setIcon(wrapped);
            }
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_user) {
            showUserPopup();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showUserPopup() {
        // Anclamos el popup a la toolbar con id @id/toolbar (asegúrate de tenerla en tu layout)
        View anchor = findViewById(R.id.toolbar);
        if (anchor == null) {
            Toast.makeText(this, "No se encontró la toolbar para el menú", Toast.LENGTH_SHORT).show();
            return;
        }

        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_user_popup, popup.getMenu());
        popup.setGravity(Gravity.END);
        popup.setOnMenuItemClickListener(mi -> {
            int mid = mi.getItemId();
            if (mid == R.id.mnu_prefs) {
                startActivity(new Intent(this, UserDetailActivity.class));
                return true;
            }
            if (mid == R.id.mnu_logout) {
                try { TokenStore.clear(this); } catch (Exception ignored) {}
                try { RoleStore.clear(this); } catch (Exception ignored) {}
                Intent i = new Intent(this, LoginActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                return true;
            }
            return false;
        });
        popup.show();
    }
}
