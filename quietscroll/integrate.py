"""Integration points in the pinned 48.3.3 adapter."""
from pathlib import Path
import shutil
folder=java/'quietscroll'
folder.mkdir(exist_ok=True)
for name in ('Rules','Quiet','Desk'):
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
if (folder/'Desk.java').exists():
    edit(java/'settings/preference/SettingsHomePage.java','        screen.addPreference(pageHeader);','''        screen.addPreference(pageHeader);
        SettingsMenuPreference quiet = new SettingsMenuPreference(context, "QuietScroll Studio",
                "Smart filters, research notes, study loop and weekly recap", SettingsMenuPreference.Icon.FILTER,
                preference -> {
                   app.morphe.extension.tiktok.quietscroll.Desk.open(fragment.getActivity());
                   return true;
                });
        quiet.setKey("quietscroll_studio");
        quiet.setOrder(-999);
        quiet.setTileColor(CategoryTiles.GREEN);
        screen.addPreference(quiet);''')
home=java/'settings/preference/SettingsHomePage.java'
edit(home,'ProblemReport.Facts facts = ProblemReport.collect(activity, fragment.pages.switchesOnInEnglish(activity));\n        openInBrowser(activity, ProblemReport.url(facts));','openInBrowser(activity, "https://github.com/RealJabran/quietscroll-patches/issues/new/choose");')
edit(home,'openWebPage(fragment.getActivity(), SUPPORT_URL);','openWebPage(fragment.getActivity(), "https://github.com/RealJabran/quietscroll-patches");')
edit(home,'fragment.getActivity(), "Support",','fragment.getActivity(), "QuietScroll project",')
header=java/'settings/preference/SettingsHeader.java'
edit(header,'icon.setImageDrawable(icon(context, colors, Utils.getBuildMetadata()));','''android.graphics.drawable.GradientDrawable mark = new android.graphics.drawable.GradientDrawable();
        mark.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        mark.setColor(0xff103c40);
        mark.setStroke(Math.round(4*density),0xffb6e9c3);
        icon.setImageDrawable(mark);
        icon.setRotation(-15);''')
target=kt/'app/morphe/patches/tiktok/quietscroll'
target.mkdir(exist_ok=True)
shutil.copy(HERE/'CountryPatch.kt',target/'CountryPatch.kt')
shutil.copy(HERE/'Countries.java',folder/'Countries.java')
edit(java/'feedfilter/RegionFilter.java','only = countries(Settings.REGION_ONLY_FROM.get());',
    'only = countries(app.morphe.extension.tiktok.quietscroll.Countries.selected(Settings.REGION_ONLY_FROM.get()));')
shutil.copy(HERE/'ClonePatch.kt',target/'ClonePatch.kt')
