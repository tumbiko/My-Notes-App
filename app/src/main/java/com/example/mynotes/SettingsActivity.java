package com.example.mynotes;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    Button changeEmail, changePassword, updateProfile, manageNotifications, switchTheme, privacySettings, languageSettings, about;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        changeEmail = findViewById(R.id.change_email);
        changePassword = findViewById(R.id.change_password);
        updateProfile = findViewById(R.id.update_profile);
        manageNotifications = findViewById(R.id.manage_notifications);
        switchTheme = findViewById(R.id.switch_theme);
        privacySettings = findViewById(R.id.privacy_settings);
        languageSettings = findViewById(R.id.language_settings);
        about = findViewById(R.id.about);

        about.setOnClickListener(v -> startActivity(new Intent(SettingsActivity.this, AboutActivity.class)));
    }
}
