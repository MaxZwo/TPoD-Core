package de.zwoyczyk.rtpsystem.service;

import de.zwoyczyk.rtpsystem.RtpSystemPlugin;
import java.io.File;
import java.io.IOException;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;

public final class DataStore {
   private final RtpSystemPlugin plugin;
   private final File file;
   private final YamlConfiguration data;

   public DataStore(RtpSystemPlugin plugin) {
      this.plugin = plugin;
      this.file = new File(plugin.getDataFolder(), "data.yml");
      this.data = YamlConfiguration.loadConfiguration(this.file);
   }

   public long getCooldown(UUID uuid, String worldName) {
      return this.data.getLong("players." + uuid + ".free-cooldowns." + worldName, 0L);
   }

   public void setCooldown(UUID uuid, String worldName, long timestamp) {
      this.data.set("players." + uuid + ".free-cooldowns." + worldName, timestamp);
      this.save();
   }

   public void setLastLocation(UUID uuid, Location location) {
      if (location.getWorld() != null) {
         String worldName = location.getWorld().getName();
         String path = "players." + uuid + ".last." + worldName;
         this.data.set(path + ".world", worldName);
         this.data.set(path + ".x", location.getX());
         this.data.set(path + ".y", location.getY());
         this.data.set(path + ".z", location.getZ());
         this.data.set(path + ".yaw", location.getYaw());
         this.data.set(path + ".pitch", location.getPitch());
         this.save();
      }
   }

   public Location getLastLocation(UUID uuid, String worldName) {
      String path = "players." + uuid + ".last." + worldName;
      if (!this.data.contains(path + ".world")) {
         return null;
      }

      World world = Bukkit.getWorld(this.data.getString(path + ".world", worldName));
      return world == null
         ? null
         : new Location(
            world,
            this.data.getDouble(path + ".x"),
            this.data.getDouble(path + ".y"),
            this.data.getDouble(path + ".z"),
            (float)this.data.getDouble(path + ".yaw"),
            (float)this.data.getDouble(path + ".pitch")
         );
   }

   public void save() {
      try {
         this.data.save(this.file);
      } catch (IOException exception) {
         this.plugin.getLogger().severe("data.yml konnte nicht gespeichert werden: " + exception.getMessage());
      }
   }
}
