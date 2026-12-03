
package com.example.trustlensai;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ScreenshotScanActivity extends AppCompatActivity {

    ImageView imgScreenshot;
    Button btnSelectScreenshot, btnAnalyzeScreenshot;
    TextView tvExtractedText, tvScreenshotResult, btnBack;

    Uri selectedImageUri;

    ActivityResultLauncher<String> imagePickerLauncher;
    TextRecognizer textRecognizer;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private static final String API_URL =
            "https://finally-asparagus-agile.ngrok-free.dev/api/analyze/message";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_screenshot_scan);

        imgScreenshot = findViewById(R.id.imgScreenshot);
        btnSelectScreenshot = findViewById(R.id.btnSelectScreenshot);
        btnAnalyzeScreenshot = findViewById(R.id.btnAnalyzeScreenshot);
        tvExtractedText = findViewById(R.id.tvExtractedText);
        tvScreenshotResult = findViewById(R.id.tvScreenshotResult);
        btnBack = findViewById(R.id.btnBack);

        textRecognizer = TextRecognition.getClient(
                TextRecognizerOptions.DEFAULT_OPTIONS
        );

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        imgScreenshot.setImageURI(uri);

                        tvExtractedText.setText(
                                "Screenshot selected. Press Analyze Screenshot."
                        );

                        tvScreenshotResult.setText(
                                "Waiting for analysis..."
                        );
                    }
                }
        );

        btnBack.setOnClickListener(v -> finish());

        btnSelectScreenshot.setOnClickListener(v ->
                imagePickerLauncher.launch("image/*")
        );

        btnAnalyzeScreenshot.setOnClickListener(v -> {

            if (selectedImageUri == null) {
                Toast.makeText(this,
                        "Please select a screenshot first",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            btnAnalyzeScreenshot.setEnabled(false);
            extractTextFromImage();
        });
    }

    private void extractTextFromImage() {

        tvExtractedText.setText("Reading screenshot...");
        tvScreenshotResult.setText("Analyzing screenshot...");

        try {
            InputImage image = InputImage.fromFilePath(
                    this,
                    selectedImageUri
            );

            textRecognizer.process(image)
                    .addOnSuccessListener(visionText -> {

                        String extractedText = visionText.getText();

                        if (extractedText.trim().isEmpty()) {
                            tvExtractedText.setText(
                                    "No readable text found."
                            );

                            tvScreenshotResult.setText(
                                    "Cannot analyze without readable text."
                            );

                            btnAnalyzeScreenshot.setEnabled(true);
                            return;
                        }

                        tvExtractedText.setText(extractedText);

                        // Send OCR text to Gemini AI Backend
                        analyzeExtractedText(extractedText);
                    })
                    .addOnFailureListener(e -> {

                        tvExtractedText.setText(
                                "Text extraction failed."
                        );

                        tvScreenshotResult.setText(
                                "Unable to analyze this screenshot."
                        );

                        btnAnalyzeScreenshot.setEnabled(true);

                        Toast.makeText(this,
                                "OCR failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });

        } catch (IOException e) {

            tvExtractedText.setText(
                    "Unable to open the selected screenshot."
            );

            tvScreenshotResult.setText(
                    "Image loading failed."
            );

            btnAnalyzeScreenshot.setEnabled(true);
        }
    }

    private void analyzeExtractedText(String extractedText) {

        tvScreenshotResult.setText(
                "Sending screenshot text to Gemini AI..."
        );

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL apiAddress = new URL(API_URL);

                connection = (HttpURLConnection)
                        apiAddress.openConnection();

                connection.setRequestMethod("POST");

                connection.setRequestProperty(
                        "Content-Type", "application/json"
                );

                connection.setRequestProperty(
                        "Accept", "application/json"
                );

                connection.setDoOutput(true);
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(60000);

                JSONObject request = new JSONObject();
                request.put("message", extractedText);
                request.put("source_type", "screenshot");

                try (OutputStream os = connection.getOutputStream()) {
                    os.write(request.toString().getBytes(
                            StandardCharsets.UTF_8
                    ));
                }

                int status = connection.getResponseCode();

                InputStream input = status >= 200 && status < 300
                        ? connection.getInputStream()
                        : connection.getErrorStream();

                if (input == null) {
                    throw new IOException("Empty server response.");
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                input, StandardCharsets.UTF_8
                        )
                );

                StringBuilder responseText = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    responseText.append(line);
                }

                reader.close();

                JSONObject response = new JSONObject(
                        responseText.toString()
                );

                if (status >= 200 && status < 300 &&
                        response.optBoolean("success")) {

                    String riskLevel =
                            response.optString("risk_level");

                    int riskScore =
                            response.optInt("risk_score");

                    String explanation =
                            response.optString("explanation");

                    JSONArray reasons =
                            response.optJSONArray("warning_reasons");

                    StringBuilder output = new StringBuilder();

                    output.append("SCREENSHOT SCAM ANALYSIS\n\n");

                    output.append("RISK LEVEL: ")
                            .append(riskLevel)
                            .append("\n\n");

                    output.append("RISK SCORE: ")
                            .append(riskScore)
                            .append("/100\n\n");

                    output.append("ANALYSIS:\n")
                            .append(explanation)
                            .append("\n\n");

                    output.append("WARNING REASONS:\n");

                    if (reasons == null || reasons.length() == 0) {
                        output.append(
                                "No known suspicious indicators detected."
                        );
                    } else {
                        for (int i = 0; i < reasons.length(); i++) {
                            output.append("• ")
                                    .append(reasons.optString(i))
                                    .append("\n");
                        }
                    }

                    runOnUiThread(() ->
                            tvScreenshotResult.setText(
                                    output.toString()
                            )
                    );

                } else {

                    String error = response.optString(
                            "message",
                            "AI analysis failed."
                    );

                    runOnUiThread(() ->
                            tvScreenshotResult.setText(error)
                    );
                }

            } catch (Exception e) {

                runOnUiThread(() ->
                        tvScreenshotResult.setText(
                                "Connection error: " + e.getMessage()
                        )
                );

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }

                runOnUiThread(() ->
                        btnAnalyzeScreenshot.setEnabled(true)
                );
            }
        });
    }

    @Override
    protected void onDestroy() {

        executor.shutdownNow();

        if (textRecognizer != null) {
            textRecognizer.close();
        }

        super.onDestroy();
    }
}
