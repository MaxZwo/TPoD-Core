package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

public final class Convenience624 {
   static JavaPlugin plugin;
   static Convenience624.Achievement latest;
   static final List<String> WORK = List.of("anvil", "enderchest", "hat", "smithingtable", "stonecutter", "workbench");

   public static void noteCrate(Player var0, CrateEngine556.Reward var1) {
      if (Set.of("LEGENDAER", "MYSTISCH", "GOETTLICH").contains(var1.rarity)) {
         latest = new Convenience624.Achievement(var0, var1.rarity);
      }
   }

   public static void noteJob(Player var0) {
      latest = new Convenience624.Achievement(var0, "JOB");
   }

   static boolean allowed(Player var0) {
      return PlayerSystems479.rank(var0) >= 2;
   }

   static boolean command(Player var0, String var1) throws Exception {
      if (WORK.contains(var1) && !allowed(var0)) {
         var0.sendMessage(Pets608.text("&cDafür benötigst du mindestens den Rang &aLegend&c."));
         Pets608.no(var0);
         return true;
      }

      switch (var1) {
         case "workbench":
            var0.openWorkbench(null, true);
            break;
         case "anvil":
            var0.openAnvil(null, true);
            break;
         case "smithingtable":
            var0.openSmithingTable(null, true);
            break;
         case "stonecutter":
            var0.openStonecutter(null, true);
            break;
         case "hat":
            hat(var0);
            break;
         case "gg":
            gg(var0);
            break;
         case "enchants":
            Settings503.call(var0, "showDialog", enchantDialog());
            break;
         default:
            return false;
      }

      return true;
   }

   static void hat(Player var0) {
      PlayerInventory var1 = var0.getInventory();
      ItemStack var2 = var1.getItemInMainHand();
      ItemStack var3 = var1.getHelmet();
      if (var2 != null && !var2.getType().isAir()) {
         ItemStack var4 = var2.clone();
         ItemStack var5 = var3 == null ? new ItemStack(Material.AIR) : var3.clone();
         var1.setItemInMainHand(var5);
         var1.setHelmet(var4);
         SpecialRewards576.title(var0, "&eViel Spaß mit deinem neuen Hut!", "");
      } else {
         Pets608.no(var0);
         var0.sendMessage(Pets608.text("&cDu hast kein Item in deiner Hand!"));
      }
   }

   static String rankName(Player var0) {
      return RankColor446.color(RankResolver314.resolve(var0)) + var0.getName();
   }

   static String none() {
      return "&cEs hat in der &eletzten Minute &ckein Spieler etwas außergewöhnliches erreicht.";
   }

   static void gg(Player var0) throws Exception {
      Convenience624.Achievement var1 = latest;
      if (var1 != null && var1.expires > System.currentTimeMillis()) {
         Player var2 = Bukkit.getPlayer(var1.owner);
         if (var2 == null || !var0.canSee(var2)) {
            var0.sendMessage(Pets608.text(none()));
         } else if (!var1.owner.equals(var0.getUniqueId())) {
            if (Set.of("MYSTISCH", "GOETTLICH").contains(var1.kind)) {
               ArrayList var3 = new ArrayList<>(CrateAnnounce556.wins.entrySet());
               Collections.reverse(var3);

               for (Entry var5 : var3) {
                  if (var1.owner.equals(Settings503.call(var5.getValue(), "winner"))
                     && ((Number)Settings503.call(var5.getValue(), "expires")).longValue() > System.currentTimeMillis()) {
                     CrateAnnounce556.congratulate(var0, (String)var5.getKey());
                     return;
                  }
               }
            }

            if (!var1.sent.add(var0.getUniqueId())) {
               Pets608.no(var0);
            } else {
               String var6 = "&8[&#E97451" + ChatSmileysSystem170.replaceSmileys("<3") + "&8] ";
               var0.sendMessage(Pets608.text(var6 + "&aDu hast " + rankName(var2) + " &#F07B56gratuliert&a!"));
               var2.sendMessage(Pets608.text(var6 + rankName(var0) + " &#F07B56hat dir gratuliert&a!"));
            }
         }
      } else {
         var0.sendMessage(Pets608.text(none()));
      }
   }

   static List<ItemStack> enchantBooks() throws Exception {
      Object var0 = Settings503.call(Settings503.stat("de.maxzwo.tpodcore.TPoDCore419", "si573_getInstance"), "si573_getItemFactory");
      ArrayList var1 = new ArrayList();

      for (String var3 : List.of(
         "createSoulboundEnchanterBook",
         "createEmeraldGreenBook",
         "createValentinesBook",
         "createEasterBook",
         "createAnniversaryBook",
         "createSummerBook",
         "createChristmasBook",
         "createHalloweenBook"
      )) {
         var1.add((ItemStack)Settings503.call(var0, var3));
      }

      return var1;
   }

