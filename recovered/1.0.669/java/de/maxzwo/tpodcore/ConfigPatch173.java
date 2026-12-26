package de.maxzwo.tpodcore;

import java.util.List;

public final class ConfigPatch173 {
   private ConfigPatch173() {
   }

   public static void start(Object var0) {
      try {
         Object var1 = Reflect168.config(var0);
         if (var1 == null) {
            return;
         }

         boolean var2 = bool(Reflect168.call(var1, "getBoolean", "internal.migrations.1_0_173"));
         if (var2) {
            return;
         }

         set(var1, "commands.tpa.prefix", "&8<&eTPA&8>");
         set(var1, "commands.tpa.messages.usage", "&cBenutze: &7/tpa <Spieler>");
         set(var1, "commands.tpa.messages.blocked-world", "&cIm AFK-Bereich kannst du keine Teleport-Anfrage senden!");
         set(var1, "commands.tpa.messages.offline", "&cDieser Spieler ist aktuell nicht online!");
         set(var1, "commands.tpa.messages.self", "&cDas ergibt doch kein Sinn..");
         set(var1, "commands.tpa.messages.target-blocked-world", "&cDer Spieler befindet sich aktuell im AFK-Bereich!");
         set(var1, "commands.tpa.messages.sent", "%prefix% &7Anfrage an &f%target% &7gesendet.");
         set(var1, "commands.tpa.messages.received", "%prefix% &f%player% &7möchte sich zu dir teleportieren.");
         set(var1, "commands.tpahere.prefix", "&8<&eTPAHERE&8>");
         set(var1, "commands.tpahere.messages.usage", "&cBenutze: &7/tpahere <Spieler>");
         set(var1, "commands.tpahere.messages.blocked-world", "&cIm AFK-Bereich kannst du keine Teleport-Anfrage senden!");
         set(var1, "commands.tpahere.messages.offline", "&cDieser Spieler ist aktuell nicht online!");
         set(var1, "commands.tpahere.messages.self", "&cDas ergibt doch kein Sinn..");
         set(var1, "commands.tpahere.messages.target-blocked-world", "&cDer Spieler befindet sich aktuell im AFK-Bereich!");
         set(var1, "commands.tpahere.messages.sent", "%prefix% &7Anfrage an &f%target% &7gesendet.");
         set(var1, "commands.tpahere.messages.received", "%prefix% &f%player% &7möchte, dass du dich zu ihm teleportierst. &8<&7%world%&8>");

         for (String var4 : List.of("commands.tpa.buttons", "commands.tpahere.buttons")) {
            set(var1, var4 + ".prefix", "&8► ");
            set(var1, var4 + ".gap", " ");
            set(var1, var4 + ".left-bracket", "&8<&a");
            set(var1, var4 + ".left-deny-bracket", "&8<&c");
            set(var1, var4 + ".right-bracket", "&8>");
            set(var1, var4 + ".accept-text", "&aANNEHMEN");
            set(var1, var4 + ".deny-text", "&cABLEHNEN");
            set(var1, var4 + ".fallback", "&8► &8<&aANNEHMEN&8> &8<&cABLEHNEN&8>");
         }

         set(var1, "commands.tpa.blocked-worlds", List.of("afk"));
         set(var1, "commands.tpahere.blocked-worlds", List.of("afk"));
         set(var1, "commands.tpaccept.messages.none", "&cDu hast keine offene Teleport-Anfrage.");
         set(var1, "commands.tpaccept.messages.offline", "&cDer Spieler ist nicht mehr online.");
         set(var1, "commands.tpaccept.messages.accepted-target", "&aTeleport-Anfrage angenommen.");
         set(var1, "commands.tpaccept.messages.accepted-requester", "&a%target% &7hat deine Teleport-Anfrage angenommen.");
         set(var1, "commands.tpaccept.messages.warmup", "");
         set(var1, "commands.tpaccept.messages.cancelled-move", "&cTeleportation abgebrochen, da du dich bewegt hast.");
         set(var1, "commands.tpdeny.messages.none", "&cDu hast keine offene Teleport-Anfrage.");
         set(var1, "commands.tpdeny.messages.denied-target", "&cTeleport-Anfrage abgelehnt.");
         set(var1, "commands.tpdeny.messages.denied-requester", "&c%target% &7hat deine Teleport-Anfrage abgelehnt.");
         setIfMissing(var1, "lobby-showcases.enabled", true);
         setIfMissing(var1, "lobby-showcases.world", "Lobby");
         setIfMissing(var1, "lobby-showcases.pixel-protrusion", 2.5);
         setIfMissing(var1, "lobby-showcases.beacon-stand-y-offset", -2.0);
         setIfMissing(var1, "lobby-showcases.glass-stand-y-offset", -1.375);
         setIfMissing(
            var1,
            "lobby-showcases.locations",
            List.of(
               "52.5 63 24.5",
               "52.5 63 28.5",
               "48.5 63 28.5",
               "48.5 63 24.5",
               "44.5 63 28.5",
               "44.5 63 24.5",
               "39.5 63 28.5",
               "39.5 63 24.5",
               "35.5 63 28.5",
               "35.5 63 24.5",
               "35.5 63 32.5",
               "35.5 63 36.5",
               "35.5 63 40.5"
            )
         );
         set(var1, "config-version", 32);
         set(var1, "internal.migrations.1_0_173", true);
         Reflect168.call(var0, "saveConfig");
         CoreSystems168.log("[173] Config-Migration angewendet (TPA-Texte + Lobby-Vitrinen).");
      } catch (Throwable var5) {
         CoreSystems168.log("[173] Config-Migration Fehler: " + CoreSystems168.root(var5));
      }
   }

   private static void set(Object var0, String var1, Object var2) throws Exception {
      Reflect168.call(var0, "set", var1, var2);
   }

   private static void setIfMissing(Object var0, String var1, Object var2) throws Exception {
      Object var3 = Reflect168.call(var0, "contains", var1);
      if (!Boolean.TRUE.equals(var3)) {
         set(var0, var1, var2);
      }
   }

   private static boolean bool(Object var0) {
      return var0 instanceof Boolean var1 && var1;
   }
}
