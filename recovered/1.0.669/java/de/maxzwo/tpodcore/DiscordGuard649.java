package de.maxzwo.tpodcore;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import github.scarsz.discordsrv.dependencies.jda.api.exceptions.ErrorResponseException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

final class DiscordGuard649 {
   final Map<String, String> notices = new HashMap<>();
   final Map<String, Long> retry = new HashMap<>();
   String context = "";

   static Map<String, String> textOnly(JsonObject var0) {
      LinkedHashMap var1 = new LinkedHashMap();
      String[][] var2 = new String[][]{
         {"rules_channel_id", "Regeln/Richtlinien"},
         {"public_updates_channel_id", "Discord-Updates für Moderatoren"},
         {"safety_alerts_channel_id", "Sicherheitsmeldungen"}
      };

      for (String[] var6 : var2) {
         JsonElement var7 = var0.get(var6[0]);
         if (var7 != null && !var7.isJsonNull()) {
            String var8 = var7.getAsString();
            if (var8.matches("[0-9]{15,22}")) {
               var1.merge(var8, var6[1], (var0x, var1x) -> var0x + " / " + var1x);
            }
         }
      }

      return var1;
   }

   boolean notice(String var1, String var2) {
      return !Objects.equals(this.notices.put(var1, var2), var2);
   }

   void context(String var1) {
      if (!this.context.equals(var1)) {
         this.context = var1;
         this.notices.clear();
         this.retry.clear();
      }
   }

   boolean due(String var1, long var2) {
      return var2 >= this.retry.getOrDefault(var1, 0L);
   }

   void failed(String var1, long var2, int var4) {
      this.retry.put(var1, var2 + (var4 == 50086 ? 600000L : 120000L));
   }

   void clear(String var1) {
      this.retry.remove(var1);
      this.notices.remove(var1);
   }

   static int code(Throwable var0) {
      for (Throwable var2 = var0; var2 != null; var2 = var2.getCause()) {
         if (var2 instanceof ErrorResponseException var1) {
            return var1.getErrorCode();
         }
      }

      return 0;
   }

   void warn(String var1, String var2) {
      if (this.notice(var1, var2) && Discord640.plugin != null) {
         Discord640.plugin.getLogger().warning(var2);
      }
   }
}
