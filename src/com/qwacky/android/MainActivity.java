package com.qwacky.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.net.Uri;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.PopupWindow;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Qwacky versi 2.7.
 *
 * Menerapkan desain terkunci hasil diskusi dengan pengguna: bilah bawah
 * melayang 3 tab (Beranda / Alias / Kirim), Beranda berisi kartu profil,
 * kartu Ringkasan Penggunaan bergrafik, tombol besar buat alamat, dan
 * kartu Alamat Terbaru (tepat 5 alamat terbaru; Beranda digulir seperti
 * halaman biasa - cara hitung-ruang versi 2.4 dibuang di 2.5 karena di
 * HP pengguna hanya 1 alamat yang tampil). Sampah
 * dibuka dari halaman Alias, Akun dari kartu profil, Pengaturan / Yang
 * baru / Tentang dari menu garis tiga di kepala.
 *
 * Versi 2.5 juga menambahkan: keping jangka Ringkasan Penggunaan baru
 * (Hari ini / 7 hari / Semua; jangka 30 hari dibuang) dan pengaturan
 * bahasa Indonesia / English di Pengaturan > Tampilan. Semua teks yang
 * terlihat pengguna melewati bantuan t(id, en); bahasa hanya pengaturan
 * tampilan lokal dan tidak mengubah data maupun format cadangan.
 *
 * Versi 2.6 membersihkan tulisan keterangan di seluruh aplikasi:
 * tiap bagian layar paling banyak SATU kalimat keterangan yang
 * berdiri permanen; penjelasan panjang dibuang, dipendekkan, atau
 * disembunyikan di balik ketukan (model "Cara pakai" di Kirim).
 * Penjelasan kode masuk pindah dari layar Masuk ke layar Kode, kabar
 * sudah-keluar menjadi satu baris kecil redup, dan petunjuk
 * tekan-lama di halaman Alias hanya muncul pada 3 kali pertama
 * halaman itu dibuka (hitungan disimpan di pengaturan lokal).
 * Peringatan tindakan berisiko sengaja dipertahankan lengkap.
 *
 * Versi 2.7 menata layar Masuk meniru ekstensi asli: judul satu baris
 * "Masuk untuk mengelola alamat @duck.com kamu", kotak nama pengguna
 * berakhiran "@duck.com" oranye yang menempel tetap di dalam kotak
 * (tulisan dinamis di bawah kotak dibuang), isian dibersihkan sendiri
 * (akhiran alamat lengkap dipotong, huruf kecil), di bawah tombol ada
 * garis pemisah dan baris "Belum punya akun? Buat sekarang" yang
 * membuka https://duckduckgo.com/email/ di browser, dan pesan galat
 * di layar Masuk & Kode berbahasa manusia tanpa angka kode.
 *
 * Rilis terbuka 1.1 menambahkan tombol "Periksa pembaruan" di halaman
 * Tentang (mengecek rilis terbaru di GitHub, tanpa izin baru) dan nama
 * pengembang pixelxzet di halaman yang sama.
 *
 * Rilis 1.2 memperbaiki bug ganti bahasa: akun yang hanya punya kunci
 * alamat (hasil pulihkan cadangan ekstensi) tidak lagi dilempar ke
 * layar Masuk saat bahasa diganti. Pemeriksaan "sedang masuk" di
 * jalur ganti bahasa kini sama seperti saat aplikasi pertama
 * dibuka: kunci masuk utama ATAU kunci alamat saja sudah cukup.
 *
 * Perbaikan terpenting versi ini (catatan revisi 1): sesi dan data lokal
 * DIPISAHKAN. Keluar akun atau sesi berakhir hanya menghapus kunci sesi
 * (SecureStore.removeSessionFor) - data lokal per akun (riwayat alamat,
 * catatan, label, sampah, alamat kirim) tidak pernah ikut terhapus dan
 * tampil lagi setelah masuk ulang dengan akun yang sama.
 *
 * Skema penyimpanan sama persis dengan versi 1.1 (prefs "qwacky_data",
 * kunci per akun "akun::<user>::<dasar>", SecureStore per akun), jadi
 * data yang sudah ada di HP pengguna terbaca apa adanya tanpa migrasi.
 * Semua tampilan dibuat dari kode, tanpa pustaka luar.
 */
public class MainActivity extends Activity {

    private static final String PREFS = "qwacky_data";

    // Versi aplikasi ini; samakan dengan VERSI_NAMA di build.sh.
    private static final String VERSI_APLIKASI = "1.2";
    // Alamat GitHub untuk cek pembaruan (rilis terbaru).
    private static final String URL_RILIS_TERBARU =
            "https://api.github.com/repos/pixelxzet/qwacky-android/releases/latest";

    // Kunci umum (tidak per akun).
    private static final String K_ACCOUNTS = "accounts_list";
    private static final String K_CURRENT = "current_account";
    private static final String K_THEME = "theme_mode";
    private static final String K_JAM24 = "jam_24";
    private static final String K_TERBARU = "tampil_terbaru";
    private static final String K_RIWAYAT = "riwayat_aktif";
    private static final String K_SESI = "sertakan_sesi";
    private static final String K_BAHASA = "bahasa"; // "id" | "en"
    private static final String K_PETUNJUK_ALIAS = "petunjuk_alias_dilihat";

    // Nama dasar kunci per akun (kunci penuh: "akun::<user>::<dasar>").
    private static final String B_EMAIL = "email";
    private static final String B_DASH = "dashboard_addresses";
    private static final String B_LOCAL = "local_addresses";
    private static final String B_ACTIVE = "active_map";
    private static final String B_NOTES = "notes_map";
    private static final String B_TIME = "time_map";
    private static final String B_SOURCE = "source_map";
    private static final String B_TAGS = "tags_map";
    private static final String B_TRASH = "trash_map";
    private static final String B_HIDDEN = "hidden_list";
    private static final String B_DELETED = "deleted_list";
    private static final String B_REVERSE = "reverse_aliases";

    private static final String[] SEMUA_DASAR = {
            B_EMAIL, B_DASH, B_LOCAL, B_ACTIVE, B_NOTES, B_TIME,
            B_SOURCE, B_TAGS, B_TRASH, B_HIDDEN, B_REVERSE, B_DELETED
    };

    // Umur alamat di tempat sampah, sama seperti asli: 30 hari.
    private static final long SAMPAH_TTL_MS = 30L * 24 * 60 * 60 * 1000;

    // Kode permintaan untuk pemilih berkas bawaan Android.
    private static final int REQ_EXPORT = 41;
    private static final int REQ_IMPORT = 42;

    // Tab bawah dan halaman.
    private static final int TAB_BERANDA = 0;
    private static final int TAB_ALIAS = 1;
    private static final int TAB_KIRIM = 2;
    private static final int HAL_TAB = 0;
    private static final int HAL_SAMPAH = 1;
    private static final int HAL_AKUN = 2;
    private static final int HAL_ATUR = 3;
    private static final int HAL_BARU = 4;
    private static final int HAL_TENTANG = 5;

    // Palet warna mengikuti src/theme.ts ekstensi asli: warna utama
    // oranye #FF9F19 di kedua tema. Diisi oleh terapkanTema().
    private int C_AKSEN;        // primary #FF9F19
    private int C_AKSEN_TEKS;   // primaryText
    private int C_DI_AKSEN;     // textOnPrimary #1C1C1C
    private int C_BG;           // background
    private int C_PERMUKAAN;    // surface
    private int C_KARTU;        // surfaceElevated
    private int C_TEKS;         // text
    private int C_LEMBUT;       // textSecondary
    private int C_PUDAR;        // textTertiary
    private int C_GARIS;        // border
    private int C_ISIAN;        // inputBackground
    private int C_SUKSES;       // success
    private int C_MERAH;        // error #DC3545
    private int C_HIJAU_PIL;    // hijau pil status
    private boolean gelap;
    private String temaMode = "sistem"; // "terang" | "gelap" | "sistem"

    // Pengaturan umum (dari halaman Pengaturan).
    private boolean jam24 = true;
    private boolean tampilTerbaru = true;
    private boolean riwayatAktif = true;
    private boolean sertakanSesi = true;
    // Bahasa tampilan: false = Indonesia (bawaan), true = English.
    // Hanya pengaturan tampilan lokal; tidak menyentuh data/cadangan.
    private boolean inggris = false;

    private final ExecutorService bg = Executors.newSingleThreadExecutor();
    private final Handler ui = new Handler(Looper.getMainLooper());

    private SecureStore secureStore;
    private SharedPreferences prefs;

    // Sesi akun aktif. token adalah kunci masuk utama, apiToken kunci
    // alamat. Akun hasil pulihkan cadangan ekstensi bisa hanya punya
    // apiToken; itu tetap sesi yang sah. Data lokal akun TIDAK
    // bergantung pada kedua nilai ini.
    private String token;
    private String apiToken;
    private String username;
    private String email;
    private List<String> daftarAkun = new ArrayList<>();

    private String pendingUsername;
    private boolean sedangTambahAkun;
    private String pesanMasuk; // penjelasan yang ditampilkan di layar masuk

    // Cadangan / pulihkan.
    private String pendingExport;
    private JSONObject pendingImport;

    // Keadaan layar.
    private int tabAktif = TAB_BERANDA;
    private int halaman = HAL_TAB;
    private ScrollView gulirUtama;
    private LinearLayout wadahKonten;
    private ImageView[] tabIcons;
    private TextView[] tabLabels;
    private View[] tabGaris;
    private Button tombolBuat;
    private TextView genStatusTv;
    private int urutan = 0; // 0 terbaru, 1 terlama, 2 abjad
    private int rentangHari = 7; // keping ringkasan: 1 = hari ini, 7 = 7 hari, 0 = semua
    private String kataCari = "";
    private String labelAktif; // null = semua label
    private List<String> semuaAlamat = new ArrayList<>();
    private LinearLayout wadahDaftar;
    private final Map<String, BarisAlamat> barisMap = new HashMap<>();
    private final Set<String> sedangDiubah = Collections.synchronizedSet(new HashSet<String>());
    private boolean sudahPeriksaBeranda;
    private boolean sudahPeriksaAlias;
    private TextView ringkasanAktifTv;
    private TextView ringkasanMatiTv;

    // Cara pilih di halaman Alias.
    private boolean modePilih;
    private final LinkedHashSet<String> pilihan = new LinkedHashSet<>();
    private List<String> daftarTampilTerakhir = new ArrayList<>();
    private LinearLayout bilahPilih;
    private TextView bilahPilihTeks;
    private LinearLayout wadahKendaliAlias;

    // Halaman Kirim.
    private String pengirimLocal; // null = alamat utama
    private boolean caraPakaiTerbuka;
    private LinearLayout wadahRiwayat;

    private static class BarisAlamat {
        String local;
        boolean alamatUtama;
        FrameLayout pil;
        View pilKnob;
        TextView statusTv;
        boolean tahuStatus;
        boolean aktif;
    }

    /** Grafik batang sederhana digambar dari View biasa. */
    private class GrafikBatang extends View {
        private int[] nilai = new int[0];
        private String[] label = new String[0];

        GrafikBatang(Context c) {
            super(c);
        }

        void setData(int[] n, String[] l) {
            nilai = n;
            label = l;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (nilai.length == 0) return;
            int maks = 1;
            for (int v : nilai) if (v > maks) maks = v;
            float lebar = getWidth();
            float tinggi = getHeight();
            float tinggiLabel = dp(16);
            float tinggiGrafik = tinggi - tinggiLabel - dp(4);
            float slot = lebar / nilai.length;
            float lebarBatang = Math.min(slot * 0.55f, dp(26));
            Paint batang = new Paint(Paint.ANTI_ALIAS_FLAG);
            batang.setColor(C_AKSEN);
            Paint batangRedup = new Paint(Paint.ANTI_ALIAS_FLAG);
            batangRedup.setColor(C_AKSEN);
            batangRedup.setAlpha(110);
            Paint teks = new Paint(Paint.ANTI_ALIAS_FLAG);
            teks.setColor(C_PUDAR);
            teks.setTextSize(dp(10));
            teks.setTextAlign(Paint.Align.CENTER);
            float radius = dp(3);
            for (int i = 0; i < nilai.length; i++) {
                float cx = slot * i + slot / 2f;
                float h = nilai[i] == 0 ? dp(3)
                        : Math.max(dp(5), tinggiGrafik * nilai[i] / maks);
                RectF r = new RectF(cx - lebarBatang / 2f, tinggiGrafik - h,
                        cx + lebarBatang / 2f, tinggiGrafik);
                canvas.drawRoundRect(r, radius, radius, nilai[i] == 0 ? batangRedup : batang);
                if (label != null && i < label.length && label[i] != null) {
                    canvas.drawText(label[i], cx, tinggi - dp(3), teks);
                }
            }
        }
    }

    // Hitung mundur tombol kirim ulang kode di layar OTP.
    private Button resendButton;
    private int resendLeft = 0;
    private PopupWindow menuPopup;
    private final Runnable resendTick = new Runnable() {
        @Override public void run() {
            if (resendButton == null) return;
            if (resendLeft > 0) {
                resendButton.setEnabled(false);
                resendButton.setText(t("Kirim ulang kode (", "Resend code (") + resendLeft
                        + t(" detik)", "s)"));
                resendLeft--;
                ui.postDelayed(this, 1000);
            } else {
                resendButton.setEnabled(true);
                resendButton.setText(t("Kirim ulang kode", "Resend code"));
            }
        }
    };

    // ---------- tema ----------

    /** Isi palet warna sesuai pilihan tema dan keadaan HP. */
    private void terapkanTema() {
        if ("gelap".equals(temaMode)) {
            gelap = true;
        } else if ("terang".equals(temaMode)) {
            gelap = false;
        } else {
            int mode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            gelap = mode == Configuration.UI_MODE_NIGHT_YES;
        }
        // Nilai persis dari src/theme.ts ekstensi asli.
        C_AKSEN = Color.rgb(255, 159, 25);        // primary #FF9F19
        C_DI_AKSEN = Color.rgb(28, 28, 28);       // textOnPrimary #1C1C1C
        C_SUKSES = Color.rgb(25, 135, 84);        // success #198754
        C_MERAH = Color.rgb(220, 53, 69);         // error #DC3545
        if (gelap) {
            C_AKSEN_TEKS = Color.rgb(255, 159, 25);   // primaryText #FF9F19
            C_BG = Color.rgb(28, 28, 28);             // background #1C1C1C
            C_PERMUKAAN = Color.rgb(45, 45, 45);      // surface #2D2D2D
            C_KARTU = Color.rgb(54, 54, 54);          // surfaceElevated #363636
            C_TEKS = Color.rgb(255, 255, 255);        // text #FFFFFF
            C_LEMBUT = Color.rgb(187, 187, 187);      // textSecondary #BBBBBB
            C_PUDAR = Color.rgb(154, 154, 154);       // textTertiary #9A9A9A
            C_GARIS = Color.rgb(61, 61, 61);          // border #3D3D3D
            C_ISIAN = Color.rgb(45, 45, 45);          // inputBackground #2D2D2D
            C_HIJAU_PIL = Color.rgb(52, 199, 123);
        } else {
            C_AKSEN_TEKS = Color.rgb(168, 88, 0);     // primaryText #A85800
            C_BG = Color.rgb(255, 255, 255);          // background #FFFFFF
            C_PERMUKAAN = Color.rgb(247, 247, 247);   // surface #F7F7F7
            C_KARTU = Color.rgb(255, 255, 255);       // surfaceElevated #FFFFFF
            C_TEKS = Color.rgb(34, 34, 34);           // text #222222
            C_LEMBUT = Color.rgb(85, 85, 85);         // textSecondary #555555
            C_PUDAR = Color.rgb(111, 111, 111);       // textTertiary #6F6F6F
            C_GARIS = Color.rgb(230, 230, 230);       // border #E6E6E6
            C_ISIAN = Color.rgb(255, 255, 255);       // inputBackground #FFFFFF
            C_HIJAU_PIL = Color.rgb(25, 135, 84);
        }
    }

    private String namaTema(String mode) {
        if ("gelap".equals(mode)) return t("Gelap", "Dark");
        if ("terang".equals(mode)) return t("Terang", "Light");
        return t("Ikut HP", "System");
    }

    private void muatPengaturan() {
        jam24 = prefs.getBoolean(K_JAM24, true);
        tampilTerbaru = prefs.getBoolean(K_TERBARU, true);
        riwayatAktif = prefs.getBoolean(K_RIWAYAT, true);
        sertakanSesi = prefs.getBoolean(K_SESI, true);
        inggris = "en".equals(prefs.getString(K_BAHASA, "id"));
        ApiClient.INGGRIS = inggris;
    }

    // ---------- bahasa ----------

    /**
     * Pilih teks sesuai bahasa tampilan terpilih. Semua tulisan yang
     * terlihat pengguna ditulis sebagai t(teksIndonesia, teksInggris)
     * supaya kedua bahasa selalu berdampingan di tempat yang sama.
     * Nama aplikasi, alamat email, dan nama akun TIDAK melewati sini.
     */
    private String t(String id, String en) {
        return inggris ? en : id;
    }

    /** Locale untuk bentuk tanggal/waktu mengikuti bahasa terpilih. */
    private Locale localeBahasa() {
        return inggris ? Locale.US : new Locale("id", "ID");
    }

    /**
     * Apakah ada akun yang sedang masuk? Aturannya sama seperti saat
     * aplikasi pertama dibuka: kunci masuk utama ATAU kunci alamat
     * saja sudah cukup. Akun hasil pulihkan cadangan ekstensi hanya
     * membawa kunci alamat; memeriksa token saja akan keliru
     * menganggapnya belum masuk (bug ganti bahasa di v1.1).
     */
    private boolean sedangMasuk() {
        return username != null && (token != null || apiToken != null);
    }

    /**
     * Terapkan bahasa baru: simpan pilihan, lalu gambar ulang layar
     * yang sedang terbuka di tempat - tanpa membuka ulang aplikasi,
     * tanpa keluar akun, tanpa menyentuh data apa pun.
     */
    private void terapkanBahasa(boolean keInggris) {
        inggris = keInggris;
        ApiClient.INGGRIS = inggris;
        prefs.edit().putString(K_BAHASA, inggris ? "en" : "id").apply();
        if (!sedangMasuk()) {
            showLogin();
            return;
        }
        int hal = halaman;
        int tab = tabAktif;
        tampilKerangka();
        if (hal != HAL_TAB) {
            bukaHalaman(hal);
        } else if (tab != TAB_BERANDA) {
            pindahTab(tab);
        } else {
            renderBeranda(false);
        }
    }

