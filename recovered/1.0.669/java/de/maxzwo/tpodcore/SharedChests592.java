package de.maxzwo.tpodcore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.ItemDisplay.ItemDisplayTransform;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;

final class SharedChests592 implements Listener {
   static final boolean COMMUNITY_ENABLED = true;
   static final String HEAD596 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzQwNmU0NTMxOGU5YTRhNmJmZTEzMmYyMDJmZTNjZWFjMTVkMTFlYWVkYmVmMWViMDZhMzc2ZGI0MzMwOTBhOCJ9fX0=";
   static BukkitTask hearts;
   static double angle;
   static SharedChests592 listener;
   static Inventory community;
   static final Map<String, SharedChests592.Chest> graves = new HashMap<>();
   static final Set<Inventory> queued = new HashSet<>();
   static final NamespacedKey COMMUNITY = new NamespacedKey("tpodcore", "community_chest");
   static final List<Entity> model = new ArrayList<>();

   static void install() throws Exception {
      YamlConfiguration var0 = DeathInsurance590.cfg;
      if (!var0.getBoolean("community.texture596", false)) {
         var0.set(
            "community.head-value",
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzQwNmU0NTMxOGU5YTRhNmJmZTEzMmYyMDJmZTNjZWFjMTVkMTFlYWVkYmVmMWViMDZhMzc2ZGI0MzMwOTBhOCJ9fX0="
         );
         var0.set("community.yaw", 180);
         var0.set("community.texture596", true);
         var0.save(DeathInsurance590.configFile.toFile());
      }

      try (Statement var1 = DeathInsurance590.store.db.createStatement()) {
         var1.execute("CREATE TABLE IF NOT EXISTS shared_chest592(slot INTEGER PRIMARY KEY,item BLOB NOT NULL)");
      }

      SharedChests592.Chest var12 = new SharedChests592.Chest();
      var12.communal = true;
      var12.inv = Bukkit.createInventory(var12, 36, SpecialRewards576.text("        &6&lCommunity Kiste"));
      community = var12.inv;

      try (
         Statement var2 = DeathInsurance590.store.db.createStatement();
         ResultSet var3 = var2.executeQuery("SELECT slot,item FROM shared_chest592");
      ) {
         while (var3.next()) {
            int var4 = var3.getInt(1);
            if (var4 >= 0 && var4 < 36) {
               community.setItem(var4, ItemStack.deserializeBytes(var3.getBytes(2)));
            }
         }
      }

      listener = new SharedChests592();
      Bukkit.getPluginManager().registerEvents(listener, DeathInsurance590.plugin);
      tick();
      hearts = Bukkit.getScheduler().runTaskTimer(DeathInsurance590.plugin, SharedChests592::heartTick, 12L, 12L);
   }

   static void saveCommunity() throws Exception {
      Connection var0 = DeathInsurance590.store.db;
      var0.setAutoCommit(false);

      try {
         try (Statement var1 = var0.createStatement()) {
            var1.executeUpdate("DELETE FROM shared_chest592");
         }

         try (PreparedStatement var17 = var0.prepareStatement("INSERT INTO shared_chest592(slot,item) VALUES(?,?)")) {
            for (int var2 = 0; var2 < 36; var2++) {
               ItemStack var3 = community.getItem(var2);
               if (var3 != null && !var3.getType().isAir()) {
                  var17.setInt(1, var2);
                  var17.setBytes(2, var3.serializeAsBytes());
                  var17.addBatch();
               }
            }

            var17.executeBatch();
         }

         var0.commit();
      } catch (Exception var15) {
         var0.rollback();
         throw var15;
      } finally {
         var0.setAutoCommit(true);
      }
   }

   static void save(SharedChests592.Chest var0) throws Exception {
      if (var0.communal) {
         saveCommunity();
      } else {
         DeathInsurance590.store.syncChest(var0.id, var0.inv.getContents());
      }
   }

   static void queue(SharedChests592.Chest var0) {
      if (queued.add(var0.inv)) {
         Bukkit.getScheduler().runTask(DeathInsurance590.plugin, () -> {
            queued.remove(var0.inv);
            if (DeathInsurance590.store != null && (!var0.communal || community == var0.inv) && (var0.communal || graves.get(var0.id) == var0)) {
               try {
                  save(var0);

                  for (HumanEntity var5 : var0.inv.getViewers()) {
                     if (var5 instanceof Player var6) {
                        var6.saveData();
                     }
                  }
               } catch (Exception var4) {
                  DeathInsurance590.fail("Kisteninhalt speichern", var4);

                  for (HumanEntity var3 : new ArrayList(var0.inv.getViewers())) {
                     var3.closeInventory();
                  }
               }
            }
         });
      }
   }

   static void openCommunity(Player var0) {
      if (community != null) {
         var0.openInventory(community);
         var0.playSound(var0.getLocation(), "block.chest.open", 1.0F, 1.0F);
      }
   }

