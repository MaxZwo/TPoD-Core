package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PlayerEffects503 {
   static final Map<UUID, String> flightContext = new HashMap<>();
   static final Set<UUID> autoFlight = new HashSet<>();
   static final Set<UUID> nightApplied = new HashSet<>();
   static final Set<UUID> glowApplied = new HashSet<>();
   static final Map<UUID, String> glowColors = new HashMap<>();
   static final List<PlayerEffects503.Arrow> arrows = new ArrayList<>();
   static final Map<Object, Map<UUID, Object[]>> teams = new IdentityHashMap<>();

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   static Object stat(String var0, String var1, Object... var2) throws Exception {
      return Settings503.stat(var0, var1, var2);
   }

   static UUID id(Object var0) throws Exception {
      return Settings503.id(var0);
   }

   static void safely(PlayerEffects503.Task var0) {
      try {
         var0.run();
      } catch (Exception var2) {
         PlayerSystems479.error(var2);
      }
   }

   public static void install() throws Exception {
      PlayerSystems479.event("org.bukkit.event.player.PlayerJoinEvent", var0x -> safely(() -> {
         Object var1x = call(var0x, "getPlayer");
         PlayerSystems479.later(() -> safely(() -> join(var1x)));
      }));
      PlayerSystems479.event("org.bukkit.event.player.PlayerChangedWorldEvent", var0x -> safely(() -> {
         Object var1x = call(var0x, "getPlayer");
         PlayerSystems479.later(() -> safely(() -> {
            power(var1x, "nightvision", false);
            power(var1x, "glow", false);
            autoFly(var1x);
         }));
      }));
      PlayerSystems479.event("org.bukkit.event.player.PlayerRespawnEvent", var0x -> safely(() -> {
         Object var1x = call(var0x, "getPlayer");
         PlayerSystems479.later(() -> safely(() -> {
            power(var1x, "nightvision", false);
            power(var1x, "glow", false);
         }));
      }));
      PlayerSystems479.event("org.bukkit.event.player.PlayerTeleportEvent", var0x -> safely(() -> {
         if (!Boolean.TRUE.equals(call(var0x, "isCancelled"))) {
            Object var1x = call(var0x, "getPlayer");
            PlayerSystems479.later(() -> safely(() -> autoFly(var1x)));
         }
      }));
      PlayerSystems479.event("org.bukkit.event.player.PlayerQuitEvent", var0x -> safely(() -> {
         Object var1x = call(var0x, "getPlayer");
         flightContext.remove(id(var1x));
         autoFlight.remove(id(var1x));
         nightApplied.remove(id(var1x));
         glowApplied.remove(id(var1x));
         glowColors.remove(id(var1x));
         fallbackTeams(var1x, false);
      }));
      PlayerSystems479.event(
         "org.bukkit.event.entity.ProjectileLaunchEvent",
         var0x -> safely(
            () -> {
               if (!Boolean.TRUE.equals(call(var0x, "isCancelled"))) {
                  Object var1x = call(var0x, "getEntity");
                  if (Class.forName("org.bukkit.entity.AbstractArrow").isInstance(var1x)) {
                     Object var2x = call(var1x, "getShooter");
                     if (var2x != null
                        && Class.forName("org.bukkit.entity.Player").isInstance(var2x)
                        && Settings503.on(var2x, "arrows")
                        && PlayerSystems479.rank(var2x) >= 2) {
                        arrows.add(new PlayerEffects503.Arrow(var1x, id(var2x)));
                     }
                  }
               }
            }
         )
      );
      Object var0 = stat("org.bukkit.Bukkit", "getScheduler");
      Method var1 = Class.forName("org.bukkit.scheduler.BukkitScheduler")
         .getMethod("runTaskTimer", Class.forName("org.bukkit.plugin.Plugin"), Runnable.class, long.class, long.class);
      var1.invoke(var0, Settings503.plugin, PlayerEffects503::tick, 20L, 20L);
      var1.invoke(var0, Settings503.plugin, PlayerEffects503::arrowTick, 2L, 2L);

      for (Object var2 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
         join(var2);
      }
   }

   static void join(Object var0) throws Exception {
      if (Boolean.TRUE.equals(call(var0, "isOnline"))) {
         flightContext.remove(id(var0));
         power(var0, "nightvision", false);
         power(var0, "glow", false);
         recipes(var0);
         autoFly(var0);
      }
   }

   public static void power(Object var0, String var1, boolean var2) throws Exception {
      if (!PetAudio611.suppressGlow(var0, var1)) {
         if (!PvpCombat598.powerOverride(var0, var1)) {
            UUID var3 = id(var0);
            boolean var4 = var1.equals("nightvision");
            boolean var5 = Staff524.on(var0, var1) && PlayerSystems479.rank(var0) >= (var4 ? 3 : 2);
            if (var4) {
               Object var6 = Class.forName("org.bukkit.potion.PotionEffectType").getField("NIGHT_VISION").get(null);
               if (var5) {
                  Object var7 = Staff528.call(var0, "getPotionEffect", new Object[]{var6});
                  boolean var8 = var7 != null && Boolean.TRUE.equals(Staff528.call(var7, "isInfinite", new Object[0]));
                  if (!var8) {
                     Object var9 = Class.forName("org.bukkit.potion.PotionEffect")
                        .getConstructor(Class.forName("org.bukkit.potion.PotionEffectType"), int.class, int.class, boolean.class, boolean.class, boolean.class)
                        .newInstance(var6, -1, 0, true, false, false);
                     Staff528.call(var0, "addPotionEffect", new Object[]{var9});
                  }

                  nightApplied.add(var3);
               } else {
                  boolean var11 = nightApplied.remove(var3);
                  if (var2 || var11 || Staff524.on(var0, "nightvision")) {
                     Staff528.call(var0, "removePotionEffect", new Object[]{var6});
                  }
               }
            } else {
               boolean var10 = glowApplied.contains(var3);
               String var12 = Settings503.tagColor(var0);
               if (var5 || var10 || Staff524.on(var0, "glow")) {
                  Staff528.call(var0, "setGlowing", new Object[]{var5});
                  if (var5) {
                     glowApplied.add(var3);
                  } else {
                     glowApplied.remove(var3);
                  }
               }

               if (var5 != var10 || !var12.equals(glowColors.get(var3))) {
                  glowColors.put(var3, var12);
                  RankBadges490.refresh();
               }

               if (var5 || var10) {
                  fallbackTeams(var0, var5);
               }
            }

            if (var2) {
               PlayerSystems479.msg(
                  var0, "&8► " + (var4 ? "&5Dauerhafte Nachtsicht" : "&bDauerhafter Glow-Effekt") + " &8» " + (var5 ? "&aAktiviert" : "&cDeaktiviert")
               );
            }

            Staff528.finish(var0, var1);
         }
      }
   }

   static void tick() {
      try {
         for (Object var0 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
            safely(() -> power(var0, "nightvision", false));
            safely(() -> power(var0, "glow", false));
         }
      } catch (Exception var2) {
         PlayerSystems479.error(var2);
      }
   }

   public static String legacyColor(String var0) {
      String var1 = var0.replace('&', '§');
      if (var1.matches("§[0-9a-f]")) {
         return var1;
      }

      int var2 = rgb(var1);
      int var3 = 15;
      int var4 = Integer.MAX_VALUE;
      int[] var5 = new int[]{
         0, 170, 43520, 43690, 11141120, 11141290, 16755200, 11184810, 5592405, 5592575, 5635925, 5636095, 16733525, 16733695, 16777045, 16777215
      };

      for (int var6 = 0; var6 < var5.length; var6++) {
         int var7 = var5[var6];
         int var8 = 0;
         int[] var12;
         int var11 = (var12 = new int[]{0, 8, 16}).length;

         for (int var10 = 0; var10 < var11; var10++) {
            int var9 = var12[var10];
            int var13 = (var2 >> var9 & 0xFF) - (var7 >> var9 & 0xFF);
            var8 += var13 * var13;
         }

         if (var8 < var4) {
            var4 = var8;
            var3 = var6;
         }
      }

      return "§" + "0123456789abcdef".charAt(var3);
   }

   static int rgb(String var0) {
      String var1 = var0.replace("§x", "").replace("§", "").replace("&#", "").replace("#", "");
      if (var1.matches("[0-9a-fA-F]{6}")) {
         return Integer.parseInt(var1, 16);
      }

      int[] var2 = new int[]{
         0, 170, 43520, 43690, 11141120, 11141290, 16755200, 11184810, 5592405, 5592575, 5635925, 5636095, 16733525, 16733695, 16777045, 16777215
      };
      int var3 = "0123456789abcdef".indexOf(var1.toLowerCase(Locale.ROOT));
      return var3 >= 0 ? var2[var3] : 16777215;
   }

   static void fallbackTeams(Object var0, boolean var1) throws Exception {
      Object var2 = call(stat("org.bukkit.Bukkit", "getPluginManager"), "getPlugin", "TAB");
      if (var2 == null || !Boolean.TRUE.equals(call(var2, "isEnabled"))) {
         for (Object var3 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
            Object var5 = call(var3, "getScoreboard");
            Map var6 = teams.computeIfAbsent(var5, var0x -> new HashMap<>());
            Object[] var7 = (Object[])var6.get(id(var0));
            String var8 = String.valueOf(call(var0, "getName"));
            if (!var1) {
               if (var7 != null) {
                  Object var9 = var7[0];
                  call(var9, "unregister");
                  if (var7[1] != null) {
                     call(var7[1], "addEntry", var8);
                  }

                  var6.remove(id(var0));
               }
            } else {
               Object var13;
               if (var7 == null) {
                  Object var10 = call(var5, "getEntryTeam", var8);
                  String var11 = "tg" + id(var0).toString().replace("-", "").substring(0, 14);
                  var13 = call(var5, "getTeam", var11);
                  if (var13 == null) {
                     var13 = call(var5, "registerNewTeam", var11);
                  }

                  if (var10 != null) {
                     call(var13, "setPrefix", call(var10, "getPrefix"));
                     call(var13, "setSuffix", call(var10, "getSuffix"));
                  }

                  call(var13, "addEntry", var8);
                  var6.put(id(var0), new Object[]{var13, var10});
               } else {
                  var13 = var7[0];
               }

               String[] var14 = new String[]{
                  "BLACK",
                  "DARK_BLUE",
                  "DARK_GREEN",
                  "DARK_AQUA",
                  "DARK_RED",
                  "DARK_PURPLE",
                  "GOLD",
                  "GRAY",
                  "DARK_GRAY",
                  "BLUE",
                  "GREEN",
                  "AQUA",
                  "RED",
                  "LIGHT_PURPLE",
                  "YELLOW",
                  "WHITE"
               };
               int var15 = "0123456789abcdef".indexOf(legacyColor(Settings503.color(var0, "glow-color")).charAt(1));
               Enum var12 = Enum.valueOf((Class<Enum>)Class.forName("org.bukkit.ChatColor"), var14[var15]);
               call(var13, "setColor", var12);
            }
         }
      }
   }

   static Object plot(Object var0) throws Exception {
      Object var1 = call(stat("org.bukkit.Bukkit", "getPluginManager"), "getPlugin", "PlotSquared");
      if (var1 == null) {
         return null;
      }

      ClassLoader var2 = var1.getClass().getClassLoader();
      Class var3 = Class.forName("com.plotsquared.core.player.PlotPlayer", true, var2);
      Object var4 = var3.getMethod("from", Object.class).invoke(null, var0);
      return call(var4, "getCurrentPlot");
   }

   static boolean plotFly(Object var0) throws Exception {
      if (var0 == null) {
         return true;
      }

      Class var1 = Class.forName("com.plotsquared.core.plot.flag.implementations.FlyFlag", true, var0.getClass().getClassLoader());
      return Boolean.TRUE.equals(call(var0, "getFlag", var1));
   }

   public static void autoFly(Object var0) throws Exception {
      if (Boolean.TRUE.equals(call(var0, "isOnline"))) {
         UUID var1 = id(var0);
         String var2 = String.valueOf(call(var0, "getGameMode"));
         boolean var3 = var2.equals("CREATIVE") || var2.equals("SPECTATOR");
         String var4 = String.valueOf(call(call(var0, "getWorld"), "getName"));
         boolean var5 = var4.equalsIgnoreCase("CBSMALL") || var4.equalsIgnoreCase("CBBIG");
         if (var5 && Settings503.on(var0, "auto-fly") && PlayerSystems479.rank(var0) >= 2) {
            Object var6;
            boolean var7;
            try {
               var6 = plot(var0);
               var7 = plotFly(var6);
            } catch (Exception var9) {
               String var8 = var4 + "|unavailable";
               if (!var8.equals(flightContext.put(var1, var8))) {
                  PlayerSystems479.msg(var0, "&8► &c&oAutomatischer Flugmodus konnte auf diesem Plot nicht aktiviert werden!");
               }

               if (autoFlight.remove(var1) && !var3) {
                  call(var0, "setFlying", false);
                  call(var0, "setAllowFlight", false);
               }

               return;
            }

            String var10 = var4 + "|" + (var6 == null ? "-" : String.valueOf(call(var6, "getId"))) + "|" + var7;
            if (!var10.equals(flightContext.put(var1, var10))) {
               if (!var7) {
                  if (!var3) {
                     call(var0, "setFlying", false);
                     call(var0, "setAllowFlight", false);
                  }

                  autoFlight.remove(var1);
                  PlayerSystems479.msg(var0, "&8► &c&oAutomatischer Flugmodus konnte auf diesem Plot nicht aktiviert werden!");
               } else {
                  if (!var3) {
                     call(var0, "setAllowFlight", true);
                     call(var0, "setFlying", true);
                     autoFlight.add(var1);
                  }

                  PlayerSystems479.msg(var0, "&8► &e&oAutomatischer Flugmodus aktiviert! &8&o(&7&odurch /config&8&o)");
               }
            }
         } else {
            flightContext.remove(var1);
            if (autoFlight.remove(var1) && !var3) {
               call(var0, "setFlying", false);
               call(var0, "setAllowFlight", false);
            }
         }
      }
   }

   public static void recipes(Object var0) throws Exception {
      boolean var1 = Settings503.on(var0, "recipes");
      String var2 = Settings503.get(var0, "recipe-earned");
      if (var1 && var2.isEmpty()) {
         Collection var3 = (Collection)call(var0, "getDiscoveredRecipes");
         Settings503.set(var0, "recipe-earned", "saved:" + String.join(",", var3.stream().map(Object::toString).toList()));
      }

      if (var1) {
         ArrayList var10 = new ArrayList();
         Iterator var4 = (Iterator)stat("org.bukkit.Bukkit", "recipeIterator");

         while (var4.hasNext()) {
            Object var5 = var4.next();

            try {
               var10.add(call(var5, "getKey"));
            } catch (NoSuchMethodException var9) {
            }
         }

         call(var0, "discoverRecipes", var10);
      } else if (var2.startsWith("saved:")) {
         ArrayList var11 = new ArrayList();
         String var12 = var2.substring(6);
         if (!var12.isEmpty()) {
            String[] var8;
            int var7 = (var8 = var12.split(",")).length;

            for (int var6 = 0; var6 < var7; var6++) {
               String var13 = var8[var6];
               var11.add(stat("org.bukkit.NamespacedKey", "fromString", var13));
            }
         }

         Collection var14 = (Collection)call(var0, "getDiscoveredRecipes");
         ArrayList var15 = new ArrayList(var14);
         var15.removeAll(var11);
         call(var0, "undiscoverRecipes", var15);
         call(var0, "discoverRecipes", var11);
         Settings503.set(var0, "recipe-earned", "");
      }
   }

   static void arrowTick() {
      Iterator var0 = arrows.iterator();

      while (var0.hasNext()) {
         PlayerEffects503.Arrow var1 = (PlayerEffects503.Arrow)var0.next();

         try {
            Object var2 = var1.entity;
            Object var3 = stat("org.bukkit.Bukkit", "getPlayer", var1.shooter);
            if (var3 != null
               && Boolean.TRUE.equals(call(var2, "isValid"))
               && !Boolean.TRUE.equals(call(var2, "isOnGround"))
               && !Boolean.TRUE.equals(call(var2, "isInBlock"))
               && Settings503.on(var3, "arrows")
               && PlayerSystems479.rank(var3) >= 2) {
               Object var4 = stat("org.bukkit.Color", "fromRGB", rgb(Settings503.color(var3, "arrow-color")));
               Object var5 = Class.forName("org.bukkit.Particle$DustOptions")
                  .getConstructor(Class.forName("org.bukkit.Color"), float.class)
                  .newInstance(var4, 1.0F);
               Enum var6 = Enum.valueOf((Class<Enum>)Class.forName("org.bukkit.Particle"), "DUST");
               call(call(var2, "getWorld"), "spawnParticle", var6, call(var2, "getLocation"), 2, 0.03, 0.03, 0.03, 0.0, var5);
            } else {
               var0.remove();
            }
         } catch (Exception var7) {
            var0.remove();
            PlayerSystems479.error(var7);
         }
      }
   }

   private record Arrow(Object entity, UUID shooter) {
   }

   interface Task {
      void run() throws Exception;
   }
}
