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
