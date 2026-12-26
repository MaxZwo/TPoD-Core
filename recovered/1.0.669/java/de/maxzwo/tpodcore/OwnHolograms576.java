package de.maxzwo.tpodcore;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.event.world.WorldUnloadEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

final class OwnHolograms576 implements Listener {
   static JavaPlugin owner;
   static boolean operational;
   static Path file;
   static final NamespacedKey TAG = new NamespacedKey("tpodcore", "own_hologram");
   static final Map<UUID, OwnHolograms576.Holo> records = new LinkedHashMap<>();
   static final Map<UUID, OwnHolograms576.Pair> entities = new HashMap<>();
   static final Map<UUID, Long> clicks = new HashMap<>();

   static int visible(String var0) {
      String var1 = var0.replaceAll("(?i)(?:&|§)x(?:(?:&|§)[0-9a-f]){6}", "")
         .replaceAll("(?i)(?:&|§)#[0-9a-f]{6}", "")
         .replaceAll("(?i)(?:&|§)[0-9a-fk-orghijpqs]", "");
      return var1.codePointCount(0, var1.length());
   }

   static boolean validText(String var0) {
      return !var0.isBlank() && visible(var0) > 0 && visible(var0) <= 30 && var0.codePoints().noneMatch(Character::isISOControl);
   }

   static boolean owned(Player var0, Location var1) {
      if (!SpecialRewards576.plotWorld(var1.getWorld())) {
         return false;
      }

      try {
         Plugin var2 = Bukkit.getPluginManager().getPlugin("PlotSquared");
         if (var2 != null && var2.isEnabled()) {
            Class var3 = Class.forName("com.plotsquared.bukkit.util.BukkitUtil", true, var2.getClass().getClassLoader());
            Object var4 = var3.getMethod("adapt", Location.class).invoke(null, var1);
            Object var5 = Vote552.call(var4, "getPlot");
            return var5 != null && Boolean.TRUE.equals(Vote552.call(var5, "isOwner", var0.getUniqueId()));
         } else {
            return false;
         }
      } catch (Exception var6) {
         owner.getLogger().log(Level.FINE, "Grundstück konnte nicht geprüft werden", var6);
         return false;
      }
   }

   static boolean mayEdit(Player var0, OwnHolograms576.Holo var1) {
      Location var2 = var1.location();
      if (var2 != null && var1.player.equals(var0.getUniqueId()) && owned(var0, var2)) {
         return true;
      }

      SpecialRewards576.msg(var0, "&cDu kannst nur eigene Hologramme auf deinem Grundstück bearbeiten!");
      SpecialRewards576.no(var0);
      return false;
   }

   static void placeDialog(Player var0, Location var1, ItemStack var2) throws Exception {
      if (!operational) {
         SpecialRewards576.msg(var0, "&cDas Hologramm-System ist gerade nicht verfügbar.");
         SpecialRewards576.no(var0);
      } else if (!owned(var0, var1)) {
         SpecialRewards576.msg(var0, "&cDu kannst eigene Hologramme nur auf deinem Grundstück setzen!");
         SpecialRewards576.no(var0);
      } else {
         RewardDialog576.open(var0, "&eHologramm Text", "", 32767, var3 -> place(var0, var1, var2, var3));
      }
   }

   static void place(Player var0, Location var1, ItemStack var2, String var3) throws Exception {
      String var4 = var3.trim();
      if (!var4.isEmpty()) {
         if (SpecialRewards576.same(var0, var2) && owned(var0, var1)) {
            if (!validText(var4)) {
               SpecialRewards576.msg(var0, "&cDer Hologrammtext darf maximal 30 sichtbare Zeichen enthalten!");
               SpecialRewards576.no(var0);
            } else {
               OwnHolograms576.Holo var5 = new OwnHolograms576.Holo(
                  UUID.randomUUID(),
                  var0.getUniqueId(),
                  var1.getWorld().getName(),
                  var1.getWorld().getKey().toString(),
                  var1.getX(),
                  var1.getY(),
                  var1.getZ(),
                  var4
               );
               records.put(var5.id, var5);

               try {
                  spawn(var5);
                  save();
               } catch (Exception var7) {
                  records.remove(var5.id);
                  despawn(var5.id);
                  throw var7;
               }

               SpecialRewards576.consume(var0);
               SpecialRewards576.headSound(var0);
               SpecialRewards576.title(var0, "&a✔", "&a&oHologramm gesetzt");
            }
         }
      }
   }

