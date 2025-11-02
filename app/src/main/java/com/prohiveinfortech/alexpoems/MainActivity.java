package com.prohiveinfortech.alexpoems;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class MainActivity extends AppCompatActivity {

    private EditText inputWidth, inputHeight, inputScale;
    private Button btnCalculateFrameFit, btnCopyFrameFit, btnShareFrameFit, btnResetFrameFit;
    private CardView resultCardFrameFit;
    private TextView textAspectRatioResult, textScaledValues;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputWidth = findViewById(R.id.inputWidth);
        inputHeight = findViewById(R.id.inputHeight);
        inputScale = findViewById(R.id.inputScale);
        btnCalculateFrameFit = findViewById(R.id.btnCalculateFrameFit);
        btnCopyFrameFit = findViewById(R.id.btnCopyFrameFit);
        btnShareFrameFit = findViewById(R.id.btnShareFrameFit);
        btnResetFrameFit = findViewById(R.id.btnResetFrameFit);
        resultCardFrameFit = findViewById(R.id.resultCardFrameFit);
        textAspectRatioResult = findViewById(R.id.textAspectRatioResult);
        textScaledValues = findViewById(R.id.textScaledValues);

        // Reset button always visible
        btnResetFrameFit.setVisibility(View.VISIBLE);

        btnCalculateFrameFit.setOnClickListener(v -> {
            String widthStr = inputWidth.getText().toString().trim();
            String heightStr = inputHeight.getText().toString().trim();
            String scaleStr = inputScale.getText().toString().trim();

            if (TextUtils.isEmpty(widthStr)) {
                inputWidth.setError("Enter width");
                return;
            }
            if (TextUtils.isEmpty(heightStr)) {
                inputHeight.setError("Enter height");
                return;
            }

            int width, height;
            try {
                width = Integer.parseInt(widthStr);
                height = Integer.parseInt(heightStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid width or height", Toast.LENGTH_SHORT).show();
                return;
            }

            int gcd = gcd(width, height);
            int aspectW = width / gcd;
            int aspectH = height / gcd;
            String aspectRatio = aspectW + ":" + aspectH;
            textAspectRatioResult.setText("Aspect Ratio: " + aspectRatio + " (" + width + ":" + height + ")");

            String scaledText = "--";
            if (!TextUtils.isEmpty(scaleStr)) {
                try {
                    int scaleWidth = Integer.parseInt(scaleStr);
                    double scaleFactor = (double) scaleWidth / (double) width;
                    int scaledHeight = (int) Math.round(height * scaleFactor);
                    scaledText = scaleWidth + " × " + scaledHeight;
                } catch (NumberFormatException e) {
                    scaledText = "Invalid scale width";
                }
            }
            textScaledValues.setText("Scaled Values: " + scaledText);

            resultCardFrameFit.setVisibility(View.VISIBLE);
            btnCopyFrameFit.setVisibility(View.VISIBLE);
            btnShareFrameFit.setVisibility(View.VISIBLE);
        });

        btnCopyFrameFit.setOnClickListener(v -> {
            String result = textAspectRatioResult.getText().toString() + "\n" +
                    textScaledValues.getText().toString();
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                ClipData clip = ClipData.newPlainText("FrameFit Result", result);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(MainActivity.this, "Copied!", Toast.LENGTH_SHORT).show();
            }
        });

        btnShareFrameFit.setOnClickListener(v -> {
            String result = textAspectRatioResult.getText().toString() + "\n" +
                    textScaledValues.getText().toString();
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, result);
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });

        btnResetFrameFit.setOnClickListener(v -> {
            inputWidth.setText("");
            inputHeight.setText("");
            inputScale.setText("");

            // Reset displayed values but keep the result card visible
            textAspectRatioResult.setText("Aspect Ratio: --");
            textScaledValues.setText("Scaled Values: --");

            // Hide only the Copy and Share buttons
            btnCopyFrameFit.setVisibility(View.GONE);
            btnShareFrameFit.setVisibility(View.GONE);
        });
    }

    private int gcd(int a, int b) {
        while (b != 0) {
            int t = b;
            b = a % b;
            a = t;
        }
        return a;
    }
}
