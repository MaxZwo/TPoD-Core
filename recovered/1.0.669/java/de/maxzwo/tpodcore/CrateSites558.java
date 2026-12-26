package de.maxzwo.tpodcore;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.ShulkerBox;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.entity.ItemDisplay.ItemDisplayTransform;
import org.bukkit.entity.TextDisplay.TextAlignment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class CrateSites558 implements Listener {
   static final NamespacedKey TAG = NamespacedKey.fromString("tpodcore:crate-site");
   static final Map<String, CrateSites558.Site> spawned = new LinkedHashMap<>();
   static final Map<UUID, Location> targets = new HashMap<>();
   static final Map<UUID, Integer> lastClick = new HashMap<>();
   static final Map<UUID, Map<String, TextDisplay>> labels = new HashMap<>();
   static YamlConfiguration cfg;
   static Path file;
   static BukkitTask refresh;
   static BukkitTask pulse;
   static int pulseTick;
   static final Map<String, Transformation> shapes = new HashMap<>();

   static String kind(Entity var0) {
      return (String)var0.getPersistentDataContainer().get(TAG, PersistentDataType.STRING);
   }

   static float width(String var0) {
      return switch (var0) {
         case "Beginner" -> 1.35F;
         case "Expert" -> 1.85F;
         case "Luxus" -> 2.0F;
         case "Plot" -> 2.5F;
         default -> 2.5F;
      };
   }

   static JsonObject models() throws Exception {
      try (InputStream var0 = CrateSites558.class.getResourceAsStream("/crate558-models.json")) {
         return JsonParser.parseReader(new InputStreamReader(var0)).getAsJsonObject();
      }
   }

   static void install() throws Exception {
      file = Crates555.plugin.getDataFolder().toPath().resolve("crate-locations.yml");
      if (!Files.exists(file)) {
         Path var0 = file.getParent().getParent().resolve("PhoenixCrates/locations.yml");
         if (Files.exists(var0)) {
            cfg = new YamlConfiguration();
            cfg.set("locations", YamlConfiguration.loadConfiguration(var0.toFile()).getConfigurationSection("locations"));
         } else {
            cfg = YamlConfiguration.loadConfiguration(new InputStreamReader(Crates555.plugin.getResource("crate-locations.yml"), StandardCharsets.UTF_8));
         }

         cfg.set("raise.Plot", 1.0);
         cfg.set("raise.Prestige", 1.0);
      } else {
         cfg = YamlConfiguration.loadConfiguration(file.toFile());
      }

      if (!cfg.getBoolean("layout561", false)) {
         for (String var3 : Crates555.TYPES) {
            if (!cfg.contains("width." + var3)) {
               cfg.set("width." + var3, width(var3));
            }
         }

         cfg.set("layout561", true);
      }

      if (!cfg.getBoolean("layout562", false)) {
         if (Math.abs(cfg.getDouble("width.Beginner", 1.4734375) - 1.4734375) < 0.001) {
            cfg.set("width.Beginner", 1.35);
         }

         if (Math.abs(cfg.getDouble("width.Expert", 1.8) - 1.8) < 0.001) {
            cfg.set("width.Expert", 1.85);
         }

         cfg.set("width.Prestige", cfg.getDouble("width.Plot", 2.5));
         cfg.set("match-plot-size.Prestige", true);
         cfg.set("hologram-gap.Prestige", 0.12);
         cfg.set("layout562", true);
      }

      if (!cfg.getBoolean("layout563", false)) {
         cfg.set("depth-scale.Plot", 0.9);
         cfg.set("depth-scale.Prestige", 0.9);
         cfg.set("back-offset.Plot", 0.2);
         cfg.set("back-offset.Prestige", 0.2);
         cfg.set("layout563", true);
      }

      if (!cfg.getBoolean("layout564", false)) {
         cfg.set("prestige-size-multiplier", 1.35);
         cfg.set("back-offset.Plot", cfg.getDouble("back-offset.Plot", 0.2) + 0.5);
         cfg.set("back-offset.Prestige", cfg.getDouble("back-offset.Prestige", 0.2) + 0.5);
         cfg.set("layout564", true);
      }

      if (!cfg.getBoolean("layout565", false)) {
         cfg.set("match-prestige-width.Plot", true);
         cfg.set("back-offset.Plot", cfg.getDouble("back-offset.Plot", 0.7) - 0.1875);
         cfg.set("back-offset.Prestige", cfg.getDouble("back-offset.Prestige", 0.7) - 0.1875);
         cfg.set("layout565", true);
      }

      if (!cfg.getBoolean("layout566", false)) {
         if (Math.abs(cfg.getDouble("width.Luxus", 2.15) - 2.15) < 0.001) {
            cfg.set("width.Luxus", 2.0);
         }

         cfg.set("layout566", true);
      }

      cfg.save(file.toFile());
      Bukkit.getPluginManager().registerEvents(new CrateSites558(), Crates555.plugin);
      spawn();
      refresh = Bukkit.getScheduler().runTaskTimer(Crates555.plugin, CrateSites558::refreshLabels, 1L, 20L);
      pulse = Bukkit.getScheduler().runTaskTimer(Crates555.plugin, CrateSites558::breathe, 2L, 2L);
   }

   static void spawn() throws Exception {
      JsonObject var0 = models();

      for (String var4 : Crates555.TYPES) {
         List var5 = cfg.getStringList("locations." + var4);

         for (int var6 = 0; var6 < var5.size(); var6++) {
            String var7 = var4 + ":" + var6;
            if (!spawned.containsKey(var7)) {
               String[] var8 = ((String)var5.get(var6)).split(";");
               if (var8.length >= 4) {
                  World var9 = Bukkit.getWorld(var8[0]);
                  if (var9 != null) {
                     double var10 = Double.parseDouble(var8[1]);
                     double var12 = Double.parseDouble(var8[2]);
                     double var14 = Double.parseDouble(var8[3]);
                     Block var16 = var9.getBlockAt((int)Math.floor(var10), (int)Math.floor(var12), (int)Math.floor(var14));
                     if (var16.getState() instanceof ShulkerBox var17 && var17.getInventory().isEmpty()) {
                        cfg.set("replaced-blocks." + var7, var16.getBlockData().getAsString());
                        cfg.save(file.toFile());
                        var16.setType(Material.AIR, false);
                     }

                     Location var29 = new Location(
                        var9, var10 + 0.5, var12 + cfg.getDouble("raise." + var4, !var4.equals("Plot") && !var4.equals("Prestige") ? 0.0 : 1.0), var14 + 0.5
                     );
                     var9.addPluginChunkTicket(var29.getBlockX() >> 4, var29.getBlockZ() >> 4, Crates555.plugin);
                     JsonObject var30 = var0.getAsJsonObject(var4.toLowerCase(Locale.ROOT));
                     float var19 = (float)cfg.getDouble("width." + var4, width(var4));
                     float var20 = var19 / var30.get("width").getAsFloat();
                     float var21 = var20 * var30.get("height").getAsFloat();
                     if (var4.equals("Prestige") && cfg.getBoolean("match-plot-size.Prestige", true)) {
                        JsonObject var22 = var0.getAsJsonObject("plot");
                        float var23 = (float)cfg.getDouble("width.Plot", 2.5);
                        float var24 = var23 / var22.get("width").getAsFloat() * var22.get("height").getAsFloat();
                        float var31 = Math.min(var23 / var30.get("width").getAsFloat(), var24 / var30.get("height").getAsFloat());
                        var20 = var31 * (float)cfg.getDouble("prestige-size-multiplier", 1.35);
                        var21 = var20 * var30.get("height").getAsFloat();
                        var19 = var20 * var30.get("width").getAsFloat();
                     }

                     if (var4.equals("Plot") && cfg.getBoolean("match-prestige-width.Plot", true)) {
                        JsonObject var32 = var0.getAsJsonObject("prestige");
                        float var34 = (float)cfg.getDouble("width.Plot", 2.5);
                        float var36 = var34 / var30.get("width").getAsFloat() * var30.get("height").getAsFloat();
                        float var25 = cfg.getBoolean("match-plot-size.Prestige", true)
                           ? Math.min(var34 / var32.get("width").getAsFloat(), var36 / var32.get("height").getAsFloat())
                              * (float)cfg.getDouble("prestige-size-multiplier", 1.35)
                           : (float)cfg.getDouble("width.Prestige", width("Prestige")) / var32.get("width").getAsFloat();
                        var19 = var25 * var32.get("width").getAsFloat();
                        var20 = var19 / var30.get("width").getAsFloat();
                        var21 = var20 * var30.get("height").getAsFloat();
                     }

                     float var33 = var20 * (float)Math.max(0.5, Math.min(1.5, cfg.getDouble("depth-scale." + var4, 1.0)));
                     float var35 = var19;
                     float var37 = var21;
                     float var38 = 0.0F;

                     try {
                        if (var8.length > 4) {
                           BlockFace var26 = BlockFace.valueOf(var8[4]);
                           var38 = (float)Math.atan2(-var26.getModX(), -var26.getModZ());
                           var29.subtract(
                              var26.getModX() * cfg.getDouble("back-offset." + var4, 0.0), 0.0, var26.getModZ() * cfg.getDouble("back-offset." + var4, 0.0)
                           );
                        }
                     } catch (IllegalArgumentException var28) {
                     }

                     ItemDisplay var39 = (ItemDisplay)var9.spawn(var29, ItemDisplay.class, var1 -> {
                        var1.setPersistent(false);
                        var1.setInvulnerable(true);
                        var1.getPersistentDataContainer().set(TAG, PersistentDataType.STRING, var4);
                        var1.setItemDisplayTransform(ItemDisplayTransform.NONE);
                        var1.setViewRange(1.0F);
                     });
                     var39.setInterpolationDuration(4);
                     var39.setItemStack(worldItem(var4, "closed"));
                     var39.setTransformation(
                        new Transformation(new Vector3f(), new Quaternionf().rotateY(var38), new Vector3f(var20, var20, var33), new Quaternionf())
                     );
                     shapes.put(var7, var39.getTransformation());
                     Interaction var27 = (Interaction)var9.spawn(var29, Interaction.class, var3 -> {
                        var3.setPersistent(false);
                        var3.setInvulnerable(true);
                        var3.setResponsive(true);
                        var3.setInteractionWidth(var35);
                        var3.setInteractionHeight(var37);
                        var3.getPersistentDataContainer().set(TAG, PersistentDataType.STRING, var4);
                     });
                     spawned.put(var7, new CrateSites558.Site(var4, var29, var39, var27, var21));
                  }
               }
            }
         }
      }
   }

   static void breathe() {
      pulseTick += 2;

      for (Entry var1 : spawned.entrySet()) {
         CrateSites558.Site var2 = (CrateSites558.Site)var1.getValue();
         Transformation var3 = shapes.get(var1.getKey());
         if (var3 != null && var2.display.isValid()) {
            float var4 = 1.0F + 0.012F * (float)Math.sin(pulseTick * Math.PI * 2.0 / 100.0);
            Vector3f var5 = new Vector3f(var3.getScale());
            var5.x *= var4;
            var5.z *= var4;
            var2.display.setInterpolationDelay(0);
            var2.display
               .setTransformation(
                  new Transformation(
                     new Vector3f(var3.getTranslation()), new Quaternionf(var3.getLeftRotation()), var5, new Quaternionf(var3.getRightRotation())
                  )
               );
         }
      }
   }

   static Location labelPosition(CrateSites558.Site var0) {
      CrateSites558.Site var1 = var0;
      if (var0.id.equals("Beginner") || var0.id.equals("Expert") || var0.id.equals("Prestige")) {
         String var2 = var0.id.equals("Prestige") ? "Plot" : "Luxus";
         double var3 = Double.MAX_VALUE;

         for (CrateSites558.Site var6 : spawned.values()) {
            if (var6.id.equals(var2) && var6.loc.getWorld() == var0.loc.getWorld()) {
               double var7 = var6.loc.distanceSquared(var0.loc);
               if (var7 < var3) {
                  var1 = var6;
                  var3 = var7;
               }
            }
         }
      }

      Location var9 = var0.loc.clone();
      var9.setY(var1.loc.getY() + var1.height + cfg.getDouble("hologram-gap." + var1.id, 0.3));
      return var9;
   }

   static ItemStack worldItem(String var0, String var1) throws Exception {
      ItemStack var2 = Crates555.item("PAPER", " ", List.of());
      ItemMeta var3 = var2.getItemMeta();
      var3.setItemModel(NamespacedKey.minecraft("tpod/crate/" + var0.toLowerCase(Locale.ROOT) + "_" + var1));
      var3.setHideTooltip(true);
      var2.setItemMeta(var3);
      return var2;
   }

   static Location takeOrigin(UUID var0) {
      return targets.remove(var0);
   }

   static void hide(Player var0, Location var1) {
      for (CrateSites558.Site var3 : spawned.values()) {
         if (var3.loc.getWorld() == var1.getWorld() && var3.loc.distanceSquared(var1) < 0.01) {
            var0.hideEntity(Crates555.plugin, var3.display);
         }
      }
   }

   static void restore(Player var0) {
      for (CrateSites558.Site var2 : spawned.values()) {
         var0.showEntity(Crates555.plugin, var2.display);
      }
   }

   static void refreshLabels() {
      try {
         for (UUID var1 : new ArrayList<>(labels.keySet())) {
            if (Bukkit.getPlayer(var1) == null) {
               for (TextDisplay var3 : labels.remove(var1).values()) {
                  var3.remove();
               }
            }
         }

         for (Player var11 : Bukkit.getOnlinePlayers()) {
            Map var12 = labels.computeIfAbsent(var11.getUniqueId(), var0 -> new HashMap<>());

            for (Entry var4 : spawned.entrySet()) {
               CrateSites558.Site var5 = (CrateSites558.Site)var4.getValue();
               String var6 = (String)var4.getKey();
               if (var11.getWorld() == var5.loc.getWorld() && !(var11.getLocation().distanceSquared(var5.loc) > 4096.0)) {
                  TextDisplay var14 = (TextDisplay)var12.get(var6);
                  if (var14 == null || !var14.isValid()) {
                     var14 = (TextDisplay)var5.loc.getWorld().spawn(labelPosition(var5), TextDisplay.class, var0 -> {
                        var0.setPersistent(false);
                        var0.setInvulnerable(true);
                        var0.setVisibleByDefault(false);
                        var0.setBillboard(Billboard.CENTER);
                        var0.setShadowed(true);
                        var0.setDefaultBackground(true);
                        UiPolish628.transparent(var0);
                        var0.setLineWidth(1024);
                        var0.setAlignment(TextAlignment.CENTER);
                        var0.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(0.8F), new Quaternionf()));
                     });
                     var12.put(var6, var14);
                     var11.showEntity(Crates555.plugin, var14);
                  }

                  int var8 = Crates555.keys(var11, Crates555.type(var5.id));
                  var14.text(
                     CratePreview567.crateTitle(var5.id, true)
                        .append(
                           Crates555.text(
                              "\n&7*Linksklick* &8» &6Gewinn Übersicht\n&7*Rechtsklick* &8» &aCrate öffnen\n\n&7Im Besitz: "
                                 + (var8 == 0 ? "&c" : "&a")
                                 + var8
                                 + (var8 == 1 ? " Crate" : " Crates")
                           )
                        )
                  );
               } else {
                  TextDisplay var7 = (TextDisplay)var12.remove(var6);
                  if (var7 != null) {
                     var7.remove();
                  }
               }
            }
         }
      } catch (Exception var9) {
         Crates555.plugin.getLogger().log(Level.WARNING, "Crate-Hologramme", var9);
      }
   }

   void use(Player var1, Entity var2, boolean var3) {
      String var4 = kind(var2);
      if (var4 != null) {
         int var5 = Bukkit.getCurrentTick();
         if (lastClick.getOrDefault(var1.getUniqueId(), -1) != var5) {
            lastClick.put(var1.getUniqueId(), var5);
            if (!Crates555.animations.containsKey(var1.getUniqueId())) {
               try {
                  if (var3) {
                     ItemStack var6 = var1.getInventory().getItemInMainHand();
                     if (CrateEngine556.physicalType(var6) != null) {
                        CrateEngine556.depositHand(var1, var1.getInventory().getHeldItemSlot());
                        return;
                     }

                     targets.put(var1.getUniqueId(), var2.getLocation());

                     try {
                        Crates555.open(var1, var4);
                     } finally {
                        targets.remove(var1.getUniqueId());
                     }
                  } else {
                     Crates555.previewSound(var1);
                     Crates555.preview(var1, var4, 0);
                  }
               } catch (Exception var11) {
                  Crates555.error(var1, var11);
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void click(PlayerInteractEntityEvent var1) {
      if (kind(var1.getRightClicked()) != null) {
         var1.setCancelled(true);
         if (var1.getHand() == EquipmentSlot.HAND) {
            this.use(var1.getPlayer(), var1.getRightClicked(), true);
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void at(PlayerInteractAtEntityEvent var1) {
      if (kind(var1.getRightClicked()) != null) {
         var1.setCancelled(true);
         if (var1.getHand() == EquipmentSlot.HAND) {
            this.use(var1.getPlayer(), var1.getRightClicked(), true);
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void attack(PrePlayerAttackEntityEvent var1) {
      if (kind(var1.getAttacked()) != null) {
         var1.setCancelled(true);
         this.use(var1.getPlayer(), var1.getAttacked(), false);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void damage(EntityDamageEvent var1) {
      if (kind(var1.getEntity()) != null) {
         var1.setCancelled(true);
         if (var1 instanceof EntityDamageByEntityEvent var2 && var2.getDamager() instanceof Player var3) {
            this.use(var3, var1.getEntity(), false);
         }
      }
   }

   @EventHandler
   public void world(WorldLoadEvent var1) {
      Bukkit.getScheduler().runTask(Crates555.plugin, () -> {
         try {
            spawn();
         } catch (Exception var1x) {
            Crates555.plugin.getLogger().warning(var1x.toString());
         }
      });
   }

   static void close() {
      if (refresh != null) {
         refresh.cancel();
      }

      refresh = null;
      if (pulse != null) {
         pulse.cancel();
      }

      pulse = null;
      pulseTick = 0;
      shapes.clear();

      for (Map var1 : labels.values()) {
         for (TextDisplay var3 : var1.values()) {
            var3.remove();
         }
      }

      labels.clear();

      for (CrateSites558.Site var5 : spawned.values()) {
         var5.display.remove();
         var5.hit.remove();
         var5.loc.getWorld().removePluginChunkTicket(var5.loc.getBlockX() >> 4, var5.loc.getBlockZ() >> 4, Crates555.plugin);
      }

      spawned.clear();
      targets.clear();
      lastClick.clear();
   }

   record Site(String id, Location loc, ItemDisplay display, Interaction hit, float height) {
   }
}
