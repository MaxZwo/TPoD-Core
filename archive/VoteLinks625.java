package de.maxzwo.tpodcore;
import org.bukkit.entity.Player;import net.kyori.adventure.text.*;import net.kyori.adventure.text.event.*;
public final class VoteLinks625{
 public static void link(Object who,int site)throws Exception{if(!(who instanceof Player p)||site<0||site>1)return;p.closeInventory();if(!Vote552.canVote(p,site))return;p.sendMessage(message(p,site));}
 static Component message(Player p,int site)throws Exception{return Pets608.text("\n &8► &7Vote auf &e"+Vote552.siteName(site)+".\n\n &8► ").append(Pets608.text("&b&l*VOTELINK ÖFFNEN*").clickEvent(ClickEvent.openUrl(Vote552.personalUrl(p,site))).hoverEvent(HoverEvent.showText(Pets608.text("&bKlicke, um den Votelink zu öffnen.")))).append(Component.newline());}
 public static void links(Object who)throws Exception{if(!(who instanceof Player p))return;p.closeInventory();for(int site=0;site<2;site++)if(Vote552.canVote(p,site))p.sendMessage(message(p,site));}
}
