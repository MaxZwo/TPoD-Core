package de.maxzwo.tpodcore;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.SoundCategory;
import org.bukkit.SoundGroup;
import org.bukkit.Tag;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.entity.ShulkerBullet;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.Event.Result;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent.Cause;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

public final class BeginnerSystems577 implements Listener {
   static JavaPlugin owner;
   static BukkitTask ticker;
   static final NamespacedKey MILK = new NamespacedKey("tpodcore", "milk_ready_at");
   static final NamespacedKey NIGHT = new NamespacedKey("tpodcore", "night_helmet_effect");
   static final NamespacedKey PREVIOUS_NIGHT = new NamespacedKey("tpodcore", "previous_night_effect");
   static final Set<UUID> ownNight = new HashSet<>();
   static final Set<UUID> nightMutations = new HashSet<>();
   static final Map<UUID, Long> bullets = new HashMap<>();
   static final Map<UUID, BeginnerSystems577.Selection> measures = new HashMap<>();
   static final Set<String> breaking = new HashSet<>();
   static int ticks;
   static final List<String> CATALOG = List.of(
      "xp_tiny",
      "xp_small",
      "xp_medium",
      "xp_large",
      "xp_huge",
      "sulfur_cube",
      "resin_box",
      "bob",
      "piglin_pants",
      "magnet_boots",
      "quartz_hunter",
      "measure",
      "glowstone_hunter",
      "disco_boots",
      "disco_helmet",
      "infinite_milk",
      "night_helmet",
      "netherite_hunter",
      "photon_collector",
      "chainsaw"
   );

   static String id(ItemStack var0) {
      return BeginnerItems577.kind(var0);
   }

   static ItemStack hand(Player var0, EquipmentSlot var1) {
      return var1 == EquipmentSlot.OFF_HAND ? var0.getInventory().getItemInOffHand() : var0.getInventory().getItemInMainHand();
   }

   static void setHand(Player var0, EquipmentSlot var1, ItemStack var2) {
      if (var1 == EquipmentSlot.OFF_HAND) {
         var0.getInventory().setItemInOffHand(var2);
      } else {
         var0.getInventory().setItemInMainHand(var2);
      }
   }

   static void consumeOne(Player var0, EquipmentSlot var1) {
      ItemStack var2 = hand(var0, var1).clone();
      var2.setAmount(var2.getAmount() - 1);
      setHand(var0, var1, var2.getAmount() == 0 ? null : var2);
   }

   static boolean milkReady(Player var0) {
      return (Long)var0.getPersistentDataContainer().getOrDefault(MILK, PersistentDataType.LONG, 0L) <= System.currentTimeMillis();
   }

