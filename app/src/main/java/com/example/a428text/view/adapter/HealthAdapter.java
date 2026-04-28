package com.example.a428text.view.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;

import com.example.a428text.databinding.ItemHealthBinding;
import com.example.a428text.model.entity.HealthRecord;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HealthAdapter extends ListAdapter<HealthRecord, HealthAdapter.VH> {

    private final SimpleDateFormat sdf = new SimpleDateFormat("MM-dd HH:mm", Locale.CHINA);

    public HealthAdapter() {
        super(DIFF);
    }

    private static final DiffUtil.ItemCallback<HealthRecord> DIFF =
            new DiffUtil.ItemCallback<HealthRecord>() {
                @Override
                public boolean areItemsTheSame(@NonNull HealthRecord a, @NonNull HealthRecord b) {
                    return a.getId() == b.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull HealthRecord a, @NonNull HealthRecord b) {
                    return a.getSteps() == b.getSteps()
                            && a.getHeartRate() == b.getHeartRate()
                            && a.getRecordedAt() == b.getRecordedAt();
                }
            };

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemHealthBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        HealthRecord r = getItem(position);
        holder.binding.summary.setText(
                "步数 " + r.getSteps() + " · 心率 " + r.getHeartRate() + " · "
                        + sdf.format(new Date(r.getRecordedAt())));
        holder.binding.note.setText(r.getSyncNote() != null ? r.getSyncNote() : "");
    }

    static class VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        final ItemHealthBinding binding;

        VH(ItemHealthBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
