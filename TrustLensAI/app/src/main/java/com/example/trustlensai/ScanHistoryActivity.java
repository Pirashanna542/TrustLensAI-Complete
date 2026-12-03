
package com.example.trustlensai;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ScanHistoryActivity extends AppCompatActivity {

    private LinearLayout historyContainer;
    private TextView txtHistoryStatus;

    private final String API_URL =
            "https://finally-asparagus-agile.ngrok-free.dev/api/scan-history";

    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_history);

        historyContainer = findViewById(R.id.historyContainer);
        txtHistoryStatus = findViewById(R.id.txtHistoryStatus);

        loadHistory();
    }

    private void loadHistory() {

        txtHistoryStatus.setText("Loading scan history...");
        historyContainer.removeAllViews();

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(API_URL);
                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setRequestProperty("Accept", "application/json");

                int responseCode = connection.getResponseCode();

                if (responseCode != 200) {
                    throw new Exception("Server response: " + responseCode);
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream())
                );

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                JSONObject json = new JSONObject(response.toString());

                JSONArray histories = json.getJSONArray("histories");

                handler.post(() -> displayHistory(histories));

            } catch (Exception e) {

                handler.post(() -> {
                    txtHistoryStatus.setText(
                            "Unable to load scan history. Please try again."
                    );
                    Toast.makeText(
                            ScanHistoryActivity.this,
                            e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }

        }).start();
    }

    private void displayHistory(JSONArray histories) {

        historyContainer.removeAllViews();

        if (histories.length() == 0) {
            txtHistoryStatus.setText("No scan history available.");
            return;
        }

        txtHistoryStatus.setText(
                "Total Scans: " + histories.length()
        );

        for (int i = 0; i < histories.length(); i++) {

            try {
                JSONObject item = histories.getJSONObject(i);

                String type = item.optString("scan_type", "Unknown");
                String content = item.optString("scanned_content", "");
                String risk = item.optString("risk_level", "Unknown");
                int score = item.optInt("risk_score", 0);
                String explanation = item.optString("explanation", "");
                String date = item.optString("created_at", "");

                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(20, 20, 20, 20);
                card.setBackgroundColor(Color.rgb(20, 36, 58));

                LinearLayout.LayoutParams cardParams =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );

                cardParams.setMargins(0, 0, 0, 18);
                card.setLayoutParams(cardParams);

                TextView title = createText(
                        type.toUpperCase() + " SCAN",
                        17,
                        "#55A6FF",
                        true
                );

                TextView riskText = createText(
                        "Risk: " + risk + "  |  Score: " + score + "/100",
                        15,
                        getRiskColor(risk),
                        true
                );

                TextView contentText = createText(
                        "Content: " + content,
                        14,
                        "#FFFFFF",
                        false
                );

                TextView explanationText = createText(
                        "Explanation: " + explanation,
                        14,
                        "#AAB8CC",
                        false
                );

                TextView dateText = createText(
                        "Date: " + date,
                        12,
                        "#8193AA",
                        false
                );

                card.addView(title);
                card.addView(riskText);
                card.addView(contentText);
                card.addView(explanationText);
                card.addView(dateText);

                historyContainer.addView(card);

            } catch (Exception e) {
                // Skip an invalid history entry
            }
        }
    }

    private TextView createText(
            String value,
            int size,
            String color,
            boolean bold
    ) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(Color.parseColor(color));
        text.setPadding(0, 0, 0, 12);

        if (bold) {
            text.setTypeface(null, Typeface.BOLD);
        }

        return text;
    }

    private String getRiskColor(String risk) {

        if (risk.equalsIgnoreCase("HIGH")) {
            return "#FF5B65";
        } else if (risk.equalsIgnoreCase("MEDIUM")) {
            return "#FFB547";
        } else {
            return "#45D483";
        }
    }
}
