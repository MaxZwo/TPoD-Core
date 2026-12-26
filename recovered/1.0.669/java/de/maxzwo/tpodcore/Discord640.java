package de.maxzwo.tpodcore;

import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

final class Discord640 implements Listener {
   static final Discord640.Codes codes = new Discord640.Codes();
   static JavaPlugin plugin;
   static YamlConfiguration config;
   static Path configPath;
   static volatile Discord640.Bridge bridge;
   static BukkitTask timer;
   static Discord640 listener;
   static final Map<UUID, String> nameCache = new ConcurrentHashMap<>();
   static final Map<UUID, String> rankCache = new ConcurrentHashMap<>();

   static String rank(String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT).replace("+", "plus").replaceAll("[^a-z]", "");

      return switch (var1) {
         case "owner", "op" -> "inhaber";
         case "default" -> "spieler";
         case "jrsup", "juniorsupporter" -> "jrsupporter";
         default -> var1;
      };
   }

   static void tell(UUID var0, String var1) {
      if (plugin != null && plugin.isEnabled()) {
         Bukkit.getScheduler().runTask(plugin, () -> {
            Player var2 = Bukkit.getPlayer(var0);
            if (var2 != null) {
               var2.sendMessage(Pets608.text(var1));
            }
         });
      }
   }

   static void execute(Player var0, String[] var1) {
      if (var1.length == 0) {
         String var6 = config.getString("invite-url", "");
         var0.sendMessage(Pets608.text("&8► &eUnser Discord: &b" + var6).clickEvent(ClickEvent.openUrl(var6)));
      } else if (var1.length == 1 && Set.of("verify", "unverify").contains(var1[0].toLowerCase(Locale.ROOT))) {
         Discord640.Bridge var2 = bridge;
         if (var2 != null && var2.ready()) {
            UUID var3 = var0.getUniqueId();
            if (var1[0].equalsIgnoreCase("unverify")) {
               codes.remove(var3);
               var2.unlink(var3);
            } else if (var2.linked(var3) != null) {
               var0.sendMessage(Pets608.text("&aDu bist bereits auf unserem Discord verifiziert."));
            } else {
               rankCache.put(var3, rank(RankResolver314.resolve(var0)));
               String var4 = codes.issue(var3, System.currentTimeMillis());
               String var5 = config.getString("verification-channel-name", "verifizierung");
               var0.sendMessage(
                  Pets608.text("\n &8► &eEinladungslink zu unserem Discord:\n")
                     .append(Pets608.text("   &b" + config.getString("invite-url")).clickEvent(ClickEvent.openUrl(config.getString("invite-url"))))
                     .append(Pets608.text("\n\n &8► &7&oDu hast 30 Minuten Zeit, den Code im Channel\n   &e&o#" + var5 + " &7&ozu schreiben!\n\n"))
                     .append(
                        Pets608.text("   &8► &fDein Verifizierungs-Code: &3&l" + var4)
                           .clickEvent(ClickEvent.copyToClipboard(var4))
                           .hoverEvent(HoverEvent.showText(Pets608.text("&b&oKlicke, um den Code zu kopieren.")))
                     )
               );
            }
         } else {
            var0.sendMessage(Pets608.text("&cDie Discord-Verifizierung ist noch nicht eingerichtet oder der Bot ist nicht verbunden."));
            Pets608.no(var0);
         }
      } else {
         var0.sendMessage(Pets608.text("&cBenutze: &7/discord <verify|unverify>"));
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void command(PlayerCommandPreprocessEvent var1) {
      String[] var2 = var1.getMessage().substring(1).split(" +");
      if (CommandUpdate627.root(var2[0]).equals("discord")) {
         var1.setCancelled(true);
         execute(var1.getPlayer(), Arrays.copyOfRange(var2, 1, var2.length));
      }
   }

   static void install(JavaPlugin var0) throws Exception {
      plugin = var0;
      configPath = var0.getDataFolder().toPath().resolve("discord-system.yml");
      config = YamlConfiguration.loadConfiguration(configPath.toFile());
      config.addDefault("enabled", false);
      config.addDefault("discordsrv-auto-configure", false);
      config.addDefault("permissions.manage-verification-channel", true);
      config.addDefault("permissions.manage-public-channels", true);
      config.addDefault("tickets.use-team-ranks", true);

      for (Entry var2 : Map.of(
            "guild-id",
            "1565028890139697253",
            "verification-channel-id",
            "1565348445366124664",
            "tickets.channel-id",
            "1565349136600010944",
            "panels.voice-channel-id",
            "1565349309807857754"
         )
         .entrySet()) {
         if (config.getString((String)var2.getKey(), "").isBlank()) {
            config.set((String)var2.getKey(), var2.getValue());
         }
      }

      if (config.getString("panels.voice-channel-id", "").equals("1542836710130450533")) {
         config.set("panels.voice-channel-id", "1565349309807857754");
      }

      config.addDefault("support-voice.enabled", true);
      config.addDefault("support-voice.channel-id", "1565349587487559811");
      config.addDefault("team-overview.enabled", true);
      config.addDefault("team-overview.channel-id", "1565032038107582524");
      config.set("team-overview.announcement", false);
      config.addDefault("ranks.show-separately", true);
      config.addDefault("announcements.enabled", true);
      config.addDefault("announcements.channel-ids", List.of("1565032372183765132", "1565032674081382673", "1565032738837499915", "1565032779362738347"));
      config.addDefault("boards.enabled", true);
      config.addDefault("boards.market-category-id", "1565397879135277206");
      config.addDefault("boards.item-ideas.channel-id", "");
      config.addDefault("boards.item-ideas.category-id", "");
      config.addDefault("statistics.enabled", true);
      config.addDefault("statistics.citybuild-channel-id", "1565033476128907294");
      config.addDefault("statistics.pvp-channel-id", "1565033636674408659");
      config.addDefault("statistics.total-channel-id", "");
      config.addDefault("feedback.enabled", true);
      config.addDefault("feedback.channel-id", "1565035565940736070");
      config.addDefault("panels.enabled", true);
      config.addDefault("panels.faq-url", "");
      config.addDefault("panels.wiki-url", "");
      config.addDefault("panels.tutorial-url", "");
      config.addDefault("panels.roles-apply-style", false);
      config.addDefault("panels.ticket-night-note", "Beachte, dass zwischen 22 Uhr und 14 Uhr kein schneller Support garantiert ist.");
      config.addDefault(
         "panels.voice-hours",
         List.of(
            "Montag: 17:00 – 21:00 Uhr",
            "Dienstag: 17:00 – 21:00 Uhr",
            "Mittwoch: 17:00 – 21:00 Uhr",
            "Donnerstag: 17:00 – 21:00 Uhr",
            "Freitag: 17:00 – 22:00 Uhr",
            "Samstag: 12:00 – 22:00 Uhr",
            "Sonntag: 12:00 – 21:00 Uhr"
         )
      );
      config.addDefault("invite-url", "https://discord.gg/Ydc74euPhv");

      for (String var6 : List.of("guild-id", "verification-channel-id", "verified-role-id", "tickets.channel-id", "tickets.category-id")) {
         config.addDefault(var6, "");
      }

      config.addDefault("verification-channel-name", "verifizierung");
      config.addDefault("tickets.enabled", false);
      config.addDefault("tickets.support-role-ids", List.of());

      for (String var7 : List.of(
         "inhaber",
         "admin",
         "developer",
         "moderatorplus",
         "moderator",
         "supporterplus",
         "supporter",
         "jrsupporter",
         "builder",
         "youtuber",
         "streamer",
         "platin",
         "legend",
         "hero",
         "spieler"
      )) {
         config.addDefault("rank-roles." + var7, "");
      }

      config.options().copyDefaults(true);
      config.options()
         .setHeader(
            List.of(
               "TPoD Discord-Verifizierung über den vorhandenen DiscordSRV-Bot.",
               "Keine Bot-Tokens hier eintragen. IDs vor dem Aktivieren aus Discord kopieren.",
               "Rangrollen, Verifiziert und konfigurierte Ticket-Supportrollen werden verwaltet.",
               "Bans bleiben getrennt. Einrichtung siehe TPoD-Discord-Einrichtung.txt."
            )
         );
      LuxuryAccounts582.atomic(config, configPath);
      listener = new Discord640();
      Bukkit.getPluginManager().registerEvents(listener, var0);
      PluginCommand var5 = var0.getCommand("discord");
      if (var5 == null) {
         throw new IllegalStateException("/discord fehlt");
      }

      var5.setPermission(null);
      var5.setExecutor((var0x, var1, var2x, var3) -> {
         if (var0x instanceof Player var4) {
            execute(var4, var3);
         }

         return true;
      });
      var5.setTabCompleter(
         (var0x, var1, var2x, var3) -> var3.length == 1
            ? List.of("verify", "unverify").stream().filter(var1x -> var1x.startsWith(var3[0].toLowerCase(Locale.ROOT))).toList()
            : List.of()
      );
      Bukkit.getCommandMap().getKnownCommands().put("discord", var5);
      var0.getConfig().set("rank-benefits.commands.discord.minimum-rank", "spieler");
      var0.getConfig().set("rank-benefits.commands.discord.prepared-only", false);
      timer = Bukkit.getScheduler().runTaskTimer(var0, () -> {
         if (bridge == null && config.getBoolean("enabled") && Bukkit.getPluginManager().isPluginEnabled("DiscordSRV")) {
            try {
               if (config.getBoolean("discordsrv-auto-configure") && !DiscordSetup642.prepare()) {
                  return;
               }

               bridge = (Discord640.Bridge)Class.forName("de.maxzwo.tpodcore.DiscordBridge640").getDeclaredConstructor().newInstance();
            } catch (Throwable var4) {
               var0.getLogger().warning("Discord-Anbindung konnte nicht starten: " + var4.getClass().getSimpleName());
            }
         }

         if (bridge != null) {
            for (Player var2x : Bukkit.getOnlinePlayers()) {
               rankCache.put(var2x.getUniqueId(), rank(RankResolver314.resolve(var2x)));
               nameCache.put(var2x.getUniqueId(), var2x.getName());
            }

            for (UUID var6x : bridge.linkedPlayers()) {
               if (!nameCache.containsKey(var6x)) {
                  String var3 = Bukkit.getOfflinePlayer(var6x).getName();
                  if (var3 != null) {
                     nameCache.put(var6x, var3);
                  }
               }
            }

            DiscordCommunity644.capture();
         }

         codes.clean(System.currentTimeMillis());
      }, 20L, 200L);
   }

   static void close() {
      if (timer != null) {
         timer.cancel();
      }

      timer = null;
      if (bridge != null) {
         bridge.close();
      }

      bridge = null;
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      codes.values.clear();
      codes.owners.clear();
      rankCache.clear();
      nameCache.clear();
      plugin = null;
   }

   interface Bridge extends AutoCloseable {
      boolean ready();

      String linked(UUID var1);

      void unlink(UUID var1);

      void refresh(Map<UUID, String> var1);

      default Set<UUID> linkedPlayers() {
         return Set.of();
      }

      @Override
      void close();
   }

   record Code(UUID owner, long expires) {
   }

   static final class Codes {
      final SecureRandom random = new SecureRandom();
      final Map<String, Discord640.Code> values = new HashMap<>();
      final Map<UUID, String> owners = new HashMap<>();

      synchronized String issue(UUID var1, long var2) {
         this.clean(var2);
         String var4 = this.owners.get(var1);
         if (var4 != null) {
            return var4;
         }

         String var5;
         do {
            StringBuilder var6 = new StringBuilder();
            String var7 = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

            for (int var8 = 0; var8 < 5; var8++) {
               var6.append(var7.charAt(this.random.nextInt(var7.length())));
            }

            var5 = var6.toString();
         } while (this.values.containsKey(var5));

         this.values.put(var5, new Discord640.Code(var1, var2 + 1800000L));
         this.owners.put(var1, var5);
         return var5;
      }

      synchronized Discord640.Code peek(String var1, long var2) {
         this.clean(var2);
         return this.values.get(var1.toUpperCase(Locale.ROOT));
      }

      synchronized void remove(UUID var1) {
         String var2 = this.owners.remove(var1);
         if (var2 != null) {
            this.values.remove(var2);
         }
      }

      synchronized void clean(long var1) {
         for (Entry var4 : new ArrayList<>(this.values.entrySet())) {
            if (((Discord640.Code)var4.getValue()).expires <= var1) {
               this.remove(((Discord640.Code)var4.getValue()).owner);
            }
         }
      }
   }
}
