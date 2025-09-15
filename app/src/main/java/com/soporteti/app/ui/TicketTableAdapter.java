package com.soporteti.app.ui;

import android.graphics.Typeface;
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

public class TicketTableAdapter extends RecyclerView.Adapter<TicketTableAdapter.VH> {

    public interface OnItemClick { void onClick(TicketSummary item); }
    public interface OnItemLongClick { void onSelect(TicketSummary item); }

    private final List<TicketSummary> data = new ArrayList<>();
    private final OnItemClick click;
    private final OnItemLongClick longClick;
    private Long selectedId = null;

    public TicketTableAdapter(OnItemClick c, OnItemLongClick l) {
        this.click = c;
        this.longClick = l;
        setHasStableIds(true);
    }

    public void setItems(List<TicketSummary> items) {
        data.clear();
        if (items != null) data.addAll(items);
        notifyDataSetChanged();
    }

    public Long getSelectedId() { return selectedId; }
    public void clearSelection() { selectedId = null; notifyDataSetChanged(); }

    @Override public long getItemId(int position) {
        TicketSummary it = data.get(position);
        return (it != null && it.id != null) ? it.id : RecyclerView.NO_ID;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ticket_table, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        TicketSummary it = data.get(pos);

        // ID visible nuevamente
        h.cId.setText(String.valueOf(it.id != null ? it.id : -1));

        h.cTitle.setText(safe(it.title));

        // FECHA APERTURA formateada yyyy-MM-dd HH:mm (tomada de createdAt)
        h.cCreated.setText(formatDate(it.createdAt));

        h.cPlace.setText(safe(it.location));
        h.cTech.setText(safe(it.assigneeName));
        h.cUser.setText(safe(it.userName));

        boolean sel = (selectedId != null && it.id != null && selectedId.equals(it.id));
        h.itemView.setBackgroundColor(sel ? 0x203F51B5 : 0x00000000);
        h.cId.setTypeface(null, sel ? Typeface.BOLD : Typeface.NORMAL);

        h.cTitle.setOnClickListener(v -> { if (click != null) click.onClick(it); });

        h.itemView.setOnLongClickListener(v -> {
            selectedId = it.id;
            notifyDataSetChanged();
            if (longClick != null) longClick.onSelect(it);
            return true;
        });

        h.itemView.setOnClickListener(null);
    }

    @Override public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView cId, cTitle, cCreated, cTech, cUser, cPlace;
        VH(@NonNull View v) {
            super(v);
            cId      = v.findViewById(R.id.cId);
            cTitle   = v.findViewById(R.id.cTitle);
            cCreated = v.findViewById(R.id.cCreated);
            cPlace   = v.findViewById(R.id.cPlace);
            cTech    = v.findViewById(R.id.cTech);
            cUser    = v.findViewById(R.id.cUser);
        }
    }

    private static String safe(String s) { return (s == null || s.isEmpty()) ? "-" : s; }

    /** Convierte ISO a "yyyy-MM-dd HH:mm". */
    private static String formatDate(String iso) {
        if (iso == null || iso.isEmpty()) return "-";
        String s = iso.trim();
        int z = s.indexOf('Z');          if (z > 0) s = s.substring(0, z);
        int dot = s.indexOf('.');        if (dot > 0) s = s.substring(0, dot);
        s = s.replace('T', ' ');
        return (s.length() >= 16) ? s.substring(0, 16) : s;
    }
}
