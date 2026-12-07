package com.hozaifa.pubg;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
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

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public class MainActivity extends Activity {

    private static final String PREFS = "hozifa_pubg_prefs";
    private static final String SAVED_CODES = "saved_codes_set";
    private static final int REQUEST_OVERLAY_PERMISSION = 1001;

    private static final String[] PREFIXES = {
            "363", "362", "364"
    };

    private static final String[] EXCLUDED = {
            "363288557", "362264661", "363218083",
            "363406709", "363407709", "363401709"
    };

    private final Set<String> excludedSet = new HashSet<>(Arrays.asList(EXCLUDED));
    private final Set<String> historyCodes = new LinkedHashSet<>();
    private final Random random = new Random();

    private EditText prefixInput;
    private TextView generatedCodeView;
    private TextView historyView;
    private String currentCode = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        loadSavedCodes();

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#121212"));
        scrollView.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(36, 48, 36, 48);

        TextView titleView = new TextView(this);
        titleView.setText("Hozifa PUBG Code Generator");
        titleView.setTextColor(Color.WHITE);
        titleView.setTextSize(22f);
        titleView.setGravity(Gravity.CENTER);
        titleView.setPadding(0, 0, 0, 28);
        root.addView(titleView);

        TextView prefixLabel = new TextView(this);
        prefixLabel.setText("3-digit prefix (e.g. 363):");
        prefixLabel.setTextColor(Color.LTGRAY);
        prefixLabel.setTextSize(15f);
        prefixLabel.setPadding(0, 0, 0, 10);
        root.addView(prefixLabel);

        prefixInput = new EditText(this);
        prefixInput.setHint("363");
        prefixInput.setText(PREFIXES[0]);
        prefixInput.setTextColor(Color.WHITE);
        prefixInput.setHintTextColor(Color.GRAY);
        prefix
