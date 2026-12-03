
package com.example.trustlensai;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MessageScanActivity extends AppCompatActivity {

    EditText etMessage;
    Button btnAnalyze;
    TextView tvResult;
    TextView btnBack;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private static final String API_URL =
            "https://finally-asparagus-agile.ngrok-free.dev/api/analyze/message";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_message_scan);

        etMessage = findViewById(R.id.etMessage);
        btnAnalyze = findViewById(R.id.btnAnalyze);
        tvResult = findViewById(R.id.tvResult);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        btnAnalyze.setOnClickListener(v -> {

            String message = etMessage.getText().toString().trim();

            if (message.isEmpty()) {
                Toast.makeText(this,
                        "Please enter a message",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            analyzeWithBackend(message);
        });
    }

    private void analyzeWithBackend(String message) {

        btnAnalyze.setEnabled(false);
        btnAnalyze.setText("Analyzing...");

        tvResult.setText("Connecting to TrustLens AI server...");

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(API_URL);

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setDoOutput(true);

                connection.setRequestProperty(
                        "Content-Type", "application/json");

                connection.setRequestProperty(
                        "Accept", "application/json");

                connection.setRequestProperty(
                        "ngrok-skip-browser-warning", "true");

                JSONObject requestBody = new JSONObject();
                requestBody.put("message", message);

                try (OutputStream output = connection.getOutputStream()) {
                    output.write(requestBody.toString()
                            .getBytes(StandardCharsets.UTF_8));
                }

                int responseCode = connection.getResponseCode();

                InputStream inputStream;

                if (responseCode >= 200 && responseCode < 300) {
                    inputStream = connection.getInputStream();
                } else {
                    inputStream = connection.getErrorStream();
                }

                StringBuilder response = new StringBuilder();

                if (inputStream != null) {
                    try (BufferedReader reader =
                                 new BufferedReader(
                                         new InputStreamReader(
                                                 inputStream,
                                                 StandardCharsets.UTF_8))) {

                        String line;

                        while ((line = reader.readLine()) != null) {
                            response.append(line);
                        }
                    }
                }

                if (responseCode >= 200 && responseCode < 300) {

                    JSONObject json =
                            new JSONObject(response.toString());

                    String riskLevel =
                            json.optString("risk_level", "UNKNOWN");

                    int riskScore =
                            json.optInt("risk_score", 0);

                    String explanation =
                            json.optString(
                                    "explanation",
                                    "No explanation available.");

                    JSONArray reasons =
                            json.optJSONArray("warning_reasons");

                    StringBuilder result = new StringBuilder();

                    result.append("RISK LEVEL: ")
                            .append(riskLevel)
                            .append("\n\n");

                    result.append("RISK SCORE: ")
                            .append(riskScore)
                            .append("/100\n\n");

                    result.append("ANALYSIS:\n")
                            .append(explanation)
                            .append("\n\n");

                    result.append("WARNING REASONS:\n");

                    if (reasons == null || reasons.length() == 0) {

                        result.append(
                                "No known suspicious indicators detected.");

                    } else {

                        for (int i = 0; i < reasons.length(); i++) {

                            result.append("• ")
                                    .append(reasons.optString(i))
                                    .append("\n");
                        }
                    }

                    runOnUiThread(() ->
                            tvResult.setText(result.toString()));

                } else {

                    String errorMessage =
                            "Server error: " + responseCode
                                    + "\n" + response;

                    runOnUiThread(() ->
                            tvResult.setText(errorMessage));
                }

            } catch (Exception e) {

                runOnUiThread(() ->
                        tvResult.setText(
                                "Connection failed.\n\n" + e.getMessage()));

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }

                runOnUiThread(() -> {
                    btnAnalyze.setEnabled(true);
                    btnAnalyze.setText("Analyze Message");
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
