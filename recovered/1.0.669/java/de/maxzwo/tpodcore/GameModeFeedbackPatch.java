package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class GameModeFeedbackPatch implements Listener, CommandExecutor, TabCompleter {
   private final JavaPlugin plugin;
   private static final Map<UUID, Long> AFK_SUPPRESS = new ConcurrentHashMap<>();

   public GameModeFeedbackPatch(JavaPlugin var1) {
      this.plugin = var1;
      PluginCommand var2 = var1.getCommand("gamemode");
      if (var2 != null) {
         var2.setExecutor(this);
         var2.setTabCompleter(this);
      }
   }

   @EventHandler
   public void onGameModeChange(PlayerGameModeChangeEvent var1) {
      Player var2 = var1.getPlayer();
      String var3 = actionBarText(var1.getNewGameMode());
      this.sendLater(var2, var3, 1L);
      this.sendLater(var2, var3, 3L);
      this.sendLater(var2, var3, 6L);
      this.sendLater(var2, var3, 10L);
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player var5)) {
         var1.sendMessage(FriendChat482.string(var1, color("&cDieser Befehl kann nur als Spieler verwendet werden.")));
         return true;
      } else if (var4.length != 1) {
         var5.sendMessage(FriendChat482.string(var5, color("&cBenutze: &e/" + var3 + " <0|1|2|3|survival|creative|adventure|spectator>")));
         return true;
      } else {
         GameMode var6 = parseMode(var4[0]);
         if (var6 == null) {
            var5.sendMessage(FriendChat482.string(var5, color("&cUnbekannter Spielmodus. &7Nutze &e0, 1, 2, 3 &7oder den Namen des Spielmodus.")));
            return true;
         } else {
            var5.setGameMode(var6);
            var5.sendActionBar(color(actionBarText(var6)));
            return true;
         }
      }
   }

   public List<String> onTabComplete(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var4.length != 1) {
         return Collections.emptyList();
      }

      String var5 = var4[0].toLowerCase(Locale.ROOT);
      List var6 = Arrays.asList("0", "1", "2", "3", "survival", "creative", "adventure", "spectator");
      ArrayList var7 = new ArrayList();

      for (String var9 : var6) {
         if (var9.startsWith(var5)) {
            var7.add(var9);
         }
      }

      return var7;
   }

   private static GameMode parseMode(String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT);
      if (var1.equals("0") || var1.equals("survival") || var1.equals("ueberleben") || var1.equals("überleben")) {
         return GameMode.SURVIVAL;
      } else if (var1.equals("1") || var1.equals("creative") || var1.equals("kreativ") || var1.equals("kreative")) {
         return GameMode.CREATIVE;
      } else if (var1.equals("2") || var1.equals("adventure") || var1.equals("abenteuer")) {
         return GameMode.ADVENTURE;
      } else {
         return !var1.equals("3") && !var1.equals("spectator") && !var1.equals("zuschauer") ? null : GameMode.SPECTATOR;
      }
   }

   private static String actionBarText(GameMode var0) {
      return "&eSpielmodus &8» &a" + pretty(var0);
   }

   private static String pretty(GameMode var0) {
      if (var0 == GameMode.CREATIVE) {
         return "Kreativ";
      } else if (var0 == GameMode.ADVENTURE) {
         return "Abenteuer";
      } else {
         return var0 == GameMode.SPECTATOR ? "Zuschauer" : "Überleben";
      }
   }

   private void sendLater(Player var1, String var2, long var3) {
      Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
         if (AFK_SUPPRESS.getOrDefault(var1.getUniqueId(), 0L) <= System.currentTimeMillis()) {
            if (!var1.getWorld().getName().equalsIgnoreCase("afk")) {
               if (var1.isOnline()) {
                  var1.sendActionBar(color(var2));
               }
            }
         }
      }, var3);
   }

   private static String color(String var0) {
      return var0.replace('&', '§');
   }

   @EventHandler
   public void onWorldChange(PlayerChangedWorldEvent var1) {
      if (var1.getFrom().getName().equalsIgnoreCase("afk") || var1.getPlayer().getWorld().getName().equalsIgnoreCase("afk")) {
         AFK_SUPPRESS.put(var1.getPlayer().getUniqueId(), System.currentTimeMillis() + 3000L);
      }
   }
}
