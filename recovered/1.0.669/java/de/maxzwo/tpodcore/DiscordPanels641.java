package de.maxzwo.tpodcore;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import github.scarsz.discordsrv.dependencies.jda.api.EmbedBuilder;
import github.scarsz.discordsrv.dependencies.jda.api.JDA;
import github.scarsz.discordsrv.dependencies.jda.api.entities.Member;
import github.scarsz.discordsrv.dependencies.jda.api.entities.Message;
import github.scarsz.discordsrv.dependencies.jda.api.entities.MessageEmbed;
import github.scarsz.discordsrv.dependencies.jda.api.entities.Role;
import github.scarsz.discordsrv.dependencies.jda.api.entities.TextChannel;
import github.scarsz.discordsrv.dependencies.jda.api.events.RawGatewayEvent;
import github.scarsz.discordsrv.dependencies.jda.api.exceptions.ErrorResponseException;
import github.scarsz.discordsrv.dependencies.jda.api.interactions.components.ActionRow;
import github.scarsz.discordsrv.dependencies.jda.api.interactions.components.Button;
import github.scarsz.discordsrv.dependencies.jda.api.interactions.components.Component;
import github.scarsz.discordsrv.dependencies.jda.api.requests.ErrorResponse;
import github.scarsz.discordsrv.dependencies.jda.api.requests.restaction.MessageAction;
import github.scarsz.discordsrv.dependencies.jda.api.utils.data.DataObject;
import github.scarsz.discordsrv.dependencies.jda.internal.JDAImpl;
import github.scarsz.discordsrv.dependencies.jda.internal.requests.RestActionImpl;
import github.scarsz.discordsrv.dependencies.jda.internal.requests.Route;
import github.scarsz.discordsrv.dependencies.jda.internal.requests.Route.Interactions;
import github.scarsz.discordsrv.dependencies.jda.internal.utils.config.SessionConfig;
import github.scarsz.discordsrv.dependencies.jda.internal.utils.config.flags.ConfigFlag;
import java.lang.reflect.Field;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.configuration.file.YamlConfiguration;

final class DiscordPanels641 {
   static final String CREATE = "tpod:ticket:create641";
   static final String CLOSE = "tpod:ticket:close641";
   static final String MODAL = "tpod:ticket:form641:";
   final DiscordBridge640 bridge;
   final DiscordPanels641.Sessions sessions = new DiscordPanels641.Sessions();
   volatile String ticketPanel = "";
   volatile boolean formsReady;
   long nextRefresh;
   SessionConfig rawConfig;
   boolean rawPreviouslyEnabled;

   DiscordPanels641(DiscordBridge640 var1) {
      this.bridge = var1;
   }

   static String verification(String var0) {
      return "Um alle Funktionen nutzen zu können, musst du dich verifizieren!\n\n\n\ud83d\udd38 **Schritt 1:**\n» Gib auf dem Netzwerk in den Chat **/discord verify** ein!\n\n\n\ud83d\udd38 **Schritt 2:**\n» Du erhältst einen **Verifizierungs-Code** im Minecraft-Chat.\n▸ Diesen Code schreibst du dann hier in diesen Chat!\n\n\n\ud83d\udd38 **Schritt 3:**\n» Bei richtiger Eingabe des Codes erhältst du Zugriff auf die öffentlichen Kanäle unseres Discords!\n\n\n❌ **Was tun, wenn es nicht klappt?**\n» Gehe sicher, dass du den richtigen Code eingegeben hast. Abgelaufene Codes kannst du mit **/discord verify** erneuern."
         + (https(var0) ? "\n\n» Zusätzlich gibt es hier ein Tutorial:\n▸ " + var0 : "");
   }

   static boolean https(String var0) {
      try {
         return var0 != null && URI.create(var0).getScheme().equals("https") && URI.create(var0).getHost() != null;
      } catch (Exception var2) {
         return false;
      }
   }

