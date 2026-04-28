package com.example.a428text.view.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;

import com.example.a428text.databinding.ItemDiaryBinding;
import com.example.a428text.model.entity.DiaryEntry;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DiaryAdapter extends ListAdapter<DiaryEntry, DiaryAdapter.VH> {

    public interface Listener {
        void onDelete(DiaryEntry entry);
    }

    private final Listener listener;
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA);

    public DiaryAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<DiaryEntry> DIFF =
            new DiffUtil.ItemCallback<DiaryEntry>() {
                @Override
                public boolean areItemsTheSame(@NonNull DiaryEntry a, @NonNull DiaryEntry b) {
                    return a.getId() == b.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull DiaryEntry a, @NonNull DiaryEntry b) {
                    return a.getTitle().equals(b.getTitle())
                            && String.valueOf(a.getContent()).equals(String.valueOf(b.getContent()))
                            && a.getCreatedAt() == b.getCreatedAt();
                }
            };

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemDiaryBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        DiaryEntry e = getItem(position);
        holder.binding.title.setText(e.getTitle());
        holder.binding.content.setText(e.getContent());
        holder.binding.time.setText(sdf.format(new Date(e.getCreatedAt())));
        holder.binding.btnDelete.setOnClickListener(v -> listener.onDelete(e));
    }

    static class VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        final ItemDiaryBinding binding;

        VH(ItemDiaryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
