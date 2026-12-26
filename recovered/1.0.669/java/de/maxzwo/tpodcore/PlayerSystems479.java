package de.maxzwo.tpodcore;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class PlayerSystems479 {
   static Object plugin;
   static final Map<String, Object> known = new HashMap<>();
   static final List<String> RANKS = List.of(
      "spieler",
      "hero",
      "legend",
      "platin",
      "streamer",
      "youtuber",
      "builder",
      "jrsupporter",
      "supporter",
      "supporter+",
      "moderator",
      "moderator+",
      "developer",
      "admin",
      "inhaber"
   );
   static final Set<Object> inspected = Collections.newSetFromMap(new IdentityHashMap<>());

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return RankCommands.call(var0, var1, var2);
   }

   static Object stat(String var0, String var1, Object... var2) throws Exception {
      return RankCommands.stat(var0, var1, var2);
   }

   static UUID id(Object var0) throws Exception {
      return (UUID)call(var0, "getUniqueId");
   }

   static String name(Object var0) throws Exception {
      return String.valueOf(call(var0, "getName"));
   }

   static void msg(Object var0, String var1) {
      try {
         call(var0, "sendMessage", var1.replace('&', '§'));
      } catch (Exception var2) {
      }
   }

   static void error(Exception var0) {
      try {
         ((Logger)call(plugin, "getLogger")).log(Level.WARNING, "Spieler-/Handelssystem", var0);
      } catch (Exception var1) {
      }
   }

   static Object objectMethod(Object var0, Method var1, Object[] var2) {
      String var3;
      switch ((var3 = var1.getName()).hashCode()) {
         case -1776922004:
            if (var3.equals("toString")) {
               return "TPoD player systems";
            }
            break;
         case -1295482945:
            if (var3.equals("equals")) {
               return var0 == var2[0];
            }
            break;
         case 147696667:
            if (var3.equals("hashCode")) {
               return System.identityHashCode(var0);
            }
      }

      return null;
   }

   static Object proxy(String var0, InvocationHandler var1) throws Exception {
      return ProxyGuard497.create(PlayerSystems479.class.getClassLoader(), new Class[]{Class.forName(var0)}, var1);
   }

   static void event(String var0, Consumer<Object> var1) throws Exception {
      Object var2 = proxy("org.bukkit.event.Listener", PlayerSystems479::objectMethod);
      Object var3 = proxy("org.bukkit.plugin.EventExecutor", (var1x, var2x, var3x) -> {
         if (var2x.getName().equals("execute")) {
            try {
               var1.accept(var3x[1]);
            } catch (Exception var5) {
               error(var5);
            }

            return null;
         } else {
            return objectMethod(var1x, var2x, var3x);
         }
      });
      Enum var4 = Enum.valueOf((Class<Enum>)Class.forName("org.bukkit.event.EventPriority"), "HIGHEST");
      call(stat("org.bukkit.Bukkit", "getPluginManager"), "registerEvent", Class.forName(var0), var2, var4, var3, plugin, false);
   }

   static void later(Runnable var0) throws Exception {
      call(stat("org.bukkit.Bukkit", "getScheduler"), "runTask", plugin, var0);
   }

   public static String group(Object var0) {
      try {
         Object var1 = call(call(RankCommands.lp(), "getUserManager"), "getUser", id(var0));
         if (var1 != null) {
            return normalize(String.valueOf(call(var1, "getPrimaryGroup")));
         }
      } catch (Exception var3) {
      }

      try {
         return normalize(String.valueOf(stat("de.maxzwo.tpodcore.RankResolver314", "resolve", var0)));
      } catch (Exception var2) {
         return "spieler";
      }
   }

   static String normalize(String var0) {
      var0 = var0.toLowerCase(Locale.ROOT).replace("-", "").replace("_", "").replace(" ", "");
      switch (var0) {
         case "moderatorplus":
            return "moderator+";
         case "supporterplus":
            return "supporter+";
         case "op":
         case "xx":
         case "owner":
            return "inhaber";
         case "jrsup":
         case "juniorsupporter":
            return "jrsupporter";
      }

      return var0;
   }

   static int rank(Object var0) {
      return Math.max(0, RANKS.indexOf(group(var0)));
   }

   static void villager(Object var0) throws Exception {
      call(var0, "playSound", call(var0, "getLocation"), "minecraft:entity.villager.no", 1.0F, 1.0F);
   }

   static String invDenied(Object var0, Object var1) {
      if (samePlayer(var0, var1)) {
         return "&cDas ergibt doch kein Sinn!";
      } else {
         return rank(var1) >= 7 && rank(var0) < 7
            ? "&cDu kannst bei Team-Mitgliedern nicht ins Inventar schauen."
            : "&cDu benötigst &aLegend&c, um dies tun zu können!";
      }
   }

   public static boolean samePlayer(Object var0, Object var1) {
      try {
         return id(var0).equals(id(var1));
      } catch (Exception var2) {
         return false;
      }
   }

   public static boolean blockOwnInventory(Object var0, Object var1) {
      if (!samePlayer(var0, var1)) {
         return false;
      }

      msg(var0, "&cDas ergibt doch kein Sinn!");
      Sounds485.play(var0, "cancel");
      return true;
   }

   public static boolean canInv(Object var0, Object var1) {
      return !samePlayer(var0, var1) && rank(var0) >= 2 && (rank(var1) < 7 || rank(var0) >= 7);
   }

   public static String simple(Object var0) {
      try {
         return RankColor446.color(group(var0)) + name(var0);
      } catch (Exception var1) {
         return "§7Spieler";
      }
   }

   public static String paymentName(Object var0, Object var1) {
      return simple(var1);
   }

   public static boolean isPay(String var0) {
      return var0 != null && var0.replace("/", "").equalsIgnoreCase("pay");
   }

   public static Object known(String var0) throws Exception {
      Object var1 = stat("org.bukkit.Bukkit", "getPlayerExact", var0);
      if (var1 != null) {
         return var1;
      }

      var1 = stat("org.bukkit.Bukkit", "getOfflinePlayerIfCached", var0);
      return var1 != null && Boolean.TRUE.equals(call(var1, "hasPlayedBefore")) ? var1 : known.get(var0.toLowerCase(Locale.ROOT));
   }

   public static String unavailable(String var0) throws Exception {
      return known(var0) == null ? "&cDieser Spieler existiert nicht auf unserem Netzwerk." : "&cDieser Spieler ist nicht online.";
   }

   static Object online(Object var0, String var1) throws Exception {
      Object var2 = stat("org.bukkit.Bukkit", "getPlayerExact", var1);
      if (var2 != null && Boolean.TRUE.equals(call(var2, "isOnline"))) {
         return var2;
      }

      msg(var0, unavailable(var1));
      return null;
   }

   public static boolean near(Object var0, Object var1) {
      try {
         return Boolean.TRUE.equals(call(var1, "isOnline")) && call(var0, "getWorld").equals(call(var1, "getWorld"))
            ? ((Number)call(call(var0, "getLocation"), "distanceSquared", call(var1, "getLocation"))).doubleValue() <= 100.0
            : false;
      } catch (Exception var2) {
         return false;
      }
   }

   public static void install(Object var0) {
      plugin = var0;
      RankRules485.install(var0);

      try {
         Object[] var4;
         int var3 = (var4 = (Object[])stat("org.bukkit.Bukkit", "getOfflinePlayers")).length;

         for (int var2 = 0; var2 < var3; var2++) {
            Object var1 = var4[var2];
            if (call(var1, "getName") != null && Boolean.TRUE.equals(call(var1, "hasPlayedBefore"))) {
               known.put(name(var1).toLowerCase(Locale.ROOT), var1);
            }
         }
      } catch (Exception var6) {
         error(var6);
      }

      try {
         event("org.bukkit.event.player.PlayerJoinEvent", var0x -> {
            try {
               Object var1x = call(var0x, "getPlayer");
               known.put(name(var1x).toLowerCase(Locale.ROOT), var1x);
            } catch (Exception var2x) {
               error(var2x);
            }
         });

         for (String var7 : List.of("pay", "tpa", "tpahere", "msg", "tell", "w", "rank", "adminrank")) {
            guard(var7, 0, true);
         }

         for (String var8 : List.of("adminmuenzen", "admintp-taler", "adminmoebeltokens", "admincooldowns")) {
            guard(var8, 1, false);
         }

         Object var9 = call(var0, "getCommand", "invsee");
         call(var9, "setExecutor", proxy("org.bukkit.command.CommandExecutor", (var0x, var1x, var2x) -> {
            if (!var1x.getName().equals("onCommand")) {
               return objectMethod(var0x, var1x, var2x);
            }

            Object var3x = var2x[0];
            String[] var4x = (String[])var2x[3];

            try {
               if (!Class.forName("org.bukkit.entity.Player").isInstance(var3x)) {
                  msg(var3x, "&cDieser Befehl ist nur im Spiel verfügbar.");
                  return true;
               }

               if (var4x.length != 1) {
                  msg(var3x, "&cBenutze: &7'/invsee Spielername'");
                  return true;
               }

               Object var5x = online(var3x, var4x[0]);
               if (var5x != null) {
                  invsee(var3x, var5x);
               }
            } catch (Exception var6x) {
               error(var6x);
            }

            return true;
         }));
         event(
            "org.bukkit.event.player.PlayerInteractEntityEvent",
            var0x -> {
               try {
                  Object var1x = call(var0x, "getPlayer");
                  Object var2x = call(var0x, "getRightClicked");
                  if (!String.valueOf(call(var0x, "getHand")).equals("HAND")
                     || !Boolean.TRUE.equals(call(var1x, "isSneaking"))
                     || !Class.forName("org.bukkit.entity.Player").isInstance(var2x)
                     || !Boolean.TRUE.equals(call(var2x, "isOnline"))
                     || !Boolean.TRUE.equals(call(var1x, "canSee", var2x))) {
                     return;
                  }

                  call(var0x, "setCancelled", true);
                  later(() -> {
                     try {
                        if (Boolean.TRUE.equals(call(var1x, "isOnline")) && Boolean.TRUE.equals(call(var2x, "isOnline"))) {
                           call(var1x, "performCommand", "profil " + name(var2x));
                        }
                     } catch (Exception var3xx) {
                        error(var3xx);
                     }
                  });
               } catch (Exception var3x) {
                  error(var3x);
               }
            }
         );
         Trade479.install(var0);
         Friends481.install(var0);
         InventoryAccess481.install(var0);
         CommandBook481.install(var0);
      } catch (Exception var5) {
         error(var5);
      }
   }

   private static void guard(String var0, int var1, boolean var2) throws Exception {
      Object var3 = call(plugin, "getCommand", var0);
      if (var3 != null) {
         Object var4 = call(var3, "getExecutor");
         if (var4 != null) {
            call(var3, "setExecutor", proxy("org.bukkit.command.CommandExecutor", (var3x, var4x, var5) -> {
               if (!var4x.getName().equals("onCommand")) {
                  return objectMethod(var3x, var4x, var5);
               }

               String[] var6 = (String[])var5[3];
               if (var6.length > var1 && var6[var1].matches("[A-Za-z0-9_]{1,16}")) {
                  if (var2 && online(var5[0], var6[var1]) == null) {
                     return true;
                  }

                  if (!var2 && known(var6[var1]) == null) {
                     msg(var5[0], "&cDieser Spieler existiert nicht auf unserem Netzwerk.");
                     return true;
                  }
               }

               return call(var4, "onCommand", var5);
            }));
         }
      }
   }

   static void invsee(Object var0, Object var1) throws Exception {
      if (!blockOwnInventory(var0, var1)) {
         if (!canInv(var0, var1)) {
            villager(var0);
         } else {
            Object[] var2 = new Object[1];
            Object var3 = proxy(
               "org.bukkit.inventory.InventoryHolder",
               (var1x, var2x, var3x) -> var2x.getName().equals("getInventory") ? var2[0] : objectMethod(var1x, var2x, var3x)
            );
            Object var4 = stat("org.bukkit.Bukkit", "createInventory", var3, 45, RankCommands.component(simple(var1) + "§8's Inventar"));
            var2[0] = var4;
            inspected.add(var3);
            Object var5 = call(var1, "getInventory");
            Object[] var6 = (Object[])call(var5, "getContents");

            for (int var7 = 0; var7 < Math.min(var6.length, 36); var7++) {
               if (var6[var7] != null) {
                  call(var4, "setItem", var7, call(var6[var7], "clone"));
               }
            }

            for (int var8 = 36; var8 <= 40 && var8 < var6.length; var8++) {
               if (var6[var8] != null) {
                  call(var4, "setItem", var8, call(var6[var8], "clone"));
               }
            }

            call(var0, "openInventory", var4);
         }
      }
   }

   public static void protectInspection(Object var0) {
      try {
         Object var1 = call(call(var0, "getView"), "getTopInventory");
         if (inspected.contains(call(var1, "getHolder"))) {
            call(var0, "setCancelled", true);
         }
      } catch (Exception var2) {
         error(var2);
      }
   }

   public static void closeInspection(Object var0) {
      try {
         inspected.remove(call(call(var0, "getInventory"), "getHolder"));
      } catch (Exception var2) {
         error(var2);
      }
   }
}
