package de.maxzwo.tpodcore;
import com.google.gson.JsonObject;
/** Native Discord creation gate; never publish or delete an untagged placeholder post. */
final class DiscordForum648 {
 static int requiredFlags(JsonObject channel){return (channel.has("flags")&&!channel.get("flags").isJsonNull()?channel.get("flags").getAsInt():0)|(1<<4);}
 static boolean missingRequiredTag(JsonObject channel){return !channel.has("flags")||channel.get("flags").isJsonNull()||(channel.get("flags").getAsInt()&(1<<4))==0;}
}
