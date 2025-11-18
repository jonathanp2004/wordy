package com.example.wordy;

import androidx.appcompat.app.AppCompatActivity;
import android.widget.Toast;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class CreateWordActivity extends AppCompatActivity {

    private EditText editWord;
    private TextView wordLabel;
    private Button addButton;
    private Button cancelButton;
    private DatabaseReference wordsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_word);

        wordLabel = findViewById(R.id.wordLabel);
        editWord = findViewById(R.id.editWord);
        addButton = findViewById(R.id.addButton);
        cancelButton = findViewById(R.id.cancelButton);

        FirebaseDatabase database = FirebaseDatabase.getInstance();
        wordsRef = database.getReference("words");
        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptAddWord();
            }
        });
    }
    private void attemptAddWord() {
        wordLabel.setTextColor(getResources().getColor(android.R.color.black));

        String word = editWord.getText().toString().trim();

        if (word.isEmpty()) {
            showError("Please enter a word");
            return;
        }

        if (word.length() != 5) {
            showError("Word must be exactly 5 letters");
            return;
        }

        if (!word.matches("[a-zA-Z]+")) {
            showError("Word must contain only letters");
            return;
        }

        final String lowerWord = word.toLowerCase();

        wordsRef.child(lowerWord).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists())
                {
                    showError("That word is already in the word bank");
                } else {
                    wordsRef.child(lowerWord).setValue(true);
                    Toast.makeText(CreateWordActivity.this,
                            "Word stored in database",
                            Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                showError("Error accessing database");
            }
        });
    }
    private void showError(String message) {
        wordLabel.setTextColor(getResources().getColor(R.color.purple_500));
        Toast.makeText(CreateWordActivity.this,
                message,
                Toast.LENGTH_LONG).show();
    }

}