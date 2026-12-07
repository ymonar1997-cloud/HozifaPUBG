package com.hozaifa.pubg;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public class MainActivity extends Activity {
    private static final String PREFS = "hozifa_pubg_codes";
    private static final String SAVED_CODES = "saved_codes";
    private static final String[] PREFIXES = {"363", "362", "355"};
    private static final String[] EXCLUDED = {
        "363288557", "362264661", "363218083", "363180396", "362143126",
        "363406709", "363407709", "363401709", "363907709", "363408809",
        "363899179", "363899279", "363899379", "355899479", "363877179"
    };

    private final Random random = new Random();
    private final Set<String> used = new LinkedHashSet<>();
    private TextView resultView;
    private TextView statusView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        used.addAll(getPreferencesStore().getStringSet(SAVED_CODES, new HashSet<String>()));
        for (String code : EXCLUDED) used.add(code);
        buildScreen();
        updateStatus("جاهز لتوليد الاحتمالات");
    }

    private android.content.SharedPreferences getPreferencesStore() {
        return getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.rgb(16, 21, 29));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(24));
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        TextView title = new TextView(this);
        title.setText("حذيفه ببجي");
        title.setTextColor(Color.rgb(235, 190, 75));
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        root.addView(title, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("مولّد احتمالات عشوائية من 9 أرقام");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(16);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle, matchWrap());

        resultView = new TextView(this);
        resultView.setText("اضغط على زر التوليد");
        resultView.setTextColor(Color.WHITE);
        resultView.setTextSize(27);
        resultView.setGravity(Gravity.CENTER);
        resultView.setPadding(dp(8), dp(30), dp(8), dp(30));
        root.addView(resultView, matchWrap());

        Button generate = makeButton("توليد احتمال جديد");
        generate.setOnClickListener(v -> generateCode());
        root.addView(generate, matchWrap());

        Button copy = makeButton("نسخ النتيجة");
        copy.setOnClickListener(v -> copyCode());
        root.addView(copy, matchWrap());

        Button floating = makeButton("تفعيل النافذة العائمة");
        floating.setOnClickListener(v -> enableFloatingWindow());
        root.addView(floating, matchWrap());

        statusView = new TextView(this);
        statusView.setTextColor(Color.LTGRAY);
        statusView.setTextSize(14);
        statusView.setGravity(Gravity.CENTER);
        statusView.setPadding(0, dp(20), 0, 0);
        root.addView(statusView, matchWrap());

        TextView note = new TextView(this);
        note.setText("تنبيه: هذه أرقام عشوائية للتجربة وليست رموز PUBG مؤكدة، ولا يتم الاتصال بخوادم اللعبة.");
        note.setTextColor(Color.GRAY);
        note.setTextSize(13);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, dp(18), 0, 0);
        root.addView(note, matchWrap());

        scroll.addView(root);
        setContentView(scroll);
    }

    private Button makeButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(16);
        return button;
    }

    private void generateCode() {
        for (int attempt = 0; attempt < 20000; attempt++) {
            String prefix = PREFIXES[random.nextInt(PREFIXES.length)];
            String suffix = String.format(Locale.US, "%06d", random.nextInt(1000000));
            String code = prefix + suffix;
            if (used.add(code)) {
                saveUsedCodes();
                resultView.setText(code);
                updateStatus("تم توليد احتمال جديد. العدد المسجل: " + used.size());
                return;
            }
        }
        updateStatus("تعذر توليد احتمال جديد حالياً");
    }

    private void saveUsedCodes() {
        getPreferencesStore().edit().putStringSet(SAVED_CODES, new HashSet<>(used)).apply();
    }

    private void copyCode() {
        String code = resultView.getText().toString().trim();
        if (!code.matches("[0-9]{9}")) {
            updateStatus("ولّد احتمالاً أولاً");
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("PUBG possibility", code));
            Toast.makeText(this, "تم نسخ الرقم", Toast.LENGTH_SHORT).show();
        }
    }

    private void enableFloatingWindow() {
        if (!Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
            updateStatus("فعّل السماح بالظهور فوق التطبيقات ثم ارجع للتطبيق");
            return;
        }
        startService(new Intent(this, FloatingService.class));
        updateStatus("تم تشغيل النافذة العائمة");
    }

    private void updateStatus(String message) {
        if (statusView != null) statusView.setText(message);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }
}
