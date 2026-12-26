package de.zwoyczyk.rtpsystem.placeholder;

import de.zwoyczyk.rtpsystem.RtpSystemPlugin;
import de.zwoyczyk.rtpsystem.util.ResetUtil;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RtpPlaceholderExpansion extends PlaceholderExpansion {
   private final RtpSystemPlugin plugin;

   public RtpPlaceholderExpansion(RtpSystemPlugin plugin) {
      this.plugin = plugin;
   }

   @NotNull
   public String getIdentifier() {
      return "rtpsystem";
   }

   @NotNull
   public String getAuthor() {
      return "Zwoyczyk";
   }

   @NotNull
   public String getVersion() {
      return this.plugin.getPluginMeta().getVersion();
   }

   public boolean persist() {
      return true;
   }

   public boolean canRegister() {
      return true;
   }

   @Nullable
   public String onRequest(OfflinePlayer player, @NotNull String params) {
      if (params.equalsIgnoreCase("reset") || params.equalsIgnoreCase("reset_time")) {
         return this.getResetTime();
      } else if (params.equalsIgnoreCase("players") || params.equalsIgnoreCase("farmwelt_players")) {
         return this.getFarmworldPlayersText();
      } else if (params.equalsIgnoreCase("tab_players") || params.equalsIgnoreCase("tab_farmwelt")) {
         return String.valueOf(this.getFarmworldPlayerCount());
      } else if (params.equalsIgnoreCase("tab_builder_welt")) {
         return String.valueOf(this.countWorlds("Builder_Welt"));
      } else if (params.equalsIgnoreCase("tab_cbbig")) {
         return String.valueOf(this.countWorlds("CBBIG"));
      } else if (params.equalsIgnoreCase("tab_cbsmall")) {
         return String.valueOf(this.countWorlds("CBSMALL"));
      } else if (params.equalsIgnoreCase("tab_lobby") || params.equalsIgnoreCase("tab_ikea")) {
         return String.valueOf(this.countWorlds("Lobby", "lobby", "Ikea", "ikea"));
      } else if (params.equalsIgnoreCase("tab_pvp")) {
         return String.valueOf(this.countWorlds("PVP", "pvp"));
      } else if (params.equalsIgnoreCase("tab_world")) {
         return String.valueOf(this.countWorlds("world", "world_nether", "world_the_end"));
      } else if (params.equalsIgnoreCase("tab_world_overworld")) {
         return String.valueOf(this.countWorlds("world"));
      } else if (params.equalsIgnoreCase("tab_world_nether")) {
         return String.valueOf(this.countWorlds("world_nether"));
      } else {
         return params.equalsIgnoreCase("tab_world_end") ? String.valueOf(this.countWorlds("world_the_end")) : null;
      }
   }

   private String getResetTime() {
      LocalDateTime now = LocalDateTime.now();
      LocalDateTime reset = ResetUtil.getNextReset(this.plugin);
      Duration duration = Duration.between(now, reset);
      long totalSeconds = Math.max(0L, duration.getSeconds());
      long totalMinutes = totalSeconds / 60L;
      long days = totalMinutes / 1440L;
      long remainingMinutes = totalMinutes % 1440L;
      long hours = remainingMinutes / 60L;
      long minutes = remainingMinutes % 60L;
      if (totalMinutes >= 1440L) {
         String dayText = days == 1L ? " Tag" : " Tage";
         String hourText = hours == 1L ? " Stunde" : " Stunden";
         return days + dayText + " & " + hours + hourText;
      } else {
         String hourText = hours == 1L ? " Stunde" : " Stunden";
         String minuteText = minutes == 1L ? " Minute" : " Minuten";
         return hours + hourText + " & " + minutes + minuteText;
      }
   }

   private String getFarmworldPlayersText() {
      int amount = this.getFarmworldPlayerCount();
      return amount == 1 ? "1 Spieler" : amount + " Spieler";
   }

   private int getFarmworldPlayerCount() {
      Set<UUID> players = new HashSet<>();

      for (String path : new String[]{"worlds.overworld", "worlds.nether", "worlds.end"}) {
         for (Map<?, ?> map : this.plugin.getConfig().getMapList(path)) {
            Object worldObject = map.get("world");
            if (worldObject != null) {
               World world = Bukkit.getWorld(String.valueOf(worldObject));
               if (world != null) {
                  world.getPlayers().forEach(onlinePlayer -> players.add(onlinePlayer.getUniqueId()));
               }
            }
         }
      }

      return players.size();
   }

   private int countWorlds(String... worldNames) {
      Set<UUID> players = new HashSet<>();

      for (String worldName : worldNames) {
         World world = Bukkit.getWorld(worldName);
         if (world != null) {
            world.getPlayers().forEach(onlinePlayer -> players.add(onlinePlayer.getUniqueId()));
         }
      }

      return players.size();
   }
}
