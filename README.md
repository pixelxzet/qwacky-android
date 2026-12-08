<p align="center">
  <img src="res/drawable-xxxhdpi/ic_launcher_foreground.png" width="120" alt="Ikon Qwacky">
</p>

<h1 align="center">Qwacky untuk Android</h1>

<p align="center">
  Sebuah rumah untuk alamat <b>@duck.com</b> kamu — buat, kelola, dan kirim dari HP Android.
</p>

<p align="center">
  <a href="https://github.com/pixelxzet/qwacky-android/releases/tag/v1.0"><img src="https://img.shields.io/badge/version-1.0-orange" alt="Versi 1.0"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="Lisensi MIT"></a>
  <img src="https://img.shields.io/badge/platform-Android%208.0%2B-green" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/status-unofficial%20client-yellow" alt="Klien tidak resmi">
</p>

<p align="center">
  <a href="#kenapa-qwacky-untuk-android">Kenapa?</a> •
  <a href="#fitur">Fitur</a> •
  <a href="#privasi">Privasi</a> •
  <a href="#pasang">Pasang</a> •
  <a href="#pengembangan">Pengembangan</a> •
  <a href="https://github.com/pixelxzet/qwacky-android/releases/tag/v1.0"><b>Unduh APK</b></a> •
  <a href="#english">English</a>
</p>

> [!IMPORTANT]
> Ini aplikasi **tidak resmi** buatan komunitas — bukan aplikasi resmi
> DuckDuckGo dan tidak berafiliasi dengan DuckDuckGo.

---

## Kenapa Qwacky untuk Android?