   static void openGrave(Player var0, String var1) throws Exception {
      DeathStore590.Death var2 = DeathInsurance590.store.get(var1);
      if (var2 != null && var2.committed() && var2.owner().equals(var0.getUniqueId()) && var2.graveUntil() > System.currentTimeMillis()) {
         SharedChests592.Chest var3 = graves.get(var1);
         if (var3 == null) {
            var3 = new SharedChests592.Chest();
            var3.id = var1;
            var3.owner = var0.getUniqueId();
            List var4 = DeathInsurance590.store.items(var1).stream().filter(var0x -> var0x.status().equals("AVAILABLE")).toList();
            if (var4.size() > 54) {
               var0.sendMessage(SpecialRewards576.text("&cDiese Todeskiste enthält zu viele Einträge. Bitte nutze die Versicherung."));
               return;
            }

            var3.inv = Bukkit.createInventory(var3, Math.max(9, (var4.size() + 8) / 9 * 9), SpecialRewards576.text("&8Deine Todesitems"));
            int var5 = 0;

            for (DeathStore590.Entry var7 : var4) {
               var3.inv.setItem(var5++, var7.item().clone());
            }

            graves.put(var1, var3);
         }

         if (!var2.found()) {
            DeathInsurance590.store.found(var1, System.currentTimeMillis() + DeathInsurance590.duration("found-grave-seconds", 300));
            foundParticles(var0, var2);
         }

         int var8 = DeathInsurance590.store.claimXp(var1);
         if (var8 > 0) {
            var0.giveExp(var8);
            var0.saveData();
         }

         var0.openInventory(var3.inv);
      } else {
         SpecialRewards576.no(var0);
      }
   }

   static Location particlePoint(DeathStore590.Death var0) {
      Location var1 = DeathInsurance590.at(var0);
      return var1 == null ? null : var1.add(0.0, 1.15, 0.0);
   }

