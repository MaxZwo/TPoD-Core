package de.maxzwo.tpodcore;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public final class ModerationRules511 {
   static Object plugin;
   static final Map<String, ModerationRules511.Reason> reasons = new LinkedHashMap<>();

   static {
      add("spam", "Spam", "MUTE", 600L, 3600L, 21600L, 86400L, 604800L, 1209600L, 2592000L);
      add("werbung", "Werbung", "MUTE", 86400L, 604800L, 1209600L, 2592000L, 0L);
      add("beleidigung", "Beleidigung", "MUTE", 3600L, 21600L, 86400L, 604800L, 1209600L, 2592000L);
      add("provokation", "Provokation", "MUTE", 900L, 3600L, 21600L, 86400L, 604800L, 1209600L, 2592000L);
      add("obszoenitaeten", "Obszönitäten", "MUTE", 1800L, 7200L, 43200L, 86400L, 604800L, 1209600L, 2592000L);
      add("diskriminierung", "Diskriminierung", "MUTE", 86400L, 604800L, 1209600L, 2592000L, 0L);
      add("hacking", "Hacking", "BAN", 604800L, 1209600L, 2592000L, 31536000L, 0L);
      add("bugabuse", "Bug-Ausnutzung", "BAN", 259200L, 604800L, 1209600L, 2592000L, 7776000L, 0L);
      add("betrug", "Betrug", "BAN", 259200L, 604800L, 1209600L, 2592000L, 7776000L, 0L);
      add("spielerfalle", "Spielerfalle", "BAN", 86400L, 259200L, 604800L, 1209600L, 2592000L);
      add("multiaccount", "Unerlaubte Multiaccounts", "BAN", 7776000L, 0L);
      add("supportmissbrauch", "Supportmissbrauch", "BAN", 604800L, 1209600L, 2592000L, 7776000L, 0L);
      add("bannumgehung", "Bannumgehung", "BAN", 0L);
      add("ermahnung", "Regelverstoß – Ermahnung", "WARN", 0L);
      add("afkfarming", "AFK-Farming", "BAN", 259200L, 604800L, 1209600L, 2592000L, 7776000L, 0L);
   }

   static void add(String var0, String var1, String var2, long... var3) {
      reasons.put(var0, new ModerationRules511.Reason(var0, var1, var2, Arrays.stream(var3).boxed().toList()));
   }

   public static Object cfg(String var0, Object var1) {
      try {
         return Settings503.call(Settings503.call(plugin, "getConfig"), "get", "moderation." + var0, var1);
      } catch (Exception var2) {
         return var1;
      }
   }

   public static String label(String var0) {
      ModerationRules511.Reason var1 = reasons.get(var0);
      return var1 == null ? var0 : String.valueOf(cfg("reasons." + var1.type.toLowerCase(Locale.ROOT) + "." + var0 + ".label", var1.label));
   }

   public static long duration(String var0, long var1) {
      ModerationRules511.Reason var3 = reasons.get(var0);
      if (var3 == null) {
         throw new IllegalArgumentException("Unbekannter Strafgrund");
      }

      Object var4 = cfg("reasons." + var3.type.toLowerCase(Locale.ROOT) + "." + var0 + ".durations-seconds", var3.steps);
      ArrayList var5 = new ArrayList();
      if (var4 instanceof Collection) {
         for (Object var7 : (Collection)var4) {
            try {
               long var9 = Long.parseLong(var7.toString());
               if (var9 < 0L || var9 > 315360000L) {
                  throw new IllegalArgumentException();
               }

               var5.add(var9);
            } catch (Exception var11) {
               throw new IllegalArgumentException("Ungültige Strafstaffel für " + var0);
            }
         }
      }

      if (var5.isEmpty()) {
         throw new IllegalArgumentException("Leere Strafstaffel für " + var0);
      } else {
         return (Long)var5.get((int)Math.min(var1, var5.size() - 1));
      }
   }

   public static String durationText(long var0) {
      return var0 == 0L ? "Permanent" : Feed505.format(var0);
   }

   public static String date(long var0) {
      return DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm 'Uhr'", Locale.GERMANY).withZone(ZoneId.of("Europe/Berlin")).format(Instant.ofEpochMilli(var0));
   }

   public static String until(ModerationStore511.Penalty var0) {
      return var0.expires() == 0L ? "Permanent" : date(var0.expires());
   }

   public static String display(ModerationStore511.Penalty var0) {
      try {
         return Moderation511.store == null ? label(var0.reason()) : Moderation511.store.display(var0);
      } catch (Exception var1) {
         return label(var0.reason());
      }
   }

   public static String chat(ModerationStore511.Penalty var0) {
      boolean var1 = var0.type().equals("WARN");
      return "\n&8► "
         + (var1 ? "&eDu wurdest ermahnt." : "&cDu bist im Chat stummgeschaltet.")
         + "\n &7Grund: &f"
         + display(var0)
         + (
            var1
               ? "\n &7Bitte halte dich an unsere &e/regeln&7."
               : "\n &7Stummgeschaltet bis: &e" + until(var0) + "\n &7Du kannst im Discord einen Entstummungsantrag stellen."
         )
         + "\n";
   }

   public static String screen(ModerationStore511.Penalty var0) {
      String var1 = var0.type().equals("BAN") ? "gesperrt" : "im Chat stummgeschaltet";
      return "§c§lTPoD Netzwerk\n\n§7Du wurdest §e"
         + (var0.expires() == 0L ? "permanent" : "zeitlich")
         + " §7von einem Team-Mitglied "
         + var1
         + ".\n\n§7"
         + (var0.type().equals("BAN") ? "Gesperrt" : "Stummgeschaltet")
         + " bis: §e§o"
         + until(var0)
         + "\n\n§7Grund der "
         + (var0.type().equals("BAN") ? "Sperre" : "Chatsperre")
         + ": §c"
         + display(var0)
         + "\n\n§7Die Sperre war ungerechtfertigt?\n§7§oSchreibe einen "
         + (var0.type().equals("BAN") ? "Entbannungsantrag" : "Entstummungsantrag")
         + ":\n§c"
         + Ui501.cfg("features.discord-url", "https://discord.gg/udgwSGF26");
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void install(Object var0) throws Exception {
      plugin = var0;
      Object var1 = Settings503.call(var0, "getConfig");
      boolean var2 = false;
      Throwable var3 = null;
      Object var4 = null;

      try {
         InputStream var5 = ModerationRules511.class.getResourceAsStream("/moderation511-defaults.yml");

         try {
            Object var6 = Settings503.stat(
               "org.bukkit.configuration.file.YamlConfiguration", "loadConfiguration", new InputStreamReader(var5, StandardCharsets.UTF_8)
            );

            for (Entry var7 : ((Map)Settings503.call(var6, "getValues", true)).entrySet()) {
               String var9 = var7.getKey().toString();
               if (!Boolean.TRUE.equals(Settings503.call(var6, "isConfigurationSection", var9)) && !Boolean.TRUE.equals(Settings503.call(var1, "isSet", var9))) {
                  Settings503.call(var1, "set", var9, var7.getValue());
                  var2 = true;
               }
            }
         } finally {
            if (var5 != null) {
               var5.close();
            }
         }
      } catch (Throwable var15) {
         if (var3 == null) {
            var3 = var15;
         } else if (var3 != var15) {
            var3.addSuppressed(var15);
         }

         throw var3;
      }

      for (String var16 : List.of("report", "ban", "mute", "unban", "unmute", "history", "chatclear", "warn")) {
         String var22 = "rank-benefits.commands." + var16 + ".prepared-only";
         if (!Boolean.FALSE.equals(Settings503.call(var1, "get", var22, true))) {
            Settings503.call(var1, "set", var22, false);
            var2 = true;
         }
      }

      if (((Number)cfg("rules-revision", 0)).intValue() < 512) {
         for (ModerationRules511.Reason var17 : reasons.values()) {
            if (Set.of(
                  "multiaccount", "supportmissbrauch", "bannumgehung", "spam", "werbung", "beleidigung", "provokation", "obszoenitaeten", "diskriminierung"
               )
               .contains(var17.id())) {
               Settings503.call(
                  var1, "set", "moderation.reasons." + var17.type().toLowerCase(Locale.ROOT) + "." + var17.id() + ".durations-seconds", var17.steps()
               );
            }
         }

         Settings503.call(var1, "set", "moderation.rules-revision", 512);
         var2 = true;
      }

      if (((Number)cfg("report-revision", 0)).intValue() < 513) {
         Settings503.call(var1, "set", "moderation.report-cooldown-seconds", 3600);
         Settings503.call(var1, "set", "moderation.report-revision", 513);
         var2 = true;
      }

      if (var2) {
         Settings503.call(var0, "saveConfig");
      }

      for (String var18 : reasons.keySet()) {
         duration(var18, 0L);
      }
   }

   public record Reason(String id, String label, String type, List<Long> steps) {
   }
}
