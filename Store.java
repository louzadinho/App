package com.meusbots.app;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.util.Scanner;

class Store {
    static SharedPreferences sp(Context c) { return c.getSharedPreferences("d", 0); }
    static String key(Context c) { return sp(c).getString("key", ""); }
    static JSONArray all(Context c) { try { return new JSONArray(sp(c).getString("bots", "[]")); } catch (Exception e) { return new JSONArray(); } }
    static void saveAll(Context c, JSONArray a) { sp(c).edit().putString("bots", a.toString()).apply(); }
    static void set(JSONObject o, String k, Object v) { try { o.put(k, v); } catch (Exception e) { } }
    static JSONObject msg(String r, String t) { JSONObject o = new JSONObject(); set(o, "r", r); set(o, "t", t); return o; }
    static JSONObject get(Context c, String id) {
        JSONArray a = all(c);
        for (int i = 0; i < a.length(); i++) { JSONObject o = a.optJSONObject(i); if (o != null && id.equals(o.optString("id"))) return o; }
        return null;
    }
    static void put(Context c, JSONObject b) {
        JSONArray a = all(c), n = new JSONArray(); boolean f = false; String id = b.optString("id");
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i); if (o == null) continue;
            if (id.equals(o.optString("id"))) { n.put(b); f = true; } else n.put(o);
        }
        if (!f) { JSONArray m = new JSONArray(); m.put(b); for (int i = 0; i < n.length(); i++) m.put(n.opt(i)); n = m; }
        saveAll(c, n);
    }
    static void del(Context c, String id) {
        JSONArray a = all(c), n = new JSONArray();
        for (int i = 0; i < a.length(); i++) { JSONObject o = a.optJSONObject(i); if (o != null && !id.equals(o.optString("id"))) n.put(o); }
        saveAll(c, n);
    }
    static String saveImage(Context c, Uri u, int max, String pre) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options(); o.inJustDecodeBounds = true;
            try (InputStream in = c.getContentResolver().openInputStream(u)) { BitmapFactory.decodeStream(in, null, o); }
            int ss = 1; while (Math.max(o.outWidth, o.outHeight) / ss > max * 2) ss *= 2;
            BitmapFactory.Options p = new BitmapFactory.Options(); p.inSampleSize = ss; Bitmap b = null;
            try (InputStream in = c.getContentResolver().openInputStream(u)) { b = BitmapFactory.decodeStream(in, null, p); }
            if (b == null) return null;
            float s = Math.min(1f, (float) max / Math.max(b.getWidth(), b.getHeight()));
            if (s < 1f) b = Bitmap.createScaledBitmap(b, Math.round(b.getWidth() * s), Math.round(b.getHeight() * s), true);
            File f = new File(c.getFilesDir(), pre + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream out = new FileOutputStream(f)) { b.compress(Bitmap.CompressFormat.JPEG, 82, out); }
            return f.getAbsolutePath();
        } catch (Exception e) { return null; }
    }
}

class U {
    static final int BG = 0xFF15122A, CARD = 0xFF211D3C, ACC = 0xFFA892FF, INK = 0xFFEDE8FA, MUTE = 0xFF9D96C4;
    static int dp(Context c, int v) { return Math.round(v * c.getResources().getDisplayMetrics().density); }
    static GradientDrawable rect(Context c, int col, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(col); g.setCornerRadius(dp(c, r)); return g; }
    static TextView tv(Context c, String t, int sp, int col) { TextView v = new TextView(c); v.setText(t); v.setTextSize(sp); v.setTextColor(col); return v; }
    static Button btn(Context c, String t, boolean pri, View.OnClickListener l) {
        Button b = new Button(c); b.setText(t); b.setAllCaps(false); b.setMinWidth(0); b.setMinimumWidth(0);
        b.setTextColor(pri ? 0xFF1A1433 : INK); b.setBackground(rect(c, pri ? ACC : CARD, 14));
        b.setPadding(dp(c, 16), 0, dp(c, 16), 0); b.setOnClickListener(l); return b;
    }
    static <T extends View> T full(Context c, T v) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(c, 12); v.setLayoutParams(p); return v; }
    static EditText edit(Context c, String hint, boolean multi) {
        EditText e = new EditText(c); e.setHint(hint); e.setHintTextColor(MUTE); e.setTextColor(INK); e.setBackground(rect(c, CARD, 12));
        e.setPadding(dp(c, 12), dp(c, 12), dp(c, 12), dp(c, 12));
        if (multi) { e.setMinLines(4); e.setGravity(Gravity.TOP); }
        return e;
    }
    static LinearLayout header(Activity a, String t, boolean back) {
        LinearLayout h = new LinearLayout(a); h.setOrientation(LinearLayout.HORIZONTAL); h.setGravity(Gravity.CENTER_VERTICAL);
        h.setBackgroundColor(0xE615122A); h.setPadding(dp(a, 12), dp(a, 10), dp(a, 12), dp(a, 10));
        if (back) h.addView(btn(a, "←", false, v -> a.finish()));
        TextView x = tv(a, t, 20, INK); x.setTypeface(null, Typeface.BOLD); x.setPadding(dp(a, 12), 0, dp(a, 8), 0);
        h.addView(x, new LinearLayout.LayoutParams(0, -2, 1)); return h;
    }
    static ImageView avatar(Context c, JSONObject b, int size) {
        ImageView v = new ImageView(c); v.setLayoutParams(new LinearLayout.LayoutParams(dp(c, size), dp(c, size)));
        v.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable g = new GradientDrawable(); g.setShape(GradientDrawable.OVAL); g.setColor(CARD);
        v.setBackground(g); v.setClipToOutline(true);
        String p = b.optString("avatar"); if (!p.isEmpty() && new File(p).exists()) v.setImageBitmap(BitmapFactory.decodeFile(p));
        return v;
    }
}

class Api {
    interface CB { void done(String text, String err); }
    static void ask(String key, String prompt, CB cb) {
        new Thread(() -> {
            String t = null, e = null;
            try {
                HttpURLConnection c = (HttpURLConnection) new URL("https://api.anthropic.com/v1/messages").openConnection();
                c.setRequestMethod("POST"); c.setDoOutput(true); c.setConnectTimeout(15000); c.setReadTimeout(60000);
                c.setRequestProperty("content-type", "application/json"); c.setRequestProperty("x-api-key", key);
                c.setRequestProperty("anthropic-version", "2023-06-01");
                JSONObject body = new JSONObject().put("model", "claude-sonnet-5-5").put("max_tokens", 400)
                    .put("messages", new JSONArray().put(new JSONObject().put("role", "user").put("content", prompt)));
                try (OutputStream o = c.getOutputStream()) { o.write(body.toString().getBytes("UTF-8")); }
                int code = c.getResponseCode();
                InputStream is = code < 400 ? c.getInputStream() : c.getErrorStream();
                String s = new Scanner(is, "UTF-8").useDelimiter("\\A").next();
                if (code >= 400) e = code == 401 ? "Chave de API inválida." : code == 429 ? "Muitas mensagens. Espere um pouco." : "Erro " + code;
                else {
                    JSONArray ct = new JSONObject(s).getJSONArray("content"); StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < ct.length(); i++) sb.append(ct.getJSONObject(i).optString("text"));
                    t = sb.toString().trim();
                }
            } catch (Exception x) { e = "Sem conexão. Tente de novo."; }
            final String ft = t, fe = e;
            new Handler(Looper.getMainLooper()).post(() -> cb.done(ft, fe));
        }).start();
    }
}
