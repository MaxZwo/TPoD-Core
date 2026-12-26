package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;

public final class Repair517 {
   static Object plugin;
   static final Map<UUID, Repair517.Session> sessions = new HashMap<>();

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   static Object stat(String var0, String var1, Object... var2) throws Exception {
      return Settings503.stat(var0, var1, var2);
   }

   static UUID id(Object var0) throws Exception {
      return Settings503.id(var0);
   }

   static long cfg(String var0, long var1) {
      return Math.max(0, RankRules485.number("commands.repair." + var0, (int)var1));
   }

   static boolean allowed(Object var0) {
      int var1 = CommandCatalog507.minimum("repair");
      if (PlayerSystems479.rank(var0) >= Math.max(0, var1)) {
         return true;
      }

      PlayerSystems479.msg(var0, "&cDu benötigst mindestens " + RankRules485.arrow(var1) + RankCommands.display(PlayerSystems479.RANKS.get(var1)) + "&c.");
      return false;
   }

   static int damage(Object var0) throws Exception {
      if (var0 != null && !String.valueOf(call(var0, "getType")).equals("AIR")) {
         Object var1 = call(var0, "getItemMeta");
         return Class.forName("org.bukkit.inventory.meta.Damageable").isInstance(var1) ? ((Number)call(var1, "getDamage")).intValue() : 0;
      } else {
         return 0;
      }
   }

   static long cooldown(Object var0) {
      return Math.max(0L, cfg("cooldowns." + PlayerSystems479.group(var0), 1200L));
   }

   public static long remaining(Object var0) {
      if (cooldown(var0) == 0L) {
         return 0L;
      }

      try {
         return Math.max(0L, (Long.parseLong(Settings503.get(var0, "repair-until")) - System.currentTimeMillis() + 999L) / 1000L);
      } catch (Exception var1) {
         return 0L;
      }
   }

   static long experience(int var0, float var1) {
      double var2 = var0 <= 16
         ? (double)var0 * var0 + 6.0 * var0
         : (var0 <= 31 ? 2.5 * var0 * var0 - 40.5 * var0 + 360.0 : 4.5 * var0 * var0 - 162.5 * var0 + 2220.0);
      double var4 = var0 >= 30 ? 9.0 * var0 - 158.0 : (var0 >= 15 ? 5.0 * var0 - 38.0 : 2.0 * var0 + 7.0);
      return Math.min(2147483647L, Math.max(0L, Math.round(var2 + var1 * var4)));
   }

   static long experience(Object var0) throws Exception {
      return experience(((Number)call(var0, "getLevel")).intValue(), ((Number)call(var0, "getExp")).floatValue());
   }

   static int levelAfter(long var0) {
      int var2 = 0;
      int var3 = 50000;

      while (var2 < var3) {
         int var4 = (var2 + var3 + 1) / 2;
         if (experience(var4, 0.0F) <= var0) {
            var2 = var4;
         } else {
            var3 = var4 - 1;
         }
      }

      return var2;
   }

   static String number(long var0) {
      return String.format(Locale.GERMANY, "%,d", var0);
   }

   static List<String> gold() {
      return List.of(" &8▸ &fKlicke hier, um das Item für", "   &e" + number(cfg("coin-cost", 5000L)) + " ⛂ &fzu reparieren.");
   }

   static List<String> xp(Object var0) throws Exception {
      long var1 = cfg("experience-cost", 2000L);
      long var3 = experience(var0);
      ArrayList var5 = new ArrayList<>(List.of(" &8▸ &fKlicke hier, um das Item für", "   &a" + number(var1) + " Erfahrungspunkte", "   &fzu reparieren.", ""));
      if (((Number)call(var0, "getLevel")).intValue() >= cfg("minimum-level", 35L) && var3 >= var1) {
         var5.addAll(List.of(" &8▸ &fDu hättest danach das", "   &aLevel " + levelAfter(var3 - var1)));
      } else {
         var5.addAll(List.of(" &8▸ &cDu hast ein zu geringes Level!", "   &cDu benötigst mindestens", "   &cdas &aLevel " + cfg("minimum-level", 35L) + "&c."));
      }

      return var5;
   }

   static List<String> free(Object var0) {
      long var1 = remaining(var0);
      return var1 == 0L
         ? List.of(
            " &8▸ &fKlicke hier, um das Item",
            "   &bkostenlos &fzu reparieren.",
            "",
            cooldown(var0) == 0L ? " &8▸ &aKeine Abklingzeit" : " &8▸ &fAbklingzeit: &e&o" + Feed505.format(cooldown(var0))
         )
         : List.of(
            " &8▸ &cDu kannst im Moment dein Item", "   &cnicht kostenlos reparieren.", "", " &8▸ &fWieder verfügbar in:", "   &e&o" + Feed505.format(var1)
         );
   }