   static Object enchantDialog() throws Exception {
      ArrayList var0 = new ArrayList();

      for (ItemStack var2 : enchantBooks()) {
         ItemMeta var3 = var2.getItemMeta();
         Component var4 = var3.displayName() == null ? Pets608.text("&eVerzauberung") : var3.displayName();
         var4 = var4.append(Component.newline()).append(Pets608.text("&bⓘ Information:"));
         if (var3.lore() != null) {
            for (Component var6 : var3.lore()) {
               var4 = var4.append(Component.newline()).append(var6);
            }
         }

         Object var12 = Settings503.stat("io.papermc.paper.registry.data.dialog.body.DialogBody", "plainMessage", var4, 370);
         var0.add(Settings503.stat("io.papermc.paper.registry.data.dialog.body.DialogBody", "item", var2, var12, false, false, 24, 24));
      }

      Enum var7 = Enum.valueOf((Class<Enum>)Class.forName("io.papermc.paper.registry.data.dialog.DialogBase$DialogAfterAction"), "CLOSE");
      Object var8 = Settings503.stat(
         "io.papermc.paper.registry.data.dialog.DialogBase", "create", Pets608.text("&8Verzauberungen"), null, true, false, var7, var0, List.of()
      );
      Object var9 = Settings503.stat("io.papermc.paper.registry.data.dialog.ActionButton", "create", Pets608.text("&aOk!"), null, 300, null);
      Object var11 = Settings503.stat("io.papermc.paper.registry.data.dialog.type.DialogType", "notice", var9);
      Consumer var13 = var2x -> {
         try {
            Object var3x = Settings503.call(var2x, "empty");
            Settings503.call(var3x, "base", var8);
            Settings503.call(var3x, "type", var11);
         } catch (Exception var4x) {
            throw new IllegalStateException(var4x);
         }
      };
      return Settings503.stat("io.papermc.paper.dialog.Dialog", "create", var13);
   }

   public static List<?> filterBook(List<?> var0) {
      return CommandUpdate627.filterBook(var0).stream().filter(var0x -> {
         try {
            return !Set.of("code", "knockbackffa", "farmwelt").contains(Settings503.call(var0x, "command").toString());
         } catch (Exception var2) {
            throw new IllegalStateException(var2);
         }
      }).toList();
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      ArrayList var1 = new ArrayList<>(WORK);
      var1.addAll(List.of("gg", "enchants"));

      for (final String var3 : var1) {
         final PluginCommand var4 = var0.getCommand(var3);
         if (var4 == null) {
            throw new IllegalStateException("Befehl fehlt:" + var3);
         }

         var4.setPermission(null);
         if (!var3.equals("enderchest")) {
            var4.setExecutor((var2, var3x, var4x, var5) -> {
               if (var2 instanceof Player var6x) {
                  try {
                     return command(var6x, var3);
                  } catch (Exception var8) {
                     var0.getLogger().log(Level.WARNING, "Befehl /" + var3, var8);
                     Pets608.no(var6x);
                     return true;
                  }
               } else {
                  return true;
               }
            });
         }

         var4.setTabCompleter((var0x, var1x, var2, var3x) -> List.of());

         for (String var6 : new ArrayList<String>() {
            {
               this.add(var3);
               this.addAll(var4.getAliases());
            }
         }) {
            Bukkit.getCommandMap().getKnownCommands().put(var6, var4);
         }

         var0.getConfig().set("rank-benefits.commands." + var3 + ".minimum-rank", WORK.contains(var3) ? "legend" : "spieler");
         var0.getConfig().set("rank-benefits.commands." + var3 + ".prepared-only", false);
      }

      PluginCommand var7 = var0.getCommand("freebuild");
      if (var7 != null) {
         for (String var9 : List.of("freebuild", "farmwelt")) {
            Bukkit.getCommandMap().getKnownCommands().put(var9, var7);
         }

         Bukkit.getCommandMap().getKnownCommands().remove("farmworld");
         Bukkit.getCommandMap().getKnownCommands().remove("tpod-core:farmworld");
         var0.getConfig().set("rank-benefits.commands.freebuild.minimum-rank", "spieler");
         var0.getConfig().set("rank-benefits.commands.freebuild.prepared-only", false);
         var0.getConfig().set("rank-benefits.commands.farmwelt", null);
      }

      JobsCompat625.install(var0);
      var0.saveConfig();
   }

   static class Achievement {
      UUID owner;
      String kind;
      long expires;
      Set<UUID> sent = new HashSet<>();

      Achievement(Player var1, String var2) {
         this.owner = var1.getUniqueId();
         this.kind = var2;
         this.expires = System.currentTimeMillis() + 60000L;
      }
   }
}
