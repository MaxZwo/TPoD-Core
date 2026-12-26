package de.maxzwo.tpodcore;

import de.maxzwo.befehleregeln.gui.ChatColorMenuHolder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.scheduler.BukkitTask;

public final class BefehleRegelnLegacy implements Listener, CommandExecutor {
   private final TPoDCore plugin;
   private final Random random = new Random();
   private BukkitTask autoTask;
   private static final String ROOT = "befehle-regeln.";

   public BefehleRegelnLegacy(TPoDCore var1) {
      this.plugin = var1;
   }

   public void start() {
      Bukkit.getPluginManager().registerEvents(this, this.plugin);

      for (String var2 : List.of("regeln", "befehle", "chatcolores", "befehleregelnreload", "automessage", "onlineshop", "usershop", "signalschild")) {
         PluginCommand var3 = this.plugin.getCommand(var2);
         if (var3 != null) {
            var3.setExecutor(this);
         }
      }

      this.startAutoMessages();
   }

   public void stop() {
      if (this.autoTask != null) {
         this.autoTask.cancel();
         this.autoTask = null;
      }
   }

   public void reload() {
      this.stop();
      this.startAutoMessages();
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      return switch (var2.getName().toLowerCase(Locale.ROOT)) {
         case "regeln" -> this.link(var1, "rules", "&c&lUnsere Server-Regeln", "&fhttps://dein-server.de/regeln");
         case "onlineshop" -> this.link(var1, "onlineshop", "&6&lUnser Onlineshop", "&fhttps://dein-server.de/shop");
         case "usershop" -> this.link(var1, "usershop", "&6&lUserShop", "&fhttps://dein-server.de/usershop");
         case "signalschild" -> this.link(var1, "signalschild", "&b&lSignalschild", "&fhttps://dein-server.de/signalschild");
         case "befehle" -> this.commandsBook(var1);
         case "chatcolores" -> this.chatColors(var1);
         case "befehleregelnreload" -> this.reloadCommand(var1);
         case "automessage" -> this.autoMessageCommand(var1);
         default -> false;
      };
   }

   private boolean link(CommandSender var1, String var2, String var3, String var4) {
      var1.sendMessage(FriendChat482.string(var1, TPoDCore.color(this.plugin.getConfig().getString("befehle-regeln." + var2 + ".title", var3))));
      var1.sendMessage(FriendChat482.string(var1, TPoDCore.color(this.plugin.getConfig().getString("befehle-regeln." + var2 + ".link", var4))));
      return true;
   }

   private boolean reloadCommand(CommandSender var1) {
      if (!this.hasAdmin(var1, "tpodcore.befehleregeln.reload", "befehleregeln.reload")) {
         var1.sendMessage(
            FriendChat482.string(
               var1, TPoDCore.color(this.plugin.getConfig().getString("befehle-regeln.messages.no-permission", "&cDazu hast du keine Berechtigung."))
            )
         );
         return true;
      } else {
         this.plugin.reloadConfig();
         this.plugin.reloadMessagesForModule();
         this.reload();
         var1.sendMessage(
            FriendChat482.string(
               var1, TPoDCore.color(this.plugin.getConfig().getString("befehle-regeln.messages.reload-success", "&aDie Config wurde neu geladen."))
            )
         );
         return true;
      }
   }

   private boolean autoMessageCommand(CommandSender var1) {
      if (!this.hasAdmin(var1, "tpodcore.automessage", "befehleregeln.automessage")) {
         var1.sendMessage(
            FriendChat482.string(
               var1, TPoDCore.color(this.plugin.getConfig().getString("befehle-regeln.messages.no-permission", "&cDazu hast du keine Berechtigung."))
            )
         );
         return true;
      } else {
         this.sendRandomMessage();
         var1.sendMessage(
            FriendChat482.string(
               var1, TPoDCore.color(this.plugin.getConfig().getString("befehle-regeln.messages.automessage-sent", "&aEine AutoMessage wurde gesendet."))
            )
         );
         return true;
      }
   }

   private boolean hasAdmin(CommandSender var1, String var2, String var3) {
      return var1.hasPermission(var2) || var1.hasPermission(var3);
   }

