package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class Staff523 {
   static Object plugin;
   static final Set<UUID> vanished = ConcurrentHashMap.newKeySet();
   static final Map<UUID, Object> labels = new HashMap<>();
   static boolean installed;

   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   static Object b(String var0, Object... var1) throws Exception {
      return Settings503.stat("org.bukkit.Bukkit", var0, var1);
   }

   static UUID id(Object var0) {
      try {
         return var0 == null ? null : PlayerSystems479.id(var0);
      } catch (Exception var1) {
         return null;
      }
   }

   static boolean staff(Object var0) {
      return var0 != null && PlayerSystems479.rank(var0) >= 7;
   }

   public static boolean active(Object var0) {
      try {
         return var0 != null && vanished.contains(id(var0));
      } catch (Exception var1) {
         return false;
      }
   }

   public static boolean hidden(Object var0, Object var1) {
      return active(var1) && !staff(var0) && !Objects.equals(id(var0), id(var1));
   }

   public static Object filter(Object var0, Object var1) {
      if (var0 instanceof Collection) {
         ArrayList var2 = new ArrayList();

         for (Object var3 : (Collection)var0) {
            if (!hidden(var1, var3)) {
               var2.add(var3);
            }
         }

         return var2;
      } else {
         return visible(var0, var1);
      }
   }

   public static Object visible(Object var0, Object var1) {
      return hidden(var1, var0) ? null : var0;
   }

   public static String format(Object var0, String var1) {
      return "&c&lTC &7► " + PlayerSystems479.simple(var0) + " &8» &r" + var1;
   }

   static Collection<?> players() throws Exception {
      return (Collection<?>)b("getOnlinePlayers");
   }

   public static boolean chat(Object var0, String[] var1) {
      if (!staff(var0)) {
         PlayerSystems479.msg(var0, "&cDazu hast du keine Berechtigung!");
         return true;
      }

      if (var1.length == 0) {
         PlayerSystems479.msg(var0, "&cVerwendung: /teamchat <Nachricht>");
         return true;
      }

      String var2 = String.join(" ", var1).trim();
      if (var2.isEmpty()) {
         PlayerSystems479.msg(var0, "&cBitte gib eine Nachricht ein.");
         return true;
      }

      try {
         String var3 = format(var0, var2);

         for (Object var4 : players()) {
            if (staff(var4)) {
               PlayerSystems479.msg(var4, var3);
            }
         }
      } catch (Exception var6) {
         PlayerSystems479.error(var6);
      }

      return true;
   }

   public static boolean command(Object var0, String[] var1) {
      if (!staff(var0)) {
         PlayerSystems479.msg(var0, "&cDazu hast du keine Berechtigung!");
         return true;
      }

      if (var1.length != 0) {
         PlayerSystems479.msg(var0, "&cVerwendung: /vanish");
         return true;
      }

      try {
         if (Stream532.blockVanish(var0)) {
            return true;
         }

         toggle(var0, !active(var0), true);
      } catch (Exception var3) {
         PlayerSystems479.error(var3);
         PlayerSystems479.msg(var0, "&cVanish konnte nicht umgeschaltet werden.");
      }

      return true;
   }

   static void notice(Object var0, boolean var1) throws Exception {
      for (UUID var2 : Friends481.friendsOf(id(var0))) {
         Object var4 = b("getPlayer", var2);
         if (var4 != null && !staff(var4) && Settings503.on(var4, "friend-notices")) {
            PlayerSystems479.msg(
               var4,
               "&8► "
                  + (Settings503.on(var4, "friend-chat") ? FriendPresentation483.badge(var4, var0) : "")
                  + PlayerSystems479.simple(var0)
                  + (var1 ? " &8» &aOnline" : " &8» &cOffline")
            );
         }
      }
   }

   static void metadata(Object var0, boolean var1) throws Exception {
      if (var1) {
         Class var2 = Class.forName("org.bukkit.plugin.Plugin");
         Object var3 = Class.forName("org.bukkit.metadata.FixedMetadataValue").getConstructor(var2, Object.class).newInstance(plugin, true);
         c(var0, "setMetadata", "vanished", var3);
      } else {
         c(var0, "removeMetadata", "vanished", plugin);
      }
   }

   static void toggle(Object var0, boolean var1, boolean var2) throws Exception {
      if (var1 != active(var0)) {
         if (var1) {
            vanished.add(id(var0));
         } else {
            vanished.remove(id(var0));
         }

         metadata(var0, var1);
         Staff524.glow(var0, var1);
         if (var1) {
            clearTargets(var0);
         } else {
            if (Staff528.useLabel(var0)) {
               label(var0, players());
            } else {
               removeLabel(id(var0));
            }

            for (Object var3 : players()) {
               c(var3, "showPlayer", plugin, var0);
            }
         }

         reconcile();
         ChatCompletions514.refresh();
         if (var2) {
            notice(var0, !var1);
            Stream532.modeTitle(var0, "vanish", var1);
         }
      }
   }

   static void clearTargets(Object var0) throws Exception {
      Object var1 = c(var0, "getWorld");

      for (Object var2 : (Collection)c(var1, "getEntities")) {
         if (Class.forName("org.bukkit.entity.Mob").isInstance(var2)) {
            Object var4 = c(var2, "getTarget");
            if (var4 != null && Objects.equals(id(var4), id(var0))) {
               c(var2, "setTarget");
            }
         }
      }
   }

   static void removeLabel(UUID var0) {
      Staff525.remove(var0);
      Object var1 = labels.remove(var0);
      if (var1 != null) {
         try {
            Staff527.remove(var1);
            c(var1, "remove");
         } catch (Exception var3) {
            PlayerSystems479.error(var3);
         }
      }
   }

   static void label(Object var0, Collection<?> var1) throws Exception {
      UUID var2 = id(var0);
      Object var3 = c(c(var0, "getLocation"), "add", 0.0, 2.05, 0.0);
      Object var4 = labels.get(var2);
      if (var4 != null && !Objects.equals(c(var4, "getWorld"), c(var0, "getWorld"))) {
         removeLabel(var2);
         var4 = null;
      }

      if (var4 != null && Boolean.TRUE.equals(c(var4, "isValid"))) {
         c(var4, "teleport", var3);
      } else {
         Consumer var5 = var1x -> {
            try {
               c(var1x, "setVisibleByDefault", false);
               c(var1x, "setPersistent", false);
               c(var1x, "setInvulnerable", true);
               c(var1x, "setGravity", false);
               Enum var2x = Enum.valueOf((Class<Enum>)Class.forName("org.bukkit.entity.Display$Billboard"), "CENTER");
               c(var1x, "setBillboard", var2x);
               c(var1x, "setDefaultBackground", false);
               Object var3x = Settings503.stat("org.bukkit.Color", "fromARGB", 0);
               c(var1x, "setBackgroundColor", var3x);
               c(var1x, "setShadowed", true);
               c(var1x, "text", Dialogs501.c(Staff525.text(var0)));
               Staff525.setup(var1x);
            } catch (Exception var4x) {
               throw new IllegalStateException(var4x);
            }
         };
         var4 = c(c(var0, "getWorld"), "spawn", var3, Class.forName("org.bukkit.entity.TextDisplay"), var5);
         labels.put(var2, var4);
      }

      Staff525.attach(var0, var4, var1);
   }

   public static void reconcile() {
      try {
         StaffNpc523.refresh();
         Staff524.refresh();
         MobLook525.refresh();
         Stream532.refresh();
         Collection var0 = players();
         HashSet var1 = new HashSet();

         for (Object var2 : var0) {
            var1.add(id(var2));
            if (Staff528.useLabel(var2)) {
               if (active(var2) && !staff(var2)) {
                  toggle(var2, false, false);
               } else {
                  if (active(var2)) {
                     c(var2, "setGlowing", false);
                  }

                  if (active(var2)) {
                     for (Object var4 : var0) {
                        if (hidden(var4, var2)) {
                           c(var4, "hidePlayer", plugin, var2);
                        } else {
                           c(var4, "showPlayer", plugin, var2);
                        }
                     }
                  }

                  label(var2, var0);
               }
            }
         }

         for (UUID var7 : new HashSet<>(labels.keySet())) {
            if (!var1.contains(var7) || !Staff528.useLabel(b("getPlayer", var7))) {
               removeLabel(var7);
            }
         }
      } catch (Exception var6) {
         PlayerSystems479.error(var6);
      }
   }

   public static boolean blockShow(Object var0, String var1, Object[] var2) {
      return var1.equals("showPlayer") && var2 != null && var2.length == 2 && hidden(var0, var2[1]);
   }

   public static boolean denied(Object var0, Object var1, boolean var2) {
      if (!hidden(var0, var1)) {
         return false;
      }

      if (var2) {
         PlayerSystems479.msg(var0, "&cDieser Spieler ist nicht online.");
      }

      return true;
   }

   public static boolean presenceAllowed(Object var0) {
      try {
         Object var1 = c(var0, "getPlayer");
         return !active(var1);
      } catch (Exception var2) {
         return true;
      }
   }

   static void event(String var0, Consumer<Object> var1) throws Exception {
      PlayerSystems479.event(var0, var1);
   }

   public static void install(Object var0) throws Exception {
      if (!installed) {
         plugin = var0;
         Object var1 = c(var0, "getConfig");

         for (String var2 : List.of("teamchat", "vanish")) {
            c(var1, "set", "rank-benefits.commands." + var2 + ".prepared-only", false);
            c(var1, "set", "rank-benefits.commands." + var2 + ".minimum-rank", "jrsupporter");
         }

         c(var0, "saveConfig");
         Systems517.command(var0, "teamchat", Staff523::chat);
         Systems517.command(var0, "vanish", Staff523::command);

         for (String var5 : List.of("teamchat", "vanish")) {
            Object var4 = c(var0, "getCommand", var5);
            c(
               var4,
               "setTabCompleter",
               PlayerSystems479.proxy(
                  "org.bukkit.command.TabCompleter",
                  (var0x, var1x, var2x) -> var1x.getName().equals("onTabComplete") ? List.of() : PlayerSystems479.objectMethod(var0x, var1x, var2x)
               )
            );
         }

         event("org.bukkit.event.entity.EntityTargetLivingEntityEvent", var0x -> {
            try {
               Object var1x = c(var0x, "getTarget");
               if (active(var1x)) {
                  c(var0x, "setCancelled", true);
                  Object var2x = c(var0x, "getEntity");
                  if (Class.forName("org.bukkit.entity.Mob").isInstance(var2x)) {
                     c(var2x, "setTarget");
                  }
               }
            } catch (Exception var3) {
               PlayerSystems479.error(var3);
            }
         });
         event("org.bukkit.event.player.PlayerJoinEvent", var0x -> {
            try {
               Object var1x = c(var0x, "getPlayer");

               for (Object var2x : players()) {
                  if (hidden(var1x, var2x)) {
                     c(var1x, "hidePlayer", plugin, var2x);
                  }
               }

               PlayerSystems479.later(Staff523::reconcile);
            } catch (Exception var4x) {
               PlayerSystems479.error(var4x);
            }
         });
         event("org.bukkit.event.player.PlayerQuitEvent", var0x -> {
            try {
               Object var1x = c(var0x, "getPlayer");
               Staff524.quit(var1x);
               if (active(var1x)) {
                  c(var0x, "setQuitMessage");
                  removeLabel(id(var1x));
                  PlayerSystems479.later(() -> vanished.remove(id(var1x)));
               }
            } catch (Exception var2x) {
               PlayerSystems479.error(var2x);
            }
         });
         event("org.bukkit.event.player.PlayerChangedWorldEvent", var0x -> {
            try {
               PlayerSystems479.later(Staff523::reconcile);
            } catch (Exception var2x) {
               PlayerSystems479.error(var2x);
            }
         });
         event("org.bukkit.event.server.PluginDisableEvent", var0x -> {
            try {
               if (c(var0x, "getPlugin") == plugin) {
                  StaffNpc523.stop();
                  MobLook525.stop();

                  for (UUID var1x : new HashSet<>(labels.keySet())) {
                     removeLabel(var1x);
                  }

                  vanished.clear();
               }
            } catch (Exception var3) {
               PlayerSystems479.error(var3);
            }
         });
         event(
            "org.bukkit.event.player.PlayerCommandPreprocessEvent",
            var0x -> {
               try {
                  Object var1x = c(var0x, "getPlayer");
                  if (staff(var1x)) {
                     return;
                  }

                  String[] var2x = c(var0x, "getMessage").toString().split("\\s+");
                  String var3 = var2x[0].toLowerCase(Locale.ROOT).replaceFirst("^/", "");
                  if (var3.contains(":")) {
                     var3 = var3.substring(var3.indexOf(58) + 1);
                  }

                  if (var2x.length > 1
                     && Set.of("msg", "tell", "w", "pay", "tpa", "tpahere", "trade", "handel", "handeln", "profil", "profile", "invsee", "report")
                        .contains(var3)) {
                     Object var4x = b("getPlayerExact", var2x[1]);
                     if (hidden(var1x, var4x)) {
                        c(var0x, "setCancelled", true);
                        PlayerSystems479.msg(var1x, "&cDieser Spieler ist nicht online.");
                     }
                  }
               } catch (Exception var5x) {
                  PlayerSystems479.error(var5x);
               }
            }
         );
         event(
            "org.bukkit.event.player.PlayerCommandSendEvent",
            var0x -> {
               try {
                  if (!staff(c(var0x, "getPlayer"))) {
                     ((Collection)c(var0x, "getCommands"))
                        .removeIf(
                           var0xx -> Set.of("vanish", "v", "teamchat", "tc", "tpod-core:vanish", "tpod-core:v", "tpod-core:teamchat", "tpod-core:tc")
                              .contains(var0xx.toString().toLowerCase(Locale.ROOT))
                        );
                  }
               } catch (Exception var2x) {
                  PlayerSystems479.error(var2x);
               }
            }
         );
         event("org.bukkit.event.server.TabCompleteEvent", var0x -> {
            try {
               Object var1x = c(var0x, "getSender");
               if (staff(var1x)) {
                  return;
               }

               HashSet var2x = new HashSet();

               for (Object var3 : players()) {
                  if (hidden(var1x, var3)) {
                     var2x.add(PlayerSystems479.name(var3).toLowerCase(Locale.ROOT));
                  }
               }

               ((Collection)c(var0x, "getCompletions")).removeIf(var1xx -> var2x.contains(var1xx.toString().toLowerCase(Locale.ROOT)));
            } catch (Exception var5x) {
               PlayerSystems479.error(var5x);
            }
         });
         Object var6 = b("getScheduler");
         Class.forName("org.bukkit.scheduler.BukkitScheduler")
            .getMethod("runTaskTimer", Class.forName("org.bukkit.plugin.Plugin"), Runnable.class, long.class, long.class)
            .invoke(var6, var0, Staff523::reconcile, 1L, 5L);
         StaffNpc523.install(var0);
         Staff528.install();
         Stream532.install(var0);
         installed = true;
      }
   }
}
