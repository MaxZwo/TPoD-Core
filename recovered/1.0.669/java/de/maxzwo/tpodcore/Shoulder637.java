package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.entity.EntityMountEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

final class Shoulder637 implements Listener {
   static JavaPlugin plugin;
   static Shoulder637 listener;
   static BukkitTask timer;
   static final Map<UUID, UUID> riding = new HashMap<>();
   static final Map<UUID, UUID> mounting = new HashMap<>();

   static String setting(String var0, String var1) {
      return var1.equals("shoulder") && !Set.of("all", "friends", "none").contains(var0) ? "all" : var0;
   }

   static List<?> fields(List<?> var0, String var1) {
      if (!var1.equals("Privatsphäre")) {
         return var0;
      }

      ArrayList var2 = new ArrayList(var0);
      var2.add(
         new SettingsMenu503.Field(
            "shoulder", "Auf Schulter setzen", SettingsMenu503.options("all", "&aJeder Spieler", "friends", "&6Nur Freunde", "none", "&cKeiner")
         )
      );
      return var2;
   }

   static boolean near(Player var0, Player var1) {
      return var1 != null && var1.isOnline() && var0.getWorld() == var1.getWorld() && var0.getLocation().distanceSquared(var1.getLocation()) <= 100.0;
   }

   static boolean privacy(Player var0, Player var1) {
      String var2 = Settings503.get(var1, "shoulder");
      return var2.equals("all") || var2.equals("friends") && Settings503.friend(var0, var1);
   }

   static int status(Player var0, Player var1) {
      if (PlayerSystems479.rank(var0) < 3) {
         return 1;
      } else if (!near(var0, var1)) {
         return 2;
      } else {
         return var0.canSee(var1) && privacy(var0, var1) ? 0 : 3;
      }
   }

   public static void decorate(Object var0, Object var1, Object var2) {
      if (var0 instanceof Inventory var3 && var1 instanceof Player var4) {
         Player var5 = var2 instanceof Player var7 ? var7 : (var2 instanceof OfflinePlayer var6 ? Bukkit.getPlayer(var6.getUniqueId()) : null);
         if (var5 == null || !var5.getUniqueId().equals(var4.getUniqueId())) {
            int var12 = status(var4, var5);
            String var13 = var12 == 0 ? "&6Auf die Schulter setzen" : "&c&mAuf die Schulter setzen";

            List var8 = switch (var12) {
               case 1 -> List.of(" &8► &cDu benötigst " + RankColor446.color("platin") + "Platin&c, um dies", "   &ctun zu können!");
               case 2 -> List.of(" &8► &cDer Spieler steht nicht", "   &cin deiner Nähe! &7(10 Blöcke)");
               case 3 -> List.of(" &8► &cDieser Spieler erlaubt das", "   &cAufsetzen auf seine Schulter nicht.");
               default -> List.of(" &8► &fKlicke hier, um dich auf die", "   &6Schulter &fdes Spielers zu setzen.");
            };
            ItemStack var9 = BeginnerItems577.named("SADDLE", var13, var8.toArray(String[]::new));
            if (var2 instanceof OfflinePlayer var10) {
               ItemMeta var11 = var9.getItemMeta();
               var11.getPersistentDataContainer()
                  .set(new NamespacedKey("tpodcore", "shoulder-target"), PersistentDataType.STRING, var10.getUniqueId().toString());
               var9.setItemMeta(var11);
            }

            var3.setItem(47, var9);
         }
      }
   }

   static boolean attach(Player var0, Player var1) {
      if (!var0.getUniqueId().equals(var1.getUniqueId())
         && status(var0, var1) == 0
         && !var0.isInsideVehicle()
         && var0.getPassengers().isEmpty()
         && !var1.isInsideVehicle()
         && var1.getPassengers().isEmpty()
         && !var0.isDead()
         && !var1.isDead()
         && !PvpCombat598.fighting(var0.getUniqueId(), System.currentTimeMillis())
         && !PvpCombat598.fighting(var1.getUniqueId(), System.currentTimeMillis())) {
         var0.closeInventory();
         boolean var2 = var0.isFlying();
         if (var2) {
            var0.setFlying(false);
         }

         mounting.put(var0.getUniqueId(), var1.getUniqueId());

         boolean var3;
         try {
            var3 = var1.addPassenger(var0);
         } finally {
            mounting.remove(var0.getUniqueId());
         }

         if (!var3) {
            if (var2 && var0.getAllowFlight()) {
               var0.setFlying(true);
            }

            Pets608.no(var0);
            var0.sendMessage(Pets608.text("&cDu kannst dich gerade nicht auf diesen Spieler setzen."));
            return false;
         } else {
            riding.put(var0.getUniqueId(), var1.getUniqueId());
            var0.closeInventory();
            return true;
         }
      } else {
         Pets608.no(var0);
         return false;
      }
   }

