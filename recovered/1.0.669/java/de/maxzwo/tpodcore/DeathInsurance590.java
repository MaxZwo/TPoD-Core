package de.maxzwo.tpodcore;

import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Statistic;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.block.sign.SignSide;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.entity.ItemDisplay.ItemDisplayTransform;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.Event.Result;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;

public final class DeathInsurance590 implements Listener {
   static JavaPlugin plugin;
   static DeathInsurance590 listener;
   static DeathStore590 store;
   static YamlConfiguration cfg;
   static Path configFile;
   static BukkitTask ticker;
   static final NamespacedKey GRAVE = new NamespacedKey("tpodcore", "death_grave");
   static final NamespacedKey DELIVERY = new NamespacedKey("tpodcore", "death_delivery");
   static final NamespacedKey RESPAWN = new NamespacedKey("tpodcore", "death_respawn");
   static final Map<String, List<Entity>> models = new HashMap<>();
   static final Map<UUID, String> respawns = new HashMap<>();
   static final Set<UUID> processing = new HashSet<>();
   static final Map<UUID, Long> lastUse = new HashMap<>();
   static final String DEMO = "demo";
   static int ticks;
   static boolean refreshQueued;
   static final ZoneId ZONE = ZoneId.of("Europe/Berlin");
   static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm 'Uhr'");
   static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm 'Uhr'");
   static final String BOX591 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTI2MjlmMjY4MmRjZWUzMGY1ODU1YjFlNTQyN2NjNGJlZTczZDE4YTI3NmZhZmM1MjBkNjkzYjQwY2E4MWIyMiJ9fX0=";
   static final String OLD591 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODA2ZGJhNjMzZjc2ODI5MDA0OGI5NGFmOWQyNjI5YWIzMjZjZjZkYzExM2JmOTM1ZTQ3NDcxMjU2MGI1YjUzNCJ9fX0=";
   static final String INFO591 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19";

   static String deathTexture(DeathStore590.Death var0) {
      ZoneId var1 = ZoneId.of("Europe/Berlin");
      return Instant.ofEpochMilli(var0.created()).atZone(var1).toLocalDate().equals(LocalDate.now(var1))
         ? "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTI2MjlmMjY4MmRjZWUzMGY1ODU1YjFlNTQyN2NjNGJlZTczZDE4YTI3NmZhZmM1MjBkNjkzYjQwY2E4MWIyMiJ9fX0="
         : "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODA2ZGJhNjMzZjc2ODI5MDA0OGI5NGFmOWQyNjI5YWIzMjZjZjZkYzExM2JmOTM1ZTQ3NDcxMjU2MGI1YjUzNCJ9fX0=";
   }

   public static void install(JavaPlugin var0) {
      if (store == null) {
         plugin = var0;

         try {
            configFile = var0.getDataFolder().toPath().resolve("death-insurance.yml");
            cfg = YamlConfiguration.loadConfiguration(configFile.toFile());
            cfg.addDefault("insured-worlds", List.of("Farmwelt", "Farmwelt_nether", "Farmwelt_the_end", "CBBIG", "CBSMALL"));
            cfg.addDefault("pvp-world", "PVP");
            cfg.addDefault("grave-seconds", 7200);
            cfg.addDefault("found-grave-seconds", 300);
            cfg.addDefault("insurance-seconds", 86400);
            cfg.addDefault("normal-prices", List.of(500, 1000, 2500));
            cfg.addDefault("special-prices", List.of(100000, 150000, 200000));
            cfg.addDefault("phantom-disabled-worlds", List.of("Farmwelt", "Farmwelt_nether", "Farmwelt_the_end"));
            cfg.addDefault("beds-disabled", true);
            cfg.addDefault("spawn.world", "Lobby");
            cfg.addDefault("spawn.x", 0.5);
            cfg.addDefault("spawn.y", 64);
            cfg.addDefault("spawn.z", 0.5);
            cfg.addDefault("display.world", "Lobby");
            cfg.addDefault("display.x", -141.092);
            cfg.addDefault("display.y", 64);
            cfg.addDefault("display.z", -13.872);
            cfg.addDefault("display.yaw", 0);
            cfg.addDefault("recent-death-signs", List.of());
            if (!cfg.getBoolean("layout592", false)) {
               if (cfg.getDouble("spawn.x", 0.5) == 0.5 && cfg.getDouble("spawn.z", 0.5) == 0.5) {
                  cfg.set("spawn.x", -144.0);
                  cfg.set("spawn.y", 64.0);
                  cfg.set("spawn.z", -9.0);
               }

               cfg.set("layout592", true);
            }

            cfg.addDefault("spawn.yaw", 180);
            cfg.addDefault("wiki-url", "https://www.TPoD.net/wiki/todes-system");
            cfg.addDefault("community.world", "Lobby");
            cfg.addDefault("community.x", -7.5);
            cfg.addDefault("community.y", 63.5);
            cfg.addDefault("community.z", 3.5);
            cfg.addDefault(
               "community.head-value",
               "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTI2MjlmMjY4MmRjZWUzMGY1ODU1YjFlNTQyN2NjNGJlZTczZDE4YTI3NmZhZmM1MjBkNjkzYjQwY2E4MWIyMiJ9fX0="
            );
            cfg.options().copyDefaults(true);
            cfg.options()
               .setHeader(
                  List.of(
                     "TPoD Todesversicherung: letzte 5 Tode, höchstens 3 Rückkäufe je Tod.",
                     "Items werden zwischen Todesversicherung und Todeskiste geteilt. Preise gelten pro vollständigem Item-Stack.",
                     "Schilder gezielt zuordnen: /adminversicherung schild <1-8> beim Anschauen des Schildes.",
                     "Unerwartet unterbrochene Zahlungen bleiben zur Prüfung reserviert; sie werden nicht doppelt ausgezahlt."
                  )
               );
            cfg.save(configFile.toFile());
            store = new DeathStore590(var0.getDataFolder().toPath().resolve("death-insurance.db"));
            listener = new DeathInsurance590();
            Bukkit.getPluginManager().registerEvents(listener, var0);

            for (String var2 : List.of("versicherung", "adminversicherung")) {
               PluginCommand var3 = var0.getCommand(var2);
               if (var3 == null) {
                  throw new IllegalStateException("Befehl fehlt: " + var2);
               }

               var3.setExecutor((var1, var2x, var3x, var4x) -> {
                  if (var1 instanceof Player var5) {
                     try {
                        if (var2.equals("versicherung")) {
                           overview(var5);
                           return true;
                        }

                        admin(var5, var4x);
                     } catch (Exception var7) {
                        fail("Befehl /" + var2, var7);
                        SpecialRewards576.no(var5);
                     }

                     return true;
                  } else {
                     return true;
                  }
               });
               var3.setTabCompleter((var0x, var1, var2x, var3x) -> List.of());
            }

            SharedChests592.install();
            refresh();
            ticker = Bukkit.getScheduler().runTaskTimer(var0, () -> {
               try {
                  tick();
               } catch (Exception var1) {
                  fail("Aktualisierung", var1);
               }
            }, 20L, 20L);

            for (Player var6 : Bukkit.getOnlinePlayers()) {
               recover(var6);
            }

            var0.getLogger().info("Todesversicherung geladen: gemeinsame Todeskisten und Rückkäufe, 5 Tode, 3 Items je Tod.");
         } catch (Exception var4) {
            fail("Start", var4);
            close();
         }
      }
   }

   static void fail(String var0, Throwable var1) {
      if (plugin != null) {
         plugin.getLogger().log(Level.SEVERE, "Todesversicherung: " + var0, var1);
      }
   }

