package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class CrateAnnounce556 {
   static final Map<String, CrateAnnounce556.Win> wins = new LinkedHashMap<>();

   static void prune() {
      wins.entrySet().removeIf(var0 -> var0.getValue().expires < System.currentTimeMillis());

      while (wins.size() > 256) {
         wins.remove(wins.keySet().iterator().next());
      }
   }

   static void clear() {
      wins.clear();
   }

   static Component gradient(String var0, int var1, int var2) {
      Object var3 = Component.empty();
      int var4 = Math.max(1, var0.length() - 1);

      for (int var5 = 0; var5 < var0.length(); var5++) {
         double var6 = (double)var5 / var4;
         int var8 = (int)((var1 >> 16 & 0xFF) * (1.0 - var6) + (var2 >> 16 & 0xFF) * var6);
         int var9 = (int)((var1 >> 8 & 0xFF) * (1.0 - var6) + (var2 >> 8 & 0xFF) * var6);
         int var10 = (int)((var1 & 0xFF) * (1.0 - var6) + (var2 & 0xFF) * var6);
         var3 = var3.append(Component.text(var0.substring(var5, var5 + 1), TextColor.color(var8, var9, var10)).decorate(TextDecoration.BOLD));
      }

      return (Component)var3;
   }

   static Component message(Player var0, CrateEngine556.Reward var1, String var2) throws Exception {
      boolean var3 = var1.rarity.equals("GOETTLICH");
      Component var4 = gradient(var3 ? "GÖTTLICHER CRATE GEWINN!" : "MYSTISCHER CRATE GEWINN!", var3 ? 16777200 : 4548569, var3 ? 13606911 : 10217711);
      String var5 = Vote552.core("RankColor446", "color", Vote552.core("PlayerSystems479", "group", var0)).toString() + var0.getName();
      Component var6 = (Component)(var1.display.hasItemMeta() && var1.display.getItemMeta().displayName() != null
         ? var1.display.getItemMeta().displayName()
         : Component.text(GermanItems563.name(var1.display)));
      var6 = var6.hoverEvent(var1.display.asHoverEvent());
      Component var7 = Crates555.text("&8[&b&lKLICKE HIER&8]")
         .hoverEvent(HoverEvent.showText(Crates555.text("&bKlicke, um zu gratulieren.")))
         .clickEvent(ClickEvent.runCommand("/crate congratulate " + var2));
      return Crates555.text("\n &8• ")
         .append(var4)
         .append(Crates555.text("\n  &8» " + var5 + " &7gewann folgendes Item:\n   &8• "))
         .append(var6)
         .append(Crates555.text("\n\n &#F07B56Gratuliere &7ihm! "))
         .append(var7)
         .append(Component.newline());
   }

   static Component summary(CrateEngine556.Reward var0, String var1) throws Exception {
      if (CrateExit654.active()) {
         return CrateExit654.summary(var0);
      }

      Component var2 = Crates555.text("\n &8▸ ")
         .append(Crates555.text("&#6FA6DE&lCrate Gewinn Zusammenfassung:"))
         .append(Crates555.text("\n  &8• &fDein Gewinn: "))
         .append(CratePresentation568.name(var0).hoverEvent(var0.display.asHoverEvent()));
      if (var0.items.size() > 1) {
         for (int var3 = 1; var3 < var0.items.size(); var3++) {
            ItemStack var4 = var0.items.get(var3);
            var2 = var2.append(Crates555.text("\n    &f" + GermanItems563.name(var4) + " &7[" + var4.getAmount() + "x]").hoverEvent(var4.asHoverEvent()));
         }
      }

      if (!var0.items.isEmpty() && var0.coins > 0.0) {
         var2 = var2.append(Crates555.text("\n    &e" + CratePreview567.money(var0.coins) + " ⛂"));
      }

      if (!var0.items.isEmpty()) {
         for (Entry var6 : var0.keys.entrySet()) {
            var2 = var2.append(Crates555.text("\n    "))
               .append(CratePreview567.crateTitle((String)var6.getKey()))
               .append(Crates555.text(" &7[" + var6.getValue() + "x]"));
         }
      }

      return var2.append(Crates555.text("\n  &e⭐ &fSeltenheit: ")).append(CratePreview567.rarity(var0.rarity)).append(Component.newline());
   }

   public static void broadcast(Player var0, CrateEngine556.Reward var1) throws Exception {
      Convenience624.noteCrate(var0, var1);
      if (Set.of("MYSTISCH", "GOETTLICH").contains(var1.rarity)) {
         prune();
         String var2 = UUID.randomUUID().toString();
         wins.put(var2, new CrateAnnounce556.Win(var0.getUniqueId(), var0.getName(), System.currentTimeMillis() + 60000L, new HashSet<>()));
         Component var3 = message(var0, var1, var2);

         for (Player var5 : Bukkit.getOnlinePlayers()) {
            if (var5.canSee(var0)) {
               var5.sendMessage(var3);
            }
         }
      }
   }

   static String display(Player var0) throws Exception {
      return Vote552.core("RankColor446", "color", Vote552.core("PlayerSystems479", "group", var0)).toString() + var0.getName();
   }

   static String heart(Player var0) {
      return "&8[&#E97451" + ChatSmileysSystem170.replaceSmileys("<3") + "&8] ";
   }

   public static boolean chat(Object var0, String var1) {
      if (var0 instanceof Player var2 && var1 != null && var1.strip().equalsIgnoreCase("gg")) {
         prune();
         ArrayList var3 = new ArrayList<>(wins.keySet());
         Collections.reverse(var3);

         for (String var5 : var3) {
            CrateAnnounce556.Win var6 = wins.get(var5);
            Player var7 = Bukkit.getPlayer(var6.winner);
            if (!var6.winner.equals(var2.getUniqueId()) && var7 != null && var2.canSee(var7)) {
               try {
                  congratulate(var2, var5);
               } catch (Exception var9) {
                  Crates555.plugin.getLogger().log(Level.WARNING, "Crate-Glückwunsch", var9);
               }

               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static void congratulate(Player var0, String var1) throws Exception {
      prune();
      CrateAnnounce556.Win var2 = wins.get(var1);
      if (var2 == null) {
         Crates555.message(var0, "&cDu kannst einem Spieler nur in der &eersten Minute &cfür seinen Erfolg gratulieren!");
      } else if (!var2.winner.equals(var0.getUniqueId())) {
         if (!var2.sent.add(var0.getUniqueId())) {
            Crates555.no(var0);
         } else {
            Player var3 = Bukkit.getPlayer(var2.winner);
            if (var3 != null && var0.canSee(var3)) {
               Crates555.message(var0, heart(var0) + "&aDu hast " + display(var3) + " &#F07B56gratuliert&a!");
               Crates555.message(var3, heart(var3) + display(var0) + " &#F07B56hat dir gratuliert&a!");
            } else {
               var2.sent.remove(var0.getUniqueId());
               Crates555.message(var0, "&cDieser Spieler ist gerade nicht online.");
            }
         }
      }
   }

   record Win(UUID winner, String name, long expires, Set<UUID> sent) {
   }
}
