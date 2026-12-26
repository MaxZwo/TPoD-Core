package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

public final class BefehleRegelnModule implements Listener, CommandExecutor, TabCompleter {
   private final TPoDCore plugin;
   private final BefehleRegelnLegacy legacy;
   private static final long REQUEST_MS = 60000L;
   private static final long DENY_BLOCK_MS = 120000L;
   private static final long AFK_IDLE_MS = 600000L;
   private final Map<String, BefehleRegelnModule.TpRequest> requests = new ConcurrentHashMap<>();
   private final Map<String, Long> denyBlocks = new ConcurrentHashMap<>();
   private final Map<UUID, UUID> replyTargets = new ConcurrentHashMap<>();
   private final Map<UUID, Long> lastActivity = new ConcurrentHashMap<>();
   private final Map<UUID, Location> afkReturn = new ConcurrentHashMap<>();
   private final Map<UUID, Long> afkEnteredAt = new ConcurrentHashMap<>();
   private final Map<UUID, Long> afkLastReward = new ConcurrentHashMap<>();
   private final Map<UUID, Double> afkReturnHealth = new ConcurrentHashMap<>();
   private final Map<UUID, Integer> afkReturnFood = new ConcurrentHashMap<>();

   public BefehleRegelnModule(TPoDCore var1) {
      this.plugin = var1;
      this.legacy = new BefehleRegelnLegacy(var1);
   }

   public void start() {
      this.migrateV20Config();
      this.legacy.start();
      this.register("befehle");
      this.register("regeln");
      this.register("onlineshop");
      this.register("msg");
      this.register("reply");
      this.register("tpa");
      this.register("tpahere");
      this.register("tpaccept");
      this.register("tpdeny");
      this.register("afk");
      this.register("afkadmin");
      Bukkit.getPluginManager().registerEvents(this, this.plugin);
      long var1 = System.currentTimeMillis();

      for (Player var4 : Bukkit.getOnlinePlayers()) {
         this.lastActivity.put(var4.getUniqueId(), var1);
      }

      Bukkit.getScheduler().runTaskTimer(this.plugin, this::tickAfk, 20L, 20L);
   }

   public void stop() {
      this.legacy.stop();
      this.requests.clear();
      this.denyBlocks.clear();
      this.replyTargets.clear();
      this.lastActivity.clear();
      this.afkReturn.clear();
      this.afkEnteredAt.clear();
      this.afkLastReward.clear();
      this.afkReturnHealth.clear();
      this.afkReturnFood.clear();
   }

   public void reload() {
      this.legacy.reload();
   }

   private void register(String var1) {
      PluginCommand var2 = this.plugin.getCommand(var1);
      if (var2 != null) {
         var2.setExecutor(this);
         var2.setTabCompleter(this);
      }
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var2.getName().equalsIgnoreCase("afkadmin")) {
         return AFKAdminPatch.handle(var1, this);
      }

