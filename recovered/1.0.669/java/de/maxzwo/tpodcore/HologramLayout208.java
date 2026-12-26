package de.maxzwo.tpodcore;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.plugin.java.JavaPlugin;

public final class HologramLayout208 {
   private static final String HOLO_MARKER = "# tpod-layout-208-holograms";
   private static final String CONFIG_MARKER = "# tpod-layout-208-offsets";
   private static final Pattern SPAWN_PLOT = Pattern.compile("^(CBSMALL|CBBIG)_\\d+$", 2);
   private static final Pattern LOC = Pattern.compile("^(\\s*Loc:\\s*[^;]+;[^;]+;)(-?\\d+(?:\\.\\d+)?)(;.*)$");

   private HologramLayout208() {
   }

   public static void start(Object var0) {
      if (var0 instanceof JavaPlugin var1) {
         try {
            patchHolograms(var1);
            patchOffsets(var1);
            reloadHolograms(var1);
            startPlotPlayerCounter(var1);
            log(var1, "[208] Spawnplot-Hologramme weitere -2.5px, Plotwelten-Hologramme +5px aktiv.");
         } catch (Throwable var3) {
            log(var1, "[208] Hologramm-Patch fehlgeschlagen: " + root(var3));
         }
      }
   }

   private static void patchHolograms(JavaPlugin var0) throws Exception {
      File var1 = new File(var0.getDataFolder(), "holograms.yml");
      if (var1.isFile()) {
         String var2 = Files.readString(var1.toPath(), StandardCharsets.UTF_8);
         if (!var2.contains("# tpod-layout-208-holograms")) {
            ArrayList var3 = new ArrayList<>(List.of(var2.split("\\R", -1)));
            ArrayList var4 = new ArrayList(var3.size() + 12);
            String var5 = null;
            boolean var6 = false;

            for (String var8 : var3) {
               String var9 = var8;
               if (!var9.startsWith(" ") && var9.endsWith(":")) {
                  var5 = var9.substring(0, var9.length() - 1).trim();
                  var6 = false;
               }

               if (var5 != null && SPAWN_PLOT.matcher(var5).matches() && var9.trim().startsWith("Loc:")) {
                  var9 = shiftY(var9, 0.0);
               }

               if (("portal_citybuild_Klein".equals(var5) || "portal_citybuild_Groß".equals(var5)) && var9.trim().equals("Lines:")) {
                  var4.add(var9);
                  var4.add("  - '&7Plotwelten'");
                  var4.add("  - '&e&o0 Spieler'");
                  var6 = true;
               } else {
                  if (var6) {
                     if (var9.startsWith("  - ") || var9.trim().isEmpty()) {
                        continue;
                     }

                     var6 = false;
                  }

                  var4.add(var9);
               }
            }

            boolean var10 = false;

            for (String var12 : var4) {
               if (var12.trim().equals("portal_citybuild_Lobby:")) {
                  var10 = true;
                  break;
               }
            }

            if (!var10) {
               var4.add("portal_citybuild_Lobby:");
               var4.add("  Loc: Lobby;14.5;62;50.5");
               var4.add("  Lines:");
               var4.add("  - '&7Plotwelten'");
               var4.add("  - '&e&o0 Spieler'");
            }

            var4.add("# tpod-layout-208-holograms");
            Files.writeString(var1.toPath(), String.join(System.lineSeparator(), var4), StandardCharsets.UTF_8);
         }
      }
   }

   private static String shiftY(String var0, double var1) {
      Matcher var3 = LOC.matcher(var0);
      if (!var3.matches()) {
         return var0;
      }

      try {
         double var4 = Double.parseDouble(var3.group(2)) + var1;
         String var6 = String.format(Locale.ROOT, "%.4f", var4).replaceAll("0+$", "").replaceAll("\\.$", "");
         return var3.group(1) + var6 + var3.group(3);
      } catch (Throwable var7) {
         return var0;
      }
   }

   private static void patchOffsets(JavaPlugin var0) throws Exception {
      try {
         Object var1 = GuiSkin490.invoke(var0.getClass().getMethod("getConfig"), var0, new Object[0]);
         if (var1 != null) {
            Method var2 = var1.getClass().getMethod("set", String.class, Object.class);
            GuiSkin490.invoke(var2, var1, new Object[]{"holograms.y-offsets.portal_farmwelt_Groß", -0.25});
            GuiSkin490.invoke(var2, var1, new Object[]{"holograms.y-offsets.portal_farmwelt_Klein", -0.25});
            GuiSkin490.invoke(var2, var1, new Object[]{"holograms.y-offsets.portal_citybuild_Groß", 0.0});
            GuiSkin490.invoke(var2, var1, new Object[]{"holograms.y-offsets.portal_citybuild_Klein", 0.0});
         }
      } catch (Throwable var3) {
      }

      File var4 = new File(var0.getDataFolder(), "config.yml");
      if (var4.isFile()) {
         String var5 = Files.readString(var4.toPath(), StandardCharsets.UTF_8);
         if (!var5.contains("# tpod-layout-208-offsets")) {
            var5 = upsertOffset(var5, "portal_farmwelt_Groß", "-0.25");
            var5 = upsertOffset(var5, "portal_farmwelt_Klein", "-0.25");
            var5 = upsertOffset(var5, "portal_citybuild_Groß", "0.0");
            var5 = upsertOffset(var5, "portal_citybuild_Klein", "0.0");
            var5 = var5 + System.lineSeparator() + "# tpod-layout-208-offsets" + System.lineSeparator();
            Files.writeString(var4.toPath(), var5, StandardCharsets.UTF_8);
         }
      }
   }

