package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class AFKPatch {
   private static final String ADMIN_TAG = "tpodcore_afkadmin";
   private static final long ENTRY_GRACE_MS = 1500L;
   private static final long EXIT_DELAY_TICKS = 5L;
   private static final Map<Object, Long> GRACE_UNTIL = new ConcurrentHashMap<>();
   private static final Map<Object, Object> AFK_ANCHOR = new ConcurrentHashMap<>();
   private static final Set<Object> EXIT_PENDING = ConcurrentHashMap.newKeySet();
   private static final Map<Object, Integer> MOVE_ATTEMPTS = new ConcurrentHashMap<>();
   private static final Map<Object, Long> MOVE_WINDOW_START = new ConcurrentHashMap<>();
   private static volatile boolean BOOK_PATCH_DONE = false;
   private static final Map<Object, Integer> SAVED_LEVEL = new ConcurrentHashMap<>();
   private static final Map<Object, Float> SAVED_EXP = new ConcurrentHashMap<>();
   private static final Map<Object, Integer> SAVED_TOTAL = new ConcurrentHashMap<>();
   private static final Map<Object, Integer> REWARD_LEVELS = new ConcurrentHashMap<>();
   private static final Map<Object, Long> LAST_REWARD = new ConcurrentHashMap<>();

   private AFKPatch() {
   }

   public static void onMove(Object var0, Object var1) {
      try {
         Object var2 = call(var1, "getPlayer");
         Object var3 = call(var1, "getFrom");
         Object var4 = call(var1, "getTo");
         if (var2 == null || var3 == null || var4 == null) {
            return;
         }

         if (!isAfkWorld(var0, var2)) {
            if (movedXYZ(var3, var4)) {
               touchActivity(var0, var2);
            }

            return;
         }

         if (hasTag(var2, "tpodcore_afkadmin")) {
            return;
         }

         if (!movedXYZ(var3, var4)) {
            return;
         }

         Object var5 = call(var2, "getUniqueId");
         Object var6 = AFK_ANCHOR.get(var5);
         if (var6 == null) {
            var6 = multiverseSpawn(var0, var2);
            if (var6 == null) {
               var6 = cloneLocation(var3);
            }

            AFK_ANCHOR.put(var5, cloneLocation(var6));
         }

         try {
            call(var1, "setCancelled", true);
         } catch (Throwable var14) {
         }

         try {
            call(var1, "setTo", cloneLocation(var6));
         } catch (Throwable var13) {
         }

         long var7 = System.currentTimeMillis();
         if (var7 < GRACE_UNTIL.getOrDefault(var5, 0L)) {
            return;
         }

         long var9 = MOVE_WINDOW_START.getOrDefault(var5, 0L);
         if (var9 != 0L && var7 - var9 <= 700L) {
            MOVE_ATTEMPTS.put(var5, MOVE_ATTEMPTS.getOrDefault(var5, 0) + 1);
         } else {
            MOVE_WINDOW_START.put(var5, var7);
            MOVE_ATTEMPTS.put(var5, 1);
         }

         if (!EXIT_PENDING.add(var5)) {
            return;
         }

         Object var11 = var2;
         Object var12 = var0;
         schedule(var0, 5L, () -> {
            try {
               int var3x = MOVE_ATTEMPTS.getOrDefault(var5, 0);
               long var4x = MOVE_WINDOW_START.getOrDefault(var5, 0L);
               if (isAfkWorld(var12, var11) && !hasTag(var11, "tpodcore_afkadmin") && var3x >= 3 && System.currentTimeMillis() - var4x <= 1000L) {
                  exitAfk(var12, var11);
               }
            } catch (Throwable var9x) {
            } finally {
               EXIT_PENDING.remove(var5);
               MOVE_ATTEMPTS.remove(var5);
               MOVE_WINDOW_START.remove(var5);
            }
         });
      } catch (Throwable var15) {
      }
   }

   public static void onCommand(Object var0, Object var1) {
      try {
         Object var2 = call(var1, "getPlayer");
         if (var2 == null) {
            return;
         }

         String var3 = String.valueOf(call(var1, "getMessage"));
         String var4 = var3.startsWith("/") ? var3.substring(1) : var3;
         String var5 = var4.split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
         int var6 = var5.indexOf(58);
         if (var6 >= 0) {
            var5 = var5.substring(var6 + 1);
         }

         if (var5.equals("afk") && !isAfkWorld(var0, var2)) {
            saveXpBeforeAfk(var2);
            applyThreeHeartDisplay(var2);

            try {
               call(var2, "setCollidable", false);
            } catch (Throwable var8) {
            }

            return;
         }

         if (!isAfkWorld(var0, var2)) {
            return;
         }

         if (isOpOrAdmin(var2)) {
            return;
         }

         try {
            call(var1, "setCancelled", true);
         } catch (Throwable var9) {
         }
      } catch (Throwable var10) {
      }
   }

   public static void onCommandSend(Object var0, Object var1) {
      try {
         Object var2 = call(var1, "getPlayer");
         if (var2 == null || !isAfkWorld(var0, var2) || isOpOrAdmin(var2)) {
            return;
         }

         Object var3 = call(var1, "getCommands");
         if (var3 instanceof Collection) {
            ((Collection)var3).clear();
         }
      } catch (Throwable var4) {
      }
   }

   public static void onWorldChange(Object var0, Object var1) {
      try {
         Object var2 = call(var1, "getPlayer");
         if (var2 == null) {
            return;
         }

         Object var3 = call(var2, "getUniqueId");
         if (isAfkWorld(var0, var2)) {
            EXIT_PENDING.remove(var3);
            MOVE_ATTEMPTS.remove(var3);
            MOVE_WINDOW_START.remove(var3);
            GRACE_UNTIL.put(var3, System.currentTimeMillis() + 1500L);
            captureXpIfNeeded(var0, var2);
            enforceAfkState(var2, REWARD_LEVELS.getOrDefault(var3, 0));
            protectExistingAfkPlayersFromJoin(var0, var2);
            hideAfkPlayers(var0, var2);
            schedule(var0, 2L, () -> {
               try {
                  if (!isAfkWorld(var0, var2)) {
                     return;
                  }

                  Object var2x = getFieldValue(var0, "plugin");
                  Object var3x = call(var2x, "getServer");
                  Object var4 = call(var3x, "getConsoleSender");
                  String var5x = String.valueOf(call(var2, "getName"));
                  call(var3x, "dispatchCommand", var4, "mv spawn " + var5x + " --unsafe");
               } catch (Throwable var6x) {
               }
            });
            schedule(var0, 5L, () -> {
               try {
                  if (isAfkWorld(var0, var2)) {
                     AFK_ANCHOR.put(var3, cloneLocation(call(var2, "getLocation")));
                     enforceAfkState(var2, REWARD_LEVELS.getOrDefault(var3, 0));
                     hideAfkPlayers(var0, var2);
                  }
               } catch (Throwable var4) {
               }
            });
         } else {
            GRACE_UNTIL.remove(var3);
            AFK_ANCHOR.remove(var3);
            EXIT_PENDING.remove(var3);
            MOVE_ATTEMPTS.remove(var3);
            MOVE_WINDOW_START.remove(var3);
            showAllPlayers(var0, var2);

            try {
               call(var2, "setHealthScaled", false);
            } catch (Throwable var6) {
            }

            try {
               call(var2, "setInvulnerable", false);
            } catch (Throwable var5) {
            }
         }
      } catch (Throwable var7) {
      }
   }

   public static void adminStateChanged(Object var0, Object var1, boolean var2) {
      try {
         if (!isAfkWorld(var0, var1)) {
            return;
         }

         Object var3 = call(var1, "getUniqueId");
         EXIT_PENDING.remove(var3);
         if (!var2) {
            Object var4 = multiverseSpawn(var0, var1);
            if (var4 != null) {
               AFK_ANCHOR.put(var3, cloneLocation(var4));
               hardTeleport(var1, var4);
            }

            GRACE_UNTIL.put(var3, System.currentTimeMillis() + 1500L);
         }
      } catch (Throwable var5) {
      }
   }

   public static void tick(Object var0) {
      ChatPatch.ensureRegistered(var0);

      try {
         patchBookConfig(var0);
         BannerSecurePatch.ensureRegistered(var0);
         BannerSecurePatch.tick(var0);
         Object var1 = call(getFieldValue(var0, "plugin"), "getServer");
         Object var2 = call(var1, "getOnlinePlayers");
         if (!(var2 instanceof Iterable)) {
            return;
         }

         long var3 = System.currentTimeMillis();

         for (Object var6 : (Iterable)var2) {
            try {
               if (isAfkWorld(var0, var6)) {
                  Object var7 = call(var6, "getUniqueId");
                  captureXpIfNeeded(var0, var6);
                  int var8 = REWARD_LEVELS.getOrDefault(var7, 0);
                  long var9 = LAST_REWARD.getOrDefault(var7, var3);
                  if (var3 - var9 >= 60000L) {
                     long var11 = (var3 - var9) / 60000L;
                     var8 += (int)var11;
                     REWARD_LEVELS.put(var7, var8);
                     LAST_REWARD.put(var7, var9 + var11 * 60000L);
                  }

                  enforceAfkState(var6, var8);
                  hideAfkPlayers(var0, var6);
                  if (!hasTag(var6, "tpodcore_afkadmin") && !EXIT_PENDING.contains(var7)) {
                     Object var15 = AFK_ANCHOR.get(var7);
                     if (var15 != null && System.currentTimeMillis() < GRACE_UNTIL.getOrDefault(var7, 0L)) {
                        Object var12 = call(var6, "getLocation");
                        if (movedXYZ(var15, var12)) {
                           hardTeleport(var6, var15);
                        }
                     }
                  }
               }
            } catch (Throwable var13) {
            }
         }
      } catch (Throwable var14) {
      }
   }

   private static void saveXpBeforeAfk(Object var0) {
      try {
         Object var1 = call(var0, "getUniqueId");
         SAVED_LEVEL.put(var1, ((Number)call(var0, "getLevel")).intValue());
         SAVED_EXP.put(var1, ((Number)call(var0, "getExp")).floatValue());
         SAVED_TOTAL.put(var1, ((Number)call(var0, "getTotalExperience")).intValue());
         REWARD_LEVELS.put(var1, 0);
         LAST_REWARD.put(var1, System.currentTimeMillis());
      } catch (Throwable var2) {
      }
   }

   private static void captureXpIfNeeded(Object var0, Object var1) {
      try {
         Object var2 = call(var1, "getUniqueId");
         if (SAVED_LEVEL.containsKey(var2)) {
            return;
         }

         SAVED_LEVEL.put(var2, ((Number)call(var1, "getLevel")).intValue());
         SAVED_EXP.put(var2, ((Number)call(var1, "getExp")).floatValue());
         SAVED_TOTAL.put(var2, ((Number)call(var1, "getTotalExperience")).intValue());
         REWARD_LEVELS.put(var2, 0);
         LAST_REWARD.put(var2, System.currentTimeMillis());
      } catch (Throwable var3) {
      }
   }

   private static void enforceAfkState(Object var0, int var1) {
      try {
         call(var0, "setInvulnerable", true);
      } catch (Throwable var9) {
      }

      try {
         call(var0, "setCollidable", false);
      } catch (Throwable var8) {
      }

      try {
         call(var0, "setFoodLevel", 20);
      } catch (Throwable var7) {
      }

      try {
         applyThreeHeartDisplay(var0);
      } catch (Throwable var6) {
      }

      try {
         call(var0, "setLevel", var1);
      } catch (Throwable var5) {
      }

      try {
         call(var0, "setExp", 0.0F);
      } catch (Throwable var4) {
      }

      try {
         call(var0, "setTotalExperience", 0);
      } catch (Throwable var3) {
      }
   }

   private static void applyThreeHeartDisplay(Object var0) {
      try {
         call(var0, "setHealthScaled", true);
      } catch (Throwable var3) {
      }

      try {
         call(var0, "setHealthScale", 6.0);
      } catch (Throwable var2) {
      }
   }

   private static void exitAfk(Object var0, Object var1) {
      try {
         Object var2 = call(var1, "getUniqueId");
         Object var3 = removeFromMapField(var0, "afkReturn", var2);
         removeFromMapField(var0, "afkEnteredAt", var2);
         removeFromMapField(var0, "afkLastReward", var2);
         Object var4 = removeFromMapField(var0, "afkReturnFood", var2);
         removeFromMapField(var0, "afkReturnHealth", var2);
         int var5 = SAVED_LEVEL.getOrDefault(var2, 0);
         float var6 = SAVED_EXP.getOrDefault(var2, 0.0F);
         int var7 = SAVED_TOTAL.getOrDefault(var2, 0);
         int var8 = REWARD_LEVELS.getOrDefault(var2, 0);

         try {
            call(var1, "setInvulnerable", false);
         } catch (Throwable var17) {
         }

         try {
            call(var1, "setHealthScaled", false);
         } catch (Throwable var16) {
         }

         if (var4 instanceof Number) {
            try {
               call(var1, "setFoodLevel", ((Number)var4).intValue());
            } catch (Throwable var15) {
            }
         }

         if (var3 != null) {
            hardTeleport(var1, var3);
         }

         restoreXp(var1, var5, var6, var7);
         int var9 = var5;
         float var10 = var6;
         int var11 = var7;
         schedule(var0, 2L, () -> restoreXp(var1, var9, var10, var11));
         schedule(var0, 10L, () -> restoreXp(var1, var9, var10, var11));

         try {
            call(var1, "sendTitle", "§a▶", "§7§oWillkommen zurück!", 5, 35, 10);
         } catch (Throwable var14) {
         }

         schedule(var0, 4L, () -> playReturnLevelUp(var1));

         try {
            Object var12 = getFieldValue(var0, "lastActivity");
            if (var12 instanceof Map) {
               ((Map)var12).put(var2, System.currentTimeMillis());
            }
         } catch (Throwable var13) {
         }

         SAVED_LEVEL.remove(var2);
         SAVED_EXP.remove(var2);
         SAVED_TOTAL.remove(var2);
         REWARD_LEVELS.remove(var2);
         LAST_REWARD.remove(var2);
         GRACE_UNTIL.remove(var2);
         AFK_ANCHOR.remove(var2);
         showAllPlayers(var0, var1);
      } catch (Throwable var18) {
      }
   }

   private static Object multiverseSpawn(Object var0, Object var1) {
      try {
         Object var2 = getFieldValue(var0, "plugin");
         Object var3 = call(var2, "getServer");
         Object var4 = call(var3, "getPluginManager");
         Object var5 = call(var4, "getPlugin", "Multiverse-Core");
         if (var5 == null) {
            return null;
         }

         Object var6 = call(var2, "getConfig");
         Object var7 = call(var6, "getString", "afk.world", "afk");
         String var8 = String.valueOf(var7);
         Object var9 = null;

         for (String var13 : new String[]{"getMVWorldManager", "getWorldManager"}) {
            try {
               var9 = call(var5, var13);
               if (var9 != null) {
                  break;
               }
            } catch (Throwable var18) {
            }
         }

         if (var9 != null) {
            Object var20 = null;

            for (String var14 : new String[]{"getMVWorld", "getWorld"}) {
               try {
                  var20 = call(var9, var14, var8);
                  if (var20 != null) {
                     break;
                  }
               } catch (Throwable var17) {
               }
            }

            if (var20 instanceof Optional) {
               var20 = ((Optional)var20).orElse(null);
            }

            if (var20 != null) {
               for (String var27 : new String[]{"getSpawnLocation", "getSpawn"}) {
                  try {
                     Object var15 = call(var20, var27);
                     if (var15 != null) {
                        return cloneLocation(var15);
                     }
                  } catch (Throwable var16) {
                  }
               }
            }
         }
      } catch (Throwable var19) {
      }

      return null;
   }

   private static void hideAfkPlayers(Object var0, Object var1) {
      try {
         try {
            call(var1, "setCollidable", false);
         } catch (Throwable var10) {
         }

         Object var2 = getFieldValue(var0, "plugin");
         Object var3 = call(var2, "getServer");
         Object var4 = call(var3, "getOnlinePlayers");
         if (!(var4 instanceof Iterable)) {
            return;
         }

         for (Object var6 : (Iterable)var4) {
            if (var6 != var1 && isAfkWorld(var0, var6)) {
               try {
                  call(var1, "hidePlayer", var2, var6);
               } catch (Throwable var9) {
               }

               try {
                  call(var6, "hidePlayer", var2, var1);
               } catch (Throwable var8) {
               }
            }
         }
      } catch (Throwable var11) {
      }
   }

   private static void showAllPlayers(Object var0, Object var1) {
      try {
         try {
            call(var1, "setCollidable", true);
         } catch (Throwable var10) {
         }

         Object var2 = getFieldValue(var0, "plugin");
         Object var3 = call(var2, "getServer");
         Object var4 = call(var3, "getOnlinePlayers");
         if (!(var4 instanceof Iterable)) {
            return;
         }

         for (Object var6 : (Iterable)var4) {
            if (var6 != var1) {
               try {
                  call(var1, "showPlayer", var2, var6);
               } catch (Throwable var9) {
               }

               try {
                  call(var6, "showPlayer", var2, var1);
               } catch (Throwable var8) {
               }
            }
         }
      } catch (Throwable var11) {
      }
   }

   private static Object removeFromMapField(Object var0, String var1, Object var2) {
      try {
         Object var3 = getFieldValue(var0, var1);
         if (var3 instanceof Map) {
            return ((Map)var3).remove(var2);
         }
      } catch (Throwable var4) {
      }

      return null;
   }

   private static void restoreXp(Object var0, int var1, float var2, int var3) {
      try {
         call(var0, "setTotalExperience", var3);
      } catch (Throwable var7) {
      }

      try {
         call(var0, "setLevel", var1);
      } catch (Throwable var6) {
      }

      try {
         call(var0, "setExp", var2);
      } catch (Throwable var5) {
      }
   }

   private static void hardTeleport(Object var0, Object var1) {
      try {
         call(var0, "teleport", cloneLocation(var1));
      } catch (Throwable var3) {
      }
   }

   private static void playReturnLevelUp(Object var0) {
      try {
         Object var1 = call(var0, "getLocation");

         try {
            call(var0, "playSound", var1, "minecraft:entity.player.levelup", 1.0F, 1.0F);
            return;
         } catch (Throwable var4) {
            try {
               call(var0, "playSound", var1, "entity.player.levelup", 1.0F, 1.0F);
            } catch (Throwable var3) {
            }
         }
      } catch (Throwable var5) {
      }
   }

   private static void protectExistingAfkPlayersFromJoin(Object var0, Object var1) {
      try {
         Object var2 = getFieldValue(var0, "plugin");
         Object var3 = call(var2, "getServer");
         Object var4 = call(var3, "getOnlinePlayers");
         if (!(var4 instanceof Iterable)) {
            return;
         }

         long var5 = System.currentTimeMillis() + 1500L;

         for (Object var8 : (Iterable)var4) {
            if (var8 != var1 && isAfkWorld(var0, var8)) {
               Object var9 = call(var8, "getUniqueId");
               GRACE_UNTIL.put(var9, var5);
               EXIT_PENDING.remove(var9);
               MOVE_ATTEMPTS.remove(var9);
               MOVE_WINDOW_START.remove(var9);

               try {
                  call(var8, "setCollidable", false);
               } catch (Throwable var12) {
               }

               try {
                  call(var1, "setCollidable", false);
               } catch (Throwable var11) {
               }
            }
         }
      } catch (Throwable var13) {
      }
   }

   private static void patchBookConfig(Object var0) {
      if (!BOOK_PATCH_DONE) {
         try {
            Object var1 = getFieldValue(var0, "plugin");
            Object var2 = call(var1, "getConfig");
            ArrayList var3 = new ArrayList();
            ArrayList var4 = new ArrayList();

            for (int var5 = 1; var5 <= 11; var5++) {
               String var6 = "befehle-regeln.commands-book.pages.page-" + var5;
               Object var7 = call(var2, "getStringList", var6);
               ArrayList var8 = new ArrayList();
               if (var7 instanceof List) {
                  for (Object var10 : (List)var7) {
                     var8.add(String.valueOf(var10));
                  }
               }

               var4.add(var8);

               for (String var25 : var8) {
                  if (var25.contains("/")) {
                     String var11 = var25.toLowerCase(Locale.ROOT);
                     if (!var11.contains("/backpack") && !var11.contains("/blackmarket")) {
                        var3.add(var25);
                     }
                  }
               }
            }

            if (var3.isEmpty()) {
               return;
            }

            int var19 = 0;

            for (int var20 = 1; var20 <= 11; var20++) {
               List var21 = (List)var4.get(var20 - 1);
               ArrayList var22 = new ArrayList();
               int var24 = 0;

               for (String var28 : var21) {
                  if (var28.contains("/")) {
                     var24++;
                  }
               }

               for (String var29 : var21) {
                  if (var29.contains("/")) {
                     if (var19 < var3.size()) {
                        String var12 = (String)var3.get(var19++);
                        int var13 = var12.indexOf(47);
                        String var14 = var13 >= 0 ? var12.substring(var13) : var12;
                        String var15;
                        if (var20 == 10) {
                           var15 = var22.stream().filter(var0x -> var0x.contains("/")).count() < 3L ? "&6" : "&a";
                        } else if (var20 == 11) {
                           var15 = "&d";
                        } else {
                           var15 = "&9";
                        }

                        var22.add(var15 + "► &0&o" + var14);
                     }
                  } else {
                     var22.add(var29.replace("<107>", "<105>"));
                  }
               }

               call(var2, "set", "befehle-regeln.commands-book.pages.page-" + var20, var22);
            }

            try {
               call(var2, "set", "befehle-regeln.commands-book.number", "105");
            } catch (Throwable var17) {
            }

            try {
               call(var1, "saveConfig");
            } catch (Throwable var16) {
            }

            BOOK_PATCH_DONE = true;
         } catch (Throwable var18) {
         }
      }
   }

   private static void schedule(Object var0, long var1, Runnable var3) {
      try {
         Object var4 = getFieldValue(var0, "plugin");
         Object var5 = call(var4, "getServer");
         Object var6 = call(var5, "getScheduler");
         call(var6, "runTaskLater", var4, var3, var1);
      } catch (Throwable var7) {
      }
   }

   private static void touchActivity(Object var0, Object var1) {
      try {
         Object var2 = call(var1, "getUniqueId");
         Object var3 = getFieldValue(var0, "lastActivity");
         if (var3 instanceof Map) {
            ((Map)var3).put(var2, System.currentTimeMillis());
         }
      } catch (Throwable var4) {
      }
   }

   private static boolean isAfkWorld(Object var0, Object var1) throws Exception {
      Object var2 = getFieldValue(var0, "plugin");
      Object var3 = call(var2, "getConfig");
      String var4 = String.valueOf(call(var3, "getString", "afk.world", "afk"));
      Object var5 = call(var1, "getWorld");
      return var5 != null && String.valueOf(call(var5, "getName")).equalsIgnoreCase(var4);
   }

   private static boolean movedXYZ(Object var0, Object var1) throws Exception {
      return Math.abs(num(call(var0, "getX")) - num(call(var1, "getX"))) > 1.0E-6
         || Math.abs(num(call(var0, "getY")) - num(call(var1, "getY"))) > 1.0E-6
         || Math.abs(num(call(var0, "getZ")) - num(call(var1, "getZ"))) > 1.0E-6;
   }

   private static boolean hasTag(Object var0, String var1) {
      try {
         Object var2 = call(var0, "getScoreboardTags");
         return var2 instanceof Set && ((Set)var2).contains(var1);
      } catch (Throwable var3) {
         return false;
      }
   }

   private static boolean isOpOrAdmin(Object var0) {
      try {
         if (Boolean.TRUE.equals(call(var0, "isOp"))) {
            return true;
         }
      } catch (Throwable var3) {
      }

      try {
         if (Boolean.TRUE.equals(call(var0, "hasPermission", "tpodcore.afk.admin"))) {
            return true;
         }
      } catch (Throwable var2) {
      }

      return false;
   }

   private static Object cloneLocation(Object var0) {
      if (var0 == null) {
         return null;
      }

      try {
         return call(var0, "clone");
      } catch (Throwable var2) {
         return var0;
      }
   }

   private static Object getFieldValue(Object var0, String var1) throws Exception {
      for (Class var2 = var0.getClass(); var2 != null; var2 = var2.getSuperclass()) {
         try {
            Field var3 = var2.getDeclaredField(var1);
            var3.setAccessible(true);
            return var3.get(var0);
         } catch (NoSuchFieldException var4) {
         }
      }

      throw new NoSuchFieldException(var1);
   }

   private static double num(Object var0) {
      return var0 instanceof Number ? ((Number)var0).doubleValue() : 0.0;
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      if (var0 == null) {
         throw new NullPointerException(var1);
      }

      Method var3 = null;

      for (Method var7 : var0.getClass().getMethods()) {
         if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length && compatible(var7.getParameterTypes(), var2)) {
            var3 = var7;
            break;
         }
      }

      if (var3 == null) {
         for (Class var10 = var0.getClass(); var10 != null && var3 == null; var10 = var10.getSuperclass()) {
            for (Method var8 : var10.getDeclaredMethods()) {
               if (var8.getName().equals(var1) && var8.getParameterCount() == var2.length && compatible(var8.getParameterTypes(), var2)) {
                  var3 = var8;
                  break;
               }
            }
         }
      }

      if (var3 == null) {
         throw new NoSuchMethodException(var0.getClass() + "." + var1);
      }

      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static boolean compatible(Class<?>[] var0, Object[] var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] == null) {
            if (var0[var2].isPrimitive()) {
               return false;
            }
         } else if (!wrap(var0[var2]).isAssignableFrom(var1[var2].getClass())) {
            return false;
         }
      }

      return true;
   }

   private static Class<?> wrap(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == double.class) {
         return Double.class;
      } else {
         return var0 == char.class ? Character.class : var0;
      }
   }
}
