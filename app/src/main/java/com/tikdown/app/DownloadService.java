package com.tikdown.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.widget.Toast;

import com.yausername.ffmpeg.FFmpeg;
import com.yausername.youtubedl_android.YoutubeDL;
import com.yausername.youtubedl_android.YoutubeDLRequest;

import java.io.File;

public class DownloadService extends Service {
    public IBinder onBind(Intent i) { return null; }

    public int onStartCommand(Intent intent, int flags, int id) {
        String link = intent.getStringExtra("link");
        int height = intent.getIntExtra("height", 0);
        startForeground(1, notif("VidDown بينزّل الفيديو..."));

        new Thread(() -> {
            try {
                YoutubeDL.getInstance().init(this);
                FFmpeg.getInstance().init(this);

                File dir = new File(Environment
                    .getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS), "VidDown");
                dir.mkdirs();

                String format = height > 0
                    ? "bv*[height<=" + height + "][ext=mp4]+ba[ext=m4a]"
                      + "/bv*[height<=" + height + "]+ba"
                      + "/b[height<=" + height + "]/b"
                    : "bv*+ba/b";

                YoutubeDLRequest req = new YoutubeDLRequest(link);
                req.addOption("-f", format);
                req.addOption("--merge-output-format", "mp4");
                req.addOption("--no-playlist");
                req.addOption("-o", dir.getAbsolutePath()
                    + "/%(title).150B [%(id)s].%(ext)s");

                YoutubeDL.getInstance().execute(req);
                toast("خلص، هتلاقيه في Download/VidDown");
            } catch (Exception e) {
                toast("معرفش ينزّله: " + e.getMessage());
            }
            stopForeground(true);
            stopSelf();
        }).start();

        return START_NOT_STICKY;
    }

    Notification notif(String text) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                "dl", "VidDown", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class)
                .createNotificationChannel(ch);
            return new Notification.Builder(this, "dl")
                .setContentTitle("VidDown")
                .setContentText(text)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .build();
        }
        return new Notification.Builder(this)
            .setContentTitle("VidDown")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .build();
    }

    void toast(String text) {
        new Handler(Looper.getMainLooper()).post(() ->
            Toast.makeText(this, text, Toast.LENGTH_LONG).show());
    }
}
