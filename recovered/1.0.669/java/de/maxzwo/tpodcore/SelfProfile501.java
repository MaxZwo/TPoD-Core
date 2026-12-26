package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class SelfProfile501 {
   private static final Map<UUID, SelfProfile501.View> menus = new HashMap<>();
   static final String MAIL = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjZhMzA3ZDc0OTExZDJhZWE1ZWU0YjJlNmJmZGRjMGI2NGUyMTAyMGU3ZTdiMTllZWExNjBkNDE1MTYyMGFjYiJ9fX0=";

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return Ui501.call(var0, var1, var2);
   }

   static Object stat(String var0, String var1, Object... var2) throws Exception {
      return Ui501.stat(var0, var1, var2);
   }

   static UUID id(Object var0) throws Exception {
      return (UUID)call(var0, "getUniqueId");
   }

   static void put(Object var0, int var1, String var2, String var3, List<String> var4) throws Exception {
      call(var0, "setItem", var1, Ui501.item(var2, var3, var4));
   }

   static List<String> lore(String var0, String var1) {
      return List.of(" &8▸ &7Klicke hier, um deine " + var0 + var1, "   &7anzusehen und auszuwählen.");
   }

   public static void open(Object var0) throws Exception {
      String var1 = PlayerSystems479.group(var0);
      String var2 = RankColor446.color(var1);
      Object var3 = stat("org.bukkit.Bukkit", "createInventory", null, 54, Ui501.component("&8Dein Profil"));
      Method var4 = Profile471.class.getDeclaredMethod("pane", String.class);
      var4.setAccessible(true);
      String var5 = (String)var4.invoke(null, var2);
      Object var6 = Ui501.item("WHITE_STAINED_GLASS_PANE", " ", List.of());
      Object var7 = Ui501.item(var5, " ", List.of());

      for (int var8 = 0; var8 < 54; var8++) {
         call(var3, "setItem", var8, var6);
      }

      int[] var11;
      int var10 = (var11 = new int[]{0, 1, 3, 5, 7, 10, 11, 12, 14, 15, 16, 19, 25, 28, 33, 34, 38, 39, 41, 42, 45, 53}).length;

      for (int var9 = 0; var9 < var10; var9++) {
         int var18 = var11[var9];
         call(var3, "setItem", var18, var7);
      }

      Object var19 = Ui501.item(
         "PLAYER_HEAD",
         "&dDein Profil",
         List.of(
            " &8▸ &7Dein Rang: " + var2 + RankCommands.display(var1),
            "",
            " &8▸ &7Aktueller Server:",
            "   " + ProfileInfo472.currentWorld(String.valueOf(call(call(var0, "getWorld"), "getName")))
         )
      );
      Object var20 = call(var19, "getItemMeta");
      call(var20, "setOwningPlayer", var0);
      call(var19, "setItemMeta", var20);
      call(var3, "setItem", 4, var19);
      put(var3, 2, "CLOCK", "&eDeine Spielzeit", List.of());
      ProfileInfo472.clocks(var3, var0, var2, String.valueOf(call(var0, "getName")));
      Object var21 = call(var3, "getItem", 2);
      Object var22 = call(var21, "getItemMeta");
      call(var22, "setDisplayName", "§eDeine Spielzeit");
      call(var21, "setItemMeta", var22);
      put(var3, 6, "CREEPER_BANNER_PATTERN", "&eDeine Statistiken", List.of(" &8▸ &7Klicke hier, um dein", "   &7Onlineprofil zu öffnen."));
      put(var3, 8, "COMPARATOR", "&cDeine Einstellungen", List.of(" &8▸ &7Klicke, um deine &cEinstellungen", "   &7zu sehen und zu ändern."));
      int var12 = Friends481.friendsOf(id(var0)).size();
      put(var3, 13, "KNOWLEDGE_BOOK", "&eDeine Freunde &8[&e" + var12 + "&8]", List.of(" &8▸ &7Klicke, um deine &eFreundesliste", "   &7zu öffnen."));
      put(var3, 20, "NAME_TAG", "&6Deine Titel", lore("&6", "Titel"));
      put(var3, 21, "ALLAY_SPAWN_EGG", "&cDeine Haustiere", lore("&c", "Haustiere"));
      put(var3, 22, "ITEM_FRAME", "&eDeine Sammlung", lore("&e", "Sammlung"));
      put(var3, 23, "ARMOR_STAND", "&5Deine Partikel", lore("&5", "Partikel"));
      put(var3, 24, "ENDER_EYE", "&dDeine Verwandlungen", lore("&d", "Verwandlungen"));
      put(var3, 29, "EXPERIENCE_BOTTLE", "&aDeine Effekte", lore("&a", "Effekte"));
      put(var3, 30, "GRASS_BLOCK", "&2Deine Plots", List.of(" &8▸ &7Klicke hier, um deine &2Plots", "   &7auflisten zu lassen."));
      ArrayList var13 = new ArrayList();
      String[] var14 = new String[]{"&2Holzfäller", "&7Miner", "&aFarmer", "&cJäger", "&9Fischer"};
      String[] var15 = new String[]{"woodcutter", "miner", "farmer", "hunter", "fisher"};

      for (int var16 = 0; var16 < 5; var16++) {
         String var17 = Ui501.cfg("features.profile.job-levels." + var15[var16], "-/-");
         var13.add(" &8▸ " + var14[var16] + "&7: &eLevel " + var17);
      }

      put(var3, 31, "WOODEN_AXE", "&aDeine Job Level", var13);
      put(var3, 32, "CLOCK", "&eDeine Auktionen", List.of(" &8▸ &7Klicke hier, um deine", "   &eAuktionen &7anzusehen."));
      Object var23 = Ui501.head(
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjZhMzA3ZDc0OTExZDJhZWE1ZWU0YjJlNmJmZGRjMGI2NGUyMTAyMGU3ZTdiMTllZWExNjBkNDE1MTYyMGFjYiJ9fX0="
      );
      Object var24 = call(var23, "getItemMeta");
      call(var24, "setDisplayName", "§eDein Postfach");
      call(var24, "setLore", List.of(" §8▸ §7Klicke hier, um dein §ePostfach", "   §7anzusehen."));
      call(var23, "setItemMeta", var24);
      call(var3, "setItem", 40, var23);
      menus.put(id(var0), new SelfProfile501.View(var3, "profile"));
      call(var0, "openInventory", var3);
   }

   static void section(Object var0, String var1) throws Exception {
      String var2 = Ui501.cfg("features.profile.actions." + var1, "");
      if (!var2.isBlank()) {
         Ui501.perform(var0, var2.replaceFirst("^/", ""));
      } else {
         Object var3 = stat("org.bukkit.Bukkit", "createInventory", null, 27, Ui501.component("&8" + var1));
         put(var3, 13, "BARRIER", "&7Keine Einträge vorhanden", List.of());
         put(var3, 22, "SPRUCE_DOOR", "&cZurück", List.of());
         menus.put(id(var0), new SelfProfile501.View(var3, var1));
         call(var0, "openInventory", var3);
      }
   }

   public static void install() throws Exception {
      PlayerSystems479.event("org.bukkit.event.inventory.InventoryClickEvent", var0 -> {
         try {
            Object var1 = call(var0, "getWhoClicked");
            SelfProfile501.View var2 = menus.get(id(var1));
            if (var2 == null || var2.inventory != call(call(var0, "getView"), "getTopInventory")) {
               return;
            }

            call(var0, "setCancelled", true);
            int var3 = ((Number)call(var0, "getRawSlot")).intValue();
            String var4 = String.valueOf(call(var0, "getClick"));
            if (!var4.equals("LEFT") && !var4.equals("RIGHT")) {
               return;
            }

            PlayerSystems479.later(() -> {
               try {
                  if (menus.get(id(var1)) != var2) {
                     return;
                  }

                  if (!var2.section.equals("profile")) {
                     if (var3 == 22) {
                        open(var1);
                     }

                     return;
                  }

                  switch (var3) {
                     case 6:
                        ProfileActions478.click(var1, var1, String.valueOf(call(var1, "getName")), 6);
                        break;
                     case 8:
                        call(var1, "closeInventory");
                        Dialogs501.settings(var1);
                        break;
                     case 13:
                        Ui501.perform(var1, "friend");
                        break;
                     case 20:
                        section(var1, "Titel");
                        break;
                     case 21:
                        section(var1, "Haustiere");
                        break;
                     case 22:
                        section(var1, "Sammlung");
                        break;
                     case 23:
                        section(var1, "Partikel");
                        break;
                     case 24:
                        section(var1, "Verwandlungen");
                        break;
                     case 29:
                        section(var1, "Effekte");
                        break;
                     case 30:
                        Ui501.perform(var1, "plot list");
                        break;
                     case 32:
                        Ui501.perform(var1, "ah mylist");
                        break;
                     case 40:
                        section(var1, "Postfach");
                  }
               } catch (Exception var4x) {
                  PlayerSystems479.error(var4x);
               }
            });
         } catch (Exception var5) {
            PlayerSystems479.error(var5);
         }
      });
      PlayerSystems479.event("org.bukkit.event.inventory.InventoryDragEvent", var0 -> {
         try {
            Object var1 = call(var0, "getWhoClicked");
            SelfProfile501.View var2 = menus.get(id(var1));
            if (var2 != null && var2.inventory == call(call(var0, "getView"), "getTopInventory")) {
               call(var0, "setCancelled", true);
            }
         } catch (Exception var3) {
            PlayerSystems479.error(var3);
         }
      });
      PlayerSystems479.event("org.bukkit.event.inventory.InventoryCloseEvent", var0 -> {
         try {
            Object var1 = call(var0, "getPlayer");
            SelfProfile501.View var2 = menus.get(id(var1));
            if (var2 != null && var2.inventory == call(var0, "getInventory")) {
               menus.remove(id(var1));
            }
         } catch (Exception var3) {
         }
      });
   }

   private record View(Object inventory, String section) {
   }
}
