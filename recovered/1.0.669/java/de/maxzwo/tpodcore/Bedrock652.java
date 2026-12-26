package de.maxzwo.tpodcore;

import com.comphenix.protocol.PacketType;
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
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

final class Bedrock652 implements Listener {
   static JavaPlugin plugin;
   static Bedrock652 listener;
   static volatile List<Predicate<UUID>> detectors = List.of();
   static final Set<UUID> known = ConcurrentHashMap.newKeySet();
   static PacketAdapter menus;

   static void discover() {
      ArrayList var0 = new ArrayList();

      for (String[] var4 : new String[][]{
         {"floodgate", "org.geysermc.floodgate.api.FloodgateApi", "getInstance", "isFloodgatePlayer"},
         {"Geyser-Spigot", "org.geysermc.geyser.api.GeyserApi", "api", "isBedrockPlayer"}
      }) {
         Plugin var5 = Bukkit.getPluginManager().getPlugin(var4[0]);
         if (var5 != null && var5.isEnabled()) {
            try {
               Class var6 = Class.forName(var4[1], true, var5.getClass().getClassLoader());
               Method var7 = var6.getMethod(var4[2]);
               Method var8 = var6.getMethod(var4[3], UUID.class);
               var0.add(var2 -> {
                  try {
                     Object var3 = var7.invoke(null);
                     return var3 != null && Boolean.TRUE.equals(var8.invoke(var3, var2));
                  } catch (Exception var4x) {
                     return false;
                  }
               });
            } catch (Exception var9) {
               plugin.getLogger().warning("Bedrock-Erkennung für " + var4[0] + " nicht verfügbar: " + var9.getClass().getSimpleName());
            }
         }
      }

      detectors = List.copyOf(var0);
   }

   static boolean isBedrock(UUID var0) {
      if (var0 == null) {
         return false;
      }

      if (known.contains(var0)) {
         return true;
      }

      for (Predicate var2 : detectors) {
         if (var2.test(var0)) {
            known.add(var0);
            return true;
         }
      }

      return false;
   }

   static boolean player(Object var0) {
      return var0 instanceof Player var1 && isBedrock(var1.getUniqueId());
   }

   static String plain(String var0) {
      return var0.replaceAll("[\\uE000-\\uF8FF]", "")
         .replaceAll("(?i)[&§]x([&§][0-9a-f]){6}", "")
         .replaceAll("(?i)&#[0-9a-f]{6}", "&f")
         .replaceAll("(?i)<#[0-9a-f]{6}>", "&f")
         .replace("||", " ")
         .replaceFirst("^\\* ?", "");
   }

   static void title(JsonElement var0) {
      if (var0 != null && !var0.isJsonNull()) {
         if (var0.isJsonArray()) {
            for (JsonElement var2 : var0.getAsJsonArray()) {
               title(var2);
            }
         } else if (var0.isJsonObject()) {
            JsonObject var1 = var0.getAsJsonObject();
            if (var1.has("text") && var1.get("text").isJsonPrimitive()) {
               var1.addProperty("text", plain(var1.get("text").getAsString()));
            }

            if (var1.has("font")) {
               var1.addProperty("font", "minecraft:default");
            }

            if (var1.has("extra")) {
               title(var1.get("extra"));
            }

            if (var1.has("with")) {
               title(var1.get("with"));
            }
         }
      }
   }

   @EventHandler
   public void world(PlayerChangedWorldEvent var1) {
      BedrockBoard652.release(var1.getPlayer());
   }

   @EventHandler
   public void enable(PluginEnableEvent var1) {
      discover();
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      known.remove(var1.getPlayer().getUniqueId());
      BedrockBoard652.sent.remove(var1.getPlayer().getUniqueId());
   }

   static void install(final JavaPlugin var0) {
      plugin = var0;
      discover();
      listener = new Bedrock652();
      Bukkit.getPluginManager().registerEvents(listener, var0);
      if (Bukkit.getPluginManager().getPlugin("ProtocolLib") != null) {
         menus = new PacketAdapter(var0, ListenerPriority.HIGHEST, new PacketType[]{Server.OPEN_WINDOW}) {
            public void onPacketSending(PacketEvent var1) {
               if (Bedrock652.player(var1.getPlayer())) {
                  WrappedChatComponent var2 = (WrappedChatComponent)var1.getPacket().getChatComponents().readSafely(0);
                  if (var2 != null) {
                     try {
                        JsonElement var3 = JsonParser.parseString(var2.getJson());
                        Bedrock652.title(var3);
                        PacketContainer var4 = var1.getPacket().shallowClone();
                        var4.getChatComponents().write(0, WrappedChatComponent.fromJson(var3.toString()));
                        var1.setPacket(var4);
                     } catch (Exception var5) {
                        var0.getLogger().fine("Bedrock-Menütitel: " + var5.getClass().getSimpleName());
                     }
                  }
               }
            }
         };
         ProtocolLibrary.getProtocolManager().addPacketListener(menus);
      }

      BedrockBoard652.install(var0);
   }

   static void close() {
      BedrockBoard652.close();
      if (menus != null) {
         ProtocolLibrary.getProtocolManager().removePacketListener(menus);
      }

      menus = null;
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      known.clear();
      detectors = List.of();
      plugin = null;
   }
}
