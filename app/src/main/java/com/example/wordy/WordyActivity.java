package com.example.wordy;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WordyActivity extends AppCompatActivity {


    private Button addWordButton;
    private EditText guessInput;
    private Button submitButton;
    private Button clearButton;
    private Button restartButton;
    private DatabaseReference wordsRef;
    private List<String> wordList = new ArrayList<>();
    private String targetWord = null;
    private TextView[][] tiles = new TextView[6][5];
    private int currentRow = 0;
    private boolean gameOver = false;
    private static final String TAG = "WordyActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wordy);
        addWordButton = findViewById(R.id.addWordButton);
        addWordButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(WordyActivity.this, CreateWordActivity.class);
                startActivity(intent);
            }
        });
        guessInput = findViewById(R.id.guessInput);
        submitButton = findViewById(R.id.submitButton);

        submitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitGuess();
            }
        });

        clearButton = findViewById(R.id.clearButton);
        restartButton = findViewById(R.id.restartButton);

        initTiles();
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        wordsRef = database.getReference("words");
        loadRandomTargetWord();

        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearBoard();
                currentRow = 0;
                gameOver = false;
                Toast.makeText(WordyActivity.this,
                        "Guesses cleared",
                        Toast.LENGTH_SHORT).show();
            }
        });

        restartButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearBoard();
                currentRow = 0;
                gameOver = false;
                loadRandomTargetWord();
                Toast.makeText(WordyActivity.this,
                        "New game started",
                        Toast.LENGTH_SHORT).show();
            }
        });

    }

    private void initTiles() {
        tiles[0][0] = findViewById(R.id.tile_0_0);
        tiles[0][1] = findViewById(R.id.tile_0_1);
        tiles[0][2] = findViewById(R.id.tile_0_2);
        tiles[0][3] = findViewById(R.id.tile_0_3);
        tiles[0][4] = findViewById(R.id.tile_0_4);

        tiles[1][0] = findViewById(R.id.tile_1_0);
        tiles[1][1] = findViewById(R.id.tile_1_1);
        tiles[1][2] = findViewById(R.id.tile_1_2);
        tiles[1][3] = findViewById(R.id.tile_1_3);
        tiles[1][4] = findViewById(R.id.tile_1_4);

        tiles[2][0] = findViewById(R.id.tile_2_0);
        tiles[2][1] = findViewById(R.id.tile_2_1);
        tiles[2][2] = findViewById(R.id.tile_2_2);
        tiles[2][3] = findViewById(R.id.tile_2_3);
        tiles[2][4] = findViewById(R.id.tile_2_4);

        tiles[3][0] = findViewById(R.id.tile_3_0);
        tiles[3][1] = findViewById(R.id.tile_3_1);
        tiles[3][2] = findViewById(R.id.tile_3_2);
        tiles[3][3] = findViewById(R.id.tile_3_3);
        tiles[3][4] = findViewById(R.id.tile_3_4);

        tiles[4][0] = findViewById(R.id.tile_4_0);
        tiles[4][1] = findViewById(R.id.tile_4_1);
        tiles[4][2] = findViewById(R.id.tile_4_2);
        tiles[4][3] = findViewById(R.id.tile_4_3);
        tiles[4][4] = findViewById(R.id.tile_4_4);

        tiles[5][0] = findViewById(R.id.tile_5_0);
        tiles[5][1] = findViewById(R.id.tile_5_1);
        tiles[5][2] = findViewById(R.id.tile_5_2);
        tiles[5][3] = findViewById(R.id.tile_5_3);
        tiles[5][4] = findViewById(R.id.tile_5_4);
    }


    private void clearBoard() {
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 5; col++) {
                tiles[row][col].setText("");
                tiles[row][col].setBackgroundColor(
                        getResources().getColor(android.R.color.darker_gray)
                );
            }
        }
        guessInput.setText("");
    }



    private void loadRandomTargetWord() {
        wordsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                wordList.clear();

                for (DataSnapshot child : snapshot.getChildren()) {
                    String word = child.getKey();
                    if (word != null) {
                        wordList.add(word.toLowerCase());
                    }
                }

                if (wordList.isEmpty()) {
                    Toast.makeText(WordyActivity.this,
                            "No words in the word bank! Add one first.",
                            Toast.LENGTH_LONG).show();
                    targetWord = null;
                } else {
                    Random random = new Random();
                    int index = random.nextInt(wordList.size());
                    targetWord = wordList.get(index);

                    Log.d(TAG, "Target word selected: " + targetWord);
                    Toast.makeText(WordyActivity.this,
                            "New target chosen (debug): " + targetWord,
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e(TAG, "Error loading words", error.toException());
                Toast.makeText(WordyActivity.this,
                        "Error loading words from database",
                        Toast.LENGTH_LONG).show();
            }
        });



    }

    private void submitGuess() {

        if (targetWord == null) {
            Toast.makeText(this,
                    "No target word loaded. Add a word first.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        if (gameOver) {
            Toast.makeText(this,
                    "Game over! Press Restart or Clear to play again.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentRow >= 6) {
            Toast.makeText(this,
                    "No more guesses left!",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String guess = guessInput.getText().toString().trim().toLowerCase();

        if (guess.isEmpty()) {
            Toast.makeText(this, "Please enter a word", Toast.LENGTH_SHORT).show();
            return;
        }

        if (guess.length() != 5) {
            Toast.makeText(this, "Guess must be exactly 5 letters", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!guess.matches("[a-zA-Z]+")) {
            Toast.makeText(this, "Guess must contain only letters", Toast.LENGTH_SHORT).show();
            return;
        }
        evaluateGuessAndColorTiles(guess);
        guessInput.setText("");

        if (guess.equals(targetWord)) {
            gameOver = true;
            Toast.makeText(this,
                    "You win! The word was " + targetWord.toUpperCase(),
                    Toast.LENGTH_LONG).show();
        } else if (currentRow == 5) {
            gameOver = true;
            Toast.makeText(this,
                    "Game over! The word was " + targetWord.toUpperCase(),
                    Toast.LENGTH_LONG).show();
        } else {
            currentRow++;
        }
    }

    private void evaluateGuessAndColorTiles(String guess) {
        char[] guessChars = guess.toCharArray();
        char[] targetChars = targetWord.toCharArray();

        boolean[] isGreen = new boolean[5];
        int[] remainingTargetCounts = new int[26];

        for (int i = 0; i < 5; i++) {
            if (guessChars[i] == targetChars[i]) {
                isGreen[i] = true;
            } else {
                int idx = targetChars[i] - 'a';
                if (idx >= 0 && idx < 26) {
                    remainingTargetCounts[idx]++;
                }
            }
        }

        for (int i = 0; i < 5; i++) {
            TextView tile = tiles[currentRow][i];
            char gChar = guessChars[i];


            tile.setText(String.valueOf(Character.toUpperCase(gChar)));

            if (isGreen[i]) {
                tile.setBackgroundColor(
                        getResources().getColor(android.R.color.holo_green_dark)
                );
            } else {
                int idx = gChar - 'a';
                if (idx >= 0 && idx < 26 && remainingTargetCounts[idx] > 0) {
                    tile.setBackgroundColor(
                            getResources().getColor(android.R.color.holo_orange_light)
                    );
                    remainingTargetCounts[idx]--;
                } else {
                    tile.setBackgroundColor(
                            getResources().getColor(android.R.color.darker_gray)
                    );
                }
            }
        }
    }
}