   private boolean commandsBook(CommandSender var1) {
      if (!(var1 instanceof Player var2)) {
         var1.sendMessage(
            FriendChat482.string(var1, TPoDCore.color(this.plugin.getConfig().getString("befehle-regeln.messages.no-console", "&cNur für Spieler!")))
         );
         return true;
      } else {
         ItemStack var3 = new ItemStack(Material.WRITTEN_BOOK);
         if (!(var3.getItemMeta() instanceof BookMeta var5)) {
            var1.sendMessage(FriendChat482.string(var1, TPoDCore.color("&cBuch konnte nicht erstellt werden.")));
            return true;
         } else {
            String var6 = this.plugin.getConfig().getString("befehle-regeln.commands-book.title", "Befehle");
            String var7 = this.plugin.getConfig().getString("befehle-regeln.commands-book.author", "Server");
            String var8 = this.plugin
               .getConfig()
               .getString("befehle-regeln.commands-book.header", "&9&lAlle Befehle &0<Zahl>")
               .replace("<Zahl>", this.plugin.getConfig().getString("befehle-regeln.commands-book.number", "25"));
            String var9 = this.plugin.getConfig().getString("befehle-regeln.commands-book.command-prefix", "► ");
            int var10 = Math.max(1, this.plugin.getConfig().getInt("befehle-regeln.commands-book.lines-per-page", 12));
            List var11 = this.plugin.getConfig().getStringList("befehle-regeln.commands-book.commands");
            var5.setTitle(var6);
            var5.setAuthor(var7);
            ArrayList var12 = new ArrayList();
            StringBuilder var13 = new StringBuilder(TPoDCore.color(var8)).append("\n\n");
            int var14 = 0;

            for (String var16 : var11) {
               if (var14 >= var10) {
                  var12.add(var13.toString());
                  var13 = new StringBuilder(TPoDCore.color(var8)).append("\n\n");
                  var14 = 0;
               }

               var13.append(TPoDCore.color(var9 + "&0" + var16)).append("\n");
               var14++;
            }

            if (var14 > 0 || var12.isEmpty()) {
               var12.add(var13.toString());
            }

            var5.setPages(var12);
            var3.setItemMeta(var5);
            var2.openBook(var3);
            return true;
         }
      }
   }

   private boolean chatColors(CommandSender var1) {
      return ChatColors509.open(var1);
   }

   private List<String> colorList(List<String> var1) {
      ArrayList var2 = new ArrayList();

      for (String var4 : var1) {
         var2.add(TPoDCore.color(var4));
      }

      return var2;
   }

   private String formatCode(String var1) {
      return ChatColorCodeFormat400.format(var1);
   }

   @EventHandler
   public void onClick(InventoryClickEvent var1) {
      if (var1.getInventory().getHolder() instanceof ChatColorMenuHolder) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void onDrag(InventoryDragEvent var1) {
      if (var1.getInventory().getHolder() instanceof ChatColorMenuHolder) {
         var1.setCancelled(true);
      }
   }

   public void startAutoMessages() {
      if (this.plugin.getConfig().getBoolean("befehle-regeln.automessages.enabled", true)) {
         this.scheduleNext();
      }
   }

   private void scheduleNext() {
      int var1 = this.plugin.getConfig().getInt("befehle-regeln.automessages.min-minutes", 5);
      int var2 = this.plugin.getConfig().getInt("befehle-regeln.automessages.max-minutes", 15);
      if (var1 < 1) {
         var1 = 1;
      }

      if (var2 < var1) {
         var2 = var1;
      }

      int var3 = var1 + this.random.nextInt(var2 - var1 + 1);
      this.autoTask = Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
         this.sendRandomMessage();
         this.scheduleNext();
      }, var3 * 60L * 20L);
   }

   private void sendRandomMessage() {
      List var1 = this.plugin.getConfig().getStringList("befehle-regeln.automessages.messages");
      if (!var1.isEmpty()) {
         List var2 = this.plugin.getConfig().getStringList("befehle-regeln.automessages.blacklist-worlds");
         String var3 = this.plugin.getConfig().getString("befehle-regeln.messages.auto-message-prefix", "");
         String var4 = (String)var1.get(this.random.nextInt(var1.size()));

         for (Player var6 : Bukkit.getOnlinePlayers()) {
            if (!var2.contains(var6.getWorld().getName())) {
               for (String var10 : var4.split("\\\\n")) {
                  Features542.legacyAuto(var6, FriendChat482.string(var6, TPoDCore.color(var3 + var10)));
               }
            }
         }
      }
   }
}
