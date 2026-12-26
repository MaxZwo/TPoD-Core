package de.maxzwo.tpodcore;

import java.util.List;
import java.util.function.BiFunction;

public final class Systems517 {
   static Object plugin;
   static boolean installed;

   public static void install(Object var0) throws Exception {
      if (installed) {
         Staff523.install(var0);
      } else {
         plugin = var0;
         Object var1 = Settings503.call(var0, "getConfig");

         for (String var2 : List.of("repair", "ignore", "ignorelist", "unignore")) {
            Settings503.call(var1, "set", "rank-benefits.commands." + var2 + ".prepared-only", false);
         }

         Repair517.defaults(var0);
         Settings503.call(var0, "saveConfig");
         Ignore517.install(var0);
         Repair517.install(var0);
         installed = true;
         Staff523.install(var0);
      }
   }

   static void command(Object var0, String var1, BiFunction<Object, String[], Boolean> var2) throws Exception {
      Object var3 = Settings503.call(var0, "getCommand", var1);
      if (var3 != null) {
         Settings503.call(
            var3,
            "setExecutor",
            PlayerSystems479.proxy(
               "org.bukkit.command.CommandExecutor",
               (var1x, var2x, var3x) -> var2x.getName().equals("onCommand")
                  ? var2.apply(var3x[0], (String[])var3x[3])
                  : PlayerSystems479.objectMethod(var1x, var2x, var3x)
            )
         );
      }
   }
}
