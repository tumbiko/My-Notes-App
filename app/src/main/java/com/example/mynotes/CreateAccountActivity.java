package com.example.mynotes;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Firebase;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class CreateAccountActivity extends AppCompatActivity {

    EditText email, password, password_confirm;
    Button forget_password, create_account_btn, login;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_account);

        // Ensure 'EdgeToEdge' is correctly implemented
        // EdgeToEdge.enable(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        forget_password = findViewById(R.id.forget_password);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        password_confirm = findViewById(R.id.password_confirm);
        create_account_btn = findViewById(R.id.create_account_btn);
        login = findViewById(R.id.login);
        progressBar = findViewById(R.id.progressBar);

        create_account_btn.setOnClickListener(v-> createAccount());

        login.setOnClickListener(v -> {
            Intent intent = new Intent(CreateAccountActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }

    void createAccount() {
        // Getting values from EditText
        String email_value = email.getText().toString().trim();
        String password_value = password.getText().toString().trim();
        String password_confirm_value = password_confirm.getText().toString().trim();
        boolean isValid = validateData(email_value, password_value, password_confirm_value);

        if (!isValid) {
            return;
        }

            createAccountInFirebase(email_value, password_value);

    }
    void createAccountInFirebase(String email_value, String password_value){
        changeinprogressbar(true);
        // Create account in Firebase
        FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
        firebaseAuth.createUserWithEmailAndPassword(email_value, password_value).addOnCompleteListener(CreateAccountActivity.this,
                new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        changeinprogressbar(false);
                        if (task.isSuccessful()) {
                            Utility.showToast(CreateAccountActivity.this, "Successfully created account check email to verify");
                            firebaseAuth.getCurrentUser().sendEmailVerification();
                            firebaseAuth.signOut();
                            finish();
                        } else {
                            Utility.showToast(CreateAccountActivity.this,task.getException().getLocalizedMessage());
                        }
                    }
                });


    }

    void changeinprogressbar(boolean inProgress){
        if(inProgress){
            progressBar.setVisibility(View.VISIBLE);
            create_account_btn.setVisibility(View.GONE);
        }else{
            progressBar.setVisibility(View.GONE);
            create_account_btn.setVisibility(View.VISIBLE);
        }

    }

    // Validate data
    boolean validateData(String email_value, String password_value, String password_confirm_value) {
        // Validate data input by the user
        if (!Patterns.EMAIL_ADDRESS.matcher(email_value).matches()) {
            email.setError("Email is invalid");
            return false;
        }
        if (password_value.length() < 6) {
            password.setError("Password length is invalid");
            return false;
        }
        if (!password_value.equals(password_confirm_value)) {
            password_confirm.setError("Password does not match");
            return false;
        }
        return true;
    }
}
