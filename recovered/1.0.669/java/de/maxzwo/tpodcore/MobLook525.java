package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class MobLook525 {
   static final Map<UUID, MobLook525.Entry> entries = new HashMap<>();
   static Object goals;
   static Object key;
   static boolean warned;

   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   static boolean nearby(Object var0) throws Exception {
      Object var1 = c(var0, "getTarget");
      if (var1 != null && !Staff523.active(var1)) {
         return false;
      }

      for (Object var2 : (Collection)c(var0, "getNearbyEntities", 10.0, 6.0, 10.0)) {
         if (Staff523.active(var2)) {
            return true;
         }
      }

      return false;
   }

   static void install(Object var0) throws Exception {
      UUID var1 = Staff523.id(var0);
      if (!entries.containsKey(var1)) {
         float var2 = ((Number)c(c(var0, "getLocation"), "getYaw")).floatValue();
         float var3 = ((Number)c(c(var0, "getLocation"), "getPitch")).floatValue();
         Object var4 = PlayerSystems479.proxy("com.destroystokyo.paper.entity.ai.Goal", (var3x, var4x, var5) -> {
            String var6;
            switch ((var6 = var4x.getName()).hashCode()) {
               case -1249358039:
                  if (var6.equals("getKey")) {
                     return key;
                  }
                  break;
               case 3540994:
                  if (var6.equals("stop")) {
                     return null;
                  }
                  break;
               case 3559837:
                  if (var6.equals("tick")) {
                     look(var0, var2, var3);
                     return null;
                  }
                  break;
               case 109757538:
                  if (var6.equals("start")) {
                     return null;
                  }
                  break;
               case 1497754566:
                  if (var6.equals("shouldActivate")) {
                     return nearby(var0);
                  }
                  break;
               case 1669871826:
                  if (var6.equals("shouldStayActive")) {
                     return nearby(var0);
                  }
                  break;
               case 1966669507:
                  if (var6.equals("getTypes")) {
                     return EnumSet.of(Enum.valueOf((Class<Enum<?>>)Class.forName("com.destroystokyo.paper.entity.ai.GoalType"), "LOOK"));
                  }
            }

            return PlayerSystems479.objectMethod(var3x, var4x, var5);
         });
         c(goals, "addGoal", var0, 0, var4);
         entries.put(var1, new MobLook525.Entry(var0, var4));
      }
   }

   static void look(Object var0, float var1, float var2) throws Exception {
      Object var3 = null;
      double var4 = Double.MAX_VALUE;
      Object var6 = c(var0, "getLocation");

      for (Object var7 : (Collection)c(var0, "getNearbyEntities", 10.0, 6.0, 10.0)) {
         if (Class.forName("org.bukkit.entity.Player").isInstance(var7) && !Staff523.active(var7)) {
            double var9 = ((Number)c(var6, "distanceSquared", c(var7, "getLocation"))).doubleValue();
            if (var9 < var4) {
               var4 = var9;
               var3 = var7;
            }
         }
      }

      scrubBrain(var0);
      if (var3 != null) {
         c(var0, "lookAt", var3);
      } else {
         Object var11 = c(var0, "getHandle");
         c(var11, "setYHeadRot", var1);
         c(var11, "setXRot", var2);
      }
   }

   static void scrubBrain(Object var0) {
      try {
         Object var1 = c(c(var0, "getHandle"), "getBrain");
         Class var2 = Class.forName("net.minecraft.world.entity.ai.memory.MemoryModuleType");

         for (String var3 : List.of("LOOK_TARGET", "INTERACTION_TARGET", "ATTACK_TARGET")) {
            Object var5 = var2.getField(var3).get(null);
            Object var6 = c(var1, "getMemory", var5);
            if (var6 instanceof Optional && !((Optional)var6).isEmpty()) {
               Object var7 = ((Optional)var6).get();
               boolean var8 = nativeVanished(var7);
               if (!var8) {
                  for (Class var9 = var7.getClass(); var9 != null && var9 != Object.class; var9 = var9.getSuperclass()) {
                     Field[] var13;
                     int var12 = (var13 = var9.getDeclaredFields()).length;

                     for (int var11 = 0; var11 < var12; var11++) {
                        Field var10 = var13[var11];
                        if (!Modifier.isStatic(var10.getModifiers()) && !var10.getType().isPrimitive()) {
                           var10.setAccessible(true);
                           if (nativeVanished(var10.get(var7))) {
                              var8 = true;
                           }
                        }
                     }
                  }
               }

               if (var8) {
                  c(var1, "eraseMemory", var5);
               }
            }
         }
      } catch (Exception var14) {
      }
   }

   static boolean nativeVanished(Object var0) {
      if (var0 == null) {
         return false;
      }

      try {
         return Staff523.vanished.contains((UUID)c(var0, "getUUID"));
      } catch (Exception var1) {
         return false;
      }
   }

   public static void refresh() {
      try {
         if (goals == null) {
            goals = Settings503.stat("org.bukkit.Bukkit", "getMobGoals");
            Object var0 = Class.forName("org.bukkit.NamespacedKey")
               .getConstructor(Class.forName("org.bukkit.plugin.Plugin"), String.class)
               .newInstance(Staff523.plugin, "vanish_look");
            key = Settings503.stat("com.destroystokyo.paper.entity.ai.GoalKey", "of", Class.forName("org.bukkit.entity.Mob"), var0);
         }

         HashSet var7 = new HashSet();

         for (Object var1 : Staff523.players()) {
            if (Staff523.active(var1)) {
               for (Object var3 : (Collection)c(var1, "getNearbyEntities", 12.0, 8.0, 12.0)) {
                  if (Class.forName("org.bukkit.entity.Mob").isInstance(var3)) {
                     var7.add(Staff523.id(var3));
                     install(var3);
                     scrubBrain(var3);
                     Object var5 = c(var3, "getTarget");
                     if (Staff523.active(var5)) {
                        c(var3, "setTarget");
                     }
                  }
               }
            }
         }

         for (UUID var8 : new HashSet<>(entries.keySet())) {
            if (!var7.contains(var8)) {
               MobLook525.Entry var10 = entries.remove(var8);
               c(goals, "removeGoal", var10.mob, var10.goal);
            }
         }
      } catch (Exception var6) {
         if (!warned) {
            warned = true;
            PlayerSystems479.error(var6);
         }
      }
   }

   public static void stop() {
      for (MobLook525.Entry var0 : entries.values()) {
         try {
            c(goals, "removeGoal", var0.mob, var0.goal);
         } catch (Exception var3) {
            PlayerSystems479.error(var3);
         }
      }

      entries.clear();
   }

   record Entry(Object mob, Object goal) {
   }
}
