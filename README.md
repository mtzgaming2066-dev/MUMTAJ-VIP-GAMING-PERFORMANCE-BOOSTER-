# VipGaming (VIP Gaming Booster)

An Android app starter (`com.vipgaming.booster`) dedicated to **Free Fire** (`com.dts.freefireth`) and **Free Fire MAX** (`com.dts.freefiremax`) that uses **Shizuku** for privilege-free, non-root shell commands.

**Developer:** MumTaJ ReJa  
**Contact:** mtzgaming2066@gmail.com

## Build APK via GitHub Actions (No Local Android Studio Required)
1. Upload the contents of `VipGaming-Starter/` (including `.github/workflows/build-apk.yml`) to a GitHub repository.
2. Open the **Actions** tab on GitHub and wait for **Build VipGaming Debug APK** to finish (or click **Run workflow**).
3. Download the **`VipGaming-debug-apk`** artifact, extract `app-debug.apk`, and install it on your Android 7.0+ device.

## Features
- Shizuku permission and connection status tracking (`ShizukuManager.kt`)
- Dedicated Free Fire & Free Fire MAX selector via `PackageManager` (`LaunchableAppRepository.kt`)
- 60 / 90 / 120 FPS target selection via `cmd game set --fps`
- Device-supported refresh-rate selector with 120 Hz and 240 Hz mode inspection (`DisplayModeInspector.kt`)
- Android Game Mode performance command (`cmd game mode`)
- Smooth Liquid Glass Jetpack Compose UI (`VipGamingScreen.kt`)
- Safe refresh-rate and performance settings via Shizuku `UserService` (`ShellUserService.kt`)

## Requirements
- Android 7.0+ device (`minSdk = 24`)
- Android Studio (Ladybug or newer) or GitHub Actions workflow included in `.github/workflows/build-apk.yml`
- Shizuku app installed, running (Wireless Debugging or ADB), and authorized for `VipGaming`
- OEM support for the selected refresh rate and FPS

## Important Limits
- This app cannot physically increase a 60 Hz or 60 FPS panel beyond its hardware capability.
- Available modes are detected from `Display.getSupportedModes()`, but vendor-specific frame-rate limits may still apply.
- No modifications are made by a normal app process; commands only run after Shizuku authorization.
