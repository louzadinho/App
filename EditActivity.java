package com.meusbots.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.*;
import org.json.*;

public class EditActivity extends Activity {
    JSONObject b; boolean isNew; EditText name, per; ImageView av; TextView wallLbl; String avPath = "", wallPath = "";

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        String id = getIntent().getStringExtra("id"); b = id == null ? null : Store.get(this, id); isNew = b == null;
        if (isNew) { b = new JSONObject(); Store.set(b, "id", "b" + System.currentTimeMillis()); Store.set(b, "msgs", new JSONArray()); }
        avPath = b.optString("avatar"); wallPath = b.optString("wall");
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(U.BG);
        root.addView(U.header(this, isNew ? "Novo bot" : "Editar bot", true));
        ScrollView sv = new ScrollView(this); LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        int p = U.dp(this, 16); f.setPadding(p, p, p, p); sv.addView(f);
        av = U.avatar(this, b, 80);
        name = U.edit(this, "Nome (ex.: Luna)", false); name.setText(b.optString("name"));
        per = U.edit(this, "Personalidade (ex.: divertida, carinhosa, adora café)", true); per.setText(b.optString("persona"));
        wallLbl = U.tv(this, wallPath.isEmpty() ? "Sem wallpaper" : "Wallpaper escolhido ✓", 14, U.MUTE);
        f.addView(av);
        f.addView(U.full(this, U.btn(this, "Foto do bot", false, v -> pick(1))));
        f.addView(U.full(this, name)); f.addView(U.full(this, per));
        f.addView(U.full(this, U.tv(this, "O bot é sempre um personagem adulto. Ele pode ser romântico e flertante, mas não escreve conteúdo explícito.", 13, U.MUTE)));
        f.addView(U.full(this, U.btn(this, "Escolher wallpaper da galeria", false, v -> pick(2))));
        f.addView(U.full(this, wallLbl));
        f.addView(U.full(this, U.tv(this, "Use fotos suas ou imagens que você tem direito de usar. Não use fotos de outras pessoas sem permissão.", 13, U.MUTE)));
        f.addView(U.full(this, U.btn(this, "Salvar bot", true, v -> save())));
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
    }

    void pick(int code) { Intent i = new Intent(Intent.ACTION_GET_CONTENT); i.setType("image/*"); startActivityForResult(i, code); }

    @Override protected void onActivityResult(int rq, int rs, Intent d) {
        super.onActivityResult(rq, rs, d);
        if (rs != RESULT_OK || d == null || d.getData() == null) return;
        String p = Store.saveImage(this, d.getData(), rq == 1 ? 256 : 900, rq == 1 ? "av" : "wl");
        if (p == null) { Toast.makeText(this, "Não consegui abrir essa imagem.", Toast.LENGTH_SHORT).show(); return; }
        if (rq == 1) { avPath = p; av.setImageBitmap(BitmapFactory.decodeFile(p)); }
        else { wallPath = p; wallLbl.setText("Wallpaper escolhido ✓"); }
    }

    void save() {
        String n = name.getText().toString().trim();
        if (n.isEmpty()) { Toast.makeText(this, "Dê um nome ao bot.", Toast.LENGTH_SHORT).show(); return; }
        Store.set(b, "name", n); Store.set(b, "persona", per.getText().toString().trim());
        Store.set(b, "avatar", avPath); Store.set(b, "wall", wallPath);
        Store.put(this, b); finish();
    }
}
