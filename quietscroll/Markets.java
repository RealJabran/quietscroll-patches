// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.extension.tiktok.quietscroll;

import java.util.*;

public final class Markets {
    public static final String WORLD="WORLD";
    private static final Set<String> valid=new HashSet<>(Arrays.asList(Locale.getISOCountries()));
    private Markets() {}
    public static String code(String raw) {
        String c=raw==null?"":raw.trim().toUpperCase(Locale.ROOT);
        if("UK".equals(c))return "GB";
        return valid.contains(c)?c:"";
    }
    public static Set<String> parse(String raw) {
        Set<String> out=new LinkedHashSet<>();
        if(raw!=null) for(String part:raw.split("[,\\n]")){
            String c=code(part);
            if(!c.isEmpty())out.add(c);
        }
        return out;
    }
    static String select(String previous,String next,boolean multiple){
        if(WORLD.equals(next))return WORLD;
        String c=code(next);
        if(c.isEmpty())throw new IllegalArgumentException("Choose a listed country");
        if(!multiple)return c;
        Set<String> current=parse(previous);
        if(!current.remove(c))current.add(c);
        if(current.size()>50)throw new IllegalArgumentException("Choose up to 50 countries");
        return current.isEmpty()?WORLD:String.join(",",current);
    }
    public static boolean skip(String region,Set<String> only,Set<String> never,boolean strict){
        String c=code(region);
        if(c.isEmpty())return strict&&!only.isEmpty();
        return never.contains(c)||(!only.isEmpty()&&!only.contains(c));
    }
    static String name(String code){
        return new Locale("",code).getDisplayCountry();
    }
    static String summary(String choice){
        Set<String> list=parse(choice);
        if(list.isEmpty())return "Worldwide";
        String first=name(list.iterator().next());
        return list.size()==1?first:first+" + "+(list.size()-1);
    }
    static boolean matches(String code,String query){
        String q=query.trim().toLowerCase(Locale.ROOT);
        return code.toLowerCase(Locale.ROOT).startsWith(q)
            ||name(code).toLowerCase(Locale.ROOT).contains(q)
            ||new Locale("",code).getDisplayCountry(Locale.ENGLISH).toLowerCase(Locale.ROOT).contains(q)
            ||("GB".equals(code)&&"uk".equals(q))||("US".equals(code)&&"usa".equals(q))
            ||("AE".equals(code)&&"uae".equals(q));
    }
}
