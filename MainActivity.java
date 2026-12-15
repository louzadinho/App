package com.meusbots.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.*;
import org.json.*;

public class MainActivity extends Activity {
    LinearLayout list;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(U.BG);
        LinearLayout h = U.header(this, "Meus bots", false);
        h.addView(U.btn(this, "⚙", false, v -> settings()));
        h.addView(U.btn(this, "+", true, v -> startActivity(new Intent(this, EditActivity.class))));
        ScrollView sv = new ScrollView(this); list = new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL); sv.addView(list);
        root.addView(h); root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
    }

    @Override protected void onResume() { super.onResume(); fill(); }

    void fill() {
        list.removeAllViews(); JSONArray a = Store.all(this);
        if (a.length() == 0) {
            TextView e = U.tv(this, "Nenhum bot ainda.\nToque em + para criar o primeiro.", 16, U.MUTE);
            e.setGravity(Gravity.CENTER); e.setPadding(0, U.dp(this, 48), 0, 0); list.addView(e); return;
        }
        for (int i = 0; i < a.length(); i++) {
            JSONObject b = a.optJSONObject(i); if (b == null) continue;
            LinearLayout r = new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(U.dp(this, 16), U.dp(this, 12), U.dp(this, 16), U.dp(this, 12));
            r.addView(U.avatar(this, b, 52));
            LinearLayout t = new LinearLayout(this); t.setOrientation(LinearLayout.VERTICAL); t.setPadding(U.dp(this, 12), 0, 0, 0);
            t.addView(U.tv(this, b.optString("name"), 17, U.INK));
            JSONArray m = b.optJSONArray("msgs");
            String last = m != null && m.length() > 0 ? m.optJSONObject(m.length() - 1).optString("t") : "Toque para conversar";
            TextView l = U.tv(this, last, 14, U.MUTE); l.setSingleLine(true); l.setEllipsize(TextUtils.TruncateAt.END); t.addView(l);
            r.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
            final String id = b.optString("id");
            r.setOnClickListener(v -> { Intent in = new Intent(this, ChatActivity.class); in.putExtra("id", id); startActivity(in); });
            list.addView(r);
        }
    }

    void settings() {
        EditText e = U.edit(this, "sk-ant-...", false); e.setText(Store.key(this));
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        new AlertDialog.Builder(this).setTitle("Chave de API da Anthropic")
            .setMessage("Crie em console.anthropic.com. Fica salva só neste aparelho e o uso é cobrado na sua conta.")
            .setView(e).setPositiveButton("Salvar", (d, w) -> Store.sp(this).edit().putString("key", e.getText().toString().trim()).apply())
            .setNegativeButton("Cancelar", null).show();
    }
}