   static boolean named(String var0, List<String> var1) {
      return var1.stream().anyMatch(var0::equalsIgnoreCase);
   }

   static boolean insured(World var0) {
      return named(var0.getName(), cfg.getStringList("insured-worlds"));
   }

   static boolean pvp(World var0) {
      return var0.getName().equalsIgnoreCase(cfg.getString("pvp-world", "PVP"));
   }

   static long duration(String var0, int var1) {
      return Math.max(1, cfg.getInt(var0, var1)) * 1000L;
   }

   static String money(double var0) {
      return String.format(Locale.GERMANY, "%,.0f", var0);
   }

   static String time(long var0) {
      return TIME.format(Instant.ofEpochMilli(var0).atZone(ZONE));
   }

   static String date(long var0) {
      return DATE.format(Instant.ofEpochMilli(var0).atZone(ZONE));
   }

   static String when(long var0) {
      ZonedDateTime var2 = Instant.ofEpochMilli(var0).atZone(ZONE);
      return (var2.toLocalDate().equals(LocalDate.now(ZONE)) ? "Heute, " : var2.format(DateTimeFormatter.ofPattern("dd.MM.yyyy, "))) + var2.format(TIME);
   }

   static String remaining(long var0) {
      long var2 = Math.max(0L, (var0 - System.currentTimeMillis() + 999L) / 1000L);
      if (var2 >= 3600L) {
         return var2 / 3600L + (var2 / 3600L == 1L ? " Stunde" : " Stunden") + (var2 % 3600L / 60L == 0L ? "" : " & " + var2 % 3600L / 60L + " Minuten");
      } else {
         return var2 >= 60L
            ? var2 / 60L + (var2 / 60L == 1L ? " Minute" : " Minuten") + (var2 % 60L == 0L ? "" : " & " + var2 % 60L + " Sekunden")
            : var2 + (var2 == 1L ? " Sekunde" : " Sekunden");
      }
   }

   static String worldName(String var0) {
      return switch (var0.toLowerCase(Locale.ROOT)) {
         case "lobby", "ikea" -> "Spawn";
         case "cbbig" -> "Plot Aqua Groß";
         case "cbsmall" -> "Plot Aqua Klein";
         case "farmwelt" -> "Farmwelt";
         case "farmwelt_nether" -> "Nether";
         case "farmwelt_the_end" -> "Ende";
         default -> var0;
      };
   }

   static String reason(Player var0) {
      if (var0.getLastDamageCause() == null) {
         return "Unbekannt";
      }

      return switch (var0.getLastDamageCause().getCause()) {
         case LAVA -> "Lava";
         case FIRE, FIRE_TICK, HOT_FLOOR -> "Feuer";
         case FALL -> "Sturz";
         case VOID -> "Leere";
         case DROWNING -> "Ertrinken";
         case SUFFOCATION -> "Ersticken";
         case STARVATION -> "Verhungern";
         case ENTITY_ATTACK, ENTITY_SWEEP_ATTACK -> "Nahkampf";
         case PROJECTILE -> "Projektil";
         case BLOCK_EXPLOSION, ENTITY_EXPLOSION -> "Explosion";
         case POISON -> "Vergiftung";
         case WITHER -> "Wither";
         case FREEZE -> "Erfrieren";
         default -> "Unbekannt";
      };
   }

   static String reason(PlayerDeathEvent var0) {
      String var1 = var0.getDamageSource().getDamageType().getKey().getKey();

      return switch (var1) {
         case "stalagmite" -> "Tropfstein";
         case "falling_stalactite" -> "Fallender Tropfstein";
         case "lava" -> "Lava";
         case "fall" -> "Sturz";
         case "in_fire", "on_fire", "hot_floor" -> "Feuer";
         case "drown" -> "Ertrinken";
         case "in_wall" -> "Ersticken";
         case "out_of_world", "fell_out_of_world" -> "Leere";
         case "starve" -> "Verhungern";
         case "freeze" -> "Erfrieren";
         default -> reason(var0.getEntity());
      };
   }

