package de.maxzwo.tpodcore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.TileState;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Item;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.entity.ItemDisplay.ItemDisplayTransform;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class Showcases582 implements Listener {
   static JavaPlugin plugin;
   static Showcases582 listener;
   static Path file;
   static boolean ready;
   static final NamespacedKey HITBOX = new NamespacedKey("tpodcore", "showcase_hitbox");
   static final NamespacedKey STATUE = new NamespacedKey("tpodcore", "kupernicus_name");
   static final Map<String, Showcases582.Case> cases = new LinkedHashMap<>();
   static final Map<String, List<Entity>> models = new HashMap<>();
   static final Map<Location, TextDisplay> statues = new HashMap<>();
   static final Set<String> validating = new HashSet<>();
   static final Map<String, Long> interactions = new HashMap<>();

   static void install(JavaPlugin var0) throws Exception {
      plugin = var0;
      file = var0.getDataFolder().toPath().resolve("showcases.yml");
      YamlConfiguration var1 = new YamlConfiguration();
      if (Files.exists(file)) {
         var1.load(file.toFile());
      }

      ConfigurationSection var2 = var1.getConfigurationSection("cases");
      if (var2 != null) {
         for (String var4 : var2.getKeys(false)) {
            ConfigurationSection var5 = var2.getConfigurationSection(var4);
            Showcases582.Case var6 = new Showcases582.Case();
            var6.world = UUID.fromString(var5.getString("world"));
            var6.owner = UUID.fromString(var5.getString("owner"));
            var6.x = var5.getInt("x");
            var6.y = var5.getInt("y");
            var6.z = var5.getInt("z");
            var6.yaw = (float)var5.getDouble("yaw");
            var6.description = var5.getString("description", "");
            var6.label = var5.getBoolean("label", true);
            var6.virtual = var5.getBoolean("virtual", false);
            var6.item = var5.getItemStack("item");
            cases.put(var6.key(), var6);
         }
      }

      ready = true;
      listener = new Showcases582();
      Bukkit.getPluginManager().registerEvents(listener, var0);

      for (Showcases582.Case var15 : cases.values()) {
         spawn(var15);
      }

      for (World var16 : Bukkit.getWorlds()) {
         for (Chunk var8 : var16.getLoadedChunks()) {
            for (BlockState var12 : var8.getTileEntities()) {
               statue(var12);
            }
         }
      }
   }

   static void save() throws Exception {
      if (!ready) {
         throw new IllegalStateException("Vitrinen nicht geladen");
      }

      YamlConfiguration var0 = new YamlConfiguration();

      for (Showcases582.Case var2 : cases.values()) {
         String var3 = "cases." + var2.key() + ".";
         var0.set(var3 + "world", var2.world.toString());
         var0.set(var3 + "owner", var2.owner.toString());
         var0.set(var3 + "x", var2.x);
         var0.set(var3 + "y", var2.y);
         var0.set(var3 + "z", var2.z);
         var0.set(var3 + "yaw", var2.yaw);
         var0.set(var3 + "description", var2.description);
         var0.set(var3 + "label", var2.label);
         var0.set(var3 + "virtual", var2.virtual);
         var0.set(var3 + "item", var2.item);
      }

      LuxuryAccounts582.atomic(var0, file);
   }

   static String key(Block var0) {
      return var0.getWorld().getUID() + ":" + var0.getX() + ":" + var0.getY() + ":" + var0.getZ();
   }

   static Showcases582.Case find(Block var0) {
      Showcases582.Case var1 = cases.get(key(var0));
      return var1 != null ? var1 : cases.get(key(var0.getRelative(BlockFace.DOWN)));
   }

   static boolean allowed(Player var0, Showcases582.Case var1) {
      return var1.owner.equals(var0.getUniqueId()) || SpecialSystems573.catalogPermission(var0, "");
   }

   static void place(Player var0, Block var1, Block var2) throws Exception {
      if (!SpecialRewards576.plotWorld(var1.getWorld()) && !Features607.admin(var0)) {
         if (SpecialRewards576.farmWorld(var0.getWorld())) {
            SpecialRewards576.msg(var0, "&cDu kannst Vitrinen nur in den Grundstückswelten setzen!");
            SpecialRewards576.no(var0);
         }
      } else if (find(var1) == null
         && ready
         && var1.getType().isAir()
         && var1.getRelative(BlockFace.UP).getType().isAir()
         && var1.getY() + 1 < var1.getWorld().getMaxHeight()) {
         ItemStack var3 = var0.getInventory().getItemInMainHand().clone();
         if (LuxurySystems582.id(var3).equals("display_case")) {
            Block var4 = var1.getRelative(BlockFace.UP);
            BlockState var5 = var1.getState();
            BlockState var6 = var4.getState();
            if (ExpertSystems580.mayPlace(var0, var1, Material.BARRIER, var3, var2)) {
               if (!ExpertSystems580.mayPlace(var0, var4, Material.BARRIER, var3, var1)) {
                  var5.update(true, false);
               } else {
                  var5.update(true, false);
                  var6.update(true, false);
                  Showcases582.Case var7 = new Showcases582.Case();
                  var7.world = var1.getWorld().getUID();
                  var7.owner = var0.getUniqueId();
                  var7.x = var1.getX();
                  var7.y = var1.getY();
                  var7.z = var1.getZ();
                  var7.yaw = var0.getLocation().getYaw() + 180.0F;
                  cases.put(var7.key(), var7);

                  try {
                     save();
                     SpecialRewards576.consume(var0);
                     var0.saveData();
                     spawn(var7);
                     var0.playSound(var1.getLocation(), "block.glass.place", 1.0F, 1.0F);
                  } catch (Exception var9) {
                     cases.remove(var7.key());
                     var5.update(true, false);
                     var6.update(true, false);
                     var0.getInventory().setItemInMainHand(var3);
                     var0.saveData();
                     despawn(var7);
                     save();
                     throw var9;
                  }
               }
            }
         }
      }
   }

   static void spawn(Showcases582.Case var0) throws Exception {
      Location var1 = var0.at();
      if (var1 != null && var1.getWorld().isChunkLoaded(var0.x >> 4, var0.z >> 4) && !models.containsKey(var0.key())) {
         if (!var0.virtual) {
            for (Block var3 : List.of(var1.getBlock(), var1.getBlock().getRelative(BlockFace.UP))) {
               if (var3.getType() == Material.BARRIER) {
                  var3.setType(Material.AIR, false);
               }
            }

            var0.virtual = true;
            save();
         }

         ArrayList var6 = new ArrayList();
         ItemDisplay var7 = (ItemDisplay)var1.getWorld().spawn(var1.clone().add(0.5, 0.5, 0.5), ItemDisplay.class, var1x -> {
            var1x.setPersistent(false);
            var1x.setInvulnerable(true);

            try {
               var1x.setItemStack(LuxuryItems582.create("display_case"));
            } catch (Exception var3x) {
               throw new IllegalStateException(var3x);
            }

            var1x.setItemDisplayTransform(ItemDisplayTransform.NONE);
            var1x.setRotation(var0.yaw, 0.0F);
         });
         var6.add(var7);
         Interaction var4 = (Interaction)var1.getWorld().spawn(var1.clone().add(0.5, 0.0, 0.5), Interaction.class, var1x -> {
            var1x.setPersistent(false);
            var1x.setResponsive(true);
            var1x.setInteractionWidth(1.0F);
            var1x.setInteractionHeight(2.0F);
            var1x.getPersistentDataContainer().set(HITBOX, PersistentDataType.STRING, var0.key());
         });
         var6.add(var4);
         if (var0.item != null) {
            ItemDisplay var5 = (ItemDisplay)var1.getWorld().spawn(var1.clone().add(0.5, 1.35, 0.5), ItemDisplay.class, var1x -> {
               var1x.setPersistent(false);
               var1x.setInvulnerable(true);
               var1x.setItemStack(var0.item);
               var1x.setItemDisplayTransform(ItemDisplayTransform.FIXED);
               var1x.setBillboard(Billboard.CENTER);
               var1x.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(0.55F), new Quaternionf()));
            });
            var6.add(var5);
         }

         if (var0.label) {
            TextDisplay var8 = (TextDisplay)var1.getWorld()
               .spawn(
                  var1.clone().add(0.5, 2.825, 0.5),
                  TextDisplay.class,
                  var1x -> {
                     var1x.setPersistent(false);
                     var1x.setInvulnerable(true);
                     var1x.text(
                        var0.item == null
                           ? SpecialRewards576.text("&fVitrine")
                           : (
                              var0.item.getItemMeta().displayName() != null
                                 ? var0.item.getItemMeta().displayName()
                                 : SpecialRewards576.text("&f" + GermanItems563.name(var0.item))
                           )
                     );
                     var1x.setBillboard(Billboard.CENTER);
                     var1x.setDefaultBackground(false);
                     UiPolish628.transparent(var1x);
                     var1x.setShadowed(true);
                  }
               );
            var6.add(var8);
         }

         models.put(var0.key(), var6);
      }
   }

   static Showcases582.Case from(Entity var0) {
      String var1 = (String)var0.getPersistentDataContainer().get(HITBOX, PersistentDataType.STRING);
      return var1 == null ? null : cases.get(var1);
   }

   static void interact(Player var0, Showcases582.Case var1, boolean var2) throws Exception {
      if (cases.get(var1.key()) == var1) {
         String var3 = var0.getUniqueId() + ":" + var1.key() + ":" + var2;
         long var4 = System.currentTimeMillis();
         if (var4 - interactions.getOrDefault(var3, 0L) >= 150L) {
            interactions.put(var3, var4);
            if (interactions.size() > 512) {
               interactions.entrySet().removeIf(var2x -> var4 - var2x.getValue() > 1000L);
            }

            if (var2) {
               if (var0.isSneaking() && allowed(var0, var1)) {
                  ItemStack var6 = var0.getInventory().getItemInMainHand();
                  setItem(var0, var1, var6 != null && !var6.getType().isAir() ? var0.getInventory().getHeldItemSlot() : -1);
               }
            } else {
               if (var0.isSneaking() && allowed(var0, var1)) {
                  VitrineDialog582.open(var0, var1);
               } else if (var1.item != null) {
                  CaseView586.open(var0, var1);
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void entityUse(PlayerInteractEntityEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND) {
         Showcases582.Case var2 = from(var1.getRightClicked());
         if (var2 != null) {
            var1.setCancelled(true);
            SpecialRewards576.later(() -> interact(var1.getPlayer(), var2, false));
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void entityHit(EntityDamageByEntityEvent var1) {
      Showcases582.Case var2 = from(var1.getEntity());
      if (var2 != null) {
         var1.setCancelled(true);
         if (var1.getDamager() instanceof Player var3) {
            SpecialRewards576.later(() -> interact(var3, var2, true));
         }
      }
   }

   static void despawn(Showcases582.Case var0) {
      List var1 = models.remove(var0.key());
      if (var1 != null) {
         var1.forEach(Entity::remove);
      }
   }

   static void refresh(Showcases582.Case var0) throws Exception {
      despawn(var0);
      spawn(var0);
   }

   static void menu(Player var0, Showcases582.Case var1, boolean var2) throws Exception {
      Showcases582.Menu var3 = new Showcases582.Menu();
      var3.box = var1;
      var3.editor = null;
      var3.confirm = var2;
      var3.inv = Bukkit.createInventory(
         var3,
         InventoryType.HOPPER,
         SpecialRewards576.text(var2 ? "     &8Vitrine aufheben?" : (var3.editor == null ? "       &8Vitrine ansehen" : "     &8Vitrine bearbeiten"))
      );
      if (var2) {
         var3.inv.setItem(0, (ItemStack)VoteMenus552.icon(false, "&cAbbrechen", List.of()));
         var3.inv.setItem(2, LuxuryItems582.create("display_case"));
         var3.inv.setItem(4, (ItemStack)VoteMenus552.icon(true, "&aAufheben", List.of("&8► &fDas ausgestellte Item wird zurückgegeben.")));
      } else {
         var3.inv.setItem(0, BeginnerItems577.named("SPRUCE_DOOR", "&cSchließen"));
         if (var1.item != null) {
            var3.inv.setItem(2, var1.item);
         }

         if (var3.editor != null) {
            var3.inv
               .setItem(
                  4,
                  BeginnerItems577.named(
                     "COMPARATOR",
                     "&eEinstellungen",
                     "&8► &fKlicke ein Item in deinem Inventar,",
                     "  &fum es in der Vitrine auszustellen.",
                     "&8► &fKlicke hier für Text und Abbau."
                  )
               );
         }
      }

      var0.openInventory(var3.inv);
   }

   static void setItem(Player var0, Showcases582.Case var1, int var2) throws Exception {
      if (allowed(var0, var1) && cases.containsKey(var1.key())) {
         ItemStack var3 = var2 < 0 ? null : var0.getInventory().getItem(var2);
         if (var3 != null || var1.item != null) {
            if (var3 != null && var3.getType().isAir()) {
               var3 = null;
            }

            ItemStack var4 = var1.item == null ? null : var1.item.clone();
            if (var4 != null && !Crates555.room(var0, List.of(var4))) {
               SpecialRewards576.no(var0);
            } else {
               ItemStack var5 = var3 == null ? null : var3.clone();
               var1.item = var5 == null ? null : var5.asOne();

               try {
                  save();
               } catch (Exception var7) {
                  var1.item = var4;
                  throw var7;
               }

               if (var3 != null) {
                  if (var3.getAmount() == 1) {
                     var0.getInventory().setItem(var2, null);
                  } else {
                     var3.setAmount(var3.getAmount() - 1);
                  }
               }

               if (var4 != null) {
                  var0.getInventory().addItem(new ItemStack[]{var4});
               }

               var0.saveData();
               refresh(var1);
               var0.playSound(var0.getLocation(), var3 == null ? "block.item_frame.remove_item" : "block.item_frame.add_item", 1.0F, 1.0F);
            }
         }
      }
   }

   static void remove(Player var0, Showcases582.Case var1) throws Exception {
      if (allowed(var0, var1) && cases.get(var1.key()) == var1) {
         Location var2 = var1.at();
         if (var2 != null) {
            ArrayList var3 = new ArrayList();
            var3.add(LuxuryItems582.create("display_case"));
            if (var1.item != null) {
               var3.add(var1.item.clone());
            }

            if (!Crates555.room(var0, var3)) {
               SpecialRewards576.no(var0);
            } else {
               validating.add(var1.key());

               try {
                  if (!ExpertSystems580.mayRemove(var0, var2.getBlock()) || !ExpertSystems580.mayRemove(var0, var2.getBlock().getRelative(BlockFace.UP))) {
                     SpecialRewards576.no(var0);
                     return;
                  }
               } finally {
                  validating.remove(var1.key());
               }

               cases.remove(var1.key());

               try {
                  save();
               } catch (Exception var7) {
                  cases.put(var1.key(), var1);
                  throw var7;
               }

               despawn(var1);
               var0.getInventory().addItem(var3.toArray(ItemStack[]::new));
               var0.saveData();
               var0.closeInventory();
               var0.playSound(var0.getLocation(), "entity.item.pickup", 1.0F, 1.0F);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void use(PlayerInteractEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND && var1.getClickedBlock() != null) {
         Player var2 = var1.getPlayer();
         if (var1.getAction() == Action.RIGHT_CLICK_BLOCK && LuxurySystems582.id(var2.getInventory().getItemInMainHand()).equals("display_case")) {
            var1.setCancelled(true);
            SpecialRewards576.later(() -> place(var2, var1.getClickedBlock().getRelative(var1.getBlockFace()), var1.getClickedBlock()));
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void protectSpace(BlockPlaceEvent var1) {
      if (!ExpertSystems580.validatingPlace && find(var1.getBlockPlaced()) != null) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void breakBlock(BlockBreakEvent var1) {
      Showcases582.Case var2 = find(var1.getBlock());
      if (var2 != null && !validating.contains(var2.key())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void click(InventoryClickEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof Showcases582.Menu var2 && var1.getWhoClicked() instanceof Player var3) {
         var1.setCancelled(true);
         if (cases.get(var2.box.key()) == var2.box) {
            int var7 = var1.getRawSlot();
            if (var7 == 0) {
               SpecialRewards576.later(() -> var3.closeInventory());
            } else if (var2.editor != null && var2.editor.equals(var3.getUniqueId()) && allowed(var3, var2.box)) {
               if (var2.confirm) {
                  if (var7 == 4) {
                     SpecialRewards576.later(() -> remove(var3, var2.box));
                  }
               } else if (var7 == 4) {
                  SpecialRewards576.later(() -> VitrineDialog582.open(var3, var2.box));
               } else if (var7 == 2) {
                  SpecialRewards576.later(() -> {
                     setItem(var3, var2.box, -1);
                     menu(var3, var2.box, false);
                  });
               } else {
                  if (var1.getClickedInventory() == var3.getInventory()
                     && var1.getSlot() >= 0
                     && var1.getSlot() < 36
                     && var1.getCurrentItem() != null
                     && (var1.getClick() == ClickType.LEFT || var1.getClick() == ClickType.RIGHT || var1.getClick() == ClickType.SHIFT_LEFT)) {
                     int var5 = var1.getSlot();
                     SpecialRewards576.later(() -> {
                        if (var3.getOpenInventory().getTopInventory() == var2.inv) {
                           setItem(var3, var2.box, var5);
                           menu(var3, var2.box, false);
                        }
                     });
                  }
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof Showcases582.Menu) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void explode(EntityExplodeEvent var1) {
      var1.blockList().removeIf(var0 -> find(var0) != null);
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void explode(BlockExplodeEvent var1) {
      var1.blockList().removeIf(var0 -> find(var0) != null);
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void piston(BlockPistonExtendEvent var1) {
      if (var1.getBlocks().stream().anyMatch(var0 -> find(var0) != null)) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void piston(BlockPistonRetractEvent var1) {
      if (var1.getBlocks().stream().anyMatch(var0 -> find(var0) != null)) {
         var1.setCancelled(true);
      }
   }

   static void statue(BlockState var0) {
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void statuePlace(BlockPlaceEvent var1) {
      if (LuxurySystems582.id(var1.getItemInHand()).equals("kupernicus")) {
         SpecialRewards576.later(() -> {
            if (!var1.isCancelled() && var1.getBlockPlaced().getState() instanceof TileState var1x) {
               var1x.getPersistentDataContainer().set(STATUE, PersistentDataType.STRING, BeginnerItems577.gradient("Kupernicus", 14196859, 8145446));
               var1x.update(true, false);
               statue(var1x);
            }
         });
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void statueDrop(BlockDropItemEvent var1) {
      if (var1.getBlockState() instanceof TileState var2 && var2.getPersistentDataContainer().has(STATUE, PersistentDataType.STRING)) {
         for (Item var4 : var1.getItems()) {
            if (var4.getItemStack().getType().name().contains("COPPER_GOLEM_STATUE")) {
               try {
                  ItemStack var5 = LuxuryItems582.create("kupernicus");
                  var5.setType(var4.getItemStack().getType());
                  var4.setItemStack(var5);
               } catch (Exception var6) {
                  plugin.getLogger().warning(var6.toString());
               }
            }
         }

         TextDisplay var8 = statues.remove(var1.getBlock().getLocation());
         if (var8 != null) {
            var8.remove();
         }
      }
   }

   @EventHandler
   public void load(ChunkLoadEvent var1) {
      for (Showcases582.Case var3 : cases.values()) {
         if (var3.world.equals(var1.getWorld().getUID()) && var3.x >> 4 == var1.getChunk().getX() && var3.z >> 4 == var1.getChunk().getZ()) {
            try {
               spawn(var3);
            } catch (Exception var6) {
               plugin.getLogger().warning(var6.toString());
            }
         }
      }

      for (BlockState var5 : var1.getChunk().getTileEntities()) {
         statue(var5);
      }
   }

   @EventHandler
   public void unload(ChunkUnloadEvent var1) {
      for (Showcases582.Case var3 : cases.values()) {
         if (var3.world.equals(var1.getWorld().getUID()) && var3.x >> 4 == var1.getChunk().getX() && var3.z >> 4 == var1.getChunk().getZ()) {
            despawn(var3);
         }
      }

      for (Location var5 : new ArrayList<>(statues.keySet())) {
         if (var5.getWorld().equals(var1.getWorld()) && var5.getBlockX() >> 4 == var1.getChunk().getX() && var5.getBlockZ() >> 4 == var1.getChunk().getZ()) {
            statues.remove(var5).remove();
         }
      }
   }

   static void close() {
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      for (Showcases582.Case var1 : cases.values()) {
         despawn(var1);
      }

      cases.clear();
      statues.values().forEach(Entity::remove);
      statues.clear();
      validating.clear();
      interactions.clear();
      ready = false;
      plugin = null;
   }

   static class Case {
      UUID world;
      UUID owner;
      int x;
      int y;
      int z;
      float yaw;
      String description = "";
      boolean label = true;
      boolean virtual = true;
      ItemStack item;

      String key() {
         return this.world + ":" + this.x + ":" + this.y + ":" + this.z;
      }

      Location at() {
         World var1 = Bukkit.getWorld(this.world);
         return var1 == null ? null : new Location(var1, this.x, this.y, this.z, this.yaw, 0.0F);
      }
   }

   static class Menu implements InventoryHolder {
      Inventory inv;
      Showcases582.Case box;
      UUID editor;
      boolean confirm;

      public Inventory getInventory() {
         return this.inv;
      }
   }
}
