package de.maxzwo.tpodcore;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import github.scarsz.discordsrv.dependencies.jda.api.entities.Member;
import github.scarsz.discordsrv.dependencies.jda.api.entities.Message;
import github.scarsz.discordsrv.dependencies.jda.api.entities.TextChannel;
import github.scarsz.discordsrv.dependencies.jda.api.exceptions.ErrorResponseException;
import github.scarsz.discordsrv.dependencies.jda.api.requests.ErrorResponse;
import github.scarsz.discordsrv.dependencies.jda.api.requests.restaction.MessageAction;
import github.scarsz.discordsrv.dependencies.jda.internal.requests.RestActionImpl;
import github.scarsz.discordsrv.dependencies.jda.internal.requests.Route;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.Map.Entry;

final class DiscordBoards646 {
   static final List<String> TEAM = List.of(
      "inhaber", "admin", "developer", "moderatorplus", "moderator", "supporterplus", "supporter", "jrsupporter", "builder"
   );
   final DiscordCommunity644 community;
   final DiscordBridge640 bridge;
   final DiscordGuard649 guard = new DiscordGuard649();
   long nextBoards;
   long nextTeam;
   long nextAnnouncements;
   volatile Set<String> forums = Set.of();

   static String heading(String var0) {
      return switch (var0) {
         case "inhaber" -> "Inhaber";
         case "admin" -> "Admin";
         case "developer" -> "Developer";
         case "moderatorplus" -> "Moderator+";
         case "moderator" -> "Moderator";
         case "supporterplus" -> "Supporter+";
         case "supporter" -> "Supporter";
         case "jrsupporter" -> "JrSupporter";
         case "builder" -> "Builder";
         default -> "";
      };
   }

   static String feedbackRules() {
      return "Du hast Feedback zu TPoD? Lass es uns gerne hören! \ud83d\udc4d\n\nBitte achte darauf, dass du konstruktives Feedback gibst. Stumpfe Negativität oder Hassrede werden hier nicht geduldet.\n\n**Wichtig:** Dieser Kanal ist nicht dazu gedacht, um Vorschläge zu posten. Für neue Spezialitems nutze \ud83d\udca1item-ideen.";
   }

   static String moderation() {
      return "\n\n**Bei Regelverstoß kann das TPoD-Team euren Post löschen.**";
   }

   static DiscordBoards646.Spec ideas() {
      return new DiscordBoards646.Spec(
         "item-ideas",
         "\ud83d\udca1item-ideen",
         15,
         List.of("Crate", "Event", "Vanilla Crafting", "Job Crafting", "Spezial Drops", "Sonstiges"),
         "In diesem Forum könnt ihr eure Ideen für neue Spezialitems einbringen.\n\n❗ **Wichtiger Hinweis:** Hier sammeln wir ausschließlich Vorschläge. Auch wenn eine Idee gut ankommt, prüfen wir zunächst, ob sie sinnvoll ist und zum Server passt.\n\n⏰ **Wann wird meine Idee umgesetzt?**\nEs gibt keinen festen Zeitplan für die Umsetzung. Manche Items werden vielleicht erst mit dem nächsten Event oder einem größeren Crate-/Job-Update hinzugefügt. Wir bitten daher um Verständnis und etwas Geduld."
      );
   }

