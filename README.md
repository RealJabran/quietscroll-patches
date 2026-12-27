<p align="center">
  <img src="docs/assets/quietscroll.svg" width="100%" alt="QuietScroll — Morphe patches for TikTok on Android"/>
</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=RealJabran/quietscroll-patches&amp;name=QuietScroll"><img src="docs/assets/add.svg" width="252" alt="Add to Morphe Manager"/></a>
  &nbsp;
  <a href="https://github.com/RealJabran/quietscroll-patches/raw/refs/heads/morphe-bundles/v0.4.0/QuietScroll-0.4.0.mpp"><img src="docs/assets/download.svg" width="201" alt="Download QuietScroll-0.4.0.mpp"/></a>
</p>

<p align="center">
  <a href="docs/MANAGER.md"><b>Phone setup</b></a> &nbsp; · &nbsp;
  <a href="docs/PATCHES.md"><b>Patch catalog</b></a> &nbsp; · &nbsp;
  <a href="docs/TESTING.md"><b>Test results</b></a> &nbsp; · &nbsp;
  <a href="CHANGELOG.md"><b>What's new</b></a>
</p>

## Add once, update in Manager

On Android, tap **[Add to Morphe Manager](https://morphe.software/add-source?github=RealJabran/quietscroll-patches&name=QuietScroll)** and confirm. No GitHub login or token is needed. If the link opens in a browser, go to **Sources → + → Remote** and paste the repository address.

```text
https://github.com/RealJabran/quietscroll-patches
```

Keep the remote source enabled for future bundle updates. Repatch your original APK to apply a new version to TikTok. [Scan the QR code or troubleshoot setup](docs/MANAGER.md).

## Try QuietScroll alongside TikTok

**Version 0.4.0** adds a Home button repair, recommended defaults and a For You region preference. Your existing app keeps its own data. The test copy needs its own sign-in.

> [!TIP]
> **Already connected?** Select **Sources → QuietScroll → Update**. For a manual install, [download the bundle](https://github.com/RealJabran/quietscroll-patches/raw/refs/heads/morphe-bundles/v0.4.0/QuietScroll-0.4.0.mpp) and choose **Sources → + → Local**.

1. Turn on **Expert mode**. Choose the original global **TikTok 48.3.3** APK.
2. Enable **QuietScroll test copy**. Leave **Package name** at `app.quietscroll.tiktok`. Enable **Settings**, **Feed filter**, **QuietScroll country preferences** and **QuietScroll For You region**. Allow **Run beside the store app** and **Fix Google login** as dependencies. Use only one package-renaming patch.
3. Tap **Patch** and then **Save**. For a first installation, look for **QuietScroll Test** as a new app.

> [!WARNING]
> If Android asks to uninstall or replace your everyday TikTok, cancel. Check the selected patch and package name. [See the installation checklist](docs/MANAGER.md#install-the-test-copy).

## Choose a build

| Original APK | Available patches | Separate test copy | Verification |
| --- | ---: | --- | --- |
| TikTok **48.3.3** | [137](docs/PATCHES.md) | Optional | [Two APK rebuilds passed](docs/TESTING.md#version-040) |
| TikTok Lite **47.8.2** | [17](docs/PATCHES.md#lite) | Unavailable | Catalog checked only |

The counts overlap. Phone launch, sign-in and playback still need device testing. Trill and Douyin are outside this release.

## Restore Home or try a new region

**Lost Home?** Choose **Restore Home** on the launch prompt or open **QuietScroll → Reset settings → Restore Home only**. Restart the patched app. For a wider reset, choose **Recommended defaults**. This keeps supported ad filters on and restores navigation.

**Want US recommendations?** On global TikTok, choose **QuietScroll → For You region → United States**. Refresh For You, then reopen the menu to see whether a request carried the preference. TikTok chooses the results. [How the region options differ](docs/STUDIO.md#for-you-region).

## Inside Studio

Open **Settings and privacy → QuietScroll → Studio**.

| Tool | Try it |
| --- | --- |
| Smart filters | Preview a creator, sound or phrase against up to 20 recent posts. Review a hidden post and allow it once. |
| Post countries | Choose **Feed countries** on the settings header. Tap United States, search by name, or select several countries. Refresh for new posts. This filters the posts TikTok supplies. |
| Research notebook | Give a video a timestamp, tags and a private note. Search the notebook or export selected results. |
| Study loop | Set a start and end time to repeat a section. Changing videos stops the loop. |
| Weekly recap | Opt into estimates of playback time, starts and skips. Clear totals from Studio. |

[Using Studio](docs/STUDIO.md) · [Build on Fedora](docs/TESTING.md) · [Report a problem](https://github.com/RealJabran/quietscroll-patches/issues/new)

## Source and attribution

QuietScroll is an independent adaptation of [HushFeed](https://github.com/SysAdminDoc/HushFeed/tree/49eaa978bbc0e62544365d7b65521055b390ecc3) by SysAdminDoc and contributors. The [build workflow](.github/workflows/build.yml) applies the [QuietScroll changes](quietscroll) to a pinned revision. The [versioned bundle](https://github.com/RealJabran/quietscroll-patches/tree/morphe-bundles/v0.4.0) includes the [GPLv3 license](https://github.com/RealJabran/quietscroll-patches/blob/morphe-bundles/v0.4.0/LICENSE), [section 7 notices](https://github.com/RealJabran/quietscroll-patches/blob/morphe-bundles/v0.4.0/NOTICE), patch index and checksum.

This repository distributes an unsigned development patch bundle. Keep APKs, signing keys, access tokens and device logs private.
