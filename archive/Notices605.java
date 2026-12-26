package de.maxzwo.tpodcore;
import java.util.*;import org.bukkit.*;import org.bukkit.entity.Player;import org.bukkit.plugin.java.JavaPlugin;import net.kyori.adventure.text.*;import net.kyori.adventure.text.format.*;import net.kyori.adventure.text.event.*;
public final class Notices605 {
 static JavaPlugin plugin;
 static Component normalCoin(){return Component.text("⛂",NamedTextColor.GOLD).font(NamespacedKey.minecraft("uniform"));}
 public static Component repairText(){return SpecialRewards576.text("\n &8▸ &7&oDeine Items haben keine Haltbarkeit mehr?\n\n &8[&b&lⓘ&8] &eMit '&5/repair&e' kannst du das Item reparieren, welches du aktuell in der\n &eHaupthand hältst.\n\n &8▸ &eHierbei kostet das Reparieren entweder &a2.000 Erfahrungspunkte &eoder &65.000 ").append(normalCoin()).append(SpecialRewards576.text("\n &7&o(Spieler mit einem Rang können immer mal wieder ein Item umsonst reparieren)&e.\n"));}
 public static void repair(Object who){if(who instanceof Player p)p.sendMessage(repairText());}
 public static Component wikiText(){String url=plugin.getConfig().getString("features.links.wiki","https://wiki.TPoD.net").trim();if(!url.matches("(?i)^https?://[^\\s]+$"))url="https://wiki.TPoD.net";String label=url.replaceFirst("(?i)^https?://","").replaceFirst("/$","");return SpecialRewards576.text("&8► &bTPoD-Wiki &8» ").append(SpecialRewards576.text("&b"+label).hoverEvent(HoverEvent.showText(SpecialRewards576.text("&bKlicke, um die Wiki zu öffnen."))).clickEvent(ClickEvent.openUrl(url)));}
 public static void install(JavaPlugin p){plugin=p;if(!p.getConfig().contains("features.links.wiki")){p.getConfig().set("features.links.wiki","https://wiki.TPoD.net");p.saveConfig();}var cmd=p.getCommand("wiki");if(cmd==null)throw new IllegalStateException("/wiki fehlt in plugin.yml");cmd.setExecutor((sender,command,label,args)->{sender.sendMessage(wikiText());return true;});cmd.setTabCompleter((sender,command,label,args)->List.of());}
}
