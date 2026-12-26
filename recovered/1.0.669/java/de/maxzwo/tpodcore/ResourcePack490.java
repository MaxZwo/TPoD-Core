package de.maxzwo.tpodcore;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class ResourcePack490 {
   static Object plugin;
   private static boolean installed;
   static final UUID PACK_ID = UUID.nameUUIDFromBytes("TPoD-Ressourcenpaket".getBytes(StandardCharsets.UTF_8));
   private static final Set<String> warnings = new HashSet<>();
   static final Map<UUID, Long> waiting = new HashMap<>();
   static final Map<UUID, String> requestedHashes = new HashMap<>();
   static final Set<UUID> loaded = new HashSet<>();
   static final String OLD_SHA = "4aa38eebda5948db5f1e3312bb5de9d5fa4aaa41";
   static final String NEW_SHA = "a3168684a53ddc0cd3893b655a5f112b5ec4b337";

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return RankCommands.call(var0, var1, var2);
   }

   static Object stat(String var0, String var1, Object... var2) throws Exception {
      return RankCommands.stat(var0, var1, var2);
   }

   public static Object value(String var0, Object var1) {
      try {
         if (plugin != null) {
            return call(call(plugin, "getConfig"), "get", "resource-pack." + var0, var1);
         }
      } catch (Exception var2) {
      }

      return var1;
   }

   static boolean enabled() {
      return Boolean.TRUE.equals(value("enabled", true));
   }

   public static boolean iconsEnabled() {
      return plugin != null && enabled() && !text("url", "").isBlank() && Boolean.TRUE.equals(value("menu-icons", true));
   }

   static String text(String var0, String var1) {
      return String.valueOf(value(var0, var1));
   }

   public static void warnOnce(String var0, Exception var1) {
      if (warnings.add(var0)) {
         try {
            ((Logger)call(plugin, "getLogger")).warning("Ressourcenpaket (" + var0 + "): " + var1.getMessage());
         } catch (Exception var2) {
         }
      }
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void install(Object var0) {
      plugin = var0;

      try {
         Throwable var40 = null;
         Throwable var2 = null;

         try {
            InputStream var3 = ResourcePack490.class.getResourceAsStream("/resource-pack-defaults.yml");

            try {
               Object var4 = stat("org.bukkit.configuration.file.YamlConfiguration", "loadConfiguration", new InputStreamReader(var3, StandardCharsets.UTF_8));
               Object var5 = call(var0, "getConfig");
               boolean var6 = false;

               for (Entry var7 : ((Map)call(var4, "getValues", true)).entrySet()) {
                  String var9 = var7.getKey().toString();
                  if (!Boolean.TRUE.equals(call(var4, "isConfigurationSection", var9)) && !Boolean.TRUE.equals(call(var5, "isSet", "resource-pack." + var9))) {
                     call(var5, "set", "resource-pack." + var9, var7.getValue());
                     var6 = true;
                  }
               }

               var6 = upgradeKnownPack(var5) || var6;
               if (var6) {
                  call(var0, "saveConfig");
               }
            } finally {
               if (var3 != null) {
                  var3.close();
               }
            }
         } catch (Throwable var38) {
            if (var40 == null) {
               var40 = var38;
            } else if (var40 != var38) {
               var40.addSuppressed(var38);
            }

            throw var40;
         }

         Path var41 = ((File)call(var0, "getDataFolder")).toPath();
         Files.createDirectories(var41);
         var2 = null;
         Object var44 = null;

         try {
            InputStream var45 = ResourcePack490.class.getResourceAsStream("/TPoD-Ressourcenpaket.zip");

            try {
               if (var45 != null) {
                  Files.copy(var45, var41.resolve("TPoD-Ressourcenpaket.zip"), StandardCopyOption.REPLACE_EXISTING);
               }
            } finally {
               if (var45 != null) {
                  var45.close();
               }
            }
         } catch (Throwable var36) {
            if (var2 == null) {
               var2 = var36;
            } else if (var2 != var36) {
               var2.addSuppressed(var36);
            }

            throw var2;
         }

         if (installed) {
            return;
         }

         installed = true;
         PlayerSystems479.event("org.bukkit.event.player.PlayerJoinEvent", var0x -> {
            try {
               Object var1x = call(var0x, "getPlayer");
               PlayerSystems479.later(() -> send(var1x));
            } catch (Exception var2x) {
               warnOnce("join", var2x);
            }
         });
         PlayerSystems479.event("org.bukkit.event.player.PlayerQuitEvent", var0x -> {
            try {
               UUID var1x = (UUID)call(call(var0x, "getPlayer"), "getUniqueId");
               waiting.remove(var1x);
               loaded.remove(var1x);
               requestedHashes.remove(var1x);
            } catch (Exception var2x) {
            }
         });
         PlayerSystems479.event("org.bukkit.event.player.PlayerResourcePackStatusEvent", ResourcePack490::status);
         Object var43 = stat("org.bukkit.Bukkit", "getScheduler");
         Class.forName("org.bukkit.scheduler.BukkitScheduler")
            .getMethod("runTaskTimer", Class.forName("org.bukkit.plugin.Plugin"), Runnable.class, long.class, long.class)
            .invoke(var43, var0, ResourcePack490::tick, 20L, 20L);
         RankBadges490.install(var0);
         ResourceDiagnostics493.install(var0);
         if (text("url", "").isBlank()) {
            ((Logger)call(var0, "getLogger"))
               .info("TPoD-Ressourcenpaket vorbereitet. Direkten ZIP-Link unter resource-pack.url in config.yml eintragen; danach Server neu starten.");
         }
      } catch (Exception var39) {
         Exception var1 = var39;
         warnOnce("install", var39);

         try {
            ((Logger)call(var0, "getLogger")).log(Level.WARNING, "Ressourcenpaket konnte nicht initialisiert werden", var1);
         } catch (Exception var34) {
         }
      }
   }

   public static boolean upgradeKnownPack(Object var0) throws Exception {
      String var1 = String.valueOf(call(var0, "get", "resource-pack.sha1", ""));
      String var2 = String.valueOf(call(var0, "get", "resource-pack.url", "")).strip();
      Set var3 = Set.of(
         "4aa38eebda5948db5f1e3312bb5de9d5fa4aaa41",
         "da5913cc1b84c3b0a3a43e6234640f8cd1549e51",
         "63ea2d18dc0fd14575fce65ef07295808078fc43",
         "1869ef333eb5f677006a231583544e0ea43bbbec",
         "dcd273f671d9c0ba2f811b737f7c4c7d8a8e4010",
         "b2444f6d503fb7cde186404d00d374dfc59fdbd7",
         "a3168684a53ddc0cd3893b655a5f112b5ec4b337"
      );
      String var4 = "https://download.mc-packs.net/pack/";
      boolean var5 = false;

      for (String var6 : var3) {
         if (var2.equals(var4 + var6 + ".zip")) {
            var5 = true;
            break;
         }
      }

      if (var5 || var2.isBlank() && var3.contains(var1.toLowerCase(Locale.ROOT))) {
         String var8 = var2.isBlank() ? "" : var4 + "a3168684a53ddc0cd3893b655a5f112b5ec4b337.zip";
         if (var1.equalsIgnoreCase("a3168684a53ddc0cd3893b655a5f112b5ec4b337") && var2.equals(var8)) {
            return false;
         }

         call(var0, "set", "resource-pack.sha1", "a3168684a53ddc0cd3893b655a5f112b5ec4b337");
         if (!var2.isBlank()) {
            call(var0, "set", "resource-pack.url", var8);
         }

         return true;
      } else {
         return false;
      }
   }

   private static void logStatus(Object var0, String var1) {
      try {
         Logger var2 = (Logger)call(plugin, "getLogger");
         String var3 = "[Ressourcenpaket] " + call(var0, "getName") + ": " + var1 + " (SHA1: " + requestedHashes.get(call(var0, "getUniqueId")) + ")";
         boolean var4 = Set.of("DECLINED", "FAILED_DOWNLOAD", "FAILED_RELOAD", "INVALID_URL", "DISCARDED", "TIMEOUT").contains(var1);
         if (var4) {
            var2.warning(var3);
         } else {
            var2.info(var3);
         }
      } catch (Exception var5) {
      }
   }

   private static String reason(String var0) {
      switch (var0) {
         case "DISCARDED":
            return "Minecraft hat die Paketanfrage verworfen.";
         case "FAILED_DOWNLOAD":
            return "Der Download ist fehlgeschlagen.";
         case "FAILED_RELOAD":
            return "Minecraft konnte die Paket-Inhalte nicht laden.";
         case "INVALID_URL":
            return "Der Downloadlink ist ungültig.";
         case "DECLINED":
            return "Das Ressourcenpaket wurde abgelehnt.";
      }

      return "Unbekannter Ladefehler.";
   }

   static String prompt() {
      return text(
            "prompt",
            "&e&l⭐ Willkommen auf TPoD! ⭐\n\n&7Wir haben auf TPoD ein eigenes Ressourcenpaket, welches du\n&7akzeptieren musst, um bei uns spielen zu können.\n\n&7Klicke auf &a\"Fortfahren\"&7, um den Download zu starten."
         )
         .replace('&', '§');
   }

   static byte[] hash(String var0) {
      if (!var0.matches("[0-9a-fA-F]{40}")) {
         throw new IllegalArgumentException("resource-pack.sha1 muss aus 40 Hex-Zeichen bestehen.");
      } else {
         return HexFormat.of().parseHex(var0);
      }
   }

   public static boolean currentPack(Object var0) {
      return Staff524.currentPack(var0);
   }

   public static void send(Object var0) {
      if (!PackJoin632.alreadyLoaded(var0)) {
         if (enabled() && !text("url", "").isBlank()) {
            try {
               if (!Boolean.TRUE.equals(call(var0, "isOnline"))) {
                  return;
               }

               URI var1 = URI.create(text("url", "").strip());
               if (!Set.of("http", "https").contains(var1.getScheme()) || var1.getHost() == null) {
                  throw new IllegalArgumentException("resource-pack.url muss ein direkter HTTP(S)-Downloadlink sein.");
               }

               byte[] var2 = hash(text("sha1", ""));
               UUID var3 = (UUID)call(var0, "getUniqueId");
               loaded.remove(var3);
               waiting.put(var3, System.currentTimeMillis());
               requestedHashes.put(var3, HexFormat.of().formatHex(var2));
               call(var0, "addResourcePack", PACK_ID, var1.toASCIIString(), var2, prompt(), true);
            } catch (Exception var5) {
               try {
                  waiting.remove(call(var0, "getUniqueId"));
               } catch (Exception var4) {
               }

               warnOnce("download", var5);
               kick(var0, "&cDas TPoD-Ressourcenpaket ist momentan nicht verfügbar.\n&7Bitte melde dies dem Serverteam.");
            }
         }
      }
   }

   public static void status(Object var0) {
      try {
         if (!enabled() || !PACK_ID.equals(call(var0, "getID"))) {
            return;
         }

         Object var1 = call(var0, "getPlayer");
         UUID var2 = (UUID)call(var1, "getUniqueId");
         if (!waiting.containsKey(var2)) {
            return;
         }

         String var3 = String.valueOf(call(var0, "getStatus"));
         logStatus(var1, var3);
         if (var3.equals("SUCCESSFULLY_LOADED")) {
            waiting.remove(var2);
            loaded.add(var2);
            RankBadges490.refresh();
            return;
         }

         if (Set.of("DECLINED", "FAILED_DOWNLOAD", "FAILED_RELOAD", "INVALID_URL", "DISCARDED").contains(var3)) {
            waiting.remove(var2);
            loaded.remove(var2);
            requestedHashes.remove(var2);
            kick(
               var1,
               var3.equals("DECLINED")
                  ? "&cDu musst das TPoD-Ressourcenpaket akzeptieren,\n&cum auf unserem Netzwerk spielen zu können."
                  : "&cDas TPoD-Ressourcenpaket konnte nicht geladen werden.\n&7" + reason(var3) + " &8[" + var3 + "]\n&7Bitte verbinde dich erneut."
            );
         }
      } catch (Exception var4) {
         warnOnce("status", var4);
      }
   }

   private static void tick() {
      long var0 = System.currentTimeMillis();

      for (Entry var2 : new ArrayList<>(waiting.entrySet())) {
         if (var0 - (Long)var2.getValue() > 120000L) {
            waiting.remove(var2.getKey());

            try {
               Object var4 = stat("org.bukkit.Bukkit", "getPlayer", var2.getKey());
               if (var4 != null) {
                  logStatus(var4, "TIMEOUT");
                  kick(var4, "&cDas Laden des TPoD-Ressourcenpakets hat zu lange gedauert.\n&7Bitte verbinde dich erneut.");
               }
            } catch (Exception var5) {
               warnOnce("timeout", var5);
            }
         }
      }

      RankBadges490.refresh();
   }

   static void kick(Object var0, String var1) {
      try {
         call(var0, "kickPlayer", var1.replace('&', '§'));
      } catch (Exception var3) {
         warnOnce("kick", var3);
      }
   }
}
