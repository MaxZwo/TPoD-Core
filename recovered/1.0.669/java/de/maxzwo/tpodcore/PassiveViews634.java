package de.maxzwo.tpodcore;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.potion.PotionType;

final class PassiveViews634 {
   static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder().character('&').hexColors().build();
   static JsonObject definitions;

   static JsonObject definition(String var0) {
      if (definitions == null) {
         try (InputStream var1 = Pets608.plugin.getResource("pets608.json")) {
            definitions = JsonParser.parseReader(new InputStreamReader(var1, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("effects");
         } catch (Exception var6) {
            throw new IllegalStateException("Passive definitions", var6);
         }
      }

      return definitions.getAsJsonObject(var0);
   }

   static Component text(String var0) {
      return LEGACY.deserialize("&f" + var0).decoration(TextDecoration.ITALIC, false);
   }

   static List<String> lore(Player var0, Pets608.Effect var1) {
      JsonObject var2 = definition(var1.id());
      ArrayList var3 = new ArrayList<>(var1.description());
      int var4 = PetPassives608.level(var0.getUniqueId(), var1.id());
      if (var2.has("values")) {
         var3.add("");
         var3.add(" &8► &7Effekt Werte:");
         JsonArray var5 = var2.getAsJsonArray("values");

         for (int var6 = 0; var6 < var5.size(); var6++) {
            boolean var7 = var4 > 0 && Math.min(var4, var5.size()) == var6 + 1;
            String var8 = var5.get(var6).getAsString();
            var3.add("  " + (var7 ? "&a► &#46AB30" : "&8• &7") + "Level " + Pets608.roman(var6 + 1) + "&7: " + (var8.startsWith("&") ? "" : "&b") + var8);
         }
      }

      var3.add(var2.has("values") ? " " : "");
      var3.add(" &8[&e⭐&8] &7Haustiere, die diese");
      var3.add("      &7Passive besitzen:");
      ArrayList var9 = new ArrayList();
      if (var2.has("providers")) {
         for (JsonElement var12 : var2.getAsJsonArray("providers")) {
            Pets608.Pet var14 = Pets608.pets.get(var12.getAsString());
            if (var14 != null) {
               var9.add(var14.name());
            }
         }
      } else {
         for (Pets608.Pet var13 : Pets608.pets.values()) {
            if (var13.effects().contains(var1.id())) {
               var9.add(var13.name());
            }
         }
      }

      var3.add("    &8» " + String.join("&f, ", var9));
      if (!var1.dependency().isEmpty()) {
         var3.add(" ");
         var3.add(" &8► &6Noch nicht aktiv:");
         var3.add("   &7" + var1.dependency() + " folgt später.");
      } else if (var4 > 0 && PetPassives608.TOGGLES.contains(var1.id())) {
         var3.add(" ");
         var3.add(" &8► &7Klicke hier, um diese Fähigkeit");
         var3.add("   &7zu " + (PetPassives608.toggled(var0.getUniqueId(), var1.id()) ? "&cdeaktivieren" : "&aaktivieren") + "&7!");
      }

      return var3;
   }

   static ItemStack item(Player var0, Pets608.Effect var1) {
      JsonObject var2 = definition(var1.id());
      List var3 = lore(var0, var1);
      ItemStack var4 = new ItemStack(Material.valueOf(var1.material()));
      if (var1.id().endsWith("_luck")) {
         try {
            var4 = Crates555.crateItem(var0, var1.id().substring(0, var1.id().length() - 5), var1.name(), List.of());
         } catch (Exception var7) {
         }
      }

      if (var2.has("head")) {
         var4 = new ItemStack(Material.PLAYER_HEAD);
         SkullMeta var5 = (SkullMeta)var4.getItemMeta();
         PlayerProfile var6 = Bukkit.createProfile(UUID.nameUUIDFromBytes(var2.get("head").getAsString().getBytes(StandardCharsets.UTF_8)));
         var6.setProperty(new ProfileProperty("textures", var2.get("head").getAsString()));
         var5.setPlayerProfile(var6);
         var4.setItemMeta(var5);
      }

      ItemMeta var8 = var4.getItemMeta();
      if (var8 instanceof PotionMeta var9 && var2.has("potion")) {
         var9.setBasePotionType(PotionType.valueOf(var2.get("potion").getAsString().toUpperCase(Locale.ROOT)));
      }

      var8.displayName(text(var1.name()));
      var8.lore(var3.stream().map(PassiveViews634::text).toList());
      var8.setEnchantmentGlintOverride(false);
      var8.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ADDITIONAL_TOOLTIP});
      var4.setItemMeta(var8);
      return var4;
   }
}
