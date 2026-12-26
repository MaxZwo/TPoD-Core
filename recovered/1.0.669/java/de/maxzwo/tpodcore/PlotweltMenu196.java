package de.maxzwo.tpodcore;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.logging.Logger;

public final class PlotweltMenu196 {
   private static Object plugin;
   private static final Set<Object> OPEN_MENUS = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
   private static final String INFO_HEAD = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2JhZGMwNDhhN2NlNzhmN2RhZDcyYTA3ZGEyN2Q4NWMwOTE2ODgxZTU1MjJlZWVkMWUzZGFmMjE3YTM4YzFhIn19fQ==";
   private static final String PLOT_HEAD = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dHVyZS9jZjdjZGVlZmM2ZDM3ZmVjYWI2NzZjNTg0YmY2MjA4MzJhYWFjODUzNzVlOWZjYmZmMjczNzI0OTJkNjlmIn19fQ==";
   private static final String TITLE = "        §8Wähle eine Plotwelt...";

   private PlotweltMenu196() {
   }

   public static void start(Object var0) {
      plugin = var0;

      try {
         installCommand();
      } catch (Throwable var4) {
         log("[196] /plotwelt: " + root(var4));
      }

      try {
         installMenuProtection();
      } catch (Throwable var3) {
         log("[196] Menüschutz: " + root(var3));
      }

      try {
         patchPlotPortals();
      } catch (Throwable var2) {
         log("[196] Portale: " + root(var2));
      }

      log("[196] Plotwelt-Menü aktiv.");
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
               return "TPoD-PlotweltMenu196";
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

               log("[196] openMenu: " + root(var7));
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
      Object var6 = SafeProxy329.newProxyInstance(var0, new Class[]{var3}, (var0x, var1x, var2x) -> {
         if (var1x.getName().equals("toString")) {
            return "TPoD-PlotweltMenu196-Listener";
         } else if (var1x.getName().equals("hashCode")) {
            return System.identityHashCode(var0x);
         } else {
            return var1x.getName().equals("equals") ? var0x == (var2x == null ? null : var2x[0]) : defaultValue(var1x.getReturnType());
         }
      });
      Object var7 = SafeProxy329.newProxyInstance(var0, new Class[]{var4}, (var0x, var1x, var2x) -> {
         if (var1x.getName().equals("execute") && var2x != null && var2x.length >= 2) {
            protectEvent(var2x[1]);
            return null;
         } else if (var1x.getName().equals("toString")) {
            return "TPoD-PlotweltMenu196-Executor";
         } else if (var1x.getName().equals("hashCode")) {
            return System.identityHashCode(var0x);
         } else {
            return var1x.getName().equals("equals") ? var0x == (var2x == null ? null : var2x[0]) : defaultValue(var1x.getReturnType());
         }
      });
      ArrayList var8 = new ArrayList();
      var8.add(Class.forName("org.bukkit.event.inventory.InventoryClickEvent", true, var0));
      var8.add(Class.forName("org.bukkit.event.inventory.InventoryDragEvent", true, var0));

      try {
         var8.add(Class.forName("org.bukkit.event.inventory.InventoryCreativeEvent", true, var0));
      } catch (Throwable var16) {
      }

      for (String var12 : new String[]{"LOWEST", "NORMAL", "HIGH", "HIGHEST", "MONITOR"}) {
         Enum var13 = Enum.valueOf(var5.asSubclass(Enum.class), var12);

         for (Class var15 : var8) {
            registerEvent(var2, var15, var6, var13, var7);
         }
      }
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

         boolean var2 = false;

         try {
            Object var3 = GuiSkin490.invoke(var1.getClass().getMethod("getTopInventory"), var1, new Object[0]);
            var2 = var3 != null && OPEN_MENUS.contains(var3);
         } catch (Throwable var8) {
         }

         if (!var2) {
            String var10 = String.valueOf(GuiSkin490.invoke(var1.getClass().getMethod("getTitle"), var1, new Object[0]));
            var2 = isPlotTitle(var10);
         }

         if (!var2) {
            return;
         }

         try {
            GuiSkin490.invoke(var0.getClass().getMethod("setCancelled", boolean.class), var0, new Object[]{true});
         } catch (Throwable var7) {
         }

         try {
            ClassLoader var11 = plugin.getClass().getClassLoader();
            Class var4 = Class.forName("org.bukkit.event.Event$Result", true, var11);
            Enum var5 = Enum.valueOf(var4.asSubclass(Enum.class), "DENY");
            GuiSkin490.invoke(var0.getClass().getMethod("setResult", var4), var0, new Object[]{var5});
         } catch (Throwable var6) {
         }
      } catch (Throwable var9) {
      }
   }

   private static boolean isPlotTitle(String var0) {
      return var0 == null ? false : var0.contains("Wähle eine Plotwelt...");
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

      Object var15 = GuiSkin490.invoke(var6, null, new Object[]{null, 45, "        §8Wähle eine Plotwelt..."});
      OPEN_MENUS.add(var15);
      Method var16 = var4.getMethod("setItem", int.class, var5);
      Object var17 = item(
         "PLAYER_HEAD",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2JhZGMwNDhhN2NlNzhmN2RhZDcyYTA3ZGEyN2Q4NWMwOTE2ODgxZTU1MjJlZWVkMWUzZGFmMjE3YTM4YzFhIn19fQ==",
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
         ),
         false
      );
      Object var18 = item(
         "PLAYER_HEAD",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2JhZGMwNDhhN2NlNzhmN2RhZDcyYTA3ZGEyN2Q4NWMwOTE2ODgxZTU1MjJlZWVkMWUzZGFmMjE3YTM4YzFhIn19fQ==",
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
         ),
         false
      );
      Object var19 = item("GREEN_STAINED_GLASS_PANE", null, null, Collections.emptyList(), true);
      Object var12 = item(
         "PLAYER_HEAD",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dHVyZS9jZjdjZGVlZmM2ZDM3ZmVjYWI2NzZjNTg0YmY2MjA4MzJhYWFjODUzNzVlOWZjYmZmMjczNzI0OTJkNjlmIn19fQ==",
         null,
         Collections.emptyList(),
         true
      );
      Object var13 = item("PLAYER_HEAD", null, null, Collections.emptyList(), true);
      GuiSkin490.invoke(var16, var15, new Object[]{9, var17});
      GuiSkin490.invoke(var16, var15, new Object[]{10, var19});

      for (int var14 = 11; var14 <= 14; var14++) {
         GuiSkin490.invoke(var16, var15, new Object[]{var14, cloneStack(var12)});
      }

      for (int var20 = 18; var20 <= 26; var20++) {
         GuiSkin490.invoke(var16, var15, new Object[]{var20, cloneStack(var19)});
      }

      GuiSkin490.invoke(var16, var15, new Object[]{27, var18});
      GuiSkin490.invoke(var16, var15, new Object[]{28, cloneStack(var19)});

      for (int var21 = 29; var21 <= 32; var21++) {
         GuiSkin490.invoke(var16, var15, new Object[]{var21, cloneStack(var13)});
      }

      GuiSkin490.invoke(var0.getClass().getMethod("openInventory", var4), var0, new Object[]{var15});
   }

   private static Object cloneStack(Object var0) {
      if (var0 == null) {
         return null;
      }

      try {
         return GuiSkin490.invoke(var0.getClass().getMethod("clone"), var0, new Object[0]);
      } catch (Throwable var2) {
         return var0;
      }
   }

   private static Object item(String var0, String var1, String var2, List<String> var3, boolean var4) throws Exception {
      ClassLoader var5 = plugin.getClass().getClassLoader();
      Class var6 = Class.forName("org.bukkit.Material", true, var5);
      Class var7 = Class.forName("org.bukkit.inventory.ItemStack", true, var5);
      Enum var8 = Enum.valueOf(var6.asSubclass(Enum.class), var0);
      Object var9 = var7.getConstructor(var6).newInstance(var8);
      if (var1 != null && !var1.isEmpty()) {
         applyHeadValue(var9, var1);
      }

      Object var10 = GuiSkin490.invoke(var7.getMethod("getItemMeta"), var9, new Object[0]);
      if (var10 != null) {
         if (var2 != null) {
            try {
               GuiSkin490.invoke(var10.getClass().getMethod("setDisplayName", String.class), var10, new Object[]{var2});
            } catch (Throwable var16) {
            }

            try {
               setAdventureDisplayName(var10, var2, var5);
            } catch (Throwable var15) {
            }
         }

         if (var3 != null && !var3.isEmpty()) {
            try {
               GuiSkin490.invoke(var10.getClass().getMethod("setLore", List.class), var10, new Object[]{new ArrayList(var3)});
            } catch (Throwable var14) {
            }

            try {
               setAdventureLore(var10, var3, var5);
            } catch (Throwable var13) {
            }
         }

         try {
            GuiSkin490.invoke(var10.getClass().getMethod("setHideTooltip", boolean.class), var10, new Object[]{var4});
         } catch (Throwable var12) {
         }

         Class var11 = Class.forName("org.bukkit.inventory.meta.ItemMeta", true, var5);
         GuiSkin490.invoke(var7.getMethod("setItemMeta", var11), var9, new Object[]{var10});
      }

      return GuiSkin490.icon(var9, "de/maxzwo/tpodcore/PlotweltMenu196", -1);
   }

   private static Object legacyComponent(String var0, ClassLoader var1) throws Exception {
      Class var2 = Class.forName("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer", true, var1);
      Object var3 = GuiSkin490.invoke(var2.getMethod("legacySection"), null, new Object[0]);
      return GuiSkin490.invoke(var3.getClass().getMethod("deserialize", String.class), var3, new Object[]{var0});
   }

   private static void setAdventureDisplayName(Object var0, String var1, ClassLoader var2) throws Exception {
      Class var3 = Class.forName("net.kyori.adventure.text.Component", true, var2);
      Object var4 = legacyComponent(var1, var2);
      GuiSkin490.invoke(var0.getClass().getMethod("displayName", var3), var0, new Object[]{var4});
   }

   private static void setAdventureLore(Object var0, List<String> var1, ClassLoader var2) throws Exception {
      ArrayList var3 = new ArrayList();

      for (String var5 : var1) {
         var3.add(legacyComponent(var5, var2));
      }

      GuiSkin490.invoke(var0.getClass().getMethod("lore", List.class), var0, new Object[]{var3});
   }

   private static void applyHeadValue(Object var0, String var1) {
      try {
         String var2 = new String(Base64.getDecoder().decode(var1.trim()), StandardCharsets.UTF_8);
         int var3 = var2.indexOf("\"url\":\"");
         if (var3 < 0) {
            return;
         }

         var3 += 7;
         int var4 = var2.indexOf(34, var3);
         if (var4 < 0) {
            return;
         }

         String var5 = var2.substring(var3, var4);
         var5 = var5.replace("texttures.minecraft.net", "textures.minecraft.net");
         var5 = var5.replace("/textture/", "/texture/");
         var5 = var5.replace("http://textures.minecraft.net/", "https://textures.minecraft.net/");
         ClassLoader var6 = plugin.getClass().getClassLoader();
         Class var7 = Class.forName("org.bukkit.inventory.ItemStack", true, var6);
         Class var8 = Class.forName("org.bukkit.inventory.meta.ItemMeta", true, var6);
         Class var9 = Class.forName("org.bukkit.inventory.meta.SkullMeta", true, var6);
         Class var10 = Class.forName("org.bukkit.profile.PlayerProfile", true, var6);
         Class var11 = Class.forName("org.bukkit.profile.PlayerTextures", true, var6);
         Class var12 = Class.forName("org.bukkit.Bukkit", true, var6);
         Object var13 = GuiSkin490.invoke(var7.getMethod("getItemMeta"), var0, new Object[0]);
         if (var13 == null || !var9.isInstance(var13)) {
            return;
         }

         Object var14;
         try {
            var14 = GuiSkin490.invoke(var12.getMethod("createPlayerProfile", UUID.class, String.class), null, new Object[]{UUID.randomUUID(), "tpod_plot_head"});
         } catch (NoSuchMethodException var22) {
            var14 = GuiSkin490.invoke(var12.getMethod("createPlayerProfile", UUID.class), null, new Object[]{UUID.randomUUID()});
         }

         Object var15 = GuiSkin490.invoke(var10.getMethod("getTextures"), var14, new Object[0]);
         GuiSkin490.invoke(var11.getMethod("setSkin", URL.class), var15, new Object[]{new URL(var5)});
         GuiSkin490.invoke(var10.getMethod("setTextures", var11), var14, new Object[]{var15});
         boolean var16 = false;

         for (String var20 : new String[]{"setOwnerProfile", "setPlayerProfile"}) {
            try {
               GuiSkin490.invoke(var9.getMethod(var20, var10), var13, new Object[]{var14});
               var16 = true;
               break;
            } catch (NoSuchMethodException var23) {
            }
         }

         if (!var16) {
            return;
         }

         GuiSkin490.invoke(var7.getMethod("setItemMeta", var8), var0, new Object[]{var13});
      } catch (Throwable var24) {
         log("[196] HeadValue konnte nicht gesetzt werden: " + root(var24));
      }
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
         log("[196] Portal reload: " + root(var4));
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
