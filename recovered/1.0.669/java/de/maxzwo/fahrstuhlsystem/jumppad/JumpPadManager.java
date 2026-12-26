package de.maxzwo.fahrstuhlsystem.jumppad;

import de.maxzwo.tpodcore.JumpPads571;
import de.maxzwo.tpodcore.TPoDCore334;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public class JumpPadManager {
   private final TPoDCore334 plugin;

   public JumpPadManager(TPoDCore334 var1) {
      this.plugin = var1;
   }

   public boolean isJumpPad(Location var1) {
      return JumpPads571.isPad(var1);
   }

   public void createJumpPad(Location var1) {
      if (var1 != null && var1.getWorld() != null && !this.isJumpPad(var1)) {
         int var2 = this.getNextId();
         String var3 = "fahrstuhl-system.jumppads.locations." + var2;
         this.plugin.getConfig().set(var3 + ".world", var1.getWorld().getName());
         this.plugin.getConfig().set(var3 + ".x", var1.getBlockX());
         this.plugin.getConfig().set(var3 + ".y", var1.getBlockY());
         this.plugin.getConfig().set(var3 + ".z", var1.getBlockZ());
         this.plugin.saveConfig();
      }
   }

   public List<Location> getJumpPads() {
      ArrayList var1 = new ArrayList();

      for (int var2 = 1; var2 <= 10000; var2++) {
         String var3 = "fahrstuhl-system.jumppads.locations." + var2;
         String var4 = this.plugin.getConfig().getString(var3 + ".world");
         if (var4 != null && !var4.isEmpty()) {
            World var5 = Bukkit.getWorld(var4);
            if (var5 != null) {
               int var6 = this.plugin.getConfig().getInt(var3 + ".x", 0);
               int var7 = this.plugin.getConfig().getInt(var3 + ".y", 0);
               int var8 = this.plugin.getConfig().getInt(var3 + ".z", 0);
               var1.add(new Location(var5, var6, var7, var8, 0.0F, 0.0F));
            }
         }
      }

      return var1;
   }

   private int getNextId() {
      for (int var1 = 1; var1 <= 10000; var1++) {
         String var2 = this.plugin.getConfig().getString("fahrstuhl-system.jumppads.locations." + var1 + ".world");
         if (var2 == null || var2.isEmpty()) {
            return var1;
         }
      }

      return 10001;
   }

   private boolean sameBlock(Location var1, Location var2) {
      return var1.getWorld() != null
         && var2.getWorld() != null
         && var1.getWorld().getName().equals(var2.getWorld().getName())
         && var1.getBlockX() == var2.getBlockX()
         && var1.getBlockY() == var2.getBlockY()
         && var1.getBlockZ() == var2.getBlockZ();
   }
}
