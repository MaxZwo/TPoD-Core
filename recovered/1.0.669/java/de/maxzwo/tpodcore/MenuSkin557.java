package de.maxzwo.tpodcore;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.PacketType.Play.Server;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.format.TextDecoration.State;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class MenuSkin557 {
   static final NamespacedKey FONT = NamespacedKey.fromString("tpod:menus");
   static PacketAdapter listener;
   static final Map<UUID, Long> pending = new ConcurrentHashMap<>();

   static boolean active(Object var0) {
      if (Bedrock652.player(var0)) {
         return false;
      }

      try {
         if (!Boolean.TRUE.equals(Vote552.core("ResourcePack490", "currentPack", var0))) {
            return false;
         }

         try (InputStream var1 = MenuSkin557.class.getResourceAsStream("/menus557-pack.sha1")) {
            String var2 = new String(var1.readAllBytes(), StandardCharsets.UTF_8).trim();
            return new HashSet<>(
                  Arrays.asList(
                     var2,
                     "6cea3e5ad861c990cf679ef46da37356fe91c277",
                     "52a9826221180bb9d73e99230bdf393f2e3b3132",
                     "5f72cde9a1eb21204eb59d048b552d40f995a068",
                     "52a9826221180bb9d73e99230bdf393f2e3b3132",
                     "e0810dacb7f5f75c9c9723e92dc2840874e0a07a",
                     "fbfddc7f9495f0e8ccdd58656d5ca899563bf418",
                     "320f11749cfc0d104e88a18fd8c4e044083eff9c",
                     "52a9826221180bb9d73e99230bdf393f2e3b3132",
                     "b2a5bd1042fc1975c262443bda6b05a9ca7c5fe2",
                     "4b522de1c4d6e320e22b00b75f9bb55491e55538",
                     "158d673ee8567c4c03df9029dc0d13b264a9549d",
                     "291fb18774b48f435754add34793e18d6b3858dd",
                     "2b2f50863e03ecea4610039ae9f6b3061ccd79b4",
                     "db132d162bd595e22b5b18741990940187e11006",
                     "b5fbcd8eb1c26eda56bbd05175f64564c1325836",
                     "7e329f9bf4fa648457f0a45f1a30cc73d7a2df53",
                     "37d2bec1c2cb4648055e454c8a240a329b9fba87",
                     "1d75b6209d52a3243f4c948fcb3639a1b241d7c4"
                  )
               )
               .contains(Crates555.plugin.getConfig().getString("resource-pack.sha1", "").toLowerCase(Locale.ROOT));
         }
      } catch (Exception var6) {
         return false;
      }
   }

   static Component space(int var0) {
      if (var0 >= -512 && var0 <= 512) {
         return ((TextComponent)Component.text(Character.toString((char)(57856 + var0))).font(FONT)).color(NamedTextColor.WHITE);
      } else {
         throw new IllegalArgumentException("Menu offset");
      }
   }

   static Component background(int var0) {
      return ((TextComponent)((TextComponent)((TextComponent)Component.empty().font(NamespacedKey.minecraft("default"))).append(space(-8)))
            .append(Component.text(Character.toString((char)var0), NamedTextColor.WHITE).font(FONT)))
         .append(space(-177));
   }

   static int width(String var0) {
      byte var1 = 0;

      for (char var5 : var0.toCharArray()) {
         var1 += var5 == ' '
            ? 4
            : ("il!.,:;'|".indexOf(var5) >= 0 ? 2 : (var5 == 'I' ? 4 : ("[]t".indexOf(var5) >= 0 ? 4 : ("fk".indexOf(var5) >= 0 ? 5 : 6))));
      }

      return Math.max(0, var1 - 1);
   }

   static int componentWidth(Component var0, boolean var1) {
      boolean var2 = var0.decoration(TextDecoration.BOLD) == State.TRUE || var0.decoration(TextDecoration.BOLD) == State.NOT_SET && var1;
      int var3 = 0;
      if (var0 instanceof TextComponent var4 && !var4.content().isEmpty()) {
         var3 = width(var4.content()) + 1;
         if (var2) {
            var3 += (int)var4.content().chars().filter(var0x -> var0x != 32).count();
         }
      }

      for (Component var5 : var0.children()) {
         var3 += componentWidth(var5, var2);
      }

      return var3;
   }

   static Component label(Component var0) {
      return ((TextComponent)Component.empty().append(space(80 - Math.max(0, componentWidth(var0, false) - 1) / 2)))
         .append(var0.font(NamespacedKey.minecraft("default")));
   }

   static Component centered(Player var0, String var1) {
      Component var2 = Pets608.text("&8" + var1).font(NamespacedKey.minecraft("default"));
      return active(var0) ? background(61472).append(space(88 - width(var1) / 2)).append(var2) : Component.text("      ").append(var2);
   }

   static Component main(Player var0) throws Exception {
      Component var1 = CrateAnnounce556.gradient("CRATES", 12058820, 15744496).font(NamespacedKey.minecraft("default"));
      return active(var0) ? background(61440).append(space(71)).append(var1) : Component.text("                  ").append(var1);
   }

   static Component preview(Player var0, String var1, int var2, boolean var3, int var4, int var5) throws Exception {
      Component var6 = CratePreview567.gradient("GEWINN ÜBERSICHT", 16247182, 15254822).decorate(TextDecoration.BOLD).font(NamespacedKey.minecraft("default"));
      if (!active(var0)) {
         return Component.text("        ").append(var6);
      }

      int var7 = var3 ? 61448 + Math.max(0, Math.min(5, var4 * 5 / Math.max(1, var5))) : 61488;
      return RaritySurface578.overlay(background(var7), var0, var1, var2).append(space(37)).append(var6);
   }

   static void confirm(Object var0, Object var1) {
      if (active(var0)) {
         pending.put(((Player)var0).getUniqueId(), System.nanoTime() + TimeUnit.SECONDS.toNanos(1L));
      }
   }

   static void stripLeading(JsonElement var0, boolean[] var1) {
      if (var0 != null && !var0.isJsonPrimitive() && !var0.isJsonNull() && var1[0]) {
         if (!var0.isJsonArray()) {
            JsonObject var5 = var0.getAsJsonObject();
            if (var5.has("text") && var5.get("text").isJsonPrimitive()) {
               String var6 = var5.get("text").getAsString();
               String var4 = var6.stripLeading();
               var5.addProperty("text", var4);
               if (!var4.isEmpty()) {
                  var1[0] = false;
               }
            }

            if (var5.has("extra")) {
               stripLeading(var5.get("extra"), var1);
            }
         } else {
            for (JsonElement var3 : var0.getAsJsonArray()) {
               stripLeading(var3, var1);
            }
         }
      }
   }

   static String plain(JsonElement var0) {
      if (var0 == null || var0.isJsonNull()) {
         return "";
      }

      if (var0.isJsonPrimitive()) {
         return var0.getAsString();
      }

      if (!var0.isJsonArray()) {
         JsonObject var4 = var0.getAsJsonObject();
         return (var4.has("text") ? var4.get("text").getAsString() : "") + (var4.has("extra") ? plain(var4.get("extra")) : "");
      }

      String var1 = "";

      for (JsonElement var3 : var0.getAsJsonArray()) {
         var1 = var1 + plain(var3);
      }

      return var1;
   }

   static JsonObject fontText(String var0) {
      JsonObject var1 = new JsonObject();
      var1.addProperty("text", var0);
      var1.addProperty("font", "tpod:menus");
      var1.addProperty("color", "white");
      return var1;
   }

   static String confirmation(String var0) {
      JsonElement var1 = JsonParser.parseString(var0);
      stripLeading(var1, new boolean[]{true});
      String var2 = plain(var1);
      JsonArray var3 = new JsonArray();
      var3.add(
         fontText(
            Character.toString('\ue1f8') + "\uf020" + Character.toString('\ue14f') + Character.toString((char)(57856 + Math.max(6, 88 - width(var2) / 2)))
         )
      );
      var3.add(var1);
      JsonObject var4 = new JsonObject();
      var4.addProperty("text", "");
      var4.add("extra", var3);
      return var4.toString();
   }

   static boolean customSurface(String var0) {
      String var1 = plain(JsonParser.parseString(var0)).trim();
      return var1.chars().anyMatch(var0x -> var0x == 61472 || var0x >= 61536 && var0x <= 61553)
         || var1.equals("Items wirklich löschen?")
         || var1.contains("HAUSTIER");
   }

   static void install(Plugin var0) {
      if (listener == null && Bukkit.getPluginManager().getPlugin("ProtocolLib") != null) {
         listener = new PacketAdapter(var0, ListenerPriority.HIGHEST, Server.OPEN_WINDOW) {
            public void onPacketSending(PacketEvent var1) {
               Long var2 = MenuSkin557.pending.remove(var1.getPlayer().getUniqueId());
               if (MenuSkin557.active(var1.getPlayer())) {
                  try {
                     PacketContainer var3 = var1.getPacket();
                     WrappedChatComponent var4 = (WrappedChatComponent)var3.getChatComponents().readSafely(0);
                     if (var4 == null) {
                        return;
                     }

                     if (MenuSkin557.customSurface(var4.getJson())) {
                        return;
                     }

                     boolean var5 = var2 != null && var2 >= System.nanoTime();
                     boolean var6 = var1.getPlayer().getOpenInventory().getTopInventory().getSize() == 5
                        && MenuSkin557.plain(JsonParser.parseString(var4.getJson())).contains("?");
                     if (!var5 && !var6) {
                        return;
                     }

                     PacketContainer var7 = var3.shallowClone();
                     var7.getChatComponents().write(0, WrappedChatComponent.fromJson(MenuSkin557.confirmation(var4.getJson())));
                     var1.setPacket(var7);
                  } catch (Exception var8) {
                     this.plugin.getLogger().warning("Bestätigungsmenü konnte nicht gestaltet werden: " + var8.getMessage());
                  }
               }
            }
         };
         ProtocolLibrary.getProtocolManager().addPacketListener(listener);
      }
   }

   static void close() {
      if (listener != null) {
         ProtocolLibrary.getProtocolManager().removePacketListener(listener);
      }

      listener = null;
      pending.clear();
   }
}
