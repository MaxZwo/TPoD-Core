package de.maxzwo.tpodcore;

import java.util.UUID;

public final class RankRestrictions451 {
   public static boolean blockShow(Object var0, String var1) throws Exception {
      Object var2 = RankCommands.player(var1);
      if (var2 != null && RankCommands.call(var0, "getUniqueId").equals(RankCommands.call(var2, "getUniqueId"))) {
         RankCommands.msg(var0, "§cDu kannst deinen eigenen Rang nicht verändern!");
         return true;
      } else {
         return false;
      }
   }

   public static boolean blockApply(Object var0, String[] var1) throws Exception {
      if (var1 != null && var1.length == 2) {
         UUID var2;
         try {
            var2 = UUID.fromString(var1[0]);
         } catch (IllegalArgumentException var4) {
            return false;
         }

         if (var2.equals(RankCommands.call(var0, "getUniqueId"))) {
            RankCommands.msg(var0, "§cDu kannst deinen eigenen Rang nicht verändern!");
            return true;
         } else {
            Object var3 = RankCommands.stat("org.bukkit.Bukkit", "getPlayer", var2);
            if (var3 != null && var1[1].equalsIgnoreCase(RankCommands.group(var3))) {
               RankCommands.msg(var0, "§cDieser Spieler hat diesen Rang bereits!");
               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }
}
