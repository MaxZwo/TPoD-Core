package de.maxzwo.tpodcore;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.PluginIdentifiableCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class SpecialSystems573 implements Listener {
   static JavaPlugin owner;
   static FileConfiguration config;
   static FileConfiguration enchanter;
   static FileConfiguration emerald;
   static boolean installed;
   static final Map<String, PluginCommand> commands = new HashMap<>();

   @EventHandler
   public void commandVisibility(PlayerCommandSendEvent var1) {
      if (!catalogPermission(var1.getPlayer(), "")) {
         var1.getCommands().removeIf(var0 -> {
            String var1x = var0.substring(var0.lastIndexOf(58) + 1).toLowerCase(Locale.ROOT);
            return var1x.equals("specialitem") || var1x.equals("si");
         });
      }
   }

   static Path root(JavaPlugin var0) {
      return var0.getDataFolder().toPath().resolve("specialitems");
   }

   public static File getDataFolder(JavaPlugin var0) {
      return root(var0).toFile();
   }

   public static FileConfiguration getConfig(JavaPlugin var0) {
      return config;
   }

   public static InputStream getResource(JavaPlugin var0, String var1) {
      return var0.getResource("specialitems/" + var1);
   }

   public static void saveDefaultConfig(JavaPlugin var0) {
      if (config == null) {
         reloadConfig(var0);
      }
   }

   public static void reloadConfig(JavaPlugin var0) {
      config = YamlConfiguration.loadConfiguration(root(var0).resolve("config.yml").toFile());
   }

   public static void saveConfig(JavaPlugin var0) {
      try {
         config.save(root(var0).resolve("config.yml").toFile());
      } catch (IOException var2) {
         throw new IllegalStateException(var2);
      }
   }

   public static void saveResource(JavaPlugin var0, String var1, boolean var2) {
      Path var3 = root(var0).resolve(var1).normalize();
      if (!var3.startsWith(root(var0))) {
         throw new IllegalArgumentException("Ungültiger Dateiname");
      }

      if (!Files.exists(var3) || var2) {
         try (InputStream var4 = getResource(var0, var1)) {
            if (var4 == null) {
               throw new IllegalArgumentException("Ressource fehlt: " + var1);
            }

            Files.createDirectories(var3.getParent());
            Files.copy(var4, var3, StandardCopyOption.REPLACE_EXISTING);
         } catch (IOException var9) {
            throw new IllegalStateException(var9);
         }
      }
   }

   public static PluginCommand getCommand(JavaPlugin var0, String var1) {
      return commands.computeIfAbsent(var1, var1x -> {
         try {
            PluginCommand var2 = var0.getCommand(var1x);
            if (var2 != null && var2.getPlugin() == var0) {
               return var2;
            }

            Constructor var3 = PluginCommand.class.getDeclaredConstructor(String.class, Plugin.class);
            var3.setAccessible(true);
            PluginCommand var4 = (PluginCommand)var3.newInstance(var1x, var0);
            Map var5 = (Map)var0.getDescription().getCommands().get(var1x);
            if (var5 != null) {
               var4.setDescription(String.valueOf(var5.getOrDefault("description", "")));
               var4.setUsage(String.valueOf(var5.getOrDefault("usage", "/" + var1x)));
               if (var5.get("aliases") instanceof List var7) {
                  var4.setAliases(var7.stream().map(Object::toString).toList());
               }
            }

            return var4;
         } catch (Exception var8) {
            throw new IllegalStateException("Nativer Befehl konnte nicht erstellt werden: " + var1x, var8);
         }
      });
   }

   public static boolean catalogPermission(Player var0, String var1) {
      try {
         return var0.isOp()
            || var0.hasPermission("tpodcore.specialitems.admin")
            || var0.hasPermission("specialitems.admin")
            || Set.of("admin", "inhaber", "owner").contains(Vote552.core("PlayerSystems479", "group", var0).toString().toLowerCase(Locale.ROOT));
      } catch (Exception var3) {
         return var0.isOp();
      }
   }

   static boolean enabled(String var0) {
      return (var0.equals("enchanter") ? enchanter : (var0.equals("emerald") ? emerald : config)).getBoolean("enabled", true);
   }

   public static void registerEvents(PluginManager var0, Listener var1, Plugin var2) {
      String var3 = var1.getClass().getName();
      String var4 = var3.contains(".enchanter.") ? "enchanter" : (var3.contains(".emerald.") ? "emerald" : "items");
      if (enabled(var4)) {
         var0.registerEvents(var1, var2);
      }
   }

   static void migrate(JavaPlugin var0) throws Exception {
      Files.createDirectories(root(var0));
      Path var1 = var0.getDataFolder().toPath().getParent().resolve("SpecialItems");

      for (String var3 : List.of("config.yml", "utility-blocks.yml")) {
         Path var4 = root(var0).resolve(var3);
         if (!Files.exists(var4)) {
            Path var5 = var1.resolve(var3);
            if (Files.exists(var5)) {
               Path var6 = root(var0).resolve("migration-backup").resolve(var3);
               Files.createDirectories(var6.getParent());
               Files.copy(var5, var6, StandardCopyOption.REPLACE_EXISTING);
               Files.copy(var5, var4);
            } else {
               saveResource(var0, var3, false);
            }
         }
      }

      reloadConfig(var0);
      if (!config.contains("enabled")) {
         config.set("enabled", true);
         saveConfig(var0);
      }

      enchanter = moduleConfig(var0, "enchanter.yml", "Verzauberer: unabhängiges System.");
      emerald = moduleConfig(var0, "emerald.yml", "Smaragdgrün: unabhängiges Umwandlungs- und Werkzeugsystem.");
   }

   static FileConfiguration moduleConfig(JavaPlugin var0, String var1, String var2) throws Exception {
      Path var3 = var0.getDataFolder().toPath().resolve(var1);
      YamlConfiguration var4 = YamlConfiguration.loadConfiguration(var3.toFile());
      if (!var4.contains("enabled")) {
         var4.set("enabled", true);
         var4.options().setHeader(List.of(var2));
         var4.save(var3.toFile());
      }

      return var4;
   }

   public static void install(JavaPlugin var0) {
      if (!installed) {
         owner = var0;

         try {
            Plugin var1 = Bukkit.getPluginManager().getPlugin("SpecialItems");
            if (var1 != null) {
               if (var1.isEnabled()) {
                  Bukkit.getPluginManager().disablePlugin(var1);
               }

               Map var2 = Bukkit.getCommandMap().getKnownCommands();
               ArrayList var3 = new ArrayList();
               var2.forEach((var2x, var3x) -> {
                  if (var3x instanceof PluginIdentifiableCommand var4 && var4.getPlugin() == var1) {
                     var3.add(var2x);
                  }
               });

               for (String var5 : var3) {
                  var2.remove(var5);
               }

               var0.getLogger().info("SpecialItems wird jetzt von TPoD-Core übernommen. Die alte SpecialItems-JAR kann entfernt werden.");
            }

            migrate(var0);
            Bukkit.getPluginManager().registerEvents(new SpecialSystems573(), var0);
            Bukkit.getPluginManager().registerEvents(new Confirmation589(), var0);
            var0.getClass().getMethod("si573_onEnable").invoke(var0);

            for (String var10 : List.of("specialitem", "verzauberermenü", "smaragdgrünumwandler")) {
               PluginCommand var11 = getCommand(var0, var10);
               if (var11 == null) {
                  throw new IllegalStateException("Befehl fehlt: " + var10);
               }

               Bukkit.getCommandMap().register("tpod-core", var11);
               Bukkit.getCommandMap().getKnownCommands().put(var10, var11);

               for (String var6 : var11.getAliases()) {
                  Bukkit.getCommandMap().getKnownCommands().put(var6, var11);
               }

               CommandExecutor var13 = var11.getExecutor();
               String var14 = var10.equals("verzauberermenü") ? "enchanter" : (var10.equals("smaragdgrünumwandler") ? "emerald" : "items");
               var11.setExecutor((var4, var5x, var6x, var7x) -> {
                  if (!enabled(var14)) {
                     var4.sendMessage("§cDieses System ist derzeit deaktiviert.");
                     return true;
                  } else if (var10.equals("specialitem") && var4 instanceof Player var8x && !catalogPermission(var8x, "")) {
                     var4.sendMessage("§cDieser Befehl existiert nicht. Nutze /befehle.");
                     return true;
                  } else {
                     if (var10.equals("specialitem") && var4 instanceof Player var11x) {
                        try {
                           if (Catalog589.give(var11x, var7x)) {
                              return true;
                           }
                        } catch (Exception var10x) {
                           var0.getLogger().log(Level.WARNING, "Spezialitem-Ausgabe", var10x);
                           return true;
                        }
                     }

                     return var13.onCommand(var4, var5x, var6x, var7x);
                  }
               });
               if (var10.equals("specialitem")) {
                  TabCompleter var7 = var11.getTabCompleter();
                  var11.setTabCompleter((var1x, var2x, var3x, var4) -> {
                     List var5x = Catalog589.complete(var1x, var4);
                     if (var4.length == 1 && var7 != null) {
                        ArrayList var6x = new ArrayList(var5x);
                        if (var1x instanceof Player var7x && catalogPermission(var7x, "")) {
                           List var8x = var7.onTabComplete(var1x, var2x, var3x, var4);
                           if (var8x != null) {
                              var6x.addAll(var8x);
                           }
                        }

                        return var6x.stream().distinct().sorted().toList();
                     } else {
                        return var5x;
                     }
                  });
               }

               String var15 = "rank-benefits.commands." + var10;
               var0.getConfig().set(var15 + ".minimum-rank", var10.equals("specialitem") ? "admin" : "spieler");
               var0.getConfig().set(var15 + ".prepared-only", false);
               var0.getConfig().set(var15 + ".command", "/" + var10);
               if (var10.equals("specialitem")) {
                  var0.getConfig().set(var15 + ".aliases", List.of("si"));
               }
            }

            var0.saveConfig();
            installed = true;
            var0.getLogger().info("Specialitems, Verzauberer und Smaragdgrün wurden als getrennte native Systeme geladen.");
         } catch (Exception var8) {
            var0.getLogger().log(Level.SEVERE, "SpecialItems-Integration konnte nicht vollständig geladen werden", var8);
         }
      }
   }

   public static void close() {
      if (owner != null) {
         try {
            for (Player var1 : Bukkit.getOnlinePlayers()) {
               Inventory var2 = var1.getOpenInventory().getTopInventory();
               if (var2.getHolder() != null && var2.getHolder().getClass().getName().startsWith("de.maxzwo.tpodcore.special.")) {
                  var1.closeInventory();
               }
            }

            owner.getClass().getMethod("si573_onDisable").invoke(owner);
         } catch (Exception var6) {
            owner.getLogger().log(Level.WARNING, "SpecialItems beim Stoppen", var6);
         } finally {
            commands.clear();
            installed = false;
            owner = null;
            config = null;
            enchanter = null;
            emerald = null;
         }
      }
   }
}