   static String ticketText(String var0, String var1, String var2) {
      String var3 = (https(var0) ? "Viele Fragen lassen sich bereits über unsere FAQ lösen:\n• " + var0 + "\n" : "")
         + (https(var1) ? "Ein Blick in unser Wiki könnte dir auch helfen:\n• " + var1 + "\n" : "");
      return "Hier kannst du ein Support-Ticket erstellen!\n\n"
         + var3
         + (var3.isEmpty() ? "" : "\n")
         + "Halte dich an folgende **Richtlinien:**\n\n• Support-Ausnutzung ist **strengstens untersagt.**\n» Hierzu zählen z. B.:\n• Support für nicht serverbezogene Minecraft-Funktionen\n• Fragen nach Signierungen, Plot-Bewertungen, Adminrändern etc.\n• Verlangen eines bestimmten Teammitglieds ohne triftigen Grund\n• Mehrmaliges Benutzen des Supports mit demselben Anliegen\n\n• Andere Spieler sollten nur mit einem triftigen Grund gemeldet werden. Andernfalls sollte die Serverfunktion **/report** verwendet werden!"
         + (var2 != null && !var2.isBlank() ? "\n\n• " + var2 : "");
   }

   static String voiceText(List<String> var0, String var1) {
      return "Unser Voice-Support ist zwischen folgenden Zeiten erreichbar:\n\n"
         + String.join("\n", var0)
         + "\n\nHinweis: Die angegebenen Zeiten dienen lediglich als Orientierung. Eine durchgehende Besetzung oder garantierter Support kann nicht gewährleistet werden.\n\nSollte der Voice-Support geschlossen sein, kannst du jederzeit ein Ticket öffnen (<#"
         + var1
         + ">). Dort kannst du bei Bedarf auch ein Gespräch im Voice-Chat anfragen.";
   }

   static JsonObject modal(String var0) {
      JsonObject var1 = new JsonObject();
      var1.addProperty("type", 4);
      var1.addProperty("custom_id", "anliegen");
      var1.addProperty("style", 2);
      var1.addProperty("label", "Anliegen");
      var1.addProperty("placeholder", "Bitte beschreibe hier dein Anliegen so genau wie möglich");
      var1.addProperty("required", true);
      var1.addProperty("min_length", 50);
      var1.addProperty("max_length", 2000);
      JsonArray var2 = new JsonArray();
      var2.add(var1);
      JsonObject var3 = new JsonObject();
      var3.addProperty("type", 1);
      var3.add("components", var2);
      JsonArray var4 = new JsonArray();
      var4.add(var3);
      JsonObject var5 = new JsonObject();
      var5.addProperty("custom_id", "tpod:ticket:form641:" + var0);
      var5.addProperty("title", "Neues Ticket erstellen");
      var5.add("components", var4);
      JsonObject var6 = new JsonObject();
      var6.addProperty("type", 9);
      var6.add("data", var5);
      return var6;
   }

   static String subject(JsonElement var0) {
      if (var0 != null && !var0.isJsonNull()) {
         if (var0.isJsonArray()) {
            for (JsonElement var2 : var0.getAsJsonArray()) {
               String var3 = subject(var2);
               if (!var3.isEmpty()) {
                  return var3;
               }
            }
         } else if (var0.isJsonObject()) {
            JsonObject var5 = var0.getAsJsonObject();
            if (var5.has("custom_id") && var5.get("custom_id").getAsString().equals("anliegen") && var5.has("value")) {
               return var5.get("value").getAsString().trim();
            }

            for (String var7 : List.of("components", "component")) {
               if (var5.has(var7)) {
                  String var4 = subject(var5.get(var7));
                  if (!var4.isEmpty()) {
                     return var4;
                  }
               }
            }
         }

         return "";
      } else {
         return "";
      }
   }

   static JsonObject response(int var0, String var1) {
      JsonObject var2 = new JsonObject();
      var2.addProperty("type", var0);
      JsonObject var3 = new JsonObject();
      var3.addProperty("flags", 64);
      if (var1 != null) {
         var3.addProperty("content", var1);
      }

      JsonObject var4 = new JsonObject();
      var4.add("parse", new JsonArray());
      var3.add("allowed_mentions", var4);
      var2.add("data", var3);
      return var2;
   }

   static int rankColor(String var0) {
      String var1 = var0.endsWith("plus") ? var0.substring(0, var0.length() - 4) + "+" : var0;
      TextColor var2 = LegacyComponentSerializer.legacySection().deserialize(RankColor446.color(var1) + "X").color();
      return var2 == null ? 11184810 : var2.value();
   }

   void attach(JDA var1) throws Exception {
      this.formsReady = false;
      if (this.rawConfig != null) {
         this.restore();
      }

      Field var2 = JDAImpl.class.getDeclaredField("sessionConfig");
      var2.setAccessible(true);
      this.rawConfig = (SessionConfig)var2.get(var1);
      this.rawPreviouslyEnabled = this.rawConfig.isRawEvents();
      this.rawConfig.getFlags().add(ConfigFlag.RAW_EVENTS);
      if (!((JDAImpl)var1).isRawEvents()) {
         throw new IllegalStateException("Modal-Gateway nicht aktiviert");
      }

      this.formsReady = true;
   }

