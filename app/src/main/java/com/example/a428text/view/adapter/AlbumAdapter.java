package com.example.a428text.view.adapter;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;

import com.example.a428text.databinding.ItemAlbumPhotoBinding;
import com.example.a428text.model.entity.AlbumPhoto;

public class AlbumAdapter extends ListAdapter<AlbumPhoto, AlbumAdapter.VH> {

    public interface Listener {
        void onDelete(AlbumPhoto photo);
    }

    private final Listener listener;

    public AlbumAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<AlbumPhoto> DIFF =
            new DiffUtil.ItemCallback<AlbumPhoto>() {
                @Override
                public boolean areItemsTheSame(@NonNull AlbumPhoto a, @NonNull AlbumPhoto b) {
                    return a.getId() == b.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull AlbumPhoto a, @NonNull AlbumPhoto b) {
                    return a.getUriString().equals(b.getUriString())
                            && String.valueOf(a.getCaption()).equals(String.valueOf(b.getCaption()));
                }
            };

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAlbumPhotoBinding b = ItemAlbumPhotoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        AlbumPhoto p = getItem(position);
        holder.binding.image.setImageURI(Uri.parse(p.getUriString()));
        holder.binding.caption.setText(p.getCaption());
        holder.binding.getRoot().setOnLongClickListener(v -> {
            listener.onDelete(p);
            return true;
        });
    }

    static class VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        final ItemAlbumPhotoBinding binding;

        VH(ItemAlbumPhotoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