   static void spawn(OwnHolograms576.Holo var0) {
      if (!entities.containsKey(var0.id)) {
         Location var1 = var0.location();
         if (var1 != null && var1.getWorld().isChunkLoaded(var1.getBlockX() >> 4, var1.getBlockZ() >> 4)) {
            TextDisplay var2 = (TextDisplay)var1.getWorld().spawn(var1, TextDisplay.class, var1x -> {
               var1x.setPersistent(false);
               var1x.setInvulnerable(true);
               var1x.setBillboard(Billboard.CENTER);
               var1x.setShadowed(true);
               var1x.setDefaultBackground(false);
               UiPolish628.transparent(var1x);
               var1x.setBackgroundColor(Color.fromARGB(0));
               var1x.setLineWidth(1024);
               var1x.text(SpecialRewards576.text(var0.text));
               var1x.getPersistentDataContainer().set(TAG, PersistentDataType.STRING, var0.id.toString());
            });

            try {
               Interaction var3 = (Interaction)var1.getWorld().spawn(var1.clone().add(0.0, -0.1, 0.0), Interaction.class, var1x -> {
                  var1x.setPersistent(false);
                  var1x.setInvulnerable(true);
                  var1x.setResponsive(true);
                  var1x.setInteractionHeight(0.5F);
                  var1x.setInteractionWidth(Math.max(0.65F, visible(var0.text) * 0.15F));
                  var1x.getPersistentDataContainer().set(TAG, PersistentDataType.STRING, var0.id.toString());
               });
               entities.put(var0.id, new OwnHolograms576.Pair(var2, var3));
            } catch (RuntimeException var4) {
               var2.remove();
               throw var4;
            }
         }
      }
   }

   static void despawn(UUID var0) {
      OwnHolograms576.Pair var1 = entities.remove(var0);
      if (var1 != null) {
         var1.text.remove();
         var1.hit.remove();
      }
   }

