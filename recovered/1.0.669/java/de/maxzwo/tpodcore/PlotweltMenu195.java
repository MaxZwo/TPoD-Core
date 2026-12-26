package de.maxzwo.tpodcore;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

public final class PlotweltMenu195 {
   private static Object plugin;
   private static final String INFO_HEAD = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2JhZGMwNDhhN2NlNzhmN2RhZDcyYTA3ZGEyN2Q4NWMwOTE2ODgxZTU1MjJlZWVkMWUzZGFmMjE3YTM4YzFhIn19fQ==";
   private static final String PLOT_HEAD = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dHVyZS9jZjdjZGVlZmM2ZDM3ZmVjYWI2NzZjNTg0YmY2MjA4MzJhYWFjODUzNzVlOWZjYmZmMjczNzI0OTJkNjlmIn19fQ==";
   private static final String TITLE = "          §8Wähle eine Plotwelt...";

   private PlotweltMenu195() {
   }

   public static void start(Object var0) {
      plugin = var0;

      try {
         installCommand();
      } catch (Throwable var4) {
         log("[195] /plotwelt: " + root(var4));
      }

      try {
         installMenuProtection();
      } catch (Throwable var3) {
         log("[195] Menüschutz: " + root(var3));
      }

      try {
         patchPlotPortals();
      } catch (Throwable var2) {
         log("[195] Portale: " + root(var2));
      }

      log("[195] Plotwelt-Menü aktiv.");
   }

   private static void installCommand() throws Exception {
      Object var0 = GuiSkin490.invoke(plugin.getClass().getMethod("getCommand", String.class), plugin, new Object[]{"plotwelt"});
      if (var0 == null) {
         throw new IllegalStateException("plotwelt fehlt in plugin.yml");
      }

      ClassLoader var1 = plugin.getClass().getClassLoader();
      Class var2 = Class.forName("org.bukkit.command.CommandExecutor", true, var1);
      Object var3 = SafeProxy329.newProxyInstance(var1, new Class[]{var2}, (var1x, var2x, var3x) -> {
         String var4 = var2x.getName();
         if (!var4.equals("onCommand")) {
            if (var4.equals("toString")) {
               return "TPoD-PlotweltMenu195";
            } else if (var4.equals("hashCode")) {
               return System.identityHashCode(var1x);
            } else {
               return var4.equals("equals") ? var1x == (var3x == null ? null : var3x[0]) : defaultValue(var2x.getReturnType());
            }
         } else {
            Object var5 = var3x != null && var3x.length > 0 ? var3x[0] : null;

            try {
               Class var6 = Class.forName("org.bukkit.entity.Player", true, var1);
               if (var5 == null || !var6.isInstance(var5)) {
                  if (var5 != null) {
                     send(var5, "§cDieser Befehl kann nur als Spieler benutzt werden.");
                  }

                  return true;
               }

               openMenu(var5);
            } catch (Throwable var7) {
               if (var5 != null) {
                  send(var5, "§cDas Plotwelt-Menü konnte nicht geöffnet werden.");
               }

               log("[195] openMenu: " + root(var7));
            }

            return true;
         }
      });
      GuiSkin490.invoke(var0.getClass().getMethod("setExecutor", var2), var0, new Object[]{var3});
   }

