// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.extension.tiktok.quietscroll;
import android.content.Context;
import android.content.SharedPreferences;
import app.morphe.extension.tiktok.settings.Settings;
import app.morphe.extension.shared.Utils;
import java.io.*;
import java.nio.charset.StandardCharsets;

public final class Countries {
    private static volatile String preset;
    static String bundled(Context context) {
        if(preset==null){
            try(BufferedReader in=new BufferedReader(new InputStreamReader(
                  context.getAssets().open("quietscroll-countries.txt"),StandardCharsets.UTF_8))){
                preset=in.readLine();
            }catch(IOException absent){preset="";}
        }
        return preset==null?"":preset;
    }
    static SharedPreferences local(Context ctx) {
        return ctx.getSharedPreferences("quietscroll_market",0);
    }
    static String choice(Context ctx) {
        String fallback=bundled(ctx);
        if("WORLD".equals(fallback)&&!Settings.REGION_ONLY_FROM.savedValue().trim().isEmpty())
            fallback=Settings.REGION_ONLY_FROM.savedValue();
        return local(ctx).getString("country", fallback);
    }
    public static String selected(String original) {
        try {
            Context ctx=Utils.getContext();
            if(ctx==null||Quiet.paused()||bundled(ctx).isEmpty())return original;
            String setting=choice(ctx);
            return "WORLD".equals(setting)?"":setting;
        }catch(RuntimeException | LinkageError unavailable){return original;}
    }
    public static boolean strict() {
        Context ctx=Utils.getContext();
        return ctx!=null&&!bundled(ctx).isEmpty()&&!Quiet.paused()&&local(ctx).getBoolean("strict",false);
    }
    public static void welcome(android.app.Activity a) {
        if(a==null || a.isFinishing() || a.isDestroyed() || bundled(a).isEmpty()
                || local(a).contains("welcome") || local(a).contains("country") || Quiet.paused())return;
        try {
            StudioUI.regions(a,true);
        } catch(RuntimeException ignored) {
            // A disappearing activity can leave the region picker to Settings.
        }
    }
    static String edition(Context context) {
        String p=context.getPackageName();
        if("com.zhiliaoapp.musically".equals(p))return "Global · 48.3.3";
        if("com.zhiliaoapp.musically.go".equals(p))return "Lite · 47.8.2";
        try (BufferedReader input = new BufferedReader(new InputStreamReader(
            context.getAssets().open("quietscroll-copy.txt"), StandardCharsets.UTF_8))) {
            if(p.equals(input.readLine())) return "Global · 48.3.3 · Test copy · "+p;
        } catch(IOException ignored) {}
        return "Unrecognized package";
    }
}
