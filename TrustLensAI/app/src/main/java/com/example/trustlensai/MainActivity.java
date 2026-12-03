
package com.example.trustlensai;

import android.os.Bundle;
import android.content.Intent;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    TextView navHome, navScan, navHistory, navSettings;

    Button btnMessageScan, btnUrlCheck, btnScreenshot, btnHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        // Bottom Navigation
        navHome = findViewById(R.id.navHome);
        navScan = findViewById(R.id.navScan);
        navHistory = findViewById(R.id.navHistory);
        navSettings = findViewById(R.id.navSettings);

        // Scanner Buttons
        btnMessageScan = findViewById(R.id.btnMessageScan);
        btnUrlCheck = findViewById(R.id.btnUrlCheck);
        btnScreenshot = findViewById(R.id.btnScreenshot);
        btnHistory = findViewById(R.id.btnHistory);

        // Message Analyzer
        btnMessageScan.setOnClickListener(v -> openMessageScan());

        // URL Checker
        btnUrlCheck.setOnClickListener(v -> openUrlScan());

        // Screenshot Scanner
        btnScreenshot.setOnClickListener(v -> openScreenshotScan());

        // View Scan History
        btnHistory.setOnClickListener(v -> openHistory());

        // Bottom Navigation
        navHome.setOnClickListener(v -> {
            Toast.makeText(this, "Home", Toast.LENGTH_SHORT).show();
        });

        navScan.setOnClickListener(v -> showScanOptions());

        navHistory.setOnClickListener(v -> openHistory());

        navSettings.setOnClickListener(v -> showSettings());
    }

    // Open Message Scanner
    private void openMessageScan() {
        Intent intent = new Intent(
                MainActivity.this,
                MessageScanActivity.class
        );
        startActivity(intent);
    }

    // Open URL Scanner
    private void openUrlScan() {
        Intent intent = new Intent(
                MainActivity.this,
                UrlCheckActivity.class
        );
        startActivity(intent);
    }

    // Open Screenshot Scanner
    private void openScreenshotScan() {
        Intent intent = new Intent(
                MainActivity.this,
                ScreenshotScanActivity.class
        );
        startActivity(intent);
    }

    // Open History
    private void openHistory() {
        Intent intent = new Intent(
                MainActivity.this,
                ScanHistoryActivity.class
        );
        startActivity(intent);
    }

    // Scan Options Menu
    private void showScanOptions() {

        String[] options = {
                "Message Scan",
                "URL Scan",
                "Screenshot Scan"
        };

        new AlertDialog.Builder(this)
                .setTitle("Choose Scan Type")
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {
                        openMessageScan();
                    } else if (which == 1) {
                        openUrlScan();
                    } else if (which == 2) {
                        openScreenshotScan();
                    }

                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Settings Menu
    private void showSettings() {

        String[] options = {
                "App Information",
                "Language Settings"
        };

        new AlertDialog.Builder(this)
                .setTitle("TrustLens AI Settings")
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {

                        new AlertDialog.Builder(this)
                                .setTitle("About TrustLens AI")
                                .setMessage(
                                        "TrustLens AI\n\n" +
                                                "AI-Powered Scam Detection System\n\n" +
                                                "Detect suspicious messages, URLs and screenshots."
                                )
                                .setPositiveButton("OK", null)
                                .show();

                    } else if (which == 1) {

                        Toast.makeText(
                                this,
                                "Language settings will be added in the next development phase.",
                                Toast.LENGTH_LONG
                        ).show();

                    }

                })
                .setNegativeButton("Close", null)
                .show();
    }
}
