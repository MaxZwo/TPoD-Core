package de.maxzwo.tpodcore;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import github.scarsz.discordsrv.dependencies.jda.api.events.RawGatewayEvent;
import github.scarsz.discordsrv.dependencies.jda.api.exceptions.ErrorResponseException;
import github.scarsz.discordsrv.dependencies.jda.api.requests.ErrorResponse;
import github.scarsz.discordsrv.dependencies.jda.internal.requests.RestActionImpl;
import github.scarsz.discordsrv.dependencies.jda.internal.requests.Route;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class DiscordControl645 {
   final DiscordCommunity644 community;
   final DiscordBridge640 bridge;
   long nextVoice;
   long nextCleanup;
   final Map<String, String> lastTag = new HashMap<>();
   static final List<String> DAYS = List.of("Montag", "Dienstag", "Mittwoch", "Donnerstag", "Freitag", "Samstag", "Sonntag");
   static final Pattern HOURS = Pattern.compile(
      "(?i)^\\s*(Montag|Dienstag|Mittwoch|Donnerstag|Freitag|Samstag|Sonntag)\\s*:\\s*(\\d{1,2}:\\d{2})\\s*[–—-]\\s*(\\d{1,2}:\\d{2})\\s*(?:Uhr)?\\s*$"
   );

   DiscordControl645(DiscordCommunity644 var1) {
      this.community = var1;
      this.bridge = var1.bridge;
   }

   static Map<DayOfWeek, LocalTime[]> hours(List<String> var0) {
      EnumMap var1 = new EnumMap<>(DayOfWeek.class);

      for (String var3 : var0) {
         Matcher var4 = HOURS.matcher(var3);
         if (!var4.matches()) {
            throw new IllegalArgumentException("Ungültige Supportzeit");
         }

         int var5 = -1;

         for (int var6 = 0; var6 < DAYS.size(); var6++) {
            if (DAYS.get(var6).equalsIgnoreCase(var4.group(1))) {
               var5 = var6;
            }
         }

         LocalTime var8 = LocalTime.parse(var4.group(2).length() == 4 ? "0" + var4.group(2) : var4.group(2));
         LocalTime var7 = LocalTime.parse(var4.group(3).length() == 4 ? "0" + var4.group(3) : var4.group(3));
         if (var8.equals(var7) || var1.put(DayOfWeek.of(var5 + 1), new LocalTime[]{var8, var7}) != null) {
            throw new IllegalArgumentException("Doppelte/leere Supportzeit");
         }
      }

      if (var1.size() != 7) {
         throw new IllegalArgumentException("Sieben Supporttage erforderlich");
      } else {
         return var1;
      }
   }

   static boolean open(List<String> var0, ZonedDateTime var1) {
      Map var2 = hours(var0);
      ZonedDateTime var3 = var1.withZoneSameInstant(ZoneId.of("Europe/Berlin"));
      LocalTime var4 = var3.toLocalTime();
      LocalTime[] var5 = (LocalTime[])var2.get(var3.getDayOfWeek());
      LocalTime[] var6 = (LocalTime[])var2.get(var3.getDayOfWeek().minus(1L));
      boolean var7 = var5[1].isAfter(var5[0]);
      return var7 && !var4.isBefore(var5[0]) && var4.isBefore(var5[1])
         || !var7 && !var4.isBefore(var5[0])
         || !var6[1].isAfter(var6[0]) && var4.isBefore(var6[1]);
   }

   static String voiceName(boolean var0) {
      return (var0 ? "\ud83d\udd13" : "\ud83d\udd12") + "warte-auf-hilfe";
   }

   static JsonArray connections(JsonArray var0, String var1, boolean var2) {
      JsonArray var3 = var0 == null ? new JsonArray() : var0.deepCopy();
      long var4 = 1048576L;

      for (JsonElement var7 : var3) {
         JsonObject var8 = var7.getAsJsonObject();
         long var9 = bits(var8, "allow");
         long var11 = bits(var8, "deny");
         var8.addProperty("allow", Long.toUnsignedString(var2 ? var9 | var4 : var9 & ~var4));
         var8.addProperty("deny", Long.toUnsignedString(var2 ? var11 & ~var4 : var11 | var4));
      }

      DiscordCommunity644.merge(var3, var1, 0, var2 ? var4 : 0L, var2 ? 0L : var4);
      return var3;
   }

   static long bits(JsonObject var0, String var1) {
      return var0.has(var1) && !var0.get(var1).isJsonNull() ? Long.parseUnsignedLong(var0.get(var1).getAsString()) : 0L;
   }

   void refresh() {
      long var1 = System.currentTimeMillis();
      if (var1 >= this.nextCleanup) {
         this.nextCleanup = var1 + 60000L;

         try {
            this.removeOnline();
         } catch (Exception var5) {
            this.bridge.warn("TPoD: Zusätzliche Online-Anzeige konnte noch nicht entfernt werden (" + var5.getClass().getSimpleName() + ").");
         }
      }

      if (Discord640.config.getBoolean("support-voice.enabled", true) && var1 >= this.nextVoice) {
         this.nextVoice = var1 + 10000L;

         try {
            this.voice();
         } catch (Exception var4) {
            this.bridge.warn("TPoD Support-Sprachkanal: Zeitformat und Kanal-/Rollenrechte prüfen (" + var4.getClass().getSimpleName() + ").");
         }
      }
   }

   JsonObject channel(String var1) {
      JsonObject var2 = this.community.rest(Route.get("channels/{channel_id}"), null, var1);
      if (var2.has("guild_id") && this.bridge.guildId.equals(var2.get("guild_id").getAsString())) {
         return var2;
      } else {
         throw new IllegalStateException("Kanal gehört zu anderem Discord");
      }
   }

   JsonObject optionalChannel(String var1) {
      try {
         return this.channel(var1);
      } catch (ErrorResponseException var3) {
         if (var3.getErrorResponse() == ErrorResponse.UNKNOWN_CHANNEL) {
            return null;
         } else {
            throw var3;
         }
      }
   }

   void delete(String var1) {
      new RestActionImpl(this.bridge.attached, Route.delete("channels/{channel_id}").compile(new String[]{var1})).complete();
   }

   void removeOnline() {
      String var1 = this.bridge.state.getString("community644.total-channel", "");
      if (!var1.isBlank() && !this.bridge.state.getBoolean("community645.online-removed." + var1)) {
         JsonObject var2;
         try {
            var2 = this.channel(var1);
         } catch (ErrorResponseException var4) {
            if (var4.getErrorResponse() != ErrorResponse.UNKNOWN_CHANNEL) {
               throw var4;
            }

            this.bridge.state.set("community645.online-removed." + var1, true);
            this.bridge.save();
            return;
         }

         if (var2.get("type").getAsInt() != 2) {
            throw new IllegalStateException("Gespeicherter Online-Kanal ist kein Sprachkanal");
         }

         if (this.bridge.guild.getVoiceStates().stream().anyMatch(var1x -> var1x.getChannel() != null && var1x.getChannel().getId().equals(var1))) {
            throw new IllegalStateException("Online-Kanal ist noch belegt");
         }

         this.bridge.state.set("community645.online-backup." + var1, var2.toString());
         this.bridge.save();
         this.delete(var1);
         this.bridge.state.set("community645.online-removed." + var1, true);
         this.bridge.save();
      }
   }

   void voice() {
      String var1 = Discord640.config.getString("support-voice.channel-id", "1565349587487559811");
      JsonObject var2 = this.channel(var1);
      if (var2.get("type").getAsInt() != 2) {
         throw new IllegalStateException("Wartekanal muss ein Sprachkanal sein");
      }

      boolean var3;
      try {
         var3 = open(Discord640.config.getStringList("panels.voice-hours"), ZonedDateTime.now(ZoneId.of("Europe/Berlin")));
      } catch (RuntimeException var8) {
         var3 = false;
         this.bridge.warn("Ungültige Supportzeiten: Wartekanal bleibt geschlossen. Sieben Tage im Format Montag: 17:00 – 21:00 Uhr eintragen.");
      }

      String var4 = "community645.voice-backup." + var1;
      if (!this.bridge.state.contains(var4)) {
         this.bridge.state.set(var4, var2.toString());
         this.bridge.save();
      }

      JsonArray var5 = connections(var2.getAsJsonArray("permission_overwrites"), this.bridge.guildId, var3);
      boolean var6 = !voiceName(var3).equals(var2.get("name").getAsString());
      if (var6 || !var5.equals(var2.getAsJsonArray("permission_overwrites"))) {
         JsonObject var7 = new JsonObject();
         var7.add("permission_overwrites", var5);
         if (var6) {
            var7.addProperty("name", voiceName(var3));
         }

         this.community.rest(Route.patch("channels/{channel_id}"), var7, var1);
      }
   }

   JsonObject feedback(String var1, String var2) {
      String var3 = this.bridge.state.getString(var2 + ".forum", var1);
      JsonObject var4 = this.optionalChannel(var1);
      if (var4 == null) {
         if (var3.equals(var1)) {
            throw new IllegalStateException("Feedback-Kanal fehlt");
         } else {
            JsonObject var8 = this.channel(var3);
            if (var8.get("type").getAsInt() != 15) {
               throw new IllegalStateException("Gespeichertes Feedback ist kein Forum");
            } else {
               return var8;
            }
         }
      } else if (var4.get("type").getAsInt() != 15) {
         if (var4.get("type").getAsInt() != 0) {
            throw new IllegalStateException("Feedback ist weder Text noch Forum");
         }

         JsonObject var7 = var3.equals(var1) ? null : this.optionalChannel(var3);
         if (var7 != null && var7.get("type").getAsInt() != 15) {
            throw new IllegalStateException("Feedback-Zuordnung ist kein Forum");
         }

         if (var7 == null) {
            JsonObject var9 = new JsonObject();
            var9.addProperty("name", "feedback");
            var9.addProperty("type", 15);
            if (var4.has("parent_id")) {
               var9.add("parent_id", var4.get("parent_id"));
            }

            var9.add("permission_overwrites", DiscordSync647.bootstrap(this.bridge.guild));
            var7 = this.community.rest(Route.post("guilds/{guild_id}/channels"), var9, this.bridge.guildId);
            this.bridge.state.set(var2 + ".forum", var7.get("id").getAsString());
            this.bridge.save();
         }

         if (!this.bridge.state.getBoolean(var2 + ".archived645")) {
            this.bridge.state.set(var2 + ".text-backup645", var4.toString());
            this.bridge.save();
            JsonObject var10 = new JsonObject();
            var10.addProperty("name", "feedback-archiv");
            this.community.rest(Route.patch("channels/{channel_id}"), var10, var1);
            this.bridge.state.set(var2 + ".archived645", true);
            this.bridge.save();
         }

         return var7;
      } else {
         if (!var3.equals(var1)) {
            JsonObject var5 = this.optionalChannel(var3);
            if (var5 != null && var5.get("type").getAsInt() != 15) {
               throw new IllegalStateException("Zusatzforum hat anderen Typ");
            }

            if (var5 != null && this.emptyForum(var3)) {
               this.delete(var3);
            } else if (var5 != null) {
               JsonObject var6 = new JsonObject();
               var6.addProperty("name", "feedback-archiv");
               this.community.rest(Route.patch("channels/{channel_id}"), var6, var3);
            }

            this.bridge.state.set(var2 + ".forum", var1);
            this.bridge.save();
         }

         return var4;
      }
   }

   static boolean emptyForum(JsonObject var0, JsonObject var1, String var2) {
      for (JsonElement var4 : var0.getAsJsonArray("threads")) {
         if (var4.getAsJsonObject().has("parent_id") && var2.equals(var4.getAsJsonObject().get("parent_id").getAsString())) {
            return false;
         }
      }

      return var1.getAsJsonArray("threads").isEmpty() && (!var1.has("has_more") || !var1.get("has_more").getAsBoolean());
   }

   boolean emptyForum(String var1) {
      JsonObject var2 = this.community.rest(Route.get("guilds/{guild_id}/threads/active"), null, this.bridge.guildId);
      JsonObject var3 = this.community.rest(Route.get("channels/{channel_id}/threads/archived/public"), null, var1);
      return emptyForum(var2, var3, var1);
   }

   static JsonArray singleTag(JsonArray var0, String var1) {
      JsonArray var2 = new JsonArray();
      if (var0 != null && !var0.isEmpty()) {
         var2.add(var0.get(0).getAsString());
      } else if (var1 != null && !var1.isBlank()) {
         var2.add(var1);
      }

      return var2;
   }

   boolean managedForum(String var1) {
      return var1.equals(this.community.forumId) || this.community.boards.isForum(var1);
   }

   void event(RawGatewayEvent var1) {
      if (Set.of("THREAD_CREATE", "THREAD_UPDATE").contains(var1.getType()) && this.bridge.ready()) {
         try {
            JsonObject var2 = JsonParser.parseString(var1.getPayload().toString()).getAsJsonObject();
            if (var2.has("guild_id") && !this.bridge.guildId.equals(var2.get("guild_id").getAsString())) {
               return;
            }

            if (!var2.has("parent_id") || !this.managedForum(var2.get("parent_id").getAsString()) || !var2.has("applied_tags")) {
               return;
            }

            this.bridge.submit(() -> this.enforce(var2));
         } catch (Exception var3) {
            this.bridge.warn("Feedback-Kategorie konnte nicht abgeglichen werden.");
         }
      }
   }

   void enforce(JsonObject var1) {
      String var2 = var1.get("id").getAsString();
      JsonArray var3 = var1.getAsJsonArray("applied_tags");
      String var4 = this.lastTag.getOrDefault(var2, this.bridge.state.getString("community645.tags." + var2, ""));
      JsonArray var5 = singleTag(var3, var4);
      if (!var5.isEmpty()) {
         if (!var5.equals(var3)) {
            JsonObject var6 = new JsonObject();
            var6.add("applied_tags", var5);
            this.community.rest(Route.patch("channels/{channel_id}"), var6, var2);
         }

         String var7 = var5.get(0).getAsString();
         this.lastTag.put(var2, var7);
         if (!var7.equals(this.bridge.state.getString("community645.tags." + var2))) {
            this.bridge.state.set("community645.tags." + var2, var7);
            this.bridge.save();
         }
      }
   }

   void auditThreads() {
      JsonObject var1 = this.community.rest(Route.get("guilds/{guild_id}/threads/active"), null, this.bridge.guildId);

      for (JsonElement var3 : var1.getAsJsonArray("threads")) {
         JsonObject var4 = var3.getAsJsonObject();
         if (var4.has("parent_id") && this.managedForum(var4.get("parent_id").getAsString()) && var4.has("applied_tags")) {
            this.enforce(var4);
         }
      }
   }
}
