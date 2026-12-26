package de.maxzwo.tpodcore;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Map.Entry;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Runtime501 {
   private static Object plugin;
   private static boolean installed;

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return Ui501.call(var0, var1, var2);
   }

   static Object stat(String var0, String var1, Object... var2) throws Exception {
      return Ui501.stat(var0, var1, var2);
   }

   public static void install(Object var0) {
      if (!installed) {
         plugin = var0;
         Ui501.plugin = var0;

         try {
            defaults();
            repairHeads();
            Settings503.install(var0);
            Feed505.install(var0);
            CommandCatalog507.install(var0);

            for (String var6 : List.of("help", "list", "feed", "config", "bug")) {
               Object var3 = call(var0, "getCommand", var6);
               if (var3 != null) {
                  call(
                     var3,
                     "setExecutor",
                     PlayerSystems479.proxy(
                        "org.bukkit.command.CommandExecutor",
                        (var1x, var2, var3x) -> var2.getName().equals("onCommand")
                           ? command(var3x[0], var6, (String[])var3x[3])
                           : PlayerSystems479.objectMethod(var1x, var2, var3x)
                     )
                  );
               }
            }

            Object var7 = call(var0, "getCommand", "profil");
            Object var8 = call(var7, "getExecutor");
            call(
               var7,
               "setExecutor",
               PlayerSystems479.proxy(
                  "org.bukkit.command.CommandExecutor",
                  (var1x, var2, var3x) -> {
                     if (!var2.getName().equals("onCommand")) {
                        return PlayerSystems479.objectMethod(var1x, var2, var3x);
                     }

                     String[] var4x = (String[])var3x[3];
                     if (!Class.forName("org.bukkit.entity.Player").isInstance(var3x[0])
                        || var4x.length != 0 && (var4x.length != 1 || !var4x[0].equalsIgnoreCase(String.valueOf(call(var3x[0], "getName"))))) {
                        return call(var8, "onCommand", var3x);
                     }

                     SelfProfile501.open(var3x[0]);
                     return true;
                  }
               )
            );
            SelfProfile501.install();
            PlayerSystems479.event("org.bukkit.event.player.PlayerCommandPreprocessEvent", var0x -> {
               try {
                  if (Boolean.TRUE.equals(call(var0x, "isCancelled"))) {
                     return;
                  }

                  String[] var2;
                  String var10000;
                  label59: {
                     label58: {
                        label57: {
                           label56: {
                              String var1x = String.valueOf(call(var0x, "getMessage")).substring(1);
                              var2 = var1x.split("\\s+");
                              String var3x = var2[0].toLowerCase(Locale.ROOT);
                              String var5x = var3x;
                              switch (var3x.hashCode()) {
                                 case -1354792126:
                                    if (var5x.equals("config")) {
                                       break label57;
                                    }
                                    break;
                                 case 97908:
                                    if (var5x.equals("bug")) {
                                       break label56;
                                    }
                                    break;
                                 case 3035263:
                                    if (var5x.equals("bugs")) {
                                       break label56;
                                    }
                                    break;
                                 case 3138974:
                                    if (var5x.equals("feed")) {
                                       var10000 = "feed";
                                       break label59;
                                    }
                                    break;
                                 case 3198785:
                                    if (var5x.equals("help")) {
                                       break label58;
                                    }
                                    break;
                                 case 3322014:
                                    if (var5x.equals("list")) {
                                       var10000 = "list";
                                       break label59;
                                    }
                                    break;
                                 case 94844447:
                                    if (var5x.equals("tpod_removed_conif")) {
                                       break label57;
                                    }
                                    break;
                                 case 99281290:
                                    if (var5x.equals("hilfe")) {
                                       break label58;
                                    }
                                    break;
                                 case 1434631203:
                                    if (var5x.equals("settings")) {
                                       break label57;
                                    }
                              }

                              var10000 = null;
                              break label59;
                           }

                           var10000 = "bug";
                           break label59;
                        }

                        var10000 = "config";
                        break label59;
                     }

                     var10000 = "help";
                  }

                  String var4x = var10000;
                  if (var4x != null) {
                     call(var0x, "setCancelled", true);
                     command(call(var0x, "getPlayer"), var4x, Arrays.copyOfRange(var2, 1, var2.length));
                  }
               } catch (Exception var6x) {
                  PlayerSystems479.error(var6x);
               }
            });
            Moderation511.install(var0);
            Systems517.install(var0);
            installed = true;
         } catch (Exception var5) {
            Exception var1 = var5;

            try {
               ((Logger)call(var0, "getLogger")).log(Level.WARNING, "TPoD Menü-Update konnte nicht initialisiert werden", var1);
            } catch (Exception var4) {
            }
         }
      }
   }

   public static boolean command(Object var0, String var1, String[] var2) {
      try {
         if (!Class.forName("org.bukkit.entity.Player").isInstance(var0)) {
            PlayerSystems479.msg(var0, "&cDieser Befehl ist nur im Spiel verfügbar.");
            return true;
         }

         String var3 = var1;
         switch (var1.hashCode()) {
            case -1354792126:
               if (var3.equals("config")) {
                  Dialogs501.settings(var0);
                  return true;
               }
               break;
            case 97908:
               if (var3.equals("bug")) {
                  Dialogs501.bug(var0);
                  return true;
               }
               break;
            case 3138974:
               if (var3.equals("feed")) {
                  feed(var0);
                  return true;
               }
               break;
            case 3198785:
               if (var3.equals("help")) {
                  HelpBook501.open(var0);
                  return true;
               }
               break;
            case 3322014:
               if (var3.equals("list")) {
                  list(var0);
                  return true;
               }
         }

         return false;
      } catch (Exception var4) {
         PlayerSystems479.error(var4);
         PlayerSystems479.msg(var0, "&cDiese Aktion konnte nicht ausgeführt werden.");
         return true;
      }
   }

   public static void feed(Object var0) throws Exception {
      Feed505.feed(var0);
   }

   public static void list(Object var0) throws Exception {
      Object var1 = call(var0, "getWorld");
      int var2 = 0;
      Collection var3 = (Collection)Staff523.filter(stat("org.bukkit.Bukkit", "getOnlinePlayers"), var0);

      for (Object var4 : var3) {
         if (var1.equals(call(var4, "getWorld"))) {
            var2++;
         }
      }

      String var6 = ProfileInfo472.render(ProfileInfo472.currentWorld(String.valueOf(call(var1, "getName"))));
      PlayerSystems479.msg(var0, "&8» " + var6 + "&7: &e&o" + var2 + " Spieler\n &8► &fGlobal online: &e&o" + var3.size() + " Spieler");
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static void defaults() throws Exception {
      Throwable var0 = null;
      Object var1 = null;

      try {
         InputStream var2 = Runtime501.class.getResourceAsStream("/features501-defaults.yml");

         try {
            if (var2 != null) {
               Object var3 = stat("org.bukkit.configuration.file.YamlConfiguration", "loadConfiguration", new InputStreamReader(var2, StandardCharsets.UTF_8));
               Object var4 = call(plugin, "getConfig");
               boolean var5 = false;

               for (Entry var6 : ((Map)call(var3, "getValues", true)).entrySet()) {
                  String var8 = var6.getKey().toString();
                  if (!Boolean.TRUE.equals(call(var3, "isConfigurationSection", var8)) && !Boolean.TRUE.equals(call(var4, "isSet", var8))) {
                     call(var4, "set", var8, var6.getValue());
                     var5 = true;
                  }
               }

               if (var5) {
                  call(plugin, "saveConfig");
               }

               return;
            }
         } finally {
            if (var2 != null) {
               var2.close();
            }
         }
      } catch (Throwable var14) {
         if (var0 == null) {
            var0 = var14;
         } else if (var0 != var14) {
            var0.addSuppressed(var14);
         }

         throw var0;
      }
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static void repairHeads() throws Exception {
      Properties var0 = new Properties();
      Properties var1 = new Properties();
      Throwable var2 = null;
      Object var3 = null;

      try {
         InputStream var4 = Runtime501.class.getResourceAsStream("/chat-heads501.properties");

         try {
            if (var4 != null) {
               var0.load(var4);
            }
         } finally {
            if (var4 != null) {
               var4.close();
            }
         }
      } catch (Throwable var27) {
         if (var2 == null) {
            var2 = var27;
         } else if (var2 != var27) {
            var2.addSuppressed(var27);
         }

         throw var2;
      }

      var2 = null;
      var3 = null;

      try {
         InputStream var32 = Runtime501.class.getResourceAsStream("/chat-heads-bad501.properties");

         try {
            if (var32 != null) {
               var1.load(var32);
            }
         } finally {
            if (var32 != null) {
               var32.close();
            }
         }
      } catch (Throwable var25) {
         if (var2 == null) {
            var2 = var25;
         } else if (var2 != var25) {
            var2.addSuppressed(var25);
         }

         throw var2;
      }

      Object var29 = call(plugin, "getConfig");
      var3 = false;

      for (String var33 : var0.stringPropertyNames()) {
         String var6 = "befehle-regeln.chatcolors.items." + var33 + ".head-value";
         String var7 = String.valueOf(call(var29, "get", var6, ""));
         if (var7.isBlank() || var7.equals(var1.getProperty(var33)) || Ui501.textureUrl(var7).isEmpty()) {
            call(var29, "set", var6, var0.getProperty(var33));
            var3 = true;
         }
      }

      if (var3) {
         call(plugin, "saveConfig");
      }
   }
}
