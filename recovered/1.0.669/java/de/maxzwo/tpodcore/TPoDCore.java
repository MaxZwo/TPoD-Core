package de.maxzwo.tpodcore;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.ServicesManager;
import org.bukkit.plugin.java.JavaPlugin;

public class TPoDCore extends JavaPlugin implements CommandExecutor, TabCompleter, Listener {
   private EconomyService economy;
   private HologramManager holograms;
   private PortalManager portals;
   private YamlConfiguration messages;
   private TPoDPlaceholderExpansion expansion;
   private BefehleRegelnModule befehleRegeln;
   private static final Pattern HEX = Pattern.compile("#([A-Fa-f0-9]{6})");

   public void onEnable() {
      this.saveDefaultConfig();

      try {
         this.getConfig().options().copyDefaults(true);
         this.saveConfig();
      } catch (Throwable var10) {
      }

      for (String var2 : List.of("economy.yml", "messages.yml", "holograms.yml", "portals.yml")) {
         this.saveIfMissing(var2);
      }

      this.reloadMessages();
      this.economy = new EconomyService(this);

      try {
         this.registerVaultReflective();
      } catch (Throwable var9) {
         this.getLogger().warning("Vault Economy konnte nicht registriert werden: " + var9.getMessage());
      }

      try {
         this.expansion = new TPoDPlaceholderExpansion(this);
         this.expansion.register();
      } catch (Throwable var8) {
         this.getLogger().warning("PlaceholderAPI konnte nicht registriert werden: " + var8.getMessage());
      }

      try {
         this.holograms = new HologramManager(this);
         this.holograms.start();

         for (long var4 : new long[]{20L, 60L, 120L, 220L, 400L}) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
               try {
                  this.holograms.spawnAllAvailable();
               } catch (Throwable var2x) {
               }
            }, var4);
         }
      } catch (Throwable var11) {
         this.getLogger().warning("Hologramm-System konnte nicht gestartet werden: " + var11.getMessage());
      }

      try {
         this.portals = new PortalManager(this);
         this.portals.start();
      } catch (Throwable var7) {
         this.getLogger().warning("Portal-System konnte nicht gestartet werden: " + var7.getMessage());
      }

      Bukkit.getPluginManager().registerEvents(this, this);

      for (String var15 : List.of("money", "muenzen", "adminmuenzen", "admintp-taler", "adminmoebeltokens", "pay", "spawn", "tpodcore")) {
         PluginCommand var16 = this.getCommand(var15);
         if (var16 != null) {
            var16.setExecutor(this);
            var16.setTabCompleter(this);
         }
      }

      try {
         this.befehleRegeln = new BefehleRegelnModule(this);
         this.befehleRegeln.start();
      } catch (Throwable var6) {
         this.getLogger().warning("Befehle/Regeln-Modul konnte nicht gestartet werden: " + var6.getMessage());
      }

      Bukkit.getPluginManager().registerEvents(new GameModeFeedbackPatch(this), this);
      SafeAuctionStart.start(this);
      RuntimeFix238.start(this);
      Patch285.start(this);
      Patch294.start(this);
      Patch287.start(this);
   }

   public void onDisable() {
      try {
         if (this.befehleRegeln != null) {
            this.befehleRegeln.stop();
         }
      } catch (Throwable var4) {
      }

      try {
         if (this.holograms != null) {
            this.holograms.removeAll();
         }
      } catch (Throwable var3) {
      }

      try {
         if (this.economy != null) {
            this.economy.save();
         }
      } catch (Throwable var2) {
      }
   }

   private void registerVaultReflective() throws Exception {
      Class var1 = Class.forName("net.milkbowl.vault.economy.Economy");
      Object var2 = Class.forName("de.maxzwo.tpodcore.VaultEconomy").getConstructor(TPoDCore.class).newInstance(this);
      this.getServer().getServicesManager().register(var1, var2, this, ServicePriority.Highest);
   }

   private void saveIfMissing(String var1) {
      File var2 = new File(this.getDataFolder(), var1);
      if (!var2.exists()) {
         this.saveResource(var1, false);
      }
   }

   private void reloadMessages() {
      this.messages = YamlConfiguration.loadConfiguration(new File(this.getDataFolder(), "messages.yml"));
      this.migrateMessages();
   }

   void reloadMessagesForModule() {
      this.reloadMessages();
   }

   private void migrateMessages() {
      if (this.messages != null) {
         this.messages.set("pay-usage", "&cBenutze: &7'/pay (Spieler) (Münzen)'");
         this.messages.set("pay-minimum", "&cEs müssen mindestens &a5 Münzen &csein!");
         this.messages.set("pay-insufficient", "&cDu hast nur &e%balance% ⛂&c!");
         this.messages.set("pay-sent", "&8► &e&o%amount% ⛂ &cversendet &8» %player%");
         this.messages.set("pay-received", "&8► &aDu hast &e&o%amount% ⛂ &avon %player% &aerhalten!");
         this.messages
            .set(
               "money-self",
               List.of(
                  " ", "&8► &6Dein Kontostand &8» &e&o%amount% ⛂", " ", "&8• &fDu kannst Münzen überweisen mit:", "  &e► &7'&o/pay (Spieler) (Geld)&r&7'", " "
               )
            );

         try {
            this.messages.save(new File(this.getDataFolder(), "messages.yml"));
         } catch (Exception var2) {
         }
      }
   }

   public EconomyService economy() {
      return this.economy;
   }

   public String msg(String var1) {
      HashMap var2 = new HashMap();
      var2.put("no-permission", "&cDazu hast du keine Berechtigung.");
      var2.put("player-only", "&cDieser Befehl ist nur für Spieler.");
      var2.put("reloaded", "&aTPoD-Core wurde neu geladen.");
      var2.put("pay-usage", "&cBenutze: &7'/pay (Spieler) (Münzen)'");
      var2.put("pay-self", "&cDu kannst dir nicht selbst Münzen senden.");
      var2.put("pay-invalid", "&cBitte gib einen gültigen Betrag ein.");
      var2.put("pay-minimum", "&cEs müssen mindestens &a5 Münzen &csein!");
      var2.put("pay-insufficient", "&cDu hast nur &e%balance% ⛂&c!");
      var2.put("pay-sent", "&8► &e&o%amount% ⛂ &cversendet &8» %player%");
      var2.put("pay-received", "&8► &aDu hast &e&o%amount% ⛂ &avon %player% &aerhalten!");
      var2.put("portal-no-permission", "&cDu hast keine Berechtigung für dieses Portal.");
      var2.put("unknown-command-1", "&cDieser Befehl existiert nicht!");
      var2.put("unknown-command-2", "&8• &7Alle für dich ausführbaren Befehle: &e/befehle");
      return color(this.messages == null ? var2.getOrDefault(var1, var1) : this.messages.getString(var1, var2.getOrDefault(var1, var1)));
   }

   public String msg(String var1, Map<String, String> var2) {
      String var3 = this.msg(var1);

      for (Entry var5 : var2.entrySet()) {
         var3 = var3.replace((CharSequence)var5.getKey(), (CharSequence)var5.getValue());
      }

      return var3;
   }

   public static String color(String var0) {
      if (var0 == null) {
         return "";
      }

      Matcher var1 = HEX.matcher(var0);
      StringBuffer var2 = new StringBuffer();

      while (var1.find()) {
         String var3 = var1.group(1);
         StringBuilder var4 = new StringBuilder("§x");

         for (char var8 : var3.toCharArray()) {
            var4.append('§').append(var8);
         }

         var1.appendReplacement(var2, Matcher.quoteReplacement(var4.toString()));
      }

      var1.appendTail(var2);
      return var2.toString().replace('&', '§');
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      return switch (var2.getName().toLowerCase(Locale.ROOT)) {
         case "money", "muenzen" -> this.money(var1);
         case "adminmuenzen" -> this.currencyAdmin(var1, var4, "muenzen", "Münzen", "tpodcore.adminmuenzen", "/adminmünzen");
         case "admintp-taler" -> this.currencyAdmin(var1, var4, "tp-taler", "TP-Taler", "tpodcore.admintp-taler", "/admintp-taler");
         case "adminmoebeltokens" -> this.currencyAdmin(var1, var4, "moebeltokens", "Möbeltokens", "tpodcore.adminmoebeltokens", "/adminmöbeltokens");
         case "pay" -> this.pay(var1, var4);
         case "spawn" -> this.spawn(var1);
         case "tpodcore" -> this.core(var1, var4);
         default -> false;
      };
   }

   private boolean money(CommandSender var1) {
      if (!(var1 instanceof Player var2)) {
         var1.sendMessage(FriendChat482.string(var1, this.msg("player-only")));
         return true;
      } else {
         if (!var1.hasPermission("tpodcore.money")) {
            var1.sendMessage(FriendChat482.string(var1, this.msg("no-permission")));
            return true;
         }

         String var3 = this.economy.formatNumber(this.economy.balance(var2.getUniqueId(), var2.getName(), "muenzen"));
         List var4 = this.messages == null ? List.of() : this.messages.getStringList("money-self");
         if (var4 == null || var4.isEmpty()) {
            var4 = List.of(
               " ", "&8► &6Dein Kontostand &8» &e&o%amount% ⛂", " ", "&8• &fDu kannst Münzen überweisen mit:", "  &e► &7'/pay (Spieler) (Geld)'", " "
            );
         }

         for (String var6 : var4) {
            var2.sendMessage(FriendChat482.string(var2, color(var6.replace("%amount%", var3))));
         }

         return true;
      }
   }

   private boolean currencyAdmin(CommandSender var1, String[] var2, String var3, String var4, String var5, String var6) {
      if (!var1.hasPermission(var5)) {
         var1.sendMessage(FriendChat482.string(var1, this.msg("no-permission")));
         return true;
      }

      if (var2.length != 3) {
         var1.sendMessage(FriendChat482.string(var1, color("&cBenutze: &7" + var6 + " <give|take|set> <Spieler> <Betrag>")));
         return true;
      }

      OfflinePlayer var7 = Bukkit.getOfflinePlayer(var2[1]);

      double var8;
      try {
         var8 = Double.parseDouble(var2[2].replace(',', '.'));
      } catch (Exception var14) {
         var1.sendMessage(FriendChat482.string(var1, this.msg("pay-invalid")));
         return true;
      }

      if (var8 < 0.0) {
         var1.sendMessage(FriendChat482.string(var1, this.msg("pay-invalid")));
         return true;
      }

      String var10 = var2[0].toLowerCase(Locale.ROOT);
      String var11 = var7.getName() == null ? var2[1] : var7.getName();
      switch (var10) {
         case "give":
            this.economy.deposit(var7.getUniqueId(), var11, var3, var8);
            break;
         case "take":
            if (!this.economy.withdraw(var7.getUniqueId(), var11, var3, var8)) {
               var1.sendMessage(FriendChat482.string(var1, color("&c" + var11 + " hat nicht genug " + var4 + ".")));
               return true;
            }
            break;
         case "set":
            this.economy.set(var7.getUniqueId(), var11, var3, var8);
            break;
         default:
            var1.sendMessage(FriendChat482.string(var1, color("&cBenutze: &7" + var6 + " <give|take|set> <Spieler> <Betrag>")));
            return true;
      }

      var1.sendMessage(
         FriendChat482.string(var1, color("&a" + var4 + " von &e" + var11 + " &awurden erfolgreich geändert: &e" + this.economy.formatNumber(var8)))
      );
      return true;
   }

   private boolean pay(CommandSender var1, String[] var2) {
      if (var1 instanceof Player var3) {
         if (!var1.hasPermission("tpodcore.pay")) {
            var1.sendMessage(FriendChat482.string(var1, this.msg("no-permission")));
            return true;
         }

         if (var2.length != 2) {
            var1.sendMessage(FriendChat482.string(var1, this.msg("pay-usage")));
            return true;
         }

         Player var4 = Bukkit.getPlayerExact(var2[0]);
         if (var4 == null) {
            var1.sendMessage(FriendChat482.string(var1, color("&cDieser Spieler ist nicht online.")));
            var1.sendMessage(FriendChat482.string(var1, this.msg("pay-usage")));
            return true;
         }

         if (var4.getUniqueId().equals(var3.getUniqueId())) {
            var1.sendMessage(FriendChat482.string(var1, this.msg("pay-self")));
            return true;
         }

         double var5;
         try {
            var5 = Double.parseDouble(var2[1].replace(',', '.'));
         } catch (Exception var10) {
            var1.sendMessage(FriendChat482.string(var1, this.msg("pay-invalid")));
            var1.sendMessage(FriendChat482.string(var1, this.msg("pay-usage")));
            return true;
         }

         if (!Double.isFinite(var5) || var5 <= 0.0) {
            var1.sendMessage(FriendChat482.string(var1, this.msg("pay-invalid")));
            return true;
         } else if (var5 < 5.0) {
            var1.sendMessage(FriendChat482.string(var1, this.msg("pay-minimum")));
            return true;
         } else if (Patch287.blockPayIfCoolingDown(var3)) {
            return true;
         } else {
            double var7 = this.economy.balance(var3.getUniqueId(), var3.getName(), "muenzen");
            if (var5 > var7) {
               var1.sendMessage(FriendChat482.string(var1, this.msg("pay-insufficient", Map.of("%balance%", this.economy.formatNumber(var7)))));
               return true;
            } else if (!this.economy.withdraw(var3.getUniqueId(), var3.getName(), "muenzen", var5)) {
               var1.sendMessage(FriendChat482.string(var1, this.msg("pay-insufficient", Map.of("%balance%", this.economy.formatNumber(var7)))));
               return true;
            } else {
               this.economy.deposit(var4.getUniqueId(), var4.getName(), "muenzen", var5);
               Patch287.markPaySuccess(var3);
               String var9 = this.economy.formatNumber(var5);
               var1.sendMessage(
                  FriendChat482.string(var1, this.msg("pay-sent", Map.of("%amount%", var9, "%player%", PlayerSystems479.paymentName(this, var4))))
               );
               var4.sendMessage(
                  FriendChat482.string(var4, this.msg("pay-received", Map.of("%amount%", var9, "%player%", PlayerSystems479.paymentName(this, var3))))
               );
               return true;
            }
         }
      } else {
         var1.sendMessage(FriendChat482.string(var1, this.msg("player-only")));
         return true;
      }
   }

   public String rankColoredName(Player var1) {
      return PayRankColor317.simple(var1);
   }

   public String tabRankColor(Player var1) {
      return this.rankColor(var1, true);
   }

   public String tabColoredName(Player var1) {
      return Patch269.displayName(var1);
   }

   private String rankColor(Player var1, boolean var2) {
      if (var1 == null) {
         return color("&f");
      }

      if (var2 && !var1.hasPermission("tpodcore.tab.rankcolor")) {
         return color("&f");
      }

      String var3 = null;

      try {
         Class var4 = Class.forName("net.luckperms.api.LuckPermsProvider");
         Object var5 = GuiSkin490.invoke(var4.getMethod("get"), null, new Object[0]);
         Object var6 = GuiSkin490.invoke(var5.getClass().getMethod("getUserManager"), var5, new Object[0]);
         Object var7 = GuiSkin490.invoke(var6.getClass().getMethod("getUser", UUID.class), var6, new Object[]{var1.getUniqueId()});
         if (var7 != null) {
            Object var8 = GuiSkin490.invoke(var7.getClass().getMethod("getCachedData"), var7, new Object[0]);
            Object var9 = GuiSkin490.invoke(var8.getClass().getMethod("getMetaData"), var8, new Object[0]);
            var3 = (String)GuiSkin490.invoke(var9.getClass().getMethod("getPrefix"), var9, new Object[0]);
         }
      } catch (Throwable var15) {
      }

      if (var3 == null || var3.isEmpty()) {
         try {
            Class var16 = Class.forName("me.clip.placeholderapi.PlaceholderAPI");
            Object var20 = GuiSkin490.invoke(
               var16.getMethod("setPlaceholders", OfflinePlayer.class, String.class), null, new Object[]{var1, "%luckperms_prefix%"}
            );
            if (var20 != null && !"%luckperms_prefix%".equals(String.valueOf(var20))) {
               var3 = String.valueOf(var20);
            }
         } catch (Throwable var14) {
         }
      }

      if (var3 == null || var3.isEmpty()) {
         try {
            Class var17 = Class.forName("net.milkbowl.vault.chat.Chat");
            ServicesManager var21 = this.getServer().getServicesManager();
            Object var23 = GuiSkin490.invoke(var21.getClass().getMethod("getRegistration", Class.class), var21, new Object[]{var17});
            if (var23 != null) {
               Object var24 = GuiSkin490.invoke(var23.getClass().getMethod("getProvider"), var23, new Object[0]);

               try {
                  var3 = (String)GuiSkin490.invoke(var24.getClass().getMethod("getPlayerPrefix", Player.class), var24, new Object[]{var1});
               } catch (Throwable var12) {
                  try {
                     var3 = (String)GuiSkin490.invoke(
                        var24.getClass().getMethod("getPlayerPrefix", String.class, OfflinePlayer.class), var24, new Object[]{var1.getWorld().getName(), var1}
                     );
                  } catch (Throwable var11) {
                  }
               }
            }
         } catch (Throwable var13) {
         }
      }

      String var18 = this.lastColor(var3);
      if (var18 != null) {
         return color(var18);
      }

      try {
         Object var22 = GuiSkin490.invoke(var1.getClass().getMethod("getDisplayName"), var1, new Object[0]);
         var18 = this.lastColor(var22 == null ? null : String.valueOf(var22));
         if (var18 != null) {
            return color(var18);
         }
      } catch (Throwable var10) {
      }

      return color("&f");
   }

   private String lastColor(String var1) {
      if (var1 == null) {
         return null;
      }

      String var2 = null;
      Matcher var3 = HEX.matcher(var1);

      while (var3.find()) {
         var2 = "#" + var3.group(1);
      }

      for (int var4 = 0; var4 + 1 < var1.length(); var4++) {
         if ((var1.charAt(var4) == '&' || var1.charAt(var4) == 167) && "0123456789abcdefABCDEF".indexOf(var1.charAt(var4 + 1)) >= 0) {
            var2 = "&" + var1.charAt(var4 + 1);
         }
      }

      return var2;
   }

   private boolean spawn(CommandSender var1) {
      if (var1 instanceof Player var2) {
         if (!var1.hasPermission("tpodcore.spawn")) {
            var1.sendMessage(FriendChat482.string(var1, this.msg("no-permission")));
            return true;
         }

         String var3 = this.getConfig().getString("spawn.world", "Lobby");
         World var4 = NpcSpawn660.lobby(var3);
         if (var4 == null) {
            var1.sendMessage(FriendChat482.string(var1, color("&cDie Spawn-Welt &e" + var3 + " &cist nicht geladen.")));
            return true;
         }

         Location var5 = new Location(
            var4,
            this.getConfig().getDouble("spawn.x", 0.5),
            this.getConfig().getDouble("spawn.y", 64.0),
            this.getConfig().getDouble("spawn.z", 0.5),
            (float)this.getConfig().getDouble("spawn.yaw", 0.0),
            (float)this.getConfig().getDouble("spawn.pitch", 0.0)
         );
         var2.teleport(var5);

         try {
            var2.playSound(var2.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.0F);
         } catch (Throwable var8) {
         }

         try {
            var2.sendTitle(color("&9&l►"), color("&7&oZum Spawn teleportiert..."), 5, 45, 10);
         } catch (Throwable var7) {
         }

         return true;
      } else {
         var1.sendMessage(FriendChat482.string(var1, this.msg("player-only")));
         return true;
      }
   }

   private boolean core(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         var1.sendMessage(FriendChat482.string(var1, color("&e/tpodcore <reload|holograms|portals|placeholders>")));
         return true;
      }

      if (var2[0].equalsIgnoreCase("reload")) {
         if (!var1.hasPermission("tpodcore.reload")) {
            var1.sendMessage(FriendChat482.string(var1, this.msg("no-permission")));
            return true;
         }

         this.reloadConfig();
         this.reloadMessages();
         this.economy.reload();
         if (this.holograms != null) {
            this.holograms.reload();
         }

         if (this.portals != null) {
            this.portals.reload();
         }

         if (this.befehleRegeln != null) {
            this.befehleRegeln.reload();
         }

         var1.sendMessage(FriendChat482.string(var1, this.msg("reloaded")));
         return true;
      } else if (var2[0].equalsIgnoreCase("holograms")) {
         var1.sendMessage(FriendChat482.string(var1, color("&eHologramme: &a" + (this.holograms == null ? 0 : this.holograms.spawnedCount()))));
         return true;
      } else if (var2[0].equalsIgnoreCase("portals")) {
         var1.sendMessage(FriendChat482.string(var1, color("&ePortale: &a" + (this.portals == null ? 0 : this.portals.count()))));
         return true;
      } else {
         return true;
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void onUnknownCommand(PlayerCommandPreprocessEvent var1) {
      Unknown539.preprocess(var1);
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = false)
   public void onCommandActionbar(PlayerCommandPreprocessEvent var1) {
      if (!Fly543.track(this, var1)) {
         String var2 = var1.getMessage();
         if (var2 != null && var2.length() >= 2) {
            String var3 = var2.substring(1).split(" ", 2)[0].toLowerCase(Locale.ROOT);
            if (var3.contains(":")) {
               var3 = var3.substring(var3.indexOf(58) + 1);
            }

            if (Set.of("fly", "gm", "gamemode", "weather", "sun", "storm", "day", "night", "time").contains(var3)) {
               Player var4 = var1.getPlayer();
               String var5 = var3;
               Bukkit.getScheduler().runTaskLater(this, () -> this.sendStateActionbar(var4, var5), 2L);
            }
         }
      }
   }

   private void sendStateActionbar(Player var1, String var2) {
      try {
         String var3 = switch (var2) {
            case "fly" -> "&eFlugmodus &8» " + (var1.getAllowFlight() ? "&a&oAktiviert" : "&c&oDeaktiviert");
            case "gm", "gamemode" -> "&eSpielmodus &8» &a" + this.prettyGameMode(var1.getGameMode());
            case "sun", "weather", "storm" -> "&6Wetter &8» " + (var1.getWorld().hasStorm() ? "&cRegen/Storm" : "&aSonnig");
            default -> "&6Zeit &8» &aGeändert";
         };
         var1.sendActionBar(color(var3));
      } catch (Throwable var6) {
      }
   }

   private String prettyGameMode(GameMode var1) {
      return switch (var1) {
         case CREATIVE -> "Kreativ";
         case SURVIVAL -> "Überleben";
         case ADVENTURE -> "Abenteuer";
         case SPECTATOR -> "Zuschauer";
         default -> throw new MatchException(null, null);
      };
   }

   public List<String> onTabComplete(CommandSender var1, Command var2, String var3, String[] var4) {
      String var5 = var2.getName().toLowerCase(Locale.ROOT);
      if (Set.of("adminmuenzen", "admintp-taler", "adminmoebeltokens").contains(var5)) {
         if (var4.length == 1) {
            return this.prefix(List.of("give", "take", "set"), var4[0]);
         }

         if (var4.length == 2) {
            return this.prefix(this.onlineNames(), var4[1]);
         }
      }

      if (var5.equals("pay") && var4.length == 1) {
         return this.prefix(this.onlineNames(), var4[0]);
      } else {
         return var5.equals("tpodcore") && var4.length == 1 ? this.prefix(List.of("reload", "holograms", "portals", "placeholders"), var4[0]) : List.of();
      }
   }

   private List<String> onlineNames() {
      return Bukkit.getOnlinePlayers().stream().<String>map(OfflinePlayer::getName).sorted(String.CASE_INSENSITIVE_ORDER).toList();
   }

   private List<String> prefix(List<String> var1, String var2) {
      String var3 = var2.toLowerCase(Locale.ROOT);
      return var1.stream().filter(var1x -> var1x.toLowerCase(Locale.ROOT).startsWith(var3)).toList();
   }

   @EventHandler
   public void onGamemodeShortcut(PlayerCommandPreprocessEvent var1) {
      String var2 = var1.getMessage();
      if (var2 != null) {
         String var3 = var2.toLowerCase(Locale.ROOT);
         if (var3.startsWith("/gamemode ") || var3.startsWith("/minecraft:gamemode ")) {
            String[] var4 = var3.substring(1).split("\\s+");
            if (var4.length == 2) {
               Player var5 = var1.getPlayer();
               if (var5.isOp() || var5.hasPermission("minecraft.command.gamemode")) {
                  String var6 = var4[1];
                  GameMode var7 = GameMode.SURVIVAL;
                  if (var6.equals("creative") || var6.equals("c") || var6.equals("1")) {
                     var7 = GameMode.CREATIVE;
                  } else if (var6.equals("adventure") || var6.equals("a") || var6.equals("2")) {
                     var7 = GameMode.ADVENTURE;
                  } else if (!var6.equals("spectator") && !var6.equals("sp") && !var6.equals("3")) {
                     if (!var6.equals("survival") && !var6.equals("s") && !var6.equals("0")) {
                        return;
                     }
                  } else {
                     var7 = GameMode.SPECTATOR;
                  }

                  var1.setCancelled(true);
                  var5.setGameMode(var7);
               }
            }
         }
      }
   }
}
