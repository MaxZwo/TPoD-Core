package de.maxzwo.tpodcore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class Signals536 {
   static final Map<UUID, Signals536.Session> sessions = new HashMap<>();
   static final Map<String, Boolean> readiness = new HashMap<>();
   static boolean installed;

   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Shop536.c(var0, var1, var2);
   }

   static Object manager() throws Exception {
      return Shop536.signal();
   }

   static double price(Object var0) throws Exception {
      return ((Number)c(manager(), "getPrice", var0)).doubleValue();
   }

   static UUID owner(Object var0) throws Exception {
      return (UUID)c(manager(), "getOwner", var0);
   }

   static long remaining(Object var0) throws Exception {
      return ((Number)c(manager(), "getRemainingCooldown", var0)).longValue();
   }

   static String seconds(long var0) {
      return var0 + (var0 == 1L ? " Sekunde" : " Sekunden");
   }

   static String fee(double var0) {
      return var0 <= 0.0 ? "&a&oKostenlos" : "&e&o" + Shop536.number(var0) + " ⛂";
   }

   static void waitFor(Object var0, Object var1) throws Exception {
      Shop536.sound(var0, "block.note_block.bass", 0.8F);
      Shop536.title(var0, "&c&l✖", "&7Abklingzeit: &e&o" + seconds(remaining(var1)));
   }

   static Object live(Object var0) throws Exception {
      return c(c(var0, "getBlock"), "getState");
   }

   public static void interact(Object var0, Object var1) {
      try {
         if (!c(var1, "getAction").toString().equals("RIGHT_CLICK_BLOCK")) {
            return;
         }

         try {
            Object var2 = c(var1, "getHand");
            if (var2 != null && !var2.toString().equals("HAND")) {
               return;
            }
         } catch (NoSuchMethodException var6) {
         }

         Object var8 = c(var1, "getClickedBlock");
         if (var8 == null) {
            return;
         }

         Object var3 = c(var8, "getState");
         if (!Shop536.sign(var3) || !Boolean.TRUE.equals(c(manager(), "isSignalSign", var3))) {
            return;
         }

         c(var1, "setCancelled", true);
         Object var4 = c(var1, "getPlayer");
         UUID var5 = owner(var3);
         if (Staff523.id(var4).equals(var5)) {
            if (Boolean.TRUE.equals(c(var4, "isSneaking"))) {
               trigger(manager(), var3, var4, false);
            } else {
               open(var4, var3, true);
            }

            return;
         }

         if (remaining(var3) > 0L) {
            waitFor(var4, var3);
            return;
         }

         if (((Number)c(Shop536.eco(), "getBalance", var4)).doubleValue() < price(var3)) {
            Shop536.poor(var4, price(var3));
            return;
         }

         open(var4, var3, false);
      } catch (Exception var7) {
         PlayerSystems479.error(var7);
      }
   }

   static Object item(String var0, String var1, List<String> var2) throws Exception {
      return Ui501.item(var0, var1, var2);
   }

   static Object head(UUID var0, String var1, List<String> var2) throws Exception {
      Object var3 = item("PLAYER_HEAD", var1, var2);
      Object var4 = c(var3, "getItemMeta");
      c(var4, "setOwningPlayer", Settings503.stat("org.bukkit.Bukkit", "getOfflinePlayer", var0));
      c(var3, "setItemMeta", var4);
      return var3;
   }

   static Object icon(boolean var0, String var1, List<String> var2) throws Exception {
      return GuiSkin490.icon(item(var0 ? "GREEN_DYE" : "RED_DYE", var1, var2), "Signals536", var0 ? 4 : 0);
   }

   public static void open(Object var0, Object var1, boolean var2) throws Exception {
      UUID var3 = owner(var1);
      double var4 = price(var1);
      Enum var6 = Enum.valueOf((Class<Enum>)Class.forName("org.bukkit.event.inventory.InventoryType"), "HOPPER");
      String var7 = var2 ? "      &6Signalschild Übersicht" : "          &6Signal auslösen?";
      Object[] var8 = new Object[1];
      Object var9 = PlayerSystems479.proxy(
         "org.bukkit.inventory.InventoryHolder",
         (var1x, var2x, var3x) -> var2x.getName().equals("getInventory") ? var8[0] : PlayerSystems479.objectMethod(var1x, var2x, var3x)
      );
      Object var10 = Settings503.stat("org.bukkit.Bukkit", "createInventory", var9, var6, Format532.component(var7));
      var8[0] = var10;
      if (var2) {
         Object var11 = item("ORANGE_STAINED_GLASS_PANE", " ", List.of());
         int[] var15;
         int var14 = (var15 = new int[]{0, 2, 4}).length;

         for (int var13 = 0; var13 < var14; var13++) {
            int var12 = var15[var13];
            c(var10, "setItem", var12, var11);
         }

         c(
            var10,
            "setItem",
            1,
            item(
               "REDSTONE",
               "&6Signal testen",
               List.of("&8► &fKlicke hier, um das &6Signal", "  &fzu testen.", "", "&8[&b&lⓘ&8] &bSchnellzugriff:", "     &7&o*Sneak + Rechtsklick*")
            )
         );
         int var16 = ((Number)c(manager(), "getCooldown", var1)).intValue();
         c(
            var10,
            "setItem",
            3,
            head(
               var3,
               "&6Information",
               List.of(
                  "&8► &fAbklingzeit: &c&o" + seconds(var16),
                  "&8► &fPreis pro Nutzung: " + fee(var4),
                  "",
                  "&8[&b&lⓘ&8] &fJede Benutzung des Schildes",
                  "      &fschreibt dir &e&o" + Shop536.number(Shop536.net(var4)) + " ⛂ &fgut.",
                  "      &8(&72% Server-Steuer: &c&o" + Shop536.number(Shop536.tax(var4)) + " ⛂&8)"
               )
            )
         );
      } else {
         c(var10, "setItem", 0, icon(false, "&cSignal nicht auslösen", List.of("&8► &fKlicke hier, um das Signal", "  &fnicht auszulösen.")));
         c(var10, "setItem", 2, head(var3, "&6Besitzer:", List.of("&8► " + Shop536.colored(var3))));
         c(
            var10,
            "setItem",
            4,
            icon(
               true, "&aSignal auslösen", List.of("&8► &fKlicke hier, um das", "  &6Signal &fauszulösen.", "&8&m----------------", "&8» &7Preis: " + fee(var4))
            )
         );
      }

      c(var0, "openInventory", var10);
      sessions.put(Staff523.id(var0), new Signals536.Session(var10, var1, var3, var2, var9));
   }

   static boolean owns(Object var0, Signals536.Session var1) {
      try {
         return var0 != null && c(var0, "getHolder") == var1.holder || Objects.equals(var0, var1.inventory);
      } catch (Exception var2) {
         return Objects.equals(var0, var1.inventory);
      }
   }

   public static void click(Object var0) {
      try {
         Object var1 = c(var0, "getWhoClicked");
         Signals536.Session var2 = sessions.get(Staff523.id(var1));
         if (var2 == null) {
            return;
         }

         Object var3 = c(c(var0, "getView"), "getTopInventory");
         if (!owns(var3, var2)) {
            return;
         }

         c(var0, "setCancelled", true);
         int var4 = ((Number)c(var0, "getRawSlot")).intValue();
         if (var4 < 0 || var4 >= 5) {
            return;
         }

         if (var2.overview && var4 != 1 || !var2.overview && var4 != 0 && var4 != 4) {
            return;
         }

         sessions.remove(Staff523.id(var1));
         c(var1, "closeInventory");
         if (!var2.overview && var4 == 0) {
            return;
         }

         Object var5 = live(var2.sign);
         if (!Shop536.sign(var5) || !Boolean.TRUE.equals(c(manager(), "isSignalSign", var5)) || !var2.owner.equals(owner(var5))) {
            return;
         }

         trigger(manager(), var5, var1, !var2.overview);
      } catch (Exception var6) {
         PlayerSystems479.error(var6);
      }
   }

   public static boolean trigger(Object var0, Object var1, Object var2, boolean var3) {
      try {
         Object var4 = live(var1);
         if (Shop536.sign(var4) && Boolean.TRUE.equals(c(var0, "isSignalSign", var4))) {
            UUID var5 = owner(var4);
            boolean var6 = Staff523.id(var2).equals(var5);
            if (!var3 && !var6) {
               return false;
            }

            if (remaining(var4) > 0L) {
               waitFor(var2, var4);
               return false;
            }

            if (!Pulse537.valid(var4)) {
               Shop536.empty(var2);
               Shop536.action(var2, "&cDas Signalschild benötigt einen festen Befestigungsblock ohne Inventar.");
               return false;
            }

            double var7 = price(var4);
            if (Double.isFinite(var7) && !(var7 < 0.0)) {
               double var9 = Shop536.net(var7);
               Object var11 = Shop536.eco();
               Object var12 = Settings503.stat("org.bukkit.Bukkit", "getOfflinePlayer", var5);
               boolean var13 = var3 && !var6 && var7 > 0.0;
               if (var13) {
                  if (((Number)c(var11, "getBalance", var2)).doubleValue() < var7) {
                     Shop536.poor(var2, var7);
                     return false;
                  }

                  if (!Shop536.success(c(var11, "withdrawPlayer", var2, var7))) {
                     Shop536.poor(var2, var7);
                     return false;
                  }

                  if (!Shop536.success(c(var11, "depositPlayer", var12, var9))) {
                     c(var11, "depositPlayer", var2, var7);
                     Shop536.action(var2, "&cDie Zahlung konnte nicht abgeschlossen werden.");
                     return false;
                  }
               }

               boolean var14;
               try {
                  var14 = Pulse537.pulse(var4);
               } catch (Exception var16) {
                  if (var13) {
                     c(var11, "withdrawPlayer", var12, var9);
                     c(var11, "depositPlayer", var2, var7);
                  }

                  throw var16;
               }

               if (!var14) {
                  if (var13) {
                     c(var11, "withdrawPlayer", var12, var9);
                     c(var11, "depositPlayer", var2, var7);
                  }

                  return false;
               } else {
                  c(var0, "setCooldown", var4, c(var0, "getCooldown", var4));
                  Shop536.sound(var2, "block.stone_button.click_on", 1.0F);
                  Shop536.action(var2, "&e&oSignal ausgelöst...");
                  particles(var4, false);
                  readiness.put(key(var4), false);
                  c(var0, "refreshSign", var4);
                  if (var13) {
                     Object var15 = Settings503.stat("org.bukkit.Bukkit", "getPlayer", var5);
                     if (var15 == null) {
                        c(Shop536.earnings(), "addOfflineSignalSignEarnings", var5, var9);
                     } else {
                        Shop536.action(var15, "&aSignalschild benutzt &7– &e" + Shop536.number(var9) + " ⛂");
                     }
                  }

                  return true;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } catch (Exception var17) {
         PlayerSystems479.error(var17);
         return false;
      }
   }

   static String key(Object var0) throws Exception {
      return c(var0, "getLocation").toString();
   }

   public static void refreshed(Object var0) {
      try {
         boolean var1 = remaining(var0) <= 0L;
         Boolean var2 = readiness.put(key(var0), var1);
         if (var1 && Boolean.FALSE.equals(var2)) {
            particles(var0, true);
         }
      } catch (Exception var3) {
         PlayerSystems479.error(var3);
      }
   }

   static void particles(Object var0, boolean var1) throws Exception {
      Object var2 = c(c(var0, "getLocation"), "add", 0.5, 0.65, 0.5);
      Object var3 = c(c(var0, "getBlock"), "getBlockData");

      try {
         Object var4 = c(var3, "getFacing");
         c(var2, "add", ((Number)c(var4, "getModX")).doubleValue() * 0.6, 0.0, ((Number)c(var4, "getModZ")).doubleValue() * 0.6);
      } catch (NoSuchMethodException var7) {
      }

      Object var8 = Settings503.stat("org.bukkit.Color", "fromRGB", var1 ? 50 : 235, var1 ? 220 : 45, var1 ? 70 : 45);
      Object var5 = Class.forName("org.bukkit.Particle$DustOptions").getConstructor(Class.forName("org.bukkit.Color"), float.class).newInstance(var8, 0.8F);
      Enum var6 = Enum.valueOf((Class<Enum>)Class.forName("org.bukkit.Particle"), "DUST");
      c(c(var0, "getWorld"), "spawnParticle", var6, var2, 2, 0.1, 0.04, 0.04, 0.0, var5);
   }

   public static void install() throws Exception {
      if (!installed) {
         PlayerSystems479.event("org.bukkit.event.inventory.InventoryClickEvent", Signals536::click);
         PlayerSystems479.event("org.bukkit.event.inventory.InventoryDragEvent", var0 -> {
            try {
               Signals536.Session var1 = sessions.get(Staff523.id(c(var0, "getWhoClicked")));
               if (var1 != null && owns(c(c(var0, "getView"), "getTopInventory"), var1)) {
                  c(var0, "setCancelled", true);
               }
            } catch (Exception var2) {
               PlayerSystems479.error(var2);
            }
         });
         PlayerSystems479.event("org.bukkit.event.inventory.InventoryCloseEvent", var0 -> {
            try {
               UUID var1 = Staff523.id(c(var0, "getPlayer"));
               Signals536.Session var2 = sessions.get(var1);
               if (var2 != null && owns(c(var0, "getInventory"), var2)) {
                  sessions.remove(var1);
               }
            } catch (Exception var3) {
               PlayerSystems479.error(var3);
            }
         });
         PlayerSystems479.event("org.bukkit.event.player.PlayerQuitEvent", var0 -> {
            try {
               sessions.remove(Staff523.id(c(var0, "getPlayer")));
            } catch (Exception var2) {
               PlayerSystems479.error(var2);
            }
         });
         installed = true;
      }
   }

   record Session(Object inventory, Object sign, UUID owner, boolean overview, Object holder) {
   }
}
