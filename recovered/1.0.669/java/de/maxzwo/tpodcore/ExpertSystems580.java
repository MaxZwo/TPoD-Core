package de.maxzwo.tpodcore;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

public final class ExpertSystems580 implements Listener {
   static JavaPlugin owner;
   static YamlConfiguration settings;
   static final NamespacedKey MAGNET_ACTIVE = new NamespacedKey("tpodcore", "crate_magnet_active");
   static final NamespacedKey CARPET_READY = new NamespacedKey("tpodcore", "carpet_ready");
   static final NamespacedKey CARPET_END = new NamespacedKey("tpodcore", "carpet_end");
   static final NamespacedKey PLATFORM_READY = new NamespacedKey("tpodcore", "platform_ready");
   static BukkitTask task;
   static boolean validatingPlace;
   static final Map<UUID, Long> flying = new HashMap<>();
   static final Map<UUID, String> flyingItems = new HashMap<>();
   static final NamespacedKey CARPET_ITEM_READY = new NamespacedKey("tpodcore", "carpet_item_ready");
   static final NamespacedKey CARPET_ITEM_ID = new NamespacedKey("tpodcore", "carpet_item_id");
   static final Map<Location, UUID> sponges = new HashMap<>();
   static final Set<Location> waterSponges = new HashSet<>();
   static final List<String> CATALOG = new ArrayList<>(ExpertItems580.IDS.stream().sorted().toList());

   static String id(ItemStack var0) {
      return BeginnerItems577.kind(var0);
   }

   static void saveSettings() throws Exception {
      settings.save(owner.getDataFolder().toPath().resolve("expert-items.yml").toFile());
   }

   static void cooldown(Player var0, long var1) {
      long var3 = Math.max(1L, (var1 - System.currentTimeMillis() + 999L) / 1000L);
      var0.sendActionBar(SpecialRewards576.text("&cCooldown &8▸ &e" + var3 + (var3 == 1L ? " Sekunde" : " Sekunden")));
   }

