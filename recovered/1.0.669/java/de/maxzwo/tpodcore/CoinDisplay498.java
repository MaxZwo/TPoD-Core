package de.maxzwo.tpodcore;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class CoinDisplay498 {
   private static volatile Map<UUID, Double> balances = Map.of();

   public static void refresh() {
      try {
         HashMap var0 = new HashMap();
         Object var1 = RankCommands.call(ResourcePack490.plugin, "economy");

         for (Object var2 : (Collection)RankCommands.stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
            UUID var4 = (UUID)RankCommands.call(var2, "getUniqueId");
            Object var5 = RankCommands.call(var1, "balance", var4, RankCommands.call(var2, "getName"), "muenzen");
            if (var5 instanceof Number) {
               var0.put(var4, ((Number)var5).doubleValue());
            }
         }

         balances = Map.copyOf(var0);
      } catch (Exception var6) {
         ResourcePack490.warnOnce("coin-display", var6);
      }
   }

   public static String icon(Object var0) {
      try {
         double var1 = balances.getOrDefault((UUID)RankCommands.call(var0, "getUniqueId"), 0.0);
         return ResourcePack490.currentPack(var0) ? "§r§f" + (var1 >= 1000000.0 ? "\ue325" : "\ue301") + "§r" : "§e⛂";
      } catch (Exception var3) {
         return "§e⛂";
      }
   }
}