   private static void installMenuProtection() throws Exception {
      ClassLoader var0 = plugin.getClass().getClassLoader();
      Class var1 = Class.forName("org.bukkit.Bukkit", true, var0);
      Object var2 = GuiSkin490.invoke(var1.getMethod("getPluginManager"), null, new Object[0]);
      Class var3 = Class.forName("org.bukkit.event.Listener", true, var0);
      Class var4 = Class.forName("org.bukkit.plugin.EventExecutor", true, var0);
      Class var5 = Class.forName("org.bukkit.event.EventPriority", true, var0);
      Enum var6 = Enum.valueOf(var5.asSubclass(Enum.class), "HIGHEST");
      Object var7 = SafeProxy329.newProxyInstance(var0, new Class[]{var3}, (var0x, var1x, var2x) -> {
         if (var1x.getName().equals("toString")) {
            return "TPoD-PlotweltMenu195-Listener";
         } else if (var1x.getName().equals("hashCode")) {
            return System.identityHashCode(var0x);
         } else {
            return var1x.getName().equals("equals") ? var0x == (var2x == null ? null : var2x[0]) : defaultValue(var1x.getReturnType());
         }
      });
      Object var8 = SafeProxy329.newProxyInstance(var0, new Class[]{var4}, (var0x, var1x, var2x) -> {
         if (var1x.getName().equals("execute") && var2x != null && var2x.length >= 2) {
            Object var3x = var2x[1];
            protectEvent(var3x);
            return null;
         } else if (var1x.getName().equals("toString")) {
            return "TPoD-PlotweltMenu195-Executor";
         } else if (var1x.getName().equals("hashCode")) {
            return System.identityHashCode(var0x);
         } else {
            return var1x.getName().equals("equals") ? var0x == (var2x == null ? null : var2x[0]) : defaultValue(var1x.getReturnType());
         }
      });
      Class var9 = Class.forName("org.bukkit.event.inventory.InventoryClickEvent", true, var0);
      Class var10 = Class.forName("org.bukkit.event.inventory.InventoryDragEvent", true, var0);
      registerEvent(var2, var9, var7, var6, var8);
      registerEvent(var2, var10, var7, var6, var8);
   }

   private static void registerEvent(Object var0, Class<?> var1, Object var2, Object var3, Object var4) throws Exception {
      Method var5 = null;

      for (Method var9 : var0.getClass().getMethods()) {
         if (var9.getName().equals("registerEvent") && var9.getParameterCount() == 6) {
            Class[] var10 = var9.getParameterTypes();
            if (var10[0] == Class.class && var10[5] == boolean.class) {
               var5 = var9;
               break;
            }
         }
      }

      if (var5 == null) {
         throw new NoSuchMethodException("PluginManager.registerEvent");
      }

      GuiSkin490.invoke(var5, var0, new Object[]{var1, var2, var3, var4, plugin, false});
   }

   private static void protectEvent(Object var0) {
      try {
         Object var1 = GuiSkin490.invoke(var0.getClass().getMethod("getView"), var0, new Object[0]);
         if (var1 == null) {
            return;
         }

         String var2 = String.valueOf(GuiSkin490.invoke(var1.getClass().getMethod("getTitle"), var1, new Object[0]));
         if (!isPlotTitle(var2)) {
            return;
         }

         GuiSkin490.invoke(var0.getClass().getMethod("setCancelled", boolean.class), var0, new Object[]{true});
      } catch (Throwable var3) {
      }
   }

   private static boolean isPlotTitle(String var0) {
      if (var0 == null) {
         return false;
      }

      String var1 = var0.replace('§', '&');
      return var1.contains("Wähle eine Plotwelt...");
   }

