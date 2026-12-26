package de.maxzwo.tpodcore;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.zwoyczyk.rtpsystem.RtpSystemPlugin;
import de.zwoyczyk.rtpsystem.gui.FarmweltMenu;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

final class Navigation627 implements Listener {
   static JavaPlugin plugin;
   static Navigation627 listener;
   static BukkitTask refresh;
   static final Map<String, JsonObject> icons = new LinkedHashMap<>();

   static void load() {
      icons.clear();

      try (InputStream var0 = plugin.getResource("navigation627.json")) {
         JsonObject var1 = JsonParser.parseReader(new InputStreamReader(var0, StandardCharsets.UTF_8)).getAsJsonObject();
         var1.entrySet().forEach(var0x -> icons.put((String)var0x.getKey(), ((JsonElement)var0x.getValue()).getAsJsonObject()));
      } catch (Exception var5) {
         throw new IllegalStateException(var5);
      }
   }

   static String arrow(long var0) {
      return var0 / 1000L % 3L == 2L ? "&e" : "&7";
   }

   static World world(String var0) {
      return Bukkit.getWorlds().stream().filter(var1 -> var1.getName().equalsIgnoreCase(var0)).findFirst().orElse(null);
   }

   static int count(List<String> var0) {
      return Bukkit.getOnlinePlayers()
         .stream()
         .filter(var1 -> var0.stream().anyMatch(var1x -> var1.getWorld().getName().equalsIgnoreCase(var1x)))
         .mapToInt(var0x -> 1)
         .sum();
   }

   static ItemStack icon(String var0) throws Exception {
      JsonObject var1 = icons.get(var0);
      ArrayList var2 = new ArrayList<>(Pets608.strings(var1.getAsJsonArray("lore")));
      List var3 = Pets608.strings(var1.getAsJsonArray("worlds"));
      if (!var3.isEmpty()) {
         var2.add("  " + (var0.equals("spawn") ? "&8" : arrow(System.currentTimeMillis())) + "► &7&o" + count(var3) + " Spieler sind hier");
      }

      ItemStack var4 = var1.get("head").getAsString().isEmpty()
         ? BeginnerItems577.named(var1.get("material").getAsString(), var1.get("name").getAsString(), var2.toArray(String[]::new))
         : PremiumShop621.head(var1.get("head").getAsString(), var1.get("name").getAsString(), var2);
      if (!var1.get("model").getAsString().isEmpty()) {
         ItemMeta var5 = var4.getItemMeta();
         var5.setItemModel(NamespacedKey.minecraft(var1.get("model").getAsString()));
         var4.setItemMeta(var5);
      }

      if (var0.equals("pvp")) {
         ItemMeta var6 = var4.getItemMeta();
         var6.setEnchantmentGlintOverride(true);
         var4.setItemMeta(var6);
      }

      if (var0.equals("storage")) {
         ItemMeta var7 = var4.getItemMeta();
         var7.setCustomModelData(9000);
         var4.setItemMeta(var7);
      }

      if (var0.equals("furniture")) {
         ItemMeta var8 = var4.getItemMeta();
         var8.setCustomModelData(101010);
         var4.setItemMeta(var8);
      }

      return var4;
   }

   static void fill(Navigation627.Menu var0) throws Exception {
      if (var0.kind.equals("main")) {
         for (int var1 = 0; var1 < 54; var1++) {
            put(
               var0.inv,
               var1,
               BeginnerItems577.named(
                  var1 != 4
                        && (var1 < 18 || var1 > 26)
                        && (var1 < 37 || var1 > 43)
                        && var1 != 47
                        && var1 != 48
                        && var1 != 50
                        && var1 != 51
                        && var1 != 12
                        && var1 != 14
                        && var1 != 30
                     ? "GRAY_STAINED_GLASS_PANE"
                     : "GREEN_STAINED_GLASS_PANE",
                  " "
               )
            );
         }

         var0.actions.clear();

         for (Entry var2 : icons.entrySet()) {
            if (!((String)var2.getKey()).equals("teamroom") || var0.staff) {
               int var3 = ((JsonObject)var2.getValue()).get("slot").getAsInt();
               put(var0.inv, var3, icon((String)var2.getKey()));
               var0.actions.put(var3, (String)var2.getKey());
            }
         }
      } else {
         for (int var8 = 0; var8 < 4; var8++) {
            String var9 = target(var0.kind, var8);
            ItemStack var10 = icon(var0.kind);
            ItemMeta var4 = var10.getItemMeta();
            String var5 = !var0.kind.equals("small") && !var0.kind.equals("big")
               ? (var0.kind.equals("nether") ? "Nether " : "Farmwelt ") + (var8 + 1)
               : "Plot " + List.of("Aqua", "Flora", "Vulkan", "Donner").get(var8) + (var0.kind.equals("small") ? " Klein" : " Groß");
            var4.displayName(
               Pets608.text((var0.kind.equals("big") ? "&e" : (var0.kind.equals("small") ? "&2" : (var0.kind.equals("nether") ? "&e" : "&e"))) + var5)
            );
            List var6 = worldLore(var0.kind, var9, count(List.of(var9)));
            if (!available(var0.kind, var8)) {
               var6 = new ArrayList<>(List.of(" &8<&c&l!&8> &cDiese Welt ist aktuell", "    &cnicht erreichbar!"));
            }

            var4.lore(var6.stream().map(Pets608::text).toList());
            var10.setItemMeta(var4);
            var10.setAmount(Math.max(1, Math.min(64, count(List.of(var9)))));
            put(var0.inv, var8, var10);
            var0.actions.put(var8, "target:" + var8);
         }
      }
   }

