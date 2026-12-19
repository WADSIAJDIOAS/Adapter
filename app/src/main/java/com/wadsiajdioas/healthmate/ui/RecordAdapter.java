package com.wadsiajdioas.healthmate.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.wadsiajdioas.healthmate.R;
import com.wadsiajdioas.healthmate.model.HealthRecord;
import com.wadsiajdioas.healthmate.util.HealthUtils;

import java.util.List;
import java.util.Locale;

/** 记录列表适配器。 */
public class RecordAdapter extends RecyclerView.Adapter<RecordAdapter.ViewHolder> {

    public interface OnDeleteListener {
        void onDelete(HealthRecord record);
    }

    private final List<HealthRecord> records;
    private final OnDeleteListener listener;

    public RecordAdapter(List<HealthRecord> records, OnDeleteListener listener) {
        this.records = records;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_record, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        HealthRecord r = records.get(position);
        String type = r.getType();
        String label;
        String icon;
        String valueText;
        if (HealthRecord.TYPE_STEPS.equals(type)) {
            label = "步数"; icon = "👟";
            valueText = String.format(Locale.getDefault(), "%d 步", (int) r.getValue());
        } else if (HealthRecord.TYPE_WATER.equals(type)) {
            label = "饮水"; icon = "💧";
            valueText = String.format(Locale.getDefault(), "%d ml", (int) r.getValue());
        } else if (HealthRecord.TYPE_SLEEP.equals(type)) {
            label = "睡眠"; icon = "😴";
            valueText = String.format(Locale.getDefault(), "%.1f h", r.getValue());
        } else {
            label = "体重"; icon = "⚖️";
            valueText = String.format(Locale.getDefault(), "%.1f kg", r.getValue());
        }
        h.tvIcon.setText(icon);
        h.tvType.setText(label);
        h.tvNote.setText(r.getNote() == null || r.getNote().isEmpty() ? "—" : r.getNote());
        h.tvValue.setText(valueText);
        h.tvTime.setText(HealthUtils.formatDateTime(r.getTimestamp()));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(r));
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvIcon, tvType, tvNote, tvValue, tvTime;
        ImageButton btnDelete;

        ViewHolder(View v) {
            super(v);
            tvIcon = v.findViewById(R.id.tvIcon);
            tvType = v.findViewById(R.id.tvType);
            tvNote = v.findViewById(R.id.tvNote);
            tvValue = v.findViewById(R.id.tvValue);
            tvTime = v.findViewById(R.id.tvTime);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
