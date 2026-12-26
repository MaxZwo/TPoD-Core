package de.maxzwo.tpodcore;

public final class Packets526 {
   static final String CONTAINER = "com.comphenix.protocol.events.PacketContainer";

   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   static Object decode(Object var0, Object var1) throws Exception {
      Object var2 = Settings503.stat("com.comphenix.protocol.events.PacketContainer", "deserializeFromBuffer", var0, var1);
      return Settings503.stat("com.comphenix.protocol.events.PacketContainer", "fromPacket", var2);
   }

   public static Object copy(Object var0, Object var1) throws Exception {
      Object var2 = c(var0, "serializeToBuffer");

      try {
         return decode(var1, var2);
      } finally {
         c(var2, "release");
      }
   }

   public static Object mount(Object var0, int var1, int[] var2) throws Exception {
      Object var3 = Settings503.stat("com.comphenix.protocol.events.PacketContainer", "createPacketBuffer");

      try {
         c(var3, "writeVarInt", var1);
         c(var3, "writeVarInt", var2.length);
         int[] var7 = var2;
         int var6 = var2.length;

         for (int var5 = 0; var5 < var6; var5++) {
            int var4 = var7[var5];
            c(var3, "writeVarInt", var4);
         }

         return decode(var0, var3);
      } finally {
         c(var3, "release");
      }
   }
}