   void restore() {
      if (this.rawConfig != null && !this.rawPreviouslyEnabled) {
         this.rawConfig.getFlags().remove(ConfigFlag.RAW_EVENTS);
      }

      this.rawConfig = null;
   }

   void close() {
      this.formsReady = false;
      this.sessions.values.clear();
      this.restore();
   }

   EmbedBuilder embed(String var1, String var2) {
      return new EmbedBuilder()
         .setColor(16763904)
         .setAuthor(var1, null, this.bridge.guild.getSelfMember().getUser().getEffectiveAvatarUrl())
         .setDescription(var2);
   }

   void refresh() {
      if (this.bridge.ready() && Discord640.config.getBoolean("panels.enabled", true) && System.currentTimeMillis() >= this.nextRefresh) {
         this.nextRefresh = System.currentTimeMillis() + 60000L;
         YamlConfiguration var1 = Discord640.config;
         this.cleanVerification();
         this.panel(
            "verification",
            this.bridge.channelId,
            this.embed("Willkommen auf dem TPoD-Discord!", verification(var1.getString("panels.tutorial-url", ""))).build(),
            false
         );
         this.panel(
            "tickets",
            this.bridge.ticketChannelId,
            this.embed(
                  "Ticket System",
                  ticketText(var1.getString("panels.faq-url", ""), var1.getString("panels.wiki-url", ""), var1.getString("panels.ticket-night-note", ""))
               )
               .build(),
            true
         );
         this.panel(
            "voice",
            var1.getString("panels.voice-channel-id", ""),
            this.embed("Voice-Support", voiceText(var1.getStringList("panels.voice-hours"), this.bridge.ticketChannelId)).build(),
            false
         );
         if (var1.getBoolean("panels.roles-apply-style")) {
            for (Entry var3 : this.bridge.roles.entrySet()) {
               Role var4 = this.bridge.guild.getRoleById((String)var3.getValue());
               if (var4 != null && this.bridge.guild.getSelfMember().canInteract(var4)) {
                  boolean var5 = Discord640.config.getBoolean("ranks.show-separately", true) || !((String)var3.getKey()).equals("spieler");
                  int var6 = rankColor((String)var3.getKey());
                  if (var4.isHoisted() != var5 || var4.getColorRaw() != var6) {
                     try {
                        var4.getManager().setHoisted(var5).setColor(var6).reason("TPoD Rangdarstellung").complete();
                     } catch (Exception var8) {
                        this.bridge.warn("Discord-Rangdarstellung konnte nicht angepasst werden.");
                     }
                  }
               }
            }
         }
      }
   }

   void cleanVerification() {
      String var1 = "clean644.verification." + this.bridge.channelId + "." + this.bridge.guild.getSelfMember().getId();
      if (!this.bridge.state.getBoolean(var1)) {
         TextChannel var2 = this.bridge.guild.getTextChannelById(this.bridge.channelId);
         if (var2 != null) {
            try {
               for (Message var4 : (List)var2.getHistory().retrievePast(100).complete()) {
                  if (var4.getAuthor().getId().equals(this.bridge.guild.getSelfMember().getId())
                     && Set.of(
                           "Bitte hole dir in Minecraft mit `/discord verify` deinen Code und schreibe nur diesen Code hier hinein.",
                           "Dieser Code ist ungültig oder abgelaufen. Nutze in Minecraft `/discord verify`.",
                           "Eines der Konten ist bereits verknüpft. Löse zuerst die bestehende Verknüpfung.",
                           "Verifizierung erfolgreich. Deine Kanäle sind jetzt freigeschaltet."
                        )
                        .contains(var4.getContentRaw())) {
                     var4.delete().complete();
                  }
               }

               this.bridge.state.set(var1, true);
               this.bridge.save();
            } catch (Exception var5) {
               this.bridge.warn("Alte eigene Verifizierungs-Kurzmeldungen konnten nicht entfernt werden.");
            }
         }
      }
   }

