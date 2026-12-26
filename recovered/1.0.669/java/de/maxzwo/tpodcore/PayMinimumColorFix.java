package de.maxzwo.tpodcore;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

final class PayMinimumColorFix implements CommandExecutor {
   private final CommandExecutor delegate;

   PayMinimumColorFix(CommandExecutor var1) {
      this.delegate = var1;
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var4 != null && var4.length >= 2) {
         try {
            double var5 = Double.parseDouble(var4[1].replace(',', '.'));
            if (var5 > 0.0 && var5 < 5.0) {
               var1.sendMessage(FriendChat482.string(var1, ChatColor.translateAlternateColorCodes('&', "&cEs müssen mindestens &e5 Münzen &csein!")));
               return true;
            }
         } catch (NumberFormatException var7) {
         }
      }

      return this.delegate == null || this.delegate.onCommand(var1, var2, var3, var4);
   }
}
