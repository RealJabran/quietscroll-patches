// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.extension.tiktok.quietscroll;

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
}
