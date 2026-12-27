// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.extension.tiktok.quietscroll;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.tiktok.settings.Settings;
import app.morphe.extension.tiktok.settings.SettingsBackup;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/** Recovery is available even when Studio cannot identify an account. */
public final class Recovery {
    private static final AtomicBoolean busy=new AtomicBoolean();
    private static final String OFFER="layout_offer";
    private Recovery(){}

    // Reset to the shipped values even if the user enabled everything in
    // Manager. Never reduce an existing app lock or the locked time budget.
    public static Object recommended(Setting<?> setting){
        if(setting==Settings.APP_LOCK || setting==Settings.APP_LOCK_TIMEOUT)return setting.savedValue();
        if(setting==BaseSettings.SANITIZE_SHARING_LINKS)return true;
        return setting.quietScrollDefault();
    }

    static Map<Setting<?>,Object> navigation(){
        Map<Setting<?>,Object> values=new LinkedHashMap<>();
        for(Setting<?> s:new Setting<?>[]{
            Settings.SEARCH_INSTEAD_OF_HOME, Settings.SEARCH_BOTTOM_TAB, Settings.BOTTOM_SHORTCUT_TAB,
            Settings.BOTTOM_NAVIGATION,Settings.BOTTOM_NAVIGATION_TABS,Settings.BOTTOM_NAVIGATION_BLOCK_NEW_TABS,
            Settings.DISCOVER_BOTTOM_TAB, Settings.COMMUNITY_BOTTOM_TAB, Settings.SHOP_BOTTOM_TAB,
            Settings.FRIENDS_TOP_TAB, Settings.FEED_NAVIGATION, Settings.FEED_NAVIGATION_TABS,
            Settings.FEED_NAVIGATION_BLOCK_NEW_TABS, Settings.HIDE_FEED_TAB_STRIP,
            Settings.HIDE_BOTTOM_TAB_LABELS,Settings.BOTTOM_TAB_NAME_HOME,Settings.BOTTOM_TAB_ICON_STYLE,
            Settings.BOTTOM_BAR_HEIGHT, Settings.FOR_YOU_TAB_NAME, Settings.START_PAGE,
            Settings.COLLAPSE_BOTTOM_BAR,Settings.BOTTOM_BAR_COLLAPSED, Settings.SEE_THROUGH_BOTTOM_BAR,
            Settings.FLOATING_BOTTOM_BAR,Settings.PAGES_UNDER_BOTTOM_BAR,Settings.CLEAR_DISPLAY,
            Settings.AUTOMATIC_CLEAR_DISPLAY,Settings.HIDE_CLEAR_DISPLAY_CONTROLS,
            Settings.FADE_CONTROLS_OPACITY,Settings.FADE_TOP_TABS_OPACITY,Settings.FADE_BOTTOM_BAR_OPACITY,
            Settings.HIDE_SETTINGS_ROW,Settings.SETTINGS_ROW_PICKS,Settings.HOME_TAB_OPENS_SETTINGS,
            Settings.HOLD_HOME_SETTINGS,Settings.FOR_YOU_HOLD_OPENS_WATCH_HISTORY
        })values.put(s,s.quietScrollDefault());
        return values;
    }

    static boolean needsHelp(){
        return Settings.SEARCH_INSTEAD_OF_HOME.savedValue() || Settings.HIDE_SETTINGS_ROW.savedValue()
            || Settings.BOTTOM_NAVIGATION.savedValue() || Settings.HIDE_FEED_TAB_STRIP.savedValue()
            || Settings.COLLAPSE_BOTTOM_BAR.savedValue() || Settings.BOTTOM_BAR_COLLAPSED.savedValue()
            || Settings.AUTOMATIC_CLEAR_DISPLAY.savedValue() || Settings.CLEAR_DISPLAY.savedValue()
            || Settings.FADE_BOTTOM_BAR_OPACITY.savedValue()<30 || Settings.FADE_CONTROLS_OPACITY.savedValue()<30;
    }

    public static void opening(Activity a){
        if(a==null||a.isFinishing()||a.isDestroyed())return;
        try {
            SharedPreferences p=Countries.local(a);
            if(needsHelp()&&!p.getBoolean(OFFER,false)){
                new AlertDialog.Builder(a).setTitle("Missing Home or settings?")
                    .setMessage("QuietScroll detected a custom navigation layout. Restore the Home button, tab bar and settings shortcut without changing your other preferences.")
                    .setPositiveButton("Restore Home",(d,i)->run(a,false))
                    .setNegativeButton("Keep layout",(d,i)->p.edit().putBoolean(OFFER,true).apply())
                    .show();
                return;
            }
            if(!needsHelp()&&p.contains(OFFER))p.edit().remove(OFFER).apply();
            Countries.welcome(a);
        }catch(RuntimeException ignored){ /* Settings remains a second route. */ }
    }

    public static void show(Activity a){
        if(a==null||a.isFinishing()||a.isDestroyed())return;
        new AlertDialog.Builder(a).setTitle("Reset settings")
            .setMessage("Restore Home only keeps your other choices. Recommended defaults also reset QuietScroll settings, feed countries and this account’s Studio filters. Ad filters and clean sharing links stay on when included. Your login, drafts, app lock, notes and recap totals stay intact.")
            .setPositiveButton("Recommended defaults",(d,i)->run(a,true))
            .setNeutralButton("Restore Home only",(d,i)->run(a,false))
            .setNegativeButton("Cancel",null).show();
    }

    private static void run(Activity a,boolean all){
        if(!busy.compareAndSet(false,true))return;
        Context c=a.getApplicationContext();
        boolean accepted=Utils.runOnBackgroundThread(()->{
            try {
                if(all)SettingsBackup.reset(c);
                else {
                    Setting.saveAll(navigation());
                    Countries.local(c).edit().remove(OFFER).apply();
                }
                Utils.runOnMainThread(()->{
                    if(a.isFinishing()||a.isDestroyed())return;
                    new AlertDialog.Builder(a).setTitle(all?"Defaults restored":"Home restored")
                        .setMessage("Restart QuietScroll Test or your patched TikTok to reload the layout.")
                        .setPositiveButton("Restart now",(d,i)->Utils.restartApp(a))
                        .setNegativeButton("Later",null).show();
                });
            }catch(Exception error){
                Utils.runOnMainThread(()->Toast.makeText(c,"Reset could not finish. Check Backup and restore before trying again.",Toast.LENGTH_LONG).show());
            }finally{busy.set(false);}
        });
        if(!accepted){
            busy.set(false);
            Toast.makeText(a,"Busy. Try again in a moment.",Toast.LENGTH_SHORT).show();
        }
    }

    public static void afterDefaults(Context c) throws java.io.IOException {
        if(!Settings.BOTTOM_BAR_COLLAPSED.save(false))throw new java.io.IOException("Collapsed bar");
        if(!Countries.local(c).edit().clear().putString("country",Markets.WORLD).putBoolean("welcome",true).commit())
            throw new java.io.IOException("Country preferences");
        synchronized(Quiet.class){
            SharedPreferences account=Quiet.prefs(c);
            if(account!=null)resetStudio(account);
            Quiet.clear();
            Quiet.loopId="";
            Quiet.resetTime();
        }
    }

    static void resetStudio(SharedPreferences account) throws java.io.IOException {
        SharedPreferences.Editor ed=account.edit();
        for(String key:account.getAll().keySet()){
            if(!key.endsWith("/notes")&&!key.startsWith("stats/"))ed.remove(key);
        }
        if(!ed.commit())throw new java.io.IOException("Studio preferences");
    }
}
