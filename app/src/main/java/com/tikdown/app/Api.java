package com.tikdown.app;

import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class Api {
    public static class Info {
        public String play;
        public long size;
        public String title;
    }

    public static Info fetch(String link) throws Exception {
        String api = "https://www.tikwm.com/api/?url="
                + URLEncoder.encode(link, "UTF-8");
        HttpURLConnection c = (HttpURLConnection) new URL(api).openConnection();
        c.setRequestProperty("User-Agent", "Mozilla/5.0");
        BufferedReader r = new BufferedReader(
                new InputStreamReader(c.getInputStream()));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null) sb.append(line);
        JSONObject data = new JSONObject(sb.toString()).getJSONObject("data");
        Info i = new Info();
        i.play = data.getString("play");
        i.size = data.optLong("size", 0);
        i.title = data.optString("title", "TikDown");
        return i;
    }

    public static String extract(String text) {
        if (text == null) return null;
        for (String w : text.split("\\s+")) {
            if (w.startsWith("http")) return w;
        }
        return text.trim();
    }
}
