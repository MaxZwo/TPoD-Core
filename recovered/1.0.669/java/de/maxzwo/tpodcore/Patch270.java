package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CopyOnWriteArrayList;

public final class Patch270 {
   private static volatile Object plugin;
   private static final List<Object> KEEP = new CopyOnWriteArrayList<>();
   private static volatile boolean registered;
   private static volatile boolean pvpWrapped;
   private static final Map<String, String> HEADS = new LinkedHashMap<>();

   private Patch270() {
   }

   private static void putHead(String var0, String var1) {
      String var2 = "{\"textures\":{\"SKIN\":{\"url\":\"http://textures.minecraft.net/texture/" + var1 + "\"}}}";
      HEADS.put(var0, Base64.getEncoder().encodeToString(var2.getBytes(StandardCharsets.UTF_8)));
   }

   public static synchronized void start(Object var0) {
      plugin = var0;

      try {
         applyHeadValues();
      } catch (Throwable var7) {
         log("ChatColors-HeadValues konnten nicht gesetzt werden", var7);
      }

      try {
         ensureWikiAutoMessage();
      } catch (Throwable var6) {
         log("Wiki-AutoMessage konnte nicht gesetzt werden", var6);
      }

      try {
         registerRuntimeHooks();
      } catch (Throwable var5) {
         log("Runtime-Hooks konnten nicht registriert werden", var5);
      }

      try {
         startPaneSanitizerTask();
      } catch (Throwable var4) {
         log("Glasscheiben-Task konnte nicht gestartet werden", var4);
      }

      try {
         wrapPvpJoinCommand();
      } catch (Throwable var3) {
         log("PvP-Join-Guard konnte nicht gebunden werden", var3);
      }

      try {
         hideAllOpenPaneTooltips();
      } catch (Throwable var2) {
      }
   }

   private static void applyHeadValues() throws Exception {
      Object var0 = call(plugin, "getConfig");

      for (Entry var2 : HEADS.entrySet()) {
         String var3 = (String)var2.getKey();
         String var4 = (String)var2.getValue();
         call(var0, "set", "befehle-regeln.chatcolors.items." + var3 + ".head-value", var4);
         call(var0, "set", "befehle-regeln.chatcolors.items." + var3 + ".texture-url", null);
      }

      call(plugin, "saveConfig");
   }

   private static void ensureWikiAutoMessage() throws Exception {
      Object var0 = call(plugin, "getConfig");
      String var1 = "befehle-regeln.automessages.messages";
      Object var2 = call(var0, "getStringList", var1);
      ArrayList var3 = new ArrayList();
      if (var2 instanceof Collection) {
         for (Object var5 : (Collection)var2) {
            var3.add(String.valueOf(var5));
         }
      }

      String var7 = "&b✎ &8| &fDu brauchst Hilfe? Antworten findest du in unserer &bWiki &8» &b/wiki";
      var3.removeIf(var0x -> var0x != null && var0x.contains("Du brauchst Hilfe? Antworten findest du in unserer"));
      var3.add(var7);
      call(var0, "set", var1, var3);
      call(plugin, "saveConfig");

      try {
         schedule(40L, () -> {
            try {
               Object var2x = call(plugin, "getConfig");
               ArrayList var3x = new ArrayList((Collection)call(var2x, "getStringList", var1));
               boolean var4 = false;

               for (String var6x : var3x) {
                  if (var7.equals(var6x)) {
                     var4 = true;
                     break;
                  }
               }

               if (!var4) {
                  var3x.add(var7);
                  call(var2x, "set", var1, var3x);
                  call(plugin, "saveConfig");
               }
            } catch (Throwable var7x) {
            }
         });
      } catch (Throwable var6) {
      }
   }

   private static void startPaneSanitizerTask() throws Exception {
      Class var0 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
      Object var1 = callStatic(var0, "getScheduler");
      Runnable var2 = () -> hideAllOpenPaneTooltips();
      KEEP.add(var2);
      call(var1, "runTaskTimer", plugin, var2, 1L, 10L);
   }

   private static synchronized void registerRuntimeHooks() throws Exception {
      if (!registered) {
         registerEvent("org.bukkit.event.inventory.InventoryOpenEvent", "MONITOR", false, var0 -> {
            try {
               hideInventory(call(var0, "getInventory"));
            } catch (Throwable var2) {
            }
         });
         registerEvent("org.bukkit.event.inventory.InventoryClickEvent", "MONITOR", false, var0 -> {
            try {
               hideInventory(call(call(var0, "getView"), "getTopInventory"));
            } catch (Throwable var2) {
            }
         });
         registerEvent("org.bukkit.event.inventory.InventoryDragEvent", "MONITOR", false, var0 -> {
            try {
               hideInventory(call(call(var0, "getView"), "getTopInventory"));
            } catch (Throwable var2) {
            }
         });
         registerEvent("org.bukkit.event.player.PlayerCommandPreprocessEvent", "LOWEST", false, Patch270::handleGamemodeShortcut);
         registerEvent("org.bukkit.event.player.PlayerCommandPreprocessEvent", "HIGHEST", false, Patch270::handlePvpJoinGuard);
         registerEvent("org.bukkit.event.player.PlayerQuitEvent", "LOWEST", false, Patch270::handleQuitBeforeAfkCleanup);
         registered = true;
      }
   }

