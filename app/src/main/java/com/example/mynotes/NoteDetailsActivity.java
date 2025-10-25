package com.example.mynotes;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.view.KeyEvent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;

public class NoteDetailsActivity extends AppCompatActivity {

    EditText noteTitleText, noteContentText;
    TextView pageTitle;
    String title, content, docId;
    boolean isEditMode = false;
    ImageButton deleteBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_note_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        noteTitleText = findViewById(R.id.note_title_text);
        noteContentText = findViewById(R.id.note_content_text);
        pageTitle = findViewById(R.id.page_title);
        deleteBtn = findViewById(R.id.delete_btn);

        // Receive data
        title = getIntent().getStringExtra("title");
        content = getIntent().getStringExtra("content");
        docId = getIntent().getStringExtra("docId");
        if (docId != null && !docId.isEmpty()) {
            isEditMode = true;
            deleteBtn.setVisibility(View.VISIBLE);

        }

        deleteBtn.setOnClickListener(v -> deleteNoteFromFromFirebase());
        noteTitleText.setText(title);
        noteContentText.setText(content);
        if (isEditMode) {
            pageTitle.setText("Edit Note");
        }

        // Automatically focus on the noteTitleText and show the keyboard
        noteTitleText.requestFocus();
        noteTitleText.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                noteTitleText.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                new Handler(Looper.getMainLooper()).post(() -> {
                    InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                    imm.showSoftInput(noteTitleText, InputMethodManager.SHOW_IMPLICIT);
                });
            }
        });

        // Handle Enter key press to move focus to noteContentText
        noteTitleText.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_NEXT || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                    noteContentText.requestFocus();
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public void onBackPressed() {
        saveNote();
        super.onBackPressed();
    }

    void saveNote() {
        String noteTitle = noteTitleText.getText().toString();
        String noteContent = noteContentText.getText().toString();
        // Validate
        if (noteTitle == null || noteTitle.isEmpty()) {
            noteTitleText.setError("Title is required");
            return;
        }
        // Save the note to the database
        Note note = new Note();
        note.setTitle(noteTitle);
        note.setContent(noteContent);
        note.setTimestamp(Timestamp.now());

        if (isEditMode) {
            updateNoteInFirebase(note);
        } else {
            saveNoteToFirebase(note);
        }
    }

    void saveNoteToFirebase(Note note) {
        DocumentReference documentReference = Utility.getNotesCollection().document();
        documentReference.set(note).addOnSuccessListener(aVoid -> {
            Utility.showToast(NoteDetailsActivity.this, "Note saved successfully");
            finish();
        }).addOnFailureListener(e -> {
            Utility.showToast(NoteDetailsActivity.this, "Error saving note");
        });
    }

    void updateNoteInFirebase(Note note) {
        DocumentReference documentReference = Utility.getNotesCollection().document(docId);
        documentReference.update(
                "title", note.getTitle(),
                "content", note.getContent(),
                "timestamp", note.getTimestamp()
        ).addOnSuccessListener(aVoid -> {
            finish();
        }).addOnFailureListener(e -> {
            Utility.showToast(NoteDetailsActivity.this, "Error updating note");
        });
    }
    void deleteNoteFromFromFirebase() {
        DocumentReference documentReference = Utility.getNotesCollection().document(docId);
        documentReference.delete().addOnSuccessListener(aVoid -> {
            finish();}
                ).addOnFailureListener(e -> {
            Utility.showToast(NoteDetailsActivity.this, "Error deleting note");
        });
    }
}
