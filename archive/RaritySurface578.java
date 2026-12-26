package de.maxzwo.tpodcore;
import java.util.*;import org.bukkit.entity.Player;import net.kyori.adventure.text.*;import net.kyori.adventure.text.format.*;
/** Slot overlays follow the exact filtered reward list used to populate the current page. */
final class RaritySurface578 {
 static int color(String rarity){return switch(rarity.toUpperCase(Locale.ROOT)){case "SELTEN"->1;case "EPISCH"->2;case "LEGENDAER"->3;case "MYSTISCH"->4;case "GOETTLICH"->5;default->0;};}
 static int[] layout(Player p,String id,int page)throws Exception{int[] cells=new int[36];Arrays.fill(cells,6);Object type=CrateEngine556.type(id);if(type==null)return cells;List<Object> rewards=Crates555.rewards(p,type);for(int i=0;i<36;i++){int index=page*36+i;if(index<rewards.size())cells[i]=color(((CrateEngine556.Reward)rewards.get(index)).rarity);}return cells;}
 static Component overlay(Component base,Player p,String id,int page)throws Exception{int[] cells=layout(p,id,page);Component out=base;for(int i=0;i<cells.length;i++){if(cells[i]==6)continue;int x=8+(i%9)*18,character=0xf100+(i/9)*8+cells[i];out=out.append(MenuSkin557.space(x)).append(Component.text(Character.toString((char)character),NamedTextColor.WHITE).font(MenuSkin557.FONT)).append(MenuSkin557.space(-x-17));}return out;}
}
