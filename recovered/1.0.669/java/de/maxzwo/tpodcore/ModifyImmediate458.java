package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Map;

public final class ModifyImmediate458 {
   public static void refresh(Object var0) {
      try {
         Object var16 = RankCommands.stat("com.sk89q.worldguard.WorldGuard", "getInstance");
         Object var17 = RankCommands.call(RankCommands.call(var16, "getPlatform"), "getSessionManager");
         Object var3 = RankCommands.stat("com.sk89q.worldguard.bukkit.WorldGuardPlugin", "inst");
         Object var4 = RankCommands.call(var3, "wrapPlayer", var0);
         RankCommands.call(var17, "get", var4);
         Field var5 = null;

         for (Class var6 = var17.getClass(); var6 != null; var6 = var6.getSuperclass()) {
            try {
               var5 = var6.getDeclaredField("bypassCache");
               break;
            } catch (NoSuchFieldException var13) {
            }
         }

         if (var5 == null) {
            throw new NoSuchFieldException("WorldGuard bypassCache");
         }

         var5.setAccessible(true);
         Object var18 = var5.get(var17);
         Map var7 = (Map)RankCommands.call(var18, "asMap");
         Object var8 = RankCommands.call(var0, "getUniqueId");

         for (Object var9 : new ArrayList(var7.keySet())) {
            Object var11 = RankCommands.call(var9, "getPlayer");
            if (var8.equals(RankCommands.call(var11, "getUniqueId"))) {
               var7.remove(var9);
            }
         }
      } catch (ClassNotFoundException var14) {
      } catch (Exception var15) {
         Exception var1 = var15;

         try {
            Object var2 = RankCommands.stat("org.bukkit.Bukkit", "getLogger");
            RankCommands.call(var2, "warning", "TPoD /modify: WorldGuard-Cache konnte nicht sofort erneuert werden: " + var1);
         } catch (Exception var12) {
         }
      }
   }
}