   private static void registerEvent(String var0, String var1, boolean var2, Patch270.EventBody var3) throws Exception {
      ClassLoader var4 = plugin.getClass().getClassLoader();
      Class var5 = Class.forName(var0, true, var4);
      Class var6 = Class.forName("org.bukkit.event.Listener", true, var4);
      Class var7 = Class.forName("org.bukkit.plugin.EventExecutor", true, var4);
      Class var8 = Class.forName("org.bukkit.event.EventPriority", true, var4);
      Object var9 = SafeProxy329.newProxyInstance(var6.getClassLoader(), new Class[]{var6}, (var0x, var1x, var2x) -> {
         if (var1x.getDeclaringClass() == Object.class) {
            if ("equals".equals(var1x.getName())) {
               return var2x != null && var2x.length == 1 && var0x == var2x[0];
            }

            if ("hashCode".equals(var1x.getName())) {
               return System.identityHashCode(var0x);
            }

            if ("toString".equals(var1x.getName())) {
               return "TPoD-Core RuntimeListener276@" + Integer.toHexString(System.identityHashCode(var0x));
            }
         }

         return null;
      });
      Object var10 = SafeProxy329.newProxyInstance(var7.getClassLoader(), new Class[]{var7}, (var2x, var3x, var4x) -> {
         if ("execute".equals(var3x.getName()) && var4x != null && var4x.length >= 2) {
            try {
               var3.run(var4x[1]);
            } catch (Throwable var6x) {
               log("Event-Patch Fehler: " + var0, var6x);
            }
         }

         return null;
      });
      KEEP.add(var9);
      KEEP.add(var10);
      Enum var11 = Enum.valueOf(var8.asSubclass(Enum.class), var1);
      Object var12 = call(call(plugin, "getServer"), "getPluginManager");
      Method var13 = null;

      for (Method var17 : var12.getClass().getMethods()) {
         if (var17.getName().equals("registerEvent") && var17.getParameterCount() == 6) {
            var13 = var17;
            break;
         }
      }

      if (var13 == null) {
         throw new NoSuchMethodException("registerEvent");
      }

      GuiSkin490.invoke(var13, var12, new Object[]{var5, var9, var11, var10, plugin, var2});
   }

   private static void handlePvpJoinGuard(Object var0) throws Exception {
      String var1 = String.valueOf(call(var0, "getMessage")).trim();
      String var2 = var1.split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
      if (var2.equals("/tpodcorepvpjoin") || var2.equals("/minecraft:tpodcorepvpjoin")) {
         Object var3 = call(var0, "getPlayer");
         Object var4 = call(var3, "getWorld");
         String var5 = var4 == null ? "" : String.valueOf(call(var4, "getName"));
         if ("PVP".equalsIgnoreCase(var5)) {
            call(var0, "setCancelled", true);
            call(var3, "sendMessage", "§cDu bist bereits auf diesem PvP Server!");
         }
      }
   }

   private static void handleQuitBeforeAfkCleanup(Object var0) throws Exception {
      Object var1 = call(var0, "getPlayer");
      if (var1 != null) {
         Object var2 = call(var1, "getWorld");
         String var3 = var2 == null ? "" : String.valueOf(call(var2, "getName"));
         String var4 = "afk";

         try {
            Object var5 = call(plugin, "getConfig");
            Object var6 = call(var5, "getString", "afk.world", "afk");
            if (var6 != null) {
               var4 = String.valueOf(var6);
            }
         } catch (Throwable var18) {
         }

         if (var4.equalsIgnoreCase(var3)) {
            Object var19 = getField(plugin, "befehleRegeln");
            if (var19 != null) {
               Object var20 = call(var1, "getUniqueId");
               Map var7 = asMap(getField(var19, "afkReturn"));
               Object var8 = var7 == null ? null : var7.get(var20);
               if (var8 != null) {
                  try {
                     call(var1, "setInvulnerable", false);
                  } catch (Throwable var17) {
                  }

                  try {
                     call(var1, "setHealthScaled", false);
                  } catch (Throwable var16) {
                  }

                  try {
                     Map var9 = asMap(getField(var19, "afkReturnFood"));
                     Object var10 = var9 == null ? null : var9.get(var20);
                     if (var10 instanceof Number) {
                        call(var1, "setFoodLevel", ((Number)var10).intValue());
                     }
                  } catch (Throwable var15) {
                  }

                  try {
                     Map var21 = asMap(getField(var19, "afkReturnHealth"));
                     Object var22 = var21 == null ? null : var21.get(var20);
                     if (var22 instanceof Number) {
                        double var11 = ((Number)call(var1, "getMaxHealth")).doubleValue();
                        call(var1, "setHealth", Math.min(((Number)var22).doubleValue(), var11));
                     }
                  } catch (Throwable var14) {
                  }

                  try {
                     call(var1, "teleport", var8);
                  } catch (Throwable var13) {
                     log("AFK-Rueckkehr beim Quit fehlgeschlagen", var13);
                  }

                  cleanupAfkPatchState(var20);
               }
            }
         }
      }
   }

