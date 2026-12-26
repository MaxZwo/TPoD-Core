package de.zwoyczyk.rtpsystem.service;

import de.maxzwo.tpodcore.Shutdown574;
import de.zwoyczyk.rtpsystem.RtpSystemPlugin;
import java.io.File;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldBorder;

public final class ExplorationService {
   private final RtpSystemPlugin plugin;
   private final Map<String, Double> percentages = new ConcurrentHashMap<>();

   public ExplorationService(RtpSystemPlugin var1) {
      this.plugin = var1;
   }

   public void start() {
      this.refreshAll();
      long var1 = this.plugin.getConfig().getLong("exploration.refresh-seconds", 30L);
      long var3 = Math.max(20L, var1 * 20L);
      Bukkit.getScheduler().runTaskTimer(this.plugin, this::refreshAll, var3, var3);
   }

   public double getPercentage(String var1) {
      return this.percentages.getOrDefault(var1, 0.0);
   }

   private void refreshAll() {
      ArrayList var1 = new ArrayList();
      int var2 = this.plugin.getConfig().getInt("farmworld.size-blocks", 40000);

      for (World var4 : Bukkit.getWorlds()) {
         double var5 = var2;
         double var7 = 0.0;
         double var9 = 0.0;

         try {
            WorldBorder var11 = var4.getWorldBorder();
            if (var11 != null) {
               double var12 = var11.getSize();
               if (Double.isFinite(var12) && var12 > 0.0 && var12 < 5.0E7) {
                  var5 = Math.min(var5, var12);
               }

               Location var14 = var11.getCenter();
               if (var14 != null) {
                  var7 = var14.getX();
                  var9 = var14.getZ();
               }
            }
         } catch (Throwable var15) {
         }

         var1.add(new ExplorationService.WorldSnapshot(var4.getName(), var4.getWorldFolder(), var5, var7, var9));
      }

      Bukkit.getScheduler().runTaskAsynchronously(this.plugin, () -> {
         for (ExplorationService.WorldSnapshot var3 : var1) {
            this.percentages.put(var3.name, this.calculate(var3));
         }
      });
   }

   private double calculate(ExplorationService.WorldSnapshot var1) {
      if (Shutdown574.stopping) {
         return 0.0;
      }

      File var2 = new File(var1.folder, "region");
      if (var2.exists() && var2.isDirectory()) {
         File[] var3 = var2.listFiles((var0, var1x) -> var1x.endsWith(".mca"));
         if (var3 == null) {
            return 0.0;
         }

         double var4 = var1.size / 2.0;
         double var6 = var1.centerX - var4;
         double var8 = var1.centerX + var4;
         double var10 = var1.centerZ - var4;
         double var12 = var1.centerZ + var4;
         long var14 = (long)Math.ceil((var6 - 8.0) / 16.0);
         long var16 = (long)Math.ceil((var8 - 8.0) / 16.0) - 1L;
         long var18 = (long)Math.ceil((var10 - 8.0) / 16.0);
         long var20 = (long)Math.ceil((var12 - 8.0) / 16.0) - 1L;
         long var22 = Math.max(1L, var16 - var14 + 1L);
         long var24 = Math.max(1L, var20 - var18 + 1L);

         long var26;
         try {
            var26 = Math.multiplyExact(var22, var24);
         } catch (ArithmeticException var34) {
            var26 = Long.MAX_VALUE;
         }

         long var28 = 0L;

         for (File var33 : var3) {
            var28 += this.countChunksInside(var33, var14, var16, var18, var20);
         }

         return Math.min(100.0, var28 * 100.0 / Math.max(1L, var26));
      } else {
         return 0.0;
      }
   }

   private long countChunksInside(File var1, long var2, long var4, long var6, long var8) {
      if (Shutdown574.stopping) {
         return 0L;
      }

      String var10 = var1.getName();
      if (var10.startsWith("r.") && var10.endsWith(".mca")) {
         String[] var11 = var10.substring(2, var10.length() - 4).split("\\.");
         if (var11.length != 2) {
            return 0L;
         }

         int var12;
         int var13;
         try {
            var12 = Integer.parseInt(var11[0]);
            var13 = Integer.parseInt(var11[1]);
         } catch (NumberFormatException var28) {
            return 0L;
         }

         long var14 = var12 * 32L;
         long var16 = var13 * 32L;
         if (var14 <= var4 && var14 + 31L >= var2 && var16 <= var8 && var16 + 31L >= var6) {
            long var18 = 0L;

            try (RandomAccessFile var20 = new RandomAccessFile(var1, "r")) {
               if (var20.length() >= 4096L) {
                  for (int var31 = 0; var31 < 1024; var31++) {
                     int var22 = var20.readInt();
                     if (var22 != 0) {
                        long var23 = var14 + (var31 & 31);
                        long var25 = var16 + (var31 >> 5);
                        if (var23 >= var2 && var23 <= var4 && var25 >= var6 && var25 <= var8) {
                           var18++;
                        }
                     }
                  }

                  return var18;
               } else {
                  return 0L;
               }
            } catch (Exception var30) {
               return var18;
            }
         } else {
            return 0L;
         }
      } else {
         return 0L;
      }
   }

   private static final class WorldSnapshot {
      final String name;
      final File folder;
      final double size;
      final double centerX;
      final double centerZ;

      WorldSnapshot(String var1, File var2, double var3, double var5, double var7) {
         this.name = var1;
         this.folder = var2;
         this.size = var3;
         this.centerX = var5;
         this.centerZ = var7;
      }
   }
}
