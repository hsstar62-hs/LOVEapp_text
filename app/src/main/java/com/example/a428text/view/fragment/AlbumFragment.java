package com.example.a428text.view.fragment;

import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.a428text.LoveStationApp;
import com.example.a428text.databinding.FragmentAlbumBinding;
import com.example.a428text.model.entity.AlbumPhoto;
import com.example.a428text.view.adapter.AlbumAdapter;
import com.example.a428text.viewmodel.AlbumViewModel;

public class AlbumFragment extends Fragment {

    private FragmentAlbumBinding binding;
    private AlbumViewModel vm;
    private AlbumAdapter adapter;
    private long userId;

    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::onImagePicked);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAlbumBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        userId = ((LoveStationApp) requireActivity().getApplication()).getRepository()
                .getSessionManager().getUserId();
        vm = new ViewModelProvider(this).get(AlbumViewModel.class);
        adapter = new AlbumAdapter(photo -> new AlertDialog.Builder(requireContext())
                .setTitle("删除这张照片？")
                .setPositiveButton("删除", (d, w) -> vm.removePhoto(photo))
                .setNegativeButton(android.R.string.cancel, null)
                .show());
        binding.recycler.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.recycler.setAdapter(adapter);
        vm.photos(userId).observe(getViewLifecycleOwner(), adapter::submitList);
        binding.fabAdd.setOnClickListener(v -> pickImage.launch("image/*"));
    }

    private void onImagePicked(@Nullable Uri uri) {
        if (uri == null) return;
        final EditText input = new EditText(requireContext());
        input.setHint(com.example.a428text.R.string.hint_caption);
        new AlertDialog.Builder(requireContext())
                .setTitle("添加相册")
                .setView(input)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    String cap = input.getText() != null ? input.getText().toString().trim() : "";
                    vm.addPhoto(userId, uri.toString(), cap.isEmpty() ? "我们的瞬间" : cap);
                    Toast.makeText(requireContext(), "已添加", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
