package de.maxzwo.tpodcore;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.Map.Entry;

public final class Pulse537 {
   static final Map<String, Pulse537.Active> active = new HashMap<>();
   static final Properties journal = new Properties();
   static Object owner;
   static Path file;
   static boolean installed;

   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   static String key(Object var0) throws Exception {
      return c(c(var0, "getWorld"), "getUID") + ":" + c(var0, "getX") + ":" + c(var0, "getY") + ":" + c(var0, "getZ");
   }

   static Object attached(Object var0) throws Exception {
      Object var1 = c(var0, "getBlock");
      Object var2 = c(var1, "getBlockData");
      String var3 = c(var1, "getType").toString();
      Object var4;
      if (var3.endsWith("_WALL_SIGN") || var3.endsWith("_WALL_HANGING_SIGN")) {
         var4 = c(c(var2, "getFacing"), "getOppositeFace");
      } else if (var3.endsWith("_HANGING_SIGN")) {
         var4 = Enum.valueOf(Class.forName("org.bukkit.block.BlockFace"), "UP");
      } else {
         if (!var3.endsWith("_SIGN")) {
            return null;
         }

         var4 = Enum.valueOf(Class.forName("org.bukkit.block.BlockFace"), "DOWN");
      }

      return c(var1, "getRelative", var4);
   }

