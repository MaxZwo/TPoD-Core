package de.maxzwo.tpodcore;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.PacketType.Play.Server;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import com.comphenix.protocol.wrappers.WrappedDataWatcher.Registry;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.World.Environment;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.AttributeModifier.Operation;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Container;
import org.bukkit.block.data.type.Beehive;
import org.bukkit.block.data.type.Cake;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.EntityTameEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerFishEvent.State;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public final class PetPassives608 implements Listener {
   static JavaPlugin plugin;
   static PetPassives608 listener;
   static int seconds;
   static final Map<String, Long> cooldowns = new HashMap<>();
   static final Map<UUID, Location> safeEnd = new HashMap<>();
   static final Set<String> TOGGLES = Set.of("airbag", "emergency", "potion", "horse", "fish", "late_snack", "roar", "shear_reach", "inferno", "hunger");

   static NamespacedKey key(String var0) {
      return new NamespacedKey(plugin, "pet620-" + var0.replace(':', '-'));
   }

   public static int level(UUID var0, String var1) {
      int var2 = 0;

      for (String var4 : Pets608.owned(var0)) {
         Pets608.Pet var5 = Pets608.pets.get(var4);
         if (var5 != null && var5.effects().contains(var1)) {
            var2++;
         }
      }

      return var2;
   }

   static boolean toggled(UUID var0, String var1) {
      return LuxuryAccounts582.data.getBoolean(Pets608.prefs(var0) + "passives." + var1, true);
   }

   static boolean usable(Player var0) {
      return !var0.isDead()
         && !Pets608.cfg.getStringList("disabled-worlds").stream().anyMatch(var1 -> var1.equalsIgnoreCase(var0.getWorld().getName()))
         && var0.getGameMode() != GameMode.SPECTATOR
         && !Staff523.active(var0);
   }

   static boolean integrated(String var0) {
      Pets608.Effect var1 = Pets608.effects.get(var0);
      return var1 != null && var1.dependency().isEmpty();
   }

   static boolean active(Player var0, String var1) {
      return integrated(var1) && usable(var0) && level(var0.getUniqueId(), var1) > 0 && toggled(var0.getUniqueId(), var1);
   }

   static Set<String> enabled(Player var0) {
      LinkedHashSet var1 = new LinkedHashSet();
      if (!usable(var0)) {
         return var1;
      }

      for (Pets608.Effect var3 : Pets608.effects.values()) {
         if (integrated(var3.id()) && level(var0.getUniqueId(), var3.id()) > 0 && toggled(var0.getUniqueId(), var3.id())) {
            var1.add(var3.id());
         }
      }

      return var1;
   }

   static boolean chance(double var0) {
      return ThreadLocalRandom.current().nextDouble() < var0;
   }

   static double rate(String var0, double var1) {
      return Math.max(0.0, Math.min(1.0, Pets608.cfg.getDouble("passives." + var0 + ".chance", var1)));
   }

   static boolean ready(UUID var0, String var1, long var2) {
      Player var4 = Bukkit.getPlayer(var0);
      long var5 = System.currentTimeMillis();
      String var7 = var0 + ":" + var1;
      long var8 = var4 == null
         ? cooldowns.getOrDefault(var7, 0L)
         : (Long)var4.getPersistentDataContainer().getOrDefault(key(var1), PersistentDataType.LONG, 0L);
      if (var5 < var8) {
         return false;
      }

      cooldowns.put(var7, var5 + var2);
      if (var4 != null) {
         var4.getPersistentDataContainer().set(key(var1), PersistentDataType.LONG, var5 + var2);
      }

      return true;
   }

   static double horseMultiplier(int var0) {
      return var0 < 1 ? 1.0 : (var0 == 1 ? 1.25 : 1.5);
   }

   static boolean coalOre(Material var0) {
      return var0 == Material.COAL_ORE || var0 == Material.DEEPSLATE_COAL_ORE;
   }

   static long airbagCooldown(int var0) {
      return Math.max(1, 600 - 15 * (Math.max(1, Math.min(4, var0)) - 1)) * 1000L;
   }

   public static double jobMultiplier(UUID var0, String var1) {
      String var2 = var1.toLowerCase(Locale.ROOT) + "_xp";
      return integrated(var2) ? 1.0 + 0.005 * Math.min(3, level(var0, var2)) : 1.0;
   }

   public static double pinataMultiplier(UUID var0) {
      int var1 = integrated("extra_loot") ? level(var0, "extra_loot") : 0;
      return var1 == 0 ? 1.0 : (var1 == 1 ? 1.01 : 1.015);
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      listener = new PetPassives608();
      Bukkit.getPluginManager().registerEvents(listener, var0);
   }

   static void effect(LivingEntity var0, PotionEffectType var1, int var2, int var3) {
      PotionEffect var4 = var0.getPotionEffect(var1);
      if (var4 == null || var4.getAmplifier() <= var3 && var4.getDuration() < var2) {
         var0.addPotionEffect(new PotionEffect(var1, var2, var3, true, false, false));
      }
   }

   static void reach(Player var0) {
      AttributeInstance var1 = var0.getAttribute(Attribute.BLOCK_INTERACTION_RANGE);
      if (var1 != null) {
         NamespacedKey var2 = key("reach");

         for (AttributeModifier var4 : new ArrayList(var1.getModifiers())) {
            if (var4.getKey().equals(var2)) {
               var1.removeModifier(var4);
            }
         }

         if (active(var0, "shear_reach") && SpecialRewards576.plotWorld(var0.getWorld()) && var1.getValue() < 6.5) {
            var1.addTransientModifier(new AttributeModifier(var2, 6.5 - var1.getValue(), Operation.ADD_NUMBER));
         }
      }
   }

   static void blood(Player var0, int var1) {
      AttributeInstance var2 = var0.getAttribute(Attribute.MAX_HEALTH);
      if (var2 != null) {
         NamespacedKey var3 = key("blood");
         double var4 = var1 > 0 && active(var0, "bloodlust") ? Math.min(2, var1) : 0.0;
         List var6 = var2.getModifiers().stream().filter(var1x -> var1x.getKey().equals(var3)).toList();
         if (var6.size() != (var4 > 0.0 ? 1 : 0) || var4 != 0.0 && ((AttributeModifier)var6.get(0)).getAmount() != var4) {
            for (AttributeModifier var8 : var6) {
               var2.removeModifier(var8);
            }

            if (var4 > 0.0) {
               var2.addTransientModifier(new AttributeModifier(var3, var4, Operation.ADD_NUMBER));
            }

            if (var0.getHealth() > var2.getValue()) {
               var0.setHealth(var2.getValue());
            }
         }
      }
   }

   static void glow(Player var0, LivingEntity var1, boolean var2) {
      try {
         ProtocolManager var3 = ProtocolLibrary.getProtocolManager();
         PacketContainer var4 = var3.createPacket(Server.ENTITY_METADATA);
         var4.getIntegers().write(0, var1.getEntityId());
         Byte var5 = WrappedDataWatcher.getEntityWatcher(var1).getByte(0);
         byte var6 = var5 == null ? 0 : var5;
         var4.getDataValueCollectionModifier().write(0, List.of(new WrappedDataValue(0, Registry.get(Byte.class), (byte)(var2 ? var6 | 64 : var6))));
         var3.sendServerPacket(var0, var4);
      } catch (Exception var7) {
      }
   }

   static void tick() {
      seconds++;

      for (Player var1 : Bukkit.getOnlinePlayers()) {
         reach(var1);
         blood(var1, (Integer)var1.getPersistentDataContainer().getOrDefault(key("blood-count"), PersistentDataType.INTEGER, 0));
         if (!active(var1, "roar")) {
            var1.getPersistentDataContainer().remove(key("roar-active"));
         }

         if (usable(var1)) {
            UUID var2 = var1.getUniqueId();
            if (var1.getWorld().getEnvironment() == Environment.THE_END && var1.isOnGround() && var1.getLocation().getY() > var1.getWorld().getMinHeight()) {
               safeEnd.put(var2, var1.getLocation());
            }

            if (active(var1, "ice")
               && var1.getLocation().getBlock().getRelative(BlockFace.DOWN).getType().name().contains("ICE")
               && var1.getVelocity().lengthSquared() > 0.02
               && chance(rate("ice", 0.12))
               && ready(var2, "ice", 8000L)) {
               effect(var1, PotionEffectType.SPEED, 40, Math.min(2, level(var2, "ice")));
            }

            if (active(var1, "scan")
               && SpecialRewards576.farmWorld(var1.getWorld())
               && ready(var2, "scan", Math.max(10, 40 - 10 * level(var2, "scan")) * 1000L)) {
               for (Entity var4 : var1.getNearbyEntities(12.0, 6.0, 12.0)) {
                  if (var4 instanceof Monster var5 && !var4.getScoreboardTags().contains("tpod_pet608")) {
                     glow(var1, var5, true);
                     Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        if (var1.isOnline() && var5.isValid()) {
                           glow(var1, var5, false);
                        }
                     }, 60L + 20L * level(var2, "scan"));
                  }
               }
            }

            if (active(var1, "roar")) {
               double var6 = var1.getAttribute(Attribute.MAX_HEALTH).getValue();
               if (!(var1.getHealth() <= var6 / 2.0)
                  || !var1.getPersistentDataContainer().has(key("roar-active"), PersistentDataType.BYTE) && !ready(var2, "roar", 300000L)) {
                  if (var1.getHealth() > var6 / 2.0) {
                     var1.getPersistentDataContainer().remove(key("roar-active"));
                  }
               } else {
                  var1.getPersistentDataContainer().set(key("roar-active"), PersistentDataType.BYTE, (byte)1);
                  effect(var1, PotionEffectType.STRENGTH, 30, Math.min(2, level(var2, "roar")));
               }
            }

            MiniMe620.say(var1);
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void damage(EntityDamageEvent var1) {
      if (var1.getEntity() instanceof Player var2) {
         UUID var6 = var2.getUniqueId();
         if (var1.getCause() == DamageCause.FALL
            && var1.getDamage() > 0.0
            && active(var2, "airbag")
            && ready(var6, "airbag", airbagCooldown(level(var6, "airbag")))) {
            var1.setCancelled(true);
         } else if (var1.getCause() == DamageCause.VOID
            && var2.getWorld().getEnvironment() == Environment.THE_END
            && active(var2, "dragon_magic")
            && ready(var6, "dragon-rescue", 600000L)) {
            var1.setCancelled(true);
            Location var4 = safeEnd.get(var6);
            if (var4 != null && var4.getWorld().equals(var2.getWorld())) {
               var2.teleport(var4.clone().add(0.0, 2.0, 0.0));
            } else {
               Location var5 = var2.getLocation();
               var5.setY(Math.max(70.0, var5.getY() + 30.0));
               var2.teleport(var5);
            }

            var2.setVelocity(new Vector(0.0, 0.8, 0.0));
            effect(var2, PotionEffectType.SLOW_FALLING, 300, 0);
            effect(var2, PotionEffectType.LEVITATION, 60, 1);
         } else {
            if (var2.getHealth() - var1.getFinalDamage() > 0.0
               && var2.getHealth() - var1.getFinalDamage() <= 6.0
               && active(var2, "emergency")
               && ready(var6, "emergency", 1800000L)) {
               Bukkit.getScheduler().runTask(plugin, () -> {
                  if (var2.isOnline() && !var2.isDead()) {
                     effect(var2, PotionEffectType.REGENERATION, 200, 1);
                  }
               });
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void hit(EntityDamageByEntityEvent var1) {
      if (var1.getDamager() instanceof Player var2 && var2.getVehicle() instanceof Animals && active(var2, "horse")) {
         var1.setDamage(var1.getDamage() * horseMultiplier(level(var2.getUniqueId(), "horse")));
      }

      if (var1.getEntity() instanceof Player var6 && usable(var6)) {
         if (active(var6, "inferno") && var1.getDamager() instanceof LivingEntity var8 && chance(rate("inferno", 0.1))) {
            var8.setFireTicks(Math.max(var8.getFireTicks(), 60));
         }

         if (active(var6, "mind") && var1.getDamager() instanceof Monster var9 && chance(rate("mind", 0.1)) && ready(var6.getUniqueId(), "mind", 10000L)) {
            List var11 = var6.getNearbyEntities(8.0, 5.0, 8.0)
               .stream()
               .filter(var0 -> var0 instanceof Monster && !var0.getScoreboardTags().contains("tpod_pet608"))
               .map(var0 -> (Monster)var0)
               .toList();

            for (int var5 = 0; var5 < var11.size(); var5++) {
               if (var11.size() > 1) {
                  ((Monster)var11.get(var5)).setTarget((LivingEntity)var11.get((var5 + 1) % var11.size()));
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void kill(EntityDeathEvent var1) {
      Player var2 = var1.getEntity().getKiller();
      if (var2 != null) {
         if (var1.getEntity() instanceof Monster && active(var2, "bloodlust")) {
            int var3 = Math.min(2, (Integer)var2.getPersistentDataContainer().getOrDefault(key("blood-count"), PersistentDataType.INTEGER, 0) + 1);
            var2.getPersistentDataContainer().set(key("blood-count"), PersistentDataType.INTEGER, var3);
            blood(var2, var3);
            var2.setHealth(Math.min(var2.getAttribute(Attribute.MAX_HEALTH).getValue(), var2.getHealth() + 1.0));
         }

         if (var1.getEntity() instanceof Animals && active(var2, "hunger") && chance(rate("hunger", 0.1))) {
            var1.getDrops()
               .stream()
               .filter(var0 -> Set.of(Material.BEEF, Material.PORKCHOP, Material.CHICKEN, Material.MUTTON, Material.RABBIT).contains(var0.getType()))
               .findFirst()
               .ifPresent(var1x -> var1.getEntity().getWorld().dropItemNaturally(var1.getEntity().getLocation(), var1x.asOne()));
         }

         if (Set.of(EntityType.COD, EntityType.SALMON, EntityType.TROPICAL_FISH, EntityType.PUFFERFISH, EntityType.SQUID, EntityType.GLOW_SQUID)
               .contains(var1.getEntityType())
            && active(var2, "fish")
            && chance(rate("fish", 0.03))) {
            for (ItemStack var4 : var1.getDrops()) {
               var1.getEntity().getWorld().dropItemNaturally(var1.getEntity().getLocation(), var4.asOne());
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void durability(PlayerItemDamageEvent var1) {
      if (var1.getItem().getType() == Material.ELYTRA && active(var1.getPlayer(), "elytra")) {
         double var2 = var1.getDamage() * 0.05 * Math.min(2, level(var1.getPlayer().getUniqueId(), "elytra"));
         var1.setDamage(Math.max(0, var1.getDamage() - (int)var2 - (chance(var2 - (int)var2) ? 1 : 0)));
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void food(FoodLevelChangeEvent var1) {
      if (var1.getEntity() instanceof Player var2
         && var1.getFoodLevel() <= 6
         && var1.getFoodLevel() < var2.getFoodLevel()
         && active(var2, "late_snack")
         && chance(rate("late_snack", 0.15))
         && ready(var2.getUniqueId(), "late-snack", 300000L)) {
         var1.setFoodLevel(20);
         var2.getInventory()
            .addItem(new ItemStack[]{new ItemStack(Material.COOKIE, 2)})
            .values()
            .forEach(var1x -> var2.getWorld().dropItemNaturally(var2.getLocation(), var1x));
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void xp(PlayerExpChangeEvent var1) {
      if (var1.getAmount() > 0
         && active(var1.getPlayer(), "genius")
         && chance(rate("genius", level(var1.getPlayer().getUniqueId(), "genius") > 1 ? 0.015 : 0.01))) {
         var1.setAmount(var1.getAmount() * 2);
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void consume(PlayerItemConsumeEvent var1) {
      if (var1.getItem().getType() == Material.CAKE && active(var1.getPlayer(), "cake_speed")) {
         effect(var1.getPlayer(), PotionEffectType.SPEED, 600, 0);
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void potion(EntityPotionEffectEvent var1) {
      if (var1.getEntity() instanceof Player var2 && var1.getCause().name().equals("POTION_DRINK") && var1.getNewEffect() != null && active(var2, "potion")) {
         PotionEffect var6 = var1.getNewEffect();
         if (!var6.isInfinite() && !var6.getType().isInstant()) {
            double var4 = level(var2.getUniqueId(), "potion") > 1 ? 1.4 : 1.25;
            Bukkit.getScheduler()
               .runTask(
                  plugin,
                  () -> {
                     if (var2.isOnline()
                        && active(var2, "potion")
                        && var2.getPotionEffect(var6.getType()) != null
                        && var2.getPotionEffect(var6.getType()).getAmplifier() == var6.getAmplifier()
                        && var2.getPotionEffect(var6.getType()).getDuration() <= var6.getDuration()) {
                        var2.addPotionEffect(
                           new PotionEffect(
                              var6.getType(),
                              (int)Math.min(2.147483647E9, var6.getDuration() * var4),
                              var6.getAmplifier(),
                              var6.isAmbient(),
                              var6.hasParticles(),
                              var6.hasIcon()
                           )
                        );
                     }
                  }
               );
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void blocks(BlockBreakEvent var1) {
      Player var2 = var1.getPlayer();
      if (var2.getGameMode() != GameMode.CREATIVE && var1.isDropItems()) {
         Material var3 = var1.getBlock().getType();
         String var4 = var3.name();
         ArrayList var5 = new ArrayList();
         if (coalOre(var3) && active(var2, "cookie_drop") && chance(rate("cookie_drop", 0.01))) {
            var5.add(new ItemStack(Material.COAL, 8));
         }

         if (var3 == Material.SNOW_BLOCK && active(var2, "snowballs") && chance(rate("snowballs", 0.25))) {
            var5.add(new ItemStack(Material.SNOW_BLOCK));
         }

         if ((var4.endsWith("_LOG") || var4.endsWith("_WOOD") || var4.endsWith("_STEM"))
            && active(var2, "berserk")
            && chance(rate("berserk", 0.01) * level(var2.getUniqueId(), "berserk"))
            && ready(var2.getUniqueId(), "berserk", 30000L)) {
            effect(var2, PotionEffectType.HASTE, 100, Math.min(2, level(var2.getUniqueId(), "berserk")));
         }

         if (var4.endsWith("_ORE")
            && active(var2, "miner_berserk")
            && chance(rate("miner_berserk", 0.01) * level(var2.getUniqueId(), "miner_berserk"))
            && ready(var2.getUniqueId(), "miner-berserk", 30000L)) {
            effect(var2, PotionEffectType.HASTE, 100, Math.min(2, level(var2.getUniqueId(), "miner_berserk")));
         }

         if ((var3 == Material.PUMPKIN || var3 == Material.CARVED_PUMPKIN) && active(var2, "pumpkin") && chance(rate("pumpkin", 0.01))) {
            var5.add(pumpkinCake());
         }

         if (!var5.isEmpty()) {
            Location var6 = var1.getBlock().getLocation().add(0.5, 0.5, 0.5);
            Bukkit.getScheduler().runTask(plugin, () -> {
               if (!var1.isCancelled() && var1.getBlock().getType() != var3) {
                  for (ItemStack var5x : var5) {
                     var6.getWorld().dropItemNaturally(var6, var5x);
                  }
               }
            });
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void fish(PlayerFishEvent var1) {
      if (var1.getState() == State.CAUGHT_FISH
         && var1.getCaught() instanceof Item var2
         && active(var1.getPlayer(), "angler")
         && chance(rate("angler", 0.002) * level(var1.getPlayer().getUniqueId(), "angler"))) {
         var2.setItemStack(BeginnerItems577.named("COD", "&bVergangener TPoD-Fisch"));
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void wolf(PlayerInteractEntityEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND
         && var1.getRightClicked() instanceof Wolf var2
         && !var2.isTamed()
         && !var2.getScoreboardTags().contains("tpod_pet608")
         && active(var1.getPlayer(), "wolf")) {
         Player var6 = var1.getPlayer();
         ItemStack var4 = var6.getInventory().getItemInMainHand();
         if (var4.getType() == Material.BONE) {
            EntityTameEvent var5 = new EntityTameEvent(var2, var6);
            Bukkit.getPluginManager().callEvent(var5);
            if (!var5.isCancelled()) {
               var1.setCancelled(true);
               var2.setTamed(true);
               var2.setOwner(var6);
               var2.getEquipment().setItem(EquipmentSlot.BODY, new ItemStack(Material.WOLF_ARMOR));
               if (var6.getGameMode() != GameMode.CREATIVE) {
                  var4.setAmount(var4.getAmount() - 1);
               }

               var2.getWorld().spawnParticle(Particle.HEART, var2.getLocation().add(0.0, 0.5, 0.0), 5, 0.2, 0.2, 0.2, 0.0);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void breed(EntityBreedEvent var1) {
      if (var1.getBreeder() instanceof Player var2 && var1.getEntity() instanceof Animals var3 && active(var2, "regen") && chance(0.1)) {
         Bukkit.getScheduler().runTask(plugin, () -> {
            if (var3.getWorld().spawnEntity(var3.getLocation(), var3.getType()) instanceof Animals var2x) {
               var2x.setBaby();
            }
         });
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void use(PlayerInteractEvent var1) {
      Player var2 = var1.getPlayer();
      if (var1.getHand() == EquipmentSlot.HAND && var1.getAction().isRightClick() && var1.getClickedBlock() != null) {
         Block var3 = var1.getClickedBlock();
         if (var3.getBlockData() instanceof Cake var4 && active(var2, "cake_speed") && var2.getFoodLevel() < 20) {
            int var7 = var4.getBites();
            Bukkit.getScheduler()
               .runTask(
                  plugin,
                  () -> {
                     if (var2.isOnline()
                        && active(var2, "cake_speed")
                        && (var3.getType().isAir() || var3.getBlockData() instanceof Cake var3x && var3x.getBites() > var7)) {
                        effect(var2, PotionEffectType.SPEED, 600, 0);
                     }
                  }
               );
         }

         if (var1.getItem() != null
            && var1.getItem().getType() == Material.GLASS_BOTTLE
            && active(var2, "honey")
            && var2.getGameMode() != GameMode.CREATIVE
            && var3.getBlockData() instanceof Beehive var6
            && var6.getHoneyLevel() == var6.getMaximumHoneyLevel()) {
            Bukkit.getScheduler()
               .runTask(
                  plugin,
                  () -> {
                     if (var3.getBlockData() instanceof Beehive var2x && var2x.getHoneyLevel() == 0 && chance(rate("honey", 0.1))) {
                        var2.getInventory()
                           .addItem(new ItemStack[]{new ItemStack(Material.HONEY_BOTTLE)})
                           .values()
                           .forEach(var2xx -> var2.getWorld().dropItemNaturally(var3.getLocation(), var2xx));
                     }
                  }
               );
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void treasure(LootGenerateEvent var1) {
      if (!var1.isPlugin()
         && var1.getEntity() instanceof Player var2
         && SpecialRewards576.farmWorld(var2.getWorld())
         && active(var2, "whisper")
         && var1.getInventoryHolder() instanceof Container
         && chance(rate("whisper", 0.04))) {
         Location var4 = var1.getLootContext().getLocation().clone();
         Bukkit.getScheduler().runTask(plugin, () -> {
            if (!var1.isCancelled() && var2.isOnline()) {
               var4.getWorld().dropItemNaturally(var4, new ItemStack(Material.DIAMOND));
            }
         });
      }
   }

   static ItemStack pumpkinCake() {
      ItemStack var0 = new ItemStack(Material.PUMPKIN_PIE);
      ItemMeta var1 = var0.getItemMeta();
      var1.displayName(PassiveViews634.text(Pets608.effects.get("pumpkin").name()));
      var0.setItemMeta(var1);
      return var0;
   }

   static int inventoryCount(Player var0, ItemStack var1) {
      int var2 = 0;

      for (ItemStack var6 : var0.getInventory().getStorageContents()) {
         if (var6 != null && var6.isSimilar(var1)) {
            var2 += var6.getAmount();
         }
      }

      ItemStack var7 = var0.getItemOnCursor();
      if (var7 != null && var7.isSimilar(var1)) {
         var2 += var7.getAmount();
      }

      return var2;
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void craft(CraftItemEvent var1) {
      if (var1.getWhoClicked() instanceof Player var2 && active(var2, "colorful") && var1.getRecipe() != null) {
         ItemStack var6 = var1.getRecipe().getResult();
         if (var6.getType().name().endsWith("_DYE") && var1.getCurrentItem() != null && var1.getCurrentItem().isSimilar(var6)) {
            int var4 = inventoryCount(var2, var6);
            int var5 = Arrays.stream(var1.getInventory().getMatrix()).filter(Objects::nonNull).mapToInt(ItemStack::getAmount).sum();
            Bukkit.getScheduler()
               .runTask(
                  plugin,
                  () -> {
                     if (!var1.isCancelled() && var2.isOnline() && var2.getGameMode() != GameMode.CREATIVE) {
                        int var5x = Arrays.stream(var1.getInventory().getMatrix()).filter(Objects::nonNull).mapToInt(ItemStack::getAmount).sum();
                        int var6x = inventoryCount(var2, var6) - var4;
                        if (var5x < var5 && var6x >= var6.getAmount() && chance(rate("colorful", 0.25))) {
                           ItemStack var7 = var6.asQuantity(Math.min(64, var6x));
                           var2.getInventory()
                              .addItem(new ItemStack[]{var7})
                              .values()
                              .forEach(var1xx -> var2.getWorld().dropItemNaturally(var2.getLocation(), var1xx));
                        }
                     }
                  }
               );
         }
      }
   }

   @EventHandler
   public void world(PlayerChangedWorldEvent var1) {
      Player var2 = var1.getPlayer();
      var2.getPersistentDataContainer().remove(key("blood-count"));
      blood(var2, 0);
      safeEnd.remove(var2.getUniqueId());
      reach(var2);
   }

   @EventHandler
   public void join(PlayerJoinEvent var1) {
      blood(var1.getPlayer(), (Integer)var1.getPlayer().getPersistentDataContainer().getOrDefault(key("blood-count"), PersistentDataType.INTEGER, 0));
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      blood(var1.getPlayer(), 0);
      AttributeInstance var2 = var1.getPlayer().getAttribute(Attribute.BLOCK_INTERACTION_RANGE);
      if (var2 != null) {
         for (AttributeModifier var4 : new ArrayList(var2.getModifiers())) {
            if (var4.getKey().equals(key("reach"))) {
               var2.removeModifier(var4);
            }
         }
      }

      safeEnd.remove(var1.getPlayer().getUniqueId());
      MiniMe620.nextSpeech.remove(var1.getPlayer().getUniqueId());
      PetAudio611.blopSounds.remove(var1.getPlayer().getUniqueId());
   }

   public static void refund(Connection var0, UUID var1, String var2) throws Exception {
      String var3 = switch (var2.toLowerCase(Locale.ROOT)) {
         case "beginner" -> "beginner_luck";
         case "expert" -> "expert_luck";
         case "luxus" -> "luxus_luck";
         default -> "";
      };
      if (plugin != null && !var3.isEmpty()) {
         Player var11 = Bukkit.getPlayer(var1);
         if (var11 != null && active(var11, var3)) {
            int var12 = level(var1, var3);
            if (var12 >= 1 && chance(var12 > 1 ? 0.01 : 0.005)) {
               try (PreparedStatement var6 = var0.prepareStatement(
                     "UPDATE key_accounts SET balance=balance+1 WHERE player=? AND crate=? AND balance<2147483647"
                  )) {
                  var6.setString(1, var1.toString());
                  var6.setString(2, var2);
                  var6.executeUpdate();
               }
            }
         }
      }
   }

   static void close() {
      for (Player var1 : Bukkit.getOnlinePlayers()) {
         blood(var1, 0);
         AttributeInstance var2 = var1.getAttribute(Attribute.BLOCK_INTERACTION_RANGE);
         if (var2 != null) {
            for (AttributeModifier var4 : new ArrayList(var2.getModifiers())) {
               if (var4.getKey().equals(key("reach"))) {
                  var2.removeModifier(var4);
               }
            }
         }
      }

      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      cooldowns.clear();
      safeEnd.clear();
      MiniMe620.nextSpeech.clear();
      plugin = null;
   }
}
