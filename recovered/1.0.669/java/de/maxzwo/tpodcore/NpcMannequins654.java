package de.maxzwo.tpodcore;

import com.destroystokyo.paper.profile.ProfileProperty;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import io.papermc.paper.datacomponent.item.ResolvableProfile.Builder;
import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.logging.Level;
import java.util.stream.Collectors;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.entity.Pose;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

final class NpcMannequins654 implements Listener {
   static long labelFrame;
   static JavaPlugin plugin;
   static NpcMannequins654 listener;
   static BukkitTask timer;
   static BukkitTask labelTimer;
   static YamlConfiguration config;
   static Path path;
   static final NamespacedKey KEY = new NamespacedKey("tpodcore", "npc654");
   static final Map<String, Mannequin> spawned = new HashMap<>();
   static final Map<String, Long> cooldowns = new HashMap<>();
   static final Map<String, UUID> busy = new HashMap<>();
   static final Map<UUID, UUID> mirrorViewers = new HashMap<>();
   static final Map<String, String> mirrorSkins = new HashMap<>();
   static boolean wgBridgeActive;
   static final Map<String, String> failures = new HashMap<>();
   static final Map<String, Long> retryAfter = new HashMap<>();
   static final ThreadLocal<UUID> spawning = new ThreadLocal<>();

   static void worldGuard() {
      if (Bukkit.getPluginManager().isPluginEnabled("WorldGuard")) {
         try {
            NpcWorldGuard657.install();
            wgBridgeActive = true;
         } catch (RuntimeException | LinkageError var1) {
            plugin.getLogger().warning("TPoD-NPC WorldGuard-Anbindung nicht verfügbar: " + var1);
         }
      }
   }

   static boolean requested(Entity var0) {
      String var1 = id(var0);
      ConfigurationSection var2 = var1 != null && config != null ? node(var1) : null;
      return Bukkit.isPrimaryThread()
         && var0.getUniqueId().equals(spawning.get())
         && var0 instanceof Mannequin
         && var2 != null
         && var2.getBoolean("spawnEntity", true)
         && config.getBoolean("enabled", true)
         && !fancy();
   }

   static void failed(String var0, String var1) {
      retryAfter.put(var0, System.currentTimeMillis() + 10000L);
      if (!var1.equals(failures.put(var0, var1))) {
         plugin.getLogger().warning("TPoD-NPC " + var0 + ": " + var1);
      }
   }

   static long loaded() {
      return spawned.values().stream().filter(Entity::isValid).count();
   }

   static String mirrorState(String var0) {
      long var1 = spawned.entrySet().stream().filter(var1x -> var1x.getKey().startsWith(var0 + "@") && var1x.getValue().isValid()).count();
      return var1 > 0L
         ? "Spiegel-NPC: " + var1 + " geladene Kopien"
         : "Spiegel-NPC: "
            + (failures.keySet().stream().anyMatch(var1x -> var1x.startsWith(var0 + "@")) ? state(var0) : "kein berechtigter Spieler in Reichweite");
   }

   static String state(String var0) {
      return failures.entrySet()
         .stream()
         .filter(var1 -> var1.getKey().equals(var0) || var1.getKey().startsWith(var0 + "@"))
         .map(Entry::getValue)
         .findFirst()
         .orElse("noch nicht geladen");
   }

   static boolean mirror(ConfigurationSection var0) {
      return var0.getBoolean("skin.mirrorSkin") || var0.getBoolean("mirrorSkin");
   }

   static boolean ownView(Player var0, Entity var1) {
      UUID var2 = mirrorViewers.get(var1.getUniqueId());
      return var2 == null || var2.equals(var0.getUniqueId());
   }

   static ResolvableProfile viewerProfile(Player var0) {
      Builder var1 = ResolvableProfile.resolvableProfile().uuid(var0.getUniqueId()).name(var0.getName());

      for (ProfileProperty var3 : var0.getPlayerProfile().getProperties()) {
         var1.addProperty(new ProfileProperty(var3.getName(), var3.getValue(), var3.getSignature()));
      }

      return (ResolvableProfile)var1.build();
   }

   static String fingerprint(ResolvableProfile var0) {
      return var0.uuid()
         + ":"
         + var0.name()
         + ":"
         + var0.properties()
            .stream()
            .map(var0x -> var0x.getName() + ":" + var0x.getValue() + ":" + var0x.getSignature())
            .sorted()
            .collect(Collectors.joining(";"));
   }

   static boolean fancy() {
      return Bukkit.getPluginManager().isPluginEnabled("FancyNpcs");
   }

   static ConfigurationSection node(String var0) {
      return config.getConfigurationSection("npcs." + var0);
   }

   static String id(Entity var0) {
      return (String)var0.getPersistentDataContainer().get(KEY, PersistentDataType.STRING);
   }

