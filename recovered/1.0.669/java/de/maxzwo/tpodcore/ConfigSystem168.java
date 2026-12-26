package de.maxzwo.tpodcore;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;

public final class ConfigSystem168 {
   private ConfigSystem168() {
   }

   public static void start(Object var0) {
      try {
         Object var1 = Reflect168.config(var0);
         if (var1 == null) {
            return;
         }

         boolean var2 = Reflect168.bool(Reflect168.call(var1, "getBoolean", "internal.migrations.1_0_169"));
         if (!var2) {
            set(var1, "systems.auction.enabled", true);
            set(var1, "systems.tpa.enabled", true);
            set(var1, "systems.reload.enabled", true);
            set(var1, "commands.tpa.allowed-worlds", null);
            set(var1, "commands.tpahere.allowed-worlds", null);
            set(var1, "commands.tpa.blocked-worlds", List.of("afk"));
            set(var1, "commands.tpahere.blocked-worlds", List.of("afk"));
            set(var1, "commands.tpa.messages.blocked-world", "&cIm AFK-Bereich kannst du keine Teleport-Anfrage senden!");
            set(var1, "commands.tpahere.messages.blocked-world", "&cIm AFK-Bereich kannst du keine Teleport-Anfrage senden!");
            set(var1, "commands.tpa.messages.target-blocked-world", "&cDer Spieler befindet sich aktuell im AFK-Bereich!");
            set(var1, "commands.tpahere.messages.target-blocked-world", "&cDer Spieler befindet sich aktuell im AFK-Bereich!");
            set(var1, "commands.tpa.buttons.fallback", "&8► &8<&aANNEHMEN&8> &8<&cABLEHNEN&8>");
            set(var1, "commands.tpahere.buttons.fallback", "&8► &8<&aANNEHMEN&8> &8<&cABLEHNEN&8>");
            LinkedHashMap var3 = new LinkedHashMap();
            var3.put("spieler", 5);
            var3.put("hero", 8);
            var3.put("legend", 10);
            var3.put("platin", 20);
            var3.put("streamer", 25);
            var3.put("youtuber", 25);
            var3.put("builder", 30);
            var3.put("jr-sup", 35);
            var3.put("supporter", 35);
            var3.put("supporter+", 35);
            var3.put("moderator", 35);
            var3.put("moderator+", 35);
            var3.put("developer", 50);
            var3.put("admin", 50);
            var3.put("op", 100);

            for (Entry var5 : var3.entrySet()) {
               set(var1, "auction.rank-slots." + (String)var5.getKey(), var5.getValue());
            }

            set(var1, "commands.discord.aliases", List.of());
            set(var1, "internal.migrations.1_0_169", true);
            Reflect168.call(var0, "saveConfig");
         }
      } catch (Throwable var6) {
         CoreSystems168.log("Config-Migration 1.0.169: " + CoreSystems168.root(var6));
      }
   }

   private static void set(Object var0, String var1, Object var2) throws Exception {
      Reflect168.call(var0, "set", var1, var2);
   }
}
