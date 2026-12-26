package de.maxzwo.tpodcore;

import java.util.List;

public final class LobbyShowcaseSystem173 {
   private static final String TAG = "tpod_lobby_showcase_177";
   private static Object plugin;

   private LobbyShowcaseSystem173() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      schedule(20L);
      schedule(100L);
      schedule(300L);
      CoreSystems168.log("[177] Lobby-Vitrinen: Mehrfach-Cleanup gegen alte Doppel-ArmorStands aktiviert.");
   }

   public static synchronized void rebuild() throws Exception {
      String var0 = Reflect168.cfg(plugin, "lobby-showcases.world", "Lobby");
      ClassLoader var1 = plugin.getClass().getClassLoader();
      Class var2 = Class.forName("org.bukkit.Bukkit", true, var1);
      Object var3 = Reflect168.callStatic(var2, "getWorld", var0);
      if (var3 != null) {
         removeAllRelevant(var3);

         for (double[] var5 : locations()) {
            spawn(var3, var5[0], var5[1] - 1.90625, var5[2], "BEACON");
            spawn(var3, var5[0], var5[1] - 1.28125, var5[2], "PURPLE_STAINED_GLASS");
         }
      }
   }

   private static void schedule(long var0) throws Exception {
      Class var2 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
      Object var3 = Reflect168.callStatic(var2, "getScheduler");
      Runnable var4 = () -> {
         try {
            rebuild();
         } catch (Throwable var1) {
            CoreSystems168.log("[177] Vitrinen-Rebuild Fehler: " + CoreSystems168.root(var1));
         }
      };
      Reflect168.call(var3, "runTaskLater", plugin, var4, var0);
   }

   private static void removeAllRelevant(Object var0) {
      try {
         Object var1 = Reflect168.call(var0, "getEntities");
         if (!(var1 instanceof Iterable)) {
            return;
         }

         for (Object var4 : (Iterable)var1) {
            try {
               if (relevant(var4)) {
                  Reflect168.call(var4, "remove");
               }
            } catch (Throwable var6) {
            }
         }
      } catch (Throwable var7) {
      }
   }

   private static boolean relevant(Object var0) throws Exception {
      if (!"ARMOR_STAND".equals(String.valueOf(Reflect168.call(var0, "getType")))) {
         return false;
      }

      Object var1 = Reflect168.call(var0, "getLocation");
      double var2 = ((Number)Reflect168.call(var1, "getX")).doubleValue();
      double var4 = ((Number)Reflect168.call(var1, "getY")).doubleValue();
      double var6 = ((Number)Reflect168.call(var1, "getZ")).doubleValue();
      boolean var8 = false;

      for (double[] var10 : locations()) {
         if (Math.abs(var2 - var10[0]) < 0.55 && Math.abs(var6 - var10[2]) < 0.55 && var4 > 59.0 && var4 < 65.5) {
            var8 = true;
            break;
         }
      }

      if (!var8) {
         return false;
      }

      Object var12 = Reflect168.call(var0, "getEquipment");
      Object var13 = Reflect168.call(var12, "getHelmet");
      if (var13 == null) {
         return false;
      }

      String var11 = String.valueOf(Reflect168.call(var13, "getType"));
      return var11.equals("BEACON") || var11.equals("PURPLE_STAINED_GLASS");
   }

   private static void spawn(Object var0, double var1, double var3, double var5, String var7) throws Exception {
      ClassLoader var8 = plugin.getClass().getClassLoader();
      Class var9 = Class.forName("org.bukkit.World", true, var8);
      Class var10 = Class.forName("org.bukkit.Location", true, var8);
      Class var11 = Class.forName("org.bukkit.entity.EntityType", true, var8);
      Class var12 = Class.forName("org.bukkit.Material", true, var8);
      Class var13 = Class.forName("org.bukkit.inventory.ItemStack", true, var8);
      Object var14 = var10.getConstructor(var9, double.class, double.class, double.class).newInstance(var0, var1, var3, var5);
      Enum var15 = Enum.valueOf(var11.asSubclass(Enum.class), "ARMOR_STAND");
      Object var16 = Reflect168.call(var0, "spawnEntity", var14, var15);
      safe(var16, "setVisible", false);
      safe(var16, "setGravity", false);
      safe(var16, "setInvulnerable", true);
      safe(var16, "setMarker", true);
      safe(var16, "setBasePlate", false);
      safe(var16, "setArms", false);
      safe(var16, "setSmall", false);
      safe(var16, "setPersistent", true);
      safe(var16, "setCollidable", false);

      try {
         Reflect168.call(var16, "addScoreboardTag", "tpod_lobby_showcase_177");
      } catch (Throwable var20) {
      }

      Enum var17 = Enum.valueOf(var12.asSubclass(Enum.class), var7);
      Object var18 = var13.getConstructor(var12).newInstance(var17);
      Object var19 = Reflect168.call(var16, "getEquipment");
      Reflect168.call(var19, "setHelmet", var18);
   }

   private static void safe(Object var0, String var1, Object var2) {
      try {
         Reflect168.call(var0, var1, var2);
      } catch (Throwable var4) {
      }
   }

   private static List<double[]> locations() {
      return List.of(
         new double[]{52.5, 63.0, 24.5},
         new double[]{52.5, 63.0, 28.5},
         new double[]{48.5, 63.0, 28.5},
         new double[]{48.5, 63.0, 24.5},
         new double[]{44.5, 63.0, 28.5},
         new double[]{44.5, 63.0, 24.5},
         new double[]{39.5, 63.0, 28.5},
         new double[]{39.5, 63.0, 24.5},
         new double[]{35.5, 63.0, 28.5},
         new double[]{35.5, 63.0, 24.5},
         new double[]{35.5, 63.0, 32.5},
         new double[]{35.5, 63.0, 36.5},
         new double[]{35.5, 63.0, 40.5}
      );
   }
}