   static Component text(String var0, Player var1) {
      String var2 = var0 == null ? "" : var0;
      if (var1 != null) {
         var2 = var2.replace("{player}", var1.getName());
         if (var2.indexOf(37) >= 0 && Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            var2 = PlaceholderAPI.setPlaceholders(var1, var2);
         }
      }

      if (var2.equals("<empty>")) {
         return Component.empty();
      } else {
         return var2.contains("<") && var2.contains(">") ? MiniMessage.miniMessage().deserialize(var2) : Pets608.text(var2);
      }
   }

   static ResolvableProfile profile(ConfigurationSection var0) {
      Builder var1 = ResolvableProfile.resolvableProfile();
      String var2 = var0.getString("skin.value", "");
      if (!var2.isBlank()) {
         return (ResolvableProfile)var1.addProperty(
               new ProfileProperty("textures", var2, var0.getString("skin.signature", "").isBlank() ? null : var0.getString("skin.signature"))
            )
            .build();
      }

      String var3 = var0.getString("skin.identifier", var0.getString("skin.uuid", ""));
      if (var3.matches("(?i)[a-f0-9]{32}")) {
         var3 = var3.substring(0, 8) + "-" + var3.substring(8, 12) + "-" + var3.substring(12, 16) + "-" + var3.substring(16, 20) + "-" + var3.substring(20);
      }

      if (var3.matches("[A-Za-z0-9_]{1,16}")) {
         return (ResolvableProfile)var1.name(var3).build();
      } else {
         return var3.isBlank() ? Mannequin.defaultProfile() : (ResolvableProfile)var1.uuid(UUID.fromString(var3)).build();
      }
   }

   static Location location(ConfigurationSection var0) {
      World var1 = Bukkit.getWorld(var0.getString("location.world", ""));
      return var1 == null
         ? null
         : new Location(
            var1,
            var0.getDouble("location.x"),
            var0.getDouble("location.y"),
            var0.getDouble("location.z"),
            (float)var0.getDouble("location.yaw"),
            (float)var0.getDouble("location.pitch")
         );
   }

   static boolean visible(Player var0, ConfigurationSection var1, Location var2) {
      double var3 = var1.getDouble("visibility_distance", 48.0);
      return var3 > 0.0
         && var0.getWorld() == var2.getWorld()
         && var0.getLocation().distanceSquared(var2) <= var3 * var3
         && (!var1.getString("visibility", "ALL").equals("PERMISSION_REQUIRED") || var0.hasPermission("fancynpcs.npc." + var1.getString("name") + ".see"));
   }

   static void equipment(Mannequin var0, ConfigurationSection var1) {
      ConfigurationSection var2 = var1.getConfigurationSection("equipment");
      if (var2 != null) {
         for (String var4 : var2.getKeys(false)) {
            ItemStack var5 = var2.getItemStack(var4);
            if (var5 != null) {
               switch (var4) {
                  case "HEAD":
                     var0.getEquipment().setHelmet(var5.clone());
                     break;
                  case "CHEST":
                     var0.getEquipment().setChestplate(var5.clone());
                     break;
                  case "LEGS":
                     var0.getEquipment().setLeggings(var5.clone());
                     break;
                  case "FEET":
                     var0.getEquipment().setBoots(var5.clone());
                     break;
                  case "MAINHAND":
                     var0.getEquipment().setItemInMainHand(var5.clone());
                     break;
                  case "OFFHAND":
                     var0.getEquipment().setItemInOffHand(var5.clone());
                     break;
                  default:
                     throw new IllegalArgumentException("Unbekannter Ausrüstungsslot: " + var4);
               }
            }
         }
      }
   }

   static Mannequin spawn(String var0, ConfigurationSection var1, Location var2) {
      return spawn(var0, var0, var1, var2, profile(var1), false);
   }

   static Mannequin spawn(String var0, String var1, ConfigurationSection var2, Location var3, ResolvableProfile var4, boolean var5) {
      if (System.currentTimeMillis() < retryAfter.getOrDefault(var0, 0L)) {
         return null;
      }

      UUID var6 = spawning.get();

      try {
         Mannequin var7 = (Mannequin)var3.getWorld().spawn(var3, Mannequin.class, var4x -> {
            spawning.set(var4x.getUniqueId());
            var4x.setPersistent(false);
            var4x.setInvulnerable(true);
            var4x.setGravity(false);
            var4x.setImmovable(true);
            var4x.setCollidable(!var5 && var2.getBoolean("collidable", false));
            var4x.setSilent(var2.getBoolean("attributes.silent", true));
            var4x.setRemoveWhenFarAway(false);
            var4x.setVisibleByDefault(false);
            var4x.getPersistentDataContainer().set(KEY, PersistentDataType.STRING, var1);
            var4x.setProfile(var4);
            var4x.setDescription(null);
            Component var5x = NpcMenus658.name(var2, var1, labelFrame);
            var4x.customName(var5x);
            var4x.setCustomNameVisible(false);
            var4x.setPose(Pose.valueOf(var2.getString("attributes.pose", "STANDING")), true);
            var4x.setInvisible(var2.getBoolean("attributes.invisible", false));
            var4x.setVisualFire(var2.getBoolean("attributes.on_fire", false));
            var4x.setGlowing(var2.getBoolean("glowing", false));
            if (var4x.getAttribute(Attribute.SCALE) != null) {
               var4x.getAttribute(Attribute.SCALE).setBaseValue(var2.getDouble("scale", 1.0));
            }

            equipment(var4x, var2);
         });
         if (!var7.isValid()) {
            var7.remove();
            failed(var0, "Spawn abgebrochen; Spawnschutz oder Plugin-Sperre prüfen");
            return null;
         } else {
            spawned.put(var0, var7);
            NpcLabels659.sync(var7);
            failures.remove(var0);
            retryAfter.remove(var0);
            return var7;
         }
      } catch (RuntimeException var12) {
         failed(var0, "Spawn fehlgeschlagen: " + var12.getClass().getSimpleName() + ": " + var12.getMessage());
         return null;
      } finally {
         if (var6 == null) {
            spawning.remove();
         } else {
            spawning.set(var6);
         }
      }
   }

