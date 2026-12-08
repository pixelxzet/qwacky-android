<p align="center">
  <img src="res/drawable-xxxhdpi/ic_launcher_foreground.png" width="120" alt="Ikon Qwacky">
</p>

<h1 align="center">Qwacky untuk Android</h1>

<p align="center">
  Sebuah rumah untuk alamat <b>@duck.com</b> kamu — buat, kelola, dan kirim dari HP Android.
</p>

<p align="center">
  🇮🇩 <a href="README.md">Indonesia</a> • 🇬🇧 <a href="README.en.md">English</a>
</p>

<p align="center">
  <a href="https://github.com/pixelxzet/qwacky-android/releases/tag/v1.0"><img src="https://img.shields.io/badge/version-1.0-orange" alt="Versi 1.0"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="Lisensi MIT"></a>
  <img src="https://img.shields.io/badge/platform-Android%208.0%2B-green" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/status-unofficial%20client-yellow" alt="Klien tidak resmi">
</p>

<p align="center">
  <a href="#tentang-qwacky-untuk-android">Tentang</a> •
  <a href="#fitur">Fitur</a> •
  <a href="#privasi">Privasi</a> •
  <a href="#pasang">Pasang</a> •
  <a href="#pengembangan">Pengembangan</a> •
  <a href="https://github.com/pixelxzet/qwacky-android/releases/tag/v1.0"><b>Unduh APK</b></a>
</p>

> [!IMPORTANT]
> Ini aplikasi **tidak resmi** buatan komunitas — bukan aplikasi resmi
> DuckDuckGo dan tidak berafiliasi dengan DuckDuckGo.

---

## Tentang Qwacky untuk Android

Qwacky untuk Android adalah aplikasi klien tidak resmi untuk
[DuckDuckGo Email Protection](https://duckduckgo.com/email) — sebuah
"rumah" bagi alamat `@duck.com` kamu di HP Android. Ia lahir sebagai versi
Android dari pengalaman ekstensi Qwacky di browser: semua alamat samaranmu
dikelola dari satu tempat, langsung dari HP, tanpa membuka browser.

Di dalamnya kamu bisa membuat alamat `@duck.com` baru yang langsung
tersalin begitu berhasil dibuat, menyalakan atau mematikan tiap alamat,
memberi catatan dan label lalu mencarinya kembali dengan cepat, serta
membuat alamat kirim untuk mengirim email tanpa membuka alamat aslimu.
Alamat yang dibuang menunggu 30 hari di sampah sebelum hilang selamanya,
beberapa akun DuckDuckGo bisa disimpan dan dipakai bergantian, dan
statistik pemakaian dihitung di HP kamu sendiri. Berkas cadangannya cocok
dengan ekstensi Qwacky asli sehingga data bisa berpindah dua arah, alamat
samaran muncul lewat isi otomatis Android di aplikasi lain, dan tampilannya
tersedia dalam Bahasa Indonesia atau English dengan tema terang, gelap,
atau mengikuti HP.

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

> [!TIP]
> **Kalau Play Protect menghalangi:** karena APK ini dipasang dari luar
> Play Store, Google Play Protect mungkin menampilkan peringatan atau
> menghalangi pemasangan. Peringatan seperti itu wajar untuk aplikasi dari
> luar Play Store. Bila terjadi, kamu bisa mematikan sementara
> pemindaiannya: buka **Play Store → foto profil → Play Protect → roda
> gigi (pengaturan)**, lalu matikan **"Pindai aplikasi dengan Play
> Protect"**. Pasang APK-nya, lalu **nyalakan lagi** pemindaian itu setelah
> selesai. Keputusan akhir tetap di tanganmu.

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
