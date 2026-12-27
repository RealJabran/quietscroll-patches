// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.extension.tiktok.quietscroll;

import java.util.*;
import static app.morphe.extension.tiktok.quietscroll.Markets.*;

public class MarketTest {
    public static void main(String[] args){
        String s=select(WORLD,"us",false);
        assert s.equals("US") && skip("PK",parse(s),parse(""),false);
        assert !skip(null,parse(s),parse(""),false);
        assert skip("xx",parse(s),parse(""),true);
        assert !skip(" us ",parse(s),parse(""),true);
        s=select(s,"PK",true);
        assert !skip("PK",parse(s),parse(""),true);
        assert skip("PK",parse(s),parse("PK"),true);
        assert select(s,"uk",false).equals("GB");
        assert select(select(s,"US",true),"PK",true).equals(WORLD);
        assert !skip(null,parse(WORLD),parse(""),true);
        assert matches("US","United States") && matches("GB","uk") && matches("AE","UAE");
        String[] all=Locale.getISOCountries();
        for(String c:all)assert select(WORLD,c,false).equals(c);
        String many=String.join(",",Arrays.copyOf(all,50));
        try{ select(many,all[50],true); throw new AssertionError(); }
        catch(IllegalArgumentException expected){}
        System.out.println("Country selection, search and filtering passed for "+all.length+" countries");
    }
}
