package com.wadsiajdioas.healthmate.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.wadsiajdioas.healthmate.R;
import com.wadsiajdioas.healthmate.data.HealthDatabase;
import com.wadsiajdioas.healthmate.model.HealthRecord;

import java.util.ArrayList;
import java.util.List;

/** 记录页：显示全部记录，可新增和删除。 */
public class RecordFragment extends Fragment {

    private HealthDatabase db;
    private List<HealthRecord> records;
    private RecordAdapter adapter;
    private TextView tvEmpty, tvCount;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_record, container, false);
        db = new HealthDatabase(requireContext());
        records = new ArrayList<>();

        tvEmpty = v.findViewById(R.id.tvEmpty);
        tvCount = v.findViewById(R.id.tvRecordCount);
        RecyclerView rv = v.findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new RecordAdapter(records, this::confirmDelete);
        rv.setAdapter(adapter);

        v.findViewById(R.id.fabAdd).setOnClickListener(x -> showAddDialog());
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        records.clear();
        records.addAll(db.getAll());
        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(records.isEmpty() ? View.VISIBLE : View.GONE);
        tvCount.setText("共 " + records.size() + " 条记录");
    }

    private void showAddDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_record, null);
        android.widget.Spinner spinnerType = dialogView.findViewById(R.id.spinnerType);
        EditText etValue = dialogView.findViewById(R.id.etValue);
        EditText etNote = dialogView.findViewById(R.id.etNote);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.record_add)
                .setView(dialogView)
                .setNegativeButton(R.string.record_cancel, null)
                .setPositiveButton(R.string.record_save, (d, w) -> {
                    String s = etValue.getText().toString().trim();
                    if (s.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.record_invalid, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        float value = Float.parseFloat(s);
                        if (value <= 0) throw new NumberFormatException();
                        String[] types = {HealthRecord.TYPE_STEPS, HealthRecord.TYPE_WATER,
                                HealthRecord.TYPE_SLEEP, HealthRecord.TYPE_WEIGHT};
                        String type = types[spinnerType.getSelectedItemPosition()];
                        db.insert(new HealthRecord(type, value,
                                etNote.getText().toString().trim(), System.currentTimeMillis()));
                        Toast.makeText(requireContext(), R.string.record_saved, Toast.LENGTH_SHORT).show();
                        reload();
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), R.string.record_invalid, Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void confirmDelete(HealthRecord record) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.record_delete)
                .setMessage("确定删除这条记录吗？")
                .setNegativeButton(R.string.record_cancel, null)
                .setPositiveButton(R.string.record_delete, (d, w) -> {
                    db.delete(record.getId());
                    Toast.makeText(requireContext(), R.string.record_deleted, Toast.LENGTH_SHORT).show();
                    reload();
                })
                .show();
    }
}
