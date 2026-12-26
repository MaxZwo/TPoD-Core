package de.maxzwo.tpodcore;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;

public final class SkullCommand310 implements CommandExecutor {
   private final JavaPlugin plugin;
   private final Map<UUID, Long> cooldowns = new HashMap<>();
   private static final Set<String> ALLOWED = Set.of(
      "legend",
      "platin",
      "streamer",
      "youtuber",
      "builder",
      "jrsupporter",
      "supporter",
      "supporter+",
      "moderator",
      "moderator+",
      "developer",
      "admin",
      "op",
      "inhaber"
   );
   private static final Set<String> BYPASS = Set.of("__dev_no_bypass__", "__admin_cfg_only__", "__owner_removed__", "__inhaber_cfg_only__");

   public SkullCommand310(JavaPlugin var1) {
      this.plugin = var1;
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var1 instanceof Player var5) {
         if (var4.length != 1) {
            var5.sendMessage(FriendChat482.string(var5, color("&cBenutze &7'/skull (Spielername)'")));
            return true;
         }

         String var6 = this.primaryGroup(var5);
         if (!var5.isOp() && !ALLOWED.contains(var6)) {
            var5.sendMessage(FriendChat482.string(var5, color("&cDu hast keine Berechtigung, einen Kopf anzufordern!")));
            return true;
         }

         long var7 = System.currentTimeMillis();
         if (!var5.isOp() && !BYPASS.contains(var6)) {
            long var9 = this.cooldowns.getOrDefault(var5.getUniqueId(), 0L);
            if (var9 > var7) {
               long var19 = Math.max(1L, (var9 - var7 + 999L) / 1000L);
               long var20 = var19 / 60L;
               long var21 = var19 % 60L;
               var5.sendMessage(FriendChat482.string(var5, color(CooldownFormat316.head(var20, var21))));
               return true;
            }
         }

         String var18 = var4[0];
         OfflinePlayer var10 = Bukkit.getOfflinePlayer(var18);
         if (var10 != null && (var10.hasPlayedBefore() || var10.isOnline())) {
            try {
               ItemStack var11 = new ItemStack(Material.PLAYER_HEAD);
               if (!(var11.getItemMeta() instanceof SkullMeta var13)) {
                  var5.sendMessage(FriendChat482.string(var5, color("&cEs ist etwas schief gelaufen beim Laden der Kopftextur!")));
                  return true;
               }

               if (!var13.setOwningPlayer(var10)) {
                  var5.sendMessage(FriendChat482.string(var5, color("&cEs ist etwas schief gelaufen beim Laden der Kopftextur!")));
                  return true;
               }

               String var14 = var10.getName() != null ? var10.getName() : var18;
               var13.setDisplayName(color("&e" + var14 + "'s Kopf"));
               var13.setLore(null);
               var11.setItemMeta(var13);
               hideProfileTooltip(var11);
               var5.getInventory().addItem(new ItemStack[]{var11});
               var5.playSound(var5.getLocation(), "minecraft:block.stone.break", 1.0F, 1.0F);
               var5.sendTitle(color("&a✔"), color("&7&oKopf erhalten: &e" + var14), 5, 35, 10);
               if (!var5.isOp() && !BYPASS.contains(var6)) {
                  long var15 = var6.equals("legend")
                     ? Patch359Helper.headCooldownMillis(this.plugin, var5, var6)
                     : Patch359Helper.headCooldownMillis(this.plugin, var5, var6);
                  this.cooldowns.put(var5.getUniqueId(), var7 + var15);
                  CooldownNotifier314.schedule(this.plugin, var5, "/skull", var15 / 1000L);
               }
            } catch (Throwable var17) {
               this.plugin.getLogger().warning("[312] /skull: " + var17.getClass().getSimpleName() + ": " + var17.getMessage());
            }

            return true;
         } else {
            var5.sendMessage(FriendChat482.string(var5, color("&cEs ist etwas schief gelaufen beim Laden der Kopftextur!")));
            return true;
         }
      } else {
         return true;
      }
   }

   private static void hideProfileTooltip(ItemStack var0) {
      SkullProfile314.fix(var0);
   }

   private String primaryGroup(Player var1) {
      return RankResolver314.resolve(var1);
   }

   private static String color(String var0) {
      return var0.replace('&', '§');
   }
}
