package com.pixielook.facefocus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class AgeSelectionActivity extends AppCompatActivity {

    private String selectedAge = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_age_selection);

        Button btn1 = findViewById(R.id.btn_age_1);
        Button btn2 = findViewById(R.id.btn_age_2);
        Button btn3 = findViewById(R.id.btn_age_3);
        Button btn4 = findViewById(R.id.btn_age_4);
        Button btn5 = findViewById(R.id.btn_age_5);
        View btnNext = findViewById(R.id.btn_next_age);

        View.OnClickListener listener = v -> {
            selectedAge = ((Button)v).getText().toString();
            updateSelection(v, btn1, btn2, btn3, btn4, btn5);
        };

        btn1.setOnClickListener(listener);
        btn2.setOnClickListener(listener);
        btn3.setOnClickListener(listener);
        btn4.setOnClickListener(listener);
        btn5.setOnClickListener(listener);

        btnNext.setOnClickListener(v -> {
            if (!selectedAge.isEmpty()) {
                Intent intent = new Intent(AgeSelectionActivity.this, MainActivity.class);
                if (getIntent().getExtras() != null) {
                    intent.putExtras(getIntent().getExtras());
                }
                intent.putExtra("selected_age", selectedAge);
                startActivity(intent);
                finishAffinity();
            }
        });
    }

    private void updateSelection(View selected, View... others) {
        selected.setAlpha(1.0f);
        // We could also swap to a 'selected' state drawable if we wanted even more glow
        for (View other : others) {
            other.setAlpha(0.5f);
        }
    }
}
