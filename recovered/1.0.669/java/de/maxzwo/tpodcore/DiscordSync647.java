package de.maxzwo.tpodcore;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import github.scarsz.discordsrv.dependencies.jda.api.Permission;
import github.scarsz.discordsrv.dependencies.jda.api.entities.Guild;
import github.scarsz.discordsrv.dependencies.jda.api.entities.Role;
import github.scarsz.discordsrv.dependencies.jda.api.exceptions.ErrorResponseException;
import github.scarsz.discordsrv.dependencies.jda.api.utils.data.DataArray;
import github.scarsz.discordsrv.dependencies.jda.internal.requests.RestActionImpl;
import github.scarsz.discordsrv.dependencies.jda.internal.requests.Route;
import github.scarsz.discordsrv.dependencies.okhttp3.RequestBody;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class DiscordSync647 {
   static final List<String> ANNOUNCEMENTS = List.of("1565032372183765132", "1565032674081382673", "1565032738837499915", "1565032779362738347");
   static final List<String> MARKET = List.of("trade", "shops", "events", "prices", "media");

   static String error(Throwable var0) {
      for (Throwable var2 = var0; var2 != null; var2 = var2.getCause()) {
         if (var2 instanceof ErrorResponseException var1) {
            return "Discord " + var1.getErrorCode() + " / " + var1.getErrorResponse().name() + ": " + var1.getMeaning();
         }
      }

      return var0.getClass().getSimpleName();
   }

   static JsonArray bootstrap(String var0, String var1, long var2) {
      long var4 = 268520464L;
      JsonArray var6 = new JsonArray();
      var6.add(DiscordCommunity644.allow(var0, 0, 0L, 3072L));
      var6.add(DiscordCommunity644.allow(var1, 1, var2 & var4, 0L));
      return var6;
   }

   static JsonArray bootstrap(Guild var0) {
      return bootstrap(var0.getId(), var0.getSelfMember().getId(), Permission.getRaw(var0.getSelfMember().getPermissions()));
   }

   static void hoist(DiscordBridge640 var0) {
      if (Discord640.config.getBoolean("ranks.show-separately", true)) {
         for (String var2 : new HashSet<>(var0.roles.values())) {
            Role var3 = var0.guild.getRoleById(var2);
            if (var3 != null && !var3.isHoisted()) {
               try {
                  var3.getManager().setHoisted(true).reason("TPoD: Minecraft-Ränge getrennt in der Mitgliederliste anzeigen").complete();
               } catch (Exception var5) {
                  var0.warn("TPoD Rang-Anzeige " + var3.getName() + ": " + error(var5));
               }
            }
         }
      }
   }

   static JsonArray positions(Map<String, String> var0) {
      JsonArray var1 = new JsonArray();
      int var2 = 0;

      for (String var4 : MARKET) {
         String var5 = (String)var0.get(var4);
         if (var5 != null && var5.matches("[0-9]{15,22}")) {
            JsonObject var6 = new JsonObject();
            var6.addProperty("id", var5);
            var6.addProperty("position", var2);
            var1.add(var6);
         }

         var2++;
      }

      return var1;
   }

   static void order(DiscordBoards646 var0) {
      LinkedHashMap var1 = new LinkedHashMap();

      for (String var3 : MARKET) {
         String var4 = Discord640.config.getString("boards." + var3 + ".channel-id", "");
         if (var4.isBlank()) {
            var4 = var0.bridge.state.getString("community646.boards." + var3 + ".channel", "");
         }

         var1.put(var3, var4);
      }

      final JsonArray var5 = positions(var1);
      if (!var5.isEmpty()) {
         String var6 = "community647.market-order";
         String var7 = var5.toString();
         if (!var7.equals(var0.bridge.state.getString(var6))) {
            (new RestActionImpl<Void>(var0.bridge.attached, Route.patch("guilds/{guild_id}/channels").compile(new String[]{var0.bridge.guildId})) {
               protected RequestBody finalizeData() {
                  return this.getRequestBody(DataArray.fromJson(var5.toString()));
               }
            }).complete();
            var0.bridge.state.set(var6, var7);
            var0.bridge.save();
         }
      }
   }

   static void announcements(DiscordBoards646 var0) {
      if (Discord640.config.getBoolean("announcements.enabled", true)) {
         DiscordGuard649 var1 = var0.guard;
         List var2 = Discord640.config.getStringList("announcements.channel-ids");
         if (var2.isEmpty()) {
            var2 = ANNOUNCEMENTS;
         }

         if (!var0.bridge.guild.getFeatures().contains("NEWS")) {
            var1.warn("feature", "TPoD Ankündigungskanäle: Community-/NEWS-Funktion ist noch nicht freigegeben.");
         } else {
            var1.clear("feature");

            JsonObject var3;
            try {
               var3 = var0.community.rest(Route.get("guilds/{guild_id}"), null, var0.bridge.guildId);
               var1.clear("guild");
            } catch (Exception var13) {
               var1.warn(
                  "guild",
                  "TPoD Ankündigungskanäle: Community-Zuordnung konnte nicht gelesen werden ("
                     + error(var13)
                     + "). Kanaltypen bleiben bis zur Prüfung erhalten."
               );
               return;
            }

            Map var4 = DiscordGuard649.textOnly(var3);
            var1.context(var4.toString() + Permission.getRaw(var0.bridge.guild.getSelfMember().getPermissions()));
            long var5 = System.currentTimeMillis();

            for (String var8 : var2) {
               if (var8.matches("[0-9]{15,22}")) {
                  if (var4.containsKey(var8)) {
                     var1.warn(
                        var8,
                        "TPoD Ankündigungskanal "
                           + var8
                           + ": ist als Community-Pflichtkanal für "
                           + (String)var4.get(var8)
                           + " zugeordnet und bleibt Textkanal. Für die Umstellung zuerst in Discord unter Servereinstellungen > Community > Übersicht einen anderen passenden Textkanal zuordnen."
                     );
                  } else if (var1.due(var8, var5)) {
                     try {
                        JsonObject var9 = var0.community.control.channel(var8);
                        int var10 = var9.get("type").getAsInt();
                        if (var10 == 5) {
                           var1.clear(var8);
                        } else {
                           if (var10 != 0) {
                              throw new IllegalStateException("Ankündigungen benötigen einen Textkanal");
                           }

                           String var11 = "community647.announcements.original." + var8;
                           if (!var0.bridge.state.contains(var11)) {
                              var0.bridge.state.set(var11, var9.toString());
                              var0.bridge.save();
                           }

                           JsonObject var12 = new JsonObject();
                           var12.addProperty("type", 5);
                           var0.community.rest(Route.patch("channels/{channel_id}"), var12, var8);
                           var1.clear(var8);
                        }
                     } catch (Exception var14) {
                        var1.failed(var8, var5, DiscordGuard649.code(var14));
                        var1.warn(
                           var8,
                           "TPoD Ankündigungskanal "
                              + var8
                              + ": "
                              + error(var14)
                              + (
                                 DiscordGuard649.code(var14) == 50086
                                    ? ". Community-Pflichtzuordnung in den Discord-Servereinstellungen prüfen; keine automatische Neuzuordnung."
                                    : ""
                              )
                        );
                     }
                  }
               }
            }
         }
      }
   }
}
