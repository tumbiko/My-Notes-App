package com.example.mynotes;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {
    EditText email, password;
    Button forget_password, login, signup;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //finding the views
        email = findViewById(R.id.email);
        progressBar = findViewById(R.id.progressBar);
        password = findViewById(R.id.password);
        forget_password = findViewById(R.id.forget_password);
        login = findViewById(R.id.login_btn);
        signup = findViewById(R.id.signup);

        login.setOnClickListener(v -> login());
        signup.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, CreateAccountActivity.class)));

    }

    void login() {
        // Getting values from EditText
        String email_value = email.getText().toString().trim();
        String password_value = password.getText().toString().trim();
        boolean isValid = validateData(email_value, password_value);

        if (!isValid) {
            return;
        }

        loginAccountInFirebase(email_value, password_value);
    }

    void loginAccountInFirebase(String email_value, String password_value){
        FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
        firebaseAuth.signInWithEmailAndPassword(email_value,password_value).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
           changeinprogressbar(true);
           if(task.isSuccessful()){
               if(firebaseAuth.getCurrentUser().isEmailVerified()){
                   //go to main activity

                   startActivity(new Intent(LoginActivity.this, MainActivity.class));
                   finish();
               }else{

                   Utility.showToast(LoginActivity.this,"Please verify your email");
               }
           }else{
               Utility.showToast(LoginActivity.this,task.getException().getLocalizedMessage());

           }
            }
        });



    }

    void changeinprogressbar(boolean inProgress){
        if(inProgress){
            progressBar.setVisibility(View.VISIBLE);
            login.setVisibility(View.GONE);
        }else{
            progressBar.setVisibility(View.GONE);
            login.setVisibility(View.VISIBLE);
        }

    }

    // Validate data
    boolean validateData(String email_value, String password_value) {
        // Validate data input by the user
        if (!Patterns.EMAIL_ADDRESS.matcher(email_value).matches()) {
            email.setError("Email is invalid");
            return false;
        }
        if (password_value.length() < 6) {
            password.setError("Password length is invalid");
            return false;
        }
        return true;
    }
}