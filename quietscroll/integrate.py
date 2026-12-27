"""Integration points in the pinned 48.3.3 adapter."""
from pathlib import Path
import shutil
folder=java/'quietscroll'
folder.mkdir(exist_ok=True)
for name in ("Rules","Quiet","Desk","StudioUI","Markets","Recovery","ForYou"):
    file=HERE/(name+'.java')
    if file.exists():shutil.copy(file,folder/file.name)
edit(java/'feedfilter/FeedItemsFilter.java',
    '        filterList(feedItemList);\n    }\n\n    /**\n     * The main feed',
    '''        filterList(feedItemList);
        try {
            if (feedItemList != null && !isProfileList(feedItemList)) {
                List<?> filtered = app.morphe.extension.tiktok.quietscroll.Quiet.refine(
                    app.morphe.extension.shared.Utils.getContext(), feedItemList.items);
                if (filtered != feedItemList.items) feedItemList.items = (List) filtered;
            }
        } catch (RuntimeException | LinkageError ignored) {
            // Keep TikTok's list if the optional extra rules cannot read this build.
        }
    }

    /**
     * The main feed''')
edit(java/'interaction/FeedSeek.java','        durationMs = duration;', '''        durationMs = duration;
        try {
            app.morphe.extension.tiktok.quietscroll.Quiet.tick(controller, sourceId, position, duration);
        } catch (RuntimeException | LinkageError ignored) {
            // A failed local recap must not stop playback.
        }''')
home=java/'settings/preference/SettingsHomePage.java'
edit(home,'ProblemReport.Facts facts = ProblemReport.collect(activity, fragment.pages.switchesOnInEnglish(activity));\n        openInBrowser(activity, ProblemReport.url(facts));','openInBrowser(activity, "https://github.com/RealJabran/quietscroll-patches/issues/new/choose");')
edit(home,'openWebPage(fragment.getActivity(), SUPPORT_URL);','openWebPage(fragment.getActivity(), "https://github.com/RealJabran/quietscroll-patches");')
edit(home,'fragment.getActivity(), "Support",','fragment.getActivity(), "QuietScroll project",')
target=kt/'app/morphe/patches/tiktok/quietscroll'
target.mkdir(exist_ok=True)
shutil.copy(HERE/'CountryPatch.kt',target/'CountryPatch.kt')
shutil.copy(HERE/'Countries.java',folder/'Countries.java')
shutil.copy(HERE/'ClonePatch.kt',target/'ClonePatch.kt')
shutil.copy(HERE/'ForYouPatch.kt',target/'ForYouPatch.kt')
import runpy
for step in ('region','interface','recovery'):
    runpy.run_path(str(HERE/(step+'.py')), init_globals=dict(java=java, kt=kt, root=root, edit=edit))

test=root/'extensions/tiktok/src/test/java/app/morphe/extension/tiktok/quietscroll'
test.mkdir(parents=True,exist_ok=True)
shutil.copy(HERE.parent/'tests/QuietScrollUiTest.java',test/'QuietScrollUiTest.java')
