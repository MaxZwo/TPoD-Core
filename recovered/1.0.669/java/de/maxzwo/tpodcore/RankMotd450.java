package de.maxzwo.tpodcore;

import java.util.UUID;

public final class RankMotd450 {
   public static Object dialogButton(String var0, String var1, String var2) throws Exception {
      String[] var3 = var2.split(" ");
      if (var3.length == 3 && var3[0].equals("/adminrangapply")) {
         Object var4 = RankCommands.stat("org.bukkit.Bukkit", "getPlayer", UUID.fromString(var3[1]));
         if (var4 != null && var3[2].equalsIgnoreCase(RankCommands.group(var4))) {
            var0 = "§c§m" + RankCommands.display(var3[2]);
            var1 = "§7Aktueller Rang – bereits ausgewählt";
            return RankCommands.stat(
               "io.papermc.paper.registry.data.dialog.ActionButton", "create", RankCommands.component(var0), RankCommands.component(var1), 150, null
            );
         }
      }

      return RankCommands.dialogButton(var0, var1, var2);
   }
}