   private static void openMenu(Object var0) throws Exception {
      ClassLoader var1 = plugin.getClass().getClassLoader();
      Class var2 = Class.forName("org.bukkit.Bukkit", true, var1);
      Class var3 = Class.forName("org.bukkit.inventory.InventoryHolder", true, var1);
      Class var4 = Class.forName("org.bukkit.inventory.Inventory", true, var1);
      Class var5 = Class.forName("org.bukkit.inventory.ItemStack", true, var1);
      Method var6 = null;

      for (Method var10 : var2.getMethods()) {
         if (var10.getName().equals("createInventory") && var10.getParameterCount() == 3) {
            Class[] var11 = var10.getParameterTypes();
            if (var11[0] == var3 && var11[1] == int.class && var11[2] == String.class) {
               var6 = var10;
               break;
            }
         }
      }

      if (var6 == null) {
         throw new NoSuchMethodException("Bukkit.createInventory(InventoryHolder,int,String)");
      }

      Object var15 = GuiSkin490.invoke(var6, null, new Object[]{null, 45, "          §8Wähle eine Plotwelt..."});
      Method var16 = var4.getMethod("setItem", int.class, var5);
      Object var17 = item(
         "PLAYER_HEAD",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2JhZGMwNDhhN2NlNzhmN2RhZDcyYTA3ZGEyN2Q4NWMwOTE2ODgxZTU1MjJlZWVkMWUzZGFmMjE3YTM4YzFhIn19fQ==",
         "§aKleine Plotwelten",
         Arrays.asList(
            "§8• §fGröße der Grundstücke:",
            "§8  • §e§o30x30 Blöcke",
            "§8• §fPreis pro Grundstück:",
            "§8  • §e§o25.000 ⛂",
            "§8• §fPreis pro Merge:",
            "§8  • §e§o5.000 ⛂",
            "§8• §fPreis pro Unmerge:",
            "§8  • §a§o0 ⛂",
            "§8• §fMerge Limit:",
            "§8  • §a§o30 Plots"
         ),
         false
      );
      Object var18 = item(
         "PLAYER_HEAD",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2JhZGMwNDhhN2NlNzhmN2RhZDcyYTA3ZGEyN2Q4NWMwOTE2ODgxZTU1MjJlZWVkMWUzZGFmMjE3YTM4YzFhIn19fQ==",
         "§eGroße Plotwelten",
         Arrays.asList(
            "§8• §fGröße der Grundstücke:",
            "§8  • §e§o60x60 Blöcke",
            "§8• §fPreis pro Grundstück:",
            "§8  • §e§o100.000 ⛂",
            "§8• §fPreis pro Merge:",
            "§8  • §e§o20.000 ⛂",
            "§8• §fPreis pro Unmerge:",
            "§8  • §a§o0 ⛂",
            "§8• §fMerge Limit:",
            "§8  • §a§o30 Plots"
         ),
         false
      );
      Object var19 = item("GREEN_STAINED_GLASS_PANE", null, "§r", Collections.emptyList(), true);
      Object var12 = item(
         "PLAYER_HEAD",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dHVyZS9jZjdjZGVlZmM2ZDM3ZmVjYWI2NzZjNTg0YmY2MjA4MzJhYWFjODUzNzVlOWZjYmZmMjczNzI0OTJkNjlmIn19fQ==",
         "§r",
         Collections.emptyList(),
         false
      );
      Object var13 = item("PLAYER_HEAD", null, "§r", Collections.emptyList(), false);
      GuiSkin490.invoke(var16, var15, new Object[]{9, var17});
      GuiSkin490.invoke(var16, var15, new Object[]{10, var19});

      for (int var14 = 11; var14 <= 14; var14++) {
         GuiSkin490.invoke(var16, var15, new Object[]{var14, var12});
      }

      for (int var20 = 18; var20 <= 26; var20++) {
         GuiSkin490.invoke(var16, var15, new Object[]{var20, var19});
      }

      GuiSkin490.invoke(var16, var15, new Object[]{27, var18});
      GuiSkin490.invoke(var16, var15, new Object[]{28, var19});

      for (int var21 = 29; var21 <= 32; var21++) {
         GuiSkin490.invoke(var16, var15, new Object[]{var21, var13});
      }

      GuiSkin490.invoke(var0.getClass().getMethod("openInventory", var4), var0, new Object[]{var15});
   }

