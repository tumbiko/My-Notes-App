package com.example.mynotes;

import android.content.Context;
import android.widget.Toast;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;

public class Utility {

    static void showToast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    static CollectionReference getNotesCollection() {
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser != null) {
            return FirebaseFirestore.getInstance().collection("notes").document(firebaseUser.getUid()).collection("userNotes");
        } else {
            return null; // Or handle this case appropriately
        }
    }

    static String timestampToString(Timestamp timestamp){
       return new SimpleDateFormat("dd/MM/yyyy").format(timestamp.toDate());
    }
}