[DuckDuckGo Email Protection](https://duckduckgo.com/email) memberi kamu
alamat pribadi `@duck.com` yang meneruskan email ke kotak masuk aslimu
sambil membuang pelacak yang biasa menempel di email. Aplikasi ini adalah
rumah untuk alamat-alamat itu di HP Android kamu.

Cara resmi memperlakukan alamat samaran sebagai sesuatu yang dibuat lalu
dilupakan. Aplikasi ini memperlakukannya sebagai sesuatu yang dikelola:
riwayat alamat yang bisa dicari dan diberi catatan serta label, alamat
kirim beserta riwayatnya, beberapa akun DuckDuckGo yang dipakai bergantian,
sampah yang menyimpan alamat buangan selama 30 hari, dan statistik
pemakaian yang dihitung di HP kamu sendiri. Cadangannya pun cocok dengan
ekstensi Qwacky asli, jadi data bisa berpindah dua arah. Tanpa peladen
tambahan, tanpa analitik.

## Fitur

- **Alamat `@duck.com` baru dalam sekali ketuk:** buat alamat samaran, dan alamatnya langsung tersalin begitu berhasil dibuat
- **Nyalakan atau matikan tiap alamat:** hentikan email ke satu alamat tanpa menghapusnya
- **Riwayat yang bisa dicari:** semua alamat tersimpan rapi, lengkap dengan catatan dan label, dan bisa diurutkan sesukamu
- **Tidak ada yang hilang karena tidak sengaja:** alamat yang dibuang menunggu di sampah selama 30 hari dan bisa dipulihkan
- **Kirim tanpa membuka alamat asli:** ubah alamat tujuan menjadi alamat kirim, lalu kirim email dari alamat samaranmu
- **Beberapa akun DuckDuckGo:** simpan lebih dari satu akun dan pakai bergantian, masing-masing dengan datanya sendiri
- **Angka pemakaianmu, di HP-mu:** statistik alamat yang dibuat dan yang aktif dihitung di HP sendiri, tidak dikirim ke mana pun
- **Datamu bisa pindah:** cadangkan dan pulihkan lewat berkas yang cocok dengan cadangan ekstensi Qwacky asli
- **Isi otomatis Android:** alamat samaran muncul sebagai pilihan saat mengisi kolom email di aplikasi lain
- **Terserah kamu:** matikan riwayat lewat Pengaturan, dan alamat baru tidak akan disimpan — hanya disalin
- **Nyaman dilihat:** tema terang, gelap, atau mengikuti HP, dalam Bahasa Indonesia atau English
- **Masuk yang sederhana:** cukup nama pengguna dan kode 4 kata yang dikirim ke email aslimu

## Privasi

- Hanya berbicara ke DuckDuckGo (`quack.duckduckgo.com`) — tidak ke tempat lain
- Semua data tersimpan di HP kamu, tanpa peladen, tanpa analitik, tanpa pelacakan
- Kunci masuk disimpan terenkripsi dengan Android Keystore
- Hanya meminta 2 izin: `INTERNET` dan `ACCESS_NETWORK_STATE`
- Sumbernya terbuka, jadi semua klaim di sini bisa diperiksa siapa pun

## Pasang

Unduh berkas **`qwacky-1.0.apk`** dari
[halaman Release](https://github.com/pixelxzet/qwacky-android/releases/tag/v1.0),
lalu:

1. Buka berkasnya di HP dan izinkan pemasangan dari sumber itu bila HP bertanya
2. Buka aplikasi, isi nama pengguna DuckDuckGo kamu (misalnya `namakamu` untuk `namakamu@duck.com`)
3. Isi kode 4 kata yang dikirim ke email aslimu — selesai

Butuh HP Android 8.0 ke atas. Belum punya akun DuckDuckGo? Ketuk **Buat
sekarang** di layar Masuk — pendaftaran hanya bisa dilakukan lewat aplikasi
resmi DuckDuckGo.

## Pengembangan

Tanpa Gradle dan tanpa pustaka luar — hanya perkakas bawaan Android SDK.
Yang dibutuhkan: **JDK 17** dan **Android SDK** dengan platform
`android-34` serta build-tools (atur `JAVA_HOME`, dan `ANDROID_SDK_ROOT`
atau `ANDROID_HOME`, bila perkakasnya tidak ditemukan otomatis).

```bash
git clone https://github.com/pixelxzet/qwacky-android.git
cd qwacky-android
./build.sh
```

Hasilnya berkas `qwacky.apk` di folder ini, ditandatangani kunci debug yang
dibuat otomatis pada bangun pertama (`debug.keystore`, sudah masuk
`.gitignore` — jangan dibagikan). Untuk rilis, tandatangani ulang APK dengan
kunci milikmu sendiri memakai `apksigner`.

## Dukung proyek

- **Beri bintang** pada repositori ini — membantu orang lain menemukannya
- **Laporkan masalah atau usulan** lewat [Issues](https://github.com/pixelxzet/qwacky-android/issues) di GitHub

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
  A home for your <b>@duck.com</b> addresses — generate, manage and send from them on your Android phone.
</p>

<p align="center">
  <a href="https://github.com/pixelxzet/qwacky-android/releases/tag/v1.0"><img src="https://img.shields.io/badge/version-1.0-orange" alt="Version 1.0"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="MIT License"></a>
  <img src="https://img.shields.io/badge/platform-Android%208.0%2B-green" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/status-unofficial%20client-yellow" alt="Unofficial client">
</p>

<p align="center">
  <a href="#why-qwacky-for-android">Why?</a> •
  <a href="#features">Features</a> •
  <a href="#privacy">Privacy</a> •
  <a href="#install">Install</a> •
  <a href="#development">Development</a> •
  <a href="https://github.com/pixelxzet/qwacky-android/releases/tag/v1.0"><b>Download the APK</b></a>
</p>

> [!IMPORTANT]
> This is an **unofficial**, community-made app — it is not an official
> DuckDuckGo app and is not affiliated with DuckDuckGo.

---

## Why Qwacky for Android?

[DuckDuckGo Email Protection](https://duckduckgo.com/email) gives you
private `@duck.com` addresses that forward mail to your real inbox while
stripping out the trackers that usually ride along with email. This app is
a home for those addresses on your Android phone.

The official way treats an alias as something you generate and forget.
This app treats it as something you manage: a searchable address history
with notes and labels, send addresses with their own history, several
DuckDuckGo accounts used one at a time, a trash bin that keeps removed
addresses for 30 days, and usage statistics computed on your own phone.
Its backups also match the original Qwacky extension, so your data can
move both ways. No extra servers, no analytics.

## Features

- **A fresh `@duck.com` address in one tap:** generate an alias, and it is copied for you as soon as it is created
- **Turn each address on or off:** stop mail to one address without deleting it
- **A searchable history:** every address kept tidy, with notes and labels, sorted however you like
- **Nothing lost by accident:** removed addresses wait in the trash for 30 days and can be restored
- **Send without showing your real address:** turn any recipient into a send address and mail from your alias
- **Several DuckDuckGo accounts:** keep more than one account and switch between them, each with its own data
- **Your numbers, on your phone:** statistics on addresses created and active are computed on the device and sent nowhere
- **Your data can move:** back up and restore through files that match the original Qwacky extension's backups
- **Android Autofill:** your aliases appear as choices when filling email fields in other apps
- **Your call:** turn history off in Settings and new addresses are only copied, never stored
- **Easy on the eyes:** light, dark or follow-system theme, in Indonesian or English
- **Simple sign-in:** just your username and the 4-word code sent to your real email

## Privacy

- Talks only to DuckDuckGo (`quack.duckduckgo.com`) — nowhere else
- Everything is stored on your phone, with no servers, analytics or tracking
- Sign-in keys are stored encrypted with the Android Keystore
- Only 2 permissions: `INTERNET` and `ACCESS_NETWORK_STATE`
- Open source, so every claim here can be checked by anyone

## Install

Download **`qwacky-1.0.apk`** from the
[Releases page](https://github.com/pixelxzet/qwacky-android/releases/tag/v1.0),
then:

1. Open the file on your phone and allow installation from that source if asked
2. Open the app and enter your DuckDuckGo username (for example `yourname` for `yourname@duck.com`)
3. Enter the 4-word code sent to your real email — done

Needs Android 8.0 or newer. No DuckDuckGo account yet? Tap **Create now**
on the sign-in screen — sign-up is only possible through DuckDuckGo's
official app.

## Development

No Gradle and no external libraries — only the standard Android SDK tools.
You need **JDK 17** and the **Android SDK** with platform `android-34` and
build-tools (set `JAVA_HOME`, and `ANDROID_SDK_ROOT` or `ANDROID_HOME`, if
the tools are not found automatically).

```bash
git clone https://github.com/pixelxzet/qwacky-android.git
cd qwacky-android
./build.sh
```

The output is `qwacky.apk` in this folder, signed with a debug key that is
generated automatically on the first build (`debug.keystore`, already in
`.gitignore` — never share it). For a release, re-sign the APK with your
own key using `apksigner`.

## Support the project

- **Star this repository** — it helps others discover the project
- **Report problems or ideas** through [Issues](https://github.com/pixelxzet/qwacky-android/issues) on GitHub

## Credits & license

This Android version is a derivative work of the open-source **Qwacky**
project by **Lanshuns**: <https://github.com/Lanshuns/Qwacky> — licensed
under the MIT License (see the `LICENSE` file). Thanks to the original
project.