   void panel(String var1, String var2, MessageEmbed var3, boolean var4) {
      if (var2.matches("[0-9]{15,22}")) {
         TextChannel var5 = this.bridge.guild.getTextChannelById(var2);
         if (var5 == null) {
            this.bridge.warn("TPoD Panel: Kanal " + var1 + " nicht auf diesem Server gefunden.");
         } else {
            String var6 = "panels." + var1 + "." + var2;

            try {
               String var7 = this.bridge.state.getString(var6 + ".message", "");
               String var8 = Integer.toHexString(Objects.hash(var3.toData().toString(), var4, this.formsReady, this.bridge.ticketsEnabled));
               Message var9 = null;
               if (!var7.isBlank()) {
                  try {
                     var9 = (Message)var5.retrieveMessageById(var7).complete();
                  } catch (ErrorResponseException var12) {
                     if (var12.getErrorResponse() != ErrorResponse.UNKNOWN_MESSAGE) {
                        throw var12;
                     }
                  }
               }

               if (var9 != null && !var9.getAuthor().getId().equals(this.bridge.guild.getSelfMember().getId())) {
                  this.bridge.warn("TPoD Panel: Gespeicherte Nachricht gehört nicht dem Bot; keine Änderung.");
                  return;
               }

               if (var9 == null || !var8.equals(this.bridge.state.getString(var6 + ".hash"))) {
                  MessageAction var10 = var9 == null ? var5.sendMessageEmbeds(var3, new MessageEmbed[0]) : var9.editMessageEmbeds(new MessageEmbed[]{var3});
                  var10.allowedMentions(List.of());
                  if (var4) {
                     var10.setActionRow(
                        new Component[]{
                           Button.primary("tpod:ticket:create641", "\ud83d\udce9 Klicke, um ein Ticket zu erstellen")
                              .withDisabled(!this.formsReady || !this.bridge.ticketsEnabled)
                        }
                     );
                  } else {
                     var10.setActionRows(new ActionRow[0]);
                  }

                  Message var11 = (Message)var10.complete();
                  var7 = var11.getId();
                  this.bridge.state.set(var6 + ".message", var7);
                  this.bridge.state.set(var6 + ".hash", var8);
                  this.bridge.save();
               }

               if (var4) {
                  this.ticketPanel = var7;
               }
            } catch (Exception var13) {
               this.bridge
                  .warn(
                     "TPoD Panel "
                        + var1
                        + " konnte nicht veröffentlicht/aktualisiert werden ("
                        + var13.getClass().getSimpleName()
                        + "). Kanal und Bot-Rechte prüfen."
                  );
            }
         }
      }
   }

   void callback(JsonObject var1, JsonObject var2, Runnable var3) {
      new RestActionImpl(
            this.bridge.attached,
            Interactions.CALLBACK.compile(new String[]{var1.get("id").getAsString(), var1.get("token").getAsString()}),
            DataObject.fromJson(var2.toString())
         )
         .priority()
         .queue(var1x -> {
            if (var3 != null) {
               var3.run();
            }
         }, var1x -> this.bridge.warn("Discord-Formular konnte nicht rechtzeitig beantwortet werden (" + var1x.getClass().getSimpleName() + ")."));
   }

   void finish(JsonObject var1, String var2) {
      JsonObject var3 = response(4, var2).getAsJsonObject("data");
      var3.remove("flags");
      new RestActionImpl(
            this.bridge.attached,
            Route.patch("webhooks/{application_id}/{token}/messages/@original")
               .compile(new String[]{var1.get("application_id").getAsString(), var1.get("token").getAsString()}),
            DataObject.fromJson(var3.toString())
         )
         .queue(null, var1x -> this.bridge.warn("Discord-Ticket-Rückmeldung fehlgeschlagen."));
   }

