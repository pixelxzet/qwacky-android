# Qwacky untuk Android

Klien Android untuk **DuckDuckGo Email Protection**: buat dan kelola alamat
samaran `@duck.com` dari HP, tanpa membuka browser.

> **Penting:** ini aplikasi **tidak resmi** yang dibuat oleh komunitas.
> Qwacky untuk Android **bukan** aplikasi resmi DuckDuckGo dan tidak
> berafiliasi dengan DuckDuckGo. Layanan Email Protection-nya sendiri adalah
> milik DuckDuckGo; aplikasi ini hanya alat untuk memakainya. Akun
> DuckDuckGo hanya bisa dibuat lewat aplikasi/situs resmi DuckDuckGo.

## Fitur utama

- Masuk dengan akun DuckDuckGo (kode masuk 4 kata lewat email)
- Buat alamat `@duck.com` baru — otomatis tersalin setelah berhasil dibuat
- Nyalakan/matikan tiap alamat, beri catatan dan label, cari dan urutkan
- Sampah: alamat yang dibuang tersimpan 30 hari dan bisa dipulihkan
- Buat alamat kirim (untuk mengirim email dari alamat samaran)
- Cadangkan & pulihkan data — berkas cadangannya cocok dengan format
  cadangan ekstensi Qwacky asli, jadi data bisa berpindah dua arah
- Banyak akun, dipakai bergantian
- Isi otomatis (Autofill) Android untuk kolom email di aplikasi lain
- Bahasa Indonesia dan English, tema terang/gelap/ikut HP
- Hanya 2 izin: `INTERNET` dan `ACCESS_NETWORK_STATE`

Aplikasi ini **hanya berbicara ke peladen DuckDuckGo**
(`quack.duckduckgo.com`) — tidak ada peladen lain, tidak ada pelacakan.
Kunci masuk disimpan terenkripsi di HP dengan Android Keystore.

## Cara membangun (build)

Tanpa Gradle dan tanpa pustaka luar — hanya perkakas bawaan Android SDK.

Syarat:

- JDK 17 (atur `JAVA_HOME` bila `javac` tidak ada di PATH)
- Android SDK dengan platform `android-34` dan build-tools
  (atur `ANDROID_SDK_ROOT` atau `ANDROID_HOME`)

Lalu jalankan:

```bash
./build.sh
```

Hasilnya: berkas `qwacky.apk` di folder ini, sudah ditandatangani dengan
kunci debug yang dibuat otomatis pada bangun pertama (`debug.keystore`,
sudah masuk `.gitignore` — jangan dibagikan). Untuk rilis resmi, tandatangani
ulang APK dengan kunci milikmu sendiri memakai `apksigner`.

## Cara memasang

1. Pindahkan `qwacky.apk` ke HP Android (Android 8.0 ke atas).
2. Buka berkasnya dan izinkan pemasangan dari sumber itu bila HP bertanya.
3. Buka aplikasi, masuk dengan nama pengguna DuckDuckGo kamu
   (misalnya `namakamu` untuk alamat `namakamu@duck.com`), lalu isi kode
   4 kata yang dikirim ke email aslimu.
4. Belum punya akun? Ketuk **Buat sekarang** di layar Masuk — pendaftaran
   hanya bisa dilakukan lewat aplikasi resmi DuckDuckGo.

## Kredit

Versi Android ini adalah karya turunan dari proyek sumber terbuka
**Qwacky** oleh **Lanshuns**:
<https://github.com/Lanshuns/Qwacky> — dilisensikan dengan Lisensi MIT
(lihat berkas `LICENSE`). Terima kasih kepada proyek aslinya.

---

# Qwacky for Android (English)

An Android client for **DuckDuckGo Email Protection**: create and manage
`@duck.com` alias addresses from your phone, without opening a browser.

> **Please note:** this is an **unofficial**, community-made app. Qwacky for
> Android is **not** an official DuckDuckGo app and is not affiliated with
> DuckDuckGo. The Email Protection service itself belongs to DuckDuckGo;
> this app is only a tool to use it. A DuckDuckGo account can only be
> created through DuckDuckGo's official app/website.

## Main features

- Sign in with your DuckDuckGo account (4-word sign-in code by email)
- Generate new `@duck.com` addresses — copied automatically on success
- Enable/disable each address, add notes and labels, search and sort
- Trash: deleted addresses are kept for 30 days and can be restored
- Create send addresses (to send mail from an alias)
- Backup & restore — the backup format matches the original Qwacky
  extension's backups, so data moves both ways
- Multiple accounts, used one at a time
- Android Autofill for email fields in other apps
- Indonesian and English UI, light/dark/follow-system theme
- Only 2 permissions: `INTERNET` and `ACCESS_NETWORK_STATE`

This app **only talks to DuckDuckGo's server** (`quack.duckduckgo.com`) —
no other servers, no tracking. Sign-in keys are stored encrypted on the
phone using the Android Keystore.

## Building

No Gradle and no external libraries — only the standard Android SDK tools.

Requirements:

- JDK 17 (set `JAVA_HOME` if `javac` is not on your PATH)
- Android SDK with platform `android-34` and build-tools
  (set `ANDROID_SDK_ROOT` or `ANDROID_HOME`)

Then run:

```bash
./build.sh
```

Output: `qwacky.apk` in this folder, signed with a debug key that is
generated automatically on the first build (`debug.keystore`, already in
`.gitignore` — never share it). For an official release, re-sign the APK
with your own key using `apksigner`.

## Installing

1. Copy `qwacky.apk` to an Android phone (Android 8.0 or newer).
2. Open the file and allow installation from that source if asked.
3. Open the app, sign in with your DuckDuckGo username (for example
   `yourname` for the address `yourname@duck.com`), then enter the 4-word
   code sent to your real email.
4. No account yet? Tap **Create now** on the sign-in screen — sign-up is
   only possible through DuckDuckGo's official app.

## Credits

This Android version is a derivative work of the open-source **Qwacky**
project by **Lanshuns**: <https://github.com/Lanshuns/Qwacky> — licensed
under the MIT License (see the `LICENSE` file). Thanks to the original
project.
