
package com.example.trustlensai;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ScamDetectionEngine {

    public static class DetectionResult {

        public final String riskLevel;
        public final int riskScore;
        public final List<String> warningReasons;
        public final String explanation;

        public DetectionResult(
                String riskLevel,
                int riskScore,
                List<String> warningReasons,
                String explanation) {

            this.riskLevel = riskLevel;
            this.riskScore = riskScore;
            this.warningReasons = warningReasons;
            this.explanation = explanation;
        }
    }

    // MESSAGE AND SCREENSHOT TEXT ANALYSIS
    public static DetectionResult analyzeText(String input) {

        List<String> reasons = new ArrayList<>();

        if (input == null || input.trim().isEmpty()) {
            return new DetectionResult(
                    "UNKNOWN", 0, reasons,
                    "No text available for analysis."
            );
        }

        String text = input.toLowerCase(Locale.ROOT);
        int score = 0;

        if (containsAny(text,
                "urgent", "immediately", "act now",
                "account blocked", "account suspended",
                "verify now")) {

            score += 20;
            reasons.add("Urgent or threatening language detected.");
        }

        if (containsAny(text,
                "you won", "winner", "congratulations",
                "claim your prize", "free gift", "lottery")) {

            score += 25;
            reasons.add("Unexpected prize or reward claim detected.");
        }

        if (containsAny(text,
                "password", "otp", "one time password",
                "pin number", "bank details",
                "credit card details")) {

            score += 30;
            reasons.add("Sensitive information requested.");
        }

        if (containsAny(text,
                "send money", "transfer money",
                "pay a fee", "processing fee",
                "payment required")) {

            score += 25;
            reasons.add("Unusual payment request detected.");
        }

        if (containsAny(text,
                "click this link", "click here",
                "login here", "verify your account")) {

            score += 15;
            reasons.add("Message encourages clicking a link or verifying an account.");
        }

        return createResult(score, reasons);
    }

    // WEBSITE URL ANALYSIS
    public static DetectionResult analyzeUrl(String input) {

        List<String> reasons = new ArrayList<>();

        if (input == null || input.trim().isEmpty()) {
            return new DetectionResult(
                    "UNKNOWN", 0, reasons,
                    "No URL available for analysis."
            );
        }

        String url = input.trim();
        String preparedUrl = url;

        if (!preparedUrl.matches("(?i)^https?://.*")) {
            preparedUrl = "https://" + preparedUrl;
        }

        int score = 0;

        try {
            URI uri = URI.create(preparedUrl);
            String host = uri.getHost();

            if (host == null || host.trim().isEmpty()) {
                reasons.add("Invalid or unrecognized website address.");
                return new DetectionResult(
                        "UNKNOWN", 0, reasons,
                        "Please enter a valid website URL."
                );
            }

            host = host.toLowerCase(Locale.ROOT);

            // 1. HTTP instead of HTTPS
            if ("http".equalsIgnoreCase(uri.getScheme())) {
                score += 15;
                reasons.add("Website uses HTTP instead of HTTPS.");
            }

            // 2. IP address used as website host
            if (host.matches("\\\\d{1,3}(\\\\.\\\\d{1,3}){3}")) {
                score += 25;
                reasons.add("Website uses an IP address instead of a normal domain name.");
            }

            // 3. URL shortener services
            if (containsAny(host,
                    "bit.ly", "tinyurl.com",
                    "t.co", "is.gd", "cutt.ly")) {

                score += 20;
                reasons.add("URL shortening service detected. Final destination is not verified.");
            }

            // 4. Suspicious words in domain
            if (containsAny(host,
                    "login", "verify", "secure",
                    "account", "update", "claim")) {

                score += 15;
                reasons.add("Domain contains words commonly used in deceptive links.");
            }

            // 5. Excessive subdomains
            if (host.split("\\\\.").length >= 5) {
                score += 15;
                reasons.add("Website contains an unusually long subdomain structure.");
            }

            // 6. Suspicious URL characters
            if (url.contains("@")) {
                score += 20;
                reasons.add("URL contains an @ symbol that may obscure its destination.");
            }

            score = Math.min(score, 100);

        } catch (IllegalArgumentException e) {

            reasons.add("URL format could not be analyzed.");

            return new DetectionResult(
                    "UNKNOWN", 0, reasons,
                    "Please check the website address."
            );
        }

        return createResult(score, reasons);
    }

    // COMMON RESULT GENERATOR
    private static DetectionResult createResult(
            int score,
            List<String> reasons) {

        score = Math.min(score, 100);

        String riskLevel;
        String explanation;

        if (score >= 60) {
            riskLevel = "HIGH";
            explanation = "Several suspicious indicators were detected. Treat this content with caution.";
        } else if (score >= 30) {
            riskLevel = "MEDIUM";
            explanation = "Some suspicious indicators were detected. Verify independently.";
        } else {
            riskLevel = "LOW";
            explanation = "Few known suspicious indicators were detected. This does not guarantee safety.";
        }

        return new DetectionResult(
                riskLevel,
                score,
                reasons,
                explanation
        );
    }

    private static boolean containsAny(
            String text,
            String... keywords) {

        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }

        return false;
    }
}
