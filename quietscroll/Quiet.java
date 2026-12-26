// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.extension.tiktok.quietscroll;


import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.tiktok.SignedInUser;
import app.morphe.extension.tiktok.blockauthor.Reflect;
import app.morphe.extension.tiktok.interaction.FeedSeek;
import java.util.*;

public final class Quiet {
    static final Deque<Rules.Post> sample=new ArrayDeque<>();
    static final LinkedHashMap<String,String> skipped=new LinkedHashMap<>();
    private static final Set<String> once=new LinkedHashSet<>();
    private static String owner="", mode="";
    static volatile String current="", loopId="";
    static volatile long start,end,position,duration,lastTick;
    private static long lastSeek,seconds,prevTick,dirty;
    static boolean seenTick;
    private static SharedPreferences account;
    private static final Handler main=new Handler(Looper.getMainLooper());

    static synchronized SharedPreferences prefs(Context ctx) {
        String id=SignedInUser.id();
        if(!Rules.validId(id)&&!SignedInUser.confirmedGuest())return null;
        String key=Rules.validId(id)?id:"guest";
        if(!owner.equals(key)){
            owner=key;
            account=ctx.getApplicationContext().getSharedPreferences("quietscroll_"+key,0);
            mode=""; current=""; loopId=""; clear(); seconds=prevTick=dirty=0;
        }
        String selected=account.getString("mode","Personal");
        if(!mode.equals(selected)){mode=selected;clear();loopId="";}
        return account;
    }
    static synchronized void clear(){sample.clear();skipped.clear();once.clear();}
    static synchronized List<Rules.Post> sample(){return new ArrayList<>(sample);}
    static synchronized Map<String,String> skipped(){return new LinkedHashMap<>(skipped);}
    static synchronized void restore(String id){skipped.remove(id);once.add(id);if(once.size()>20)once.remove(once.iterator().next());}
    static String key(SharedPreferences p){return p.getString("mode","Personal")+"/";}
    static Map<String,Long> timed(SharedPreferences p) {
        Map<String,Long> out=new TreeMap<>();
        String prefix=key(p)+"until/";
        long now=System.currentTimeMillis();
        for(Map.Entry<String,?> entry:p.getAll().entrySet()){
            if(!entry.getKey().startsWith(prefix)||!(entry.getValue() instanceof Long))continue;
            long until=(Long)entry.getValue();
            if(until>now)out.put(entry.getKey().substring(prefix.length()),until);
            else p.edit().remove(entry.getKey()).apply();
        }
        return out;
    }
    static boolean paused(){return BaseSettings.PAUSED.savedValue()||BaseSettings.SAFE_MODE.savedValue();}
    static synchronized void resetTime(){seconds=0;prevTick=0;}
    static long day(){return System.currentTimeMillis()/86400000L;}
    static void count(SharedPreferences p,String what,int add){
        if(!p.getBoolean("recap",false)||add==0)return;
        if(!p.contains("stats/"+day()+"/"+what)){SharedPreferences.Editor ed=p.edit();for(String old:p.getAll().keySet())if(old.startsWith("stats/")){try{if(Long.parseLong(old.split("/")[1])<day()-6)ed.remove(old);}catch(RuntimeException ignored){}}ed.apply();}
        String k="stats/"+day()+"/"+what;
        p.edit().putInt(k,p.getInt(k,0)+add).apply();
    }
    /** Runs once on the main feed response after the standard filters. Never touches a grid. */
    public static synchronized List<?> refine(Context c,List<?> list) {
        if(c==null||list==null||list.size()<=1||paused())return list;
        SharedPreferences p=prefs(c);
        if(p==null||!p.getBoolean("enabled",false))return list;
        String k=key(p);
        List<String> filters=Rules.active(p.getString(k+"rules",""),timed(p),System.currentTimeMillis());
        boolean variety=p.getBoolean(k+"variety",false);
        boolean observe=p.getBoolean(k+"preview",true);
        List<Object> kept=new ArrayList<>(list.size());
        Map<String,String> hidden=new LinkedHashMap<>();
        for(Object item:list) {
            String id=Reflect.string(item,"getAid","aid");
            if(!Rules.validId(id)){kept.add(item);continue;}
            Object a=Reflect.property(item,"getAuthor","author");
            String uid=Reflect.string(a,"getUid","uid");
            if(uid==null||owner.equals(uid)){kept.add(item);continue;}
            String desc=Reflect.string(item,"getDesc","desc");
            String title=Reflect.string(Reflect.property(item,"getMusic","music"),"getMusicName","musicName");
            Rules.Post post=new Rules.Post(id,Reflect.string(a,"getUniqueId","uniqueId"),title,
                    desc==null?"":desc.substring(0,Math.min(1500,desc.length())));
            String why=Rules.decide(post,filters,sample,variety);
            if(!observe && why!=null && !once.remove(id))hidden.put(id,why);
            else kept.add(item);
            Rules.add(sample,post);
        }
        if(kept.isEmpty())return list;
        skipped.putAll(hidden);
        while(skipped.size()>20)skipped.remove(skipped.keySet().iterator().next());
        count(p,"hidden",hidden.size());
        return hidden.isEmpty()?list:kept;
    }
    /** Called from FeedSeek's real playback clock. No network, no new player. */
    public static synchronized void tick(Object player,String id,long ms,long length) {
        if(player==null||id==null||length<=0||ms<0)return;
        long now=SystemClock.elapsedRealtime();
        boolean changed=!id.equals(current);
        if(!changed && now-lastTick<150 && (loopId.isEmpty()||ms<end))return;
        if(changed||now-lastTick>1500||now-dirty>=3000){
            Context c=Utils.getContext();
            if(c==null||paused()||prefs(c)==null){loopId="";current="";return;}
            dirty=now;
        }
        if(account==null)return;
        changed=!id.equals(current);
        if(changed) {loopId="";count(account,"starts",1);}
        if(account.getBoolean("recap",false)&&!changed&&prevTick>0&&now-prevTick<2000&&ms>position){
            seconds+=Math.min(now-prevTick,ms-position);
            if(seconds>=10000){count(account,"seconds",(int)(seconds/1000));seconds%=1000;}
        }
        prevTick=lastTick=now; duration=length; current=id;position=ms;seenTick=true;
        if(id.equals(loopId)&&ms>=end&&now-lastSeek>=750){
            lastSeek=now;
            long target=start;
            main.post(()->{if(id.equals(loopId)&&id.equals(current)&&!paused()&&!FeedSeek.seekTo(player,target,length))loopId="";});
        }
    }
}
