package com.example.mynotes;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.firebase.ui.firestore.FirestoreRecyclerOptions;
import com.google.firebase.firestore.Query;

public class SearchActivity extends AppCompatActivity {

    private static final String TAG = "SearchActivity";
    private SearchView searchView;
    private RecyclerView recyclerView;
    private NoteAdapter noteAdapter;
    private Handler handler = new Handler(Looper.getMainLooper());
    private TextView emptyResultView; // To display empty result message
    private TextView errorMessageView; // To display error messages

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        searchView = findViewById(R.id.search_view);
        recyclerView = findViewById(R.id.recycler_view);
        emptyResultView = findViewById(R.id.empty_result_view); // Ensure you have this view in your layout
        errorMessageView = findViewById(R.id.error_message_view); // Ensure you have this view in your layout

        setUpRecyclerView();
        setUpSearchView();
    }

    void setUpRecyclerView() {
        // Default query to show all notes sorted by timestamp
        Query query = Utility.getNotesCollection().orderBy("timestamp", Query.Direction.DESCENDING);
        FirestoreRecyclerOptions<Note> options = new FirestoreRecyclerOptions.Builder<Note>()
                .setQuery(query, Note.class)
                .build();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        noteAdapter = new NoteAdapter(options, this);
        recyclerView.setAdapter(noteAdapter);
    }

    void setUpSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchNotes(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                searchNotes(newText);
                return true;
            }
        });

        searchView.setOnQueryTextFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                // Show keyboard
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                imm.showSoftInput(v, InputMethodManager.SHOW_IMPLICIT);
            }
        });
    }

    void searchNotes(String searchText) {
        Log.d(TAG, "Searching notes with text: " + searchText);
        Query query;
        if (searchText.isEmpty()) {
            query = Utility.getNotesCollection().orderBy("timestamp", Query.Direction.DESCENDING);
        } else {
            query = Utility.getNotesCollection()
                    .orderBy("title")
                    .startAt(searchText)
                    .endAt(searchText + '\uf8ff');
        }

        FirestoreRecyclerOptions<Note> options = new FirestoreRecyclerOptions.Builder<Note>()
                .setQuery(query, Note.class)
                .build();

        Log.d(TAG, "Updating adapter with new options");
        noteAdapter.updateOptions(options);
        noteAdapter.notifyDataSetChanged();

        Log.d(TAG, "Checking for empty results");
        if (noteAdapter.getItemCount() == 0) {
            emptyResultView.setVisibility(View.VISIBLE);
        } else {
            emptyResultView.setVisibility(View.GONE);
        }

        // Hide error message if the search is successful
        errorMessageView.setVisibility(View.GONE);
    }

    @Override
    protected void onStart() {
        super.onStart();
        noteAdapter.startListening();
    }

    @Override
    protected void onStop() {
        super.onStop();
        noteAdapter.stopListening();
    }

    @Override
    protected void onResume() {
        super.onResume();
        noteAdapter.notifyDataSetChanged();
    }
}
