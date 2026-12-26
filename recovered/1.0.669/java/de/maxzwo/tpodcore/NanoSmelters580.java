package de.maxzwo.tpodcore;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Furnace;
import org.bukkit.block.data.Directional;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.ItemDisplay.ItemDisplayTransform;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.Event.Result;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.FurnaceStartSmeltEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.CookingRecipe;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class NanoSmelters580 implements Listener {
   static JavaPlugin plugin;
   static NanoSmelters580 listener;
   static Path file;
   static boolean ready;
   static final NamespacedKey KEY = new NamespacedKey("tpodcore", "nano_smelter");
   static final Map<String, NanoSmelters580.Oven> ovens = new LinkedHashMap<>();
   static final Map<String, ItemDisplay> models = new HashMap<>();
   static final Set<String> validating = new HashSet<>();

   static String key(Block var0) {
      return var0.getWorld().getUID() + ":" + var0.getX() + ":" + var0.getY() + ":" + var0.getZ();
   }

   static NanoSmelters580.Oven oven(Block var0) {
      NanoSmelters580.Oven var1 = ovens.get(key(var0));
      return var1 != null
            && var0.getState() instanceof Furnace var2
            && var1.owner.toString().equals(var2.getPersistentDataContainer().get(KEY, PersistentDataType.STRING))
         ? var1
         : null;
   }

   static void save() throws IOException {
      if (!ready) {
         throw new IOException("Nano-Schmelzen nicht geladen");
      }

      YamlConfiguration var0 = new YamlConfiguration();

      for (NanoSmelters580.Oven var2 : ovens.values()) {
         String var3 = "ovens." + var2.key() + ".";
         var0.set(var3 + "world", var2.world.toString());
         var0.set(var3 + "x", var2.x);
         var0.set(var3 + "y", var2.y);
         var0.set(var3 + "z", var2.z);
         var0.set(var3 + "owner", var2.owner.toString());
      }

      Path var5 = file.resolveSibling("nano-smelters.yml.tmp");
      var0.save(var5.toFile());

      try {
         Files.move(var5, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
      } catch (AtomicMoveNotSupportedException var4) {
         Files.move(var5, file, StandardCopyOption.REPLACE_EXISTING);
      }
   }

   static void place(Player var0, Block var1, Block var2) throws Exception {
      if (ready && var1.getType().isAir() && var0.getGameMode() != GameMode.SPECTATOR && var0.getGameMode() != GameMode.ADVENTURE) {
         ItemStack var3 = var0.getInventory().getItemInMainHand().clone();
         if (ExpertSystems580.id(var3).equals("nano_smelter")) {
            if (usableAt(var0, var1.getLocation())) {
               BlockState var4 = var1.getState();
               if (!ExpertSystems580.mayPlace(var0, var1, Material.FURNACE, var3, var2)) {
                  SpecialRewards576.no(var0);
               } else {
                  NanoSmelters580.Oven var5 = new NanoSmelters580.Oven(var1.getWorld().getUID(), var1.getX(), var1.getY(), var1.getZ(), var0.getUniqueId());
                  Directional var6 = (Directional)var1.getBlockData();
                  var6.setFacing(var0.getFacing().getOppositeFace());
                  var1.setBlockData(var6, false);
                  Furnace var7 = (Furnace)var1.getState();
                  var7.getPersistentDataContainer().set(KEY, PersistentDataType.STRING, var5.owner.toString());
                  var7.customName(SpecialRewards576.text("&6Nano Schmelze"));
                  var7.update(true, false);
                  ovens.put(var5.key(), var5);

                  try {
                     save();
                     SpecialRewards576.consume(var0);
                     var0.saveData();
                     spawn(var5);
                     var0.playSound(var1.getLocation(), "block.stone.place", 1.0F, 1.0F);
                  } catch (Exception var11) {
                     ovens.remove(var5.key());
                     despawn(var5);
                     var4.update(true, false);
                     var0.getInventory().setItemInMainHand(var3);
                     var0.saveData();

                     try {
                        save();
                     } catch (Exception var10) {
                        var11.addSuppressed(var10);
                     }

                     throw var11;
                  }
               }
            } else {
               if (SpecialRewards576.farmWorld(var0.getWorld()) || SpecialRewards576.plotWorld(var0.getWorld())) {
                  SpecialRewards576.msg(var0, "&cDu kannst die Nano-Schmelze nur auf deinem eigenen Grundstück in der Plotwelt verwenden!");
                  SpecialRewards576.no(var0);
               }
            }
         }
      }
   }

   static void spawn(NanoSmelters580.Oven var0) throws Exception {
      Location var1 = var0.location();
      if (var1 != null && var1.getWorld().isChunkLoaded(var0.x >> 4, var0.z >> 4) && oven(var1.getBlock()) != null && !models.containsKey(var0.key())) {
         ItemStack var2 = ExpertItems580.create("nano_smelter");
         ItemDisplay var3 = (ItemDisplay)var1.getWorld()
            .spawn(
               var1.clone().add(0.5, 0.5, 0.5),
               ItemDisplay.class,
               var2x -> {
                  var2x.setPersistent(false);
                  var2x.setInvulnerable(true);
                  var2x.setItemStack(var2);
                  var2x.setItemDisplayTransform(ItemDisplayTransform.NONE);
                  var2x.setViewRange(1.0F);
                  var2x.setTransformation(
                     new Transformation(new Vector3f(), new Quaternionf().rotateY(rotation(var1.getBlock())), new Vector3f(1.005F), new Quaternionf())
                  );
               }
            );
         models.put(var0.key(), var3);
      }
   }

   static boolean usableAt(Player var0, Location var1) {
      return var1 != null && SpecialRewards576.plotWorld(var1.getWorld()) && OwnHolograms576.owned(var0, var1);
   }

   static float rotation(Block var0) {
      return (float) Math.PI + switch (((Directional)var0.getBlockData()).getFacing()) {
         case SOUTH -> (float) Math.PI;
         case EAST -> (float) (-Math.PI / 2);
         case WEST -> (float) (Math.PI / 2);
         default -> 0.0F;
      };
   }

   static void despawn(NanoSmelters580.Oven var0) {
      ItemDisplay var1 = models.remove(var0.key());
      if (var1 != null) {
         var1.remove();
      }
   }

   static boolean allowed(Player var0, NanoSmelters580.Oven var1) {
      return var1.owner.equals(var0.getUniqueId()) || var0.isOp() || var0.hasPermission("tpodcore.specialitems.admin");
   }

   static void confirm(Player var0, NanoSmelters580.Oven var1) throws Exception {
      if (allowed(var0, var1) && usableAt(var0, var1.location())) {
         NanoSmelters580.Menu var2 = new NanoSmelters580.Menu(var1.key());
         var2.inv = Bukkit.createInventory(var2, InventoryType.HOPPER, SpecialRewards576.text("     &8Nano Schmelze abbauen?"));
         var2.inv.setItem(0, (ItemStack)VoteMenus552.icon(false, "&cAbbrechen", List.of()));
         var2.inv.setItem(2, ExpertItems580.create("nano_smelter"));
         var2.inv.setItem(4, (ItemStack)VoteMenus552.icon(true, "&aAbbauen", List.of("&8▸ &fDer Inhalt wird zurückgegeben.")));
         var0.openInventory(var2.inv);
      } else {
         SpecialRewards576.no(var0);
      }
   }

   static void remove(Player var0, NanoSmelters580.Oven var1) throws Exception {
      if (allowed(var0, var1) && usableAt(var0, var1.location())) {
         Location var2 = var1.location();
         if (var2 != null && var2.getBlock().getState() instanceof Furnace var3) {
            ArrayList var14 = new ArrayList();
            var14.add(ExpertItems580.create("nano_smelter"));

            for (ItemStack var8 : var3.getInventory().getContents()) {
               if (var8 != null && !var8.getType().isAir()) {
                  var14.add(var8.clone());
               }
            }

            if (!Crates555.room(var0, var14)) {
               SpecialRewards576.no(var0);
            } else {
               validating.add(var1.key());

               boolean var15;
               try {
                  var15 = ExpertSystems580.mayRemove(var0, var2.getBlock());
               } finally {
                  validating.remove(var1.key());
               }

               if (!var15) {
                  SpecialRewards576.no(var0);
               } else {
                  ovens.remove(var1.key());

                  try {
                     save();
                  } catch (IOException var12) {
                     ovens.put(var1.key(), var1);
                     throw var12;
                  }

                  double var16 = 0.0;

                  for (Entry var9 : var3.getRecipesUsed().entrySet()) {
                     var16 += ((CookingRecipe)var9.getKey()).getExperience() * ((Integer)var9.getValue()).intValue();
                  }

                  var3.getInventory().clear();
                  var3.getSnapshotInventory().clear();
                  var3.setRecipesUsed(Collections.emptyMap());
                  var3.update(true, false);
                  var2.getBlock().setType(Material.AIR, false);
                  despawn(var1);
                  if (!var0.getInventory().addItem(var14.toArray(ItemStack[]::new)).isEmpty()) {
                     throw new IllegalStateException("Nano-Inventarausgabe unvollständig");
                  }

                  if (var16 > 0.0) {
                     var0.giveExp((int)Math.floor(var16));
                  }

                  var0.saveData();
                  var0.closeInventory();
                  var0.playSound(var0.getLocation(), "block.stone.break", 1.0F, 1.0F);
               }
            }
         }
      } else {
         SpecialRewards576.no(var0);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void interact(PlayerInteractEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND && var1.getClickedBlock() != null) {
         NanoSmelters580.Oven var2 = oven(var1.getClickedBlock());
         if (var2 != null) {
            if (var1.getAction() == Action.LEFT_CLICK_BLOCK) {
               var1.setCancelled(true);
            } else {
               if (var1.getAction() == Action.RIGHT_CLICK_BLOCK) {
                  if (var1.useInteractedBlock() == Result.DENY) {
                     return;
                  }

                  var1.setCancelled(true);
                  if (!usableAt(var1.getPlayer(), var2.location())) {
                     SpecialRewards576.no(var1.getPlayer());
                     SpecialRewards576.msg(var1.getPlayer(), "&cDu kannst die Nano-Schmelze nur auf deinem eigenen Grundstück in der Plotwelt verwenden!");
                     return;
                  }

                  if (var1.getPlayer().isSneaking()) {
                     SpecialRewards576.later(() -> confirm(var1.getPlayer(), var2));
                  } else {
                     SpecialRewards576.later(() -> {
                        if (oven(var1.getClickedBlock()) != null) {
                           var1.getPlayer().openInventory(((Furnace)var1.getClickedBlock().getState()).getInventory());
                        }
                     });
                  }
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void breakBlock(BlockBreakEvent var1) {
      NanoSmelters580.Oven var2 = oven(var1.getBlock());
      if (var2 != null && !validating.contains(var2.key())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void click(InventoryClickEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof NanoSmelters580.Menu var2 && var1.getWhoClicked() instanceof Player var3) {
         var1.setCancelled(true);
         if (var1.getRawSlot() == 0) {
            SpecialRewards576.later(() -> {
               SpecialRewards576.no(var3);
               var3.closeInventory();
            });
         } else if (var1.getRawSlot() == 4) {
            SpecialRewards576.later(() -> {
               if (var3.getOpenInventory().getTopInventory() == var2.inv) {
                  NanoSmelters580.Oven var2x = ovens.get(var2.id);
                  if (var2x != null) {
                     remove(var3, var2x);
                  }
               }
            });
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof NanoSmelters580.Menu) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void smelt(FurnaceStartSmeltEvent var1) {
      if (oven(var1.getBlock()) != null) {
         var1.setTotalCookTime(Math.max(1, Math.min(200, ExpertSystems580.settings.getInt("nano-smelter.cook-ticks", 10))));
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void piston(BlockPistonExtendEvent var1) {
      if (var1.getBlocks().stream().anyMatch(var0 -> oven(var0) != null)) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void retract(BlockPistonRetractEvent var1) {
      if (var1.getBlocks().stream().anyMatch(var0 -> oven(var0) != null)) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void explode(EntityExplodeEvent var1) {
      var1.blockList().removeIf(var0 -> oven(var0) != null);
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void explode(BlockExplodeEvent var1) {
      var1.blockList().removeIf(var0 -> oven(var0) != null);
   }

   @EventHandler
   public void load(ChunkLoadEvent var1) {
      for (NanoSmelters580.Oven var3 : ovens.values()) {
         if (var3.world.equals(var1.getWorld().getUID()) && var3.x >> 4 == var1.getChunk().getX() && var3.z >> 4 == var1.getChunk().getZ()) {
            try {
               spawn(var3);
            } catch (Exception var5) {
               plugin.getLogger().log(Level.WARNING, "Nano-Modell", var5);
            }
         }
      }
   }

   @EventHandler
   public void unload(ChunkUnloadEvent var1) {
      for (NanoSmelters580.Oven var3 : ovens.values()) {
         if (var3.world.equals(var1.getWorld().getUID()) && var3.x >> 4 == var1.getChunk().getX() && var3.z >> 4 == var1.getChunk().getZ()) {
            despawn(var3);
         }
      }
   }

   static void install(JavaPlugin var0) throws Exception {
      plugin = var0;
      file = var0.getDataFolder().toPath().resolve("nano-smelters.yml");
      YamlConfiguration var1 = new YamlConfiguration();
      if (Files.exists(file)) {
         var1.load(file.toFile());
      }

      ConfigurationSection var2 = var1.getConfigurationSection("ovens");
      if (var2 != null) {
         for (String var4 : var2.getKeys(false)) {
            String var5 = var4 + ".";
            NanoSmelters580.Oven var6 = new NanoSmelters580.Oven(
               UUID.fromString(var2.getString(var5 + "world")),
               var2.getInt(var5 + "x"),
               var2.getInt(var5 + "y"),
               var2.getInt(var5 + "z"),
               UUID.fromString(var2.getString(var5 + "owner"))
            );
            ovens.put(var6.key(), var6);
         }
      }

      ready = true;
      listener = new NanoSmelters580();
      Bukkit.getPluginManager().registerEvents(listener, var0);

      for (NanoSmelters580.Oven var8 : ovens.values()) {
         spawn(var8);
      }
   }

   static void refresh() {
      for (Entry var1 : new ArrayList<>(models.entrySet())) {
         NanoSmelters580.Oven var2 = ovens.get(var1.getKey());
         if (var2 != null) {
            Location var3 = var2.location();
            if (var3 != null) {
               if (oven(var3.getBlock()) == null) {
                  despawn(var2);
               } else {
                  Furnace var4 = (Furnace)var3.getBlock().getState();
                  ItemStack var5 = ((ItemDisplay)var1.getValue()).getItemStack();
                  ItemMeta var6 = var5.getItemMeta();
                  NamespacedKey var7 = NamespacedKey.minecraft(var4.getBurnTime() > 0 ? "tpod/special/nano_smelter_lit" : "tpod/special/nano_smelter");
                  if (!var7.equals(var6.getItemModel())) {
                     var6.setItemModel(var7);
                     var5.setItemMeta(var6);
                     ((ItemDisplay)var1.getValue()).setItemStack(var5);
                  }
               }
            }
         }
      }
   }

   static void close() {
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;

      for (NanoSmelters580.Oven var1 : ovens.values()) {
         despawn(var1);
      }

      ovens.clear();
      validating.clear();
      ready = false;
      plugin = null;
   }

   static class Menu implements InventoryHolder {
      final String id;
      Inventory inv;

      Menu(String var1) {
         this.id = var1;
      }

      public Inventory getInventory() {
         return this.inv;
      }
   }

   record Oven(UUID world, int x, int y, int z, UUID owner) {
      Location location() {
         World var1 = Bukkit.getWorld(this.world);
         return var1 == null ? null : new Location(var1, this.x, this.y, this.z);
      }

      String key() {
         return this.world + ":" + this.x + ":" + this.y + ":" + this.z;
      }
   }
}
