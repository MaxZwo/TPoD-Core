package de.maxzwo.tpodcore;

import io.papermc.paper.event.player.AsyncChatEvent;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class ChatMute611 implements Listener {
   static JavaPlugin plugin;
   static ChatMute611 listener;
   static volatile boolean muted;
   static final Set<UUID> staff = ConcurrentHashMap.newKeySet();
   static final Map<UUID, Long> notices = new ConcurrentHashMap<>();

   static boolean team(Player var0) {
      return PlayerSystems479.rank(var0) >= 7;
   }

   static String blockedMessage() {
      return "&cDer &eAllgemeine Chat &cist aktuell durch das Server-Team deaktiviert!";
   }

   static void notice(Player var0) {
      long var1 = System.currentTimeMillis();
      if (var1 - notices.getOrDefault(var0.getUniqueId(), 0L) >= 500L) {
         notices.put(var0.getUniqueId(), var1);
         Runnable var3 = () -> {
            if (var0.isOnline()) {
               var0.sendMessage(SpecialRewards576.text(blockedMessage()));
               SpecialRewards576.no(var0);
            }
         };
         if (Bukkit.isPrimaryThread()) {
            var3.run();
         } else {
            Bukkit.getScheduler().runTask(plugin, var3);
         }
      }
   }

   public static boolean block(Object var0, String var1) {
      if (muted && var0 instanceof Player var2 && (var1 == null || !var1.startsWith("$"))) {
         boolean var3 = Bukkit.isPrimaryThread() ? team(var2) : staff.contains(var2.getUniqueId());
         if (var3) {
            return false;
         }

         notice(var2);
         return true;
      } else {
         return false;
      }
   }

   static void refresh() {
      staff.clear();

      for (Player var1 : Bukkit.getOnlinePlayers()) {
         if (team(var1)) {
            staff.add(var1.getUniqueId());
         }
      }
   }

   @EventHandler(priority = EventPriority.LOWEST)
   public void chat(AsyncChatEvent var1) {
      if (block(var1.getPlayer(), PlainTextComponentSerializer.plainText().serialize(var1.message()))) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.LOWEST)
   public void legacy(AsyncPlayerChatEvent var1) {
      if (block(var1.getPlayer(), var1.getMessage())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void commands(PlayerCommandSendEvent var1) {
      if (!team(var1.getPlayer())) {
         var1.getCommands().removeIf(var0 -> var0.substring(var0.lastIndexOf(58) + 1).equalsIgnoreCase("chatmute"));
      }
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      muted = var0.getConfig().getBoolean("chatmute.active", false);
      listener = new ChatMute611();
      Bukkit.getPluginManager().registerEvents(listener, var0);
      PluginCommand var1 = var0.getCommand("chatmute");
      if (var1 == null) {
         throw new IllegalStateException("/chatmute fehlt");
      }

      var1.setExecutor((var1x, var2, var3, var4) -> {
         if (var1x instanceof Player var5 && !team(var5)) {
            var1x.sendMessage(SpecialRewards576.text("&cDieser Befehl existiert nicht. Nutze /befehle."));
            return true;
         } else {
            muted = !muted;
            var0.getConfig().set("chatmute.active", muted);
            var0.saveConfig();

            for (Player var6 : Bukkit.getOnlinePlayers()) {
               if (team(var6)) {
                  var6.sendMessage(SpecialRewards576.text("&8► &eDer allgemeine Chat wurde " + (muted ? "&cdeaktiviert" : "&aaktiviert") + "&e."));
               }
            }

            return true;
         }
      });
      var1.setTabCompleter((var0x, var1x, var2, var3) -> List.of());
      Bukkit.getCommandMap().getKnownCommands().put("chatmute", var1);
      var0.getConfig().set("rank-benefits.commands.chatmute.minimum-rank", "jrsupporter");
      var0.getConfig().set("rank-benefits.commands.chatmute.command", "/chatmute");
      var0.getConfig().set("rank-benefits.commands.chatmute.description", "Aktiviert oder deaktiviert den allgemeinen Chat.");
      var0.getConfig().set("rank-benefits.commands.chatmute.aliases", List.of());
      var0.getConfig().set("rank-benefits.commands.chatmute.prepared-only", false);
      var0.saveConfig();
      refresh();
      Bukkit.getScheduler().runTaskTimer(var0, ChatMute611::refresh, 20L, 20L);
   }

   static void close() {
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      staff.clear();
      notices.clear();
      plugin = null;
   }
}
