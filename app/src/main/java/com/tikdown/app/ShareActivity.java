package com.tikdown.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

public class ShareActivity extends Activity {
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        String text = getIntent().getStringExtra(Intent.EXTRA_TEXT);
        String link = Api.extract(text);
        if (link == null) { finish(); return; }

        if (Yt.isYoutube(link)) {
            String[] names = {"144p","240p","360p","480p","720p","1080p"};
            int[] heights = {144,240,360,480,720,1080};
            new AlertDialog.Builder(this,
                    android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("اختار الجودة")
                .setItems(names, (d, which) -> {
                    Yt.start(this, link, heights[which]);
                    Toast.makeText(this, "بينزّل " + names[which],
                        Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setOnCancelListener(d -> finish())
                .show();

        } else if (Yt.isFacebook(link)) {
            Yt.start(this, link, 0);
            Toast.makeText(this, "بينزّل من الفيس...",
                Toast.LENGTH_SHORT).show();
            finish();

        } else {
            Toast.makeText(this, "بينزّل من غير علامة...",
                Toast.LENGTH_SHORT).show();
            new Thread(() -> {
                try {
                    Api.Info info = Api.fetch(link);
                    Downloader.start(this, info.play);
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(this,
                        "معرفش ينزّله", Toast.LENGTH_LONG).show());
                }
            }).start();
            finish();
        }
    }
}
