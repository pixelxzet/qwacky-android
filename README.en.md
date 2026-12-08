<p align="center">
  <img src="res/drawable-xxxhdpi/ic_launcher_foreground.png" width="120" alt="Qwacky icon">
</p>

<h1 align="center">Qwacky for Android</h1>

<p align="center">
  A home for your <b>@duck.com</b> addresses — generate, manage and send from them on your Android phone.
</p>

<p align="center">
  🇮🇩 <a href="README.md">Indonesia</a> • 🇬🇧 <a href="README.en.md">English</a>
</p>

<p align="center">
  <a href="https://github.com/pixelxzet/qwacky-android/releases/tag/v1.0"><img src="https://img.shields.io/badge/version-1.0-orange" alt="Version 1.0"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="MIT License"></a>
  <img src="https://img.shields.io/badge/platform-Android%208.0%2B-green" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/status-unofficial%20client-yellow" alt="Unofficial client">
</p>

<p align="center">
  <a href="#about-qwacky-for-android">About</a> •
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

## About Qwacky for Android

Qwacky for Android is an unofficial client app for
[DuckDuckGo Email Protection](https://duckduckgo.com/email) — a "home" for
your `@duck.com` addresses on your Android phone. It was born as the
Android version of the Qwacky browser extension experience: all your alias
addresses managed in one place, right on your phone, without opening a
browser.

Inside it you can generate a new `@duck.com` address that is copied for you
as soon as it is created, turn each address on or off, add notes and labels
and quickly search them back, and create send addresses so you can mail
without showing your real address. Removed addresses wait 30 days in the
trash before they are gone for good, several DuckDuckGo accounts can be
kept and used one at a time, and usage statistics are computed on your own
phone. Its backup files match the original Qwacky extension, so your data
can move both ways, your aliases appear through Android Autofill in other
apps, and the interface comes in Indonesian or English with a light, dark
or follow-system theme.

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

> [!TIP]
> **If Play Protect gets in the way:** because this APK is installed from
> outside the Play Store, Google Play Protect may show a warning or block
> the installation. Such warnings are normal for apps from outside the Play
> Store. If it happens, you can temporarily turn off its scanning: open
> **Play Store → your profile picture → Play Protect → the gear icon
> (settings)**, then turn off **"Scan apps with Play Protect"**. Install
> the APK, then **turn scanning back on** when you are done. The final
> decision is always yours.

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
