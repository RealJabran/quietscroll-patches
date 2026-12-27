# QuietScroll on Fedora

You can test the build on Fedora without connecting your phone. The optional phone test is separate. Keep the original APK, generated APKs, keystore and logs outside the repository. The app never needs a companion plugin.

## Choose an edition

| Original app | Package | Exact target | Status |
| --- | --- | --- | --- |
| TikTok | com.zhiliaoapp.musically | 48.3.3 (2024803030) | Global, primary test target |
| TikTok Lite | com.zhiliaoapp.musically.go | 47.8.2 (470802) | Smaller patch set, no device tests yet |
| TikTok Trill | com.ss.android.ugc.trill | None | Needs a separate adapter and tests |
| Douyin | Separate app | None | Unsupported |

The .mpp contains patch definitions for both listed targets. Choose one unmodified input APK per build. Start with the original architecture and package. The optional test copy changes the output package. A patched global APK cannot become Lite or Douyin through the country picker.

## Check the global input

For a first run, make a new private folder outside the source checkout. Copy the [original dual-ARM APK](https://www.apkmirror.com/apk/tiktok-pte-ltd/tik-tok-including-musical-ly/tiktok-videos-shop-live-48-3-3-release/tiktok-videos-shop-live-48-3-3-android-apk-download/) there as `original.apk`. From the [verified bundle folder](https://github.com/RealJabran/quietscroll-patches/tree/morphe-bundles/v0.4.0), download QuietScroll-0.4.0.mpp and SHA256SUMS into the same folder. Place the official [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop/releases/latest) all-in-one JAR there as `morphe-desktop.jar`. Use Java 21 or newer.

Open a terminal inside that folder and run each check. Stop if either checksum fails. The first hash is specific to the 485,042,032-byte global APK. A different file needs its own verification.

```bash
java -version
printf '%s  original.apk\n' 1440dacb5f574e5fa2a4d0010914e056543e2667395cad8978a662e0db8cf890 | sha256sum --check -
sha256sum --check SHA256SUMS
java -jar morphe-desktop.jar list-patches --patches QuietScroll-0.4.0.mpp
```

The artifact checksum detects file damage. It does not establish who produced the patch file. Use the official QuietScroll repository or your own verified build.

## Build a small test APK

Use a fresh output filename. The command writes a local APK and does not install it. Desktop manages a signing key for local builds. Keep it private and back it up if you plan to update that test installation.

```bash
java -jar morphe-desktop.jar patch \
  --patches QuietScroll-0.4.0.mpp --exclusive \
  --enable 'QuietScroll test copy' \
  --enable 'QuietScroll For You region' \
  --enable 'Settings' --enable 'Feed filter' \
  --enable 'QuietScroll country preferences' \
  --enable 'Double-tap controls' \
  --out QuietScroll-test.apk original.apk
```

For a country-specific default, set **Post countries** in the patch options in Morphe, or add `-OpostCountries=US,PK` immediately after the QuietScroll country preferences option, before the next --enable. The default is WORLD. Keep the original version checks enabled. If patching fails, record the failing patch name and first error, with personal data removed. Stop before installing a partial result. See the [Morphe Desktop documentation](https://github.com/MorpheApp/morphe-desktop/blob/main/docs/documentation.md).

## Optional phone test

A spare device is preferable. To try the separate installation on your primary phone, follow the [test copy checklist](MANAGER.md#install-the-test-copy). A different signing key can prevent updating an installed copy. Never uninstall your daily app to make a test fit. Drafts and private app data may be lost. No ADB connection is needed to build the file.

With [Android Platform Tools](https://developer.android.com/tools/adb) available and USB debugging authorized for your trusted computer, these two commands only check the connection and the package already on the device.

```bash
adb devices
adb shell pm path app.quietscroll.tiktok
```

If the second command prints an APK path, the test package is already installed. Choose a different unused ID for a fresh test. Turn off USB debugging when finished.

1. Start without signing in. Check that Settings and privacy opens and the QuietScroll entry is present. Open Studio. If the current profile cannot be identified, only the country menu should appear.
2. Use Worldwide with the base country lists empty. Restart and confirm the feed works. Choose US and PK and check fresh posts with a known country. Posts with no country can remain visible by default. The selection only filters posts TikTok supplies. It does not change your account or guarantee enough eligible posts.
3. Turn on Hide posts without a country, then return to Worldwide. Confirm selections persist after closing and reopening. Check that an invalid code such as ZZ is rejected. Country choices apply to this installation across accounts.
4. Follow the [Studio smoke test](STUDIO.md#smoke-test) with a test account. The layout preview additionally needs Feed text sizes and Hide video overlays on the global edition.
5. Report the edition, version, Android version, selected patches and the first failed step. Leave the APK, credentials, signing keys, account names and full logs off GitHub.

## What has been checked

The original global input matched the published file digest, signing certificate fingerprint and package metadata. Static inspection found the feed response and list, post region and author data, music name, account lookup and player progress methods. Local simulations checked the country filter, missing metadata, base exclusions, preview mode, one-time restore, account changes, playback totals and loop cancellation. The separate rebuild results below cover patch application. No installed app was launched. The Lite APK has not been inspected.

### Version 0.4.0

[Build and Android 14 simulation](https://github.com/RealJabran/quietscroll-patches/actions/runs/52068550512) · [Bundle verification](https://github.com/RealJabran/quietscroll-patches/actions/runs/52069061678)

Robolectric checks the recommendation picker, country selection and off switch, non-feed requests, preservation of unrelated fields, Home-only repair, recommended reset and preservation of notes and recap totals. The regional tests use local fixture maps. No account or live TikTok request was used.

Two unsigned global 48.3.3 rebuilds passed local manifest checks with Morphe Desktop 2.8.0. The small build used WORLD. The default selection plus QuietScroll test copy used US,PK. The recommendation adapter and recovery controls were present in both. Device launch, actual recommendation changes and Lite remain unverified.

To test on a device, first confirm Home is visible after a restart. Set **For You region** to United States, leave **Feed countries** on Worldwide, refresh and check the status. Compare a fresh batch with the default on the same account. Keep screenshots free of account data.

### Version 0.3.0

[Build and tests](https://github.com/RealJabran/quietscroll-patches/actions/runs/52065007441) · [Distribution verification](https://github.com/RealJabran/quietscroll-patches/actions/runs/52065637782)

The country tests exercise the Java ISO list, multiple selection, missing country metadata, exclusions, search and the 50-country limit. The Android 14 Robolectric test opens the first-use picker, selects a country, reopens from the header, adds another country and returns to Worldwide.

Two local unsigned builds using Morphe Desktop 2.8.0 and the 48.3.3 input passed the manifest checks below. The small build used the five requested patches and dependencies. The second used the global defaults plus the test copy and US,PK. The patch index lists 136 global patches, 126 selected by default and 17 also available for Lite.

The clone declares both login compatibility patches as dependencies. This validates build integration only. Device authentication, actual post supply and Lite remain unverified.

### Version 0.2.0

[Build](https://github.com/RealJabran/quietscroll-patches/actions/runs/52058806522) · [Download verification](https://github.com/RealJabran/quietscroll-patches/actions/runs/52059364596)

Morphe Desktop 2.8.0 rebuilt the original dual-ARM APK locally on 27 December 2026. The temporary outputs were unsigned. The global catalog now contains 134 patches, including 17 for Lite. The test copy option is global only.

| Selection | Result |
| --- | --- |
| Five patches from the command above | QuietScroll Test, `app.quietscroll.tiktok`, WORLD |
| 124 defaults plus the clone | QuietScroll Test, `app.quietscroll.sandbox`, US,PK |
| Clone with original ID | Rejected with no output file |

The manifest check compares 23 registered provider authorities, six custom permissions and their references, original component names, launcher label and task affinities. An external lookup under queries remains unchanged. This comparison uses the original APK. The package name and providers of your existing mod may differ.

From the repository root, check your own output with the [local test](../tests/check_clone.py).

```bash
python3 tests/check_clone.py /path/to/original.apk /path/to/QuietScroll-test.apk
```

Pass `--package app.quietscroll.sandbox` or `--label "My Name"` to check a custom build. No device or network is needed.

### Version 0.1.0 · 26 December 2026

The [initial build](https://github.com/RealJabran/quietscroll-patches/actions/runs/51919464753) from source revision `1819ffc5b728153fc3c1ae0da2b62a9dce0e35e6` generated 133 global entries, including 17 also targeting Lite. The SHA-256 of the .mpp was `26aefff51c045cbd7a8acd0b73a5651f26c91e2b9f791fcec093c770a4ae5d76`. A local test used the Linux JVM with [Morphe Desktop 2.8.0 from its project CI](https://github.com/MorpheApp/morphe-desktop/actions/runs/50938208552), a separate scratch directory and the global input identified above. All test outputs were unsigned and confined to the test workspace.

| Selection | Post countries input | Result |
| --- | --- | --- |
| Four patches without the clone | Default | Rebuilt, WORLD stored |
| All 124 default patches | US,PK | Rebuilt, US,PK stored |
| All 133, including the nine optional patches | pk | Rebuilt, PK stored |

The full selection is a build test. For ordinary use start with the five-patch test and add the features you want. Removing creation or voice tools can interfere with normal publishing. No APK was sent to GitHub. Device installation, launch, account transitions, actual feed delivery, playback and the Lite edition still require testing.

### Limits of this version

Notes save timestamps and open the video. They do not seek to the saved timestamp. Study loop uses manually selected times. The storage planner estimates space using an entered bitrate. Automatic duplicate checks and download retries remain outside this build. The weekly recap measures playback, starts and Studio skips. The layout preview covers text size and touch scaling.


## Rebuild the patch bundle
Use a fresh clone with JDK 21, Git, Python 3 and Android SDK. Clone the exact upstream revision into engine as shown in .github/workflows/build.yml. Provide read-only GitHub Packages credentials locally. Never commit them. Run python3 quietscroll/prepare.py once against that pristine checkout. Run the test command from the workflow, then in engine run `./gradlew :extensions:tiktok:testDebugUnitTest --tests "*QuietScrollUiTest" :patches:generatePatchesList :patches:buildAndroid`. From the parent folder run python3 quietscroll/verify.py. The output is under out. The generator refuses unlisted entries. GitHub Actions runs no TikTok APK and has no device connection.
