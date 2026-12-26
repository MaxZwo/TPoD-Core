package de.maxzwo.tpodcore;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import github.scarsz.discordsrv.dependencies.jda.api.entities.VoiceChannel;
import github.scarsz.discordsrv.dependencies.jda.api.utils.data.DataObject;
import github.scarsz.discordsrv.dependencies.jda.internal.requests.RestActionImpl;
import github.scarsz.discordsrv.dependencies.jda.internal.requests.Route;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

final class DiscordCommunity644 {
   static volatile DiscordCommunity644.Counts counts = new DiscordCommunity644.Counts(0, 0, 0);
   final DiscordBridge640 bridge;
   final DiscordControl645 control;
   final DiscordBoards646 boards;
   volatile String forumId = "";
   long nextStats;
   long nextForum;

   static void capture() {
      int var0 = 0;
      int var1 = 0;

      for (Player var3 : Bukkit.getOnlinePlayers()) {
         var0++;
         if (var3.getWorld().getName().equalsIgnoreCase("PVP")) {
            var1++;
         }
      }

      counts = new DiscordCommunity644.Counts(var0, var0 - var1, var1);
   }

   static String identity(String var0) {
      return var0.replace('&', '＆').replace('§', '﹠').replace('\n', ' ').replace('\r', ' ');
   }

   static long nextTicket(YamlConfiguration var0) {
      long var1 = var0.getLong("ticket-sequence644", 0L);
      ConfigurationSection var3 = var0.getConfigurationSection("tickets");
      if (var3 != null) {
         for (String var5 : var3.getKeys(false)) {
            var1 = Math.max(var1, var3.getLong(var5 + ".number", 0L));
         }
      }

      if (var1 == Long.MAX_VALUE) {
         throw new IllegalStateException("Ticketnummern erschöpft");
      } else {
         return var1 + 1L;
      }
   }

   DiscordCommunity644(DiscordBridge640 var1) {
      this.bridge = var1;
      this.control = new DiscordControl645(this);
      this.boards = new DiscordBoards646(this);
   }

   void refresh() {
      this.control.refresh();
      this.boards.refresh();
      long var1 = System.currentTimeMillis();
      if (Discord640.config.getBoolean("statistics.enabled", true) && var1 >= this.nextStats) {
         this.nextStats = var1 + 60000L;

         try {
            this.statistics();
         } catch (Exception var5) {
            this.bridge.warn("TPoD Online-Anzeigen: Kanal-IDs und Kanäle verwalten prüfen (" + var5.getClass().getSimpleName() + ").");
         }
      }

      if (Discord640.config.getBoolean("feedback.enabled", true) && var1 >= this.nextForum) {
         this.nextForum = var1 + 600000L;

         try {
            this.forum();
         } catch (Exception var4) {
            this.bridge
               .warn(
                  "TPoD Feedback: Forum konnte nicht eingerichtet werden ("
                     + var4.getClass().getSimpleName()
                     + "). Community-Funktion sowie Kanäle/Rollen verwalten und Thread-Rechte prüfen."
               );
         }
      }
   }

   void name(VoiceChannel var1, String var2) {
      if (var1 != null && !var1.getName().equals(var2)) {
         var1.getManager()
            .setName(var2)
            .reason("TPoD Online-Spielerzahl")
            .queue(null, var1x -> this.bridge.warn("TPoD Spielerzahl: Kanalname konnte nicht aktualisiert werden."));
      }
   }

   void statistics() {
      YamlConfiguration var1 = Discord640.config;
      DiscordCommunity644.Counts var2 = counts;
      VoiceChannel var3 = this.bridge.guild.getVoiceChannelById(var1.getString("statistics.citybuild-channel-id", "1565033476128907294"));
      VoiceChannel var4 = this.bridge.guild.getVoiceChannelById(var1.getString("statistics.pvp-channel-id", "1565033636674408659"));
      if (var3 != null && var4 != null) {
         this.name(var3, "\ud83c\udfe1 Citybuild: " + var2.citybuild() + " Spieler");
         this.name(var4, "⚔️ PvP: " + var2.pvp() + " Spieler");
      } else {
         throw new IllegalStateException("Spielerzahl-Kanal fehlt");
      }
   }

   JsonObject rest(Route var1, JsonObject var2, String... var3) {
      return (JsonObject)new RestActionImpl(
            this.bridge.attached,
            var1.compile(var3),
            var2 == null ? null : DataObject.fromJson(var2.toString()),
            (var0, var1x) -> JsonParser.parseString(var0.getObject().toString()).getAsJsonObject()
         )
         .complete();
   }

