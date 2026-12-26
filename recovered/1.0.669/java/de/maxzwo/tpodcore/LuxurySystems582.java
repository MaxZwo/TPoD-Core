package de.maxzwo.tpodcore;

import com.destroystokyo.paper.event.player.PlayerJumpEvent;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Container;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareGrindstoneEvent;
import org.bukkit.event.player.PlayerInputEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

final class LuxurySystems582 implements Listener {
   static JavaPlugin plugin;
   static LuxurySystems582 listener;
   static BukkitTask ticker;
   static final NamespacedKey CHARGES = new NamespacedKey("tpodcore", "drill_charges");
   static final NamespacedKey BABY = new NamespacedKey("tpodcore", "permanent_baby");
   static final NamespacedKey WIND_READY = new NamespacedKey("tpodcore", "wind_ready");
   static final Map<UUID, Long> windNoticeUntil = new HashMap<>();
   static final Set<UUID> mining = new HashSet<>();
   static final Set<UUID> windGranted = new HashSet<>();
   static final Set<UUID> windOwnedFlight = new HashSet<>();
   static final Map<UUID, Integer> totems = new HashMap<>();
   static int ticks;
   static final Map<UUID, Long> jumpGate = new HashMap<>();
   static final Set<UUID> jumpPressed = new HashSet<>();
   static final List<String> CATALOG = LuxuryItems582.IDS
      .stream()
      .filter(var0 -> !Set.of("random_pet", "booster_bomb", "luxury_trident").contains(var0))
      .sorted()
      .toList();

   static String id(ItemStack var0) {
      return BeginnerItems577.kind(var0);
   }

   static int charges(ItemStack var0) {
      return var0 != null && var0.hasItemMeta()
         ? (Integer)var0.getItemMeta().getPersistentDataContainer().getOrDefault(CHARGES, PersistentDataType.INTEGER, 0)
         : 0;
   }

   static void install(JavaPlugin var0) {
      if (plugin == null) {
         plugin = var0;

         try {
            LuxuryAccounts582.install(var0);
            Showcases582.install(var0);
            LuxuryCatalog582.install(var0);
            listener = new LuxurySystems582();
            Bukkit.getPluginManager().registerEvents(listener, var0);
            DrillCharge585.install(var0);
            ticker = Bukkit.getScheduler().runTaskTimer(var0, LuxurySystems582::tick, 2L, 2L);
         } catch (Exception var2) {
            var0.getLogger().log(Level.SEVERE, "Luxus-Spezialitems konnten nicht vollständig geladen werden", var2);
         }
      }
   }

   static boolean ground(Player var0) {
      return var0.isOnGround() || var0.getVelocity().getY() <= 0.05 && var0.getLocation().clone().subtract(0.0, 0.12, 0.0).getBlock().getType().isSolid();
   }

   static boolean windEligible(Player var0) {
      return id(var0.getInventory().getBoots()).equals("wind_boots")
         && (var0.getGameMode() == GameMode.SURVIVAL || var0.getGameMode() == GameMode.ADVENTURE)
         && !var0.isFlying();
   }

   static void armWind(Player var0) {
      if (windEligible(var0)) {
         if ((Long)var0.getPersistentDataContainer().getOrDefault(WIND_READY, PersistentDataType.LONG, 0L) > System.currentTimeMillis()) {
            windGranted.remove(var0.getUniqueId());
            if (windOwnedFlight.remove(var0.getUniqueId())) {
               var0.setFlying(false);
               var0.setAllowFlight(false);
            }
         } else {
            windGranted.add(var0.getUniqueId());
            if (!var0.getAllowFlight()) {
               var0.setAllowFlight(true);
               windOwnedFlight.add(var0.getUniqueId());
            }
         }
      }
   }

   static void windStatus(Player var0) {
      windNoticeUntil.put(var0.getUniqueId(), System.currentTimeMillis() + 2000L);
      windCountdown(var0);
   }

   static void windRender(Player var0) {
      Long var1 = windNoticeUntil.get(var0.getUniqueId());
      if (var1 != null) {
         if (var1 > System.currentTimeMillis()
            && (Long)var0.getPersistentDataContainer().getOrDefault(WIND_READY, PersistentDataType.LONG, 0L) > System.currentTimeMillis()
            && id(var0.getInventory().getBoots()).equals("wind_boots")) {
            windCountdown(var0);
         } else {
            var0.sendActionBar(Component.empty());
            windNoticeUntil.remove(var0.getUniqueId());
         }
      }
   }

