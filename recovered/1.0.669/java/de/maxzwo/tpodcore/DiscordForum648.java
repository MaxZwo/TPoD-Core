package de.maxzwo.tpodcore;

import com.google.gson.JsonObject;

final class DiscordForum648 {
   static int requiredFlags(JsonObject var0) {
      return (var0.has("flags") && !var0.get("flags").isJsonNull() ? var0.get("flags").getAsInt() : 0) | 16;
   }

   static boolean missingRequiredTag(JsonObject var0) {
      return !var0.has("flags") || var0.get("flags").isJsonNull() || (var0.get("flags").getAsInt() & 16) == 0;
   }
}
