// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.extension.tiktok.quietscroll;
import android.content.Context;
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
    static String choice(Context context) {
        return context.getSharedPreferences("quietscroll_market",0).getString("country",bundled(context));
    }
    public static String selected(String original) {
        try {
            Context ctx=Utils.getContext();
            if(ctx==null||Quiet.paused()||bundled(ctx).isEmpty())return original;
            String setting=choice(ctx);
            return "WORLD".equals(setting)?original:setting;
        }catch(RuntimeException | LinkageError unavailable){return original;}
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
