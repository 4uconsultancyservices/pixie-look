package com.pixielook.facefocus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class HairTypeSelectionActivity extends AppCompatActivity {

    private String selectedType = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hair_type);

        Button btn1 = findViewById(R.id.btn_type_1);
        Button btn2 = findViewById(R.id.btn_type_2);
        Button btn3 = findViewById(R.id.btn_type_3);
        Button btn4 = findViewById(R.id.btn_type_4);
        View btnNext = findViewById(R.id.btn_next_type);

        View.OnClickListener listener = v -> {
            selectedType = ((Button)v).getText().toString();
            updateSelection(v, btn1, btn2, btn3, btn4);
        };

        btn1.setOnClickListener(listener);
        btn2.setOnClickListener(listener);
        btn3.setOnClickListener(listener);
        btn4.setOnClickListener(listener);

        btnNext.setOnClickListener(v -> {
            if (!selectedType.isEmpty()) {
                Intent intent = new Intent(HairTypeSelectionActivity.this, AgeSelectionActivity.class);
                if (getIntent().getExtras() != null) {
                    intent.putExtras(getIntent().getExtras());
                }
                intent.putExtra("selected_type", selectedType);
                startActivity(intent);
            }
        });
    }

    private void updateSelection(View selected, View... others) {
        selected.setBackgroundResource(R.drawable.preview_frame);
        for (View other : others) {
            other.setBackgroundResource(R.drawable.glowing_button_bg);
        }
    }
}
