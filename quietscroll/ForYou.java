// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.extension.tiktok.quietscroll;

import android.content.Context;
import app.morphe.extension.shared.Utils;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.regex.Pattern;

/** A recommendation preference for the global For You timeline only. */
public final class ForYou {
    private static final Pattern TIMELINE=Pattern.compile("/aweme/v[0-9]+/feed/");
    private static final ThreadLocal<Boolean> timeline=new ThreadLocal<>();
    private static final String[] FIELDS={"region","current_region","sys_region"};
    private static volatile Boolean installed;
    private static volatile String last="";
    private ForYou(){}

    static boolean available(Context c){
        if(installed==null){
            try(InputStream stream=c.getAssets().open("quietscroll-foryou.txt")){
                installed=stream.read()=='1';
            }catch(IOException missing){installed=false;}
        }
        return installed;
    }

    static String choice(Context c){
        return Markets.code(Countries.local(c).getString("recommendation",""));
    }

    static void choose(Context c,String value){
        String code=Markets.code(value);
        if(!value.isEmpty() && code.isEmpty())throw new IllegalArgumentException("Invalid country");
        android.content.SharedPreferences.Editor edit=Countries.local(c).edit().putString("recommendation",code);
        // A stale strict allowlist could make the new region's results disappear.
        if(!code.isEmpty())edit.putString("country",Markets.WORLD).putBoolean("strict",false).putBoolean("welcome",true);
        edit.apply();
        last="";
    }

    static String status(Context c){
        String code=choice(c);
        if(code.isEmpty())return "Using TikTok’s recommendations";
        if(Quiet.paused())return "Paused · "+Markets.name(code);
        String result=last;
        return Markets.name(code)+(result.equals(code)?" · Applied to a feed request":
                result.equals("-")?" · No matching region fields":" · Waiting for a new feed request");
    }

    // Only an exact path is eligible. Never store the URL or any other request data.
    public static void begin(String path){
        timeline.remove();
        if(path!=null && path.length()<=32 && TIMELINE.matcher(path).matches())timeline.set(Boolean.TRUE);
    }

    public static void finish(Map<?,?> params){
        boolean match=Boolean.TRUE.equals(timeline.get());
        timeline.remove();
        if(!match||params==null)return;
        try {
            Context c=Utils.getContext();
            if(c==null||Quiet.paused())return;
            String code=choice(c);
            if(code.isEmpty())return;
            last=apply(params,code)?code:"-";
        } catch(RuntimeException | LinkageError ignored){
            // A missing setting or unsupported parameter layout must not break the feed.
        }
    }

    @SuppressWarnings({"rawtypes","unchecked"})
    static boolean apply(Map params,String code){
        if(Markets.code(code).isEmpty())return false;
        boolean found=false;
        for(String field:FIELDS){
            Object value=params.get(field);
            if(value instanceof String && !Markets.code((String)value).isEmpty()){
                params.put(field,code);
                found=true;
            }
        }
        return found;
    }
}
