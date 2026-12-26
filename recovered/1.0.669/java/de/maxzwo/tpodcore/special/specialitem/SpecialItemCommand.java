package de.maxzwo.tpodcore.special.specialitem;

import de.maxzwo.tpodcore.SpecialSystems573;
import de.maxzwo.tpodcore.TPoDCore419;
import de.maxzwo.tpodcore.special.winter.Winter20ItemFactory;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SpecialItemCommand implements CommandExecutor, TabCompleter {
   private final TPoDCore419 plugin;
   private static final List<String> ITEMS = List.of(
      "soulbound",
      "emeraldsword",
      "emeraldpickaxe",
      "emeraldaxe",
      "emeraldhoe",
      "emeraldfishingrod",
      "emeraldbow",
      "wintermagnet",
      "winter20kopf",
      "winter20mantel",
      "winter20hose",
      "winter20stiefel",
      "winter20xmasbogen",
      "winter20schneeschaufel",
      "winter20knaller",
      "winter20nikolauskopf",
      "winter20keksdose",
      "winter20montysfutter",
      "winter20lars"
   );

   public SpecialItemCommand(TPoDCore419 plugin) {
      this.plugin = plugin;
   }

   public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
      if (sender instanceof Player player) {
         if (!SpecialSystems573.catalogPermission(player, "specialitems.admin")) {
            player.sendMessage("§cDafür hast du keine Berechtigung.");
            return true;
         }

         if (args.length == 0) {
            this.plugin.si573_getItemMenu().openMainMenu(player);
            return true;
         }

         if (args.length != 1) {
            return true;
         }

         Winter20ItemFactory winter = this.plugin.si573_getWinter20ItemFactory();

         ItemStack item = switch (args[0].toLowerCase()) {
            case "soulbound" -> this.plugin.si573_getItemFactory().createSoulboundBook();
            case "emeraldsword" -> this.plugin.si573_getItemFactory().createEmeraldSword();
            case "emeraldpickaxe" -> this.plugin.si573_getItemFactory().createEmeraldPickaxe();
            case "emeraldaxe" -> this.plugin.si573_getItemFactory().createEmeraldAxe();
            case "emeraldhoe" -> this.plugin.si573_getItemFactory().createEmeraldHoe();
            case "emeraldfishingrod" -> this.plugin.si573_getItemFactory().createEmeraldFishingRod();
            case "emeraldbow" -> this.plugin.si573_getItemFactory().createEmeraldBow();
            case "wintermagnet" -> this.plugin.si573_getItemFactory().createWinterMagnet();
            case "winter20kopf" -> winter.createWinterHead();
            case "winter20mantel" -> winter.createWinterCoat();
            case "winter20hose" -> winter.createWinterLeggings();
            case "winter20stiefel" -> winter.createWinterBoots();
            case "winter20xmasbogen" -> winter.createXmasBow();
            case "winter20schneeschaufel" -> winter.createSnowShovel();
            case "winter20knaller" -> winter.createChristmasFirework();
            case "winter20nikolauskopf" -> winter.createNikolausHead();
            case "winter20keksdose" -> winter.createCookieBox();
            case "winter20montysfutter" -> winter.createMontysFood();
            case "winter20lars" -> winter.createLars();
            default -> null;
         };
         if (item == null) {
            player.sendMessage("§cDieses SpecialItem existiert nicht.");
            return true;
         } else {
            HashMap<Integer, ItemStack> leftovers = player.getInventory().addItem(new ItemStack[]{item});
            leftovers.values().forEach(leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover));
            return true;
         }
      } else {
         sender.sendMessage("Nur Spieler können diesen Befehl benutzen.");
         return true;
      }
   }

   @Nullable
   public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
      if (args.length != 1) {
         return List.of();
      }

      String input = args[0].toLowerCase();
      List<String> result = new ArrayList<>();

      for (String item : ITEMS) {
         if (item.startsWith(input)) {
            result.add(item);
         }
      }

      return result;
   }
}
