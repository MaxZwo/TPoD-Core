package de.maxzwo.tpodcore;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class HologramLayout211 {
   private static final String MARKER = "# tpod-layout-211-lobby-plot-relative";
   private static final String COMMUNITY = "COMMUNITY KISTE";
   private static volatile boolean communityAnimationStarted;
   private static int communityIndex;
   private static int animationTick;

   private HologramLayout211() {
   }

   public static void start(Object var0) {
      try {
         HologramLayout208.start(var0);
      } catch (Throwable var3) {
      }

      try {
         patchLobbyPlotHeight(var0);
         restoreCommunityInfoTitle(var0);
         reloadHolograms(var0);
         startCommunityAnimation(var0);
         log(var0, "[229] COMMUNITY KISTE (*RECHTSKLICK*) stabile Buchstaben-Animation aktiv.");
      } catch (Throwable var2) {
         log(var0, "[222] Hologramm-Patch fehlgeschlagen: " + root(var2));
      }
   }

   private static void patchLobbyPlotHeight(Object var0) throws Exception {
      Method var1 = var0.getClass().getMethod("getDataFolder");
      File var2 = (File)GuiSkin490.invoke(var1, var0, new Object[0]);
      File var3 = new File(var2, "holograms.yml");
      if (var3.isFile()) {
         ArrayList var4 = new ArrayList<>(Files.readAllLines(var3.toPath(), StandardCharsets.UTF_8));
         String var5 = null;
         boolean var6 = false;

         for (int var7 = 0; var7 < var4.size(); var7++) {
            String var8 = (String)var4.get(var7);
            String var9 = var8.trim();
            if (!var8.startsWith(" ") && var9.endsWith(":")) {
               var5 = var9.substring(0, var9.length() - 1);
            }

            if ("portal_citybuild_Lobby".equals(var5) && var9.startsWith("Loc:")) {
               String var10 = var8.substring(0, var8.indexOf(76));
               String var11 = var9.substring(4).trim();
               String[] var12 = var11.split(";", -1);
               if (var12.length >= 4) {
                  var12[2] = "63.62";
                  var4.set(var7, var10 + "Loc: " + String.join(";", var12));
                  var6 = true;
               }
            }
         }

         boolean var13 = false;

         for (String var16 : var4) {
            if (var16.trim().equals("portal_citybuild_Lobby:")) {
               var13 = true;
               break;
            }
         }

         if (!var13) {
            var4.add("portal_citybuild_Lobby:");
            var4.add("  Loc: Lobby;14.5;63.62;50.5");
            var4.add("  Lines:");
            var4.add("  - '&7Plotwelten'");
            var4.add("  - '&e&o0 Spieler'");
            var6 = true;
         }

         boolean var15 = false;

         for (String var18 : var4) {
            if (var18.equals("# tpod-layout-211-lobby-plot-relative")) {
               var15 = true;
               break;
            }
         }

         if (!var15) {
            var4.add("# tpod-layout-211-lobby-plot-relative");
            var6 = true;
         }

         if (var6) {
            Files.write(var3.toPath(), var4, StandardCharsets.UTF_8);
         }
      }
   }

   private static void restoreCommunityInfoTitle(Object var0) throws Exception {
      File var1 = (File)GuiSkin490.invoke(var0.getClass().getMethod("getDataFolder"), var0, new Object[0]);
      File var2 = new File(var1, "holograms.yml");
      if (var2.isFile()) {
         ArrayList var3 = new ArrayList<>(Files.readAllLines(var2.toPath(), StandardCharsets.UTF_8));
         String var4 = null;
         boolean var5 = false;
         boolean var6 = false;

         for (int var7 = 0; var7 < var3.size(); var7++) {
            String var8 = (String)var3.get(var7);
            String var9 = var8.trim();
            if (!var8.startsWith(" ") && var9.endsWith(":")) {
               var4 = var9.substring(0, var9.length() - 1);
               var5 = false;
            } else if ("Community_Chest".equals(var4)) {
               if (var9.equals("Lines:")) {
                  var5 = true;
               } else if (var5 && var9.startsWith("-")) {
                  String var10 = "  - '&eCommunity Kiste'";
                  if (!var8.equals(var10)) {
                     var3.set(var7, var10);
                     var6 = true;
                  }
                  break;
               }
            }
         }

         if (var6) {
            Files.write(var2.toPath(), var3, StandardCharsets.UTF_8);
         }
      }
   }

   private static void startCommunityAnimation(Object var0) {
      if (!communityAnimationStarted) {
         communityAnimationStarted = true;
         Runnable var1 = () -> {
            try {
               Runnable var1x = () -> {
                  try {
                     animateCommunity(var0);
                  } catch (Throwable var2x) {
                  }
               };
               SchedulerCompat.runTaskTimer(var0, var1x, 1L, 1L);
            } catch (Throwable var2) {
               communityAnimationStarted = false;
               log(var0, "[229] COMMUNITY KISTE Animation konnte nicht gestartet werden: " + root(var2));
            }
         };

         try {
            SchedulerCompat.runTaskLater(var0, var1, 60L);
         } catch (Throwable var3) {
            communityAnimationStarted = false;
            log(var0, "[229] COMMUNITY KISTE Installer konnte nicht gestartet werden: " + root(var3));
         }
      }
   }

   private static void animateCommunity(Object var0) throws Exception {
      Field var1 = findField(var0.getClass(), "holograms");
      if (var1 != null) {
         var1.setAccessible(true);
         Object var2 = var1.get(var0);
         if (var2 != null) {
            Field var3 = findField(var2.getClass(), "spawned");
            if (var3 != null) {
               var3.setAccessible(true);
               if (var3.get(var2) instanceof Map var5) {
                  if (var5.get("Community_Chest_name") instanceof List var7 && !var7.isEmpty()) {
                     Object var8 = var7.get(0);
                     if (var8 != null) {
                        if (animationTick++ >= 5) {
                           animationTick = 0;
                           communityIndex = nextLetterIndex(communityIndex);
                        }

                        setDisplayText(var8, animatedLegacyTitle(communityIndex));
                     }
                  }
               }
            }
         }
      }
   }

   private static String animatedLegacyTitle(int var0) {
      StringBuilder var1 = new StringBuilder();

      for (int var2 = 0; var2 < "COMMUNITY KISTE".length(); var2++) {
         char var3 = "COMMUNITY KISTE".charAt(var2);
         if (var3 == ' ') {
            var1.append(' ');
         } else if (var2 == var0) {
            var1.append('§').append('6').append('§').append('l').append(var3);
         } else {
            var1.append('§').append('e').append('§').append('l').append(var3);
         }
      }

      return var1.toString();
   }

   private static int nextLetterIndex(int var0) {
      int var1 = var0 + 1;

      while (var1 < "COMMUNITY KISTE".length() && "COMMUNITY KISTE".charAt(var1) == ' ') {
         var1++;
      }

      if (var1 >= "COMMUNITY KISTE".length()) {
         var1 = 0;
      }

      while ("COMMUNITY KISTE".charAt(var1) == ' ') {
         var1++;
      }

      return var1;
   }

   private static void setDisplayText(Object var0, String var1) throws Exception {
      try {
         Method var7 = var0.getClass().getMethod("setText", String.class);
         GuiSkin490.invoke(var7, var0, new Object[]{var1});
      } catch (NoSuchMethodException var6) {
         Class var2 = Class.forName("net.kyori.adventure.text.Component");
         Class var3 = Class.forName("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer");
         Object var4 = GuiSkin490.invoke(var3.getMethod("legacySection"), null, new Object[0]);
         Object var5 = GuiSkin490.invoke(var4.getClass().getMethod("deserialize", String.class), var4, new Object[]{var1});
         GuiSkin490.invoke(var0.getClass().getMethod("text", var2), var0, new Object[]{var5});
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

   private static void reloadHolograms(Object var0) {
      try {
         Field var1 = findField(var0.getClass(), "holograms");
         if (var1 == null) {
            return;
         }

         var1.setAccessible(true);
         Object var2 = var1.get(var0);
         if (var2 == null) {
            return;
         }

         GuiSkin490.invoke(var2.getClass().getMethod("reload"), var2, new Object[0]);
      } catch (Throwable var3) {
      }
   }

   private static void log(Object var0, String var1) {
      try {
         Object var2 = GuiSkin490.invoke(var0.getClass().getMethod("getLogger"), var0, new Object[0]);
         GuiSkin490.invoke(var2.getClass().getMethod("info", String.class), var2, new Object[]{var1});
      } catch (Throwable var3) {
      }
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null) {
         var1 = var1.getCause();
      }

      String var2 = var1.getMessage();
      return var1.getClass().getSimpleName() + (var2 == null ? "" : ": " + var2);
   }
}