   static RtpSystemPlugin embedded() {
      try {
         Field var0 = RtpEmbeddedBootstrap.class.getDeclaredField("embedded");
         var0.setAccessible(true);
         return (RtpSystemPlugin)var0.get(null);
      } catch (ReflectiveOperationException var1) {
         return null;
      }
   }

   static boolean available(String var0, int var1) {
      if (world(target(var0, var1)) == null) {
         return false;
      }

      if (!var0.equals("small") && !var0.equals("big")) {
         RtpSystemPlugin var2 = embedded();
         if (var2 == null) {
            return true;
         }

         List var3 = var2.getConfig().getMapList(var0.equals("nether") ? "worlds.nether" : "worlds.overworld");
         if (var1 >= var3.size()) {
            return true;
         }

         Object var4 = ((Map)var3.get(var1)).get("reachable");
         return var4 == null || Boolean.parseBoolean(var4.toString());
      } else {
         return true;
      }
   }

   static List<String> worldLore(String var0, String var1, int var2) {
      boolean var3 = var0.equals("small") || var0.equals("big");
      RtpSystemPlugin var4 = embedded();
      int var5 = var3 ? 750 : (var4 == null ? 50 : var4.getConfig().getInt("farmworld.max-players", 50));
      ArrayList var6 = new ArrayList();
      var6.add(" &8► &fSpieler: " + (var2 == 0 ? "&c" : "&e") + var2 + "&8/&7" + var5);
      var6.add("");
      if (!var3) {
         double var7 = var4 != null && var4.getExplorationService() != null ? var4.getExplorationService().getPercentage(var1) : 0.0;
         var6.add(" &8• &eWelt erkundet zu: &b&o" + String.format(Locale.GERMANY, "%.2f", var7) + "%");
         var6.add("       " + FarmweltMenu.progressBar(var7));
         var6.add("");
      }

      var6.add(" &8► &7&oKlicke hier, um in diese");
      var6.add("   &7&o" + (var3 ? "Plotwelt" : "Farmwelt") + " zu gelangen.");
      return var6;
   }

   static String childLabel(String var0) {
      return switch (var0) {
         case "small" -> "          &2Kleine Plotwelten";
         case "big" -> "          &eGroße Plotwelten";
         case "nether" -> "         &8Farmwelt | &cNether";
         default -> "       &8Farmwelt | &2Overworld";
      };
   }

   static double blockCenter(double var0) {
      return var0 == Math.floor(var0) ? var0 + 0.5 : var0;
   }

   static void put(Inventory var0, int var1, ItemStack var2) {
      UiPolish628.clean(var2);
      if (!Objects.equals(var0.getItem(var1), var2)) {
         var0.setItem(var1, var2);
      }
   }

   static String target(String var0, int var1) {
      return switch (var0) {
         case "small" -> var1 == 0 ? "CBSMALL" : "CBSMALL_" + (String)List.of("Aqua", "Flora", "Vulkan", "Donner").get(var1);
         case "big" -> var1 == 0 ? "CBBIG" : "CBBIG_" + (String)List.of("Aqua", "Flora", "Vulkan", "Donner").get(var1);
         case "nether" -> "Farmwelt_nether" + (var1 == 0 ? "" : var1 + 1);
         default -> "Farmwelt" + (var1 == 0 ? "" : var1 + 1);
      };
   }

   static boolean blocked(Player var0) {
      if (PvpCombat598.fighting(var0.getUniqueId(), System.currentTimeMillis())) {
         PvpCombat598.blocked(var0);
         return true;
      } else {
         return false;
      }
   }