    // ---------- bantuan tampilan ----------

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView tv(String text, float size) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(C_TEKS);
        return t;
    }

    private TextView tvLembut(String text, float size) {
        TextView t = tv(text, size);
        t.setTextColor(C_LEMBUT);
        return t;
    }

    private GradientDrawable latarBulat(int warnaIsi, int radiusDp, boolean bergaris) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(warnaIsi);
        d.setCornerRadius(dp(radiusDp));
        if (bergaris) d.setStroke(dp(1), C_GARIS);
        return d;
    }

    /** Wadah kartu standar: latar membulat 16dp + garis halus + isi lega. */
    private LinearLayout kartu() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(latarBulat(C_KARTU, 16, true));
        box.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(6));
        box.setLayoutParams(lp);
        return box;
    }

    private TextView judul(String text) {
        TextView t = tv(text, 22);
        t.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(10), 0, dp(8));
        t.setLayoutParams(lp);
        return t;
    }

    /** Judul halaman dengan panah kembali di kiri. */
    private LinearLayout judulKembali(String text, final Runnable aksiKembali) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.setMargins(0, dp(6), 0, dp(8));
        row.setLayoutParams(rlp);
        ImageView back = ikonTombolView(R.drawable.ic_back, v -> aksiKembali.run());
        back.setColorFilter(C_AKSEN);
        row.addView(back);
        TextView t = tv(text, 22);
        t.setTypeface(null, Typeface.BOLD);
        row.addView(t);
        return row;
    }

    /** Tombol biasa: permukaan + garis, sudut 12dp. */
    private Button btn(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTextColor(C_TEKS);
        b.setBackground(latarBulat(C_PERMUKAAN, 12, true));
        b.setMinHeight(dp(50));
        b.setPadding(dp(14), dp(10), dp(14), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(6));
        b.setLayoutParams(lp);
        return b;
    }

    /** Tombol utama: oranye Qwacky penuh, teks gelap, seperti ekstensi. */
    private Button btnUtama(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setTypeface(null, Typeface.BOLD);
        b.setTextColor(C_DI_AKSEN);
        b.setBackground(latarBulat(C_AKSEN, 12, false));
        b.setMinHeight(dp(52));
        b.setPadding(dp(14), dp(10), dp(14), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(6));
        b.setLayoutParams(lp);
        return b;
    }

    private Button smallBtn(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setTextColor(C_TEKS);
        b.setBackground(latarBulat(C_PERMUKAAN, 10, true));
        b.setMinHeight(dp(40));
        b.setMinWidth(0);
        b.setPadding(dp(14), dp(6), dp(14), dp(6));
        return b;
    }

    /** Keping kecil untuk label dan pilihan saringan / rentang. */
    private TextView keping(String text, boolean aktif) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(13);
        if (aktif) {
            t.setTextColor(C_DI_AKSEN);
            t.setTypeface(null, Typeface.BOLD);
            t.setBackground(latarBulat(C_AKSEN, 20, false));
        } else {
            t.setTextColor(C_LEMBUT);
            t.setBackground(latarBulat(C_PERMUKAAN, 20, true));
        }
        t.setPadding(dp(12), dp(6), dp(12), dp(6));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, dp(8), 0);
        t.setLayoutParams(lp);
        return t;
    }

    /** Bidang isian: membulat terisi dengan garis, gaya ekstensi. */
    private EditText buatInput(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(C_TEKS);
        e.setHintTextColor(C_PUDAR);
        e.setTextSize(15);
        e.setBackground(latarBulat(C_ISIAN, 12, true));
        e.setPadding(dp(14), dp(12), dp(14), dp(12));
        e.setMinHeight(dp(50));
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        return e;
    }

    /** Ikon vektor polos dengan warna tertentu. */
    private ImageView ikonView(int res, int ukuranDp, int warna) {
        ImageView iv = new ImageView(this);
        iv.setImageResource(res);
        iv.setColorFilter(warna);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(ukuranDp), dp(ukuranDp)));
        return iv;
    }

    /** Ikon yang bisa diketuk (target sentuh 42dp, latar gelombang bawaan). */
    private ImageView ikonTombolView(int res, View.OnClickListener aksi) {
        ImageView iv = new ImageView(this);
        iv.setImageResource(res);
        iv.setPadding(dp(9), dp(9), dp(9), dp(9));
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(42), dp(42)));
        android.util.TypedValue tvl = new android.util.TypedValue();
        if (getTheme().resolveAttribute(
                android.R.attr.selectableItemBackgroundBorderless, tvl, true)) {
            iv.setBackgroundResource(tvl.resourceId);
        }
        iv.setClickable(true);
        iv.setFocusable(true);
        if (aksi != null) iv.setOnClickListener(aksi);
        return iv;
    }

    /** Saklar oranye gaya ekstensi untuk halaman Pengaturan. */
    private Switch saklar(boolean menyala, Switch.OnCheckedChangeListener aksi) {
        Switch s = new Switch(this);
        s.setChecked(menyala);
        try {
            s.setThumbTintList(ColorStateList.valueOf(menyala ? C_AKSEN : C_PUDAR));
            s.setTrackTintList(ColorStateList.valueOf(menyala
                    ? Color.argb(120, Color.red(C_AKSEN), Color.green(C_AKSEN), Color.blue(C_AKSEN))
                    : C_GARIS));
        } catch (Exception ignored) { }
        s.setOnCheckedChangeListener((v, isChecked) -> {
            try {
                ((Switch) v).setThumbTintList(ColorStateList.valueOf(isChecked ? C_AKSEN : C_PUDAR));
                ((Switch) v).setTrackTintList(ColorStateList.valueOf(isChecked
                        ? Color.argb(120, Color.red(C_AKSEN), Color.green(C_AKSEN), Color.blue(C_AKSEN))
                        : C_GARIS));
            } catch (Exception ignored) { }
            if (aksi != null) aksi.onCheckedChanged(v, isChecked);
        });
        return s;
    }

    /** Keadaan kosong ala ekstensi: ikon besar + judul + kalimat penjelas. */
    private View keadaanKosong(int ikon, String judulTeks, String teks) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(dp(24), dp(28), dp(24), dp(28));
        box.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        ImageView iv = new ImageView(this);
        iv.setImageResource(ikon);
        iv.setColorFilter(C_PUDAR);
        iv.setAlpha(0.55f);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(56), dp(56)));
        box.addView(iv);
        TextView j = tv(judulTeks, 16);
        j.setTypeface(null, Typeface.BOLD);
        j.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams jlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        jlp.setMargins(0, dp(12), 0, 0);
        j.setLayoutParams(jlp);
        box.addView(j);
        TextView t = tvLembut(teks, 13);
        t.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.setMargins(0, dp(4), 0, 0);
        t.setLayoutParams(tlp);
        box.addView(t);
        return box;
    }

    /** Kepala layar masuk / kode: logo bebek + nama oranye di tengah. */
    private void kepalaMasuk(LinearLayout layout) {
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.mipmap.ic_launcher_round);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(76), dp(76));
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        lp.setMargins(0, dp(12), 0, 0);
        logo.setLayoutParams(lp);
        layout.addView(logo);
        TextView nama = tv("Qwacky", 27);
        nama.setTypeface(null, Typeface.BOLD);
        nama.setTextColor(C_AKSEN);
        nama.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.setMargins(0, dp(8), 0, dp(4));
        nama.setLayoutParams(nlp);
        layout.addView(nama);
    }

    /** Halaman penuh tanpa tab (layar masuk dan kode). */
    private LinearLayout page() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(20), dp(20), dp(20));
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(C_BG);
        scroll.addView(layout);
        setContentView(scroll);
        return layout;
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    /** Salin teks dan beri tanda sekilas. */
    private void copy(String text) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("alamat duck", text));
            toast(t("Alamat disalin", "Address copied"));
        }
    }

    private String pesanEror(Exception e) {
        if (e instanceof ApiClient.ApiException) return e.getMessage();
        return t("Tidak ada sambungan internet atau server tidak bisa dihubungi. Periksa koneksi kamu, lalu coba lagi.",
                "No internet connection, or the server could not be reached. Check your connection, then try again.");
    }

    private boolean sesiMati(Exception e) {
        return e instanceof ApiClient.ApiException
                && ((ApiClient.ApiException) e).statusCode == 401;
    }

    private String formatTanggal(long ms) {
        try {
            String pola = inggris ? "MMM d, yyyy" : "d MMM yyyy";
            return new SimpleDateFormat(pola, localeBahasa()).format(new Date(ms));
        } catch (Exception e) {
            return "";
        }
    }

    private String formatTanggalSingkat(long ms) {
        try {
            String pola = inggris ? "MMM d" : "d MMM";
            return new SimpleDateFormat(pola, localeBahasa()).format(new Date(ms));
        } catch (Exception e) {
            return "";
        }
    }

    /** "7 Des, 21:06" / "Dec 7, 09:06 PM" - jam mengikuti pengaturan Jam 24 jam. */
    private String formatWaktu(long ms) {
        try {
            String pola;
            if (inggris) pola = jam24 ? "MMM d, HH:mm" : "MMM d, h:mm a";
            else pola = jam24 ? "d MMM, HH:mm" : "d MMM, h:mm a";
            return new SimpleDateFormat(pola, localeBahasa()).format(new Date(ms));
        } catch (Exception e) {
            return "";
        }
    }

    // ---------- bantuan data ----------

    static String localPartOf(String value) {
        int at = value.indexOf('@');
        return at >= 0 ? value.substring(0, at) : value;
    }

    static String displayOf(String value) {
        return value.contains("@") ? value : value + "@duck.com";
    }

    /** Kunci penuh penyimpanan per akun. */
    private static String opk(String user, String dasar) {
        return "akun::" + user + "::" + dasar;
    }

    private String pk(String dasar) {
        return opk(username == null ? "tamu" : username, dasar);
    }

    private List<String> loadList(String key) {
        List<String> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString(key, "[]"));
            for (int i = 0; i < arr.length(); i++) out.add(arr.getString(i));
        } catch (Exception ignored) { }
        return out;
    }

    private void saveList(String key, List<String> values) {
        JSONArray arr = new JSONArray();
        for (String v : values) arr.put(v);
        prefs.edit().putString(key, arr.toString()).apply();
    }

    private JSONObject loadMap(String key) {
        try {
            return new JSONObject(prefs.getString(key, "{}"));
        } catch (Exception ignored) {
            return new JSONObject();
        }
    }

    private void saveMap(String key, JSONObject map) {
        prefs.edit().putString(key, map.toString()).apply();
    }

    // ----- peta per alamat milik akun tertentu -----

    private void mapPutFor(String user, String dasar, String field, Object value) {
        String key = opk(user, dasar);
        JSONObject map = loadMap(key);
        try {
            if (value == null) map.remove(field);
            else map.put(field, value);
        } catch (Exception ignored) { }
        saveMap(key, map);
    }

    private void saveActiveFor(String user, String local, boolean aktif) {
        mapPutFor(user, B_ACTIVE, local, aktif);
    }

    private Boolean loadActiveFor(String user, String local) {
        JSONObject map = loadMap(opk(user, B_ACTIVE));
        if (map.has(local)) {
            try { return map.getBoolean(local); } catch (Exception ignored) { }
        }
        return null;
    }

    private void saveNoteFor(String user, String local, String note) {
        if (note == null || note.trim().isEmpty()) mapPutFor(user, B_NOTES, local, null);
        else mapPutFor(user, B_NOTES, local, note.trim());
    }

    private String loadNoteFor(String user, String local) {
        String n = loadMap(opk(user, B_NOTES)).optString(local, "");
        return n == null ? "" : n;
    }

    private void saveTimeFor(String user, String local, long waktu) {
        mapPutFor(user, B_TIME, local, waktu);
    }

    private Long loadTimeFor(String user, String local) {
        JSONObject map = loadMap(opk(user, B_TIME));
        if (map.has(local)) {
            try { return map.getLong(local); } catch (Exception ignored) { }
        }
        return null;
    }

    private void saveSourceFor(String user, String local, String source) {
        mapPutFor(user, B_SOURCE, local, source);
    }

    private String loadSourceFor(String user, String local) {
        String s = loadMap(opk(user, B_SOURCE)).optString(local, "");
        return s.isEmpty() ? null : s;
    }

    private void saveTagsFor(String user, String local, List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            mapPutFor(user, B_TAGS, local, null);
        } else {
            JSONArray arr = new JSONArray();
            for (String t : tags) arr.put(t);
            mapPutFor(user, B_TAGS, local, arr);
        }
    }

    private List<String> loadTagsFor(String user, String local) {
        List<String> out = new ArrayList<>();
        JSONArray arr = loadMap(opk(user, B_TAGS)).optJSONArray(local);
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                String t = arr.optString(i, "");
                if (!t.isEmpty()) out.add(t);
            }
        }
        return out;
    }

    // ----- versi akun aktif (nama pendek untuk pemanggil biasa) -----

    private void saveActiveCache(String local, boolean aktif) { saveActiveFor(username, local, aktif); }
    private Boolean loadActiveCache(String local) { return loadActiveFor(username, local); }
    private void saveNote(String local, String note) { saveNoteFor(username, local, note); }
    private String loadNote(String local) { return loadNoteFor(username, local); }
    private void saveTime(String local, long waktu) { saveTimeFor(username, local, waktu); }
    private Long loadTime(String local) { return loadTimeFor(username, local); }
    private void saveSource(String local, String source) { saveSourceFor(username, local, source); }
    private String loadSource(String local) { return loadSourceFor(username, local); }
    private void saveTags(String local, List<String> tags) { saveTagsFor(username, local, tags); }
    private List<String> loadTags(String local) { return loadTagsFor(username, local); }

    // ----- tempat sampah -----

    private JSONObject loadTrashFor(String user) {
        return loadMap(opk(user, B_TRASH));
    }

    // ----- daftar ingatan alamat terhapus selamanya -----

    /**
     * Daftar ingatan per akun: bagian lokal alamat-alamat yang sudah
     * dihapus selamanya dari HP ini. Alamat di peladen DuckDuckGo tidak
     * bisa dihapus (hanya dimatikan), jadi tanpa daftar ini alamat yang
     * sudah dihapus selamanya akan masuk lagi setiap data peladen
     * diambil. Daftar ini TIDAK ikut terhapus saat keluar akun / sesi
     * berakhir; satu-satunya jalan menghapusnya adalah tombol merah
     * "Hapus Data Lokal Akun" (kuncinya termasuk SEMUA_DASAR).
     */
    private List<String> loadDeletedFor(String user) {
        return loadList(opk(user, B_DELETED));
    }

    /**
     * Catat satu alamat sebagai terhapus selamanya untuk akun ini:
     * masukkan ke daftar ingatan DAN buang dari daftar alamat lokal /
     * dashboard, supaya tidak ada jalan baginya untuk tampil lagi.
     */
    private void catatTerhapusSelamanya(String user, String local) {
        List<String> terhapus = loadList(opk(user, B_DELETED));
        if (!terhapus.contains(local)) {
            terhapus.add(local);
            saveList(opk(user, B_DELETED), terhapus);
        }
        for (String dasar : new String[]{B_LOCAL, B_DASH}) {
            List<String> daftar = loadList(opk(user, dasar));
            boolean berubah = false;
            for (int i = daftar.size() - 1; i >= 0; i--) {
                if (localPartOf(daftar.get(i)).equals(local)) {
                    daftar.remove(i);
                    berubah = true;
                }
            }
            if (berubah) saveList(opk(user, dasar), daftar);
        }
    }

    /** Buang alamat terhapus selamanya dari daftar kiriman peladen (akun aktif). */
    private List<String> tanpaTerhapus(List<String> daftar) {
        List<String> terhapus = loadList(pk(B_DELETED));
        if (terhapus.isEmpty()) return daftar;
        List<String> out = new ArrayList<>();
        for (String s : daftar) {
            if (!terhapus.contains(localPartOf(s))) out.add(s);
        }
        return out;
    }

    /**
     * Usaha terbaik mematikan satu alamat di peladen DuckDuckGo.
     * Kegagalan apa pun diabaikan dengan sengaja: penghapusan lokal
     * tidak boleh bergantung pada jaringan, dan alamat yang dikenal
     * peladen sebenarnya sudah dimatikan saat dibuang ke sampah.
     */
    private void matikanDiServerSebisanya(final String local) {
        if (token == null) return;
        bg.execute(() -> {
            try {
                denganTokenApi(at -> ApiClient.setAddressStatus(at, local, false));
            } catch (Exception ignored) { }
        });
    }

    /** Daftar alamat gabungan satu akun, tanpa yang di sampah / terhapus. */
    private List<String> daftarAlamatAkun(String user) {
        JSONObject sampah = loadTrashFor(user);
        List<String> tersembunyi = loadList(opk(user, B_HIDDEN));
        List<String> terhapus = loadDeletedFor(user);
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        List<String> out = new ArrayList<>();
        List<String> semua = new ArrayList<>();
        semua.addAll(loadList(opk(user, B_LOCAL)));
        semua.addAll(loadList(opk(user, B_DASH)));
        for (String a : semua) {
            String local = localPartOf(a);
            if (!seen.add(local)) continue;
            if (sampah.has(local)) continue;
            if (tersembunyi.contains(local)) continue;
            if (terhapus.contains(local)) continue;
            out.add(a);
        }
        return out;
    }

    // ----- alamat kirim (reverse alias) -----

    private JSONArray loadReverseFor(String user) {
        try {
            return new JSONArray(prefs.getString(opk(user, B_REVERSE), "[]"));
        } catch (Exception ignored) {
            return new JSONArray();
        }
    }

    private void saveReverseFor(String user, JSONArray arr) {
        prefs.edit().putString(opk(user, B_REVERSE), arr.toString()).apply();
    }

    // ---------- akun-akun ----------

    private List<String> muatDaftarAkun() {
        return loadList(K_ACCOUNTS);
    }

    private void simpanDaftarAkun() {
        saveList(K_ACCOUNTS, daftarAkun);
    }

    private void daftarAkunBaru(String user) {
        if (user == null || user.isEmpty()) return;
        if (!daftarAkun.contains(user)) {
            daftarAkun.add(user);
            simpanDaftarAkun();
        }
    }

    /** Jadikan akun ini aktif: muat token dan datanya dari simpanan. */
    private void aktifkanAkun(String user) {
        username = user;
        prefs.edit().putString(K_CURRENT, user).apply();
        token = secureStore.loadTokenFor(user);
        apiToken = secureStore.loadApiTokenFor(user);
        email = prefs.getString(pk(B_EMAIL), null);
        kataCari = "";
        labelAktif = null;
        modePilih = false;
        pilihan.clear();
        pengirimLocal = null;
        sudahPeriksaBeranda = false;
        sudahPeriksaAlias = false;
    }

    /**
     * Hapus seluruh data lokal satu akun dari HP ini. HANYA dipakai oleh
     * tombol merah "Hapus Data Lokal Akun" dan penghapusan akun lain di
     * halaman Akun - tidak pernah oleh keluar / sesi berakhir.
     */
    private void hapusDataAkun(String user) {
        secureStore.removeAccount(user);
        SharedPreferences.Editor ed = prefs.edit();
        for (String dasar : SEMUA_DASAR) ed.remove(opk(user, dasar));
        ed.apply();
        daftarAkun.remove(user);
        simpanDaftarAkun();
        if (user.equals(username)) {
            token = null;
            apiToken = null;
            username = null;
            email = null;
            prefs.edit().remove(K_CURRENT).apply();
        }
    }

    /**
     * Akhiri sesi akun aktif TANPA menyentuh data lokalnya: hanya kunci
     * sesi (token masuk + token API) yang dibuang. Akun tetap terdaftar,
     * riwayat / catatan / label / sampah / alamat kirim tetap tersimpan
     * dan tampil lagi setelah masuk ulang. Dipakai oleh tombol Keluar
     * Akun dan oleh penanganan sesi berakhir.
     */
    private void akhiriSesi(String penjelasan) {
        String user = username;
        if (user != null) {
            secureStore.removeSessionFor(user);
        }
        token = null;
        apiToken = null;
        pendingUsername = user;
        pesanMasuk = penjelasan;
        tampilLoginDariSesi();
    }

    /** Keluar akun atas kemauan pengguna sendiri. */
    private void keluarAkun() {
        final String user = username;
        new AlertDialog.Builder(this)
                .setTitle(t("Keluar dari akun ", "Sign out of account ") + user + "?")
                .setMessage(t("Kamu perlu kode masuk dari email untuk masuk lagi.\n\n"
                        + "Semua data akun ini - riwayat alamat, catatan, label, "
                        + "dan alamat kirim - TETAP tersimpan di HP ini dan akan "
                        + "tampil lagi setelah kamu masuk kembali.",
                        "You will need a sign-in code from your email to sign in again.\n\n"
                        + "All of this account's data - address history, notes, labels, "
                        + "and send addresses - STAYS on this phone and will "
                        + "appear again after you sign back in."))
                .setNegativeButton(t("Batal", "Cancel"), null)
                .setPositiveButton(t("Keluar", "Sign out"), (d, w) -> akhiriSesi(
                        t("Kamu sudah keluar dari akun ", "You have signed out of account ")
                        + user + t(" — data kamu tetap tersimpan di HP ini.",
                                " — your data stays on this phone.")))
                .show();
    }

    /**
     * Penanganan sesi berakhir dari server (jawaban 401 yang sudah tidak
     * bisa disegarkan). Sama amannya dengan keluar biasa: data lokal
     * tidak disentuh sama sekali.
     */
    private void sesiBerakhir() {
        String user = username;
        akhiriSesi(t("Sesi akun ", "Account ")
                + (user == null ? "" : user)
                + t(" sudah berakhir — masuk lagi untuk melanjutkan.",
                    "'s session has ended — sign in again to continue."));
        toast(t("Sesi masuk sudah berakhir. Silakan masuk lagi.",
                "Your sign-in session has ended. Please sign in again."));
    }

    private void tampilLoginDariSesi() {
        sedangTambahAkun = false;
        showLogin();
    }

    /**
     * Pindahkan data versi 0.6 (satu akun, kunci tanpa awalan, token
     * cara lama) ke skema per akun. Sesi user tidak hilang: token yang
     * sama disalin ke tempat barunya, baru yang lama dihapus.
     * Data versi 1.x sudah memakai skema per akun yang sama dengan
     * versi ini, jadi tidak perlu pemindahan apa pun.
     */
    private void migrasiDataLama() {
        if (!muatDaftarAkun().isEmpty()) return;
        String userLama = prefs.getString("username", null);
        if (userLama == null || !secureStore.hasLegacySession()) return;
        try {
            String t = secureStore.loadToken();
            String at = secureStore.loadApiToken();
            String dash = secureStore.loadDashboard();
            if (t != null) secureStore.saveTokenFor(userLama, t);
            if (at != null) secureStore.saveApiTokenFor(userLama, at);
            if (dash != null) secureStore.saveDashboardFor(userLama, dash);
        } catch (Exception ignored) { }
        SharedPreferences.Editor ed = prefs.edit();
        for (String dasar : SEMUA_DASAR) {
            String lama = prefs.getString(dasar, null);
            if (lama != null) {
                ed.putString(opk(userLama, dasar), lama);
                ed.remove(dasar);
            }
        }
        String reverseLama = prefs.getString("reverse_aliases_raw", null);
        if (reverseLama != null) {
            if (!prefs.contains(opk(userLama, B_REVERSE))) {
                ed.putString(opk(userLama, B_REVERSE), reverseLama);
            }
            ed.remove("reverse_aliases_raw");
        }
        ed.remove("username");
        ed.putString(K_CURRENT, userLama);
        ed.apply();
        daftarAkun = new ArrayList<>();
        daftarAkun.add(userLama);
        simpanDaftarAkun();
        secureStore.clearLegacy();
    }

    // ---------- dua token (mengikuti cara kode asli) ----------

    /**
     * Di kode asli, endpoint alamat memakai token LAIN yang ada di dalam
     * dashboard (user.access_token), bukan token hasil masuk. Token hasil
     * masuk hanya dipakai untuk mengambil dashboard. Fungsi ini mengambil
     * token API dari JSON dashboard dan menyimpannya terenkripsi untuk
     * akun yang sedang aktif (username harus sudah terisi).
     */
    private String ekstrakApiToken(JSONObject dash) {
        try {
            secureStore.saveDashboardFor(username, dash.toString());
        } catch (Exception ignored) { }
        try {
            JSONObject userObj = dash.optJSONObject("user");
            if (userObj == null) return null;
            String at = userObj.optString("access_token", "");
            if (at.isEmpty()) return null;
            apiToken = at;
            try {
                secureStore.saveApiTokenFor(username, at);
            } catch (Exception ignored) { }
            return at;
        } catch (Exception e) {
            return null;
        }
    }

    /** Simpan isi dashboard (email, daftar alamat server) untuk akun aktif. */
    private void prosesDashboard(JSONObject dash) {
        ekstrakApiToken(dash);
        JSONObject userObj = dash.optJSONObject("user");
        if (userObj != null) {
            String mail = userObj.optString("email", "");
            if (!mail.isEmpty()) {
                email = mail;
                prefs.edit().putString(pk(B_EMAIL), mail).apply();
            }
        }
        List<String> serverAddr = new ArrayList<>();
        JSONArray arr = dash.optJSONArray("addresses");
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                try {
                    serverAddr.add(arr.getString(i));
                } catch (Exception ignored) { }
            }
        }
        // Alamat yang sudah dihapus selamanya tidak boleh masuk lagi
        // dari data peladen, walau peladen masih mencatatnya.
        saveList(pk(B_DASH), tanpaTerhapus(serverAddr));
    }

    private String segarkanApiToken() throws Exception {
        JSONObject dash = ApiClient.dashboard(token);
        String at = ekstrakApiToken(dash);
        prosesDashboard(dash);
        return at != null ? at : token;
    }

    private interface PanggilanApi<T> {
        T jalankan(String tokenApi) throws Exception;
    }

    /**
     * Jalankan panggilan alamat dengan token API. Bila ditolak (401),
     * segarkan token API lewat dashboard SEKALI lalu coba lagi - pola
     * yang sama seperti sebelumnya, tetapi kini dibedakan dengan tegas:
     * - Kegagalan jaringan saat menyegarkan BUKAN sesi berakhir; galat
     *   jaringannya diteruskan apa adanya supaya pemanggil cukup
     *   menampilkan pesan koneksi dan pengguna tetap masuk.
     * - Hanya bila penyegaran dan percobaan ulang sama-sama ditolak 401
     *   barulah hasilnya 401 (sesi benar-benar berakhir).
     */
    private <T> T denganTokenApi(PanggilanApi<T> panggilan) throws Exception {
        String at = apiToken;
        if (at == null) {
            try {
                at = segarkanApiToken();
            } catch (ApiClient.ApiException e) {
                if (e.statusCode == 401) throw e;
                throw e;
            }
        }
        try {
            return panggilan.jalankan(at);
        } catch (ApiClient.ApiException e) {
            if (e.statusCode != 401) throw e;
            String baru;
            try {
                baru = segarkanApiToken();
            } catch (ApiClient.ApiException segar) {
                // 401 saat menyegarkan = token masuk pun ditolak: sesi
                // berakhir. Galat lain (jaringan, 429, dst.) diteruskan
                // apa adanya - bukan alasan mengeluarkan pengguna.
                throw segar;
            }
            return panggilan.jalankan(baru);
        }
    }

    // ---------- mulai ----------

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        secureStore = new SecureStore(this);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        temaMode = prefs.getString(K_THEME, "sistem");
        terapkanTema();
        setTheme(gelap ? android.R.style.Theme_Material_NoActionBar
                : android.R.style.Theme_Material_Light_NoActionBar);
        try {
            requestWindowFeature(Window.FEATURE_NO_TITLE);
        } catch (Exception ignored) { }
        getWindow().setStatusBarColor(C_BG);
        getWindow().setNavigationBarColor(C_BG);
        if (!gelap) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        muatPengaturan();

        migrasiDataLama();
        daftarAkun = muatDaftarAkun();

        String current = prefs.getString(K_CURRENT, null);
        if (current != null && daftarAkun.contains(current)) {
            username = current;
            email = prefs.getString(pk(B_EMAIL), null);
            // Akun bisa dibuka bila punya kunci masuk ATAU kunci alamat
            // saja. Yang kedua adalah keadaan akun hasil pulihkan dari
            // berkas ekstensi: berkas itu tidak membawa kunci masuk
            // utama, tetapi membawa data dasbor + kunci alamat, dan di
            // ekstensi asli akun seperti itu langsung bisa dipakai.
            if (secureStore.loadTokenFor(current) != null
                    || secureStore.loadApiTokenFor(current) != null) {
                aktifkanAkun(current);
                pangkasSampah();
                tampilKerangka();
                renderBeranda(false);
                segarkanDashboard();
            } else {
                // Akun dikenal tetapi sesinya tidak ada (pernah keluar /
                // sesi berakhir). Data lokalnya tetap utuh - cukup minta
                // masuk lagi dengan nama pengguna sudah terisi.
                pendingUsername = current;
                pesanMasuk = t("Masuk lagi ke akun ", "Sign in again to account ")
                        + current + t(" — data kamu tetap tersimpan di HP ini.",
                                " — your data stays on this phone.");
                showLogin();
            }
        } else {
            showLogin();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ui.removeCallbacks(resendTick);
        bg.shutdownNow();
    }

    @Override
    public void onBackPressed() {
        if (halaman != HAL_TAB && token != null) {
            kembaliKeTab();
        } else {
            super.onBackPressed();
        }
    }

    // ---------- layar masuk ----------

    /** Bersihkan isian nama pengguna menjadi nama bersih: buang spasi
     *  tepi, potong akhiran "@duck.com" (user sering menempel alamat
     *  lengkap, kadang dengan spasi), huruf kecil, lalu buang aksara
     *  di luar [a-z0-9-_]. Mengikuti sanitize ekstensi asli, ditambah
     *  huruf kecil. Berlaku untuk masuk biasa dan tambah akun. */
    private String bersihkanNamaPengguna(String mentah) {
        if (mentah == null) return "";
        String u = mentah.trim().toLowerCase(Locale.ROOT);
        if (u.endsWith("@duck.com")) {
            u = u.substring(0, u.length() - "@duck.com".length());
        }
        return u.trim().replaceAll("[^a-z0-9-_]", "");
    }

    /** Satu baris "Belum punya akun? Buat sekarang" di layar Masuk,
     *  meniru ekstensi asli: bagian terakhir oranye, bisa diketuk, dan
     *  membuka halaman resmi DuckDuckGo di browser HP. */
    private TextView barisBuatAkun() {
        String awal = t("Belum punya akun? ", "Don't have one? ");
        String tautan = t("Buat sekarang", "Create now");
        SpannableString ss = new SpannableString(awal + tautan);
        ClickableSpan klik = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://duckduckgo.com/email/")));
                } catch (Exception e) {
                    toast(t("Browser tidak bisa dibuka. Kunjungi duckduckgo.com/email dari browser kamu.",
                            "The browser could not be opened. Visit duckduckgo.com/email in your browser."));
                }
            }

            @Override
            public void updateDrawState(android.text.TextPaint ds) {
                ds.setColor(C_AKSEN_TEKS);
                ds.setUnderlineText(false);
            }
        };
        ss.setSpan(klik, awal.length(), awal.length() + tautan.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        TextView v = tv(awal + tautan, 14);
        v.setText(ss);
        v.setTextColor(C_LEMBUT);
        v.setGravity(Gravity.CENTER);
        v.setMovementMethod(LinkMovementMethod.getInstance());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(6));
        v.setLayoutParams(lp);
        return v;
    }

    private void showLogin() {
        ui.removeCallbacks(resendTick);
        LinearLayout layout = page();

        kepalaMasuk(layout);
        if (pesanMasuk != null && !pesanMasuk.isEmpty()) {
            // Kabar sesudah keluar / sesi berakhir: SATU baris kecil
            // redup di bawah judul, bukan paragraf oranye panjang.
            TextView info = tvLembut(pesanMasuk, 13);
            info.setTextColor(C_PUDAR);
            info.setPadding(0, dp(6), 0, dp(2));
            layout.addView(info);
        }
        // Judul satu baris meniru layar masuk ekstensi asli.
        TextView sub = tv(t("Masuk untuk mengelola alamat @duck.com kamu",
                "Login to manage your @duck.com addresses"), 15);
        sub.setPadding(0, dp(8), 0, dp(16));
        layout.addView(sub);

        // Kotak nama pengguna meniru ekstensi asli: akhiran "@duck.com"
        // oranye menempel tetap di dalam kotak sebelah kanan (bukan
        // bagian dari teks isian); user cukup mengetik namanya saja.
        LinearLayout kotakNama = new LinearLayout(this);
        kotakNama.setOrientation(LinearLayout.HORIZONTAL);
        kotakNama.setGravity(Gravity.CENTER_VERTICAL);
        kotakNama.setBackground(latarBulat(C_ISIAN, 12, true));
        kotakNama.setPadding(dp(14), 0, dp(14), 0);
        kotakNama.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        final EditText input = new EditText(this);
        input.setHint(t("Masukkan nama pengguna", "Enter duck username"));
        input.setTextColor(C_TEKS);
        input.setHintTextColor(C_PUDAR);
        input.setTextSize(15);
        input.setBackground(null);
        input.setPadding(0, dp(12), dp(6), dp(12));
        input.setMinHeight(dp(50));
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        kotakNama.addView(input);
        TextView akhiran = tv("@duck.com", 15);
        akhiran.setTextColor(C_AKSEN_TEKS);
        akhiran.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        kotakNama.addView(akhiran);
        if (pendingUsername != null && !pendingUsername.isEmpty()) {
            input.setText(pendingUsername);
            input.setSelection(pendingUsername.length());
        }
        layout.addView(kotakNama);

        final Button sendBtn = btnUtama(t("Kirim kode masuk", "Send sign-in code"));
        layout.addView(sendBtn);
        final TextView status = tv("", 14);
        layout.addView(status);

        // Garis pemisah + arahan membuat akun, meniru ekstensi asli.
        View garis = new View(this);
        garis.setBackgroundColor(C_GARIS);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        glp.setMargins(0, dp(14), 0, dp(2));
        garis.setLayoutParams(glp);
        layout.addView(garis);
        layout.addView(barisBuatAkun());

        Button restoreBtn = btn(t("Pulihkan data dari cadangan", "Restore data from a backup"));
        layout.addView(restoreBtn);
        restoreBtn.setOnClickListener(v -> mulaiImpor());

        if (sedangTambahAkun && username != null && token != null) {
            Button backBtn = btn(t("Kembali ke akun ", "Back to account ") + username);
            layout.addView(backBtn);
            backBtn.setOnClickListener(v -> {
                sedangTambahAkun = false;
                tampilKerangka();
                renderBeranda(false);
            });
        }

        sendBtn.setOnClickListener(v -> {
            String user = bersihkanNamaPengguna(input.getText().toString());
            if (user.isEmpty()) {
                status.setText(t("Nama pengguna belum diisi.", "Please enter a username."));
                return;
            }
            final String u = user;
            sendBtn.setEnabled(false);
            status.setText(t("Mengirim kode masuk...", "Sending sign-in code..."));
            bg.execute(() -> {
                try {
                    ApiClient.requestOtp(u);
                    ui.post(() -> {
                        pendingUsername = u;
                        pesanMasuk = null;
                        showOtp();
                        toast(t("Kode masuk sudah diminta. Periksa email kamu (termasuk folder spam).",
                                "Sign-in code requested. Check your email (including the spam folder)."));
                    });
                } catch (Exception e) {
                    ui.post(() -> {
                        sendBtn.setEnabled(true);
                        status.setText(pesanEror(e));
                    });
                }
            });
        });
    }

    // ---------- layar kode masuk ----------

    private void showOtp() {
        LinearLayout layout = page();
        kepalaMasuk(layout);
        TextView j = tv(t("Isi kode masuk", "Enter sign-in code"), 22);
        j.setTypeface(null, Typeface.BOLD);
        layout.addView(j);
        TextView info = tv(t("Kode 4 kata sudah dikirim ke email kamu.",
                "A 4-word code was sent to your email."), 15);
        info.setPadding(0, dp(8), 0, dp(12));
        layout.addView(info);
        layout.addView(tv(t("Akun: ", "Account: ") + pendingUsername + "@duck.com", 14));

        final EditText input = buatInput(t("kode 4 kata dari email", "4-word code from your email"));
        layout.addView(input);

        final Button verifyBtn = btnUtama(t("Masuk", "Sign in"));
        layout.addView(verifyBtn);
        resendButton = btn(t("Kirim ulang kode", "Resend code"));
        layout.addView(resendButton);
        Button backBtn = btn(t("Ganti nama pengguna", "Use a different username"));
        layout.addView(backBtn);
        final TextView status = tv("", 14);
        layout.addView(status);

        mulaiHitungMundurKirimUlang();

        verifyBtn.setOnClickListener(v -> {
            String otp = input.getText().toString().trim().toLowerCase().replaceAll("\\s+", " ");
            String[] words = otp.isEmpty() ? new String[0] : otp.split(" ");
            if (words.length != 4) {
                status.setText(t("Kode masuk terdiri dari tepat 4 kata. Periksa lagi kode dari email kamu.",
                        "The sign-in code is exactly 4 words. Check the code in your email again."));
                return;
            }
            final String kode = otp;
            verifyBtn.setEnabled(false);
            status.setText(t("Memeriksa kode...", "Checking code..."));
            bg.execute(() -> {
                try {
                    String t = ApiClient.login(pendingUsername, kode);
                    JSONObject dash = ApiClient.dashboard(t);
                    JSONObject userObj = dash.optJSONObject("user");
                    String uname = userObj != null ? userObj.optString("username", "") : "";
                    if (uname.isEmpty()) uname = pendingUsername;
                    String mail = userObj != null ? userObj.optString("email", "") : "";
                    List<String> serverAddr = new ArrayList<>();
                    JSONArray arr = dash.optJSONArray("addresses");
                    if (arr != null) {
                        for (int i = 0; i < arr.length(); i++) serverAddr.add(arr.getString(i));
                    }
                    // Jadikan akun ini aktif lebih dulu, supaya semua
                    // simpanan berikutnya masuk ke tempat akun ini. Data
                    // lokal lama akun ini (bila ada) TIDAK ditimpa - hanya
                    // daftar alamat dari server yang disegarkan.
                    final String fUser = uname;
                    final String fMail = mail;
                    final List<String> fAddr = serverAddr;
                    ui.post(() -> {
                        username = fUser;
                        token = t;
                        apiToken = null;
                        try {
                            secureStore.saveTokenFor(fUser, t);
                        } catch (Exception ignored) { }
                        ekstrakApiToken(dash);
                        email = fMail;
                        prefs.edit().putString(pk(B_EMAIL), fMail).apply();
                        saveList(pk(B_DASH), tanpaTerhapus(fAddr));
                        daftarAkunBaru(fUser);
                        prefs.edit().putString(K_CURRENT, fUser).apply();
                        sedangTambahAkun = false;
                        pesanMasuk = null;
                        pangkasSampah();
                        tampilKerangka();
                        renderBeranda(true);
                        toast(t("Berhasil masuk. Halo, ", "Signed in. Hello, ") + fUser + "!");
                    });
                } catch (Exception e) {
                    ui.post(() -> {
                        verifyBtn.setEnabled(true);
                        status.setText(pesanEror(e));
                    });
                }
            });
        });

        resendButton.setOnClickListener(v -> {
            mulaiHitungMundurKirimUlang();
            status.setText(t("Meminta kode baru...", "Requesting a new code..."));
            bg.execute(() -> {
                try {
                    ApiClient.requestOtp(pendingUsername);
                    ui.post(() -> status.setText(t("Kode baru sudah diminta. Periksa email kamu.",
                            "A new code was requested. Check your email.")));
                } catch (Exception e) {
                    ui.post(() -> status.setText(pesanEror(e)));
                }
            });
        });

        backBtn.setOnClickListener(v -> showLogin());
    }

    private void mulaiHitungMundurKirimUlang() {
        resendLeft = 60;
        ui.removeCallbacks(resendTick);
        ui.post(resendTick);
    }

    // ---------- segarkan data akun ----------

    private void segarkanDashboard() {
        final String t = token;
        final String userSaatItu = username;
        if (t == null || userSaatItu == null) return;
        bg.execute(() -> {
            try {
                JSONObject dash = ApiClient.dashboard(t);
                ui.post(() -> {
                    if (!userSaatItu.equals(username)) return; // sudah ganti akun
                    prosesDashboard(dash);
                    if (halaman == HAL_TAB && tabAktif == TAB_BERANDA && wadahKonten != null) {
                        // Pertama kali setelah masuk: sekalian periksa
                        // status semua alamat terbaru (tanpa kedip,
                        // karena pil diisi dulu dari simpanan).
                        renderBeranda(!sudahPeriksaBeranda);
                    }
                });
            } catch (Exception e) {
                // Hanya 401 dari token masuk yang berarti sesi berakhir.
                // Kegagalan jaringan sesaat: diam saja, pengguna tetap
                // masuk dan data tersimpan tetap ditampilkan.
                if (sesiMati(e)) {
                    ui.post(() -> {
                        if (userSaatItu.equals(username) && token != null) sesiBerakhir();
                    });
                }
            }
        });
    }

    // ---------- kerangka layar (kepala + isi + bilah bawah melayang) ----------

    private void tampilKerangka() {
        ui.removeCallbacks(resendTick);
        halaman = HAL_TAB;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(C_BG);

        // Kepala: logo bebek + "Qwacky" oranye di kiri, menu garis tiga
        // di kanan. Tanpa lingkaran huruf akun (urusan akun ada di kartu
        // profil) dan tanpa bilah judul bawaan Android.
        LinearLayout atas = new LinearLayout(this);
        atas.setOrientation(LinearLayout.HORIZONTAL);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        atas.setPadding(dp(16), dp(10), dp(8), dp(10));
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.mipmap.ic_launcher_round);
        logo.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
        atas.addView(logo);
        TextView appName = tv("Qwacky", 21);
        appName.setTypeface(null, Typeface.BOLD);
        appName.setTextColor(C_AKSEN);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        alp.setMargins(dp(8), 0, 0, 0);
        appName.setLayoutParams(alp);
        atas.addView(appName);
        ImageView menuBtn = ikonTombolView(R.drawable.ic_menu, v -> menuGarisTiga(v));
        menuBtn.setColorFilter(C_TEKS);
        atas.addView(menuBtn);
        root.addView(atas);

        // Isi + bilah bawah melayang di atasnya.
        FrameLayout rangka = new FrameLayout(this);
        rangka.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        gulirUtama = new ScrollView(this);
        gulirUtama.setBackgroundColor(C_BG);
        gulirUtama.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        // Semua halaman digulir seperti halaman biasa (versi 2.5:
        // kunci gulir + hitung-ruang versi 2.4 dibuang).
        wadahKonten = new LinearLayout(this);
        wadahKonten.setOrientation(LinearLayout.VERTICAL);
        wadahKonten.setPadding(dp(16), dp(10), dp(16), dp(96));
        gulirUtama.addView(wadahKonten);
        rangka.addView(gulirUtama);

        // Bilah bawah melayang membulat: 3 tab berikon.
        LinearLayout tabBar = new LinearLayout(this);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setBackground(latarBulat(C_KARTU, 24, true));
        tabBar.setPadding(dp(8), dp(6), dp(8), dp(6));
        FrameLayout.LayoutParams tblp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tblp.gravity = Gravity.BOTTOM;
        tblp.setMargins(dp(14), 0, dp(14), dp(12));
        tabBar.setLayoutParams(tblp);
        tabBar.setElevation(dp(6));
        final int[] ikonTab = {R.drawable.ic_home, R.drawable.ic_envelope, R.drawable.ic_send};
        final String[] namaTab = {t("Beranda", "Home"), "Alias", t("Kirim", "Send")};
        tabIcons = new ImageView[3];
        tabLabels = new TextView[3];
        tabGaris = new View[3];
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER_HORIZONTAL);
            item.setPadding(0, dp(3), 0, dp(2));
            item.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            item.setClickable(true);
            item.setOnClickListener(v -> pindahTab(idx));
            ImageView iv = new ImageView(this);
            iv.setImageResource(ikonTab[i]);
            iv.setLayoutParams(new LinearLayout.LayoutParams(dp(22), dp(22)));
            item.addView(iv);
            TextView lab = new TextView(this);
            lab.setText(namaTab[i]);
            lab.setTextSize(11);
            lab.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            llp.setMargins(0, dp(2), 0, 0);
            lab.setLayoutParams(llp);
            item.addView(lab);
            View garis = new View(this);
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(C_AKSEN);
            gd.setCornerRadius(dp(2));
            garis.setBackground(gd);
            LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(dp(26), dp(3));
            glp.setMargins(0, dp(3), 0, 0);
            garis.setLayoutParams(glp);
            item.addView(garis);
            tabIcons[i] = iv;
            tabLabels[i] = lab;
            tabGaris[i] = garis;
            tabBar.addView(item);
        }
        rangka.addView(tabBar);
        root.addView(rangka);
        setContentView(root);
        segarkanGayaTab();
    }

    /** Menu garis tiga: kartu melayang membulat berikon oranye. */
    private void menuGarisTiga(View jangkar) {
        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        isi.setBackground(latarBulat(C_KARTU, 16, true));
        isi.setPadding(dp(8), dp(8), dp(8), dp(8));
        isi.addView(barisMenu(R.drawable.ic_gear, t("Pengaturan", "Settings"), () -> bukaHalaman(HAL_ATUR)));
        isi.addView(barisMenu(R.drawable.ic_star, t("Yang baru", "What's new"), () -> bukaHalaman(HAL_BARU)));
        isi.addView(barisMenu(R.drawable.ic_info, t("Tentang", "About"), () -> bukaHalaman(HAL_TENTANG)));

        menuPopup = new PopupWindow(isi, dp(228),
                ViewGroup.LayoutParams.WRAP_CONTENT, true);
        menuPopup.setBackgroundDrawable(latarBulat(C_KARTU, 16, true));
        menuPopup.setElevation(dp(8));
        menuPopup.showAsDropDown(jangkar, -dp(186), dp(6));
    }

    private View barisMenu(int ikon, String teks, final Runnable aksi) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(11), dp(12), dp(11));
        row.setClickable(true);
        row.addView(ikonView(ikon, 20, C_AKSEN));
        TextView t = tv(teks, 15);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.setMargins(dp(12), 0, 0, 0);
        t.setLayoutParams(tlp);
        row.addView(t);
        row.setOnClickListener(v -> {
            if (menuPopup != null) menuPopup.dismiss();
            aksi.run();
        });
        return row;
    }

    private void segarkanGayaTab() {
        if (tabIcons == null) return;
        for (int i = 0; i < tabIcons.length; i++) {
            boolean aktif = halaman == HAL_TAB && i == tabAktif;
            tabIcons[i].setColorFilter(aktif ? C_AKSEN : C_PUDAR);
            tabLabels[i].setTextColor(aktif ? C_AKSEN : C_PUDAR);
            tabLabels[i].setTypeface(null, aktif ? Typeface.BOLD : Typeface.NORMAL);
            tabGaris[i].setVisibility(aktif ? View.VISIBLE : View.INVISIBLE);
        }
    }

    private void pindahTab(int idx) {
        halaman = HAL_TAB;
        tabAktif = idx;
        if (idx != TAB_ALIAS && modePilih) {
            modePilih = false;
            pilihan.clear();
        }
        segarkanGayaTab();
        switch (idx) {
            case TAB_ALIAS: catatBukaAlias(); renderAlias(!sudahPeriksaAlias); break;
            case TAB_KIRIM: renderKirim(); break;
            default: renderBeranda(false); break;
        }
        if (gulirUtama != null) gulirUtama.scrollTo(0, 0);
    }

    private void bukaHalaman(int hal) {
        halaman = hal;
        segarkanGayaTab();
        switch (hal) {
            case HAL_SAMPAH: renderSampah(); break;
            case HAL_AKUN: renderAkun(); break;
            case HAL_ATUR: renderPengaturan(); break;
            case HAL_BARU: renderYangBaru(); break;
            case HAL_TENTANG: renderTentang(); break;
            default: break;
        }
        if (gulirUtama != null) gulirUtama.scrollTo(0, 0);
    }

    private void kembaliKeTab() {
        halaman = HAL_TAB;
        segarkanGayaTab();
        switch (tabAktif) {
            case TAB_ALIAS: catatBukaAlias(); renderAlias(false); break;
            case TAB_KIRIM: renderKirim(); break;
            default: renderBeranda(false); break;
        }
        if (gulirUtama != null) gulirUtama.scrollTo(0, 0);
    }

    private void kosongkanKonten() {
        wadahKonten.removeAllViews();
        wadahDaftar = null;
        wadahRiwayat = null;
        barisMap.clear();
    }

    private void hitungSemuaAlamat() {
        semuaAlamat = daftarAlamatAkun(username);
    }

    // ---------- Beranda ----------

    private void renderBeranda(boolean periksaServer) {
        kosongkanKonten();
        pangkasSampah();
        hitungSemuaAlamat();

        wadahKonten.addView(kartuProfil());
        wadahKonten.addView(kartuRingkasan());

        tombolBuat = btnUtama(t("+ Buat Alamat Baru", "+ Create New Address"));
        tombolBuat.setMinHeight(dp(56));
        tombolBuat.setOnClickListener(v -> buatAlamatBaru());
        wadahKonten.addView(tombolBuat);

        genStatusTv = tv("", 14);
        genStatusTv.setPadding(0, dp(2), 0, 0);
        wadahKonten.addView(genStatusTv);

        if (tampilTerbaru) {
            wadahKonten.addView(kartuTerbaru(periksaServer));
        }
        if (periksaServer) sudahPeriksaBeranda = true;
    }

    /** Kartu profil: ikon orang, nama, email asli kecil, alamat utama. */
    private LinearLayout kartuProfil() {
        LinearLayout kartu = kartu();
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        // Ikon orang dalam lingkaran berbingkai oranye.
        FrameLayout lingkaran = new FrameLayout(this);
        GradientDrawable bulat = new GradientDrawable();
        bulat.setShape(GradientDrawable.OVAL);
        bulat.setColor(C_PERMUKAAN);
        bulat.setStroke(dp(2), C_AKSEN);
        lingkaran.setBackground(bulat);
        LinearLayout.LayoutParams lclp = new LinearLayout.LayoutParams(dp(58), dp(58));
        lclp.setMargins(0, 0, dp(14), 0);
        lingkaran.setLayoutParams(lclp);
        ImageView orang = new ImageView(this);
        orang.setImageResource(R.drawable.ic_person);
        orang.setColorFilter(C_AKSEN);
        FrameLayout.LayoutParams olp = new FrameLayout.LayoutParams(dp(34), dp(34));
        olp.gravity = Gravity.CENTER;
        orang.setLayoutParams(olp);
        lingkaran.addView(orang);
        row.addView(lingkaran);

        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView nama = tv(username, 18);
        nama.setTypeface(null, Typeface.BOLD);
        kolom.addView(nama);
        if (email != null && !email.isEmpty()) {
            TextView em = tvLembut(email, 12);
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            elp.setMargins(0, dp(1), 0, 0);
            em.setLayoutParams(elp);
            kolom.addView(em);
        }
        // Alamat utama + ikon salin (tanpa garis pemisah).
        LinearLayout utama = new LinearLayout(this);
        utama.setOrientation(LinearLayout.HORIZONTAL);
        utama.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ulp.setMargins(0, dp(6), 0, 0);
        utama.setLayoutParams(ulp);
        TextView ma = tv(username + "@duck.com", 15);
        ma.setTypeface(null, Typeface.BOLD);
        ma.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        utama.addView(ma);
        ImageView salin = ikonTombolView(R.drawable.ic_copy,
                v -> copy(username + "@duck.com"));
        salin.setColorFilter(C_LEMBUT);
        utama.addView(salin);
        kolom.addView(utama);
        row.addView(kolom);

        TextView panah = tv("›", 26);
        panah.setTextColor(C_PUDAR);
        row.addView(panah);
        kartu.addView(row);

        kartu.setClickable(true);
        kartu.setOnClickListener(v -> bukaHalaman(HAL_AKUN));
        return kartu;
    }

    /** Hasil hitung statistik satu jangka waktu. */
    private static class StatJangka {
        int jumlah;
        int sebelumnya; // -1 = tidak ada pembanding
        int[] ember = new int[0];
        String[] labelEmber = new String[0];
    }

    /**
     * Hitung alamat yang waktu buatnya tercatat lokal pada satu jangka.
     * hari 1 = hari ini (ember per 4 jam, pembanding kemarin);
     * hari 7 = 7 hari terakhir (ember per hari, pembanding 7 hari
     * sebelumnya); hari 0 = semua (angka = SELURUH alamat termasuk yang
     * tanpa catatan waktu; ember per bulan untuk bulan-bulan yang ada
     * datanya, paling banyak 12 batang terakhir; tanpa pembanding).
     * Sama jujurnya seperti ekstensi: alamat tanpa catatan waktu tidak
     * bisa ditempatkan di batang grafik, jadi hanya ikut di total sisi
     * kiri dan di angka jangka Semua.
     */
    private StatJangka hitungStatistik(int hari) {
        List<Long> waktu = new ArrayList<>();
        for (String a : semuaAlamat) {
            Long w = loadTime(localPartOf(a));
            if (w != null) waktu.add(w);
        }
        StatJangka hasil = new StatJangka();
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (hari == 1) {
            // Hari ini: 6 ember per 4 jam dari tengah malam setempat.
            int jumlahEmber = 6;
            long ukuranEmber = 4L * 60 * 60 * 1000;
            long awal = cal.getTimeInMillis();
            long panjang = 24L * 60 * 60 * 1000;
            hasil.ember = new int[jumlahEmber];
            hasil.labelEmber = new String[jumlahEmber];
            for (int i = 0; i < jumlahEmber; i++) {
                hasil.labelEmber[i] = String.format(Locale.US, "%02d", i * 4);
            }
            hasil.sebelumnya = 0;
            for (long w : waktu) {
                if (w >= awal && w < awal + panjang) {
                    hasil.jumlah++;
                    int idx = (int) ((w - awal) / ukuranEmber);
                    if (idx >= jumlahEmber) idx = jumlahEmber - 1;
                    if (idx >= 0) hasil.ember[idx]++;
                } else if (w >= awal - panjang && w < awal) {
                    hasil.sebelumnya++;
                }
            }
        } else if (hari == 7) {
            int jumlahEmber = 7;
            long ukuranEmber = 24L * 60 * 60 * 1000;
            cal.add(Calendar.DAY_OF_YEAR, -6);
            long awal = cal.getTimeInMillis();
            long panjang = 7 * ukuranEmber;
            hasil.ember = new int[jumlahEmber];
            hasil.labelEmber = new String[jumlahEmber];
            SimpleDateFormat fmtHari = new SimpleDateFormat("EEE", localeBahasa());
            for (int i = 0; i < jumlahEmber; i++) {
                hasil.labelEmber[i] = fmtHari.format(new Date(awal + i * ukuranEmber));
            }
            hasil.sebelumnya = 0;
            for (long w : waktu) {
                if (w >= awal && w < awal + panjang) {
                    hasil.jumlah++;
                    int idx = (int) ((w - awal) / ukuranEmber);
                    if (idx >= jumlahEmber) idx = jumlahEmber - 1;
                    if (idx >= 0) hasil.ember[idx]++;
                } else if (w >= awal - panjang && w < awal) {
                    hasil.sebelumnya++;
                }
            }
        } else {
            // Semua: angka = seluruh alamat (termasuk tanpa waktu buat).
            hasil.jumlah = semuaAlamat.size();
            hasil.sebelumnya = -1;
            // Ember per bulan: hanya bulan yang ada datanya, urut waktu,
            // paling banyak 12 bulan terakhir.
            TreeMap<Long, Integer> perBulan = new TreeMap<>();
            Calendar cw = Calendar.getInstance();
            for (long w : waktu) {
                cw.setTimeInMillis(w);
                long kunciBulan = cw.get(Calendar.YEAR) * 12L + cw.get(Calendar.MONTH);
                Integer lama = perBulan.get(kunciBulan);
                perBulan.put(kunciBulan, lama == null ? 1 : lama + 1);
            }
            List<Long> bulan = new ArrayList<>(perBulan.keySet());
            if (bulan.size() > 12) {
                bulan = bulan.subList(bulan.size() - 12, bulan.size());
            }
            hasil.ember = new int[bulan.size()];
            hasil.labelEmber = new String[bulan.size()];
            SimpleDateFormat fmtBulan = new SimpleDateFormat("MMM", localeBahasa());
            int tahunIni = Calendar.getInstance().get(Calendar.YEAR);
            for (int i = 0; i < bulan.size(); i++) {
                long kunciBulan = bulan.get(i);
                hasil.ember[i] = perBulan.get(kunciBulan);
                Calendar cb = Calendar.getInstance();
                cb.set(Calendar.YEAR, (int) (kunciBulan / 12));
                cb.set(Calendar.MONTH, (int) (kunciBulan % 12));
                cb.set(Calendar.DAY_OF_MONTH, 1);
                String label = fmtBulan.format(cb.getTime());
                if (cb.get(Calendar.YEAR) != tahunIni) {
                    label += " " + String.format(Locale.US, "%02d",
                            cb.get(Calendar.YEAR) % 100);
                }
                hasil.labelEmber[i] = label;
            }
        }
        return hasil;
    }

    /** Kartu Ringkasan Penggunaan sesuai desain terkunci. */
    private LinearLayout kartuRingkasan() {
        LinearLayout kartu = kartu();

        LinearLayout kepala = new LinearLayout(this);
        kepala.setOrientation(LinearLayout.HORIZONTAL);
        kepala.setGravity(Gravity.CENTER_VERTICAL);
        kepala.addView(ikonView(R.drawable.ic_chart, 20, C_AKSEN));
        TextView jt = tv(t("Ringkasan Penggunaan", "Usage Summary"), 16);
        jt.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams jlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        jlp.setMargins(dp(8), 0, 0, 0);
        jt.setLayoutParams(jlp);
        kepala.addView(jt);
        kartu.addView(kepala);

        int total = semuaAlamat.size();
        int aktif = 0, mati = 0;
        for (String a : semuaAlamat) {
            Boolean st = loadActiveCache(localPartOf(a));
            if (st != null) {
                if (st) aktif++; else mati++;
            }
        }
        StatJangka stat = hitungStatistik(rentangHari);

        LinearLayout badan = new LinearLayout(this);
        badan.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.setMargins(0, dp(12), 0, 0);
        badan.setLayoutParams(blp);

        // Kiri: angka besar total + Aktif / Mati kecil.
        LinearLayout kiri = new LinearLayout(this);
        kiri.setOrientation(LinearLayout.VERTICAL);
        kiri.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.85f));
        TextView besar = tv(String.valueOf(total), 36);
        besar.setTypeface(null, Typeface.BOLD);
        besar.setTextColor(C_AKSEN);
        kiri.addView(besar);
        kiri.addView(tvLembut(t("Jumlah alamat dibuat", "Addresses created"), 12));
        ringkasanAktifTv = barisTitik(C_HIJAU_PIL, t("Aktif", "Active"), aktif);
        ringkasanMatiTv = barisTitik(Color.rgb(150, 150, 150), t("Mati", "Inactive"), mati);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.setMargins(0, dp(10), 0, 0);
        ringkasanAktifTv.setLayoutParams(dlp);
        kiri.addView(ringkasanAktifTv);
        kiri.addView(ringkasanMatiTv);
        badan.addView(kiri);

        View garis = new View(this);
        garis.setBackgroundColor(C_GARIS);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(dp(1),
                ViewGroup.LayoutParams.MATCH_PARENT);
        glp.setMargins(dp(10), 0, dp(10), 0);
        garis.setLayoutParams(glp);
        badan.addView(garis);

        // Kanan: keping jangka + jumlah jangka + perbandingan + grafik.
        LinearLayout kanan = new LinearLayout(this);
        kanan.setOrientation(LinearLayout.VERTICAL);
        kanan.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.15f));
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.addView(kepingRentang(t("Hari ini", "Today"), 1));
        chips.addView(kepingRentang(t("7 hari", "7 days"), 7));
        chips.addView(kepingRentang(t("Semua", "All"), 0));
        kanan.addView(chips);

        String satuan = rentangHari == 1 ? t("hari ini", "today")
                : rentangHari == 7 ? t("minggu ini", "this week")
                : t("dari semua waktu", "of all time");
        LinearLayout barisJumlah = new LinearLayout(this);
        barisJumlah.setOrientation(LinearLayout.HORIZONTAL);
        barisJumlah.setGravity(Gravity.BOTTOM);
        LinearLayout.LayoutParams bjlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bjlp.setMargins(0, dp(8), 0, 0);
        barisJumlah.setLayoutParams(bjlp);
        TextView jml = tv(String.valueOf(stat.jumlah), 22);
        jml.setTypeface(null, Typeface.BOLD);
        barisJumlah.addView(jml);
        TextView sat = tvLembut(" " + satuan, 13);
        barisJumlah.addView(sat);
        kanan.addView(barisJumlah);

        // Baris perbandingan: disembunyikan untuk jangka Semua
        // (sebelumnya < 0 berarti tidak ada pembanding).
        if (stat.sebelumnya >= 0) {
            int selisih = stat.jumlah - stat.sebelumnya;
            String banding;
            if (rentangHari == 1) {
                if (selisih == 0) {
                    banding = t("Sama seperti kemarin", "Same as yesterday");
                } else {
                    banding = (selisih > 0 ? "+" : "−") + Math.abs(selisih)
                            + t(" dibanding kemarin", " compared to yesterday");
                }
            } else {
                banding = (selisih >= 0 ? "+" : "") + selisih
                        + t(" dibanding minggu sebelumnya", " compared to the week before");
            }
            TextView bdg = tv(banding, 12);
            bdg.setTextColor(C_AKSEN_TEKS);
            LinearLayout.LayoutParams bdlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bdlp.setMargins(0, dp(2), 0, 0);
            bdg.setLayoutParams(bdlp);
            kanan.addView(bdg);
        }

        GrafikBatang grafik = new GrafikBatang(this);
        grafik.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(86)));
        grafik.setData(stat.ember, stat.labelEmber);
        kanan.addView(grafik);
        badan.addView(kanan);

        kartu.addView(badan);
        return kartu;
    }

    /** Satu baris "• Aktif  12" untuk kolom kiri kartu ringkasan. */
    private TextView barisTitik(int warnaTitik, String label, int nilai) {
        TextView t = tv("", 13);
        android.text.SpannableStringBuilder sb = new android.text.SpannableStringBuilder();
        sb.append("● ");
        sb.setSpan(new android.text.style.ForegroundColorSpan(warnaTitik),
                0, 1, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.append(label).append("   ");
        int mulai = sb.length();
        sb.append(String.valueOf(nilai));
        sb.setSpan(new android.text.style.StyleSpan(Typeface.BOLD),
                mulai, sb.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        t.setText(sb);
        return t;
    }

    /** Perbarui angka Aktif/Mati di kartu ringkasan dari simpanan. */
    private void segarkanAngkaRingkasan() {
        if (ringkasanAktifTv == null || ringkasanMatiTv == null) return;
        if (halaman != HAL_TAB || tabAktif != TAB_BERANDA) return;
        int aktif = 0, mati = 0;
        for (String a : semuaAlamat) {
            Boolean st = loadActiveCache(localPartOf(a));
            if (st != null) {
                if (st) aktif++; else mati++;
            }
        }
        ringkasanAktifTv.setText(barisTitik(C_HIJAU_PIL, t("Aktif", "Active"), aktif).getText());
        ringkasanMatiTv.setText(barisTitik(Color.rgb(150, 150, 150), t("Mati", "Inactive"), mati).getText());
    }

    private TextView kepingRentang(String teks, final int hari) {
        TextView k = keping(teks, rentangHari == hari);
        k.setTextSize(12);
        k.setPadding(dp(10), dp(5), dp(10), dp(5));
        k.setOnClickListener(v -> {
            rentangHari = hari;
            renderBeranda(false);
        });
        return k;
    }

    /**
     * Kartu Alamat Terbaru (versi 2.5): menampilkan tepat 5 alamat
     * terbaru ditumpuk biasa di dalam kartu, dan Beranda digulir
     * seperti halaman biasa untuk melihatnya. Menggantikan cara
     * hitung-ruang versi 2.4 yang di HP pengguna hanya menampilkan
     * 1 alamat. Sisanya dijangkau lewat "Lihat Semua" ke tab Alias.
     * Keputusan Gone 2026-12-08.
     */
    private LinearLayout kartuTerbaru(boolean periksaServer) {
        LinearLayout kartu = kartu();
        LinearLayout kepala = new LinearLayout(this);
        kepala.setOrientation(LinearLayout.HORIZONTAL);
        kepala.setGravity(Gravity.CENTER_VERTICAL);
        kepala.addView(ikonView(R.drawable.ic_envelope, 20, C_AKSEN));
        TextView jt = tv(t("Alamat Terbaru", "Latest Addresses"), 16);
        jt.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams jlp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        jlp.setMargins(dp(8), 0, 0, 0);
        jt.setLayoutParams(jlp);
        kepala.addView(jt);
        TextView lihat = tv(t("Lihat Semua ›", "See All ›"), 13);
        lihat.setTextColor(C_AKSEN_TEKS);
        lihat.setTypeface(null, Typeface.BOLD);
        lihat.setClickable(true);
        lihat.setPadding(dp(8), dp(6), dp(2), dp(6));
        lihat.setOnClickListener(v -> pindahTab(TAB_ALIAS));
        kepala.addView(lihat);
        kartu.addView(kepala);

        // Urutan terbaru: waktu buat terbesar lebih dulu; yang tidak
        // tercatat waktunya menyusul di belakang mengikuti urutan daftar.
        List<String> urut = new ArrayList<>(semuaAlamat);
        Collections.sort(urut, (a, b) -> {
            Long ta = loadTime(localPartOf(a));
            Long tb = loadTime(localPartOf(b));
            long va = ta == null ? Long.MIN_VALUE : ta;
            long vb = tb == null ? Long.MIN_VALUE : tb;
            return Long.compare(vb, va);
        });

        if (urut.isEmpty()) {
            kartu.addView(keadaanKosong(R.drawable.ic_envelope,
                    t("Belum ada alamat", "No addresses yet"),
                    t("Ketuk tombol \"+ Buat Alamat Baru\" untuk membuat alamat pertamamu.",
                      "Tap the \"+ Create New Address\" button to create your first address.")));
            return kartu;
        }
        LinearLayout wadahBaris = new LinearLayout(this);
        wadahBaris.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.setMargins(0, dp(8), 0, 0);
        wadahBaris.setLayoutParams(wlp);
        int maks = Math.min(5, urut.size());
        for (int i = 0; i < maks; i++) {
            wadahBaris.addView(buatBarisAlamat(urut.get(i), periksaServer, false, 0));
        }
        kartu.addView(wadahBaris);
        return kartu;
    }

    /** Buat alamat baru lewat tombol besar di Beranda. */
    private void buatAlamatBaru() {
        if (tombolBuat != null) tombolBuat.setEnabled(false);
        if (genStatusTv != null) genStatusTv.setText(t("Membuat alamat baru...", "Creating a new address..."));
        bg.execute(() -> {
            try {
                String address = denganTokenApi(at -> ApiClient.generateAddress(at));
                ui.post(() -> {
                    if (tombolBuat != null) tombolBuat.setEnabled(true);
                    String tampil = displayOf(address);
                    if (riwayatAktif) {
                        // Alamat yang baru dibuat adalah alamat baru,
                        // bukan yang pernah dihapus selamanya - keluarkan
                        // dari daftar ingatan terhapus bila namanya sama.
                        List<String> terhapus = loadList(pk(B_DELETED));
                        if (terhapus.remove(localPartOf(address))) {
                            saveList(pk(B_DELETED), terhapus);
                        }
                        List<String> local = loadList(pk(B_LOCAL));
                        if (!local.contains(address)) {
                            local.add(0, address);
                            saveList(pk(B_LOCAL), local);
                        }
                        saveTime(localPartOf(address), System.currentTimeMillis());
                        hitungSemuaAlamat();
                        renderBeranda(false);
                        periksaStatus(localPartOf(address),
                                barisMap.get(localPartOf(address)));
                    }
                    // Catatan revisi 4: alamat yang berhasil dibuat
                    // langsung tersalin sendiri.
                    ClipboardManager cm = (ClipboardManager)
                            getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("alamat duck", tampil));
                    }
                    if (genStatusTv != null) {
                        genStatusTv.setText(t("Alamat baru kamu: ", "Your new address: ") + tampil
                                + (riwayatAktif ? "" : t(" (tidak disimpan, Riwayat sedang mati)",
                                        " (not saved, History is off)")));
                    }
                    toast(t("Alamat baru dibuat dan disalin: ", "New address created and copied: ") + tampil);
                });
            } catch (Exception e) {
                ui.post(() -> {
                    if (tombolBuat != null) tombolBuat.setEnabled(true);
                    if (sesiMati(e)) {
                        sesiBerakhir();
                    } else if (genStatusTv != null) {
                        genStatusTv.setText(pesanEror(e));
                    }
                });
            }
        });
    }

    // ---------- baris alamat (dipakai Beranda & Alias) ----------

    /** Terapkan status ke pil satu baris. */
    private void terapkanStatus(BarisAlamat b, boolean aktif) {
        b.tahuStatus = true;
        b.aktif = aktif;
        gayaPil(b);
        segarkanSub(b);
    }

    private void periksaStatus(final String local, final BarisAlamat b) {
        bg.execute(() -> {
            try {
                boolean aktif = denganTokenApi(at -> ApiClient.getAddressStatus(at, local));
                ui.post(() -> {
                    if (sedangDiubah.contains(local)) return;
                    saveActiveCache(local, aktif);
                    // Terapkan ke baris yang SEDANG tampil untuk alamat
                    // ini (bisa beda objek dari saat pemeriksaan dimulai,
                    // mis. sesudah daftar digambar ulang) supaya tampilan
                    // langsung berubah begitu jawaban peladen tiba.
                    BarisAlamat kini = barisMap.get(local);
                    if (kini != null) terapkanStatus(kini, aktif);
                    segarkanAngkaRingkasan();
                });
            } catch (Exception e) {
                ui.post(() -> {
                    if (sesiMati(e)) {
                        if (token != null) sesiBerakhir();
                    } else if (b != null && barisMap.get(local) == b
                            && !sedangDiubah.contains(local)) {
                        Boolean cached = loadActiveCache(local);
                        if (cached == null && b.statusTv != null) {
                            b.statusTv.setText(t("Status belum bisa diperiksa",
                                    "Status could not be checked yet"));
                        }
                    }
                });
            }
        });
    }

    /**
     * Periksa ke peladen status semua alamat akun aktif yang statusnya
     * BELUM diketahui (tidak ada catatan di active_map). Dipanggil
     * sesudah pemulihan cadangan selesai: alamat hasil pulihkan yang
     * berkasnya tidak membawa status tidak boleh tampil abu seperti
     * mati - status aslinya harus ditanyakan ke peladen, dan tampilan
     * diperbarui oleh periksaStatus begitu jawabannya tiba. Kegagalan
     * jaringan tidak menulis apa pun, jadi status terakhir yang
     * diketahui tidak berubah.
     */
    private void periksaStatusYangBelumDiketahui() {
        if (username == null || (token == null && apiToken == null)) return;
        for (String raw : daftarAlamatAkun(username)) {
            String local = localPartOf(raw);
            if (loadActiveCache(local) == null) {
                periksaStatus(local, barisMap.get(local));
            }
        }
    }

    /**
     * Satu baris alamat sesuai desain terkunci: ikon amplop polos,
     * alamat tebal, jam + tanggal dibuat, pil status tanpa tulisan yang
     * bisa diketuk, titik tiga berdiri di ujung kanan. Ketuk badan baris
     * = salin. Di halaman Alias, tekan lama = masuk cara pilih.
     */
    private View buatBarisAlamat(final String rawValue, boolean periksaServer,
                                 final boolean dariAlias, final int nomorUrut) {
        final String local = localPartOf(rawValue);
        final String display = displayOf(rawValue);
        final boolean alamatUtama = local.equals(username);

        final BarisAlamat b = new BarisAlamat();
        b.local = local;
        b.alamatUtama = alamatUtama;
        barisMap.put(local, b);

        final boolean terpilih = modePilih && pilihan.contains(local);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(62));
        GradientDrawable latar = new GradientDrawable();
        latar.setColor(terpilih ? C_KARTU : C_PERMUKAAN);
        latar.setCornerRadius(dp(14));
        if (terpilih) latar.setStroke(dp(2), C_AKSEN);
        row.setBackground(latar);
        row.setPadding(dp(12), dp(8), dp(4), dp(8));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.setMargins(0, dp(4), 0, dp(4));
        row.setLayoutParams(rlp);

        // Nomor urut (hanya halaman Alias, nomorUrut > 0): angka kecil
        // pudar di kiri ikon, lebar tetap supaya baris-baris sejajar.
        // Murni penanda visual urutan tampil saat itu - tidak disimpan
        // sebagai data dan tidak ikut tersalin, karena semua aksi salin
        // memakai teks alamat (display) seperti biasa.
        if (nomorUrut > 0) {
            TextView no = tvLembut(nomorUrut + ".", 12);
            no.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                    dp(24), ViewGroup.LayoutParams.WRAP_CONTENT);
            nlp.setMargins(0, 0, dp(6), 0);
            no.setLayoutParams(nlp);
            row.addView(no);
        }

        // Ikon kiri: amplop polos; saat terpilih di cara pilih berganti
        // lingkaran centang oranye.
        if (modePilih && terpilih) {
            FrameLayout lingkaran = new FrameLayout(this);
            GradientDrawable bulat = new GradientDrawable();
            bulat.setShape(GradientDrawable.OVAL);
            bulat.setColor(C_AKSEN);
            lingkaran.setBackground(bulat);
            LinearLayout.LayoutParams lclp = new LinearLayout.LayoutParams(dp(30), dp(30));
            lclp.setMargins(0, 0, dp(10), 0);
            lingkaran.setLayoutParams(lclp);
            ImageView centang = new ImageView(this);
            centang.setImageResource(R.drawable.ic_check);
            centang.setColorFilter(C_DI_AKSEN);
            FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(dp(18), dp(18));
            clp.gravity = Gravity.CENTER;
            centang.setLayoutParams(clp);
            lingkaran.addView(centang);
            row.addView(lingkaran);
        } else {
            ImageView amplop = ikonView(R.drawable.ic_envelope, 26, C_AKSEN);
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(dp(30), dp(30));
            alp.setMargins(0, 0, dp(10), 0);
            amplop.setLayoutParams(alp);
            amplop.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            row.addView(amplop);
        }

        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView addrTv = tv(display, 15);
        addrTv.setTypeface(null, Typeface.BOLD);
        addrTv.setSingleLine(true);
        addrTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        kolom.addView(addrTv);
        b.statusTv = tvLembut("", 12);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.setMargins(0, dp(2), 0, 0);
        b.statusTv.setLayoutParams(slp);
        kolom.addView(b.statusTv);
        List<String> tags = loadTags(local);
        if (!tags.isEmpty()) {
            LinearLayout barisTag = new LinearLayout(this);
            barisTag.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.setMargins(0, dp(5), 0, 0);
            barisTag.setLayoutParams(tlp);
            for (String t : tags) {
                TextView chip = keping(t, false);
                chip.setTextSize(10);
                chip.setPadding(dp(8), dp(3), dp(8), dp(3));
                barisTag.addView(chip);
            }
            kolom.addView(barisTag);
        }
        row.addView(kolom);

        if (!modePilih) {
            // Pil status tanpa tulisan: hijau = hidup, abu = mati.
            b.pil = new FrameLayout(this);
            b.pil.setLayoutParams(new LinearLayout.LayoutParams(dp(38), dp(22)));
            b.pilKnob = new View(this);
            FrameLayout.LayoutParams klp = new FrameLayout.LayoutParams(dp(16), dp(16));
            klp.gravity = Gravity.CENTER_VERTICAL;
            b.pilKnob.setLayoutParams(klp);
            b.pil.addView(b.pilKnob);
            b.pil.setClickable(true);
            b.pil.setContentDescription(t("Hidupkan atau matikan alamat", "Turn address on or off"));
            b.pil.setOnClickListener(v -> toggleDaya(b));
            row.addView(b.pil);
            ImageView more = ikonTombolView(R.drawable.ic_more,
                    v -> menuAlamat(b, display, v));
            more.setColorFilter(C_LEMBUT);
            more.setContentDescription(t("Menu alamat", "Address menu"));
            row.addView(more);
        }

        Boolean cached = loadActiveCache(local);
        if (cached != null) {
            b.tahuStatus = true;
            b.aktif = cached;
        }
        gayaPil(b);
        segarkanSub(b);

        row.setClickable(true);
        row.setOnClickListener(v -> {
            if (dariAlias && modePilih) {
                ubahPilihan(local);
            } else {
                copy(display);
            }
        });
        if (dariAlias) {
            row.setLongClickable(true);
            row.setOnLongClickListener(v -> {
                if (!modePilih) {
                    modePilih = true;
                    pilihan.clear();
                    pilihan.add(local);
                    segarkanBilahPilih();
                    tampilkanDaftarAlias(false);
                }
                return true;
            });
        }
        // Alamat yang statusnya BELUM diketahui (tidak ada catatan di
        // active_map - keadaan biasa untuk alamat hasil pulihkan yang
        // berkasnya tidak membawa status) selalu diperiksa ke peladen
        // saat barisnya tampil, tidak peduli bendera pemeriksaan
        // satu-kali halaman ini sudah terpakai atau belum. Tanpa ini,
        // alamat hasil pulihkan pada jalur "masuk biasa lalu pulihkan"
        // tidak pernah diperiksa dan tampil abu seperti mati, padahal
        // di peladen hidup. Alamat yang statusnya sudah dikenal tetap
        // hanya disegarkan saat periksaServer menyala, seperti semula.
        if (periksaServer || cached == null) {
            periksaStatus(local, b);
        }
        return row;
    }

    /** Warna & kedudukan knob pil status. */
    private void gayaPil(BarisAlamat b) {
        if (b == null || b.pil == null) return;
        GradientDrawable latar = new GradientDrawable();
        latar.setCornerRadius(dp(11));
        if (!b.tahuStatus) {
            // Belum diketahui: pil KOSONG berbingkai dengan knob di
            // tengah. Sengaja dibuat beda jauh dari pil mati (abu padat,
            // knob putih di kiri) supaya status yang belum diperiksa
            // tidak terbaca sebagai "mati".
            latar.setColor(C_PERMUKAAN);
            latar.setStroke(dp(1), C_GARIS);
        } else if (b.aktif) {
            latar.setColor(C_HIJAU_PIL);
        } else {
            latar.setColor(Color.rgb(140, 140, 140));
        }
        b.pil.setBackground(latar);
        GradientDrawable knob = new GradientDrawable();
        knob.setShape(GradientDrawable.OVAL);
        knob.setColor(b.tahuStatus ? Color.WHITE : C_PUDAR);
        b.pilKnob.setBackground(knob);
        FrameLayout.LayoutParams klp = (FrameLayout.LayoutParams) b.pilKnob.getLayoutParams();
        klp.leftMargin = !b.tahuStatus ? dp(11) : (b.aktif ? dp(19) : dp(3));
        b.pilKnob.setLayoutParams(klp);
        b.pil.setAlpha(b.tahuStatus ? 1f : 0.55f);
    }

    /** Baris kecil di bawah alamat: jam + tanggal dibuat, lalu catatan. */
    private void segarkanSub(BarisAlamat b) {
        if (b == null || b.statusTv == null) return;
        StringBuilder sb = new StringBuilder();
        Long w = loadTime(b.local);
        if (w != null) sb.append("◷ ").append(formatWaktu(w));
        String catatan = loadNote(b.local);
        if (!catatan.isEmpty()) {
            if (sb.length() > 0) sb.append(" • ");
            sb.append(catatan);
        }
        if (b.alamatUtama) {
            if (sb.length() > 0) sb.append(" • ");
            sb.append(t("alamat utama", "main address"));
        }
        if (sb.length() == 0) sb.append(t("Waktu buat tidak tercatat", "Creation time not recorded"));
        b.statusTv.setText(sb.toString());
    }

    /** Ketukan pil: hidupkan / matikan alamat ini di server. */
    private void toggleDaya(final BarisAlamat b) {
        if (b == null) return;
        if (!b.tahuStatus) {
            periksaStatus(b.local, b);
            return;
        }
        final boolean target = !b.aktif;
        if (!target && b.alamatUtama) {
            toast(t("Alamat utama kamu tidak bisa dimatikan dari Qwacky.",
                    "Your main address cannot be turned off from Qwacky."));
            return;
        }
        final String local = b.local;
        sedangDiubah.add(local);
        bg.execute(() -> {
            try {
                boolean hasil = denganTokenApi(at -> ApiClient.setAddressStatus(at, local, target));
                ui.post(() -> {
                    sedangDiubah.remove(local);
                    saveActiveCache(local, hasil);
                    if (barisMap.get(local) == b) terapkanStatus(b, hasil);
                    segarkanAngkaRingkasan();
                });
            } catch (Exception e) {
                ui.post(() -> {
                    sedangDiubah.remove(local);
                    if (sesiMati(e)) {
                        if (token != null) sesiBerakhir();
                    } else {
                        if (barisMap.get(local) == b) terapkanStatus(b, b.aktif);
                        toast(pesanEror(e));
                    }
                });
            }
        });
    }

    /** Menu titik tiga satu alamat: Salin / Catatan / Label / Hapus. */
    private void menuAlamat(final BarisAlamat b, final String display, View jangkar) {
        PopupMenu menu = new PopupMenu(this, jangkar);
        menu.getMenu().add(0, 1, 0, t("Salin", "Copy"));
        menu.getMenu().add(0, 2, 0, t("Catatan", "Note"));
        menu.getMenu().add(0, 3, 0, t("Label", "Labels"));
        if (!b.alamatUtama) menu.getMenu().add(0, 4, 0, t("Hapus", "Delete"));
        menu.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1:
                    copy(display);
                    return true;
                case 2:
                    tampilkanDialogCatatan(b.local, display);
                    return true;
                case 3:
                    tampilkanDialogLabel(b.local, display);
                    return true;
                case 4:
                    tampilkanDialogBuang(b.local, display);
                    return true;
                default:
                    return false;
            }
        });
        menu.show();
    }

    private View denganJarak(View v) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(8), 0, 0, 0);
        v.setLayoutParams(lp);
        return v;
    }

    /** Gambar ulang daftar di halaman yang sedang aktif (Beranda/Alias). */
    private void segarkanDaftarSaatIni() {
        if (halaman == HAL_TAB && tabAktif == TAB_ALIAS) {
            tampilkanDaftarAlias(false);
        } else if (halaman == HAL_TAB && tabAktif == TAB_BERANDA) {
            renderBeranda(false);
        }
    }

    // ---------- dialog catatan & label ----------

    private void tampilkanDialogCatatan(final String local, final String display) {
        final EditText input = buatInput(t("Tulis catatan, mis. untuk belanja online",
                "Write a note, e.g. for online shopping"));
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(2);
        String lama = loadNote(local);
        input.setText(lama);
        input.setSelection(lama.length());
        int pad = dp(16);
        input.setPadding(pad, dp(10), pad, dp(10));

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(t("Catatan untuk ", "Note for ") + display)
                .setView(input)
                .setNegativeButton(t("Batal", "Cancel"), null)
                .setPositiveButton(t("Simpan", "Save"), (d, w) -> {
                    saveNote(local, input.getText().toString());
                    segarkanDaftarSaatIni();
                    toast(t("Catatan disimpan.", "Note saved."));
                });
        if (!lama.isEmpty()) {
            builder.setNeutralButton(t("Hapus", "Delete"), (d, w) -> {
                saveNote(local, "");
                segarkanDaftarSaatIni();
                toast(t("Catatan dihapus.", "Note deleted."));
            });
        }
        builder.show();
    }

    private void tampilkanDialogLabel(final String local, final String display) {
        final EditText input = buatInput(t("Contoh: belanja, kerja, game", "Example: shopping, work, games"));
        List<String> lama = loadTags(local);
        String awal = "";
        for (int i = 0; i < lama.size(); i++) {
            if (i > 0) awal += ", ";
            awal += lama.get(i);
        }
        input.setText(awal);
        input.setSelection(awal.length());
        int pad = dp(16);
        input.setPadding(pad, dp(10), pad, dp(10));

        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        isi.addView(input);
        TextView petunjuk = tvLembut(t("Tulis label dipisahkan koma; kosongkan untuk menghapus semua label.",
                "Separate labels with commas; leave empty to remove all labels."), 13);
        petunjuk.setPadding(pad, dp(8), pad, 0);
        isi.addView(petunjuk);

        new AlertDialog.Builder(this)
                .setTitle(t("Label untuk ", "Labels for ") + display)
                .setView(isi)
                .setNegativeButton(t("Batal", "Cancel"), null)
                .setPositiveButton(t("Simpan", "Save"), (d, w) -> {
                    LinkedHashSet<String> hasil = new LinkedHashSet<>();
                    for (String bagian : input.getText().toString().split(",")) {
                        String t = bagian.trim();
                        if (t.isEmpty()) continue;
                        boolean sudah = false;
                        for (String ada : hasil) {
                            if (ada.equalsIgnoreCase(t)) { sudah = true; break; }
                        }
                        if (!sudah) hasil.add(t);
                    }
                    saveTags(local, new ArrayList<>(hasil));
                    if (halaman == HAL_TAB && tabAktif == TAB_ALIAS) {
                        renderAlias(false);
                    } else {
                        segarkanDaftarSaatIni();
                    }
                    toast(t("Label disimpan.", "Labels saved."));
                })
                .show();
    }

    // ---------- halaman Alias ----------

    private void renderAlias(boolean periksaServer) {
        kosongkanKonten();
        pangkasSampah();
        hitungSemuaAlamat();
        modePilih = false;
        pilihan.clear();

        // Kepala halaman: judul + ikon urutan + ikon sampah. Saat cara
        // pilih aktif, kepala diganti bilah pilihan (X, "N dipilih",
        // pilih semua, sampah).
        bilahPilih = new LinearLayout(this);
        bilahPilih.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        wadahKonten.addView(bilahPilih);
        segarkanBilahPilih();

        // Pencarian membulat + keping label: disembunyikan saat cara
        // pilih aktif.
        wadahKendaliAlias = new LinearLayout(this);
        wadahKendaliAlias.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.setMargins(0, dp(10), 0, 0);
        wadahKendaliAlias.setLayoutParams(wlp);
        LinearLayout barisCari = new LinearLayout(this);
        barisCari.setOrientation(LinearLayout.HORIZONTAL);
        barisCari.setGravity(Gravity.CENTER_VERTICAL);
        barisCari.setBackground(latarBulat(C_PERMUKAAN, 22, false));
        barisCari.setPadding(dp(14), 0, dp(6), 0);
        barisCari.addView(ikonView(R.drawable.ic_search, 18, C_LEMBUT));
        EditText cariAliasInput = new EditText(this);
        cariAliasInput.setHint(t("Cari alamat, catatan, atau label", "Search addresses, notes, or labels"));
        cariAliasInput.setSingleLine(true);
        cariAliasInput.setTextSize(15);
        cariAliasInput.setTextColor(C_TEKS);
        cariAliasInput.setHintTextColor(C_PUDAR);
        cariAliasInput.setBackgroundColor(Color.TRANSPARENT);
        cariAliasInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        cariAliasInput.setText(kataCari);
        cariAliasInput.setSelection(kataCari.length());
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        clp.setMargins(dp(8), 0, 0, 0);
        cariAliasInput.setLayoutParams(clp);
        cariAliasInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                kataCari = s.toString();
                tampilkanDaftarAlias(false);
            }
        });
        barisCari.addView(cariAliasInput);
        wadahKendaliAlias.addView(barisCari);

        // Tombol urutan.
        LinearLayout barisUrut = new LinearLayout(this);
        barisUrut.setOrientation(LinearLayout.HORIZONTAL);
        barisUrut.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ulp.setMargins(0, dp(10), 0, 0);
        barisUrut.setLayoutParams(ulp);
        barisUrut.addView(tvLembut(t("Urutan:", "Sort:"), 13));
        String[] namaUrut = {t("Terbaru", "Newest"), t("Terlama", "Oldest"), t("Abjad", "A–Z")};
        for (int i = 0; i < namaUrut.length; i++) {
            final int idx = i;
            TextView k = keping(namaUrut[i], urutan == idx);
            k.setTextSize(12);
            k.setPadding(dp(12), dp(6), dp(12), dp(6));
            k.setOnClickListener(v -> {
                urutan = idx;
                renderAlias(false);
            });
            barisUrut.addView(denganJarak(k));
        }
        wadahKendaliAlias.addView(barisUrut);

        // Keping saringan label (bisa digeser menyamping).
        LinkedHashSet<String> semuaLabel = new LinkedHashSet<>();
        for (String a : semuaAlamat) semuaLabel.addAll(loadTags(localPartOf(a)));
        if (!semuaLabel.isEmpty()) {
            HorizontalScrollView gulirLabel = new HorizontalScrollView(this);
            gulirLabel.setHorizontalScrollBarEnabled(false);
            LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            glp.setMargins(0, dp(10), 0, 0);
            gulirLabel.setLayoutParams(glp);
            LinearLayout barisLabel = new LinearLayout(this);
            barisLabel.setOrientation(LinearLayout.HORIZONTAL);
            TextView semua = keping(t("Semua label", "All labels"), labelAktif == null);
            semua.setTextSize(12);
            semua.setPadding(dp(12), dp(6), dp(12), dp(6));
            semua.setOnClickListener(v -> {
                labelAktif = null;
                renderAlias(false);
            });
            barisLabel.addView(semua);
            for (final String t : semuaLabel) {
                TextView k = keping(t, t.equals(labelAktif));
                k.setTextSize(12);
                k.setPadding(dp(12), dp(6), dp(12), dp(6));
                k.setOnClickListener(v -> {
                    labelAktif = t;
                    renderAlias(false);
                });
                barisLabel.addView(denganJarak(k));
            }
            gulirLabel.addView(barisLabel);
            wadahKendaliAlias.addView(gulirLabel);
        }
        wadahKonten.addView(wadahKendaliAlias);

        wadahDaftar = new LinearLayout(this);
        wadahDaftar.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.setMargins(0, dp(10), 0, 0);
        wadahDaftar.setLayoutParams(dlp);
        wadahKonten.addView(wadahDaftar);

        if (periksaServer) sudahPeriksaAlias = true;
        tampilkanDaftarAlias(periksaServer);
    }

    /** Kepala halaman Alias / bilah cara pilih. */
    private void segarkanBilahPilih() {
        if (bilahPilih == null) return;
        bilahPilih.removeAllViews();
        if (modePilih) {
            bilahPilih.setOrientation(LinearLayout.HORIZONTAL);
            bilahPilih.setGravity(Gravity.CENTER_VERTICAL);
            ImageView tutup = ikonTombolView(R.drawable.ic_close, v -> {
                modePilih = false;
                pilihan.clear();
                segarkanBilahPilih();
                tampilkanDaftarAlias(false);
            });
            tutup.setColorFilter(C_TEKS);
            bilahPilih.addView(tutup);
            TextView n = tv(pilihan.size() + t(" dipilih", " selected"), 18);
            n.setTypeface(null, Typeface.BOLD);
            n.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            bilahPilih.addView(n);
            ImageView semua = ikonTombolView(R.drawable.ic_select_all, v -> {
                List<String> tampil = saringAlias();
                if (pilihan.size() >= tampil.size()) {
                    pilihan.clear();
                } else {
                    for (String a : tampil) pilihan.add(localPartOf(a));
                }
                segarkanBilahPilih();
                tampilkanDaftarAlias(false);
            });
            semua.setColorFilter(C_TEKS);
            semua.setContentDescription(t("Pilih semua", "Select all"));
            bilahPilih.addView(semua);
            ImageView buang = ikonTombolView(R.drawable.ic_trash, v -> dialogBuangMassal());
            buang.setColorFilter(C_TEKS);
            buang.setContentDescription(t("Buang yang dipilih ke tempat sampah", "Move selected to trash"));
            bilahPilih.addView(buang);
        } else {
            bilahPilih.setOrientation(LinearLayout.HORIZONTAL);
            bilahPilih.setGravity(Gravity.CENTER_VERTICAL);
            TextView judul = tv("Alias", 22);
            judul.setTypeface(null, Typeface.BOLD);
            judul.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            bilahPilih.addView(judul);
            ImageView urut = ikonTombolView(R.drawable.ic_sort, v -> menuUrutan(v));
            urut.setColorFilter(C_TEKS);
            urut.setContentDescription(t("Urutan daftar", "Sort order"));
            bilahPilih.addView(urut);
            ImageView sampah = ikonTombolView(R.drawable.ic_trash,
                    v -> bukaHalaman(HAL_SAMPAH));
            sampah.setColorFilter(C_TEKS);
            sampah.setContentDescription(t("Tempat sampah", "Trash"));
            bilahPilih.addView(sampah);
        }
        if (wadahKendaliAlias != null) {
            wadahKendaliAlias.setVisibility(modePilih ? View.GONE : View.VISIBLE);
        }
    }

    private void menuUrutan(View jangkar) {
        PopupMenu menu = new PopupMenu(this, jangkar);
        menu.getMenu().add(0, 0, 0, t("Terbaru", "Newest"));
        menu.getMenu().add(0, 1, 0, t("Terlama", "Oldest"));
        menu.getMenu().add(0, 2, 0, t("Abjad", "A–Z"));
        menu.setOnMenuItemClickListener(item -> {
            urutan = item.getItemId();
            renderAlias(false);
            return true;
        });
        menu.show();
    }

    /** Daftar alamat setelah disaring pencarian + label, lalu diurutkan. */
    private List<String> saringAlias() {
        List<String> hasil = new ArrayList<>();
        String q = kataCari.trim().toLowerCase();
        for (String raw : semuaAlamat) {
            String local = localPartOf(raw);
            if (labelAktif != null) {
                boolean cocok = false;
                for (String t : loadTags(local)) {
                    if (t.equalsIgnoreCase(labelAktif)) { cocok = true; break; }
                }
                if (!cocok) continue;
            }
            if (!q.isEmpty()) {
                boolean cocok = displayOf(raw).toLowerCase().contains(q)
                        || loadNote(local).toLowerCase().contains(q);
                if (!cocok) {
                    for (String t : loadTags(local)) {
                        if (t.toLowerCase().contains(q)) { cocok = true; break; }
                    }
                }
                if (!cocok) continue;
            }
            hasil.add(raw);
        }
        if (urutan == 2) {
            Collections.sort(hasil, (a, b) ->
                    displayOf(a).compareToIgnoreCase(displayOf(b)));
        } else {
            Collections.sort(hasil, (a, b) -> {
                Long ta = loadTime(localPartOf(a));
                Long tb = loadTime(localPartOf(b));
                long va = ta == null ? Long.MIN_VALUE : ta;
                long vb = tb == null ? Long.MIN_VALUE : tb;
                return urutan == 0 ? Long.compare(vb, va) : Long.compare(va, vb);
            });
        }
        return hasil;
    }

    /**
     * Catat satu kali halaman Alias dibuka. Petunjuk pemakaian yang
     * berulang di halaman ini ("tekan lama untuk memilih beberapa")
     * hanya ditampilkan pada 3 kali pertama halaman dibuka; sesudah
     * itu pengguna sudah hafal dan petunjuknya tidak ditampilkan lagi.
     * Hitungan disimpan di pengaturan lokal (kunci K_PETUNJUK_ALIAS).
     */
    private void catatBukaAlias() {
        int dilihat = prefs.getInt(K_PETUNJUK_ALIAS, 0);
        if (dilihat < 4) {
            prefs.edit().putInt(K_PETUNJUK_ALIAS, dilihat + 1).apply();
        }
    }

    /** Masih dalam 3 kali pertama halaman Alias dibuka? */
    private boolean petunjukAliasTampil() {
        return prefs.getInt(K_PETUNJUK_ALIAS, 0) <= 3;
    }

    private void tampilkanDaftarAlias(boolean periksaServer) {
        if (wadahDaftar == null) return;
        wadahDaftar.removeAllViews();
        barisMap.clear();
        List<String> hasil = saringAlias();
        if (hasil.isEmpty()) {
            if (semuaAlamat.isEmpty()) {
                wadahDaftar.addView(keadaanKosong(R.drawable.ic_envelope,
                        t("Belum ada alamat", "No addresses yet"),
                        t("Buat alamat pertamamu dari halaman Beranda.",
                          "Create your first address from the Home page.")));
            } else {
                wadahDaftar.addView(keadaanKosong(R.drawable.ic_search,
                        t("Tidak ketemu", "Not found"),
                        t("Tidak ada alamat yang cocok dengan pencarian atau label ini.",
                          "No addresses match this search or label.")));
            }
            return;
        }
        TextView info = tvLembut(hasil.size() + t(" alamat", " addresses")
                + (modePilih ? t(" — ketuk untuk memilih", " — tap to select")
                             : (petunjukAliasTampil()
                                ? t(" — tekan lama untuk memilih beberapa", " — long-press to select several")
                                : "")), 12);
        wadahDaftar.addView(info);
        for (int i = 0; i < hasil.size(); i++) {
            // Nomor urut mengikuti urutan yang SEDANG tampil (sesudah
            // pengurutan + saringan aktif); nomor 1 = baris paling atas.
            wadahDaftar.addView(buatBarisAlamat(hasil.get(i), periksaServer, true, i + 1));
        }
    }

    private void ubahPilihan(String local) {
        if (pilihan.contains(local)) {
            pilihan.remove(local);
        } else {
            pilihan.add(local);
        }
        segarkanBilahPilih();
        tampilkanDaftarAlias(false);
    }

    // ---------- buang ke sampah ----------

    private void tampilkanDialogBuang(final String local, final String display) {
        boolean serverDikenal = serverDikenal(local);
        String judul = t("Buang alamat ini?", "Delete this address?");
        String pesan;
        if (serverDikenal) {
            pesan = t("Alamat ini akan dimatikan dulu di DuckDuckGo, lalu dipindah ke "
                    + "tempat sampah di HP ini selama 30 hari. Selama itu alamat masih "
                    + "bisa dipulihkan.",
                    "This address will first be turned off at DuckDuckGo, then moved to "
                    + "the trash on this phone for 30 days. During that time it can "
                    + "still be restored.");
        } else {
            pesan = t("Alamat ini hanya tercatat di HP ini, jadi langsung dipindah ke "
                    + "tempat sampah selama 30 hari. Selama itu alamat masih bisa dipulihkan.",
                    "This address is only recorded on this phone, so it will be moved "
                    + "straight to the trash for 30 days. During that time it can still "
                    + "be restored.");
        }
        new AlertDialog.Builder(this)
                .setTitle(judul)
                .setMessage(display + "\n\n" + pesan)
                .setNegativeButton(t("Batal", "Cancel"), null)
                .setPositiveButton(t("Buang ke sampah", "Move to trash"), (d, w) -> buangKeSampah(local, display, serverDikenal))
                .show();
    }

    /** Apakah alamat ini ada di daftar server terakhir dari dashboard. */
    private boolean serverDikenal(String local) {
        for (String s : loadList(pk(B_DASH))) {
            if (localPartOf(s).equals(local)) return true;
        }
        return false;
    }

    private void buangKeSampah(final String local, final String display, boolean serverDikenal) {
        if (!serverDikenal) {
            pindahKeSampah(local);
            hitungSemuaAlamat();
            segarkanDaftarSaatIni();
            toast(display + t(" dipindah ke tempat sampah.", " moved to trash."));
            return;
        }
        bg.execute(() -> {
            try {
                denganTokenApi(at -> ApiClient.setAddressStatus(at, local, false));
                ui.post(() -> {
                    saveActiveCache(local, false);
                    pindahKeSampah(local);
                    hitungSemuaAlamat();
                    segarkanDaftarSaatIni();
                    toast(display + t(" dimatikan dan dipindah ke tempat sampah.",
                            " turned off and moved to trash."));
                });
            } catch (Exception e) {
                ui.post(() -> {
                    if (sesiMati(e)) {
                        if (token != null) sesiBerakhir();
                    } else {
                        toast(pesanEror(e));
                    }
                });
            }
        });
    }

    private void dialogBuangMassal() {
        if (pilihan.isEmpty()) {
            toast(t("Belum ada alamat yang dipilih.", "No addresses selected yet."));
            return;
        }
        final List<String> target = new ArrayList<>(pilihan);
        new AlertDialog.Builder(this)
                .setTitle(t("Buang ", "Delete ") + target.size() + t(" alamat?", " addresses?"))
                .setMessage(t("Alamat yang dipilih akan dimatikan (yang dikenal server) lalu "
                        + "dipindah ke tempat sampah selama 30 hari. Selama itu masih bisa dipulihkan.",
                        "The selected addresses will be turned off (those known to the server) and "
                        + "moved to the trash for 30 days. During that time they can still be restored."))
                .setNegativeButton(t("Batal", "Cancel"), null)
                .setPositiveButton(t("Buang ke sampah", "Move to trash"), (d, w) -> {
                    modePilih = false;
                    pilihan.clear();
                    buangMassal(target, 0);
                })
                .show();
    }

    private void buangMassal(final List<String> target, final int idx) {
        if (idx >= target.size()) {
            hitungSemuaAlamat();
            if (halaman == HAL_TAB && tabAktif == TAB_ALIAS) {
                segarkanBilahPilih();
                tampilkanDaftarAlias(false);
            } else {
                segarkanDaftarSaatIni();
            }
            toast(target.size() + t(" alamat dipindah ke tempat sampah.", " addresses moved to trash."));
            return;
        }
        final String local = target.get(idx);
        if (!serverDikenal(local)) {
            pindahKeSampah(local);
            buangMassal(target, idx + 1);
            return;
        }
        bg.execute(() -> {
            try {
                denganTokenApi(at -> ApiClient.setAddressStatus(at, local, false));
                ui.post(() -> {
                    saveActiveCache(local, false);
                    pindahKeSampah(local);
                    buangMassal(target, idx + 1);
                });
            } catch (Exception e) {
                ui.post(() -> {
                    if (sesiMati(e)) {
                        if (token != null) sesiBerakhir();
                    } else {
                        toast(pesanEror(e));
                        buangMassal(target, idx + 1);
                    }
                });
            }
        });
    }

    // ---------- halaman Sampah ----------

    /** Pindahkan satu alamat ke tempat sampah (catat waktu buangnya). */
    private void pindahKeSampah(String local) {
        JSONObject sampah = loadTrashFor(username);
        try {
            sampah.put(local, System.currentTimeMillis());
        } catch (Exception ignored) { }
        saveMap(pk(B_TRASH), sampah);
    }

    /** Hapus otomatis entri sampah yang sudah lewat 30 hari. */
    private void pangkasSampah() {
        if (username == null) return;
        JSONObject sampah = loadTrashFor(username);
        long batas = System.currentTimeMillis() - SAMPAH_TTL_MS;
        List<String> hapus = new ArrayList<>();
        Iterator<String> kunci = sampah.keys();
        while (kunci.hasNext()) {
            String local = kunci.next();
            if (sampah.optLong(local, 0) < batas) hapus.add(local);
        }
        if (!hapus.isEmpty()) {
            for (String local : hapus) {
                sampah.remove(local);
                catatTerhapusSelamanya(username, local);
                bersihkanDataAlamat(local);
            }
            saveMap(pk(B_TRASH), sampah);
        }
    }

    /** Hapus satu alamat selamanya (data lokalnya dibersihkan). */
    private void hapusSelamanya(final String local, final String display) {
        new AlertDialog.Builder(this)
                .setTitle(t("Hapus selamanya?", "Delete forever?"))
                .setMessage(display + "\n\n" + t("Alamat ini dihapus dari HP ini dan tidak bisa "
                        + "dipulihkan lagi. Catatan dan labelnya ikut hilang.\n\n"
                        + "Di DuckDuckGo, alamat yang sudah dimatikan tetap tercatat "
                        + "di sana dan tidak bisa dihapus dari aplikasi ini.",
                        "This address will be deleted from this phone and cannot "
                        + "be restored. Its notes and labels go with it.\n\n"
                        + "At DuckDuckGo, a turned-off address stays recorded "
                        + "there and cannot be deleted from this app."))
                .setNegativeButton(t("Batal", "Cancel"), null)
                .setPositiveButton(t("Hapus selamanya", "Delete forever"), (d, w) -> {
                    boolean dikenal = serverDikenal(local);
                    Boolean aktif = loadActiveCache(local);
                    JSONObject sampah = loadTrashFor(username);
                    sampah.remove(local);
                    saveMap(pk(B_TRASH), sampah);
                    catatTerhapusSelamanya(username, local);
                    bersihkanDataAlamat(local);
                    // Bila alamat ini masih aktif di peladen, matikan
                    // sebisanya supaya tidak tertinggal aktif tanpa
                    // pemilik. Penghapusan lokalnya sendiri langsung
                    // berlaku dan tidak menunggu jaringan.
                    if (dikenal && !Boolean.FALSE.equals(aktif)) {
                        matikanDiServerSebisanya(local);
                    }
                    hitungSemuaAlamat();
                    renderSampah();
                    toast(display + t(" dihapus selamanya dari HP ini.", " deleted forever from this phone."));
                })
                .show();
    }

    /** Bersihkan catatan/label/waktu/status/sumber satu alamat lokal. */
    private void bersihkanDataAlamat(String local) {
        mapPutFor(username, B_NOTES, local, null);
        mapPutFor(username, B_TAGS, local, null);
        mapPutFor(username, B_TIME, local, null);
        mapPutFor(username, B_ACTIVE, local, null);
        mapPutFor(username, B_SOURCE, local, null);
    }

    private void renderSampah() {
        kosongkanKonten();
        pangkasSampah();
        final JSONObject sampah = loadTrashFor(username);
        final List<String> kunciSampah = new ArrayList<>();
        Iterator<String> it = sampah.keys();
        while (it.hasNext()) kunciSampah.add(it.next());

        LinearLayout kepala = new LinearLayout(this);
        kepala.setOrientation(LinearLayout.HORIZONTAL);
        kepala.setGravity(Gravity.CENTER_VERTICAL);
        ImageView kembali = ikonTombolView(R.drawable.ic_back, v -> kembaliKeTab());
        kembali.setColorFilter(C_TEKS);
        kepala.addView(kembali);
        TextView judul = tv(t("Sampah", "Trash"), 22);
        judul.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams jlp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        jlp.setMargins(dp(4), 0, 0, 0);
        judul.setLayoutParams(jlp);
        kepala.addView(judul);
        if (!kunciSampah.isEmpty()) {
            Button kosongkan = smallBtn(t("Kosongkan", "Empty"));
            kosongkan.setTextColor(C_MERAH);
            kosongkan.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle(t("Kosongkan tempat sampah?", "Empty the trash?"))
                    .setMessage(t("Semua alamat di tempat sampah dihapus selamanya dari HP ini "
                            + "dan tidak bisa dipulihkan lagi.",
                            "All addresses in the trash will be deleted forever from this phone "
                            + "and cannot be restored."))
                    .setNegativeButton(t("Batal", "Cancel"), null)
                    .setPositiveButton(t("Kosongkan", "Empty"), (d, w) -> {
                        List<String> perluDimatikan = new ArrayList<>();
                        for (String local : kunciSampah) {
                            if (serverDikenal(local)
                                    && !Boolean.FALSE.equals(loadActiveCache(local))) {
                                perluDimatikan.add(local);
                            }
                            catatTerhapusSelamanya(username, local);
                            bersihkanDataAlamat(local);
                        }
                        saveMap(pk(B_TRASH), new JSONObject());
                        for (String local : perluDimatikan) {
                            matikanDiServerSebisanya(local);
                        }
                        hitungSemuaAlamat();
                        renderSampah();
                        toast(t("Tempat sampah dikosongkan.", "Trash emptied."));
                    })
                    .show());
            kepala.addView(kosongkan);
        }
        wadahKonten.addView(kepala);

        TextView penjelasan = tvLembut(t("Disimpan 30 hari lalu dihapus selamanya; selama itu bisa dipulihkan.",
                "Kept for 30 days, then deleted forever; restorable until then."), 13);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.setMargins(0, dp(6), 0, dp(8));
        penjelasan.setLayoutParams(plp);
        wadahKonten.addView(penjelasan);

        if (kunciSampah.isEmpty()) {
            wadahKonten.addView(keadaanKosong(R.drawable.ic_trash,
                    t("Tempat sampah kosong", "Trash is empty"),
                    t("Alamat yang kamu buang akan muncul di sini selama 30 hari.",
                      "Addresses you delete will appear here for 30 days.")));
            return;
        }
        Collections.sort(kunciSampah, (a, b) ->
                Long.compare(sampah.optLong(b, 0), sampah.optLong(a, 0)));
        long sekarang = System.currentTimeMillis();
        for (final String local : kunciSampah) {
            final long dibuang = sampah.optLong(local, 0);
            final String display = local + "@duck.com";
            long sisaMs = dibuang + SAMPAH_TTL_MS - sekarang;
            long sisaHari = Math.max(0, (sisaMs + 24L * 3600 * 1000 - 1) / (24L * 3600 * 1000));

            LinearLayout kartu = kartu();
            LinearLayout barisAtas = new LinearLayout(this);
            barisAtas.setOrientation(LinearLayout.HORIZONTAL);
            barisAtas.setGravity(Gravity.CENTER_VERTICAL);
            barisAtas.addView(ikonView(R.drawable.ic_envelope, 22, C_AKSEN));
            TextView addr = tv(display, 15);
            addr.setTypeface(null, Typeface.BOLD);
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            alp.setMargins(dp(10), 0, 0, 0);
            addr.setLayoutParams(alp);
            barisAtas.addView(addr);
            ImageView hapus = ikonTombolView(R.drawable.ic_trash,
                    v -> hapusSelamanya(local, display));
            hapus.setColorFilter(C_MERAH);
            hapus.setContentDescription(t("Hapus selamanya", "Delete forever"));
            barisAtas.addView(hapus);
            kartu.addView(barisAtas);

            String teksSisa = inggris
                    ? sisaHari + (sisaHari == 1 ? " day left" : " days left")
                    : "Sisa " + sisaHari + " hari";
            TextView info = tv(t("Dibuang ", "Deleted ") + formatTanggal(dibuang)
                    + " • " + teksSisa, 13);
            if (sisaHari <= 7) {
                info.setTextColor(C_MERAH);
            } else {
                info.setTextColor(C_LEMBUT);
            }
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ilp.setMargins(dp(32), dp(4), 0, 0);
            info.setLayoutParams(ilp);
            kartu.addView(info);

            Button pulih = smallBtn(t("Pulihkan", "Restore"));
            LinearLayout.LayoutParams blp2 = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp2.setMargins(dp(32), dp(8), 0, 0);
            pulih.setLayoutParams(blp2);
            pulih.setOnClickListener(v -> pulihkanDariSampah(local, display));
            kartu.addView(pulih);
            wadahKonten.addView(kartu);
        }
    }

    private void pulihkanDariSampah(final String local, final String display) {
        JSONObject sampah = loadTrashFor(username);
        sampah.remove(local);
        saveMap(pk(B_TRASH), sampah);
        List<String> hidden = loadList(pk(B_HIDDEN));
        hidden.remove(local);
        saveList(pk(B_HIDDEN), hidden);
        // Pemulihan adalah kemauan pengguna sendiri: keluarkan juga
        // dari daftar ingatan terhapus, untuk berjaga-jaga.
        List<String> terhapus = loadList(pk(B_DELETED));
        if (terhapus.remove(local)) saveList(pk(B_DELETED), terhapus);
        hitungSemuaAlamat();
        renderSampah();
        toast(display + t(" dipulihkan ke daftar alamat.", " restored to the address list."));
    }

    // ---------- halaman Kirim ----------

    private void renderKirim() {
        kosongkanKonten();

        LinearLayout kartu = kartu();
        LinearLayout kepala = new LinearLayout(this);
        kepala.setOrientation(LinearLayout.HORIZONTAL);
        kepala.setGravity(Gravity.CENTER_VERTICAL);
        kepala.addView(ikonView(R.drawable.ic_send, 20, C_AKSEN));
        TextView jt = tv(t("Kirim Email dari Alamat Samaran", "Send Email from an Alias"), 16);
        jt.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams jlp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        jlp.setMargins(dp(8), 0, 0, 0);
        jt.setLayoutParams(jlp);
        kepala.addView(jt);
        TextView cara = keping(caraPakaiTerbuka ? t("Cara pakai ▴", "How to ▴")
                : t("Cara pakai ▾", "How to ▾"),
                caraPakaiTerbuka);
        cara.setTextSize(12);
        cara.setPadding(dp(12), dp(6), dp(12), dp(6));
        cara.setOnClickListener(v -> {
            caraPakaiTerbuka = !caraPakaiTerbuka;
            renderKirim();
        });
        kepala.addView(cara);
        kartu.addView(kepala);

        if (caraPakaiTerbuka) {
            TextView isi = tv(t("1. Pilih alamat pengirim di isian \"Dari:\".\n"
                    + "2. Isi email orang yang mau kamu kirimi.\n"
                    + "3. Ketuk \"Buat Alamat Kirim\", lalu ketuk \"Tulis Email\".\n"
                    + "4. Tulis dan kirim emailmu dari aplikasi email biasa.\n\n"
                    + "Penerima melihat emailmu seolah dari alamat samaran, dan balasan "
                    + "mereka diteruskan DuckDuckGo ke email aslimu. Alamat aslimu tetap tersembunyi.",
                    "1. Choose the sending address in the \"From:\" field.\n"
                    + "2. Enter the email of the person you want to write to.\n"
                    + "3. Tap \"Create Send Address\", then tap \"Write Email\".\n"
                    + "4. Write and send your email from your usual email app.\n\n"
                    + "The recipient sees your email as if it came from the alias, and their "
                    + "replies are forwarded by DuckDuckGo to your real email. Your real address stays hidden."), 14);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ilp.setMargins(0, dp(10), 0, 0);
            isi.setLayoutParams(ilp);
            kartu.addView(isi);
        }

        TextView lblDari = tv(t("Dari:", "From:"), 14);
        lblDari.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams ldlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ldlp.setMargins(0, dp(14), 0, dp(4));
        lblDari.setLayoutParams(ldlp);
        kartu.addView(lblDari);

        // Pilihan pengirim: alamat utama + semua alamat lain akun aktif.
        final List<String> pilihanDari = new ArrayList<>();
        pilihanDari.add(username + "@duck.com");
        for (String a : daftarAlamatAkun(username)) {
            String d = displayOf(a);
            if (!d.equals(username + "@duck.com")) pilihanDari.add(d);
        }
        String dariAwal = pengirimLocal == null
                ? username + "@duck.com" : pengirimLocal + "@duck.com";
        if (!pilihanDari.contains(dariAwal)) {
            pengirimLocal = null;
            dariAwal = pilihanDari.get(0);
        }
        LinearLayout barisDari = new LinearLayout(this);
        barisDari.setOrientation(LinearLayout.HORIZONTAL);
        barisDari.setGravity(Gravity.CENTER_VERTICAL);
        barisDari.setBackground(latarBulat(C_PERMUKAAN, 14, false));
        barisDari.setPadding(dp(14), dp(12), dp(10), dp(12));
        barisDari.setClickable(true);
        final TextView dariTv = tv(dariAwal, 15);
        dariTv.setTypeface(null, Typeface.BOLD);
        dariTv.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        barisDari.addView(dariTv);
        TextView panah = tv("▾", 16);
        panah.setTextColor(C_LEMBUT);
        barisDari.addView(panah);
        barisDari.setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(this, v);
            for (int i = 0; i < pilihanDari.size(); i++) {
                menu.getMenu().add(0, i, 0, pilihanDari.get(i));
            }
            menu.setOnMenuItemClickListener(item -> {
                String dipilih = pilihanDari.get(item.getItemId());
                pengirimLocal = dipilih.equals(username + "@duck.com")
                        ? null : localPartOf(dipilih);
                dariTv.setText(dipilih);
                return true;
            });
            menu.show();
        });
        kartu.addView(barisDari);

        TextView lblKe = tv(t("Kirim ke (email penerima):", "Send to (recipient's email):"), 14);
        lblKe.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams lklp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lklp.setMargins(0, dp(14), 0, dp(4));
        lblKe.setLayoutParams(lklp);
        kartu.addView(lblKe);
        final EditText inputTujuan = buatInput(t("contoh@email.com", "example@email.com"));
        inputTujuan.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        kartu.addView(inputTujuan);

        final Button buatBtn = btnUtama(t("Buat Alamat Kirim", "Create Send Address"));
        kartu.addView(buatBtn);

        // Kotak hasil.
        final LinearLayout kotakHasil = new LinearLayout(this);
        kotakHasil.setOrientation(LinearLayout.VERTICAL);
        kotakHasil.setBackground(latarBulat(C_PERMUKAAN, 14, false));
        kotakHasil.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams khlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        khlp.setMargins(0, dp(12), 0, 0);
        kotakHasil.setLayoutParams(khlp);
        kotakHasil.setVisibility(View.GONE);
        kartu.addView(kotakHasil);

        final TextView statusKirim = tv("", 14);
        kartu.addView(statusKirim);
        wadahKonten.addView(kartu);

        buatBtn.setOnClickListener(v -> {
            String tujuan = inputTujuan.getText().toString().trim();
            if (!tujuan.contains("@") || tujuan.contains(" ")) {
                statusKirim.setText(t("Isi dulu email penerima yang benar.",
                        "Please enter a valid recipient email first."));
                return;
            }
            final String pengirim = pengirimLocal == null
                    ? username + "@duck.com" : pengirimLocal + "@duck.com";
            String hasil = tujuan.replace("@", "_at_") + "_"
                    + localPartOf(pengirim) + "@duck.com";
            final String fHasil = hasil;
            if (riwayatAktif) {
                JSONArray lama = loadReverseFor(username);
                JSONArray gabungan = new JSONArray();
                JSONObject baru = new JSONObject();
                try {
                    baru.put("reverse_alias", fHasil);
                    baru.put("original_recipient", tujuan);
                    baru.put("sender_address", pengirim);
                    baru.put("created_at", System.currentTimeMillis());
                } catch (Exception ignored) { }
                gabungan.put(baru);
                for (int i = 0; i < lama.length(); i++) {
                    JSONObject o = lama.optJSONObject(i);
                    if (o != null) gabungan.put(o);
                }
                saveReverseFor(username, gabungan);
            }
            kotakHasil.removeAllViews();
            TextView lblHasil = tvLembut(t("Alamat kirim kamu:", "Your send address:"), 12);
            kotakHasil.addView(lblHasil);
            TextView hasilTv = tv(fHasil, 15);
            hasilTv.setTypeface(null, Typeface.BOLD);
            hasilTv.setPadding(0, dp(4), 0, dp(8));
            kotakHasil.addView(hasilTv);
            LinearLayout barisTombol = new LinearLayout(this);
            barisTombol.setOrientation(LinearLayout.HORIZONTAL);
            Button salinBtn = smallBtn(t("Salin", "Copy"));
            salinBtn.setOnClickListener(x -> copy(fHasil));
            barisTombol.addView(salinBtn);
            Button tulisBtn = smallBtn(t("Tulis Email", "Write Email"));
            tulisBtn.setTextColor(C_AKSEN_TEKS);
            tulisBtn.setOnClickListener(x -> {
                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(Uri.parse("mailto:" + fHasil));
                try {
                    startActivity(intent);
                } catch (Exception e) {
                    toast(t("Tidak ada aplikasi email di HP ini.", "There is no email app on this phone."));
                }
            });
            barisTombol.addView(denganJarak(tulisBtn));
            kotakHasil.addView(barisTombol);
            kotakHasil.setVisibility(View.VISIBLE);
            statusKirim.setText(riwayatAktif
                    ? t("Alamat kirim dibuat dan disimpan ke riwayat di bawah.",
                        "Send address created and saved to the history below.")
                    : t("Alamat kirim dibuat. Riwayat sedang mati, jadi tidak disimpan.",
                        "Send address created. History is off, so it was not saved."));
            segarkanRiwayatKirim();
        });

        // Riwayat kirim.
        LinearLayout kartuRiwayat = kartu();
        LinearLayout kepalaR = new LinearLayout(this);
        kepalaR.setOrientation(LinearLayout.HORIZONTAL);
        kepalaR.setGravity(Gravity.CENTER_VERTICAL);
        TextView jr = tv(t("Riwayat Kirim", "Send History"), 16);
        jr.setTypeface(null, Typeface.BOLD);
        jr.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        kepalaR.addView(jr);
        ImageView bersih = ikonTombolView(R.drawable.ic_trash, v -> {
            if (loadReverseFor(username).length() == 0) {
                toast(t("Riwayat kirim sudah kosong.", "Send history is already empty."));
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle(t("Bersihkan riwayat kirim?", "Clear send history?"))
                    .setMessage(t("Semua riwayat alamat kirim di HP ini dihapus. "
                            + "Alamat kirim yang sudah terlanjur dipakai tetap bekerja.",
                            "All send-address history on this phone will be deleted. "
                            + "Send addresses already in use keep working."))
                    .setNegativeButton(t("Batal", "Cancel"), null)
                    .setPositiveButton(t("Bersihkan", "Clear"), (d, w) -> {
                        saveReverseFor(username, new JSONArray());
                        segarkanRiwayatKirim();
                        toast(t("Riwayat kirim dibersihkan.", "Send history cleared."));
                    })
                    .show();
        });
        bersih.setColorFilter(C_LEMBUT);
        bersih.setContentDescription(t("Bersihkan semua riwayat kirim", "Clear all send history"));
        kepalaR.addView(bersih);
        kartuRiwayat.addView(kepalaR);
        wadahRiwayat = new LinearLayout(this);
        wadahRiwayat.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams wrlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wrlp.setMargins(0, dp(8), 0, 0);
        wadahRiwayat.setLayoutParams(wrlp);
        kartuRiwayat.addView(wadahRiwayat);
        wadahKonten.addView(kartuRiwayat);
        segarkanRiwayatKirim();
    }

    private void segarkanRiwayatKirim() {
        if (wadahRiwayat == null) return;
        wadahRiwayat.removeAllViews();
        JSONArray riwayatArr = loadReverseFor(username);
        List<JSONObject> riwayat = new ArrayList<>();
        for (int i = 0; i < riwayatArr.length(); i++) {
            JSONObject o = riwayatArr.optJSONObject(i);
            if (o != null) riwayat.add(o);
        }
        if (riwayat.isEmpty()) {
            wadahRiwayat.addView(keadaanKosong(R.drawable.ic_send,
                    t("Belum ada riwayat kirim", "No send history yet"),
                    riwayatAktif
                            ? t("Alamat kirim yang kamu buat akan tercatat di sini.",
                                "Send addresses you create will be recorded here.")
                            : t("Pengaturan Riwayat sedang mati, jadi alamat kirim tidak disimpan.",
                                "The History setting is off, so send addresses are not saved.")));
            return;
        }
        for (final JSONObject o : riwayat) {
            final String reverse = o.optString("reverse_alias", "");
            String tujuan = o.optString("original_recipient", "");
            String pengirim = o.optString("sender_address", "");
            long dibuat = o.optLong("created_at", 0);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(latarBulat(C_PERMUKAAN, 14, false));
            row.setPadding(dp(12), dp(10), dp(4), dp(10));
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.setMargins(0, dp(4), 0, dp(4));
            row.setLayoutParams(rlp);
            LinearLayout kolom = new LinearLayout(this);
            kolom.setOrientation(LinearLayout.VERTICAL);
            kolom.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView ke = tv(t("Ke: ", "To: ") + tujuan, 14);
            ke.setTypeface(null, Typeface.BOLD);
            kolom.addView(ke);
            StringBuilder sub = new StringBuilder();
            if (!pengirim.isEmpty()) sub.append(t("Dari: ", "From: ")).append(pengirim);
            if (dibuat > 0) {
                if (sub.length() > 0) sub.append(" • ");
                sub.append(formatTanggal(dibuat));
            }
            if (sub.length() > 0) kolom.addView(tvLembut(sub.toString(), 12));
            TextView rv = tvLembut(reverse, 11);
            kolom.addView(rv);
            row.addView(kolom);
            ImageView salin = ikonTombolView(R.drawable.ic_copy, v -> copy(reverse));
            salin.setColorFilter(C_LEMBUT);
            row.addView(salin);
            wadahRiwayat.addView(row);
        }
    }

    // ---------- halaman Akun ----------

    private void renderAkun() {
        kosongkanKonten();
        List<String> akun = new ArrayList<>(daftarAkun);

        wadahKonten.addView(judulKembali(t("Akun", "Account"), () -> kembaliKeTab()));

        // Kartu akun aktif.
        LinearLayout aktif = kartu();
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout lingkaran = new FrameLayout(this);
        GradientDrawable bulat = new GradientDrawable();
        bulat.setShape(GradientDrawable.OVAL);
        bulat.setColor(C_PERMUKAAN);
        bulat.setStroke(dp(2), C_AKSEN);
        lingkaran.setBackground(bulat);
        LinearLayout.LayoutParams lclp = new LinearLayout.LayoutParams(dp(52), dp(52));
        lclp.setMargins(0, 0, dp(12), 0);
        lingkaran.setLayoutParams(lclp);
        ImageView orang = new ImageView(this);
        orang.setImageResource(R.drawable.ic_person);
        orang.setColorFilter(C_AKSEN);
        FrameLayout.LayoutParams olp = new FrameLayout.LayoutParams(dp(30), dp(30));
        olp.gravity = Gravity.CENTER;
        orang.setLayoutParams(olp);
        lingkaran.addView(orang);
        row.addView(lingkaran);
        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView nama = tv(username, 17);
        nama.setTypeface(null, Typeface.BOLD);
        kolom.addView(nama);
        if (email != null && !email.isEmpty()) kolom.addView(tvLembut(email, 12));
        kolom.addView(tvLembut(username + "@duck.com", 13));
        row.addView(kolom);
        TextView lencana = keping(t("Aktif", "Active"), true);
        lencana.setTextSize(11);
        lencana.setPadding(dp(10), dp(4), dp(10), dp(4));
        row.addView(lencana);
        aktif.addView(row);
        wadahKonten.addView(aktif);

        TextView info = tvLembut(t("Akun dipakai bergantian — ketuk akun lain untuk berpindah.",
                "Accounts are used one at a time — tap another account to switch."), 13);
        wadahKonten.addView(info);

        // Akun lain yang tersimpan.
        for (final String u : akun) {
            if (u.equals(username)) continue;
            LinearLayout kartu = kartu();
            LinearLayout r2 = new LinearLayout(this);
            r2.setOrientation(LinearLayout.HORIZONTAL);
            r2.setGravity(Gravity.CENTER_VERTICAL);
            r2.addView(ikonView(R.drawable.ic_person, 24, C_LEMBUT));
            LinearLayout k2 = new LinearLayout(this);
            k2.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams k2lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            k2lp.setMargins(dp(12), 0, 0, 0);
            k2.setLayoutParams(k2lp);
            TextView n2 = tv(u, 16);
            n2.setTypeface(null, Typeface.BOLD);
            k2.addView(n2);
            String em = prefs.getString(opk(u, B_EMAIL), "");
            if (em != null && !em.isEmpty()) k2.addView(tvLembut(em, 12));
            k2.addView(tvLembut(u + "@duck.com", 13));
            r2.addView(k2);
            TextView panah = tv("›", 24);
            panah.setTextColor(C_PUDAR);
            r2.addView(panah);
            kartu.addView(r2);
            kartu.setClickable(true);
            kartu.setOnClickListener(v -> gantiAkun(u));
            wadahKonten.addView(kartu);
        }

        Button tambah = btn(t("+ Tambah Akun", "+ Add Account"));
        tambah.setOnClickListener(v -> {
            sedangTambahAkun = true;
            pendingUsername = null;
            pesanMasuk = null;
            showLogin();
        });
        wadahKonten.addView(tambah);

        Button kelola = btn(t("Kelola akun DuckDuckGo", "Manage DuckDuckGo account"));
        kelola.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://duckduckgo.com/email/settings/account")));
            } catch (Exception e) {
                toast(t("Tidak bisa membuka browser.", "Could not open the browser."));
            }
        });
        wadahKonten.addView(kelola);
        wadahKonten.addView(tvLembut(t("Membuka halaman pengaturan email DuckDuckGo di browser "
                + "(ganti alamat penerusan, hapus akun DuckDuckGo, dan lain-lain).",
                "Opens the DuckDuckGo email settings page in your browser "
                + "(change forwarding address, delete your DuckDuckGo account, and more)."), 12));

        Button keluar = btn(t("Keluar Akun", "Sign Out"));
        keluar.setOnClickListener(v -> keluarAkun());
        wadahKonten.addView(keluar);
        wadahKonten.addView(tvLembut(t("Keluar hanya melepas sesi — riwayat dan data akun tetap tersimpan di HP ini.",
                "Signing out only ends the session — history and account data stay on this phone."), 12));

        // Zona berbahaya: satu-satunya jalan menghapus data lokal akun.
        Button hapus = btn(t("Hapus Data Lokal Akun", "Delete Local Account Data"));
        hapus.setTextColor(C_MERAH);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.setMargins(0, dp(28), 0, 0);
        hapus.setLayoutParams(hlp);
        hapus.setOnClickListener(v -> konfirmasiHapusAkun(username));
        wadahKonten.addView(hapus);
        wadahKonten.addView(tvLembut(t("Menghapus akun ini dan semua data lokalnya dari HP ini saja — "
                + "akun DuckDuckGo di peladen tidak terpengaruh.",
                "Deletes this account and all of its local data from this phone only — "
                + "your DuckDuckGo account on the server is not affected."), 12));
    }

    private void gantiAkun(final String target) {
        String t = secureStore.loadTokenFor(target);
        // Akun tanpa kunci masuk utama tetapi punya kunci alamat (hasil
        // pulihkan dari berkas ekstensi) tetap bisa dibuka: datanya
        // tampil dari simpanan lokal dan alamat memakai kunci alamat
        // itu, sama seperti di ekstensi asli. Bila peladen nanti menolak
        // kunci itu, alur "sesi berakhir" yang biasa akan meminta masuk
        // lagi dengan data lokal tetap utuh.
        if (t == null && secureStore.loadApiTokenFor(target) == null) {
            // Sesi akun tujuan tidak ada: tawarkan masuk sebagai akun itu.
            // Data lokalnya tetap utuh dan tampil lagi setelah masuk.
            new AlertDialog.Builder(this)
                    .setTitle(t("Masuk sebagai ", "Sign in as ") + target + "?")
                    .setMessage(t("Sesi akun ini sudah tidak tersimpan, jadi perlu masuk lagi "
                            + "dengan kode dari email. Data lokal akun ini tetap utuh dan "
                            + "akan tampil lagi setelah masuk.",
                            "This account's session is no longer saved, so you need to sign in again "
                            + "with a code from your email. Its local data stays intact and "
                            + "will appear again after signing in."))
                    .setNegativeButton(t("Batal", "Cancel"), null)
                    .setPositiveButton(t("Masuk", "Sign in"), (d, w) -> {
                        username = target;
                        token = null;
                        apiToken = null;
                        email = prefs.getString(pk(B_EMAIL), null);
                        pendingUsername = target;
                        pesanMasuk = t("Masuk lagi sebagai ", "Sign in again as ") + target
                                + t(" untuk melanjutkan.", " to continue.");
                        showLogin();
                    })
                    .show();
            return;
        }
        aktifkanAkun(target);
        tampilKerangka();
        renderBeranda(true);
        segarkanDashboard();
        toast(t("Sekarang memakai akun ", "Now using account ") + target + ".");
    }

    private void konfirmasiHapusAkun(final String target) {
        new AlertDialog.Builder(this)
                .setTitle(t("Hapus data lokal akun ", "Delete local data for account ") + target + "?")
                .setMessage(t("Ini menghapus akun ini dan SEMUA data lokalnya dari HP ini: "
                        + "riwayat alamat, catatan, label, tempat sampah, dan riwayat kirim. "
                        + "Tindakan ini tidak bisa dibatalkan.\n\n"
                        + "Akun DuckDuckGo kamu sendiri di peladen DuckDuckGo TIDAK ikut "
                        + "terhapus; yang hilang hanya simpanan di HP ini.",
                        "This deletes this account and ALL of its local data from this phone: "
                        + "address history, notes, labels, trash, and send history. "
                        + "This cannot be undone.\n\n"
                        + "Your DuckDuckGo account itself on DuckDuckGo's server is NOT "
                        + "deleted; only the data stored on this phone is removed."))
                .setNegativeButton(t("Batal", "Cancel"), null)
                .setPositiveButton(t("Hapus data lokal", "Delete local data"), (d, w) -> {
                    boolean aktifDihapus = target.equals(username);
                    hapusDataAkun(target);
                    if (aktifDihapus) {
                        // hapusDataAkun sudah mengosongkan akun aktif.
                        if (!daftarAkun.isEmpty()) {
                            String berikut = daftarAkun.get(0);
                            if (secureStore.loadTokenFor(berikut) != null) {
                                aktifkanAkun(berikut);
                                tampilKerangka();
                                renderBeranda(true);
                                segarkanDashboard();
                            } else {
                                username = berikut;
                                pendingUsername = berikut;
                                pesanMasuk = t("Masuk lagi sebagai ", "Sign in again as ")
                                        + berikut + t(" untuk melanjutkan.", " to continue.");
                                showLogin();
                            }
                        } else {
                            pendingUsername = null;
                            pesanMasuk = null;
                            showLogin();
                        }
                    } else {
                        renderAkun();
                    }
                    toast(t("Data lokal akun ", "Local data for account ") + target
                            + t(" dihapus dari HP ini.", " deleted from this phone."));
                })
                .show();
    }

    // ---------- halaman Pengaturan ----------

    private interface AksiSaklar {
        void jalan(boolean nilai);
    }

    /** Satu baris pengaturan bersaklar: judul + penjelasan + saklar oranye. */
    private void barisSaklar(LinearLayout induk, String judul, String penjelasan,
                             boolean nilai, final AksiSaklar aksi) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));
        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView j = tv(judul, 15);
        j.setTypeface(null, Typeface.BOLD);
        kolom.addView(j);
        if (penjelasan != null && !penjelasan.isEmpty()) {
            kolom.addView(tvLembut(penjelasan, 12));
        }
        row.addView(kolom);
        Switch sw = saklar(nilai, (v, isChecked) -> aksi.jalan(isChecked));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.setMargins(dp(12), 0, 0, 0);
        sw.setLayoutParams(slp);
        row.addView(sw);
        induk.addView(row);
    }

    private View garisPemisah() {
        View g = new View(this);
        g.setBackgroundColor(C_GARIS);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        lp.setMargins(0, dp(4), 0, dp(4));
        g.setLayoutParams(lp);
        return g;
    }

    /** Judul kartu pengaturan: ikon oranye + teks tebal. */
    private LinearLayout judulKartu(int ikon, String teks) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(ikonView(ikon, 20, C_AKSEN));
        TextView t = tv(teks, 16);
        t.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.setMargins(dp(8), 0, 0, 0);
        t.setLayoutParams(tlp);
        row.addView(t);
        return row;
    }

    private void renderPengaturan() {
        kosongkanKonten();
        wadahKonten.addView(judulKembali(t("Pengaturan", "Settings"), () -> kembaliKeTab()));

        // Kartu Tampilan.
        LinearLayout kartuT = kartu();
        kartuT.addView(judulKartu(R.drawable.ic_palette, t("Tampilan", "Appearance")));
        TextView lblTema = tv(t("Tema", "Theme"), 15);
        lblTema.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams tlp2 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp2.setMargins(0, dp(10), 0, dp(6));
        lblTema.setLayoutParams(tlp2);
        kartuT.addView(lblTema);
        LinearLayout barisTema = new LinearLayout(this);
        barisTema.setOrientation(LinearLayout.HORIZONTAL);
        final String[] namaTema = {t("Terang", "Light"), t("Gelap", "Dark"), t("Ikut HP", "System")};
        final String[] nilaiTema = {"terang", "gelap", "sistem"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            TextView k = keping(namaTema[i], nilaiTema[i].equals(temaMode));
            k.setTextSize(13);
            k.setPadding(dp(14), dp(8), dp(14), dp(8));
            k.setOnClickListener(v -> {
                temaMode = nilaiTema[idx];
                prefs.edit().putString(K_THEME, temaMode).apply();
                terapkanTema();
                recreate();
            });
            if (i > 0) barisTema.addView(denganJarak(k));
            else barisTema.addView(k);
        }
        kartuT.addView(barisTema);
        kartuT.addView(garisPemisah());
        // Pilihan bahasa: keping Indonesia | English. Nama bahasa
        // ditulis dalam bahasanya sendiri dan tidak diterjemahkan.
        TextView lblBahasa = tv(t("Bahasa", "Language"), 15);
        lblBahasa.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams lblp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lblp.setMargins(0, dp(4), 0, dp(6));
        lblBahasa.setLayoutParams(lblp);
        kartuT.addView(lblBahasa);
        LinearLayout barisBahasa = new LinearLayout(this);
        barisBahasa.setOrientation(LinearLayout.HORIZONTAL);
        TextView kepId = keping("Indonesia", !inggris);
        kepId.setTextSize(13);
        kepId.setPadding(dp(14), dp(8), dp(14), dp(8));
        kepId.setOnClickListener(v -> terapkanBahasa(false));
        barisBahasa.addView(kepId);
        TextView kepEn = keping("English", inggris);
        kepEn.setTextSize(13);
        kepEn.setPadding(dp(14), dp(8), dp(14), dp(8));
        kepEn.setOnClickListener(v -> terapkanBahasa(true));
        barisBahasa.addView(denganJarak(kepEn));
        kartuT.addView(barisBahasa);
        kartuT.addView(garisPemisah());
        barisSaklar(kartuT, t("Jam 24 jam", "24-hour time"),
                t("Jam ditulis seperti 14:30, bukan 02:30 PM.",
                  "Times are written like 14:30 instead of 02:30 PM."),
                jam24, nilai -> {
                    jam24 = nilai;
                    prefs.edit().putBoolean(K_JAM24, nilai).apply();
                });
        kartuT.addView(garisPemisah());
        barisSaklar(kartuT, t("Alamat terbaru di Beranda", "Latest addresses on Home"),
                t("Kartu berisi 5 alamat terbaru di Beranda.",
                  "Card with the 5 newest addresses on Home."),
                tampilTerbaru, nilai -> {
                    tampilTerbaru = nilai;
                    prefs.edit().putBoolean(K_TERBARU, nilai).apply();
                });
        wadahKonten.addView(kartuT);

        // Kartu Izin & Fitur: hanya Isi Otomatis dan Riwayat.
        LinearLayout kartuI = kartu();
        kartuI.addView(judulKartu(R.drawable.ic_shield, t("Izin & Fitur", "Permissions & Features")));
        TextView lblIsi = tv(t("Isi Otomatis", "Autofill"), 15);
        lblIsi.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams lilp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lilp.setMargins(0, dp(10), 0, 0);
        lblIsi.setLayoutParams(lilp);
        kartuI.addView(lblIsi);
        kartuI.addView(tvLembut(t("Menawarkan alamat samaran saat mengisi formulir di aplikasi "
                + "lain — dihidupkan dari pengaturan HP, bukan dari aplikasi ini.",
                "Offers alias addresses when filling in forms in other apps — "
                + "turned on in phone settings, not in this app."), 12));
        Button bukaIsi = smallBtn(t("Buka Pengaturan HP", "Open Phone Settings"));
        bukaIsi.setTextColor(C_AKSEN_TEKS);
        LinearLayout.LayoutParams bilp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bilp.setMargins(0, dp(8), 0, 0);
        bukaIsi.setLayoutParams(bilp);
        bukaIsi.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE,
                        Uri.parse("package:" + getPackageName())));
            } catch (Exception e) {
                try {
                    startActivity(new Intent(Settings.ACTION_SETTINGS));
                } catch (Exception e2) {
                    toast(t("Tidak bisa membuka pengaturan HP.", "Could not open phone settings."));
                }
            }
        });
        kartuI.addView(bukaIsi);
        kartuI.addView(garisPemisah());
        barisSaklar(kartuI, t("Riwayat", "History"),
                t("Bila mati, alamat yang dibuat hanya disalin dan tidak disimpan ke riwayat.",
                  "When off, created addresses are only copied and not saved to history."),
                riwayatAktif, nilai -> {
                    riwayatAktif = nilai;
                    prefs.edit().putBoolean(K_RIWAYAT, nilai).apply();
                    toast(nilai ? t("Riwayat dinyalakan.", "History turned on.")
                                : t("Riwayat dimatikan.", "History turned off."));
                });
        wadahKonten.addView(kartuI);

        // Kartu Cadangkan & Pulihkan.
        LinearLayout kartuC = kartu();
        kartuC.addView(judulKartu(R.drawable.ic_download, t("Cadangkan & Pulihkan", "Backup & Restore")));
        kartuC.addView(tvLembut(t("Satu berkas berisi semua akun, alamat, catatan, label, dan "
                + "riwayat kirim — juga bisa dipakai di ekstensi Qwacky.",
                "One file holds all accounts, addresses, notes, labels, and "
                + "send history — it also works in the Qwacky extension."), 12));
        LinearLayout barisCad = new LinearLayout(this);
        barisCad.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bclp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bclp.setMargins(0, dp(10), 0, 0);
        barisCad.setLayoutParams(bclp);
        Button buat = btn(t("Buat Cadangan", "Create Backup"));
        buat.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        buat.setOnClickListener(v -> mulaiEkspor());
        barisCad.addView(buat);
        Button pulih = btn(t("Pulihkan", "Restore"));
        LinearLayout.LayoutParams plp2 = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        plp2.setMargins(dp(10), 0, 0, 0);
        pulih.setLayoutParams(plp2);
        pulih.setOnClickListener(v -> mulaiImpor());
        barisCad.addView(pulih);
        kartuC.addView(barisCad);
        kartuC.addView(garisPemisah());
        barisSaklar(kartuC, t("Sertakan sesi", "Include session"),
                t("Bila menyala, cadangan membawa kunci masuk akun (berkas sangat rahasia); "
                        + "bila mati, kamu masuk lagi setelah memulihkan.",
                  "When on, backups carry your account sign-in keys (a highly secret file); "
                        + "when off, you sign in again after restoring."),
                sertakanSesi, nilai -> {
                    sertakanSesi = nilai;
                    prefs.edit().putBoolean(K_SESI, nilai).apply();
                });
        wadahKonten.addView(kartuC);
    }

    // ---------- halaman Yang baru ----------

    private void renderYangBaru() {
        kosongkanKonten();
        wadahKonten.addView(judulKembali(t("Yang baru", "What's new"), () -> kembaliKeTab()));
        wadahKonten.addView(tvLembut(t("Catatan pembaruan Qwacky, dari yang paling baru.",
                "Qwacky update notes, newest first."), 13));

        String[][] entri = {
            {t("Versi 1.2", "Version 1.2"),
             t("\u2022 Perbaikan: mengganti bahasa di Pengaturan tidak lagi "
             + "melemparmu ke layar Masuk. Sebelumnya, akun hasil pulihkan cadangan "
             + "ekstensi selalu diminta masuk lagi setiap kali bahasa diganti, "
             + "padahal sesinya masih ada. Sekarang bahasa langsung berubah dan "
             + "kamu tetap di dalam aplikasi.",
               "\u2022 Fix: changing the language in Settings no longer throws "
             + "you back to the Sign-in screen. Before this, an account restored "
             + "from an extension backup was always asked to sign in again whenever "
             + "the language changed, even though its session was still there. Now "
             + "the language changes right away and you stay in the app.")},
            {t("Versi 1.1", "Version 1.1"),
             t("\u2022 Tombol \"Periksa pembaruan\" baru di halaman Tentang: aplikasi "
             + "mengecek ke GitHub apakah ada versi yang lebih baru, dan membuka halaman "
             + "unduhannya bila ada.\n"
             + "\u2022 Nama pengembang di halaman Tentang sekarang pixelxzet.",
               "\u2022 New \"Check for updates\" button on the About page: the app "
             + "checks GitHub for a newer version and opens its download page when "
             + "there is one.\n"
             + "\u2022 The developer name on the About page is now pixelxzet.")},
            {t("Versi 1.0", "Version 1.0"),
             t("• Rilis terbuka pertama: kode sumber Qwacky untuk Android sekarang "
             + "diterbitkan terbuka supaya bisa dipelajari dan dikembangkan bersama "
             + "komunitas.\n"
             + "• Isi dan fitur sama dengan rilis sebelumnya: mengelola alamat "
             + "@duck.com (buat, nyalakan/matikan, catatan, label, sampah), membuat "
             + "alamat kirim, cadangkan & pulihkan data, isi otomatis, serta pilihan "
             + "bahasa Indonesia dan English.",
               "• First open release: the Qwacky for Android source code is now "
             + "published openly so the community can study it and help develop it.\n"
             + "• Contents and features are the same as the previous release: "
             + "managing @duck.com addresses (create, enable/disable, notes, labels, "
             + "trash), creating send addresses, backup & restore, autofill, and a "
             + "choice of Indonesian and English.")},
            {t("Versi 2.7", "Version 2.7"),
             t("• Layar Masuk sekarang meniru ekstensi Qwacky asli: kotak nama pengguna "
             + "berakhiran \"@duck.com\" yang menempel tetap di dalam kotak, jadi kamu "
             + "cukup mengetik namanya saja. Menempel alamat lengkap pun tidak masalah — "
             + "aplikasi membersihkannya sendiri.\n"
             + "• Untuk yang belum punya akun DuckDuckGo, di bawah tombol masuk sekarang "
             + "ada \"Buat sekarang\" yang membuka halaman resmi DuckDuckGo.\n"
             + "• Pesan galat di layar Masuk dan Kode sekarang berbahasa manusia, tanpa "
             + "angka kode — misalnya nama yang tidak ditemukan disebut terus terang.",
               "• The Sign-in screen now mirrors the original Qwacky extension: the "
             + "username field carries a fixed \"@duck.com\" suffix inside the field, so "
             + "you only type your name. Pasting a full address is fine too — the app "
             + "cleans it up itself.\n"
             + "• For those without a DuckDuckGo account, there is now a \"Create now\" "
             + "link below the sign-in button that opens DuckDuckGo's official page.\n"
             + "• Error messages on the Sign-in and Code screens are now in plain words, "
             + "with no code numbers — an unknown username is simply called that.")},
            {t("Versi 2.6", "Version 2.6"),
             t("• Tampilan lebih bersih: keterangan panjang yang dulu bertumpuk di banyak "
             + "layar sekarang dipangkas menjadi paling banyak satu kalimat, dan penjelasan "
             + "yang jarang dibutuhkan disembunyikan di balik ketukan.\n"
             + "• Layar Masuk sekarang ringkas; penjelasan kode masuk pindah ke layar Kode.\n"
             + "• Petunjuk \"tekan lama untuk memilih\" di halaman Alias hanya muncul pada "
             + "3 kali pertama halaman itu dibuka.",
               "• A cleaner look: the long explanations that used to pile up on many "
             + "screens are now trimmed to at most one sentence, and rarely needed "
             + "explanations are hidden behind a tap.\n"
             + "• The Sign-in screen is now brief; the sign-in code explanation moved "
             + "to the Code screen.\n"
             + "• The \"long-press to select\" hint on the Alias page now only appears "
             + "the first 3 times that page is opened.")},
            {t("Versi 2.5", "Version 2.5"),
             t("• Pengaturan bahasa baru di Pengaturan > Tampilan: pilih Indonesia atau "
             + "English, dan seluruh tulisan aplikasi langsung berubah.\n"
             + "• Beranda kembali digulir seperti halaman biasa, dan kartu Alamat Terbaru "
             + "menampilkan tepat 5 alamat terbaru. Cara menyesuaikan ruang layar di versi "
             + "2.4 ternyata hanya menampilkan 1 alamat di sebagian HP, jadi dibuang.\n"
             + "• Keping jangka di kartu Ringkasan Penggunaan sekarang: Hari ini, 7 hari, "
             + "dan Semua. Pilihan 30 hari dibuang karena label tanggal grafiknya bertabrakan "
             + "dan tidak terbaca.",
               "• New language setting in Settings > Appearance: choose Indonesia or "
             + "English, and all of the app's text changes right away.\n"
             + "• The Home page scrolls like a normal page again, and the Latest Addresses "
             + "card shows exactly the 5 newest addresses. The space-fitting approach from "
             + "version 2.4 only showed 1 address on some phones, so it was removed.\n"
             + "• The range chips on the Usage Summary card are now: Today, 7 days, "
             + "and All. The 30-day option was removed because its chart date labels "
             + "collided and were unreadable.")},
            {t("Versi 2.4", "Version 2.4"),
             t("• Beranda sekarang diam di satu layar, tidak perlu digeser. Kartu Alamat "
             + "Terbaru mengisi sisa ruang layar dan menampilkan alamat sebanyak yang "
             + "muat penuh (paling banyak 10); alamat lainnya tinggal ketuk \"Lihat "
             + "Semua\" ke halaman Alias. Sebelumnya kartu ini digulir di dalamnya, "
             + "tetapi di HP yang bergerak justru seluruh halamannya.",
               "• The Home page now stays on one screen, no scrolling needed. The Latest "
             + "Addresses card fills the remaining screen space and shows as many "
             + "addresses as fully fit (up to 10); for the rest, tap \"See All\" to open "
             + "the Alias page. Before this, the card scrolled internally, but on phones "
             + "the whole page moved instead.")},
            {t("Versi 2.3", "Version 2.3"),
             t("• Perbaikan: alamat hasil memulihkan cadangan sekarang langsung diperiksa "
             + "status aslinya ke DuckDuckGo begitu pemulihan selesai. Sebelumnya, alamat "
             + "yang dipulihkan sesudah masuk biasa tampil abu seperti mati, padahal di "
             + "DuckDuckGo hidup.\n"
             + "• Pil alamat yang statusnya belum diperiksa sekarang tampil kosong "
             + "berbingkai dengan bulatan di tengah, supaya jelas bedanya dari alamat "
             + "yang benar-benar mati.\n"
             + "• Di halaman Alias, setiap baris alamat sekarang ada nomor urutnya "
             + "mengikuti urutan yang sedang tampil.",
               "• Fix: addresses restored from a backup now have their real status checked "
             + "with DuckDuckGo as soon as the restore finishes. Before this, addresses "
             + "restored after a normal sign-in looked grey, as if off, while they were "
             + "actually on at DuckDuckGo.\n"
             + "• The pill of an address whose status has not been checked yet now looks "
             + "empty and outlined with the knob in the middle, so it is clearly different "
             + "from an address that is really off.\n"
             + "• On the Alias page, every address row now has a sequence number "
             + "following the order currently shown.")},
            {t("Versi 2.2", "Version 2.2"),
             t("• Perbaikan penting: cadangan yang dibuat di EKSTENSI Qwacky sekarang benar-benar "
             + "bisa dipulihkan di sini. Akun dari berkas itu ditambahkan ke daftar akunmu "
             + "(beserta alamat, catatan, label, dan alamat kirimnya) tanpa mengganggu akun "
             + "yang sedang kamu pakai.\n"
             + "• Setelah memulihkan, sekarang muncul ringkasan yang jelas: berapa akun dan "
             + "alamat yang ditambahkan, dan berapa yang dilewati beserta alasannya.",
               "• Important fix: backups made in the Qwacky EXTENSION can now really be "
             + "restored here. The account from that file is added to your account list "
             + "(with its addresses, notes, labels, and send addresses) without disturbing "
             + "the account you are currently using.\n"
             + "• After restoring, a clear summary now appears: how many accounts and "
             + "addresses were added, and how many were skipped and why.")},
            {t("Versi 2.1", "Version 2.1"),
             t("• Perbaikan: alamat yang sudah dihapus selamanya dari tempat sampah tidak lagi "
             + "muncul kembali di daftar alamat.",
               "• Fix: an address deleted forever from the trash no longer "
             + "reappears in the address list.")},
            {t("Versi 2.0", "Version 2.0"),
             t("• Tampilan baru yang lebih rapi dan modern, mengikuti contoh dari ekstensi Qwacky.\n"
             + "• Beranda sekarang punya kartu profil, kartu Ringkasan Penggunaan dengan grafik, "
             + "dan daftar Alamat Terbaru yang bisa digulir.\n"
             + "• Bilah bawah sekarang 3 tombol: Beranda, Alias, Kirim.\n"
             + "• Perbaikan penting: keluar akun atau sesi berakhir TIDAK lagi menghapus riwayat "
             + "alamat. Riwayatmu tetap tersimpan di HP dan tampil lagi saat masuk kembali.\n"
             + "• Di halaman Alias, tekan lama alamat untuk memilih beberapa sekaligus lalu "
             + "membuangnya ke tempat sampah.\n"
             + "• Alamat yang baru dibuat langsung tersalin sendiri.\n"
             + "• Pengaturan ditata ulang: Tampilan, Izin & Fitur, dan Cadangkan & Pulihkan. "
             + "Pilihan \"Sertakan sesi\" pada cadangan sekarang benar-benar bekerja.",
               "• A new, tidier and more modern look, following the Qwacky extension.\n"
             + "• Home now has a profile card, a Usage Summary card with a chart, "
             + "and a scrollable Latest Addresses list.\n"
             + "• The bottom bar now has 3 buttons: Home, Alias, Send.\n"
             + "• Important fix: signing out or an ended session NO longer deletes address "
             + "history. Your history stays on your phone and appears again when you sign back in.\n"
             + "• On the Alias page, long-press an address to select several at once and "
             + "move them to the trash.\n"
             + "• A newly created address is copied automatically.\n"
             + "• Settings reorganized: Appearance, Permissions & Features, and Backup & Restore. "
             + "The backup \"Include session\" option now really works.")},
            {t("Versi 1.1 (internal lama)", "Version 1.1 (old internal)"),
             t("Tampilan ditata mengikuti gaya ekstensi Qwacky: warna oranye khas, kartu alamat "
             + "yang lebih ramping, dan tombol buat alamat yang lebih besar.",
               "The look was restyled after the Qwacky extension: its signature orange color, "
             + "slimmer address cards, and a bigger create-address button.")},
            {t("Versi 1.0", "Version 1.0"),
             t("Semua fitur utama selesai: label alamat, tempat sampah 30 hari, kirim email dari "
             + "alamat samaran, banyak akun, angka pemakaian, tema gelap, dan isi otomatis.",
               "All main features completed: address labels, 30-day trash, sending email from "
             + "an alias, multiple accounts, usage numbers, dark theme, and autofill.")},
            {t("Versi 0.6", "Version 0.6"),
             t("Cadangkan & pulihkan data: simpan semua akun dan alamatmu ke satu berkas, dan "
             + "pulihkan lagi bila berganti HP.",
               "Backup & restore: save all your accounts and addresses into one file, and "
             + "restore them again when you change phones.")},
            {t("Versi 0.5", "Version 0.5"),
             t("Daftar alamat tidak lagi berkedip saat dibuka, ada pencarian alamat, dan catatan "
             + "kecil untuk tiap alamat.",
               "The address list no longer flickers when opened, address search was added, and "
             + "small notes for each address.")},
        };
        for (String[] e : entri) {
            LinearLayout kartu = kartu();
            TextView v = tv(e[0], 16);
            v.setTypeface(null, Typeface.BOLD);
            v.setTextColor(C_AKSEN_TEKS);
            kartu.addView(v);
            TextView isi = tv(e[1], 14);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ilp.setMargins(0, dp(6), 0, 0);
            isi.setLayoutParams(ilp);
            kartu.addView(isi);
            wadahKonten.addView(kartu);
        }
    }

    // ---------- halaman Tentang ----------

    private void renderTentang() {
        kosongkanKonten();
        wadahKonten.addView(judulKembali(t("Tentang", "About"), () -> kembaliKeTab()));

        LinearLayout kartu = kartu();
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.mipmap.ic_launcher_round);
        LinearLayout.LayoutParams logolp = new LinearLayout.LayoutParams(dp(96), dp(96));
        logolp.gravity = Gravity.CENTER_HORIZONTAL;
        logolp.setMargins(0, dp(8), 0, dp(8));
        logo.setLayoutParams(logolp);
        kartu.addView(logo);
        TextView nama = tv("Qwacky", 24);
        nama.setTypeface(null, Typeface.BOLD);
        nama.setTextColor(C_AKSEN);
        nama.setGravity(Gravity.CENTER);
        kartu.addView(nama);
        TextView versi = tvLembut(t("Versi " + VERSI_APLIKASI, "Version " + VERSI_APLIKASI), 14);
        versi.setGravity(Gravity.CENTER);
        kartu.addView(versi);
        TextView oleh = tv(t("Dikembangkan oleh pixelxzet", "Developed by pixelxzet"), 15);
        oleh.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams olp2 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        olp2.setMargins(0, dp(10), 0, 0);
        oleh.setLayoutParams(olp2);
        kartu.addView(oleh);
        TextView ket = tv(t("Aplikasi sumber terbuka untuk DuckDuckGo Email Protection: "
                + "buat alamat samaran @duck.com agar alamat email aslimu tersembunyi "
                + "dari pelacak dan spam. Berdasarkan proyek Qwacky sumber terbuka.",
                "An open-source app for DuckDuckGo Email Protection: "
                + "create @duck.com alias addresses to keep your real email address "
                + "hidden from trackers and spam. Based on the open-source Qwacky project."), 14);
        ket.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams klp2 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        klp2.setMargins(0, dp(10), 0, 0);
        ket.setLayoutParams(klp2);
        kartu.addView(ket);
        Button cekPembaruan = btn(t("Periksa pembaruan", "Check for updates"));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.setMargins(0, dp(16), 0, 0);
        cekPembaruan.setLayoutParams(clp);
        cekPembaruan.setOnClickListener(v -> periksaPembaruan(cekPembaruan));
        kartu.addView(cekPembaruan);
        TextView ketCek = tvLembut(t("Mengecek versi terbaru di GitHub.",
                "Checks GitHub for the latest version."), 13);
        ketCek.setGravity(Gravity.CENTER);
        kartu.addView(ketCek);
        wadahKonten.addView(kartu);
    }

    /**
     * Cek pembaruan: bertanya ke GitHub apakah ada rilis yang lebih baru
     * dari versi aplikasi ini. Hanya berjalan saat tombolnya diketuk;
     * tidak ada izin baru dan tidak ada data pengguna yang dikirim.
     */
    private void periksaPembaruan(final Button tombol) {
        if (!tombol.isEnabled()) return;
        tombol.setEnabled(false);
        final String teksAwal = tombol.getText().toString();
        tombol.setText(t("Sedang mengecek\u2026", "Checking\u2026"));
        bg.execute(() -> {
            String versiRilis = null;
            String urlRilis = null;
            boolean gagal = false;
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(URL_RILIS_TERBARU).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(20000);
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "Qwacky-Android/" + VERSI_APLIKASI);
                int kode = conn.getResponseCode();
                if (kode < 200 || kode >= 300) throw new Exception("http");
                StringBuilder sb = new StringBuilder();
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), "UTF-8"));
                String baris;
                while ((baris = reader.readLine()) != null) sb.append(baris);
                reader.close();
                JSONObject json = new JSONObject(sb.toString());
                versiRilis = json.optString("tag_name", "").trim();
                if (versiRilis.startsWith("v") || versiRilis.startsWith("V")) {
                    versiRilis = versiRilis.substring(1).trim();
                }
                urlRilis = json.optString("html_url", "").trim();
                if (versiRilis.isEmpty()) gagal = true;
            } catch (Exception e) {
                gagal = true;
            } finally {
                if (conn != null) conn.disconnect();
            }
            final String versiAkhir = versiRilis;
            final String urlAkhir = urlRilis;
            final boolean gagalAkhir = gagal;
            ui.post(() -> {
                tombol.setEnabled(true);
                tombol.setText(teksAwal);
                if (isFinishing() || isDestroyed()) return;
                if (gagalAkhir) {
                    new AlertDialog.Builder(this)
                            .setTitle(t("Tidak bisa mengecek", "Could not check"))
                            .setMessage(t("Pembaruan tidak bisa diperiksa sekarang. "
                                    + "Periksa koneksi internetmu, lalu coba lagi.",
                                    "Updates could not be checked right now. "
                                    + "Check your internet connection, then try again."))
                            .setPositiveButton(t("Baik", "OK"), null)
                            .show();
                } else if (bandingkanVersi(versiAkhir, VERSI_APLIKASI) > 0) {
                    final String tujuan = (urlAkhir != null
                            && urlAkhir.startsWith("https://github.com/"))
                            ? urlAkhir
                            : "https://github.com/pixelxzet/qwacky-android/releases";
                    new AlertDialog.Builder(this)
                            .setTitle(t("Pembaruan tersedia", "Update available"))
                            .setMessage(t("Versi " + versiAkhir + " sudah tersedia. "
                                    + "Kamu memakai versi " + VERSI_APLIKASI + ". "
                                    + "Ketuk Unduh untuk membuka halaman rilisnya di GitHub.",
                                    "Version " + versiAkhir + " is available. "
                                    + "You are using version " + VERSI_APLIKASI + ". "
                                    + "Tap Download to open its release page on GitHub."))
                            .setNegativeButton(t("Nanti", "Later"), null)
                            .setPositiveButton(t("Unduh", "Download"), (d, w) -> {
                                try {
                                    startActivity(new Intent(Intent.ACTION_VIEW,
                                            Uri.parse(tujuan)));
                                } catch (Exception e) {
                                    toast(t("Tidak bisa membuka browser.",
                                            "Could not open the browser."));
                                }
                            })
                            .show();
                } else {
                    new AlertDialog.Builder(this)
                            .setTitle(t("Sudah versi terbaru", "Already up to date"))
                            .setMessage(t("Kamu sudah memakai versi terbaru ("
                                    + VERSI_APLIKASI + ").",
                                    "You are already using the latest version ("
                                    + VERSI_APLIKASI + ")."))
                            .setPositiveButton(t("Baik", "OK"), null)
                            .show();
                }
            });
        });
    }

    /** Bandingkan dua nomor versi bertitik secara numerik (mis. "1.10" > "1.9"). */
    private int bandingkanVersi(String a, String b) {
        String[] pa = a.split("\\.");
        String[] pb = b.split("\\.");
        int n = Math.max(pa.length, pb.length);
        for (int i = 0; i < n; i++) {
            int na = i < pa.length ? angkaAwal(pa[i]) : 0;
            int nb = i < pb.length ? angkaAwal(pb[i]) : 0;
            if (na != nb) return na < nb ? -1 : 1;
        }
        return 0;
    }

    /** Angka di awal sepotong versi ("1-beta" -> 1); tanpa angka -> 0. */
    private int angkaAwal(String potong) {
        int nilai = 0;
        for (int i = 0; i < potong.length(); i++) {
            char c = potong.charAt(i);
            if (c < '0' || c > '9') break;
            nilai = nilai * 10 + (c - '0');
        }
        return nilai;
    }

    // ---------- cadangkan & pulihkan ----------

    private void mulaiEkspor() {
        String peringatan = sertakanSesi
                ? t("Berkas cadangan ini berisi kunci masuk akun DuckDuckGo kamu (bagian sesi "
                  + "sedang disertakan). Siapa pun yang memegang berkas ini bisa masuk ke "
                  + "akunmu. Simpan di tempat aman dan jangan dibagikan.",
                    "This backup file contains your DuckDuckGo account sign-in keys (the session "
                  + "part is included). Anyone holding this file can sign in as "
                  + "you. Keep it somewhere safe and do not share it.")
                : t("Berkas cadangan ini dibuat TANPA kunci masuk akun (pilihan \"Sertakan sesi\" "
                  + "sedang mati), jadi lebih aman dibagikan. Setelah memulihkan cadangan ini "
                  + "kamu perlu masuk lagi dengan kode dari email.",
                    "This backup file is made WITHOUT account sign-in keys (the \"Include session\" "
                  + "option is off), so it is safer to share. After restoring this backup "
                  + "you will need to sign in again with a code from your email.");
        new AlertDialog.Builder(this)
                .setTitle(t("Buat berkas cadangan?", "Create a backup file?"))
                .setMessage(peringatan)
                .setNegativeButton(t("Batal", "Cancel"), null)
                .setPositiveButton(t("Buat berkas", "Create file"), (d, w) -> {
                    Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("application/json");
                    intent.putExtra(Intent.EXTRA_TITLE, "qwacky-backup.json");
                    try {
                        startActivityForResult(intent, REQ_EXPORT);
                    } catch (Exception e) {
                        toast(t("Tidak bisa membuka penyimpanan berkas.", "Could not open file storage."));
                    }
                })
                .show();
    }

    private void mulaiImpor() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        try {
            startActivityForResult(intent, REQ_IMPORT);
        } catch (Exception e) {
            toast(t("Tidak bisa membuka penyimpanan berkas.", "Could not open file storage."));
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) return;
        final Uri uri = data.getData();
        if (requestCode == REQ_EXPORT) {
            bg.execute(() -> {
                try {
                    String json = buatBackupJson();
                    OutputStream out = getContentResolver().openOutputStream(uri, "wt");
                    if (out == null) throw new Exception("no stream");
                    out.write(json.getBytes(StandardCharsets.UTF_8));
                    out.close();
                    ui.post(() -> toast(t("Berkas cadangan berhasil dibuat.", "Backup file created.")));
                } catch (Exception e) {
                    ui.post(() -> toast(t("Gagal membuat berkas cadangan.", "Failed to create the backup file.")));
                }
            });
        } else if (requestCode == REQ_IMPORT) {
            bg.execute(() -> {
                try {
                    InputStream in = getContentResolver().openInputStream(uri);
                    if (in == null) throw new Exception("no stream");
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
                    in.close();
                    String text = new String(bos.toByteArray(), StandardCharsets.UTF_8);
                    final HasilImpor hasil = imporBackupJson(text);
                    ui.post(() -> selesaiImpor(hasil));
                } catch (Exception e) {
                    ui.post(() -> toast(t("Berkas itu bukan cadangan Qwacky yang benar, "
                            + "atau isinya rusak. Tidak ada data yang diubah.",
                            "That file is not a valid Qwacky backup, "
                            + "or its contents are damaged. No data was changed.")));
                }
            });
        }
    }

    /**
     * Bangun JSON cadangan format 2.0 (kompatibel dua arah dengan
     * ekstensi). Pilihan "Sertakan sesi" benar-benar berpengaruh: bila
     * mati, bagian "session" TIDAK ditulis sama sekali.
     */
    private String buatBackupJson() throws Exception {
        JSONObject root = new JSONObject();
        root.put("version", "2.0");
        root.put("exportDate", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                Locale.US).format(new Date()));
        root.put("type", "qwacky_backup");

        List<String> akun = new ArrayList<>(daftarAkun);
        JSONArray arr = new JSONArray();
        for (String u : akun) arr.put(u);
        root.put("accounts", arr);
        root.put("currentAccount", username != null ? username : JSONObject.NULL);

        JSONArray addresses = new JSONArray();
        for (String u : akun) {
            for (String raw : daftarAlamatAkun(u)) {
                String local = localPartOf(raw);
                JSONObject o = new JSONObject();
                o.put("address", displayOf(raw));
                o.put("username", u);
                Boolean aktifB = loadActiveFor(u, local);
                o.put("isActive", aktifB == null ? true : aktifB.booleanValue());
                String note = loadNoteFor(u, local);
                o.put("note", note.isEmpty() ? JSONObject.NULL : note);
                JSONArray tags = new JSONArray();
                for (String t : loadTagsFor(u, local)) tags.put(t);
                o.put("tags", tags);
                Long waktu = loadTimeFor(u, local);
                o.put("createdAt", waktu == null ? JSONObject.NULL : waktu.longValue());
                String src = loadSourceFor(u, local);
                o.put("source", src == null ? "generated" : src);
                addresses.put(o);
            }
        }
        root.put("addresses", addresses);

        // Sampah per akun.
        JSONArray trashArr = new JSONArray();
        for (String u : akun) {
            JSONObject sampahU = loadTrashFor(u);
            Iterator<String> kunci = sampahU.keys();
            while (kunci.hasNext()) {
                String local = kunci.next();
                JSONObject o = new JSONObject();
                o.put("address", local + "@duck.com");
                o.put("username", u);
                o.put("trashedAt", sampahU.optLong(local, 0));
                trashArr.put(o);
            }
        }
        root.put("trash", trashArr);

        // Riwayat kirim per akun.
        JSONArray revArr = new JSONArray();
        for (String u : akun) {
            JSONArray revU = loadReverseFor(u);
            for (int i = 0; i < revU.length(); i++) {
                JSONObject o = revU.optJSONObject(i);
                if (o == null) continue;
                JSONObject c = new JSONObject(o.toString());
                c.put("username", u);
                revArr.put(c);
            }
        }
        root.put("reverseAliases", revArr);

        // Bagian sesi: hanya bila pilihan "Sertakan sesi" menyala.
        if (sertakanSesi) {
            JSONObject session = new JSONObject();
            JSONObject userData = new JSONObject();
            userData.put("username", username != null ? username : "");
            userData.put("email", email != null ? email : "");
            String tok = token;
            if (tok == null && username != null) {
                try {
                    tok = secureStore.loadTokenFor(username);
                } catch (Exception ignored) { }
            }
            userData.put("access_token", tok != null ? tok : "");
            JSONArray srv = new JSONArray();
            if (username != null) {
                for (String s : loadList(pk(B_DASH))) srv.put(s);
            }
            userData.put("addresses", srv);
            session.put("userData", userData);
            String apiTok = apiToken;
            if (apiTok == null && username != null) {
                try {
                    apiTok = secureStore.loadApiTokenFor(username);
                } catch (Exception ignored) { }
            }
            session.put("apiToken", apiTok != null ? apiTok : JSONObject.NULL);
            root.put("session", session);
        }

        JSONObject settings = new JSONObject();
        settings.put("theme", "gelap".equals(temaMode) ? "dark"
                : "terang".equals(temaMode) ? "light" : "system");
        root.put("settings", settings);
        return root.toString(2);
    }

    /** Hasil pemulihan cadangan: angka-angka jujur untuk ringkasan. */
    private static class HasilImpor {
        boolean formatEkstensi;
        final List<String> akunBaru = new ArrayList<>();
        int alamatBaru;
        int alamatDilewati;
        int alamatTerhapus; // dilewati karena sudah dihapus selamanya (2.1)
        int aliasBaru;
        int aliasDilewati;
        final List<String> catatan = new ArrayList<>();
        String akunUtamaBerkas = ""; // akun utama menurut berkas
        int totalAkunBerkas;
    }

    /**
     * Pulihkan cadangan format 2.0. Ada DUA bentuk berkas yang sama-sama
     * menyebut dirinya "qwacky_backup" versi 2.0:
     * - Buatan aplikasi ini sendiri (daftar "accounts" di tingkat atas,
     *   alamat memakai kunci "address", sesi bentuk {userData, apiToken}).
     * - Buatan EKSTENSI asli (kunci "account", alamat memakai kunci
     *   "value", sesi bentuk {currentAccount, accounts[], perAccountData}).
     * Versi sebelum 2.2 hanya mengenali bentuk pertama: berkas ekstensi
     * terbaca sebagai 0 akun, semua alamatnya terlewat diam-diam, dan
     * daftar akun malah ditimpa dengan daftar kosong.
     */
    private HasilImpor imporBackupJson(String text) throws Exception {
        JSONObject root = new JSONObject(text);
        if (!"qwacky_backup".equals(root.optString("type", ""))) {
            throw new Exception("bukan cadangan qwacky");
        }
        if (formatEkstensi(root)) return imporFormatEkstensi(root);
        return imporFormatAplikasi(root);
    }

    /** Kenali bentuk berkas ekstensi asli dari tanda-tanda strukturnya. */
    private boolean formatEkstensi(JSONObject root) {
        JSONObject session = root.optJSONObject("session");
        if (session != null && session.optJSONArray("accounts") != null) return true;
        if (root.has("account")) return true;
        JSONArray addr = root.optJSONArray("addresses");
        if (addr != null && addr.length() > 0) {
            JSONObject o = addr.optJSONObject(0);
            if (o != null && o.has("value")) return true;
        }
        return false;
    }

    /** Tampilkan ringkasan hasil pulihkan + atur layar sesudahnya. */
    private void selesaiImpor(HasilImpor h) {
        StringBuilder sb = new StringBuilder();
        if (!h.akunBaru.isEmpty()) {
            sb.append(t("Akun ditambahkan: ", "Accounts added: ")).append(h.akunBaru.size())
                    .append(" (").append(String.join(", ", h.akunBaru)).append(")\n");
        } else if (h.formatEkstensi) {
            sb.append(t("Tidak ada akun baru - akun di berkas sudah ada di HP ini.\n",
                    "No new accounts - the accounts in the file are already on this phone.\n"));
        }
        sb.append(t("Alamat ditambahkan: ", "Addresses added: ")).append(h.alamatBaru).append("\n");
        if (h.alamatDilewati > 0) {
            sb.append(t("Alamat dilewati: ", "Addresses skipped: ")).append(h.alamatDilewati)
                    .append(t(" (sudah ada, kembar di dalam berkas, atau tidak sah",
                            " (already present, duplicated in the file, or invalid"));
            if (h.alamatTerhapus > 0) {
                sb.append("; ").append(h.alamatTerhapus)
                        .append(t(" di antaranya sudah pernah kamu hapus selamanya",
                                " of them were deleted forever by you before"));
            }
            sb.append(")\n");
        }
        if (h.aliasBaru > 0 || h.aliasDilewati > 0) {
            sb.append(t("Alamat kirim ditambahkan: ", "Send addresses added: ")).append(h.aliasBaru);
            if (h.aliasDilewati > 0) {
                sb.append(" (").append(h.aliasDilewati).append(t(" dilewati)", " skipped)"));
            }
            sb.append("\n");
        }
        for (String c : h.catatan) sb.append("\n").append(c).append("\n");
        boolean adaPerubahan = !h.akunBaru.isEmpty() || h.alamatBaru > 0 || h.aliasBaru > 0;

        if (h.formatEkstensi) {
            if (!h.akunBaru.isEmpty()) {
                sb.append("\n").append(t("Akun tambahan bisa dibuka dari halaman Akun. Berkas dari "
                        + "ekstensi tidak membawa kunci masuk utama, jadi bila nanti "
                        + "aplikasi meminta masuk lagi untuk akun itu, itu wajar - "
                        + "data lokal akun itu tetap utuh.",
                        "Added accounts can be opened from the Account page. A file from "
                        + "the extension does not carry the main sign-in key, so if the "
                        + "app later asks you to sign in again for that account, that is "
                        + "normal - its local data stays intact."));
            }
            if (username != null && (token != null || apiToken != null)) {
                // Akun yang sedang aktif TIDAK berubah; cukup segarkan
                // tampilannya (akun aktif bisa saja ikut menerima alamat).
                tampilKerangka();
                renderBeranda(false);
            } else {
                // Dipulihkan dari layar masuk (belum ada akun aktif):
                // langsung pakai akun utama berkas, meniru ekstensi asli.
                String target = null;
                if (!h.akunUtamaBerkas.isEmpty()
                        && daftarAkun.contains(h.akunUtamaBerkas)
                        && secureStore.loadApiTokenFor(h.akunUtamaBerkas) != null) {
                    target = h.akunUtamaBerkas;
                }
                if (target == null) {
                    for (String u : h.akunBaru) {
                        if (secureStore.loadApiTokenFor(u) != null) { target = u; break; }
                    }
                }
                if (target != null) {
                    aktifkanAkun(target);
                    tampilKerangka();
                    renderBeranda(false);
                } else {
                    if (!h.akunBaru.isEmpty()) pendingUsername = h.akunBaru.get(0);
                    else if (!h.akunUtamaBerkas.isEmpty()) {
                        pendingUsername = h.akunUtamaBerkas;
                    }
                    showLogin();
                }
            }
        } else {
            // Bentuk aplikasi: alur sesudah pulihkan sama seperti versi
            // sebelumnya (masuk sebagai akun utama berkas bila sesinya ada).
            String cur = prefs.getString(K_CURRENT, null);
            if (cur != null && secureStore.loadTokenFor(cur) != null) {
                aktifkanAkun(cur);
                tampilKerangka();
                renderBeranda(true);
                segarkanDashboard();
            } else {
                if (cur != null) pendingUsername = cur;
                showLogin();
            }
        }
        // Terakhir: alamat hasil pulihkan yang statusnya belum
        // diketahui langsung diperiksa ke peladen sekarang juga
        // (memakai kunci akun aktif, dengan pola segarkan-bila-401
        // yang biasa), supaya status tampilannya menjadi benar tanpa
        // pengguna harus membuka-tutup aplikasi.
        periksaStatusYangBelumDiketahui();
        new AlertDialog.Builder(this)
                .setTitle(adaPerubahan ? t("Cadangan dipulihkan", "Backup restored")
                        : t("Tidak ada yang berubah", "Nothing changed"))
                .setMessage(sb.toString().trim())
                .setPositiveButton("OK", null)
                .show();
    }

    /** Pulihkan cadangan buatan aplikasi ini sendiri (bentuk lama). */
    private HasilImpor imporFormatAplikasi(JSONObject root) throws Exception {
        HasilImpor h = new HasilImpor();
        final Set<String> akunLama = new HashSet<>(daftarAkun);
        final Map<String, Set<String>> dikenal = new HashMap<>();
        final Map<String, Set<String>> terlihat = new HashMap<>();
        // 1) Daftar akun + akun aktif.
        List<String> akun = new ArrayList<>();
        JSONArray arr = root.optJSONArray("accounts");
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                String u = arr.optString(i, "");
                if (!u.isEmpty() && !akun.contains(u)) akun.add(u);
            }
        }
        String cur = root.optString("currentAccount", "");
        if (cur.isEmpty() && !akun.isEmpty()) cur = akun.get(0);

        // 2) Alamat per akun: pisahkan yang di sampah dan yang tersembunyi.
        Map<String, Map<String, Long>> sampahPerAkun = new LinkedHashMap<>();
        JSONArray trashArr = root.optJSONArray("trash");
        if (trashArr != null) {
            for (int i = 0; i < trashArr.length(); i++) {
                JSONObject o = trashArr.getJSONObject(i);
                String u = o.optString("username", cur);
                String local = localPartOf(o.optString("address", ""));
                if (local.isEmpty()) continue;
                Map<String, Long> m = sampahPerAkun.get(u);
                if (m == null) {
                    m = new LinkedHashMap<>();
                    sampahPerAkun.put(u, m);
                }
                m.put(local, o.optLong("trashedAt", System.currentTimeMillis()));
                if (!akun.contains(u)) akun.add(u);
            }
        }
        Map<String, List<String>> dashPerAkun = new LinkedHashMap<>();
        Map<String, List<String>> localPerAkun = new LinkedHashMap<>();
        Map<String, List<String>> hiddenPerAkun = new LinkedHashMap<>();
        JSONArray addrArr = root.optJSONArray("addresses");
        if (addrArr != null) {
            for (int i = 0; i < addrArr.length(); i++) {
                JSONObject o = addrArr.getJSONObject(i);
                String u = o.optString("username", cur);
                String address = o.optString("address", "");
                String local = localPartOf(address);
                if (local.isEmpty()) continue;
                if (!akun.contains(u)) akun.add(u);
                // Hitung untuk ringkasan: alamat ini baru atau sudah dikenal?
                Set<String> seenBerkas = terlihat.get(u);
                if (seenBerkas == null) {
                    seenBerkas = new HashSet<>();
                    terlihat.put(u, seenBerkas);
                }
                if (!seenBerkas.add(local)) {
                    h.alamatDilewati++;
                } else if (dikenalUntuk(dikenal, u).contains(local)) {
                    h.alamatDilewati++;
                    if (loadDeletedFor(u).contains(local)) h.alamatTerhapus++;
                } else {
                    h.alamatBaru++;
                }
                String source = o.optString("source", "generated");
                List<String> dash = dashPerAkun.get(u);
                if (dash == null) { dash = new ArrayList<>(); dashPerAkun.put(u, dash); }
                List<String> loc = localPerAkun.get(u);
                if (loc == null) { loc = new ArrayList<>(); localPerAkun.put(u, loc); }
                if ("dashboard".equals(source)) {
                    if (!dash.contains(local)) dash.add(local);
                } else {
                    if (!loc.contains(local)) loc.add(local);
                }
                if (!o.isNull("note")) saveNoteFor(u, local, o.optString("note", ""));
                JSONArray tags = o.optJSONArray("tags");
                List<String> tl = new ArrayList<>();
                if (tags != null) {
                    for (int j = 0; j < tags.length(); j++) tl.add(tags.getString(j));
                }
                saveTagsFor(u, local, tl);
                saveActiveFor(u, local, o.optBoolean("isActive", true));
                if (!o.isNull("createdAt")) saveTimeFor(u, local, o.optLong("createdAt"));
                saveSourceFor(u, local, source);
                Map<String, Long> sampahU = sampahPerAkun.get(u);
                if (sampahU != null && sampahU.containsKey(local)) {
                    List<String> hid = hiddenPerAkun.get(u);
                    if (hid == null) { hid = new ArrayList<>(); hiddenPerAkun.put(u, hid); }
                    if (!hid.contains(local)) hid.add(local);
                }
            }
        }
        for (String u : akun) {
            List<String> dash = dashPerAkun.get(u);
            saveList(opk(u, B_DASH), dash != null ? dash : new ArrayList<>());
            List<String> loc = localPerAkun.get(u);
            saveList(opk(u, B_LOCAL), loc != null ? loc : new ArrayList<>());
            List<String> hid = hiddenPerAkun.get(u);
            saveList(opk(u, B_HIDDEN), hid != null ? hid : new ArrayList<>());
            Map<String, Long> sampahU = sampahPerAkun.get(u);
            JSONObject sampahObj = new JSONObject();
            if (sampahU != null) {
                for (Map.Entry<String, Long> e : sampahU.entrySet()) {
                    try {
                        sampahObj.put(e.getKey(), e.getValue().longValue());
                    } catch (Exception ignored) { }
                }
            }
            saveMap(opk(u, B_TRASH), sampahObj);
        }

        // 3) Riwayat kirim per akun.
        Map<String, JSONArray> revPerAkun = new LinkedHashMap<>();
        JSONArray revArr = root.optJSONArray("reverseAliases");
        if (revArr != null) {
            for (int i = 0; i < revArr.length(); i++) {
                JSONObject o = revArr.getJSONObject(i);
                String u = o.optString("username", cur);
                // Hitung untuk ringkasan: alamat kirim ini baru atau sudah ada?
                String penerima = o.optString("original_recipient", "");
                if (penerima.isEmpty()) {
                    h.aliasDilewati++;
                } else {
                    boolean sudahAda = false;
                    JSONArray lamaRev = loadReverseFor(u);
                    for (int j = 0; j < lamaRev.length(); j++) {
                        JSONObject lo = lamaRev.optJSONObject(j);
                        if (lo != null && penerima.equalsIgnoreCase(
                                lo.optString("original_recipient", ""))) {
                            sudahAda = true;
                            break;
                        }
                    }
                    Set<String> seenRev = terlihat.get("rev::" + u);
                    if (seenRev == null) {
                        seenRev = new HashSet<>();
                        terlihat.put("rev::" + u, seenRev);
                    }
                    if (sudahAda || !seenRev.add(penerima.toLowerCase())) {
                        h.aliasDilewati++;
                    } else {
                        h.aliasBaru++;
                    }
                }
                JSONArray l = revPerAkun.get(u);
                if (l == null) { l = new JSONArray(); revPerAkun.put(u, l); }
                l.put(o);
                if (!akun.contains(u)) akun.add(u);
            }
        }
        for (String u : akun) {
            JSONArray l = revPerAkun.get(u);
            saveReverseFor(u, l != null ? l : new JSONArray());
        }

        // 4) Sesi (bila disertakan di berkas).
        JSONObject session = root.optJSONObject("session");
        if (session != null) {
            JSONObject userData = session.optJSONObject("userData");
            if (userData != null) {
                String su = userData.optString("username", "");
                String tok = userData.optString("access_token", "");
                if (!su.isEmpty() && !tok.isEmpty()) {
                    secureStore.saveTokenFor(su, tok);
                    if (!akun.contains(su)) akun.add(su);
                    if (cur.isEmpty()) cur = su;
                }
                prefs.edit().putString(opk(su, B_EMAIL),
                        userData.optString("email", "")).apply();
                JSONArray srv = userData.optJSONArray("addresses");
                if (srv != null && !su.isEmpty()) {
                    List<String> l = new ArrayList<>();
                    for (int i = 0; i < srv.length(); i++) l.add(srv.getString(i));
                    List<String> dash = loadList(opk(su, B_DASH));
                    for (String s : l) if (!dash.contains(s)) dash.add(s);
                    saveList(opk(su, B_DASH), dash);
                }
            }
            if (!session.isNull("apiToken") && !cur.isEmpty()) {
                secureStore.saveApiTokenFor(cur, session.optString("apiToken", ""));
            }
        }

        // 5) Tema.
        JSONObject settings = root.optJSONObject("settings");
        if (settings != null) {
            String th = settings.optString("theme", "");
            if ("dark".equals(th)) temaMode = "gelap";
            else if ("system".equals(th)) temaMode = "sistem";
            else if ("light".equals(th)) temaMode = "terang";
            prefs.edit().putString(K_THEME, temaMode).apply();
            terapkanTema();
        }

        // 6) Simpan daftar akun + akun aktif. Daftar akun DIGABUNG dengan
        // yang sudah terdaftar, tidak ditimpa: menimpa dengan hasil uraian
        // yang kosong atau lebih kecil bisa menghapus pendaftaran akun
        // lain yang tidak ada di berkas.
        for (String u : akun) {
            if (!akunLama.contains(u)) h.akunBaru.add(u);
        }
        List<String> gabunganAkun = new ArrayList<>(daftarAkun);
        for (String u : akun) {
            if (!gabunganAkun.contains(u)) gabunganAkun.add(u);
        }
        daftarAkun = gabunganAkun;
        simpanDaftarAkun();
        if (!cur.isEmpty()) prefs.edit().putString(K_CURRENT, cur).apply();
        h.akunUtamaBerkas = cur;
        h.totalAkunBerkas = akun.size();
        return h;
    }

    /** Kumpulan bagian lokal alamat yang sudah dikenal satu akun
     *  (yang tampil + di sampah + tersembunyi + terhapus selamanya). */
    private Set<String> dikenalUntuk(Map<String, Set<String>> peta, String u) {
        Set<String> s = peta.get(u);
        if (s == null) {
            s = new HashSet<>();
            for (String a : daftarAlamatAkun(u)) s.add(localPartOf(a));
            JSONObject smp = loadTrashFor(u);
            Iterator<String> it = smp.keys();
            while (it.hasNext()) s.add(it.next());
            s.addAll(loadDeletedFor(u));
            for (String a : loadList(opk(u, B_HIDDEN))) s.add(localPartOf(a));
            peta.put(u, s);
        }
        return s;
    }

    /** Daftarkan akun hasil impor (catat sebagai akun baru bila memang baru). */
    private void daftarkanAkunDariImpor(String u, HasilImpor h) {
        if (u == null || u.isEmpty()) return;
        if (!daftarAkun.contains(u)) {
            daftarAkun.add(u);
            h.akunBaru.add(u);
        }
    }

    /**
     * Pulihkan cadangan buatan EKSTENSI asli, meniru ImportExportService
     * ekstensi itu sendiri:
     * - session.accounts[] digabung ke daftar akun (yang sudah ada tidak
     *   ditimpa). Tiap akun membawa userData (data dasbor) - disimpan
     *   sebagai data awal akun, dan user.access_token di dalamnya
     *   disimpan sebagai kunci alamat akun itu, persis cara ekstensi
     *   memakainya. Berkas ekstensi TIDAK membawa kunci masuk utama,
     *   jadi akun hasil impor dibuka dengan kunci alamat itu; bila
     *   peladen menolaknya, alur "perlu masuk lagi" yang biasa berlaku
     *   dan data lokalnya tetap utuh.
     * - Alamat + alamat kirim diambil dari session.perAccountData per
     *   akun dan DIGABUNG (yang sudah ada dilewati, tidak ditimpa).
     * - Tanpa sesi: daftar alamat teratas masuk ke akun yang sedang
     *   aktif (sama seperti ekstensi), atau ke akun yang tertulis di
     *   berkas bila belum ada akun aktif.
     * - Akun yang sedang aktif tidak pernah diganti oleh impor ini.
     */
    private HasilImpor imporFormatEkstensi(JSONObject root) throws Exception {
        HasilImpor h = new HasilImpor();
        h.formatEkstensi = true;
        JSONObject session = root.optJSONObject("session");

        // 1) Akun-akun dari bagian sesi.
        if (session != null) {
            h.akunUtamaBerkas = session.optString("currentAccount", "");
            JSONArray accs = session.optJSONArray("accounts");
            if (accs != null) {
                h.totalAkunBerkas = accs.length();
                for (int i = 0; i < accs.length(); i++) {
                    JSONObject entri = accs.optJSONObject(i);
                    if (entri == null) continue;
                    JSONObject userData = entri.optJSONObject("userData");
                    String u = entri.optString("username", "");
                    if (u.isEmpty() && userData != null) {
                        JSONObject uo = userData.optJSONObject("user");
                        if (uo != null) u = uo.optString("username", "");
                    }
                    if (u.isEmpty()) {
                        h.catatan.add(t("Satu akun di dalam berkas tidak punya nama "
                                + "pengguna, jadi dilewati.",
                                "One account in the file has no username, so it was skipped."));
                        continue;
                    }
                    if (h.akunUtamaBerkas.isEmpty()) h.akunUtamaBerkas = u;
                    boolean baru = !daftarAkun.contains(u);
                    daftarkanAkunDariImpor(u, h);
                    if (userData == null) continue;
                    // Data awal hanya ditulis untuk akun baru atau akun
                    // yang belum punya kunci alamat sama sekali - sesi
                    // akun lama yang masih berjalan tidak boleh tertimpa
                    // data lama dari berkas.
                    boolean belumPunyaKunci = secureStore.loadApiTokenFor(u) == null;
                    if (!baru && !belumPunyaKunci) continue;
                    JSONObject uo = userData.optJSONObject("user");
                    String mail = uo != null ? uo.optString("email", "") : "";
                    if (!mail.isEmpty()
                            && prefs.getString(opk(u, B_EMAIL), "").isEmpty()) {
                        prefs.edit().putString(opk(u, B_EMAIL), mail).apply();
                    }
                    try {
                        secureStore.saveDashboardFor(u, userData.toString());
                    } catch (Exception ignored) { }
                    String at = uo != null ? uo.optString("access_token", "") : "";
                    if (!at.isEmpty()) {
                        try {
                            secureStore.saveApiTokenFor(u, at);
                        } catch (Exception ignored) { }
                    }
                }
            }
        }

        // 2) Alamat + alamat kirim per akun dari perAccountData.
        boolean adaPerAkun = false;
        if (session != null) {
            JSONObject pad = session.optJSONObject("perAccountData");
            if (pad != null) {
                Iterator<String> kunci = pad.keys();
                while (kunci.hasNext()) {
                    String u = kunci.next();
                    JSONObject dataAkun = pad.optJSONObject(u);
                    if (dataAkun == null) continue;
                    adaPerAkun = true;
                    daftarkanAkunDariImpor(u, h);
                    gabungAlamatEkstensi(u, dataAkun.optJSONArray("addresses"), h);
                    gabungAliasEkstensi(u, dataAkun.optJSONArray("reverseAliases"), h);
                }
            }
        }

        // 3) Daftar teratas (semua alamat dalam satu daftar).
        JSONArray atas = root.optJSONArray("addresses");
        JSONArray aliasAtas = root.optJSONArray("reverseAliases");
        if (session == null) {
            String target = username;
            if (target == null) {
                String akunBerkas = root.optString("account", "");
                String calon = localPartOf(akunBerkas.split(",")[0].trim());
                if (!calon.isEmpty() && calon.matches("[a-z0-9._-]+")) {
                    target = calon;
                    daftarkanAkunDariImpor(target, h);
                    h.catatan.add(t("Berkas ini tidak berisi sesi masuk, jadi isinya "
                            + "disimpan untuk akun ",
                            "This file contains no sign-in session, so its contents "
                            + "were saved for account ") + target
                            + t(". Akun itu perlu masuk lagi dengan kode dari email sebelum bisa dipakai.",
                                ". That account needs to sign in again with a code from email before it can be used."));
                }
            }
            if (target != null) {
                gabungAlamatEkstensi(target, atas, h);
                gabungAliasEkstensi(target, aliasAtas, h);
            } else {
                h.catatan.add(t("Berkas tidak berisi sesi dan tidak ada akun yang "
                        + "sedang dipakai, jadi isinya belum bisa ditempatkan. "
                        + "Masuk dulu ke satu akun, lalu pulihkan berkas ini lagi.",
                        "The file contains no session and no account is currently "
                        + "in use, so its contents cannot be placed yet. "
                        + "Sign in to an account first, then restore this file again."));
            }
        } else if (!adaPerAkun) {
            // Ada sesi tetapi perAccountData kosong: pakai daftar teratas
            // untuk akun utama sesi itu.
            String target = h.akunUtamaBerkas;
            if (!target.isEmpty()) {
                gabungAlamatEkstensi(target, atas, h);
                gabungAliasEkstensi(target, aliasAtas, h);
            }
        }
        // Bila sesi + perAccountData ada, daftar teratas sengaja tidak
        // diproses dua kali (isinya sama dengan perAccountData) - sama
        // seperti ekstensi asli.

        // 4) Pengaturan dari berkas (tema + format jam), hanya bila belum
        // ada akun yang sedang masuk - meniru ekstensi asli.
        JSONObject settings = session != null ? session.optJSONObject("settings")
                : root.optJSONObject("settings");
        if (settings != null && token == null) {
            String tm = settings.optString("themeMode", "");
            if ("dark".equals(tm)) temaMode = "gelap";
            else if ("light".equals(tm)) temaMode = "terang";
            else if ("system".equals(tm)) temaMode = "sistem";
            if (!tm.isEmpty()) {
                prefs.edit().putString(K_THEME, temaMode).apply();
                terapkanTema();
            }
            String tf = settings.optString("timeFormat", "");
            if ("24h".equals(tf) || "12h".equals(tf)) {
                jam24 = "24h".equals(tf);
                prefs.edit().putBoolean(K_JAM24, jam24).apply();
            }
        }

        simpanDaftarAkun();
        return h;
    }

    /**
     * Gabung daftar alamat bentuk ekstensi ke satu akun. Entri ekstensi
     * memakai kunci "value" (boleh bentuk penuh ...@duck.com atau bagian
     * lokal saja), "notes", "tags", "timestamp", "source", dan kadang
     * "active". Yang sudah dikenal akun itu (tampil, di sampah,
     * tersembunyi), yang kembar di berkas, yang tidak sah, dan yang ada
     * di daftar ingatan terhapus selamanya (perbaikan 2.1) dilewati dan
     * dihitung - tidak ada yang ditimpa.
     */
    private void gabungAlamatEkstensi(String u, JSONArray arr, HasilImpor h) {
        if (arr == null) return;
        // Angka ringkasan TIDAK dihitung dari tulisan, melainkan dari
        // daftar yang benar-benar terbaca oleh penyusun daftar alamat
        // (daftarAlamatAkun - sumbernya Beranda, Alias, dan ringkasan),
        // sebelum dan sesudah penggabungan. Jadi angka yang dilaporkan
        // pasti sama dengan yang tampil di layar.
        Set<String> tampilSebelum = new HashSet<>();
        for (String a : daftarAlamatAkun(u)) tampilSebelum.add(localPartOf(a));
        int diproses = 0;
        List<String> lokal = loadList(opk(u, B_LOCAL));
        Set<String> dikenal = new HashSet<>();
        for (String s : lokal) dikenal.add(localPartOf(s));
        for (String s : loadList(opk(u, B_DASH))) dikenal.add(localPartOf(s));
        JSONObject sampah = loadTrashFor(u);
        Iterator<String> ks = sampah.keys();
        while (ks.hasNext()) dikenal.add(ks.next());
        for (String s : loadList(opk(u, B_HIDDEN))) dikenal.add(localPartOf(s));
        List<String> terhapus = loadDeletedFor(u);
        Set<String> diBerkas = new HashSet<>();
        boolean berubah = false;
        for (int i = 0; i < arr.length(); i++) {
            diproses++;
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            String nilai = o.optString("value",
                    o.optString("address", "")).trim().toLowerCase();
            String local = localPartOf(nilai);
            boolean sah = !local.isEmpty() && local.matches("[a-z0-9._-]+")
                    && (!nilai.contains("@") || nilai.endsWith("@duck.com"));
            if (!sah) continue;
            if (!diBerkas.add(local)) continue;
            if (terhapus.contains(local)) {
                h.alamatTerhapus++;
                continue;
            }
            if (dikenal.contains(local)) continue;
            lokal.add(local);
            dikenal.add(local);
            berubah = true;
            if (!o.isNull("notes")) saveNoteFor(u, local, o.optString("notes", ""));
            else if (!o.isNull("note")) saveNoteFor(u, local, o.optString("note", ""));
            JSONArray tags = o.optJSONArray("tags");
            if (tags != null) {
                List<String> tl = new ArrayList<>();
                for (int j = 0; j < tags.length(); j++) {
                    String t = tags.optString(j, "");
                    if (!t.isEmpty()) tl.add(t);
                }
                if (!tl.isEmpty()) saveTagsFor(u, local, tl);
            }
            long ts = o.optLong("timestamp", o.optLong("createdAt", 0));
            if (ts > 0) saveTimeFor(u, local, ts);
            String src = o.optString("source", "");
            if (!src.isEmpty()) saveSourceFor(u, local, src);
            if (o.has("active")) saveActiveFor(u, local, o.optBoolean("active", true));
        }
        if (berubah) saveList(opk(u, B_LOCAL), lokal);
        // Hitung hasil nyata dari daftar yang terbaca sesudah penggabungan.
        Set<String> tampilSesudah = new HashSet<>();
        for (String a : daftarAlamatAkun(u)) tampilSesudah.add(localPartOf(a));
        int baruNyata = 0;
        for (String l : tampilSesudah) {
            if (!tampilSebelum.contains(l)) baruNyata++;
        }
        h.alamatBaru += baruNyata;
        h.alamatDilewati += diproses - baruNyata;
    }

    /**
     * Gabung daftar alamat kirim bentuk ekstensi ke satu akun. Entri
     * ekstensi memakai kunci "recipientEmail" + "alias"; di aplikasi
     * bentuknya "original_recipient" + "reverse_alias", jadi diterjemahkan
     * saat digabung. Kunci pencocokan: alamat penerima.
     */
    private void gabungAliasEkstensi(String u, JSONArray arr, HasilImpor h) {
        if (arr == null) return;
        JSONArray lama = loadReverseFor(u);
        Set<String> penerimaAda = new HashSet<>();
        for (int i = 0; i < lama.length(); i++) {
            JSONObject o = lama.optJSONObject(i);
            if (o != null) {
                String p = o.optString("original_recipient", "");
                if (!p.isEmpty()) penerimaAda.add(p.toLowerCase());
            }
        }
        JSONArray gabungan = new JSONArray();
        for (int i = 0; i < lama.length(); i++) gabungan.put(lama.opt(i));
        boolean berubah = false;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) { h.aliasDilewati++; continue; }
            String penerima = o.optString("recipientEmail",
                    o.optString("original_recipient", "")).trim();
            String alias = o.optString("alias",
                    o.optString("reverse_alias", "")).trim();
            if (penerima.isEmpty() || alias.isEmpty()) { h.aliasDilewati++; continue; }
            if (!penerimaAda.add(penerima.toLowerCase())) { h.aliasDilewati++; continue; }
            JSONObject baru = new JSONObject();
            try {
                baru.put("reverse_alias", alias);
                baru.put("original_recipient", penerima);
                baru.put("sender_address", u + "@duck.com");
                long ts = o.optLong("timestamp", o.optLong("created_at", 0));
                baru.put("created_at", ts > 0 ? ts : System.currentTimeMillis());
            } catch (Exception ignored) { }
            gabungan.put(baru);
            berubah = true;
            h.aliasBaru++;
        }
        if (berubah) saveReverseFor(u, gabungan);
    }
}
