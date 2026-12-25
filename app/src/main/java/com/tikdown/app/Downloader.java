package com.tikdown.app;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;

public class Downloader {
    public static void start(Context ctx, String url) {
        String name = "TikDown_" + System.currentTimeMillis() + ".mp4";
        DownloadManager.Request req =
                new DownloadManager.Request(Uri.parse(url));
        req.setTitle(name);
        req.setDescription("بينزل بدون علامة مائية");
        req.setNotificationVisibility(
                DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        req.setDestinationInExternalPublicDir(
                Environment.DIRECTORY_DOWNLOADS, name);
        DownloadManager dm = (DownloadManager)
                ctx.getSystemService(Context.DOWNLOAD_SERVICE);
        dm.enqueue(req);
    }
}
