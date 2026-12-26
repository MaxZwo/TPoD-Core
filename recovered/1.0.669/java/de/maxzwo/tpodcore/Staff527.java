package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public final class Staff527 {
   static final Map<Integer, Map<UUID, String>> mounted = new ConcurrentHashMap<>();
   static final Map<Integer, Integer> owners = new ConcurrentHashMap<>();
   static final Map<Integer, String> texts = new ConcurrentHashMap<>();
   static final Map<Class<?>, Field> ids600 = new ConcurrentHashMap<>();
   static Object listener;
   static Object manager;
   static boolean installed;

   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   public static void install(Object var0) throws Exception {
      if (!installed) {
         manager = var0;
         Class var1 = Class.forName("com.comphenix.protocol.PacketType$Play$Server");
         ArrayList var2 = new ArrayList();

         for (String var4 : List.of("ENTITY_TELEPORT", "ENTITY_POSITION_SYNC", "REL_ENTITY_MOVE", "REL_ENTITY_MOVE_LOOK", "ENTITY_LOOK", "SPAWN_ENTITY")) {
            try {
               var2.add(var1.getField(var4).get(null));
            } catch (NoSuchFieldException var6) {
            }
         }

         Object var7 = Settings503.stat("com.comphenix.protocol.events.ListeningWhitelist", "newBuilder");
         c(var7, "types", var2);
         Object var8 = c(var7, "build");
         Object var5 = Class.forName("com.comphenix.protocol.events.ListeningWhitelist").getField("EMPTY_WHITELIST").get(null);
         listener = PlayerSystems479.proxy("com.comphenix.protocol.events.PacketListener", (var2x, var3, var4x) -> {
            switch (var3.getName()) {
               case "getPlugin":
                  return Staff523.plugin;
               case "getSendingWhitelist":
                  return var8;
               case "getReceivingWhitelist":
                  return var5;
               case "onPacketSending":
                  packet(var4x[0]);
                  return null;
               case "onPacketReceiving":
                  return null;
               default:
                  return PlayerSystems479.objectMethod(var2x, var3, var4x);
            }
         });
         c(manager, "addPacketListener", listener);
         installed = true;
      }
   }

   public static Map<UUID, String> track(int var0) {
      return mounted.computeIfAbsent(var0, var0x -> new ConcurrentHashMap<>());
   }

   static boolean positionPacket(Object var0) {
      if (var0 == null) {
         return false;
      }

      String var1 = var0.getClass().getName();
      return var1.endsWith(".ClientboundTeleportEntityPacket")
         || var1.endsWith(".ClientboundEntityPositionSyncPacket")
         || var1.endsWith(".ClientboundAddEntityPacket")
         || var1.contains(".ClientboundMoveEntityPacket$");
   }

   static int entityId(Object var0) throws Exception {
      Field var1 = ids600.get(var0.getClass());
      if (var1 == null) {
         for (Class var2 = var0.getClass(); var2 != null && var1 == null; var2 = var2.getSuperclass()) {
            for (String var4 : List.of("id", "entityId")) {
               try {
                  Field var5 = var2.getDeclaredField(var4);
                  if (var5.getType() == int.class) {
                     var5.setAccessible(true);
                     var1 = var5;
                     break;
                  }
               } catch (NoSuchFieldException var6) {
               }
            }
         }

         if (var1 == null) {
            throw new NoSuchFieldException("Entity-ID in " + var0.getClass().getName());
         }

         ids600.put(var0.getClass(), var1);
      }

      return var1.getInt(var0);
   }

   public static void packet(Object var0) {
      try {
         Object var1 = c(var0, "getPacket");
         Object var2 = c(var1, "getHandle");
         if (!positionPacket(var2)) {
            return;
         }

         int var3 = entityId(var2);
         UUID var4 = Staff523.id(c(var0, "getPlayer"));
         boolean var5 = var2.getClass().getName().endsWith(".ClientboundAddEntityPacket");
         if (var5) {
            Map var11 = mounted.get(var3);
            if (var11 != null) {
               var11.remove(var4);
            }

            for (Entry var8 : owners.entrySet()) {
               if ((Integer)var8.getValue() == var3) {
                  Map var9 = mounted.get(var8.getKey());
                  if (var9 != null) {
                     var9.remove(var4);
                  }
               }
            }

            return;
         }

         Map var6 = mounted.get(var3);
         if (var6 != null && var6.containsKey(var4)) {
            c(var0, "setCancelled", true);
         }
      } catch (Exception var10) {
         PlayerSystems479.error(var10);
      }
   }

   public static boolean shouldMount(int var0, UUID var1, String var2) {
      return !var2.equals(track(var0).get(var1));
   }

   public static void didMount(int var0, UUID var1, String var2) {
      track(var0).put(var1, var2);
   }

   public static void hide(int var0, UUID var1) {
      Map var2 = mounted.get(var0);
      if (var2 != null) {
         var2.remove(var1);
      }
   }

   public static void remove(Object var0) {
      try {
         int var1 = ((Number)c(var0, "getEntityId")).intValue();
         mounted.remove(var1);
         owners.remove(var1);
         texts.remove(var1);
      } catch (Exception var2) {
         PlayerSystems479.error(var2);
      }
   }
}
