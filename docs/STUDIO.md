# QuietScroll Studio

[← QuietScroll](../README.md) · [Setup](MANAGER.md)

## For You region

On global 48.3.3 include **QuietScroll For You region** in Manager. The feature is off until you choose a country. Open **Settings and privacy → QuietScroll → For You region**, choose **United States** and pull down to refresh For You. Return to the picker to check its status for this app session.

| Status | Meaning |
| --- | --- |
| Waiting for a new feed request | The app may still be showing cached posts. |
| Applied to a feed request | At least one existing country field was set on a matching request. TikTok may ignore it. |
| No matching region fields | The matching request supplied no recognized country fields to change. |

Choosing a recommendation country clears the local inclusion list and strict mode, so you can judge the results without hiding posts. Existing country exclusions and keyword rules still apply. **Use TikTok default** switches off the request preference. **Feed countries → Worldwide** separately removes the local inclusion filter.

QuietScroll limits this feature to the For You timeline. It leaves other feeds, login, store, carrier, network address and device settings alone. It stores your selection on the device, shared by accounts in this installation. It sends no request of its own. [TikTok describes how it ranks recommendations](https://support.tiktok.com/en/using-tiktok/exploring-videos/how-tiktok-recommends-content), including watch behavior and location. No country selection guarantees a particular feed.

## Editions and countries

Use the same .mpp with each supported original APK separately. Global uses com.zhiliaoapp.musically 48.3.3. Lite uses com.zhiliaoapp.musically.go 47.8.2 and a smaller patch set. Trill (com.ss.android.ugc.trill), Douyin and other releases are untested and excluded.

Include **QuietScroll country preferences** and **Settings** in Manager. WORLD is the default. The optional patch setting accepts up to 50 comma-separated ISO codes, such as `US,PK`. You can choose from the picker on first opening or later under **Settings and privacy → QuietScroll → Feed countries**. This choice applies across accounts on the installation.

- Tap **United States** for one country. Search by name or two-letter code to find another.
- Turn on **Choose several countries** and tap each country to add or remove it. Removing the last one returns to Worldwide. Each tap is saved.
- Turn on **Hide posts without a country** if you want only posts carrying a matching country. A strict filter may leave a batch empty. Select **Worldwide** to clear the selection. The separate exclusion list still applies.
- Refresh the feed to get a new batch. Posts already on screen may stay. The picker uses the post’s country metadata, which may be absent or inaccurate. It cannot fetch an entire US feed, change TikTok account eligibility or replace the installed edition.

## Inside TikTok
Open Settings and privacy → QuietScroll → Studio. The main controls have their own search and backup page. Studio data stays separate. Studio stores private notes and extra rules locally for each recognized account and profile. Guests share one guest profile. Switching profiles changes Studio rules and notes within the same TikTok account. Sampling is opt-in and the latest 20 items stay in memory. Studio filtering runs after the base filters. The preview and undo list cannot see anything that the base removed. Temporary mutes run only in Apply mode. Leaving no playable candidate returns the unmodified batch. Recap totals are optional, approximate and scoped to one account. The timer uses player progress and excludes the final partial ten-second interval. Notes use the most recent player ID, which must be checked before saving. Sharing requires an explicit Android chooser action.

## Saving changes

Checklist items, tab selections and country changes take effect on tap. Close the sheet or go back to leave. Complete text fields with Done or the editor’s action so incomplete values are not applied. Restart-only preferences are already stored when the restart button appears. You can reopen TikTok later. Deleting data and sharing private notes still ask first.

## Smoke test

1. Validate a cold start, back navigation and a stock feed with Studio off. Confirm an optional base switch survives restarting.
2. Turn sampling on, scroll through fresh posts, then preview a word or creator that was just shown. Check that preview leaves posts visible. Apply, refresh and review a match. Reopen one post. Switch to another profile and check that notes and review history are isolated.
3. Play a video longer than ten seconds. Verify the clock under Patch availability, try a short timed loop, then switch videos. Save and remove a test note. Turn the recap on and off, clear totals and reopen.
4. Test the standard settings backup separately. Check the layout in both orientations and in dark mode. Pause Studio and restore normal behavior before using a real account.

