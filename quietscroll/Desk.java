// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.extension.tiktok.quietscroll;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.*;
import android.net.Uri;
import android.text.InputType;
import android.widget.*;
import android.graphics.Color;
import android.os.StatFs;
import app.morphe.extension.tiktok.settings.Settings;
import app.morphe.extension.tiktok.settings.SettingsStatus;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;
import java.util.function.Consumer;

public final class Desk {
    private final Activity a;
    private final SharedPreferences prefs;
    private final String prefix;
    private final boolean editionOnly;
    private Desk(Activity a, SharedPreferences p){this.a=a;editionOnly=p==null;this.prefs=p;this.prefix=editionOnly?"":Quiet.key(p);}
    public static void open(Activity a) {
        if(a==null||a.isFinishing())return;
        SharedPreferences p=Quiet.prefs(a);
        if(p==null){new Desk(a,null).countries();return;}
        new Desk(a,p).home();
    }
    private boolean live(){return !a.isFinishing()&&!a.isDestroyed()&&(editionOnly||(Quiet.prefs(a)==prefs&&prefix.equals(Quiet.key(prefs))));}
    private boolean get(String k){return prefs.getBoolean(k,false);}
    private void toast(String s){Toast.makeText(a,s,Toast.LENGTH_LONG).show();}
    private void info(String t,String m){new AlertDialog.Builder(a).setTitle(t).setMessage(m).setPositiveButton("Done",null).show();}
    private void menu(String title,String[] names,Consumer<Integer> action){
        if(!live())return;
        new AlertDialog.Builder(a).setTitle(title).setItems(names,(dialog,i)->{
            if(live())action.accept(i);
        }).setNegativeButton("Close",null).show();
    }
    private void confirm(String text,Runnable action){
        new AlertDialog.Builder(a).setMessage(text).setNegativeButton("Cancel",null)
         .setPositiveButton("Confirm",(d,i)->{if(live())action.run();}).show();
    }
    private int dp(int n){return Math.round(a.getResources().getDisplayMetrics().density*n);}
    private void form(String title,String help,String[] hints,String[] values,String label, Consumer<String[]> fn){
        LinearLayout box=new LinearLayout(a);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(20),dp(10),dp(20),dp(10));
        TextView text=new TextView(a);text.setText(help);box.addView(text);
        EditText[] fields=new EditText[hints.length];
        for(int i=0;i<hints.length;i++){
            EditText f=new EditText(a);f.setHint(hints[i]);f.setContentDescription(hints[i]);f.setText(values[i]);
            f.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            f.setMaxLines(8);box.addView(f);fields[i]=f;
        }
        ScrollView scroll=new ScrollView(a);scroll.addView(box);
        AlertDialog d=new AlertDialog.Builder(a).setTitle(title).setView(scroll).setPositiveButton(label,null).setNegativeButton("Cancel",null).create();
        d.show();d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            if(!live()){d.dismiss();return;}
            String[] data=new String[fields.length];
            for(int i=0;i<fields.length;i++)data[i]=fields[i].getText().toString().trim();
            try{fn.accept(data);d.dismiss();}catch(IllegalArgumentException bad){toast("Check the values. "+bad.getMessage());}
        });
    }
    private void home(){
        menu("QuietScroll Studio · "+prefs.getString("mode","Personal"),new String[]{
            "Switch profile","Smart filters and preview","Recently hidden · "+Quiet.skipped().size(),
            "Research notebook","Study loop","Weekly recap","Storage planner","Layout preview",
            "Patch availability","Pause Studio and clear recent items","Reset this profile’s rules","Edition and post countries"},i->{
            switch(i){
                case 11:countries();break;
                case 0:menu("Local profile",Rules.PROFILES,n->{prefs.edit().putString("mode",Rules.PROFILES[n]).apply();open(a);});break;
                case 1:filters();break;
                case 2:review();break;
                case 3:notes("");break;
                case 4:study();break;
                case 5:recap();break;
                case 6:planner();break;
                case 7:layout();break;
                case 8:status();break;
                case 9:prefs.edit().putBoolean("enabled",false).putBoolean("recap",false).apply();Quiet.loopId="";Quiet.clear();toast("Studio paused. Other switches are in Pause and diagnostics.");break;
                case 10:confirm("Clear this profile’s filters? Notes and recap stay on this device.",()->{
                    SharedPreferences.Editor ed=prefs.edit();
                    for(String k:prefs.getAll().keySet())if(k.startsWith(prefix+"until/"))ed.remove(k);
                    ed.remove(prefix+"rules").remove(prefix+"backup").remove(prefix+"variety").remove(prefix+"preview").apply();
                    Quiet.clear();filters();
                });break;
            }
        });
    }
    private void countries(){
        String edition=Countries.edition(a);
        if(Countries.bundled(a).isEmpty()){info(edition,"Include QuietScroll country preferences in Morphe to choose post countries.");return;}
        String current=Countries.choice(a);
        menu(edition+" · "+current,new String[]{"Worldwide · use base filters","United States","Pakistan","United Kingdom","United Arab Emirates","Saudi Arabia","Choose a country","Multiple countries","Restore bundle preference"},i->{
            if(i<=5){saveCountries(new String[]{"WORLD","US","PK","GB","AE","SA"}[i]);return;}
            if(i==8){saveCountries(Countries.bundled(a));return;}
            if(i==6){
                List<String> names=new ArrayList<>();
                for(String c:Locale.getISOCountries()) names.add(new Locale("",c).getDisplayCountry()+" · "+c);
                Collections.sort(names);
                menu("Post country",names.toArray(new String[0]),j->{String n=names.get(j);saveCountries(n.substring(n.length()-2));});return;
            }
            form("Choose countries","Enter ISO codes separated by commas. This filter operates on post metadata only.",new String[]{"US,GB,PK"},new String[]{current.equals("WORLD")?"":current},"Review",v->{
                Set<String> valid=new HashSet<>(Arrays.asList(Locale.getISOCountries()));
                Set<String> result=new LinkedHashSet<>();
                for(String c:v[0].toUpperCase(Locale.ROOT).split(",",-1)){
                    if(!valid.contains(c.trim()))throw new IllegalArgumentException("Invalid country code.");
                    result.add(c.trim());
                }
                if(result.size()>50)throw new IllegalArgumentException("Choose at most 50 countries.");
                saveCountries(String.join(",",result));
            });
        });
    }
    private void saveCountries(String codes){
        confirm("Use "+codes+" on this installation? Restart TikTok after saving. Posts with unknown country remain visible. Base country exclusions still apply. This cannot request new posts from another country or change account eligibility.",()->{
            a.getSharedPreferences("quietscroll_market",0).edit().putString("country",codes).apply();
            toast("Saved. Restart TikTok to apply.");
        });
    }
    private void filters(){
        if(!SettingsStatus.feedFilterEnabled){info("Feed filter needed","Include Feed filter in Morphe to use Studio rules.");return;}
        boolean on=get("enabled"), test=prefs.getBoolean(prefix+"preview",true), variety=get(prefix+"variety");
        menu("Feed rules · "+(on?(test?"Preview only":"Active"):"Off"),new String[]{
            on?"Stop sampling and filtering":"Enable on-device sampling",
            "Edit rules and preview","Mute for a while","Review temporary mutes",
            test?"Apply rules to new batches":"Switch to preview only",variety?"Disable variety limit":"Limit repeated creators and sounds",
            "Undo last rule edit"},i->{
            switch(i){
                case 0:prefs.edit().putBoolean("enabled",!on).putBoolean(prefix+"preview",true).apply();Quiet.clear();filters();break;
                case 1:form("Preview rules","One per line. Use a word, #tag, @handle or sound:title. Matches use the latest 20 eligible candidates in memory.",
                    new String[]{"Topics or handles"},new String[]{prefs.getString(prefix+"rules","")},"Preview",d->{
                    List<String> parsed=Rules.parse(d[0]);
                    List<String> rules=Rules.active(d[0],Quiet.timed(prefs),System.currentTimeMillis());
                    new AlertDialog.Builder(a).setTitle("Recent feed sample").setMessage(Rules.preview(Quiet.sample(),rules,variety))
                        .setNegativeButton("Discard",null).setPositiveButton("Save in preview",(z,j)->{
                            if(!live())return;
                            prefs.edit().putString(prefix+"backup",prefs.getString(prefix+"rules",""))
                                .putString(prefix+"rules",String.join("\n",parsed)).putBoolean(prefix+"preview",true).apply();filters();
                        }).show();
                });break;
                case 2:form("Temporary mute","Use one caption phrase, #tag, @handle or sound:title.",new String[]{"Rule"},new String[]{""},"Duration",d->{
                    List<String> rules=Rules.parse(d[0]);
                    if(rules.size()!=1||Quiet.timed(prefs).size()>=100)throw new IllegalArgumentException("One rule per mute, up to 100 mutes.");
                    menu("Mute for",new String[]{"1 hour","24 hours","7 days"},n->{
                        prefs.edit().putLong(prefix+"until/"+rules.get(0),System.currentTimeMillis()+new long[]{1,24,168}[n]*3600000L).apply();
                        filters();
                    });
                });break;
                case 3:Map<String,Long> until=Quiet.timed(prefs);List<String> labels=new ArrayList<>(),keys=new ArrayList<>(until.keySet());
                    for(String k:keys)labels.add(k+" · until "+java.text.DateFormat.getDateTimeInstance().format(new Date(until.get(k))));
                    if(labels.isEmpty()){toast("No temporary mutes");break;}
                    menu("Tap to unmute",labels.toArray(new String[0]),j->{prefs.edit().remove(prefix+"until/"+keys.get(j)).apply();filters();});break;
                case 4:if(!on){toast("Enable sampling first.");break;}
                    prefs.edit().putBoolean(prefix+"preview",!test).apply();filters();break;
                case 5:prefs.edit().putBoolean(prefix+"variety",!variety).putBoolean(prefix+"preview",true).apply();
                    toast("Variety limits the fourth matching creator or sound among the last 20 candidates.");filters();break;
                case 6:if(!prefs.contains(prefix+"backup")){toast("No rule backup yet.");break;}
                    prefs.edit().putString(prefix+"rules",prefs.getString(prefix+"backup","")).remove(prefix+"backup").putBoolean(prefix+"preview",true).apply();filters();break;
            }
        });
    }
    private void review(){
        Map<String,String> m=Quiet.skipped();List<String> ids=new ArrayList<>(m.keySet());Collections.reverse(ids);
        if(ids.isEmpty()){info("Nothing hidden by Studio","Only Studio matches from this session appear here. Built-in feed filters run separately.");return;}
        List<String> rows=new ArrayList<>();for(String id:ids)rows.add(m.get(id)+" · …"+id.substring(id.length()-5));
        menu("Hidden by rule",rows.toArray(new String[0]),i->{
            String id=ids.get(i);
            menu("Hidden by "+m.get(id),new String[]{"Allow once and reopen","Edit rules","Forget recent items"},n->{
                if(n==0){Quiet.restore(id);openVideo(id);}else if(n==1)filters();else Quiet.clear();
            });
        });
    }
    private void openVideo(String id){
        try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(Rules.url(id))).setPackage(a.getPackageName()));}
        catch(ActivityNotFoundException e){info("Open this link manually",Rules.url(id));}
    }
    private JSONArray book(){
        try{return new JSONArray(prefs.getString(prefix+"notes","[]"));}catch(Exception e){return new JSONArray();}
    }
    private String line(JSONObject n){return n.optString("tag")+" · "+Rules.time(n.optLong("ms"))+"\n"+n.optString("note");}
    private void notes(String query){
        JSONArray all=book();
        ArrayList<String> rows=new ArrayList<>(Arrays.asList("Add note","Search tags and notes","Export matching notes as text"));
        ArrayList<Integer> indexes=new ArrayList<>();
        for(int i=all.length()-1;i>=0;i--){
            JSONObject o=all.optJSONObject(i);
            if(o!=null&&Rules.norm(line(o)).contains(Rules.norm(query))){rows.add(line(o));indexes.add(i);}
        }
        menu("Research · "+indexes.size()+" notes",rows.toArray(new String[0]),i->{
            if(i==0){editNote(all,-1);return;}
            if(i==1){form("Search notebook","Leave blank to show everything.",new String[]{"Search"},new String[]{query},"Search",x->notes(x[0]));return;}
            if(i==2){
                if(indexes.isEmpty()){toast("No notes selected.");return;}
                StringBuilder b=new StringBuilder();
                for(int ix:indexes){JSONObject o=all.optJSONObject(ix);b.append(line(o)).append("\n").append(Rules.url(o.optString("id"))).append("\n\n");}
                confirm("Share "+indexes.size()+" matching notes and their video links with an app you choose?",()->{
                    Intent share=new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,b.toString());
                    a.startActivity(Intent.createChooser(share,"Export notes"));
                });return;
            }
            int ix=indexes.get(i-3);JSONObject note=all.optJSONObject(ix);
            menu(line(note),new String[]{"Open video","Edit","Delete this note"},n->{
                if(n==0)openVideo(note.optString("id"));
                else if(n==1)editNote(all,ix);
                else confirm("Delete this note?",()->{all.remove(ix);prefs.edit().putString(prefix+"notes",all.toString()).apply();notes(query);});
            });
        });
    }
    private void editNote(JSONArray all,int ix){
        if(ix<0&&all.length()>=100){toast("Export and remove older notes first. Limit 100 per profile.");return;}
        JSONObject old=ix<0?new JSONObject():all.optJSONObject(ix);
        String current=Rules.validId(Quiet.current)?Quiet.current:"";
        form("Private note","Check the last playing video ID or paste a full TikTok video URL. Notes stay on this phone until you export or delete them.",
                new String[]{"Video URL or ID","Minute:second","Tags","Note"},
                new String[]{old.optString("id",current),Rules.time(old.optLong("ms",Quiet.position)),old.optString("tag"),old.optString("note")},"Save",x->{
            String id=x[0].replaceFirst("^https://(?:www\\.|m\\.)?tiktok\\.com/(?:@[^/]+|share)/video/","").split("[/?#]",-1)[0];
            long time=Rules.seconds(x[1]);
            if(!Rules.validId(id)||time<0||x[3].isEmpty()||x[3].length()>600||x[2].length()>80)
                throw new IllegalArgumentException("Check video ID, time, tags (80) and note (1–600).");
            try{
                JSONObject n=new JSONObject().put("id",id).put("ms",time*1000).put("tag",x[2]).put("note",x[3]);
                all.put(ix<0?all.length():ix,n);
                prefs.edit().putString(prefix+"notes",all.toString()).apply();
                notes("");
            }catch(org.json.JSONException e){toast("Note could not be saved.");}
        });
    }
    private void study(){
        String id=Quiet.current;long duration=Quiet.duration;
        if(!Quiet.loopId.isEmpty()){Quiet.loopId="";toast("Loop stopped");return;}
        if(!Rules.validId(id)||duration<1200||!Quiet.seenTick){
            info("No playback clock yet","Include Double-tap controls, play a video, then return here. Photos have no playback clock.");return;
        }
        form("Repeat a section","Last playing video "+id+" · "+Rules.time(duration)+". Use m:ss or seconds. Return to the same video to repeat. Changing videos ends the loop.",
            new String[]{"Start","End"},new String[]{"0:00",Rules.time(Math.min(10000,duration))},"Set loop",x->{
            long start=Rules.seconds(x[0])*1000,end=Rules.seconds(x[1])*1000;
            if(!id.equals(Quiet.current)||!Rules.loopOk(start,end,duration))throw new IllegalArgumentException("Choose at least one second inside the current video.");
            Quiet.start=start;Quiet.end=end;Quiet.loopId=id;toast("Loop set. Open Study loop again to stop.");
        });
    }
    private void recap(){
        int starts=0,seconds=0,hidden=0;long day=Quiet.day();
        for(long i=day-6;i<=day;i++){
            String k="stats/"+i+"/";starts+=prefs.getInt(k+"starts",0);seconds+=prefs.getInt(k+"seconds",0);hidden+=prefs.getInt(k+"hidden",0);
        }
        boolean enabled=get("recap");
        new AlertDialog.Builder(a).setTitle("Last seven days").setMessage("Playback  "+Rules.time(seconds*1000L)+"\nVideo starts  "+starts+"\nStudio skips  "+hidden+
            "\n\nLocal estimates from player updates and feed responses. Counts starts, not TikTok views. Uses UTC days. No video list is saved.")
            .setPositiveButton(enabled?"Pause":"Enable",(d,i)->{if(live())prefs.edit().putBoolean("recap",!enabled).apply();})
            .setNeutralButton("Clear totals",(d,i)->confirm("Clear this account’s local totals?",()->{
                SharedPreferences.Editor ed=prefs.edit();for(String k:prefs.getAll().keySet())if(k.startsWith("stats/"))ed.remove(k);
                ed.apply();Quiet.resetTime();recap();
            })).setNegativeButton("Close",null).show();
    }
    private void planner(){
        form("Storage planner","Estimate the space required for videos you can save. Actual size depends on compression.",
            new String[]{"Number of videos","Average seconds","Average bitrate in kbps"},new String[]{"10","45","4000"},"Estimate",x->{
            long n=Rules.estimateMiB(Integer.parseInt(x[0]),Integer.parseInt(x[1]),Integer.parseInt(x[2]));
            if(n<0)throw new IllegalArgumentException("Use 1–500 videos and positive duration and bitrate.");
            long free=new StatFs(a.getFilesDir().getPath()).getAvailableBytes()/1048576L;
            info("Estimated storage",n+" MiB required\n"+free+" MiB free on internal storage"+(n>free?"\nInsufficient room. Reduce the selection.":""));
        });
    }
    private void layout(){
        if(!SettingsStatus.videoOverlaysEnabled||!SettingsStatus.feedTextSizeEnabled){info("Layout preview","Include Hide video overlays and Feed text sizes.");return;}
        LinearLayout panel=new LinearLayout(a);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(18),dp(16),dp(18),dp(16));panel.setBackgroundColor(Color.rgb(14,40,47));
        TextView sample=new TextView(a);sample.setTextColor(Color.WHITE);sample.setText("@quietscroll\nA longer caption to check how text wraps around larger controls.");panel.addView(sample);
        TextView touch=new TextView(a);touch.setText("  Save    Share    Audio");touch.setTextColor(Color.rgb(176,241,200));panel.addView(touch);
        TextView label=new TextView(a);label.setTextColor(Color.WHITE);panel.addView(label);
        SeekBar size=new SeekBar(a);size.setMax(14);panel.addView(size);
        int initial=Settings.FEED_DESCRIPTION_TEXT_SIZE.savedValue();
        size.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar bar,int value,boolean user){sample.setTextSize(value+12);touch.setTextSize(value>=6?19:16);label.setText((value+12)+" sp  ·  "+(value>=6?"larger touch areas":"standard touch areas"));}
            public void onStartTrackingTouch(SeekBar bar){}
            public void onStopTrackingTouch(SeekBar bar){}
        });
        size.setProgress(2);size.setProgress(initial==0?4:Math.min(14,Math.max(0,initial-12)));
        new AlertDialog.Builder(a).setTitle("Feed layout preview").setView(panel).setNegativeButton("Cancel",null)
            .setPositiveButton("Apply",(d,i)->{if(live()){
                Settings.FEED_DESCRIPTION_TEXT_SIZE.save(size.getProgress()+12);
                Settings.TOUCH_TARGET_SCALE.save(size.getProgress()>=6?"1.2":"1");toast("Saved. Reopen the feed to check the layout.");
            }}).show();
    }
    private void status(){
        String[] labels={"Feed filters","Overlay controls","Feed text","Double tap","Long press","Playback speed","Advanced saving","Subtitle tools"};
        boolean[] states={SettingsStatus.feedFilterEnabled,SettingsStatus.videoOverlaysEnabled,SettingsStatus.feedTextSizeEnabled,SettingsStatus.doubleTapEnabled,
            SettingsStatus.longPressEnabled,SettingsStatus.playbackSpeedEnabled,SettingsStatus.advancedDownloadsEnabled,SettingsStatus.subtitleToolsEnabled};
        StringBuilder b=new StringBuilder(Countries.edition(a)+" · Studio 0.2.0\n");
        for(int i=0;i<labels.length;i++)b.append("\n").append(labels[i]).append(states[i]?"  · included":"  · unavailable");
        b.append("\nPlayback clock  · ").append(Quiet.seenTick?"observed":"not observed");
        info("Patch availability",b+"\n\nInclusion alone does not verify runtime compatibility. Based on Hushfeed by SysAdminDoc and contributors.");
    }
}
