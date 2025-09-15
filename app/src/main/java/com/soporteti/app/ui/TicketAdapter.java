package com.soporteti.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.soporteti.app.R;
import com.soporteti.app.dto.TicketSummary;

import java.util.ArrayList;
import java.util.List;

public class TicketAdapter extends RecyclerView.Adapter<TicketAdapter.VH> {

    public interface OnItemClick { void onClick(TicketSummary item); }

    private final List<TicketSummary> data = new ArrayList<>();
    private final OnItemClick cb;

    public TicketAdapter(OnItemClick cb) {
        this.cb = cb;
    }

    public void setItems(List<TicketSummary> items) {
        data.clear();
        if (items != null) data.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ticket, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        TicketSummary it = data.get(pos);
        h.tvTitle.setText(it.title != null ? it.title : "(sin título)");

        String meta = "estado: " + safe(it.status)
                + " • prioridad: " + safe(it.priority)
                + " • act: " + safe(it.updatedAt);   // <-- usar updatedAt

        h.tvMeta.setText(meta);

        h.itemView.setOnClickListener(v -> {
            if (cb != null) cb.onClick(it);
        });
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvMeta;
        VH(@NonNull View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvMeta  = v.findViewById(R.id.tvMeta);
        }
    }

    private static String safe(String s) { return s == null ? "-" : s; }
}
