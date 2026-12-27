# QuietScroll releases

## Public Manager source · 27 December 2026

QuietScroll now supports anonymous updates from the [public repository](https://github.com/RealJabran/quietscroll-patches). Existing remote users can keep their source. The 0.2.0 bundle is unchanged.

## 0.2.0 · 27 December 2026

[Add source](https://morphe.software/add-source?github=RealJabran/quietscroll-patches&name=QuietScroll) · [Download the bundle](https://github.com/RealJabran/quietscroll-patches/raw/refs/heads/morphe-bundles/v0.2.0/QuietScroll-0.2.0.mpp) · [Build log](https://github.com/RealJabran/quietscroll-patches/actions/runs/52058806522)

- Added **QuietScroll test copy** for global TikTok 48.3.3. Enable it in Expert mode. Manager can recognize it as a clone.
- The default ID is `app.quietscroll.tiktok`. The launcher label is **QuietScroll Test** unless you provide another label with Change app name.
- Scoped the copy's provider authorities, custom permissions and explicit task affinities to the new ID. Studio recognizes the test edition.
- Confirmed two local rebuilds and rejection of the original ID. On-device behavior remains unverified.

Existing users can update their source and repatch the original APK. The test copy option starts off. If you previously patched the original app, enabling this option creates a separate installation.

## 0.1.0 · 26 December 2026

[Initial build](https://github.com/RealJabran/quietscroll-patches/actions/runs/51919464753) · [Archived bundle](https://github.com/RealJabran/quietscroll-patches/tree/morphe-bundles/v0.1.0)

Initial private bundle with 133 global patches and a 17-patch Lite subset. Added QuietScroll Studio, country preferences, local filter previews, notes, study loops and an optional weekly recap.
