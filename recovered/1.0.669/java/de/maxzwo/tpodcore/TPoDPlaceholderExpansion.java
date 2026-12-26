package de.maxzwo.tpodcore;

import java.util.Locale;
import java.util.UUID;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public final class TPoDPlaceholderExpansion extends PlaceholderExpansion {
   private final TPoDCore plugin;

   public TPoDPlaceholderExpansion(TPoDCore var1) {
      this.plugin = var1;
   }

   public String getIdentifier() {
      return "tpodcore";
   }

   public String getAuthor() {
      return "maxzwo";
   }

   public String getVersion() {
      return this.plugin.getDescription().getVersion();
   }

   public boolean persist() {
      return true;
   }

   public boolean canRegister() {
      return true;
   }

   public String onPlaceholderRequest(Player var1, String var2) {
      if ("modify".equalsIgnoreCase(var2)) {
         return ModifyStatus413.value(var1);
      } else if (var1 == null) {
         return "0";
      } else {
         String var3 = var2 == null ? "" : var2.toLowerCase(Locale.ROOT);
         if (var3.equals("rankcolor")) {
            return this.plugin.tabRankColor(var1);
         } else {
            return !var3.equals("colored_name") && !var3.equals("ranked_name")
               ? this.value(var1.getUniqueId(), var1.getName(), var3)
               : this.plugin.tabColoredName(var1);
         }
      }
   }

   public String onRequest(OfflinePlayer var1, String var2) {
      if (var1 == null) {
         return "0";
      } else if (var1 instanceof Player var4) {
         return this.onPlaceholderRequest(var4, var2);
      } else {
         String var3 = var2 == null ? "" : var2.toLowerCase(Locale.ROOT);
         if (var3.equals("rankcolor")) {
            return "§f";
         } else if (!var3.equals("colored_name") && !var3.equals("ranked_name")) {
            return this.value(var1.getUniqueId(), var1.getName(), var3);
         } else {
            return var1.getName() == null ? "" : var1.getName();
         }
      }
   }

   private String value(UUID var1, String var2, String var3) {
      String var10000 = Pvp543.value(var1, var3);
      if (var10000 != null) {
         return var10000;
      }

      return Settings503.moneyValue(switch (var3) {
         case "muenzen" -> CurrencyPlaceholder516.format(this.plugin.economy(), var1, var2, "muenzen", true);
         case "muenzen_number", "muenzen_zahl" -> CurrencyPlaceholder516.format(this.plugin.economy(), var1, var2, "muenzen", false);
         case "tp_taler", "tp-taler", "tptaler" -> CurrencyPlaceholder516.format(this.plugin.economy(), var1, var2, "tp-taler", false);
         case "moebeltokens", "moebel_tokens", "moebel-tokens" -> CurrencyPlaceholder516.format(this.plugin.economy(), var1, var2, "moebeltokens", false);
         default -> null;
      }, var1, var3);
   }
}
