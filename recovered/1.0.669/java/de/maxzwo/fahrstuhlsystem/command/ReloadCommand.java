package de.maxzwo.fahrstuhlsystem.command;

import de.maxzwo.fahrstuhlsystem.util.ColorUtil;
import de.maxzwo.tpodcore.TPoDCore334;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class ReloadCommand implements CommandExecutor {
   private final TPoDCore334 plugin;

   public ReloadCommand(TPoDCore334 plugin) {
      this.plugin = plugin;
   }

   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      if (args.length != 1 || !args[0].equalsIgnoreCase("reload")) {
         sender.sendMessage(ColorUtil.color("&cBenutze: /fahrstuhl reload"));
         return true;
      } else if (!sender.hasPermission("fahrstuhl.reload")) {
         sender.sendMessage(
            ColorUtil.color(this.plugin.getConfig().getString("fahrstuhl-system.messages.reload-no-permission", "&cDu hast keine Rechte für diesen Befehl."))
         );
         return true;
      } else {
         this.plugin.reloadConfig();
         this.plugin.getElevatorManager().load();
         sender.sendMessage(
            ColorUtil.color(this.plugin.getConfig().getString("fahrstuhl-system.messages.reload-success", "&aFahrstuhl-System wurde neu geladen."))
         );
         return true;
      }
   }
}
