package com.example.a428text.view.auth;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.a428text.databinding.ActivityRegisterBinding;
import com.example.a428text.viewmodel.AuthViewModel;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private AuthViewModel vm;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.rootRegister, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        vm = new ViewModelProvider(this).get(AuthViewModel.class);
        vm.getRegisterSuccess().observe(this, ok -> {
            if (Boolean.TRUE.equals(ok)) {
                Toast.makeText(this, "注册成功，请登录", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
        vm.getToastMessage().observe(this, msg -> {
            if (msg != null && !msg.isEmpty()) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnRegister.setOnClickListener(v -> {
            String u = binding.inputUsername.getText() != null
                    ? binding.inputUsername.getText().toString().trim() : "";
            String p = binding.inputPassword.getText() != null
                    ? binding.inputPassword.getText().toString() : "";
            String n = binding.inputNickname.getText() != null
                    ? binding.inputNickname.getText().toString().trim() : "";
            String partner = binding.inputPartner.getText() != null
                    ? binding.inputPartner.getText().toString().trim() : "";
            if (u.isEmpty() || p.isEmpty() || n.isEmpty()) {
                Toast.makeText(this, "请填写用户名、密码与昵称", Toast.LENGTH_SHORT).show();
                return;
            }
            vm.register(u, p, n, partner);
        });
    }
}
