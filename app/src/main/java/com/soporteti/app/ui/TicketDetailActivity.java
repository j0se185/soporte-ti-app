package com.soporteti.app.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.soporteti.app.R;
import com.soporteti.app.dto.AddCommentRequest;
import com.soporteti.app.dto.ApiUser;
import com.soporteti.app.dto.CommentDTO;
import com.soporteti.app.dto.TicketDetail;
import com.soporteti.app.dto.VerifyRequest;
import com.soporteti.app.net.ApiClient;
import com.soporteti.app.net.ApiService;
import com.soporteti.app.util.RoleStore;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TicketDetailActivity extends BaseMenuActivity {

    private Spinner spRequester;
    private Spinner spAssignee;
    private EditText etSolution;
    private MaterialButton btnSaveSolution;
    private MaterialButton btnApprove;
    private View progress;

    // Cabecera
    private TextView tvDate;
    private TextView tvTitle;
    private TextView tvLocation;
    private TextView tvStatus;   // <-- NUEVO

    private long ticketId;
    private TicketDetail current;

    private final List<ApiUser> allUsers = new ArrayList<>();
    private final List<ApiUser> techs = new ArrayList<>();
    private ArrayAdapter<String> requesterAdapter;
    private ArrayAdapter<String> assigneeAdapter;

    private boolean loadedDetail = false;
    private boolean loadedUsers = false;
    private boolean loadedTechs = false;
    private String role = "USER";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket_detail);

        // Toolbar + título (hereda el menú de BaseMenuActivity)
        MaterialToolbar tb = findViewById(R.id.toolbar);
        if (tb != null) {
            setSupportActionBar(tb);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Edición de ticket");
            }
        }

        role = RoleStore.get(this); // ADMIN | TECH | USER

        ticketId = getIntent().getLongExtra("id", -1L);
        if (ticketId <= 0) {
            Toast.makeText(this, "id inválido", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ======== Views ========
        tvDate     = findViewById(R.id.tvDate);
        tvTitle    = findViewById(R.id.tvTitle);
        tvLocation = findViewById(R.id.tvLocation);
        tvStatus   = findViewById(R.id.tvStatus); // <-- NUEVO

        spRequester = findViewById(R.id.spRequester);
        spAssignee  = findViewById(R.id.spAssignee);
        etSolution  = findViewById(R.id.etSolution);
        btnSaveSolution = findViewById(R.id.btnSaveSolution);
        btnApprove = findViewById(R.id.btnApprove);
        progress = findViewById(R.id.progress);

        requesterAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new ArrayList<>());
        assigneeAdapter  = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new ArrayList<>());
        spRequester.setAdapter(requesterAdapter);
        spAssignee.setAdapter(assigneeAdapter);

        btnSaveSolution.setOnClickListener(v -> doSaveSolution());
        btnApprove.setOnClickListener(v -> doApprove());

        loadDetail();

        if (isAdmin()) {
            loadAllUsers(); // sólo ADMIN
            loadTechs();    // sólo ADMIN
        } else {
            loadedUsers = true;
            loadedTechs = true;
        }
    }

    private boolean isAdmin(){ return "ADMIN".equalsIgnoreCase(role); }
    private boolean isTech(){ return "TECH".equalsIgnoreCase(role); }

    // ===== CARGAS =====
    private void loadDetail() {
        setLoading(true);
        ApiService api = ApiClient.service(this);
        api.ticketDetail(ticketId).enqueue(new Callback<TicketDetail>() {
            @Override public void onResponse(Call<TicketDetail> call, Response<TicketDetail> resp) {
                setLoading(false);
                if (resp.isSuccessful() && resp.body() != null) {
                    current = resp.body();
                    loadedDetail = true;
                    bindTicket(current);

                    if (!isAdmin()) {
                        requesterAdapter.clear();
                        assigneeAdapter.clear();
                        requesterAdapter.add(safe(displayName(current.user), current.userName));
                        assigneeAdapter.add(safe(displayName(current.assignee), current.assigneeName));
                        requesterAdapter.notifyDataSetChanged();
                        assigneeAdapter.notifyDataSetChanged();
                    }

                    tryBindSpinners();
                } else {
                    Toast.makeText(TicketDetailActivity.this, "No se pudo cargar (code " + resp.code() + ")", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
            @Override public void onFailure(Call<TicketDetail> call, Throwable t) {
                setLoading(false);
                Toast.makeText(TicketDetailActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void loadAllUsers() {
        ApiService api = ApiClient.service(this);
        api.adminListUsers(null).enqueue(new Callback<List<ApiUser>>() {
            @Override public void onResponse(Call<List<ApiUser>> call, Response<List<ApiUser>> resp) {
                if (resp.isSuccessful() && resp.body() != null) {
                    allUsers.clear();
                    allUsers.addAll(resp.body());
                    requesterAdapter.clear();
                    requesterAdapter.addAll(mapDisplayNames(allUsers));
                    requesterAdapter.notifyDataSetChanged();
                    loadedUsers = true;
                    tryBindSpinners();
                } else {
                    Toast.makeText(TicketDetailActivity.this, "No se pudieron cargar usuarios (code " + resp.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<List<ApiUser>> call, Throwable t) {
                Toast.makeText(TicketDetailActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTechs() {
        ApiService api = ApiClient.service(this);
        api.adminListTechs().enqueue(new Callback<List<ApiUser>>() {
            @Override public void onResponse(Call<List<ApiUser>> call, Response<List<ApiUser>> resp) {
                if (resp.isSuccessful() && resp.body() != null) {
                    techs.clear();
                    techs.addAll(resp.body());
                    assigneeAdapter.clear();
                    assigneeAdapter.addAll(mapDisplayNames(techs));
                    assigneeAdapter.notifyDataSetChanged();
                    loadedTechs = true;
                    tryBindSpinners();
                } else {
                    Toast.makeText(TicketDetailActivity.this, "No se pudieron cargar técnicos (code " + resp.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<List<ApiUser>> call, Throwable t) {
                Toast.makeText(TicketDetailActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ===== BIND =====
    private void bindTicket(TicketDetail t) {
        if (t == null) return;

        // Cabecera
        String rawDate = firstNonEmpty(t.created_at, t.createdAt, t.updated_at, t.updatedAt);
        if (tvDate != null)     tvDate.setText(formatDateShort(rawDate, "—"));
        if (tvTitle != null)    tvTitle.setText(t.displayTitle().isEmpty() ? "—" : t.displayTitle());
        if (tvLocation != null) tvLocation.setText(isEmpty(t.location) ? "—" : t.location);
        if (tvStatus != null)   tvStatus.setText(toSpanishStatus(t.status)); // <-- NUEVO

        boolean isResolved = "RESOLVED".equalsIgnoreCase(safe(t.status));
        boolean isClosed   = "CLOSED".equalsIgnoreCase(safe(t.status));

        boolean canEditRequester = isAdmin() && !isClosed;
        boolean canEditAssignee  = isAdmin() && !isClosed;
        boolean canEditSolution  = !isClosed && (isAdmin() || isTech());

        etSolution.setEnabled(canEditSolution);
        btnSaveSolution.setEnabled(canEditSolution);

        spRequester.setEnabled(canEditRequester);
        spAssignee.setEnabled(canEditAssignee);

        btnApprove.setVisibility(isAdmin() && isResolved && !isClosed ? View.VISIBLE : View.GONE);

        etSolution.setText(extractSolution(t));
    }

    private CharSequence toSpanishStatus(String status){
        if (status == null) return "—";
        switch (status.toUpperCase()) {
            case "NEW":          return "Nuevo";
            case "IN_PROGRESS":  return "En progreso";
            case "RESOLVED":     return "Resuelto";
            case "CLOSED":       return "Cerrado";
            default:             return status;
        }
    }

    private void tryBindSpinners() {
        if (!(loadedDetail && loadedUsers && loadedTechs) || current == null) return;

        String requesterName = safe(displayName(current.user), current.userName);
        String assigneeName  = safe(displayName(current.assignee), current.assigneeName);

        int reqIdx = indexByName(requesterAdapter, requesterName);
        if (reqIdx >= 0) spRequester.setSelection(reqIdx);

        int asgIdx = indexByName(assigneeAdapter, assigneeName);
        if (asgIdx >= 0) spAssignee.setSelection(asgIdx);
    }

    // ===== ACCIONES =====
    private void doSaveSolution() {
        String text = etSolution.getText() != null ? etSolution.getText().toString().trim() : "";
        if (TextUtils.isEmpty(text)) { Toast.makeText(this, "Escribe la solución", Toast.LENGTH_SHORT).show(); return; }

        setLoading(true);
        ApiService api = ApiClient.service(this);
        api.resolve(ticketId, new AddCommentRequest(text)).enqueue(new Callback<TicketDetail>() {
            @Override public void onResponse(Call<TicketDetail> call, Response<TicketDetail> resp) {
                setLoading(false);
                if (resp.isSuccessful()) {
                    Toast.makeText(TicketDetailActivity.this, "Solución guardada", Toast.LENGTH_SHORT).show();
                    loadDetail();
                } else {
                    Toast.makeText(TicketDetailActivity.this, "No se pudo guardar (code " + resp.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<TicketDetail> call, Throwable t) {
                setLoading(false);
                Toast.makeText(TicketDetailActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void doApprove() {
        setLoading(true);
        ApiService api = ApiClient.service(this);
        api.verify(ticketId, new VerifyRequest(true, null)).enqueue(new Callback<TicketDetail>() {
            @Override public void onResponse(Call<TicketDetail> call, Response<TicketDetail> resp) {
                setLoading(false);
                if (resp.isSuccessful()) {
                    Toast.makeText(TicketDetailActivity.this, "Ticket cerrado", Toast.LENGTH_SHORT).show();
                    loadDetail();
                } else {
                    Toast.makeText(TicketDetailActivity.this, "No se pudo cerrar (code " + resp.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<TicketDetail> call, Throwable t) {
                setLoading(false);
                Toast.makeText(TicketDetailActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ===== HELPERS =====
    private void setLoading(boolean b) {
        if (progress != null) progress.setVisibility(b ? View.VISIBLE : View.GONE);
        if (btnSaveSolution != null) btnSaveSolution.setEnabled(!b && etSolution.isEnabled());
        if (btnApprove != null && btnApprove.getVisibility() == View.VISIBLE) btnApprove.setEnabled(!b);
    }

    private static String displayName(ApiUser u) {
        if (u == null) return null;
        if (u.full_name != null && !u.full_name.trim().isEmpty()) return u.full_name.trim();
        if (u.username != null) return u.username;
        return "-";
    }

    private static String safe(String... opts) {
        for (String s : opts) { if (s != null && !s.trim().isEmpty()) return s.trim(); }
        return "";
    }

    private String extractSolution(TicketDetail t) {
        try {
            if (t != null && t.comments != null && !t.comments.isEmpty()) {
                List<CommentDTO> list = t.comments;
                for (int i = list.size() - 1; i >= 0; i--) {
                    CommentDTO c = list.get(i);
                    String txt = null;
                    if (c != null) {
                        if (c.text != null) txt = c.text;
                        else if (c.message != null) txt = c.message;
                        else if (c.body != null) txt = c.body;
                        else if (c.comment != null) txt = c.comment;
                        else if (c.content != null) txt = c.content;
                    }
                    if (txt != null && !txt.trim().isEmpty()) return txt.trim();
                }
            }
        } catch (Throwable ignore) { }
        return "";
    }

    private int indexByName(ArrayAdapter<String> adapter, String name) {
        if (adapter == null || name == null) return -1;
        for (int i = 0; i < adapter.getCount(); i++) {
            if (name.equalsIgnoreCase(adapter.getItem(i))) return i;
        }
        return -1;
    }

    private List<String> mapDisplayNames(List<ApiUser> users) {
        List<String> names = new ArrayList<>();
        if (users == null) return names;
        for (ApiUser u : users) {
            String n = displayName(u);
            names.add(n == null ? "-" : n);
        }
        return names;
    }

    // ---- helpers adicionales para fecha ----
    private static boolean isEmpty(String s){ return s == null || s.trim().isEmpty(); }

    private static String firstNonEmpty(String... arr){
        if (arr == null) return null;
        for (String s : arr) if (!isEmpty(s)) return s;
        return null;
    }

    private String formatDateShort(String iso, String fallback){
        try {
            if (isEmpty(iso)) return fallback;
            // esperado: 2025-09-14T16:30:00
            String s = iso.replace('T',' ');
            // “YYYY-MM-DD HH:MM”
            if (s.length() >= 16) s = s.substring(0,16);
            return s;
        } catch (Exception e) {
            return fallback;
        }
    }
}
