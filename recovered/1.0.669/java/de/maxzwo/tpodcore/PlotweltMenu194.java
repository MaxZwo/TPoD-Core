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

public final class PlotweltMenu194 {
   private static Object plugin;
   private static final String INFO_HEAD = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19";
   private static final String PLOT_HEAD = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2NmN2NkZWVmYzZkMzdmZWNhYjY3NmM1ODRiZjYyMDgzMmFhYWM4NTM3NWU5ZmNiZmYyNzM3MjQ5MmQ2OWYifX19";

   private PlotweltMenu194() {
   }

   public static void start(Object var0) {
      plugin = var0;

      try {
         installCommand();
      } catch (Throwable var3) {
         log("[194] /plotwelt konnte nicht registriert werden: " + root(var3));
      }

      try {
         patchPlotPortals();
      } catch (Throwable var2) {
         log("[194] Plotwelt-Portale konnten nicht umgestellt werden: " + root(var2));
      }

      log("[194] Plotwelt-Menü aktiv.");
   }

   private static void installCommand() throws Exception {
      Object var0 = GuiSkin490.invoke(plugin.getClass().getMethod("getCommand", String.class), plugin, new Object[]{"plotwelt"});
      if (var0 == null) {
         throw new IllegalStateException("plotwelt fehlt in plugin.yml");
      }

      ClassLoader var1 = plugin.getClass().getClassLoader();
      Class var2 = Class.forName("org.bukkit.command.CommandExecutor", true, var1);
      Object var3 = SafeProxy329.newProxyInstance(var1, new Class[]{var2}, (var1x, var2x, var3x) -> {
         String var4x = var2x.getName();
         if (!var4x.equals("onCommand")) {
            if (var4x.equals("toString")) {
               return "TPoD-PlotweltMenu194";
            } else if (var4x.equals("hashCode")) {
               return System.identityHashCode(var1x);
            } else {
               return var4x.equals("equals") ? var1x == (var3x == null ? null : var3x[0]) : defaultValue(var2x.getReturnType());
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

               log("[194] /plotwelt Fehler: " + root(var7));
            }

            return true;
         }
      });
      Method var4 = var0.getClass().getMethod("setExecutor", var2);
      GuiSkin490.invoke(var4, var0, new Object[]{var3});
   }

