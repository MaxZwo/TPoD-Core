package de.maxzwo.tpodcore;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import github.scarsz.discordsrv.dependencies.jda.internal.requests.Route;

final class DiscordForum649 {
   static boolean selectable(JsonArray var0) {
      if (var0 == null) {
         return false;
      }

      for (JsonElement var2 : var0) {
         JsonObject var3 = var2.getAsJsonObject();
         if (var3.has("name") && !var3.get("name").getAsString().isBlank() && (!var3.has("moderated") || !var3.get("moderated").getAsBoolean())) {
            return true;
         }
      }

      return false;
   }

   static JsonObject stage(JsonObject var0, JsonArray var1, DiscordForum649.TagWriter var2) {
      if (!selectable(var1)) {
         throw new IllegalStateException("Tag-Pflicht benötigt mindestens eine für Spieler auswählbare Kategorie");
      } else {
         JsonArray var3 = var0.getAsJsonArray("available_tags");
         if (var1.equals(var3) && selectable(var3)) {
            return var0;
         } else {
            JsonObject var4 = new JsonObject();
            var4.add("available_tags", var1.deepCopy());
            JsonObject var5 = var2.write(var4);
            if (var5 != null && selectable(var5.getAsJsonArray("available_tags"))) {
               return var5;
            } else {
               throw new IllegalStateException("Discord hat noch keine für Spieler auswählbare Kategorie bestätigt");
            }
         }
      }
   }

   static JsonObject prepare(DiscordCommunity644 var0, String var1, JsonObject var2, JsonArray var3) {
      return stage(var2, var3, var3x -> {
         if (!var0.bridge.state.contains(var1 + ".original")) {
            var0.bridge.state.set(var1 + ".original", var2.toString());
            var0.bridge.save();
         }

         return var0.rest(Route.patch("channels/{channel_id}"), var3x, var2.get("id").getAsString());
      });
   }

   interface TagWriter {
      JsonObject write(JsonObject var1);
   }
}
