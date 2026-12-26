package de.maxzwo.tpodcore;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class Staff525 {
   static final Map<UUID, Boolean> hiddenBefore = new HashMap<>();
   static Object protocol;

   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   static Object manager() throws Exception {
      if (protocol == null) {
         protocol = Settings503.stat("com.comphenix.protocol.ProtocolLibrary", "getProtocolManager");
      }

      Staff527.install(protocol);
      return protocol;
   }

   static void visibility(Object var0, boolean var1) throws Exception {
      Object var2 = Staff524.api;
      if (var2 != null) {
         Object var3 = c(var2, "getNameTagManager");
         Object var4 = c(var2, "getPlayer", Staff523.id(var0));
         if (var3 != null && var4 != null) {
            UUID var5 = Staff523.id(var0);
            if (var1) {
               if (!hiddenBefore.containsKey(var5)) {
                  hiddenBefore.put(var5, Boolean.TRUE.equals(c(var3, "hasHiddenNameTag", var4)));
               }

               c(var3, "hideNameTag", var4);
            } else {
               Boolean var6 = hiddenBefore.remove(var5);
               if (Boolean.FALSE.equals(var6)) {
                  c(var3, "showNameTag", var4);
               }
            }
         }
      }
   }

   public static void remove(UUID var0) {
      try {
         Object var1 = Settings503.stat("org.bukkit.Bukkit", "getPlayer", var0);
         if (var1 != null) {
            visibility(var1, false);
         } else {
            hiddenBefore.remove(var0);
         }
      } catch (Exception var2) {
         PlayerSystems479.error(var2);
      }
   }

   public static String text(Object var0) throws Exception {
      return Stream532.labelText(var0);
   }

   static void mount(Object var0, Object var1, Object var2) throws Exception {
      Object var3 = Class.forName("com.comphenix.protocol.PacketType$Play$Server").getField("MOUNT").get(null);
      List var4 = (List)c(var0, "getPassengers");
      int[] var5 = new int[var4.size() + 1];

      for (int var6 = 0; var6 < var4.size(); var6++) {
         var5[var6] = ((Number)c(var4.get(var6), "getEntityId")).intValue();
      }

      var5[var5.length - 1] = ((Number)c(var1, "getEntityId")).intValue();
      int var10 = ((Number)c(var1, "getEntityId")).intValue();
      UUID var7 = Staff523.id(var2);
      Staff527.owners.put(var10, ((Number)c(var0, "getEntityId")).intValue());
      String var8 = c(var0, "getEntityId") + ":" + Arrays.toString(var5);
      if (Staff527.shouldMount(var10, var7, var8)) {
         Object var9 = Packets526.mount(var3, ((Number)c(var0, "getEntityId")).intValue(), var5);
         c(manager(), "sendServerPacket", var2, var9);
         Staff527.didMount(var10, var7, var8);
      }
   }

   public static void attach(Object var0, Object var1, Collection<?> var2) throws Exception {
      manager();
      visibility(var0, true);
      Staff527.track(((Number)c(var1, "getEntityId")).intValue());
      int var3 = ((Number)c(var1, "getEntityId")).intValue();
      String var4 = text(var0);
      if (!var4.equals(Staff527.texts.get(var3))) {
         c(var1, "text", Dialogs501.c(var4));
         Staff527.texts.put(var3, var4);
         Staff528.position(var1, var0);
      }

      for (Object var5 : var2) {
         boolean var7 = (!Staff523.active(var0) || Staff523.staff(var5))
            && !Objects.equals(Staff523.id(var5), Staff523.id(var0))
            && Boolean.TRUE.equals(c(var5, "canSee", var0));
         if (var7) {
            c(var5, "showEntity", Staff523.plugin, var1);
            mount(var0, var1, var5);
         } else {
            Staff527.hide(((Number)c(var1, "getEntityId")).intValue(), Staff523.id(var5));
            c(var5, "hideEntity", Staff523.plugin, var1);
         }
      }
   }

   public static void setup(Object var0) throws Exception {
      c(var0, "setTeleportDuration", 0);
      c(var0, "setInterpolationDuration", 0);
      Object var1 = c(var0, "getTransformation");
      Object var2 = c(var1, "getTranslation");
      c(var2, "set", 0.0F, 0.225F, 0.0F);
      c(var0, "setTransformation", var1);
   }
}