   private static Map<Object, Object> asMap(Object var0) {
      return var0 instanceof Map ? (Map)var0 : null;
   }

   private static Object getField(Object var0, String var1) {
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

   private static void cleanupAfkPatchState(Object var0) {
      try {
         Class var1 = Class.forName("de.maxzwo.tpodcore.AFKPatch", true, plugin.getClass().getClassLoader());

         for (String var5 : new String[]{
            "GRACE_UNTIL",
            "AFK_ANCHOR",
            "EXIT_PENDING",
            "MOVE_ATTEMPTS",
            "MOVE_WINDOW_START",
            "SAVED_LEVEL",
            "SAVED_EXP",
            "SAVED_TOTAL",
            "REWARD_LEVELS",
            "LAST_REWARD"
         }) {
            try {
               Field var6 = var1.getDeclaredField(var5);
               var6.setAccessible(true);
               Object var7 = var6.get(null);
               if (var7 instanceof Map) {
                  ((Map)var7).remove(var0);
               } else if (var7 instanceof Set) {
                  ((Set)var7).remove(var0);
               }
            } catch (Throwable var9) {
            }
         }
      } catch (Throwable var10) {
      }

      try {
         Class var11 = Class.forName("de.maxzwo.tpodcore.Patch269", true, plugin.getClass().getClassLoader());
         Field var12 = var11.getDeclaredField("AFK_SINCE");
         var12.setAccessible(true);
         Object var13 = var12.get(null);
         if (var13 instanceof Map) {
            ((Map)var13).remove(var0);
         }
      } catch (Throwable var8) {
      }
   }

   private static void refreshChatColorHeads(Object var0) {
      try {
         if (var0 == null) {
            return;
         }

         Object var1 = call(var0, "getOpenInventory");
         if (var1 == null) {
            return;
         }

         Object var2 = call(var1, "getTopInventory");
         if (var2 == null) {
            return;
         }

         Object var3 = null;

         try {
            var3 = call(var2, "getHolder");
         } catch (Throwable var25) {
         }

         boolean var4 = var3 != null && var3.getClass().getName().endsWith("ChatColorMenuHolder");
         if (!var4) {
            try {
               Object var5 = call(var1, "getTitle");
               String var6 = var5 == null ? "" : String.valueOf(var5).toLowerCase(Locale.ROOT);
               var4 = var6.contains("chat") && (var6.contains("color") || var6.contains("farbe"));
            } catch (Throwable var26) {
            }
         }

         if (!var4) {
            return;
         }

         Object var28 = call(plugin, "getConfig");
         String[] var29 = new String[]{
            "black",
            "dark_blue",
            "dark_green",
            "dark_aqua",
            "dark_red",
            "dark_purple",
            "gold",
            "gray",
            "dark_gray",
            "blue",
            "green",
            "aqua",
            "red",
            "light_purple",
            "yellow",
            "white",
            "l",
            "m",
            "n",
            "o",
            "r",
            "g",
            "h",
            "i",
            "j",
            "p",
            "q"
         };
         ClassLoader var7 = plugin.getClass().getClassLoader();
         Class var8 = Class.forName("de.maxzwo.befehleregeln.util.HeadUtil", true, var7);

         for (String var12 : var29) {
            String var13 = "befehle-regeln.chatcolors.items." + var12;
            String var14 = HEADS.get(var12);
            if (var14 == null || var14.isBlank()) {
               Object var15 = call(var28, "getString", var13 + ".head-value", "");
               var14 = var15 == null ? "" : String.valueOf(var15);
            }

            if (!var14.isBlank()) {
               int var30 = ((Number)call(var28, "getInt", var13 + ".slot", -1)).intValue();
               if (var30 >= 0 && var30 < ((Number)call(var2, "getSize")).intValue()) {
                  Object var16 = call(var2, "getItem", var30);
                  Object var17 = callStatic(var8, "createHeadFromTextureUrl", var14);
                  if (var17 != null) {
                     if (var16 != null) {
                        try {
                           Object var18 = call(var16, "getItemMeta");
                           Object var19 = call(var17, "getItemMeta");
                           if (var18 != null && var19 != null) {
                              try {
                                 Object var20 = call(var18, "getDisplayName");
                                 if (var20 != null) {
                                    call(var19, "setDisplayName", var20);
                                 }
                              } catch (Throwable var23) {
                              }

                              try {
                                 Object var31 = call(var18, "getLore");
                                 if (var31 != null) {
                                    call(var19, "setLore", var31);
                                 }
                              } catch (Throwable var22) {
                              }

                              try {
                                 call(var17, "setItemMeta", var19);
                              } catch (Throwable var21) {
                              }
                           }
                        } catch (Throwable var24) {
                        }
                     }

                     call(var2, "setItem", var30, var17);
                  }
               }
            }
         }
      } catch (Throwable var27) {
         log("ChatColors-Koepfe konnten nicht direkt aktualisiert werden", var27);
      }
   }

   private static String decodeTextureUrl(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim();
         if (!var1.startsWith("http://") && !var1.startsWith("https://")) {
            try {
               String var2 = new String(Base64.getDecoder().decode(var1), StandardCharsets.UTF_8);
               int var3 = var2.indexOf("\"url\"");
               if (var3 < 0) {
                  return "";
               }

               int var4 = var2.indexOf(58, var3);
               int var5 = var2.indexOf(34, var4 + 1);
               int var6 = var2.indexOf(34, var5 + 1);
               return var5 >= 0 && var6 >= 0
                  ? var2.substring(var5 + 1, var6).replace("\\/", "/").replace("http://textures.minecraft.net/", "https://textures.minecraft.net/")
                  : "";
            } catch (Throwable var7) {
               return "";
            }
         } else {
            return var1.replace("http://textures.minecraft.net/", "https://textures.minecraft.net/");
         }
      } else {
         return "";
      }
   }

