# Woman Calendar

A simple, private period calendar for Android. Mark the days of your period,
see the current cycle day and a rough forecast of the next start — nothing
more. No ads, no accounts, no internet access, no analytics. All data stays
on the phone.

- Package: `com.ya.womancalendar`, version 1.6.9 (versionCode 16)
- Android 8.0+ (minSdk 26), targetSdk 36
- Languages: Russian, English, German, French, Spanish, Portuguese, Italian,
  Turkish, Polish, Dutch, Ukrainian (device language by default, English
  fallback, switchable in Settings)
- Permissions: none at all

<!-- Screenshots: add home and calendar screenshots here. -->

## Features

- **Calendar** in a familiar pink style: "Years | Months" toggle, months in
  one continuous scroll (10 years back and forward), bottom info bar and a
  Home / Calendar / Settings tab bar. The app opens on the Calendar tab.
- **Home:** today's date, a circular cycle widget (one dot per cycle day,
  three kinds only: red = period days, grey = ordinary days, red hatched =
  presumed days of the next period; the current cycle day in the center),
  a note for today (pencil button on the right) and short statistics.
- **Marking a period:** tap the first day (it turns bright red), then the
  last day — every day in between is marked automatically in light pink.
  Tapping the same day twice marks a one-day period. Cancel a pending
  first-day selection by tapping the pink info bar or long-pressing the day.
- **Deleting a period:** tap any marked day and confirm — the whole period
  is removed.
- The number in parentheses next to each date is the cycle day: (1) on the
  first day, counting up from there. Forecast days of the next period are
  hatched and numbered from (1) again. The forecast is based on the average
  cycle and period length of recent periods — a rough guide, not a precise
  calculation, and not a fertility/contraception tool.
- The info bar shows days left until the expected next start.
- "Years" is a year overview; tapping a month opens it in the scroll.
- Long-press a day to add a note (a small notepad icon marks noted days).
  Long notes are truncated with "…" in the calendar info bar and on Home;
  the full text stays intact in the note editor.
- Settings is a full tab page: theme (light, dark or following the
  system, dark by default on phones in dark mode), language,
  backup export/import,
  an optional "treat the author to a coffee" support button that opens
  the Paper & Pixel Ko-fi page (https://ko-fi.com/paperandpixelapps)
  in the browser, and About.

## Installing the APK

1. Copy `woman-calendar.apk` to the phone (messenger, cable, Google Drive).
2. Open the file on the phone. Android will ask to allow installing from
   that source — allow it for the app you opened the file with.
3. Tap "Install". Play Protect may warn that the app is not from Google
   Play — choose "Install anyway".

## Backups

Two mechanisms:

1. **Google Auto Backup.** The app enables Android Auto Backup, so its data
   (`data.json`) is included in the phone's regular Google account backup
   (Settings → Google → Backup) if that is turned on. Setting up a new
   phone with the same account restores the data with the app.
2. **Manual export/import.** In Settings, "Export backup" saves a JSON file
   through the system file dialog — you can pick Google Drive, a folder on
   the phone, etc. "Import backup" reads such a file and asks whether to
   merge it with current data or replace the data completely. Exporting to
   Drive every few months is a good habit.

There is no direct Google account sync inside the app: that would require
registering an OAuth app in Google Cloud, which is unnecessary here —
exporting to Drive through the system dialog achieves the same manually.

## Privacy

The app requests no permissions, has no internet access, no ads, no
analytics and no accounts. Marked days and notes are stored only in the
app's internal storage (`data.json`), plus whatever backup you make
yourself (Google Auto Backup / manual export).

## Building from source

No Gradle: the app is plain Java with a hand-written UI, built with
`javac` → `d8` → `aapt2` → `zipalign` → `apksigner`.

You need JDK 17 and the Android SDK (platform android-36, build-tools
36.1.0). Point `TOOLCHAIN` at a directory containing `jdk-17*` and
`sdk/platforms/android-36` + `sdk/build-tools/36.1.0`, or set `JAVA_HOME`
and adjust the paths in `build.sh`. Then:

```bash
./build.sh
```

This produces `woman-calendar.apk` (path overridable via `OUT_APK`).

`STORE=1 ./build.sh` builds the app-store variant without the support
card and its external payment link. `./build-play-aab.sh` builds the
signed Google Play AAB from that store variant (needs the official
bundletool jar in the toolchain folder, or `BUNDLETOOL_JAR` set).

### Signing

Release builds are signed with `release.keystore` + `keystore.properties`
in the project root. **These files are not in the repository** (see
`.gitignore`) and must never be committed. If they are absent, `build.sh`
falls back to a locally generated debug keystore so the project still
builds from a fresh clone — but Android only accepts updates signed with
the same key as the installed app, so keep your release keystore backed
up somewhere safe (password manager / encrypted archive).

Unit tests for the pure cycle logic (no Android dependencies) live in
`test/CycleLogicTest.java` and run on a plain JVM:

```bash
javac -d /tmp/wc-test src/com/ya/womancalendar/CycleLogic.java \
  src/com/ya/womancalendar/I18n.java src/com/ya/womancalendar/NotePreview.java \
  test/CycleLogicTest.java test/I18nTest.java test/NotePreviewTest.java
java -cp /tmp/wc-test CycleLogicTest
java -cp /tmp/wc-test I18nTest
java -cp /tmp/wc-test NotePreviewTest
```

## Licence

MIT — see [LICENSE](LICENSE).
