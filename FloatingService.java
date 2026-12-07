package com.hozaifa.pubg;

import android.app.Service;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.os.Build;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.HashSet;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public class FloatingService extends Service {
    private WindowManager windowManager;
    private View panel;
    private TextView codeView;
    private final Random random = new Random();
    private final Set<String> seen = new HashSet<>();
    private static final String[] PREFIXES = {"363", "362", "355"};

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (panel != null) return START_NOT_STICKY;
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        if (windowManager == null) {
            stopSelf();
            return START_NOT_STICKY;
        }

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(18, 14, 18, 14);
        box.setBackgroundColor(Color.rgb(29, 39, 53));

        TextView title = new TextView(this);
        title.setText("حذيفه ببجي  ⋮ اسحب للتحريك");
        title.setTextColor(Color.WHITE);
        title.setTextSize(16);
        title.setGravity(Gravity.CENTER);
        box.addView(title);

        codeView = new TextView(this);
        codeView.setText("اضغط توليد");
        codeView.setTextColor(Color.WHITE);
        codeView.setTextSize(22);
        codeView.setGravity(Gravity.CENTER);
        codeView.setPadding(8, 14, 8, 14);
        box.addView(codeView);

        Button generate = new Button(this);
        generate.setText("توليد احتمال");
        generate.setOnClickListener(v -> generateCode());
        box.addView(generate);

        Button copy = new Button(this);
        copy.setText("نسخ");
        copy.setOnClickListener(v -> copyCode());
        box.addView(copy);

        Button close = new Button(this);
        close.setText("إخفاء النافذة");
        close.setOnClickListener(v -> stopSelf());
        box.addView(close);

        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.END;
        params.x = 20;
        params.y = 180;

        title.setOnTouchListener(new View.OnTouchListener() {
            private float startX, startY;
            private int startWindowX, startWindowY;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        startX = event.getRawX();
                        startY = event.getRawY();
                        startWindowX = params.x;
                        startWindowY = params.y;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        params.x = startWindowX + (int) (startX - event.getRawX());
                        params.y = startWindowY + (int) (event.getRawY() - startY);
                        if (windowManager != null && panel != null) {
                            windowManager.updateViewLayout(panel, params);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        return true;
                    default:
                        return false;
                }
            }
        });

        panel = box;
        try {
            windowManager.addView(panel, params);
        } catch (RuntimeException exception) {
            panel = null;
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    private void generateCode() {
        for (int attempt = 0; attempt < 20000; attempt++) {
            String prefix = PREFIXES[random.nextInt(PREFIXES.length)];
            String suffix = String.format(Locale.US, "%06d", random.nextInt(1000000));
            String value = prefix + suffix;
            if (seen.add(value)) {
                codeView.setText(value);
                return;
            }
        }
        codeView.setText("تعذر التوليد");
    }

    private void copyCode() {
        String value = codeView.getText().toString().trim();
        if (!value.matches("[0-9]{9}")) {
            Toast.makeText(this, "ولّد احتمالاً أولاً", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("PUBG possibility", value));
            Toast.makeText(this, "تم النسخ", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroy() {
        if (panel != null && windowManager != null) {
            try { windowManager.removeView(panel); } catch (IllegalArgumentException ignored) { }
        }
        panel = null;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
