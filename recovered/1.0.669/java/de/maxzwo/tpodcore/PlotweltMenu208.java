package de.maxzwo.tpodcore;

import de.maxzwo.befehleregeln.util.HeadUtil;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class PlotweltMenu208 implements Listener, CommandExecutor {
   private static final String INFO_HEAD = "eyJ0ZXh0dHVyZXMiOnsic0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9iYWRjMDQ4YTdjZTc4ZjdkYWQ3MmEwN2RhMjdkODVjMDkxNjg4MWU1NTIyZWVlZDFlM2RhZjIxN2EzOGMxYSJ9fX0=";
   private static final String PLOT_HEAD = "eyJ0ZXh0dHVyZXMiOnsic0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dHVyZS9jZjdjZGVlZmM2ZDM3ZmVjYWI2NzZjNTg0YmY2MjA4MzJhYWFjODUzNzVlOWZjYmZmMjczNzI0OTJkNjlmIn19fQ==";
   private static final String HERE_BIG_HEAD = "eyJ0ZXh0dHVyZXMiOnsic0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2RmZWIzOWQ3MWVmOGU2YTQyNjQ2NTkzMzkzYTU3NTNjZTI2YTFiZWUyN2EwY2E4YTMyY2I2MzdiMWZmYWUifX19";
   private static final String HERE_SMALL_HEAD = "eyJ0ZXh0dHVyZXMiOnsic0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzk5ZTkzODE4MWQ4Yzk2YjRmNThmNjMzMmQzZGQyMzNlYzVmYjg1MWI1YTg0MDQzOGVhY2RiYjYxOWEzZjVmIn19fQ==";
   private static final String TITLE = "        §8Wähle eine Plotwelt...";
   private static final long WORLD_SWITCH_COOLDOWN_MS = 3000L;
   private static final String WORLD_SWITCH_COOLDOWN_MESSAGE = "§cDu musst kurz warten, bevor du erneut die Welt wechseln kannst!";
   private static final Map<String, Long> lastWorldSwitch = new ConcurrentHashMap<>();
   private static JavaPlugin plugin;
   private static PlotweltMenu208 instance;

   private PlotweltMenu208() {
   }

   public static void start(Object var0) {
      try {
         if (!(var0 instanceof JavaPlugin var1)) {
            throw new IllegalArgumentException("Plugin ist kein JavaPlugin");
         }

         plugin = var1;
         instance = new PlotweltMenu208();
         if (plugin.getCommand("plotwelt") != null) {
            plugin.getCommand("plotwelt").setExecutor(instance);
         }

         Bukkit.getPluginManager().registerEvents(instance, plugin);
         patchPlotPortals();
         log("[209] Plotwelt-Menü mit reinem Multiverse-mvtp aktiv.");
      } catch (Throwable var2) {
         log("[209] Start fehlgeschlagen: " + root(var2));
      }
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var1 instanceof Player var5) {
         try {
            openMenu(var5);
         } catch (Throwable var7) {
            String var9 = FriendChat482.string(var1, "§cDas Plotwelt-Menü konnte nicht geöffnet werden.");
            String var8 = "§cDas Plotwelt-Menü konnte nicht geöffnet werden.";
            var1.sendMessage(var9);
            log("[209] openMenu: " + root(var7));
         }

         return true;
      } else {
         String var10003 = FriendChat482.string(var1, "§cDieser Befehl kann nur als Spieler benutzt werden.");
         String var10002 = "§cDieser Befehl kann nur als Spieler benutzt werden.";
         var1.sendMessage(var10003);
         return true;
      }
   }

   private boolean ours(InventoryView var1) {
      if (var1 == null) {
         return false;
      }

      try {
         String var2 = var1.getTitle();
         if (var2 != null && var2.contains("Wähle eine Plotwelt...")) {
            return true;
         }
      } catch (Throwable var3) {
      }

      try {
         Inventory var5 = var1.getTopInventory();
         return var5 != null && var5.getHolder() instanceof PlotweltMenu208.PlotHolder;
      } catch (Throwable var4) {
         return false;
      }
   }

   private void hardCancel(Object var1, InventoryView var2) {
      if (this.ours(var2)) {
         try {
            GuiSkin490.invoke(var1.getClass().getMethod("setCancelled", boolean.class), var1, new Object[]{true});
         } catch (Throwable var6) {
         }

         try {
            Class var3 = Class.forName("org.bukkit.event.Event$Result");
            Enum var4 = Enum.valueOf(var3.asSubclass(Enum.class), "DENY");
            GuiSkin490.invoke(var1.getClass().getMethod("setResult", var3), var1, new Object[]{var4});
         } catch (Throwable var5) {
         }
      }
   }

   @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
   public void onClickLowest(InventoryClickEvent var1) {
      this.hardCancel(var1, var1.getView());
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
   public void onClickHighest(InventoryClickEvent var1) {
      if (this.ours(var1.getView())) {
         this.hardCancel(var1, var1.getView());
         Object var2 = null;

         try {
            var2 = GuiSkin490.invoke(var1.getClass().getMethod("getWhoClicked"), var1, new Object[0]);
         } catch (Throwable var5) {
         }

         if (var2 instanceof Player var3) {
            int var4 = var1.getRawSlot();
            if (var4 == 11) {
               teleportPlotWorld(var3, "CBSMALL");
            } else if (var4 == 29) {
               teleportPlotWorld(var3, "CBBIG");
            } else if (var4 == 12 || var4 == 13 || var4 == 14 || var4 == 30 || var4 == 31 || var4 == 32) {
               playUnavailableSound(var3);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = false)
   public void onClickMonitor(InventoryClickEvent var1) {
      this.hardCancel(var1, var1.getView());
   }

   @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
   public void onCreativeLowest(InventoryCreativeEvent var1) {
      this.hardCancel(var1, var1.getView());
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = false)
   public void onCreativeMonitor(InventoryCreativeEvent var1) {
      this.hardCancel(var1, var1.getView());
   }

   @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
   public void onDragLowest(InventoryDragEvent var1) {
      this.hardCancel(var1, var1.getView());
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = false)
   public void onDragMonitor(InventoryDragEvent var1) {
      this.hardCancel(var1, var1.getView());
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
   public void onCommandPreprocess(PlayerCommandPreprocessEvent var1) {
      try {
         String var2 = var1.getMessage();
         if (var2 == null) {
            return;
         }

         String var3 = var2.startsWith("/") ? var2.substring(1) : var2;
         String var4 = var3.trim().split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
         if (!var4.equals("spawn")) {
            return;
         }

         Player var5 = var1.getPlayer();
         if (cooldownActive(var5)) {
            var1.setCancelled(true);
            String var10003 = FriendChat482.string(var5, "§cDu musst kurz warten, bevor du erneut die Welt wechseln kannst!");
            String var10002 = "§cDu musst kurz warten, bevor du erneut die Welt wechseln kannst!";
            var5.sendMessage(var10003);
            return;
         }

         markWorldSwitch(var5);
      } catch (Throwable var6) {
      }
   }

   private static void playUnavailableSound(Player var0) {
      try {
         Object var1 = GuiSkin490.invoke(var0.getClass().getMethod("getLocation"), var0, new Object[0]);

         for (Method var5 : var0.getClass().getMethods()) {
            if (var5.getName().equals("playSound") && var5.getParameterCount() == 4) {
               Class[] var6 = var5.getParameterTypes();
               if (var6[1] == String.class && var6[2] == float.class && var6[3] == float.class && (var1 == null || var6[0].isInstance(var1))) {
                  GuiSkin490.invoke(var5, var0, new Object[]{var1, "entity.villager.no", 1.0F, 1.0F});
                  return;
               }
            }
         }
      } catch (Throwable var7) {
      }
   }

   private static void teleportPlotWorld(Player var0, String var1) {
      if (cooldownActive(var0)) {
         String var13 = FriendChat482.string(var0, "§cDu musst kurz warten, bevor du erneut die Welt wechseln kannst!");
         String var11 = "§cDu musst kurz warten, bevor du erneut die Welt wechseln kannst!";
         var0.sendMessage(var13);
      } else {
         closeInventory(var0);
         markWorldSwitch(var0);
         World var2;
         double var3;
         double var5;
         double var7;
         if (!"CBBIG".equalsIgnoreCase(var1)) {
            if (!"CBSMALL".equalsIgnoreCase(var1)) {
               String var10003 = FriendChat482.string(var0, "§cDie Plotwelt ist aktuell nicht erreichbar!");
               String var10002 = "§cDie Plotwelt ist aktuell nicht erreichbar!";
               var0.sendMessage(var10003);
               return;
            }

            var2 = Bukkit.getWorld("CBSMALL");
            var3 = 0.5;
            var5 = 66.0;
            var7 = 0.5;
         } else {
            var2 = Bukkit.getWorld("CBBIG");
            var3 = -42.5;
            var5 = 66.0;
            var7 = -43.5;
         }

         if (var2 == null) {
            String var12 = FriendChat482.string(var0, "§cDie Plotwelt ist aktuell nicht erreichbar!");
            String var10 = "§cDie Plotwelt ist aktuell nicht erreichbar!";
            var0.sendMessage(var12);
         } else {
            Location var9 = new Location(var2, var3, var5, var7, 0.0F, 0.0F);
            var0.teleport(var9);
            playSpawnTeleportSound(var0);
            sendPlotTitle(var0);
         }
      }
   }

   private static void finishAtMultiverseSpawn(Player var0, String var1, int var2) {
      runLater(var2 == 0 ? 6L : 5L, () -> {
         try {
            if (!var1.equalsIgnoreCase(playerWorldName(var0))) {
               if (var2 < 2) {
                  dispatchMultiverseTeleport(var0, var1);
                  finishAtMultiverseSpawn(var0, var1, var2 + 1);
               } else {
                  String var10003 = FriendChat482.string(var0, "§cDie Plotwelt ist aktuell nicht erreichbar!");
                  String var10002 = "§cDie Plotwelt ist aktuell nicht erreichbar!";
                  var0.sendMessage(var10003);
                  log("[209] Zielwelt " + var1 + " nach mvtp nicht erreicht.");
               }

               return;
            }

            boolean var3 = teleportToExactMultiverseSpawn(var0, var1);
            if (!var3) {
               dispatchMultiverseSpawn(var0);
            }

            runLater(3L, () -> teleportToExactMultiverseSpawn(var0, var1));
            runLater(10L, () -> teleportToExactMultiverseSpawn(var0, var1));
            runLater(2L, () -> {
               try {
                  playSpawnTeleportSound(var0);
                  sendPlotTitle(var0);
               } catch (Throwable var2xx) {
               }
            });
         } catch (Throwable var4) {
            log("[209] MV-Spawn nach " + var1 + ": " + root(var4));
         }
      });
   }

   private static boolean teleportToExactMultiverseSpawn(Player var0, String var1) {
      try {
         Object var2 = multiverseSpawn(var1);
         if (var2 == null) {
            log("[209] Kein Multiverse-Spawn fuer " + var1 + " gefunden.");
            return false;
         }

         Object var3 = GuiSkin490.invoke(Bukkit.class.getMethod("getWorld", String.class), null, new Object[]{var1});
         if (var3 != null) {
            try {
               Object var4 = GuiSkin490.invoke(var2.getClass().getMethod("getWorld"), var2, new Object[0]);
               if (var4 == null) {
                  for (Method var8 : var2.getClass().getMethods()) {
                     if (var8.getName().equals("setWorld") && var8.getParameterCount() == 1 && var8.getParameterTypes()[0].isInstance(var3)) {
                        GuiSkin490.invoke(var8, var2, new Object[]{var3});
                        break;
                     }
                  }
               }
            } catch (Throwable var12) {
            }
         }

         boolean var14 = invokeTeleport(var0, var2);
         if (var14) {
            try {
               double var15 = ((Number)GuiSkin490.invoke(var2.getClass().getMethod("getX"), var2, new Object[0])).doubleValue();
               double var16 = ((Number)GuiSkin490.invoke(var2.getClass().getMethod("getY"), var2, new Object[0])).doubleValue();
               double var9 = ((Number)GuiSkin490.invoke(var2.getClass().getMethod("getZ"), var2, new Object[0])).doubleValue();
               log("[209] Exakter MV-Spawn " + var1 + " -> " + var15 + ", " + var16 + ", " + var9);
            } catch (Throwable var11) {
            }
         }

         return var14;
      } catch (Throwable var13) {
         log("[209] Exakter MV-Spawn " + var1 + ": " + root(var13));
         return false;
      }
   }

   private static boolean dispatchMultiverseTeleportPlain(Player var0, String var1) {
      try {
         String var2 = String.valueOf(GuiSkin490.invoke(var0.getClass().getMethod("getName"), var0, new Object[0]));
         Object var3 = GuiSkin490.invoke(Bukkit.class.getMethod("getConsoleSender"), null, new Object[0]);
         Method var4 = Bukkit.class.getMethod("dispatchCommand", CommandSender.class, String.class);
         return !(GuiSkin490.invoke(var4, null, new Object[]{var3, "mvtp " + var2 + " " + var1}) instanceof Boolean var6 && !var6);
      } catch (Throwable var7) {
         log("[209] plain mvtp fuer " + var1 + ": " + root(var7));
         return false;
      }
   }

   private static boolean dispatchMultiverseTeleport(Player var0, String var1) {
      try {
         String var2 = String.valueOf(GuiSkin490.invoke(var0.getClass().getMethod("getName"), var0, new Object[0]));
         Object var3 = GuiSkin490.invoke(Bukkit.class.getMethod("getConsoleSender"), null, new Object[0]);
         Method var4 = Bukkit.class.getMethod("dispatchCommand", CommandSender.class, String.class);
         return !(GuiSkin490.invoke(var4, null, new Object[]{var3, "mvtp " + var2 + " w:" + var1 + " --unsafe"}) instanceof Boolean var6 && !var6);
      } catch (Throwable var7) {
         log("[209] mvtp fuer " + var1 + ": " + root(var7));
         return false;
      }
   }

   private static boolean dispatchMultiverseSpawn(Player var0) {
      try {
         String var1 = String.valueOf(GuiSkin490.invoke(var0.getClass().getMethod("getName"), var0, new Object[0]));
         Object var2 = GuiSkin490.invoke(Bukkit.class.getMethod("getConsoleSender"), null, new Object[0]);
         Method var3 = Bukkit.class.getMethod("dispatchCommand", CommandSender.class, String.class);
         return !(GuiSkin490.invoke(var3, null, new Object[]{var2, "mv spawn " + var1 + " --unsafe"}) instanceof Boolean var5 && !var5);
      } catch (Throwable var6) {
         log("[209] mv spawn: " + root(var6));
         return false;
      }
   }

   private static void runLater(long var0, Runnable var2) {
      try {
         Object var3 = GuiSkin490.invoke(Bukkit.class.getMethod("getScheduler"), null, new Object[0]);

         for (Method var7 : var3.getClass().getMethods()) {
            if (var7.getName().equals("runTaskLater") && var7.getParameterCount() == 3) {
               Class[] var8 = var7.getParameterTypes();
               if (var8[0].isInstance(plugin) && (var8[1].isAssignableFrom(Runnable.class) || Runnable.class.isAssignableFrom(var8[1]))) {
                  Long var9 = var8[2] != long.class && var8[2] != Long.class ? Integer.valueOf((int)var0).intValue() : Long.valueOf(var0);
                  GuiSkin490.invoke(var7, var3, new Object[]{plugin, var2, var9});
                  return;
               }
            }
         }
      } catch (Throwable var10) {
         log("[209] Scheduler: " + root(var10));
      }

      var2.run();
   }

   private static void playSpawnTeleportSound(Player var0) {
      try {
         Object var1 = GuiSkin490.invoke(var0.getClass().getMethod("getLocation"), var0, new Object[0]);
         Class var11 = Class.forName("org.bukkit.Sound", true, plugin.getClass().getClassLoader());
         Enum var12 = Enum.valueOf(var11.asSubclass(Enum.class), "ENTITY_ENDERMAN_TELEPORT");

         for (Method var16 : var0.getClass().getMethods()) {
            if (var16.getName().equals("playSound") && var16.getParameterCount() == 4) {
               Class[] var8 = var16.getParameterTypes();
               if ((var1 == null || var8[0].isInstance(var1)) && var8[1].isInstance(var12)) {
                  GuiSkin490.invoke(var16, var0, new Object[]{var1, var12, 1.0F, 1.0F});
                  return;
               }
            }
         }
      } catch (Throwable var10) {
         try {
            Object var2 = GuiSkin490.invoke(var0.getClass().getMethod("getLocation"), var0, new Object[0]);

            for (Method var6 : var0.getClass().getMethods()) {
               if (var6.getName().equals("playSound") && var6.getParameterCount() == 4) {
                  Class[] var7 = var6.getParameterTypes();
                  if (var7[1] == String.class && (var2 == null || var7[0].isInstance(var2))) {
                     GuiSkin490.invoke(var6, var0, new Object[]{var2, "entity.enderman.teleport", 1.0F, 1.0F});
                     return;
                  }
               }
            }
         } catch (Throwable var9) {
         }
      }
   }

   private static boolean cooldownActive(Player var0) {
      Long var1 = lastWorldSwitch.get(playerKey(var0));
      return var1 != null && System.currentTimeMillis() - var1 < 3000L;
   }

   private static void markWorldSwitch(Player var0) {
      lastWorldSwitch.put(playerKey(var0), System.currentTimeMillis());
   }

   private static String playerKey(Player var0) {
      try {
         return String.valueOf(GuiSkin490.invoke(var0.getClass().getMethod("getUniqueId"), var0, new Object[0]));
      } catch (Throwable var3) {
         try {
            return String.valueOf(GuiSkin490.invoke(var0.getClass().getMethod("getName"), var0, new Object[0]));
         } catch (Throwable var2) {
            return String.valueOf(System.identityHashCode(var0));
         }
      }
   }

   private static Object multiverseSpawn(String var0) {
      try {
         ClassLoader var1 = plugin.getClass().getClassLoader();
         Class var2 = Class.forName("org.mvplugins.multiverse.core.MultiverseCoreApi", true, var1);
         Object var3 = GuiSkin490.invoke(var2.getMethod("get"), null, new Object[0]);
         Object var4 = GuiSkin490.invoke(var3.getClass().getMethod("getWorldManager"), var3, new Object[0]);
         Object var5 = GuiSkin490.invoke(var4.getClass().getMethod("getWorld", String.class), var4, new Object[]{var0});
         Object var6 = unwrapOption(var5);
         if (var6 != null) {
            Object var25 = GuiSkin490.invoke(var6.getClass().getMethod("getSpawnLocation"), var6, new Object[0]);
            Object var26 = unwrapOption(var25);
            return var26 != null ? var26 : var25;
         }
      } catch (Throwable var9) {
      }

      try {
         PluginManager var14 = Bukkit.getPluginManager();
         Object var15 = GuiSkin490.invoke(var14.getClass().getMethod("getPlugin", String.class), var14, new Object[]{"Multiverse-Core"});
         if (var15 == null) {
            return null;
         }

         Object var16 = null;

         for (String var20 : Arrays.asList("getMVWorldManager", "getWorldManager")) {
            try {
               var16 = GuiSkin490.invoke(var15.getClass().getMethod(var20), var15, new Object[0]);
               break;
            } catch (Throwable var10) {
            }
         }

         if (var16 == null) {
            return null;
         }

         Object var18 = null;

         for (String var23 : Arrays.asList("getMVWorld", "getWorld", "getWorldByNameOrAlias")) {
            try {
               var18 = GuiSkin490.invoke(var16.getClass().getMethod(var23, String.class), var16, new Object[]{var0});
               break;
            } catch (Throwable var11) {
            }
         }

         var18 = unwrapOption(var18);
         if (var18 == null) {
            return null;
         }

         for (String var24 : Arrays.asList("getSpawnLocation", "getSpawn")) {
            try {
               Object var7 = GuiSkin490.invoke(var18.getClass().getMethod(var24), var18, new Object[0]);
               Object var8 = unwrapOption(var7);
               return var8 != null ? var8 : var7;
            } catch (Throwable var12) {
            }
         }
      } catch (Throwable var13) {
      }

      return null;
   }

   private static Object unwrapOption(Object var0) {
      if (var0 == null) {
         return null;
      } else if (var0 instanceof Optional var7) {
         return var7.orElse(null);
      } else {
         try {
            Method var6 = var0.getClass().getMethod("isDefined");
            return GuiSkin490.invoke(var6, var0, new Object[0]) instanceof Boolean var9 && !var9
               ? null
               : GuiSkin490.invoke(var0.getClass().getMethod("get"), var0, new Object[0]);
         } catch (Throwable var5) {
            try {
               Method var1 = var0.getClass().getMethod("isEmpty");
               return GuiSkin490.invoke(var1, var0, new Object[0]) instanceof Boolean var3 && var3
                  ? null
                  : GuiSkin490.invoke(var0.getClass().getMethod("get"), var0, new Object[0]);
            } catch (Throwable var4) {
               return var0;
            }
         }
      }
   }

   private static Object bukkitSpawn(String var0) {
      try {
         Object var1 = GuiSkin490.invoke(Bukkit.class.getMethod("getWorld", String.class), null, new Object[]{var0});
         return var1 == null ? null : GuiSkin490.invoke(var1.getClass().getMethod("getSpawnLocation"), var1, new Object[0]);
      } catch (Throwable var2) {
         return null;
      }
   }

   private static boolean invokeTeleport(Player var0, Object var1) {
      try {
         for (Method var5 : var0.getClass().getMethods()) {
            if (var5.getName().equals("teleport") && var5.getParameterCount() == 1) {
               Class var6 = var5.getParameterTypes()[0];
               if (var6.isInstance(var1)) {
                  return !(GuiSkin490.invoke(var5, var0, new Object[]{var1}) instanceof Boolean var8 && !var8);
               }
            }
         }
      } catch (Throwable var9) {
      }

      return false;
   }

   private static void closeInventory(Player var0) {
      try {
         GuiSkin490.invoke(var0.getClass().getMethod("closeInventory"), var0, new Object[0]);
      } catch (Throwable var2) {
      }
   }

   private static void sendPlotTitle(Player var0) {
      try {
         GuiSkin490.invoke(
            var0.getClass().getMethod("sendTitle", String.class, String.class, int.class, int.class, int.class),
            var0,
            new Object[]{var0.getWorld().getName().equalsIgnoreCase("CBBIG") ? "§e▶" : "§2▶", "§7§oTeleport zur Plotwelt...", 5, 45, 10}
         );
      } catch (Throwable var2) {
      }
   }

   private static void openMenu(Player var0) {
      PlotweltMenu208.PlotHolder var1 = new PlotweltMenu208.PlotHolder();
      Inventory var2 = Bukkit.createInventory(var1, 45, "        §8Wähle eine Plotwelt...");
      var1.inventory = var2;
      ItemStack var3 = infoHead(
         "§aKleine Plotwelten",
         Arrays.asList(
            "§8• §fGröße der Grundstücke:",
            "§8  ► §e§o30x30 Blöcke",
            "§8• §fPreis pro Grundstück:",
            "§8  ► §e§o25.000 ⛂",
            "§8• §fPreis pro Merge:",
            "§8  ► §e§o5.000 ⛂",
            "§8• §fPreis pro Unmerge:",
            "§8  ► §a§o0 ⛂",
            "§8• §fMerge Limit:",
            "§8  ► §a§o30 Plots"
         )
      );
      ItemStack var4 = infoHead(
         "§eGroße Plotwelten",
         Arrays.asList(
            "§8• §fGröße der Grundstücke:",
            "§8  ► §e§o60x60 Blöcke",
            "§8• §fPreis pro Grundstück:",
            "§8  ► §e§o100.000 ⛂",
            "§8• §fPreis pro Merge:",
            "§8  ► §e§o20.000 ⛂",
            "§8• §fPreis pro Unmerge:",
            "§8  ► §a§o0 ⛂",
            "§8• §fMerge Limit:",
            "§8  ► §a§o30 Plots"
         )
      );
      ItemStack var5 = simple(Material.GREEN_STAINED_GLASS_PANE, null, Collections.emptyList(), true);
      int var6 = onlineInWorld("CBSMALL");
      int var7 = onlineInWorld("CBBIG");
      ItemStack var8 = textured(
         "eyJ0ZXh0dHVyZXMiOnsic0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dHVyZS9jZjdjZGVlZmM2ZDM3ZmVjYWI2NzZjNTg0YmY2MjA4MzJhYWFjODUzNzVlOWZjYmZmMjczNzI0OTJkNjlmIn19fQ==",
         "§2Plot Aqua Klein",
         Arrays.asList("§8► §fSpieler: §e" + var6 + "§8/§750", "", "§8• §7§oKlicke hier, um zu dich mit", "  §7§odieser Plotwelt zu verbinden."),
         false
      );
      ItemStack var9 = textured(
         "eyJ0ZXh0dHVyZXMiOnsic0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dHVyZS9jZjdjZGVlZmM2ZDM3ZmVjYWI2NzZjNTg0YmY2MjA4MzJhYWFjODUzNzVlOWZjYmZmMjczNzI0OTJkNjlmIn19fQ==",
         "§2Plot Flora Klein",
         unavailableLore(),
         false
      );
      ItemStack var10 = textured(
         "eyJ0ZXh0dHVyZXMiOnsic0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dHVyZS9jZjdjZGVlZmM2ZDM3ZmVjYWI2NzZjNTg0YmY2MjA4MzJhYWFjODUzNzVlOWZjYmZmMjczNzI0OTJkNjlmIn19fQ==",
         "§2Plot Vulkan Klein",
         unavailableLore(),
         false
      );
      ItemStack var11 = textured(
         "eyJ0ZXh0dHVyZXMiOnsic0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dHVyZS9jZjdjZGVlZmM2ZDM3ZmVjYWI2NzZjNTg0YmY2MjA4MzJhYWFjODUzNzVlOWZjYmZmMjczNzI0OTJkNjlmIn19fQ==",
         "§2Plot Donner Klein",
         unavailableLore(),
         false
      );
      ItemStack var12 = plainHead(
         "§ePlot Aqua Groß",
         Arrays.asList("§8► §fSpieler: §e" + var7 + "§8/§750", "", "§8• §7§oKlicke hier, um zu dich mit", "  §7§odieser Plotwelt zu verbinden.")
      );
      ItemStack var13 = plainHead("§ePlot Flora Groß", unavailableLore());
      ItemStack var14 = plainHead("§ePlot Vulkan Groß", unavailableLore());
      ItemStack var15 = plainHead("§ePlot Donner Groß", unavailableLore());
      var2.setItem(9, var3);
      var2.setItem(10, var5.clone());
      var2.setItem(11, var8);
      var2.setItem(12, var9);
      var2.setItem(13, var10);
      var2.setItem(14, var11);

      for (int var16 = 18; var16 <= 26; var16++) {
         var2.setItem(var16, var5.clone());
      }

      var2.setItem(27, var4);
      var2.setItem(28, var5.clone());
      var2.setItem(29, var12);
      var2.setItem(30, var13);
      var2.setItem(31, var14);
      var2.setItem(32, var15);
      String var17 = playerWorldName(var0);
      if ("CBSMALL".equalsIgnoreCase(var17)) {
         var2.setItem(
            2,
            textured(
               "eyJ0ZXh0dHVyZXMiOnsic0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzk5ZTkzODE4MWQ4Yzk2YjRmNThmNjMzMmQzZGQyMzNlYzVmYjg1MWI1YTg0MDQzOGVhY2RiYjYxOWEzZjVmIn19fQ==",
               "§b§oHier bist du aktuell!",
               Collections.emptyList(),
               false
            )
         );
      } else if ("CBBIG".equalsIgnoreCase(var17)) {
         var2.setItem(
            38,
            textured(
               "eyJ0ZXh0dHVyZXMiOnsic0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2RmZWIzOWQ3MWVmOGU2YTQyNjQ2NTkzMzkzYTU3NTNjZTI2YTFiZWUyN2EwY2E4YTMyY2I2MzdiMWZmYWUifX19",
               "§b§oHier bist du aktuell!",
               Collections.emptyList(),
               false
            )
         );
      }

      var0.openInventory(var2);
   }

   private static List<String> unavailableLore() {
      return Arrays.asList("§8<§c§l!§8> §cDiese Welt ist aktuell", "    §cnicht erreichbar!");
   }

   private static ItemStack infoHead(String var0, List<String> var1) {
      ItemStack var2 = textured(
         "eyJ0ZXh0dHVyZXMiOnsic0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9iYWRjMDQ4YTdjZTc4ZjdkYWQ3MmEwN2RhMjdkODVjMDkxNjg4MWU1NTIyZWVlZDFlM2RhZjIxN2EzOGMxYSJ9fX0=",
         var0,
         var1,
         false
      );
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.setDisplayName(var0);
         var3.setLore(new ArrayList(var1));
         setHideTooltip(var3, false);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private static ItemStack plainHead(String var0, List<String> var1) {
      return simple(Material.PLAYER_HEAD, var0, var1, false);
   }

   private static ItemStack textured(String var0, String var1, List<String> var2, boolean var3) {
      String var4 = decodeTextureUrl(var0);
      ItemStack var5 = HeadUtil.createHeadFromTextureUrl(var4);
      ItemMeta var6 = var5.getItemMeta();
      if (var6 != null) {
         if (var1 != null) {
            var6.setDisplayName(var1);
         }

         if (var2 != null) {
            var6.setLore(new ArrayList(var2));
         }

         setHideTooltip(var6, var3);
         var5.setItemMeta(var6);
      }

      return var5;
   }

   private static ItemStack simple(Material var0, String var1, List<String> var2, boolean var3) {
      ItemStack var4 = new ItemStack(var0);
      ItemMeta var5 = var4.getItemMeta();
      if (var5 != null) {
         if (var1 != null) {
            var5.setDisplayName(var1);
         }

         if (var2 != null && !var2.isEmpty()) {
            var5.setLore(new ArrayList(var2));
         }

         setHideTooltip(var5, var3);
         var4.setItemMeta(var5);
      }

      return (ItemStack)GuiSkin490.icon(var4, "de/maxzwo/tpodcore/PlotweltMenu208", -1);
   }

   private static void setHideTooltip(ItemMeta var0, boolean var1) {
      try {
         GuiSkin490.invoke(var0.getClass().getMethod("setHideTooltip", boolean.class), var0, new Object[]{var1});
      } catch (Throwable var3) {
      }
   }

   private static String playerWorldName(Player var0) {
      try {
         Object var1 = GuiSkin490.invoke(var0.getClass().getMethod("getWorld"), var0, new Object[0]);
         return String.valueOf(GuiSkin490.invoke(var1.getClass().getMethod("getName"), var1, new Object[0]));
      } catch (Throwable var2) {
         return "";
      }
   }

   private static int onlineInWorld(String var0) {
      try {
         Object var1 = GuiSkin490.invoke(Bukkit.class.getMethod("getWorld", String.class), null, new Object[]{var0});
         if (var1 == null) {
            return 0;
         }

         if (GuiSkin490.invoke(var1.getClass().getMethod("getPlayers"), var1, new Object[0]) instanceof Collection var3) {
            return var3.size();
         }
      } catch (Throwable var4) {
      }

      return 0;
   }

   private static String decodeTextureUrl(String var0) {
      try {
         String var1 = new String(Base64.getDecoder().decode(var0), StandardCharsets.UTF_8);
         int var2 = var1.indexOf("\"url\":\"");
         if (var2 < 0) {
            return "";
         }

         var2 += 7;
         int var3 = var1.indexOf(34, var2);
         if (var3 < 0) {
            return "";
         }

         String var4 = var1.substring(var2, var3);
         return var4.replace("texttures.minecraft.net", "textures.minecraft.net")
            .replace("/textture/", "/texture/")
            .replace("http://textures.minecraft.net/", "https://textures.minecraft.net/");
      } catch (Throwable var5) {
         return "";
      }
   }

   private static void patchPlotPortals() {
      try {
         File var0 = new File(plugin.getDataFolder(), "portals.yml");
         if (var0.isFile()) {
            String var1 = Files.readString(var0.toPath(), StandardCharsets.UTF_8);
            String var2 = var1.replace("zmenu open zmenu:CBMenu", "plotwelt");
            if (!var2.equals(var1)) {
               Files.writeString(var0.toPath(), var2, StandardCharsets.UTF_8);
            }
         }

         Field var4 = findField(plugin.getClass(), "portals");
         if (var4 != null) {
            var4.setAccessible(true);
            Object var5 = var4.get(plugin);
            if (var5 != null) {
               GuiSkin490.invoke(var5.getClass().getMethod("reload"), var5, new Object[0]);
            }
         }
      } catch (Throwable var3) {
         log("[209] Portal-Patch: " + root(var3));
      }
   }

   private static Field findField(Class<?> var0, String var1) {
      for (Class var2 = var0; var2 != null; var2 = var2.getSuperclass()) {
         try {
            return var2.getDeclaredField(var1);
         } catch (NoSuchFieldException var4) {
         }
      }

      return null;
   }

   private static void log(String var0) {
      try {
         Logger var1 = plugin == null ? Logger.getLogger("TPoD-Core") : plugin.getLogger();
         var1.info(var0);
      } catch (Throwable var2) {
      }
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null && var1.getCause() != var1) {
         var1 = var1.getCause();
      }

      return String.valueOf(var1);
   }

   private static final class PlotHolder implements InventoryHolder {
      private Inventory inventory;

      public Inventory getInventory() {
         return this.inventory;
      }
   }
}
