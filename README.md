# Samsung TV Remote (IR) — model LA32B352F3XZN

A native Android app that turns a phone **with a built-in IR blaster** into a
remote control for the Samsung LA32B352F3XZN (2009 32" LCD TV). It sends the
standard Samsung IR codes over 38 kHz using Android's `ConsumerIrManager`.

> This TV is not a smart TV and has no network port, so IR is the only way to
> control it remotely. Your phone **must** have an infrared emitter (e.g. many
> Xiaomi/Redmi, older Samsung Galaxy, Huawei, TCL models). Most modern flagships
> do **not** have one — the app detects this and tells you.

## Buttons included
Power, Source, Mute, number pad 0–9, Pre-CH, Ch List, Menu, Guide, Info, Tools,
D-pad with OK, Return, Exit, and Volume / Channel rockers.

## Build & install

**Easiest — Android Studio**
1. Open Android Studio → *Open* → select this `SamsungRemote` folder.
2. Let Gradle sync (it downloads the Android SDK/Gradle automatically).
3. Plug in your IR-capable phone (USB debugging on) and press **Run ▶**.

**Command line** (needs Android SDK + JDK 17 installed)
```bash
cd SamsungRemote
gradle wrapper            # generates the wrapper jar the first time
./gradlew assembleDebug   # output: app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug    # builds and installs onto a connected phone
```

## Usage
Open the app, point the **top edge of the phone** at the TV, and tap a button.
A short vibration confirms each transmission. Stand within ~5 m with line of sight.

## Notes on the codes
All codes are the verified Samsung TV set (device address `0xE0E0…`). If a
specific button does nothing, that function isn't supported by this particular
model — the code is still correct for Samsung TVs. Codes live in
`app/src/main/java/com/example/samsungremote/IrCodes.kt` if you want to tweak them.

---

## Get an APK without installing anything (GitHub cloud build)

If you don't want to install Android Studio, let GitHub build the APK for you:

1. Create a free account at github.com.
2. Make a new repository (e.g. `samsung-remote`), and upload **all** the files
   from this folder (drag-and-drop works: use *Add file → Upload files*, and
   make sure the hidden `.github` folder goes up too).
3. Go to the repo's **Actions** tab. The "Build APK" workflow runs automatically.
   Wait for the green check (about 3–4 minutes).
4. Click the finished run → scroll to **Artifacts** → download
   `SamsungRemote-debug-apk`. Unzip it to get `app-debug.apk`.
5. Copy `app-debug.apk` to your phone, tap it, allow install from unknown
   sources, and install.

The build recipe lives in `.github/workflows/build-apk.yml`.
