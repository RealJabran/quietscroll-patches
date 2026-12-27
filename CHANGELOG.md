# QuietScroll releases

## 0.4.0 · 27 December 2026

[Download patch bundle](https://raw.githubusercontent.com/RealJabran/quietscroll-patches/739147931a8b9a77e4805e2120bc42cf2971ec30/v0.4.0/QuietScroll-0.4.0.mpp) · [Build and tests](https://github.com/RealJabran/quietscroll-patches/actions/runs/52068550512) · [Source verification](https://github.com/RealJabran/quietscroll-patches/actions/runs/52069061678)

- Restore Home, the tab bar and the settings shortcut from the header or the recovery prompt.
- Choose recommended defaults to reset the main settings, country choices and active account’s Studio filters. Keep supported ad filtering, link cleanup and access to saved notes.
- Choose a country for upcoming For You recommendations on global TikTok. The selection is optional and results depend on TikTok.

## 0.3.0 · 27 December 2026

[Download patch bundle](https://raw.githubusercontent.com/RealJabran/quietscroll-patches/0d9e89ce301dbf7dce1d57fdac83c292974c493e/v0.3.0/QuietScroll-0.3.0.mpp) · [Build and tests](https://github.com/RealJabran/quietscroll-patches/actions/runs/52065007441) · [Source verification](https://github.com/RealJabran/quietscroll-patches/actions/runs/52065637782)

- **QuietScroll test copy** now includes **Run beside the store app** and **Fix Google login**. Rebuild from the original APK. Use the same installation ID and signing key. A server-side attempt limit still requires waiting.
- Added a QuietScroll header, direct Studio and country buttons, a category grid and a Studio menu grouped by task. Kept upstream credits under Licenses.
- Country choices apply to upcoming feed batches. Pick one or more countries by name, control posts with no region and use Worldwide to remove the selection. A first-launch picker is included on the global edition.
- Tab selections, checklists and layout adjustments persist on change. Restart-only controls say that the change is saved.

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
