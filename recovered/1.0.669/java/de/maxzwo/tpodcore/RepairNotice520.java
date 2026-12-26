package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class RepairNotice520 {
   static boolean installed;
   public static final String COMMAND = "repariernachricht";

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   public static void show(Object var0) {
      Notices605.repair(var0);
   }

   public static Object item(String var0, String var1, List<String> var2, Object var3) throws Exception {
      Object var4 = Ui501.item(var0, var1, var2);
      if (var0.equals("BEACON")) {
         Object var5 = call(var4, "getItemMeta");
         call(var5, "setEnchantmentGlintOverride", Repair517.remaining(var3) == 0L);
         call(var4, "setItemMeta", var5);
      }

      return var4;
   }

   static boolean hidden(String var0) {
      return var0.substring(var0.lastIndexOf(58) + 1).equalsIgnoreCase("repariernachricht");
   }

   public static List<CommandBook481.Entry> filter(List<CommandBook481.Entry> var0) {
      ArrayList var1 = new ArrayList(var0);
      var1.removeIf(var0x -> hidden(var0x.command()));
      return var1;
   }

   public static void install(Object var0) throws Exception {
      if (!installed) {
         Object var1 = call(var0, "getCommand", "repariernachricht");
         if (var1 != null) {
            call(var1, "setExecutor", PlayerSystems479.proxy("org.bukkit.command.CommandExecutor", (var0x, var1x, var2) -> {
               if (!var1x.getName().equals("onCommand")) {
                  return PlayerSystems479.objectMethod(var0x, var1x, var2);
               }

               Object var3 = var2[0];
               if (Class.forName("org.bukkit.entity.Player").isInstance(var3)) {
                  show(var3);
               } else {
                  PlayerSystems479.msg(var3, "Dieser Befehl wird vom NPC als Spieler ausgeführt.");
               }

               return true;
            }));
            call(
               var1,
               "setTabCompleter",
               PlayerSystems479.proxy(
                  "org.bukkit.command.TabCompleter",
                  (var0x, var1x, var2) -> var1x.getName().equals("onTabComplete") ? List.of() : PlayerSystems479.objectMethod(var0x, var1x, var2)
               )
            );
         }

         PlayerSystems479.event("org.bukkit.event.player.PlayerCommandSendEvent", var0x -> {
            try {
               Collection var1x = (Collection)call(var0x, "getCommands");
               var1x.removeIf(RepairNotice520::hidden);
            } catch (Exception var2) {
               PlayerSystems479.error(var2);
            }
         });
         installed = true;
      }
   }
}
