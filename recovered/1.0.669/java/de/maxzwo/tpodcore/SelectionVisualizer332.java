package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.Map.Entry;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.Particle.DustOptions;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

final class SelectionVisualizer332 implements Runnable {
   private static final DustOptions RED = new DustOptions(Color.fromRGB(255, 25, 10), 0.85F);
   private static final DustOptions GREEN = new DustOptions(Color.fromRGB(35, 255, 35), 1.2F);
   private static final double STEP = 0.38;
   private final Plugin plugin;
   private final Map<UUID, SelectionVisualizer332.Visual> visuals = new HashMap<>();
   private BukkitTask task;
   private boolean worldEditAvailable = true;

   SelectionVisualizer332(Plugin var1) {
      this.plugin = var1;
   }

   void start() {
      this.task = Bukkit.getScheduler().runTaskTimer(this.plugin, this, 30L, 5L);
   }

   void stop() {
      if (this.task != null) {
         this.task.cancel();
         this.task = null;
      }

      for (SelectionVisualizer332.Visual var2 : this.visuals.values()) {
         var2.remove();
      }

      this.visuals.clear();
   }

   @Override
   public void run() {
      if (this.worldEditAvailable) {
         HashSet var1 = new HashSet();

         for (Player var3 : Bukkit.getOnlinePlayers()) {
            var1.add(var3.getUniqueId());

            try {
               SelectionVisualizer332.Bounds var4 = this.selection(var3);
               if (var4 == null) {
                  this.remove(var3.getUniqueId());
               } else {
                  SelectionVisualizer332.Visual var5 = this.visuals.get(var3.getUniqueId());
                  if (var5 == null || !var5.bounds.equals(var4)) {
                     this.remove(var3.getUniqueId());
                     var5 = new SelectionVisualizer332.Visual(var4);
                     this.visuals.put(var3.getUniqueId(), var5);
                     var5.createLabels(var3);
                  }

                  this.draw(var3, var4);
               }
            } catch (ClassNotFoundException var6) {
               this.worldEditAvailable = false;
               this.clearAll();
               return;
            } catch (Throwable var7) {
               this.remove(var3.getUniqueId());
            }
         }

         Iterator var8 = this.visuals.entrySet().iterator();

         while (var8.hasNext()) {
            Entry var9 = (Entry)var8.next();
            if (!var1.contains(var9.getKey())) {
               ((SelectionVisualizer332.Visual)var9.getValue()).remove();
               var8.remove();
            }
         }
      }
   }

   private void clearAll() {
      for (SelectionVisualizer332.Visual var2 : this.visuals.values()) {
         var2.remove();
      }

      this.visuals.clear();
   }

   private void remove(UUID var1) {
      SelectionVisualizer332.Visual var2 = this.visuals.remove(var1);
      if (var2 != null) {
         var2.remove();
      }
   }

