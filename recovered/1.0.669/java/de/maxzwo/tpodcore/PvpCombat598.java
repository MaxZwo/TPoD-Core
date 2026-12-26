package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.bukkit.util.Vector;

public final class PvpCombat598 implements Listener {
   static JavaPlugin plugin;
   static PvpCombat598 listener;
   static BukkitTask ticker;
   static Path file;
   static YamlConfiguration cfg;
   static final Map<UUID, Integer> sessionKills = new HashMap<>();
   static final long TIMEOUT = 30000L;
   static final Map<UUID, Map<UUID, Long>> opponents = new HashMap<>();
   static final Map<UUID, Integer> streaks = new HashMap<>();
   static final Map<UUID, String> lastKills = new HashMap<>();
   static final Map<UUID, Long> notices = new HashMap<>();
   static final Map<UUID, Long> pushes = new HashMap<>();
   static boolean regionWarning;
   static int pulse;
   static final Map<UUID, PvpCombat598.Anchor> anchors = new HashMap<>();
   static final Set<UUID> correcting = new HashSet<>();
   static final Set<UUID> red = new HashSet<>();
   static final Map<Scoreboard, Map<UUID, String>> previousTeams = new IdentityHashMap<>();
   static final Set<String> ESCAPE = Set.of(
      "spawn",
      "lobby",
      "hub",
      "pvp",
      "farmwelt",
      "farmworld",
      "plotwelt",
      "plotworld",
      "mvtp",
      "mv",
      "multiverse",
      "tp",
      "teleport",
      "tpa",
      "tpahere",
      "tpaccept",
      "tpyes",
      "back",
      "home",
      "homes",
      "sethome",
      "warp",
      "warps",
      "rtp",
      "p",
      "plot",
      "plots",
      "p2",
      "server",
      "survival",
      "bauwelt",
      "afk",
      "tpodcorepvpjoin"
   );

   public static void install(JavaPlugin var0) {
      if (listener == null) {
         plugin = var0;

         try {
            file = var0.getDataFolder().toPath().resolve("pvp-combat.yml");
            cfg = YamlConfiguration.loadConfiguration(file.toFile());
            cfg.addDefault("world", "PVP");
            cfg.addDefault("combat-seconds", 30);
            cfg.addDefault("lock-regions", true);
            cfg.addDefault("lock-world-exit", true);
            lobbyDefaults();
            cfg.options().copyDefaults(true);
            ConfigurationSection var1 = cfg.getConfigurationSection("players");
            if (var1 != null) {
               for (String var3 : var1.getKeys(false)) {
                  try {
                     UUID var4 = UUID.fromString(var3);
                  } catch (IllegalArgumentException var6) {
                     continue;
                  }

                  cfg.set("players." + var3 + ".streak", null);
                  String var5 = cfg.getString("players." + var3 + ".last-kill");
                  cfg.set("players." + var3 + ".last-kill", null);
               }
            }

            cfg.save(file.toFile());
            listener = new PvpCombat598();
            command();
            Bukkit.getScheduler().runTaskLater(var0, PvpCombat598::command, 20L);
            Bukkit.getPluginManager().registerEvents(listener, var0);
            ticker = Bukkit.getScheduler().runTaskTimer(var0, PvpCombat598::tick, 2L, 2L);
            var0.getLogger().info("PvP-Kampfanzeige und WorldGuard-Kampfgrenzen geladen.");
         } catch (Exception var7) {
            var0.getLogger().log(Level.SEVERE, "PvP-Kampfsystem konnte nicht starten", var7);
            close();
         }
      }
   }

   static boolean pvp(World var0) {
      return var0 != null && var0.getName().equalsIgnoreCase(cfg.getString("world", "PVP"));
   }

   static void tag(UUID var0, UUID var1, long var2) {
      if (!var0.equals(var1)) {
         long var4 = var2 + Math.max(1, cfg.getInt("combat-seconds", 30)) * 1000L;
         opponents.computeIfAbsent(var0, var0x -> new HashMap<>()).put(var1, var4);
         opponents.computeIfAbsent(var1, var0x -> new HashMap<>()).put(var0, var4);
         anchor(Bukkit.getPlayer(var0));
         anchor(Bukkit.getPlayer(var1));
      }
   }

