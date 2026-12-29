package com.apkaja.autoclicker;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

/**
 * Layanan Aksesibilitas Klik Otomatis.
 * Menampilkan panel mengambang (overlay tipe TYPE_ACCESSIBILITY_OVERLAY, tanpa izin overlay tambahan)
 * dan titik-titik yang bisa digeser. Klik dikirim lewat dispatchGesture ke titik secara bergiliran
 * dengan interval yang diatur di halaman utama.
 */
public class AutoClickService extends AccessibilityService {

    public static final String ACTION_SYNC = "com.apkaja.autoclicker.SYNC";
    public static AutoClickService instance;

    private WindowManager wm;
    private Handler handler;
    private SharedPreferences prefs;

    private final List<Marker> markers = new ArrayList<Marker>();
    private View panel;
    private WindowManager.LayoutParams panelLp;
    private TextView btnToggle;
    private boolean running = false;
    private int clickIndex = 0;
    private int interval = 500;
    private boolean syncing = false;

    private static class Marker {
        int[] pt; // pusat titik dalam koordinat layar (px)
        View v;
        WindowManager.LayoutParams lp;
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable shape(int fill, int stroke, float radius, boolean oval) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(oval ? GradientDrawable.OVAL : GradientDrawable.RECTANGLE);
        g.setColor(fill);
        if (oval) g.setSize(dp(44), dp(44));
        else g.setCornerRadius(dp(radius));
        if (stroke != 0) g.setStroke(dp(2), stroke);
        return g;
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
        wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        handler = new Handler(Looper.getMainLooper());
        prefs = getSharedPreferences("autoclicker", MODE_PRIVATE);
        loadPoints();
        showPanel();
    }

    // ---------------- persistensi ----------------

    private void loadPoints() {
        markers.clear();
        try {
            String s = prefs.getString("points", "[]");
            JSONArray arr = new JSONArray(s);
            for (int i = 0; i < arr.length() && markers.size() < 6; i++) {
                JSONArray p = arr.getJSONArray(i);
                addMarker(p.getInt(0), p.getInt(1), false);
            }
        } catch (Exception e) {
            // data rusak diabaikan
        }
    }

    private void savePoints() {
        try {
            JSONArray arr = new JSONArray();
            for (Marker m : markers) {
                JSONArray p = new JSONArray();
                p.put(m.pt[0]);
                p.put(m.pt[1]);
                arr.put(p);
            }
            prefs.edit().putString("points", arr.toString()).apply();
        } catch (Exception e) {
            // abaikan
        }
    }

    // ---------------- titik (marker) ----------------