      String var5 = var2.getName().toLowerCase(Locale.ROOT);
      switch (var5) {
         case "befehle":
            return this.openCommandsBook(var1);
         case "regeln":
            return this.simpleLink(var1, "&8► &cRegeln &8» &cregeln.tpod.net");
         case "onlineshop":
            return this.simpleLink(var1, "&8► &eOnlineshop &8» &eonlineshop.tpod.net");
         case "msg":
            return this.msg(var1, var4);
         case "reply":
            return this.reply(var1, var4);
         case "tpa":
            return this.request(var1, var4, BefehleRegelnModule.RequestType.TPA);
         case "tpahere":
            return this.request(var1, var4, BefehleRegelnModule.RequestType.TPAHERE);
         case "tpaccept":
            return this.accept(var1, var4);
         case "tpdeny":
            return this.deny(var1, var4);
         case "afk":
            return this.afkCommand(var1);
         default:
            return this.legacy.onCommand(var1, var2, var3, var4);
      }
   }

   private boolean msg(CommandSender var1, String[] var2) {
      if (!(var1 instanceof Player var3)) {
         var1.sendMessage(FriendChat482.string(var1, c("&cNur für Spieler!")));
         return true;
      } else if (!var3.hasPermission("tpodcore.msg")) {
         var3.sendMessage(FriendChat482.string(var3, c("&cDazu hast du keine Berechtigung.")));
         return true;
      } else if (var2.length < 2) {
         var3.sendMessage(FriendChat482.string(var3, c("&cBenutze: &7'/msg (Spieler) (Nachricht)'")));
         return true;
      } else {
         Player var4 = Bukkit.getPlayerExact(var2[0]);
         if (var4 == null) {
            var3.sendMessage(FriendChat482.string(var3, c("&cDieser Spieler ist nicht online!")));
            return true;
         } else if (var4.getUniqueId().equals(var3.getUniqueId())) {
            var3.sendMessage(FriendChat482.string(var3, c("&cDu kannst dir nicht selbst schreiben!")));
            return true;
         } else {
            String var5 = join(var2, 1);
            String var6 = this.plugin.rankColoredName(var3) + "&r";
            String var7 = this.plugin.rankColoredName(var4) + "&r";
            String var8 = this.cfg("cmi-replacement-v2.msg.sender", "&8<&e&lMSG&8> &7Du &8» %target%&f: %message%");
            String var9 = this.cfg("cmi-replacement-v2.msg.target", "&8<&e&lMSG&8> %sender% &8» &7Dir&f: %message%");
            var3.sendMessage(FriendChat482.string(var3, c(var8.replace("%target%", var7).replace("%message%", var5))));
            var4.sendMessage(FriendChat482.string(var4, c(var9.replace("%sender%", var6).replace("%message%", var5))));
            this.replyTargets.put(var3.getUniqueId(), var4.getUniqueId());
            this.replyTargets.put(var4.getUniqueId(), var3.getUniqueId());
            return true;
         }
      }
   }

   private boolean reply(CommandSender var1, String[] var2) {
      if (!(var1 instanceof Player var3)) {
         var1.sendMessage(FriendChat482.string(var1, c("&cNur für Spieler!")));
         return true;
      } else if (!var3.hasPermission("tpodcore.msg")) {
         var3.sendMessage(FriendChat482.string(var3, c("&cDazu hast du keine Berechtigung.")));
         return true;
      } else if (var2.length < 1) {
         var3.sendMessage(FriendChat482.string(var3, c("&cBenutze: &7'/r (Nachricht)'")));
         return true;
      } else {
         UUID var4 = this.replyTargets.get(var3.getUniqueId());
         Player var5 = var4 == null ? null : this.online(var4);
         if (var5 == null) {
            var3.sendMessage(FriendChat482.string(var3, c("&cDu hast niemanden, dem du antworten kannst!")));
            return true;
         } else {
            String[] var6 = new String[var2.length + 1];
            var6[0] = var5.getName();
            System.arraycopy(var2, 0, var6, 1, var2.length);
            return this.msg(var3, var6);
         }
      }
   }

   private boolean request(CommandSender var1, String[] var2, BefehleRegelnModule.RequestType var3) {
      if (!(var1 instanceof Player var4)) {
         var1.sendMessage(FriendChat482.string(var1, c("&cNur für Spieler!")));
         return true;
      } else {
         String var5 = var3 == BefehleRegelnModule.RequestType.TPA ? "tpodcore.tpa" : "tpodcore.tpahere";
         if (!var4.hasPermission(var5)) {
            var4.sendMessage(FriendChat482.string(var4, c("&cDazu hast du keine Berechtigung.")));
            return true;
         }

         if (var2.length != 1) {
            var4.sendMessage(
               FriendChat482.string(
                  var4, c(var3 == BefehleRegelnModule.RequestType.TPA ? "&cBenutze: &7'/tpa (Spieler)'" : "&cBenutze: &7'/tpahere (Spieler)'")
               )
            );
            return true;
         }

         Player var6 = Bukkit.getPlayerExact(var2[0]);
         if (var6 == null) {
            var4.sendMessage(FriendChat482.string(var4, c("&cDieser Spieler ist nicht online!")));
            return true;
         }

         if (var6.getUniqueId().equals(var4.getUniqueId())) {
            var4.sendMessage(FriendChat482.string(var4, c("&cDas ergibt doch kein Sinn..")));
            return true;
         }

         String var7 = requestKey(var4.getUniqueId(), var6.getUniqueId(), var3);
         BefehleRegelnModule.TpRequest var8 = this.requests.get(var7);
         if (var8 != null && System.currentTimeMillis() - var8.created < 60000L) {
            var4.sendMessage(FriendChat482.string(var4, c("&cDu hast diesem Spieler bereits eine Anfrage gesendet!")));
            return true;
         }

         String var9 = requestKey(var4.getUniqueId(), var6.getUniqueId(), var3);
         long var10 = this.denyBlocks.getOrDefault(var9, 0L);
         if (var10 > System.currentTimeMillis()) {
            long var18 = Math.max(1L, (var10 - System.currentTimeMillis() + 999L) / 1000L);
            var4.sendMessage(FriendChat482.string(var4, c("&cDu kannst diesem Spieler momentan keine Anfrage schicken. &7Warte noch &e" + var18 + "s&7.")));
            return true;
         }

         BefehleRegelnModule.TpRequest var12 = new BefehleRegelnModule.TpRequest(var4.getUniqueId(), var6.getUniqueId(), var3);
         this.requests.put(var7, var12);
         String var13 = this.plugin.rankColoredName(var6) + "&r";
         String var14 = this.plugin.rankColoredName(var4) + "&r";
         String var15 = var3 == BefehleRegelnModule.RequestType.TPA ? "TPA" : "TPAHERE";
         var4.sendMessage(FriendChat482.string(var4, c("&8<&e" + var15 + "&8> &eErfolgreich an " + var13 + " &eeine Anfrage gesendet.")));
         if (var3 == BefehleRegelnModule.RequestType.TPA) {
            var6.sendMessage(FriendChat482.string(var6, c("&8<&eTPA&8> &eDer Spieler " + var14 + " &emöchte sich zu dir teleportieren.")));
         } else {
            String var16 = var4.getWorld().getName();
            String var17 = this.worldColor(var16);
            var6.sendMessage(
               FriendChat482.string(
                  var6,
                  c("&8<&eTPAHERE&8> &eDer Spieler " + var14 + " &8<" + var17 + WorldAlias.display(var16) + "&8> &emöchte, dass du dich zu ihm teleportierst.")
               )
            );
         }

         this.sendRequestButtons(var6);
         return true;
      }
   }

   private boolean accept(CommandSender var1, String[] var2) {
      if (!(var1 instanceof Player var3)) {
         var1.sendMessage(FriendChat482.string(var1, c("&cNur für Spieler!")));
         return true;
      } else {
         if (!var3.hasPermission("tpodcore.tpaccept")) {
            var3.sendMessage(FriendChat482.string(var3, c("&cDazu hast du keine Berechtigung.")));
            return true;
         }

         BefehleRegelnModule.TpRequest var4 = this.latestRequestFor(var3.getUniqueId());
         if (var4 != null) {
            this.requests.remove(requestKey(var4.requester, var4.target, var4.type));
         }

         if (var4 != null && System.currentTimeMillis() - var4.created <= 60000L) {
            Player var5 = this.online(var4.requester);
            if (var5 == null) {
               var3.sendMessage(FriendChat482.string(var3, c("&cDer Spieler ist nicht mehr online.")));
               return true;
            } else {
               String var6 = var4.type == BefehleRegelnModule.RequestType.TPA ? "TPA" : "TPAHERE";
               var5.sendMessage(
                  FriendChat482.string(var5, c("&8<&e" + var6 + "&8> " + this.plugin.rankColoredName(var3) + "&r &ahat deine Anfrage angenommen."))
               );
               var3.sendMessage(FriendChat482.string(var3, c("&8<&e" + var6 + "&8> &aDu hast die Anfrage angenommen.")));
               Player var7 = var4.type == BefehleRegelnModule.RequestType.TPA ? var5 : var3;
               Player var8 = var4.type == BefehleRegelnModule.RequestType.TPA ? var3 : var5;
               var7.teleport(var8.getLocation());
               var7.playSound(var7.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.0F);
               return true;
            }
         } else {
            var3.sendMessage(FriendChat482.string(var3, c("&cEs wurde keine aktive Teleport-Anfrage gefunden.")));
            return true;
         }
      }
   }

   private boolean deny(CommandSender var1, String[] var2) {
      if (!(var1 instanceof Player var3)) {
         var1.sendMessage(FriendChat482.string(var1, c("&cNur für Spieler!")));
         return true;
      } else {
         if (!var3.hasPermission("tpodcore.tpdeny")) {
            var3.sendMessage(FriendChat482.string(var3, c("&cDazu hast du keine Berechtigung.")));
            return true;
         }

         BefehleRegelnModule.TpRequest var4 = this.latestRequestFor(var3.getUniqueId());
         if (var4 != null) {
            this.requests.remove(requestKey(var4.requester, var4.target, var4.type));
         }

         if (var4 != null && System.currentTimeMillis() - var4.created <= 60000L) {
            this.denyBlocks.put(requestKey(var4.requester, var4.target, var4.type), System.currentTimeMillis() + 120000L);
            Player var5 = this.online(var4.requester);
            String var6 = var4.type == BefehleRegelnModule.RequestType.TPA ? "TPA" : "TPAHERE";
            var3.sendMessage(FriendChat482.string(var3, c("&8<&e" + var6 + "&8> &cDu hast die Anfrage abgelehnt.")));
            if (var5 != null) {
               var5.sendMessage(
                  FriendChat482.string(var5, c("&8<&e" + var6 + "&8> " + this.plugin.rankColoredName(var3) + "&r &chat deine Anfrage abgelehnt."))
               );
            }

            return true;
         } else {
            var3.sendMessage(FriendChat482.string(var3, c("&cEs wurde keine aktive Teleport-Anfrage gefunden.")));
            return true;
         }
      }
   }

   private boolean afkCommand(CommandSender var1) {
      if (!(var1 instanceof Player var2)) {
         var1.sendMessage(FriendChat482.string(var1, c("&cNur für Spieler!")));
         return true;
      } else if (this.isAfkWorld(var2)) {
         var2.sendMessage(FriendChat482.string(var2, c("&cDu bist bereits auf dem AFK-Server!")));
         return true;
      } else {
         this.enterAfk(var2);
         return true;
      }
   }

   private boolean isAfkWorld(Player var1) {
      String var2 = this.plugin.getConfig().getString("afk.world", "afk");
      return var1.getWorld() != null && var1.getWorld().getName().equalsIgnoreCase(var2);
   }

   private void enterAfk(Player var1) {
      World var2 = Bukkit.getWorld(this.plugin.getConfig().getString("afk.world", "afk"));
      if (var2 == null) {
         var1.sendMessage(FriendChat482.string(var1, c("&cDie AFK-Welt ist momentan nicht verfügbar!")));
      } else {
         this.afkReturn.put(var1.getUniqueId(), var1.getLocation());

         try {
            this.afkReturnHealth.put(var1.getUniqueId(), var1.getHealth());
         } catch (Throwable var10) {
         }

         try {
            this.afkReturnFood.put(var1.getUniqueId(), var1.getFoodLevel());
         } catch (Throwable var9) {
         }

         long var3 = System.currentTimeMillis();
         this.afkEnteredAt.put(var1.getUniqueId(), var3);
         this.afkLastReward.put(var1.getUniqueId(), var3);
         boolean var5 = false;

         try {
            var5 = Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "mvtp " + var1.getName() + " " + var2.getName());
         } catch (Throwable var8) {
         }

         if (!var5 || var1.getWorld() == null || !var1.getWorld().getName().equalsIgnoreCase(var2.getName())) {
            Location var6 = var2.getSpawnLocation();
            if (var6 == null) {
               var6 = new Location(var2, 0.0, 64.0, 0.0);
            }

            var1.teleport(var6);
         }

         var1.setInvulnerable(true);
         var1.setFoodLevel(20);
         var1.setHealthScaled(true);
         var1.setHealthScale(6.0);

         try {
            var1.setHealth(var1.getMaxHealth());
            var1.setHealthScaled(true);
            var1.setExp(0.0F);
         } catch (Throwable var7) {
         }
      }
   }

   private void leaveAfk(Player var1) {
      Location var2 = this.afkReturn.remove(var1.getUniqueId());
      this.afkEnteredAt.remove(var1.getUniqueId());
      this.afkLastReward.remove(var1.getUniqueId());
      Double var3 = this.afkReturnHealth.remove(var1.getUniqueId());
      Integer var4 = this.afkReturnFood.remove(var1.getUniqueId());
      var1.setInvulnerable(false);
      var1.setHealthScaled(false);
      if (var4 != null) {
         var1.setFoodLevel(var4);
      } else {
         var1.setFoodLevel(20);
      }

      if (var3 != null) {
         try {
            var1.setHealth(Math.min(var3, var1.getMaxHealth()));
         } catch (Throwable var6) {
         }
      }

      if (var2 != null) {
         var1.teleport(var2);
      }

      var1.sendTitle(c("&a▶"), c("&7Willkommen zurück!"), 5, 35, 10);
      var1.playSound(var1.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
      this.lastActivity.put(var1.getUniqueId(), System.currentTimeMillis());
      var1.setHealthScaled(false);
      var1.setExp(0.0F);
   }

   private void tickAfk() {
      AFKPatch.tick(this);
   }

   @EventHandler
   public void onMove(PlayerMoveEvent var1) {
      AFKPatch.onMove(this, var1);
   }

   @EventHandler
   public void onAfkCommand(PlayerCommandPreprocessEvent var1) {
      AFKPatch.onCommand(this, var1);
   }

   @EventHandler
   public void onJoin(PlayerJoinEvent var1) {
      var1.setJoinMessage(null);
      this.lastActivity.put(var1.getPlayer().getUniqueId(), System.currentTimeMillis());
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent var1) {
      var1.setQuitMessage(null);
      UUID var2 = var1.getPlayer().getUniqueId();
      this.requests.entrySet().removeIf(var1x -> var1x.getValue().requester.equals(var2) || var1x.getValue().target.equals(var2));
      this.replyTargets.remove(var2);
      this.lastActivity.remove(var2);
      this.afkReturn.remove(var2);
      this.afkEnteredAt.remove(var2);
      this.afkLastReward.remove(var2);
      this.afkReturnHealth.remove(var2);
      this.afkReturnFood.remove(var2);
   }

   private boolean simpleLink(CommandSender var1, String var2) {
      var1.sendMessage(FriendChat482.string(var1, c(var2)));
      return true;
   }

   private boolean openCommandsBook(CommandSender var1) {
      if (!(var1 instanceof Player var2)) {
         var1.sendMessage(FriendChat482.string(var1, c("&cNur für Spieler!")));
         return true;
      } else {
         ItemStack var3 = new ItemStack(Material.WRITTEN_BOOK);
         if (!(var3.getItemMeta() instanceof BookMeta var5)) {
            var2.sendMessage(FriendChat482.string(var2, c("&cBuch konnte nicht erstellt werden.")));
            return true;
         } else {
            var5.setTitle(this.cfg("befehle-regeln.commands-book.title", "Befehle"));
            var5.setAuthor(this.cfg("befehle-regeln.commands-book.author", "TPoD"));
            ArrayList var6 = new ArrayList();

            for (int var7 = 1; var7 <= 11; var7++) {
               List var8 = this.plugin.getConfig().getStringList("befehle-regeln.commands-book.pages.page-" + var7);
               StringBuilder var9 = new StringBuilder();
               var9.append(c("\n"));
               var9.append(c(""));

               for (String var11 : var8) {
                  var9.append(c(var11)).append('\n');
               }

               var6.add(var9.toString());
            }

            var5.setPages(var6);
            var3.setItemMeta(var5);
            var2.openBook(var3);
            return true;
         }
      }
   }

   public List<String> onTabComplete(CommandSender var1, Command var2, String var3, String[] var4) {
      String var5 = var2.getName().toLowerCase(Locale.ROOT);
      if ((var5.equals("msg") || var5.equals("tpa") || var5.equals("tpahere")) && var4.length == 1) {
         String var6 = var4[0].toLowerCase(Locale.ROOT);
         ArrayList var7 = new ArrayList();

         for (Player var9 : Bukkit.getOnlinePlayers()) {
            if (var9.getName().toLowerCase(Locale.ROOT).startsWith(var6)) {
               var7.add(var9.getName());
            }
         }

         Collections.sort(var7, String.CASE_INSENSITIVE_ORDER);
         return var7;
      } else {
         return Collections.emptyList();
      }
   }

   private void migrateV20Config() {
      if (this.plugin.getConfig().getString("cmi-replacement-v2.msg.sender") == null) {
         this.plugin.getConfig().set("cmi-replacement-v2.msg.sender", "&8<&e&lMSG&8> &7Du &8» %target%&f: %message%");
      }

      if (this.plugin.getConfig().getString("cmi-replacement-v2.msg.target") == null) {
         this.plugin.getConfig().set("cmi-replacement-v2.msg.target", "&8<&e&lMSG&8> %sender% &8» &7Dir&f: %message%");
      }

      this.setIfMissing("cmi-replacement-v2.world-colors.Lobby", "&9");
      this.setIfMissing("cmi-replacement-v2.world-colors.PVP", "&4");
      this.setIfMissing("cmi-replacement-v2.world-colors.Farmwelt", "&a");
      this.setIfMissing("cmi-replacement-v2.world-colors.Farmwelt_nether", "&c");
      this.setIfMissing("cmi-replacement-v2.world-colors.Farmwelt_the_end", "#E6DDAC");
      this.setIfMissing("cmi-replacement-v2.world-colors.Ikea", "&6");
      this.setIfMissing("cmi-replacement-v2.world-colors.CBSMALL", "&2");
      this.setIfMissing("cmi-replacement-v2.world-colors.CBBIG", "&e");
      this.plugin.getConfig().set("befehle-regeln.rules.title", "&8► &cRegeln &8»");
      this.plugin.getConfig().set("befehle-regeln.rules.link", "&cregeln.tpod.net");
      this.plugin.getConfig().set("befehle-regeln.onlineshop.title", "&8► &eOnlineshop &8»");
      this.plugin.getConfig().set("befehle-regeln.onlineshop.link", "&eonlineshop.tpod.net");
      this.plugin.getConfig().set("befehle-regeln.usershop", null);
      this.plugin.getConfig().set("befehle-regeln.signalschild", null);
      this.setIfMissing("afk.world", "afk");
      if (this.plugin.getConfig().getStringList("afk.allowed-commands").isEmpty()) {
         this.plugin
            .getConfig()
            .set("afk.allowed-commands", Arrays.asList("afk", "msg", "message", "tell", "w", "whisper", "r", "reply", "befehle", "regeln", "onlineshop"));
      }

      this.migrateAutoMessages();
      this.migrateBookPages();
      this.plugin.getConfig().set("config-version", 25);
      this.plugin.saveConfig();
   }

   private void migrateAutoMessages() {
      List var1 = this.plugin.getConfig().getStringList("befehle-regeln.automessages.messages");
      if (!var1.isEmpty()) {
         ArrayList var2 = new ArrayList();

         for (String var4 : var1) {
            String[] var5 = var4.split("\\\\n", -1);
            if (var5.length <= 1) {
               var2.add(var4);
            } else {
               StringBuilder var6 = new StringBuilder(var5[0]);

               for (int var7 = 1; var7 < var5.length; var7++) {
                  String var8 = var5[var7];

                  while (var8.startsWith(" ")) {
                     var8 = var8.substring(1);
                  }

                  var6.append("\\n     ").append(var8);
               }

               var2.add(var6.toString());
            }
         }

         this.plugin.getConfig().set("befehle-regeln.automessages.messages", var2);
      }
   }

   private void migrateBookPages() {
      this.setPage(
         1,
         Arrays.asList(
            "&9&lAlle Befehle &8<107>\n\n&9► &0&o/afk",
            "&9► &0&o/auction",
            "&9► &0&o/backpack",
            "&9► &0&o/bannersichern",
            "&9► &0&o/blackmarket",
            "&9► &0&o/booster",
            "&9► &0&o/bug",
            "&9► &0&o/chat",
            "&9► &0&o/chatcolors",
            "&9► &0&o/chatsmileys\n"
         )
      );
      this.setPage(
         2,
         Arrays.asList(
            "&0˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗\n\n&9► &0&o/gamemode",
            "&9► &0&o/command",
            "&9► &0&o/config",
            "&9► &0&o/cooldowns",
            "&9► &0&o/crate",
            "&9► &0&o/deco",
            "&9► &0&o/delhome",
            "&9► &0&o/discord",
            "&9► &0&o/disguise",
            "&9► &0&o/emote\n"
         )
      );
      this.setPage(
         3,
         Arrays.asList(
            "&0˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗\n\n&9► &0&o/enchants",
            "&9► &0&o/fly",
            "&9► &0&o/freebuild",
            "&9► &0&o/friend",
            "&9► &0&o/furniture",
            "&9► &0&o/gg",
            "&9► &0&o/guide",
            "&9► &0&o/handelchat",
            "&9► &0&o/help",
            "&9► &0&o/home\n"
         )
      );
      this.setPage(
         4,
         Arrays.asList(
            "&0˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗\n\n&9► &0&o/homepage",
            "&9► &0&o/homes",
            "&9► &0&o/ignore",
            "&9► &0&o/ignorelist",
            "&9► &0&o/instagram",
            "&9► &0&o/job",
            "&9► &0&o/jobworkbench",
            "&9► &0&o/knockbackffa",
            "&9► &0&o/list",
            "&9► &0&o/mail\n"
         )
      );
      this.setPage(
         5,
         Arrays.asList(
            "&0˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗\n\n&9► &0&o/mixelrewind",
            "&9► &0&o/money",
            "&9► &0&o/msg",
            "&9► &0&o/onlineshop",
            "&9► &0&o/particle",
            "&9► &0&o/pay",
            "&9► &0&o/pet",
            "&9► &0&o/pinata",
            "&9► &0&o/ping",
            "&9► &0&o/playtime\n"
         )
      );
      this.setPage(
         6,
         Arrays.asList(
            "&0˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗\n\n&9► &0&o/plot",
            "&9► &0&o/plotwelt",
            "&9► &0&o/plugins",
            "&9► &0&o/profile",
            "&9► &0&o/quest",
            "&9► &0&o/questshop",
            "&9► &0&o/rank",
            "&9► &0&o/recipe",
            "&9► &0&o/regeln",
            "&9► &0&o/repsir\n"
         )
      );
      this.setPage(
         7,
         Arrays.asList(
            "&0˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗\n\n&9► &0&o/reply",
            "&9► &0&o/report",
            "&9► &0&o/sethome",
            "&9► &0&o/sommer",
            "&9► &0&o/spawn",
            "&9► &0&o/spawner",
            "&9► &0&o/store",
            "&9► &0&o/support",
            "&9► &0&o/team",
            "&9► &0&o/teamspeak\n"
         )
      );
      this.setPage(
         8,
         Arrays.asList(
            "&0˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗\n\n&9► &0&o/testmessage",
            "&9► &0&o/tiktok",
            "&9► &0&o/title",
            "&9► &0&o/top",
            "&9► &0&o/tpa",
            "&9► &0&o/tpaccept",
            "&9► &0&o/tpahere",
            "&9► &0&o/tpdeny",
            "&9► &0&o/trade",
            "&9► &0&o/trash\n"
         )
      );
      this.setPage(
         9,
         Arrays.asList(
            "&0˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗\n\n&9► &0&o/undisguise",
            "&9► &0&o/unignore",
            "&9► &0&o/usershop",
            "&9► &0&o/vote",
            "&9► &0&o/voteshop",
            "&9► &0&o/warp",
            "&9► &0&o/warplist",
            "&9► &0&o/whatsapp",
            "&9► &0&o/wiki",
            "&9► &0&o/youtube\n"
         )
      );
      this.setPage(
         10,
         Arrays.asList(
            "&0˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗\n\n&6► &0&o/feed",
            "&6► &0&o/nightvision",
            "&6► &0&o/sit",
            "&a► &0&o/anvil",
            "&a► &0&o/enderchest",
            "&a► &0&o/hat",
            "&a► &0&o/invsee",
            "&a► &0&o/smithingtable",
            "&a► &0&o/stonecutter",
            "&a► &0&o/workbench\n"
         )
      );
      this.setPage(
         11,
         Arrays.asList(
            "&0˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗\n\n&d► &0&o/champgiveaway",
            "&d► &0&o/glow",
            "&d► &0&o/sign",
            "&d► &0&o/skull",
            "&d► &0&o/storage",
            "&9► &0&o/skullvalue",
            "&9► &0&o/speed\n"
         )
      );
   }

   private BefehleRegelnModule.TpRequest latestRequestFor(UUID var1) {
      long var2 = System.currentTimeMillis();
      BefehleRegelnModule.TpRequest var4 = null;

      for (Entry var6 : this.requests.entrySet()) {
         BefehleRegelnModule.TpRequest var7 = (BefehleRegelnModule.TpRequest)var6.getValue();
         if (var2 - var7.created > 60000L) {
            this.requests.remove(var6.getKey());
         } else if (var7.target.equals(var1) && (var4 == null || var7.created > var4.created)) {
            var4 = var7;
         }
      }

      return var4;
   }

   private static String requestKey(UUID var0, UUID var1, BefehleRegelnModule.RequestType var2) {
      return var0 + ":" + var1 + ":" + var2.name();
   }

   private void sendRequestButtons(Player var1) {
      TpaButtonsCompat.send(var1);
   }

   private void setPage(int var1, List<String> var2) {
      this.plugin.getConfig().set("befehle-regeln.commands-book.pages.page-" + var1, var2);
   }

   private void setIfMissing(String var1, String var2) {
      if (this.plugin.getConfig().getString(var1) == null) {
         this.plugin.getConfig().set(var1, var2);
      }
   }

   private String worldColor(String var1) {
      return this.cfg("cmi-replacement-v2.world-colors." + var1, "&7");
   }

   private Player online(UUID var1) {
      for (Player var3 : Bukkit.getOnlinePlayers()) {
         if (var3.getUniqueId().equals(var1)) {
            return var3;
         }
      }

      return null;
   }

   private String cfg(String var1, String var2) {
      return this.plugin.getConfig().getString(var1, var2);
   }

   private static String join(String[] var0, int var1) {
      StringBuilder var2 = new StringBuilder();

      for (int var3 = var1; var3 < var0.length; var3++) {
         if (var3 > var1) {
            var2.append(' ');
         }

         var2.append(var0[var3]);
      }

      return var2.toString();
   }

   private static String c(String var0) {
      return TPoDCore.color(var0);
   }

   @EventHandler
   public void onCommandSend(PlayerCommandSendEvent var1) {
      AFKPatch.onCommandSend(this, var1);
   }

   @EventHandler
   public void onWorldChangeAFK(PlayerChangedWorldEvent var1) {
      AFKPatch.onWorldChange(this, var1);
   }

   private enum RequestType {
      TPA,
      TPAHERE;
   }

   private static final class TpRequest {
      final UUID requester;
      final UUID target;
      final BefehleRegelnModule.RequestType type;
      final long created;

      TpRequest(UUID var1, UUID var2, BefehleRegelnModule.RequestType var3) {
         this.requester = var1;
         this.target = var2;
         this.type = var3;
         this.created = System.currentTimeMillis();
      }
   }
}
