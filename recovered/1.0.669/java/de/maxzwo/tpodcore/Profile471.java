package de.maxzwo.tpodcore;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Profile471 {
   private static Object plugin;
   private static final Map<UUID, UUID> requests = new HashMap<>();
   private static final int[] COLORED = new int[]{0, 1, 3, 5, 7, 8, 10, 11, 12, 14, 15, 16, 19, 22, 25, 28, 29, 33, 34, 38, 39, 40, 41, 42, 45, 53};
   private static final int[] ICON_SLOTS = new int[]{2, 6, 13, 20, 21, 23, 24, 30, 31, 32, 47, 48, 50, 51};
   private static final String[] ICONS = new String[]{
      "CLOCK",
      "CREEPER_BANNER_PATTERN",
      "NETHER_STAR",
      "NAME_TAG",
      "ALLAY_SPAWN_EGG",
      "ARMOR_STAND",
      "ENDER_EYE",
      "GRASS_BLOCK",
      "WOODEN_AXE",
      "CLOCK",
      "SADDLE",
      "ITEM_FRAME",
      "EMERALD",
      "GOLD_INGOT"
   };
   private static final String[] DYES = new String[]{
      "WHITE", "ORANGE", "MAGENTA", "LIGHT_BLUE", "YELLOW", "LIME", "PINK", "GRAY", "LIGHT_GRAY", "CYAN", "PURPLE", "BLUE", "BROWN", "GREEN", "RED", "BLACK"
   };
   private static final int[] RGB = new int[]{
      16383998, 16351261, 13061821, 3847130, 16701501, 8439583, 15961002, 4673362, 10329495, 1481884, 8991416, 3949738, 8606770, 6192150, 11546150, 1908001
   };

   private Profile471() {
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      return RankCommands.call(var0, var1, var2);
   }

   private static Object stat(String var0, String var1, Object... var2) throws Exception {
      return RankCommands.stat(var0, var1, var2);
   }

   private static boolean player(Object var0) throws Exception {
      return Class.forName("org.bukkit.entity.Player").isInstance(var0);
   }

   private static void message(Object var0, String var1) {
      try {
         call(var0, "sendMessage", var1.replace('&', '§'));
      } catch (Exception var2) {
      }
   }

   private static void log(Throwable var0) {
      try {
         ((Logger)call(plugin, "getLogger")).log(Level.WARNING, "/profil konnte nicht geöffnet werden", var0);
      } catch (Exception var1) {
      }
   }

   private static Object proxy(String var0, InvocationHandler var1) throws Exception {
      return ProxyGuard497.create(Profile471.class.getClassLoader(), new Class[]{Class.forName(var0)}, var1);
   }

   private static Object objectMethod(Object var0, Method var1, Object[] var2) {
      String var3;
      switch ((var3 = var1.getName()).hashCode()) {
         case -1776922004:
            if (var3.equals("toString")) {
               return "TPoD profile handler";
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

   public static void install(Object var0) {
      plugin = var0;
      ProfileActions478.install(var0);

      try {
         Object var1 = call(var0, "getCommand", "profil");
         if (var1 == null) {
            throw new IllegalStateException("profil fehlt in plugin.yml");
         }

         call(
            var1,
            "setExecutor",
            proxy(
               "org.bukkit.command.CommandExecutor",
               (var0x, var1x, var2x) -> var1x.getName().equals("onCommand") ? command(var2x[0], (String[])var2x[3]) : objectMethod(var0x, var1x, var2x)
            )
         );
         call(
            var1,
            "setTabCompleter",
            proxy(
               "org.bukkit.command.TabCompleter",
               (var0x, var1x, var2x) -> var1x.getName().equals("onTabComplete") ? tab(var2x[0], (String[])var2x[3]) : objectMethod(var0x, var1x, var2x)
            )
         );
         register("org.bukkit.event.inventory.InventoryClickEvent", Profile471::protect);
         register("org.bukkit.event.inventory.InventoryDragEvent", Profile471::protect);
         register("org.bukkit.event.player.PlayerQuitEvent", var0x -> {
            try {
               requests.remove((UUID)call(call(var0x, "getPlayer"), "getUniqueId"));
            } catch (Exception var2x) {
               log(var2x);
            }
         });
      } catch (Exception var2) {
         log(var2);
      }
   }

   private static void register(String var0, Consumer<Object> var1) throws Exception {
      Object var2 = proxy("org.bukkit.event.Listener", Profile471::objectMethod);
      Object var3 = proxy("org.bukkit.plugin.EventExecutor", (var1x, var2x, var3x) -> {
         if (var2x.getName().equals("execute")) {
            var1.accept(var3x[1]);
            return null;
         } else {
            return objectMethod(var1x, var2x, var3x);
         }
      });
      Enum var4 = Enum.valueOf((Class<Enum>)Class.forName("org.bukkit.event.EventPriority"), "HIGHEST");
      call(stat("org.bukkit.Bukkit", "getPluginManager"), "registerEvent", Class.forName(var0), var2, var4, var3, plugin, false);
   }

   private static void protect(Object var0) {
      try {
         Object var1 = call(call(var0, "getView"), "getTopInventory");
         Object var2 = call(var1, "getHolder");
         InvocationHandler var4;
         if (var2 != null && Proxy.isProxyClass(var2.getClass()) && (var4 = ProxyGuard497.handler(var2)) instanceof Profile471.Holder) {
            Profile471.Holder var3 = (Profile471.Holder)var4;
            call(var0, "setCancelled", true);
            if (Class.forName("org.bukkit.event.inventory.InventoryClickEvent").isInstance(var0)) {
               int var5 = ((Number)call(var0, "getRawSlot")).intValue();
               String var6 = String.valueOf(call(var0, "getClick"));
               Object var7 = call(var0, "getWhoClicked");
               if ((var6.equals("LEFT") || var6.equals("RIGHT"))
                  && Set.of(6, 13, 32, 48, 50, 51).contains(var5)
                  && var3.viewer.equals(call(var7, "getUniqueId"))
                  && !var3.pending) {
                  var3.pending = true;
                  call(stat("org.bukkit.Bukkit", "getScheduler"), "runTask", plugin, (Runnable)() -> {
                     try {
                        if (Boolean.TRUE.equals(call(var7, "isOnline")) && call(call(var7, "getOpenInventory"), "getTopInventory") == var1) {
                           ProfileActions478.click(var7, var3.target, var3.name, var5);
                        }
                     } catch (Exception var8x) {
                        log(var8x);
                     } finally {
                        var3.pending = false;
                     }
                  });
               }
            }
         }
      } catch (Exception var8) {
         log(var8);
      }
   }

   private static boolean command(Object var0, String[] var1) {
      try {
         if (!player(var0)) {
            message(var0, "&cDieser Befehl ist nur im Spiel verfügbar.");
            return true;
         }

         UUID var2 = (UUID)call(var0, "getUniqueId");
         requests.remove(var2);
         if (var1.length == 0) {
            var1 = new String[]{String.valueOf(call(var0, "getName"))};
         }

         if (var1.length != 1 || !var1[0].matches("[A-Za-z0-9_]{1,16}")) {
            message(var0, "&cBenutze &7'/profil [Spielername]'");
            return true;
         }

         Object var3 = stat("org.bukkit.Bukkit", "getPlayerExact", var1[0]);
         if (var3 == null) {
            var3 = PlayerSystems479.known(var1[0]);
         }

         if (var3 == null || !Boolean.TRUE.equals(call(var3, "isOnline")) && !Boolean.TRUE.equals(call(var3, "hasPlayedBefore"))) {
            message(var0, "&cDieser Spieler existiert nicht auf unserem Netzwerk.");
            return true;
         }

         if (!Boolean.TRUE.equals(call(var3, "isOnline"))) {
            message(var0, "&cDieser Spieler ist nicht online.");
         }

         UUID var4 = UUID.randomUUID();
         requests.put(var2, var4);
         Object var5 = var3;

         Object var6;
         try {
            var6 = call(RankCommands.lp(), "getUserManager");
         } catch (Exception var11) {
            finish(var0, var5, null, var4);
            return true;
         }

         Object var7 = call(var6, "getUser", call(var3, "getUniqueId"));
         if (var7 != null) {
            finish(var0, var5, var7, var4);
            return true;
         }

         if (!(call(var6, "loadUser", call(var3, "getUniqueId")) instanceof CompletionStage var9)) {
            throw new IllegalStateException("LuckPerms loadUser liefert kein Future");
         }

         var9.whenComplete((var4x, var5x) -> {
            try {
               call(stat("org.bukkit.Bukkit", "getScheduler"), "runTask", plugin, (Runnable)() -> {
                  try {
                     if (!var4.equals(requests.get(var2))) {
                        return;
                     }

                     if (var5x != null) {
                        requests.remove(var2);
                        log(var5x);
                        message(var0, "&cDas Profil konnte nicht geladen werden.");
                        return;
                     }

                     finish(var0, var5, var4x, var4);
                  } catch (Exception var7xx) {
                     requests.remove(var2);
                     log(var7xx);
                     message(var0, "&cDas Profil konnte nicht geöffnet werden.");
                  }
               });
            } catch (Exception var7x) {
               log(var7x);
            }
         });
      } catch (Exception var12) {
         try {
            requests.remove((UUID)call(var0, "getUniqueId"));
         } catch (Exception var10) {
         }

         log(var12);
         message(var0, "&cDas Profil konnte nicht geöffnet werden.");
      }

      return true;
   }

   private static void finish(Object var0, Object var1, Object var2, UUID var3) throws Exception {
      UUID var4 = (UUID)call(var0, "getUniqueId");
      if (var3.equals(requests.get(var4))) {
         requests.remove(var4);
         if (Boolean.TRUE.equals(call(var0, "isOnline"))) {
            String var5 = var2 == null ? "spieler" : String.valueOf(call(var2, "getPrimaryGroup"));
            if (var5.equalsIgnoreCase("op") || var5.equalsIgnoreCase("owner")) {
               var5 = "inhaber";
            }

            String var6 = RankColor446.color(var5);
            String var7 = String.valueOf(call(var1, "getName"));
            Profile471.Holder var8 = new Profile471.Holder();
            var8.viewer = var4;
            var8.target = var1;
            var8.name = var7;
            Object var9 = proxy("org.bukkit.inventory.InventoryHolder", var8);
            Object var10 = stat("org.bukkit.Bukkit", "createInventory", var9, 54, RankCommands.component(var6 + var7 + "§8's Profil"));
            var8.inventory = var10;
            Object var11 = decoration("WHITE_STAINED_GLASS_PANE");
            Object var12 = decoration(pane(var6));

            for (int var13 = 0; var13 < 54; var13++) {
               call(var10, "setItem", var13, var11);
            }

            int[] var16 = COLORED;
            int var15 = COLORED.length;

            for (int var14 = 0; var14 < var15; var14++) {
               int var17 = var16[var14];
               call(var10, "setItem", var17, var12);
            }

            for (int var18 = 0; var18 < ICON_SLOTS.length; var18++) {
               call(var10, "setItem", ICON_SLOTS[var18], item(ICONS[var18]));
            }

            Object var19 = item("PLAYER_HEAD");
            Object var20 = call(var19, "getItemMeta");
            call(var20, "setOwningPlayer", var1);
            call(var20, "setDisplayName", var6 + var7 + "§7's Profil");
            call(var20, "setLore", ProfileInfo472.headLore(var1, var5, var6));
            call(var19, "setItemMeta", var20);
            call(var10, "setItem", 4, var19);
            ProfileInfo472.clocks(var10, var1, var6, var7);
            ProfileActions478.decorate(var10, var0, var1, var6, var7);
            call(var0, "openInventory", var10);
         }
      }
   }

   private static Object item(String var0) throws Exception {
      Class var1 = Class.forName("org.bukkit.Material");
      Enum var2 = Enum.valueOf(var1, var0);
      return GuiSkin490.icon(Class.forName("org.bukkit.inventory.ItemStack").getConstructor(var1).newInstance(var2), "de/maxzwo/tpodcore/Profile471", -1);
   }

   private static Object decoration(String var0) throws Exception {
      Object var1 = item(var0);
      Object var2 = call(var1, "getItemMeta");
      call(var2, "setDisplayName", " ");

      try {
         call(var2, "setHideTooltip", true);
      } catch (NoSuchMethodException var3) {
      }

      call(var1, "setItemMeta", var2);
      return var1;
   }

   static String pane(String var0) {
      if (var0.startsWith("§x") && var0.length() >= 14) {
         try {
            StringBuilder var16 = new StringBuilder();

            for (byte var17 = 3; var17 < 14; var17 += 2) {
               var16.append(var0.charAt(var17));
            }

            int var18 = Integer.parseInt(var16.toString(), 16);
            int var19 = 0;
            if (var18 == 6504611) {
               return "PURPLE_STAINED_GLASS_PANE";
            }

            long var4 = Long.MAX_VALUE;

            for (int var6 = 0; var6 < RGB.length; var6++) {
               long var7 = (var18 >> 16 & 0xFF) - (RGB[var6] >> 16 & 0xFF);
               long var9 = (var18 >> 8 & 0xFF) - (RGB[var6] >> 8 & 0xFF);
               long var11 = (var18 & 0xFF) - (RGB[var6] & 0xFF);
               long var13 = var7 * var7 + var9 * var9 + var11 * var11;
               if (var13 < var4) {
                  var4 = var13;
                  var19 = var6;
               }
            }

            return DYES[var19] + "_STAINED_GLASS_PANE";
         } catch (RuntimeException var15) {
         }
      }

      String var1 = "0123456789abcdef";
      String[] var2 = new String[]{
         "BLACK", "BLUE", "GREEN", "CYAN", "RED", "PURPLE", "ORANGE", "LIGHT_GRAY", "GRAY", "BLUE", "LIME", "LIGHT_BLUE", "RED", "MAGENTA", "YELLOW", "WHITE"
      };
      int var3 = var0.length() > 1 ? var1.indexOf(Character.toLowerCase(var0.charAt(1))) : -1;
      return (var3 < 0 ? "LIGHT_GRAY" : var2[var3]) + "_STAINED_GLASS_PANE";
   }

   private static List<String> tab(Object var0, String[] var1) {
      ArrayList var2 = new ArrayList();
      if (var1.length != 1) {
         return var2;
      }

      try {
         for (Object var3 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
            if (!player(var0) || Boolean.TRUE.equals(call(var0, "canSee", var3))) {
               String var5 = String.valueOf(call(var3, "getName"));
               if (var5.toLowerCase(Locale.ROOT).startsWith(var1[0].toLowerCase(Locale.ROOT))) {
                  var2.add(var5);
               }
            }
         }
      } catch (Exception var6) {
         log(var6);
      }

      var2.sort(String.CASE_INSENSITIVE_ORDER);
      return var2;
   }

   private static final class Holder implements InvocationHandler {
      Object inventory;
      Object target;
      UUID viewer;
      String name;
      boolean pending;

      @Override
      public Object invoke(Object var1, Method var2, Object[] var3) {
         return var2.getName().equals("getInventory") ? this.inventory : Profile471.objectMethod(var1, var2, var3);
      }
   }
}