   static void labels() {
      if (config != null && !fancy() && config.getBoolean("enabled", true)) {
         labelFrame++;

         for (Mannequin var1 : spawned.values()) {
            if (var1.isValid()) {
               ConfigurationSection var2 = node(id(var1));
               NpcLabels659.sync(var1);
            }
         }
      }
   }

   static void coloring(Player var0, String var1, Mannequin var2, ConfigurationSection var3) {
      if (var3.getBoolean("glowing")) {
         String var4 = "tn654_" + Integer.toUnsignedString(var1.hashCode(), 36);
         Scoreboard var5 = var0.getScoreboard();
         Team var6 = var5.getTeam(var4);
         if (var6 == null) {
            var6 = var5.registerNewTeam(var4);
         }

         NamedTextColor var7 = (NamedTextColor)NamedTextColor.NAMES.value(var3.getString("glowingColor", "white"));
         if (var7 != null) {
            var6.color(var7);
         }

         if (!var6.hasEntry(var2.getUniqueId().toString())) {
            var6.addEntry(var2.getUniqueId().toString());
         }
      }
   }

   static void face(Mannequin var0, ConfigurationSection var1, Location var2, Player var3) {
      if (var1.getBoolean("turnToPlayer") && var3 != null) {
         Location var4 = var0.getEyeLocation();
         var4.setDirection(var3.getEyeLocation().toVector().subtract(var4.toVector()));
         var0.setRotation(var4.getYaw(), var4.getPitch());
      } else {
         var0.setRotation(var2.getYaw(), var2.getPitch());
      }
   }

   static void remove(String var0) {
      Mannequin var1 = spawned.remove(var0);
      mirrorSkins.remove(var0);
      if (var1 != null) {
         NpcLabels659.remove(var1.getUniqueId());
         mirrorViewers.remove(var1.getUniqueId());
         String var2 = var1.getUniqueId().toString();

         for (Player var4 : Bukkit.getOnlinePlayers()) {
            for (Team var6 : new ArrayList(var4.getScoreboard().getTeams())) {
               if (var6.getName().startsWith("tn654_") && var6.hasEntry(var2)) {
                  var6.removeEntry(var2);
                  if (var6.getEntries().isEmpty()) {
                     var6.unregister();
                  }
               }
            }
         }

         var1.remove();
      }
   }

   static void personal(String var0, ConfigurationSection var1, Location var2, Player var3, Set<String> var4) {
      if (var3.isOnline() && visible(var3, var1, var2)) {
         String var5 = var0 + "@" + var3.getUniqueId();
         var4.add(var5);
         Mannequin var6 = spawned.get(var5);
         ResolvableProfile var7 = viewerProfile(var3);
         String var8 = fingerprint(var7);
         if (var6 == null || !var6.isValid()) {
            remove(var5);
            var6 = spawn(var5, var0, var1, var2, var7, true);
            if (var6 == null) {
               return;
            }

            mirrorViewers.put(var6.getUniqueId(), var3.getUniqueId());
            mirrorSkins.put(var5, var8);
         } else if (!var8.equals(mirrorSkins.get(var5))) {
            var6.setProfile(var7);
            mirrorSkins.put(var5, var8);
         }

         NpcLabels659.sync(var6);
         NpcLabels659.visibility(var3, var6, true);
         coloring(var3, var0, var6, var1);
         face(var6, var1, var2, var3.getLocation().distanceSquared(var2) < Math.pow(var1.getDouble("turnToPlayerDistance", 5.0), 2.0) ? var3 : null);
      }
   }

   static void reconcile() {
      reconcile(Bukkit.getOnlinePlayers());
   }

