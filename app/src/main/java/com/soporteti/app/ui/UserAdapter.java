package com.soporteti.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.soporteti.app.R;
import com.soporteti.app.dto.ApiUser;

import java.util.ArrayList;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.VH> {

    public interface OnUserClick { void onClick(ApiUser u); }

    private final List<ApiUser> data = new ArrayList<>();
    private final OnUserClick onClick;

    public UserAdapter(List<ApiUser> initial, OnUserClick onClick){
        if(initial != null) data.addAll(initial);
        this.onClick = onClick;
        setHasStableIds(true); // <— importante para que jamás “salte” el id
    }

    public void setItems(List<ApiUser> items){
        data.clear();
        if(items != null) data.addAll(items);
        notifyDataSetChanged();
    }

    @Override public long getItemId(int position) {
        ApiUser u = data.get(position);
        return (u != null && u.id != null) ? u.id : RecyclerView.NO_ID;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        ApiUser u = data.get(pos);
        Long id = u.id != null ? u.id : -1L;
        h.tvId.setText(String.valueOf(id));

        String full = u.full_name != null ? u.full_name.trim() : "";
        String first = full, last = "";
        int i = full.indexOf(' ');
        if (i > 0) { first = full.substring(0, i); last = full.substring(i + 1); }

        h.tvName.setText(first);
        h.tvLast.setText(last);
        h.tvRole.setText(u.role != null ? u.role : "-");
        h.tvActive.setText("sí"); // si luego agregas campo “active”, cámbialo aquí

        h.itemView.setOnClickListener(v -> {
            if(onClick != null) onClick.onClick(u); // <— pasa el objeto (con id real)
        });
    }

    @Override public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvId, tvName, tvLast, tvRole, tvActive;
        VH(@NonNull View v) {
            super(v);
            tvId = v.findViewById(R.id.tvId);
            tvName = v.findViewById(R.id.tvName);
            tvLast = v.findViewById(R.id.tvLast);
            tvRole = v.findViewById(R.id.tvRole);
            tvActive = v.findViewById(R.id.tvActive);
        }
    }
}
