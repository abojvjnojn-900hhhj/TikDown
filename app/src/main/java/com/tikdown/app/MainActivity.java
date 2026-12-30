package com.tikdown.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private Api.Info info;

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{
                "android.permission.POST_NOTIFICATIONS"}, 1);
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 48, 48, 48);

        TextView title = new TextView(this);
        title.setText("VidDown");
        title.setTextSize(28);

        EditText input = new EditText(this);
        input.setHint("الصق رابط تيك توك أو فيس أو يوتيوب");

        Button check = new Button(this);
        check.setText("فحص / تنزيل");

        TextView result = new TextView(this);

        Button download = new Button(this);
        download.setText("نزّل بدون علامة");
        download.setEnabled(false);

        root.addView(title);
        root.addView(input);
        root.addView(check);
        root.addView(result);
        root.addView(download);
        setContentView(root);

        check.setOnClickListener(v -> {
            String link = Api.extract(input.getText().toString());
            if (link == null || link.isEmpty()) return;

            if (Yt.isYoutube(link)) {
                String[] names = {"144p","240p","360p","480p","720p","1080p"};
                int[] heights = {144,240,360,480,720,1080};
                new AlertDialog.Builder(this)
                    .setTitle("اختار الجودة")
                    .setItems(names, (d, which) -> {
                        Yt.start(this, link, heights[which]);
                        result.setText("بينزّل " + names[which]
                            + " في Download/VidDown");
                    }).show();
                return;
            }

            if (Yt.isFacebook(link)) {
                Yt.start(this, link, 0);
                result.setText("بينزّل من الفيس في Download/VidDown");
                return;
            }

            result.setText("بيجيب البيانات...");
            download.setEnabled(false);
            new Thread(() -> {
                try {
                    info = Api.fetch(link);
                    double mb = info.size / 1024.0 / 1024.0;
                    runOnUiThread(() -> {
                        result.setText(String.format(
                            "الحجم: %.2f MB", mb));
                        download.setEnabled(true);
                    });
                } catch (Exception e) {
                    runOnUiThread(() ->
                        result.setText("معرفش يجيب الفيديو"));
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