   private static void schedule(long var0, Runnable var2) throws Exception {
      Class var3 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
      Object var4 = callStatic(var3, "getScheduler");
      KEEP.add(var2);
      call(var4, "runTaskLater", plugin, var2, var0);
   }

   private static void handleGamemodeShortcut(Object var0) throws Exception {
      String var1 = String.valueOf(call(var0, "getMessage")).trim();
      String[] var2 = var1.split("\\s+");
      if (var2.length == 2) {
         String var3 = var2[0].toLowerCase(Locale.ROOT);
         if (var3.equals("/gamemode") || var3.equals("/minecraft:gamemode")) {
            Object var4 = call(var0, "getPlayer");
            boolean var5 = Boolean.TRUE.equals(call(var4, "isOp")) || Boolean.TRUE.equals(call(var4, "hasPermission", "minecraft.command.gamemode"));
            if (var5) {
               String var6 = parseMode(var2[1]);
               if (var6 != null) {
                  call(var0, "setCancelled", true);
                  suppressGamemodeFeedback(var4);
                  Class var7 = Class.forName("org.bukkit.GameMode", true, plugin.getClass().getClassLoader());
                  Enum var8 = Enum.valueOf(var7.asSubclass(Enum.class), var6);
                  call(var4, "setGameMode", var8);
               }
            }
         }
      }
   }

   private static String parseMode(String var0) {
      var0 = var0.toLowerCase(Locale.ROOT);
      if (var0.equals("0") || var0.equals("s") || var0.equals("survival") || var0.equals("ueberleben") || var0.equals("überleben")) {
         return "SURVIVAL";
      } else if (var0.equals("1") || var0.equals("c") || var0.equals("creative") || var0.equals("kreativ") || var0.equals("kreative")) {
         return "CREATIVE";
      } else if (var0.equals("2") || var0.equals("a") || var0.equals("adventure") || var0.equals("abenteuer")) {
         return "ADVENTURE";
      } else {
         return !var0.equals("3") && !var0.equals("sp") && !var0.equals("spectator") && !var0.equals("zuschauer") ? null : "SPECTATOR";
      }
   }

   private static void suppressGamemodeFeedback(Object var0) {
      try {
         Class var1 = Class.forName("de.maxzwo.tpodcore.GameModeFeedbackPatch", true, plugin.getClass().getClassLoader());
         Field var2 = var1.getDeclaredField("AFK_SUPPRESS");
         var2.setAccessible(true);
         Map var3 = (Map)var2.get(null);
         Object var4 = call(var0, "getUniqueId");
         var3.put(var4, System.currentTimeMillis() + 3500L);
      } catch (Throwable var5) {
      }
   }

