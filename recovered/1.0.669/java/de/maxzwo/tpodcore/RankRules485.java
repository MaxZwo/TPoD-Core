package de.maxzwo.tpodcore;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public final class RankRules485 {
   private static Object plugin;

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void install(Object var0) {
      plugin = var0;

      try {
         Throwable var1 = null;
         Object var2 = null;

         try {
            label162: {
               InputStream var3 = RankRules485.class.getResourceAsStream("/rank-benefits.yml");

               try {
                  if (var3 != null) {
                     Object var4 = RankCommands.stat(
                        "org.bukkit.configuration.file.YamlConfiguration", "loadConfiguration", new InputStreamReader(var3, StandardCharsets.UTF_8)
                     );
                     Object var5 = RankCommands.call(var0, "getConfig");
                     Map var6 = (Map)RankCommands.call(var4, "getValues", true);
                     boolean var7 = false;

                     for (Entry var8 : var6.entrySet()) {
                        String var10 = var8.getKey().toString();
                        if (!Boolean.TRUE.equals(RankCommands.call(var4, "isConfigurationSection", var10))) {
                           String var11 = "rank-benefits." + var10;
                           if (!Boolean.TRUE.equals(RankCommands.call(var5, "isSet", var11))) {
                              RankCommands.call(var5, "set", var11, var8.getValue());
                              var7 = true;
                           }
                        }
                     }

                     if (var7) {
                        RankCommands.call(var0, "saveConfig");
                     }
                     break label162;
                  }
               } finally {
                  if (var3 != null) {
                     var3.close();
                  }
               }

               return;
            }
         } catch (Throwable var21) {
            if (var1 == null) {
               var1 = var21;
            } else if (var1 != var21) {
               var1.addSuppressed(var21);
            }

            throw var1;
         }
      } catch (ClassNotFoundException | NoSuchMethodException var22) {
      } catch (Exception var23) {
         PlayerSystems479.error(var23);
      }

      guards(var0);
   }

   private static void guards(Object var0) {
      for (String var1 : List.of("sign", "skull", "fly")) {
         try {
            Object var3 = RankCommands.call(var0, "getCommand", var1);
            if (var3 != null) {
               Object var4 = RankCommands.call(var3, "getExecutor");
               if (var4 != null) {
                  RankCommands.call(
                     var3,
                     "setExecutor",
                     PlayerSystems479.proxy(
                        "org.bukkit.command.CommandExecutor",
                        (var2, var3x, var4x) -> {
                           if (!var3x.getName().equals("onCommand")) {
                              return PlayerSystems479.objectMethod(var2, var3x, var4x);
                           } else {
                              String[] var5x = (String[])var4x[3];
                              String var6 = var1.equals("sign") && var5x.length > 0 && var5x[0].equalsIgnoreCase("flower") ? "sign flower" : var1;
                              int var7 = minimum(var6, var6.equals("sign flower") ? 8 : 0);
                              if (PlayerSystems479.rank(var4x[0]) < var7) {
                                 PlayerSystems479.msg(
                                    var4x[0],
                                    "&cDu benötigst mindestens den Rang " + arrow(var7) + RankCommands.display(PlayerSystems479.RANKS.get(var7)) + "&c."
                                 );
                                 Sounds485.play(var4x[0], "cancel");
                                 return true;
                              } else {
                                 return RankCommands.call(var4, "onCommand", var4x);
                              }
                           }
                        }
                     )
                  );
               }
            }
         } catch (Exception var5) {
            PlayerSystems479.error(var5);
         }
      }
   }

   public static Object value(String var0, Object var1) {
      try {
         if (plugin != null) {
            return RankCommands.call(RankCommands.call(plugin, "getConfig"), "get", "rank-benefits." + var0, var1);
         }
      } catch (Exception var2) {
      }

      return var1;
   }

   public static String text(String var0, String var1) {
      return String.valueOf(value(var0, var1));
   }

   public static int number(String var0, int var1) {
      return value(var0, var1) instanceof Number var3 ? var3.intValue() : var1;
   }

   public static int minimum(String var0, int var1) {
      if (Boolean.TRUE.equals(value("commands." + var0 + ".prepared-only", false))) {
         return var1;
      }

      String var10000;
      label79: {
         label78: {
            label77: {
               label83: {
                  String var3 = var0;
                  switch (var0.hashCode()) {
                     case -1872024995:
                        if (var3.equals("playersit")) {
                           break label83;
                        }
                        break;
                     case -1684993539:
                        if (var3.equals("nachtsicht")) {
                           break label83;
                        }
                        break;
                     case -934535283:
                        if (var3.equals("repair")) {
                           break label78;
                        }
                        break;
                     case 3787:
                        if (var3.equals("wb")) {
                           break label78;
                        }
                        break;
                     case 101491:
                        if (var3.equals("fly")) {
                           break label77;
                        }
                        break;
                     case 103067:
                        if (var3.equals("hat")) {
                           break label77;
                        }
                        break;
                     case 113886:
                        if (var3.equals("sit")) {
                           break label77;
                        }
                        break;
                     case 3138974:
                        if (var3.equals("feed")) {
                           break label78;
                        }
                        break;
                     case 3175821:
                        if (var3.equals("glow")) {
                           break label78;
                        }
                        break;
                     case 3530173:
                        if (var3.equals("sign")) {
                           break label77;
                        }
                        break;
                     case 92975308:
                        if (var3.equals("anvil")) {
                           break label78;
                        }
                        break;
                     case 109508445:
                        if (var3.equals("skull")) {
                           break label77;
                        }
                        break;
                     case 249386820:
                        if (var3.equals("stonecutter")) {
                           break label78;
                        }
                        break;
                     case 1364760889:
                        if (var3.equals("enderchest")) {
                           break label78;
                        }
                        break;
                     case 1996309039:
                        if (var3.equals("smithingtable")) {
                           break label78;
                        }
                  }

                  if (var1 >= 0 && var1 < PlayerSystems479.RANKS.size()) {
                     var10000 = PlayerSystems479.RANKS.get(var1);
                     break label79;
                  }

                  var10000 = "spieler";
                  break label79;
               }

               var10000 = "platin";
               break label79;
            }

            var10000 = "legend";
            break label79;
         }

         var10000 = "hero";
      }

      String var2 = var10000;
      String var4 = text("commands." + var0 + ".minimum-rank", var2);
      int var5 = PlayerSystems479.RANKS.indexOf(PlayerSystems479.normalize(var4));
      return var5 < 0 ? var1 : var5;
   }

   public static String arrow(int var0) {
      String var1 = switch (var0) {
         case 0 -> "§9";
         case 1 -> "§d";
         case 2 -> "§a";
         case 3 -> "§b";
         case 4 -> "§5";
         case 5 -> "§4";
         case 6 -> "§2";
         case 7 -> "§6";
         case 8, 9 -> "§e";
         case 10, 11 -> "§5";
         case 12 -> "§4";
         default -> "§c";
         case 14 -> "§3";
      };
      return text("ranks." + PlayerSystems479.RANKS.get(Math.max(0, Math.min(var0, 14))) + ".command-color", var1).replace('&', '§');
   }

   public static int friendLimit(Object var0) {
      int var1 = PlayerSystems479.rank(var0);
      int[] var2 = new int[]{25, 50, 100, 150, 200, 200, 250, 300, 300, 300, 300, 300, -1, -1, -1};
      return number("ranks." + PlayerSystems479.group(var0) + ".max-friends", var2[Math.min(var1, 14)]);
   }

   public static long cooldownSeconds(String var0, Object var1) {
      String var2 = PlayerSystems479.group(var1);
      int var3 = PlayerSystems479.rank(var1);
      int var4 = var0.equals("sign")
         ? (var3 >= 12 ? 0 : (var3 == 2 ? 1800 : 900))
         : (var0.equals("skull") ? (var3 >= 12 ? 0 : (var3 == 2 ? 1800 : 1200)) : (var0.equals("repair") ? (var3 >= 12 ? 0 : 900) : 0));
      return Math.max(0, number("commands." + var0 + ".cooldowns." + var2, var4));
   }

   public static int auctionSlots(Object var0) {
      int[] var1 = new int[]{5, 8, 10, 20, 25, 25, 30, 35, 35, 35, 35, 35, 50, 50, 50};
      return Math.max(0, number("ranks." + PlayerSystems479.group(var0) + ".auction-slots", var1[Math.min(14, PlayerSystems479.rank(var0))]));
   }

   public static long signCooldown(Object var0, Object var1) {
      return cooldownSeconds("sign", var1);
   }

   public static long headCooldownMillis(Object var0, Object var1, String var2) {
      return cooldownSeconds("skull", var1) * 1000L;
   }

   public static String hover(String var0, Object var1) {
      int var2 = minimum(var0, CommandBook481.fallbackMinimum(var0));
      StringBuilder var3 = new StringBuilder("\n&7Ab Rang » " + arrow(var2) + RankCommands.display(PlayerSystems479.RANKS.get(Math.min(14, var2))));
      if (Set.of("sign", "skull", "repair").contains(var0)) {
         long var4 = cooldownSeconds(var0, var1);
         var3.append("\n&7Cooldown » &e").append(var4 == 0L ? "Keiner" : (var4 % 60L == 0L ? var4 / 60L + " Minuten" : var4 + " Sekunden"));
      }

      String var6 = text("commands." + var0 + ".worlds", "");
      if (!var6.isEmpty()) {
         var3.append("\n&7Welten » &e").append(var6);
      }

      return var3.toString();
   }
}
