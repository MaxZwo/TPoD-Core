package de.maxzwo.tpodcore;

import java.net.URI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.entity.Player;

public final class CrateLinks558 {
   static String url(String var0) {
      String var1 = Crates555.plugin
         .getConfig()
         .getString("features.links." + (var0.equals("wiki") ? "website" : "shop"), var0.equals("wiki") ? "https://www.TPoD.net" : "https://shop.TPoD.net");
      String var2 = Crates555.settings.getString("links." + var0, "").strip();
      return var2.isEmpty() ? var1 : var2;
   }

   static void show(Player var0, String var1) throws Exception {
      String var2 = url(var1);
      URI var3 = URI.create(var2);
      if (!CrateLinks558.Set558.valid(var3)) {
         throw new IllegalArgumentException("Der Link ist noch nicht gültig eingerichtet.");
      }

      String var4 = var2.replaceFirst("^https?://", "");
      boolean var5 = var1.equals("wiki");
      Component var6 = Crates555.text("\n&8[&b&lⓘ&8] &b" + (var5 ? "Mehr zum Thema &eCrates&b?" : "Crates im &eOnlineshop&b") + "\n  &8► ");
      var6 = var6.append(
            Crates555.text("&e" + var4)
               .hoverEvent(HoverEvent.showText(Crates555.text("&bKlicke, um " + (var5 ? "die Wiki" : "den Onlineshop") + " zu öffnen.")))
               .clickEvent(ClickEvent.openUrl(var2))
         )
         .append(Component.newline());
      var0.closeInventory();
      var0.sendMessage(var6);
      var0.playSound(var0.getLocation(), "ui.button.click", 0.35F, 0.8F);
   }

   static void wiki(Player var0) throws Exception {
      show(var0, "wiki");
   }

   static void shop(Player var0) throws Exception {
      show(var0, "shop");
   }

   static final class Set558 {
      static boolean valid(URI var0) {
         return var0.getHost() != null && (var0.getScheme().equalsIgnoreCase("https") || var0.getScheme().equalsIgnoreCase("http"));
      }
   }
}
