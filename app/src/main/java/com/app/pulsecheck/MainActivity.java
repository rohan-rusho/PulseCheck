package com.app.pulsecheck;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextBPM, editTextAge;
    private AppCompatButton btnCheck, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textPulseCheckResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextBPM = findViewById(R.id.editTextBPM);
        editTextAge = findViewById(R.id.editTextAge);
        btnCheck = findViewById(R.id.btnCheckPulse);
        btnCopy = findViewById(R.id.btnCopyPulse);
        btnShare = findViewById(R.id.btnSharePulse);
        btnReset = findViewById(R.id.btnResetPulse);
        resultCard = findViewById(R.id.resultCardPulseCheck);
        textPulseCheckResult = findViewById(R.id.textPulseCheckResult);

        resultCard.setVisibility(View.VISIBLE);
        textPulseCheckResult.setText("Heart zone will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkPulse();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void checkPulse() {
        String bpmStr = editTextBPM.getText().toString().trim();
        String ageStr = editTextAge.getText().toString().trim();

        if (bpmStr.isEmpty() || ageStr.isEmpty()) {
            Toast.makeText(this, "Enter BPM and age.", Toast.LENGTH_SHORT).show();
            return;
        }

        int bpm, age;
        try {
            bpm = Integer.parseInt(bpmStr.replaceAll("[^0-9]", ""));
            age = Integer.parseInt(ageStr.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
            return;
        }

        int maxHR = 220 - age;
        double percent = 100.0 * bpm / maxHR;
        String zone = "";

        if (percent < 50) {
            zone = "Below zone (too low)";
        } else if (percent < 60) {
            zone = "Warm-up Zone (50–60%)";
        } else if (percent < 70) {
            zone = "Fat Burn Zone (60–70%)";
        } else if (percent < 80) {
            zone = "Cardio Zone (70–80%)";
        } else if (percent < 90) {
            zone = "Hardcore Zone (80–90%)";
        } else if (percent <= 100) {
            zone = "Peak Zone (90–100%)";
        } else {
            zone = "Above max (too high)";
        }

        resultText = String.format("Your zone: %s", zone);
        textPulseCheckResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("PulseCheck Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextBPM.setText("");
        editTextAge.setText("");
        resultText = "";
        textPulseCheckResult.setText("Heart zone will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}