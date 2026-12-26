package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class CommandVisibility615 implements Listener {
   static boolean hidden(String var0) {
      return var0.substring(var0.lastIndexOf(58) + 1).equalsIgnoreCase("inventar");
   }

   public static List<?> filter(List<?> var0) {
      ArrayList var1 = new ArrayList();

      for (Object var3 : var0) {
         try {
            Method var4 = var3.getClass().getDeclaredMethod("command");
            var4.setAccessible(true);
            String var5 = String.valueOf(var4.invoke(var3));
            if (!var5.equalsIgnoreCase("smaragdgrünumwandler")) {
               var1.add(var3);
            }
         } catch (Exception var6) {
            var1.add(var3);
         }
      }

      return var1;
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void commands(PlayerCommandSendEvent var1) {
      var1.getCommands().removeIf(CommandVisibility615::hidden);
   }

   static void install(JavaPlugin var0) {
      Bukkit.getPluginManager().registerEvents(new CommandVisibility615(), var0);
   }
}