   static String colored(Player var0) {
      try {
         return Vote552.core("RankColor446", "color", Vote552.core("PlayerSystems479", "group", var0)) + var0.getName();
      } catch (Exception var2) {
         return "&9" + var0.getName();
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void death(PlayerDeathEvent var1) {
      Player var2 = var1.getEntity();
      if (pvp(var2.getWorld())) {
         boolean var16 = var1.getKeepInventory();
         var1.setKeepInventory(false);
         var1.setKeepLevel(false);
         var1.setNewExp(0);
         var1.setNewLevel(0);
         var1.setNewTotalExp(0);
         var1.setShouldDropExperience(true);
         if (var16 && var1.getDrops().isEmpty()) {
            for (ItemStack var22 : var2.getInventory().getContents()) {
               if (var22 != null && !var22.getType().isAir() && !var1.getItemsToKeep().contains(var22)) {
                  var1.getDrops().add(var22.clone());
               }
            }
         }

         if (var1.getDroppedExp() == 0) {
            var1.setDroppedExp(Math.min(100, var2.getLevel() * 7));
         }

         respawns.put(var2.getUniqueId(), "pvp");
         var2.getPersistentDataContainer().set(RESPAWN, PersistentDataType.STRING, "pvp");
      } else if (insured(var2.getWorld())) {
         try {
            ItemStack var3 = var2.getItemOnCursor();
            ArrayList var4 = new ArrayList();
            ArrayList var5 = new ArrayList();

            for (ItemStack var8 : var1.getKeepInventory() && var1.getDrops().isEmpty() ? Arrays.asList(var2.getInventory().getContents()) : var1.getDrops()) {
               if (var8 != null && !var8.getType().isAir() && !var1.getItemsToKeep().contains(var8)) {
                  boolean var9 = Boolean.TRUE.equals(Vote552.call(Vote552.call(plugin, "si573_getItemFactory"), "isSoulbound", var8));
                  if (var9) {
                     var5.add(var8.clone());
                  } else if (!var8.containsEnchantment(Enchantment.VANISHING_CURSE)) {
                     var4.add(var8.clone());
                  }
               }
            }

            if (var3 != null && !var3.getType().isAir()) {
               boolean var20 = Boolean.TRUE.equals(Vote552.call(Vote552.call(plugin, "si573_getItemFactory"), "isSoulbound", var3));
               if (var20) {
                  var5.add(var3.clone());
               } else if (!var3.containsEnchantment(Enchantment.VANISHING_CURSE)) {
                  var4.add(var3.clone());
               }
            }

            long var21 = System.currentTimeMillis();
            Location var23 = var2.getLocation().clone();
            var23.setY(Math.max(var2.getWorld().getMinHeight() + 1, Math.min(var2.getWorld().getMaxHeight() - 2, var23.getY())));
            String var10 = UUID.randomUUID().toString();
            DeathStore590.Death var11 = new DeathStore590.Death(
               var10,
               var2.getUniqueId(),
               colored(var2),
               var2.getWorld().getUID(),
               var2.getWorld().getName(),
               var23.getX(),
               var23.getY(),
               var23.getZ(),
               var21,
               var21 + duration("grave-seconds", 7200),
               var21 + duration("insurance-seconds", 86400),
               false,
               0,
               reason(var1),
               var1.getDroppedExp() > 0 ? var1.getDroppedExp() : Math.min(100, var2.getLevel() * 7),
               false,
               false
            );
            store.create(var11, var4);
            var1.setCancelled(true);
            var1.setReviveHealth(var2.getMaxHealth());
            var1.setShouldPlayDeathSound(false);
            var1.setKeepInventory(true);
            var1.getItemsToKeep().addAll(var5);
            var1.getDrops().clear();
            var1.setDroppedExp(0);
            var1.setShouldDropExperience(false);
            var1.setKeepLevel(false);
            var1.setNewExp(0);
            var1.setNewLevel(0);
            var1.setNewTotalExp(0);
            var1.deathMessage(null);
            respawns.put(var2.getUniqueId(), var10);
            var2.getPersistentDataContainer().set(RESPAWN, PersistentDataType.STRING, var10);
            ArrayList var12 = new ArrayList();

            for (ItemStack var14 : var1.getItemsToKeep()) {
               if (var14 != null && !var14.getType().isAir()) {
                  var12.add(var14.clone());
               }
            }

            var2.setItemOnCursor(null);
            var2.closeInventory();
            var2.getInventory().clear();

            for (ItemStack var25 : var12) {
               var2.getInventory().addItem(new ItemStack[]{var25});
            }

            var2.setExp(0.0F);
            var2.setLevel(0);
            var2.setTotalExperience(0);
            var2.setHealth(var2.getMaxHealth());
            recordVanillaDeath(var2);
            var2.saveData();
            SpecialRewards576.later(() -> finishInsured(var2, var10));
         } catch (Exception var15) {
            fail("Tod konnte nicht gesichert werden; normale Drops bleiben erhalten", var15);
         }
      }
   }

   static void recordVanillaDeath(Player var0) {
      if (var0.getWorld().getName().toLowerCase(Locale.ROOT).startsWith("farmwelt")) {
         var0.incrementStatistic(Statistic.DEATHS);
         var0.setStatistic(Statistic.TIME_SINCE_DEATH, 0);
      }
   }

   static Location recoveryPoint() {
      World var0 = Bukkit.getWorld(cfg.getString("spawn.world", "Lobby"));
      return var0 == null
         ? null
         : new Location(
            var0,
            Math.floor(cfg.getDouble("spawn.x", -144.0)) + 0.5,
            cfg.getDouble("spawn.y", 64.0),
            Math.floor(cfg.getDouble("spawn.z", -9.0)) + 0.5,
            (float)cfg.getDouble("spawn.yaw", 180.0),
            0.0F
         );
   }

   static void notice(Player var0, DeathStore590.Death var1) {
      SpecialRewards576.title(var0, "&7&oDu bist gestorben!", "");
      var0.sendMessage(
         SpecialRewards576.text(
            "\n &c&lDu bist gestorben!\n  &7Grund des Todes: &6"
               + var1.cause()
               + "\n\n  &7Deine Items liegen nun für die nächsten &e2 Stunden &7an deinem\n  &7Todespunkt sicher in einer &6Todeskiste&7.\n\n  &7Du kannst dir auch bei der &cVersicherung &7bis zu &e3 Items\n  &7von deinem Tod für &eMünzen &7zurückkaufen.\n"
         )
      );
   }

   static void finishInsured(Player var0, String var1) throws Exception {
      if (var0.isOnline()) {
         DeathStore590.Death var2 = store.get(var1);
         if (var2 != null) {
            Location var3 = recoveryPoint();
            if (var3 == null) {
               plugin.getLogger().warning("Todesversicherung: Lobby nicht geladen; Rückkehr bleibt vorgemerkt.");
            } else {
               var0.setFireTicks(0);
               var0.setFallDistance(0.0F);
               var0.setVelocity(new Vector());
               var0.setHealth(var0.getMaxHealth());
               var0.setFoodLevel(20);
               var0.setSaturation(5.0F);

               for (PotionEffect var5 : var0.getActivePotionEffects()) {
                  var0.removePotionEffect(var5.getType());
               }

               var0.setNoDamageTicks(60);
               if (var0.teleport(var3, TeleportCause.PLUGIN)) {
                  handoff(var0, var1);
                  respawns.remove(var0.getUniqueId());
                  recover(var0);
                  notice(var0, var2);
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void respawn(PlayerRespawnEvent var1) {
      String var2 = respawns.get(var1.getPlayer().getUniqueId());
      if (var2 == null) {
         var2 = (String)var1.getPlayer().getPersistentDataContainer().get(RESPAWN, PersistentDataType.STRING);
      }

      String var3 = var2;
      if (var3 != null) {
         if (var3.equals("pvp")) {
            respawns.remove(var1.getPlayer().getUniqueId());
            var1.getPlayer().getPersistentDataContainer().remove(RESPAWN);
            World var5 = Bukkit.getWorld("Lobby");
            if (var5 != null) {
               var1.setRespawnLocation(var5.getSpawnLocation());
            }
         } else {
            Location var4 = recoveryPoint();
            if (var4 != null) {
               var1.setRespawnLocation(var4);
            }

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
               try {
                  finishInsured(var1.getPlayer(), var3);
               } catch (Exception var3x) {
                  fail("Rückkehr nach Tod", var3x);
               }
            }, 3L);
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void pendingDamage(EntityDamageEvent var1) {
      if (var1.getEntity() instanceof Player var2 && respawns.containsKey(var2.getUniqueId()) && !respawns.get(var2.getUniqueId()).equals("pvp")) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void pendingDrop(PlayerDropItemEvent var1) {
      if (respawns.containsKey(var1.getPlayer().getUniqueId())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void pendingPickup(EntityPickupItemEvent var1) {
      if (var1.getEntity() instanceof Player var2 && respawns.containsKey(var2.getUniqueId())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void phantom(CreatureSpawnEvent var1) {
      if (var1.getEntityType() == EntityType.PHANTOM && named(var1.getLocation().getWorld().getName(), cfg.getStringList("phantom-disabled-worlds"))) {
         var1.setCancelled(true);
      }
   }

   static boolean bed(Material var0) {
      return Tag.BEDS.isTagged(var0) || var0.name().endsWith("_BED") || var0.name().contains("STRAW_BED");
   }

   static void bedNo(Player var0) {
      long var1 = System.currentTimeMillis();
      if (var1 - lastUse.getOrDefault(var0.getUniqueId(), 0L) >= 250L) {
         lastUse.put(var0.getUniqueId(), var1);
         var0.sendActionBar(SpecialRewards576.text("&cAuf unserem Server ist das Benutzen von Betten deaktiviert!"));
         SpecialRewards576.no(var0);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void bedUse(PlayerInteractEvent var1) {
      if (cfg.getBoolean("beds-disabled", true)
         && var1.getAction() == Action.RIGHT_CLICK_BLOCK
         && var1.getClickedBlock() != null
         && bed(var1.getClickedBlock().getType())) {
         var1.setCancelled(true);
         var1.setUseInteractedBlock(Result.DENY);
         bedNo(var1.getPlayer());
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void bedEnter(PlayerBedEnterEvent var1) {
      if (cfg.getBoolean("beds-disabled", true)) {
         var1.setCancelled(true);
         bedNo(var1.getPlayer());
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void commandTree(PlayerCommandSendEvent var1) {
      var1.getCommands().removeIf(var0 -> {
         String var1x = var0.substring(var0.lastIndexOf(58) + 1);
         return var1x.equalsIgnoreCase("versicherung") || var1x.equalsIgnoreCase("versichung") || var1x.equalsIgnoreCase("adminversicherung");
      });
   }

   static void admin(Player var0, String[] var1) throws Exception {
      if (!SpecialSystems573.catalogPermission(var0, "")) {
         var0.sendMessage(SpecialRewards576.text("&cDieser Befehl existiert nicht. Nutze /befehle."));
      } else if (var1.length == 2 && var1[0].equalsIgnoreCase("schild")) {
         int var2;
         try {
            var2 = Integer.parseInt(var1[1]);
         } catch (NumberFormatException var5) {
            return;
         }

         Block var3 = var0.getTargetBlockExact(6);
         if (var2 >= 1 && var2 <= 8 && var3 != null && var3.getState() instanceof Sign) {
            ArrayList var4 = new ArrayList(cfg.getStringList("recent-death-signs"));

            while (var4.size() < 8) {
               var4.add("");
            }

            var4.set(var2 - 1, var3.getWorld().getName() + ";" + var3.getX() + ";" + var3.getY() + ";" + var3.getZ());
            cfg.set("recent-death-signs", var4);
            cfg.save(configFile.toFile());
            signs();
            var0.sendMessage(SpecialRewards576.text("&aTodes-Schild " + var2 + " gespeichert."));
         } else {
            var0.sendMessage(SpecialRewards576.text("&cSchaue auf ein Schild und wähle eine Nummer von 1 bis 8."));
         }
      } else {
         var0.sendMessage(SpecialRewards576.text("&e/adminversicherung schild <1-8> &7– Schild anschauen und zuordnen."));
      }
   }

   static void signs() throws Exception {
      discoverSigns();
      List var0 = cfg.getStringList("recent-death-signs");
      List var1 = store.uniqueLast(Math.max(8, var0.size()), cfg.getString("pvp-world", "PVP"));

      for (int var2 = 0; var2 < var0.size(); var2++) {
         String[] var3 = ((String)var0.get(var2)).split(";");
         if (var3.length == 4) {
            World var4 = Bukkit.getWorld(var3[0]);
            if (var4 != null) {
               int var5 = Integer.parseInt(var3[1]);
               int var6 = Integer.parseInt(var3[2]);
               int var7 = Integer.parseInt(var3[3]);
               if (var4.isChunkLoaded(var5 >> 4, var7 >> 4) && var4.getBlockAt(var5, var6, var7).getState() instanceof Sign var8) {
                  SignSide var12 = var8.getSide(Side.FRONT);
                  var12.line(0, SpecialRewards576.text("&c✝"));
                  var12.line(1, SpecialRewards576.text(var2 < var1.size() ? ((DeathStore590.Death)var1.get(var2)).name() : "&8/"));
                  var12.line(2, Component.empty());
                  var12.line(3, Component.empty());
                  SignSide var10 = var8.getSide(Side.BACK);

                  for (int var11 = 0; var11 < 4; var11++) {
                     var10.line(var11, var12.line(var11));
                  }

                  var8.setWaxed(true);
                  var8.update(true, false);
               }
            }
         }
      }
   }

   static boolean deathSign(Sign var0) {
      boolean var1 = false;
      boolean var2 = true;

      for (Side var4 : List.of(Side.FRONT, Side.BACK)) {
         for (Component var6 : var0.getSide(var4).lines()) {
            String var7 = PlainTextComponentSerializer.plainText().serialize(var6).trim();
            if (!var7.isEmpty()) {
               var2 = false;
            }

            if (var7.equals("/") || var7.equals("✝") || var7.equals("☠") || var7.equals("†") || var7.matches("[+✚✞✟✠]")) {
               var1 = true;
            }
         }
      }

      return var1 || var2;
   }

   static void discoverSigns() throws Exception {
      World var0 = Bukkit.getWorld(cfg.getString("spawn.world", "Lobby"));
      if (var0 != null) {
         ArrayList var1 = new ArrayList(cfg.getStringList("recent-death-signs"));

         while (var1.size() < 8) {
            var1.add("");
         }

         boolean var2 = false;

         for (int var3 = 0; var3 < 8; var3++) {
            String var4 = (String)var1.get(var3);
            if (!var4.isBlank()) {
               try {
                  String[] var5 = var4.split(";");
                  if (var5.length != 4) {
                     var1.set(var3, "");
                     var2 = true;
                  } else {
                     World var6 = Bukkit.getWorld(var5[0]);
                     int var7 = Integer.parseInt(var5[1]);
                     int var8 = Integer.parseInt(var5[2]);
                     int var9 = Integer.parseInt(var5[3]);
                     if (var6 != null && var6.isChunkLoaded(var7 >> 4, var9 >> 4) && !(var6.getBlockAt(var7, var8, var9).getState() instanceof Sign)) {
                        var1.set(var3, "");
                        var2 = true;
                     }
                  }
               } catch (IllegalArgumentException var22) {
                  var1.set(var3, "");
                  var2 = true;
               }
            }
         }

         HashSet var23 = new HashSet(var1);
         ArrayList var24 = new ArrayList();

         for (Chunk var33 : var0.getLoadedChunks()) {
            int var36 = var33.getX();
            int var10 = var33.getZ();
            if (var36 >= -9 && var36 <= -7 && var10 >= -5 && var10 <= -3) {
               for (BlockState var14 : var33.getTileEntities()) {
                  if (var14 instanceof Sign var15
                     && var15.getX() >= -141
                     && var15.getX() <= -98
                     && var15.getZ() >= -76
                     && var15.getZ() <= -39
                     && var15.getY() >= 60
                     && var15.getY() <= 68
                     && deathSign(var15)) {
                     var24.add(var15);
                  }
               }
            }
         }

         for (int var26 = 0; var26 < 8; var26++) {
            if (((String)var1.get(var26)).isBlank()) {
               double var29 = var26 < 4 ? -135.0 : -103.0;
               double var34 = new double[]{-45.0, -51.0, -64.0, -70.0}[var26 % 4];
               Sign var39 = null;
               double var41 = 64.0;

               for (Sign var47 : var24) {
                  String var48 = var0.getName() + ";" + var47.getX() + ";" + var47.getY() + ";" + var47.getZ();
                  double var16 = var47.getX() + 0.5 - var29;
                  double var18 = var47.getZ() + 0.5 - var34;
                  double var20 = var16 * var16 + var18 * var18;
                  if (!var23.contains(var48) && var20 < var41) {
                     var39 = var47;
                     var41 = var20;
                  }
               }

               if (var39 != null) {
                  String var45 = var0.getName() + ";" + var39.getX() + ";" + var39.getY() + ";" + var39.getZ();
                  var1.set(var26, var45);
                  var23.add(var45);
                  var2 = true;
               }
            }
         }

         var24.sort(Comparator.comparingInt(BlockState::getZ).reversed().thenComparingInt(BlockState::getX));

         for (Sign var30 : var24) {
            String var32 = var0.getName() + ";" + var30.getX() + ";" + var30.getY() + ";" + var30.getZ();
            if (!var1.contains(var32) && var1.size() < 32) {
               boolean var35 = false;

               for (Side var40 : List.of(Side.FRONT, Side.BACK)) {
                  for (Component var43 : var30.getSide(var40).lines()) {
                     String var46 = PlainTextComponentSerializer.plainText().serialize(var43).trim();
                     if (var46.matches("[+✝†☠✚✞✟✠]")) {
                        var35 = true;
                     }
                  }
               }

               if (var35) {
                  int var38 = var1.indexOf("");
                  if (var38 >= 0) {
                     var1.set(var38, var32);
                  } else {
                     var1.add(var32);
                  }

                  var2 = true;
               }
            }
         }

         if (var2) {
            cfg.set("recent-death-signs", var1);
            cfg.save(configFile.toFile());
            plugin.getLogger().info("Todesversicherung: Todesschilder im Versicherungsbereich automatisch zugeordnet.");
         }
      }
   }

   static void handoff(Player var0, String var1) throws Exception {
      if (store != null && var0.isOnline()) {
         var0.saveData();
         store.commitDeath(var1);
         if (!var0.isDead()) {
            var0.getPersistentDataContainer().remove(RESPAWN);
            var0.saveData();
         }

         DeathStore590.Death var2 = store.get(var1);
         if (var2 != null) {
            spawn(var2);
         }

         signs();
      }
   }

   static void recover(Player var0) throws Exception {
      if (!var0.isDead()) {
         for (DeathStore590.Job var2 : store.pending(var0.getUniqueId())) {
            if (var2.phase().equals("PAID")) {
               deliver(var0, var2);
            } else {
               plugin.getLogger()
                  .warning(
                     "Todesversicherung: Unterbrochene Zahlung muss geprüft werden: "
                        + var2.id()
                        + " / "
                        + var0.getName()
                        + " / "
                        + money(var2.price())
                        + " Münzen. Keine automatische doppelte Ausgabe."
                  );
            }
         }
      }
   }

   @EventHandler
   public void joined(PlayerJoinEvent var1) {
      String var2 = (String)var1.getPlayer().getPersistentDataContainer().get(RESPAWN, PersistentDataType.STRING);
      if (var2 != null) {
         respawns.put(var1.getPlayer().getUniqueId(), var2);
      }

      Bukkit.getScheduler().runTaskLater(plugin, () -> {
         if (var1.getPlayer().isOnline()) {
            try {
               String var1x = (String)var1.getPlayer().getPersistentDataContainer().get(RESPAWN, PersistentDataType.STRING);
               if (var1x != null && !var1x.equals("pvp")) {
                  finishInsured(var1.getPlayer(), var1x);
               }

               recover(var1.getPlayer());
            } catch (Exception var2x) {
               fail("Wiederaufnahme", var2x);
            }
         }
      }, 20L);
   }

   public static void close() {
      SharedChests592.close();
      if (ticker != null) {
         ticker.cancel();
      }

      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      for (List var1 : models.values()) {
         for (Entity var3 : var1) {
            var3.remove();
         }
      }

      models.clear();
      if (store != null) {
         try {
            store.close();
         } catch (Exception var4) {
            fail("Datenbank schließen", var4);
         }
      }

      store = null;
      listener = null;
      ticker = null;
      respawns.clear();
      processing.clear();
      lastUse.clear();
      plugin = null;
   }

   static DeathInsurance590.Menu menu(Player var0, String var1, String var2, int var3, String var4) {
      DeathInsurance590.Menu var5 = new DeathInsurance590.Menu();
      var5.owner = var0.getUniqueId();
      var5.mode = var1;
      var5.id = var2;
      var5.inv = Bukkit.createInventory(var5, var3, SpecialRewards576.text(var4));
      return var5;
   }

   static ItemStack icon(String var0, String var1, String... var2) {
      return BeginnerItems577.named(var0, var1, var2);
   }

   static List<String> deathLore(DeathStore590.Death var0) {
      long var1 = System.currentTimeMillis();
      ArrayList var3 = new ArrayList<>(List.of("&8• &fWelt: &e" + worldName(var0.worldName()), "&8• &fTodesgrund: &6" + var0.cause(), ""));
      if (var0.found()) {
         var3.add("&8• &a&oTodeskiste gefunden.");
      } else if (var0.graveUntil() > var1) {
         var3.add("&8• &b&oTodeskiste noch nicht gefunden.");
         var3.add("  &7&oGehe zurück in diese Welt, um deine");
         var3.add("  &7&oItems zurückzuerhalten.");
      } else {
         var3.add("&8• &c&oTodeskiste ist abgelaufen.");
      }

      var3.add("  &c&oTodeskiste despawnt &8» &e&o" + time(var0.graveUntil()));
      var3.add("");
      var3.add("&8• &fNoch kaufbare Items: &e" + (var0.buyUntil() > var1 ? Math.max(0, 3 - var0.bought()) : 0));
      var3.add("&8• &fItems sind noch kaufbar bis:");
      var3.add("  &8» &e&o" + date(var0.buyUntil()));
      var3.add("");
      var3.add("&8• &7&oKlicke hier, um die Items des Todes");
      var3.add("  &7&ozu sehen oder Items davon");
      var3.add("  &7&ozurückzukaufen.");
      return var3;
   }

   static ItemStack deathIcon(DeathStore590.Death var0) throws Exception {
      return (ItemStack)VoteMenus552.customHead(deathTexture(var0), "&e&o" + when(var0.created()), deathLore(var0));
   }

   static void overview(Player var0) throws Exception {
      recover(var0);
      DeathInsurance590.Menu var1 = menu(var0, "OVERVIEW", null, 27, "       &c&lTodes Versicherung");

      for (int var2 = 9; var2 < 18; var2++) {
         var1.inv.setItem(var2, icon("RED_STAINED_GLASS_PANE", " "));
      }

      var1.inv
         .setItem(
            4,
            (ItemStack)VoteMenus552.customHead(
               "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19",
               "&cTodes Versicherung",
               List.of(
                  " &8► &fHier kannst du deine letzten",
                  "   &c5 Tode &fnachsehen.",
                  " ",
                  " &8► &fIndem du unten auf einen deiner",
                  "   &cTode &fklickst, kannst du dir in den",
                  "   &fersten &e24 Stunden &fbis zu &b3 Items",
                  "   &fvon deinem &cTodesinventar",
                  "   &fzurückkaufen.",
                  " ",
                  " &8• &7&oDu kannst auch einfach nur auf",
                  "   &7&oeinen der Tode klicken, um zu sehen,",
                  "   &7&owann, in welcher Welt und mit welchen",
                  "   &7&oItems du gestorben bist."
               )
            )
         );
      var1.inv
         .setItem(
            8, icon("BOOKSHELF", "&bTPoD Wiki Eintrag", " &8► &fKlicke hier, um genauere", "   &fInformationen über unser", "   &cTodes-System &fzu erhalten.")
         );
      List var5 = store.recent(var0.getUniqueId(), 5);

      for (int var3 = 0; var3 < 5; var3++) {
         if (var3 < var5.size()) {
            DeathStore590.Death var4 = (DeathStore590.Death)var5.get(var3);
            var1.inv.setItem(20 + var3, deathIcon(var4));
         } else {
            var1.inv.setItem(20 + var3, icon("STONE_BUTTON", "&c&oKeinen weiteren Tod gefunden..."));
         }
      }

      var0.openInventory(var1.inv);
   }

   static void details(Player var0, String var1, int var2) throws Exception {
      SharedChests592.syncBeforeBuy(var1);
      DeathStore590.Death var3 = store.get(var1);
      if (var3 != null && var3.owner().equals(var0.getUniqueId())) {
         List var4 = store.items(var1);
         int var5 = var4.size() > 45 ? 36 : 45;
         var2 = Math.max(0, Math.min(var2, Math.max(0, (var4.size() - 1) / var5)));
         DeathInsurance590.Menu var6 = menu(var0, "DETAIL", var1, 54, "             &c&lTodes Items");
         var6.page = var2;
         var6.inv.setItem(0, icon("SPRUCE_DOOR", "&cZurück zur Übersicht"));
         var6.inv.setItem(4, deathIcon(var3));
         var6.inv.setItem(8, priceInfo());

         for (int var7 = var2 * var5; var7 < Math.min(var4.size(), (var2 + 1) * var5); var7++) {
            DeathStore590.Entry var8 = (DeathStore590.Entry)var4.get(var7);
            ItemStack var9 = var8.item().clone();
            ItemMeta var10 = var9.getItemMeta();
            ArrayList var11 = new ArrayList(var10.lore() == null ? List.of() : var10.lore());
            if (!var11.isEmpty()) {
               var11.add(Component.empty());
            }

            String var12 = var8.status().equals("BOUGHT")
               ? "&cDieses Item hast du bereits\n&czurückgekauft."
               : (
                  var8.status().equals("TAKEN")
                     ? "&cDieses Item hast du bereits aus\n&cdeiner Todeskiste genommen."
                     : (
                        var8.status().equals("RESERVED")
                           ? "&cDie Ausgabe dieses Items wird geprüft."
                           : (
                              var3.buyUntil() <= System.currentTimeMillis()
                                 ? "&cDie Rückkaufzeit ist abgelaufen."
                                 : (var3.bought() >= 3 ? "&cDu hast bereits 3 Items zurückgekauft." : "&bKlicke, um das Item\n&bzurückzukaufen.")
                           )
                     )
               );

            for (String var16 : var12.split("\n")) {
               var11.add(SpecialRewards576.text(var16));
            }

            var10.lore(var11);
            var9.setItemMeta(var10);
            int var18 = 9 + var7 - var2 * var5;
            var6.inv.setItem(var18, var9);
            var6.slots.put(var18, var8.slot());
         }

         if (var5 == 36) {
            var6.inv.setItem(45, icon("ARROW", "&eVorherige Seite"));
            var6.inv.setItem(53, icon("ARROW", "&eNächste Seite"));
         }

         var0.openInventory(var6.inv);
      } else {
         SpecialRewards576.no(var0);
      }
   }

   static ItemStack priceInfo() {
      List var0 = cfg.getIntegerList("normal-prices");
      List var1 = cfg.getIntegerList("special-prices");
      return icon(
         "GOLD_INGOT",
         "&eKosten Übersicht",
         "&8► &fHier siehst du, wie viele &eMünzen",
         "  &fes kostet, ein jeweiliges &eItem",
         "  &fzurückzukaufen.",
         "",
         "&fPreise für normale Items:",
         "&e1. Item &8» &e" + money(((Integer)var0.get(0)).intValue()) + " ⛂",
         "&e2. Item &8» &e" + money(((Integer)var0.get(1)).intValue()) + " ⛂",
         "&e3. Item &8» &e" + money(((Integer)var0.get(2)).intValue()) + " ⛂",
         "",
         "&bPreise für besondere Items:",
         "&e1. Item &8» &e" + money(((Integer)var1.get(0)).intValue()) + " ⛂",
         "&e2. Item &8» &e" + money(((Integer)var1.get(1)).intValue()) + " ⛂",
         "&e3. Item &8» &e" + money(((Integer)var1.get(2)).intValue()) + " ⛂"
      );
   }

   static double price(DeathStore590.Death var0, DeathStore590.Entry var1) {
      List var2 = cfg.getIntegerList(var1.special() ? "special-prices" : "normal-prices");
      if (var2.size() == 3 && !var2.stream().anyMatch(var0x -> var0x < 0)) {
         return ((Integer)var2.get(Math.min(2, var0.bought()))).intValue();
      } else {
         throw new IllegalStateException("Ungültige Versicherungspreise");
      }
   }

   static boolean canBuy(DeathStore590.Death var0, Player var1, DeathStore590.Entry var2) {
      return var0 != null
         && var0.committed()
         && var0.owner().equals(var1.getUniqueId())
         && var2 != null
         && var2.status().equals("AVAILABLE")
         && var0.buyUntil() > System.currentTimeMillis()
         && var0.bought() < 3;
   }

   static void confirm(Player var0, String var1, int var2) throws Exception {
      DeathStore590.Death var3 = store.get(var1);
      DeathStore590.Entry var4 = store.entry(var1, var2);
      if (!canBuy(var3, var0, var4)) {
         SpecialRewards576.no(var0);
         details(var0, var1, 0);
      } else {
         String var5 = "Item zurückkaufen?";
         byte var6 = 6;
         DeathInsurance590.Menu var7 = menu(var0, "CONFIRM", var1, 9, " ".repeat(var6) + "&8" + var5);
         var7.slot = var2;
         ItemStack var8 = (ItemStack)VoteMenus552.icon(false, "&cItem nicht zurückkaufen", List.of());
         ItemStack var9 = (ItemStack)VoteMenus552.icon(true, "&aItem zurückkaufen", List.of("&8► &fPreis: &e&o" + money(price(var3, var4)) + " ⛂"));
         if (MenuSkin557.active(var0)) {
            for (ItemStack var11 : List.of(var8, var9)) {
               ItemMeta var12 = var11.getItemMeta();
               var12.setItemModel(NamespacedKey.minecraft("tpod/gui/" + (var11 == var8 ? "decline_flat" : "confirm_flat")));
               var11.setItemMeta(var12);
            }

            MenuSkin557.confirm(var0, var7.inv);
         }

         var7.inv.setItem(2, var8);
         var7.inv.setItem(4, var4.item().clone());
         var7.inv.setItem(6, var9);
         var0.openInventory(var7.inv);
      }
   }

   static int taggedCount(Player var0, String var1) {
      int var2 = 0;

      for (ItemStack var6 : var0.getInventory().getContents()) {
         if (var6 != null && var6.hasItemMeta() && var1.equals(var6.getItemMeta().getPersistentDataContainer().get(DELIVERY, PersistentDataType.STRING))) {
            var2 += var6.getAmount();
         }
      }

      return var2;
   }

   static ItemStack token(ItemStack var0, String var1) {
      ItemStack var2 = var0.clone();
      ItemMeta var3 = var2.getItemMeta();
      var3.getPersistentDataContainer().set(DELIVERY, PersistentDataType.STRING, var1);
      var2.setItemMeta(var3);
      return var2;
   }

   static boolean deliveryRoom(Player var0, ItemStack var1) {
      return Crates555.room(var0, List.of(token(var1, UUID.randomUUID().toString())));
   }

   static void strip(Player var0, String var1) {
      for (int var2 = 0; var2 < var0.getInventory().getSize(); var2++) {
         ItemStack var3 = var0.getInventory().getItem(var2);
         if (var3 != null && var3.hasItemMeta()) {
            ItemMeta var4 = var3.getItemMeta();
            if (var1.equals(var4.getPersistentDataContainer().get(DELIVERY, PersistentDataType.STRING))) {
               var4.getPersistentDataContainer().remove(DELIVERY);
               var3.setItemMeta(var4);
               var0.getInventory().setItem(var2, var3);
            }
         }
      }

      var0.saveData();
   }

   static void deliver(Player var0, DeathStore590.Job var1) throws Exception {
      if (var1.owner().equals(var0.getUniqueId())) {
         int var2 = var1.item().getAmount() - taggedCount(var0, var1.id());
         if (var2 > 0) {
            ItemStack var3 = token(var1.item(), var1.id());
            var3.setAmount(var2);
            if (!Crates555.room(var0, List.of(var3))) {
               return;
            }

            HashMap var4 = var0.getInventory().addItem(new ItemStack[]{var3});
            var0.saveData();
            if (!var4.isEmpty()) {
               return;
            }
         }

         store.finish(var1);
         strip(var0, var1.id());
      }
   }

   static void claim(Player var0, String var1, int var2, boolean var3) throws Exception {
      SharedChests592.syncBeforeBuy(var1);
      if (!var0.isDead() && processing.add(var0.getUniqueId())) {
         try {
            DeathStore590.Death var4 = store.get(var1);
            DeathStore590.Entry var5 = store.entry(var1, var2);
            if (var3 && !canBuy(var4, var0, var5)
               || var4 == null
               || !var4.committed()
               || !var4.owner().equals(var0.getUniqueId())
               || var5 == null
               || !var5.status().equals("AVAILABLE")
               || !var3 && var4.graveUntil() <= System.currentTimeMillis()) {
               SpecialRewards576.no(var0);
            } else if (!deliveryRoom(var0, var5.item())) {
               SpecialRewards576.no(var0);
               var0.sendMessage(SpecialRewards576.text("&cDu hast nicht genügend Platz in deinem Inventar."));
            } else {
               double var6 = var3 ? price(var4, var5) : 0.0;
               DeathStore590.Job var8 = store.reserve(var1, var0.getUniqueId(), var2, var3, System.currentTimeMillis(), var6, var6);
               if (var8 == null) {
                  SpecialRewards576.no(var0);
               } else {
                  if (var3) {
                     Object var9 = Vote552.call(plugin, "economy");

                     boolean var10;
                     try {
                        var10 = Boolean.TRUE.equals(Vote552.call(var9, "withdraw", var0.getUniqueId(), var0.getName(), "muenzen", var8.price()));
                     } catch (Exception var15) {
                        fail("Zahlung muss geprüft werden: " + var8.id(), var15);
                        return;
                     }

                     if (!var10) {
                        store.release(var8);
                        SpecialRewards576.no(var0);
                        var0.sendMessage(SpecialRewards576.text("&cDu hast nicht genügend Münzen!"));
                        return;
                     }

                     store.phase(var8.id(), "PAID");
                  }

                  deliver(var0, var8);
                  var0.playSound(var0.getLocation(), var3 ? "entity.experience_orb.pickup" : "entity.item.pickup", 0.8F, 1.0F);
                  if (var3) {
                     details(var0, var1, 0);
                  } else {
                     graveMenu(var0, var1);
                  }

                  tickModels();
               }
            }
         } finally {
            processing.remove(var0.getUniqueId());
         }
      }
   }

   static void graveMenu(Player var0, String var1) throws Exception {
      graveMenu(var0, var1, 0);
   }

   static void graveMenu(Player var0, String var1, int var2) throws Exception {
      SharedChests592.openGrave(var0, var1);
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void click(InventoryClickEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof DeathInsurance590.Menu var2 && var1.getWhoClicked() instanceof Player var3) {
         var1.setCancelled(true);
         if (var2.owner.equals(var3.getUniqueId())
            && var1.getRawSlot() >= 0
            && var1.getRawSlot() < var2.inv.getSize()
            && var1.getClick() != ClickType.DOUBLE_CLICK
            && var1.getClick() != ClickType.NUMBER_KEY) {
            int var6 = var1.getRawSlot();
            SpecialRewards576.later(() -> {
               if (var3.isOnline() && var3.getOpenInventory().getTopInventory() == var2.inv) {
                  switch (var2.mode) {
                     case "OVERVIEW":
                        if (var6 == 8) {
                           String var5 = cfg.getString("wiki-url", "https://www.TPoD.net/wiki/todes-system");
                           var3.closeInventory();
                           var3.sendMessage(SpecialRewards576.text("&b" + var5).clickEvent(ClickEvent.openUrl(var5)));
                        } else if (var6 >= 20 && var6 <= 24) {
                           List var6x = store.recent(var3.getUniqueId(), 5);
                           if (var6 - 20 < var6x.size()) {
                              details(var3, ((DeathStore590.Death)var6x.get(var6 - 20)).id(), 0);
                           } else {
                              SpecialRewards576.no(var3);
                           }
                        }
                        break;
                     case "DETAIL":
                        if (var6 == 0) {
                           overview(var3);
                        } else if (var2.slots.containsKey(var6)) {
                           confirm(var3, var2.id, var2.slots.get(var6));
                        } else if (var6 == 45 || var6 == 53) {
                           details(var3, var2.id, var2.page + (var6 == 53 ? 1 : -1));
                        }
                        break;
                     case "CONFIRM":
                        if (var6 == 2) {
                           details(var3, var2.id, 0);
                        } else if (var6 == 6) {
                           claim(var3, var2.id, var2.slot, true);
                        }
                        break;
                     case "GRAVE":
                        if (var2.slots.containsKey(var6)) {
                           claim(var3, var2.id, var2.slots.get(var6), false);
                        } else if (var6 == 45 || var6 == 53) {
                           graveMenu(var3, var2.id, var2.page + (var6 == 53 ? 1 : -1));
                        }
                  }
               }
            });
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof DeathInsurance590.Menu) {
         var1.setCancelled(true);
      }
   }

   static Location point(String var0) {
      World var1 = Bukkit.getWorld(cfg.getString(var0 + ".world", "Lobby"));
      return var1 == null
         ? null
         : new Location(
            var1, cfg.getDouble(var0 + ".x"), cfg.getDouble(var0 + ".y"), cfg.getDouble(var0 + ".z"), (float)cfg.getDouble(var0 + ".yaw", 0.0), 0.0F
         );
   }

   static Location at(DeathStore590.Death var0) {
      World var1 = Bukkit.getWorld(var0.world());
      return var1 == null ? null : new Location(var1, var0.x(), var0.y(), var0.z());
   }

   static boolean loaded(Location var0) {
      return var0 != null && var0.getWorld().isChunkLoaded(var0.getBlockX() >> 4, var0.getBlockZ() >> 4);
   }

   static ItemStack purple(Material var0) {
      ItemStack var1 = new ItemStack(var0);
      LeatherArmorMeta var2 = (LeatherArmorMeta)var1.getItemMeta();
      var2.setColor(Color.fromRGB(146, 40, 190));
      var1.setItemMeta(var2);
      return var1;
   }

   static void spawn(DeathStore590.Death var0) throws Exception {
      if (var0.graveUntil() > System.currentTimeMillis()) {
         model(var0.id(), at(var0), var0);
      }
   }

   static void model(String var0, Location var1, DeathStore590.Death var2) throws Exception {
      if (!models.containsKey(var0) && loaded(var1)) {
         if (var2 == null) {
            var1 = var1.clone().add(0.0, -0.275, 0.0);
            var1.setYaw(var1.getYaw() + 25.0F);
         }

         if (var2 == null) {
            var1.subtract(var1.getDirection().multiply(0.15));
         } else {
            var1 = var1.clone().add(0.0, 0.625, 0.0);
         }

         Location var3 = var1;
         ArrayList var4 = new ArrayList();

         try {
            ItemStack var5 = (ItemStack)VoteMenus552.customHead(
               "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTI2MjlmMjY4MmRjZWUzMGY1ODU1YjFlNTQyN2NjNGJlZTczZDE4YTI3NmZhZmM1MjBkNjkzYjQwY2E4MWIyMiJ9fX0=",
               " ",
               List.of()
            );
            ItemDisplay var6 = (ItemDisplay)var1.getWorld().spawn(var1.clone().add(0.0, var2 == null ? 1.75 : 0.5, 0.0), ItemDisplay.class, var2x -> {
               var2x.setPersistent(false);
               var2x.setInvulnerable(true);
               var2x.setItemStack(var5);
               var2x.setItemDisplayTransform(ItemDisplayTransform.NONE);
               var2x.setRotation(var3.getYaw() + 180.0F, 0.0F);
            });
            var4.add(var6);
            ArmorStand var7 = (ArmorStand)var1.getWorld().spawn(var1.clone().add(0.0, var2 == null ? 1.43 : 0.18, 0.0), ArmorStand.class, var1x -> {
               var1x.setPersistent(false);
               var1x.setInvulnerable(true);
               var1x.setSmall(true);
               var1x.setGravity(false);
               var1x.setBasePlate(false);
               var1x.setMarker(true);
               var1x.setCollidable(false);
               var1x.setArms(true);
               var1x.setSilent(true);
               var1x.setCanPickupItems(false);
               var1x.setRightLegPose(new EulerAngle(-1.5, 0.0, 0.15));
               var1x.setLeftLegPose(new EulerAngle(-1.5, 0.0, -0.15));
               var1x.getPersistentDataContainer().set(GRAVE, PersistentDataType.STRING, var0);
            });
            var4.add(var7);
            ItemStack var8 = new ItemStack(var2 == null ? Material.ZOMBIE_HEAD : Material.PLAYER_HEAD);
            if (var2 != null) {
               SkullMeta var9 = (SkullMeta)var8.getItemMeta();
               Player var10 = Bukkit.getPlayer(var2.owner());
               if (var10 != null) {
                  var9.setPlayerProfile(var10.getPlayerProfile());
               } else {
                  var9.setOwningPlayer(Bukkit.getOfflinePlayer(var2.owner()));
               }

               var8.setItemMeta(var9);
            }

            var7.getEquipment().setHelmet(var8);
            var7.getEquipment().setChestplate(purple(Material.LEATHER_CHESTPLATE));
            var7.getEquipment().setLeggings(purple(Material.LEATHER_LEGGINGS));
            var7.getEquipment().setBoots(new ItemStack(Material.GOLDEN_BOOTS));
            var7.setRightArmPose(new EulerAngle(-0.6, 0.0, 0.0));
            var7.setLeftArmPose(new EulerAngle(-0.6, 0.0, 0.0));
            Interaction var12 = (Interaction)var1.getWorld().spawn(var1.clone().add(0.0, var2 == null ? 1.45 : -0.1, 0.0), Interaction.class, var2x -> {
               var2x.setPersistent(false);
               var2x.setInvulnerable(true);
               var2x.setResponsive(true);
               var2x.setInteractionHeight(var2 == null ? 0.6F : 0.7F);
               var2x.setInteractionWidth(0.9F);
               var2x.getPersistentDataContainer().set(GRAVE, PersistentDataType.STRING, var0);
            });
            var4.add(var12);
            TextDisplay var13 = (TextDisplay)var1.getWorld()
               .spawn(
                  var1.clone().add(0.0, var2 == null ? 3.1 : 1.65, 0.0),
                  TextDisplay.class,
                  var1x -> {
                     var1x.setPersistent(false);
                     var1x.setInvulnerable(true);
                     var1x.setBillboard(Billboard.CENTER);
                     var1x.setDefaultBackground(false);
                     UiPolish628.transparent(var1x);
                     var1x.setShadowed(true);
                     var1x.text(
                        var2 == null
                           ? SpecialRewards576.text(
                              "&7So sieht eine &6Todeskiste &7aus.\n&7Wenn du stirbst, spawnt eine von\n&7diesen Kisten an deinem Todespunkt.\n&7Nach &e2 Stunden &7wird diese gelöscht."
                           )
                           : graveLabel(var2)
                     );
                  }
               );
            var4.add(var13);
            models.put(var0, var4);
         } catch (Exception var11) {
            var4.forEach(Entity::remove);
            throw var11;
         }
      }
   }

   static Component graveLabel(DeathStore590.Death var0) {
      return SpecialRewards576.text((var0.found() ? "&a&o" : "&f&o") + remaining(var0.graveUntil()) + "\n&c✝ " + var0.name());
   }

   static void removeModel(String var0) {
      List var1 = models.remove(var0);
      if (var1 != null) {
         var1.forEach(Entity::remove);
      }
   }

   static void tickModels() throws Exception {
      long var0 = System.currentTimeMillis();
      HashMap var2 = new HashMap();

      for (DeathStore590.Death var4 : store.graves(var0)) {
         var2.put(var4.id(), var4);
         spawn(var4);
      }

      Location var10 = point("display");
      if (loaded(var10)) {
         model("demo", var10, null);
      }

      for (String var5 : new ArrayList<>(models.keySet())) {
         if (!var5.equals("demo")) {
            DeathStore590.Death var6 = (DeathStore590.Death)var2.get(var5);
            if (var6 == null) {
               removeModel(var5);
            } else {
               for (Entity var8 : models.get(var5)) {
                  if (var8 instanceof TextDisplay var9) {
                     var9.text(graveLabel(var6));
                  }
               }
            }
         }
      }
   }

   static void refresh() throws Exception {
      tickModels();
      signs();
   }

   static void tick() throws Exception {
      SharedChests592.tick();
      tickModels();
      if (++ticks % 30 == 0) {
         signs();
      }
   }

   static String grave(Entity var0) {
      return (String)var0.getPersistentDataContainer().get(GRAVE, PersistentDataType.STRING);
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void use(PlayerInteractEntityEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND) {
         String var2 = grave(var1.getRightClicked());
         if (var2 != null) {
            var1.setCancelled(true);
            if (!(var1.getRightClicked() instanceof ArmorStand) && !var2.equals("demo")) {
               long var3 = System.currentTimeMillis();
               if (var3 - lastUse.getOrDefault(var1.getPlayer().getUniqueId(), 0L) >= 200L) {
                  lastUse.put(var1.getPlayer().getUniqueId(), var3);
                  SpecialRewards576.later(() -> {
                     Player var2x = var1.getPlayer();
                     if (!var2.equals("demo")) {
                        DeathStore590.Death var3x = store.get(var2);
                        if (var3x != null && var3x.owner().equals(var2x.getUniqueId())) {
                           var2x.playSound(var2x.getLocation(), "block.chest.open", 0.6F, 1.0F);
                           graveMenu(var2x, var2);
                           tickModels();
                        } else {
                           SpecialRewards576.no(var2x);
                        }
                     }
                  });
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void hurt(EntityDamageEvent var1) {
      if (grave(var1.getEntity()) != null) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void armor(PlayerArmorStandManipulateEvent var1) {
      if (grave(var1.getRightClicked()) != null) {
         var1.setCancelled(true);
      }
   }

   static void queueRefresh() {
      if (!refreshQueued && store != null) {
         refreshQueued = true;
         Bukkit.getScheduler().runTaskLater(plugin, () -> {
            refreshQueued = false;
            if (store != null) {
               try {
                  refresh();
               } catch (Exception var1) {
                  fail("Chunk-Aktualisierung", var1);
               }
            }
         }, 1L);
      }
   }

   @EventHandler
   public void chunkLoad(ChunkLoadEvent var1) {
      queueRefresh();
   }

   @EventHandler
   public void chunkUnload(ChunkUnloadEvent var1) {
      for (String var3 : new ArrayList<>(models.keySet())) {
         List var4 = models.get(var3);
         if (!var4.isEmpty()) {
            Location var5 = ((Entity)var4.get(0)).getLocation();
            if (var5.getWorld().equals(var1.getWorld()) && var5.getBlockX() >> 4 == var1.getChunk().getX() && var5.getBlockZ() >> 4 == var1.getChunk().getZ()) {
               removeModel(var3);
            }
         }
      }
   }

   @EventHandler
   public void worldLoad(WorldLoadEvent var1) {
      queueRefresh();
   }

   static class Menu implements InventoryHolder {
      Inventory inv;
      UUID owner;
      String mode;
      String id;
      int page;
      int slot;
      Map<Integer, Integer> slots = new HashMap<>();

      public Inventory getInventory() {
         return this.inv;
      }
   }
}
