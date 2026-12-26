package de.maxzwo.tpodcore;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class GermanItems563 {
   static final Map<String, String> NAMES = load();

   static Map<String, String> load() {
      try (InputStream var0 = GermanItems563.class.getResourceAsStream("/tpod-de-items.json")) {
         JsonObject var1 = JsonParser.parseReader(new InputStreamReader(Objects.requireNonNull(var0), StandardCharsets.UTF_8)).getAsJsonObject();
         HashMap var2 = new HashMap();
         var1.entrySet().forEach(var1x -> var2.put((String)var1x.getKey(), ((JsonElement)var1x.getValue()).getAsString()));
         return Map.copyOf(var2);
      } catch (Exception var6) {
         throw new ExceptionInInitializerError(var6);
      }
   }

   public static String name(ItemStack var0) {
      ItemMeta var1 = var0.getItemMeta();
      return var1 != null && var1.displayName() != null
         ? LegacyComponentSerializer.legacyAmpersand().serialize(var1.displayName())
         : NAMES.getOrDefault(var0.getType().translationKey(), var0.getType().name());
   }

   public static ItemStack display(ItemStack var0) {
      ItemStack var1 = var0.clone();
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null && var2.displayName() == null) {
         var2.displayName(Component.text(name(var0)).decoration(TextDecoration.ITALIC, false));
         var1.setItemMeta(var2);
      }

      return var1;
   }
}
