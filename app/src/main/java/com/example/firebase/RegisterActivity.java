package com.example.firebase;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * RegisterActivity - регистрация пользователя.
 * Создает аккаунт в FirebaseAuth и сохраняет объект User в Realtime Database под /users/{uid}
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword;
    private Button btnRegister;
    private FirebaseAuth mAuth;
    private ProgressDialog progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmailReg);
        etPassword = findViewById(R.id.etPasswordReg);
        btnRegister = findViewById(R.id.btnRegister);

        mAuth = FirebaseAuth.getInstance();
        progress = new ProgressDialog(this);
        progress.setMessage("Регистрация...");

        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etName.setError("Введите имя");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Введите email");
            return;
        }
        if (TextUtils.isEmpty(pass) || pass.length() < 6) {
            etPassword.setError("Пароль минимум 6 символов");
            return;
        }

        progress.show();
        mAuth.createUserWithEmailAndPassword(email, pass)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Получаем uid созданного юзера
                        String uid = mAuth.getCurrentUser().getUid();
                        String registrationDate = new SimpleDateFormat(
                                "yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

                        User user = new User(name, email, registrationDate);

                        // Сохраняем в Realtime Database: /users/{uid}
                        FirebaseDatabase.getInstance()
                                .getReference("users")
                                .child(uid)
                                .setValue(user)
                                .addOnCompleteListener(dbTask -> {
                                    progress.dismiss();
                                    if (dbTask.isSuccessful()) {
                                        Toast.makeText(RegisterActivity.this, "Регистрация успешна", Toast.LENGTH_SHORT).show();
                                        // Переходим в MainActivity
                                        startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                                        finish();
                                    } else {
                                        Toast.makeText(RegisterActivity.this, "Ошибка записи в базу: " + dbTask.getException(), Toast.LENGTH_LONG).show();
                                    }
                                });

                    } else {
                        progress.dismiss();
                        Toast.makeText(RegisterActivity.this, "Ошибка регистрации: " + task.getException(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
