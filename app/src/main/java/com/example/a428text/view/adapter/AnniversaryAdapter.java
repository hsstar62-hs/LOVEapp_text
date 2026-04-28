package com.example.a428text.view.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;

import com.example.a428text.databinding.ItemAnniversaryBinding;
import com.example.a428text.model.entity.Anniversary;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AnniversaryAdapter extends ListAdapter<Anniversary, AnniversaryAdapter.VH> {

    public interface Listener {
        void onDelete(Anniversary item);
    }

    private final Listener listener;
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);

    public AnniversaryAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Anniversary> DIFF =
            new DiffUtil.ItemCallback<Anniversary>() {
                @Override
                public boolean areItemsTheSame(@NonNull Anniversary a, @NonNull Anniversary b) {
                    return a.getId() == b.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Anniversary a, @NonNull Anniversary b) {
                    return a.getTitle().equals(b.getTitle()) && a.getDateMillis() == b.getDateMillis();
                }
            };

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemAnniversaryBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Anniversary a = getItem(position);
        holder.binding.title.setText(a.getTitle());
        holder.binding.date.setText(sdf.format(new Date(a.getDateMillis())));
        holder.binding.btnDelete.setOnClickListener(v -> listener.onDelete(a));
    }

    static class VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        final ItemAnniversaryBinding binding;

        VH(ItemAnniversaryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
