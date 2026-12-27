"""Refresh the immutable region snapshot for each new batch. Skip all UI at patch time."""
region=java/'feedfilter/RegionFilter.java'
q='app.morphe.extension.tiktok.quietscroll.'
edit(region,'    RegionFilter() {','    private final boolean strict;\n\n    RegionFilter() {\n        strict = '+q+'Countries.strict();')
edit(region,'only = countries(Settings.REGION_ONLY_FROM.get());',
    'only = countries('+q+'Countries.selected(Settings.REGION_ONLY_FROM.get()));')
src=region.read_text()
region.write_text(src[:src.index('        if (region == null) return false;')] +
    '        return '+q+'Markets.skip(region, only, never, strict);\n    }\n}\n')
edit(java/'feedfilter/FeedItemsFilter.java','            if (filter.getEnabled()) {',
    '''            if (filter instanceof RegionFilter) filter = new RegionFilter();
            if (filter.getEnabled()) {''')
for k in ('region_only_from','region_never_from'):
    edit(java/'settings/Settings.java','("'+k+'", "", true)','("'+k+'", "", false)')
edit(java/'settings/StartupMessage.java','            UpdateNotice.onOpening(activity);',
    '            MAIN.post(() -> '+q+'Countries.welcome(activity));')
prefs=java/'settings/preference'
p=prefs/'categories/FeedFilterPreferenceCategory.java'
s=p.read_text()
a=s.index('        addPreference(new InputTextPreference(context, "Only from these countries"')
b=s.index('        addPreference(new InputTextPreference(context, "Never from these countries"')
p.write_text(s[:a]+'''        if (app.morphe.extension.tiktok.quietscroll.StudioUI.available(context)) {
            android.preference.Preference picker = new android.preference.Preference(context);
            picker.setTitle("Feed countries");
            picker.setSummary("Search countries or choose Worldwide. Changes apply to new posts.");
            picker.setKey("quietscroll_feed_countries");
            picker.setOnPreferenceClickListener(row -> {
                app.morphe.extension.tiktok.quietscroll.StudioUI.pick(context);
                return true;
            });
            addPreference(picker);
        } else {
''' +s[a:b]+'        }\n'+s[b:])
