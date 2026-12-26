package de.maxzwo.tpodcore;
import java.util.*;import com.google.gson.*;
import github.scarsz.discordsrv.dependencies.jda.api.exceptions.ErrorResponseException;
/** Keep designated Community channels intact and report a blocked action once per state. */
final class DiscordGuard649 {
 final Map<String,String> notices=new HashMap<>();final Map<String,Long> retry=new HashMap<>();String context="";
 static Map<String,String> textOnly(JsonObject guild){Map<String,String> out=new LinkedHashMap<>();String[][] fields={{"rules_channel_id","Regeln/Richtlinien"},{"public_updates_channel_id","Discord-Updates für Moderatoren"},{"safety_alerts_channel_id","Sicherheitsmeldungen"}};for(String[] pair:fields){JsonElement value=guild.get(pair[0]);if(value!=null&&!value.isJsonNull()){String id=value.getAsString();if(id.matches("[0-9]{15,22}"))out.merge(id,pair[1],(a,b)->a+" / "+b);}}return out;}
 boolean notice(String key,String value){return !Objects.equals(notices.put(key,value),value);}
 void context(String value){if(!context.equals(value)){context=value;notices.clear();retry.clear();}}
 boolean due(String id,long now){return now>=retry.getOrDefault(id,0L);}
 void failed(String id,long now,int code){retry.put(id,now+(code==50086?600_000L:120_000L));}
 void clear(String id){retry.remove(id);notices.remove(id);}
 static int code(Throwable error){for(Throwable t=error;t!=null;t=t.getCause())if(t instanceof ErrorResponseException e)return e.getErrorCode();return 0;}
 void warn(String key,String message){if(notice(key,message)&&Discord640.plugin!=null)Discord640.plugin.getLogger().warning(message);}
}
