<p align="center">
  <img src="res/drawable-xxxhdpi/ic_launcher_foreground.png" width="120" alt="Ikon Qwacky">
</p>

<h1 align="center">Qwacky untuk Android</h1>

<p align="center">
  Buat dan kelola alamat samaran <b>@duck.com</b> dari HP — tanpa membuka browser.
</p>

<p align="center">
  <a href="https://github.com/pixelxzet/qwacky-android/releases/tag/v1.0"><img src="https://img.shields.io/badge/version-1.0-orange" alt="Versi 1.0"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="Lisensi MIT"></a>
  <img src="https://img.shields.io/badge/platform-Android%208.0%2B-green" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/status-unofficial%20client-yellow" alt="Klien tidak resmi">
</p>

<p align="center">
  <a href="https://github.com/pixelxzet/qwacky-android/releases/tag/v1.0"><b>⬇️ Unduh APK</b></a> •
  <a href="#fitur">Fitur</a> •
  <a href="#cara-membangun">Cara membangun</a> •
  <a href="#english">English</a>
</p>

---

> [!IMPORTANT]
> Ini aplikasi **tidak resmi** yang dibuat oleh komunitas. Qwacky untuk
> Android **bukan** aplikasi resmi DuckDuckGo dan tidak berafiliasi dengan
> DuckDuckGo. Layanan Email Protection-nya sendiri adalah milik DuckDuckGo;
> aplikasi ini hanya alat untuk memakainya. Akun DuckDuckGo hanya bisa dibuat
> lewat aplikasi/situs resmi DuckDuckGo.

## Fitur

### 📬 Alamat

- **Buat alamat `@duck.com` baru** — otomatis tersalin setelah berhasil dibuat
- **Nyalakan/matikan** tiap alamat, kapan pun
- **Buat alamat kirim** — untuk mengirim email dari alamat samaran
- **Isi otomatis (Autofill)** Android untuk kolom email di aplikasi lain

### 🗂️ Mengelola

- Beri **catatan dan label** pada tiap alamat, lalu **cari dan urutkan**
- **Sampah**: alamat yang dibuang tersimpan 30 hari dan bisa dipulihkan

### 💾 Data & akun

- **Masuk** dengan akun DuckDuckGo (kode masuk 4 kata lewat email)
- **Banyak akun**, dipakai bergantian
- **Cadangkan & pulihkan** data — berkas cadangannya cocok dengan format
  cadangan ekstensi Qwacky asli, jadi data bisa berpindah dua arah

### 🎨 Tampilan

- Bahasa **Indonesia** dan **English**
- Tema **terang / gelap / ikut HP**

---

## 🔒 Keamanan & privasi

- Aplikasi ini **hanya berbicara ke peladen DuckDuckGo**
  (`quack.duckduckgo.com`) — tidak ada peladen lain, **tidak ada pelacakan**
- Kunci masuk disimpan **terenkripsi** di HP dengan Android Keystore
- Hanya meminta **2 izin**: `INTERNET` dan `ACCESS_NETWORK_STATE`

---

## Cara membangun

Tanpa Gradle dan tanpa pustaka luar — hanya perkakas bawaan Android SDK.

| Yang dibutuhkan | Keterangan |
| --- | --- |
| **JDK 17** | Atur `JAVA_HOME` bila `javac` tidak ada di PATH |
| **Android SDK** | Platform `android-34` dan build-tools; atur `ANDROID_SDK_ROOT` atau `ANDROID_HOME` |

Lalu jalankan:

```bash
./build.sh
```

Hasilnya: berkas `qwacky.apk` di folder ini, sudah ditandatangani dengan
kunci debug yang dibuat otomatis pada bangun pertama (`debug.keystore`,
sudah masuk `.gitignore` — jangan dibagikan). Untuk rilis resmi, tandatangani
ulang APK dengan kunci milikmu sendiri memakai `apksigner`.

---

## Cara memasang

1. Pindahkan `qwacky.apk` ke HP Android (Android 8.0 ke atas).
2. Buka berkasnya dan izinkan pemasangan dari sumber itu bila HP bertanya.
3. Buka aplikasi, masuk dengan nama pengguna DuckDuckGo kamu
   (misalnya `namakamu` untuk alamat `namakamu@duck.com`), lalu isi kode
   4 kata yang dikirim ke email aslimu.