   static List<DiscordBoards646.Spec> market() {
      return List.of(
         new DiscordBoards646.Spec(
            "trade",
            "\ud83d\udcb0handel",
            15,
            List.of("Ankauf", "Verkauf", "Tausch", "Versteigerung", "Suche"),
            "**Hier könnt ihr:**\n✅ Werben, um besondere Items zu verkaufen\n✅ Einen Ankauf erstellen, damit sich Spieler bei euch melden können\n✅ Einen Tausch vorschlagen\n✅ Im jeweiligen Forum-Beitrag über Preise verhandeln\n\n**Folgendes ist nicht erlaubt:**\n❌ Mehrfache Posts für denselben Ankauf/Verkauf/Tausch"
               + moderation()
         ),
         new DiscordBoards646.Spec(
            "shops",
            "\ud83d\udcb3shop-werbung",
            15,
            List.of("Erze", "Holz", "Farbige Blöcke", "Werkzeuge", "Verzauberte Bücher", "Karten", "Banner", "Job-Items"),
            "**Hier könnt ihr:**\n✅ Eure Usershops bewerben\n✅ Darüber informieren, was in euren Shops verkauft wird\n✅ Euren Warp teilen, worüber der Shop immer erreichbar ist\n✅ Feedback über euren Shop von der Community erhalten\n\n**Folgendes ist nicht erlaubt:**\n❌ Mehrfache Posts für denselben Shop\n❌ Werbung für Casino/Glücksspiel"
               + moderation()
         ),
         new DiscordBoards646.Spec(
            "events",
            "\ud83d\udce3spieler-events",
            15,
            List.of("Suchevent", "Abbauevent", "Plotverlosung", "Giveaway", "Bootsrennen"),
            "**Hier könnt ihr:**\n✅ Euer Spieler-Event vorstellen\n✅ Fragen zu eurem Spieler-Event beantworten\n✅ Die Gewinner auslosen\n\n**Folgendes ist nicht erlaubt:**\n❌ Mehrfache Posts für dasselbe Event"
               + moderation()
         ),
         new DiscordBoards646.Spec(
            "prices", "\ud83d\udcc8preis-abfrage", 0, List.of(), "Hier könnt ihr Preise von Items erfragen und euch darüber austauschen."
         ),
         new DiscordBoards646.Spec("media", "\ud83d\udcfamedia", 0, List.of(), "Hier könnt ihr eure Bilder, Clips und andere TPoD-Medien teilen.")
      );
   }

   static String emoji(String var0) {
      return switch (var0) {
         case "Crate", "Erze" -> "\ud83d\udc8e";
         case "Event" -> "⭐";
         case "Vanilla Crafting" -> "\ud83e\ude9b";
         case "Job Crafting", "Werkzeuge", "Abbauevent" -> "⛏️";
         case "Spezial Drops" -> "✨";
         case "Ankauf" -> "\ud83d\uded2";
         case "Verkauf" -> "\ud83d\udcb0";
         case "Tausch" -> "↔️";
         case "Versteigerung" -> "\ud83c\udfdb️";
         case "Suche", "Suchevent" -> "\ud83d\udd0d";
         case "Holz" -> "\ud83e\udeb5";
         case "Farbige Blöcke" -> "\ud83e\uddf1";
         case "Verzauberte Bücher" -> "\ud83d\udcd5";
         case "Karten" -> "\ud83d\uddfa️";
         case "Banner" -> "\ud83c\udfc1";
         case "Job-Items" -> "\ud83d\udc77";
         case "Plotverlosung" -> "\ud83c\udfd8️";
         case "Giveaway" -> "\ud83d\udd39";
         case "Bootsrennen" -> "\ud83d\udea4";
         default -> "";
      };
   }

   static JsonArray tags(JsonArray var0, List<String> var1) {
      JsonArray var2 = var0 == null ? new JsonArray() : var0.deepCopy();

      for (String var4 : var1) {
         boolean var5 = false;

         for (JsonElement var7 : var2) {
            if (var7.getAsJsonObject().get("name").getAsString().equalsIgnoreCase(var4)) {
               var7.getAsJsonObject().addProperty("moderated", false);
               var5 = true;
            }
         }

         if (!var5) {
            if (var2.size() >= 20) {
               throw new IllegalStateException("Discord erlaubt höchstens zwanzig Forum-Tags");
            }

            JsonObject var8 = new JsonObject();
            var8.addProperty("name", var4);
            var8.addProperty("moderated", false);
            String var9 = emoji(var4);
            if (!var9.isEmpty()) {
               var8.addProperty("emoji_name", var9);
            }

            var2.add(var8);
         }
      }

      return var2;
   }