   private static synchronized void wrapPvpJoinCommand() throws Exception {
      if (!pvpWrapped) {
         Object var0 = call(plugin, "getCommand", "tpodcorepvpjoin");
         if (var0 != null) {
            Object var1;
            try {
               var1 = call(var0, "getExecutor");
            } catch (Throwable var5) {
               var1 = plugin;
            }

            Object var2 = var1;
            Class var3 = Class.forName("org.bukkit.command.CommandExecutor", true, plugin.getClass().getClassLoader());
            Object var4 = SafeProxy329.newProxyInstance(var3.getClassLoader(), new Class[]{var3}, (var1x, var2x, var3x) -> {
               if ("onCommand".equals(var2x.getName()) && var3x != null && var3x.length >= 4) {
                  Object var4x = var3x[0];

                  try {
                     Object var5x = call(var4x, "getWorld");
                     String var6 = String.valueOf(call(var5x, "getName"));
                     if ("PVP".equalsIgnoreCase(var6)) {
                        call(var4x, "sendMessage", "§cDu bist bereits auf diesem PvP Server!");
                        return true;
                     }
                  } catch (Throwable var8) {
                  }

                  if (var2 != null) {
                     try {
                        return GuiSkin490.invoke(var2x, var2, var3x);
                     } catch (InvocationTargetException var7) {
                        throw var7.getCause();
                     }
                  } else {
                     return true;
                  }
               } else {
                  return true;
               }
            });
            KEEP.add(var4);
            call(var0, "setExecutor", var4);
            pvpWrapped = true;
         }
      }
   }

   public static void hideAllOpenPaneTooltips() {
      try {
         for (Object var1 : onlinePlayers()) {
            Object var2 = call(var1, "getOpenInventory");
            if (var2 != null) {
               hideInventory(call(var2, "getTopInventory"));
            }
         }
      } catch (Throwable var3) {
         log("Glasscheiben-Tooltips konnten nicht aktualisiert werden", var3);
      }
   }

   private static void hideInventory(Object var0) throws Exception {
      if (var0 != null) {
         int var1 = ((Number)call(var0, "getSize")).intValue();

         for (int var2 = 0; var2 < var1; var2++) {
            Object var3 = call(var0, "getItem", var2);
            if (var3 != null) {
               Object var4 = call(var3, "getType");
               String var5 = String.valueOf(call(var4, "name"));
               if (var5.endsWith("GLASS_PANE")) {
                  Object var6 = call(var3, "getItemMeta");
                  if (var6 != null) {
                     try {
                        call(var6, "setHideTooltip", true);
                     } catch (Throwable var10) {
                     }

                     try {
                        call(var6, "setLore", null);
                     } catch (Throwable var9) {
                     }

                     try {
                        call(var3, "setItemMeta", var6);
                     } catch (Throwable var8) {
                     }
                  }
               }
            }
         }
      }
   }

   public static void broadcastPvp(boolean var0) {
      try {
         Object var1 = null;
         Class var2 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
         Object var3 = callStatic(var2, "getWorld", "PVP");
         int var4 = 0;
         if (var3 != null) {
            Object var5 = call(var3, "getPlayers");
            if (var5 instanceof Collection) {
               var4 = ((Collection)var5).size();
            }
         }

         if (!var0 && var4 < 1) {
            return;
         }

         String var11 = "{\"text\":\"──────────────\",\"color\":\"dark_gray\",\"strikethrough\":true,\"extra\":[{\"text\":\" ⚔ \",\"color\":\"yellow\",\"bold\":true,\"strikethrough\":false},{\"text\":\"──────────────\",\"color\":\"dark_gray\",\"strikethrough\":true}]}";
         String var6 = "{\"text\":\"Eine \",\"color\":\"yellow\",\"extra\":[{\"text\":\"PvP\",\"color\":\"red\"},{\"text\":\" Runde mit \",\"color\":\"yellow\"},{\"text\":\""
            + var4
            + "\",\"color\":\"gold\"},{\"text\":\" Spielern sucht Mitspieler!\",\"color\":\"yellow\"}]}";
         String var7 = "{\"text\":\"   ► \",\"color\":\"dark_gray\",\"extra\":[{\"text\":\"Du willst mitspielen? \",\"color\":\"green\"},{\"text\":\"[\",\"color\":\"dark_gray\"},{\"text\":\"*MITSPIELEN*\",\"color\":\"green\",\"bold\":true,\"click_event\":{\"action\":\"run_command\",\"command\":\"/tpodcorepvpjoin\"},\"hover_event\":{\"action\":\"show_text\",\"value\":{\"text\":\"Klicke, um dem Server zu beitreten!\",\"color\":\"aqua\",\"italic\":true}}},{\"text\":\"]\",\"color\":\"dark_gray\"}]}";

         for (Object var9 : onlinePlayers()) {
            Settings503.autoTellraw(var9, var11);
            Settings503.autoTellraw(var9, "{\"text\":\"\"}");
            Settings503.autoTellraw(var9, var6);
            Settings503.autoTellraw(var9, "{\"text\":\"\"}");
            Settings503.autoTellraw(var9, var7);
            Settings503.autoTellraw(var9, "{\"text\":\"\"}");
         }
      } catch (Throwable var10) {
         log("PvP-AutoMessage Fehler", var10);
      }
   }