   static boolean fighting(UUID var0, long var1) {
      Map var3 = opponents.get(var0);
      if (var3 == null) {
         return false;
      } else {
         var3.entrySet().removeIf(var2 -> (Long)var2.getValue() <= var1);
         if (var3.isEmpty()) {
            opponents.remove(var0);
            return false;
         } else {
            return true;
         }
      }
   }

   static void clear(UUID var0) {
      anchors.remove(var0);
      opponents.remove(var0);

      for (Map var2 : opponents.values()) {
         var2.remove(var0);
      }

      opponents.entrySet().removeIf(var0x -> var0x.getValue().isEmpty());
   }

   static Player attacker(Entity var0) {
      if (var0 instanceof Player var4) {
         return var4;
      } else {
         return var0 instanceof Projectile var1 && var1.getShooter() instanceof Player var2 ? var2 : null;
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void hit(EntityDamageByEntityEvent var1) {
      if (!(var1.getFinalDamage() <= 0.0) && var1.getEntity() instanceof Player var2 && pvp(var2.getWorld())) {
         Player var4 = attacker(var1.getDamager());
         if (var4 != null && pvp(var4.getWorld()) && !var4.getUniqueId().equals(var2.getUniqueId())) {
            tag(var2.getUniqueId(), var4.getUniqueId(), System.currentTimeMillis());
            show(var2);
            show(var4);
         }
      }
   }

   static void killed(UUID var0, UUID var1, String var2) {
      clear(var0);
      streaks.put(var0, 0);
      if (var1 != null && !var1.equals(var0)) {
         streaks.merge(var1, 1, Integer::sum);
         sessionKills.merge(var1, 1, Integer::sum);
         lastKills.put(var1, var2);
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void died(PlayerDeathEvent var1) {
      Player var2 = var1.getEntity();
      if (pvp(var2.getWorld())) {
         var1.deathMessage(null);
         Player var3 = var2.getKiller();
         killed(var2.getUniqueId(), var3 != null && pvp(var3.getWorld()) ? var3.getUniqueId() : null, var2.getName());
         applyGlow(var2);
         save();
         Bukkit.getScheduler().runTask(plugin, () -> {
            if (var3 != null && var3.isOnline() && pvp(var3.getWorld())) {
               applyGlow(var3);
               show(var3);
            }
         });
      }
   }

   static String bar(UUID var0, long var1) {
      String var3 = Integer.toString(sessionKills.getOrDefault(var0, 0));
      String var4 = lastKills.getOrDefault(var0, "/");
      if (var3.equals("0")) {
         var4 = "/";
      }

      return "&7Kills: &b"
         + var3
         + " &8| &7Streak: &b"
         + streaks.getOrDefault(var0, 0)
         + " &8| &7Letzter Kill: &b"
         + var4
         + " &8| &7Im Kampf: "
         + (fighting(var0, var1) ? "&aJa" : "&cNein");
   }

   static void show(Player var0) {
      var0.sendActionBar(SpecialRewards576.text(bar(var0.getUniqueId(), System.currentTimeMillis())));
   }

   static void tick() {
      long var0 = System.currentTimeMillis();

      for (UUID var3 : new ArrayList<>(opponents.keySet())) {
         if (!fighting(var3, var0)) {
            anchors.remove(var3);
         }
      }

      boolean var5 = ++pulse % 5 == 0;

      for (Player var4 : Bukkit.getOnlinePlayers()) {
         if (pvp(var4.getWorld()) && !var4.isDead()) {
            guard(var4);
            applyGlow(var4);
            if (var5) {
               show(var4);
            }
         }
      }
   }

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return Vote552.call(var0, var1, var2);
   }

   static Object stat(ClassLoader var0, String var1, String var2, Object... var3) throws Exception {
      Class var4 = Class.forName(var1, true, var0);

      for (Method var8 : var4.getMethods()) {
         if (var8.getName().equals(var2) && var8.getParameterCount() == var3.length) {
            try {
               return var8.invoke(null, var3);
            } catch (IllegalArgumentException var10) {
            }
         }
      }

      throw new NoSuchMethodException(var1 + "." + var2);
   }

   static Set<String> regions(Location var0) throws Exception {
      Plugin var1 = Bukkit.getPluginManager().getPlugin("WorldGuard");
      if (var1 != null && var1.isEnabled()) {
         ClassLoader var2 = var1.getClass().getClassLoader();
         Object var3 = stat(var2, "com.sk89q.worldguard.WorldGuard", "getInstance");
         Object var4 = call(call(var3, "getPlatform"), "getRegionContainer");
         Object var5 = stat(var2, "com.sk89q.worldedit.bukkit.BukkitAdapter", "adapt", var0.getWorld());
         Object var6 = call(var4, "get", var5);
         if (var6 == null) {
            return Set.of();
         }

         Object var7 = stat(var2, "com.sk89q.worldedit.math.BlockVector3", "at", var0.getBlockX(), var0.getBlockY(), var0.getBlockZ());
         Object var8 = call(var6, "getApplicableRegions", var7);
         TreeSet var9 = new TreeSet();

         for (Object var11 : (Iterable)var8) {
            String var12 = call(var11, "getId").toString();
            if (!var12.equals("__global__")) {
               var9.add(var12);
            }
         }

         return var9;
      } else {
         return null;
      }
   }

   static boolean boundary(Set<String> var0, Set<String> var1) {
      return var0 != null && var1 != null && !var0.equals(var1);
   }

   static void anchor(Player var0) {
      if (var0 != null && pvp(var0.getWorld()) && !anchors.containsKey(var0.getUniqueId())) {
         try {
            Set var1 = regions(var0.getLocation());
            if (var1 != null) {
               anchors.put(var0.getUniqueId(), new PvpCombat598.Anchor(Set.copyOf(var1), var0.getLocation().clone()));
            }
         } catch (Exception var2) {
            warnRegions(var2);
         }
      }
   }

   static void warnRegions(Exception var0) {
      if (!regionWarning) {
         regionWarning = true;
         plugin.getLogger().log(Level.WARNING, "PvP: WorldGuard-Kampfgrenzen konnten nicht geprüft werden.", var0);
      }
   }

   static boolean fits(Location var0, Set<String> var1) throws Exception {
      for (double[] var5 : new double[][]{{0.0, 0.0}, {0.4, 0.0}, {-0.4, 0.0}, {0.0, 0.4}, {0.0, -0.4}}) {
         Set var6 = regions(var0.clone().add(var5[0], 0.0, var5[1]));
         if (var6 == null) {
            return true;
         }

         if (!var6.equals(var1)) {
            return false;
         }
      }

      return true;
   }

   static boolean pathFits(Location var0, Location var1, Set<String> var2) throws Exception {
      double var3 = var0.distance(var1);
      int var5 = Math.max(1, Math.min(128, (int)Math.ceil(var3 / 0.3)));

      for (int var6 = 1; var6 <= var5; var6++) {
         Location var7 = var0.clone().add(var1.toVector().subtract(var0.toVector()).multiply((double)var6 / var5));
         if (!fits(var7, var2)) {
            return false;
         }
      }

      return true;
   }

   static boolean locked(Player var0, Location var1, Location var2) {
      if (var2 == null
         || var0.isDead()
         || correcting.contains(var0.getUniqueId())
         || !pvp(var1.getWorld())
         || !fighting(var0.getUniqueId(), System.currentTimeMillis())) {
         return false;
      }

      if (!var1.getWorld().equals(var2.getWorld())) {
         return cfg.getBoolean("lock-world-exit", true);
      }

      if (!cfg.getBoolean("lock-regions", true)) {
         return false;
      }

      try {
         PvpCombat598.Anchor var3 = anchors.get(var0.getUniqueId());
         Set var4 = var3 == null ? regions(var1) : var3.regions;
         if (var4 == null) {
            return false;
         }

         if (var3 == null) {
            anchors.put(var0.getUniqueId(), new PvpCombat598.Anchor(Set.copyOf(var4), var1.clone()));
         }

         return !pathFits(var1, var2, var4);
      } catch (Exception var5) {
         warnRegions(var5);
         return true;
      }
   }

   static Location safe(Player var0, Location var1) {
      PvpCombat598.Anchor var2 = anchors.get(var0.getUniqueId());
      Location var3 = var2 == null ? var1.clone() : var2.safe.clone();
      var3.setYaw(var0.getLocation().getYaw());
      var3.setPitch(var0.getLocation().getPitch());
      return var3;
   }

   static void correct(Player var0, Location var1) {
      correcting.add(var0.getUniqueId());

      try {
         var0.teleport(var1, TeleportCause.PLUGIN);
      } finally {
         correcting.remove(var0.getUniqueId());
      }
   }

   static void guard(Player var0) {
      if (fighting(var0.getUniqueId(), System.currentTimeMillis())) {
         PvpCombat598.Anchor var1 = anchors.get(var0.getUniqueId());
         if (var1 == null) {
            anchor(var0);
         } else {
            try {
               Location var2 = var0.getLocation();
               if (!var2.getWorld().equals(var1.safe.getWorld())) {
                  return;
               }

               if (!fits(var2, var1.regions)) {
                  Location var3 = safe(var0, var1.safe);
                  correct(var0, var3);
                  push(var0, var3, var2);
               } else {
                  anchors.put(var0.getUniqueId(), new PvpCombat598.Anchor(var1.regions, var2.clone()));
               }
            } catch (Exception var4) {
               warnRegions(var4);
               correct(var0, safe(var0, var1.safe));
            }
         }
      }
   }

   static void blocked(Player var0) {
      long var1 = System.currentTimeMillis();
      if (var1 - notices.getOrDefault(var0.getUniqueId(), 0L) >= 1500L) {
         notices.put(var0.getUniqueId(), var1);
         var0.sendMessage(SpecialRewards576.text("&cDu kannst während eines Kampfes keine andere Region betreten!"));
      }
   }

   static Vector pushVector(Location var0, Location var1) {
      Vector var2 = var0.toVector().subtract(var1.toVector()).setY(0);
      if (var2.lengthSquared() < 1.0E-6) {
         var2 = var0.getDirection().multiply(-1).setY(0);
      }

      if (var2.lengthSquared() < 1.0E-6) {
         var2.setZ(-1);
      }

      return var2.normalize().multiply(0.8).setY(0.28);
   }

   static void push(Player var0, Location var1, Location var2) {
      long var3 = System.currentTimeMillis();
      if (var3 - pushes.getOrDefault(var0.getUniqueId(), 0L) >= 120L) {
         pushes.put(var0.getUniqueId(), var3);
         Vector var5 = pushVector(var1, var2);
         Bukkit.getScheduler()
            .runTask(
               plugin,
               () -> {
                  if (var0.isOnline()
                     && var0.getWorld().equals(var1.getWorld())
                     && var0.getLocation().distanceSquared(var1) < 16.0
                     && fighting(var0.getUniqueId(), System.currentTimeMillis())) {
                     var0.setVelocity(var5);
                  }
               }
            );
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void move(PlayerMoveEvent var1) {
      if (!(var1 instanceof PlayerTeleportEvent)) {
         if (locked(var1.getPlayer(), var1.getFrom(), var1.getTo())) {
            Location var2 = var1.getTo();
            Location var3 = safe(var1.getPlayer(), var1.getFrom());
            var1.setTo(var3);
            push(var1.getPlayer(), var3, var2);
            blocked(var1.getPlayer());
         } else if (anchors.containsKey(var1.getPlayer().getUniqueId())) {
            PvpCombat598.Anchor var4 = anchors.get(var1.getPlayer().getUniqueId());
            anchors.put(var1.getPlayer().getUniqueId(), new PvpCombat598.Anchor(var4.regions, var1.getTo().clone()));
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void verifyMove(PlayerMoveEvent var1) {
      if (!(var1 instanceof PlayerTeleportEvent) && fighting(var1.getPlayer().getUniqueId(), System.currentTimeMillis())) {
         Bukkit.getScheduler().runTask(plugin, () -> {
            if (var1.getPlayer().isOnline() && !var1.getPlayer().isDead()) {
               guard(var1.getPlayer());
            }
         });
      }
   }

   static boolean chorusBlocked(Player var0) {
      return pvp(var0.getWorld()) && fighting(var0.getUniqueId(), System.currentTimeMillis());
   }

   static void chorusNo(Player var0) {
      long var1 = System.currentTimeMillis();
      if (var1 - notices.getOrDefault(var0.getUniqueId(), 0L) >= 1500L) {
         notices.put(var0.getUniqueId(), var1);
         var0.sendMessage(SpecialRewards576.text("&cDu kannst während eines Kampfes keine Chorusfrüchte benutzen!"));
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void consume(PlayerItemConsumeEvent var1) {
      if (var1.getItem().getType() == Material.CHORUS_FRUIT && chorusBlocked(var1.getPlayer())) {
         var1.setCancelled(true);
         chorusNo(var1.getPlayer());
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void teleport(PlayerTeleportEvent var1) {
      if (!correcting.contains(var1.getPlayer().getUniqueId())) {
         PvpCombat598.Anchor var2 = anchors.get(var1.getPlayer().getUniqueId());
         if (var1.getCause() != TeleportCause.PLUGIN
            || var2 == null
            || var1.getTo() == null
            || !var1.getTo().getWorld().equals(var2.safe.getWorld())
            || !(var1.getTo().distanceSquared(var2.safe) < 0.01)) {
            if (chorusBlocked(var1.getPlayer()) && !var1.getPlayer().isDead() && Set.of("COMMAND", "PLUGIN").contains(var1.getCause().name())) {
               var1.setCancelled(true);
               blocked(var1.getPlayer());
            } else if (Set.of("CHORUS_FRUIT", "CONSUMABLE_EFFECT").contains(var1.getCause().name()) && chorusBlocked(var1.getPlayer())) {
               var1.setCancelled(true);
               chorusNo(var1.getPlayer());
            } else {
               if (locked(var1.getPlayer(), var1.getFrom(), var1.getTo())) {
                  var1.setCancelled(true);
                  blocked(var1.getPlayer());
               }
            }
         }
      }
   }

   static void lobbyDefaults() {
      String[] var0 = new String[]{"PVP", "-56.5", "111", "44.5", "0", "0"};

      try {
         YamlConfiguration var1 = YamlConfiguration.loadConfiguration(plugin.getDataFolder().toPath().resolve("portals.yml").toFile());
         String var2 = var1.getString("Lobby.lobby_to_pvp.teleport");
         if (var2 != null && var2.split(";").length == 6) {
            var0 = var2.split(";");
         }

         cfg.addDefault("lobby.world", var0[0]);
         String[] var3 = new String[]{"x", "y", "z", "yaw", "pitch"};

         for (int var4 = 0; var4 < 5; var4++) {
            cfg.addDefault("lobby." + var3[var4], Double.parseDouble(var0[var4 + 1]));
         }
      } catch (Exception var5) {
         cfg.addDefault("lobby.world", "PVP");
         cfg.addDefault("lobby.x", -56.5);
         cfg.addDefault("lobby.y", 111);
         cfg.addDefault("lobby.z", 44.5);
         cfg.addDefault("lobby.yaw", 0);
         cfg.addDefault("lobby.pitch", 0);
      }
   }

   static Location lobby() {
      World var0 = Bukkit.getWorld(cfg.getString("lobby.world", "PVP"));
      return var0 == null
         ? null
         : new Location(
            var0,
            cfg.getDouble("lobby.x", -56.5),
            cfg.getDouble("lobby.y", 111.0),
            cfg.getDouble("lobby.z", 44.5),
            (float)cfg.getDouble("lobby.yaw", 0.0),
            (float)cfg.getDouble("lobby.pitch", 0.0)
         );
   }

   static void join(Player var0) {
      if (fighting(var0.getUniqueId(), System.currentTimeMillis())) {
         var0.sendMessage(SpecialRewards576.text("&cDu kannst dich während eines Kampfes nicht zur PvP-Lobby teleportieren!"));
      } else {
         Location var1 = lobby();
         if (var1 == null) {
            var0.sendMessage(SpecialRewards576.text("&cDie PvP-Lobby ist gerade nicht verfügbar."));
            SpecialRewards576.no(var0);
         } else {
            if (var0.teleport(var1, TeleportCause.COMMAND)) {
               SpecialRewards576.title(var0, "&4&l►", "&7&oZu PvP teleportiert...");
               var0.playSound(var0.getLocation(), "entity.enderman.teleport", 1.0F, 1.0F);
            }
         }
      }
   }

   static void command() {
      PluginCommand var0 = plugin.getCommand("pvp");
      if (var0 == null) {
         throw new IllegalStateException("/pvp fehlt in plugin.yml");
      }

      var0.setPermission(null);
      var0.setExecutor((var0x, var1, var2x, var3) -> {
         if (var0x instanceof Player var4) {
            join(var4);
         }

         return true;
      });
      var0.setTabCompleter((var0x, var1, var2x, var3) -> List.of());
      Bukkit.getCommandMap().getKnownCommands().put("pvp", var0);

      for (Player var2 : Bukkit.getOnlinePlayers()) {
         var2.updateCommands();
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void commands(PlayerCommandPreprocessEvent var1) {
      Player var2 = var1.getPlayer();
      if (pvp(var2.getWorld())) {
         String var3 = var1.getMessage().substring(1).trim();
         String var4 = var3.split(" +", 2)[0].toLowerCase(Locale.ROOT);
         var4 = var4.substring(var4.lastIndexOf(58) + 1);
         String var5 = var4;
         Command var6 = Bukkit.getCommandMap().getCommand(var4);
         if (var6 != null) {
            var5 = var6.getName().toLowerCase(Locale.ROOT);
         }

         if (!var4.equals("glow") && !var5.equals("glow")) {
            if (fighting(var2.getUniqueId(), System.currentTimeMillis()) && (ESCAPE.contains(var4) || ESCAPE.contains(var5))) {
               var1.setCancelled(true);
               var2.sendMessage(SpecialRewards576.text("&cDu kannst diesen Befehl während eines Kampfes nicht benutzen!"));
            }
         } else {
            var1.setCancelled(true);
            var2.sendMessage(SpecialRewards576.text("&cIm PvP ist nur der Killstreak-Glow verfügbar."));
         }
      }
   }

   static void resetSession(Player var0) {
      sessionKills.remove(var0.getUniqueId());
      lastKills.remove(var0.getUniqueId());
      resetStreak(var0);
   }

   static void resetStreak(Player var0) {
      streaks.remove(var0.getUniqueId());
      removeGlow(var0);
   }

   @EventHandler
   public void changed(PlayerChangedWorldEvent var1) {
      Player var2 = var1.getPlayer();
      resetSession(var2);
      clear(var2.getUniqueId());
      if (pvp(var2.getWorld())) {
         applyGlow(var2);
      } else {
         try {
            PlayerEffects503.power(var2, "glow", false);
         } catch (Exception var4) {
            plugin.getLogger().log(Level.WARNING, "Glow nach PvP-Wechsel", var4);
         }
      }

      save();
   }

   @EventHandler
   public void joined(PlayerJoinEvent var1) {
      Player var2 = var1.getPlayer();
      resetSession(var2);
      clear(var2.getUniqueId());
      if (pvp(var2.getWorld())) {
         applyGlow(var2);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void quit(PlayerQuitEvent var1) {
      Player var2 = var1.getPlayer();
      if (pvp(var2.getWorld()) && fighting(var2.getUniqueId(), System.currentTimeMillis()) && !var2.isDead()) {
         var2.setHealth(0.0);
      }

      resetSession(var2);
      clear(var2.getUniqueId());
      save();
   }

   static boolean redGlow(Player var0) {
      return cfg != null && pvp(var0.getWorld()) && !var0.isDead() && streaks.getOrDefault(var0.getUniqueId(), 0) >= 25 && !Staff523.active(var0);
   }

   public static boolean powerOverride(Object var0, String var1) {
      if (var0 instanceof Player var2 && var1.equals("glow") && cfg != null && pvp(var2.getWorld())) {
         applyGlow(var2);
         return true;
      } else {
         return false;
      }
   }

   public static String glowColor(String var0, Object var1) {
      return var1 instanceof Player var2 && cfg != null && pvp(var2.getWorld()) ? (redGlow(var2) ? "§c" : "§f") : var0;
   }

   public static boolean glowLabel(boolean var0, Object var1) {
      return var0 || var1 instanceof Player var2 && redGlow(var2);
   }

   static void teams(Player var0, boolean var1) {
      HashSet var2 = new HashSet();
      var2.add(var0.getScoreboard());

      for (Player var4 : Bukkit.getOnlinePlayers()) {
         var2.add(var4.getScoreboard());
      }

      if (!Bukkit.getPluginManager().isPluginEnabled("TAB")) {
         for (Scoreboard var10 : var2) {
            Map var5 = previousTeams.computeIfAbsent(var10, var0x -> new HashMap<>());
            Team var6 = var10.getTeam("tpod_pvp602");
            if (var1) {
               if (!var5.containsKey(var0.getUniqueId())) {
                  Team var7 = var10.getEntryTeam(var0.getName());
                  var5.put(var0.getUniqueId(), var7 == null ? "" : var7.getName());
               }

               if (var6 == null) {
                  var6 = var10.registerNewTeam("tpod_pvp602");
               }

               var6.setColor(ChatColor.RED);
               var6.addEntry(var0.getName());
            } else if (var5.containsKey(var0.getUniqueId())) {
               String var11 = (String)var5.remove(var0.getUniqueId());
               if (var6 != null && var6.hasEntry(var0.getName())) {
                  var6.removeEntry(var0.getName());
                  Team var8 = var10.getTeam(var11);
                  if (var8 != null) {
                     var8.addEntry(var0.getName());
                  }
               }

               if (var6 != null && var6.getSize() == 0) {
                  var6.unregister();
               }
            }
         }
      }
   }

   static void applyGlow(Player var0) {
      boolean var1 = redGlow(var0);
      Staff529.cancel(var0);
      boolean var2 = red.contains(var0.getUniqueId());
      if (var1 != var2) {
         if (var1) {
            red.add(var0.getUniqueId());
         } else {
            red.remove(var0.getUniqueId());
         }

         RankBadges490.refresh();

         try {
            if (var1) {
               Staff528.prepare(var0);
            }

            teams(var0, var1);
         } catch (Exception var4) {
            plugin.getLogger().log(Level.WARNING, "PvP-Glow-Farbe", var4);
         }
      }

      if (var0.isGlowing() != var1) {
         var0.setGlowing(var1);
      }
   }

   static void removeGlow(Player var0) {
      boolean var1 = red.remove(var0.getUniqueId());
      Staff529.cancel(var0);
      if (var1 || pvp(var0.getWorld())) {
         var0.setGlowing(false);
      }

      try {
         teams(var0, false);
      } catch (Exception var3) {
         plugin.getLogger().log(Level.WARNING, "PvP-Glow entfernen", var3);
      }

      if (var1) {
         RankBadges490.refresh();
      }
   }

   static void save() {
      if (cfg != null && file != null) {
         try {
            HashSet var0 = new HashSet<>(streaks.keySet());
            var0.addAll(lastKills.keySet());

            for (UUID var2 : var0) {
               cfg.set("players." + var2 + ".streak", null);
               cfg.set("players." + var2 + ".last-kill", null);
            }

            Path var5 = file.resolveSibling(file.getFileName() + ".tmp");
            cfg.save(var5.toFile());

            try {
               Files.move(var5, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException var3) {
               Files.move(var5, file, StandardCopyOption.REPLACE_EXISTING);
            }
         } catch (Exception var4) {
            plugin.getLogger().log(Level.SEVERE, "PvP-Kampfstatistiken konnten nicht gespeichert werden", var4);
         }
      }
   }

   public static void close() {
      for (Player var1 : Bukkit.getOnlinePlayers()) {
         if (red.contains(var1.getUniqueId())) {
            removeGlow(var1);
         }
      }

      if (ticker != null) {
         ticker.cancel();
      }

      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      save();
      ticker = null;
      listener = null;
      opponents.clear();
      streaks.clear();
      sessionKills.clear();
      lastKills.clear();
      notices.clear();
      regionWarning = false;
      pushes.clear();
      anchors.clear();
      correcting.clear();
      red.clear();
      previousTeams.clear();
      pulse = 0;
      plugin = null;
      cfg = null;
      file = null;
   }

   record Anchor(Set<String> regions, Location safe) {
   }
}
