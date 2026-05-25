package com.pixielook.facefocus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;

public class StyleSelectionActivity extends AppCompatActivity {

    private String selectedStyle = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_style_selection);

        LinearLayout cardFeminine = findViewById(R.id.card_feminine);
        LinearLayout cardMasculine = findViewById(R.id.card_masculine);
        LinearLayout cardNonBinary = findViewById(R.id.card_non_binary);
        View btnNext = findViewById(R.id.btn_next);

        cardFeminine.setOnClickListener(v -> {
            selectedStyle = "Feminine";
            updateSelection(cardFeminine, cardMasculine, cardNonBinary);
        });

        cardMasculine.setOnClickListener(v -> {
            selectedStyle = "Masculine";
            updateSelection(cardMasculine, cardFeminine, cardNonBinary);
        });

        cardNonBinary.setOnClickListener(v -> {
            selectedStyle = "Non-binary";
            updateSelection(cardNonBinary, cardFeminine, cardMasculine);
        });

        btnNext.setOnClickListener(v -> {
            if (!selectedStyle.isEmpty()) {
                Intent intent = new Intent(StyleSelectionActivity.this, HairLengthSelectionActivity.class);
                intent.putExtra("selected_style", selectedStyle);
                startActivity(intent);
            }
        });
    }

    private void updateSelection(View selected, View... others) {
        selected.setAlpha(1.0f);
        for (View other : others) {
            other.setAlpha(0.5f);
        }
    }
}
