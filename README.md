# QuietScroll

An independent, private development bundle for global TikTok 48.3.3 and selected TikTok Lite 47.8.2 features, built for Morphe. No APK or companion app is distributed. A build passing on GitHub does not prove the app runs on a phone.

## Install on Android

[Connect to Morphe Manager](https://morphe.software/add-source?github=RealJabran/quietscroll-patches&name=QuietScroll) · [Download the .mpp](https://github.com/RealJabran/quietscroll-patches/raw/refs/heads/morphe-bundles/v0.1.0/QuietScroll-0.1.0.mpp) · [Private access and first test](docs/MANAGER.md)

For updates, first configure a read-only token in Morphe Manager. For a quick local test, download the .mpp while signed in to GitHub and import it under Sources → + → Local. The [verified bundle](https://github.com/RealJabran/quietscroll-patches/tree/morphe-bundles/v0.1.0) stays available after the Actions ZIP expires.

## Source
QuietScroll adapts [HushFeed](https://github.com/SysAdminDoc/HushFeed/tree/49eaa978bbc0e62544365d7b65521055b390ecc3) by SysAdminDoc and contributors under GPLv3 with its section 7 notices. The build pins that revision, changes branding and filters modules according to quietscroll/catalog.json. Refer to the exact [license](https://github.com/SysAdminDoc/HushFeed/blob/49eaa978bbc0e62544365d7b65521055b390ecc3/LICENSE) and [notices](https://github.com/SysAdminDoc/HushFeed/blob/49eaa978bbc0e62544365d7b65521055b390ecc3/NOTICE). Original code and credits remain in the source. This is a modified project, independent of HushFeed, Morphe and TikTok.

## Development build 0.1.0
On the dev branch, open Actions → Build QuietScroll. Download the artifact from a successful run. The ZIP contains a single development .mpp, the generated patch index, checksum, README, license and notices. Import the extracted bundle as a local source in Morphe Manager 2.12.0 or newer. This unsigned private test artifact must stay with its matching source revision. No release is published. Keep the original APK, keystores and device logs off GitHub.

For the initial test, use an isolated device with the original global package com.zhiliaoapp.musically, 48.3.3 (2024803030). The desktop target is the dual-ABI nodpi APK. A previously modified APK is not a valid input. Do not uninstall your everyday copy or risk drafts. Start with Settings, Feed filter, Double-tap controls, Feed text sizes and Hide video overlays and let Morphe include dependencies. Do not stack another TikTok patch source. Use controls for content you can access and have permission to save.

See the [Fedora build and optional phone test](https://github.com/RealJabran/quietscroll-patches/blob/dev/docs/TESTING.md) for the exact global input checksum, local build command and country checks.

### Editions and countries

Use the same .mpp with each supported original APK separately. Global uses com.zhiliaoapp.musically 48.3.3. Lite uses com.zhiliaoapp.musically.go 47.8.2 and a smaller patch set. Trill (com.ss.android.ugc.trill), Douyin and other releases are untested and excluded.

Select QuietScroll country preferences in Morphe. Leave Post countries at WORLD, or enter up to 50 comma-separated ISO country codes such as PK,US or AE,SA. Inside Studio, open Edition and post countries, choose a preset or use the country picker and restart TikTok. These preferences apply to everyone using this installation. The picker is also available without a recognized account. Restore bundle preference returns to the value chosen at build time. Worldwide defers to the standard feed settings. Country exclusions remain active. The filter uses the supplied post country when available and keeps posts missing this information. It cannot request a new regional feed, change your account region or enable regional services.

### Inside TikTok
Open Settings and privacy → QuietScroll → QuietScroll Studio. The adapted base controls have their own search and backup page. Studio data stays separate. Studio stores private notes and extra rules locally for each recognized account and profile. Guests share one guest profile. Switching profiles changes Studio rules and notes, not the underlying TikTok account. Sampling is opt-in and the latest 20 items stay in memory. Studio filtering runs after the base filters. The preview and undo list cannot see anything that the base removed. Temporary mutes run only in Apply mode. Leaving no playable candidate returns the unmodified batch. Recap totals are optional, approximate and scoped to one account. The timer uses player progress and excludes the final partial ten-second interval. Notes use the most recent player ID, which must be checked before saving. Sharing requires an explicit Android chooser action.

### Smoke test
1. Validate a cold start, back navigation and a stock feed with Studio off. Confirm an optional base switch survives restarting.
2. Turn sampling on, scroll through fresh posts, then preview a word or creator that was just shown. Check that preview leaves posts visible. Apply, refresh and review a match. Reopen one post. Switch to another profile and check that notes and review history are isolated.
3. Play a video longer than ten seconds. Verify the clock under Patch availability, try a short timed loop, then switch videos. Save and remove a test note. Turn the recap on and off, clear totals and reopen.
4. Test the standard settings backup separately. Check the layout in both orientations and in dark mode. Pause Studio and restore normal behavior before using a real account.

### Rebuild
Use a fresh clone with JDK 21, Git, Python 3 and Android SDK. Clone the exact upstream revision into engine as shown in .github/workflows/build.yml. Provide read-only GitHub Packages credentials locally. Never commit them. Run python3 quietscroll/prepare.py once against that pristine checkout. Run the test command from the workflow, then in engine run ./gradlew :patches:generatePatchesList :patches:buildAndroid. From the parent folder run python3 quietscroll/verify.py. The output is under out. The generator refuses unlisted entries. GitHub Actions runs no TikTok APK and has no device connection.
