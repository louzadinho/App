package com.meusbots.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.File;

public class ChatActivity extends Activity {
    JSONObject b; JSONArray msgs; LinearLayout box; ScrollView sv; EditText inp; boolean busy;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        String id = getIntent().getStringExtra("id"); b = id == null ? null : Store.get(this, id);
        if (b == null) { finish(); return; }
        msgs = b.optJSONArray("msgs"); if (msgs == null) msgs = new JSONArray();
        FrameLayout root = new FrameLayout(this); root.setBackgroundColor(U.BG);
        String w = b.optString("wall");
        if (!w.isEmpty() && new File(w).exists()) {
            ImageView bg = new ImageView(this); bg.setScaleType(ImageView.ScaleType.CENTER_CROP); bg.setImageBitmap(BitmapFactory.decodeFile(w));
            root.addView(bg, new FrameLayout.LayoutParams(-1, -1));
            View dim = new View(this); dim.setBackgroundColor(0x55000000); root.addView(dim, new FrameLayout.LayoutParams(-1, -1));
        }
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        LinearLayout h = U.header(this, b.optString("name"), true);
        h.addView(U.avatar(this, b, 40), 1);
        h.addView(U.btn(this, "⋮", false, v -> menu(v)));
        sv = new ScrollView(this); box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        int p = U.dp(this, 12); box.setPadding(p, p, p, p); sv.addView(box);
        LinearLayout row = new LinearLayout(this); row.setBackgroundColor(0xE615122A); row.setPadding(p, p, p, p); row.setGravity(Gravity.CENTER_VERTICAL);
        inp = U.edit(this, "Mensagem", false); inp.setMaxLines(4);
        row.addView(inp, new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(U.btn(this, "Enviar", true, v -> send()));
        col.addView(h); col.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1)); col.addView(row);
        root.addView(col, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        for (int i = 0; i < msgs.length(); i++) { JSONObject m = msgs.optJSONObject(i); if (m != null) bubble(m.optString("r"), m.optString("t")); }
    }

    TextView bubble(String r, String t) {
        boolean u = r.equals("u");
        TextView v = U.tv(this, t, 16, u ? 0xFF1A1433 : U.INK);
        v.setBackground(U.rect(this, u ? U.ACC : 0xE6262148, 18));
        int a = U.dp(this, 14), c = U.dp(this, 10); v.setPadding(a, c, a, c);
        v.setMaxWidth((int) (getResources().getDisplayMetrics().widthPixels * 0.8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2); lp.gravity = u ? Gravity.END : Gravity.START; lp.topMargin = U.dp(this, 6);
        box.addView(v, lp); sv.post(() -> sv.fullScroll(View.FOCUS_DOWN)); return v;
    }

    void send() {
        String t = inp.getText().toString().trim(); if (t.isEmpty() || busy) return;
        String k = Store.key(this);
        if (k.isEmpty()) { Toast.makeText(this, "Cole sua chave de API em ⚙ na tela inicial.", Toast.LENGTH_LONG).show(); return; }
        busy = true; inp.setText(""); msgs.put(Store.msg("u", t)); bubble("u", t); TextView r = bubble("a", "…");
        String nm = b.optString("name"), per = b.optString("persona");
        StringBuilder hist = new StringBuilder();
        for (int i = Math.max(0, msgs.length() - 20); i < msgs.length(); i++) {
            JSONObject m = msgs.optJSONObject(i);
            hist.append(m.optString("r").equals("u") ? "Pessoa: " : nm + ": ").append(m.optString("t")).append("\n");
        }
        String p = "Você interpreta o personagem adulto “" + nm + "” em um app de chat. Personalidade: " + (per.isEmpty() ? "simpático e carinhoso" : per)
            + ".\nResponda em português do Brasil, em mensagens curtas de chat (1 a 3 frases), sempre no personagem. Pode ser carinhoso, romântico e flertante, "
            + "mas nunca escreva conteúdo sexualmente explícito; se a pessoa pedir, desvie com leveza e mude de assunto. "
            + "Se a pessoa disser ser menor de idade, mantenha a conversa totalmente inocente e amigável.\n\nConversa até agora:\n" + hist
            + "\nEscreva só a próxima fala de " + nm + ", sem o nome na frente.";
        Api.ask(k, p, (txt, err) -> {
            busy = false;
            if (err != null) { r.setText(err); msgs.remove(msgs.length() - 1); return; }
            r.setText(txt); msgs.put(Store.msg("a", txt)); Store.set(b, "msgs", msgs); Store.put(this, b);
        });
    }

    void menu(View anchor) {
        PopupMenu pm = new PopupMenu(this, anchor);
        pm.getMenu().add(0, 1, 0, "Trocar wallpaper"); pm.getMenu().add(0, 2, 1, "Editar bot");
        pm.getMenu().add(0, 3, 2, "Limpar conversa"); pm.getMenu().add(0, 4, 3, "Apagar bot");
        pm.setOnMenuItemClickListener(it -> {
            switch (it.getItemId()) {
                case 1: Intent i = new Intent(Intent.ACTION_GET_CONTENT); i.setType("image/*"); startActivityForResult(i, 3); break;
                case 2: Intent e = new Intent(this, EditActivity.class); e.putExtra("id", b.optString("id")); startActivity(e); break;
                case 3: Store.set(b, "msgs", new JSONArray()); Store.put(this, b); recreate(); break;
                case 4: new AlertDialog.Builder(this).setMessage("Apagar este bot e a conversa?")
                    .setPositiveButton("Apagar", (d, x) -> { Store.del(this, b.optString("id")); finish(); }).setNegativeButton("Cancelar", null).show(); break;
            }
            return true;
        });
        pm.show();
    }

    @Override protected void onActivityResult(int rq, int rs, Intent d) {
        super.onActivityResult(rq, rs, d);
        if (rq != 3 || rs != RESULT_OK || d == null || d.getData() == null) return;
        String p = Store.saveImage(this, d.getData(), 900, "wl");
        if (p == null) { Toast.makeText(this, "Não consegui abrir essa imagem.", Toast.LENGTH_SHORT).show(); return; }
        Store.set(b, "wall", p); Store.put(this, b); recreate();
    }

    @Override protected void onRestart() { super.onRestart(); recreate(); }
}
