# QuietScroll on Fedora

You can test the build on Fedora without connecting your phone. The optional phone test is separate. Keep the original APK, generated APKs, keystore and logs outside the repository. The app never needs a companion plugin.

## Choose an edition

| Original app | Package | Exact target | Status |
| --- | --- | --- | --- |
| TikTok | com.zhiliaoapp.musically | 48.3.3 (2024803030) | Global, primary test target |
| TikTok Lite | com.zhiliaoapp.musically.go | 47.8.2 (470802) | Smaller patch set, no device tests yet |
| TikTok Trill | com.ss.android.ugc.trill | None | Needs a separate adapter and tests |
| Douyin | Separate app | None | Unsupported |

The .mpp contains patch definitions for both listed targets. Choose one unmodified input APK per build. Keep its original architecture and package. A patched global APK cannot become Lite or Douyin through the country picker.

## Check the global input

For a first run, make a new private folder outside the source checkout. Copy the [original dual-ARM APK](https://www.apkmirror.com/apk/tiktok-pte-ltd/tik-tok-including-musical-ly/tiktok-videos-shop-live-48-3-3-release/tiktok-videos-shop-live-48-3-3-android-apk-download/) there as `original.apk`. Download the private artifact from [Build QuietScroll](https://github.com/RealJabran/quietscroll-patches/actions/workflows/build.yml). Extract it into the same folder. Use the .mpp, README and checksum from the same run. Place the official [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop/releases/latest) all-in-one JAR there as `morphe-desktop.jar`. Use Java 21 or newer.

Open a terminal inside that folder and run each check. Stop if either checksum fails. The first hash is specific to the 485,042,032-byte global APK. A different file needs its own verification.

```bash
java -version
printf '%s  original.apk\n' 1440dacb5f574e5fa2a4d0010914e056543e2667395cad8978a662e0db8cf890 | sha256sum --check -
sha256sum --check SHA256SUMS
java -jar morphe-desktop.jar list-patches --patches QuietScroll-0.1.0.mpp
```

The artifact checksum detects file damage. It does not establish who produced the patch file. Only use your own build from the private repository.

## Build a small test APK

Use a fresh output filename. The command writes a local APK and does not install it. Desktop manages a signing key for local builds. Keep it private and back it up if you plan to update that test installation.

```bash
java -jar morphe-desktop.jar patch \
  --patches QuietScroll-0.1.0.mpp --exclusive \
  --enable 'Settings' --enable 'Feed filter' \
  --enable 'QuietScroll country preferences' \
  --enable 'Double-tap controls' \
  --out QuietScroll-test.apk original.apk
```

For a country-specific default, set **Post countries** in the patch options in Morphe, or add `-OpostCountries=US,PK` immediately after the QuietScroll country preferences option, before the next --enable. The default is WORLD. Keep the original version checks enabled. If patching fails, record the failing patch name and first error, with personal data removed. Stop before installing a partial result. See the [Morphe Desktop documentation](https://github.com/MorpheApp/morphe-desktop/blob/main/docs/documentation.md).

## Optional phone test

Use a spare Android device without an existing TikTok installation. A different signing key can prevent updating an installed copy. Never uninstall your daily app to make a test fit. Drafts and private app data may be lost. No ADB connection is needed to build the file.

With [Android Platform Tools](https://developer.android.com/tools/adb) available and USB debugging authorized for your trusted computer, these two commands only check the connection and the package already on the device.

```bash
adb devices
adb shell pm path com.zhiliaoapp.musically
```

If the second command prints an APK path, leave that installation alone. On a clean test phone, review the output locally before choosing to install. Turn off USB debugging when finished.

1. Start without signing in. Check that Settings and privacy opens and the QuietScroll entry is present. Open Studio. If the current profile cannot be identified, only the country menu should appear.
2. Use Worldwide with the base country lists empty. Restart and confirm the feed works. Choose US and PK, restart and check fresh posts with a known country. Posts with no country can remain visible. The selection only filters posts TikTok supplies. It does not change your account or guarantee enough eligible posts.
3. Choose Restore bundle preference and restart. Verify that the original preset returns. Check that an invalid code such as ZZ is rejected. Country choices apply to this installation across accounts.
4. Follow the [Studio smoke test](../README.md#smoke-test) with a test account. The layout preview additionally needs Feed text sizes and Hide video overlays on the global edition.
5. Report the edition, version, Android version, selected patches and the first failed step. Leave the APK, credentials, signing keys, account names and full logs off GitHub.

## What has been checked

The original global input matched the published file digest, signing certificate fingerprint and package metadata. Static inspection found the feed response and list, post region and author data, music name, account lookup and player progress methods. Local simulations checked the country filter, missing metadata, base exclusions, preview mode, one-time restore, account changes, playback totals and loop cancellation. Those tests do not demonstrate that Morphe can apply every patch or that the installed app will start. The Lite APK has not been inspected.
