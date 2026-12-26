package de.maxzwo.tpodcore;

import java.lang.reflect.Array;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class ClearLagModule {
   private static Object plugin;
   private static Object timerTask;
   private static Object bossBar;
   private static Object spawnEggKey;
   private static boolean manualRunning;
   private static ZonedDateTime nextAutoClear;
   private static ZonedDateTime manualClearTime;
   private static final Set<Integer> autoCountdownSent = new HashSet<>();
   private static final Set<Integer> manualCountdownSent = new HashSet<>();
   private static boolean autoMinuteWarningSent;
   private static boolean autoClearExecuted;
   private static boolean manualMinuteWarningSent;
   private static boolean manualClearExecuted;
   private static final List<Object> KEEP = new ArrayList<>();

   private ClearLagModule() {
   }

   public static synchronized void start(Object var0) {
      if (var0 != null && plugin == null) {
         plugin = var0;

         try {
            ensureConfig();
            if (!cfgBool("systems.clearlag.enabled", true)) {
               info("[ClearLag] System ist in der Config deaktiviert.");
               return;
            }

            createSpawnEggKey();
            registerSpawnListener();
            registerCommand();
            calculateNextAutoClear();
            startTimer();
            info("[ClearLag] In TPoD-Core integriert und aktiviert.");
         } catch (Throwable var2) {
            log("start", var2);
         }
      }
   }

   private static void ensureConfig() throws Exception {
      Object var0 = call(plugin, "getConfig");
      int var1 = 0;

      try {
         Object var2 = call(var0, "getInt", "config-version", 0);
         if (var2 instanceof Number) {
            var1 = ((Number)var2).intValue();
         }

         if (var1 < 38) {
            call(var0, "set", "config-version", 38);
         }
      } catch (Throwable var3) {
      }

      setIfMissing(var0, "systems.clearlag.enabled", true);
      setIfMissing(var0, "clearlag.settings.item-min-age-seconds", 5);
      setIfMissing(var0, "clearlag.bossbar.countdown-title", "&c&lClearlag &8► &e&o%seconds% %unit%");
      setIfMissing(var0, "clearlag.bossbar.finished-title", "&e&lClearlag wurde ausgeführt!");
      setIfMissing(var0, "clearlag.bossbar.show-from-seconds", 60);
      setIfMissing(var0, "clearlag.bossbar.finished-show-ticks", 50);
      setIfMissing(var0, "clearlag.worlds.whitelisted-worlds", Arrays.asList("Lobby", "Farmwelt", "Farmwelt_nether", "Farmwelt_the_end", "CBBIG", "CBSMALL"));
      setIfMissing(var0, "clearlag.blacklist.mobs", Arrays.asList("VILLAGER", "IRON_GOLEM", "ALLAY"));
      setIfMissing(var0, "clearlag.blacklist.items", Arrays.asList("DIAMOND", "NETHER_STAR", "TOTEM_OF_UNDYING"));
      setIfMissing(var0, "clearlag.messages.prefix", "&8<&c&lCLEARLAG&8> ");
      setIfMissing(
         var0,
         "clearlag.messages.warn-minute",
         "&fAlle feindlichen Mobs und<newline>&fauf dem Boden liegende Items<newline>&fwerden um &7%time% Uhr &fgelöscht."
      );
      setIfMissing(var0, "clearlag.messages.cleared", "&fAlle feindlichen Mobs und<newline>&fauf dem Boden liegende Items<newline>&fwurden gelöscht!");
      setIfMissing(var0, "clearlag.messages.next", "&fNächster ClearLag um &7%time% Uhr&f.");
      setIfMissing(var0, "clearlag.messages.no-permission", "&cDazu hast du keine Rechte.");
      setIfMissing(var0, "clearlag.messages.reload", "&aConfig wurde neu geladen.");
      setIfMissing(var0, "clearlag.sounds.enabled", true);
      setIfMissing(var0, "clearlag.sounds.minute-warning.sound", "BLOCK_NOTE_BLOCK_CHIME");
      setIfMissing(var0, "clearlag.sounds.minute-warning.volume", 1.0);
      setIfMissing(var0, "clearlag.sounds.minute-warning.pitch", 1.65);
      setIfMissing(var0, "clearlag.sounds.countdown.sound", "BLOCK_NOTE_BLOCK_CHIME");
      setIfMissing(var0, "clearlag.sounds.countdown.volume", 1.0);
      setIfMissing(var0, "clearlag.sounds.countdown.pitch-5", 1.35);
      setIfMissing(var0, "clearlag.sounds.countdown.pitch-4", 1.5);
      setIfMissing(var0, "clearlag.sounds.countdown.pitch-3", 1.65);
      setIfMissing(var0, "clearlag.sounds.countdown.pitch-2", 1.8);
      setIfMissing(var0, "clearlag.sounds.countdown.pitch-1", 2.0);
      setIfMissing(var0, "clearlag.sounds.finish.first-sound", "BLOCK_NOTE_BLOCK_CHIME");
      setIfMissing(var0, "clearlag.sounds.finish.first-volume", 1.0);
      setIfMissing(var0, "clearlag.sounds.finish.first-pitch", 1.6);
      setIfMissing(var0, "clearlag.sounds.finish.second-sound", "BLOCK_NOTE_BLOCK_CHIME");
      setIfMissing(var0, "clearlag.sounds.finish.second-volume", 1.0);
      setIfMissing(var0, "clearlag.sounds.finish.second-pitch", 2.0);
      if (var1 < 38) {
         call(var0, "set", "clearlag.sounds.minute-warning.pitch", 1.65);
         call(var0, "set", "clearlag.sounds.countdown.pitch-5", 1.35);
         call(var0, "set", "clearlag.sounds.countdown.pitch-4", 1.5);
         call(var0, "set", "clearlag.sounds.countdown.pitch-3", 1.65);
         call(var0, "set", "clearlag.sounds.countdown.pitch-2", 1.8);
         call(var0, "set", "clearlag.sounds.countdown.pitch-1", 2.0);
      }

      call(plugin, "saveConfig");
   }

   private static void setIfMissing(Object var0, String var1, Object var2) throws Exception {
      Object var3 = call(var0, "contains", var1);
      if (!(var3 instanceof Boolean) || !(Boolean)var3) {
         call(var0, "set", var1, var2);
      }
   }

   private static void createSpawnEggKey() {
      try {
         ClassLoader var0 = plugin.getClass().getClassLoader();
         Class var1 = Class.forName("org.bukkit.NamespacedKey", true, var0);
         Class var2 = Class.forName("org.bukkit.plugin.Plugin", true, var0);
         spawnEggKey = var1.getConstructor(var2, String.class).newInstance(plugin, "clearlag_spawned_from_egg");
      } catch (Throwable var3) {
         log("spawn-key", var3);
      }
   }

   private static void registerSpawnListener() throws Exception {
      ClassLoader var0 = plugin.getClass().getClassLoader();
      Class var1 = Class.forName("org.bukkit.event.Listener", true, var0);
      Class var2 = Class.forName("org.bukkit.plugin.EventExecutor", true, var0);
      InvocationHandler var3 = objectProxyHandler((var0x, var1x, var2x) -> null);
      Object var4 = SafeProxy329.newProxyInstance(var0, new Class[]{var1}, var3);
      Object var5 = SafeProxy329.newProxyInstance(var0, new Class[]{var2}, objectProxyHandler((var0x, var1x, var2x) -> {
         if (var1x.getName().equals("execute") && var2x != null && var2x.length == 2) {
            onCreatureSpawn(var2x[1]);
         }

         return null;
      }));
      KEEP.add(var4);
      KEEP.add(var5);
      Class var6 = Class.forName("org.bukkit.Bukkit", true, var0);
      Object var7 = GuiSkin490.invoke(var6.getMethod("getPluginManager"), null, new Object[0]);
      Class var8 = Class.forName("org.bukkit.event.entity.CreatureSpawnEvent", true, var0);
      Class var9 = Class.forName("org.bukkit.event.EventPriority", true, var0);
      Enum var10 = Enum.valueOf(var9, "NORMAL");
      Method var11 = findMethod(var7.getClass(), "registerEvent", 6);
      GuiSkin490.invoke(var11, var7, new Object[]{var8, var4, var10, var5, plugin, false});
   }

   private static void onCreatureSpawn(Object var0) {
      try {
         Object var1 = call(var0, "getSpawnReason");
         if (var1 == null || !"SPAWNER_EGG".equals(String.valueOf(var1))) {
            return;
         }

         if (spawnEggKey == null) {
            return;
         }

         Object var2 = call(var0, "getEntity");
         Object var3 = call(var2, "getPersistentDataContainer");
         ClassLoader var4 = plugin.getClass().getClassLoader();
         Class var5 = Class.forName("org.bukkit.persistence.PersistentDataType", true, var4);
         Object var6 = var5.getField("BYTE").get(null);
         Method var7 = findMethod(var3.getClass(), "set", 3);
         GuiSkin490.invoke(var7, var3, new Object[]{spawnEggKey, var6, (byte)1});
      } catch (Throwable var8) {
         log("spawn-listener", var8);
      }
   }

   private static void registerCommand() throws Exception {
      Object var0 = call(plugin, "getCommand", "clearlag");
      if (var0 != null) {
         ClassLoader var1 = plugin.getClass().getClassLoader();
         Class var2 = Class.forName("org.bukkit.command.CommandExecutor", true, var1);
         Class var3 = Class.forName("org.bukkit.command.TabCompleter", true, var1);
         Object var4 = SafeProxy329.newProxyInstance(var1, new Class[]{var2, var3}, objectProxyHandler((var0x, var1x, var2x) -> {
            if (var1x.getName().equals("onCommand")) {
               return onCommand(var2x[0], (String[])var2x[3]);
            } else {
               return var1x.getName().equals("onTabComplete") ? onTabComplete(var2x[0], (String[])var2x[3]) : null;
            }
         }));
         KEEP.add(var4);
         call(var0, "setExecutor", var4);
         call(var0, "setTabCompleter", var4);
      }
   }

   private static boolean onCommand(Object var0, String[] var1) {
      try {
         if (var1.length == 1 && "next".equalsIgnoreCase(var1[0])) {
            send(var0, color(prefix() + msg("next").replace("%time%", formatHourTime(nextAutoClear))));
            return true;
         } else if (!hasPermission(var0, "clearlag.admin")) {
            send(var0, color(prefix() + msg("no-permission")));
            return true;
         } else if (var1.length == 0) {
            startManualClear();
            return true;
         } else if (var1.length == 1 && "reload".equalsIgnoreCase(var1[0])) {
            call(plugin, "reloadConfig");
            ensureConfig();
            send(var0, color(prefix() + msg("reload")));
            return true;
         } else {
            return true;
         }
      } catch (Throwable var3) {
         log("command", var3);
         return true;
      }
   }

   private static List<String> onTabComplete(Object var0, String[] var1) {
      if (var1.length != 1) {
         return Collections.emptyList();
      }

      ArrayList var2 = new ArrayList();
      var2.add("next");
      if (hasPermission(var0, "clearlag.admin")) {
         var2.add("reload");
      }

      String var3 = var1[0].toLowerCase(Locale.ROOT);
      var2.removeIf(var1x -> !var1x.toLowerCase(Locale.ROOT).startsWith(var3));
      return var2;
   }

   private static void startTimer() throws Exception {
      timerTask = SchedulerCompat.runTaskTimer(plugin, ClearLagModule::checkTimers, 1L, 5L);
   }

   private static void checkTimers() {
      ZonedDateTime var0 = ZonedDateTime.now();
      checkAutomaticClear(var0);
      checkManualClear(var0);
   }

   private static void calculateNextAutoClear() {
      ZonedDateTime var0 = ZonedDateTime.now();
      ZonedDateTime var1 = var0.withSecond(0).withNano(0);
      if (var0.getMinute() < 30) {
         nextAutoClear = var1.withMinute(30);
      } else {
         nextAutoClear = var1.withMinute(0).plusHours(1L);
      }

      if (!nextAutoClear.isAfter(var0)) {
         nextAutoClear = nextAutoClear.plusMinutes(30L);
      }

      autoMinuteWarningSent = false;
      autoClearExecuted = false;
      autoCountdownSent.clear();
   }

   private static void checkAutomaticClear(ZonedDateTime var0) {
      if (nextAutoClear == null) {
         calculateNextAutoClear();
      } else {
         long var1 = Duration.between(var0, nextAutoClear).toMillis();
         int var3 = Math.max(5, cfgInt("clearlag.bossbar.show-from-seconds", 60));
         if (var1 > 0L && var1 <= var3 * 1000L && !manualRunning) {
            int var4 = Math.max(1, (int)Math.ceil(var1 / 1000.0));
            updateBossBarCountdown(var4);
            if (!autoMinuteWarningSent) {
               autoMinuteWarningSent = true;
               playConfigured("minute-warning", 1.65F);
            }
         }

         if (var1 > 0L && var1 <= 5999L) {
            int var5 = (int)Math.ceil(var1 / 1000.0);
            if (var5 >= 1 && var5 <= 5 && autoCountdownSent.add(var5)) {
               playCountdownSound(var5);
            }
         }

         if (!autoClearExecuted && !var0.isBefore(nextAutoClear)) {
            autoClearExecuted = true;
            runClearLag();
            calculateNextAutoClear();
         }
      }
   }

   private static void startManualClear() {
      if (!manualRunning) {
         manualRunning = true;
         manualClearTime = ZonedDateTime.now().plusMinutes(1L);
         manualMinuteWarningSent = true;
         manualClearExecuted = false;
         manualCountdownSent.clear();
         updateBossBarCountdown(60);
         playConfigured("minute-warning", 1.65F);
      }
   }

   private static void checkManualClear(ZonedDateTime var0) {
      if (manualRunning && manualClearTime != null) {
         long var1 = Duration.between(var0, manualClearTime).toMillis();
         int var3 = Math.max(5, cfgInt("clearlag.bossbar.show-from-seconds", 60));
         if (var1 > 0L && var1 <= var3 * 1000L) {
            int var4 = Math.max(1, (int)Math.ceil(var1 / 1000.0));
            updateBossBarCountdown(var4);
         }

         if (var1 > 0L && var1 <= 5999L) {
            int var5 = (int)Math.ceil(var1 / 1000.0);
            if (var5 >= 1 && var5 <= 5 && manualCountdownSent.add(var5)) {
               playCountdownSound(var5);
            }
         }

         if (!manualClearExecuted && !var0.isBefore(manualClearTime)) {
            manualClearExecuted = true;
            runClearLag();
            manualRunning = false;
            manualClearTime = null;
            manualCountdownSent.clear();
         }
      }
   }

   private static void runClearLag() {
      int var0 = 0;
      int var1 = 0;

      try {
         Collection var2 = (Collection)bukkitStatic("getWorlds");
         ClassLoader var3 = plugin.getClass().getClassLoader();
         Class var4 = Class.forName("org.bukkit.entity.Item", true, var3);
         Class var5 = Class.forName("org.bukkit.entity.LivingEntity", true, var3);
         Class var6 = Class.forName("org.bukkit.entity.Monster", true, var3);
         Class var7 = Class.forName("org.bukkit.entity.Slime", true, var3);
         Class var8 = Class.forName("org.bukkit.entity.MagmaCube", true, var3);

         for (Object var10 : var2) {
            if (isWorldAllowed(var10)) {
               for (Object var13 : new ArrayList((Collection)call(var10, "getEntities"))) {
                  if (var4.isInstance(var13)) {
                     int var19 = ((Number)call(var13, "getTicksLived")).intValue();
                     if (var19 >= cfgInt("clearlag.settings.item-min-age-seconds", 5) * 20) {
                        Object var20 = call(var13, "getItemStack");
                        if (var20 != null) {
                           Object var16 = call(var20, "getType");
                           String var17 = enumName(var16);
                           if (var17 != null && !"AIR".equals(var17) && !isProtectedItem(var17) && !hasSpecialItemName(var20)) {
                              call(var13, "remove");
                              var0++;
                           }
                        }
                     }
                  } else if (var5.isInstance(var13)) {
                     Object var14 = call(var13, "getCustomName");
                     if (var14 == null && (spawnEggKey == null || !hasSpawnEggTag(var13))) {
                        String var15 = enumName(call(var13, "getType"));
                        if (!isProtectedMob(var15) && (var6.isInstance(var13) || var7.isInstance(var13) || var8.isInstance(var13))) {
                           call(var13, "remove");
                           var1++;
                        }
                     }
                  }
               }
            }
         }

         showBossBarFinished();
         playFinishSound();
         info("[ClearLag] " + var0 + " Items und " + var1 + " feindliche Mobs entfernt.");
      } catch (Throwable var18) {
         log("clear", var18);
      }
   }

   private static boolean hasSpawnEggTag(Object var0) {
      try {
         Object var1 = call(var0, "getPersistentDataContainer");
         return (Boolean)call(var1, "has", spawnEggKey);
      } catch (Throwable var2) {
         return false;
      }
   }

   private static boolean isWorldAllowed(Object var0) {
      String var1;
      try {
         var1 = String.valueOf(call(var0, "getName"));
      } catch (Throwable var4) {
         return false;
      }

      for (String var3 : cfgStringList("clearlag.worlds.whitelisted-worlds")) {
         if (var3 != null && var3.trim().equalsIgnoreCase(var1)) {
            return true;
         }
      }

      return false;
   }

   private static boolean isProtectedMob(String var0) {
      if (var0 == null) {
         return false;
      }

      for (String var2 : cfgStringList("clearlag.blacklist.mobs")) {
         if (var2 != null && var2.trim().equalsIgnoreCase(var0)) {
            return true;
         }
      }

      return false;
   }

   private static boolean isProtectedItem(String var0) {
      if (var0.endsWith("SHULKER_BOX")) {
         return true;
      }

      if (!"END_PORTAL_FRAME".equals(var0) && !"DRAGON_EGG".equals(var0)) {
         for (String var2 : cfgStringList("clearlag.blacklist.items")) {
            if (var2 != null && var2.trim().equalsIgnoreCase(var0)) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private static boolean hasSpecialItemName(Object var0) {
      try {
         Object var1 = call(var0, "getItemMeta");
         if (var1 == null) {
            return false;
         }

         try {
            Object var2 = call(var1, "hasDisplayName");
            if (var2 instanceof Boolean && (Boolean)var2) {
               return true;
            }
         } catch (Throwable var4) {
         }

         try {
            Object var6 = call(var1, "hasItemName");
            if (var6 instanceof Boolean && (Boolean)var6) {
               return true;
            }
         } catch (Throwable var3) {
         }

         return false;
      } catch (Throwable var5) {
         return false;
      }
   }

   private static void ensureBossBar() {
      if (bossBar == null) {
         try {
            ClassLoader var0 = plugin.getClass().getClassLoader();
            Class var1 = Class.forName("org.bukkit.Bukkit", true, var0);
            Class var2 = Class.forName("org.bukkit.boss.BarColor", true, var0);
            Class var3 = Class.forName("org.bukkit.boss.BarStyle", true, var0);
            Enum var4 = Enum.valueOf(var2, "RED");
            Enum var5 = Enum.valueOf(var3, "SOLID");
            Method var6 = var1.getMethod("createBossBar", String.class, var2, var3, Class.forName("org.bukkit.boss.BarFlag", true, var0).arrayType());
            Object var7 = Array.newInstance(Class.forName("org.bukkit.boss.BarFlag", true, var0), 0);
            bossBar = GuiSkin490.invoke(var6, null, new Object[]{color("&c&lClearlag"), var4, var5, var7});
            call(bossBar, "setVisible", true);
         } catch (Throwable var8) {
            log("bossbar-create", var8);
         }
      }
   }

   private static void syncBossBarPlayers() {
      if (bossBar != null) {
         try {
            call(bossBar, "removeAll");

            for (Object var2 : (Collection)bukkitStatic("getOnlinePlayers")) {
               if (isWorldAllowed(call(var2, "getWorld"))) {
                  call(bossBar, "addPlayer", var2);
               }
            }
         } catch (Throwable var3) {
            log("bossbar-players", var3);
         }
      }
   }

   private static void updateBossBarCountdown(int var0) {
      if (var0 == 60) {
         ensureBossBar();
         if (bossBar != null) {
            String var6 = cfgString("clearlag.bossbar.countdown-title", "&c&lClearlag &8► &e&o%seconds% %unit%")
               .replace("%seconds%", "1")
               .replace("%unit%", "Minute");
            call(bossBar, "setTitle", color(var6));
            call(bossBar, "setProgress", 1.0);
            call(bossBar, "setVisible", true);
            syncBossBarPlayers();
         }
      } else {
         ensureBossBar();
         if (bossBar != null) {
            try {
               String var1 = var0 == 1 ? "Sekunde" : "Sekunden";
               String var2 = cfgString("clearlag.bossbar.countdown-title", "&c&lClearlag &8► &e&o%seconds% %unit%")
                  .replace("%seconds%", String.valueOf(var0))
                  .replace("%unit%", var1);
               call(bossBar, "setTitle", color(var2));
               int var3 = Math.max(5, cfgInt("clearlag.bossbar.show-from-seconds", 60));
               double var4 = Math.max(0.0, Math.min(1.0, (double)var0 / var3));
               call(bossBar, "setProgress", var4);
               call(bossBar, "setVisible", true);
               syncBossBarPlayers();
            } catch (Throwable var7) {
               log("bossbar-countdown", var7);
            }
         }
      }
   }

   private static void showBossBarFinished() {
      ensureBossBar();
      if (bossBar != null) {
         try {
            call(bossBar, "setTitle", color(cfgString("clearlag.bossbar.finished-title", "&e&lClearlag wurde ausgeführt!")));
            call(bossBar, "setProgress", 0.0);
            call(bossBar, "setVisible", true);
            syncBossBarPlayers();
            long var0 = Math.max(20L, cfgInt("clearlag.bossbar.finished-show-ticks", 50));
            SchedulerCompat.runTaskLater(plugin, ClearLagModule::hideBossBar, var0);
         } catch (Throwable var2) {
            log("bossbar-finish", var2);
         }
      }
   }

   private static void hideBossBar() {
      if (bossBar != null) {
         try {
            call(bossBar, "setVisible", false);
            call(bossBar, "removeAll");
         } catch (Throwable var1) {
         }
      }
   }

   private static void broadcastAllowed(String var0) {
      try {
         String[] var1 = var0.replace("<newline>", "\n").split("\n", -1);

         for (Object var4 : (Collection)bukkitStatic("getOnlinePlayers")) {
            Object var5 = call(var4, "getWorld");
            if (isWorldAllowed(var5)) {
               for (int var6 = 0; var6 < var1.length; var6++) {
                  String var7 = var6 == 0 ? prefix() + var1[var6] : "                  " + var1[var6];
                  send(var4, color(var7));
               }
            }
         }
      } catch (Throwable var8) {
         log("broadcast", var8);
      }
   }

   private static void playCountdownSound(int var0) {
      ClearLagAudio236.countdown(plugin, var0);
   }

   private static void playConfigured(String var0, float var1) {
      ClearLagAudio236.start(plugin);
   }

   private static void playFinishSound() {
      ClearLagAudio236.finish(plugin);
   }

   private static void playSoundAll(String var0, float var1, float var2) {
      if (cfgBool("clearlag.sounds.enabled", true)) {
         ClearLagSoundCompat234.play(plugin, var0, var1, var2);
      }
   }

   private static String countdown(int var0) {
      return var0 == 1 ? "&71 Sekunde" : "&7" + var0 + " Sekunden";
   }

   private static String prefix() {
      return cfgString("clearlag.messages.prefix", "&8<&c&lCLEARLAG&8> ");
   }

   private static String msg(String var0) {
      return cfgString("clearlag.messages." + var0, "");
   }

   private static String formatHourTime(ZonedDateTime var0) {
      return String.format("%02d:%02d", var0.getHour(), var0.getMinute());
   }

   private static String formatMinuteTime(ZonedDateTime var0) {
      return String.format("%02d:%02d", var0.getHour(), var0.getMinute());
   }

   private static boolean hasPermission(Object var0, String var1) {
      try {
         return (Boolean)call(var0, "hasPermission", var1);
      } catch (Throwable var3) {
         return false;
      }
   }

   private static void send(Object var0, String var1) throws Exception {
      call(var0, "sendMessage", var1);
   }

   private static String color(String var0) {
      if (var0 == null) {
         return "";
      }

      char[] var1 = var0.toCharArray();
      String var2 = "0123456789AaBbCcDdEeFfKkLlMmNnOoRrXx";

      for (int var3 = 0; var3 < var1.length - 1; var3++) {
         if (var1[var3] == '&' && var2.indexOf(var1[var3 + 1]) >= 0) {
            var1[var3] = 167;
         }
      }

      return new String(var1);
   }

   private static String enumName(Object var0) {
      if (var0 == null) {
         return null;
      }

      try {
         return String.valueOf(call(var0, "name"));
      } catch (Throwable var2) {
         return String.valueOf(var0);
      }
   }

   private static Object bukkitStatic(String var0) throws Exception {
      Class var1 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
      return GuiSkin490.invoke(var1.getMethod(var0), null, new Object[0]);
   }

   private static String cfgString(String var0, String var1) {
      try {
         Object var2 = call(call(plugin, "getConfig"), "getString", var0, var1);
         return var2 == null ? var1 : String.valueOf(var2);
      } catch (Throwable var3) {
         return var1;
      }
   }

   private static int cfgInt(String var0, int var1) {
      try {
         return ((Number)call(call(plugin, "getConfig"), "getInt", var0, var1)).intValue();
      } catch (Throwable var3) {
         return var1;
      }
   }

   private static double cfgDouble(String var0, double var1) {
      try {
         return ((Number)call(call(plugin, "getConfig"), "getDouble", var0, var1)).doubleValue();
      } catch (Throwable var4) {
         return var1;
      }
   }

   private static boolean cfgBool(String var0, boolean var1) {
      try {
         return (Boolean)call(call(plugin, "getConfig"), "getBoolean", var0, var1);
      } catch (Throwable var3) {
         return var1;
      }
   }

   private static List<String> cfgStringList(String var0) {
      try {
         return (List<String>)call(call(plugin, "getConfig"), "getStringList", var0);
      } catch (Throwable var2) {
         return Collections.emptyList();
      }
   }

   private static InvocationHandler objectProxyHandler(ClearLagModule.ProxyBody var0) {
      return (var1, var2, var3) -> {
         String var4 = var2.getName();
         if (var4.equals("equals") && var2.getParameterCount() == 1) {
            return var1 == var3[0];
         } else if (var4.equals("hashCode") && var2.getParameterCount() == 0) {
            return System.identityHashCode(var1);
         } else {
            return var4.equals("toString") && var2.getParameterCount() == 0 ? "TPoD-Core ClearLag proxy" : var0.call(var1, var2, var3);
         }
      };
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = findCompatible(var0.getClass(), var1, var2);
      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static Method findCompatible(Class<?> var0, String var1, Object[] var2) throws NoSuchMethodException {
      for (Class var3 = var0; var3 != null; var3 = var3.getSuperclass()) {
         for (Method var7 : var3.getDeclaredMethods()) {
            if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length && compatible(var7.getParameterTypes(), var2)) {
               var7.setAccessible(true);
               return var7;
            }
         }
      }

      for (Method var11 : var0.getMethods()) {
         if (var11.getName().equals(var1) && var11.getParameterCount() == var2.length && compatible(var11.getParameterTypes(), var2)) {
            return var11;
         }
      }

      throw new NoSuchMethodException(var0.getName() + "." + var1 + "/" + var2.length);
   }

   private static boolean compatible(Class<?>[] var0, Object[] var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] != null) {
            Class var3 = wrap(var0[var2]);
            if (!var3.isAssignableFrom(var1[var2].getClass())) {
               return false;
            }
         }
      }

      return true;
   }

   private static Class<?> wrap(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == double.class) {
         return Double.class;
      } else {
         return var0 == char.class ? Character.class : var0;
      }
   }

   private static Method findMethod(Class<?> var0, String var1, int var2) throws NoSuchMethodException {
      for (Method var6 : var0.getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2) {
            var6.setAccessible(true);
            return var6;
         }
      }

      for (Class var8 = var0; var8 != null; var8 = var8.getSuperclass()) {
         for (Method var7 : var8.getDeclaredMethods()) {
            if (var7.getName().equals(var1) && var7.getParameterCount() == var2) {
               var7.setAccessible(true);
               return var7;
            }
         }
      }

      throw new NoSuchMethodException(var0.getName() + "." + var1 + "/" + var2);
   }

   private static void info(String var0) {
      try {
         Object var1 = call(plugin, "getLogger");
         call(var1, "info", var0);
      } catch (Throwable var2) {
      }
   }

   private static void log(String var0, Throwable var1) {
      try {
         Object var2 = call(plugin, "getLogger");
         call(var2, "warning", "[ClearLag] Fehler bei " + var0 + ": " + root(var1));
      } catch (Throwable var3) {
      }
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null) {
         var1 = var1.getCause();
      }

      return var1.getClass().getSimpleName() + ": " + var1.getMessage();
   }

   private interface ProxyBody {
      Object call(Object var1, Method var2, Object[] var3) throws Throwable;
   }
}
