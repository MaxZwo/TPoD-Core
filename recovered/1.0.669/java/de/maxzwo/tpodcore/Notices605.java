package de.maxzwo.tpodcore;

import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class Notices605 {
   static JavaPlugin plugin;

   static Component normalCoin() {
      return Component.text("⛂", NamedTextColor.GOLD).font(NamespacedKey.minecraft("uniform"));
   }

   public static Component repairText() {
      return SpecialRewards576.text(
            "\n &8▸ &7&oDeine Items haben keine Haltbarkeit mehr?\n\n &8[&b&lⓘ&8] &eMit '&5/repair&e' kannst du das Item reparieren, welches du aktuell in der\n &eHaupthand hältst.\n\n &8▸ &eHierbei kostet das Reparieren entweder &a2.000 Erfahrungspunkte &eoder &65.000 "
         )
         .append(normalCoin())
         .append(SpecialRewards576.text("\n &7&o(Spieler mit einem Rang können immer mal wieder ein Item umsonst reparieren)&e.\n"));
   }

   public static void repair(Object var0) {
      if (var0 instanceof Player var1) {
         var1.sendMessage(repairText());
      }
   }

   public static Component wikiText() {
      String var0 = plugin.getConfig().getString("features.links.wiki", "https://wiki.TPoD.net").trim();
      if (!var0.matches("(?i)^https?://[^\\s]+$")) {
         var0 = "https://wiki.TPoD.net";
      }

      String var1 = var0.replaceFirst("(?i)^https?://", "").replaceFirst("/$", "");
      return SpecialRewards576.text("&8► &bTPoD-Wiki &8» ")
         .append(
            SpecialRewards576.text("&b" + var1)
               .hoverEvent(HoverEvent.showText(SpecialRewards576.text("&bKlicke, um die Wiki zu öffnen.")))
               .clickEvent(ClickEvent.openUrl(var0))
         );
   }

   public static void install(JavaPlugin var0) {
      plugin = var0;
      if (!var0.getConfig().contains("features.links.wiki")) {
         var0.getConfig().set("features.links.wiki", "https://wiki.TPoD.net");
         var0.saveConfig();
      }

      PluginCommand var1 = var0.getCommand("wiki");
      if (var1 == null) {
         throw new IllegalStateException("/wiki fehlt in plugin.yml");
      }

      var1.setExecutor((var0x, var1x, var2, var3) -> {
         var0x.sendMessage(wikiText());
         return true;
      });
      var1.setTabCompleter((var0x, var1x, var2, var3) -> List.of());
   }
}