   public static void sendShopClickable(Object var0) {
      if (Settings503.automessage(var0)) {
         try {
            String var1 = "{\"text\":\"✦ \",\"color\":\"#F2B600\",\"extra\":[{\"text\":\"| \",\"color\":\"dark_gray\"},{\"text\":\"Ränge, \",\"color\":\"white\"},{\"text\":\"Haustiere\",\"color\":\"red\"},{\"text\":\" & weitere Vorteile \",\"color\":\"white\"},{\"text\":\"» \",\"color\":\"dark_gray\"},{\"text\":\"SHOP ÖFFNEN\",\"color\":\"#F2B600\",\"bold\":true,\"click_event\":{\"action\":\"open_url\",\"url\":\"https://shop.tpod.net\"}}]}";
            tellraw(var0, var1);
         } catch (Throwable var2) {
            log("Shop-AutoMessage Fehler", var2);
         }
      }
   }

   public static void sendMsgLine(Object var0, Object var1, String var2, boolean var3) {
      try {
         String var4 = String.valueOf(call(var1, "getName"));

         try {
            Class var12 = Class.forName("de.maxzwo.tpodcore.Patch269", true, plugin.getClass().getClassLoader());
            Method var6 = var12.getDeclaredMethod("displayName", Object.class);
            var6.setAccessible(true);
            Object var7 = GuiSkin490.invoke(var6, null, new Object[]{var1});
            if (var7 != null) {
               var4 = String.valueOf(var7);
            }
         } catch (Throwable var10) {
         }

         StringBuilder var13 = new StringBuilder();
         if (var3) {
            String var14 = afkDuration(var1);
            var13.append("{\"text\":\"<\",\"color\":\"dark_gray\"},");
            var13.append("{\"text\":\"AFK-MSG\",\"color\":\"red\",\"bold\":true,");
            var13.append(
               "\"hover_event\":{\"action\":\"show_text\",\"value\":{\"text\":\"Der Spieler ist vermutlich AFK!\",\"color\":\"aqua\",\"italic\":true,\"extra\":["
            );
            var13.append("{\"text\":\"\\n[\",\"color\":\"dark_gray\",\"italic\":false},");
            var13.append("{\"text\":\"ℹ\",\"color\":\"aqua\",\"bold\":true,\"italic\":false},");
            var13.append("{\"text\":\"] \",\"color\":\"dark_gray\",\"italic\":false},");
            var13.append("{\"text\":\"Befindet sich seit \",\"color\":\"gray\",\"italic\":true},");
            var13.append("{\"text\":\"").append(jsonEscape(var14)).append("\",\"color\":\"yellow\",\"italic\":true},");
            var13.append("{\"text\":\" auf dem AFK-Server\",\"color\":\"gray\",\"italic\":true}]}}},");
            var13.append("{\"text\":\"> \",\"color\":\"dark_gray\"},");
         } else {
            var13.append("{\"text\":\"<\",\"color\":\"dark_gray\"},");
            var13.append("{\"text\":\"MSG\",\"color\":\"yellow\",\"bold\":true},");
            var13.append("{\"text\":\"> \",\"color\":\"dark_gray\"},");
         }

         for (String var8 : legacyComponents(var4)) {
            var13.append(var8).append(',');
         }

         var13.append("{\"text\":\": \",\"color\":\"dark_gray\"},");
         var13.append("{\"text\":\"").append(jsonEscape(var2 == null ? "" : var2)).append("\",\"color\":\"reset\"}");
         tellraw(var0, "{\"text\":\"\",\"extra\":[" + var13 + "]}");
      } catch (Throwable var11) {
         try {
            String var5 = String.valueOf(call(var1, "getName"));
            call(var0, "sendMessage", (var3 ? "§8<§c§lAFK-MSG§8> " : "§8<§e§lMSG§8> ") + "§7" + var5 + "§8: §f" + (var2 == null ? "" : var2));
         } catch (Throwable var9) {
         }

         log("MSG-Zeile Fehler", var11);
      }
   }

   private static String afkDuration(Object var0) {
      try {
         Class var1 = Class.forName("de.maxzwo.tpodcore.Patch269", true, plugin.getClass().getClassLoader());
         Field var2 = var1.getDeclaredField("AFK_SINCE");
         var2.setAccessible(true);
         Map var3 = (Map)var2.get(null);
         Object var4 = call(var0, "getUniqueId");
         Object var5 = var3.get(var4);
         long var6 = var5 instanceof Number ? ((Number)var5).longValue() : System.currentTimeMillis();
         long var8 = Math.max(0L, (System.currentTimeMillis() - var6) / 1000L);
         if (var8 < 60L) {
            return var8 + (var8 == 1L ? " Sekunde" : " Sekunden");
         }

         long var10 = var8 / 60L;
         if (var10 < 60L) {
            return var10 + (var10 == 1L ? " Minute" : " Minuten");
         }

         long var12 = var10 / 60L;
         return var12 + (var12 == 1L ? " Stunde" : " Stunden");
      } catch (Throwable var14) {
         return "0 Sekunden";
      }
   }

