package de.maxzwo.tpodcore;

import java.net.ServerSocket;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class VoteDiagnostics653 {
   static JavaPlugin plugin;
   static BukkitTask timer;
   static String previous = "";

   static String safe(String var0) {
      return var0 == null
         ? "?"
         : var0.replaceAll("[^A-Za-z0-9_ .:+/=-]", "?").substring(0, Math.min(80, var0.replaceAll("[^A-Za-z0-9_ .:+/=-]", "?").length()));
   }

   static String receiver(Object var0) {
      if (var0 == null) {
         return "Empfänger nicht gestartet";
      }

      try {
         Object var1;
         try {
            var1 = Leaderboard651.call(var0, "getServer");
         } catch (NoSuchMethodException var4) {
            var1 = SpawnPortals635.field(var0, "server");
         }

         if (var1 instanceof ServerSocket var2) {
            if (var2.isBound() && !var2.isClosed()) {
               return var0 instanceof Thread var3 && !var3.isAlive() ? "Empfängerthread läuft nicht" : "TCP-Port " + var2.getLocalPort() + " lauscht";
            } else {
               return "Empfangssocket geschlossen";
            }
         } else {
            return "Empfängerstatus unbekannt";
         }
      } catch (Exception var5) {
         return "Empfängerstatus nicht lesbar";
      }
   }

   static void health() {
      try {
         Plugin var0 = Bukkit.getPluginManager().getPlugin("VotifierPlus");
         String var7;
         if (var0 != null && var0.isEnabled()) {
            var7 = receiver(Leaderboard651.call(var0, "getVoteReceiver"));
         } else {
            var7 = "VotifierPlus fehlt oder ist deaktiviert";
         }

         int var2 = 0;

         try {
            Object var3 = SpawnPortals635.field(var0, "configFile");
            var2 = ((Number)Leaderboard651.call(var3, "getPort")).intValue();
         } catch (Exception var5) {
         }

         String var8 = "TPoD Votes: " + var7 + ". " + (var2 > 0 && var2 <= 65535 ? "Konfigurierter TCP-Port: " + var2 + ". " : "");
         boolean var4 = var7.endsWith(" lauscht");
         var8 = var8
            + (
               var4
                  ? "Externe Erreichbarkeit und Vote-Seiten müssen separat getestet werden."
                  : "Empfang nicht bestätigt. Im VotifierPlus-Startlog nach Bind-Fehlern sehen; konfigurierten TCP-Port auf Belegung/AMP-Zuweisung prüfen."
            );
         if (!var7.equals(previous)) {
            previous = var7;
            log(var4 ? Level.INFO : Level.WARNING, var8);
         }
      } catch (Exception var6) {
         String var1 = var6.getClass().getName();
         if (!var1.equals(previous)) {
            previous = var1;
            log(Level.WARNING, "TPoD Votes: Empfängerstatus konnte nicht abgefragt werden (" + var6.getClass().getSimpleName() + ").");
         }
      }
   }

   static String reason(boolean var0, boolean var1, String var2, String var3) {
      if (!var0) {
         return "Vote-System deaktiviert oder nicht betriebsbereit";
      } else if (!var1) {
         return "Vote-Datenübernahme noch nicht freigegeben";
      } else if (!Vote552.SERVICES.contains(Vote552.normal(var2))) {
         return "unbekannter Vote-Dienst";
      } else {
         return !var3.trim().matches("[A-Za-z0-9_]{1,16}")
            ? "Spielername passt nicht zum derzeitigen Java-Namensformat"
            : "zur bestehenden Verarbeitung weitergegeben";
      }
   }

   public static void received(Object var0) {
      try {
         Object var1 = Vote552.call(var0, "getVote");
         String var2 = String.valueOf(Vote552.call(var1, "getServiceName"));
         String var3 = String.valueOf(Vote552.call(var1, "getUsername"));
         String var4 = reason(Vote552.enabled(), Vote552.migrationReady, var2, var3);
         log(Level.INFO, "TPoD Vote-Eingang: " + safe(var3) + " / " + safe(var2) + " – " + var4 + ".");
      } catch (Exception var5) {
         log(Level.WARNING, "TPoD Vote-Eingang: Diagnose nicht möglich (" + var5.getClass().getSimpleName() + ").");
      }
   }

   public static void outcome(int var0, String var1, String var2) {
      log(
         Level.INFO,
         "TPoD Vote-Verarbeitung: "
            + safe(var1)
            + " / "
            + safe(var2)
            + " – "
            + (
               var0 >= 0
                  ? "Gutschrift abgeschlossen, normale Votecoins: " + var0
                  : "keine erneute Gutschrift; vorhandene Sperr-/Duplikatprüfung, Ergebnis " + var0
            )
            + "."
      );
   }

   public static void queued(String var0, String var1) {
      log(
         Level.INFO,
         "TPoD Vote-Verarbeitung: "
            + safe(var0)
            + " / "
            + safe(var1)
            + " – Spieler noch nicht zugeordnet; Vote wartet in der bestehenden Datenbank auf den Beitritt."
      );
   }

   static void log(Level var0, String var1) {
      Logger var2 = plugin == null ? Logger.getLogger("TPoD-Core") : plugin.getLogger();
      var2.log(var0, var1);
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      previous = "";
      timer = Bukkit.getScheduler().runTaskTimer(var0, () -> {
         health();
         DiscordRepair654.refresh();
      }, 40L, 1200L);
   }

   static void close() {
      if (timer != null) {
         timer.cancel();
      }

      timer = null;
      previous = "";
      plugin = null;
      DiscordRepair654.done = false;
      DiscordRepair654.reloadNeeded = false;
   }
}
