# QuietScroll in Morphe Manager

[← QuietScroll](../README.md)  /  Android

Already have QuietScroll? Tap the update arrow in **Sources → QuietScroll**. Check for **0.2.0**. For a local source, choose the [new file](https://github.com/RealJabran/quietscroll-patches/raw/refs/heads/morphe-bundles/v0.2.0/QuietScroll-0.2.0.mpp) when prompted. An update changes the patch bundle. Repatch the original APK to change the installed app.

## Connect the private source

<img align="right" width="156" src="assets/manager-qr.svg" alt="Scan to add QuietScroll to Manager after configuring read access"/>

The QR code opens the same Add source link as step 4. It contains no credentials. If you prefer to avoid storing a GitHub token in Manager, [import a local file](#import-without-a-token).

1. Install or update [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases/latest). In Settings, enable Expert mode. You can leave it on while testing.
2. Open [GitHub's read-only token form](https://github.com/settings/personal-access-tokens/new?name=QuietScroll+Manager&target_name=RealJabran&expires_in=90&contents=read). Select **Only select repositories** and **RealJabran/quietscroll-patches**. Confirm that Contents has read-only access, with no write access. Use a short expiry. Keep the token private.
3. In Manager, open **Settings → Updates → Access tokens → GitHub**. Some versions label the field **GitHub PAT**. Paste the token there, check that GitHub recognizes your account, and save. Leave token export off.
4. On Android, tap [Add QuietScroll to Morphe Manager](https://morphe.software/add-source?github=RealJabran/quietscroll-patches&name=QuietScroll) and confirm the source. If Android opens a browser instead, go to **Sources → + → Remote** and paste `https://github.com/RealJabran/quietscroll-patches`.
5. Check that QuietScroll shows version 0.2.0. If the repository looks unavailable, check token expiry, repository selection and read access. The update arrow on the source card checks for new bundles. Repatch the original APK to use a new version.

## Import without a token

While signed in to GitHub as a repository reader, [download QuietScroll-0.2.0.mpp](https://github.com/RealJabran/quietscroll-patches/raw/refs/heads/morphe-bundles/v0.2.0/QuietScroll-0.2.0.mpp). If prompted to view the file on GitHub, choose Download raw file. Open **Sources → + → Local** in Manager and select it. Use one QuietScroll source at a time. Local sources need a manual update.

## Install the test copy

1. In **Settings**, turn on **Expert mode**. Select **TikTok → 48.3.3** on the home screen, then choose **I already have an APK** and pick the original global APK. Leave Lite and any existing mod out of this test.
2. Choose the QuietScroll source. For a small first run, disable the other selections and enable these five patches. Allow required dependencies.

   | Patch | First test |
   | --- | --- |
   | **QuietScroll test copy** | Enable explicitly. Keep `app.quietscroll.tiktok` as the package name. |
   | **Settings** | Adds the settings entry inside TikTok. |
   | **Feed filter** | Supplies Studio with feed data. |
   | **QuietScroll country preferences** | Leave WORLD selected initially. |
   | **Double-tap controls** | Supplies the playback clock for timed features. |

3. Disable other clone or package-renaming patches. **Change app name** alone changes the launcher label and cannot create a second installation. Tap **Patch → Save**. If a patch fails, stop and check the first error.
4. Tap **Install** only if the first installation offers a new **QuietScroll Test** app. Cancel if Android asks to update or uninstall your daily TikTok, or reports a package conflict. Choose another unused package ID if you already have a test app with that name.
5. Open both apps independently. Confirm that your everyday app opens as before. In the new app, try playing a video and opening **Settings and privacy → QuietScroll → QuietScroll Studio**. Test without signing in first. A changed package or signing key may affect sign-in, links, notifications or sharing.

### Keep a test copy up to date

Use the same package ID and the same Manager signing key for future updates to this copy. Back up that key privately. A new ID creates another app with separate data. Android may prompt to update **QuietScroll Test** on subsequent installs. Check the name and ID carefully.

### Troubleshooting

| Symptom | What to check |
| --- | --- |
| Manager opens a web page | Paste the repository address into **Sources → + → Remote**. |
| Source unavailable | Check GitHub access and token expiry or use the local file. |
| The clone option is missing | Check for version 0.2.0, Expert mode, the global 48.3.3 APK and the QuietScroll source. |
| Android asks to remove TikTok | Cancel. Confirm the clone patch was selected and no second rename patch is active. |
| Startup or sign-in fails | Leave your everyday app installed. Report which of the five patches you used and the first error, with personal data removed. |

The private bundle is unsigned. The exact file SHA-256 is `f06eb67ff5e83f40ce2fc35734a55d0e10ef1bb7736d9e23b6932a90fe074ccd`. No TikTok APK is hosted here.

## Maintain the source

Build on dev. After testing a new version, update manager/release.json there with the exact build revision, artifact ID and digests before the Actions artifact expires. The staging job checks the archive, bundle and commit, stores only the bundle, index, checksum and attribution files on morphe-bundles and verifies the private download. Existing version directories are immutable in this workflow. Use the verified commit path for download_url in patches-bundle.json. Update the version, creation time, description and documentation, then promote the tested changes to main. Manager reads the metadata on main. Staging alone does not switch users to a new file.