    private void addMarker(int cx, int cy, boolean save) {
        if (markers.size() >= 6) {
            toast("Maksimal 6 titik. Hapus salah satu dengan menekan lama.");
            return;
        }
        DisplayMetrics dm = getResources().getDisplayMetrics();
        int maxX = dm.widthPixels;
        int maxY = dm.heightPixels;
        final int size = dp(44);
        cx = Math.max(size / 2, Math.min(maxX - size / 2, cx));
        cy = Math.max(size / 2, Math.min(maxY - size / 2, cy));

        final Marker mk = new Marker();
        mk.pt = new int[]{cx, cy};
        View v = new View(this);
        v.setBackground(shape(0x99FF3B30, 0xFFFFFFFF, 0, true));
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                size, size,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = cx - size / 2;
        lp.y = cy - size / 2;
        mk.v = v;
        mk.lp = lp;

        final int slop = ViewConfiguration.get(this).getScaledTouchSlop();
        v.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY;
            int startLpX, startLpY;
            boolean moved;
            final Runnable longPress = new Runnable() {
                public void run() {
                    removeMarker(mk);
                    toast("Titik dihapus.");
                }
            };

            public boolean onTouch(View view, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = e.getRawX();
                        downY = e.getRawY();
                        startLpX = mk.lp.x;
                        startLpY = mk.lp.y;
                        moved = false;
                        handler.postDelayed(longPress, 550);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = e.getRawX() - downX;
                        float dy = e.getRawY() - downY;
                        if (!moved && (Math.abs(dx) > slop || Math.abs(dy) > slop)) {
                            moved = true;
                            handler.removeCallbacks(longPress);
                        }
                        if (moved) {
                            DisplayMetrics dm = getResources().getDisplayMetrics();
                            int nx = (int) (startLpX + dx);
                            int ny = (int) (startLpY + dy);
                            nx = Math.max(-dp(10), Math.min(dm.widthPixels - dp(34), nx));
                            ny = Math.max(-dp(10), Math.min(dm.heightPixels - dp(34), ny));
                            mk.lp.x = nx;
                            mk.lp.y = ny;
                            try {
                                wm.updateViewLayout(mk.v, mk.lp);
                            } catch (Exception ignored) {
                            }
                            mk.pt[0] = nx + dp(22);
                            mk.pt[1] = ny + dp(22);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        handler.removeCallbacks(longPress);
                        if (moved) savePoints();
                        return true;
                }
                return false;
            }
        });

        markers.add(mk);
        try {
            wm.addView(v, lp);
        } catch (Exception e) {
            markers.remove(mk);
            toast("Tidak bisa menampilkan titik.");
            return;
        }
        if (save) savePoints();
    }

    private void removeMarker(Marker mk) {
        if (running) stopClicking();
        try {
            wm.removeView(mk.v);
        } catch (Exception ignored) {
        }
        markers.remove(mk);
        savePoints();
    }

    // ---------------- panel kendali ----------------

    public void showPanel() {
        if (panel != null || wm == null) return;
        if (running) stopClicking();

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(shape(0xDD1B2430, 0x55FFFFFF, 20, false));
        box.setPadding(dp(6), dp(6), dp(6), dp(6));
        box.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView add = panelButton("+", 0xFF35C29A, 0xFF06231A, 22);
        btnToggle = panelButton("\u25B6", 0xFFFF8A3D, 0xFF2B1405, 20);
        TextView close = panelButton("\u2715", 0xFFE5484D, 0xFFFFFFFF, 16);
        box.addView(add, boxLp(8, 10));
        box.addView(btnToggle, boxLp(8, 0));
        box.addView(close, boxLp(8, 0));

        add.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                DisplayMetrics dm = getResources().getDisplayMetrics();
                addMarker(dm.widthPixels / 2, dm.heightPixels / 2, true);
                toast("Titik ditambahkan di tengah layar. Geser ke posisi yang diinginkan; tekan lama untuk hapus.");
            }
        });
        btnToggle.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (running) stopClicking();
                else startClicking();
            }
        });
        close.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                stopClicking();
                hideAll();
            }
        });

        // Panel bisa digeser dari area kosong (bukan tombol)
        box.setOnTouchListener(new View.OnTouchListener() {
            float dx0, dy0;
            int x0, y0;
            boolean moved;

            public boolean onTouch(View view, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        dx0 = e.getRawX();
                        dy0 = e.getRawY();
                        x0 = panelLp.x;
                        y0 = panelLp.y;
                        moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float mx = e.getRawX() - dx0;
                        float my = e.getRawY() - dy0;
                        if (Math.abs(mx) > 8 || Math.abs(my) > 8) moved = true;
                        if (moved) {
                            panelLp.x = x0 + (int) mx;
                            panelLp.y = y0 + (int) my;
                            try {
                                wm.updateViewLayout(panel, panelLp);
                            } catch (Exception ignored) {
                            }
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        return moved;
                }
                return false;
            }
        });

        DisplayMetrics dm = getResources().getDisplayMetrics();
        panelLp = new WindowManager.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        panelLp.gravity = Gravity.TOP | Gravity.START;
        panelLp.x = dm.widthPixels - dp(64);
        panelLp.y = dm.heightPixels / 3;
        panel = box;
        try {
            wm.addView(panel, panelLp);
        } catch (Exception e) {
            panel = null;
            btnToggle = null;
        }
    }

    private LinearLayout.LayoutParams boxLp(int top, int side) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(46), dp(46));
        lp.topMargin = dp(top);
        lp.leftMargin = dp(side);
        lp.rightMargin = dp(side);
        return lp;
    }

    private TextView panelButton(String text, int fill, int color, float size) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(color);
        t.setTextSize(size);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.CENTER);
        t.setBackground(shape(fill, 0, 23, true));
        t.setClickable(true);
        return t;
    }

    private void hideAll() {
        if (panel != null) {
            try {
                wm.removeView(panel);
            } catch (Exception ignored) {
            }
            panel = null;
            btnToggle = null;
        }
        // Titik tetap ditampilkan dan tersimpan; tutup layanan akan melepas semuanya.
    }

    private void removeAllViews() {
        hideAll();
        for (Marker m : markers) {
            try {
                wm.removeView(m.v);
            } catch (Exception ignored) {
            }
        }
        markers.clear();
        savePoints();
    }

    public void syncPanel() {
        // Dipanggil dari halaman utama saat aplikasi kembali ke depan: interval berubah -> mulai ulang bila perlu.
        if (prefs == null) prefs = getSharedPreferences("autoclicker", MODE_PRIVATE);
        interval = prefs.getInt("interval", 500);
        if (running) {
            stopClicking();
            startClicking();
        }
    }

    // ---------------- klik otomatis ----------------

    private final Runnable clickRunnable = new Runnable() {
        public void run() {
            if (!running) return;
            if (markers.isEmpty()) {
                stopClicking();
                return;
            }
            if (clickIndex >= markers.size()) clickIndex = 0;
            final int[] pt = markers.get(clickIndex).pt;
            Path path = new Path();
            path.moveTo(pt[0], pt[1]);
            GestureDescription.StrokeDescription stroke = new GestureDescription.StrokeDescription(path, 0, 40);
            GestureDescription gd = new GestureDescription.Builder().addStroke(stroke).build();
            boolean ok;
            try {
                ok = dispatchGesture(gd, new GestureResultCallback() {
                    @Override
                    public void onCompleted(GestureDescription gestureDescription) {
                        again();
                    }

                    @Override
                    public void onCancelled(GestureDescription gestureDescription) {
                        again();
                    }
                }, handler);
            } catch (Exception e) {
                ok = false;
            }
            if (!ok) handler.postDelayed(new Runnable() { public void run() { again(); } }, interval);
        }
    };

    private void again() {
        if (!running) return;
        clickIndex = (clickIndex + 1) % Math.max(1, markers.size());
        handler.removeCallbacks(clickRunnable);
        handler.postDelayed(clickRunnable, interval);
    }

    public void startClicking() {
        if (prefs == null) prefs = getSharedPreferences("autoclicker", MODE_PRIVATE);
        interval = Math.max(20, Math.min(10000, prefs.getInt("interval", 500)));
        if (markers.isEmpty()) {
            toast("Tambahkan minimal satu titik dengan tombol +.");
            return;
        }
        if (running) return;
        setMarkersTouchable(false);
        running = true;
        clickIndex = 0;
        if (btnToggle != null) btnToggle.setText("\u25A0");
        handler.removeCallbacks(clickRunnable);
        handler.post(clickRunnable);
    }

    public void stopClicking() {
        if (handler != null) handler.removeCallbacks(clickRunnable);
        boolean was = running;
        running = false;
        if (btnToggle != null) btnToggle.setText("\u25B6");
        if (panel != null) setMarkersTouchable(true);
        if (was) toast("Klik otomatis berhenti.");
    }

    private void setMarkersTouchable(boolean touchable) {
        for (Marker m : markers) {
            try {
                if (touchable) m.lp.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
                else m.lp.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
                wm.updateViewLayout(m.v, m.lp);
            } catch (Exception ignored) {
            }
        }
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // tidak dipakai
    }

    @Override
    public void onInterrupt() {
        stopClicking();
    }

    @Override
    public boolean onUnbind(android.content.Intent intent) {
        stopClicking();
        removeAllViews();
        instance = null;
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        if (handler != null) handler.removeCallbacks(clickRunnable);
        instance = null;
        super.onDestroy();
    }
}