   public static boolean valid(Object var0) {
      try {
         Object var1 = attached(var0);
         if (var1 == null || !Boolean.TRUE.equals(c(c(var1, "getType"), "isSolid"))) {
            return false;
         } else {
            return Class.forName("org.bukkit.block.TileState").isInstance(c(var1, "getState"))
               ? false
               : !c(var1, "getType").toString().equals("REDSTONE_BLOCK") || active.containsKey(key(var1));
         }
      } catch (Exception var2) {
         PlayerSystems479.error(var2);
         return false;
      }
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static void save() throws Exception {
      if (file != null) {
         Files.createDirectories(file.getParent());
         Path var0 = file.resolveSibling("signal-pulses.tmp");
         Throwable var1 = null;
         Object var2 = null;

         try {
            OutputStream var3 = Files.newOutputStream(var0);

            try {
               journal.store(var3, "TPoD temporary signal blocks");
            } finally {
               if (var3 != null) {
                  var3.close();
               }
            }
         } catch (Throwable var12) {
            if (var1 == null) {
               var1 = var12;
            } else if (var1 != var12) {
               var1.addSuppressed(var12);
            }

            throw var1;
         }

         try {
            Files.move(var0, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException var10) {
            Files.move(var0, file, StandardCopyOption.REPLACE_EXISTING);
         }
      }
   }

   public static boolean pulse(Object var0) {
      try {
         if (!valid(var0)) {
            return false;
         }

         Object var1 = attached(var0);
         String var2 = key(var1);
         Pulse537.Active var3 = active.get(var2);
         String var4 = var3 == null ? c(c(var1, "getBlockData"), "getAsString").toString() : var3.data;
         UUID var5 = UUID.randomUUID();
         if (var3 == null) {
            journal.setProperty(var2, var4);
            save();
         }

         active.put(var2, new Pulse537.Active(var1, var4, var5));

         try {
            SignalMask541.begin(var1, var4);
            Enum var6 = Enum.valueOf((Class<Enum>)Class.forName("org.bukkit.Material"), "REDSTONE_BLOCK");
            c(var1, "setType", var6, true);
            c(Settings503.stat("org.bukkit.Bukkit", "getScheduler"), "runTaskLater", owner, (Runnable)() -> restore(var2, var5), 30L);
            return true;
         } catch (Exception var7) {
            restore(var2, var5);
            throw var7;
         }
      } catch (Exception var8) {
         PlayerSystems479.error(var8);
         return false;
      }
   }

   static void restore(String var0, UUID var1) {
      Pulse537.Active var2 = active.get(var0);
      if (var2 != null && (var1 == null || var1.equals(var2.token))) {
         try {
            SignalMask541.end(var2.block);
            if (c(var2.block, "getType").toString().equals("REDSTONE_BLOCK")) {
               c(var2.block, "setBlockData", Settings503.stat("org.bukkit.Bukkit", "createBlockData", var2.data), true);
            }

            active.remove(var0);
            journal.remove(var0);
            save();
         } catch (Exception var4) {
            PlayerSystems479.error(var4);
         }
      }
   }

   static void recover() {
      for (String var0 : new ArrayList<>(journal.stringPropertyNames())) {
         try {
            if (!active.containsKey(var0)) {
               String[] var2 = var0.split(":");
               if (var2.length == 4) {
                  Object var3 = Settings503.stat("org.bukkit.Bukkit", "getWorld", UUID.fromString(var2[0]));
                  if (var3 != null) {
                     Object var4 = c(var3, "getBlockAt", Integer.parseInt(var2[1]), Integer.parseInt(var2[2]), Integer.parseInt(var2[3]));
                     if (c(var4, "getType").toString().equals("REDSTONE_BLOCK")) {
                        c(var4, "setBlockData", Settings503.stat("org.bukkit.Bukkit", "createBlockData", journal.getProperty(var0)), true);
                     }

                     journal.remove(var0);
                  }
               }
            }
         } catch (Exception var6) {
            PlayerSystems479.error(var6);
         }
      }

      try {
         save();
      } catch (Exception var5) {
         PlayerSystems479.error(var5);
      }
   }

   static boolean guarded(Object var0) {
      try {
         return active.containsKey(key(var0));
      } catch (Exception var1) {
         return false;
      }
   }

   public static void shutdown() {
      for (String var0 : new ArrayList<>(active.keySet())) {
         restore(var0, null);
      }

      SignalMask541.stop();
      Pvp543.close();
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void install(Object var0) throws Exception {
      if (!installed) {
         SignalMask541.install(var0);
         owner = var0;
         file = ((File)c(var0, "getDataFolder")).toPath().resolve("signal-pulses.properties");
         if (Files.exists(file)) {
            Throwable var1 = null;
            Object var2 = null;

            try {
               InputStream var3 = Files.newInputStream(file);

               try {
                  journal.load(var3);
               } finally {
                  if (var3 != null) {
                     var3.close();
                  }
               }
            } catch (Throwable var9) {
               if (var1 == null) {
                  var1 = var9;
               } else if (var1 != var9) {
                  var1.addSuppressed(var9);
               }

               throw var1;
            }
         }

         recover();
         PlayerSystems479.event("org.bukkit.event.block.BlockBreakEvent", var0x -> {
            try {
               if (guarded(c(var0x, "getBlock"))) {
                  c(var0x, "setCancelled", true);
               }
            } catch (Exception var2x) {
               PlayerSystems479.error(var2x);
            }
         });

         for (String var10 : List.of("org.bukkit.event.block.BlockPistonExtendEvent", "org.bukkit.event.block.BlockPistonRetractEvent")) {
            PlayerSystems479.event(var10, var0x -> {
               try {
                  for (Object var1x : (Collection)c(var0x, "getBlocks")) {
                     if (guarded(var1x)) {
                        c(var0x, "setCancelled", true);
                        break;
                     }
                  }
               } catch (Exception var3x) {
                  PlayerSystems479.error(var3x);
               }
            });
         }

         for (String var11 : List.of("org.bukkit.event.entity.EntityExplodeEvent", "org.bukkit.event.block.BlockExplodeEvent")) {
            PlayerSystems479.event(var11, var0x -> {
               try {
                  ((Collection)c(var0x, "blockList")).removeIf(Pulse537::guarded);
               } catch (Exception var2x) {
                  PlayerSystems479.error(var2x);
               }
            });
         }

         PlayerSystems479.event("org.bukkit.event.world.WorldUnloadEvent", var0x -> {
            try {
               Object var1x = c(var0x, "getWorld");

               for (Entry var2x : new ArrayList<>(active.entrySet())) {
                  if (c(((Pulse537.Active)var2x.getValue()).block, "getWorld").equals(var1x)) {
                     restore((String)var2x.getKey(), null);
                  }
               }
            } catch (Exception var4) {
               PlayerSystems479.error(var4);
            }
         });
         PlayerSystems479.event("org.bukkit.event.world.WorldLoadEvent", var0x -> recover());
         installed = true;
      }
   }

   record Active(Object block, String data, UUID token) {
   }
}