   static void render(Object var0, Repair517.Session var1) throws Exception {
      call(var1.inventory, "setItem", 0, RepairNotice520.item("GOLD_INGOT", "&eMit ⛂ reparieren", gold(), var0));
      call(var1.inventory, "setItem", 1, RepairNotice520.item("EXPERIENCE_BOTTLE", "&aMit Erfahrungspunkten reparieren", xp(var0), var0));
      call(var1.inventory, "setItem", 2, RepairNotice520.item("BEACON", "&bKostenlos reparieren", free(var0), var0));
      call(var1.inventory, "setItem", 3, RepairNotice520.item("PURPLE_STAINED_GLASS_PANE", " ", List.of(), var0));
      call(var1.inventory, "setItem", 4, call(var1.original, "clone"));
   }

   public static boolean command(Object var0, String[] var1) {
      try {
         if (!Class.forName("org.bukkit.entity.Player").isInstance(var0)) {
            return true;
         }

         if (!allowed(var0)) {
            return true;
         }

         Object var2 = call(var0, "getInventory");
         Object var3 = call(var2, "getItemInMainHand");
         if (damage(var3) <= 0) {
            PlayerSystems479.msg(var0, "&cDu hast keinen Gegenstand in deiner Hand, der repariert werden könnte!");
            return true;
         }

         int var4 = ((Number)call(var2, "getHeldItemSlot")).intValue();
         Object var5 = Layout519.inventory(
            "org.bukkit.Bukkit", "createInventory", new Object[]{null, 9, RankCommands.component("§5    Gegenstand reparieren?")}
         );
         Repair517.Session var6 = new Repair517.Session(var5, var4, call(var3, "clone"));
         call(var0, "openInventory", var5);
         sessions.put(id(var0), var6);
         render(var0, var6);
      } catch (Exception var7) {
         PlayerSystems479.error(var7);
         PlayerSystems479.msg(var0, "&cDas Reparaturmenü konnte nicht geöffnet werden.");
      }

      return true;
   }

   static void reject(Object var0) throws Exception {
      call(var0, "playSound", call(var0, "getLocation"), "minecraft:entity.villager.no", 1.0F, 1.0F);
   }

   static void repair(Object var0, Repair517.Session var1, int var2) throws Exception {
      if (allowed(var0)) {
         Object var3 = call(var0, "getInventory");
         Object var4 = call(var3, "getItem", var1.slot);
         if (((Number)call(var3, "getHeldItemSlot")).intValue() == var1.slot
            && var4 != null
            && Boolean.TRUE.equals(call(var4, "isSimilar", var1.original))
            && call(var4, "getAmount").equals(call(var1.original, "getAmount"))
            && damage(var4) > 0) {
            long var5 = cfg("coin-cost", 5000L);
            long var7 = cfg("experience-cost", 2000L);
            long var9 = experience(var0);
            if ((var2 != 1 || ((Number)call(var0, "getLevel")).intValue() >= cfg("minimum-level", 35L) && var9 >= var7) && (var2 != 2 || remaining(var0) <= 0L)
               )
             {
               Object var11 = call(var4, "clone");
               Object var12 = call(var11, "getItemMeta");
               call(var12, "setDamage", 0);
               call(var11, "setItemMeta", var12);
               Object var13 = call(plugin, "economy");
               boolean var14 = false;
               boolean var15 = false;
               boolean var16 = false;
               String var17 = Settings503.get(var0, "repair-until");

               try {
                  if (var2 == 0) {
                     var14 = Boolean.TRUE.equals(call(var13, "withdraw", id(var0), call(var0, "getName"), "muenzen", (double)var5));
                     if (!var14) {
                        PlayerSystems479.msg(var0, "&cDu hast nicht genügend Münzen!");
                        reject(var0);
                        return;
                     }
                  }

                  if (var2 == 1) {
                     setExperience(var0, var9 - var7);
                     var15 = true;
                  }

                  if (var2 == 2) {
                     Settings503.set(var0, "repair-until", cooldown(var0) == 0L ? "0" : Long.toString(System.currentTimeMillis() + cooldown(var0) * 1000L));
                     var16 = true;
                  }

                  call(var3, "setItem", var1.slot, var11);
               } catch (Exception var19) {
                  if (var14) {
                     call(var13, "deposit", id(var0), call(var0, "getName"), "muenzen", (double)var5);
                  }

                  if (var15) {
                     setExperience(var0, var9);
                  }

                  if (var16) {
                     Settings503.set(var0, "repair-until", var17);
                  }

                  throw var19;
               }

               sessions.remove(id(var0));
               call(var0, "closeInventory");
               call(var0, "playSound", call(var0, "getLocation"), "minecraft:block.anvil.use", 1.0F, 1.0F);
               call(var0, "sendTitle", "§e§oItem repariert..", "", 5, 45, 10);
            } else {
               reject(var0);
               render(var0, var1);
            }
         } else {
            sessions.remove(id(var0));
            call(var0, "closeInventory");
            PlayerSystems479.msg(var0, "&cDer Gegenstand in deiner Hand hat sich geändert. Öffne /repair erneut.");
         }
      }
   }

