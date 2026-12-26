package de.maxzwo.tpodcore;

import java.time.LocalDate;
import java.util.Locale;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

public final class VoteExpansion552 extends PlaceholderExpansion {
   public String getIdentifier() {
      return "VotingPlugin";
   }

   public String getAuthor() {
      return "maxzwo";
   }

   public String getVersion() {
      return "1.0.552";
   }

   public boolean persist() {
      return true;
   }

   public String onRequest(OfflinePlayer var1, String var2) {
      if (var1 != null && Vote552.store != null) {
         try {
            String var3 = var2.toLowerCase(Locale.ROOT);

            return switch (var3) {
               case "points", "votepoints" -> Vote552.store.points(var1.getUniqueId()) + "";
               case "alltimetotal", "total_alltime", "total" -> Vote552.store.total(var1.getUniqueId(), "all") + "";
               case "dailytotal", "total_daily" -> Vote552.store.total(var1.getUniqueId(), "day") + "";
               case "weeklytotal", "total_weekly" -> Vote552.store.total(var1.getUniqueId(), "week") + "";
               case "monthtotal", "total_monthly", "monthlytotal" -> Vote552.store.total(var1.getUniqueId(), "month") + "";
               case "streak", "dayvotestreak" -> Vote552.store.streak(var1.getUniqueId(), LocalDate.now(Vote552.ZONE), false) + "";
               default -> null;
            };
         } catch (Exception var6) {
            Vote552.log(var6);
            return "0";
         }
      } else {
         return "0";
      }
   }
}
