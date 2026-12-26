package de.maxzwo.tpodcore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class Features607 implements Listener {
   static JavaPlugin plugin;
   static Features607 listener;
   static boolean stopping;
   static final Map<UUID, Features607.Confirm> pending = new HashMap<>();

   static Component text(String var0) {
      return SpecialRewards576.text(var0);
   }

   static boolean colored(Component var0) {
      return var0 != null && (var0.color() != null || var0.children().stream().anyMatch(Features607::colored));
   }

   public static boolean valuable(ItemStack var0) {
      if (var0 != null && !var0.getType().isAir()) {
         if (var0.getType() == Material.END_PORTAL_FRAME || var0.getType() == Material.DRAGON_EGG) {
            return true;
         }

         if (!var0.hasItemMeta()) {
            return false;
         }

         ItemMeta var1 = var0.getItemMeta();
         return var1.hasLore() || colored(var1.displayName()) || colored(var1.itemName()) || DeathStore590.special(var0);
      } else {
         return false;
      }
   }

   static boolean admin(CommandSender var0) {
      if (var0 instanceof Player var1) {
         if (var1.isOp()) {
            return true;
         }

         try {
            return Set.of("admin", "inhaber", "owner").contains(Vote552.core("PlayerSystems479", "group", var1).toString().toLowerCase(Locale.ROOT));
         } catch (Exception var3) {
            return false;
         }
      } else {
         return true;
      }
   }

   static Component publicPlugins() {
      List var0 = plugin.getConfig().getStringList("plugin-information.public-list");
      return text(
         "&cDa wir keine Fans von öffentlichen Plugins sind, verwenden\n&cwir lediglich ein paar wenige von solchen und\n&cprogrammieren die Restlichen selbst.\n\n&cFolgende öffentliche Plugins verwenden wir:\n &8• &7&o"
            + String.join(", ", var0)
      );
   }

   static Component allPlugins() {
      Component var0 = text("&eInstallierte Plugins &8(&7" + Bukkit.getPluginManager().getPlugins().length + "&8):\n");
      List var1 = Arrays.stream(Bukkit.getPluginManager().getPlugins()).sorted(Comparator.comparing(Plugin::getName, String.CASE_INSENSITIVE_ORDER)).toList();

      for (int var2 = 0; var2 < var1.size(); var2++) {
         Plugin var3 = (Plugin)var1.get(var2);
         if (var2 > 0) {
            var0 = var0.append(text("&8, "));
         }

         var0 = var0.append(text((var3.isEnabled() ? "&a" : "&c") + var3.getName() + " &7" + var3.getPluginMeta().getVersion()));
      }

      return var0;
   }

   static Path file(UUID var0) {
      return plugin.getDataFolder().toPath().resolve("trash-pending/" + var0 + ".yml");
   }

   static List<ItemStack> read(UUID var0) throws Exception {
      Path var1 = file(var0);
      if (!Files.exists(var1)) {
         return List.of();
      }

      YamlConfiguration var2 = YamlConfiguration.loadConfiguration(var1.toFile());
      if (!var2.getString("state", "PENDING").equals("PENDING")) {
         throw new IOException("Unterbrochene Rückgabe bleibt zur Prüfung reserviert: " + var0);
      }

      ArrayList var3 = new ArrayList();

      for (Object var5 : var2.getList("items", List.of())) {
         if (var5 instanceof ItemStack var6) {
            var3.add(var6.clone());
         }
      }

      return var3;
   }

   static void save(UUID var0, List<ItemStack> var1, String var2) throws Exception {
      YamlConfiguration var3 = new YamlConfiguration();
      var3.set("state", var2);
      var3.set("items", var1);
      LuxuryAccounts582.atomic(var3, file(var0));
   }

   static void returned(Player var0) throws Exception {
      List var1 = read(var0.getUniqueId());
      if (var1.isEmpty()) {
         Files.deleteIfExists(file(var0.getUniqueId()));
         pending.remove(var0.getUniqueId());
      } else if (var0.isOnline()) {
         save(var0.getUniqueId(), var1, "DELIVERING");
         HashMap var2 = var0.getInventory().addItem(var1.toArray(ItemStack[]::new));
         var0.saveData();

         for (ItemStack var4 : var2.values()) {
            var0.getWorld().dropItemNaturally(var0.getLocation(), var4);
         }

         Files.deleteIfExists(file(var0.getUniqueId()));
         pending.remove(var0.getUniqueId());
      }
   }

   static void problem(Player var0, Exception var1) {
      plugin.getLogger().log(Level.SEVERE, "Mülleimer: gesicherte Items bleiben in trash-pending", var1);
      if (var0.isOnline()) {
         var0.sendMessage(text("&cDeine Items bleiben zur Sicherheit gespeichert. Bitte melde dich beim Team."));
      }
   }

   static void open(Player var0) {
      try {
         if (!var0.isOnline()) {
            return;
         }

         var0.closeInventory();
         returned(var0);
         if (Files.exists(file(var0.getUniqueId()))) {
            return;
         }

         Features607.Bin var1 = new Features607.Bin(var0.getUniqueId());
         var1.inv = Bukkit.createInventory(var1, 36, text("     &8Lege deinen Müll rein..."));
         var0.openInventory(var1.inv);
      } catch (Exception var2) {
         problem(var0, var2);
      }
   }

   static Features607.Confirm confirmation(Player var0, List<ItemStack> var1) {
      Features607.Confirm var2 = new Features607.Confirm(var0.getUniqueId(), var1.stream().<ItemStack>map(ItemStack::clone).toList());
      int var3 = var1.size() <= 9 ? 27 : 54;
      int var4 = var3 - 18;
      var2.inv = Bukkit.createInventory(var2, var3, text("      &cItems wirklich löschen?"));

      for (int var5 = 0; var5 < var1.size(); var5++) {
         var2.inv.setItem(var5, ((ItemStack)var1.get(var5)).clone());
      }

      for (int var6 = var4; var6 < var4 + 9; var6++) {
         var2.inv.setItem(var6, BeginnerItems577.named("GRAY_STAINED_GLASS_PANE", " "));
      }

      var2.inv
         .setItem(
            var3 - 5,
            BeginnerItems577.named(
               "LAVA_BUCKET",
               "&cItems für immer löschen",
               " &8► &7Wenn du hier klickst, gibt es",
               "   &7kein zurück mehr! Die Items",
               "   &7sind für &cimmer gelöscht&7!",
               "",
               " &8[&bⓘ&8] &7&oOben siehst du, wegen welchen",
               "     &7&oItems diese Bestätigung",
               "     &7&oerschienen ist."
            )
         );
      return var2;
   }

   static void closedBin(Player var0, Features607.Bin var1) {
      List var2 = Arrays.stream(var1.inv.getContents()).filter(Objects::nonNull).filter(var0x -> !var0x.getType().isAir()).map(ItemStack::clone).toList();
      List var3 = var2.stream().filter(Features607::valuable).toList();

      try {
         if (!var3.isEmpty()) {
            save(var0.getUniqueId(), var3, "PENDING");
         }

         var1.inv.clear();
         if (var3.isEmpty()) {
            return;
         }

         if (stopping || !var0.isOnline()) {
            return;
         }

         Features607.Confirm var4 = confirmation(var0, var3);
         pending.put(var0.getUniqueId(), var4);
         Bukkit.getScheduler().runTask(plugin, () -> {
            if (var0.isOnline() && !stopping) {
               if (pending.get(var0.getUniqueId()) == var4) {
                  var0.openInventory(var4.inv);
               }
            }
         });
      } catch (Exception var5) {
         var1.inv.clear();
         var0.getInventory().addItem(var2.toArray(ItemStack[]::new)).values().forEach(var1x -> var0.getWorld().dropItemNaturally(var0.getLocation(), var1x));
         var0.saveData();
         problem(var0, var5);
      }
   }

   static void erase(Player var0, Features607.Confirm var1) {
      try {
         Files.deleteIfExists(file(var0.getUniqueId()));
         var1.decided = true;
         pending.remove(var0.getUniqueId());
         var1.inv.clear();
         var0.closeInventory();
      } catch (Exception var3) {
         problem(var0, var3);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void click(InventoryClickEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof Features607.Confirm var2) {
         var1.setCancelled(true);
         if (var1.getWhoClicked() instanceof Player var5 && var5.getUniqueId().equals(var2.owner) && !var2.decided) {
            if (var1.getRawSlot() == var2.inv.getSize() - 5 && var1.getClick() == ClickType.LEFT) {
               erase(var5, var2);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof Features607.Confirm) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void close(InventoryCloseEvent var1) {
      if (var1.getPlayer() instanceof Player var2) {
         if (var1.getInventory().getHolder() instanceof Features607.Bin var7) {
            closedBin(var2, var7);
         } else if (var1.getInventory().getHolder() instanceof Features607.Confirm var4 && !var4.decided) {
            var4.decided = true;
            var4.inv.clear();

            try {
               returned(var2);
            } catch (Exception var6) {
               problem(var2, var6);
            }
         }
      }
   }

   @EventHandler
   public void join(PlayerJoinEvent var1) {
      Bukkit.getScheduler().runTask(plugin, () -> {
         try {
            returned(var1.getPlayer());
         } catch (Exception var2) {
            problem(var1.getPlayer(), var2);
         }
      });
   }

   @EventHandler
   public void visibility(PlayerCommandSendEvent var1) {
      if (!admin(var1.getPlayer())) {
         var1.getCommands().removeIf(var0 -> var0.substring(var0.lastIndexOf(58) + 1).equalsIgnoreCase("adminplugins"));
      }
   }

   @EventHandler(priority = EventPriority.LOWEST)
   public void commands(PlayerCommandPreprocessEvent var1) {
      String var2 = var1.getMessage().trim().split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
      if (Set.of("/plugins", "/pl", "/bukkit:plugins", "/bukkit:pl", "/tpod-core:plugins", "/tpod-core:pl").contains(var2)) {
         var1.setCancelled(true);
         var1.getPlayer().sendMessage(publicPlugins());
      }
   }

   public static void install(JavaPlugin var0) {
      if (listener == null) {
         plugin = var0;
         stopping = false;
         if (!var0.getConfig().contains("plugin-information.public-list")) {
            var0.getConfig()
               .set(
                  "plugin-information.public-list",
                  List.of("Geyser", "Floodgate", "Spark", "CitizensAPI", "LibsDisguisesAPI", "Worldedit", "ProtocolLib", "ModelEngine")
               );
         }

         for (String var2 : List.of("plugins", "adminplugins", "trash")) {
            PluginCommand var3 = var0.getCommand(var2);
            if (var3 == null) {
               throw new IllegalStateException(var2 + " fehlt");
            }

            var3.setExecutor((var1, var2x, var3x, var4) -> {
               if (var2.equals("plugins")) {
                  var1.sendMessage(publicPlugins());
               } else if (var2.equals("adminplugins")) {
                  var1.sendMessage(admin(var1) ? allPlugins() : text("&cDieser Befehl existiert nicht. Nutze /befehle."));
               } else if (var1 instanceof Player var5x) {
                  open(var5x);
               }

               return true;
            });
            var3.setTabCompleter((var0x, var1, var2x, var3x) -> List.of());
            Bukkit.getCommandMap().getKnownCommands().put(var2, var3);

            for (String var5 : var3.getAliases()) {
               Bukkit.getCommandMap().getKnownCommands().put(var5, var3);
            }

            String var6 = "rank-benefits.commands." + var2;
            var0.getConfig().set(var6 + ".minimum-rank", var2.equals("adminplugins") ? "admin" : "spieler");
            var0.getConfig().set(var6 + ".prepared-only", false);
            var0.getConfig().set(var6 + ".command", "/" + var2);
            var0.getConfig().set(var6 + ".aliases", var3.getAliases());
         }

         var0.saveConfig();
         listener = new Features607();
         Bukkit.getPluginManager().registerEvents(listener, var0);
      }
   }

   public static void shutdown() {
      stopping = true;

      for (Player var1 : Bukkit.getOnlinePlayers()) {
         Inventory var2 = var1.getOpenInventory().getTopInventory();
         if (var2.getHolder() instanceof Features607.Bin || var2.getHolder() instanceof Features607.Confirm) {
            var1.closeInventory();
         }
      }

      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      pending.clear();
   }

   static class Bin implements InventoryHolder {
      final UUID owner;
      Inventory inv;

      Bin(UUID var1) {
         this.owner = var1;
      }

      public Inventory getInventory() {
         return this.inv;
      }
   }

   static final class Confirm implements InventoryHolder {
      final UUID owner;
      final List<ItemStack> items;
      Inventory inv;
      boolean decided;

      Confirm(UUID var1, List<ItemStack> var2) {
         this.owner = var1;
         this.items = var2;
      }

      public Inventory getInventory() {
         return this.inv;
      }
   }
}