   static void save() throws IOException {
      if (!operational) {
         throw new IOException("Hologramm-System nicht verfügbar");
      }

      YamlConfiguration var0 = new YamlConfiguration();

      for (OwnHolograms576.Holo var2 : records.values()) {
         String var3 = "holograms." + var2.id + ".";
         var0.set(var3 + "owner", var2.player.toString());
         var0.set(var3 + "world", var2.world);
         var0.set(var3 + "world-key", var2.worldKey);
         var0.set(var3 + "x", var2.x);
         var0.set(var3 + "y", var2.y);
         var0.set(var3 + "z", var2.z);
         var0.set(var3 + "text", var2.text);
      }

      Files.createDirectories(file.getParent());
      Path var5 = file.resolveSibling(file.getFileName() + ".tmp");
      var0.save(var5.toFile());

      try {
         Files.move(var5, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
      } catch (AtomicMoveNotSupportedException var4) {
         Files.move(var5, file, StandardCopyOption.REPLACE_EXISTING);
      }
   }

   static void edit(Player var0, OwnHolograms576.Holo var1) {
      if (mayEdit(var0, var1)) {
         OwnHolograms576.Menu var2 = new OwnHolograms576.Menu(var1.id, false);
         var2.inv = Bukkit.createInventory(var2, InventoryType.HOPPER, SpecialRewards576.text("    &8Hologramm bearbeiten"));
         var2.inv
            .setItem(
               1,
               SpecialRewards576.item(
                  Material.NAME_TAG,
                  "&eHologramm umbenennen",
                  List.of("&8► &fGib dem Hologramm einen", "  &fneuen Anzeigetext.", "", "&8• &fPreis: &a1 Minecraft-Level")
               )
            );
         var2.inv
            .setItem(
               3,
               SpecialRewards576.item(
                  Material.LAVA_BUCKET,
                  "&cHologramm abbauen",
                  List.of("&8► &fKlicke hier, um das &eHologramm", "  &fin dein Inventar legen zu", "  &flassen.", "", "&8• &fPreis: &e&o500 ⛂")
               )
            );
         var0.openInventory(var2.inv);
      }
   }

   static void rename(Player var0, OwnHolograms576.Holo var1) throws Exception {
      if (mayEdit(var0, var1)) {
         var0.closeInventory();
         RewardDialog576.open(var0, "&eHologramm Text", var1.text, 32767, var2 -> renameText(var0, var1, var2));
      }
   }

   static void renameText(Player var0, OwnHolograms576.Holo var1, String var2) throws Exception {
      String var3 = var2.trim();
      OwnHolograms576.Holo var4 = records.get(var1.id);
      if (var4 != null && mayEdit(var0, var4) && !var3.isEmpty()) {
         if (!validText(var3)) {
            SpecialRewards576.msg(var0, "&cDer Hologrammtext darf maximal 30 sichtbare Zeichen enthalten!");
            SpecialRewards576.no(var0);
         } else if (!var3.equals(var4.text)) {
            if (var0.getLevel() < 1) {
               SpecialRewards576.msg(var0, "&cDu benötigst mindestens ein Minecraft-Level!");
               SpecialRewards576.no(var0);
            } else {
               OwnHolograms576.Holo var5 = new OwnHolograms576.Holo(var4.id, var4.player, var4.world, var4.worldKey, var4.x, var4.y, var4.z, var3);
               records.put(var4.id, var5);

               try {
                  save();
               } catch (IOException var7) {
                  records.put(var4.id, var4);
                  throw var7;
               }

               var0.setLevel(var0.getLevel() - 1);
               OwnHolograms576.Pair var6 = entities.get(var4.id);
               if (var6 != null) {
                  var6.text.text(SpecialRewards576.text(var3));
                  var6.hit.setInteractionWidth(Math.max(0.65F, visible(var3) * 0.15F));
               }

               var0.playSound(var0.getLocation(), "block.anvil.use", 1.0F, 1.0F);
               SpecialRewards576.title(var0, "&a✔", "&e&oText erfolgreich geändert");
            }
         }
      }
   }

   static void confirm(Player var0, OwnHolograms576.Holo var1) throws Exception {
      if (mayEdit(var0, var1)) {
         OwnHolograms576.Menu var2 = new OwnHolograms576.Menu(var1.id, true);
         var2.inv = Bukkit.createInventory(var2, InventoryType.HOPPER, SpecialRewards576.text("    &8Hologramm abbauen?"));
         var2.inv.setItem(0, (ItemStack)VoteMenus552.icon(false, "&cHologramm nicht abbauen", List.of()));
         var2.inv.setItem(2, SpecialRewards576.item(Material.ARMOR_STAND, "&eHologramm", List.of()));
         var2.inv.setItem(4, (ItemStack)VoteMenus552.icon(true, "&aHologramm abbauen", List.of("&8► &fPreis: &e&o500 ⛂")));
         var0.openInventory(var2.inv);
      }
   }

   static void remove(Player var0, OwnHolograms576.Holo var1) throws Exception {
      if (mayEdit(var0, var1)) {
         if (!SpecialRewards576.room(var0, "own_hologram")) {
            SpecialRewards576.msg(var0, "&cDu hast nicht genügend Platz in deinem Inventar.");
            SpecialRewards576.no(var0);
         } else {
            Object var2 = Vote552.call(owner, "economy");
            double var3 = 500.0;
            if (!Boolean.TRUE.equals(Vote552.call(var2, "withdraw", var0.getUniqueId(), var0.getName(), "muenzen", var3))) {
               SpecialRewards576.msg(var0, "&cDu hast nicht genügend Münzen!");
               SpecialRewards576.no(var0);
            } else {
               records.remove(var1.id);

               try {
                  save();
               } catch (IOException var6) {
                  records.put(var1.id, var1);
                  Vote552.call(var2, "deposit", var0.getUniqueId(), var0.getName(), "muenzen", var3);
                  throw var6;
               }

               despawn(var1.id);
               SpecialRewards576.give(var0, "own_hologram");
               Vote552.call(var2, "save");
               var0.closeInventory();
               var0.playSound(var0.getLocation(), "item.armor.equip_generic", 1.0F, 1.0F);
               SpecialRewards576.title(var0, "&a✔", "&e&oHologramm abgebaut");
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void click(InventoryClickEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof OwnHolograms576.Menu var2) {
         var1.setCancelled(true);
         if (var1.getWhoClicked() instanceof Player var6) {
            OwnHolograms576.Holo var7 = records.get(var2.id);
            if (var7 == null) {
               SpecialRewards576.later(var6::closeInventory);
            } else {
               int var5 = var1.getRawSlot();
               SpecialRewards576.later(() -> {
                  if (var6.getOpenInventory().getTopInventory() == var2.inv) {
                     OwnHolograms576.Holo var3 = records.get(var2.id);
                     if (var3 != null) {
                        if (var2.confirm) {
                           if (var5 == 0) {
                              var6.closeInventory();
                           } else if (var5 == 4) {
                              remove(var6, var3);
                           }
                        } else if (var5 == 1) {
                           rename(var6, var3);
                        } else if (var5 == 3) {
                           confirm(var6, var3);
                        }
                     }
                  }
               });
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof OwnHolograms576.Menu) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void interact(PlayerInteractEntityEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND) {
         String var2 = (String)var1.getRightClicked().getPersistentDataContainer().get(TAG, PersistentDataType.STRING);
         if (var2 != null) {
            var1.setCancelled(true);
            long var3 = System.currentTimeMillis();
            if (var3 - clicks.getOrDefault(var1.getPlayer().getUniqueId(), 0L) >= 200L) {
               clicks.put(var1.getPlayer().getUniqueId(), var3);

               try {
                  OwnHolograms576.Holo var5 = records.get(UUID.fromString(var2));
                  if (var5 != null) {
                     edit(var1.getPlayer(), var5);
                  }
               } catch (IllegalArgumentException var6) {
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void damage(EntityDamageEvent var1) {
      if (var1.getEntity().getPersistentDataContainer().has(TAG, PersistentDataType.STRING)) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void chunkLoad(ChunkLoadEvent var1) {
      for (OwnHolograms576.Holo var3 : records.values()) {
         Location var4 = var3.location();
         if (var4 != null
            && var4.getWorld() == var1.getWorld()
            && var4.getBlockX() >> 4 == var1.getChunk().getX()
            && var4.getBlockZ() >> 4 == var1.getChunk().getZ()) {
            spawn(var3);
         }
      }
   }

   @EventHandler(ignoreCancelled = true)
   public void chunkUnload(ChunkUnloadEvent var1) {
      for (OwnHolograms576.Holo var3 : records.values()) {
         Location var4 = var3.location();
         if (var4 != null
            && var4.getWorld() == var1.getWorld()
            && var4.getBlockX() >> 4 == var1.getChunk().getX()
            && var4.getBlockZ() >> 4 == var1.getChunk().getZ()) {
            despawn(var3.id);
         }
      }
   }

   @EventHandler
   public void worldLoad(WorldLoadEvent var1) {
      for (OwnHolograms576.Holo var3 : records.values()) {
         spawn(var3);
      }
   }

   @EventHandler(ignoreCancelled = true)
   public void worldUnload(WorldUnloadEvent var1) {
      for (OwnHolograms576.Holo var3 : records.values()) {
         Location var4 = var3.location();
         if (var4 != null && var4.getWorld() == var1.getWorld()) {
            despawn(var3.id);
         }
      }
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      clicks.remove(var1.getPlayer().getUniqueId());
   }

   static void install(JavaPlugin var0) {
      owner = var0;
      file = owner.getDataFolder().toPath().resolve("own-holograms.yml");

      try {
         YamlConfiguration var1 = new YamlConfiguration();
         if (Files.exists(file)) {
            var1.load(file.toFile());
         }

         ConfigurationSection var2 = var1.getConfigurationSection("holograms");
         if (var2 != null) {
            for (String var4 : var2.getKeys(false)) {
               String var5 = "holograms." + var4 + ".";

               try {
                  OwnHolograms576.Holo var6 = new OwnHolograms576.Holo(
                     UUID.fromString(var4),
                     UUID.fromString(var1.getString(var5 + "owner", "")),
                     var1.getString(var5 + "world", ""),
                     var1.getString(var5 + "world-key", "minecraft:" + var1.getString(var5 + "world", "").toLowerCase(Locale.ROOT)),
                     var1.getDouble(var5 + "x"),
                     var1.getDouble(var5 + "y"),
                     var1.getDouble(var5 + "z"),
                     var1.getString(var5 + "text", "")
                  );
                  records.put(var6.id, var6);
               } catch (Exception var7) {
                  throw new IOException("Ungültiger Hologramm-Eintrag " + var4, var7);
               }
            }
         }

         operational = true;
         Bukkit.getPluginManager().registerEvents(new OwnHolograms576(), owner);

         for (OwnHolograms576.Holo var10 : records.values()) {
            spawn(var10);
         }
      } catch (Exception var8) {
         owner.getLogger().log(Level.SEVERE, "Eigene Hologramme konnten nicht geladen werden; Datei bleibt unverändert", var8);
         records.clear();
         operational = false;
      }
   }

   static void close() {
      for (UUID var1 : new ArrayList<>(entities.keySet())) {
         despawn(var1);
      }

      records.clear();
      clicks.clear();
      owner = null;
      operational = false;
   }

   record Holo(UUID id, UUID player, String world, String worldKey, double x, double y, double z, String text) {
      Location location() {
         World var1 = Bukkit.getWorld(NamespacedKey.fromString(this.worldKey));
         if (var1 == null) {
            var1 = Bukkit.getWorld(this.world);
         }

         return var1 == null ? null : new Location(var1, this.x, this.y, this.z);
      }
   }

   static class Menu implements InventoryHolder {
      final UUID id;
      final boolean confirm;
      Inventory inv;

      Menu(UUID var1, boolean var2) {
         this.id = var1;
         this.confirm = var2;
      }

      public Inventory getInventory() {
         return this.inv;
      }
   }

   record Pair(TextDisplay text, Interaction hit) {
   }
}
