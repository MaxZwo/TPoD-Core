package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

public final class RankCommands {
   static Object plugin;
   static final Map<UUID, UUID> sessions = new HashMap<>();

   static Class<?> box(Class<?> var0) {
      return Primitive540.box(var0);
   }

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      if (var0 == null) {
         throw new NullPointerException(var1);
      }

      for (Method var6 : var0.getClass().getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length) {
            boolean var7 = true;

            for (int var8 = 0; var8 < var2.length; var8++) {
               if (var2[var8] != null && !box(var6.getParameterTypes()[var8]).isAssignableFrom(var2[var8].getClass())) {
                  var7 = false;
               }
            }

            if (var7) {
               Method var11 = var6;
               if (!Modifier.isPublic(var6.getDeclaringClass().getModifiers())) {
                  Method var9 = publicMethod(var0.getClass(), var6);
                  if (var9 != null) {
                     var11 = var9;
                  }
               }

               return GuiSkin490.invoke(var11, var0, var2);
            }
         }
      }

      throw new NoSuchMethodException(var0.getClass() + "." + var1);
   }

   static Method publicMethod(Class<?> var0, Method var1) {
      for (Class var5 : var0.getInterfaces()) {
         try {
            Method var6 = var5.getMethod(var1.getName(), var1.getParameterTypes());
            if (Modifier.isPublic(var6.getDeclaringClass().getModifiers())) {
               return var6;
            }
         } catch (NoSuchMethodException var8) {
         }

         Method var11 = publicMethod(var5, var1);
         if (var11 != null) {
            return var11;
         }
      }

      Class var9 = var0.getSuperclass();
      if (var9 != null) {
         try {
            Method var10 = var9.getMethod(var1.getName(), var1.getParameterTypes());
            if (Modifier.isPublic(var10.getDeclaringClass().getModifiers())) {
               return var10;
            }
         } catch (NoSuchMethodException var7) {
         }

         return publicMethod(var9, var1);
      } else {
         return null;
      }
   }

   static Object stat(String var0, String var1, Object... var2) throws Exception {
      for (Method var6 : Class.forName(var0).getMethods()) {
         if (Modifier.isStatic(var6.getModifiers()) && var6.getName().equals(var1) && var6.getParameterCount() == var2.length) {
            boolean var7 = true;

            for (int var8 = 0; var8 < var2.length; var8++) {
               if (var2[var8] != null && !box(var6.getParameterTypes()[var8]).isAssignableFrom(var2[var8].getClass())) {
                  var7 = false;
               }
            }

            if (var7) {
               return GuiSkin490.invoke(var6, null, var2);
            }
         }
      }

      throw new NoSuchMethodException(var0 + "." + var1);
   }

   static Object lp() throws Exception {
      return stat("net.luckperms.api.LuckPermsProvider", "get");
   }

   static Object user(Object var0) throws Exception {
      return call(call(lp(), "getUserManager"), "getUser", call(var0, "getUniqueId"));
   }

   static String group(Object var0) throws Exception {
      Object var1 = user(var0);
      return var1 == null ? "default" : String.valueOf(call(var1, "getPrimaryGroup"));
   }

   static Object lpGroup(String var0) throws Exception {
      return call(call(lp(), "getGroupManager"), "getGroup", var0);
   }

   static String translate(String var0) {
      if (var0 == null) {
         return "";
      }

      var0 = var0.replace("&s", hex("6340A3")).replace("&h", hex("85D344")).replace("§s", hex("6340A3")).replace("§h", hex("85D344"));
      return var0.replace('&', '§');
   }

   static String hex(String var0) {
      StringBuilder var1 = new StringBuilder("§x");

      for (char var5 : var0.toCharArray()) {
         var1.append('§').append(var5);
      }

      return var1.toString();
   }

   static String display(String var0) {
      if (var0.equalsIgnoreCase("default") || var0.equalsIgnoreCase("spieler")) {
         return "Spieler";
      } else if (var0.equalsIgnoreCase("jrsupporter")) {
         return "JrSupporter";
      } else if (var0.equalsIgnoreCase("youtuber")) {
         return "YouTuber";
      } else if (var0.equalsIgnoreCase("inhaber")) {
         return "Inhaber";
      } else {
         return var0.length() == 0 ? var0 : Character.toUpperCase(var0.charAt(0)) + var0.substring(1);
      }
   }

   static String rankText(String var0) {
      if (FriendChat482.isPlayerRank(var0)) {
         return "§9Spieler";
      }

      if (var0.equalsIgnoreCase("streamer")) {
         return hex("6340A3") + "Streamer";
      }

      if (var0.equalsIgnoreCase("builder")) {
         return hex("85D344") + "Builder";
      }

      try {
         Object var1 = lpGroup(var0);
         if (var1 != null) {
            Object var2 = call(var1, "getCachedData");
            Object var3 = call(var2, "getMetaData");
            String var4 = (String)call(var3, "getPrefix");
            if (var4 != null && !var4.isEmpty()) {
               String var5 = translate(var4).replaceAll("§[k-oK-O]", "");
               if (var5.contains("§")) {
                  return var5;
               }
            }
         }
      } catch (Exception var6) {
      }

      if (var0.equalsIgnoreCase("streamer")) {
         return hex("6340A3") + "Streamer";
      } else if (var0.equalsIgnoreCase("builder")) {
         return hex("85D344") + "Builder";
      } else {
         return var0.equalsIgnoreCase("inhaber") ? "§3Inhaber" : "§7" + display(var0);
      }
   }

   static String nameColor(String var0) {
      return RankColor446.color(var0);
   }

   static boolean protectedRank(String var0) {
      if (var0 == null) {
         return false;
      }

      String var1 = var0.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
      if (!var1.contains("inhaber") && !var1.contains("owner")) {
         try {
            Object var2 = lpGroup(var0);
            if (var2 != null) {
               Object var3 = call(call(var2, "getCachedData"), "getMetaData");
               Object var4 = call(var3, "getPrefix");
               if (var4 != null) {
                  String var5 = String.valueOf(var4).replaceAll("(?i)[&§][0-9a-fk-or]", "").replaceAll("(?i)&#[0-9a-f]{6}", "").toLowerCase(Locale.ROOT);
                  if (var5.contains("inhaber") || var5.contains("owner")) {
                     return true;
                  }
               }
            }
         } catch (Exception var6) {
         }

         return false;
      } else {
         return true;
      }
   }

   static void msg(Object var0, String var1) {
      try {
         call(var0, "sendMessage", var1);
      } catch (Exception var3) {
      }
   }

   static boolean allowed(Object var0) {
      try {
         return Boolean.TRUE.equals(call(var0, "hasPermission", "tpodcore.adminrang"))
            || Boolean.TRUE.equals(call(var0, "isOp"))
            || group(var0).equalsIgnoreCase("admin")
            || group(var0).equalsIgnoreCase("inhaber");
      } catch (Exception var2) {
         return false;
      }
   }

   static Object player(String var0) throws Exception {
      return stat("org.bukkit.Bukkit", "getPlayerExact", var0);
   }

   static Object component(String var0) throws Exception {
      var0 = Pack550.bullets(var0);
      return stat("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer", "legacySection") == null
         ? null
         : call(stat("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer", "legacySection"), "deserialize", var0);
   }

   static int weight(Object var0) {
      try {
         Object var1 = call(var0, "getWeight");
         return Boolean.TRUE.equals(call(var1, "isPresent")) ? (Integer)call(var1, "getAsInt") : 0;
      } catch (Exception var2) {
         return 0;
      }
   }

   static List<String> groups() throws Exception {
      ArrayList var0 = new ArrayList((Collection)call(call(lp(), "getGroupManager"), "getLoadedGroups"));
      var0.sort((var0x, var1x) -> Integer.compare(weight(var0x), weight(var1x)));
      ArrayList var1 = new ArrayList();

      for (Object var3 : var0) {
         String var4 = String.valueOf(call(var3, "getName"));
         if (!protectedRank(var4)) {
            var1.add(var4);
         }
      }

      return var1;
   }

   static Object dialogButton(String var0, String var1, String var2) throws Exception {
      Object var3 = stat("net.kyori.adventure.text.event.ClickEvent", "runCommand", var2);
      Object var4 = stat("io.papermc.paper.registry.data.dialog.action.DialogAction", "staticAction", var3);
      return stat("io.papermc.paper.registry.data.dialog.ActionButton", "create", component(var0), component(var1), 150, var4);
   }

   static void show(Object var0, String var1) throws Exception {
      RankDialog453.show(var0, var1);
   }

   static void apply(Object var0, String[] var1) throws Exception {
      if (!RankRestrictions451.blockApply(var0, var1)) {
         if (!allowed(var0)) {
            msg(var0, "§cKeine Berechtigung!");
         } else if (var1.length != 2) {
            msg(var0, "§cBitte den Rang über /adminrank auswählen.");
         } else {
            UUID var2 = (UUID)call(var0, "getUniqueId");

            UUID var3;
            try {
               var3 = UUID.fromString(var1[0]);
            } catch (Exception var19) {
               return;
            }

            if (!var3.equals(sessions.get(var2))) {
               msg(var0, "§cBitte zuerst /adminrank öffnen.");
            } else {
               String var4 = var1[1];
               if (protectedRank(var4)) {
                  msg(var0, "§cDer §3Inhaber-Rang§c ist geschützt!");
               } else if (!groups().contains(var4)) {
                  msg(var0, "§cUngültiger Rang!");
               } else {
                  Object var5 = stat("org.bukkit.Bukkit", "getPlayer", var3);
                  if (var5 == null) {
                     msg(var0, "§cSpieler nicht online!");
                  } else {
                     Object var6 = user(var5);
                     if (var6 == null) {
                        msg(var0, "§cLuckPerms-Nutzer nicht geladen!");
                     } else {
                        Object var7 = call(var6, "data");
                        String var8 = group(var5);
                        if (protectedRank(var8)) {
                           msg(var0, "§cDer §3Inhaber-Rang§c darf nicht verändert werden!");
                        } else if (!protectedRank(var4) && !protectedRank(var8)) {
                           for (Object var10 : new ArrayList((Collection)call(var7, "toCollection"))) {
                              if (Class.forName("net.luckperms.api.node.types.InheritanceNode").isInstance(var10)) {
                                 String var11 = String.valueOf(call(var10, "getGroupName"));
                                 if (lpGroup(var11) != null) {
                                    call(var7, "remove", var10);
                                 }
                              }
                           }

                           Object var20 = stat("net.luckperms.api.node.types.InheritanceNode", "builder", var4);
                           call(var7, "add", call(var20, "build"));

                           try {
                              call(var6, "setPrimaryGroup", var4);
                           } catch (NoSuchMethodException var18) {
                           }

                           call(call(lp(), "getUserManager"), "saveUser", var6);
                           sessions.remove(var2);
                           msg(var0, "§8► §fDu hast den §eRang §fvon " + nameColor(var4) + call(var5, "getName") + " §fauf " + rankText(var4) + " §fgeändert!");
                           msg(var5, "§8► §fDein §eRang §fwurde auf " + rankText(var4) + " §fgeändert!");

                           try {
                              Object var21 = call(var5, "getLocation");
                              Enum var24 = Enum.valueOf((Class<Enum>)Class.forName("org.bukkit.Sound"), "BLOCK_BEACON_POWER_SELECT");
                              call(var5, "playSound", var21, var24, 1.0F, 1.0F);
                           } catch (Exception var17) {
                              try {
                                 call(var5, "playSound", call(var5, "getLocation"), "minecraft:block.beacon.power_select", 1.0F, 1.0F);
                              } catch (Exception var16) {
                              }
                           }

                           try {
                              Enum var22 = Enum.valueOf((Class<Enum>)Class.forName("org.bukkit.Particle"), "HAPPY_VILLAGER");
                              Object var25 = call(var5, "getWorld");
                              Object var12 = call(var5, "getLocation");
                              RankParticles455.spawn(var25, "spawnParticle", new Object[]{var22, var12, 35, 0.5, 1.0, 0.5, 0.05});
                           } catch (Exception var15) {
                           }

                           try {
                              Enum var23 = Enum.valueOf((Class<Enum>)Class.forName("org.bukkit.Sound"), "BLOCK_BEACON_POWER_SELECT");
                              call(var0, "playSound", call(var0, "getLocation"), var23, 1.0F, 1.0F);
                           } catch (Exception var14) {
                              try {
                                 call(var0, "playSound", call(var0, "getLocation"), "minecraft:block.beacon.power_select", 1.0F, 1.0F);
                              } catch (Exception var13) {
                              }
                           }
                        } else {
                           msg(var0, "§cDer §3Inhaber-Rang§c ist geschützt!");
                        }
                     }
                  }
               }
            }
         }
      }
   }

   static Object proxy(Class<?> var0, Function<Object[], Object> var1) {
      return ProxyGuard497.create(RankCommands.class.getClassLoader(), new Class[]{var0}, (var1x, var2, var3) -> {
         if (var2.getDeclaringClass() == Object.class) {
            return var2.getName().equals("toString") ? "TPoD-Ranks" : null;
         } else {
            return var1.apply(var3);
         }
      });
   }

   public static void install(Object var0) {
      RankDialog453.install(var0);
   }
}
