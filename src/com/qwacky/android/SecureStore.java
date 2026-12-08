package com.qwacky.android;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Menyimpan token dalam keadaan terenkripsi.
 * Kuncinya dibuat dan disimpan oleh Android Keystore (tidak pernah keluar
 * dari pengaman perangkat); yang disimpan di SharedPreferences hanya
 * hasil enkripsi AES/GCM (IV + ciphertext, base64). Token mentah tidak
 * pernah ditulis ke penyimpanan.
 *
 * Versi 1.0: penyimpanan per akun. Setiap akun punya tiga berkas
 * terenkripsi sendiri - token masuk, token API, dan data dashboard -
 * disimpan dengan kunci bernama akun itu. Cara lama (satu akun, kunci
 * tanpa nama) dipertahankan supaya data versi 0.6 bisa dipindahkan
 * otomatis ke skema baru tanpa menghilangkan sesi user.
 */
public class SecureStore {

    private static final String PREFS = "qwacky_secure";
    private static final String KEY_TOKEN = "token_enc";
    private static final String KEY_API_TOKEN = "api_token_enc";
    private static final String KEY_DASHBOARD = "dashboard_enc";
    private static final String KEY_ALIAS = "qwacky_token_key";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";

    private final SharedPreferences prefs;

    SecureStore(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private SecretKey getOrCreateKey() throws Exception {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (ks.containsAlias(KEY_ALIAS)) {
            return (SecretKey) ks.getKey(KEY_ALIAS, null);
        }
        KeyGenerator gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        gen.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build());
        return gen.generateKey();
    }

    private String encrypt(String plain) throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
        byte[] iv = cipher.getIV();
        byte[] ct = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        return Base64.encodeToString(iv, Base64.NO_WRAP) + ":"
                + Base64.encodeToString(ct, Base64.NO_WRAP);
    }

    /** Mengembalikan isi token, atau null bila belum ada / gagal dibuka. */
    private String decrypt(String packed) {
        if (packed == null) return null;
        try {
            String[] parts = packed.split(":");
            if (parts.length != 2) return null;
            byte[] iv = Base64.decode(parts[0], Base64.NO_WRAP);
            byte[] ct = Base64.decode(parts[1], Base64.NO_WRAP);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), new GCMParameterSpec(128, iv));
            return new String(cipher.doFinal(ct), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    // ---------- per akun (versi 1.0) ----------

    private static String kunciAkun(String dasar, String user) {
        return dasar + "::" + user;
    }

    void saveTokenFor(String user, String token) throws Exception {
        prefs.edit().putString(kunciAkun(KEY_TOKEN, user), encrypt(token)).apply();
    }

    String loadTokenFor(String user) {
        if (user == null) return null;
        return decrypt(prefs.getString(kunciAkun(KEY_TOKEN, user), null));
    }

    void saveApiTokenFor(String user, String apiToken) throws Exception {
        prefs.edit().putString(kunciAkun(KEY_API_TOKEN, user), encrypt(apiToken)).apply();
    }

    String loadApiTokenFor(String user) {
        if (user == null) return null;
        return decrypt(prefs.getString(kunciAkun(KEY_API_TOKEN, user), null));
    }

    void saveDashboardFor(String user, String json) throws Exception {
        prefs.edit().putString(kunciAkun(KEY_DASHBOARD, user), encrypt(json)).apply();
    }

    String loadDashboardFor(String user) {
        if (user == null) return null;
        return decrypt(prefs.getString(kunciAkun(KEY_DASHBOARD, user), null));
    }

    /**
     * Hapus HANYA kunci sesi satu akun (token masuk + token API).
     * Dipakai saat keluar akun atau sesi berakhir: data lokal akun itu
     * (riwayat, catatan, label, data dashboard tersimpan) TIDAK ikut
     * terhapus, jadi setelah masuk lagi semuanya tampil kembali.
     * Versi 2.0 - perbaikan catatan revisi 1.
     */
    void removeSessionFor(String user) {
        if (user == null) return;
        prefs.edit()
                .remove(kunciAkun(KEY_TOKEN, user))
                .remove(kunciAkun(KEY_API_TOKEN, user))
                .apply();
    }

    /** Hapus semua berkas terenkripsi milik satu akun. */
    void removeAccount(String user) {
        if (user == null) return;
        prefs.edit()
                .remove(kunciAkun(KEY_TOKEN, user))
                .remove(kunciAkun(KEY_API_TOKEN, user))
                .remove(kunciAkun(KEY_DASHBOARD, user))
                .apply();
    }

    // ---------- cara lama, satu akun (untuk pemindahan data 0.6) ----------

    void saveToken(String token) throws Exception {
        prefs.edit().putString(KEY_TOKEN, encrypt(token)).apply();
    }

    String loadToken() {
        return decrypt(prefs.getString(KEY_TOKEN, null));
    }

    void saveApiToken(String apiToken) throws Exception {
        prefs.edit().putString(KEY_API_TOKEN, encrypt(apiToken)).apply();
    }

    String loadApiToken() {
        return decrypt(prefs.getString(KEY_API_TOKEN, null));
    }

    void saveDashboard(String json) throws Exception {
        prefs.edit().putString(KEY_DASHBOARD, encrypt(json)).apply();
    }

    String loadDashboard() {
        return decrypt(prefs.getString(KEY_DASHBOARD, null));
    }

    boolean hasLegacySession() {
        return prefs.contains(KEY_TOKEN);
    }

    /** Hapus berkas cara lama setelah dipindahkan ke skema per akun. */
    void clearLegacy() {
        prefs.edit().remove(KEY_TOKEN).remove(KEY_API_TOKEN).remove(KEY_DASHBOARD).apply();
    }

    /** Hapus semua token sekaligus (dipakai saat sesi habis total). */
    void clearAll() {
        prefs.edit().clear().apply();
    }
}