   static void detach(Player var0, Player var1) {
      riding.remove(var0.getUniqueId());
      if (var0.getVehicle() == var1) {
         var1.removePassenger(var0);
      }
   }

   static void clear(UUID var0) {
      for (Entry var2 : new ArrayList<>(riding.entrySet())) {
         if (((UUID)var2.getKey()).equals(var0) || ((UUID)var2.getValue()).equals(var0)) {
            Player var3 = Bukkit.getPlayer((UUID)var2.getKey());
            Player var4 = Bukkit.getPlayer((UUID)var2.getValue());
            riding.remove(var2.getKey());
            if (var3 != null && var4 != null && var3.getVehicle() == var4) {
               var4.removePassenger(var3);
            }
         }
      }
   }

   static void refresh() {
      for (Entry var1 : new ArrayList<>(riding.entrySet())) {
         Player var2 = Bukkit.getPlayer((UUID)var1.getKey());
         Player var3 = Bukkit.getPlayer((UUID)var1.getValue());
         if (var2 == null
            || var3 == null
            || !var2.isOnline()
            || !var3.isOnline()
            || var2.getVehicle() != var3
            || var2.getWorld() != var3.getWorld()
            || var2.isDead()
            || var3.isDead()
            || !privacy(var2, var3)
            || PvpCombat598.fighting(var2.getUniqueId(), System.currentTimeMillis())
            || PvpCombat598.fighting(var3.getUniqueId(), System.currentTimeMillis())) {
            clear((UUID)var1.getKey());
         }
      }
   }

   @EventHandler(priority = EventPriority.LOWEST)
   public void click(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player var2 && Set.of(ClickType.LEFT, ClickType.RIGHT).contains(var1.getClick())) {
         Inventory var11 = var1.getView().getTopInventory();
         InventoryHolder var4 = var11.getHolder();
         if (var4 != null && Proxy.isProxyClass(var4.getClass())) {
            InvocationHandler var5 = ProxyGuard497.handler(var4);
            if (var5 != null && var5.getClass().getName().equals("de.maxzwo.tpodcore.Profile471$Holder")) {
               try {
                  Field var6 = var5.getClass().getDeclaredField("viewer");
                  var6.setAccessible(true);
                  if (!var2.getUniqueId().equals(var6.get(var5))) {
                     return;
                  }

                  ItemStack var7 = var1.getCurrentItem();
                  if (var7 == null || var7.getType() != Material.SADDLE) {
                     return;
                  }

                  String var8 = (String)var7.getItemMeta()
                     .getPersistentDataContainer()
                     .get(new NamespacedKey("tpodcore", "shoulder-target"), PersistentDataType.STRING);
                  if (var8 == null) {
                     return;
                  }

                  var1.setCancelled(true);
                  UUID var9 = UUID.fromString(var8);
                  Bukkit.getScheduler().runTask(plugin, () -> {
                     Player var2x = Bukkit.getPlayer(var9);
                     if (var2.isOnline()) {
                        if (var2x == null) {
                           Pets608.no(var2);
                        } else {
                           attach(var2, var2x);
                        }
                     }
                  });
               } catch (ReflectiveOperationException | IllegalArgumentException var10) {
                  plugin.getLogger().log(Level.WARNING, "Schulter-Profilaktion", var10);
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void mount(EntityMountEvent var1) {
      if (var1.getEntity() instanceof Player var2 && var1.getMount() instanceof Player var3 && var3.getUniqueId().equals(mounting.get(var2.getUniqueId()))) {
         var1.setCancelled(false);
      }
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      clear(var1.getPlayer().getUniqueId());
   }

   @EventHandler
   public void world(PlayerChangedWorldEvent var1) {
      clear(var1.getPlayer().getUniqueId());
   }

   @EventHandler
   public void death(PlayerDeathEvent var1) {
      clear(var1.getEntity().getUniqueId());
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void dismount(EntityDismountEvent var1) {
      if (var1.getEntity() instanceof Player var2 && riding.containsKey(var2.getUniqueId())) {
         riding.remove(var2.getUniqueId());
      }
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      listener = new Shoulder637();
      Bukkit.getPluginManager().registerEvents(listener, var0);
      timer = Bukkit.getScheduler().runTaskTimer(var0, Shoulder637::refresh, 20L, 20L);
   }

   static void close() {
      if (timer != null) {
         timer.cancel();
      }

      timer = null;

      for (UUID var1 : new ArrayList<>(riding.keySet())) {
         clear(var1);
      }

      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      mounting.clear();
      plugin = null;
   }
}