   private static List<String> legacyComponents(String var0) {
      ArrayList var1 = new ArrayList();
      if (var0 == null) {
         return var1;
      }

      String var2 = "white";
      boolean var3 = false;
      boolean var4 = false;
      boolean var5 = false;
      boolean var6 = false;
      StringBuilder var7 = new StringBuilder();

      for (int var8 = 0; var8 < var0.length(); var8++) {
         char var9 = var0.charAt(var8);
         if ((var9 == '&' || var9 == 167) && var8 + 1 < var0.length()) {
            if (var7.length() > 0) {
               var1.add(comp(var7.toString(), var2, var3, var4, var5, var6));
               var7.setLength(0);
            }

            char var10 = Character.toLowerCase(var0.charAt(++var8));
            if (var10 == '#' && var8 + 6 < var0.length()) {
               String var11 = var0.substring(var8 + 1, var8 + 7);
               if (isHex6(var11)) {
                  var2 = "#" + var11;
                  var8 += 6;
                  var6 = false;
                  var5 = false;
                  var4 = false;
                  var3 = false;
                  continue;
               }
            }

            if (var10 == 'l') {
               var3 = true;
            } else if (var10 == 'o') {
               var4 = true;
            } else if (var10 == 'n') {
               var5 = true;
            } else if (var10 == 'm') {
               var6 = true;
            } else if (var10 == 'r') {
               var2 = "white";
               var6 = false;
               var5 = false;
               var4 = false;
               var3 = false;
            } else {
               String var12 = colorName(var10);
               if (var12 != null) {
                  var2 = var12;
                  var6 = false;
                  var5 = false;
                  var4 = false;
                  var3 = false;
               }
            }
         } else {
            var7.append(var9);
         }
      }

      if (var7.length() > 0) {
         var1.add(comp(var7.toString(), var2, var3, var4, var5, var6));
      }

      return var1;
   }

   private static String comp(String var0, String var1, boolean var2, boolean var3, boolean var4, boolean var5) {
      return "{\"text\":\""
         + jsonEscape(var0)
         + "\",\"color\":\""
         + var1
         + "\""
         + (var2 ? ",\"bold\":true" : "")
         + (var3 ? ",\"italic\":true" : "")
         + (var4 ? ",\"underlined\":true" : "")
         + (var5 ? ",\"strikethrough\":true" : "")
         + "}";
   }

   private static String colorName(char var0) {
      switch (var0) {
         case '0':
            return "black";
         case '1':
            return "dark_blue";
         case '2':
            return "dark_green";
         case '3':
            return "dark_aqua";
         case '4':
            return "dark_red";
         case '5':
            return "dark_purple";
         case '6':
            return "gold";
         case '7':
            return "gray";
         case '8':
            return "dark_gray";
         case '9':
            return "blue";
         case ':':
         case ';':
         case '<':
         case '=':
         case '>':
         case '?':
         case '@':
         case 'A':
         case 'B':
         case 'C':
         case 'D':
         case 'E':
         case 'F':
         case 'G':
         case 'H':
         case 'I':
         case 'J':
         case 'K':
         case 'L':
         case 'M':
         case 'N':
         case 'O':
         case 'P':
         case 'Q':
         case 'R':
         case 'S':
         case 'T':
         case 'U':
         case 'V':
         case 'W':
         case 'X':
         case 'Y':
         case 'Z':
         case '[':
         case '\\':
         case ']':
         case '^':
         case '_':
         case '`':
         default:
            return null;
         case 'a':
            return "green";
         case 'b':
            return "aqua";
         case 'c':
            return "red";
         case 'd':
            return "light_purple";
         case 'e':
            return "yellow";
         case 'f':
            return "white";
      }
   }

   private static boolean isHex6(String var0) {
      return var0 != null && var0.matches("(?i)[0-9a-f]{6}");
   }

   private static String jsonEscape(String var0) {
      return var0 == null ? "" : var0.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
   }

   private static void tellraw(Object var0, String var1) throws Exception {
      Class var2 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
      Object var3 = callStatic(var2, "getConsoleSender");
      String var4 = String.valueOf(call(var0, "getName"));
      callStatic(var2, "dispatchCommand", var3, "minecraft:tellraw " + var4 + " " + var1);
   }

   private static String snbtEscape(String var0) {
      return var0 == null ? "" : var0.replace("\\", "\\\\").replace("\"", "\\\"");
   }

   private static Collection<?> onlinePlayers() throws Exception {
      Class var0 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
      Object var1 = callStatic(var0, "getOnlinePlayers");
      return var1 instanceof Collection ? (Collection)var1 : Collections.emptyList();
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      if (var0 == null) {
         return null;
      }

      Method var3 = find(var0.getClass(), var1, var2);
      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static Object callStatic(Class<?> var0, String var1, Object... var2) throws Exception {
      Method var3 = find(var0, var1, var2);
      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, null, var2);
   }

   private static Method find(Class<?> var0, String var1, Object[] var2) throws Exception {
      for (Method var6 : var0.getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length && fits(var6.getParameterTypes(), var2)) {
            return var6;
         }
      }

