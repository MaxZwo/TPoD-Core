package de.maxzwo.tpodcore;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

final class DiscordAccess642 {
   static final Set<String> TEAM = Set.of("jrsupporter", "supporter", "supporterplus", "moderator", "moderatorplus", "developer", "admin", "inhaber");

   static DiscordAccess642.Bits override(long var0, long var2, long var4, long var6) {
      if ((var4 & var6) != 0L) {
         throw new IllegalArgumentException("Widersprüchliche Kanalrechte");
      } else {
         return new DiscordAccess642.Bits((var0 | var4) & ~var6, (var2 | var6) & ~var4);
      }
   }

   static Set<String> teamRoles(Map<String, String> var0) {
      HashSet var1 = new HashSet();

      for (String var3 : TEAM) {
         String var4 = (String)var0.get(var3);
         if (var4 != null && !var4.isBlank()) {
            var1.add(var4);
         }
      }

      return Set.copyOf(var1);
   }

   static Set<String> extraSupport(String var0, Map<String, String> var1, Collection<String> var2) {
      if (!TEAM.contains(var0)) {
         return Set.of();
      }

      HashSet var3 = new HashSet(var2);
      var3.removeAll(var1.values());
      return Set.copyOf(var3);
   }

   record Bits(long allow, long deny) {
   }
}
