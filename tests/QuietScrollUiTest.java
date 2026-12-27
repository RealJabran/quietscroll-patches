// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.extension.tiktok.quietscroll;

import app.morphe.extension.tiktok.settings.Settings;

import android.app.Activity;
import android.app.Dialog;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import app.morphe.extension.tiktok.SettingsContextRule;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=34, qualifiers="w360dp-h640dp-night-mdpi")
public class QuietScrollUiTest {
    @Rule public final SettingsContextRule settings = new SettingsContextRule();
    private static View find(View v,String text){
        if(v instanceof TextView && text.contentEquals(((TextView)v).getText()))return v;
        if(v instanceof ViewGroup){
            ViewGroup group=(ViewGroup)v;
            for(int i=0;i<group.getChildCount();i++){
                View found=find(group.getChildAt(i),text);
                if(found!=null)return found;
            }
        }
        return null;
    }
    private static void tap(View parent,String label){
        View v=find(parent,label);
        assertNotNull("Missing "+label,v);
        while(!v.isClickable())v=(View)v.getParent();
        // A CompoundButton with only an OnCheckedChangeListener toggles while
        // performClick() returns false. Check the control's actual state instead.
        if(v instanceof CompoundButton){
            CompoundButton toggle=(CompoundButton)v;
            boolean before=toggle.isChecked();
            toggle.performClick();
            assertNotEquals(label,before,toggle.isChecked());
        } else {
            assertTrue(label,v.performClick());
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }
    @Test public void countriesPersistOnTapAndChangeTheNextBatch() throws Exception {
        try(org.robolectric.android.controller.ActivityController<Activity> owner=Robolectric.buildActivity(Activity.class).setup()){
            Activity a=owner.get();
            java.lang.reflect.Field preset=Countries.class.getDeclaredField("preset");
            preset.setAccessible(true);
            preset.set(null,"WORLD");
            Countries.local(a).edit().clear().commit();
            Countries.welcome(a);
            Dialog dialog=ShadowDialog.getLatestDialog();
            assertTrue(dialog.isShowing());
            View root=dialog.getWindow().getDecorView();
            tap(root,"United States");
            assertEquals("US",Countries.selected(""));
            assertFalse(dialog.isShowing());
            Countries.welcome(a);
            assertFalse(ShadowDialog.getLatestDialog().isShowing());
            LinearLayout brand=new LinearLayout(a);
            View header=StudioUI.header(a,brand,new TextView(a),new TextView(a));
            tap(header,"Feed countries");
            root=ShadowDialog.getLatestDialog().getWindow().getDecorView();
            tap(root,"Choose several countries");
            tap(root,"Pakistan");
            assertEquals("US,PK",Countries.selected(""));
            tap(root,"Hide posts without a country");
            assertTrue(Countries.strict());
            tap(root,"Worldwide");
            assertEquals("",Countries.selected("GB"));
            tap(root,"Close");
            assertEquals("WORLD",Countries.choice(a));
            preset.set(null,null);
        }
    }

    @Test public void recommendationsAreOptionalAndScopedToForYou() throws Exception {
        try(org.robolectric.android.controller.ActivityController<Activity> owner=Robolectric.buildActivity(Activity.class).setup()){
            Activity a=owner.get();
            java.lang.reflect.Field installed=ForYou.class.getDeclaredField("installed");
            installed.setAccessible(true);installed.set(null,true);
            Countries.local(a).edit().clear().putString("country","PK").putBoolean("strict",true).commit();
            java.util.Map<String,String> fields=new java.util.LinkedHashMap<>();
            fields.put("region","PK");fields.put("sys_region","PK");fields.put("language","ur");
            ForYou.begin("/aweme/v1/feed/");ForYou.finish(fields);
            assertEquals("PK",fields.get("region"));
            View header=StudioUI.header(a,new LinearLayout(a),new TextView(a),new TextView(a));
            tap(header,"For You region");
            tap(ShadowDialog.getLatestDialog().getWindow().getDecorView(),"United States");
            assertEquals("US",ForYou.choice(a));
            assertEquals("WORLD",Countries.choice(a));
            assertFalse(Countries.local(a).getBoolean("strict",true));
            for(String path:new String[]{null,"","/aweme/v1/following/feed/","/aweme/v1/feed/other","/passport/login/","/webcast/feed/","/aweme/v1/search/"}){
                ForYou.begin(path);ForYou.finish(fields);assertEquals("PK",fields.get("region"));
            }
            ForYou.begin("/aweme/v2/feed/");ForYou.finish(fields);
            assertEquals("US",fields.get("region"));assertEquals("US",fields.get("sys_region"));
            assertEquals("ur",fields.get("language"));assertEquals(3,fields.size());
            fields.put("region","PK");ForYou.finish(fields);assertEquals("PK",fields.get("region"));
            tap(header,"For You region");
            tap(ShadowDialog.getLatestDialog().getWindow().getDecorView(),"Use TikTok default");
            assertEquals("",ForYou.choice(a));installed.set(null,null);
        }
    }

    @Test public void homeRepairAndRecommendedResetAreDifferent() throws Exception {
        android.content.Context c=org.robolectric.RuntimeEnvironment.getApplication();
        assertTrue(Settings.SEARCH_INSTEAD_OF_HOME.save(true));
        assertTrue(Settings.HIDE_SETTINGS_ROW.save(true));
        assertTrue(Settings.BOTTOM_BAR_COLLAPSED.save(true));
        assertTrue(Settings.REMOVE_ADS.save(false));
        ForYou.choose(c,"US");
        assertTrue(Recovery.needsHelp());
        app.morphe.extension.shared.settings.Setting.saveAll(Recovery.navigation());
        assertFalse(Recovery.needsHelp());
        assertEquals("US",ForYou.choice(c));
        assertFalse(Settings.REMOVE_ADS.savedValue());
        android.content.SharedPreferences local=c.getSharedPreferences("quietscroll_sample",0);
        local.edit().putString("Study/notes","notes").putBoolean("enabled",true)
            .putString("Study/rules","rule").putInt("stats/0/starts",2).commit();
        Recovery.resetStudio(local);
        assertEquals("notes",local.getString("Study/notes",""));
        assertEquals(2,local.getInt("stats/0/starts",0));
        assertFalse(local.contains("Study/rules"));assertFalse(local.contains("enabled"));
        assertTrue(Settings.HIDE_FEED_TAB_STRIP.save(true));
        assertTrue(Settings.SKIP_SPLASH_AD.save(false));
        app.morphe.extension.tiktok.settings.SettingsBackup.reset(c);
        assertFalse(Recovery.needsHelp());
        assertTrue(Settings.REMOVE_ADS.savedValue());
        assertTrue(Settings.SKIP_SPLASH_AD.savedValue());
        assertTrue(Settings.HIDE_COMMENT_EGGS.savedValue());
        assertTrue(Settings.HIDE_PAID_PARTNERSHIP.savedValue());
        assertTrue(Settings.HOME_TAB_OPENS_SETTINGS.savedValue());
        assertEquals("",ForYou.choice(c));assertEquals("WORLD",Countries.choice(c));
    }
}
