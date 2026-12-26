package de.maxzwo.tpodcore;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class ItemSafety604 implements Listener {
   static JavaPlugin plugin;
   static ItemSafety604 listener;
   static BukkitTask tick;
   static final Map<UUID, Long> warned = new HashMap<>();
   static final Map<UUID, List<ItemStack>> carried = new HashMap<>();
   static final Map<UUID, BitSet> deleted = new HashMap<>();
   static final Map<UUID, Long> deleteAt = new HashMap<>();
   static final Set<UUID> syncing = new HashSet<>();

   public static void install(JavaPlugin var0) {
      if (listener == null) {
         plugin = var0;
         listener = new ItemSafety604();
         Bukkit.getPluginManager().registerEvents(listener, var0);

         try {
            migrate();
         } catch (Exception var2) {
            var0.getLogger().log(Level.WARNING, "Magnet-Darstellung aktualisieren", var2);
         }

         tick = Bukkit.getScheduler()
            .runTaskTimer(
               var0,
               () -> {
                  for (Player var1 : Bukkit.getOnlinePlayers()) {
                     clean(var1.getInventory());
                     if (var1.getGameMode() != GameMode.CREATIVE
                        && carried.containsKey(var1.getUniqueId())
                        && !held(var1).isEmpty()
                        && System.currentTimeMillis() - warned.getOrDefault(var1.getUniqueId(), 0L) > 30000L) {
                        flush(var1);
                        var1.updateInventory();
                     }
                  }
               },
               20L,
               20L
            );
      }
   }

   static boolean special(ItemStack var0) {
      return var0 != null && !var0.getType().isAir() && DeathStore590.special(var0);
   }

   static ItemStack tidy(ItemStack var0) {
      if (var0 != null && BeginnerItems577.kind(var0).equals("crate_magnet") && var0.hasItemMeta()) {
         ItemMeta var1 = var0.getItemMeta();
         if (var1.lore() == null) {
            return var0;
         }

         ArrayList var2 = new ArrayList(var1.lore());
         boolean var3 = var2.removeIf(var0x -> PlainTextComponentSerializer.plainText().serialize(var0x).contains("Rechtsklick zum Aktivieren"));
         if (!var3) {
            return var0;
         }

         while (!var2.isEmpty() && PlainTextComponentSerializer.plainText().serialize((Component)var2.get(var2.size() - 1)).isBlank()) {
            var2.remove(var2.size() - 1);
         }

         ItemStack var4 = var0.clone();
         var1.lore(var2);
         var4.setItemMeta(var1);
         return var4;
      } else {
         return var0;
      }
   }

   static void clean(Inventory var0) {
      for (int var1 = 0; var1 < var0.getSize(); var1++) {
         ItemStack var2 = var0.getItem(var1);
         ItemStack var3 = tidy(var2);
         if (var2 != var3) {
            var0.setItem(var1, var3);
         }
      }
   }

   static void deny(Player var0) {
      Bukkit.getScheduler().runTask(plugin, () -> {
         if (var0.isOnline()) {
            var0.updateInventory();
         }
      });
   }

   static NamespacedKey heldKey() {
      return new NamespacedKey(plugin, "creative-owned-cursor");
   }

   static List<ItemStack> held(Player var0) {
      return carried.computeIfAbsent(var0.getUniqueId(), var1 -> {
         ArrayList var2 = new ArrayList();
         byte[] var3 = (byte[])var0.getPersistentDataContainer().get(heldKey(), PersistentDataType.BYTE_ARRAY);
         if (var3 == null) {
            return var2;
         }

         try (DataInputStream var4 = new DataInputStream(new ByteArrayInputStream(var3))) {
            int var5 = var4.readInt();
            if (var5 >= 0 && var5 <= 4096) {
               for (int var6 = 0; var6 < var5; var6++) {
                  int var7 = var4.readInt();
                  if (var7 < 1 || var7 > 1048576 || var7 > var4.available()) {
                     throw new IOException("Ungültiger Item-Block");
                  }

                  ItemStack var8 = tidy(ItemStack.deserializeBytes(var4.readNBytes(var7)));
                  if (special(var8)) {
                     var2.add(var8);
                  }
               }

               return var2;
            } else {
               throw new IOException("Ungültiger Zwischenbestand");
            }
         } catch (Exception var11) {
            plugin.getLogger().log(Level.SEVERE, "Creative-Zwischenbestand konnte nicht gelesen werden", var11);
            return var2;
         }
      });
   }

   static void persist(Player var0) {
      List var1 = held(var0);
      if (var1.isEmpty()) {
         var0.getPersistentDataContainer().remove(heldKey());
      } else {
         try (
            ByteArrayOutputStream var2 = new ByteArrayOutputStream();
            DataOutputStream var3 = new DataOutputStream(var2);
         ) {
            var3.writeInt(var1.size());

            for (ItemStack var5 : var1) {
               byte[] var6 = var5.serializeAsBytes();
               var3.writeInt(var6.length);
               var3.write(var6);
            }

            var0.getPersistentDataContainer().set(heldKey(), PersistentDataType.BYTE_ARRAY, var2.toByteArray());
         } catch (IOException var11) {
            throw new IllegalStateException(var11);
         }
      }
   }

   static void queue(Player var0) {
      warned.put(var0.getUniqueId(), System.currentTimeMillis());
      persist(var0);
      if (syncing.add(var0.getUniqueId())) {
         Bukkit.getScheduler().runTask(plugin, () -> {
            syncing.remove(var0.getUniqueId());
            if (var0.isOnline()) {
               persist(var0);
               var0.saveData();
               if (held(var0).isEmpty()) {
                  var0.updateInventory();
               }
            }
         });
      }
   }

   static void stash(Player var0, ItemStack var1) {
      if (special(var1)) {
         held(var0).add(ItemText584.normalize(var1).clone());
      }
   }

   static boolean same(ItemStack var0, ItemStack var1) {
      return var0 != null && var1 != null && (var0.isSimilar(var1) || ItemText584.normalize(var0).isSimilar(ItemText584.normalize(var1)));
   }

   static int stock(Player var0, ItemStack var1, int var2) {
      int var3 = 0;

      for (ItemStack var5 : held(var0)) {
         if (same(var5, var1)) {
            var3 += var5.getAmount();
         }
      }

      for (int var6 = 0; var6 < var0.getInventory().getSize(); var6++) {
         ItemStack var7 = var0.getInventory().getItem(var6);
         if (var6 != var2 && var7 != null && same(var7, var1)) {
            var3 += var7.getAmount();
         }
      }

      return var3;
   }

   static boolean take(Player var0, ItemStack var1, int var2) {
      if (stock(var0, var1, var2) < var1.getAmount()) {
         return false;
      }

      int var3 = var1.getAmount();
      List var4 = held(var0);
      ListIterator var5 = var4.listIterator();

      while (var5.hasNext() && var3 > 0) {
         ItemStack var6 = (ItemStack)var5.next();
         if (same(var6, var1)) {
            int var7 = Math.min(var3, var6.getAmount());
            var3 -= var7;
            if (var7 == var6.getAmount()) {
               var5.remove();
            } else {
               var5.set(var6.asQuantity(var6.getAmount() - var7));
            }
         }
      }

      for (int var8 = 0; var8 < var0.getInventory().getSize() && var3 > 0; var8++) {
         ItemStack var9 = var0.getInventory().getItem(var8);
         if (var8 != var2 && var9 != null && same(var9, var1)) {
            int var10 = Math.min(var3, var9.getAmount());
            var3 -= var10;
            var0.getInventory().setItem(var8, var10 == var9.getAmount() ? null : var9.asQuantity(var9.getAmount() - var10));
         }
      }

      persist(var0);
      return true;
   }

   static boolean consumeDrop(Player var0, ItemStack var1) {
      return take(var0, var1, -1);
   }

   static int inventorySlot(int var0) {
      if (var0 >= 36 && var0 <= 44) {
         return var0 - 36;
      } else if (var0 >= 9 && var0 <= 35) {
         return var0;
      } else if (var0 >= 5 && var0 <= 8) {
         return 44 - var0;
      } else {
         return var0 == 45 ? 40 : -1;
      }
   }

   static boolean transfer(Player var0, int var1, ItemStack var2) {
      ItemStack var3 = var0.getInventory().getItem(var1);
      ArrayList var4 = new ArrayList();

      for (ItemStack var6 : held(var0)) {
         var4.add(var6.clone());
      }

      stash(var0, var3);
      if (special(var2) && !take(var0, var2, var1)) {
         carried.put(var0.getUniqueId(), var4);
         persist(var0);
         return false;
      } else {
         queue(var0);
         return true;
      }
   }

   static void discardDestroyed(Player var0) {
      BitSet var1 = deleted.get(var0.getUniqueId());
      if (var1 != null && var1.cardinality() >= 36) {
         held(var0).clear();
         persist(var0);
         deleted.remove(var0.getUniqueId());
         deleteAt.remove(var0.getUniqueId());
      }
   }

   static void observeDelete(Player var0, int var1, ItemStack var2) {
      int var3 = inventorySlot(var1);
      if (var3 >= 0 && var3 < 36) {
         long var4 = System.currentTimeMillis();
         if (var4 - deleteAt.getOrDefault(var0.getUniqueId(), 0L) > 2000L) {
            deleted.remove(var0.getUniqueId());
         }

         deleteAt.put(var0.getUniqueId(), var4);
         if (var2 != null && !var2.getType().isAir()) {
            deleted.remove(var0.getUniqueId());
         } else {
            deleted.computeIfAbsent(var0.getUniqueId(), var0x -> new BitSet()).set(var3);
            Bukkit.getScheduler().runTask(plugin, () -> discardDestroyed(var0));
         }
      }
   }

   static void flush(Player var0) {
      discardDestroyed(var0);
      ArrayList var1 = new ArrayList<>(held(var0));
      if (!var1.isEmpty()) {
         held(var0).clear();
         HashMap var2 = var0.getInventory().addItem(var1.toArray(ItemStack[]::new));

         for (ItemStack var4 : var2.values()) {
            held(var0).add(var4.clone());
         }

         persist(var0);
         var0.saveData();
      }
   }

   static void creativeDrop(Player var0, ItemStack var1) {
      ItemStack var2 = var1.clone();
      if (!consumeDrop(var0, var2)) {
         deny(var0);
      } else {
         Item var3 = var0.getWorld().dropItem(var0.getEyeLocation().subtract(0.0, 0.3, 0.0), var2);
         var3.setVelocity(var0.getLocation().getDirection().multiply(0.3));
         PlayerDropItemEvent var4 = new PlayerDropItemEvent(var0, var3);
         Bukkit.getPluginManager().callEvent(var4);
         if (var4.isCancelled()) {
            var3.remove();
            var0.getInventory().addItem(new ItemStack[]{var2});
         }

         persist(var0);
         var0.saveData();
         deny(var0);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void creative(InventoryCreativeEvent var1) {
      if (var1.getWhoClicked() instanceof Player var2) {
         ItemStack var5 = var1.getCursor();
         observeDelete(var2, var1.getRawSlot(), var5);
         if (var5 != null) {
            ItemStack var4 = ItemText584.normalize(var5);
            if (var4 != var5) {
               var5 = var4;
               var1.setCursor(var4);
            }
         }

         if (special(var5) || special(var1.getCurrentItem())) {
            if (var1.getRawSlot() < 0) {
               var1.setCancelled(true);
               if (special(var5)) {
                  creativeDrop(var2, var5);
               }
            } else {
               int var6 = inventorySlot(var1.getRawSlot());
               if (var6 < 0 || var6 >= var2.getInventory().getSize() || !transfer(var2, var6, var5)) {
                  var1.setCancelled(true);
                  deny(var2);
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void click(InventoryClickEvent var1) {
      if ((var1.getClick() == ClickType.MIDDLE || var1.getAction() == InventoryAction.CLONE_STACK)
         && (special(var1.getCurrentItem()) || special(var1.getCursor()))) {
         var1.setCancelled(true);
         if (var1.getWhoClicked() instanceof Player var2) {
            deny(var2);
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void opened(InventoryOpenEvent var1) {
      clean(var1.getInventory());
      if (var1.getPlayer() instanceof Player var2) {
         clean(var2.getInventory());
      }
   }

   @EventHandler
   public void joined(PlayerJoinEvent var1) {
      clean(var1.getPlayer().getInventory());
      flush(var1.getPlayer());
   }

   static void finishCreative(Player var0) {
      held(var0).clear();
      persist(var0);
      deleted.remove(var0.getUniqueId());
      deleteAt.remove(var0.getUniqueId());
      var0.saveData();
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void closed(InventoryCloseEvent var1) {
      if (var1.getPlayer() instanceof Player var2 && var2.getGameMode() == GameMode.CREATIVE) {
         finishCreative(var2);
      } else if (var1.getPlayer() instanceof Player var3) {
         flush(var3);
      }
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void mode(PlayerGameModeChangeEvent var1) {
      if (!var1.isCancelled()) {
         flush(var1.getPlayer());
      }
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void quit(PlayerQuitEvent var1) {
      flush(var1.getPlayer());
      carried.remove(var1.getPlayer().getUniqueId());
      syncing.remove(var1.getPlayer().getUniqueId());
   }

   @EventHandler(priority = EventPriority.LOWEST)
   public void command(PlayerCommandPreprocessEvent var1) {
      flush(var1.getPlayer());
   }

   static void migrate() throws Exception {
      for (CrateEngine556.Type var1 : new ArrayList<>(CrateEngine556.types.values())) {
         ConfigurationSection var2 = var1.cfg.getConfigurationSection("items");
         if (var2 != null) {
            YamlConfiguration var3 = new YamlConfiguration();
            var3.loadFromString(var1.cfg.saveToString());
            boolean var4 = false;

            for (String var6 : var2.getKeys(false)) {
               if (var2.get(var6) instanceof ItemStack var7) {
                  ItemStack var11 = tidy(var7);
                  if (var11 != var7) {
                     var3.set("items." + var6, var11);
                     var4 = true;
                  }
               }
            }

            if (var4) {
               Path var9 = plugin.getDataFolder().toPath().resolve("crates/" + var1.id + ".yml");
               Path var10 = plugin.getDataFolder().toPath().resolve("crate-migration-backup/magnet604/" + var1.id + ".yml");
               Files.createDirectories(var10.getParent());
               if (Files.exists(var9) && !Files.exists(var10)) {
                  Files.copy(var9, var10);
               }

               LuxuryAccounts582.atomic(var3, var9);
               CrateEngine556.types.put(var1.id, new CrateEngine556.Type(var1.id, var3));
            }
         }
      }
   }

   public static void close() {
      for (Player var1 : Bukkit.getOnlinePlayers()) {
         flush(var1);
      }

      carried.clear();
      deleted.clear();
      deleteAt.clear();
      syncing.clear();
      if (tick != null) {
         tick.cancel();
      }

      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      tick = null;
      listener = null;
      warned.clear();
      plugin = null;
   }
}
