package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class LocationActivity extends AppCompatActivity {

    LinearLayout locationContainer;

    Button btnAdd;
    Button btnFind;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location);

        locationContainer =
                findViewById(R.id.locationContainer);

        btnAdd =
                findViewById(R.id.btnAdd);

        btnFind =
                findViewById(R.id.btnFind);

        // 기본 출발지 2개
        addLocationRow(false);
        addLocationRow(false);

        btnAdd.setOnClickListener(v -> {

            addLocationRow(true);

        });

        btnFind.setOnClickListener(v -> {

            StringBuilder locations =
                    new StringBuilder();

            for(int i = 0;
                i < locationContainer.getChildCount();
                i++) {

                LinearLayout row =
                        (LinearLayout)
                                locationContainer.getChildAt(i);

                EditText editText =
                        (EditText)
                                row.getChildAt(0);

                locations.append(
                        editText.getText().toString());

                if(i <
                        locationContainer.getChildCount() - 1) {

                    locations.append(",");
                }
            }

            Intent intent =
                    new Intent(
                            LocationActivity.this,
                            MidPointActivity.class);

            intent.putExtra(
                    "locations",
                    locations.toString());

            startActivity(intent);

        });
    }

    private void addLocationRow(boolean showDeleteButton) {

        LinearLayout row =
                new LinearLayout(this);

        row.setOrientation(
                LinearLayout.HORIZONTAL);

        EditText editText =
                new EditText(this);

        editText.setHint("출발지 입력");

        LinearLayout.LayoutParams editParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f);

        editText.setLayoutParams(editParams);

        Button btnDelete =
                new Button(this);

        btnDelete.setText("X");

        btnDelete.setVisibility(
                showDeleteButton
                        ? View.VISIBLE
                        : View.GONE);

        btnDelete.setOnClickListener(v -> {

            if(locationContainer.getChildCount() > 2){

                locationContainer.removeView(row);
            }
        });

        row.addView(editText);
        row.addView(btnDelete);

        locationContainer.addView(row);
    }
}