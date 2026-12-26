package de.maxzwo.tpodcore;

import java.time.LocalDate;
import java.util.Locale;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

public final class VoteExpansion551 extends PlaceholderExpansion {
   public String getIdentifier() {
      return "VotingPlugin";
   }

   public String getAuthor() {
      return "maxzwo";
   }

   public String getVersion() {
      return "1.0.551";
   }

   public boolean persist() {
      return true;
   }

   public String onRequest(OfflinePlayer var1, String var2) {
      if (var1 != null && Vote551.store != null) {
         try {
            String var3 = var2.toLowerCase(Locale.ROOT);

            return switch (var3) {
               case "points", "votepoints" -> Vote551.store.points(var1.getUniqueId()) + "";
               case "alltimetotal", "total_alltime", "total" -> Vote551.store.total(var1.getUniqueId(), "all") + "";
               case "dailytotal", "total_daily" -> Vote551.store.total(var1.getUniqueId(), "day") + "";
               case "weeklytotal", "total_weekly" -> Vote551.store.total(var1.getUniqueId(), "week") + "";
               case "monthtotal", "total_monthly", "monthlytotal" -> Vote551.store.total(var1.getUniqueId(), "month") + "";
               case "streak", "dayvotestreak" -> Vote551.store.streak(var1.getUniqueId(), LocalDate.now(Vote551.ZONE), false) + "";
               default -> null;
            };
         } catch (Exception var6) {
            Vote551.log(var6);
            return "0";
         }
      } else {
         return "0";
      }
   }
}
