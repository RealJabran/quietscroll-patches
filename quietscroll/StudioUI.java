// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.extension.tiktok.quietscroll;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import app.morphe.extension.tiktok.settings.Settings;
import app.morphe.extension.tiktok.settings.preference.SettingsUi;
import java.util.*;
import java.util.function.Consumer;

/** Programmatic views avoid relying on resource IDs or styles from the host APK. */
public final class StudioUI {
    private static final int MINT=0xffa7f3cf, INK=0xff073934;
    private final Activity a;
    private final int bg, surface, ink, muted, accent, soft;
    private final Dialog dialog;
    private final LinearLayout body;
    private final TextView headline;
    private static final int FULL=-1, FIT=-2;

    private static Activity activity(Context c){
        for(int i=0;i<10 && c instanceof ContextWrapper;i++){
            if(c instanceof Activity)return (Activity)c;
            c=((ContextWrapper)c).getBaseContext();
        }
        return null;
    }
    public static boolean available(Context c){return !Countries.bundled(c).isEmpty();}
    public static void pick(Context c){
        Activity a=activity(c);
        if(a!=null)regions(a,false);
    }
    private static int px(Context c,int v){return Math.round(c.getResources().getDisplayMetrics().density*v);}
    private int dp(int v){return px(a,v);}
    private static GradientDrawable panel(Context c,int radius,int... colors){
        GradientDrawable d=new GradientDrawable();
        if(colors.length==1)d.setColor(colors[0]);
        else {d.setOrientation(GradientDrawable.Orientation.TL_BR);d.setColors(colors);}
        d.setCornerRadius(px(c,radius));
        return d;
    }
    private static TextView label(Context c,String s,float size,int color,boolean bold){
        TextView t=new TextView(c);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));
        t.setIncludeFontPadding(true);
        return t;
    }
    private LinearLayout box(boolean horizontal){
        LinearLayout l=new LinearLayout(a);
        l.setOrientation(horizontal?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
        if(horizontal)l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
    private static void button(View v, Runnable action){
        v.setClickable(true);v.setFocusable(true);
        v.setOnClickListener(ignored->action.run());
        v.setForeground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x3347be9b),
            null,panel(v.getContext(),14,Color.WHITE)));
    }
    private static LinearLayout.LayoutParams weight(){return new LinearLayout.LayoutParams(0,FIT,1);}
    private static LinearLayout.LayoutParams gap(Context c,int top){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(FULL,FIT);p.topMargin=px(c,top);return p;
    }
    public static Drawable mark(){
        return new Drawable(){
            final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            public void draw(Canvas canvas){
                Rect b=getBounds();int save=canvas.save();canvas.translate(b.left,b.top);
                canvas.scale(b.width()/48f,b.height()/48f);
                p.setColor(MINT);p.setStyle(Paint.Style.FILL);
                canvas.drawRoundRect(0,0,48,48,16,16,p);
                p.setColor(INK);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(4);p.setStrokeCap(Paint.Cap.ROUND);
                canvas.drawCircle(23,23,12,p);canvas.drawLine(28,28,37,37,p);
                p.setStrokeWidth(3);canvas.drawLine(20,21,26,21,p);canvas.drawLine(20,26,23,26,p);
                canvas.restoreToCount(save);
            }
            public void setAlpha(int alpha){p.setAlpha(alpha);}
            public void setColorFilter(ColorFilter filter){p.setColorFilter(filter);}
            public int getOpacity(){return PixelFormat.TRANSLUCENT;}
            public int getIntrinsicWidth(){return 48;}
            public int getIntrinsicHeight(){return 48;}
        };
    }
    /** Wrap the original header so the scroll-aware toolbar and accessibility tags still work. */
    public static View header(Context c,LinearLayout brand,TextView name,TextView version){
        int pad=px(c,16);
        LinearLayout outer=new LinearLayout(c);outer.setOrientation(LinearLayout.VERTICAL);
        outer.setPadding(pad,px(c,6),pad,px(c,10));
        LinearLayout card=new LinearLayout(c);card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(panel(c,24,0xff102832,0xff105449,0xff126650));
        card.setPadding(pad,pad,pad,pad);outer.addView(card,FULL,FIT);
        name.setTextColor(Color.WHITE);version.setTextColor(0xffc2ded6);
        brand.setPadding(0,0,0,0);card.addView(brand,FULL,FIT);
        LinearLayout actions=new LinearLayout(c);actions.setOrientation(LinearLayout.HORIZONTAL);
        card.addView(actions,gap(c,16));
        TextView studio=label(c,"Studio",15,INK,true);
        studio.setBackground(panel(c,14,MINT));studio.setGravity(Gravity.CENTER);studio.setMinHeight(px(c,50));
        button(studio,()->Desk.open(activity(c)));actions.addView(studio,weight());
        if(available(c)){
            TextView market=label(c,"Feed countries",14,Color.WHITE,true);
            market.setGravity(Gravity.CENTER);market.setMinHeight(px(c,50));
            market.setPadding(px(c,5),px(c,4),px(c,5),px(c,4));
            market.setBackground(panel(c,14,0x30ffffff));
            button(market,()->pick(c));
            LinearLayout.LayoutParams params=weight();params.setMarginStart(px(c,10));actions.addView(market,params);
        }
        LinearLayout tools=new LinearLayout(c);
        tools.setOrientation(LinearLayout.HORIZONTAL);
        card.addView(tools,gap(c,9));
        if(ForYou.available(c)){
            TextView region=label(c,"For You region",14,Color.WHITE,true);
            region.setGravity(Gravity.CENTER);region.setMinHeight(px(c,48));
            region.setBackground(panel(c,14,0x30ffffff));
            button(region,()->recommendations(activity(c)));
            LinearLayout.LayoutParams params=weight();params.setMarginEnd(px(c,10));tools.addView(region,params);
        }
        TextView reset=label(c,"Reset settings",14,Color.WHITE,true);
        reset.setGravity(Gravity.CENTER);reset.setMinHeight(px(c,48));
        reset.setBackground(panel(c,14,0x30ffffff));
        button(reset,()->Recovery.show(activity(c)));tools.addView(reset,weight());
        return outer;
    }
    private StudioUI(Activity host,String title,String note){
        a=host;
        SettingsUi.syncDarkMode(host);
        boolean dark=SettingsUi.isDarkMode();
        bg=dark?0xff101d22:0xfff1f6f5; surface=dark?0xff1b2c31:0xffffffff;
        ink=dark?0xffedf9f6:0xff112d32;muted=dark?0xffafc8c5:0xff476467;
        accent=dark?MINT:0xff00624c;soft=dark?0xff23473e:0xffd7f4e6;
        dialog=new Dialog(a);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        body=box(false);body.setBackground(panel(a,24,bg));body.setPadding(dp(16),dp(14),dp(16),dp(12));
        dialog.setContentView(body);
        LinearLayout bar=box(true);
        TextView category=label(a,"QUIETSCROLL",12,accent,true);category.setLetterSpacing(.14f);
        bar.addView(category,weight());
        TextView close=label(a,"Close",14,accent,true);close.setGravity(Gravity.CENTER);
        close.setMinWidth(dp(64));close.setMinHeight(dp(48));button(close,dialog::dismiss);
        bar.addView(close);body.addView(bar,FULL,FIT);
        headline=label(a,title,24,ink,true);body.addView(headline,FULL,FIT);
        if(!note.isEmpty())body.addView(label(a,note,14,muted,false),gap(a,4));
    }
    private void show(){
        if(a.isFinishing()||a.isDestroyed())return;
        Window w=dialog.getWindow();if(w==null)return;
        w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        w.setGravity(Gravity.CENTER);w.setDimAmount(.48f);
        android.util.DisplayMetrics m=a.getResources().getDisplayMetrics();
        w.setLayout(Math.min(dp(520),m.widthPixels-dp(24)),Math.min(dp(760),(int)(m.heightPixels*.88f)));
        dialog.setCanceledOnTouchOutside(true);dialog.show();
    }
    private LinearLayout scroll(){
        ScrollView sc=new ScrollView(a);LinearLayout rows=box(false);sc.addView(rows,FULL,FIT);
        sc.setVerticalScrollBarEnabled(false);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(FULL,0,1);p.topMargin=dp(8);
        body.addView(sc,p);return rows;
    }
    private void row(LinearLayout parent,String title,String hint,String icon,Runnable run){
        LinearLayout r=box(true);r.setPadding(dp(12),dp(11),dp(12),dp(11));
        r.setMinimumHeight(dp(58));r.setBackground(panel(a,16,surface));
        if(!icon.isEmpty()){
            TextView badge=label(a,icon,17,accent,true);badge.setGravity(Gravity.CENTER);
            badge.setBackground(panel(a,12,soft));r.addView(badge,dp(36),dp(36));
        }
        LinearLayout copy=box(false);copy.setPadding(dp(icon.isEmpty()?2:12),0,dp(8),0);
        copy.addView(label(a,title,16,ink,true));
        if(!hint.isEmpty())copy.addView(label(a,hint,13,muted,false));
        r.addView(copy,weight());r.addView(label(a,"›",23,accent,false));
        button(r,run);parent.addView(r,gap(a,6));
    }
    static void menu(Activity a,String title,String[] names,Consumer<Integer> choose){
        boolean studio=title.startsWith("QuietScroll Studio");
        StudioUI ui=new StudioUI(a,studio?"Studio":title,studio?title.substring(title.indexOf('·')+1).trim()+" profile":"");
        LinearLayout rows=ui.scroll();
        String[] hints={"Personal, research and more","Choose what stays in your feed","Review posts from this session",
            "Keep notes at a video timestamp","Repeat part of a video","Playback and skip totals","Estimate space before saving",
            "Adjust captions and touch targets","Check what this build includes","Stop sampling and weekly tracking",
            "Keep your notes and totals",Markets.summary(Countries.choice(a))};
        String[] icons={"◎","≋","↺","✎","↻","▥","▤","Aa","✓","Ⅱ","↶","◉"};
        int[] order={11,1,2,0,3,4,5,7,6,8,9,10};
        for(int index=0;index<names.length;index++){
            final int n=studio?order[index]:index;
            if(studio&&(index==0||index==4||index==8)){
                String section=index==0?"YOUR FEED":index==4?"TOOLS":"MANAGE";
                rows.addView(label(a,section,12,ui.accent,true),gap(a,14));
            }
            ui.row(rows,names[n],studio?hints[n]:"",studio?icons[n]:"",()->{ui.dialog.dismiss();choose.accept(n);});
        }
        ui.show();
    }
    public static void regions(Activity a,boolean welcome){
        if(a==null||!available(a)||a.isFinishing()||a.isDestroyed())return;
        SharedPreferences p=Countries.local(a);
        String blocked=Settings.REGION_NEVER_FROM.savedValue().trim();
        StudioUI ui=new StudioUI(a,welcome?"Choose your feed":"Feed countries",
            "Filter new posts by country on this device. Your TikTok account region stays the same."
            +(blocked.isEmpty()?"":" Country exclusions still apply."));
        LinearLayout rows=ui.scroll();
        if(ForYou.available(a)){
            ui.row(rows,"For You region",ForYou.status(a),"◎",()->{
                ui.dialog.dismiss();
                recommendations(a);
            });
        }
        new Picker(ui,p,rows,false).build();
        ui.dialog.setOnDismissListener(d->{
            if(!a.isChangingConfigurations())p.edit().putBoolean("welcome",true).apply();
        });
        ui.show();
    }
    public static void recommendations(Activity a){
        if(a==null||a.isFinishing()||a.isDestroyed()||!ForYou.available(a))return;
        StudioUI ui=new StudioUI(a,"For You region",
            "Ask TikTok for recommendations from one country. This clears the local country selection. TikTok may still show other countries. Your account and phone region stay unchanged.");
        new Picker(ui,Countries.local(a),ui.scroll(),true).build();
        ui.show();
    }
    private static final class Picker {
        final boolean recommend;
        final StudioUI ui;
        final SharedPreferences p;
        final LinearLayout rows;
        final Activity a;
        final ArrayList<String> codes=new ArrayList<>(Arrays.asList(Locale.getISOCountries()));
        boolean multi;
        int visible=25;
        TextView summary;
        EditText query;
        LinearLayout results;
        String current;
        Picker(StudioUI ui,SharedPreferences p,LinearLayout rows,boolean recommend){
            this.ui=ui;this.p=p;this.rows=rows;a=ui.a;
            this.recommend=recommend;
            current=recommend?ForYou.choice(a):Countries.choice(a);multi=Markets.parse(current).size()>1;
        }
        void build(){
            codes.sort(Comparator.comparing(Markets::name));
            for(String c:new String[]{"SA","AE","GB","PK","US"}){
                codes.remove(c);codes.add(0,c);
            }
            summary=label(a,"",16,ui.accent,true);summary.setPadding(ui.dp(12),ui.dp(10),ui.dp(12),ui.dp(10));
            summary.setBackground(panel(a,12,ui.soft));rows.addView(summary,gap(a,6));
            if(recommend){
                ui.row(rows,"Use TikTok default","Turn off the recommendation preference","↺",()->select(""));
            } else {
            toggle("Choose several countries",multi,on->multi=on);
            toggle("Hide posts without a country",p.getBoolean("strict",false),
                on->p.edit().putBoolean("strict",on).apply());
            ui.row(rows,"Worldwide","Clear country selection","◎",()->select(Markets.WORLD));
            if(!Markets.WORLD.equals(Countries.bundled(a))){
                ui.row(rows,"Use patch preset",Markets.summary(Countries.bundled(a)),"↺",()->{
                    current=Countries.bundled(a);
                    p.edit().putString("country",current).apply();
                    dialogDone();
                });
            }
            }
            query=new EditText(a);query.setHint("Search by name or code");query.setSingleLine(true);
            query.setTextSize(16);query.setTextColor(ui.ink);query.setHintTextColor(ui.muted);
            query.setPadding(ui.dp(12),0,ui.dp(10),0);query.setMinHeight(ui.dp(50));
            query.setBackground(panel(a,14,ui.surface));rows.addView(query,gap(a,12));
            results=ui.box(false);rows.addView(results,FULL,FIT);
            query.addTextChangedListener(new TextWatcher(){
                public void beforeTextChanged(CharSequence s,int start,int count,int after){}
                public void onTextChanged(CharSequence s,int start,int before,int count){}
                public void afterTextChanged(Editable e){render();}
            });
            render();
        }
        void toggle(String text,boolean checked,Consumer<Boolean> change){
            Switch v=new Switch(a);v.setText(text);v.setTextSize(14);v.setTextColor(ui.ink);
            v.setSwitchPadding(ui.dp(10));v.setMinHeight(ui.dp(48));v.setChecked(checked);
            v.setOnCheckedChangeListener((b,on)->change.accept(on));rows.addView(v,FULL,FIT);
        }
        void select(String c){
            if(recommend){
                ForYou.choose(a,c);
                ui.dialog.dismiss();
                String text=c.isEmpty()?"TikTok default":Markets.name(c);
                Toast.makeText(a,text+" · Refresh For You",Toast.LENGTH_SHORT).show();
                return;
            }
            try{current=Markets.select(current,c,multi);}
            catch(IllegalArgumentException invalid){Toast.makeText(a,invalid.getMessage(),Toast.LENGTH_SHORT).show();return;}
            p.edit().putString("country",current).putBoolean("welcome",true).apply();
            if(!multi){dialogDone();return;}
            render();
        }
        void dialogDone(){
            ui.dialog.dismiss();
            Toast.makeText(a,Markets.summary(current)+" · Refresh your feed",Toast.LENGTH_SHORT).show();
        }
        void render(){
            Set<String> selected=Markets.parse(current);
            summary.setText(recommend?ForYou.status(a):selected.size()<2?Markets.summary(current):String.join(" · ",selected));
            summary.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            results.removeAllViews();
            String q=query.getText().toString().trim();
            ArrayList<String> matches=new ArrayList<>();
            for(String c:codes)if(q.isEmpty()||Markets.matches(c,q))matches.add(c);
            if(matches.isEmpty())results.addView(label(a,"No match. Try a country name or two letters.",14,ui.muted,false),gap(a,12));
            page(matches,0);
        }
        void page(List<String> matches,int start){
            int end=Math.min(matches.size(),start==0?visible:start+25);
            visible=Math.max(visible,end);
            Set<String> chosen=Markets.parse(current);
            for(int i=start;i<end;i++){
                String c=matches.get(i);boolean checked=chosen.contains(c);
                ui.row(results,Markets.name(c),checked?"Selected":"",checked?"✓":c,()->select(c));
            }
            if(end<matches.size()){
                TextView more=label(a,"More countries",15,ui.accent,true);
                more.setGravity(Gravity.CENTER);more.setMinHeight(ui.dp(52));results.addView(more,FULL,FIT);
                button(more,()->{results.removeView(more);page(matches,end);});
            }
        }
    }
}