   private static Object item(String var0, String var1, String var2, List<String> var3, boolean var4) throws Exception {
      ClassLoader var5 = plugin.getClass().getClassLoader();
      Class var6 = Class.forName("org.bukkit.Material", true, var5);
      Class var7 = Class.forName("org.bukkit.inventory.ItemStack", true, var5);
      Enum var8 = Enum.valueOf(var6.asSubclass(Enum.class), var0);
      Object var9 = var7.getConstructor(var6).newInstance(var8);
      if (var1 != null && !var1.isEmpty()) {
         try {
            Class var10 = Class.forName("de.maxzwo.tpodcore.HeadValueCompat", true, var5);
            GuiSkin490.invoke(var10.getMethod("apply", Object.class, String.class), null, new Object[]{var9, var1});
         } catch (Throwable var15) {
         }
      }

      Object var16 = GuiSkin490.invoke(var7.getMethod("getItemMeta"), var9, new Object[0]);
      if (var16 != null) {
         if (var2 != null) {
            try {
               GuiSkin490.invoke(var16.getClass().getMethod("setDisplayName", String.class), var16, new Object[]{var2});
            } catch (Throwable var14) {
            }
         }

         if (var3 != null) {
            try {
               GuiSkin490.invoke(var16.getClass().getMethod("setLore", List.class), var16, new Object[]{var3});
            } catch (Throwable var13) {
            }
         }

         if (var4) {
            try {
               GuiSkin490.invoke(var16.getClass().getMethod("setHideTooltip", boolean.class), var16, new Object[]{true});
            } catch (Throwable var12) {
            }
         }

         Class var11 = Class.forName("org.bukkit.inventory.meta.ItemMeta", true, var5);
         GuiSkin490.invoke(var7.getMethod("setItemMeta", var11), var9, new Object[]{var16});
      }

      return GuiSkin490.icon(var9, "de/maxzwo/tpodcore/PlotweltMenu195", -1);
   }

   private static void patchPlotPortals() throws Exception {
      File var0 = (File)GuiSkin490.invoke(plugin.getClass().getMethod("getDataFolder"), plugin, new Object[0]);
      File var1 = new File(var0, "portals.yml");
      if (var1.isFile()) {
         String var2 = Files.readString(var1.toPath(), StandardCharsets.UTF_8);
         String var3 = var2.replace("zmenu open zmenu:CBMenu", "plotwelt");
         if (!var3.equals(var2)) {
            Files.writeString(var1.toPath(), var3, StandardCharsets.UTF_8);
         }
      }

      try {
         Field var5 = findField(plugin.getClass(), "portals");
         if (var5 != null) {
            var5.setAccessible(true);
            Object var6 = var5.get(plugin);
            if (var6 != null) {
               GuiSkin490.invoke(var6.getClass().getMethod("reload"), var6, new Object[0]);
            }
         }
      } catch (Throwable var4) {
         log("[195] Portal reload: " + root(var4));
      }
   }

   private static Field findField(Class<?> var0, String var1) {
      for (Class var2 = var0; var2 != null; var2 = var2.getSuperclass()) {
         try {
            return var2.getDeclaredField(var1);
         } catch (NoSuchFieldException var4) {
         }
      }

      return null;
   }

   private static void send(Object var0, String var1) {
      try {
         GuiSkin490.invoke(var0.getClass().getMethod("sendMessage", String.class), var0, new Object[]{var1});
      } catch (Throwable var3) {
      }
   }

   private static Object defaultValue(Class<?> var0) {
      if (var0 == void.class || !var0.isPrimitive()) {
         return null;
      } else if (var0 == boolean.class) {
         return false;
      } else if (var0 == byte.class) {
         return (byte)0;
      } else if (var0 == short.class) {
         return (short)0;
      } else if (var0 == int.class) {
         return 0;
      } else if (var0 == long.class) {
         return 0L;
      } else if (var0 == float.class) {
         return 0.0F;
      } else if (var0 == double.class) {
         return 0.0;
      } else {
         return var0 == char.class ? '\u0000' : null;
      }
   }

   private static void log(String var0) {
      try {
         Object var1 = GuiSkin490.invoke(plugin.getClass().getMethod("getLogger"), plugin, new Object[0]);
         if (var1 instanceof Logger) {
            ((Logger)var1).info(var0);
         } else {
            GuiSkin490.invoke(var1.getClass().getMethod("info", String.class), var1, new Object[]{var0});
         }
      } catch (Throwable var2) {
      }
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null && var1.getCause() != var1) {
         var1 = var1.getCause();
      }

      return String.valueOf(var1);
   }
}