   static void setExperience(Object var0, long var1) throws Exception {
      call(var0, "setExp", 0.0F);
      call(var0, "setLevel", 0);
      call(var0, "setTotalExperience", 0);
      call(var0, "giveExp", (int)Math.max(0L, var1));
   }

   public static void decorate(Object var0, Object var1) {
      Cooldowns519.repair(var0, var1);
   }

   static boolean allowedSilent(Object var0) {
      return PlayerSystems479.rank(var0) >= Math.max(0, CommandCatalog507.minimum("repair"));
   }

   public static void defaults(Object var0) throws Exception {
      Object var1 = call(var0, "getConfig");
      if (((Number)call(var1, "get", "repair-system.revision", 0)).intValue() < 517) {
         for (String var2 : PlayerSystems479.RANKS) {
            call(var1, "set", "rank-benefits.commands.repair.cooldowns." + var2, PlayerSystems479.RANKS.indexOf(var2) >= 12 ? 0 : 1200);
         }

         call(var1, "set", "repair-system.revision", 517);
      }

      for (Entry var4 : Map.of("coin-cost", 5000, "experience-cost", 2000, "minimum-level", 35).entrySet()) {
         if (!Boolean.TRUE.equals(call(var1, "isSet", "rank-benefits.commands.repair." + (String)var4.getKey()))) {
            call(var1, "set", "rank-benefits.commands.repair." + (String)var4.getKey(), var4.getValue());
         }
      }
   }

   static void tick() {
      try {
         for (Object var0 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
            Repair517.Session var2 = sessions.get(id(var0));
            if (var2 != null) {
               render(var0, var2);
            }

            String var3 = Settings503.get(var0, "repair-until");

            long var4;
            try {
               var4 = Long.parseLong(var3);
            } catch (Exception var6) {
               continue;
            }

            if (var4 > 0L && var4 <= System.currentTimeMillis()) {
               Settings503.set(var0, "repair-until", "0");
               if (cooldown(var0) > 0L) {
                  PlayerSystems479.msg(var0, "&8► &6/repair &aist wieder einsatzbereit!");
                  call(var0, "playSound", call(var0, "getLocation"), "minecraft:block.beacon.activate", 1.0F, 1.0F);
               }
            }
         }
      } catch (Exception var7) {
         PlayerSystems479.error(var7);
      }
   }

   public static void install(Object var0) throws Exception {
      RepairNotice520.install(var0);
      plugin = var0;
      Systems517.command(var0, "repair", Repair517::command);
      PlayerSystems479.event("org.bukkit.event.inventory.InventoryClickEvent", var0x -> {
         try {
            Object var1 = call(var0x, "getWhoClicked");
            Repair517.Session var2 = sessions.get(id(var1));
            if (var2 == null || !RepairInventory522.same(call(call(var0x, "getView"), "getTopInventory"), var2.inventory)) {
               return;
            }

            call(var0x, "setCancelled", true);
            int var3 = ((Number)call(var0x, "getRawSlot")).intValue();
            String var4 = String.valueOf(call(var0x, "getClick"));
            if (var3 >= 0 && var3 <= 2 && (var4.equals("LEFT") || var4.equals("RIGHT"))) {
               RepairInventory522.queue(var1, var2, var3);
            }
         } catch (Exception var5) {
            PlayerSystems479.error(var5);
         }
      });
      PlayerSystems479.event("org.bukkit.event.inventory.InventoryDragEvent", var0x -> {
         try {
            Object var1 = call(var0x, "getWhoClicked");
            Repair517.Session var2 = sessions.get(id(var1));
            if (var2 != null && RepairInventory522.same(call(call(var0x, "getView"), "getTopInventory"), var2.inventory)) {
               call(var0x, "setCancelled", true);
            }
         } catch (Exception var3) {
            PlayerSystems479.error(var3);
         }
      });
      PlayerSystems479.event("org.bukkit.event.inventory.InventoryCloseEvent", var0x -> {
         try {
            Object var1 = call(var0x, "getPlayer");
            Repair517.Session var2 = sessions.get(id(var1));
            if (var2 != null && RepairInventory522.same(call(var0x, "getInventory"), var2.inventory)) {
               sessions.remove(id(var1));
            }
         } catch (Exception var3) {
            PlayerSystems479.error(var3);
         }
      });
      PlayerSystems479.event("org.bukkit.event.player.PlayerQuitEvent", var0x -> {
         try {
            sessions.remove(id(call(var0x, "getPlayer")));
         } catch (Exception var2) {
            PlayerSystems479.error(var2);
         }
      });
      Class.forName("org.bukkit.scheduler.BukkitScheduler")
         .getMethod("runTaskTimer", Class.forName("org.bukkit.plugin.Plugin"), Runnable.class, long.class, long.class)
         .invoke(stat("org.bukkit.Bukkit", "getScheduler"), var0, Repair517::tick, 20L, 20L);
   }

   record Session(Object inventory, int slot, Object original) {
   }
}
