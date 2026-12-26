package de.maxzwo.tpodcore;
import java.util.*;
/** Keep one real, static line before PvP stats; an empty furniture placeholder is not a spacer. */
public final class PvpLayout574 {
 static boolean blank(String line){return Format532.plain(line).isBlank();}
 static boolean kills(String line){String s=line.toLowerCase(Locale.ROOT);return s.contains("tpod_pvp_kills")||s.contains("tpod_kills")||Format532.plain(s).matches(".*kills\\s*[:：].*");}
 public static List<String> spacer(List<String> lines){if(lines==null)return null;List<String> out=new ArrayList<>(lines);if(out.stream().noneMatch(PvpLayout574::kills))return out;out.removeIf(s->s.contains(FurnitureBoard570.TOKEN));int index=-1;for(int i=0;i<out.size();i++)if(kills(out.get(i))){index=i;break;}if(index<=0)return out;if(blank(out.get(index-1))){while(index>1&&blank(out.get(index-2))){out.remove(index-2);index--;}return out;}if(out.size()>=15){int expendable=-1;for(int i=out.size()-1;i>index;i--)if(blank(out.get(i))){expendable=i;break;}if(expendable<0)for(int i=0;i<index-1;i++)if(blank(out.get(i))){expendable=i;break;}if(expendable<0)return out;out.remove(expendable);if(expendable<index)index--;}out.add(index," ");return out;}
}
