"""Integrate QuietScroll's controls into the pinned Android preferences."""
import re
prefs=java/'settings/preference'
ui='app.morphe.extension.tiktok.quietscroll.StudioUI.'
header=prefs/'SettingsHeader.java'
edit(header,'icon.setImageDrawable(icon(context, colors, Utils.getBuildMetadata()));',
     'icon.setImageDrawable('+ui+'mark());')
edit(header,'return row;', 'return '+ui+'header(context, row, name, version);')
edit(header,'((TextView) name).setTextColor(colors.title);','((TextView) name).setTextColor(0xffffffff);')
edit(header,'((TextView) version).setTextColor(colors.summary);','((TextView) version).setTextColor(0xffc2ded6);')
edit(java/'settings/Settings.java','"settings_category_grid", FALSE','"settings_category_grid", TRUE')
edit(prefs/'MorpheTikTokAboutPreference.java','SOURCE_URL = "https://github.com/SysAdminDoc/hushfeed"',
     'SOURCE_URL = "https://github.com/RealJabran/quietscroll-patches"')
edit(prefs/'AboutSettingsPage.java','        addReleaseNotes(context, screen);',
     '        // QuietScroll releases are delivered through the Manager source.')
p=prefs/'categories/ExtensionPreferenceCategory.java'
s=p.read_text()
p.write_text(s[:s.index('        // Asked from the same opening')] + s[s.index('        if (SettingsStatus.firstLaunchSetupEnabled)'):])
p=prefs/'SettingsUi.java'
for original, replacement in [
    ('ACCENT = Color.rgb(254, 44, 85);','ACCENT = Color.rgb(123, 231, 195);'),
    ('LIGHT_ACCENT = Color.rgb(214, 0, 42);','LIGHT_ACCENT = Color.rgb(0, 106, 83);'),
    ('DARK_HEADING = Color.rgb(32, 213, 236);','DARK_HEADING = Color.rgb(163, 239, 210);'),
    ('LIGHT_BACKGROUND = Color.rgb(245, 245, 248);','LIGHT_BACKGROUND = Color.rgb(240, 246, 245);'),
    ('SWITCH_ON = 0xFF2E9E4C;', 'SWITCH_ON = 0xFF00876C;')]:
    edit(p,'int '+original,'int '+replacement)
edit(prefs/'RestartPendingPreference.java','BUTTON_TEXT = "Tap to apply changes"','BUTTON_TEXT = "Saved · Restart TikTok now"')

# Keep the existing validation and persistence paths. A tap writes the selection
# and Back just closes the sheet. Text editors and destructive actions stay explicit.
for name in ('SettingsRow','NoticeKind','PopupLabel','ProfileShortcut','SearchTab','ProfileTab','ShareAction'):
    p=prefs/(name+'ChecklistPreference.java')
    src=p.read_text()
    start=src.index('        builder.setPositiveButton(')
    end=src.index('\n',src.index('        builder.setNegativeButton(',start))
    src=src[:start]+'''        builder.setPositiveButton(L10n.t(getContext(), "Close"), null);
        builder.setNegativeButton(null, null);'''+src[end:]
    start=src.index('        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener')
    end=src.index('\n    }',start)
    src=src[:start]+'        selectionSaved = true;'+src[end:]
    where=src.index('\n',src.index('else selected.remove(',src.index('check.setOnCheckedChangeListener(')))
    src=src[:where]+'\n                saveSelection();'+src[where:]
    p.write_text(src)
    if name=='ProfileTab':
        for line in ['Collections.swap(rowOrder, from, to);','rowOrder.addAll(ProfileTabs.shownOrder(""));\n        renderRows();']:
            edit(p,line,line+'\n        saveSelection();')
    if name=='ShareAction':
        for line in ['reordered = true;\n            renderRows("");','search.setText("");\n                renderRows("");']:
            edit(p,line,line+'\n            saveSelection();')
p=prefs/'TabSelectionPreference.java'
edit(p,'.setPositiveButton(L10n.t(context, "Save"), null)\n                .setNegativeButton(L10n.t(context, "Cancel"), null)',
     '.setPositiveButton(L10n.t(context, "Close"), null)')
edit(p,'                refreshRowChecks();','                setValue(serializeEnabledKeys(selected));\n                refreshRowChecks();')
edit(p,'            // What was just done,','            setValue(serializeEnabledKeys(selected));\n            // What was just done,')
s=p.read_text()
p.write_text(s[:s.index('        View saveButton = dialog.getButton(')] + s[s.index('\n    }\n\n    private List<OptionRow> getObservedOptions()'):])
p=prefs/'SwitchListPreference.java'
s=p.read_text()
s=s[:s.index('                .setMultiChoiceItems(labels, checked,')] + '''                .setMultiChoiceItems(labels, checked, (open, which, value) -> {
                    BooleanSetting setting = items.get(which).setting;
                    if (!setting.save(value)) {
                        value = setting.savedValue();
                        ((AlertDialog) open).getListView().setItemChecked(which, value);
                        reportSaveFailure();
                    }
                    checked[which] = value;
                    notifyChanged();
                })
                .setPositiveButton(L10n.t(context, "Close"), null)
''' + s[s.index('                .show();'):]
p.write_text(s[:s.index('        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener')] +
             s[s.index('\n    }\n\n    private int indexOf('):])

# Rebrand user-facing strings in the engine, shared UI, catalog and translations.
# Leave code names, URLs, storage keys, original notices and protocol identifiers intact.
def brand(m):
    s=m[0]
    if any(x in s for x in ['://','github.com','GPL','Copyright','NOTICE','SysAdminDoc','(?m)','/hushfeed']):return s
    return re.sub(r'(?<![\w./])(?:Hush[Ff]eed|HUSHFEED)(?![\w./-])','QuietScroll',s)
for base, pattern in [(kt,'*.kt'),(root/'extensions','*.java')]:
    for f in base.rglob(pattern):
        if '/src/main/' not in f.as_posix() or f.stem in ('LicenseNotice','LicensesPreference','ReleaseNotesData'): continue
        s=f.read_text()
        t=re.sub(r'"(?:[^"\\\n]|\\.)*"',brand,s)
        if s!=t:f.write_text(t)
for f in (root/'extensions/tiktok/src/main/l10n').rglob('*'):
    if f.suffix not in ('.txt','.json','.xml','.tsv','.properties') or 'notes' in f.parts: continue
    s=f.read_text()
    t=re.sub(r'[^\n]+',brand,s)
    if s!=t:f.write_text(t)
