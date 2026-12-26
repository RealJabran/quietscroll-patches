# QuietScroll in Morphe Manager

## Connect the private source

1. Install or update [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases/latest). In Settings, enable Expert mode. You can leave it on while testing.
2. Open [GitHub's read-only token form](https://github.com/settings/personal-access-tokens/new?name=QuietScroll+Manager&target_name=RealJabran&expires_in=90&contents=read). Select **Only select repositories** and **RealJabran/quietscroll-patches**. Confirm that Contents has read-only access, with no write access. Use a short expiry. Keep the token private.
3. In Manager, open **Settings → Updates → Access tokens → GitHub**. Some versions label the field **GitHub PAT**. Paste the token there, check that GitHub recognizes your account, and save. Leave token export off.
4. On Android, tap [Add QuietScroll to Morphe Manager](https://morphe.software/add-source?github=RealJabran/quietscroll-patches&name=QuietScroll) and confirm the source. If Android opens a browser instead, go to **Sources → + → Remote** and paste `https://github.com/RealJabran/quietscroll-patches`.
5. Check that QuietScroll shows version 0.1.0. If the repository looks unavailable, check token expiry, repository selection and read access. The update arrow on the source card checks for new bundles. Repatch the original APK to use a new version.

## Import without a token

While signed in to GitHub as a repository reader, [download QuietScroll-0.1.0.mpp](https://github.com/RealJabran/quietscroll-patches/raw/refs/heads/morphe-bundles/v0.1.0/QuietScroll-0.1.0.mpp). If prompted to view the file on GitHub, choose Download raw file. Open **Sources → + → Local** in Manager and select it. Use one QuietScroll source at a time. Local sources need a manual update.

## First test

1. Choose **TikTok → 48.3.3** in Manager and select the original APK when asked. Use the same global APK as in [the build test](TESTING.md).
2. Select only **Settings**, **Feed filter**, **Double-tap controls** and **QuietScroll country preferences**. Allow required dependencies. Leave Post countries at WORLD. Exclude other TikTok patch sources. Run the patch and save the APK.
3. Installation is optional. Use a separate device without an existing TikTok installation. Stop if Android asks you to remove a copy containing your drafts.
4. Check that TikTok opens, videos play and **Settings and privacy → QuietScroll → QuietScroll Studio** opens. Under Edition and post countries choose PK, restart and inspect fresh posts. Restore Worldwide. Country choices filter posts with available metadata. They cannot change your account region.

The private bundle is unsigned. The exact file SHA-256 is `26aefff51c045cbd7a8acd0b73a5651f26c91e2b9f791fcec093c770a4ae5d76`. No TikTok APK is hosted here.

## Maintain the source

Build on dev. After testing a new version, update manager/release.json there with the exact build revision, artifact ID and digests before the Actions artifact expires. The staging job checks the archive, bundle and commit, stores only the bundle, index, checksum and attribution files on morphe-bundles and verifies the private download. Existing version directories are immutable in this workflow. Use the verified commit path for download_url in patches-bundle.json. Update the version, creation time, description and documentation, then promote the tested changes to main. Manager reads the metadata on main. Staging alone does not switch users to a new file.
