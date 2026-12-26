package de.maxzwo.tpodcore.special.emerald;

import de.maxzwo.tpodcore.TPoDCore419;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class EmeraldConverterCommand implements CommandExecutor {
   private final TPoDCore419 plugin;

   public EmeraldConverterCommand(TPoDCore419 plugin) {
      this.plugin = plugin;
   }

   public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
      if (sender instanceof Player player) {
         if (args.length != 0) {
            return true;
         }

         this.plugin.si573_getEmeraldConverterMenu().open(player);
         return true;
      } else {
         sender.sendMessage("Dieser Befehl kann nur von Spielern benutzt werden.");
         return true;
      }
   }
}
