package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class CrateCommands556 {
   static void send(CommandSender var0, String var1) throws Exception {
      var0.sendMessage(Crates555.text(var1));
   }

   public static void install(JavaPlugin var0) {
      PluginCommand var1 = var0.getCommand("admincrate");
      var1.setExecutor((var0x, var1x, var2, var3) -> {
         try {
            admin(var0x, var3);
         } catch (Exception var7) {
            Exception var4 = var7;

            try {
               send(var0x, "&c" + (var4.getMessage() == null ? "Ungültige Eingabe." : var4.getMessage()));
            } catch (Exception var6) {
            }
         }

         return true;
      });
      var1.setTabCompleter((var0x, var1x, var2, var3) -> {
         try {
            if (!Vote552.isAdmin(var0x)) {
               return List.of();
            }

            ArrayList var4 = new ArrayList();
            if (var3.length == 1) {
               var4.addAll(List.of("give", "take", "set", "reset", "reload"));
            } else if (var3.length == 2) {
               for (Player var6 : Bukkit.getOnlinePlayers()) {
                  var4.add(var6.getName());
               }
            } else if (var3.length == 3) {
               var4.addAll(List.of(Crates555.TYPES));
            } else if (var3.length == 4 && !var3[0].equalsIgnoreCase("reset")) {
               var4.add("1");
            }

            String var8 = var3[var3.length - 1].toLowerCase(Locale.ROOT);
            return var4.stream().filter(var1xx -> var1xx.toLowerCase(Locale.ROOT).startsWith(var8)).toList();
         } catch (Exception var7) {
            return List.of();
         }
      });
      var0.getConfig().set("rank-benefits.commands.admincrate.minimum-rank", "admin");
      var0.getConfig().set("rank-benefits.commands.admincrate.prepared-only", false);
      Bukkit.getPluginManager().registerEvents(new Listener() {
         @EventHandler
         public void commands(PlayerCommandSendEvent var1) {
            try {
               if (!Vote552.isAdmin(var1.getPlayer())) {
                  var1.getCommands().removeIf(var0x -> var0x.matches("(?:.*:)?admincrates?"));
               }
            } catch (Exception var3) {
            }
         }
      }, var0);
   }

   static void admin(CommandSender var0, String[] var1) throws Exception {
      if (!Vote552.isAdmin(var0)) {
         send(var0, "&cDieser Befehl existiert nicht!\n&8• &7Alle für dich ausführbaren Befehle: &e/befehle");
      } else if (var1.length == 1 && var1[0].equalsIgnoreCase("reload")) {
         CrateEngine556.types.clear();
         CrateEngine556.install(Crates555.plugin, Crates555.data);
         Crates555.settings = YamlConfiguration.loadConfiguration(Crates555.plugin.getDataFolder().toPath().resolve("crate-system.yml").toFile());
         send(var0, "&8► &aDie Crate-Einstellungen wurden neu geladen.");
      } else if (var1.length < 3) {
         send(var0, "&e/admincrate <give|take|set|reset> <Spieler> <Crate> [Anzahl]\n&e/admincrate reload");
      } else {
         String var2 = var1[0].toLowerCase(Locale.ROOT);
         if (!Set.of("give", "take", "set", "reset").contains(var2)) {
            throw new IllegalArgumentException("Ungültige Aktion.");
         }

         Object var3 = Vote552.core("Moderation511", "known", var0, var1[1]);
         if (var3 != null) {
            UUID var4 = Vote552.id(var3);
            CrateEngine556.Type var5 = CrateEngine556.type(var1[2]);
            if (var5 == null) {
               throw new IllegalArgumentException("Diese Crate existiert nicht.");
            }

            int var6 = var2.equals("reset") ? 0 : (var1.length > 3 ? Integer.parseInt(var1[3]) : -1);
            if (var6 >= 0 && var6 <= 1000000) {
               int var7 = Crates555.data.changeKeys(var4, var5.id, var2.equals("take") ? -var6 : var6, Set.of("set", "reset").contains(var2));
               send(
                  var0,
                  "\n&8► &7Schlüsselstand von "
                     + Vote552.displayName(var3)
                     + " &7aktualisiert.\n  &8• "
                     + Crates555.color(var5.id)
                     + var7
                     + " "
                     + var5.id
                     + " Crate-Schlüssel\n"
               );
               Player var8 = Bukkit.getPlayer(var4);
               if (var8 != null) {
                  Crates555.message(var8, "&8► &7Dein Schlüsselstand: " + Crates555.color(var5.id) + var7 + " " + var5.id + " Crate-Schlüssel");
                  if (Crates555.menus.containsKey(var4)) {
                     Crates555.main(var8);
                  }
               }
            } else {
               throw new IllegalArgumentException("Bitte gib eine gültige Anzahl an.");
            }
         }
      }
   }
}
