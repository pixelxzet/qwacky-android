<p align="center">
  <img src="res/drawable-xxxhdpi/ic_launcher_foreground.png" width="120" alt="Ikon Qwacky">
</p>

<h1 align="center">Qwacky untuk Android</h1>

<p align="center">
  Rumah untuk semua alias <b>@duck.com</b> kamu — buat, kelola, dan kirim email langsung dari HP.
</p>

<p align="center">
  🇮🇩 <a href="#qwacky-untuk-android">Indonesia</a> • 🇬🇧 <a href="#english">English</a>
</p>

<p align="center">
  <a href="https://github.com/pixelxzet/qwacky-android/releases/tag/v1.1"><img src="https://img.shields.io/badge/version-1.1-orange" alt="Versi 1.1"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="Lisensi MIT"></a>
  <img src="https://img.shields.io/badge/platform-Android%208.0%2B-green" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/status-unofficial%20client-yellow" alt="Klien tidak resmi">
</p>

> [!IMPORTANT]
> Ini aplikasi **tidak resmi** buatan komunitas — bukan aplikasi resmi DuckDuckGo.

## Tentang

Qwacky adalah aplikasi pendamping untuk
[DuckDuckGo Email Protection](https://duckduckgo.com/email). Dengan alias
`@duck.com`, kamu bisa mendaftar di mana saja tanpa menunjukkan alamat email
aslimu — email yang masuk ke alias diteruskan ke email aslimu, dan aliasnya
bisa kamu matikan kapan pun.

Aplikasi ini dibuat ulang khusus untuk Android dari ekstensi Qwacky di
browser, supaya semua aliasmu rapi di satu tempat di HP.

## Fitur

- **Buat alias sekali ketuk** — alias baru langsung tersalin, siap ditempel
- **Hidupkan / matikan alias** — hentikan email ke satu alias tanpa menghapusnya
- **Catatan, label, dan pencarian** — alias gampang ditemukan lagi
- **Sampah 30 hari** — alias yang dibuang masih bisa dipulihkan, tidak hilang karena salah pencet
- **Kirim email dari alias** — balas atau kirim email tanpa menunjukkan alamat email aslimu
- **Banyak akun** — simpan beberapa akun DuckDuckGo dan pakai bergantian
- **Cadangan & pulihkan** — berkas cadangan cocok dengan ekstensi Qwacky asli
- **Statistik & isi otomatis** — ringkasan pemakaian dihitung di HP; alias muncul saat mengisi kolom email di aplikasi lain
- **Bahasa Indonesia / English**, tema terang, gelap, atau ikut HP
- **Periksa pembaruan** — tombol di halaman Tentang mengecek versi terbaru ke GitHub

## Buat akun DuckDuckGo

Belum punya akun `@duck.com`? Akun hanya bisa dibuat lewat aplikasi atau
situs resmi DuckDuckGo — Qwacky tidak bisa mendaftarkannya untukmu. Di
Android, caranya:

1. Pasang aplikasi resmi **DuckDuckGo** dari Play Store
2. Buka **Pengaturan → Email Protection**
3. Pilih nama `@duck.com` yang kamu mau, misalnya `namakamu@duck.com`
4. Masukkan alamat email aslimu, lalu verifikasi lewat kode atau tautan yang dikirim ke email itu

Tidak mau pasang aplikasi lain? Buat akun lewat browser di
[duckduckgo.com/email](https://duckduckgo.com/email/).

Setelah akun jadi, buka Qwacky dan masuk dengan nama penggunamu (cukup
`namakamu`, tanpa `@duck.com`) dan kode 4 kata yang dikirim ke alamat email
aslimu.

## Pasang

Unduh **`qwacky-1.1.apk`** dari
[halaman Release](https://github.com/pixelxzet/qwacky-android/releases/tag/v1.1),
buka berkasnya di HP (Android 8.0 ke atas), lalu masuk seperti di atas.
Memasang versi baru menimpa versi lama — akun dan aliasmu tetap utuh.

> [!TIP]
> **Kalau Play Protect menghalangi:** itu wajar untuk APK dari luar Play
> Store. Kamu bisa mematikan sementara pemindaiannya di **Play Store →
> foto profil → Play Protect → roda gigi**, lalu matikan **"Pindai aplikasi
> dengan Play Protect"**. Pasang APK-nya, lalu **nyalakan lagi**
> pemindaiannya. Keputusan akhir tetap di tanganmu.

## Privasi

- Aplikasi hanya berbicara ke DuckDuckGo (`quack.duckduckgo.com`) untuk aliasmu, dan ke GitHub hanya saat kamu mengetuk **Periksa pembaruan**
- Semua data tersimpan di HP kamu — tanpa peladen, tanpa analitik, tanpa pelacakan
- Kunci masuk tersimpan terenkripsi di HP (Android Keystore)
- Hanya 2 izin: internet dan status jaringan

## Pengembangan

Tanpa Gradle, tanpa pustaka luar. Butuh **JDK 17** dan **Android SDK**
(platform `android-34` + build-tools), lalu:

```bash
git clone https://github.com/pixelxzet/qwacky-android.git
cd qwacky-android
./build.sh
```

Hasilnya `qwacky.apk`, ditandatangani kunci debug yang dibuat otomatis
(`debug.keystore` — jangan dibagikan). Untuk rilis sendiri, tandatangani
ulang dengan kuncimu memakai `apksigner`.

## Kredit & lisensi

Versi Android ini dikembangkan oleh **pixelxzet**, berdasarkan proyek
sumber terbuka **Qwacky** karya **Lanshuns**
(<https://github.com/Lanshuns/Qwacky>), berlisensi MIT (lihat `LICENSE`).

Bantu proyek ini: beri ⭐ pada repositori, atau laporkan masalah dan usulan
lewat [Issues](https://github.com/pixelxzet/qwacky-android/issues).

---
---

<a id="english"></a>

<h1 align="center">Qwacky for Android</h1>

<p align="center">
  A home for all your <b>@duck.com</b> aliases — create, manage, and send from them right on your phone.
</p>

<p align="center">
  🇮🇩 <a href="#qwacky-untuk-android">Indonesia</a> • 🇬🇧 <a href="#english">English</a>
</p>

<p align="center">
  <a href="https://github.com/pixelxzet/qwacky-android/releases/tag/v1.1"><img src="https://img.shields.io/badge/version-1.1-orange" alt="Version 1.1"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="MIT License"></a>
  <img src="https://img.shields.io/badge/platform-Android%208.0%2B-green" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/status-unofficial%20client-yellow" alt="Unofficial client">
</p>

> [!IMPORTANT]
> This is an **unofficial**, community-made app — not an official DuckDuckGo app.

## About

Qwacky is a companion app for
[DuckDuckGo Email Protection](https://duckduckgo.com/email). With an
`@duck.com` alias you can sign up anywhere without showing your real email
address — mail sent to the alias is forwarded to your real inbox, and you
can turn the alias off whenever you like.

This app was rebuilt for Android from the Qwacky browser extension, so all
your aliases live in one tidy place on your phone.

## Features

- **One-tap aliases** — a new alias is copied for you, ready to paste
- **Turn aliases on / off** — stop mail to one alias without deleting it
- **Notes, labels, and search** — find any alias again in seconds
- **30-day trash** — removed aliases can still be restored, nothing is lost by a stray tap
- **Send from an alias** — reply or send mail without showing your real email address
- **Multiple accounts** — keep several DuckDuckGo accounts and switch between them
- **Backup & restore** — backup files match the original Qwacky extension
- **Statistics & Autofill** — usage summary worked out on your phone; aliases appear when you fill in an email field in another app
- **Indonesian / English**, light, dark, or follow-system theme
- **Check for updates** — a button on the About page asks GitHub for the latest version

## Create a DuckDuckGo account

No `@duck.com` account yet? Accounts can only be created through
DuckDuckGo's official app or website — Qwacky cannot sign you up. On
Android:

1. Install the official **DuckDuckGo** app from the Play Store
2. Open **Settings → Email Protection**
3. Pick the `@duck.com` name you want, for example `yourname@duck.com`
4. Enter your real email address, then verify with the code or link sent to that inbox

Rather not install another app? Create the account in your browser at
[duckduckgo.com/email](https://duckduckgo.com/email/).

Once your account is ready, open Qwacky and sign in with your username
(just `yourname`, without `@duck.com`) and the 4-word code sent to your
real email address.

## Install

Download **`qwacky-1.1.apk`** from the
[Releases page](https://github.com/pixelxzet/qwacky-android/releases/tag/v1.1),
open it on your phone (Android 8.0 or newer), then sign in as above.
Installing a newer version over an older one keeps your account and
aliases intact.

> [!TIP]
> **If Play Protect gets in the way:** that is normal for an APK from
> outside the Play Store. You can turn its scanning off for a little while
> in **Play Store → your profile picture → Play Protect → the gear icon**,
> then turn off **"Scan apps with Play Protect"**. Install the APK, then
> **turn scanning back on**. The final decision is always yours.

## Privacy

- The app talks to DuckDuckGo (`quack.duckduckgo.com`) for your aliases, and to GitHub only when you tap **Check for updates**
- Everything is stored on your phone — no servers, no analytics, no tracking
- Sign-in keys are stored encrypted on the phone (Android Keystore)
- Only 2 permissions: internet and network state

## Development

No Gradle, no external libraries. You need **JDK 17** and the **Android
SDK** (platform `android-34` + build-tools), then:

```bash
git clone https://github.com/pixelxzet/qwacky-android.git
cd qwacky-android
./build.sh
```

The output is `qwacky.apk`, signed with an automatically generated debug
key (`debug.keystore` — never share it). For your own release, re-sign it
with your own key using `apksigner`.

## Credits & license

This Android version is developed by **pixelxzet**, based on the
open-source **Qwacky** project by **Lanshuns**
(<https://github.com/Lanshuns/Qwacky>), under the MIT License (see
`LICENSE`).

Help the project: star ⭐ the repository, or report problems and ideas
through [Issues](https://github.com/pixelxzet/qwacky-android/issues).
