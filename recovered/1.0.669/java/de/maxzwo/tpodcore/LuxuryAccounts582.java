package de.maxzwo.tpodcore;

import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

final class LuxuryAccounts582 implements Listener, CommandExecutor {
   static JavaPlugin plugin;
   static LuxuryAccounts582 listener;
   static YamlConfiguration data;
   static Path file;
   static final Map<UUID, ItemDisplay> followers = new HashMap<>();
   static final List<String> PETS = List.of(
      "baron_break_wood",
      "bellatrix",
      "big_foot",
      "cake",
      "calestia",
      "cassandra",
      "crab",
      "diego",
      "dragon",
      "dr_eye",
      "easter_rabbit",
      "flying_jack",
      "ginger_bread",
      "grinchy",
      "honey",
      "ignar",
      "krampus",
      "lich_king",
      "lion",
      "loot_goblin",
      "mini_monty",
      "mr_blop",
      "olaf",
      "pinata",
      "pixi",
      "professor_nose",
      "robo_mixel",
      "rudolf",
      "sarina",
      "sky",
      "spooky",
      "swan",
      "tico",
      "t_rex"
   );

   static void atomic(YamlConfiguration var0, Path var1) throws Exception {
      Files.createDirectories(var1.getParent());
      Path var2 = var1.resolveSibling(var1.getFileName() + ".tmp");
      var0.save(var2.toFile());

      try {
         Files.move(var2, var1, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } catch (AtomicMoveNotSupportedException var4) {
         Files.move(var2, var1, StandardCopyOption.REPLACE_EXISTING);
      }
   }

   static void save() throws Exception {
      atomic(data, file);
   }

   static void install(JavaPlugin var0) throws Exception {
      plugin = var0;
      file = var0.getDataFolder().toPath().resolve("luxury-accounts.yml");
      data = new YamlConfiguration();
      if (Files.exists(file)) {
         data.load(file.toFile());
      }

      listener = new LuxuryAccounts582();
      Bukkit.getPluginManager().registerEvents(listener, var0);

      for (String var2 : List.of("pets", "booster")) {
         PluginCommand var3 = var0.getCommand(var2);
         if (var3 == null) {
            throw new IllegalStateException("Befehl fehlt: " + var2);
         }

         var3.setExecutor(listener);
         var3.setTabCompleter((var0x, var1, var2x, var3x) -> List.of());
         var0.getConfig().set("rank-benefits.commands." + var2 + ".minimum-rank", "spieler");
         var0.getConfig().set("rank-benefits.commands." + var2 + ".prepared-only", false);
      }

      var0.saveConfig();
   }

   static List<String> owned(UUID var0) {
      return data.getStringList("players." + var0 + ".pets");
   }

   static String path(Player var0) {
      return "players." + var0.getUniqueId() + ".";
   }

   static void award(Player var0, String var1) throws Exception {
      String var2 = path(var0);
      if (var1.equals("booster")) {
         long var10 = data.getLong(var2 + "booster-bombs", 0L);
         data.set(var2 + "booster-bombs", Math.addExact(var10, 1L));

         try {
            save();
         } catch (Exception var8) {
            data.set(var2 + "booster-bombs", var10);
            throw var8;
         }
      } else {
         if (!var1.equals("pet")) {
            throw new IllegalArgumentException(var1);
         }

         List var3 = owned(var0.getUniqueId());
         ArrayList var4 = new ArrayList<>(PETS);
         var4.removeAll(var3);
         if (var4.isEmpty()) {
            Object var11 = Vote552.call(plugin, "economy");
            Vote552.call(var11, "deposit", var0.getUniqueId(), var0.getName(), "tp-taler", 1000.0);
            Vote552.call(var11, "save");
            SpecialRewards576.msg(var0, "&8► &7Du besitzt bereits alle Haustiere und erhältst &e1.000 TP-Taler&7.");
         } else {
            String var5 = (String)var4.get(ThreadLocalRandom.current().nextInt(var4.size()));
            ArrayList var6 = new ArrayList(var3);
            var6.add(var5);
            data.set(var2 + "pets", var6);

            try {
               save();
            } catch (Exception var9) {
               data.set(var2 + "pets", var3);
               throw var9;
            }

            SpecialRewards576.msg(var0, "&8► &aNeues Haustier freigeschaltet: &e" + label(var5) + " &8(&7/pets&8)");
         }
      }
   }

   static String label(String var0) {
      if (Pets608.plugin != null && Pets608.pets.containsKey(var0)) {
         return Pets608.pets.get(var0).name();
      }

      StringBuilder var1 = new StringBuilder();

      for (String var5 : var0.replace("mixel", "TPoD").split("_")) {
         if (!var1.isEmpty()) {
            var1.append(' ');
         }

         var1.append(Character.toUpperCase(var5.charAt(0))).append(var5.substring(1));
      }

      return var1.toString();
   }

   static ItemStack petItem(String var0) {
      ItemStack var1 = BeginnerItems577.named("PAPER", "&e" + label(var0), "&8► &fKlicke, um dieses Haustier auszuwählen.");
      ItemMeta var2 = var1.getItemMeta();
      var2.setItemModel(NamespacedKey.minecraft("tpod/pets/" + var0));
      var1.setItemMeta(var2);
      return var1;
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var1 instanceof Player var5) {
         try {
            if (var2.getName().equals("booster")) {
               SpecialRewards576.msg(var5, "&8► &7Booster-Bomben: &e" + data.getLong(path(var5) + "booster-bombs", 0L));
               return true;
            }

            LuxuryAccounts582.Menu var6 = new LuxuryAccounts582.Menu();
            var6.pets = owned(var5.getUniqueId()).stream().filter(PETS::contains).toList();
            var6.inv = Bukkit.createInventory(var6, 54, SpecialRewards576.text("       &8Deine Haustiere"));

            for (int var7 = 0; var7 < var6.pets.size(); var7++) {
               var6.inv.setItem(var7, petItem(var6.pets.get(var7)));
            }

            var6.inv.setItem(49, BeginnerItems577.named("BARRIER", "&cHaustier ausblenden"));
            var5.openInventory(var6.inv);
         } catch (Exception var8) {
            plugin.getLogger().log(Level.WARNING, "Haustiere", var8);
            SpecialRewards576.no(var5);
         }

         return true;
      } else {
         return true;
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void click(InventoryClickEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof LuxuryAccounts582.Menu var2 && var1.getWhoClicked() instanceof Player var3) {
         var1.setCancelled(true);
         int var9 = var1.getRawSlot();
         if (var9 == 49 || var9 >= 0 && var9 < var2.pets.size()) {
            String var5 = data.getString(path(var3) + "selected", "");
            data.set(path(var3) + "selected", var9 == 49 ? null : var2.pets.get(var9));

            try {
               save();
               despawn(var3.getUniqueId());
               var3.closeInventory();
               var3.playSound(var3.getLocation(), "block.note_block.chime", 1.0F, 1.0F);
            } catch (Exception var7) {
               data.set(path(var3) + "selected", var5);
               SpecialRewards576.no(var3);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof LuxuryAccounts582.Menu) {
         var1.setCancelled(true);
      }
   }

   static void tick() {
   }

   static void despawn(UUID var0) {
      ItemDisplay var1 = followers.remove(var0);
      if (var1 != null) {
         var1.remove();
      }
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      despawn(var1.getPlayer().getUniqueId());
   }

   static void close() {
      for (UUID var1 : new ArrayList<>(followers.keySet())) {
         despawn(var1);
      }

      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      plugin = null;
      data = null;
   }

   static class Menu implements InventoryHolder {
      Inventory inv;
      List<String> pets;

      public Inventory getInventory() {
         return this.inv;
      }
   }
}