   static void foundParticles(Player var0, DeathStore590.Death var1) {
      Location var2 = particlePoint(var1);
      if (DeathInsurance590.loaded(var2)) {
         var2.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, var2, 32, 0.5, 0.5, 0.5, 0.02);
         var2.getWorld().spawnParticle(Particle.END_ROD, var2, 20, 0.35, 0.4, 0.35, 0.02);
      }
   }

   static void syncBeforeBuy(String var0) throws Exception {
      SharedChests592.Chest var1 = graves.get(var0);
      if (var1 != null) {
         save(var1);

         for (HumanEntity var3 : new ArrayList(var1.inv.getViewers())) {
            var3.closeInventory();
         }

         graves.remove(var0);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void click(InventoryClickEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof SharedChests592.Chest var2) {
         if (allowed(var2, var1.getWhoClicked()) && !(var1 instanceof InventoryCreativeEvent) && var1.getClick() != ClickType.MIDDLE) {
            queue(var2);
         } else {
            var1.setCancelled(true);
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof SharedChests592.Chest var2) {
         if (!allowed(var2, var1.getWhoClicked())) {
            var1.setCancelled(true);
         } else {
            queue(var2);
         }
      }
   }

   static boolean allowed(SharedChests592.Chest var0, HumanEntity var1) {
      if (var0.communal) {
         return true;
      }

      if (var1 == null) {
         return false;
      }

      try {
         DeathStore590.Death var2 = DeathInsurance590.store.get(var0.id);
         return var2 != null && var2.owner().equals(var1.getUniqueId()) && var2.graveUntil() > System.currentTimeMillis();
      } catch (Exception var3) {
         return false;
      }
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void closed(InventoryCloseEvent var1) {
      if (var1.getInventory().getHolder() instanceof SharedChests592.Chest var2) {
         try {
            save(var2);
            if (var1.getPlayer() instanceof Player var6) {
               var6.saveData();
               var6.playSound(var6.getLocation(), "block.chest.close", 1.0F, 1.0F);
            }

            if (!var2.communal && var2.inv.getViewers().size() <= 1) {
               graves.remove(var2.id);
            }
         } catch (Exception var5) {
            DeathInsurance590.fail("Kiste schließen", var5);
         }
      }
   }

   static Location location() {
      YamlConfiguration var0 = DeathInsurance590.cfg;
      World var1 = Bukkit.getWorld(var0.getString("community.world", "Lobby"));
      return var1 == null
         ? null
         : new Location(var1, var0.getDouble("community.x", -7.5), var0.getDouble("community.y", 63.5) + 0.125, var0.getDouble("community.z", 3.5));
   }

   static void tick() throws Exception {
      for (SharedChests592.Chest var1 : new ArrayList<>(graves.values())) {
         if (!allowed(var1, Bukkit.getPlayer(var1.owner))) {
            for (HumanEntity var3 : new ArrayList(var1.inv.getViewers())) {
               var3.closeInventory();
            }

            graves.remove(var1.id);
         }
      }

      Location var5 = location();
      if (DeathInsurance590.loaded(var5)) {
         if (model.isEmpty() || !model.stream().allMatch(Entity::isValid)) {
            model.forEach(Entity::remove);
            model.clear();
            String var6 = DeathInsurance590.cfg
               .getString(
                  "community.head-value",
                  "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTI2MjlmMjY4MmRjZWUzMGY1ODU1YjFlNTQyN2NjNGJlZTczZDE4YTI3NmZhZmM1MjBkNjkzYjQwY2E4MWIyMiJ9fX0="
               );
            ItemStack var7 = (ItemStack)VoteMenus552.customHead(var6, " ", List.of());
            ItemDisplay var8 = (ItemDisplay)var5.getWorld().spawn(var5, ItemDisplay.class, var1x -> {
               var1x.setPersistent(false);
               var1x.setInvulnerable(true);
               var1x.setItemStack(var7);
               var1x.setItemDisplayTransform(ItemDisplayTransform.NONE);
               Transformation var2 = var1x.getTransformation();
               var2.getScale().mul(1.2F);
               var1x.setTransformation(var2);
               var1x.setRotation((float)DeathInsurance590.cfg.getDouble("community.yaw", 180.0), 0.0F);
               var1x.getPersistentDataContainer().set(COMMUNITY, PersistentDataType.BYTE, (byte)1);
            });
            model.add(var8);
            Interaction var4 = (Interaction)var5.getWorld().spawn(var5.clone().subtract(0.0, 0.3, 0.0), Interaction.class, var0 -> {
               var0.setPersistent(false);
               var0.setInvulnerable(true);
               var0.setInteractionHeight(0.84F);
               var0.setInteractionWidth(0.84F);
               var0.setResponsive(true);
               var0.getPersistentDataContainer().set(COMMUNITY, PersistentDataType.BYTE, (byte)1);
            });
            model.add(var4);
         }
      }
   }

   static void lowerHolo(String var0, TextDisplay var1) {
      if (var0.equalsIgnoreCase("Community_Chest_name")) {
         var1.teleport(var1.getLocation().subtract(0.0, 0.1875, 0.0));
      }
   }

   static Location heartPoint(Location var0, double var1) {
      return var0.clone().add(Math.cos(var1) * 0.55, 0.12 + Math.sin(var1 * 2.0) * 0.05, Math.sin(var1) * 0.55);
   }

   static void heartTick() {
      Location var0 = location();
      if (DeathInsurance590.loaded(var0) && !model.isEmpty()) {
         angle = (angle + 0.35) % (Math.PI * 2);
         if (!var0.getWorld().getPlayers().stream().noneMatch(var1 -> var1.getLocation().distanceSquared(var0) < 1024.0)) {
            for (double var4 : new double[]{0.0}) {
               var0.getWorld().spawnParticle(Particle.HEART, heartPoint(var0, angle + var4), 1, 0.0, 0.0, 0.0, 0.0);
            }
         }
      }
   }

   static boolean target(Entity var0) {
      return var0.getPersistentDataContainer().has(COMMUNITY, PersistentDataType.BYTE);
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void use(PlayerInteractEntityEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND && target(var1.getRightClicked())) {
         var1.setCancelled(true);
         openCommunity(var1.getPlayer());
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void hit(EntityDamageEvent var1) {
      if (target(var1.getEntity())) {
         var1.setCancelled(true);
         if (var1 instanceof EntityDamageByEntityEvent var2 && var2.getDamager() instanceof Player var3) {
            openCommunity(var3);
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void block(PlayerInteractEvent var1) {
      if (var1.getClickedBlock() != null
         && var1.getHand() == EquipmentSlot.HAND
         && (var1.getAction() == Action.LEFT_CLICK_BLOCK || var1.getAction() == Action.RIGHT_CLICK_BLOCK)) {
         Location var2 = location();
         if (var2 != null
            && var2.getWorld().equals(var1.getClickedBlock().getWorld())
            && var2.distanceSquared(var1.getClickedBlock().getLocation().add(0.5, 0.5, 0.5)) < 0.8) {
            var1.setCancelled(true);
            openCommunity(var1.getPlayer());
         }
      }
   }

   static void close() {
      if (hearts != null) {
         hearts.cancel();
      }

      hearts = null;
      angle = 0.0;
      if (listener != null) {
         for (SharedChests592.Chest var1 : new ArrayList<>(graves.values())) {
            for (HumanEntity var3 : new ArrayList(var1.inv.getViewers())) {
               var3.closeInventory();
            }
         }

         if (community != null) {
            for (HumanEntity var6 : new ArrayList(community.getViewers())) {
               var6.closeInventory();
            }
         }

         try {
            if (community != null) {
               saveCommunity();
            }
         } catch (Exception var4) {
            DeathInsurance590.fail("Community-Kiste speichern", var4);
         }

         HandlerList.unregisterAll(listener);
      }

      model.forEach(Entity::remove);
      model.clear();
      graves.clear();
      queued.clear();
      community = null;
      listener = null;
   }

   static class Chest implements InventoryHolder {
      Inventory inv;
      String id;
      UUID owner;
      boolean communal;

      public Inventory getInventory() {
         return this.inv;
      }
   }
}
