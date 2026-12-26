package de.maxzwo.tpodcore;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.entity.Player;

public final class VoteLinks625 {
   public static void link(Object var0, int var1) throws Exception {
      if (var0 instanceof Player var2 && var1 >= 0 && var1 <= 1) {
         var2.closeInventory();
         if (Vote552.canVote(var2, var1)) {
            var2.sendMessage(message(var2, var1));
         }
      }
   }

   static Component message(Player var0, int var1) throws Exception {
      return Pets608.text("\n &8► &7Vote auf &e" + Vote552.siteName(var1) + ".\n\n &8► ")
         .append(
            Pets608.text("&b&l*VOTELINK ÖFFNEN*")
               .clickEvent(ClickEvent.openUrl(Vote552.personalUrl(var0, var1)))
               .hoverEvent(HoverEvent.showText(Pets608.text("&bKlicke, um den Votelink zu öffnen.")))
         )
         .append(Component.newline());
   }

   public static void links(Object var0) throws Exception {
      if (var0 instanceof Player var1) {
         var1.closeInventory();

         for (int var2 = 0; var2 < 2; var2++) {
            if (Vote552.canVote(var1, var2)) {
               var1.sendMessage(message(var1, var2));
            }
         }
      }
   }
}
