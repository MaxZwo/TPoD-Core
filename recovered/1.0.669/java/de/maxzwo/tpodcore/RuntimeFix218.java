package de.maxzwo.tpodcore;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public final class RuntimeFix218 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();
   private static int step = 0;
   private static int hold = 0;

   private RuntimeFix218() {
   }

   public static synchronized void start(Object var0) {
      if (var0 != null && plugin == null) {
         plugin = var0;

         try {
            RuntimeFix217.start(var0);
         } catch (Throwable var4) {
            log("delegate-217", var4);
         }

         try {
            patchHolograms();
         } catch (Throwable var3) {
            log("holograms", var3);
         }

         try {
            startAnimation();
         } catch (Throwable var2) {
            log("community-animation", var2);
         }

         info("[218] Community/Endertruhe -5px, *RECHTSKLICK*, Community-Typewriter stabilisiert; Handelschat-Doppelsound entfernt.");
      }
   }

   private static void patchHolograms() throws Exception {
      File var0 = (File)Reflect168.call(plugin, "getDataFolder");
      File var1 = new File(var0, "holograms.yml");
      if (var1.isFile()) {
         ArrayList var2 = new ArrayList<>(Files.readAllLines(var1.toPath(), StandardCharsets.UTF_8));
         patchSection(var2, "Community_Chest_name", "64.1875", Arrays.asList("&e&lCOMMUNITY KISTE", "&7&o*RECHTSKLICK*"));
         patchSection(var2, "Endertruhe", "64.0", Arrays.asList("&5&lEndertruhe", "&7&o*RECHTSKLICK*"));
         Files.write(var1.toPath(), var2, StandardCharsets.UTF_8);
         reloadHolograms();
      }
   }

   private static void patchSection(List<String> var0, String var1, String var2, List<String> var3) {
      int var4 = -1;
      int var5 = var0.size();

      for (int var6 = 0; var6 < var0.size(); var6++) {
         String var7 = (String)var0.get(var6);
         String var8 = var7.trim();
         if (!var7.startsWith(" ") && var8.equals(var1 + ":")) {
            var4 = var6;
            break;
         }
      }

      if (var4 >= 0) {
         for (int var11 = var4 + 1; var11 < var0.size(); var11++) {
            String var13 = (String)var0.get(var11);
            String var15 = var13.trim();
            if (!var13.startsWith(" ") && var15.endsWith(":")) {
               var5 = var11;
               break;
            }
         }

         int var12 = -1;
         int var14 = var5;

         for (int var16 = var4 + 1; var16 < var5; var16++) {
            String var9 = ((String)var0.get(var16)).trim();
            if (var9.startsWith("Loc:")) {
               String[] var10 = var9.substring(4).trim().split(";", -1);
               if (var10.length >= 4) {
                  var10[2] = var2;
                  var0.set(var16, "  Loc: " + String.join(";", var10));
               }
            }

            if (var9.equals("Lines:")) {
               var12 = var16;
               var14 = var16 + 1;

               while (var14 < var5 && ((String)var0.get(var14)).startsWith("  -")) {
                  var14++;
               }
               break;
            }
         }

         if (var12 >= 0) {
            for (int var17 = var14 - 1; var17 > var12; var17--) {
               var0.remove(var17);
            }

            int var18 = var12 + 1;

            for (String var20 : var3) {
               var0.add(var18++, "  - '" + var20.replace("'", "''") + "'");
            }
         }
      }
   }

   private static void reloadHolograms() {
      try {
         Field var0 = findField(plugin.getClass(), "holograms");
         if (var0 == null) {
            return;
         }

         var0.setAccessible(true);
         Object var1 = var0.get(plugin);
         if (var1 != null) {
            Reflect168.call(var1, "reload");
         }
      } catch (Throwable var2) {
      }
   }

   private static void startAnimation() throws Exception {
      scheduleTimer(2000000000L, 2000000000L, RuntimeFix218::tickAnimation);
   }

   private static void tickAnimation() {
      try {
         Object var0 = getHologramManager();
         if (var0 == null) {
            return;
         }

         Field var1 = findField(var0.getClass(), "spawned");
         if (var1 == null) {
            return;
         }

         var1.setAccessible(true);
         Object var2 = var1.get(var0);
         if (!(var2 instanceof Map)) {
            return;
         }

         Object var3 = ((Map)var2).get("Community_Chest_name");
         if (!(var3 instanceof List) || ((List)var3).isEmpty()) {
            return;
         }

         Object var4 = ((List)var3).get(0);
         String var5 = "COMMUNITY KISTE";
         if (hold > 0) {
            hold--;
            if (hold == 0) {
               step = 0;
            }
         } else {
            step++;
            if (step >= var5.length()) {
               step = var5.length();
               hold = 12;
            }
         }

         String var6 = var5.substring(0, Math.max(1, step));
         Object var7 = deserializeLegacy("&e&l" + var6);
         Reflect168.call(var4, "text", var7);
      } catch (Throwable var8) {
      }
   }

   private static Object deserializeLegacy(String var0) throws Exception {
      ClassLoader var1 = plugin.getClass().getClassLoader();
      Class var2 = Class.forName("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer", true, var1);
      Object var3 = Reflect168.callStatic(var2, "legacyAmpersand");
      return Reflect168.call(var3, "deserialize", var0);
   }

   private static Object getHologramManager() {
      try {
         Field var0 = findField(plugin.getClass(), "holograms");
         if (var0 == null) {
            return null;
         }

         var0.setAccessible(true);
         return var0.get(plugin);
      } catch (Throwable var1) {
         return null;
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

   private static void scheduleTimer(long var0, long var2, Runnable var4) throws Exception {
      SchedulerCompat.runTaskTimer(plugin, var4, var0, var2);
   }

   private static void info(String var0) {
      try {
         Object var1 = Reflect168.call(plugin, "getLogger");
         Reflect168.call(var1, "info", var0);
      } catch (Throwable var2) {
      }
   }

   private static void log(String var0, Throwable var1) {
      info("[218] " + var0 + ": " + var1.getClass().getSimpleName() + ": " + var1.getMessage());
   }
}