      for (Method var10 : var0.getDeclaredMethods()) {
         if (var10.getName().equals(var1) && var10.getParameterCount() == var2.length && fits(var10.getParameterTypes(), var2)) {
            return var10;
         }
      }

      throw new NoSuchMethodException(var0.getName() + "." + var1 + "/" + var2.length);
   }

   private static boolean fits(Class<?>[] var0, Object[] var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] != null) {
            Class var3 = wrap(var0[var2]);
            if (!var3.isInstance(var1[var2])) {
               return false;
            }
         }
      }

      return true;
   }

   private static Class<?> wrap(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == double.class) {
         return Double.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else {
         return var0 == char.class ? Character.class : var0;
      }
   }

   private static void log(String var0, Throwable var1) {
      try {
         Object var2 = call(plugin, "getLogger");
         call(var2, "warning", "[275] " + var0 + (var1 == null ? "" : ": " + var1.getClass().getSimpleName() + " - " + var1.getMessage()));
      } catch (Throwable var3) {
         LogBridge380.ERR.println("[TPoD-Core 275] " + var0);
      }
   }

   static {
      putHead("black", "7627e967febe549baa9a43fe0c245b607102e97ab907f75236a96e57418e62f4");
      putHead("dark_blue", "3e2b5de9c6e2b5fa20c82c0e89a1772aa0d0c22f987ea7d0388cf9015085893a");
      putHead("dark_green", "7e702082afb8016de2e190143605a08be05c4e66b6a1983905ab81901ded4466");
      putHead("dark_aqua", "40666ea1c7489a785d5b24698371786ad20f5afa2e440a97718597045e524af9");
      putHead("dark_red", "d3f7b9c9c93d00a4b9740d6bc5287ca4e94fc7cf3802547b3eeba835d2d60e1a");
      putHead("dark_purple", "417b76b1899c26d4da2707fd0cdf3f8ebbdc63209b8ceae36d68c7b2965d61e0");
      putHead("gold", "7888d55379312e9005bcd47318f7fbd369ec2db7ac304867942fcd0dcc88309");
      putHead("gray", "9f85eccf9f56d77cf85c63bbae8a4006032f88b72ee607dd0c847ed4d1a8a23c");
      putHead("dark_gray", "efbca783349865dd0d639a0b57e4b77070739983e7d49f0c9e1e9eaf87114978");
      putHead("blue", "58e89e8995708aede61a12608501423a9977c917d28b79040a10fbd9529b3a01");
      putHead("green", "7b3123f0c075fdf33b46a5e5345d053d7511e272da33536252dc566e927634f0");
      putHead("aqua", "236ca117e44e7305232fefa7bbb2776e15820b60ce9c09c08dcc2b2f1f9c13df");
      putHead("red", "5ded697bc77d51d7fda5a445156c801a8b2273afeeda4066d495e43d0c941121");
      putHead("light_purple", "4f4f40de9a13a4a834ade1be7e1fb0aafea2646eea79c40a136ddbed0bd984d6");
      putHead("yellow", "f61e8b5a1866d6c8e2438ca8403f6ec7668681c01dc7c4ce730f8fff8ca2a8dd");
      putHead("white", "f2fe0479034df2a86216edf865173d7e738b54cfd0e49402952a1928756aa0bb");
      putHead("l", "6adcf96106613a33d3d2a464adb1b1a5c5e0cb11dce72926b599943e363df");
      putHead("m", "7f8334151c234f41647113be3eadf287d1817115bac9445ffbbbe9cb2b284b0");
      putHead("n", "bc4d75b99faec5e12ad2f92da61ac492626e505b6a84f6d69bbf2499e7b84427");
      putHead("o", "7bff8211e3d9d16b4ca2c20cd2a6f99cce8fe4d98ef5ca5516f51f25cf1c31");
      HEADS.put(
         "r",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzMzOTg4NmE5MTQ4MTkzNjQ4NTk4MzcwMjRjNGJjZmE4NTNkODZiZDgyYmU1NDE3ZDY4YzA1N2I4NDMzIn19"
      );
      putHead("g", "85788417a70abf30f723a5d3acca439644498038e0bfe72cf7b9df940cd403f6");
      putHead("h", "cab61f28b50c1c67e059b5e4572ba5bdb2883247bd84539ee84cf847fc81e236");
      putHead("i", "d8d55d823c8b9cff4ba402e643cb841561f398f697070dfeed47124a5a764d06");
      putHead("j", "461a5691c23a9b1fa888ac814cff051adbde93fe30b5fa03ffbddcc442e6776");
      putHead("p", "8d7bdc74bc924da7aac634d37f38df5d53a93dd47bff9d0ee41aeada31d60f56");
      putHead("q", "d8aa36c7a8981dc899d6d7ded1b10dbcfc0e6ca4e9aea21ff9791a330a3ae932");
   }

   private interface EventBody {
      void run(Object var1) throws Exception;
   }
}
