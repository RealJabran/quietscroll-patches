// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.extension.tiktok.quietscroll;
import java.util.*;
final class RuleTest {
 public static void main(String[] args){
   Rules.Post p=new Rules.Post("123456","Lily","River","New #TRAVEL video");
   assert p.reason(Rules.parse("  #travel\nTRAVEL")).equals("#travel");
   assert p.reason(Rules.parse("@li"))==null;
   assert p.reason(Rules.parse("@lily")).equals("@lily");
   assert p.reason(Rules.parse("sound: river")).equals("sound: river");
   assert Rules.parse("One\n \none").size()==1;
   assert Rules.active("",Map.of("y",21L,"z",20L),20).equals(List.of("y"));
   assert Rules.preview(List.of(p),List.of("new","video"),false).contains("1 of 1");
   assert Rules.preview(List.of(),List.of(),false).contains("Enable sampling");
   Deque<Rules.Post> q=new ArrayDeque<>();
   for(int i=0;i<3;i++) Rules.add(q,new Rules.Post("z"+i,"lily","",""));
   assert Rules.decide(p,List.of(),q,true).equals("Repeated creator");
   assert Rules.decide(p,List.of(),q,false)==null;
   for(int i=0;i<35;i++) Rules.add(q,new Rules.Post("v"+i,"","",""));
   assert q.size()==20 && Rules.decide(p,List.of(),q,true)==null;
   assert !Rules.validId("../12345") && Rules.url("123456").endsWith("/123456/");
   assert Rules.seconds("1:15")==75 && Rules.seconds("1:60")==-1 && Rules.seconds("bad")==-1;
   assert Rules.time(75000).equals("1:15");
   assert Rules.loopOk(1000,2000,2000)&&!Rules.loopOk(-1,2000,3000)&&!Rules.loopOk(0,3000,2500);
   assert Rules.estimateMiB(5,30,4000)==72 && Rules.estimateMiB(-1,1,1)==-1;
   try{Rules.parse("sound:");throw new AssertionError();}catch(IllegalArgumentException expected){}
   System.out.println("QuietScroll local rule, review, timing and storage checks passed");
 }
}