   static JsonObject allow(String var0, int var1, long var2, long var4) {
      JsonObject var6 = new JsonObject();
      var6.addProperty("id", var0);
      var6.addProperty("type", var1);
      var6.addProperty("allow", Long.toUnsignedString(var2));
      var6.addProperty("deny", Long.toUnsignedString(var4));
      return var6;
   }

   static JsonArray forumPermissions(JsonArray var0, String var1, String var2, String var3) {
      JsonArray var4 = var0 == null ? new JsonArray() : var0.deepCopy();
      long var5 = 1024L;
      long var7 = 2048L;
      long var9 = 274877906944L;
      long var11 = 34359738368L;
      merge(var4, var1, 0, 0L, var5 | var7);
      merge(var4, var2, 0, var5 | var7 | var9 | var11 | 65536L | 32768L | 16384L | 64L, 0L);
      merge(var4, var3, 1, var5 | var7 | var9 | var11 | 65536L | 16384L | 16L | 268435456L | 17179869184L, 0L);
      return var4;
   }

   static void merge(JsonArray var0, String var1, int var2, long var3, long var5) {
      for (JsonElement var8 : var0) {
         JsonObject var9 = var8.getAsJsonObject();
         if (var9.get("id").getAsString().equals(var1) && var9.get("type").getAsInt() == var2) {
            long var10 = Long.parseUnsignedLong(var9.get("allow").getAsString());
            long var12 = Long.parseUnsignedLong(var9.get("deny").getAsString());
            DiscordAccess642.Bits var14 = DiscordAccess642.override(var10, var12, var3, var5);
            var9.addProperty("allow", Long.toUnsignedString(var14.allow()));
            var9.addProperty("deny", Long.toUnsignedString(var14.deny()));
            return;
         }
      }

      var0.add(allow(var1, var2, var3, var5));
   }

   static JsonArray tags(JsonArray var0) {
      JsonArray var1 = var0 == null ? new JsonArray() : var0.deepCopy();

      for (String var3 : List.of("CityBuild", "KnockbackFFA", "Event")) {
         boolean var4 = false;

         for (JsonElement var6 : var1) {
            if (var6.getAsJsonObject().get("name").getAsString().equalsIgnoreCase(var3)) {
               var6.getAsJsonObject().addProperty("moderated", false);
               var4 = true;
            }
         }

         if (!var4 && var1.size() < 20) {
            JsonObject var7 = new JsonObject();
            var7.addProperty("name", var3);
            var7.addProperty("moderated", false);
            var7.addProperty("emoji_name", var3.equals("CityBuild") ? "\ud83c\udfe0" : (var3.equals("Event") ? "⭐" : "\ud83d\udccf"));
            var1.add(var7);
         }
      }

      return var1;
   }

   void forum() {
      String var1 = Discord640.config.getString("feedback.channel-id", "1565035565940736070");
      if (var1.matches("[0-9]{15,22}")) {
         String var2 = "community644.feedback." + var1;
         JsonObject var3 = this.control.feedback(var1, var2);
         String var4 = var3.get("id").getAsString();
         this.forumId = var4;
         var3 = DiscordForum649.prepare(this, var2, var3, tags(var3.getAsJsonArray("available_tags")));
         JsonObject var5 = new JsonObject();
         JsonArray var6 = var3.getAsJsonArray("available_tags");
         var5.add("available_tags", var6);
         var5.addProperty("name", "\ud83d\udcddfeedback");
         var5.addProperty("flags", DiscordForum648.requiredFlags(var3));
         var5.addProperty("topic", DiscordBoards646.feedbackRules());
         var5.addProperty("default_forum_layout", 1);
         JsonObject var7 = new JsonObject();
         var7.add("emoji_id", JsonNull.INSTANCE);
         var7.addProperty("emoji_name", "\ud83d\udc4d");
         var5.add("default_reaction_emoji", var7);
         var5.add(
            "permission_overwrites",
            forumPermissions(
               var3.getAsJsonArray("permission_overwrites"), this.bridge.guildId, this.bridge.verifiedId, this.bridge.guild.getSelfMember().getId()
            )
         );
         String var8 = Integer.toHexString(var5.toString().hashCode());
         if (!var8.equals(this.bridge.state.getString(var2 + ".hash")) || DiscordForum648.missingRequiredTag(var3)) {
            if (!this.bridge.state.contains(var2 + ".original")) {
               this.bridge.state.set(var2 + ".original", var3.toString());
               this.bridge.save();
            }

            this.rest(Route.patch("channels/{channel_id}"), var5, var4);
            this.bridge.state.set(var2 + ".hash", var8);
            this.bridge.save();
         }

         this.control.auditThreads();
      }
   }

   record Counts(int total, int citybuild, int pvp) {
   }
}
