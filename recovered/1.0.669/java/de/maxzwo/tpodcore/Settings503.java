package de.maxzwo.tpodcore;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Settings503 {
   static Object plugin;
   static Path file;
   private static volatile Properties data = new Properties();
   private static boolean installed;
   static final Map<String, String> DEFAULTS = Map.ofEntries(
      Map.entry("mention-sound", "true"),
      Map.entry("mention-tone", "chime"),
      Map.entry("msg-sound", "true"),
      Map.entry("msg-tone", "chime"),
      Map.entry("clearlag-sound", "true"),
      Map.entry("pet-sound", "true"),
      Map.entry("legacy-sound", "false"),
      Map.entry("auto-fly", "false"),
      Map.entry("recipes", "false"),
      Map.entry("offline-skin", "true"),
      Map.entry("smileys", "true"),
      Map.entry("automessages", "true"),
      Map.entry("mentions", "all"),
      Map.entry("trade", "true"),
      Map.entry("friend-chat", "true"),
      Map.entry("friend-notices", "true"),
      Map.entry("friend-tab", "true"),
      Map.entry("msg", "all"),
      Map.entry("pay", "all"),
      Map.entry("mail", "all"),
      Map.entry("tpa", "all"),
      Map.entry("friend-requests", "true"),
      Map.entry("hide-money", "false"),
      Map.entry("nightvision", "false"),
      Map.entry("glow", "false"),
      Map.entry("glow-color", "own"),
      Map.entry("arrows", "false"),
      Map.entry("arrow-color", "own")
   );

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return RankCommands.call(var0, var1, var2);
   }

   static Object stat(String var0, String var1, Object... var2) throws Exception {
      return RankCommands.stat(var0, var1, var2);
   }

   static UUID id(Object var0) throws Exception {
      return (UUID)call(var0, "getUniqueId");
   }

   public static String get(Object var0, String var1) {
      String var10000;
      try {
         var10000 = data.getProperty(id(var0) + "." + var1, DEFAULTS.getOrDefault(var1, ""));
      } catch (Exception var2) {
         return Shoulder637.setting(DEFAULTS.getOrDefault(var1, ""), var1);
      }

      return Shoulder637.setting(var10000, var1);
   }

   public static boolean on(Object var0, String var1) {
      return Boolean.parseBoolean(get(var0, var1));
   }

   public static synchronized void set(Object var0, String var1, String var2) throws Exception {
      Properties var3 = (Properties)data.clone();
      var3.setProperty(id(var0) + "." + var1, var2);
      save(var3);
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static synchronized void save(Properties var0) throws Exception {
      Files.createDirectories(file.getParent());
      Path var1 = Files.createTempFile(file.getParent(), "settings-", ".tmp");

      try {
         Throwable var2 = null;
         Object var3 = null;

         try {
            OutputStream var4 = Files.newOutputStream(var1);

            try {
               var0.store(var4, "TPoD individual player settings");
            } finally {
               if (var4 != null) {
                  var4.close();
               }
            }
         } catch (Throwable var20) {
            if (var2 == null) {
               var2 = var20;
            } else if (var2 != var20) {
               var2.addSuppressed(var20);
            }

            throw var2;
         }

         try {
            Files.move(var1, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException var18) {
            Files.move(var1, file, StandardCopyOption.REPLACE_EXISTING);
         }

         data = var0;
      } finally {
         Files.deleteIfExists(var1);
      }
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void install(Object var0) throws Exception {
      if (!installed) {
         plugin = var0;
         file = ((File)call(var0, "getDataFolder")).toPath().resolve("player-settings.properties");
         Properties var1 = new Properties();
         if (Files.exists(file)) {
            Throwable var2 = null;
            Object var3 = null;

            try {
               InputStream var4 = Files.newInputStream(file);

               try {
                  var1.load(var4);
               } finally {
                  if (var4 != null) {
                     var4.close();
                  }
               }
            } catch (Throwable var13) {
               if (var2 == null) {
                  var2 = var13;
               } else if (var2 != var13) {
                  var2.addSuppressed(var13);
               }

               throw var2;
            }
         }

         data = var1;
         Object var14 = call(var0, "getConfig");
         boolean var15 = false;

         for (Entry var16 : Map.of("glow", "legend", "nightvision", "platin", "nachtsicht", "platin").entrySet()) {
            String var6 = "rank-benefits.commands." + (String)var16.getKey() + ".minimum-rank";
            if (!((String)var16.getValue()).equals(String.valueOf(call(var14, "get", var6, "")))) {
               call(var14, "set", var6, var16.getValue());
               var15 = true;
            }

            String var7 = "rank-benefits.commands." + (String)var16.getKey() + ".prepared-only";
            if (!Boolean.FALSE.equals(call(var14, "get", var7, true))) {
               call(var14, "set", var7, false);
               var15 = true;
            }
         }

         if (var15) {
            call(var0, "saveConfig");
         }

         for (String var17 : List.of("nightvision", "glow")) {
            Object var21 = call(var0, "getCommand", var17);
            if (var21 != null) {
               call(var21, "setExecutor", PlayerSystems479.proxy("org.bukkit.command.CommandExecutor", (var1x, var2x, var3x) -> {
                  if (!var2x.getName().equals("onCommand")) {
                     return PlayerSystems479.objectMethod(var1x, var2x, var3x);
                  }

                  Object var4x = var3x[0];
                  if (!Class.forName("org.bukkit.entity.Player").isInstance(var4x)) {
                     return true;
                  }

                  togglePower(var4x, var17);
                  return true;
               }));
            }
         }

         for (String var18 : List.of("msg", "pay", "mail", "tpa", "tpahere")) {
            wrap(var18);
         }

         PlayerSystems479.event(
            "org.bukkit.event.player.PlayerCommandSendEvent",
            var0x -> {
               try {
                  Object var1x = call(var0x, "getPlayer");
                  Collection var2x = (Collection)call(var0x, "getCommands");
                  var2x.removeIf(
                     var1xx -> {
                        String var2xx = var1xx.contains(":") ? var1xx.substring(var1xx.indexOf(58) + 1) : var1xx;
                        return Set.of("nightvision", "nachtsicht", "nachtischt", "nighvision").contains(var2xx) && PlayerSystems479.rank(var1x) < 3
                           || var2xx.equals("glow") && PlayerSystems479.rank(var1x) < 2;
                     }
                  );
               } catch (Exception var3x) {
                  PlayerSystems479.error(var3x);
               }
            }
         );
         PlayerEffects503.install();
         installed = true;
      }
   }

   static void wrap(String var0) throws Exception {
      Object var1 = call(plugin, "getCommand", var0);
      if (var1 != null) {
         Object var2 = call(var1, "getExecutor");
         if (var2 != null) {
            call(var1, "setExecutor", PlayerSystems479.proxy("org.bukkit.command.CommandExecutor", (var2x, var3, var4) -> {
               if (!var3.getName().equals("onCommand")) {
                  return PlayerSystems479.objectMethod(var2x, var3, var4);
               }

               String[] var5 = (String[])var4[3];
               if (var5.length > 0 && var5[0].matches("[A-Za-z0-9_]{1,16}")) {
                  Object var6 = PlayerSystems479.known(var5[0]);
                  if (var6 != null && !allowed(var4[0], var6, var0.equals("tpahere") ? "tpa" : var0, true)) {
                     return true;
                  }
               }

               return call(var2, "onCommand", var4);
            }));
         }
      }
   }

   public static boolean allowed(Object var0, Object var1, String var2, boolean var3) {
      if (Staff523.denied(var0, var1, var3)) {
         return false;
      }

      if (!Ignore517.allowed(var0, var1, var3)) {
         return false;
      }

      boolean var4 = PlayerSystems479.samePlayer(var0, var1) || get(var1, var2).equals("all") || get(var1, var2).equals("friends") && friend(var0, var1);
      if (!var4 && var3) {
         String var10001;
         label41: {
            String var5 = var2;
            switch (var2.hashCode()) {
               case 108417:
                  if (var5.equals("msg")) {
                     var10001 = "private Nachrichten";
                     break label41;
                  }
                  break;
               case 110760:
                  if (var5.equals("pay")) {
                     var10001 = "Münzüberweisungen";
                     break label41;
                  }
                  break;
               case 115045:
                  if (var5.equals("tpa")) {
                     var10001 = "Teleportanfragen";
                     break label41;
                  }
            }

            var10001 = "diese Aktion";
         }

         PlayerSystems479.msg(var0, "&cDieser Spieler erlaubt " + var10001 + (get(var1, var2).equals("friends") ? " nur von Freunden." : " nicht."));
      }

      return var4;
   }

   static boolean friend(Object var0, Object var1) {
      try {
         return Friends481.areFriends(id(var0), id(var1));
      } catch (Exception var2) {
         return false;
      }
   }

   public static boolean friendRequest(Object var0, Object var1) {
      if (on(var1, "friend-requests")) {
         return true;
      }

      PlayerSystems479.msg(var0, "&cDieser Spieler hat Freundschaftsanfragen deaktiviert!");
      return false;
   }

   public static void togglePower(Object var0, String var1) throws Exception {
      int var2 = var1.equals("nightvision") ? 3 : 2;
      if (PlayerSystems479.rank(var0) < var2) {
         PlayerSystems479.msg(
            var0, "&cDu benötigst mindestens " + RankRules485.arrow(var2) + RankCommands.display(PlayerSystems479.RANKS.get(var2)) + "&c, um dies zu nutzen."
         );
      } else {
         set(var0, var1, Boolean.toString(!on(var0, var1)));
         PlayerEffects503.power(var0, var1, true);
      }
   }

   public static String smileys(Object var0, String var1) {
      if (on(var0, "smileys")) {
         return ChatColors249.replaceSmileys(var1);
      }

      try {
         Field var2 = ChatColors249.class.getDeclaredField("MAP");
         var2.setAccessible(true);
         String var3 = var1;

         for (Entry var4 : ((Map)var2.get(null)).entrySet()) {
            StringBuilder var6 = new StringBuilder("§x");
            char[] var10;
            int var9 = (var10 = var4.getValue().toString().toCharArray()).length;

            for (int var8 = 0; var8 < var9; var8++) {
               char var7 = var10[var8];
               var6.append('§').append(var7);
            }

            var3 = var3.replace("\ue000" + var4.getKey() + "\ue001", var6.toString());
         }

         return var3;
      } catch (Exception var11) {
         return var1;
      }
   }

   static String rawBadge(Object var0, Object var1) {
      return !on(var0, "friend-chat") ? "" : FriendPresentation483.badge(var0, var1);
   }

   public static String mention(Object var0, Object var1, String var2) throws Exception {
      String var3 = get(var0, "mentions");
      if (!PlayerSystems479.samePlayer(var0, var1) && !var3.equals("none") && (!var3.equals("friends") || friend(var0, var1))) {
         String var4 = String.valueOf(call(var0, "getName"));
         Pattern var5 = Pattern.compile("(?i)(?<![A-Za-z0-9_])" + Pattern.quote(var4) + "(?![A-Za-z0-9_])");
         Matcher var6 = var5.matcher(var2);
         if (!var6.find()) {
            return var2;
         }

         Sounds505.notification(var0, "mention");
         StringBuilder var7 = new StringBuilder();
         int var8 = 0;
         String var9 = "§f";

         do {
            String var10 = var2.substring(var8, var6.start());
            var7.append(var10);
            Matcher var11 = Pattern.compile("(?i)§x(?:§[0-9a-f]){6}|§[0-9a-fr]").matcher(var10);

            while (var11.find()) {
               var9 = var11.group().equalsIgnoreCase("§r") ? "§f" : var11.group();
            }

            var7.append("§b").append(var6.group()).append(var9);
            var8 = var6.end();
         } while (var6.find());

         return var7.append(var2.substring(var8)).toString();
      } else {
         return var2;
      }
   }

   public static void autoTellraw(Object var0, String var1) throws Exception {
      if (automessage(var0)) {
         Method var2 = Class.forName("de.maxzwo.tpodcore.Patch270").getDeclaredMethod("tellraw", Object.class, String.class);
         var2.setAccessible(true);
         var2.invoke(null, var0, var1);
      }
   }

   public static boolean automessage(Object var0) {
      return on(var0, "automessages");
   }

   public static boolean trade(Object var0) {
      try {
         return data.containsKey(id(var0) + ".trade") ? on(var0, "trade") : !((Set)call(var0, "getScoreboardTags")).contains("tpodcore_tradechat_off");
      } catch (Exception var1) {
         return on(var0, "trade");
      }
   }

   public static void trade(Object var0, boolean var1) {
      try {
         set(var0, "trade", Boolean.toString(var1));
         call(var0, var1 ? "removeScoreboardTag" : "addScoreboardTag", "tpodcore_tradechat_off");
      } catch (Exception var3) {
         PlayerSystems479.error(var3);
      }
   }

   public static void tradeChat(Object var0, String var1) throws Exception {
      String var2 = smileys(var0, var1);
      String var3 = TagPrefix320.format(var0);

      for (Object var4 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
         if (!Ignore517.isIgnoring(var4, var0) && trade(var4)) {
            String var6 = RankBadges490.active(var4) ? RankBadges490.chatPrefix(var0, var3) : var3;
            Object var7 = RankCommands.component("§8[§6⛂§8] " + rawBadge(var4, var0) + var6);
            Object var8 = RankCommands.component(" §8» §f" + mention(var4, var0, var2));
            var7 = call(var7, "clickEvent", stat("net.kyori.adventure.text.event.ClickEvent", "suggestCommand", "/msg " + call(var0, "getName") + " "));
            call(var4, "sendMessage", call(var7, "append", var8));
         }
      }

      try {
         call(stat("org.bukkit.Bukkit", "getConsoleSender"), "sendMessage", var3 + " §8» §f" + var2);
      } catch (Exception var9) {
      }
   }

   public static String moneyValue(String var0, UUID var1, String var2) {
      return Set.of("muenzen", "muenzen_number", "muenzen_zahl").contains(var2) ? money(var1, var0) : var0;
   }

   public static String money(UUID var0, String var1) {
      return Boolean.parseBoolean(data.getProperty(var0 + ".hide-money", "false")) ? "§7Versteckt" : var1;
   }

   public static String colorKey(Object var0, String var1) {
      String var2 = get(var0, var1);
      int var3 = PlayerSystems479.rank(var0);
      int var4 = PlayerSystems479.RANKS.indexOf(var2);
      return !var2.equals("own") && var4 >= 0 && var4 <= var3 ? var2 : PlayerSystems479.group(var0);
   }

   public static String color(Object var0, String var1) {
      return RankColor446.color(colorKey(var0, var1));
   }

   public static String nextColor(Object var0, String var1) {
      ArrayList var2 = new ArrayList<>(PlayerSystems479.RANKS.subList(0, PlayerSystems479.rank(var0) + 1));
      var2.add("own");
      int var3 = var2.indexOf(get(var0, var1));
      return (String)var2.get((Math.max(-1, var3) + 1) % var2.size());
   }

   public static String tagColor(Object var0) {
      return PvpCombat598.glowColor(
         Staff524.on(var0, "glow") && PlayerSystems479.rank(var0) >= 2 ? PlayerEffects503.legacyColor(color(var0, "glow-color")) : "§f", var0
      );
   }

   public static String hologram(String var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = var0;
      String var2 = var0.replaceAll("(?i)§[0-9a-fk-orx]", "");
      boolean var3 = var2.stripLeading().matches("[0-9]{1,3}\\s*[-.)»].*");

      for (String var4 : PlayerSystems479.RANKS) {
         ArrayList var6 = new ArrayList<>(List.of(RankCommands.display(var4)));
         if (var4.equals("inhaber")) {
            var6.add("Owner");
         }

         for (String var7 : var6) {
            StringBuilder var9 = new StringBuilder();
            char[] var13;
            int var12 = (var13 = var7.toCharArray()).length;

            for (int var11 = 0; var11 < var12; var11++) {
               char var10 = var13[var11];
               var9.append("(?:§[0-9a-fk-orx])*").append(Pattern.quote(String.valueOf(var10)));
            }

            String var14 = var3
               ? "(?:(?:§[0-9a-fk-orx])|\\s)+(?:[|»](?:(?:§[0-9a-fk-orx])|\\s)*)?"
               : "(?:(?:§[0-9a-fk-orx])|\\s)*[|»](?:(?:§[0-9a-fk-orx])|\\s)*";
            String var15 = "(?i)(?<![A-Za-z0-9_])" + var9 + var14 + "([A-Za-z0-9_]{1,16})(?![A-Za-z0-9_])";
            var1 = var1.replaceAll(var15, Matcher.quoteReplacement("§f" + RankBadges490.glyph(var4) + " §f") + "$1");
         }
      }

      return var1;
   }

   public static synchronized void apply(Object var0, Map<String, String> var1) throws Exception {
      Properties var2 = (Properties)data.clone();

      for (Entry var3 : var1.entrySet()) {
         var2.setProperty(id(var0) + "." + (String)var3.getKey(), (String)var3.getValue());
      }

      save(var2);
   }
}