   static String bare(String var0) {
      return var0.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9äöüß-]", "");
   }

   static String escape(String var0) {
      StringBuilder var1 = new StringBuilder();

      for (char var5 : var0.toCharArray()) {
         if (var5 != '\n' && var5 != '\r') {
            if ("\\`*_~|>".indexOf(var5) >= 0) {
               var1.append('\\');
            }

            var1.append(var5);
         }
      }

      return var1.toString();
   }

   static List<String> teamPages(List<DiscordBoards646.TeamRow> var0) {
      ArrayList var1 = new ArrayList();
      StringBuilder var2 = new StringBuilder();

      for (String var4 : TEAM) {
         List var5 = var0.stream()
            .filter(
               var1x -> var4.equals(var1x.rank())
                  && var1x.minecraft() != null
                  && !var1x.minecraft().isBlank()
                  && var1x.discord() != null
                  && var1x.discord().matches("[0-9]{15,22}")
            )
            .sorted(Comparator.comparing(DiscordBoards646.TeamRow::minecraft, String.CASE_INSENSITIVE_ORDER).thenComparing(DiscordBoards646.TeamRow::discord))
            .toList();
         if (!var5.isEmpty()) {
            String var6 = "**" + heading(var4) + "**\n";
            if (var2.length() > 0) {
               var6 = "\n" + var6;
            }

            if (var2.length() + var6.length() > 1800) {
               var1.add(var2.toString());
               var2.setLength(0);
               var6 = var6.stripLeading();
            }

            var2.append(var6);

            for (DiscordBoards646.TeamRow var8 : var5) {
               String var9 = "• " + escape(var8.minecraft()) + " (<@" + var8.discord() + ">)\n";
               if (var2.length() + var9.length() > 1900) {
                  var1.add(var2.toString());
                  var2.setLength(0);
                  var2.append("**" + heading(var4) + "**\n");
               }

               var2.append(var9);
            }
         }
      }

      if (!var2.isEmpty()) {
         var1.add(var2.toString().stripTrailing());
      }

      return var1;
   }

   DiscordBoards646(DiscordCommunity644 var1) {
      this.community = var1;
      this.bridge = var1.bridge;
   }

   boolean isForum(String var1) {
      return this.forums.contains(var1);
   }

   JsonArray channels() {
      return (JsonArray)new RestActionImpl(
            this.bridge.attached,
            Route.get("guilds/{guild_id}/channels").compile(new String[]{this.bridge.guildId}),
            (var0, var1) -> JsonParser.parseString(var0.getArray().toString()).getAsJsonArray()
         )
         .complete();
   }

   void refresh() {
      long var1 = System.currentTimeMillis();
      if (var1 >= this.nextAnnouncements) {
         this.nextAnnouncements = var1 + 60000L;

         try {
            DiscordSync647.announcements(this);
         } catch (Exception var6) {
            this.bridge.warn("TPoD Ankündigungskanäle: " + DiscordSync647.error(var6));
         }
      }

      if (Discord640.config.getBoolean("boards.enabled", true) && var1 >= this.nextBoards) {
         this.nextBoards = var1 + 600000L;

         try {
            this.configure();
         } catch (Exception var5) {
            this.bridge
               .warn("TPoD Foren/Kanäle: Einrichtung unvollständig (" + DiscordSync647.error(var5) + "). Kategorie und Kanal-/Rollen-/Thread-Rechte prüfen.");
         }
      }

      if (Discord640.config.getBoolean("team-overview.enabled", true) && var1 >= this.nextTeam) {
         this.nextTeam = var1 + 60000L;

         try {
            this.team();
         } catch (Exception var4) {
            this.bridge.warn("TPoD Teamübersicht konnte nicht aktualisiert werden (" + DiscordSync647.error(var4) + ").");
         }
      }
   }

   void configure() {
      JsonArray var1 = this.channels();
      HashSet var2 = new HashSet<>(this.forums);
      String var3 = Discord640.config.getString("boards.item-ideas.category-id", "");
      if (var3.isBlank()) {
         JsonObject var4 = this.community
            .control
            .channel(
               this.community.forumId.isBlank()
                  ? this.bridge
                     .state
                     .getString(
                        "community644.feedback." + Discord640.config.getString("feedback.channel-id") + ".forum",
                        Discord640.config.getString("feedback.channel-id")
                     )
                  : this.community.forumId
            );
         if (var4.has("parent_id") && !var4.get("parent_id").isJsonNull()) {
            var3 = var4.get("parent_id").getAsString();
         }
      }

      try {
         this.setup(ideas(), var3, -1, var1, var2);
      } catch (Exception var11) {
         this.bridge.warn("TPoD Item-Ideen: Forum/Kategorie oder Bot-Rechte prüfen (" + DiscordSync647.error(var11) + ").");
      }

      this.forums = Set.copyOf(var2);
      String var12 = Discord640.config.getString("boards.market-category-id", "1565397879135277206");
      JsonObject var5 = this.community.control.channel(var12);
      if (var5.get("type").getAsInt() != 4) {
         throw new IllegalStateException("Handels-Kategorie hat falschen Typ");
      }

      int var6 = 0;

      for (DiscordBoards646.Spec var8 : market()) {
         try {
            this.setup(var8, var12, var6++, var1, var2);
         } catch (Exception var10) {
            this.bridge.warn("TPoD Kanal " + var8.name() + " konnte nicht eingerichtet werden (" + DiscordSync647.error(var10) + ").");
         }
      }

      this.forums = Set.copyOf(var2);
      DiscordSync647.order(this);
      this.community.control.auditThreads();
   }

   void setup(DiscordBoards646.Spec var1, String var2, int var3, JsonArray var4, Set<String> var5) {
      if (!var2.isBlank() && this.community.control.channel(var2).get("type").getAsInt() != 4) {
         throw new IllegalStateException("Kategorie fehlt");
      }

      String var6 = "community646.boards." + var1.key();
      String var7 = Discord640.config.getString("boards." + var1.key() + ".channel-id", "");
      if (var7.isBlank()) {
         var7 = this.bridge.state.getString(var6 + ".channel", "");
      }

      JsonObject var8 = null;
      if (!var7.isBlank()) {
         var8 = this.community.control.optionalChannel(var7);
         if (var8 == null) {
            throw new IllegalStateException("Gespeicherter Kanal wurde gelöscht; ID prüfen");
         }

         if (var8.get("type").getAsInt() != var1.type()) {
            throw new IllegalStateException("Kanaltyp stimmt nicht");
         }
      }

      if (var8 == null) {
         for (JsonElement var10 : var4) {
            JsonObject var11 = var10.getAsJsonObject();
            String var12 = var11.has("parent_id") && !var11.get("parent_id").isJsonNull() ? var11.get("parent_id").getAsString() : "";
            if (var2.equals(var12) && bare(var1.name()).equals(bare(var11.get("name").getAsString())) && var11.get("type").getAsInt() == var1.type()) {
               var8 = var11;
               break;
            }
         }
      }

      if (var8 == null) {
         for (JsonElement var18 : var4) {
            JsonObject var21 = var18.getAsJsonObject();
            String var22 = var21.has("parent_id") && !var21.get("parent_id").isJsonNull() ? var21.get("parent_id").getAsString() : "";
            if (var2.equals(var22) && bare(var1.name()).equals(bare(var21.get("name").getAsString())) && var21.get("type").getAsInt() != var1.type()) {
               throw new IllegalStateException("Gleichnamiger Kanal mit anderem Typ; vorhandene Inhalte zuerst prüfen");
            }
         }

         JsonObject var16 = new JsonObject();
         var16.addProperty("name", var1.name());
         var16.addProperty("type", var1.type());
         if (var1.type() == 15) {
            var16.add("available_tags", tags(null, var1.tags()));
         }

         if (!var2.isBlank()) {
            var16.addProperty("parent_id", var2);
         }

         var16.add("permission_overwrites", DiscordSync647.bootstrap(this.bridge.guild));
         var8 = this.community.rest(Route.post("guilds/{guild_id}/channels"), var16, this.bridge.guildId);
         var7 = var8.get("id").getAsString();
         this.bridge.state.set(var6 + ".channel", var7);
         this.bridge.save();
         var4.add(var8);
      }

      var7 = var8.get("id").getAsString();
      if (!var7.equals(this.bridge.state.getString(var6 + ".channel"))) {
         this.bridge.state.set(var6 + ".channel", var7);
         this.bridge.save();
      }

      if (var1.type() == 15) {
         var5.add(var7);
         var8 = DiscordForum649.prepare(this.community, var6, var8, tags(var8.getAsJsonArray("available_tags"), var1.tags()));
      }

      JsonObject var17 = new JsonObject();
      var17.addProperty("name", var1.name());
      if (!var2.isBlank()) {
         var17.addProperty("parent_id", var2);
      }

      if (var3 >= 0) {
         var17.addProperty("position", var3);
      }

      var17.addProperty("topic", var1.rules());
      var17.add(
         "permission_overwrites",
         DiscordCommunity644.forumPermissions(
            var8.getAsJsonArray("permission_overwrites"), this.bridge.guildId, this.bridge.verifiedId, this.bridge.guild.getSelfMember().getId()
         )
      );
      if (var1.type() == 15) {
         var17.add("available_tags", tags(var8.getAsJsonArray("available_tags"), var1.tags()));
         var17.addProperty("flags", DiscordForum648.requiredFlags(var8));
         var17.addProperty("default_forum_layout", 1);
         JsonObject var19 = new JsonObject();
         var19.add("emoji_id", JsonNull.INSTANCE);
         var19.addProperty("emoji_name", "\ud83d\udc4d");
         var17.add("default_reaction_emoji", var19);
      }

      String var20 = Integer.toHexString(var17.toString().hashCode());
      if (!var20.equals(this.bridge.state.getString(var6 + ".hash")) || var1.type() == 15 && DiscordForum648.missingRequiredTag(var8)) {
         if (!this.bridge.state.contains(var6 + ".original")) {
            this.bridge.state.set(var6 + ".original", var8.toString());
            this.bridge.save();
         }

         this.community.rest(Route.patch("channels/{channel_id}"), var17, var7);
         this.bridge.state.set(var6 + ".hash", var20);
         this.bridge.save();
      }
   }

   void team() {
      String var1 = Discord640.config.getString("team-overview.channel-id", "1565032038107582524");
      JsonObject var2 = this.community.control.channel(var1);
      int var3 = var2.get("type").getAsInt();
      if (var3 != 0 && var3 != 5) {
         throw new IllegalStateException("Teamübersicht benötigt Text-/Ankündigungskanal");
      }

      boolean var4 = false;
      JsonArray var5 = var2.has("permission_overwrites") ? var2.getAsJsonArray("permission_overwrites").deepCopy() : new JsonArray();
      long var6 = 1024L;
      long var8 = 2048L;
      long var10 = 65536L;
      DiscordCommunity644.merge(var5, this.bridge.guildId, 0, 0L, var6 | var8);
      DiscordCommunity644.merge(var5, this.bridge.verifiedId, 0, var6 | var10, var8);
      DiscordCommunity644.merge(var5, this.bridge.guild.getSelfMember().getId(), 1, var6 | var8 | var10, 0L);
      if (var3 == 5 || !var5.equals(var2.getAsJsonArray("permission_overwrites"))) {
         String var12 = "community646.team.original." + var1;
         if (!this.bridge.state.contains(var12)) {
            this.bridge.state.set(var12, var2.toString());
            this.bridge.save();
         }

         JsonObject var13 = new JsonObject();
         var13.add("permission_overwrites", var5);
         if (var3 == 5) {
            var13.addProperty("type", 0);
         }

         this.community.rest(Route.patch("channels/{channel_id}"), var13, var1);
      }

      ArrayList var23 = new ArrayList();

      for (Entry var14 : this.bridge.links.entrySet()) {
         String var15 = Discord640.rank(this.bridge.state.getString("ranks." + var14.getKey(), "spieler"));
         if (TEAM.contains(var15)) {
            Member var16 = this.bridge.member((String)var14.getValue());
            if (var16 != null && !var16.getUser().isBot()) {
               String var17 = this.bridge.roles.get(var15);
               if (var17 != null && !var16.getRoles().stream().noneMatch(var1x -> var1x.getId().equals(var17))) {
                  String var18 = Discord640.nameCache.getOrDefault(var14.getKey(), this.bridge.state.getString("names646." + var14.getKey(), ""));
                  if (!var18.isBlank()) {
                     var23.add(new DiscordBoards646.TeamRow(var15, var18, (String)var14.getValue()));
                  }
               }
            }
         }
      }

      List var25 = teamPages(var23);
      String var26 = "community646.team." + var1;
      ArrayList var27 = new ArrayList(this.bridge.state.getStringList(var26 + ".messages"));
      ArrayList var28 = new ArrayList();
      TextChannel var29 = this.bridge.guild.getTextChannelById(var1);
      if (var29 == null) {
         throw new IllegalStateException("Teamkanal nicht im Bot-Cache");
      }

      for (int var30 = 0; var30 < var25.size(); var30++) {
         Message var19 = null;
         if (var30 < var27.size()) {
            try {
               var19 = (Message)var29.retrieveMessageById((String)var27.get(var30)).complete();
            } catch (ErrorResponseException var22) {
               if (var22.getErrorResponse() != ErrorResponse.UNKNOWN_MESSAGE) {
                  throw var22;
               }
            }
         }

         if (var19 != null && !var19.getAuthor().getId().equals(this.bridge.guild.getSelfMember().getId())) {
            throw new IllegalStateException("Gespeicherte Teamnachricht gehört anderem Nutzer");
         }

         if (var19 == null) {
            var19 = (Message)((MessageAction)var29.sendMessage((CharSequence)var25.get(var30)).allowedMentions(List.of())).complete();
         } else if (!((String)var25.get(var30)).equals(var19.getContentRaw())) {
            var19 = (Message)((MessageAction)var19.editMessage((CharSequence)var25.get(var30)).allowedMentions(List.of())).complete();
         }

         var28.add(var19.getId());
         ArrayList var20 = new ArrayList(var28);
         if (var27.size() > var30 + 1) {
            var20.addAll(var27.subList(var30 + 1, var27.size()));
         }

         this.bridge.state.set(var26 + ".messages", var20);
         this.bridge.save();
      }

      for (int var31 = var25.size(); var31 < var27.size(); var31++) {
         try {
            Message var32 = (Message)var29.retrieveMessageById((String)var27.get(var31)).complete();
            if (var32.getAuthor().getId().equals(this.bridge.guild.getSelfMember().getId())) {
               var32.delete().complete();
            }
         } catch (ErrorResponseException var21) {
            if (var21.getErrorResponse() != ErrorResponse.UNKNOWN_MESSAGE) {
               throw var21;
            }
         }
      }

      this.bridge.state.set(var26 + ".messages", var28);
      this.bridge.save();
   }

   record Spec(String key, String name, int type, List<String> tags, String rules) {
   }

   record TeamRow(String rank, String minecraft, String discord) {
   }
}
