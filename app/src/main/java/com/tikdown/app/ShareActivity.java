package com.tikdown.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

public class ShareActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        String text = getIntent().getStringExtra(Intent.EXTRA_TEXT);
        String link = Api.extract(text);
        Toast.makeText(this, "بيجيب الفيديو...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                Api.Info info = Api.fetch(link);
                Downloader.start(this, info.play);
                runOnUiThread(() -> Toast.makeText(this,
                        "بدأ التنزيل", Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                        "فشل: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
            finish();
        }).start();
    }
}
