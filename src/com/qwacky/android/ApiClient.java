package com.qwacky.android;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

/**
 * Panggilan ke API DuckDuckGo Email Protection.
 * Endpoint, header, dan cara baca respons mengikuti persis kode asli
 * (AuthService.ts di ekstensi Qwacky). Semua method harus dipanggil
 * dari thread latar, bukan thread utama.
 */
public class ApiClient {

    /** Bahasa tampilan terpilih di aplikasi (diatur MainActivity):
     *  false = Indonesia, true = English. Pesan galat kelas ini sampai
     *  ke pengguna, jadi ikut bahasa itu lewat bantuan m(). */
    static boolean INGGRIS = false;

    private static String m(String id, String en) {
        return INGGRIS ? en : id;
    }

    static final String BASE = "https://quack.duckduckgo.com";
    // String User-Agent persis seperti yang dipakai kode asli.
    static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.0.0 Safari/537.36";

    static class ApiException extends Exception {
        final int statusCode;
        ApiException(int statusCode, String message) {
            super(message);
            this.statusCode = statusCode;
        }
    }

    private static String enc(String s) throws Exception {
        return URLEncoder.encode(s, "UTF-8");
    }

    private static HttpURLConnection open(String urlStr, String method, String token) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(20000);
        conn.setRequestProperty("User-Agent", USER_AGENT);
        if (token != null) {
            conn.setRequestProperty("Authorization", "Bearer " + token);
        }
        return conn;
    }

    private static String readBody(HttpURLConnection conn) throws IOException {
        InputStream in;
        try {
            in = conn.getInputStream();
        } catch (IOException e) {
            in = conn.getErrorStream();
        }
        if (in == null) return "";
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, "UTF-8"));
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);
        reader.close();
        return sb.toString();
    }

    /** Berhasil = kode 200-299, sama seperti response.ok di kode asli.
     *  Penting: buat alamat dijawab 201 (Created) oleh DuckDuckGo, bukan 200. */
    private static boolean ok(int code) {
        return code >= 200 && code < 300;
    }

    static String pesanKode(int code, String konteks) {
        if (code == 401) return m("Sesi masuk sudah habis. Silakan masuk lagi.",
                "Your sign-in session has expired. Please sign in again.");
        if (code == 403) return m("Permintaan ditolak oleh DuckDuckGo.",
                "The request was rejected by DuckDuckGo.");
        if (code == 404) return m("Alamat ini tidak ditemukan di akun kamu.",
                "This address was not found in your account.");
        if (code == 429) return m("Terlalu banyak permintaan. Tunggu sebentar, lalu coba lagi.",
                "Too many requests. Wait a moment, then try again.");
        return konteks + ". " + m("Coba lagi nanti.", "Please try again later.");
    }

    /** Endpoint 1: minta kode masuk (OTP) dikirim ke email pengguna. */
    static void requestOtp(String username) throws Exception {
        HttpURLConnection conn = open(BASE + "/api/auth/loginlink?user=" + enc(username), "GET", null);
        int code = conn.getResponseCode();
        readBody(conn);
        conn.disconnect();
        if (!ok(code)) {
            if (code == 429) throw new ApiException(code, m("Terlalu banyak permintaan. Tunggu sebentar, lalu coba lagi.",
                    "Too many requests. Wait a moment, then try again."));
            if (code == 401 || code == 404) throw new ApiException(code, m("Nama pengguna tidak ditemukan. Periksa lagi ejaannya.",
                    "Username not found. Check the spelling and try again."));
            throw new ApiException(code, m("Kode masuk gagal diminta. Coba lagi nanti.",
                    "The sign-in code could not be requested. Please try again later."));
        }
    }

    /** Endpoint 2: tukar kode masuk (passphrase 4 kata) dengan token. */
    static String login(String username, String otp) throws Exception {
        HttpURLConnection conn = open(BASE + "/api/auth/login?otp=" + enc(otp) + "&user=" + enc(username), "GET", null);
        int code = conn.getResponseCode();
        String body = readBody(conn);
        conn.disconnect();
        if (code == 429) throw new ApiException(code, m("Terlalu banyak percobaan. Tunggu sebentar, lalu coba lagi.",
                "Too many attempts. Wait a moment, then try again."));
        if (!ok(code)) throw new ApiException(code, m("Kode masuk salah atau sudah kedaluwarsa. Periksa lagi kode dari email kamu.",
                "The sign-in code is wrong or has expired. Check the code in your email again."));
        JSONObject json = new JSONObject(body);
        String token = json.optString("token", "");
        if (token.isEmpty()) {
            // Sama seperti kode asli: JSON tanpa field token = passphrase salah.
            throw new ApiException(0, m("Kode masuk salah. Periksa lagi kode dari email kamu.",
                    "The sign-in code is wrong. Check the code in your email again."));
        }
        return token;
    }

    /** Endpoint 3: ambil data dashboard (UserData) dengan token. */
    static JSONObject dashboard(String token) throws Exception {
        HttpURLConnection conn = open(BASE + "/api/email/dashboard", "GET", token);
        int code = conn.getResponseCode();
        String body = readBody(conn);
        conn.disconnect();
        if (!ok(code)) throw new ApiException(code, pesanKode(code,
                m("Data akun gagal dimuat", "Account data could not be loaded")));
        return new JSONObject(body);
    }

    /** Endpoint 4: buat alamat @duck.com baru. Mengembalikan nilai address apa adanya. */
    static String generateAddress(String token) throws Exception {
        HttpURLConnection conn = open(BASE + "/api/email/addresses", "POST", token);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        OutputStream out = conn.getOutputStream();
        out.write(new byte[0]);
        out.close();
        int code = conn.getResponseCode();
        String body = readBody(conn);
        conn.disconnect();
        if (!ok(code)) throw new ApiException(code, pesanKode(code,
                m("Alamat baru gagal dibuat", "The new address could not be created")));
        JSONObject json = new JSONObject(body);
        String address = json.optString("address", "");
        if (address.isEmpty()) throw new ApiException(0, m("Jawaban dari DuckDuckGo tidak berisi alamat. Coba lagi.",
                "DuckDuckGo's reply did not contain an address. Try again."));
        return address;
    }

    /** Endpoint 5: periksa status aktif sebuah alamat (bagian lokal saja). */
    static boolean getAddressStatus(String token, String localPart) throws Exception {
        HttpURLConnection conn = open(BASE + "/api/email/addresses?address=" + enc(localPart), "GET", token);
        int code = conn.getResponseCode();
        String body = readBody(conn);
        conn.disconnect();
        if (!ok(code)) throw new ApiException(code, pesanKode(code,
                m("Status alamat gagal diperiksa", "The address status could not be checked")));
        JSONObject json = new JSONObject(body);
        if (!json.has("active")) throw new ApiException(0, m("Jawaban dari DuckDuckGo tidak berisi status alamat.",
                "DuckDuckGo's reply did not contain the address status."));
        return json.getBoolean("active");
    }

    /** Endpoint 6: hidupkan/matikan sebuah alamat (bagian lokal saja). */
    static boolean setAddressStatus(String token, String localPart, boolean active) throws Exception {
        String url = BASE + "/api/email/addresses?address=" + enc(localPart) + "&active=" + (active ? "true" : "false");
        HttpURLConnection conn = open(url, "PUT", token);
        int code = conn.getResponseCode();
        String body = readBody(conn);
        conn.disconnect();
        if (!ok(code)) throw new ApiException(code, pesanKode(code,
                m("Status alamat gagal diubah", "The address status could not be changed")));
        JSONObject json = new JSONObject(body);
        if (!json.has("active")) throw new ApiException(0, m("Jawaban dari DuckDuckGo tidak berisi status alamat.",
                "DuckDuckGo's reply did not contain the address status."));
        return json.getBoolean("active");
    }
}
