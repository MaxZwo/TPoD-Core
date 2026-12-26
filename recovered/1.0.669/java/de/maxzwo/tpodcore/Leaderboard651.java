package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import org.bukkit.Bukkit;

final class Leaderboard651 {
   static volatile Object manager;
   static volatile Object query;
   static final Map<UUID, Boolean> checked = new ConcurrentHashMap<>();
   static final Set<String> TEAM = Set.of(
      "op",
      "inhaber",
      "owner",
      "admin",
      "administrator",
      "developer",
      "dev",
      "moderator",
      "moderatorplus",
      "mod",
      "modplus",
      "supporter",
      "supporterplus",
      "support",
      "jrsupporter",
      "jrsup",
      "jrsupport",
      "juniorsupporter",
      "builder"
   );

   static boolean team(String var0) {
      return var0 != null && TEAM.contains(var0.toLowerCase(Locale.ROOT).replaceAll("[ ._-]", "").replace("+", "plus"));
   }

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      for (Method var6 : var0.getClass().getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length) {
            try {
               var6.trySetAccessible();
               return var6.invoke(var0, var2);
            } catch (IllegalArgumentException var8) {
            }
         }
      }

      throw new NoSuchMethodException(var1);
   }

   static void install() {
      manager = null;
      query = null;
      checked.clear();

      try {
         Class var0 = Class.forName("net.luckperms.api.LuckPerms");
         Object var1 = Bukkit.getServicesManager().load(var0);
         if (var1 != null) {
            manager = call(var1, "getUserManager");
            query = Class.forName("net.luckperms.api.query.QueryOptions").getMethod("nonContextual").invoke(null);
         }
      } catch (ClassNotFoundException var2) {
      } catch (Exception var3) {
         CommandUpdate627.plugin.getLogger().warning("Bestenliste: LuckPerms konnte nicht gelesen werden: " + var3.getClass().getSimpleName());
      }
   }

   static boolean userTeam(Object var0) throws Exception {
      if (team(String.valueOf(call(var0, "getPrimaryGroup")))) {
         return true;
      }

      for (Object var2 : (Collection)call(var0, "getInheritedGroups", query)) {
         if (team(String.valueOf(call(var2, "getName")))) {
            return true;
         }
      }

      return false;
   }

   static boolean cachedTeam(UUID var0) {
      Object var1 = manager;
      if (var1 != null) {
         try {
            Object var2 = call(var1, "getUser", var0);
            if (var2 != null) {
               boolean var3 = userTeam(var2) || team(RankResolver314.resolve(Bukkit.getOfflinePlayer(var0)));
               checked.put(var0, var3);
               return var3;
            }
         } catch (Exception var4) {
            if (CommandUpdate627.plugin != null) {
               CommandUpdate627.plugin.getLogger().warning("Bestenliste: geladener Rang konnte nicht geprüft werden: " + var4.getClass().getSimpleName());
            }
         }
      }

      return checked.getOrDefault(var0, false) || team(RankResolver314.resolve(Bukkit.getOfflinePlayer(var0)));
   }

   static boolean offlineTeam(UUID var0) throws Exception {
      Object var1 = manager;
      if (var1 == null) {
         return false;
      }

      Object var2 = call(var1, "getUser", var0);
      if (var2 == null) {
         var2 = ((CompletableFuture)call(var1, "loadUser", var0)).get(20L, TimeUnit.SECONDS);
      }

      if (var2 == null) {
         throw new IllegalStateException("Spielerdaten fehlen für " + var0);
      }

      boolean var3 = userTeam(var2);
      checked.put(var0, var3);
      return var3;
   }

   static List<CommandUpdate627.Row> filter(List<CommandUpdate627.Row> var0, int var1) throws Exception {
      ArrayList var2 = new ArrayList();

      for (CommandUpdate627.Row var4 : var0) {
         if (!offlineTeam(var4.id())) {
            var2.add(var4);
            if (var2.size() == var1) {
               break;
            }
         }
      }

      return List.copyOf(var2);
   }
}