   static void open(Player var0) {
      if (!blocked(var0)) {
         Navigation627.Menu var1 = new Navigation627.Menu();
         var1.owner = var0.getUniqueId();
         var1.staff = PlayerSystems479.rank(var0) >= 7;
         var1.inv = Bukkit.createInventory(var1, 54, MenuSkin557.label(Pets608.text("&8Wähle einen Warp..")));

         try {
            fill(var1);
            var0.openInventory(var1.inv);
         } catch (Exception var3) {
            CommandUpdate627.error(var0, var3);
         }
      }
   }

   static void child(Player var0, String var1) {
      Navigation627.Menu var2 = new Navigation627.Menu();
      var2.owner = var0.getUniqueId();
      var2.kind = var1;
      var2.inv = Bukkit.createInventory(var2, InventoryType.HOPPER, Pets608.text(childLabel(var1)));

      try {
         fill(var2);
         var0.openInventory(var2.inv);
      } catch (Exception var4) {
         CommandUpdate627.error(var0, var4);
      }
   }

   static void farm(Player var0, String var1, String var2) throws Exception {
      Field var3 = RtpEmbeddedBootstrap.class.getDeclaredField("embedded");
      var3.setAccessible(true);
      Object var4 = var3.get(null);
      if (var4 == null) {
         Pets608.no(var0);
      } else {
         Enum var5 = Enum.valueOf((Class<Enum>)Class.forName("de.zwoyczyk.rtpsystem.gui.TeleportHolder$ReturnTarget"), "OVERVIEW");
         Settings503.stat(
            "de.zwoyczyk.rtpsystem.gui.TeleportMenu", "open", var4, var0, var2.equals("nether") ? "Nether" : "Farmwelt", var1, var2.equals("nether"), var5
         );
      }
   }

   static Location destination(String var0) {
      String var1 = "navigation.warps." + var0;
      FileConfiguration var2 = plugin.getConfig();
      if (var2.contains(var1 + ".x") && var2.contains(var1 + ".y") && var2.contains(var1 + ".z")) {
         World var3 = world(var0.equals("teamroom") ? "Lobby" : var2.getString(var1 + ".world", "Lobby"));
         return var3 == null
            ? null
            : new Location(
               var3,
               blockCenter(var2.getDouble(var1 + ".x")),
               var2.getDouble(var1 + ".y"),
               blockCenter(var2.getDouble(var1 + ".z")),
               (float)var2.getDouble(var1 + ".yaw", 0.0),
               (float)var2.getDouble(var1 + ".pitch", 0.0)
            );
      } else {
         return null;
      }
   }

   static String warpArrow(String var0) {
      return switch (var0) {
         case "enchanter" -> PremiumShop621.boldGradient("►", 8393056, 12593123);
         case "smith" -> "&6&l►";
         case "storage" -> PremiumShop621.boldGradient("►", 15518856, 15851183);
         case "insurance" -> "&c&l►";
         case "teamroom" -> "&a&l►";
         default -> "&e&l►";
      };
   }

