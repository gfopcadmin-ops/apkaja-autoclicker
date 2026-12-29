package com.apkaja.autoclicker;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Halaman utama Klik Otomatis (auto clicker).
 * Mengatur interval klik (20-10000 ms) dan memandu mengaktifkan Layanan Aksesibilitas.
 * Panel mengambang dikendalikan oleh AutoClickService setelah layanan aktif.
 */
public class MainActivity extends Activity {

    private static final int BG = 0xFF0A1420;
    private static final int CARD = 0xFF13253A;
    private static final int ACCENT = 0xFF56D6F0;
    private static final int GOLD = 0xFFE9C46A;
    private static final int TEXT = 0xFFF2F7FA;
    private static final int MUTED = 0xFF93A9BF;
    private static final int DARK = 0xFF06202C;
    private static final int OK = 0xFF4CD97B;
    private static final int BAD = 0xFFFF6B6B;

    private static final int[] PRESETS = {100, 250, 500, 1000};

    private SharedPreferences prefs;
    private EditText inInterval;
    private TextView tvAccStatus, tvHint;
    private final TextView[] presetBtn = new TextView[4];

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable round(int fill, int stroke, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(dp(r));
        if (stroke != 0) g.setStroke(dp(1.2f), stroke);
        return g;
    }

    private TextView label(String s, int color, float size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("autoclicker", MODE_PRIVATE);

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(24));
        sv.addView(root);

        root.addView(label("Klik Otomatis", GOLD, 23, true));
        root.addView(label("Auto clicker dengan beberapa titik \u2022 interval 20\u201310.000 ms", MUTED, 12, false));

        // Status layanan
        LinearLayout c0 = new LinearLayout(this);
        c0.setOrientation(LinearLayout.VERTICAL);
        c0.setBackground(round(CARD, 0, 22));
        c0.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams c0lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        c0lp.topMargin = dp(18);
        root.addView(c0, c0lp);
        c0.addView(label("Langkah 1 \u2014 aktifkan layanan", GOLD, 12, true));
        tvAccStatus = label("", TEXT, 16, true);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(6);
        c0.addView(tvAccStatus, slp);
        tvHint = label("", MUTED, 13, false);
        tvHint.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(6);
        c0.addView(tvHint, hlp);

