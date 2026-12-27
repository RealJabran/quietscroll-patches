"""Keep the normal settings journal and its base Undo. Preserve user data."""
q='app.morphe.extension.tiktok.quietscroll.Recovery.'
settings=java/'settings/Settings.java'
import json
catalog=root/'patches/src/main/resources/settings-defaults.json'
config=json.loads(catalog.read_text())
for key in ('skip_splash_ad','hide_homepage_coin','hide_profile_rewards_shortcut',
            'hide_comment_eggs','hide_paid_partnership','hide_promotional_music',
            'live_feed_filter','live_hide_sponsored','hide_promote_offers','hide_search_rewards'):
    edit(settings,'new BooleanSetting("'+key+'", FALSE','new BooleanSetting("'+key+'", TRUE')
    config['settings'][key]['default']=True
config['settings']['settings_category_grid']['default']=True
catalog.write_text(json.dumps(config,ensure_ascii=False,indent=2)+'\n')
shared=root/'extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/Setting.java'
edit(shared,'    private final T stockDefaultValue;',
     '    private final T stockDefaultValue;\n    public final T quietScrollDefault() { return stockDefaultValue; }')
backup=java/'settings/SettingsBackup.java'
edit(backup,'defaults ? setting.defaultValue : setting.savedValue()',
     'defaults ? '+q+'recommended(setting) : setting.savedValue()')
edit(backup,'        Settings.NETWORK_PROXY_PASSWORD.resetToDefault();',
     '        Settings.NETWORK_PROXY_PASSWORD.resetToDefault();\n        '+q+'afterDefaults(context);')
p=java/'settings/preference/SettingsBackupPreference.java'
edit(p,'if (action == RESET || action == UNDO) run(fragment, action, null);',
     'if (action == RESET) '+q+'show(fragment.getActivity());\n            else if (action == UNDO) run(fragment, action, null);')
edit(p,'Put every setting back to its default straight away. Your current settings are kept for Undo.',
     'Restore Home only or choose recommended defaults with ad filtering. Undo covers the main settings only.')
edit(java/'settings/StartupMessage.java','quietscroll.Countries.welcome(activity)','quietscroll.Recovery.opening(activity)')
