package de.zwoyczyk.rtpsystem.command;

import de.zwoyczyk.rtpsystem.RtpSystemPlugin;
import de.zwoyczyk.rtpsystem.util.TextUtil;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RtpSystemCommand implements CommandExecutor, TabCompleter {
   private final RtpSystemPlugin plugin;

   public RtpSystemCommand(RtpSystemPlugin plugin) {
      this.plugin = plugin;
   }

   public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
      if (args.length == 0) {
         sender.sendMessage(TextUtil.text("&8► &fBenutze: &e/rtpsystem reload"));
         return true;
      } else if (args.length != 1 || !args[0].equalsIgnoreCase("reload")) {
         sender.sendMessage(TextUtil.text("&8► &fBenutze: &e/rtpsystem reload"));
         return true;
      } else if (!sender.hasPermission("rtpsystem.reload")) {
         sender.sendMessage(TextUtil.text(this.plugin.getConfig().getString("messages.no-permission", "&cDazu hast du keine Rechte.")));
         return true;
      } else {
         this.plugin.getRtpService().releaseAllChunkTickets();
         this.plugin.reloadConfig();
         this.plugin.getRtpService().warmUpCaches();
         sender.sendMessage(TextUtil.text(this.plugin.getConfig().getString("messages.reload", "&aDas RTP-System wurde erfolgreich neu geladen!")));
         this.plugin.getLogger().info("RTP-System wurde von " + sender.getName() + " neu geladen.");
         return true;
      }
   }

   @Nullable
   public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
      if (args.length == 1) {
         return sender.hasPermission("rtpsystem.reload") && "reload".startsWith(args[0].toLowerCase()) ? List.of("reload") : List.of();
      } else {
         return List.of();
      }
   }
}
