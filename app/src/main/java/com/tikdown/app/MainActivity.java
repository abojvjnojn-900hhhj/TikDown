package com.tikdown.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private Api.Info info;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 48, 48, 48);

        EditText input = new EditText(this);
        input.setHint("الصق رابط تيك توك هنا");

        Button check = new Button(this);
        check.setText("اعرف الحجم");

        TextView result = new TextView(this);
        result.setTextSize(18);

        Button download = new Button(this);
        download.setText("نزل بدون علامة مائية");
        download.setEnabled(false);

        root.addView(input);
        root.addView(check);
        root.addView(result);
        root.addView(download);
        setContentView(root);

        check.setOnClickListener(v -> {
            String link = Api.extract(input.getText().toString());
            result.setText("بيجيب البيانات...");
            new Thread(() -> {
                try {
                    info = Api.fetch(link);
                    double mb = info.size / 1024.0 / 1024.0;
                    runOnUiThread(() -> {
                        result.setText(String.format(
                                "الحجم: %.2f ميجا", mb));
                        download.setEnabled(true);
                    });
                } catch (Exception e) {
                    runOnUiThread(() ->
                            result.setText("فشل: " + e.getMessage()));
                }
            }).start();
        });

        download.setOnClickListener(v -> {
            if (info != null) {
                Downloader.start(this, info.play);
                Toast.makeText(this, "بدأ التنزيل",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