   static void carpet(Player var0) throws Exception {
      long var1 = System.currentTimeMillis();
      ItemStack var3 = var0.getInventory().getItemInMainHand();
      if (id(var3).equals("flying_carpet")) {
         PersistentDataContainer var4 = var3.getItemMeta().getPersistentDataContainer();
         String var5 = (String)var4.getOrDefault(CARPET_ITEM_ID, PersistentDataType.STRING, "");
         if (flying.containsKey(var0.getUniqueId())) {
            if (var5.equals(flyingItems.get(var0.getUniqueId()))) {
               endCarpet(var0);
            } else {
               SpecialRewards576.no(var0);
            }
         } else {
            long var6 = (Long)var4.getOrDefault(CARPET_ITEM_READY, PersistentDataType.LONG, 0L);
            if (var6 > var1) {
               cooldown(var0, var6);
            } else {
               PotionEffect var8 = var0.getPotionEffect(PotionEffectType.LEVITATION);
               if (var8 != null) {
                  SpecialRewards576.no(var0);
               } else {
                  ItemStack var9 = var3.clone();
                  var9.setAmount(var3.getAmount() - 1);
                  if (var9.getAmount() > 0 && !Crates555.room(var0, List.of(var9))) {
                     SpecialRewards576.msg(var0, "&cDu hast nicht genügend Platz in deinem Inventar.");
                     SpecialRewards576.no(var0);
                  } else if (var0.addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, 600, 1, false, false, true))) {
                     ItemStack var10 = var3.asOne();
                     ItemMeta var11 = var10.getItemMeta();
                     String var12 = UUID.randomUUID().toString();
                     var11.getPersistentDataContainer().set(CARPET_ITEM_ID, PersistentDataType.STRING, var12);
                     var11.getPersistentDataContainer().set(CARPET_ITEM_READY, PersistentDataType.LONG, var1 + 60000L);
                     var10.setItemMeta(var11);
                     var0.getInventory().setItemInMainHand(var10);
                     if (var9.getAmount() > 0) {
                        var0.getInventory().addItem(new ItemStack[]{var9});
                     }

                     flying.put(var0.getUniqueId(), var1 + 30000L);
                     flyingItems.put(var0.getUniqueId(), var12);
                     var0.getPersistentDataContainer().set(CARPET_END, PersistentDataType.LONG, var1 + 30000L);
                     var0.getPersistentDataContainer().remove(CARPET_READY);
                     var0.saveData();
                     var0.playSound(var0.getLocation(), "block.beacon.activate", 1.0F, 1.0F);
                  }
               }
            }
         }
      }
   }

   static void cleanCarpets(Player var0) {
      long var1 = System.currentTimeMillis();

      for (int var3 = 0; var3 < var0.getInventory().getSize(); var3++) {
         ItemStack var4 = var0.getInventory().getItem(var3);
         if (id(var4).equals("flying_carpet")) {
            ItemMeta var5 = var4.getItemMeta();
            PersistentDataContainer var6 = var5.getPersistentDataContainer();
            if (var6.has(CARPET_ITEM_READY, PersistentDataType.LONG) && (Long)var6.get(CARPET_ITEM_READY, PersistentDataType.LONG) <= var1) {
               var6.remove(CARPET_ITEM_READY);
               var6.remove(CARPET_ITEM_ID);
               var4.setItemMeta(var5);
               var0.getInventory().setItem(var3, var4);
            }
         }
      }
   }

   static Component magnetName(boolean var0) {
      return SpecialRewards576.text("&b&kG&r &#8AC4D9&lMagnetisches &#C4CBD2&lEisen &r&b&kG&r &r&8[" + (var0 ? "&a" : "&c") + "•&8]");
   }

   static boolean magnetActive(ItemStack var0) {
      return id(var0).equals("crate_magnet")
         && (Byte)var0.getItemMeta().getPersistentDataContainer().getOrDefault(MAGNET_ACTIVE, PersistentDataType.BYTE, (byte)0) == 1;
   }

   static void toggleMagnet(Player var0) {
      ItemStack var1 = var0.getInventory().getItemInMainHand();
      boolean var2 = !magnetActive(var1);
      ItemMeta var3 = var1.getItemMeta();
      var3.getPersistentDataContainer().set(MAGNET_ACTIVE, PersistentDataType.BYTE, (byte)(var2 ? 1 : 0));
      var3.displayName(magnetName(var2));
      var1.setItemMeta(var3);
      var0.getInventory().setItemInMainHand(var1);
      var0.playSound(var0.getLocation(), var2 ? "block.wooden_button.click_on" : "block.wooden_button.click_off", 1.0F, 1.0F);
      SpecialRewards576.title(var0, "&b&kG&r &#8AC4D9&lMagnetisches &#C4CBD2&lEisen &r&b&kG&r", "&8► " + (var2 ? "&a&oAktiviert" : "&c&oDeaktiviert"));
   }

   static void pull(Player var0) {
      if (!Crates555.busy(var0) && (magnetActive(var0.getInventory().getItemInMainHand()) || magnetActive(var0.getInventory().getItemInOffHand()))) {
         for (Entity var2 : var0.getWorld().getNearbyEntities(var0.getLocation(), 5.0, 5.0, 5.0)) {
            if (var2 instanceof Item var3
               && var3.getItemStack().getType() != Material.DRAGON_EGG
               && var3.getPickupDelay() < 32767
               && (var3.getOwner() == null || var3.getOwner().equals(var0.getUniqueId()))) {
               Vector var4 = var0.getLocation().add(0.0, 1.0, 0.0).toVector().subtract(var3.getLocation().toVector());
               double var5 = var4.length();
               if (!(var5 < 0.15)) {
                  Vector var7 = var4.normalize().multiply(0.28 + Math.min(var5 * 0.025, 0.14));
                  var7.setY(var7.getY() + 0.05);
                  var3.setVelocity(var7);
               }
            }
         }
      }
   }

   static void endCarpet(Player var0) {
      Long var1 = flying.remove(var0.getUniqueId());
      flyingItems.remove(var0.getUniqueId());
      if (var1 != null || var0.getPersistentDataContainer().has(CARPET_END, PersistentDataType.LONG)) {
         PotionEffect var2 = var0.getPotionEffect(PotionEffectType.LEVITATION);
         if (var2 != null && var2.getAmplifier() == 1 && var2.getDuration() <= 600) {
            var0.removePotionEffect(PotionEffectType.LEVITATION);
         }

         var0.getPersistentDataContainer().remove(CARPET_END);
         var0.playSound(var0.getLocation(), "block.beacon.deactivate", 1.0F, 1.0F);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void use(PlayerInteractEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND && var1.getAction().isRightClick()) {
         Player var2 = var1.getPlayer();
         String var3 = id(var2.getInventory().getItemInMainHand());

         try {
            if (var3.equals("crate_magnet") && var1.getAction() == Action.RIGHT_CLICK_AIR) {
               var1.setCancelled(true);
               toggleMagnet(var2);
            } else if (var3.equals("lava_sponge") && var1.getClickedBlock() != null) {
               var1.setCancelled(true);
               Block var8 = var1.getClickedBlock();
               LuxurySystems582.placeSponge(var2, var8.isLiquid() ? var8 : var8.getRelative(var1.getBlockFace()), var8, false);
            } else if (var3.equals("flying_carpet")) {
               var1.setCancelled(true);
               carpet(var2);
            } else if (var3.equals("aether_platform")) {
               var1.setCancelled(true);
               if (!SpecialRewards576.plotWorld(var2.getWorld())) {
                  SpecialRewards576.msg(var2, "&cDieses Item ist nur in der Plotwelt benutzbar!");
                  SpecialRewards576.no(var2);
                  return;
               }

               long var4 = (Long)var2.getPersistentDataContainer().getOrDefault(PLATFORM_READY, PersistentDataType.LONG, 0L);
               if (var4 > System.currentTimeMillis()) {
                  cooldown(var2, var4);
                  return;
               }

               ItemStack var6 = var2.getInventory().getItemInMainHand().clone();
               RewardDialog576.open(var2, "&bAetherplattform", "", 3, var2x -> {
                  if (!var2x.isBlank()) {
                     int var3x;
                     try {
                        var3x = Integer.parseInt(var2x.trim());
                     } catch (NumberFormatException var5) {
                        SpecialRewards576.msg(var2, "&cBitte gib eine gültige Anzahl an Blöcken ein!");
                        SpecialRewards576.no(var2);
                        return;
                     }

                     platform(var2, var6, var3x);
                  }
               });
            } else if (var3.equals("nano_smelter") && var1.getClickedBlock() != null) {
               var1.setCancelled(true);
               NanoSmelters580.place(var2, var1.getClickedBlock().getRelative(var1.getBlockFace()), var1.getClickedBlock());
            }
         } catch (Exception var7) {
            owner.getLogger().log(Level.WARNING, "Expert-Spezialitem", var7);
            SpecialRewards576.no(var2);
         }
      }
   }

   static boolean mayPlace(Player var0, Block var1, Material var2, ItemStack var3, Block var4) throws Exception {
      BlockState var5 = var1.getState();
      var1.setType(var2, false);
      BlockPlaceEvent var6 = new BlockPlaceEvent(var1, var5, var4, var3, var0, true, EquipmentSlot.HAND);
      validatingPlace = true;

      try {
         Bukkit.getPluginManager().callEvent(var6);
      } finally {
         validatingPlace = false;
      }

      if (!var6.isCancelled() && var6.canBuild()) {
         return true;
      }

      var5.update(true, false);
      return false;
   }

   static boolean mayRemove(Player var0, Block var1) {
      BlockBreakEvent var2 = new BlockBreakEvent(var1, var0);
      Bukkit.getPluginManager().callEvent(var2);
      return !var2.isCancelled();
   }

   static void platform(Player var0, ItemStack var1, int var2) throws Exception {
      if (SpecialRewards576.same(var0, var1)
         && SpecialRewards576.plotWorld(var0.getWorld())
         && (Long)var0.getPersistentDataContainer().getOrDefault(PLATFORM_READY, PersistentDataType.LONG, 0L) <= System.currentTimeMillis()) {
         int var3 = var0.getLocation().getBlockY() + var2 - 1;
         if (var2 >= 1 && var2 <= 256 && var3 >= var0.getWorld().getMinHeight() && var3 + 2 < var0.getWorld().getMaxHeight()) {
            Block var4 = var0.getWorld().getBlockAt(var0.getLocation().getBlockX(), var3, var0.getLocation().getBlockZ());
            if (var4.getType().isAir() && var4.getRelative(BlockFace.UP).getType().isAir() && var4.getRelative(BlockFace.UP, 2).getType().isAir()) {
               BlockState var5 = var4.getState();
               if (!mayPlace(var0, var4, Material.BLUE_STAINED_GLASS, var1, var0.getLocation().getBlock().getRelative(BlockFace.DOWN))) {
                  SpecialRewards576.no(var0);
               } else {
                  Location var6 = var4.getLocation().add(0.5, 1.0, 0.5);
                  var6.setYaw(var0.getLocation().getYaw());
                  var6.setPitch(var0.getLocation().getPitch());
                  if (!var0.teleport(var6, TeleportCause.PLUGIN)) {
                     var5.update(true, false);
                  } else {
                     var0.getPersistentDataContainer().set(PLATFORM_READY, PersistentDataType.LONG, System.currentTimeMillis() + 15000L);
                     var0.saveData();
                     var0.playSound(var0.getLocation(), "block.beacon.activate", 1.0F, 1.0F);
                  }
               }
            } else {
               SpecialRewards576.msg(var0, "&cDort ist nicht genügend Platz!");
               SpecialRewards576.no(var0);
            }
         } else {
            SpecialRewards576.msg(var0, "&cDiese Höhe ist nicht möglich!");
            SpecialRewards576.no(var0);
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void place(BlockPlaceEvent var1) {
      if (!validatingPlace) {
         String var2 = id(var1.getItemInHand());
         if (var2.equals("flying_carpet") || var2.equals("aether_platform")) {
            var1.setCancelled(true);
         } else if (var2.equals("lava_sponge") || var2.equals("water_sponge")) {
            Block var3 = var1.getBlockPlaced();
            if (var2.equals("water_sponge")) {
               waterSponges.add(var3.getLocation());
            }

            UUID var4 = UUID.randomUUID();
            sponges.put(var3.getLocation(), var4);
            Bukkit.getScheduler().runTask(owner, () -> {
               if (!var1.isCancelled() && var3.getType() == Material.SPONGE && var4.equals(sponges.get(var3.getLocation()))) {
                  absorb(var1.getPlayer(), var3);
               } else {
                  sponges.remove(var3.getLocation(), var4);
                  waterSponges.remove(var3.getLocation());
               }
            });
         }
      }
   }

   static int absorb(Player var0, Block var1) {
      boolean var2 = waterSponges.contains(var1.getLocation());
      Material var3 = var2 ? Material.WATER : Material.LAVA;
      int var4 = Math.max(1, Math.min(12, settings.getInt("lava-sponge.radius", 6)));
      int var5 = Math.max(1, Math.min(10000, settings.getInt("lava-sponge.maximum-blocks", 4096)));
      ArrayDeque var6 = new ArrayDeque();
      HashSet var7 = new HashSet();
      var6.add(var1);
      int var8 = 0;

      while (!var6.isEmpty() && var8 < var5) {
         Block var9 = (Block)var6.removeFirst();

         for (BlockFace var11 : List.of(BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST)) {
            Block var12 = var9.getRelative(var11);
            if (var12.getY() >= var12.getWorld().getMinHeight()
               && var12.getY() < var12.getWorld().getMaxHeight()
               && !(var12.getLocation().distanceSquared(var1.getLocation()) > var4 * var4)
               && var7.add(var12.getLocation())
               && var12.getWorld().isChunkLoaded(var12.getX() >> 4, var12.getZ() >> 4)
               && var12.getType() == var3
               && var12.getWorld().isChunkLoaded(var12.getX() >> 4, var12.getZ() >> 4)
               && mayRemove(var0, var12)) {
               var12.setType(Material.AIR, true);
               var8++;
               var6.add(var12);
               if (var8 >= var5) {
                  break;
               }
            }
         }
      }

      var0.playSound(var1.getLocation(), var2 ? "item.bucket.fill" : "item.bucket.fill_lava", 1.0F, 1.0F);
      UUID var13 = sponges.get(var1.getLocation());
      Bukkit.getScheduler()
         .runTaskLater(
            owner,
            () -> {
               if (var13 != null
                  && var13.equals(sponges.remove(var1.getLocation()))
                  && (var1.getType() == Material.SPONGE || var1.getType() == Material.WET_SPONGE)) {
                  var1.setType(Material.AIR, true);
               }

               waterSponges.remove(var1.getLocation());
            },
            Math.max(1, settings.getInt("lava-sponge.despawn-ticks", 12))
         );
      return var8;
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void spongeBreak(BlockBreakEvent var1) {
      if (sponges.containsKey(var1.getBlock().getLocation())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void death(EntityDeathEvent var1) {
      Player var2 = var1.getEntity().getKiller();
      if (var2 != null
         && var1.getEntity() instanceof Mob
         && id(var2.getInventory().getItemInMainHand()).equals("greed_hammer")
         && var1.getEntity().getEntitySpawnReason() == SpawnReason.NATURAL) {
         double var3 = Math.max(0.0, Math.min(1.0, settings.getDouble("greed-hammer.diamond-chance", 0.005)));
         if (!(ThreadLocalRandom.current().nextDouble() >= var3)) {
            var1.getDrops().add(new ItemStack(Material.DIAMOND));
            SpecialRewards576.title(var2, "&b&oDiamant-Drop!", "");
         }
      }
   }

   @EventHandler
   public void join(PlayerJoinEvent var1) {
      Player var2 = var1.getPlayer();
      if (var2.getPersistentDataContainer().has(CARPET_END, PersistentDataType.LONG)) {
         endCarpet(var2);
      }
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      endCarpet(var1.getPlayer());
   }

   public static void catalog(Inventory var0, String var1, int var2) {
      if (var1.equalsIgnoreCase("special") && var2 == 2) {
         for (int var3 = 0; var3 < CATALOG.size(); var3++) {
            try {
               var0.setItem(18 + var3, ExpertItems580.create(CATALOG.get(var3)));
            } catch (Exception var5) {
               if (owner != null) {
                  owner.getLogger().warning(var5.toString());
               }
            }
         }
      }
   }

   static String catalogId(String var0, int var1, int var2) {
      return var0.equalsIgnoreCase("special") && var1 == 2 && var2 >= 18 && var2 < 18 + CATALOG.size() ? CATALOG.get(var2 - 18) : null;
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void catalogClick(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player var2) {
         Inventory var8 = var1.getView().getTopInventory();
         if (var8.getHolder() != null && var8.getHolder().getClass().getName().equals("de.maxzwo.tpodcore.special.specialitem.SpecialMenuHolder")) {
            try {
               String var4 = Vote552.call(var8.getHolder(), "getCategory").toString();
               int var5 = ((Number)Vote552.call(var8.getHolder(), "getPage")).intValue();
               String var6 = catalogId(var4, var5, var1.getRawSlot());
               if (var6 == null) {
                  return;
               }

               var1.setCancelled(true);
               if (SpecialSystems573.catalogPermission(var2, "")) {
                  SpecialRewards576.later(() -> {
                     ItemStack var2x = ExpertItems580.create(var6);
                     if (Crates555.room(var2, List.of(var2x))) {
                        var2.getInventory().addItem(new ItemStack[]{var2x});
                     } else {
                        SpecialRewards576.no(var2);
                     }
                  });
               }
            } catch (Exception var7) {
               owner.getLogger().warning(var7.toString());
            }
         }
      }
   }

   static void install(JavaPlugin var0) {
      if (owner == null) {
         owner = var0;

         try {
            Path var1 = var0.getDataFolder().toPath().resolve("expert-items.yml");
            settings = YamlConfiguration.loadConfiguration(var1.toFile());
            if (!settings.getBoolean("presentation581", false)) {
               if (settings.getInt("lava-sponge.despawn-ticks", 20) == 20) {
                  settings.set("lava-sponge.despawn-ticks", 12);
               }

               settings.set("presentation581", true);
            }

            for (Entry var3 : Map.of(
                  "lava-sponge.radius",
                  6,
                  "lava-sponge.maximum-blocks",
                  4096,
                  "lava-sponge.despawn-ticks",
                  12,
                  "greed-hammer.diamond-chance",
                  0.005,
                  "nano-smelter.cook-ticks",
                  10
               )
               .entrySet()) {
               if (!settings.contains((String)var3.getKey())) {
                  settings.set((String)var3.getKey(), var3.getValue());
               }
            }

            saveSettings();
            ExpertCatalog580.install(var0);
            CatalogStyle583.apply(var0);
            NanoSmelters580.install(var0);
            Bukkit.getPluginManager().registerEvents(new ExpertSystems580(), var0);
            task = Bukkit.getScheduler().runTaskTimer(var0, () -> {
               NanoSmelters580.refresh();

               for (Player var1x : Bukkit.getOnlinePlayers()) {
                  pull(var1x);
                  cleanCarpets(var1x);
               }

               for (UUID var4x : new ArrayList<>(flying.keySet())) {
                  if (flying.get(var4x) <= System.currentTimeMillis()) {
                     Player var2 = Bukkit.getPlayer(var4x);
                     if (var2 != null) {
                        endCarpet(var2);
                     } else {
                        flying.remove(var4x);
                     }
                  }
               }
            }, 5L, 5L);
         } catch (Exception var4) {
            var0.getLogger().log(Level.SEVERE, "Expert-System konnte nicht vollständig geladen werden", var4);
         }
      }
   }

   static void close() {
      if (owner != null) {
         if (task != null) {
            task.cancel();
         }

         for (UUID var1 : new ArrayList<>(flying.keySet())) {
            Player var2 = Bukkit.getPlayer(var1);
            if (var2 != null) {
               endCarpet(var2);
            }
         }

         flying.clear();
         flyingItems.clear();

         for (Location var4 : sponges.keySet()) {
            if (var4.getWorld().isChunkLoaded(var4.getBlockX() >> 4, var4.getBlockZ() >> 4)
               && (var4.getBlock().getType() == Material.SPONGE || var4.getBlock().getType() == Material.WET_SPONGE)) {
               var4.getBlock().setType(Material.AIR, false);
            }
         }

         sponges.clear();
         waterSponges.clear();
         NanoSmelters580.close();
         ExpertCatalog580.legacy.clear();
         owner = null;
      }
   }
}
