package de.maxzwo.fahrstuhlsystem.command;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

public class FahrstuhlTabCompleter implements TabCompleter {
   public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
      List<String> completions = new ArrayList<>();
      if (args.length == 1 && sender.hasPermission("fahrstuhl.reload") && "reload".startsWith(args[0].toLowerCase())) {
         completions.add("reload");
      }

      return completions;
   }
}
