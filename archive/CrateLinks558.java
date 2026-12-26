package de.maxzwo.tpodcore;
import java.net.URI;import org.bukkit.entity.Player;import net.kyori.adventure.text.*;import net.kyori.adventure.text.event.*;
public final class CrateLinks558 {
 static String url(String kind){String fallback=Crates555.plugin.getConfig().getString("features.links."+(kind.equals("wiki")?"website":"shop"),kind.equals("wiki")?"https://www.TPoD.net":"https://shop.TPoD.net");String raw=Crates555.settings.getString("links."+kind,"").strip();return raw.isEmpty()?fallback:raw;}
 static void show(Player p,String kind)throws Exception{String url=url(kind);URI uri=URI.create(url);if(!Set558.valid(uri))throw new IllegalArgumentException("Der Link ist noch nicht gültig eingerichtet.");String label=url.replaceFirst("^https?://","");boolean wiki=kind.equals("wiki");Component line=Crates555.text("\n&8[&b&lⓘ&8] &b"+(wiki?"Mehr zum Thema &eCrates&b?":"Crates im &eOnlineshop&b")+"\n  &8► ");line=line.append(Crates555.text("&e"+label).hoverEvent(HoverEvent.showText(Crates555.text("&bKlicke, um "+(wiki?"die Wiki":"den Onlineshop")+" zu öffnen."))).clickEvent(ClickEvent.openUrl(url))).append(Component.newline());p.closeInventory();p.sendMessage(line);p.playSound(p.getLocation(),"ui.button.click",0.35f,0.8f);}
 static void wiki(Player p)throws Exception{show(p,"wiki");}static void shop(Player p)throws Exception{show(p,"shop");}
 static final class Set558{static boolean valid(URI uri){return uri.getHost()!=null&&(uri.getScheme().equalsIgnoreCase("https")||uri.getScheme().equalsIgnoreCase("http"));}}
}
