package com.example.mynotes;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Making the links clickable
        TextView emailTextView = findViewById(R.id.email);
        emailTextView.setMovementMethod(LinkMovementMethod.getInstance());

        ImageButton back= findViewById(R.id.back_btn);
        back.setOnClickListener(v -> startActivity(new Intent(AboutActivity.this, MainActivity.class)));

        TextView websiteTextView = findViewById(R.id.website);
        websiteTextView.setMovementMethod(LinkMovementMethod.getInstance());
    }
}
