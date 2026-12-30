package com.tikdown.app;

import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class Yt {
    public static boolean isYoutube(String link) {
        return link != null && (link.contains("youtube.com")
                || link.contains("youtu.be"));
    }

    public static boolean isFacebook(String link) {
        return link != null && (link.contains("facebook.com")
                || link.contains("fb.watch")
                || link.contains("fb.com"));
    }

    public static void start(Context ctx, String link, int height) {
        Intent i = new Intent(ctx, DownloadService.class);
        i.putExtra("link", link);
        i.putExtra("height", height);
        if (Build.VERSION.SDK_INT >= 26) {
            ctx.startForegroundService(i);
        } else {
            ctx.startService(i);
        }
    }
}