   void event(RawGatewayEvent var1) {
      if ("INTERACTION_CREATE".equals(var1.getType()) && this.bridge.ready() && this.bridge.ticketsEnabled) {
         try {
            JsonObject var2 = JsonParser.parseString(var1.getPayload().toString()).getAsJsonObject();
            if (!var2.has("guild_id") || !this.bridge.guildId.equals(var2.get("guild_id").getAsString()) || !var2.has("member") || !var2.has("data")) {
               return;
            }

            JsonObject var3 = var2.getAsJsonObject("data");
            String var4 = var3.has("custom_id") ? var3.get("custom_id").getAsString() : "";
            String var5 = var2.getAsJsonObject("member").getAsJsonObject("user").get("id").getAsString();
            String var6 = var2.get("channel_id").getAsString();
            int var7 = var2.get("type").getAsInt();
            if (var7 == 3 && var4.equals("tpod:ticket:create641")) {
               if (!var6.equals(this.bridge.ticketChannelId)
                  || !var2.has("message")
                  || !this.ticketPanel.equals(var2.getAsJsonObject("message").get("id").getAsString())
                  || !this.bridge.guild.getSelfMember().getId().equals(var2.getAsJsonObject("message").getAsJsonObject("author").get("id").getAsString())) {
                  return;
               }

               if (!this.bridge.links.containsValue(var5)) {
                  this.callback(var2, response(4, "Bitte verifiziere dich zuerst in Minecraft mit /discord verify."), null);
                  return;
               }

               String var11 = this.sessions.issue(var5, this.bridge.guildId, var6, System.currentTimeMillis());
               this.callback(var2, modal(var11), null);
            } else if (var7 == 5 && var4.startsWith("tpod:ticket:form641:")) {
               String var10 = subject(var3);
               if (!this.sessions.take(var4.substring("tpod:ticket:form641:".length()), var5, this.bridge.guildId, var6, System.currentTimeMillis())
                  || var10.length() < 50
                  || var10.length() > 2000) {
                  this.callback(
                     var2,
                     response(
                        4,
                        "Dieses Formular ist abgelaufen oder ungültig. Bitte klicke erneut auf den Ticket-Button und beschreibe dein Anliegen mit 50–2.000 Zeichen."
                     ),
                     null
                  );
                  return;
               }

               this.callback(var2, response(5, null), () -> this.bridge.submit(() -> {
                  try {
                     Member var4x = (Member)this.bridge.guild.retrieveMemberById(var5).complete();
                     String var5x = this.bridge.openTicket(var4x, var10);
                     this.finish(var2, var5x);
                  } catch (Exception var6x) {
                     this.finish(var2, "Das Ticket konnte nicht vollständig erstellt werden. Bitte informiere das Team.");
                     this.bridge.warn("Discord Ticketformular: " + var6x.getClass().getSimpleName());
                  }
               }));
            } else if (var7 == 3
               && var4.equals("tpod:ticket:close641")
               && var2.has("message")
               && this.bridge.guild.getSelfMember().getId().equals(var2.getAsJsonObject("message").getAsJsonObject("author").get("id").getAsString())) {
               String var8 = var2.getAsJsonObject("message").get("id").getAsString();
               this.callback(var2, response(5, null), () -> this.bridge.submit(() -> {
                  try {
                     if (!var8.equals(this.bridge.state.getString("tickets." + var6 + ".close-message"))) {
                        this.finish(var2, "Dieser Ticket-Button ist nicht mehr gültig.");
                        return;
                     }

                     Member var5x = (Member)this.bridge.guild.retrieveMemberById(var5).complete();
                     TextChannel var6x = this.bridge.guild.getTextChannelById(var6);
                     this.finish(var2, this.bridge.closeTicket(var5x, var6x));
                  } catch (Exception var7x) {
                     this.finish(var2, "Das Ticket konnte nicht geschlossen werden. Bitte informiere das Team.");
                     this.bridge.warn("Discord Ticket schließen: " + var7x.getClass().getSimpleName());
                  }
               }));
            }
         } catch (Exception var9) {
            this.bridge.warn("TPoD Ticketformular konnte nicht verarbeitet werden (" + var9.getClass().getSimpleName() + ").");
         }
      }
   }

   record Session(String user, String guild, String channel, long expires) {
   }

   static final class Sessions {
      final Map<String, DiscordPanels641.Session> values = new ConcurrentHashMap<>();

      String issue(String var1, String var2, String var3, long var4) {
         this.values.entrySet().removeIf(var3x -> var3x.getValue().expires <= var4 || var3x.getValue().user.equals(var1));
         if (this.values.size() >= 5000) {
            throw new IllegalStateException("Zu viele offene Formulare");
         }

         String var6 = UUID.randomUUID().toString();
         this.values.put(var6, new DiscordPanels641.Session(var1, var2, var3, var4 + 600000L));
         return var6;
      }

      boolean take(String var1, String var2, String var3, String var4, long var5) {
         DiscordPanels641.Session var7 = this.values.get(var1);
         return var7 != null
            && var7.expires > var5
            && var7.user.equals(var2)
            && var7.guild.equals(var3)
            && var7.channel.equals(var4)
            && this.values.remove(var1, var7);
      }
   }
}