   static void reconcile(Collection<? extends Player> var0) {
      if (config != null) {
         if (!fancy() && config.getBoolean("enabled", true)) {
            HashSet var1 = new HashSet();
            ConfigurationSection var2 = config.getConfigurationSection("npcs");
            if (var2 != null) {
               for (String var4 : var2.getKeys(false)) {
                  try {
                     ConfigurationSection var5 = var2.getConfigurationSection(var4);
                     if (var5 != null && var5.getBoolean("spawnEntity", true)) {
                        Location var6 = location(var5);
                        if (var6 != null && var6.getWorld().isChunkLoaded(var6.getBlockX() >> 4, var6.getBlockZ() >> 4)) {
                           if (mirror(var5)) {
                              for (Player var19 : var0) {
                                 personal(var4, var5, var6, var19, var1);
                              }
                           } else {
                              var1.add(var4);
                              Mannequin var7 = spawned.get(var4);
                              if (var7 == null || !var7.isValid()) {
                                 remove(var4);
                                 var7 = spawn(var4, var5, var6);
                              }

                              if (var7 != null) {
                                 Player var8 = null;
                                 double var9 = Math.pow(var5.getDouble("turnToPlayerDistance", 5.0), 2.0);

                                 for (Player var12 : var0) {
                                    if (visible(var12, var5, var6)) {
                                       NpcLabels659.sync(var7);
                                       NpcLabels659.visibility(var12, var7, true);
                                       coloring(var12, var4, var7, var5);
                                       double var13 = var12.getLocation().distanceSquared(var6);
                                       if (!var12.isInvisible() && var12.canSee(var7) && var13 < var9) {
                                          var9 = var13;
                                          var8 = var12;
                                       }
                                    } else {
                                       NpcLabels659.visibility(var12, var7, false);
                                    }
                                 }

                                 face(var7, var5, var6, var8);
                              }
                           }
                        }
                     }
                  } catch (Exception var15) {
                     plugin.getLogger().warning("NPC " + var4 + " konnte nicht geladen werden: " + var15);
                  }
               }
            }

            for (String var17 : new ArrayList<>(spawned.keySet())) {
               if (!var1.contains(var17)) {
                  remove(var17);
               }
            }

            failures.keySet().retainAll(var1);
            retryAfter.keySet().retainAll(var1);
         } else {
            if (!spawned.isEmpty()) {
               removeAll();
            }
         }
      }
   }

   static void removeAll() {
      NpcLabels659.clear();

      for (Mannequin var1 : spawned.values()) {
         var1.remove();
      }

      spawned.clear();
      failures.clear();
      retryAfter.clear();
      mirrorViewers.clear();
      mirrorSkins.clear();
      busy.clear();

      for (Player var6 : Bukkit.getOnlinePlayers()) {
         for (Team var3 : new ArrayList(var6.getScoreboard().getTeams())) {
            if (var3.getName().startsWith("tn654_")) {
               var3.unregister();
            }
         }
      }

      for (World var7 : Bukkit.getWorlds()) {
         for (Entity var9 : var7.getEntities()) {
            if (var9 instanceof Mannequin && id(var9) != null) {
               var9.remove();
            }
         }
      }
   }

   static String expanded(Player var0, String var1) {
      String var2 = var1.replace("{player}", var0.getName());
      if (var2.indexOf(37) >= 0 && Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
         var2 = PlaceholderAPI.setPlaceholders(var0, var2);
      }

      if (var2.indexOf(10) < 0 && var2.indexOf(13) < 0 && var2.indexOf(0) < 0) {
         return var2;
      } else {
         throw new IllegalArgumentException("Ungültiger NPC-Aktionstext");
      }
   }

   static List<Map<String, String>> actions(ConfigurationSection var0, String var1) {
      ArrayList var2 = new ArrayList();
      ConfigurationSection var3 = var0.getConfigurationSection("actions." + var1);
      if (var3 != null) {
         for (String var5 : var3.getKeys(false).stream().sorted(Comparator.comparingInt(Integer::parseInt)).toList()) {
            var2.add(Map.of("action", var3.getString(var5 + ".action", ""), "value", var3.getString(var5 + ".value", "")));
         }
      }

      return var2;
   }

   static void chain(Player var0, String var1, List<Map<String, String>> var2, int var3, String var4, UUID var5) {
      if (plugin != null && var0.isOnline() && !fancy() && Objects.equals(busy.get(var4), var5)) {
         try {
            for (int var6 = var3; var6 < var2.size(); var6++) {
               Map var7 = (Map)var2.get(var6);
               String var8 = (String)var7.get("action");
               String var9 = expanded(var0, (String)var7.get("value"));
               if (!var8.equals("wait")) {
                  switch (var8) {
                     case "need_permission":
                        boolean var12 = var9.startsWith("!");
                        if (var0.hasPermission(var12 ? var9.substring(1) : var9) == var12) {
                           var0.sendMessage(Pets608.text("&cDafür hast du keine Berechtigung."));
                           busy.remove(var4, var5);
                           return;
                        }
                        break;
                     case "player_command":
                        NpcMenus658.playerCommand(var0, var9);
                        break;
                     case "open_menu":
                        NpcMenus658.open(var0, var9);
                        break;
                     case "console_command":
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), var9.replaceFirst("^/", ""));
                        break;
                     case "message":
                        var0.sendMessage(text(var9, var0));
                        break;
                     case "play_sound":
                        var0.playSound(var0.getLocation(), var9, 1.0F, 1.0F);
                     case "block_until_done":
                        break;
                     default:
                        throw new IllegalArgumentException("Unbekannte Aktion: " + var8);
                  }
               }
            }
         } catch (Exception var13) {
            plugin.getLogger().warning("NPC-Aktion fehlgeschlagen: " + var1 + " (" + var13 + ")");
         }

