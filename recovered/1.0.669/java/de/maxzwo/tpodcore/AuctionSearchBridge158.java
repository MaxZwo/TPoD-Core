package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandExecutor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.Plugin;

public final class AuctionSearchBridge158 implements Listener {
   private final AuctionModule original;

   private AuctionSearchBridge158(Plugin var1, AuctionModule var2) {
      this.original = var2;
      Bukkit.getPluginManager().registerEvents(this, var1);
   }

   public static void start(Object var0) {
      try {
         Object var1 = GuiSkin490.invoke(var0.getClass().getMethod("getCommand", String.class), var0, new Object[]{"auction"});
         if (var1 != null) {
            Object var2 = GuiSkin490.invoke(var1.getClass().getMethod("getExecutor"), var1, new Object[0]);
            if (var2 instanceof AuctionClean152) {
               Field var3 = var2.getClass().getDeclaredField("original");
               var3.setAccessible(true);
               AuctionModule var4 = (AuctionModule)var3.get(var2);
               if (var4 != null) {
                  new AuctionSearchBridge158((Plugin)var0, var4);
               }
            }
         }
      } catch (Throwable var5) {
      }
   }

   @EventHandler
   public void onSearchChat(AsyncPlayerChatEvent var1) {
      this.original.onSearchChat(var1);
   }

   public static void begin(CommandExecutor var0, Player var1) {
      try {
         if (var0 instanceof AuctionModule var2) {
            Field var3 = AuctionModule.class.getDeclaredField("activeState");
            var3.setAccessible(true);
            Map var4 = (Map)var3.get(var2);
            var4.put(var1.getUniqueId(), "__search__");
            var1.closeInventory();
            var1.sendMessage(FriendChat482.string(var1, ChatColor.translateAlternateColorCodes('&', "&8► &fSchreibe deinen &eSuchbegriff &fin den Chat.")));
            var1.sendMessage(FriendChat482.string(var1, ChatColor.translateAlternateColorCodes('&', "&8► &fSchreibe &cAbbruch&f, um die Suche abzubrechen.")));
         }
      } catch (Throwable var5) {
      }
   }
}
