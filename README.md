# QuietScroll

Independent [Morphe](https://github.com/MorpheApp/morphe-documentation) patches for TikTok on Android.

**Development status** — Project setup only. No TikTok version has been tested. The template example targets `com.example.app` and is included only to verify the build. Do not install the example on a phone.

## Build a test bundle

Open [Actions → Build QuietScroll](https://github.com/RealJabran/quietscroll-patches/actions/workflows/build.yml), choose **Run workflow** and select `dev`. Download the artifact from the completed run and extract the ZIP to find the `.mpp` file. This is a patch bundle, not an Android application. Builds stay private and expire after seven days.

For local builds, use JDK 21 and the Android SDK. From the repository root run

```sh
./gradlew :patches:buildAndroid
```

Find the bundle in `patches/build/libs/`. Develop on `dev` and merge verified changes into `main`. The first feature should replace the template example and declare a tested package name and version.

## Test on Android

After a real patch is available, apply the bundle to a matching original APK with Morphe on a test device or emulator. Compare the same interaction with the patch enabled and disabled. Record Android version, app version, bundle commit, expected behavior and actual result. A successful build alone does not establish compatibility.

On Fedora, install ADB with `sudo dnf install android-tools`. Enable USB debugging on a test device, connect with a data cable and approve only your own computer. Run `adb devices` and check for the state `device`. Disable USB debugging when finished.

Keep APKs, device logs, signing keys and local credentials outside Git. Never attach raw account data to issues. Use [bug reports](https://github.com/RealJabran/quietscroll-patches/issues/new/choose) for reproducible failures.

## Project origin

Based on the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template). QuietScroll is independent of TikTok and Morphe. See [LICENSE](LICENSE) and [NOTICE](NOTICE).

<!-- PATCHES_START -->
No patches released yet.
<!-- PATCHES_END -->