   static void destination(Player var0, String var1) {
      if (!var1.equals("teamroom") || PlayerSystems479.rank(var0) >= 7) {
         if (var1.equals("furniture")) {
            Furniture611.teleport(var0);
         } else {
            Location var2 = destination(var1);
            if (var2 == null && var1.equals("insurance")) {
               var2 = DeathInsurance590.recoveryPoint();
            }

            if (var2 == null && var1.equals("furniture")) {
               World var3 = world("Ikea");
               if (var3 != null) {
                  var2 = var3.getSpawnLocation();
               }
            }

            if (var2 == null) {
               Pets608.no(var0);
               var0.sendMessage(Pets608.text("&cDieser Warp ist noch nicht eingerichtet."));
            } else {
               var0.closeInventory();
               Location var4 = var2;
               var0.teleportAsync(var4, TeleportCause.COMMAND).thenAccept(var2x -> {
                  if (var2x) {
                     Bukkit.getScheduler().runTask(plugin, () -> {
                        if (var0.isOnline()) {
                           var0.playSound(var0.getLocation(), "entity.enderman.teleport", 0.7F, 1.0F);

                           String var2xx = switch (var1) {
                              case "auction" -> "Auktionshaus";
                              case "enchanter" -> "Verzauberer";
                              case "smith" -> "Schmied";
                              case "storage" -> "Lagerkisten-Händler";
                              case "insurance" -> "Todesversicherung";
                              case "teamroom" -> "Teamraum";
                              default -> "Spawn";
                           };
                           SpecialRewards576.title(var0, warpArrow(var1), "&7&oZu " + var2xx + " teleportiert...");
                        }
                     });
                  }
               });
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void click(InventoryClickEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof Navigation627.Menu var2) {
         var1.setCancelled(true);
         if (var1.getWhoClicked() instanceof Player var8
            && var2.owner.equals(var8.getUniqueId())
            && var1.getRawSlot() >= 0
            && var1.getRawSlot() < var2.inv.getSize()
            && var1.getClick() != ClickType.NUMBER_KEY
            && var1.getClick() != ClickType.DOUBLE_CLICK
            && !blocked(var8)) {
            String var9 = var2.actions.get(var1.getRawSlot());
            if (var9 != null) {
               try {
                  if (var9.startsWith("target:")) {
                     int var10 = Integer.parseInt(var9.substring(7));
                     World var6 = world(target(var2.kind, var10));
                     if (var6 == null || !available(var2.kind, var10)) {
                        Pets608.no(var8);
                        return;
                     }

                     if (!var2.kind.equals("small") && !var2.kind.equals("big")) {
                        farm(var8, var6.getName(), var2.kind);
                     } else {
                        var8.closeInventory();
                        if (var10 == 0) {
                           var8.performCommand(var2.kind.equals("small") ? "mvtp CBSMALL" : "mvtp CBBIG");
                        }
                     }

                     PetSounds609.click(var8);
                  } else if (Set.of("overworld", "nether", "small", "big").contains(var9)) {
                     PetSounds609.click(var8);
                     child(var8, var9);
                  } else {
                     String var5 = icons.get(var9).get("cmd").getAsString();
                     if (!var5.isEmpty()) {
                        var8.closeInventory();
                        if (var9.equals("spawn")) {
                           NpcMenus658.open(var8, "spawn");
                        } else {
                           var8.performCommand(var5);
                        }
                     } else {
                        destination(var8, var9);
                     }
                  }
               } catch (Exception var7) {
                  CommandUpdate627.error(var8, var7);
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof Navigation627.Menu) {
         var1.setCancelled(true);
      }
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      load();
      listener = new Navigation627();
      Bukkit.getPluginManager().registerEvents(listener, var0);

      for (String var2 : List.of("auction", "enchanter", "storage", "insurance", "furniture")) {
         var0.getConfig().addDefault("navigation.warps." + var2 + ".world", var2.equals("furniture") ? "Ikea" : "Lobby");
      }

      for (Entry var7 : Map.of(
            "auction",
            new double[]{46.0, 62.0, 31.0},
            "enchanter",
            new double[]{36.0, 64.0, 62.0},
            "smith",
            new double[]{-44.0, 62.0, 52.0},
            "storage",
            new double[]{-43.0, 62.0, 68.0},
            "teamroom",
            new double[]{0.0, 72.0, -6.0}
         )
         .entrySet()) {
         String var3 = "navigation.warps." + (String)var7.getKey();
         var0.getConfig().addDefault(var3 + ".world", "Lobby");

         for (int var4 = 0; var4 < 3; var4++) {
            var0.getConfig().addDefault(var3 + "." + List.of("x", "y", "z").get(var4), ((double[])var7.getValue())[var4]);
         }
      }

      if (!var0.getConfig().getBoolean("navigation.warp-facing630", false)) {
         for (Entry var8 : Map.of("enchanter", 90, "smith", 181, "storage", 90, "teamroom", 180).entrySet()) {
            var0.getConfig().set("navigation.warps." + (String)var8.getKey() + ".yaw", var8.getValue());
         }

         var0.getConfig().set("navigation.warp-facing630", true);
      }

      var0.getConfig().options().copyDefaults(true);
      var0.saveConfig();
      refresh = Bukkit.getScheduler().runTaskTimer(var0, () -> {
         for (Player var1 : Bukkit.getOnlinePlayers()) {
            if (var1.getOpenInventory().getTopInventory().getHolder() instanceof Navigation627.Menu var2x) {
               try {
                  var2x.staff = PlayerSystems479.rank(var1) >= 7;
                  fill(var2x);
               } catch (Exception var4x) {
                  CommandUpdate627.error(var1, var4x);
               }
            }
         }
      }, 20L, 20L);
   }

   static void close() {
      if (refresh != null) {
         refresh.cancel();
      }

      refresh = null;
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      icons.clear();
   }

   static class Menu implements InventoryHolder {
      Inventory inv;
      UUID owner;
      boolean staff;
      String kind = "main";
      Map<Integer, String> actions = new HashMap<>();

      public Inventory getInventory() {
         return this.inv;
      }
   }
}
