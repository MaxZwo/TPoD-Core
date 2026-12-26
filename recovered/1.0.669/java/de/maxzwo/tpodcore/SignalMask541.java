package de.maxzwo.tpodcore;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SignalMask541 {
   static final Map<SignalMask541.Pos, Object> masks = new ConcurrentHashMap<>();
   static final Set<String> pending = ConcurrentHashMap.newKeySet();
   static Object owner;
   static Object manager;
   static Object listener;

   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   static int n(Object var0, String var1) throws Exception {
      return ((Number)c(var0, var1)).intValue();
   }

   static UUID world(Object var0) throws Exception {
      return (UUID)c(c(var0, "getWorld"), "getUID");
   }

   static SignalMask541.Pos pos(Object var0) throws Exception {
      return new SignalMask541.Pos((UUID)c(c(var0, "getWorld"), "getUID"), n(var0, "getX"), n(var0, "getY"), n(var0, "getZ"));
   }

   static void begin(Object var0, String var1) throws Exception {
      Object var2 = Settings503.stat("org.bukkit.Bukkit", "createBlockData", var1);
      Object var3 = Settings503.stat("com.comphenix.protocol.wrappers.WrappedBlockData", "createData", var2);
      masks.put(pos(var0), var3);
   }

   static void end(Object var0) throws Exception {
      masks.remove(pos(var0));
   }

   static boolean chunk(UUID var0, int var1, int var2) {
      return masks.keySet().stream().anyMatch(var3 -> var3.world.equals(var0) && var3.x >> 4 == var1 && var3.z >> 4 == var2);
   }

   static void later(Runnable var0, long var1) throws Exception {
      c(Settings503.stat("org.bukkit.Bukkit", "getScheduler"), "runTaskLater", owner, var0, var1);
   }

   static void resend(Object var0, UUID var1, int var2, int var3, String var4) {
      try {
         if (!Boolean.TRUE.equals(c(var0, "isOnline")) || !world(var0).equals(var1)) {
            pending.remove(var4);
            return;
         }

         UUID var5 = world(var0);
         if (chunk(var5, var2, var3)) {
            later(() -> resend(var0, var5, var2, var3, var4), 2L);
            return;
         }

         pending.remove(var4);
         c(c(var0, "getWorld"), "refreshChunk", var2, var3);
      } catch (Exception var6) {
         pending.remove(var4);
         PlayerSystems479.error(var6);
      }
   }

   public static void packet(Object var0) {
      try {
         if (masks.isEmpty()) {
            return;
         }

         Object var1 = c(var0, "getPlayer");
         Object var2 = c(var0, "getPacket");
         Object var3 = c(var0, "getPacketType");
         UUID var4 = world(var1);
         String var5 = var3.toString();
         if (var5.contains("MAP_CHUNK")) {
            Object var19 = c(var2, "getIntegers");
            int var21 = ((Number)c(var19, "read", 0)).intValue();
            int var23 = ((Number)c(var19, "read", 1)).intValue();
            if (chunk(var4, var21, var23)) {
               c(var0, "setCancelled", true);
               String var24 = c(var1, "getUniqueId") + ":" + var4 + ":" + var21 + ":" + var23;
               if (pending.add(var24)) {
                  later(() -> {
                     try {
                        if (!world(var1).equals(var4)) {
                           pending.remove(var24);
                           return;
                        }

                        resend(var1, var4, var21, var23, var24);
                     } catch (Exception var6x) {
                        pending.remove(var24);
                        PlayerSystems479.error(var6x);
                     }
                  }, 2L);
               }
            }

            return;
         }

         if (var5.contains("MULTI_BLOCK_CHANGE")) {
            Object var18 = c(c(var2, "getSectionPositions"), "read", 0);
            int var20 = n(var18, "getX");
            int var22 = n(var18, "getY");
            int var9 = n(var18, "getZ");
            short[] var10 = (short[])c(c(var2, "getShortArrays"), "read", 0);
            Object var11 = c(c(var2, "getBlockDataArrays"), "read", 0);
            Object var12 = null;

            for (int var13 = 0; var13 < var10.length; var13++) {
               int var14 = var10[var13] & 4095;
               Object var15 = masks.get(new SignalMask541.Pos(var4, var20 << 4 | var14 >> 8 & 15, var22 << 4 | var14 & 15, var9 << 4 | var14 >> 4 & 15));
               if (var15 != null) {
                  if (var12 == null) {
                     var12 = Packets526.copy(var2, var3);
                     Object var16 = c(c(var12, "getBlockDataArrays"), "read", 0);
                     var11 = Array.newInstance(var16.getClass().getComponentType(), Array.getLength(var16));
                     System.arraycopy(var16, 0, var11, 0, Array.getLength(var16));
                  }

                  Array.set(var11, var13, var15);
               }
            }

            if (var12 != null) {
               c(c(var12, "getBlockDataArrays"), "write", 0, var11);
               c(var0, "setPacket", var12);
            }

            return;
         }

         Object var6 = c(c(var2, "getBlockPositionModifier"), "read", 0);
         Object var7 = masks.get(new SignalMask541.Pos(var4, n(var6, "getX"), n(var6, "getY"), n(var6, "getZ")));
         if (var7 != null) {
            Object var8 = Packets526.copy(var2, var3);
            c(c(var8, "getBlockData"), "write", 0, var7);
            c(var0, "setPacket", var8);
         }
      } catch (Exception var17) {
         PlayerSystems479.error(var17);
      }
   }

   public static void install(Object var0) throws Exception {
      if (listener == null) {
         owner = var0;
         manager = Settings503.stat("com.comphenix.protocol.ProtocolLibrary", "getProtocolManager");
         Class var1 = Class.forName("com.comphenix.protocol.PacketType$Play$Server");
         ArrayList var2 = new ArrayList();

         for (String var3 : List.of("BLOCK_CHANGE", "MULTI_BLOCK_CHANGE", "MAP_CHUNK")) {
            var2.add(var1.getField(var3).get(null));
         }

         Object var6 = Settings503.stat("com.comphenix.protocol.events.ListeningWhitelist", "newBuilder");
         c(var6, "types", var2);
         Object var7 = c(var6, "build");
         Object var5 = Class.forName("com.comphenix.protocol.events.ListeningWhitelist").getField("EMPTY_WHITELIST").get(null);
         listener = PlayerSystems479.proxy("com.comphenix.protocol.events.PacketListener", (var2x, var3x, var4) -> {
            String var5x;
            switch ((var5x = var3x.getName()).hashCode()) {
               case -1877425645:
                  if (var5x.equals("onPacketSending")) {
                     packet(var4[0]);
                     return null;
                  }
                  break;
               case 343940953:
                  if (var5x.equals("onPacketReceiving")) {
                     return null;
                  }
                  break;
               case 687321475:
                  if (var5x.equals("getSendingWhitelist")) {
                     return var7;
                  }
                  break;
               case 710840873:
                  if (var5x.equals("getPlugin")) {
                     return owner;
                  }
                  break;
               case 859478845:
                  if (var5x.equals("getReceivingWhitelist")) {
                     return var5;
                  }
            }

            return PlayerSystems479.objectMethod(var2x, var3x, var4);
         });
         c(manager, "addPacketListener", listener);
      }
   }

   public static void stop() {
      try {
         if (listener != null) {
            c(manager, "removePacketListener", listener);
         }
      } catch (Exception var1) {
         PlayerSystems479.error(var1);
      }

      listener = null;
      masks.clear();
      pending.clear();
   }

   record Pos(UUID world, int x, int y, int z) {
   }
}
