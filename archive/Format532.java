package de.maxzwo.tpodcore;
import java.util.*;import java.util.regex.*;
public final class Format532 {
 static final Map<Character,String> CUSTOM=Map.of('g',"0088FF",'h',"85D344",'i',"5A0CEC",'j',"E8CE9B",'p',"712E36",'q',"FC5E1F",'s',"6340A3");
 static final Pattern HEX=Pattern.compile("(?i)&?#([0-9a-f]{6})");
 static String rgb(String value){StringBuilder b=new StringBuilder("§x");for(char ch:value.toCharArray())b.append('§').append(ch);return b.toString();}
 public static String legacy(String text){
  Matcher m=HEX.matcher(text);StringBuffer b=new StringBuffer();while(m.find())m.appendReplacement(b,Matcher.quoteReplacement(rgb(m.group(1))));m.appendTail(b);
  StringBuilder out=new StringBuilder();for(int i=0;i<b.length();i++){char ch=b.charAt(i);if(ch=='&'&&i+1<b.length()){char code=Character.toLowerCase(b.charAt(i+1));if(CUSTOM.containsKey(code)){out.append(rgb(CUSTOM.get(code)));i++;continue;}if("0123456789abcdefklmnor".indexOf(code)>=0){out.append('§').append(code);i++;continue;}}out.append(ch);}return out.toString();
 }
 public static String plain(String text){return legacy(text).replaceAll("(?i)§[0-9a-fk-orx]","");}
 public static Object component(String text)throws Exception{return RankCommands.component(legacy(text));}
 public static void msg(Object p,String text)throws Exception{Settings503.call(p,"sendMessage",component(text));}
 public static boolean selector(String input){return input.equalsIgnoreCase("rainbow")||input.equalsIgnoreCase("<rainbow>");}
 public static List<String> colors(){return List.of("<Rainbow>");}
 public static String description(String color,String text){
  if(!color.equalsIgnoreCase("rainbow")&&!color.equalsIgnoreCase("<rainbow>"))return legacy(color+text);
  int[] points=plain(text).codePoints().toArray();int total=0;for(int cp:points)if(!Character.isWhitespace(cp))total++;
  StringBuilder out=new StringBuilder();int index=0;
  for(int cp:points){if(!Character.isWhitespace(cp)){int value=java.awt.Color.HSBtoRGB((float)index++/Math.max(1,total),0.72f,1.0f)&0xffffff;out.append(rgb(String.format("%06x",value)));}out.appendCodePoint(cp);}return out.toString();
 }
}
