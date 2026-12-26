// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.extension.tiktok.quietscroll;

import java.util.*;
import java.util.regex.Pattern;

/** Local decisions operate only on items already passed to the phone. */
final class Rules {
    static final int HISTORY = 20, LIMIT = 100;
    static final String[] PROFILES={"Personal","Study","Product research"};
    static String norm(String s){ return s==null?"":s.trim().toLowerCase(Locale.ROOT); }
    static final class Post {
        final String id, author, sound, text;
        Post(String id,String author,String sound,String text){
            this.id=id; this.author=norm(author); this.sound=norm(sound); this.text=norm(text);
        }
        String reason(List<String> filters) {
            for(String word:filters) {
                if(word.startsWith("@") ? author.equals(word.substring(1)) :
                   word.startsWith("sound:") ? sound.equals(word.substring(6).trim()) : text.contains(word))
                    return word;
            }
            return null;
        }
    }
    static List<String> parse(String lines) {
        Set<String> unique=new LinkedHashSet<>();
        for(String line:lines.split("\n")){
            String rule=norm(line);
            if(rule.isEmpty())continue;
            if(rule.length()>100 || rule.equals("@") || rule.equals("sound:") || rule.contains("\t"))
                throw new IllegalArgumentException("Enter a complete rule, up to 100 characters.");
            unique.add(rule);
        }
        if(unique.size()>LIMIT)throw new IllegalArgumentException("Use at most 100 rules per profile.");
        return new ArrayList<>(unique);
    }
    static List<String> active(String permanent,Map<String,Long> timed,long now) {
        List<String> a=parse(permanent);
        for(Map.Entry<String,Long> e:timed.entrySet()) if(e.getValue()>now)a.add(e.getKey());
        return a;
    }
    static String preview(Collection<Post> sample,List<String> rules,boolean variety){
        Map<String,Integer> reasons=new LinkedHashMap<>();
        Deque<Post> window=new ArrayDeque<>();
        int n=0;
        for(Post p:sample){
            String k=decide(p,rules,window,variety);
            if(k!=null){reasons.put(k,reasons.getOrDefault(k,0)+1); n++;}
            add(window,p);
        }
        StringBuilder b=new StringBuilder("Would match "+n+" of "+sample.size()+" recent candidates.");
        if(sample.size()==0)b.append("\nEnable sampling and scroll, then try again.");
        if(n>0 && n*4>=sample.size()*3)b.append("\nHeavy filtering. Consider fewer rules.");
        for(Map.Entry<String,Integer> e:reasons.entrySet())b.append("\n").append(e.getKey()).append("  ·  ").append(e.getValue());
        return b.toString();
    }
    static String decide(Post p,List<String> rules,Deque<Post> recent,boolean variety){
        String result=p.reason(rules);
        if(result!=null||!variety)return result;
        int a=0,s=0;
        for(Post other:recent) {
            if(p.id.equals(other.id))continue;
            if(!p.author.isEmpty() && p.author.equals(other.author))a++;
            if(!p.sound.isEmpty() && p.sound.equals(other.sound))s++;
        }
        return a>=3?"Repeated creator":s>=3?"Repeated sound":null;
    }
    static void add(Deque<Post> q,Post p) {
        while(q.size()>=HISTORY)q.removeFirst();
        q.addLast(p);
    }
    static boolean validId(String id){return id!=null&&ID.matcher(id).matches();}
    private static final Pattern ID=Pattern.compile("[0-9]{5,24}");
    static String url(String id){
        if(!validId(id))throw new IllegalArgumentException("Choose a loaded video.");
        return "https://www.tiktok.com/share/video/"+id+"/";
    }
    static long seconds(String n){
        try{
            String[] t=n.trim().split(":",-1);
            if(t.length>2||t.length==0)return -1;
            long a=Long.parseLong(t[0]),b=t.length==2?Long.parseLong(t[1]):0;
            if(a<0||a>86400||b<0||b>=60)return -1;
            return t.length==1?a:a*60+b;
        }catch(NumberFormatException e){return -1;}
    }
    static String time(long ms){return String.format(Locale.ROOT,"%d:%02d",ms/60000,ms/1000%60);}
    static boolean loopOk(long start,long end,long length){return start>=0&&end-start>=1000&&end<=length;}
    static long estimateMiB(int count,int seconds,int kbps){
        if(count<1||count>500||seconds<1||seconds>86400||kbps<1||kbps>200000)return -1;
        return ((long)count*seconds*kbps*1000+8388607)/8388608;
    }
}