   static void milkCooldown(Player var0) {
      long var1 = Math.max(
         1L, ((Long)var0.getPersistentDataContainer().getOrDefault(MILK, PersistentDataType.LONG, 0L) - System.currentTimeMillis() + 999L) / 1000L
      );
      var0.sendActionBar(SpecialRewards576.text("&cAbklingzeit: &e" + var1 + (var1 == 1L ? " Sekunde" : " Sekunden")));
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void drink(PlayerItemConsumeEvent var1) {
      Player var2 = var1.getPlayer();
      ItemStack var3 = var1.getItem();
      String var4 = id(var3);
      if (var4.equals("xp_bottle")) {
         int var5 = (Integer)var3.getItemMeta().getPersistentDataContainer().getOrDefault(BeginnerItems577.XP, PersistentDataType.INTEGER, 0);
         if (!Set.of(250, 750, 1500, 3000, 6000).contains(var5)) {
            return;
         }

         var1.setCancelled(true);
         ItemStack var6 = hand(var2, var1.getHand());
         if (!var6.isSimilar(var3)) {
            return;
         }

         consumeOne(var2, var1.getHand());
         var2.giveExp(var5);
         if (MenuSkin557.active(var2)) {
            var2.playSound(var2.getLocation(), "tpod:special.knowledge_drink", SoundCategory.PLAYERS, 1.0F, 1.0F);
         } else {
            var2.playSound(var2.getLocation(), "item.totem.use", 1.0F, 1.0F);
         }

         var2.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, var2.getLocation().add(0.0, 1.0, 0.0), 90, 0.65, 0.9, 0.65, 0.35);
         int[] var7 = new int[]{0};
         Bukkit.getScheduler().runTaskTimer(owner, var2x -> {
            if (var2.isOnline() && var7[0]++ < 16) {
               Location var3x = var2.getLocation().add(0.0, 1.0, 0.0);
               var2.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, var3x, 24, 0.65, 0.9, 0.65, 0.35);
            } else {
               var2x.cancel();
            }
         }, 0L, 2L);
         var2.updateInventory();
      } else if (var4.equals("infinite_milk")) {
         var1.setCancelled(true);
         if (!milkReady(var2)) {
            milkCooldown(var2);
            return;
         }

         if (!hand(var2, var1.getHand()).isSimilar(var3)) {
            return;
         }

         var2.getPersistentDataContainer().set(MILK, PersistentDataType.LONG, System.currentTimeMillis() + 60000L);

         for (PotionEffect var9 : new ArrayList(var2.getActivePotionEffects())) {
            var2.removePotionEffect(var9.getType());
         }

         var2.saveData();
         var2.sendActionBar(SpecialRewards576.text("&#FFFDD0Milch getrunken - Alle Effekte entfernt!"));
         var2.updateInventory();
      }
   }

   @EventHandler(priority = EventPriority.LOWEST)
   public void normalizeUse(PlayerInteractEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND) {
         normalizeInventory(var1.getPlayer());
      }

      armorTick(var1.getPlayer());
   }

   static ItemStack normalize(ItemStack var0) {
      var0 = ItemText584.normalize(var0);
      String var1 = SpecialRewards576.kind(var0);
      if (!Set.of("head_choice", "repair_stone", "own_hologram").contains(var1)) {
         return BeginnerUpdate578.restyle(var0, false);
      }

      try {
         ItemStack var2 = SpecialRewards576.create(var1, var1.equals("repair_stone") ? SpecialRewards576.charges(var0) : 3);
         var2.setAmount(var0.getAmount());
         return var2;
      } catch (Exception var3) {
         return var0;
      }
   }

   static void normalizeInventory(Player var0) {
      PlayerInventory var1 = var0.getInventory();

      for (int var2 = 0; var2 < var1.getSize(); var2++) {
         ItemStack var3 = var1.getItem(var2);
         if (var3 != null) {
            ItemStack var4 = normalize(var3);
            if (var4 != var3 && !var4.equals(var3)) {
               var1.setItem(var2, var4);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void joined(PlayerJoinEvent var1) {
      normalizeInventory(var1.getPlayer());
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void afterClick(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player var2) {
         Bukkit.getScheduler().runTask(owner, () -> {
            if (var2.isOnline() && !(var2.getOpenInventory().getTopInventory().getHolder() instanceof SpecialRewards576.RepairMenu)) {
               normalizeInventory(var2);
            }
         });
      }
   }

   static boolean wood(Material var0) {
      if (!var0.isBlock()) {
         return false;
      } else {
         String var1 = var0.name();
         if (var1.endsWith("LEAVES") || var1.endsWith("SAPLING")) {
            return false;
         } else if (var1.equals("BOOKSHELF") || var1.equals("CHISELED_BOOKSHELF") || var1.endsWith("_SHELF") || var1.endsWith("_SIGN")) {
            return true;
         } else {
            return !Tag.LOGS.isTagged(var0) && !Tag.PLANKS.isTagged(var0)
               ? var1.matches(
                  "(?:STRIPPED_)?(?:OAK|SPRUCE|BIRCH|JUNGLE|ACACIA|DARK_OAK|MANGROVE|CHERRY|PALE_OAK|POPLAR|BAMBOO|CRIMSON|WARPED)_(?:WOOD|LOG|STEM|HYPHAE|BLOCK|PLANKS|STAIRS|SLAB|FENCE|FENCE_GATE|DOOR|TRAPDOOR|BUTTON|PRESSURE_PLATE|MOSAIC|MOSAIC_STAIRS|MOSAIC_SLAB)"
               )
               : true;
         }
      }
   }

   static boolean fastTool(String var0, Block var1) {
      return var0.equals("glowstone_hunter") && var1.getType() == Material.GLOWSTONE
         || var0.equals("photon_collector") && SpecialRewards576.plotWorld(var1.getWorld()) && var1.getBlockData().getLightEmission() > 0
         || var0.equals("chainsaw") && SpecialRewards576.plotWorld(var1.getWorld()) && wood(var1.getType());
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void use(PlayerInteractEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND) {
         Player var2 = var1.getPlayer();
         String var3 = id(var1.getItem());
         if (var3.equals("infinite_milk") && var1.getAction().isRightClick() && !milkReady(var2)) {
            var1.setCancelled(true);
            milkCooldown(var2);
         } else if (var1.getAction() == Action.LEFT_CLICK_BLOCK && var1.getClickedBlock() != null) {
            if (Set.of("chainsaw", "photon_collector").contains(var3) && !SpecialRewards576.plotWorld(var2.getWorld())) {
               SpecialRewards576.utilityWarning(var2);
            } else {
               Block var4 = var1.getClickedBlock();
               if (fastTool(var3, var4) && var2.getGameMode() != GameMode.SPECTATOR && var2.getGameMode() != GameMode.ADVENTURE) {
                  if (!(var2.getLocation().distanceSquared(var4.getLocation().add(0.5, 0.5, 0.5)) > 49.0)) {
                     var2.breakBlock(var4);
                  }
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.LOWEST)
   public void measure(PlayerInteractEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND) {
         Player var2 = var1.getPlayer();
         if (id(var2.getInventory().getItemInMainHand()).equals("measure")) {
            if (var1.getAction().isLeftClick() || var1.getAction().isRightClick()) {
               var1.setCancelled(true);
               var1.setUseInteractedBlock(Result.DENY);
               var1.setUseItemInHand(Result.DENY);
               if (var2.isSneaking() && var1.getAction().isRightClick()) {
                  measures.remove(var2.getUniqueId());
                  MeasureVisual579.clear(var2.getUniqueId());
               } else {
                  Block var3 = var1.getClickedBlock();
                  if (var3 == null) {
                     var3 = var2.getTargetBlockExact(100, FluidCollisionMode.NEVER);
                  }

                  if (var3 != null) {
                     select(var2, var3.getLocation(), var1.getAction().isLeftClick());
                  }
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void damage(BlockDamageEvent var1) {
      if (id(var1.getItemInHand()).equals("measure")) {
         var1.setCancelled(true);
      } else {
         if (fastTool(id(var1.getItemInHand()), var1.getBlock())) {
            var1.setInstaBreak(true);
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void blockBreak(BlockBreakEvent var1) {
      Player var2 = var1.getPlayer();
      ItemStack var3 = var2.getInventory().getItemInMainHand();
      String var4 = id(var3);
      if (var4.equals("measure")) {
         var1.setCancelled(true);
      } else if (Set.of("chainsaw", "photon_collector").contains(var4) && !SpecialRewards576.plotWorld(var2.getWorld())) {
         var1.setCancelled(true);
         SpecialRewards576.utilityWarning(var2);
      } else {
         Block var5 = var1.getBlock();
         boolean var6 = var4.equals("quartz_hunter") && var5.getType() == Material.NETHER_QUARTZ_ORE && var5.getWorld().getEnvironment() == Environment.NETHER;
         boolean var7 = fastTool(var4, var5);
         if (var6 || var7) {
            if (var2.getGameMode() != GameMode.CREATIVE && var1.isDropItems()) {
               String var8 = var5.getWorld().getUID() + ":" + var5.getX() + ":" + var5.getY() + ":" + var5.getZ();
               if (breaking.add(var8)) {
                  ArrayList var9 = new ArrayList();
                  if (var6) {
                     var9.add(new ItemStack(Material.QUARTZ, ThreadLocalRandom.current().nextInt(1, 8)));
                  } else if (var4.equals("glowstone_hunter")) {
                     var9.add(new ItemStack(Material.GLOWSTONE));
                  } else {
                     ItemStack var10 = new ItemStack(Material.NETHERITE_PICKAXE);
                     var10.addUnsafeEnchantment(Enchantment.SILK_TOUCH, 1);
                     var9.addAll(var5.getDrops(var10, var2));
                  }

                  var1.setDropItems(false);
                  Bukkit.getScheduler().runTask(owner, () -> {
                     breaking.remove(var8);
                     if (!var1.isCancelled() && (var5.getType().isAir() || var5.getType() == Material.WATER || var5.getType() == Material.LAVA)) {
                        if (!var6 && var2.isOnline()) {
                           HashMap var6x = var2.getInventory().addItem(var9.toArray(ItemStack[]::new));
                           var6x.values().forEach(var1xx -> var5.getWorld().dropItemNaturally(var5.getLocation().add(0.5, 0.5, 0.5), var1xx));
                        } else {
                           var9.forEach(var1xx -> var5.getWorld().dropItemNaturally(var5.getLocation().add(0.5, 0.5, 0.5), var1xx));
                        }
                     }
                  });
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void miningSound(BlockBreakEvent var1) {
      Player var2 = var1.getPlayer();
      if (fastTool(id(var2.getInventory().getItemInMainHand()), var1.getBlock())) {
         Block var3 = var1.getBlock();
         Location var4 = var3.getLocation().add(0.5, 0.5, 0.5);
         SoundGroup var5 = var3.getBlockData().getSoundGroup();
         Bukkit.getScheduler().runTask(owner, () -> {
            if (!var1.isCancelled() && var2.isOnline() && (var3.getType().isAir() || var3.getType() == Material.WATER || var3.getType() == Material.LAVA)) {
               var2.playSound(var4, var5.getBreakSound(), SoundCategory.BLOCKS, var5.getVolume(), var5.getPitch());
            }
         });
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void bullet(EntityDamageByEntityEvent var1) {
      if (var1.getEntity() instanceof Player var2 && var1.getDamager() instanceof ShulkerBullet) {
         bullets.put(var2.getUniqueId(), System.currentTimeMillis());
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void effect(EntityPotionEffectEvent var1) {
      if (var1.getEntity() instanceof Player var2 && var1.getNewEffect() != null && var1.getNewEffect().getType().equals(PotionEffectType.LEVITATION)) {
         if (id(var2.getInventory().getBoots()).equals("magnet_boots")) {
            try {
               Object var5 = Vote552.call(var1, "getSource");
               if (var5 != null && !(var5 instanceof ShulkerBullet)) {
                  return;
               }
            } catch (Exception var4) {
            }

            if (var1.getCause() == Cause.ATTACK) {
               var1.setCancelled(true);
               var2.sendActionBar(
                  SpecialRewards576.text("&bSchwebekraft Effekt &cabgewehrt durch ").append(var2.getInventory().getBoots().getItemMeta().displayName())
               );
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void split(CreatureSpawnEvent var1) {
      if (var1.getSpawnReason().name().equals("SLIME_SPLIT")
         && var1.getEntityType().name().equals("SULFUR_CUBE")
         && CratePreview567.plain(var1.getEntity().customName()).equals("Schwefelix")) {
         var1.getEntity().customName(null);
         var1.getEntity().setCustomNameVisible(false);
      }
   }

   static void select(Player var0, Location var1, boolean var2) {
      BeginnerSystems577.Selection var3 = measures.get(var0.getUniqueId());
      if (var3 != null) {
         Location var4 = var3.first != null ? var3.first : var3.second;
         if (var4 != null && var4.getWorld() != var1.getWorld()) {
            var3 = null;
         }
      }

      BeginnerSystems577.Selection var5 = new BeginnerSystems577.Selection(
         var2 ? var1 : (var3 == null ? null : var3.first), var2 ? (var3 == null ? null : var3.second) : var1
      );
      measures.put(var0.getUniqueId(), var5);
      MeasureVisual579.touch(var0);
      if (var5.first != null && var5.second != null) {
         draw(var0, var5);
      }
   }

   static void draw(Player var0, BeginnerSystems577.Selection var1) {
      MeasureVisual579.show(var0, var1.first, var1.second);
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void externalNightEffect(EntityPotionEffectEvent var1) {
      if (var1.getEntity() instanceof Player var2
         && PotionEffectType.NIGHT_VISION.equals(var1.getModifiedType())
         && !nightMutations.contains(var2.getUniqueId())) {
         var2.getPersistentDataContainer().remove(NIGHT);
         var2.getPersistentDataContainer().remove(PREVIOUS_NIGHT);
         ownNight.remove(var2.getUniqueId());
      }
   }

   static void rememberNight(Player var0, PotionEffect var1) {
      if (var1 != null && !var0.getPersistentDataContainer().has(NIGHT, PersistentDataType.BYTE)) {
         var0.getPersistentDataContainer()
            .set(
               PREVIOUS_NIGHT,
               PersistentDataType.STRING,
               var1.getDuration()
                  + ":"
                  + var1.getAmplifier()
                  + ":"
                  + var1.isAmbient()
                  + ":"
                  + var1.hasParticles()
                  + ":"
                  + var1.hasIcon()
                  + ":"
                  + System.currentTimeMillis()
            );
      }
   }

   static void removeHelmetNight(Player var0) {
      PotionEffect var1 = var0.getPotionEffect(PotionEffectType.NIGHT_VISION);
      String var2 = (String)var0.getPersistentDataContainer().get(PREVIOUS_NIGHT, PersistentDataType.STRING);
      nightMutations.add(var0.getUniqueId());

      try {
         if (var1 != null && (var1.isInfinite() || var1.getDuration() <= 1200) && var1.isAmbient() && !var1.hasParticles() && !var1.hasIcon()) {
            var0.removePotionEffect(PotionEffectType.NIGHT_VISION);
         }

         if (var2 != null && var0.getPotionEffect(PotionEffectType.NIGHT_VISION) == null) {
            String[] var3 = var2.split(":");
            int var4 = Integer.parseInt(var3[0]) - (int)((System.currentTimeMillis() - Long.parseLong(var3[5])) / 50L);
            if (var4 > 0) {
               var0.addPotionEffect(
                  new PotionEffect(
                     PotionEffectType.NIGHT_VISION,
                     var4,
                     Integer.parseInt(var3[1]),
                     Boolean.parseBoolean(var3[2]),
                     Boolean.parseBoolean(var3[3]),
                     Boolean.parseBoolean(var3[4])
                  )
               );
            }
         }
      } catch (RuntimeException var8) {
         owner.getLogger().warning("Vorheriger Nachtsicht-Effekt konnte nicht wiederhergestellt werden: " + var8.getMessage());
      } finally {
         nightMutations.remove(var0.getUniqueId());
         var0.getPersistentDataContainer().remove(NIGHT);
         var0.getPersistentDataContainer().remove(PREVIOUS_NIGHT);
         ownNight.remove(var0.getUniqueId());
      }
   }

   static void armorTick(Player var0) {
      boolean var1 = id(var0.getInventory().getHelmet()).equals("night_helmet");
      PotionEffect var2 = var0.getPotionEffect(PotionEffectType.NIGHT_VISION);
      if (var1) {
         if (var2 == null || !var2.isInfinite()) {
            rememberNight(var0, var2);
            nightMutations.add(var0.getUniqueId());

            try {
               var0.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, -1, 0, true, false, false));
            } finally {
               nightMutations.remove(var0.getUniqueId());
            }

            var0.getPersistentDataContainer().set(NIGHT, PersistentDataType.BYTE, (byte)1);
            ownNight.add(var0.getUniqueId());
         }
      } else if (var0.getPersistentDataContainer().has(NIGHT, PersistentDataType.BYTE)) {
         removeHelmetNight(var0);
      }

      ItemStack[] var3 = var0.getInventory().getArmorContents();
      boolean var4 = false;

      for (ItemStack var8 : var3) {
         if (Set.of("disco_boots", "disco_helmet", "disco_leggings", "disco_chestplate").contains(id(var8))
            && var8.getItemMeta() instanceof LeatherArmorMeta var9) {
            Color var13 = Color.getHSBColor(ticks % 60 / 60.0F, 1.0F, 1.0F);
            var9.setColor(org.bukkit.Color.fromRGB(var13.getRed(), var13.getGreen(), var13.getBlue()));
            var8.setItemMeta(var9);
            var4 = true;
         }
      }

      if (var4) {
         var0.getInventory().setArmorContents(var3);
      }
   }

   static void tick() {
      ticks++;

      for (Player var1 : Bukkit.getOnlinePlayers()) {
         armorTick(var1);
         BeginnerSystems577.Selection var2 = measures.get(var1.getUniqueId());
         if (var2 != null && var2.first != null && var2.second != null) {
            draw(var1, var2);
         } else {
            MeasureVisual579.clear(var1.getUniqueId());
         }
      }
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      ownNight.remove(var1.getPlayer().getUniqueId());
      bullets.remove(var1.getPlayer().getUniqueId());
      measures.remove(var1.getPlayer().getUniqueId());
      MeasureVisual579.clear(var1.getPlayer().getUniqueId());
   }

   static String catalogId(String var0, int var1, int var2) {
      return var0.equalsIgnoreCase("crate") && var1 == 2 && var2 >= 18 && var2 < 18 + CATALOG.size() ? CATALOG.get(var2 - 18) : null;
   }

   public static void catalog(Inventory var0, String var1, int var2) {
      ExpertSystems580.catalog(var0, var1, var2);
      LuxurySystems582.catalog(var0, var1, var2);

      for (int var3 = 9; var3 < 45; var3++) {
         String var4 = catalogId(var1, var2, var3);
         if (var4 != null) {
            try {
               var0.setItem(var3, BeginnerItems577.create(var4));
            } catch (Exception var6) {
               if (owner != null) {
                  owner.getLogger().warning("Spezialitem-Katalog: " + var6.getMessage());
               }
            }
         }
      }

      CrateCatalog584.fill(var0, var1, var2);
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void catalogClick(InventoryClickEvent var1) {
      Inventory var2 = var1.getView().getTopInventory();
      if (var1.getWhoClicked() instanceof Player var3
         && var2.getHolder() != null
         && var2.getHolder().getClass().getName().equals("de.maxzwo.tpodcore.special.specialitem.SpecialMenuHolder")) {
         try {
            String var8 = Vote552.call(var2.getHolder(), "getCategory").toString();
            int var5 = ((Number)Vote552.call(var2.getHolder(), "getPage")).intValue();
            if (var8.equalsIgnoreCase("crate") && var5 >= 2) {
               return;
            }

            String var6 = catalogId(var8, var5, var1.getRawSlot());
            if (var6 == null) {
               return;
            }

            var1.setCancelled(true);
            if (SpecialSystems573.catalogPermission(var3, "")) {
               SpecialRewards576.later(() -> {
                  ItemStack var2x = BeginnerItems577.create(var6);
                  if (!Crates555.room(var3, List.of(var2x))) {
                     SpecialRewards576.no(var3);
                  } else {
                     var3.getInventory().addItem(new ItemStack[]{var2x});
                  }
               });
            }
         } catch (Exception var7) {
            owner.getLogger().log(Level.WARNING, "Beginner-Katalog", var7);
         }
      }
   }

   public static void install(JavaPlugin var0) {
      if (owner == null) {
         owner = var0;
         Bukkit.getPluginManager().registerEvents(new BeginnerSystems577(), var0);

         try {
            BeginnerCatalog577.install(var0);
         } catch (Exception var2) {
            var0.getLogger().log(Level.SEVERE, "Beginner-Crate wurde nicht umgestellt; bisheriger Katalog bleibt erhalten", var2);
         }

         ticker = Bukkit.getScheduler().runTaskTimer(var0, BeginnerSystems577::tick, 5L, 5L);
         ExpertSystems580.install(var0);
         LuxurySystems582.install(var0);
         CrateCatalog584.install(var0);
         var0.getLogger().info("Beginner-Spezialitems: Wissensflaschen, Hunter, Maßband, Rüstung und Werkzeuge geladen.");
      }
   }

   public static void close() {
      if (ticker != null) {
         ticker.cancel();
      }

      ticker = null;
      if (owner != null) {
         for (UUID var1 : new ArrayList<>(ownNight)) {
            Player var2 = Bukkit.getPlayer(var1);
            if (var2 != null) {
               removeHelmetNight(var2);
            }
         }

         CrateCatalog584.close();
         LuxurySystems582.close();
         ExpertSystems580.close();
         MeasureVisual579.close();
         ownNight.clear();
         nightMutations.clear();
         measures.clear();
         bullets.clear();
         breaking.clear();
         BeginnerCatalog577.legacy.clear();
         owner = null;
      }
   }

   record Selection(Location first, Location second) {
   }
}
