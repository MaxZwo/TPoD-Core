package de.maxzwo.tpodcore;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import github.scarsz.discordsrv.dependencies.jda.api.Permission;
import github.scarsz.discordsrv.dependencies.jda.api.entities.Role;
import github.scarsz.discordsrv.dependencies.jda.api.utils.data.DataObject;
import github.scarsz.discordsrv.dependencies.jda.internal.requests.RestActionImpl;
import github.scarsz.discordsrv.dependencies.jda.internal.requests.Route;
import java.util.HashSet;
import java.util.Set;

final class DiscordGate650 {
   static final long VIEW = 1024L;
   final DiscordBridge640 bridge;
   long next;
   final Set<String> warnings = new HashSet<>();

   static boolean publicView(JsonArray var0, String var1, long var2) {
      long var4 = 0L;
      long var6 = 0L;
      if (var0 != null) {
         for (JsonElement var9 : var0) {
            JsonObject var10 = var9.getAsJsonObject();
            if (var10.get("type").getAsInt() == 0 && var1.equals(var10.get("id").getAsString())) {
               var4 = bits(var10, "allow");
               var6 = bits(var10, "deny");
            }
         }
      }

      return ((var2 & ~var6 | var4) & 1024L) != 0L;
   }

   static long bits(JsonObject var0, String var1) {
      return var0.has(var1) ? Long.parseUnsignedLong(var0.get(var1).getAsString()) : 0L;
   }

   static JsonArray plan(JsonArray var0, String var1, String var2, String var3, long var4, boolean var6, Set<String> var7) {
      JsonArray var8 = var0 == null ? new JsonArray() : var0.deepCopy();
      boolean var9 = var6 || publicView(var0, var1, var4);
      if (var9) {
         for (JsonElement var11 : var8) {
            JsonObject var12 = var11.getAsJsonObject();
            String var13 = var12.get("id").getAsString();
            if (!var13.equals(var1) && !var13.equals(var2) && !var13.equals(var3) && (var12.get("type").getAsInt() != 0 || !var7.contains(var13))) {
               var12.addProperty("allow", Long.toUnsignedString(bits(var12, "allow") & -1025L));
            }
         }
      }

      DiscordCommunity644.merge(var8, var1, 0, 0L, 1024L);
      if (var9) {
         DiscordCommunity644.merge(var8, var2, 0, 1024L, 0L);
      }

      DiscordCommunity644.merge(var8, var3, 1, 1024L, 0L);
      return var8;
   }

   DiscordGate650(DiscordBridge640 var1) {
      this.bridge = var1;
   }

   void refresh() {
      if (Discord640.config.getBoolean("permissions.manage-public-channels", true) && System.currentTimeMillis() >= this.next) {
         this.next = System.currentTimeMillis() + 60000L;
         JsonArray var1 = (JsonArray)new RestActionImpl(
               this.bridge.attached,
               Route.get("guilds/{guild_id}/channels").compile(new String[]{this.bridge.guildId}),
               (DataObject)null,
               (var0, var1x) -> JsonParser.parseString(var0.getArray().toString()).getAsJsonArray()
            )
            .complete();
         this.apply(var1);
      }
   }

   void apply(JsonArray var1) {
      HashSet var2 = new HashSet();

      for (Role var4 : this.bridge.guild.getRoles()) {
         if (var4.hasPermission(new Permission[]{Permission.ADMINISTRATOR})) {
            var2.add(var4.getId());
         }
      }

      for (Role var20 : this.bridge.guild.getSelfMember().getRoles()) {
         var2.add(var20.getId());
      }

      long var19 = this.bridge.guild.getPublicRole().getPermissionsRaw();

      for (JsonElement var6 : var1) {
         JsonObject var7 = var6.getAsJsonObject();
         String var8 = var7.get("id").getAsString();
         if (!var8.equals(this.bridge.channelId)) {
            String var9 = "verification-gate650." + var8;

            try {
               JsonArray var10 = var7.getAsJsonArray("permission_overwrites");
               boolean var11 = this.bridge.state.getBoolean(var9 + ".public", false) || publicView(var10, this.bridge.guildId, var19);
               JsonArray var12 = plan(var10, this.bridge.guildId, this.bridge.verifiedId, this.bridge.guild.getSelfMember().getId(), var19, var11, var2);
               if (!this.bridge.state.contains(var9 + ".original")) {
                  this.bridge.state.set(var9 + ".original", var7.toString());
                  this.bridge.state.set(var9 + ".public", var11);
                  this.bridge.save();
               }

               if (!var12.equals(var10)) {
                  JsonObject var13 = new JsonObject();
                  var13.add("permission_overwrites", var12);
                  this.bridge.community.rest(Route.patch("channels/{channel_id}"), var13, var8);
               }

               if (var10 != null) {
                  for (JsonElement var14 : var10) {
                     JsonObject var15 = var14.getAsJsonObject();
                     String var16 = var15.get("id").getAsString();
                     if ((bits(var15, "allow") & 1024L) != 0L
                        && !var16.equals(this.bridge.guildId)
                        && !var16.equals(this.bridge.verifiedId)
                        && !var16.equals(this.bridge.guild.getSelfMember().getId())
                        && !var11
                        && (
                           var15.get("type").getAsInt() == 1
                              || !var2.contains(var16) && !this.bridge.roles.containsValue(var16) && !this.bridge.supportIds.contains(var16)
                        )) {
                        this.notice(
                           var8 + ":" + var16,
                           "TPoD Verifizierung: Zusätzliche private Sichtfreigabe in Kanal "
                              + var8
                              + " für "
                              + var16
                              + " bleibt erhalten. Prüfen, ob diese Person/Rolle auch unverifizierte Mitglieder enthält."
                        );
                     }
                  }
               }
            } catch (Exception var17) {
               this.notice(
                  var8 + DiscordSync647.error(var17),
                  "TPoD Verifizierung: Sichtbarkeit von Kanal "
                     + var8
                     + " konnte nicht abgesichert werden ("
                     + DiscordSync647.error(var17)
                     + "). Dem Bot Kanäle und Berechtigungen verwalten erlauben."
               );
            }
         }
      }
   }

   void notice(String var1, String var2) {
      if (this.warnings.add(var1) && Discord640.plugin != null) {
         Discord640.plugin.getLogger().warning(var2);
      }
   }
}
