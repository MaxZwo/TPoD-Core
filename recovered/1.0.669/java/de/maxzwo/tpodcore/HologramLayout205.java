package de.maxzwo.tpodcore;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.plugin.java.JavaPlugin;

public final class HologramLayout205 {
   private static final String HOLO_MARKER = "# tpod-layout-205-holograms";
   private static final String CONFIG_MARKER = "# tpod-layout-205-offsets";
   private static final Pattern SPAWN_PLOT = Pattern.compile("^(CBSMALL|CBBIG)_\\d+$", 2);
   private static final Pattern LOC = Pattern.compile("^(\\s*Loc:\\s*[^;]+;[^;]+;)(-?\\d+(?:\\.\\d+)?)(;.*)$");

   private HologramLayout205() {
   }

   public static void start(Object var0) {
      if (var0 instanceof JavaPlugin var1) {
         try {
            patchHolograms(var1);
            patchOffsets(var1);
            reloadHolograms(var1);
            log(var1, "[205] Farmwelt-/Spawnplot-Hologramm-Layout angewendet.");
         } catch (Throwable var3) {
            log(var1, "[205] Hologramm-Patch fehlgeschlagen: " + root(var3));
         }
      }
   }

   private static void patchHolograms(JavaPlugin var0) throws Exception {
      File var1 = new File(var0.getDataFolder(), "holograms.yml");
      if (var1.isFile()) {
         String var2 = Files.readString(var1.toPath(), StandardCharsets.UTF_8);
         if (!var2.contains("# tpod-layout-205-holograms")) {
            ArrayList var3 = new ArrayList<>(List.of(var2.split("\\R", -1)));
            ArrayList var4 = new ArrayList(var3.size() + 24);
            String var5 = null;
            boolean var6 = false;

            for (int var7 = 0; var7 < var3.size(); var7++) {
               String var8 = (String)var3.get(var7);
               if (!var8.startsWith(" ") && var8.endsWith(":")) {
                  var5 = var8.substring(0, var8.length() - 1).trim();
                  var6 = false;
               }

               if (var5 != null && SPAWN_PLOT.matcher(var5).matches() && var8.trim().startsWith("Loc:")) {
                  var8 = shiftY(var8, -0.5);
               }

               if (("portal_farmwelt_Klein".equals(var5) || "portal_farmwelt_Groß".equals(var5)) && var8.trim().equals("Lines:")) {
                  var4.add(var8);
                  var4.add("  - '&7Farmwelten'");
                  var4.add("  - '&e&o%rtpsystem_players%'");
                  var4.add("  - ''");
                  var4.add("  - '&8[&b&l\ud83d\udec8&8] &7Farmwelt Reset in:'");
                  var4.add("  - '&b&o%rtpsystem_reset%'");
                  var6 = true;
               } else {
                  if (var6) {
                     if (var8.startsWith("  - ") || var8.trim().isEmpty()) {
                        continue;
                     }

                     var6 = false;
                  }

                  var4.add(var8);
               }
            }

            var4.add("# tpod-layout-205-holograms");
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
            GuiSkin490.invoke(var2, var1, new Object[]{"holograms.y-offsets.portal_farmwelt_Groß", -0.125});
            GuiSkin490.invoke(var2, var1, new Object[]{"holograms.y-offsets.portal_farmwelt_Klein", -0.125});
            GuiSkin490.invoke(var2, var1, new Object[]{"holograms.y-offsets.portal_farmwelt_Gro?", -0.125});
         }
      } catch (Throwable var3) {
      }

      File var4 = new File(var0.getDataFolder(), "config.yml");
      if (var4.isFile()) {
         String var5 = Files.readString(var4.toPath(), StandardCharsets.UTF_8);
         if (!var5.contains("# tpod-layout-205-offsets")) {
            var5 = var5.replaceAll("(?m)^(\\s*portal_farmwelt_Groß:\\s*)-?\\d+(?:\\.\\d+)?\\s*$", "$1-0.125")
               .replaceAll("(?m)^(\\s*portal_farmwelt_Klein:\\s*)-?\\d+(?:\\.\\d+)?\\s*$", "$1-0.125")
               .replaceAll("(?m)^(\\s*portal_farmwelt_Gro\\?:\\s*)-?\\d+(?:\\.\\d+)?\\s*$", "$1-0.125");
            var5 = var5 + System.lineSeparator() + "# tpod-layout-205-offsets" + System.lineSeparator();
            Files.writeString(var4.toPath(), var5, StandardCharsets.UTF_8);
         }
      }
   }

   private static void reloadHolograms(JavaPlugin var0) {
      try {
         Field var1 = null;

         for (Class var2 = var0.getClass(); var2 != null; var2 = var2.getSuperclass()) {
            try {
               var1 = var2.getDeclaredField("holograms");
               break;
            } catch (NoSuchFieldException var4) {
            }
         }

         if (var1 == null) {
            return;
         }

         var1.setAccessible(true);
         Object var6 = var1.get(var0);
         if (var6 != null) {
            GuiSkin490.invoke(var6.getClass().getMethod("reload"), var6, new Object[0]);
         }
      } catch (Throwable var5) {
         log(var0, "[205] Hologram reload: " + root(var5));
      }
   }

   private static void log(JavaPlugin var0, String var1) {
      try {
         Logger var2 = var0.getLogger();
         var2.info(var1);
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
