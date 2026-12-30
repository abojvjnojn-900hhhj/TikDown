package com.tikdown.app;

import android.content.Context;
import android.os.Environment;
import android.widget.Toast;
import com.yausername.ffmpeg.FFmpeg;
import com.yausername.youtubedl_android.YoutubeDL;
import com.yausername.youtubedl_android.YoutubeDLRequest;
import java.io.File;

public class Yt {
    public static boolean isYoutube(String s) {
        return s.contains("youtube.com") || s.contains("youtu.be");
    }

    public static boolean isFacebook(String s) {
        return s.contains("facebook.com") || s.contains("fb.watch")
            || s.contains("fb.com");
    }

    public static void start(Context c, String link, int height) {
        new Thread(() -> {
            try {
                YoutubeDL.getInstance().init(c);
                FFmpeg.getInstance().init(c);
                                try {
                    YoutubeDL.getInstance().updateYoutubeDL(c,
                        YoutubeDL.UpdateChannel._NIGHTLY);
                                                    } catch (Exception e2) {
                    show(c, "التحديث فشل: " + e2.getCause());
                                }

                File dir = Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS);
                if (dir != null && !dir.exists()) dir.mkdirs();

                YoutubeDLRequest req = new YoutubeDLRequest(link);
                if (height > 0) {
                    req.addOption("-f",
                        "best[height<=" + height + "]/"
                        + "best[height<=" + height + "]/best");
                } else {
                    req.addOption("-f", "best");
                }
                req.addOption("--merge-output-format", "mp4");
                req.addOption("--no-update");
                req.addOption("--trim-filenames", "80");
                req.addOption("-o",
                    dir.getAbsolutePath() + "/%(title)s.%(ext)s");

                YoutubeDL.getInstance().execute(req);
                show(c, "خلص، هتلاقيه في Android/data/"
                    + "com.tikdown.app/files/Download");
            } catch (Exception e) {
                show(c, "معرفش ينزّله: " + e.getMessage());
            }
        }).start();
    }

    private static void show(Context c, String msg) {
        new android.os.Handler(android.os.Looper.getMainLooper())
            .post(() -> Toast.makeText(c, msg,
                Toast.LENGTH_LONG).show());
    }
}
