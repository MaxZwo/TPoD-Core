package de.maxzwo.usershop;

import java.util.UUID;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.cacheddata.CachedMetaData;
import net.luckperms.api.model.user.User;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

public class LuckPermsHelper {
   public String getDisplayName(UUID uuid) {
      OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(uuid);
      String plainName = offlinePlayer.getName() == null ? "Unbekannt" : offlinePlayer.getName();

      try {
         LuckPerms api = LuckPermsProvider.get();
         User user = api.getUserManager().getUser(uuid);
         if (user == null) {
            return plainName;
         }

         CachedMetaData meta = user.getCachedData().getMetaData();
         String prefix = meta.getPrefix();
         return prefix != null && !prefix.isEmpty() ? prefix + plainName : plainName;
      } catch (IllegalStateException ignored) {
         return plainName;
      }
   }
}
