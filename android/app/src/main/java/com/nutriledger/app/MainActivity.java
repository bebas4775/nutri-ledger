package com.nutriledger.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String API_BASE_URL = "http://10.0.2.2:3000";
    private final int green = Color.rgb(57, 168, 105);
    private final int mint = Color.rgb(223, 243, 232);
    private final int ink = Color.rgb(23, 32, 51);
    private LinearLayout root;
    private boolean verified = false;
    private String lastScanTime = "Belum ada";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showHome();
    }

    private void showHome() {
        root = baseLayout();
        root.addView(title("Halo, Siti", "Kehamilan 24 minggu"));
        root.addView(statusCard());
        root.addView(sectionTitle("Riwayat 7 Hari Terakhir"));
        root.addView(historyRow());
        root.addView(spacer(28));
        root.addView(primaryButton("Scan Token", view -> showScanIntro()));
        setContentView(wrap(root));
    }

    private void showScanIntro() {
        root = baseLayout();
        root.addView(header("Scan Token"));
        TextView patch = new TextView(this);
        patch.setText("▦");
        patch.setGravity(Gravity.CENTER);
        patch.setTextSize(74);
        patch.setTextColor(green);
        patch.setBackgroundColor(Color.rgb(246, 225, 211));
        root.addView(patch, blockParams(180));
        root.addView(centerText("Tempelkan HP Anda ke patch\natau pindai QR Code token\ndari patch.", 20, Typeface.BOLD));
        root.addView(spacer(36));
        root.addView(primaryButton("Mulai Scan", view -> startQrScanner()));
        setContentView(wrap(root));
    }

    private void showSuccess(String token) {
        verified = true;
        lastScanTime = new SimpleDateFormat("dd MMMM yyyy HH:mm", new Locale("id", "ID")).format(new Date());
        root = baseLayout();
        root.addView(header("Hasil Scan"));
        root.addView(centerText("✓", 72, Typeface.BOLD));
        root.addView(centerText("Berhasil!", 28, Typeface.BOLD));
        root.addView(centerText("Nutrisi hari ini terverifikasi\n" + lastScanTime, 16, Typeface.NORMAL));
        root.addView(nutritionResult());
        root.addView(spacer(24));
        root.addView(primaryButton("Selesai", view -> showHome()));
        setContentView(wrap(root));
        sendConfirmation(token);
    }

    private void startQrScanner() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setPrompt("Arahkan kamera ke QR Code pada patch");
        integrator.setBeepEnabled(true);
        integrator.setOrientationLocked(true);
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() == null) {
                Toast.makeText(this, "Scan dibatalkan", Toast.LENGTH_SHORT).show();
            } else {
                showSuccess(result.getContents());
            }
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void sendConfirmation(String token) {
        new Thread(() -> {
            try {
                URL url = new URL(API_BASE_URL + "/api/scan");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                connection.setDoOutput(true);
                String safeToken = token.replace("\\", "\\\\").replace("\"", "\\\"");
                String json = "{\"patient\":\"Siti A.\",\"gestationalAge\":\"24 minggu\",\"tokenId\":\"" + safeToken + "\",\"patchId\":\"PCH-7F3A11\",\"nutrients\":[\"Zat Besi\",\"Zinc\",\"Asam Folat\"]}";
                try (OutputStream os = connection.getOutputStream()) {
                    os.write(json.getBytes("UTF-8"));
                }
                int code = connection.getResponseCode();
                runOnUiThread(() -> Toast.makeText(this, code >= 200 && code < 300 ? "Terkirim ke dashboard" : "Dashboard belum menerima", Toast.LENGTH_SHORT).show());
                connection.disconnect();
            } catch (Exception exception) {
                runOnUiThread(() -> Toast.makeText(this, "Gagal kirim ke dashboard. Cek URL API.", Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private LinearLayout baseLayout() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(34, 34, 34, 34);
        layout.setBackgroundColor(Color.WHITE);
        return layout;
    }

    private ScrollView wrap(View view) {
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(view);
        return scrollView;
    }

    private View title(String main, String sub) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        TextView h1 = text(main, 28, Typeface.BOLD, ink);
        TextView p = text(sub, 17, Typeface.NORMAL, Color.rgb(91, 99, 115));
        box.addView(h1);
        box.addView(p);
        return box;
    }

    private View header(String title) {
        TextView view = text("‹   " + title, 22, Typeface.BOLD, ink);
        view.setPadding(0, 0, 0, 28);
        return view;
    }

    private View statusCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(24, 24, 24, 24);
        card.setBackgroundColor(mint);
        card.addView(text("Status Hari Ini", 18, Typeface.BOLD, ink));
        card.addView(text("26 Juni 2026", 14, Typeface.NORMAL, Color.rgb(91, 99, 115)));
        card.addView(spacer(22));
        card.addView(text(verified ? "✓  Terverifikasi" : "○  Belum Scan", 28, Typeface.BOLD, verified ? green : ink));
        card.addView(text(verified ? "Semua nutrisi hari ini berhasil diserap tubuh." : "Scan QR token untuk verifikasi nutrisi hari ini.", 15, Typeface.NORMAL, Color.rgb(70, 78, 92)));
        card.setLayoutParams(marginParams(0, 28, 0, 28));
        return card;
    }

    private View sectionTitle(String value) {
        return text(value, 20, Typeface.BOLD, ink);
    }

    private View historyRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setPadding(0, 18, 0, 18);
        String[] days = {"20 ✓", "21 ✓", "22 ✓", "23 ✓", "24 ✓", "25 !", verified ? "26 ✓" : "26 ○"};
        for (String day : days) {
            TextView item = text(day, 14, Typeface.BOLD, day.contains("!") ? Color.rgb(223, 93, 87) : green);
            item.setGravity(Gravity.CENTER);
            row.addView(item, new LinearLayout.LayoutParams(0, 54, 1));
        }
        return row;
    }

    private View nutritionResult() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(22, 22, 22, 22);
        card.setBackgroundColor(Color.rgb(247, 248, 247));
        card.setLayoutParams(marginParams(0, 28, 0, 0));
        card.addView(text("Nutrisi yang Terverifikasi", 17, Typeface.BOLD, ink));
        card.addView(text("Zat Besi  ✓", 17, Typeface.NORMAL, green));
        card.addView(text("Zinc  ✓", 17, Typeface.NORMAL, green));
        card.addView(text("Asam Folat  ✓", 17, Typeface.NORMAL, green));
        return card;
    }

    private Button primaryButton(String label, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setTextSize(16);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setBackgroundColor(green);
        button.setOnClickListener(listener);
        button.setLayoutParams(blockParams(58));
        return button;
    }

    private TextView centerText(String value, int size, int style) {
        TextView view = text(value, size, style, style == Typeface.BOLD && value.equals("✓") ? green : ink);
        view.setGravity(Gravity.CENTER);
        view.setPadding(0, 18, 0, 18);
        return view;
    }

    private TextView text(String value, int size, int style, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTypeface(Typeface.DEFAULT, style);
        view.setTextColor(color);
        view.setLineSpacing(4, 1);
        return view;
    }

    private View spacer(int height) {
        View view = new View(this);
        view.setLayoutParams(new LinearLayout.LayoutParams(1, height));
        return view;
    }

    private LinearLayout.LayoutParams blockParams(int height) {
        return marginParams(0, 8, 0, 8, LinearLayout.LayoutParams.MATCH_PARENT, height);
    }

    private LinearLayout.LayoutParams marginParams(int left, int top, int right, int bottom) {
        return marginParams(left, top, right, bottom, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams marginParams(int left, int top, int right, int bottom, int width, int height) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height);
        params.setMargins(left, top, right, bottom);
        return params;
    }
}
