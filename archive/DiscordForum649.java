package de.maxzwo.tpodcore;
import com.google.gson.*;
import github.scarsz.discordsrv.dependencies.jda.internal.requests.Route;
/** A selectable category must exist on Discord before REQUIRE_TAG is enabled. */
final class DiscordForum649 {
 interface TagWriter {JsonObject write(JsonObject patch);}
 static boolean selectable(JsonArray tags){if(tags==null)return false;for(JsonElement item:tags){JsonObject t=item.getAsJsonObject();if(t.has("name")&&!t.get("name").getAsString().isBlank()&&(!t.has("moderated")||!t.get("moderated").getAsBoolean()))return true;}return false;}
 static JsonObject stage(JsonObject channel,JsonArray wanted,TagWriter writer){if(!selectable(wanted))throw new IllegalStateException("Tag-Pflicht benötigt mindestens eine für Spieler auswählbare Kategorie");JsonArray old=channel.getAsJsonArray("available_tags");if(wanted.equals(old)&&selectable(old))return channel;JsonObject patch=new JsonObject();patch.add("available_tags",wanted.deepCopy());JsonObject result=writer.write(patch);if(result==null||!selectable(result.getAsJsonArray("available_tags")))throw new IllegalStateException("Discord hat noch keine für Spieler auswählbare Kategorie bestätigt");return result;}
 static JsonObject prepare(DiscordCommunity644 community,String key,JsonObject channel,JsonArray wanted){return stage(channel,wanted,patch->{if(!community.bridge.state.contains(key+".original")){community.bridge.state.set(key+".original",channel.toString());community.bridge.save();}return community.rest(Route.patch("channels/{channel_id}"),patch,channel.get("id").getAsString());});}
}