   private static String upsertOffset(String var0, String var1, String var2) {
      String var3 = "(?m)^(\\s*" + Pattern.quote(var1) + ":\\s*)-?\\d+(?:\\.\\d+)?\\s*$";
      if (Pattern.compile(var3).matcher(var0).find()) {
         return var0.replaceAll(var3, "$1" + var2);
      }

      String var4 = "(?m)^(\\s*y-offsets:\\s*)$";
      Matcher var5 = Pattern.compile(var4).matcher(var0);
      if (!var5.find()) {
         return var0;
      }

      int var6 = var5.end();
      return var0.substring(0, var6) + System.lineSeparator() + "    " + var1 + ": " + var2 + var0.substring(var6);
   }

   private static void startPlotPlayerCounter(JavaPlugin var0) {
      try {
         Class var1 = Class.forName("org.bukkit.Bukkit", true, var0.getClass().getClassLoader());
         Object var2 = GuiSkin490.invoke(var1.getMethod("getScheduler"), null, new Object[0]);
         Runnable var3 = () -> updatePlotPlayerCounter(var0);

         for (Method var7 : var2.getClass().getMethods()) {
            if (var7.getName().equals("runTaskTimer") && var7.getParameterCount() == 4) {
               Class[] var8 = var7.getParameterTypes();
               if (var8[0].isInstance(var0) && var8[1].isInstance(var3)) {
                  Long var9 = var8[2] != long.class && var8[2] != Long.class ? Integer.valueOf(2).intValue() : Long.valueOf(2L);
                  Long var10 = var8[3] != long.class && var8[3] != Long.class ? Integer.valueOf(1).intValue() : Long.valueOf(1L);
                  GuiSkin490.invoke(var7, var2, new Object[]{var0, var3, var9, var10});
                  return;
               }
            }
         }
      } catch (Throwable var11) {
         log(var0, "[215] Plot-Spielerzaehler Scheduler: " + root(var11));
      }
   }

   private static void updatePlotPlayerCounter(JavaPlugin var0) {
      try {
         int var1 = worldPlayers(var0, "CBSMALL") + worldPlayers(var0, "CBBIG");
         Object var2 = fieldValue(var0, "holograms");
         if (var2 == null) {
            return;
         }

         if (!(fieldValue(var2, "spawned") instanceof Map var4)) {
            return;
         }

         String var5 = "§e§o" + var1 + " Spieler";
         updateSecondLine(var4.get("portal_citybuild_Klein"), var5);
         updateSecondLine(var4.get("portal_citybuild_Groß"), var5);
         updateSecondLine(var4.get("portal_citybuild_Lobby"), var5);
      } catch (Throwable var6) {
      }
   }

   private static int worldPlayers(JavaPlugin var0, String var1) {
      try {
         Class var2 = Class.forName("org.bukkit.Bukkit", true, var0.getClass().getClassLoader());
         Object var3 = GuiSkin490.invoke(var2.getMethod("getWorld", String.class), null, new Object[]{var1});
         if (var3 == null) {
            return 0;
         }

         if (GuiSkin490.invoke(var3.getClass().getMethod("getPlayers"), var3, new Object[0]) instanceof Collection var5) {
            return var5.size();
         }
      } catch (Throwable var6) {
      }

      return 0;
   }

   private static void updateSecondLine(Object var0, String var1) {
      if (var0 instanceof List var2 && var2.size() >= 2) {
         Object var3 = var2.get(1);
         if (var3 != null) {
            try {
               GuiSkin490.invoke(var3.getClass().getMethod("setText", String.class), var3, new Object[]{var1});
            } catch (Throwable var5) {
            }
         }
      }
   }

   private static Object fieldValue(Object var0, String var1) {
      if (var0 == null) {
         return null;
      }

      for (Class var2 = var0.getClass(); var2 != null; var2 = var2.getSuperclass()) {
         try {
            Field var3 = var2.getDeclaredField(var1);
            var3.setAccessible(true);
            return var3.get(var0);
         } catch (Throwable var4) {
         }
      }

      return null;
   }

   private static void reloadHolograms(JavaPlugin var0) {
      try {
         Object var1 = fieldValue(var0, "holograms");
         if (var1 != null) {
            GuiSkin490.invoke(var1.getClass().getMethod("reload"), var1, new Object[0]);
         }
      } catch (Throwable var2) {
         log(var0, "[208] Hologram reload: " + root(var2));
      }
   }

   private static void log(JavaPlugin var0, String var1) {
      try {
         var0.getLogger().info(var1);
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
