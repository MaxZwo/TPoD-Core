package de.maxzwo.fahrstuhlsystem.elevator;

import de.maxzwo.fahrstuhlsystem.util.LocationUtil;
import de.maxzwo.tpodcore.TPoDCore334;
import java.io.BufferedWriter;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.Map.Entry;
import org.bukkit.Location;
import org.bukkit.Material;

public class ElevatorManager {
   private final TPoDCore334 plugin;
   private final Map<String, String> links = new LinkedHashMap<>();
   private final Map<UUID, PendingCreate> pendingCreates = new HashMap<>();
   private final Map<UUID, Long> cooldowns = new HashMap<>();
   private File file;

   public ElevatorManager(TPoDCore334 var1) {
      this.plugin = var1;
   }

   public void load() {
      this.links.clear();

      try {
         File var1 = this.plugin.getDataFolder();
         if (!var1.exists()) {
            var1.mkdirs();
         }

         this.file = new File(var1, "elevators.yml");
         if (!this.file.exists()) {
            this.file.createNewFile();
         }

         boolean var2 = false;

         for (String var4 : Files.readAllLines(this.file.toPath(), StandardCharsets.UTF_8)) {
            String var5 = var4.trim();
            if (!var5.isEmpty() && !var5.startsWith("#")) {
               if (var5.equals("elevators:")) {
                  var2 = true;
               } else if (var2) {
                  int var6 = var5.indexOf(58);
                  if (var6 > 0) {
                     String var7 = unquote(var5.substring(0, var6).trim());
                     String var8 = unquote(var5.substring(var6 + 1).trim());
                     if (!var7.isEmpty() && !var8.isEmpty()) {
                        this.links.put(var7, var8);
                     }
                  }
               }
            }
         }
      } catch (Exception var9) {
         this.plugin.getLogger().warning("Fahrstuhl-System: elevators.yml konnte nicht geladen werden: " + var9.getMessage());
      }
   }

   private static String unquote(String var0) {
      return var0.length() < 2 || (!var0.startsWith("\"") || !var0.endsWith("\"")) && (!var0.startsWith("'") || !var0.endsWith("'"))
         ? var0
         : var0.substring(1, var0.length() - 1);
   }

   public void save() {
      if (this.file == null) {
         this.file = new File(this.plugin.getDataFolder(), "elevators.yml");
      }

      try {
         File var1 = this.file.getParentFile();
         if (var1 != null && !var1.exists()) {
            var1.mkdirs();
         }

         try (BufferedWriter var2 = Files.newBufferedWriter(this.file.toPath(), StandardCharsets.UTF_8)) {
            var2.write("elevators:");
            var2.newLine();

            for (Entry var4 : this.links.entrySet()) {
               var2.write("  " + (String)var4.getKey() + ": " + (String)var4.getValue());
               var2.newLine();
            }
         }
      } catch (Exception var7) {
         this.plugin.getLogger().warning("Fahrstuhl-System: elevators.yml konnte nicht gespeichert werden: " + var7.getMessage());
      }
   }

   public void setPendingCreate(UUID var1, PendingCreate var2) {
      this.pendingCreates.put(var1, var2);
   }

   public PendingCreate getPendingCreate(UUID var1) {
      return this.pendingCreates.get(var1);
   }

   public void removePendingCreate(UUID var1) {
      this.pendingCreates.remove(var1);
   }

   public boolean exists(Location var1, Location var2) {
      Location var3 = this.getTarget(var1);
      return var3 != null ? Objects.equals(LocationUtil.toKey(var3), LocationUtil.toKey(var2)) : false;
   }

   public void createElevator(Location var1, Location var2) {
      String var3 = LocationUtil.toKey(var1);
      String var4 = LocationUtil.toKey(var2);
      this.links.put(var3, var4);
      this.links.put(var4, var3);
      this.save();
   }

   public Location getTarget(Location var1) {
      String var2 = LocationUtil.toKey(var1);
      String var3 = this.links.get(var2);
      if (var3 == null) {
         return null;
      }

      Location var4 = LocationUtil.fromKey(var3);
      if (var1.getBlock().getType() == Material.HEAVY_WEIGHTED_PRESSURE_PLATE && var4.getBlock().getType() == Material.HEAVY_WEIGHTED_PRESSURE_PLATE) {
         return var4;
      }

      this.links.remove(var2);
      this.links.remove(var3);
      this.save();
      return null;
   }

   public boolean isOnCooldown(UUID var1) {
      long var2 = (long)(this.plugin.getConfig().getDouble("fahrstuhl-system.settings.cooldown-seconds", 0.75) * 1000.0);
      long var4 = this.cooldowns.getOrDefault(var1, 0L);
      return System.currentTimeMillis() - var4 < var2;
   }

   public void updateCooldown(UUID var1) {
      this.cooldowns.put(var1, System.currentTimeMillis());
   }

   public void removeElevatorAt(Location var1) {
      String var2 = LocationUtil.toKey(var1);
      String var3 = this.links.remove(var2);
      if (var3 != null) {
         this.links.remove(var3);
         this.save();
      }
   }
}
