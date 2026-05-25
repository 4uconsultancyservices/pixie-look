package com.pixielook.facefocus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class HairLengthSelectionActivity extends AppCompatActivity {

    private String selectedLength = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hair_length);

        Button btn1 = findViewById(R.id.btn_length_1);
        Button btn2 = findViewById(R.id.btn_length_2);
        Button btn3 = findViewById(R.id.btn_length_3);
        Button btn4 = findViewById(R.id.btn_length_4);
        View btnNext = findViewById(R.id.btn_next_length);

        View.OnClickListener listener = v -> {
            selectedLength = ((Button)v).getText().toString();
            updateSelection(v, btn1, btn2, btn3, btn4);
        };

        btn1.setOnClickListener(listener);
        btn2.setOnClickListener(listener);
        btn3.setOnClickListener(listener);
        btn4.setOnClickListener(listener);

        btnNext.setOnClickListener(v -> {
            if (!selectedLength.isEmpty()) {
                Intent intent = new Intent(HairLengthSelectionActivity.this, HairTypeSelectionActivity.class);
                intent.putExtras(getIntent().getExtras()); // Pass previous selections
                intent.putExtra("selected_length", selectedLength);
                startActivity(intent);
            }
        });
    }

    private void updateSelection(View selected, View... others) {
        selected.setBackgroundResource(R.drawable.preview_frame); // Reuse glow for selection
        for (View other : others) {
            other.setBackgroundResource(R.drawable.glowing_button_bg);
        }
    }
}
