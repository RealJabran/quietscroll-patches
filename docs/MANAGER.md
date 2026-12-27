# QuietScroll in Morphe Manager

[← QuietScroll](../README.md)  /  Android

## Connect the public source

<img align="right" width="156" src="assets/manager-qr.svg" alt="Scan to add QuietScroll to Morphe Manager"/>

1. Install or update [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases/latest).
2. On Android, [add QuietScroll to Manager](https://morphe.software/add-source?github=RealJabran/quietscroll-patches&name=QuietScroll) or scan the QR code. Confirm **RealJabran/quietscroll-patches**. No GitHub token or sign-in is required.
3. If the link opens a browser, choose **Sources → + → Remote** in Manager and paste `https://github.com/RealJabran/quietscroll-patches`.
4. Open **Sources → QuietScroll** and confirm version **0.4.0** or newer. Keep the source enabled for updates. The circular arrow checks for them immediately.

## Updating an existing installation

- **Already added as a remote source?** Use **Update** on the existing source card. You can remove a dedicated QuietScroll token from Manager and revoke it in GitHub if no other integration needs it.
- **Previously imported a local file?** A local source needs manual file updates. Save your patch selections, disable the local copy and add the remote source above. Keep only one QuietScroll source enabled.
- **New version available?** Apply it to the original APK again. For an existing test copy, keep the same package ID and signing key. A bundle update does not reinstall TikTok.

## Manual import

[Download QuietScroll-0.4.0.mpp](https://github.com/RealJabran/quietscroll-patches/raw/refs/heads/morphe-bundles/v0.4.0/QuietScroll-0.4.0.mpp). If prompted to view the file on GitHub, choose Download raw file. Open **Sources → + → Local** in Manager and select it. Use one QuietScroll source at a time. Local sources need a manual update.

## Install the test copy

1. In **Settings**, turn on **Expert mode**. Select **TikTok → 48.3.3** on the home screen, then choose **I already have an APK** and pick the original global APK. Leave Lite and any existing mod out of this test.
2. Choose the QuietScroll source. For a small first run, enable the six patches below and let Manager include their dependencies. Confirm **Run beside the store app** and **Fix Google login** are included with the test copy.

   | Patch | First test |
   | --- | --- |
   | **QuietScroll test copy** | Enable explicitly. Keep `app.quietscroll.tiktok` as the package name. |
   | **Settings** | Adds the settings entry inside TikTok. |
   | **Feed filter** | Supplies Studio with feed data. |
   | **QuietScroll country preferences** | Leave WORLD selected initially. The in-app picker lets you change this later. |
   | **QuietScroll For You region** | Adds an optional recommendation country for the global build. Starts off. |
   | **Double-tap controls** | Supplies the playback clock for timed features. |

3. Disable other clone or package-renaming patches. **Change app name** alone changes the launcher label and cannot create a second installation. Tap **Patch → Save**. If a patch fails, stop and check the first error.
4. Tap **Install** only if the first installation offers a new **QuietScroll Test** app. Cancel if Android asks to update or uninstall your daily TikTok, or reports a package conflict. To upgrade QuietScroll Test, keep its existing ID and key. Android should offer to update QuietScroll Test only.
5. Open both apps independently. Confirm that your everyday app opens as before. In the new app, try playing a video and opening **Settings and privacy → QuietScroll → Studio**. Test without signing in first. A changed package or signing key may affect sign-in, links, notifications or sharing.

### Restore navigation

If the start prompt says **Missing Home or settings?**, choose **Restore Home** and restart. On any installation with **Settings**, open **Settings and privacy → QuietScroll → Reset settings**. A long press on For You may also open QuietScroll.

- **Restore Home only** resets navigation, the bottom bar, the settings shortcut, opacity and clear display controls. It preserves other settings, including country choices.
- **Recommended defaults** resets supported main settings, removes custom country choices and clears this account’s Studio filters and temporary mutes. It keeps notes, recap totals and your app lock. Guest Studio filters are shared by guests. Backup and restore can undo the main settings only. It cannot recover custom Studio rules or country choices.
- Restart the patched app to reload the layout. The reset does not uninstall either app or clear TikTok data. Patches that removed resources at build time require a fresh rebuild without those patches.

Keep **Feed filter**, **Hide floating promotions**, **Hide comment popup ads**, **Skip the splash ad**, **Hide search suggestions**, **LIVE controls** and **Sanitize sharing links** included for the full set of recommended filters. They cover recognized formats. Creator promotions without labels may still appear.

### Sign-in on a renamed installation

For an existing test copy, update the source and patch the original 48.3.3 APK again with the same ID and Manager key. Check that both sign-in patches are included before patching. Update only QuietScroll Test. Keep all your app data.

- **Unable to authorize** can occur with Google on a renamed or re-signed copy. This version enables TikTok’s alternate sign-in path. Acceptance depends on the provider.
- **Maximum number of attempts** means you should stop retrying and wait until TikTok permits another attempt. The update cannot remove the limit. Avoid repeatedly requesting codes.
- After the wait, try one sign-in with the method linked to your account. If it still fails, compare with the official app or TikTok’s website. Do not post account information, codes or login logs in issues.

The included compatibility adapter uses the original TikTok product package for registration and resolves local providers for the renamed app. Android still uses the chosen installation ID and Manager signing key. The app has no QuietScroll password form.

### Keep a test copy up to date

Use the same package ID and the same Manager signing key for future updates to this copy. Back up that key privately. A new ID creates another app with separate data. Android may prompt to update **QuietScroll Test** on subsequent installs. Check the name and ID carefully.

### Troubleshooting

| Symptom | What to check |
| --- | --- |
| Manager opens a web page | Paste the repository address into **Sources → + → Remote**. |
| Source unavailable | Check the repository URL and network connection. Try the update arrow, or use the local file. |
| The clone option is missing | Check for version 0.4.0, Expert mode, the global 48.3.3 APK and the QuietScroll source. |
| Android asks to remove TikTok | Cancel. Confirm the clone patch was selected and no second rename patch is active. |
| Startup or sign-in fails | Leave your everyday app installed. Report which of the six patches you used and the first error, with personal data removed. |

The development bundle is unsigned. The exact file SHA-256 is `b9e79e8ed750a2049f0b346793cdd5b3a07e7a19960d6012e75e7746c1ac2bc0`. No TikTok APK is hosted here.

## Maintain the source

Build on dev. After testing a new version, update manager/release.json there with the exact build revision, artifact ID and digests before the Actions artifact expires. The staging job checks the archive, bundle and commit, stores only the bundle, index, checksum and attribution files on morphe-bundles and verifies the public download. Existing version directories are immutable in this workflow. Use the verified commit path for download_url in patches-bundle.json. Update the version, creation time, description and documentation, then promote the tested changes to main. Manager reads the metadata on main. Staging alone does not switch users to a new file.

[Source checks](https://github.com/RealJabran/quietscroll-patches/actions/workflows/manager.yml) download the live metadata and versioned bundle without credentials and verify the checksum after promotion.
