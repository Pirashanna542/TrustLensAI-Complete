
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
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UrlCheckActivity extends AppCompatActivity {

    EditText etUrl;
    Button btnCheckUrl;
    TextView tvUrlResult;
    TextView btnBack;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private static final String API_URL =
            "https://finally-asparagus-agile.ngrok-free.dev/api/analyze/url";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_url_check);

        etUrl = findViewById(R.id.etUrl);
        btnCheckUrl = findViewById(R.id.btnCheckUrl);
        tvUrlResult = findViewById(R.id.tvUrlResult);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        btnCheckUrl.setOnClickListener(v -> {

            String url = etUrl.getText().toString().trim();

            if (url.isEmpty()) {
                Toast.makeText(this,
                        "Please enter a website URL",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (!url.startsWith("http://") &&
                    !url.startsWith("https://")) {
                url = "https://" + url;
            }

            final String submittedUrl = url;

            btnCheckUrl.setEnabled(false);
            tvUrlResult.setText("Analyzing URL... Please wait.");

            executor.execute(() -> {

                HttpURLConnection connection = null;

                try {
                    URL apiAddress = new URL(API_URL);
                    connection = (HttpURLConnection)
                            apiAddress.openConnection();

                    connection.setRequestMethod("POST");
                    connection.setRequestProperty(
                            "Content-Type", "application/json");
                    connection.setRequestProperty(
                            "Accept", "application/json");
                    connection.setDoOutput(true);
                    connection.setConnectTimeout(15000);
                    connection.setReadTimeout(60000);

                    JSONObject request = new JSONObject();
                    request.put("url", submittedUrl);

                    try (OutputStream os =
                                 connection.getOutputStream()) {
                        os.write(request.toString().getBytes(
                                StandardCharsets.UTF_8));
                    }

                    int status = connection.getResponseCode();

                    java.io.InputStream input =
                            status >= 200 && status < 300
                                    ? connection.getInputStream()
                                    : connection.getErrorStream();

                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(input,
                                    StandardCharsets.UTF_8));

                    StringBuilder responseText = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        responseText.append(line);
                    }

                    reader.close();

                    JSONObject response =
                            new JSONObject(responseText.toString());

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

                        output.append("WEBSITE URL ANALYSIS\n\n");
                        output.append("RISK LEVEL: ")
                                .append(riskLevel).append("\n\n");
                        output.append("RISK SCORE: ")
                                .append(riskScore)
                                .append("/100\n\n");
                        output.append("ANALYSIS:\n")
                                .append(explanation)
                                .append("\n\n");
                        output.append("WARNING REASONS:\n");

                        if (reasons == null || reasons.length() == 0) {
                            output.append(
                                    "No known suspicious indicators detected.");
                        } else {
                            for (int i = 0; i < reasons.length(); i++) {
                                output.append("• ")
                                        .append(reasons.optString(i))
                                        .append("\n");
                            }
                        }

                        runOnUiThread(() ->
                                tvUrlResult.setText(output.toString()));

                    } else {
                        String error = response.optString(
                                "message", "URL analysis failed.");

                        runOnUiThread(() ->
                                tvUrlResult.setText(error));
                    }

                } catch (Exception e) {
                    runOnUiThread(() ->
                            tvUrlResult.setText(
                                    "Connection error: " + e.getMessage()));
                } finally {
                    if (connection != null) {
                        connection.disconnect();
                    }

                    runOnUiThread(() ->
                            btnCheckUrl.setEnabled(true));
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