   static void windCountdown(Player var0) {
      if (id(var0.getInventory().getBoots()).equals("wind_boots")) {
         long var1 = (Long)var0.getPersistentDataContainer().getOrDefault(WIND_READY, PersistentDataType.LONG, 0L) - System.currentTimeMillis();
         if (var1 > 0L) {
            long var3 = (var1 + 999L) / 1000L;
            var0.sendActionBar(SpecialRewards576.text("&cAbklingzeit: &e" + var3 + (var3 == 1L ? " Sekunde" : " Sekunden")));
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void windAttempt(PlayerInputEvent var1) {
      Player var2 = var1.getPlayer();
      boolean var3 = var1.getInput().isJump();
      boolean var4 = jumpPressed.contains(var2.getUniqueId());
      if (var3) {
         jumpPressed.add(var2.getUniqueId());
      } else {
         jumpPressed.remove(var2.getUniqueId());
      }

      if (var3 && !var4 && !ground(var2) && windEligible(var2)) {
         windStatus(var2);
      }
   }

   static void tick() {
      for (Player var1 : Bukkit.getOnlinePlayers()) {
         if (ticks % 2 == 0) {
            windRender(var1);
         }

         if (windEligible(var1) && ground(var1)) {
            armWind(var1);
         } else if (!id(var1.getInventory().getBoots()).equals("wind_boots")
            && windGranted.remove(var1.getUniqueId())
            && windOwnedFlight.remove(var1.getUniqueId())
            && var1.getGameMode() != GameMode.CREATIVE
            && var1.getGameMode() != GameMode.SPECTATOR) {
            var1.setAllowFlight(false);
            var1.setFlying(false);
         }
      }

      if (++ticks % 100 == 0) {
         for (World var5 : Bukkit.getWorlds()) {
            for (Entity var3 : var5.getEntitiesByClass(Animals.class)) {
               if (var3.getPersistentDataContainer().has(BABY, PersistentDataType.BYTE) && ((Animals)var3).isAdult()) {
                  ((Animals)var3).setBaby();
                  ((Animals)var3).setAgeLock(true);
               }
            }
         }
      }

      LuxuryAccounts582.tick();
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void jump(PlayerJumpEvent var1) {
      armWind(var1.getPlayer());
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void wind(PlayerToggleFlightEvent var1) {
      Player var2 = var1.getPlayer();
      if (var1.isFlying() && var2.getGameMode() == GameMode.CREATIVE && id(var2.getInventory().getBoots()).equals("wind_boots")) {
         var1.setCancelled(true);
         var2.setFlying(false);
         long var8 = System.currentTimeMillis();
         if ((Long)var2.getPersistentDataContainer().getOrDefault(WIND_READY, PersistentDataType.LONG, 0L) > var8) {
            windStatus(var2);
         } else {
            var2.setVelocity(var2.getLocation().getDirection().multiply(0.7).setY(0.8));
            var2.getPersistentDataContainer().set(WIND_READY, PersistentDataType.LONG, var8 + 20000L);
            var2.saveData();
            var2.playSound(var2.getLocation(), "entity.breeze.jump", 1.0F, 1.0F);
         }
      } else if (var1.isFlying()
         && windGranted.contains(var2.getUniqueId())
         && id(var2.getInventory().getBoots()).equals("wind_boots")
         && (var2.getGameMode() == GameMode.SURVIVAL || var2.getGameMode() == GameMode.ADVENTURE)) {
         var1.setCancelled(true);
         var2.setFlying(false);
         if (windOwnedFlight.remove(var2.getUniqueId())) {
            var2.setAllowFlight(false);
         }

         windGranted.remove(var2.getUniqueId());
         long var3 = System.currentTimeMillis();
         long var5 = (Long)var2.getPersistentDataContainer().getOrDefault(WIND_READY, PersistentDataType.LONG, 0L);
         if (var5 > var3) {
            windStatus(var2);
         } else {
            Vector var7 = var2.getLocation().getDirection().multiply(0.7);
            var7.setY(0.8);
            var2.setVelocity(var7);
            var2.getPersistentDataContainer().set(WIND_READY, PersistentDataType.LONG, var3 + 20000L);
            var2.saveData();
            var2.playSound(var2.getLocation(), "entity.breeze.jump", 1.0F, 1.0F);
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void baby(PlayerInteractEntityEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND && id(var1.getPlayer().getInventory().getItemInMainHand()).equals("baby_milk")) {
         Player var2 = var1.getPlayer();
         if (var1.getRightClicked() instanceof Animals var3
            && !(var3 instanceof Tameable var4 && var4.isTamed() && (var4.getOwner() == null || !var4.getOwner().getUniqueId().equals(var2.getUniqueId())))) {
            ItemStack var6 = var2.getInventory().getItemInMainHand().clone();
            SpecialRewards576.later(
               () -> {
                  if (!var1.isCancelled()
                     && SpecialRewards576.same(var2, var6)
                     && var3.isValid()
                     && !var3.getPersistentDataContainer().has(BABY, PersistentDataType.BYTE)) {
                     var3.setBaby();
                     var3.setAgeLock(true);
                     var3.getPersistentDataContainer().set(BABY, PersistentDataType.BYTE, (byte)1);
                     SpecialRewards576.consume(var2);
                     var2.saveData();
                     var3.getWorld().playSound(var3.getLocation(), "entity.generic.drink", 1.0F, 1.0F);
                  }
               }
            );
         } else {
            SpecialRewards576.no(var2);
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drink(PlayerItemConsumeEvent var1) {
      if (id(var1.getItem()).equals("baby_milk")) {
         var1.setCancelled(true);
         SpecialRewards576.msg(var1.getPlayer(), "&cDu kannst dich nicht in ein Baby verwandeln! :o");
         SpecialRewards576.no(var1.getPlayer());
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void use(PlayerInteractEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND && var1.getAction().isRightClick()) {
         Player var2 = var1.getPlayer();
         String var3 = id(var2.getInventory().getItemInMainHand());
         if (var3.equals("mining_drill") && var2.isSneaking()) {
            var1.setCancelled(true);
            drillMenu(var2);
         } else if (var3.equals("water_sponge") && var1.getClickedBlock() != null) {
            var1.setCancelled(true);

            try {
               placeWater(
                  var2,
                  var1.getClickedBlock().isLiquid() ? var1.getClickedBlock() : var1.getClickedBlock().getRelative(var1.getBlockFace()),
                  var1.getClickedBlock()
               );
            } catch (Exception var5) {
               plugin.getLogger().log(Level.WARNING, "Wasserschwamm", var5);
               SpecialRewards576.no(var2);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void resurrect(EntityResurrectEvent var1) {
      if (var1.getEntity() instanceof Player var2 && var1.isCancelled() && var1.getHand() == null) {
         for (int var4 = 0; var4 < 36; var4++) {
            if (id(var2.getInventory().getItem(var4)).equals("soul_totem")) {
               var1.setCancelled(false);
               totems.put(var2.getUniqueId(), var4);
               return;
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void consumeTotem(EntityResurrectEvent var1) {
      if (var1.getEntity() instanceof Player var2) {
         Integer var5 = totems.remove(var2.getUniqueId());
         if (!var1.isCancelled()) {
            if (var5 == null) {
               if (var1.getHand() != null) {
                  ItemStack var6 = var2.getInventory().getItem(var1.getHand());
                  if (id(var6).equals("soul_totem")) {
                     TotemVisual585.prepare(var2, var6);
                  }
               }
            } else {
               ItemStack var4 = var2.getInventory().getItem(var5);
               if (!id(var4).equals("soul_totem")) {
                  var1.setCancelled(true);
               } else {
                  TotemVisual585.prepare(var2, var4.clone());
                  if (var4.getAmount() == 1) {
                     var2.getInventory().setItem(var5, null);
                  } else {
                     var4.setAmount(var4.getAmount() - 1);
                  }

                  var2.saveData();
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void anvil(PrepareAnvilEvent var1) {
      AnvilInventory var2 = var1.getInventory();
      ItemStack var3 = var2.getItem(0);
      ItemStack var4 = var2.getItem(1);
      if (var3 != null && !var3.getType().isAir()) {
         if (id(var3).equals("mining_drill") || id(var4).equals("mining_drill")) {
            var1.setResult(null);
         } else if (id(var4).equals("curse_remover")) {
            ItemStack var5 = var3.clone();
            LuxurySystems582.EnchantmentChoice var6 = firstCurse(var5);
            if (var6 == null) {
               var1.setResult(null);
            } else {
               var6.remove(var5);
               var5.setAmount(1);
               var1.setResult(var5);
               var1.getView().setRepairCost(0);
            }
         }
      }
   }

   static LuxurySystems582.EnchantmentChoice firstCurse(ItemStack var0) {
      for (Enchantment var2 : var0.getEnchantments().keySet()) {
         if (var2.isCursed()) {
            return new LuxurySystems582.EnchantmentChoice(var2, false);
         }
      }

      if (var0.getItemMeta() instanceof EnchantmentStorageMeta var4) {
         for (Enchantment var3 : var4.getStoredEnchants().keySet()) {
            if (var3.isCursed()) {
               return new LuxurySystems582.EnchantmentChoice(var3, true);
            }
         }
      }

      return null;
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void anvilTake(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player var2
         && var1.getView().getTopInventory() instanceof AnvilInventory var3
         && var1.getRawSlot() == 2
         && id(var3.getItem(1)).equals("curse_remover")) {
         var1.setCancelled(true);
         if (var1.getClick() == ClickType.LEFT || var1.getClick() == ClickType.SHIFT_LEFT || var1.getClick() == ClickType.RIGHT) {
            ItemStack var9 = var3.getItem(0);
            if (var9 != null) {
               LuxurySystems582.EnchantmentChoice var5 = firstCurse(var9);
               if (var5 != null) {
                  ItemStack var6 = var9.clone();
                  var6.setAmount(1);
                  var5.remove(var6);
                  if (!Crates555.room(var2, List.of(var6))) {
                     SpecialRewards576.no(var2);
                  } else {
                     if (var9.getAmount() == 1) {
                        var3.setItem(0, null);
                     } else {
                        var9.setAmount(var9.getAmount() - 1);
                        var3.setItem(0, var9);
                     }

                     ItemStack var7 = var3.getItem(1);
                     if (var7.getAmount() == 1) {
                        var3.setItem(1, null);
                     } else {
                        var7.setAmount(var7.getAmount() - 1);
                        var3.setItem(1, var7);
                     }

                     var3.setItem(2, null);
                     var2.getInventory().addItem(new ItemStack[]{var6});
                     var2.saveData();
                     var2.playSound(var2.getLocation(), "block.anvil.use", 1.0F, 1.0F);
                  }
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void enchant(EnchantItemEvent var1) {
      if (id(var1.getItem()).equals("mining_drill")) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void grindstone(PrepareGrindstoneEvent var1) {
      if (id(var1.getInventory().getItem(0)).equals("mining_drill") || id(var1.getInventory().getItem(1)).equals("mining_drill")) {
         var1.setResult(null);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void emptyDrill(BlockBreakEvent var1) {
      if (id(var1.getPlayer().getInventory().getItemInMainHand()).equals("mining_drill") && charges(var1.getPlayer().getInventory().getItemInMainHand()) <= 0) {
         var1.setCancelled(true);
         SpecialRewards576.no(var1.getPlayer());
         var1.getPlayer().sendActionBar(SpecialRewards576.text("&cDer Bohrer muss aufgeladen werden!"));
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void blockBreak(BlockBreakEvent var1) {
      Player var2 = var1.getPlayer();
      if (!mining.contains(var2.getUniqueId())) {
         ItemStack var3 = var2.getInventory().getItemInMainHand();
         if (id(var3).equals("mining_drill")) {
            int var4 = charges(var3);
            if (var4 > 0) {
               Block var5 = var1.getBlock();
               Material var6 = var5.getType();
               BlockFace var7 = var2.getFacing();
               float var8 = var2.getLocation().getPitch();
               int var9 = var2.getInventory().getHeldItemSlot();
               ItemStack var10 = var3.clone();
               SpecialRewards576.later(
                  () -> {
                     if (var5.getType() != var6 && Objects.equals(var10, var2.getInventory().getItem(var9))) {
                        ItemStack var8x = LuxuryItems582.drill(var4 - 1);
                        var2.getInventory().setItem(var9, var8x);
                        mining.add(var2.getUniqueId());

                        try {
                           for (int var9x = -1; var9x <= 1; var9x++) {
                              for (int var10x = -1; var10x <= 1; var10x++) {
                                 if (var9x != 0 || var10x != 0) {
                                    Block var11 = Math.abs(var8) > 50.0F
                                       ? var5.getRelative(var9x, 0, var10x)
                                       : (
                                          var7 != BlockFace.NORTH && var7 != BlockFace.SOUTH
                                             ? var5.getRelative(0, var10x, var9x)
                                             : var5.getRelative(var9x, var10x, 0)
                                       );
                                    if (var11.getWorld().isChunkLoaded(var11.getX() >> 4, var11.getZ() >> 4)
                                       && !var11.getType().isAir()
                                       && !var11.isLiquid()
                                       && !(var11.getState() instanceof Container)
                                       && !(var11.getType().getHardness() < 0.0F)) {
                                       var2.breakBlock(var11);
                                    }
                                 }
                              }
                           }
                        } finally {
                           mining.remove(var2.getUniqueId());
                           var2.saveData();
                        }
                     }
                  }
               );
            }
         }
      }
   }

   static void placeWater(Player var0, Block var1, Block var2) throws Exception {
      placeSponge(var0, var1, var2, true);
   }

   static void placeSponge(Player var0, Block var1, Block var2, boolean var3) throws Exception {
      if ((var1.getType().isAir() || var1.isLiquid()) && var0.getGameMode() != GameMode.SPECTATOR && var0.getGameMode() != GameMode.ADVENTURE) {
         ItemStack var4 = var0.getInventory().getItemInMainHand().clone();
         if (id(var4).equals(var3 ? "water_sponge" : "lava_sponge")) {
            if (!ExpertSystems580.mayPlace(var0, var1, Material.WET_SPONGE, var4, var2)) {
               SpecialRewards576.no(var0);
            } else {
               ExpertSystems580.sponges.put(var1.getLocation(), UUID.randomUUID());
               if (var3) {
                  ExpertSystems580.waterSponges.add(var1.getLocation());
               }

               SpecialRewards576.consume(var0);
               var0.saveData();
               ExpertSystems580.absorb(var0, var1);
            }
         }
      }
   }

   static void drillMenu(Player var0) {
      LuxurySystems582.DrillMenu var1 = new LuxurySystems582.DrillMenu(var0);
      var1.inv = Bukkit.createInventory(
         var1,
         9,
         SpecialRewards576.text(BeginnerItems577.gradient("Bergbau", 14737375, 7895952) + " " + BeginnerItems577.gradient("Bohrer", 7681302, 13851449))
            .decorate(TextDecoration.BOLD)
      );

      for (int var5 : new int[]{1, 3, 4, 8}) {
         var1.inv.setItem(var5, BeginnerItems577.named("ORANGE_STAINED_GLASS_PANE", " "));
      }

      var1.inv.setItem(0, var1.token);

      try {
         var1.inv
            .setItem(
               2,
               (ItemStack)VoteMenus552.customHead(
                  "badc048a7ce78f7dad72a07da27d85c0916881e5522eeed1e3daf217a38c1a",
                  "&eInformationen über das Item",
                  List.of("&8▸ &fMit diesem Bohrer kannst", "  &fdu &f3×3 Blöcke &fabbauen. Dazu muss", "  &fer aufgeladen sein.")
               )
            );
      } catch (Exception var6) {
         throw new IllegalStateException(var6);
      }

      rechargeIcon(var1, 5, "HEAVY_CORE", 750, "Schwerer Kern");
      rechargeIcon(var1, 6, "BREEZE_ROD", 10, "Böenrute");
      rechargeIcon(var1, 7, "REDSTONE_BLOCK", 4, "Redstone-Block");
      var0.openInventory(var1.inv);
   }

   static void rechargeIcon(LuxurySystems582.DrillMenu var0, int var1, String var2, int var3, String var4) {
      var0.inv
         .setItem(
            var1,
            BeginnerItems577.named(
               var2,
               "&eLadungen aufladen",
               "&8▸ &fDurch &e" + var4 + " &flassen sich",
               "  &fneue &eLadungen &faufladen.",
               "",
               "&8▸ &fKosten pro &f" + var3 + " Ladungen:",
               "  &e" + var3 + " Ladungen &8» &f1 " + var4
            )
         );
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void menus(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player var2) {
         Inventory var8 = var1.getView().getTopInventory();
         if (var8.getHolder() instanceof LuxurySystems582.DrillMenu var10) {
            var1.setCancelled(true);
            if (var1.getRawSlot() >= 5 && var1.getRawSlot() <= 7 && Objects.equals(var10.token, var2.getInventory().getItem(var10.slot))) {
               try {
                  DrillCharge585.open(var2, var10, var1.getRawSlot());
               } catch (Exception var6) {
                  plugin.getLogger().log(Level.WARNING, "Bohrer aufladen", var6);
                  SpecialRewards576.no(var2);
               }
            }
         } else if (var8.getHolder() instanceof LuxurySystems582.Catalog) {
            var1.setCancelled(true);
            int var9 = var1.getRawSlot();
            if (var9 >= 0 && var9 < CATALOG.size() && SpecialSystems573.catalogPermission(var2, "")) {
               SpecialRewards576.later(() -> {
                  ItemStack var2x = BeginnerItems577.create(CATALOG.get(var9));
                  if (Crates555.room(var2, List.of(var2x))) {
                     var2.getInventory().addItem(new ItemStack[]{var2x});
                  } else {
                     SpecialRewards576.no(var2);
                  }
               });
            }
         } else {
            if (var8.getHolder() != null && var8.getHolder().getClass().getName().endsWith("SpecialMenuHolder") && var1.getRawSlot() == 33) {
               try {
                  String var4 = Vote552.call(var8.getHolder(), "getCategory").toString();
                  int var11 = ((Number)Vote552.call(var8.getHolder(), "getPage")).intValue();
                  if (var4.equalsIgnoreCase("special") && var11 == 2) {
                     var1.setCancelled(true);
                     if (SpecialSystems573.catalogPermission(var2, "")) {
                        SpecialRewards576.later(() -> openCatalog(var2));
                     }
                  }
               } catch (Exception var7) {
                  plugin.getLogger().warning(var7.toString());
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof LuxurySystems582.DrillMenu
         || var1.getView().getTopInventory().getHolder() instanceof LuxurySystems582.Catalog) {
         var1.setCancelled(true);
      }
   }

   static void openCatalog(Player var0) throws Exception {
      LuxurySystems582.Catalog var1 = new LuxurySystems582.Catalog();
      var1.inv = Bukkit.createInventory(var1, 54, SpecialRewards576.text("     &6Luxus-Crate Items"));

      for (int var2 = 0; var2 < CATALOG.size(); var2++) {
         var1.inv.setItem(var2, BeginnerItems577.create(CATALOG.get(var2)));
      }

      var0.openInventory(var1.inv);
   }

   static void catalog(Inventory var0, String var1, int var2) {
      if (var1.equalsIgnoreCase("special") && var2 == 2) {
         var0.setItem(33, BeginnerItems577.named("GOLD_BLOCK", "&6Luxus-Crate Items", "&8► &fKlicke, um die neuen Items anzusehen."));
      }
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      Player var2 = var1.getPlayer();
      if (windGranted.remove(var2.getUniqueId())
         && windOwnedFlight.remove(var2.getUniqueId())
         && var2.getGameMode() != GameMode.CREATIVE
         && var2.getGameMode() != GameMode.SPECTATOR) {
         var2.setAllowFlight(false);
         var2.setFlying(false);
      }

      jumpGate.remove(var2.getUniqueId());
      jumpPressed.remove(var2.getUniqueId());
   }

   static void close() {
      if (ticker != null) {
         ticker.cancel();
      }

      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      for (UUID var1 : windOwnedFlight) {
         Player var2 = Bukkit.getPlayer(var1);
         if (var2 != null && var2.getGameMode() != GameMode.CREATIVE && var2.getGameMode() != GameMode.SPECTATOR) {
            var2.setFlying(false);
            var2.setAllowFlight(false);
         }
      }

      windNoticeUntil.clear();
      jumpPressed.clear();
      windGranted.clear();
      windOwnedFlight.clear();
      totems.clear();
      mining.clear();
      DrillCharge585.close();
      Showcases582.close();
      LuxuryAccounts582.close();
      LuxuryCatalog582.legacy.clear();
      plugin = null;
   }

   static class Catalog implements InventoryHolder {
      Inventory inv;

      public Inventory getInventory() {
         return this.inv;
      }
   }

   static class DrillMenu implements InventoryHolder {
      Inventory inv;
      final UUID player;
      final int slot;
      ItemStack token;

      DrillMenu(Player var1) {
         this.player = var1.getUniqueId();
         this.slot = var1.getInventory().getHeldItemSlot();
         this.token = var1.getInventory().getItem(this.slot).clone();
      }

      public Inventory getInventory() {
         return this.inv;
      }
   }

   record EnchantmentChoice(Enchantment enchant, boolean stored) {
      void remove(ItemStack var1) {
         if (this.stored) {
            EnchantmentStorageMeta var2 = (EnchantmentStorageMeta)var1.getItemMeta();
            var2.removeStoredEnchant(this.enchant);
            var1.setItemMeta(var2);
         } else {
            var1.removeEnchantment(this.enchant);
         }
      }
   }
}