   private static void openMenu(Object var0) throws Exception {
      ClassLoader var1 = plugin.getClass().getClassLoader();
      Class var2 = Class.forName("org.bukkit.Bukkit", true, var1);
      Class var3 = Class.forName("org.bukkit.inventory.InventoryHolder", true, var1);
      Class var4 = Class.forName("org.bukkit.inventory.Inventory", true, var1);
      Class var5 = Class.forName("org.bukkit.inventory.ItemStack", true, var1);
      Class var6 = Class.forName("org.bukkit.Material", true, var1);
      Method var7 = null;

      for (Method var11 : var2.getMethods()) {
         if (var11.getName().equals("createInventory") && var11.getParameterCount() == 3) {
            Class[] var12 = var11.getParameterTypes();
            if (var12[0] == var3 && var12[1] == int.class && var12[2] == String.class) {
               var7 = var11;
               break;
            }
         }
      }

      if (var7 == null) {
         throw new NoSuchMethodException("Bukkit.createInventory(InventoryHolder,int,String)");
      }

      Object var15 = GuiSkin490.invoke(var7, null, new Object[]{null, 45, "       §8Wähle eine Plotwelt..."});
      Method var16 = var4.getMethod("setItem", int.class, var5);
      Object var17 = item(
         "PLAYER_HEAD",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19",
         "§aKleine Plotwelten",
         Arrays.asList(
            "§8• §fGröße der Grundstücke:",
            "§8  ▸ §e§o30x30 Blöcke",
            "§8• §fPreis pro Grundstück:",
            "§8  ▸ §e§o25.000 ⛂",
            "§8• §fPreis pro Merge:",
            "§8  ▸ §e§o5.000 ⛂",
            "§8• §fPreis pro Unmerge:",
            "§8  ▸ §a§o0 ⛂",
            "§8• §fMerge Limit:",
            "§8  ▸ §a§o30 Plots"
         )
      );
      Object var18 = item(
         "PLAYER_HEAD",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19",
         "§eGroße Plotwelten",
         Arrays.asList(
            "§8• §fGröße der Grundstücke:",
            "§8  ▸ §e§o60x60 Blöcke",
            "§8• §fPreis pro Grundstück:",
            "§8  ▸ §e§o100.000 ⛂",
            "§8• §fPreis pro Merge:",
            "§8  ▸ §e§o20.000 ⛂",
            "§8• §fPreis pro Unmerge:",
            "§8  ▸ §a§o0 ⛂",
            "§8• §fMerge Limit:",
            "§8  ▸ §a§o30 Plots"
         )
      );
      Object var19 = item("GREEN_STAINED_GLASS_PANE", null, "§8", Collections.emptyList());
      GuiSkin490.invoke(var16, var15, new Object[]{9, var17});
      GuiSkin490.invoke(var16, var15, new Object[]{10, var19});

      for (int var13 = 18; var13 <= 26; var13++) {
         GuiSkin490.invoke(var16, var15, new Object[]{var13, var19});
      }

      GuiSkin490.invoke(var16, var15, new Object[]{27, var18});
      GuiSkin490.invoke(var16, var15, new Object[]{28, var19});

      for (int var20 = 11; var20 <= 14; var20++) {
         Object var14 = item(
            "PLAYER_HEAD",
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2NmN2NkZWVmYzZkMzdmZWNhYjY3NmM1ODRiZjYyMDgzMmFhYWM4NTM3NWU5ZmNiZmYyNzM3MjQ5MmQ2OWYifX19",
            "§8",
            Collections.emptyList()
         );
         GuiSkin490.invoke(var16, var15, new Object[]{var20, var14});
      }

      GuiSkin490.invoke(var0.getClass().getMethod("openInventory", var4), var0, new Object[]{var15});
   }

   private static Object item(String var0, String var1, String var2, List<String> var3) throws Exception {
      ClassLoader var4 = plugin.getClass().getClassLoader();
      Class var5 = Class.forName("org.bukkit.Material", true, var4);
      Class var6 = Class.forName("org.bukkit.inventory.ItemStack", true, var4);
      Enum var7 = Enum.valueOf(var5.asSubclass(Enum.class), var0);
      Object var8 = var6.getConstructor(var5).newInstance(var7);
      if (var1 != null) {
         try {
            HeadValueCompat.apply(var8, var1);
         } catch (Throwable var13) {
         }
      }

      Object var9 = GuiSkin490.invoke(var6.getMethod("getItemMeta"), var8, new Object[0]);
      if (var9 != null) {
         if (var2 != null) {
            try {
               GuiSkin490.invoke(var9.getClass().getMethod("setDisplayName", String.class), var9, new Object[]{var2});
            } catch (Throwable var12) {
            }
         }

         if (var3 != null) {
            try {
               GuiSkin490.invoke(var9.getClass().getMethod("setLore", List.class), var9, new Object[]{var3});
            } catch (Throwable var11) {
            }
         }

         Class var10 = Class.forName("org.bukkit.inventory.meta.ItemMeta", true, var4);
         GuiSkin490.invoke(var6.getMethod("setItemMeta", var10), var8, new Object[]{var9});
      }

      return GuiSkin490.icon(var8, "de/maxzwo/tpodcore/PlotweltMenu194", -1);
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
         log("[194] portals.yml wurde geändert, Reload folgt spätestens beim nächsten Neustart: " + root(var4));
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
         if (var1 instanceof Logger var2) {
            var2.info(var0);
         } else {
            GuiSkin490.invoke(var1.getClass().getMethod("info", String.class), var1, new Object[]{var0});
         }
      } catch (Throwable var3) {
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
