package de.maxzwo.tpodcore;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.PacketType.Play.Server;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import com.comphenix.protocol.wrappers.WrappedDataWatcher.Registry;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.util.RayTraceResult;

final class FurnitureLook612 {
   static final Map<UUID, UUID> selected = new HashMap<>();
   static final Map<UUID, TextDisplay> cards = new HashMap<>();
   static final Map<String, Map<String, Integer>> advances = new HashMap<>();

   static void start() {
      Bukkit.getScheduler().runTaskTimer(Furniture611.plugin, FurnitureLook612::tick, 4L, 4L);
   }

   static void flag(Player var0, Furniture611.Placed var1, boolean var2) {
      if (var1 != null) {
         List var3 = Furniture611.visuals.get(var1.id);
         if (var3 != null) {
            for (Entity var5 : var3) {
               if (var5 instanceof ItemDisplay) {
                  try {
                     PacketContainer var6 = ProtocolLibrary.getProtocolManager().createPacket(Server.ENTITY_METADATA);
                     var6.getIntegers().write(0, var5.getEntityId());
                     var6.getDataValueCollectionModifier().write(0, List.of(new WrappedDataValue(0, Registry.get(Byte.class), (byte)(var2 ? 64 : 0))));
                     ProtocolLibrary.getProtocolManager().sendServerPacket(var0, var6);
                  } catch (Exception var7) {
                     Furniture611.plugin.getLogger().fine("Möbelmarkierung: " + var7.getClass().getSimpleName());
                  }
               }
            }
         }
      }
   }

   static Component hudLine(String var0, String var1) {
      return SpecialRewards576.text(var0).font(NamespacedKey.fromString("tpod:" + var1));
   }

   static void loadWidths() {
      if (advances.isEmpty()) {
         try (InputStream var0 = Furniture611.plugin.getResource("hud-widths619.json")) {
            JsonObject var1 = JsonParser.parseReader(new InputStreamReader(var0, StandardCharsets.UTF_8)).getAsJsonObject();

            for (Entry var3 : var1.entrySet()) {
               HashMap var4 = new HashMap();

               for (Entry var6 : ((JsonElement)var3.getValue()).getAsJsonObject().entrySet()) {
                  var4.put((String)var6.getKey(), ((JsonElement)var6.getValue()).getAsInt());
               }

               advances.put((String)var3.getKey(), var4);
            }
         } catch (Exception var9) {
            Furniture611.plugin.getLogger().warning("Möbelanzeige: Textbreiten konnten nicht geladen werden.");
         }
      }
   }

   static int width(String var0, String var1) {
      loadWidths();
      String var2 = PlainTextComponentSerializer.plainText().serialize(SpecialRewards576.text(var0));
      Map var3 = advances.getOrDefault(var1, Map.of());
      return var2.codePoints().map(var1x -> var3.getOrDefault(new String(Character.toChars(var1x)), 6)).sum();
   }

   static int panelWidth(Furniture611.Def var0) {
      String var1 = Furniture611.price(var0) < 0 ? "Preis noch nicht festgelegt" : Furniture611.price(var0) + " Möbel Tokens";
      return Math.max(
         40,
         Math.min(
            400,
            Math.max(
                  width(Furniture611.label(var0), "furniture_hud_name"),
                  Math.max(width("Preis: " + var1, "furniture_hud_price"), width("(klicke zum Kaufen)", "furniture_hud_hint"))
               )
               + 12
         )
      );
   }

   static Component card(Furniture611.Def var0) {
      String var1 = Furniture611.price(var0) < 0 ? "Preis noch nicht festgelegt" : Furniture611.price(var0) + " Möbel Tokens";
      int var2 = panelWidth(var0);
      Component var3 = MenuSkin557.space(240)
         .append(Component.text(String.valueOf((char)(57600 + var2)), NamedTextColor.WHITE).font(NamespacedKey.fromString("tpod:furniture_hud_dynamic")))
         .append(MenuSkin557.space(-var2 - 1));
      String[] var4 = new String[]{Furniture611.label(var0), "&7Preis: &#5645BC" + var1, "&7(klicke zum Kaufen)"};
      String[] var5 = new String[]{"furniture_hud_name", "furniture_hud_price", "furniture_hud_hint"};

      for (int var6 = 0; var6 < var4.length; var6++) {
         var3 = var3.append(MenuSkin557.space(6)).append(hudLine(var4[var6], var5[var6])).append(MenuSkin557.space(-6 - width(var4[var6], var5[var6])));
      }

      return var3;
   }

   static void tick() {
      HashSet var0 = new HashSet();

      for (Player var2 : Bukkit.getOnlinePlayers()) {
         UUID var3 = var2.getUniqueId();
         var0.add(var3);
         Location var4 = var2.getEyeLocation();
         RayTraceResult var5 = var2.getWorld()
            .rayTraceEntities(
               var4,
               var4.getDirection(),
               8.0,
               0.05,
               var0x -> var0x instanceof Interaction && Furniture611.find(var0x) != null && Furniture611.find(var0x).exhibition
            );
         Furniture611.Placed var6 = var5 == null ? null : Furniture611.find(var5.getHitEntity());
         if (var6 != null) {
            RayTraceResult var7 = var2.getWorld().rayTraceBlocks(var4, var4.getDirection(), 8.0, FluidCollisionMode.NEVER, true);
            if (var7 != null && var7.getHitPosition().distanceSquared(var4.toVector()) < var5.getHitPosition().distanceSquared(var4.toVector())) {
               var6 = null;
            }
         }

         UUID var8 = selected.get(var3);
         if (var6 == null || !var6.id.equals(var8)) {
            flag(var2, Furniture611.placed.get(var8), false);
            selected.remove(var3);
            if (var8 != null) {
               var2.sendActionBar(Component.empty());
            }
         }

         if (var6 != null) {
            selected.put(var3, var6.id);
            flag(var2, var6, true);
            var2.sendActionBar(card(Furniture611.catalog.get(var6.type)));
         }
      }

      selected.keySet().removeIf(var1 -> !var0.contains(var1));
   }

   static void close() {
      for (UUID var1 : selected.keySet()) {
         Player var2 = Bukkit.getPlayer(var1);
         if (var2 != null) {
            var2.sendActionBar(Component.empty());
         }
      }

      for (TextDisplay var4 : cards.values()) {
         var4.remove();
      }

      cards.clear();
      selected.clear();
   }
}