   private SelectionVisualizer332.Bounds selection(Player var1) throws Exception {
      Class var2 = Class.forName("com.sk89q.worldedit.WorldEdit");
      Object var3 = GuiSkin490.invoke(var2.getMethod("getInstance"), null, new Object[0]);
      Object var4 = GuiSkin490.invoke(var2.getMethod("getSessionManager"), var3, new Object[0]);
      Class var5 = Class.forName("com.sk89q.worldedit.bukkit.BukkitAdapter");
      Object var6 = invokeStaticAssignable(var5, "adapt", var1);
      Object var7 = invokeStaticAssignable(var5, "adapt", var1.getWorld());
      if (var6 != null && var7 != null) {
         Object var8 = invokeAssignable(var4, "get", var6);
         if (var8 == null) {
            return null;
         }

         Object var9;
         try {
            var9 = invokeAssignable(var8, "getSelection", var7);
         } catch (Throwable var18) {
            return null;
         }

         if (var9 == null) {
            return null;
         } else {
            Object var10 = invokeNoArg(var9, "getMinimumPoint");
            Object var11 = invokeNoArg(var9, "getMaximumPoint");
            if (var10 != null && var11 != null) {
               int var12 = coord(var10, "getBlockX", "x", "getX");
               int var13 = coord(var10, "getBlockY", "y", "getY");
               int var14 = coord(var10, "getBlockZ", "z", "getZ");
               int var15 = coord(var11, "getBlockX", "x", "getX");
               int var16 = coord(var11, "getBlockY", "y", "getY");
               int var17 = coord(var11, "getBlockZ", "z", "getZ");
               return new SelectionVisualizer332.Bounds(var1.getWorld(), var12, var13, var14, var15, var16, var17);
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   private static Object invokeNoArg(Object var0, String var1) throws Exception {
      Method var2 = var0.getClass().getMethod(var1);
      var2.setAccessible(true);
      return GuiSkin490.invoke(var2, var0, new Object[0]);
   }

   private static Object invokeStaticAssignable(Class<?> var0, String var1, Object var2) throws Exception {
      for (Method var6 : var0.getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == 1 && var6.getParameterTypes()[0].isAssignableFrom(var2.getClass())) {
            var6.setAccessible(true);
            return GuiSkin490.invoke(var6, null, new Object[]{var2});
         }
      }

      return null;
   }

   private static Object invokeAssignable(Object var0, String var1, Object var2) throws Exception {
      for (Method var6 : var0.getClass().getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == 1 && var6.getParameterTypes()[0].isAssignableFrom(var2.getClass())) {
            var6.setAccessible(true);
            return GuiSkin490.invoke(var6, var0, new Object[]{var2});
         }
      }

      return null;
   }

   private static int coord(Object var0, String... var1) throws Exception {
      for (String var5 : var1) {
         try {
            Method var6 = var0.getClass().getMethod(var5);
            if (GuiSkin490.invoke(var6, var0, new Object[0]) instanceof Number var8) {
               return var8.intValue();
            }
         } catch (NoSuchMethodException var9) {
         }
      }

      throw new NoSuchMethodException("WorldEdit vector coordinate method missing");
   }

   private void draw(Player var1, SelectionVisualizer332.Bounds var2) {
      if (var1.getWorld() == var2.world) {
         double var3 = var2.minX;
         double var5 = var2.maxX + 1.0;
         double var7 = var2.minZ;
         double var9 = var2.maxZ + 1.0;
         if (var2.height() == 1) {
            double var11 = var2.maxY + 1.035;
            this.line(var1, var3, var11, var7, var5, var11, var7, RED);
            this.line(var1, var5, var11, var7, var5, var11, var9, RED);
            this.line(var1, var5, var11, var9, var3, var11, var9, RED);
            this.line(var1, var3, var11, var9, var3, var11, var7, RED);
         } else {
            double var18 = var2.minY;
            double var13 = var2.maxY + 1.0;
            this.line(var1, var3, var18, var7, var5, var18, var7, RED);
            this.line(var1, var5, var18, var7, var5, var18, var9, RED);
            this.line(var1, var5, var18, var9, var3, var18, var9, RED);
            this.line(var1, var3, var18, var9, var3, var18, var7, RED);
            this.line(var1, var3, var13, var7, var5, var13, var7, RED);
            this.line(var1, var5, var13, var7, var5, var13, var9, RED);
            this.line(var1, var5, var13, var9, var3, var13, var9, RED);
            this.line(var1, var3, var13, var9, var3, var13, var7, RED);
            this.line(var1, var3, var18, var7, var3, var13, var7, RED);
            this.line(var1, var5, var18, var7, var5, var13, var7, RED);
            this.line(var1, var5, var18, var9, var5, var13, var9, RED);
            this.line(var1, var3, var18, var9, var3, var13, var9, RED);
         }

         double var19 = (var2.minX + var2.maxX + 1.0) / 2.0;
         double var20 = (var2.minY + var2.maxY + 1.0) / 2.0;
         double var15 = (var2.minZ + var2.maxZ + 1.0) / 2.0;
         if (var2.height() == 1) {
            var20 = var2.maxY + 0.08;
         }

         Location var17 = new Location(var2.world, var19, var20, var15);
         var1.spawnParticle(Particle.DUST, var17, 5, 0.13, 0.13, 0.13, 0.0, GREEN);
      }
   }

   private void line(Player var1, double var2, double var4, double var6, double var8, double var10, double var12, DustOptions var14) {
      double var15 = var8 - var2;
      double var17 = var10 - var4;
      double var19 = var12 - var6;
      double var21 = Math.sqrt(var15 * var15 + var17 * var17 + var19 * var19);
      int var23 = Math.min(Math.max(1, (int)Math.ceil(var21 / 0.38)), 512);

      for (int var24 = 0; var24 <= var23; var24++) {
         double var25 = (double)var24 / var23;
         Location var27 = new Location(var1.getWorld(), var2 + var15 * var25, var4 + var17 * var25, var6 + var19 * var25);
         var1.spawnParticle(Particle.DUST, var27, 1, 0.0, 0.0, 0.0, 0.0, var14);
      }
   }

   private static final class Bounds {
      final World world;
      final int minX;
      final int minY;
      final int minZ;
      final int maxX;
      final int maxY;
      final int maxZ;

      Bounds(World var1, int var2, int var3, int var4, int var5, int var6, int var7) {
         this.world = var1;
         this.minX = var2;
         this.minY = var3;
         this.minZ = var4;
         this.maxX = var5;
         this.maxY = var6;
         this.maxZ = var7;
      }

      int width() {
         return this.maxX - this.minX + 1;
      }

      int height() {
         return this.maxY - this.minY + 1;
      }

      int length() {
         return this.maxZ - this.minZ + 1;
      }

      @Override
      public boolean equals(Object var1) {
         return !(var1 instanceof SelectionVisualizer332.Bounds var2)
            ? false
            : this.world == var2.world
               && this.minX == var2.minX
               && this.minY == var2.minY
               && this.minZ == var2.minZ
               && this.maxX == var2.maxX
               && this.maxY == var2.maxY
               && this.maxZ == var2.maxZ;
      }

      @Override
      public int hashCode() {
         return Objects.hash(System.identityHashCode(this.world), this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
      }
   }

   private final class Visual {
      final SelectionVisualizer332.Bounds bounds;
      final List<Entity> labels = new ArrayList<>();

      Visual(SelectionVisualizer332.Bounds nullx) {
         this.bounds = nullx;
      }

      void createLabels(Player var1) {
         double var2 = this.bounds.minX;
         double var4 = this.bounds.maxX + 1.0;
         double var6 = this.bounds.minZ;
         double var8 = this.bounds.maxZ + 1.0;
         double var10 = this.bounds.maxY + 1.0;
         double var12 = (this.bounds.minY + this.bounds.maxY + 1.0) / 2.0;
         if (this.bounds.height() == 1) {
            var12 = var10 + 0.17;
         }

         this.labels
            .add(
               this.label(var1, new Location(this.bounds.world, (var2 + var4) / 2.0, var10 + 0.38, var6 - 0.55), "§x§F§F§0§0§0§0Breite: " + this.bounds.width())
            );
         this.labels
            .add(
               this.label(var1, new Location(this.bounds.world, var2 - 0.55, var10 + 0.38, (var6 + var8) / 2.0), "§x§F§F§0§0§0§0Länge: " + this.bounds.length())
            );
         this.labels.add(this.label(var1, new Location(this.bounds.world, var4 + 0.55, var12, var8), "§x§F§F§0§0§0§0Höhe: " + this.bounds.height()));
      }

      Entity label(Player var1, Location var2, String var3) {
         TextDisplay var4 = (TextDisplay)this.bounds.world.spawn(var2, TextDisplay.class, var1x -> {
            var1x.setText(var3);
            var1x.setBillboard(Billboard.CENTER);
            var1x.setSeeThrough(true);
            var1x.setShadowed(true);
            var1x.setDefaultBackground(false);
            UiPolish628.transparent(var1x);
            var1x.setLineWidth(200);
            var1x.setViewRange(0.75F);
         });

         for (Player var6 : Bukkit.getOnlinePlayers()) {
            if (var6.getUniqueId().equals(var1.getUniqueId())) {
               var6.showEntity(SelectionVisualizer332.this.plugin, var4);
            } else {
               var6.hideEntity(SelectionVisualizer332.this.plugin, var4);
            }
         }

         return var4;
      }

      void remove() {
         for (Entity var2 : this.labels) {
            try {
               var2.remove();
            } catch (Throwable var4) {
            }
         }

         this.labels.clear();
      }
   }
}
