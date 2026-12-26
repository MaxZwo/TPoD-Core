package de.zwoyczyk.rtpsystem.command;

import de.zwoyczyk.rtpsystem.RtpSystemPlugin;
import de.zwoyczyk.rtpsystem.gui.FarmweltMenu;
import de.zwoyczyk.rtpsystem.util.TextUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class FarmweltCommand implements CommandExecutor {
   private final RtpSystemPlugin plugin;

   public FarmweltCommand(RtpSystemPlugin plugin) {
      this.plugin = plugin;
   }

   public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
      if (sender instanceof Player player) {
         if (!player.hasPermission("rtpsystem.use")) {
            player.sendMessage(TextUtil.text(this.plugin.getConfig().getString("messages.no-permission", "&cDazu hast du keine Rechte.")));
            return true;
         } else {
            FarmweltMenu.open(this.plugin, player);
            return true;
         }
      } else {
         sender.sendMessage(TextUtil.text(this.plugin.getConfig().getString("messages.only-player", "&cDieser Befehl kann nur von Spielern benutzt werden.")));
         return true;
      }
   }
}