        TextView btnAcc = label("Buka Pengaturan Aksesibilitas", DARK, 16, true);
        btnAcc.setGravity(Gravity.CENTER);
        btnAcc.setBackground(round(ACCENT, 0, 14));
        LinearLayout.LayoutParams albp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        albp.topMargin = dp(12);
        c0.addView(btnAcc, albp);
        btnAcc.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
                    Toast.makeText(MainActivity.this, "Pilih \u201cKlik Otomatis\u201d lalu aktifkan.", Toast.LENGTH_LONG).show();
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Buka Setelan > Aksesibilitas > Klik Otomatis", Toast.LENGTH_LONG).show();
                }
            }
        });

        // Interval
        LinearLayout c1 = new LinearLayout(this);
        c1.setOrientation(LinearLayout.VERTICAL);
        c1.setBackground(round(CARD, 0, 22));
        c1.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams c1lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        c1lp.topMargin = dp(14);
        root.addView(c1, c1lp);
        c1.addView(label("Langkah 2 \u2014 atur interval antar klik", GOLD, 12, true));

        LinearLayout rowP = new LinearLayout(this);
        rowP.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rplp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rplp.topMargin = dp(10);
        c1.addView(rowP, rplp);
        for (int i = 0; i < 4; i++) {
            final int ms = PRESETS[i];
            presetBtn[i] = label(ms < 1000 ? ms + " ms" : (ms / 1000) + " dtk", TEXT, 13, true);
            presetBtn[i].setGravity(Gravity.CENTER);
            presetBtn[i].setPadding(dp(2), dp(10), dp(2), dp(10));
            presetBtn[i].setClickable(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            lp.leftMargin = dp(3);
            lp.rightMargin = dp(3);
            rowP.addView(presetBtn[i], lp);
            presetBtn[i].setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    inInterval.setText(String.valueOf(ms));
                    simpanInterval();
                }
            });
        }

        inInterval = new EditText(this);
        inInterval.setText(String.valueOf(prefs.getInt("interval", 500)));
        inInterval.setInputType(InputType.TYPE_CLASS_NUMBER);
        inInterval.setTextColor(TEXT);
        inInterval.setTextSize(18);
        inInterval.setGravity(Gravity.CENTER);
        inInterval.setSingleLine(true);
        inInterval.setBackground(round(0xFF0C1B2B, 0x5556D6F0, 12));
        inInterval.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
        LinearLayout.LayoutParams iplp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        iplp.topMargin = dp(10);
        c1.addView(inInterval, iplp);

        TextView btnSave = label("Simpan Interval", DARK, 16, true);
        btnSave.setGravity(Gravity.CENTER);
        btnSave.setBackground(round(ACCENT, 0, 14));
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        sblp.topMargin = dp(10);
        c1.addView(btnSave, sblp);
        btnSave.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { simpanInterval(); }
        });
        TextView inote = label("Interval = jeda antar titik yang diklik (ms). 500 ms = 2 klik per detik di satu titik. Setiap titik diklik bergiliran, lama tekan 40 ms.", MUTED, 12, false);
        LinearLayout.LayoutParams inlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inlp.topMargin = dp(8);
        c1.addView(inote, inlp);

        // Panel
        LinearLayout c2 = new LinearLayout(this);
        c2.setOrientation(LinearLayout.VERTICAL);
        c2.setBackground(round(CARD, 0, 22));
        c2.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams c2lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        c2lp.topMargin = dp(14);
        root.addView(c2, c2lp);
        c2.addView(label("Langkah 3 \u2014 tampilkan panel mengambang", GOLD, 12, true));
        TextView p2 = label("\u2022 Tombol + menambah titik di tengah layar. Geser titik ke target yang diinginkan (maksimal 6 titik).\n"
                + "\u2022 Tekan lama pada titik untuk menghapusnya.\n"
                + "\u2022 Tombol \u25B6 mulai mengklik semua titik bergiliran; \u25A0 menghentikan. Tombol \u2715 menutup panel (ketuk \u201cTampilkan Panel\u201d untuk membuka lagi).\n"
                + "\u2022 Titik dan interval tersimpan otomatis.", MUTED, 13, false);
        p2.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams p2lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p2lp.topMargin = dp(6);
        c2.addView(p2, p2lp);

        TextView btnPanel = label("Tampilkan Panel", DARK, 16, true);
        btnPanel.setGravity(Gravity.CENTER);
        btnPanel.setBackground(round(OK, 0, 14));
        LinearLayout.LayoutParams pblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        pblp.topMargin = dp(12);
        c2.addView(btnPanel, pblp);
        btnPanel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (!isAccEnabled() || AutoClickService.instance == null) {
                    Toast.makeText(MainActivity.this, "Aktifkan dulu layanan Klik Otomatis di Pengaturan Aksesibilitas.", Toast.LENGTH_LONG).show();
                    return;
                }
                AutoClickService.instance.syncPanel();
                AutoClickService.instance.showPanel();
                Toast.makeText(MainActivity.this, "Panel ditampilkan. Kembali ke layar yang ingin diklik.", Toast.LENGTH_SHORT).show();
                moveTaskToBack(true);
            }
        });

        TextView dis = label("Catatan: layanan aksesibilitas hanya dipakai untuk mengirim ketukan (gesture) ke titik yang Anda tandai. Aplikasi tidak membaca ketikan, kata sandi, atau isi layar. Klik otomatis bisa melanggar aturan sebagian game/aplikasi \u2014 gunakan dengan bijak.", 0xFFA9C1D6, 12, false);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(14);
        root.addView(dis, dlp);

        TextView footer = label("APK Aja \u2022 apkaja.com \u2022 v1.0.0", 0xFF5A7896, 11, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(18);
        root.addView(footer, flp);

        setContentView(sv);
        paintPresets();
    }

    private boolean isAccEnabled() {
        try {
            String enabled = Settings.Secure.getString(getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (TextUtils.isEmpty(enabled)) return false;
            ComponentName cn = new ComponentName(this, AutoClickService.class);
            String full = cn.flattenToString();
            String shortName = cn.flattenToShortString();
            for (String s : enabled.split(":")) {
                if (s.equalsIgnoreCase(full) || s.equalsIgnoreCase(shortName)) return true;
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    private void simpanInterval() {
        String s = inInterval.getText().toString().trim();
        int v;
        try {
            v = Integer.parseInt(s);
        } catch (Exception e) {
            v = -1;
        }
        if (v < 20 || v > 10000) {
            Toast.makeText(this, "Interval harus 20\u201310.000 ms (milia detik).", Toast.LENGTH_LONG).show();
            return;
        }
        prefs.edit().putInt("interval", v).apply();
        paintPresets();
        Toast.makeText(this, "Interval disimpan: " + v + " ms", Toast.LENGTH_SHORT).show();
        if (AutoClickService.instance != null) AutoClickService.instance.syncPanel();
    }

    private void paintPresets() {
        int cur = prefs.getInt("interval", 500);
        for (int i = 0; i < 4; i++) {
            boolean on = (PRESETS[i] == cur);
            presetBtn[i].setBackground(round(on ? ACCENT : 0xFF0C1B2B, on ? 0 : 0x5556D6F0, 12));
            presetBtn[i].setTextColor(on ? DARK : TEXT);
        }
    }

    private void refreshStatus() {
        boolean acc = isAccEnabled();
        boolean svc = AutoClickService.instance != null;
        if (acc && svc) {
            tvAccStatus.setText("Layanan aksesibilitas: AKTIF");
            tvAccStatus.setTextColor(OK);
            tvHint.setText("Panel mengambang siap dipakai. Tekan tombol hijau \u201cTampilkan Panel\u201d di bawah.");
        } else if (acc && !svc) {
            tvAccStatus.setText("Layanan aksesibilitas: AKTIF, panel belum tersambung");
            tvAccStatus.setTextColor(GOLD);
            tvHint.setText("Matikan lalu aktifkan lagi layanan \u201cKlik Otomatis\u201d di Pengaturan Aksesibilitas, atau buka ulang aplikasi ini.");
        } else {
            tvAccStatus.setText("Layanan aksesibilitas: BELUM AKTIF");
            tvAccStatus.setTextColor(BAD);
            tvHint.setText("Buka Setelan > Aksesibilitas (atau Aksesibilitas > Aplikasi terpasang) > Klik Otomatis > aktifkan. Setelah aktif, panel hijau muncul otomatis di sisi layar.");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
        paintPresets();
    }
}