4. Belum punya akun? Ketuk **Buat sekarang** di layar Masuk — pendaftaran
   hanya bisa dilakukan lewat aplikasi resmi DuckDuckGo.

---

## Kredit & lisensi

Versi Android ini adalah karya turunan dari proyek sumber terbuka
**Qwacky** oleh **Lanshuns**: <https://github.com/Lanshuns/Qwacky> —
dilisensikan dengan Lisensi MIT (lihat berkas `LICENSE`).
Terima kasih kepada proyek aslinya.

---
---

<a name="english"></a>

<p align="center">
  <img src="res/drawable-xxxhdpi/ic_launcher_foreground.png" width="120" alt="Qwacky icon">
</p>

<h1 align="center">Qwacky for Android</h1>

<p align="center">
  Create and manage <b>@duck.com</b> alias addresses from your phone — without opening a browser.
</p>

<p align="center">
  <a href="https://github.com/pixelxzet/qwacky-android/releases/tag/v1.0"><img src="https://img.shields.io/badge/version-1.0-orange" alt="Version 1.0"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="MIT License"></a>
  <img src="https://img.shields.io/badge/platform-Android%208.0%2B-green" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/status-unofficial%20client-yellow" alt="Unofficial client">
</p>

<p align="center">
  <a href="https://github.com/pixelxzet/qwacky-android/releases/tag/v1.0"><b>⬇️ Download the APK</b></a> •
  <a href="#features">Features</a> •
  <a href="#building">Building</a>
</p>

---

> [!IMPORTANT]
> This is an **unofficial**, community-made app. Qwacky for Android is
> **not** an official DuckDuckGo app and is not affiliated with DuckDuckGo.
> The Email Protection service itself belongs to DuckDuckGo; this app is
> only a tool to use it. A DuckDuckGo account can only be created through
> DuckDuckGo's official app/website.

## Features

### 📬 Addresses

- **Generate new `@duck.com` addresses** — copied automatically on success
- **Enable/disable** each address at any time
- **Create send addresses** — to send mail from an alias
- Android **Autofill** for email fields in other apps

### 🗂️ Organizing

- Add **notes and labels** to each address, then **search and sort**
- **Trash**: deleted addresses are kept for 30 days and can be restored

### 💾 Data & accounts

- **Sign in** with your DuckDuckGo account (4-word sign-in code by email)
- **Multiple accounts**, used one at a time
- **Backup & restore** — the backup format matches the original Qwacky
  extension's backups, so data moves both ways

### 🎨 Appearance

- **Indonesian** and **English** UI
- **Light / dark / follow-system** theme

---

## 🔒 Security & privacy

- This app **only talks to DuckDuckGo's server**
  (`quack.duckduckgo.com`) — no other servers, **no tracking**
- Sign-in keys are stored **encrypted** on the phone using the Android Keystore
- Only **2 permissions**: `INTERNET` and `ACCESS_NETWORK_STATE`

---

## Building

No Gradle and no external libraries — only the standard Android SDK tools.

| Requirement | Notes |
| --- | --- |
| **JDK 17** | Set `JAVA_HOME` if `javac` is not on your PATH |
| **Android SDK** | Platform `android-34` and build-tools; set `ANDROID_SDK_ROOT` or `ANDROID_HOME` |

Then run:

```bash
./build.sh
```

Output: `qwacky.apk` in this folder, signed with a debug key that is
generated automatically on the first build (`debug.keystore`, already in
`.gitignore` — never share it). For an official release, re-sign the APK
with your own key using `apksigner`.

---

## Installing

1. Copy `qwacky.apk` to an Android phone (Android 8.0 or newer).
2. Open the file and allow installation from that source if asked.
3. Open the app, sign in with your DuckDuckGo username (for example
   `yourname` for the address `yourname@duck.com`), then enter the 4-word
   code sent to your real email.
4. No account yet? Tap **Create now** on the sign-in screen — sign-up is
   only possible through DuckDuckGo's official app.

---

## Credits & license

This Android version is a derivative work of the open-source **Qwacky**
project by **Lanshuns**: <https://github.com/Lanshuns/Qwacky> — licensed
under the MIT License (see the `LICENSE` file). Thanks to the original
project.
