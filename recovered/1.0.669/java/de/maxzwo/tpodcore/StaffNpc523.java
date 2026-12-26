package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class StaffNpc523 {
   static Object npcPlugin;
   static Object manager;
   static Object listener;
   static boolean warned;
   static final Map<Integer, byte[]> poses = new ConcurrentHashMap<>();

   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   public static void install(Object var0) {
      try {
         Object var1 = Settings503.stat("org.bukkit.Bukkit", "getPluginManager");
         npcPlugin = c(var1, "getPlugin", "FancyNpcs");
         Object var2 = c(var1, "getPlugin", "ProtocolLib");
         if (npcPlugin == null || var2 == null || !Boolean.TRUE.equals(c(npcPlugin, "isEnabled")) || !Boolean.TRUE.equals(c(var2, "isEnabled"))) {
            return;
         }

         manager = Settings503.stat("com.comphenix.protocol.ProtocolLibrary", "getProtocolManager");
         Class var3 = Class.forName("com.comphenix.protocol.PacketType$Play$Server");
         ArrayList var4 = new ArrayList();

         for (String var5 : List.of("ENTITY_LOOK", "ENTITY_HEAD_ROTATION", "REL_ENTITY_MOVE_LOOK")) {
            var4.add(var3.getField(var5).get(null));
         }

         Object var9 = Settings503.stat("com.comphenix.protocol.events.ListeningWhitelist", "newBuilder");
         c(var9, "types", var4);
         Object var10 = c(var9, "build");
         Object var7 = Class.forName("com.comphenix.protocol.events.ListeningWhitelist").getField("EMPTY_WHITELIST").get(null);
         listener = PlayerSystems479.proxy("com.comphenix.protocol.events.PacketListener", (var3x, var4x, var5x) -> {
            String var6;
            switch ((var6 = var4x.getName()).hashCode()) {
               case -1877425645:
                  if (var6.equals("onPacketSending")) {
                     apply(var5x[0]);
                     return null;
                  }
                  break;
               case 343940953:
                  if (var6.equals("onPacketReceiving")) {
                     return null;
                  }
                  break;
               case 687321475:
                  if (var6.equals("getSendingWhitelist")) {
                     return var10;
                  }
                  break;
               case 710840873:
                  if (var6.equals("getPlugin")) {
                     return var0;
                  }
                  break;
               case 859478845:
                  if (var6.equals("getReceivingWhitelist")) {
                     return var7;
                  }
            }

            return PlayerSystems479.objectMethod(var3x, var4x, var5x);
         });
         c(manager, "addPacketListener", listener);
         refresh();
      } catch (Exception var8) {
         warn(var8);
      }
   }

   static void warn(Exception var0) {
      if (!warned) {
         warned = true;
         PlayerSystems479.error(var0);
      }
   }

   public static void refresh() {
      if (npcPlugin != null && manager != null) {
         try {
            Object var0;
            try {
               var0 = c(npcPlugin, "getNpcManager");
            } catch (Exception var8) {
               var0 = c(npcPlugin, "getNpcManagerImpl");
            }

            HashMap var1 = new HashMap();

            for (Object var2 : (Collection)c(var0, "getAllNpcs")) {
               Object var4 = c(c(var2, "getData"), "getLocation");
               if (var4 != null) {
                  int var5 = ((Number)c(var2, "getEntityId")).intValue();
                  float var6 = ((Number)c(var4, "getYaw")).floatValue();
                  float var7 = ((Number)c(var4, "getPitch")).floatValue();
                  var1.put(var5, new byte[]{angle(var6), angle(var7)});
               }
            }

            poses.putAll(var1);
            poses.keySet().retainAll(var1.keySet());
         } catch (Exception var9) {
            warn(var9);
         }
      }
   }

   static byte angle(float var0) {
      return (byte)Math.floor(var0 * 256.0 / 360.0);
   }

   public static void apply(Object var0) {
      try {
         if (!Staff523.active(c(var0, "getPlayer"))) {
            return;
         }

         Object var1 = c(var0, "getPacket");
         int var2 = ((Number)c(c(var1, "getIntegers"), "read", 0)).intValue();
         byte[] var3 = poses.get(var2);
         if (var3 == null) {
            return;
         }

         Object var4 = Packets526.copy(var1, c(var0, "getPacketType"));
         Object var5 = c(var4, "getBytes");
         int var6 = ((Number)c(var5, "size")).intValue();
         if (var6 < 1) {
            return;
         }

         c(var5, "write", 0, var3[0]);
         if (var6 > 1) {
            c(var5, "write", 1, var3[1]);
         }

         c(var0, "setPacket", var4);
      } catch (Exception var7) {
         warn(var7);
      }
   }

   public static void stop() {
      try {
         if (manager != null && listener != null) {
            c(manager, "removePacketListener", listener);
         }
      } catch (Exception var1) {
         warn(var1);
      }

      poses.clear();
      listener = null;
      manager = null;
      npcPlugin = null;
   }
}
