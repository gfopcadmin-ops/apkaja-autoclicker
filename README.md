# Klik Otomatis — APK Aja

Aplikasi Android offline buatan [APK Aja](https://apkaja.com/apk/auto-clicker/). Penggunaan untuk bot, cheat, atau melanggar aturan layanan aplikasi lain adalah tanggung jawab pengguna. Jangan aktifkan saat mengobrol dengan aplikasi perbankan atau saat mengetik sandi. Tanpa iklan, tanpa pelacakan.

## Fitur

- **Klik otomatis (auto clicker) multi-titik**: tambahkan hingga 6 titik di layar, atur jeda antar ketukan (20–10.000 ms), lalu tekan ▶ untuk mulai/berhenti.
- Titik bisa **digeser** dengan sentuhan dan dihapus dengan tekan lama; saat berjalan, titik menjadi tembus sentuh sehingga ketukan diterima aplikasi atau game di bawahnya.
- Memakai **AccessibilityService.dispatchGesture** bawaan Android 7+ — tanpa rooting, tanpa iklan, tanpa internet.
- Panel melayang kecil: **＋** tambah titik di tengah layar, **▶ / ■** mulai/berhenti, **✕** hapus semua titik.
- Layanan aksesibilitas hanya aktif setelah kamu mengizinkannya di Setelan › Aksesibilitas, dan bisa dimatikan kapan saja dari sana.

## Patokan perhitungan

| Bagian | Patokan |
|---|---|
| Isi ketukan | gesture tap 40 ms pada koordinat titik (dispatchGesture) |
| Jeda | diatur 20–10.000 ms; jeda efektif = jeda + ±50 ms waktu proses gesture |
| Titik | maksimal 6 marker, berurutan 1 → 2 → … → 1 |
| Izin | Tampilan di atas aplikasi lain (overlay) + Layanan aksesibilitas (diaktifkan manual oleh pengguna) |



## Unduh

APK resmi hanya dirilis lewat **GitHub Releases** repositori ini:

- [Rilis terbaru](../../releases/latest) — `apkaja-autoclicker-1.0.0.apk` + `.sha256`
- Halaman informasi & tautan: https://apkaja.com/apk/auto-clicker/

Verifikasi file setelah diunduh:

```bash
sha256sum apkaja-autoclicker-1.0.0.apk
```

Bandingkan dengan isi `apkaja-autoclicker-1.0.0.apk.sha256` di halaman rilis.

## Kompatibilitas

| | |
|---|---|
| Paket | `com.apkaja.autoclicker` |
| Versi | 1.0.0 (versionCode 1) |
| Android minimal | 7.0 (API 24) |
| Target SDK | 35 (Android 15) |
| Lisensi | MIT |
| Izin | SYSTEM_ALERT_WINDOW |
| Ukuran APK | lihat aset rilis |

## Privasi

Aplikasi tidak memakai internet dan tidak mengirim data ke mana pun. Jeda tersimpan lokal di `SharedPreferences`; tidak ada akses ke isi layar atau teks yang diketik.

## Struktur proyek

```
AndroidManifest.xml          manifest
app.json                     metadata build (versionCode/versionName/minSdk/targetSdk)
res/values/strings.xml       nama aplikasi
res/mipmap-*/ic_launcher.png ikon peluncur
res/xml/accessibility_service_config.xml   konfigurasi AccessibilityService (canPerformGestures=true)
src/com/apkaja/autoclicker/MainActivity.java
```

Aplikasi ini ditulis dengan **Java 8 murni + Android framework** (tanpa AndroidX, tanpa Gradle) agar mudah diaudit dan APK-nya kecil. UI disusun programatik di `MainActivity.java`.

## Cara build

Prasyarat: JDK 17, Android SDK build-tools 35.0.0 + platform `android-35`. Skrip yang dipakai APK Aja ada di `tools/build_apk.py` (aapt2 → javac → d8 → zipalign → apksigner):

```bash
python build_apk.py path/ke/proyek-ini
# hasil: dist/autoclicker-1.0.0.apk + dist/autoclicker-1.0.0.apk.sha256
```

APK publik ditandatangani dengan kunci rilis APK Aja (bukan kunci debug). Jika kamu build sendiri, tanda tangan akan berbeda sehingga harus uninstall dulu sebelum memasang build lain.

## English

**Auto Clicker (multi-point)** — offline Android app built on AccessibilityService.dispatchGesture: up to 6 draggable tap points, configurable interval, floating control panel, no root, no ads, no internet. MIT.

## Lisensi

[MIT](LICENSE) © 2026 APK Aja (apkaja.com)
