package de.maxzwo.tpodcore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

public final class ResourceDiagnostics493 {
   private static boolean installed;
   private static final Map<UUID, Object> menus = new HashMap<>();

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return RankCommands.call(var0, var1, var2);
   }

   public static void install(Object var0) {
      if (!installed) {
         try {
            Object var1 = call(var0, "getCommand", "adminresourcepack");
            if (var1 == null) {
               return;
            }

            call(var1, "setExecutor", PlayerSystems479.proxy("org.bukkit.command.CommandExecutor", (var0x, var1x, var2x) -> {
               if (!var1x.getName().equals("onCommand")) {
                  return PlayerSystems479.objectMethod(var0x, var1x, var2x);
               }

               Object var3 = var2x[0];
               if (!Class.forName("org.bukkit.entity.Player").isInstance(var3)) {
                  PlayerSystems479.msg(var3, "&cBitte benutze diesen Befehl im Spiel.");
                  return true;
               }

               if (PlayerSystems479.rank(var3) < 13) {
                  PlayerSystems479.msg(var3, "&cDafür benötigst du mindestens den Rang Admin.");
                  return true;
               }

               String[] var4 = (String[])var2x[3];
               report(var3);
               if (var4.length == 1 && var4[0].equalsIgnoreCase("test")) {
                  test(var3);
               }

               return true;
            }));
            call(
               var1,
               "setTabCompleter",
               PlayerSystems479.proxy(
                  "org.bukkit.command.TabCompleter",
                  (var0x, var1x, var2x) -> var1x.getName().equals("onTabComplete")
                     ? (PlayerSystems479.rank(var2x[0]) >= 13 && ((String[])var2x[3]).length == 1 ? List.of("test") : List.of())
                     : PlayerSystems479.objectMethod(var0x, var1x, var2x)
               )
            );
            PlayerSystems479.event("org.bukkit.event.inventory.InventoryClickEvent", ResourceDiagnostics493::protect);
            PlayerSystems479.event("org.bukkit.event.inventory.InventoryDragEvent", ResourceDiagnostics493::protect);
            PlayerSystems479.event("org.bukkit.event.inventory.InventoryCloseEvent", var0x -> {
               try {
                  Object var1x = call(var0x, "getPlayer");
                  UUID var2x = (UUID)call(var1x, "getUniqueId");
                  if (menus.get(var2x) == call(var0x, "getInventory")) {
                     menus.remove(var2x);
                  }
               } catch (Exception var3) {
               }
            });
            PlayerSystems479.event("org.bukkit.event.player.PlayerQuitEvent", var0x -> {
               try {
                  menus.remove(call(call(var0x, "getPlayer"), "getUniqueId"));
               } catch (Exception var1x) {
               }
            });
            installed = true;
         } catch (Exception var2) {
            ResourcePack490.warnOnce("diagnose", var2);
         }
      }
   }

   static void protect(Object var0) {
      try {
         Object var1 = call(var0, "getView");
         Object var2 = call(var1, "getTopInventory");
         if (menus.containsValue(var2)) {
            call(var0, "setCancelled", true);
         }
      } catch (Exception var3) {
         ResourcePack490.warnOnce("diagnose-inventory", var3);
      }
   }

   public static void report(Object var0) {
      try {
         UUID var1 = (UUID)call(var0, "getUniqueId");
         String var2 = ResourcePack490.loaded.contains(var1) ? "&aGeladen" : "&cNicht geladen";
         String[] var3 = new String[]{
            "&8► &eTPoD-Ressourcenpaket &f1.66",
            "&8► &7Config-SHA1: &f" + ResourcePack490.text("sha1", ""),
            "&8► &7Erwartete SHA1: &f53a642d9bab207eb29c143ee0bae48f9e38d561e",
            "&8► &7Angeforderte SHA1: &f" + ResourcePack490.requestedHashes.get(var1),
            "&8► &7Status: " + var2 + " &8| &7Aktuelle Version: " + (ResourcePack490.currentPack(var0) ? "&aJa" : "&cNein"),
            "&8► &7Download: &f" + ResourcePack490.text("url", ""),
            "&8► &7Herz-Test: &f\ue2f0 &8| &7Logo-Test: " + RankBadges490.logo(var0)
         };
         Logger var4 = (Logger)call(ResourcePack490.plugin, "getLogger");
         String[] var8 = var3;
         int var7 = var3.length;

         for (int var6 = 0; var6 < var7; var6++) {
            String var5 = var8[var6];
            PlayerSystems479.msg(var0, var5);
            var4.info("[Paket-Diagnose] " + call(var0, "getName") + " " + var5.replaceAll("&[0-9a-fk-or]", ""));
         }
      } catch (Exception var9) {
         ResourcePack490.warnOnce("diagnose", var9);
      }
   }

   public static void test(Object var0) {
      try {
         if (!ResourcePack490.iconsEnabled()) {
            PlayerSystems479.msg(var0, "&cMenü-Icons sind deaktiviert oder der Downloadlink fehlt.");
            return;
         }

         Object var1 = RankCommands.stat("org.bukkit.Bukkit", "createInventory", null, 27, RankCommands.component("§b       TPoD-Paket testen"));
         String[] var2 = new String[]{"ARROW", "ARROW", "GREEN_DYE", "RED_DYE", "PLAYER_HEAD", "ANVIL"};
         String[] var3 = new String[]{"&eVorherige Seite", "&eNächste Seite", "&aBestätigen", "&cAbbrechen", "&aAuktion erstellen", "&eSortieren"};

         for (int var4 = 0; var4 < 6; var4++) {
            Class var5 = Class.forName("org.bukkit.Material");
            Enum var6 = Enum.valueOf(var5, var2[var4]);
            Object var7 = Class.forName("org.bukkit.inventory.ItemStack").getConstructor(var5).newInstance(var6);
            Object var8 = call(var7, "getItemMeta");
            call(var8, "setDisplayName", var3[var4].replace('&', '§'));
            call(var7, "setItemMeta", var8);
            var7 = GuiSkin490.icon(var7, "Auction-Diagnose", var4);
            call(var1, "setItem", var4, var7);
            Object var9 = call(var7, "getItemMeta");
            String var10 = "";

            try {
               var10 = String.valueOf(call(call(var9, "getCustomModelDataComponent"), "getFloats"));
            } catch (Exception var12) {
               try {
                  var10 = String.valueOf(call(var9, "getCustomModelData"));
               } catch (Exception var11) {
               }
            }

            PlayerSystems479.msg(var0, "&8► &7Test " + (var4 + 1) + ": &f" + var10);
         }

         menus.put((UUID)call(var0, "getUniqueId"), var1);
         call(var0, "openInventory", var1);
      } catch (Exception var13) {
         ResourcePack490.warnOnce("diagnose-test", var13);
      }
   }
}