         busy.remove(var4, var5);
      }
   }

   static void click(Player var0, Entity var1, String var2) {
      String var3 = id(var1);
      ConfigurationSection var4 = var3 != null && config != null ? node(var3) : null;
      if (var4 != null
         && ownView(var0, var1)
         && !fancy()
         && config.getBoolean("enabled", true)
         && visible(var0, var4, var1.getLocation())
         && !(var0.getEyeLocation().distanceSquared(var1.getLocation().add(0.0, 1.0, 0.0)) > 36.0)
         && var0.hasLineOfSight(var1)) {
         String var5 = var0.getUniqueId() + ":" + var3;
         long var6 = System.currentTimeMillis();
         if (var6 >= cooldowns.getOrDefault(var5, 0L)) {
            cooldowns.put(var5, var6 + 100L);

            for (String var9 : List.of(var2, "ANY_CLICK")) {
               String var10 = var5 + ":" + var9;
               List var11 = actions(var4, var9);
               if (!busy.containsKey(var10) || !var11.stream().anyMatch(var0x -> ((String)var0x.get("action")).equals("block_until_done"))) {
                  UUID var12 = UUID.randomUUID();
                  busy.put(var10, var12);
                  chain(var0, var3, var11, 0, var10, var12);
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void right(PlayerInteractEntityEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND && id(var1.getRightClicked()) != null) {
         var1.setCancelled(true);
         click(var1.getPlayer(), var1.getRightClicked(), "RIGHT_CLICK");
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void left(PrePlayerAttackEntityEvent var1) {
      if (id(var1.getAttacked()) != null) {
         var1.setCancelled(true);
         click(var1.getPlayer(), var1.getAttacked(), "LEFT_CLICK");
      }
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void chunk(ChunkLoadEvent var1) {
      Bukkit.getScheduler().runTask(plugin, () -> reconcile());
   }

   @EventHandler
   public void available(PlayerCommandSendEvent var1) {
      if (!admin(var1.getPlayer())) {
         var1.getCommands().removeIf(var0 -> var0.equalsIgnoreCase("adminnpc") || var0.toLowerCase(Locale.ROOT).endsWith(":adminnpc"));
      }
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      String var2 = var1.getPlayer().getUniqueId() + ":";
      cooldowns.keySet().removeIf(var1x -> var1x.startsWith(var2));
      busy.keySet().removeIf(var1x -> var1x.startsWith(var2));

      for (String var4 : new ArrayList<>(spawned.keySet())) {
         if (var4.endsWith("@" + var1.getPlayer().getUniqueId())) {
            remove(var4);
         }
      }
   }

   static String find(String var0) {
      ConfigurationSection var1 = config.getConfigurationSection("npcs");
      return var1 == null
         ? null
         : var1.getKeys(false)
            .stream()
            .filter(var2 -> var2.equals(var0) || var1.getString(var2 + ".name", var2).equalsIgnoreCase(var0))
            .findFirst()
            .orElse(null);
   }

   static void save(YamlConfiguration var0) throws Exception {
      LuxuryAccounts582.atomic(var0, path);
      config = var0;
      removeAll();
      reconcile();
   }

   static YamlConfiguration copy() throws Exception {
      YamlConfiguration var0 = new YamlConfiguration();
      var0.loadFromString(config.saveToString());
      return var0;
   }

   static boolean admin(CommandSender var0) {
      return var0.hasPermission("tpodcore.npc.admin") || var0 instanceof Player var1 && Features607.admin(var1);
   }

   static void say(CommandSender var0, String var1) {
      var0.sendMessage(Pets608.text(var1));
   }

   static void position(ConfigurationSection var0, Location var1) {
      var0.set("location.world", var1.getWorld().getName());
      var0.set("location.x", var1.getX());
      var0.set("location.y", var1.getY());
      var0.set("location.z", var1.getZ());
      var0.set("location.yaw", var1.getYaw());
      var0.set("location.pitch", var1.getPitch());
   }

   static void validate(YamlConfiguration var0) throws Exception {
      ConfigurationSection var1 = var0.getConfigurationSection("npcs");
      if (var1 != null && !var1.getKeys(false).isEmpty()) {
         NpcImport654.Plan var2 = NpcImport654.plan(var0, plugin.getDataFolder().toPath().getParent().resolve("FancyNpcs"), Map.of());
         if (!var2.problems().isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", var2.problems()));
         }

         for (String var4 : var1.getKeys(false)) {
            ConfigurationSection var5 = var1.getConfigurationSection(var4);
            if (!mirror(var5)) {
               profile(var5);
            }
         }
      }
   }

   static void command(CommandSender var0, String[] var1) {
      if (!admin(var0)) {
         say(var0, "&cDafür hast du keine Berechtigung.");
      } else {
         try {
            if (var1.length == 0) {
               say(
                  var0,
                  "&e/adminnpc list | status | importfancy [confirm] | reload\n&e/adminnpc create <Name> | move <Name> | skin <Name> <Spieler>\n&e/adminnpc name <Name> <Anzeigename>\n&e/adminnpc action <Name> left|right|any player|console|message|menu <Text>\n&e/adminnpc delete <Name> confirm"
               );
               return;
            }

            String var2 = var1[0].toLowerCase(Locale.ROOT);
            if (var2.equals("status") || var2.equals("diagnose")) {
               ConfigurationSection var18 = config.getConfigurationSection("npcs");
               int var21 = var18 == null ? 0 : var18.getKeys(false).size();
               say(
                  var0,
                  "&eTPoD-NPCs: &f"
                     + var21
                     + " gespeichert, "
                     + loaded()
                     + " gültige/geladene Kopien. &7FancyNpcs: "
                     + (fancy() ? "aktiv; TPoD-NPCs pausieren" : "nicht aktiv")
               );
               if (var21 == 0) {
                  Path var25 = plugin.getDataFolder().toPath().getParent().resolve("FancyNpcs/npcs.yml");
                  if (Files.isRegularFile(var25)) {
                     YamlConfiguration var29 = new YamlConfiguration();
                     var29.load(var25.toFile());
                     ConfigurationSection var34 = var29.getConfigurationSection("npcs");
                     say(
                        var0,
                        "&eFancyNpcs-Quelldatei vorhanden: &f"
                           + (var34 == null ? 0 : var34.getKeys(false).size())
                           + " NPCs. &e/adminnpc importfancy &7prüft die Übernahme."
                     );
                  } else {
                     say(var0, "&cKeine FancyNpcs-Quelldatei gefunden. Bitte den ursprünglichen Datenordner wiederherstellen, nicht neue NPCs erfinden.");
                  }

                  return;
               }

               if (!config.getBoolean("enabled", true)) {
                  say(var0, "&cDie TPoD-NPCs sind in mannequins.yml ausgeschaltet.");
               }

               for (String var28 : var18.getKeys(false)) {
                  ConfigurationSection var33 = var18.getConfigurationSection(var28);
                  Location var37 = location(var33);
                  String var39 = !var33.getBoolean("spawnEntity", true)
                     ? "Ausgeblendet (spawnEntity=false)"
                     : (
                        var37 == null
                           ? "Welt nicht geladen: " + var33.getString("location.world")
                           : (
                              !var37.getWorld().isChunkLoaded(var37.getBlockX() >> 4, var37.getBlockZ() >> 4)
                                 ? "Bereich nicht geladen; zum NPC-Standort gehen"
                                 : (
                                    var33.getDouble("visibility_distance", 48.0) <= 0.0
                                       ? "Sichtweite 0; ausgeblendet"
                                       : (
                                          mirror(var33)
                                             ? mirrorState(var28)
                                             : (spawned.containsKey(var28) && spawned.get(var28).isValid() ? "geladen" : state(var28))
                                       )
                                 )
                           )
                     );
                  say(var0, "&8• &f" + var33.getString("name", var28) + " &8– &7" + var39);
               }

               return;
            }

            if (var2.equals("list")) {
               ConfigurationSection var17 = config.getConfigurationSection("npcs");
               say(
                  var0,
                  "&eTPoD NPCs: &f"
                     + (
                        var17 == null
                           ? "keine"
                           : String.join(", ", var17.getKeys(false).stream().map(var1x -> var17.getString(var1x + ".name", var1x)).toList())
                     )
                     + (fancy() ? " &7(FancyNpcs ist noch aktiv; native NPCs pausieren.)" : "")
               );
               return;
            }

            if (var2.equals("importfancy")) {
               if (var1.length <= 2 && (var1.length != 2 || var1[1].equalsIgnoreCase("confirm"))) {
                  Path var16 = plugin.getDataFolder().toPath().getParent().resolve("FancyNpcs");
                  Path var20 = var16.resolve("npcs.yml");
                  if (!Files.isRegularFile(var20)) {
                     throw new IllegalArgumentException("plugins/FancyNpcs/npcs.yml wurde nicht gefunden.");
                  }

                  YamlConfiguration var23 = new YamlConfiguration();
                  var23.load(var20.toFile());
                  NpcImport654.Plan var27 = NpcImport654.plan(var23, var16, NpcImport654.liveSkins());
                  if (var27.problems().isEmpty()) {
                     if (var1.length == 1) {
                        say(var0, "&a" + var27.count() + " NPCs geprüft. &e/adminnpc importfancy confirm &7übernimmt sie. FancyNpcs-Dateien bleiben erhalten.");
                        return;
                     }

                     ConfigurationSection var32 = config.getConfigurationSection("npcs");
                     if (var32 != null && !var32.getKeys(false).isEmpty()) {
                        throw new IllegalArgumentException("Es gibt bereits TPoD-NPCs; nichts wurde überschrieben.");
                     }

                     Path var36 = plugin.getDataFolder().toPath().resolve("npc-import-backup654");
                     Files.createDirectories(var36);
                     if (!Files.exists(var36.resolve("npcs.yml"))) {
                        Files.copy(var20, var36.resolve("npcs.yml"));
                     }

                     if (Files.exists(path) && !Files.exists(var36.resolve("mannequins.yml"))) {
                        Files.copy(path, var36.resolve("mannequins.yml"));
                     }

                     YamlConfiguration var38 = var27.config();
                     NpcMenus658.migrate(var38);
                     save(var38);
                     say(
                        var0,
                        "&a" + var27.count() + " NPCs übernommen. &7Jetzt Server stoppen, nur FancyNpcs-JAR herausnehmen und starten. Datenordner behalten."
                     );
                     return;
                  }

                  say(var0, "&cÜbernahme nicht durchgeführt. Bitte diese Punkte zuerst klären:");

                  for (String var35 : var27.problems()) {
                     say(var0, "&8• &c" + var35);
                  }

                  return;
               }

               throw new IllegalArgumentException("Benutze /adminnpc importfancy [confirm]");
            }

            if (var2.equals("reload")) {
               YamlConfiguration var15 = new YamlConfiguration();
               var15.load(path.toFile());
               NpcMenus658.migrate(var15);
               ConfigurationSection var19 = var15.getConfigurationSection("npcs");
               if (var19 != null) {
                  for (String var26 : var19.getKeys(false)) {
                     NpcSpawn660.ensureAction(var19.getConfigurationSection(var26));
                  }
               }

               validate(var15);
               save(var15);
               say(var0, "&aTPoD-NPCs neu geladen.");
               return;
            }

            if (!(var0 instanceof Player var3)) {
               throw new IllegalArgumentException("Diese Änderung bitte im Spiel ausführen.");
            }

            if (var1.length < 2) {
               throw new IllegalArgumentException("NPC-Name fehlt.");
            }

            String var4 = var1[1];
            YamlConfiguration var5 = copy();
            String var6 = find(var4);
            if (var2.equals("create")) {
               if (var6 != null) {
                  throw new IllegalArgumentException("Dieser NPC existiert bereits.");
               }

               if (!var4.matches("[A-Za-z0-9_-]{1,32}")) {
                  throw new IllegalArgumentException("Benutze einen kurzen Namen ohne Leerzeichen.");
               }

               var6 = UUID.randomUUID().toString();
               ConfigurationSection var30 = var5.createSection("npcs." + var6);
               var30.set("name", var4);
               var30.set("displayName", var4);
               var30.set("spawnEntity", true);
               var30.set("attributes.pose", "STANDING");
               var30.set("visibility", "ALL");
               var30.set("visibility_distance", 48);
               var30.set("scale", 1);
               var30.set("skin.identifier", var3.getName());
               position(var30, var3.getLocation());
            } else {
               if (var6 == null) {
                  throw new IllegalArgumentException("Dieser NPC existiert nicht.");
               }

               ConfigurationSection var7 = var5.getConfigurationSection("npcs." + var6);
               switch (var2) {
                  case "move":
                     position(var7, var3.getLocation());
                     break;
                  case "name":
                     if (var1.length < 3) {
                        throw new IllegalArgumentException("Anzeigename fehlt.");
                     }

                     var7.set("displayName", String.join(" ", Arrays.copyOfRange(var1, 2, var1.length)));
                     break;
                  case "skin":
                     if (var1.length == 3 && NpcImport654.identity(var1[2])) {
                        var7.set("skin", null);
                        var7.set("skin.identifier", var1[2]);
                        break;
                     }

                     throw new IllegalArgumentException("Benutze einen Minecraft-Spielernamen oder eine UUID.");
                  case "delete":
                     if (var1.length == 3 && var1[2].equalsIgnoreCase("confirm")) {
                        var5.set("npcs." + var6, null);
                        break;
                     }

                     throw new IllegalArgumentException("Zum Löschen: /adminnpc delete " + var4 + " confirm");
                  case "action":
                     if (var1.length < 5) {
                        throw new IllegalArgumentException("Benutze /adminnpc action <Name> left|right|any player|console|message|menu <Text>");
                     }
                     String var10 = switch (var1[2]) {
                        case "left" -> "LEFT_CLICK";
                        case "right" -> "RIGHT_CLICK";
                        case "any" -> "ANY_CLICK";
                        default -> throw new IllegalArgumentException("Klicktyp: left, right oder any");
                     };

                     String var40 = switch (var1[3]) {
                        case "player" -> "player_command";
                        case "console" -> "console_command";
                        case "message" -> "message";
                        case "menu" -> "open_menu";
                        default -> throw new IllegalArgumentException("Aktion: player, console, message oder menu");
                     };
                     ConfigurationSection var42 = var7.getConfigurationSection("actions." + var10);
                     int var43 = var42 == null ? 1 : var42.getKeys(false).stream().mapToInt(Integer::parseInt).max().orElse(0) + 1;
                     var7.set("actions." + var10 + "." + var43 + ".action", var40);
                     var7.set("actions." + var10 + "." + var43 + ".value", String.join(" ", Arrays.copyOfRange(var1, 4, var1.length)));
                     break;
                  default:
                     throw new IllegalArgumentException("Benutze /adminnpc für die Befehle.");
               }
            }

            NpcSpawn660.ensureAction(var5.getConfigurationSection("npcs." + var6));
            validate(var5);
            save(var5);
            say(var0, "&aNPC gespeichert.");
         } catch (Exception var14) {
            say(var0, "&c" + (var14.getMessage() == null ? "NPC-Änderung fehlgeschlagen." : var14.getMessage()));
         }
      }
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      path = var0.getDataFolder().toPath().resolve("mannequins.yml");

      try {
         config = new YamlConfiguration();
         if (Files.exists(path)) {
            config.load(path.toFile());
         } else {
            config.set("enabled", true);
            config.set("format", 654);
            LuxuryAccounts582.atomic(config, path);
         }

         NpcMenus658.migrateFile(var0, path, config);
         NpcLabels659.migrate(path, config);
         NpcSpawn660.migrate(path, config);
         NpcSpawn660.repairMissing(path, config);
         validate(config);
         PluginCommand var1 = var0.getCommand("adminnpc");
         var1.setPermission(null);
         var1.setExecutor((var0x, var1x, var2x, var3) -> {
            command(var0x, var3);
            return true;
         });
         var1.setTabCompleter(
            (var0x, var1x, var2x, var3) -> {
               if (!admin(var0x)) {
                  return List.of();
               }

               List var4 = var3.length == 1
                  ? List.of("list", "status", "importfancy", "reload", "create", "move", "name", "skin", "action", "delete")
                  : (
                     var3.length == 2 && var3[0].equalsIgnoreCase("importfancy")
                        ? List.of("confirm")
                        : (
                           var3.length == 2 && config.getConfigurationSection("npcs") != null
                              ? config.getConfigurationSection("npcs").getKeys(false).stream().map(var0xx -> node(var0xx).getString("name", var0xx)).toList()
                              : List.of()
                        )
                  );
               String var5 = var3.length == 0 ? "" : var3[var3.length - 1].toLowerCase(Locale.ROOT);
               return var4.stream().filter(var1xx -> var1xx.toLowerCase(Locale.ROOT).startsWith(var5)).toList();
            }
         );
         var0.getConfig().set("rank-benefits.commands.adminnpc.minimum-rank", "admin");
         var0.getConfig().set("rank-benefits.commands.adminnpc.prepared-only", false);
         listener = new NpcMannequins654();
         Bukkit.getPluginManager().registerEvents(listener, var0);
         NpcMenus658.retire(var0);
         Bukkit.getScheduler().runTask(var0, () -> NpcMenus658.retire(var0));
         Bukkit.getScheduler().runTaskLater(var0, () -> NpcMenus658.retire(var0), 40L);
         worldGuard();
         timer = Bukkit.getScheduler().runTaskTimer(var0, () -> reconcile(), 40L, 10L);
         labelTimer = Bukkit.getScheduler().runTaskTimer(var0, NpcMannequins654::labels, 40L, 2L);
      } catch (Exception var2) {
         var0.getLogger().log(Level.SEVERE, "TPoD-Mannequins konnten nicht eingerichtet werden", var2);
      }
   }

   static void close() {
      if (wgBridgeActive) {
         try {
            NpcWorldGuard657.close();
         } catch (RuntimeException | LinkageError var1) {
            if (plugin != null) {
               plugin.getLogger().warning("TPoD-NPC WorldGuard-Anbindung konnte nicht zurückgesetzt werden: " + var1);
            }
         }

         wgBridgeActive = false;
      }

      spawning.remove();
      if (labelTimer != null) {
         labelTimer.cancel();
      }

      labelTimer = null;
      labelFrame = 0L;
      if (timer != null) {
         timer.cancel();
      }

      timer = null;
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      removeAll();
      cooldowns.clear();
      config = null;
      plugin = null;
   }
}
