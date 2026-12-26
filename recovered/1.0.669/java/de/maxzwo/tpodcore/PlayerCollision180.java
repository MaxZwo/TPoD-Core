package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public final class PlayerCollision180 {
   private static Object plugin;
   private static final List<Object> keep = new ArrayList<>();
   private static Object collisionOption;
   private static Object neverStatus;

   private PlayerCollision180() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      resolveEnums();
      apply();
      Class var1 = Class.forName("org.bukkit.Bukkit", true, var0.getClass().getClassLoader());
      Object var2 = Reflect168.callStatic(var1, "getScheduler");
      Runnable var3 = PlayerCollision180::apply;
      Object var4 = Reflect168.call(var2, "runTaskTimer", var0, var3, 1L, 1L);
      keep.add(var3);
      keep.add(var4);
   }

   private static void resolveEnums() {
      try {
         ClassLoader var0 = plugin.getClass().getClassLoader();
         Class var1 = Class.forName("org.bukkit.scoreboard.Team$Option", true, var0);
         Class var2 = Class.forName("org.bukkit.scoreboard.Team$OptionStatus", true, var0);
         collisionOption = Enum.valueOf(var1.asSubclass(Enum.class), "COLLISION_RULE");
         neverStatus = Enum.valueOf(var2.asSubclass(Enum.class), "NEVER");
      } catch (Throwable var3) {
         collisionOption = null;
         neverStatus = null;
      }
   }

   private static void apply() {
      try {
         disablePaperGlobalCollisions();
         Class var0 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
         Object var1 = Reflect168.callStatic(var0, "getOnlinePlayers");
         if (!(var1 instanceof Iterable var2)) {
            return;
         }

         Set var3 = Collections.newSetFromMap(new IdentityHashMap());

         try {
            Object var4 = Reflect168.callStatic(var0, "getScoreboardManager");
            Object var5 = Reflect168.call(var4, "getMainScoreboard");
            if (var5 != null) {
               var3.add(var5);
            }
         } catch (Throwable var11) {
         }

         for (Object var15 : var2) {
            try {
               Reflect168.call(var15, "setCollidable", false);
            } catch (Throwable var10) {
            }

            try {
               Object var6 = Reflect168.call(var15, "getCollidableExemptions");
               if (var6 instanceof Collection var7) {
                  var7.clear();
               } else {
                  Reflect168.call(var6, "clear");
               }
            } catch (Throwable var9) {
            }

            try {
               Object var17 = Reflect168.call(var15, "getScoreboard");
               if (var17 != null) {
                  var3.add(var17);
               }
            } catch (Throwable var8) {
            }
         }

         for (Object var16 : var3) {
            applyBoard(var16, var1);
         }
      } catch (Throwable var12) {
      }
   }

   private static void disablePaperGlobalCollisions() {
      try {
         ClassLoader var0 = plugin.getClass().getClassLoader();
         Class var1 = Class.forName("io.papermc.paper.configuration.GlobalConfiguration", true, var0);
         Object var2 = Reflect168.callStatic(var1, "get");
         if (var2 == null) {
            return;
         }

         Field var3 = var1.getField("collisions");
         Object var4 = var3.get(var2);
         if (var4 == null) {
            return;
         }

         Field var5 = var4.getClass().getField("enablePlayerCollisions");
         var5.setBoolean(var4, false);
      } catch (Throwable var6) {
      }
   }

   private static void applyBoard(Object var0, Object var1) {
      if (var0 != null) {
         try {
            Object var2 = Reflect168.call(var0, "getTeams");
            if (var2 instanceof Iterable) {
               for (Object var5 : (Iterable)var2) {
                  setNever(var5);
               }
            }
         } catch (Throwable var10) {
         }

         if (var1 instanceof Iterable) {
            for (Object var13 : (Iterable)var1) {
               try {
                  String var14 = Reflect168.name(var13);
                  Object var6 = Reflect168.call(var0, "getEntryTeam", var14);
                  if (var6 == null) {
                     var6 = Reflect168.call(var0, "getTeam", "tpod_nocollide");
                     if (var6 == null) {
                        var6 = Reflect168.call(var0, "registerNewTeam", "tpod_nocollide");
                     }

                     setNever(var6);

                     try {
                        Reflect168.call(var6, "addEntity", var13);
                     } catch (Throwable var8) {
                        Reflect168.call(var6, "addEntry", var14);
                     }
                  } else {
                     setNever(var6);
                  }
               } catch (Throwable var9) {
               }
            }
         }
      }
   }

   private static void setNever(Object var0) {
      if (var0 != null && collisionOption != null && neverStatus != null) {
         try {
            Reflect168.call(var0, "setOption", collisionOption, neverStatus);
         } catch (Throwable var2) {
         }
      }
   }
}
