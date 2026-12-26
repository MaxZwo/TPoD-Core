package de.maxzwo.tpodcore;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.PacketType.Play.Server;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import org.bukkit.plugin.Plugin;

public final class SuggestHover553 {
   static final String HINT = "Klicke, um den Befehl in deinen Chat einzufügen";
   static PacketAdapter listener;
   static final AtomicBoolean warned = new AtomicBoolean();

   static boolean rewrite(JsonElement var0) {
      if (var0 != null && !var0.isJsonNull() && !var0.isJsonPrimitive()) {
         boolean var1 = false;
         if (!var0.isJsonArray()) {
            JsonObject var11 = var0.getAsJsonObject();

            for (Entry var4 : new ArrayList(var11.entrySet())) {
               if (!Set.of("hover_event", "hoverEvent", "click_event", "clickEvent").contains(var4.getKey())) {
                  var1 |= rewrite((JsonElement)var4.getValue());
               }
            }

            boolean var13 = var11.has("click_event");
            JsonElement var14 = var11.get(var13 ? "click_event" : "clickEvent");
            if (var14 != null && var14.isJsonObject()) {
               JsonObject var5 = var14.getAsJsonObject();
               JsonElement var6 = var5.get("action");
               JsonElement var7 = var5.get(var13 ? "command" : "value");
               if (var6 != null
                  && var6.isJsonPrimitive()
                  && var6.getAsString().equals("suggest_command")
                  && var7 != null
                  && var7.isJsonPrimitive()
                  && var7.getAsString().startsWith("/")) {
                  JsonObject var8 = new JsonObject();
                  var8.addProperty("text", "Klicke, um den Befehl in deinen Chat einzufügen");
                  var8.addProperty("color", "aqua");
                  var8.addProperty("italic", true);
                  JsonObject var9 = new JsonObject();
                  var9.addProperty("action", "show_text");
                  var9.add(var13 ? "value" : "contents", var8);
                  String var10 = var13 ? "hover_event" : "hoverEvent";
                  if (!var9.equals(var11.get(var10))) {
                     var11.add(var10, var9);
                     var11.remove(var13 ? "hoverEvent" : "hover_event");
                     var1 = true;
                  }
               }
            }

            return var1;
         } else {
            for (JsonElement var3 : var0.getAsJsonArray()) {
               var1 |= rewrite(var3);
            }

            return var1;
         }
      } else {
         return false;
      }
   }

   public static void install(Object var0) {
      if (listener == null) {
         Plugin var1 = (Plugin)var0;
         if (var1.getServer().getPluginManager().getPlugin("ProtocolLib") != null) {
            listener = new PacketAdapter(var1, ListenerPriority.HIGHEST, Server.SYSTEM_CHAT) {
               public void onPacketSending(PacketEvent var1) {
                  try {
                     PacketContainer var2 = var1.getPacket();
                     if (Boolean.TRUE.equals(var2.getBooleans().readSafely(0))) {
                        return;
                     }

                     WrappedChatComponent var3 = (WrappedChatComponent)var2.getChatComponents().readSafely(0);
                     if (var3 == null) {
                        return;
                     }

                     String var4 = var3.getJson();
                     if (!var4.contains("suggest_command")) {
                        return;
                     }

                     JsonElement var5 = JsonParser.parseString(var4);
                     if (!SuggestHover553.rewrite(var5)) {
                        return;
                     }

                     WrappedChatComponent var6 = WrappedChatComponent.fromJson(var5.toString());
                     PacketContainer var7 = var2.shallowClone();
                     var7.getChatComponents().write(0, var6);
                     var1.setPacket(var7);
                  } catch (Exception var8) {
                     if (SuggestHover553.warned.compareAndSet(false, true)) {
                        this.plugin.getLogger().log(Level.WARNING, "Befehlshinweis im Chat konnte nicht ergänzt werden.", var8);
                     }
                  }
               }
            };
            ProtocolLibrary.getProtocolManager().addPacketListener(listener);
         }
      }
   }

   public static void close() {
      if (listener != null) {
         try {
            ProtocolLibrary.getProtocolManager().removePacketListener(listener);
         } catch (Exception var1) {
         }

         listener = null;
      }

      warned.set(false);
   }
}
