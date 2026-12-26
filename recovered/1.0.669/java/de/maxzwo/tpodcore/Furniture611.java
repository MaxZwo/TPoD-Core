package de.maxzwo.tpodcore;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import java.awt.Color;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.ShulkerBox;
import org.bukkit.block.data.type.Light;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.ItemDisplay.ItemDisplayTransform;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class Furniture611 implements Listener {
   static final Map<String, List<Furniture611.Hit>> hitboxes = new HashMap<>();
   static final Map<UUID, Integer> sorting = new HashMap<>();
   static JavaPlugin plugin;
   static Furniture611 listener;
   static YamlConfiguration cfg;
   static Path recordsPath;
   static final Map<String, Furniture611.Def> catalog = new LinkedHashMap<>();
   static final Map<UUID, Furniture611.Placed> placed = new LinkedHashMap<>();
   static final Map<UUID, List<Entity>> visuals = new HashMap<>();
   static final Map<String, UUID> lights = new HashMap<>();

   static void click(Player var0) {
      PetSounds609.click(var0);
   }

   static NamespacedKey key(String var0) {
      return new NamespacedKey(plugin, var0);
   }

   static String kind(ItemStack var0) {
      String var1 = var0 != null && var0.hasItemMeta()
         ? (String)var0.getItemMeta().getPersistentDataContainer().getOrDefault(key("furniture-id"), PersistentDataType.STRING, "")
         : "";
      return var1.equals("plants/garden_table") ? "countryhouse/table" : var1;
   }

   static boolean exhibition(ItemStack var0) {
      return var0 != null && var0.hasItemMeta() && var0.getItemMeta().getPersistentDataContainer().has(key("furniture-exhibition"), PersistentDataType.BYTE);
   }

   static float referenceScale(Furniture611.Def var0) {
      return switch (var0.id) {
         case "city/ship_container" -> 1.75F;
         case "city/fountain" -> 1.5F;
         case "city/pylons" -> 0.8F;
         case "japanese/dragon_statue" -> 0.945F;
         case "city/street_light" -> 2.1F;
         case "city/excavator" -> 1.866667F;
         case "countryhouse/wheel_barrow" -> 1.15F;
         case "gaming/mixel_box_controller", "gaming/mixel_station_controlller" -> 0.6F;
         case "bathroom/black_shower", "bathroom/white_shower" -> 1.35F;
         case "bathroom/black_toilet_paper_stand", "bathroom/white_toilet_paper_stand" -> 0.5F;
         case "countryhouse/beer_mug" -> 0.9F;
         case "summer/tray_croissant", "summer/cambert_cheese_plate" -> 0.9F;
         case "plants/plant_window_leaf", "city/traffic_light_all_light" -> 2.0F;
         case "city/stop_sign", "city/construction_sign" -> 1.5F;
         case "japanese/standing_lamp" -> 1.12F;
         case "summer/park_street_lantern" -> 2.7F;
         case "plants/weeping_cypress" -> 2.05F;
         default -> 1.0F;
      };
   }

   static float oldScale(String var0) {
      return var0.equals("city/ship_container")
         ? 1.75F
         : (var0.equals("city/fountain") ? 1.5F : (!var0.equals("city/pylons") && !var0.equals("japanese/dragon_statue") ? 1.0F : 0.8F));
   }

   static float depthScale(Furniture611.Def var0) {
      return var0.id.equals("countryhouse/stacks_of_books") ? 0.85F : 1.0F;
   }

   static float horizontalScale(Furniture611.Def var0) {
      return var0.id.equals("countryhouse/stacks_of_books") ? 0.85F : 1.0F;
   }

   static float verticalScale(Furniture611.Def var0) {
      return var0.family.equals("bathroom") && var0.id.endsWith("_sink") ? 0.625F / var0.height : 1.0F;
   }

   static boolean wallCabinet(Furniture611.Def var0) {
      return var0.family.equals("bathroom") && (var0.id.endsWith("_sink") || var0.id.endsWith("_cabinet"));
   }

   static double lift(Furniture611.Def var0) {
      return wallCabinet(var0)
         ? 1.0F - var0.height * verticalScale(var0) + (var0.id.endsWith("_sink") ? sinkRim(var0) : 0.0)
         : (var0.id.equals("japanese/rug") ? 0.0625 : 0.0);
   }

   static double sinkRim(Furniture611.Def var0) {
      return var0.id.endsWith("_sink") ? 0.19694 : 0.0;
   }

   static boolean wallType(String var0) {
      return var0.startsWith("bathroom/") && (var0.endsWith("_shower") || var0.endsWith("_cabinet") || var0.endsWith("_sink"));
   }

   static boolean ceilingType(String var0) {
      return var0.equals("japanese/hanging_lamp") || var0.equals("kitchen/extractor_hood");
   }

   static float scale(Furniture611.Def var0) {
      return (float)Math.max(0.1, Math.min(4.0, cfg.getDouble("items." + var0.id.replace('/', '.') + ".scale", referenceScale(var0))));
   }

   static int price(Furniture611.Def var0) {
      return cfg.getInt("items." + var0.id.replace((char)47, (char)46) + ".price", var0.price);
   }

   static String visualType(Furniture611.Placed var0) {
      return var0.corner && var0.type.equals("gaming/rgb_straight") ? "gaming/rgb_corner" : var0.type;
   }

   static String rainbow(String var0) {
      StringBuilder var1 = new StringBuilder();

      for (int var2 = 0; var2 < var0.length(); var2++) {
         var1.append(String.format("&#%06X", Color.HSBtoRGB(var2 * 0.85F / Math.max(1, var0.length() - 1), 0.9F, 1.0F) & 16777215)).append(var0.charAt(var2));
      }

      return var1.toString();
   }

   static String label(Furniture611.Def var0) {
      String var1 = var0.id;
      if (var1.equals("city/road_barrier")) {
         return "&cStraßenbarriere";
      }

      if (var1.startsWith("gaming/rgb")) {
         return rainbow(var0.name);
      }

      String var2 = !var0.family.equals("plants") && !var1.contains("plant") && !var1.contains("vase")
         ? (
            !var0.family.equals("countryhouse") && !var0.family.equals("kitchen")
               ? (var0.family.equals("japanese") ? "&d" : (var0.family.equals("bathroom") ? "&f" : (var0.family.equals("city") ? "&7" : "&b")))
               : "&#B8895C"
         )
         : "&a";
      if (var1.equals("countryhouse/lamp")
         || var1.equals("countryhouse/bench")
         || var1.equals("countryhouse/chair")
         || var1.equals("countryhouse/table")
         || var1.equals("plants/garden_table")) {
         var2 = "&6";
      }

      if (var1.startsWith("bathroom/black_")) {
         var2 = "&8";
      }

      if (var1.startsWith("bathroom/white_")) {
         var2 = "&f";
      }

      if (var1.equals("city/stop_sign") || var1.equals("summer/red_sofa")) {
         var2 = "&c";
      }

      if (var1.equals("city/construction_sign") || var1.equals("city/excavator") || var1.equals("countryhouse/beer_mug")) {
         var2 = "&e";
      }

      if (var1.equals("summer/tray_croissant") || var1.equals("summer/cambert_cheese_plate")) {
         var2 = "&6";
      }

      if (var0.family.equals("valentine")) {
         var2 = "&d";
      }

      if (var0.family.equals("halloween")) {
         var2 = "&6";
      }

      if (var1.contains("christmas_tree")) {
         var2 = "&2";
      }

      if (var1.contains("_red_") || var1.endsWith("_red_dino")) {
         var2 = "&c";
      }

      if (var1.contains("_green_") || var1.endsWith("_green_dino")) {
         var2 = "&a";
      }

      if (var1.endsWith("_purple_dino")) {
         var2 = "&5";
      }

      if (var1.endsWith("_orange_dino")) {
         var2 = "&6";
      }

      String var3 = "items." + var1.replace('/', '.');
      return cfg.getString(var3 + ".color", var2) + cfg.getString(var3 + ".name", var0.name);
   }

   static ItemStack item(String var0, boolean var1) {
      if (var0.equals("plants/garden_table")) {
         var0 = "countryhouse/table";
      }

      Furniture611.Def var2 = catalog.get(var0);
      if (var2 == null) {
         throw new IllegalArgumentException("Unbekanntes Möbelstück");
      }

      ItemStack var3 = BeginnerItems577.named("PAPER", label(var2));
      ItemMeta var4 = var3.getItemMeta();
      var4.setItemModel(NamespacedKey.minecraft("tpod/furniture/" + var0));
      var4.getPersistentDataContainer().set(key("furniture-id"), PersistentDataType.STRING, var0);
      if (var1) {
         var4.getPersistentDataContainer().set(key("furniture-exhibition"), PersistentDataType.BYTE, (byte)1);
      }

      var4.lore(List.of(SpecialRewards576.text("&8► &7Mit Rechtsklick platzieren."), SpecialRewards576.text("&8► &7Mit Linksklick wieder aufnehmen.")));
      var3.setItemMeta(var4);
      return var3;
   }

   static double balance(Player var0) {
      try {
         Object var1 = Vote552.call(plugin, "economy");
         return ((Number)Vote552.call(var1, "balance", var0.getUniqueId(), var0.getName(), "moebeltokens")).doubleValue();
      } catch (Exception var2) {
         throw new IllegalStateException("Möbeltoken-Konto konnte nicht gelesen werden", var2);
      }
   }

   static void change(Player var0, double var1) throws Exception {
      Object var3 = Vote552.call(plugin, "economy");
      if (var1 < 0.0) {
         if (Vote552.call(var3, "withdraw", var0.getUniqueId(), var0.getName(), "moebeltokens", -var1) instanceof Boolean var5 && !var5) {
            throw new IllegalArgumentException("Zu wenig Möbeltokens");
         }
      } else {
         Vote552.call(var3, "deposit", var0.getUniqueId(), var0.getName(), "moebeltokens", var1);
      }

      Vote552.call(var3, "save");
   }

   static void poor(Player var0) {
      SpecialRewards576.title(var0, "&c✖", "&7&oZu wenig Möbel-Tokens!");
      SpecialRewards576.no(var0);
   }

   static Component heading(Player var0, String var1, int var2) {
      if (!MenuSkin557.active(var0)) {
         return SpecialRewards576.text("       &8" + var1);
      }

      Component var3 = MenuSkin557.background(var2);
      int var4 = Math.max(4, 88 - MenuSkin557.width(var1) / 2);
      var3 = var3.append(MenuSkin557.space(var4)).append(SpecialRewards576.text((var2 == 61472 ? "&8" : "&f") + var1));
      if (var2 == 61472) {
         return var3;
      }

      var3 = var3.append(MenuSkin557.space(-var4 - MenuSkin557.width(var1)));
      String var5 = CratePreview567.money(balance(var0));
      int var6 = MenuSkin557.width(var5) + 1 + 4 + 13;
      return var3.append(MenuSkin557.space(88 - var6 / 2))
         .append(((TextComponent)Component.text(var5 + " ").font(NamespacedKey.fromString("tpod:furniture_balance"))).color(NamedTextColor.BLACK))
         .append(((TextComponent)Component.text("\ue003").font(NamespacedKey.fromString("tpod:furniture_balance"))).color(NamedTextColor.WHITE));
   }

   static int category(int var0) {
      int var1 = var0 / 9;
      int var2 = var0 % 9;
      if (var1 >= 1 && var1 <= 3 && var2 >= 1 && var2 <= 3) {
         return 0;
      } else {
         return var1 >= 1 && var1 <= 3 && var2 >= 5 && var2 <= 7 ? 1 : -1;
      }
   }

   static void clickSound(Player var0) {
      var0.playSound(var0.getLocation(), "ui.button.click", 0.5F, 0.8F);
   }

   static ItemStack icon(String var0, String var1, String... var2) {
      ItemStack var3 = BeginnerItems577.named("PAPER", var1, var2);
      ItemMeta var4 = var3.getItemMeta();
      var4.setItemModel(NamespacedKey.minecraft("tpod/gui/" + var0));
      var3.setItemMeta(var4);
      return var3;
   }

   static ItemStack tokenInfo() {
      return icon("transparent_slot", "&#5645BC&lMöbel Tokens", "&8► &7&oKlicke, um dir &#5645BC&oMöbel Tokens", "  &7&oim Shop zu kaufen.");
   }

   static void tokenAreas(Furniture611.Menu var0) {
      for (int var2 : List.of(3, 4, 5)) {
         var0.inv.setItem(var2, tokenInfo());
      }
   }

   static void main(Player var0) {
      Furniture611.Menu var1 = new Furniture611.Menu(var0, "MAIN");
      var1.inv = Bukkit.createInventory(var1, 54, heading(var0, "TPoD Möbel", 61552));
      var1.inv
         .setItem(
            20,
            icon(
               "transparent_slot",
               "&a&lNormale Möbel",
               "&8► &fHier findest du alle Möbel,",
               "  &fdie durchgängig im Sortiment",
               "  &fdes Servers existieren.",
               "",
               "&8► &fKlicke, um die Übersicht zu öffnen."
            )
         );
      var1.inv
         .setItem(24, icon("transparent_slot", "&d&lEventmöbel", "&8► &fHier findest du die saisonalen Möbel.", "&8► &fKlicke, um die Übersicht zu öffnen."));

      for (int var2 = 0; var2 < 36; var2++) {
         int var3 = category(var2);
         if (var3 >= 0) {
            var1.inv.setItem(var2, var1.inv.getItem(var3 == 0 ? 20 : 24));
         }
      }

      tokenAreas(var1);

      for (int var4 = 46; var4 <= 52; var4++) {
         var1.inv
            .setItem(
               var4,
               icon(
                  "transparent_slot",
                  "&#5645BC&lZum Möbelhaus",
                  "&8► &fKlicke hier, um zum &#5645BCMöbelhaus",
                  "  &fzu gelangen und dir die &#5645BCMöbel",
                  "  &fim Detail anzuschauen."
               )
            );
      }

      var0.openInventory(var1.inv);
   }

   static List<Furniture611.Def> selection(String var0, boolean var1) {
      Set var2 = Set.of("countryhouse", "japanese", "bathroom", "city", "plants", "kitchen", "gaming");
      return catalog.values()
         .stream()
         .filter(var2x -> var1 ? !var2.contains(var2x.family) : var2.contains(var2x.family))
         .filter(var0x -> !var0x.id.equals("gaming/rgb_corner"))
         .filter(var1x -> var0.isEmpty() || var1x.family.equals(var0))
         .toList();
   }

   static void shop(Player var0, String var1, int var2, boolean var3) {
      if (var3 && !cfg.getBoolean("events-enabled", true)) {
         SpecialRewards576.no(var0);
      } else {
         ArrayList var4 = new ArrayList<>(selection(var1, var3));
         int var5 = Math.max(1, (var4.size() + 27) / 28);
         var2 = Math.max(0, Math.min(var5 - 1, var2));
         Furniture611.Menu var6 = new Furniture611.Menu(var0, var3 ? "EVENT" : "SHOP");
         var6.family = var1;
         var6.page = var2;
         var6.inv = Bukkit.createInventory(var6, 54, heading(var0, var3 ? "Eventmöbel" : "Normale Möbel", 61553));
         var6.inv.setItem(0, icon("back_arrow", "&cZurück zur Übersicht"));
         tokenAreas(var6);

         for (int var7 = 0; var7 < 28 && var2 * 28 + var7 < var4.size(); var7++) {
            Furniture611.Def var8 = (Furniture611.Def)var4.get(var2 * 28 + var7);
            ItemStack var9 = item(var8.id, false);
            ItemMeta var10 = var9.getItemMeta();
            var10.lore(
               List.of(SpecialRewards576.text(price(var8) < 0 ? "&8► &cPreis noch nicht festgelegt" : "&8► &fPreis: &#5645BC" + price(var8) + " Möbeltokens"))
            );
            var9.setItemMeta(var10);
            int var11 = 10 + var7 / 7 * 9 + var7 % 7;
            var6.inv.setItem(var11, var9);
            var6.actions.put(var11, var8.id);
         }

         var6.inv.setItem(47, icon("crate_arrow_left", var2 > 0 ? "&7Zur " + var2 + ". Seite" : "&c&m«"));
         var6.inv.setItem(49, sortIcon(var1, var3));
         var6.inv.setItem(51, icon("crate_arrow_right", var2 + 1 < var5 ? "&7Zur " + (var2 + 2) + ". Seite" : "&c&m»"));
         var0.openInventory(var6.inv);
      }
   }

   static ItemStack sortIcon(String var0, boolean var1) {
      ArrayList var2 = new ArrayList();

      for (String var4 : families(var1)) {
         var2.add((var4.equals(var0) ? "&8► &b" : "&8• &7") + familyName(var4));
      }

      return icon("transparent_slot", "&eSortiere Möbelstücke nach...", var2.toArray(new String[0]));
   }

   static List<String> families(boolean var0) {
      return var0
         ? List.of("", "valentine", "summer", "halloween", "winter", "plush")
         : List.of("", "countryhouse", "japanese", "bathroom", "city", "plants", "kitchen", "gaming");
   }

   static String familyName(String var0) {
      return switch (var0) {
         case "countryhouse" -> "Landhaus";
         case "japanese" -> "Japanisch";
         case "bathroom" -> "Badezimmer";
         case "city" -> "Stadtbau";
         case "plants" -> "Garten";
         case "kitchen" -> "Küche";
         case "gaming" -> "Gaming";
         case "valentine" -> "Valentinstag";
         case "summer" -> "Sommer";
         case "halloween" -> "Halloween";
         case "winter" -> "Winter";
         case "plush" -> "Plüschmöbel";
         default -> "Alle";
      };
   }

   static void confirm(Player var0, String var1) {
      if (var1.equals("gaming/rgb_corner")) {
         SpecialRewards576.no(var0);
      } else {
         Furniture611.Def var2 = catalog.get(var1);
         if (var2 != null && price(var2) >= 0) {
            if (balance(var0) < price(var2)) {
               poor(var0);
            } else {
               Furniture611.Menu var3 = new Furniture611.Menu(var0, "BUY");
               var3.item = var1;
               var3.inv = Bukkit.createInventory(var3, 9, heading(var0, "Möbelstück kaufen?", 61472));

               for (int var4 = 0; var4 < 4; var4++) {
                  var3.inv.setItem(var4, icon("transparent_slot", "&cMöbelstück nicht kaufen"));
               }

               ItemStack var7 = item(var1, false);
               ItemMeta var5 = var7.getItemMeta();
               var5.lore(List.of(SpecialRewards576.text("&8► &7Preis: &#5645BC" + price(var2) + " Möbel Tokens")));
               var7.setItemMeta(var5);
               var3.inv.setItem(4, var7);

               for (int var6 = 5; var6 < 9; var6++) {
                  var3.inv.setItem(var6, icon("transparent_slot", "&aMöbelstück kaufen", "&8► &fPreis: &#5645BC" + price(var2) + " Möbeltokens"));
               }

               var3.inv.setItem(2, icon("decline_flat", "&cMöbelstück nicht kaufen"));
               var3.inv.setItem(6, icon("confirm_flat", "&aMöbelstück kaufen", "&8► &fPreis: &#5645BC" + price(var2) + " Möbeltokens"));
               var0.openInventory(var3.inv);
            }
         } else {
            SpecialRewards576.no(var0);
         }
      }
   }

   static void buy(Player var0, Furniture611.Menu var1) throws Exception {
      if (!var1.decided) {
         if (var1.item.equals("gaming/rgb_corner")) {
            SpecialRewards576.no(var0);
         } else {
            Furniture611.Def var2 = catalog.get(var1.item);
            if (var2 != null && price(var2) >= 0) {
               ItemStack var3 = item(var2.id, false);
               if (!Crates555.room(var0, List.of(var3))) {
                  SpecialRewards576.no(var0);
               } else if (balance(var0) < price(var2)) {
                  poor(var0);
               } else {
                  var1.decided = true;
                  change(var0, -price(var2));
                  HashMap var4 = var0.getInventory().addItem(new ItemStack[]{var3});
                  if (!var4.isEmpty()) {
                     change(var0, price(var2));
                     var1.decided = false;
                     SpecialRewards576.no(var0);
                  } else {
                     var0.saveData();
                     var0.closeInventory();
                     SpecialRewards576.title(var0, "&eArtikel gekauft!", "&8► " + label(var2));
                     var0.playSound(var0.getLocation(), "entity.player.levelup", 0.6F, 1.0F);
                  }
               }
            }
         }
      }
   }

   static void teleport(Player var0) {
      World var1 = Bukkit.getWorld(cfg.getString("showroom.world", "Ikea"));
      if (var1 == null) {
         SpecialRewards576.no(var0);
         var0.sendMessage(SpecialRewards576.text("&cDas Möbelhaus ist gerade nicht verfügbar."));
      } else {
         var0.closeInventory();
         if (var0.teleport(showroom(var1))) {
            SpecialRewards576.title(var0, "&#5646BE&l►", "&7&oZum Möbelhaus teleportiert...");
            var0.playSound(var0.getLocation(), "entity.enderman.teleport", 1.0F, 1.0F);
         }
      }
   }

   static Location showroom(World var0) {
      YamlConfiguration var1 = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "portals.yml"));

      for (String var3 : var1.getKeys(true)) {
         if (var3.endsWith(".teleport")) {
            String[] var4 = var1.getString(var3, "").split(";");
            if (var4.length >= 6 && var4[0].equalsIgnoreCase(var0.getName())) {
               try {
                  return new Location(
                     var0,
                     Double.parseDouble(var4[1]),
                     Double.parseDouble(var4[2]),
                     Double.parseDouble(var4[3]),
                     Float.parseFloat(var4[4]),
                     Float.parseFloat(var4[5])
                  );
               } catch (NumberFormatException var6) {
               }
            }
         }
      }

      return var0.getSpawnLocation();
   }

   static String lightKey(Block var0) {
      return var0.getWorld().getUID() + ":" + var0.getX() + ":" + var0.getY() + ":" + var0.getZ();
   }

   static Block lightBlock(Furniture611.Placed var0) {
      return var0.at().getBlock().getRelative(BlockFace.UP);
   }

   static void light(Furniture611.Placed var0) {
      if (var0.exhibition) {
         var0.level = 15;
      }

      if (var0.at() != null) {
         Furniture611.Def var1 = catalog.get(var0.type);
         if (var1 != null && var1.light) {
            Block var2 = lightBlock(var0);
            String var3 = lightKey(var2);
            if (var0.level <= 0) {
               if (var0.id.equals(lights.get(var3)) && var2.getType() == Material.LIGHT) {
                  var2.setType(Material.AIR, false);
               }

               lights.remove(var3, var0.id);
               var0.lit = false;
            } else if (var2.getType().isAir() || var2.getType() == Material.LIGHT && (var0.lit || var0.id.equals(lights.get(var3)))) {
               if (!lights.containsKey(var3) || var0.id.equals(lights.get(var3))) {
                  Light var4 = (Light)Bukkit.createBlockData(Material.LIGHT);
                  var4.setLevel(var0.level);
                  var2.setBlockData(var4, false);
                  lights.put(var3, var0.id);
                  var0.lit = true;
               }
            }
         }
      }
   }

   static List<Furniture611.Hit> rotatedHits(String var0, float var1) {
      ArrayList var2 = new ArrayList();
      double var3 = Math.toRadians(var1 + 180.0F);
      double var5 = Math.cos(var3);
      double var7 = Math.sin(var3);
      double var9 = Math.abs(var5) + Math.abs(var7);

      for (Furniture611.Hit var12 : hitboxes.getOrDefault(var0, List.of())) {
         int var13 = Math.max(1, (int)Math.ceil(var12.width / 0.25));
         float var14 = var12.width / var13;

         for (int var15 = 0; var15 < var13; var15++) {
            for (int var16 = 0; var16 < var13; var16++) {
               double var17 = (var12.x - var12.width / 2.0F + (var15 + 0.5) * var14) * horizontalScale(catalog.get(var0));
               double var19 = (var12.z - var12.width / 2.0F + (var16 + 0.5) * var14) * depthScale(catalog.get(var0));
               var2.add(
                  new Furniture611.Hit(
                     (float)(var17 * var5 - var19 * var7),
                     var12.y * verticalScale(catalog.get(var0)),
                     (float)(var17 * var7 + var19 * var5),
                     (float)(var14 * Math.min(1.0F, depthScale(catalog.get(var0))) * var9),
                     var12.height * verticalScale(catalog.get(var0))
                  )
               );
            }
         }
      }

      return var2;
   }

   static void spawn(Furniture611.Placed var0) {
      Location var1 = var0.at();
      if (var1 != null && var1.getWorld().isChunkLoaded(var1.getBlockX() >> 4, var1.getBlockZ() >> 4)) {
         Furniture611.Def var2 = catalog.get(visualType(var0));
         if (var2 != null) {
            despawn(var0.id);
            ArrayList var3 = new ArrayList();
            ItemDisplay var4 = (ItemDisplay)var1.getWorld()
               .spawn(
                  var1,
                  ItemDisplay.class,
                  var2x -> {
                     var2x.setPersistent(false);
                     var2x.setInvulnerable(true);
                     var2x.setGravity(false);
                     var2x.setItemStack(item(visualType(var0), false));
                     var2x.setItemDisplayTransform(ItemDisplayTransform.NONE);
                     var2x.setTransformation(
                        new Transformation(
                           new Vector3f(0.0F, (float)((0.5F - var2.minY / 16.0F) * scale(var2) * verticalScale(var2) + lift(var2) * scale(var2)), 0.0F),
                           new Quaternionf(),
                           new Vector3f(scale(var2) * horizontalScale(var2), scale(var2) * verticalScale(var2), scale(var2) * depthScale(var2)),
                           new Quaternionf()
                        )
                     );
                     var2x.setTeleportDuration(2);
                     var2x.setGlowing(false);
                     var2x.setGlowColorOverride(org.bukkit.Color.LIME);
                     var2x.addScoreboardTag("tpod_furniture611");
                     var2x.getPersistentDataContainer().set(key("furniture-record"), PersistentDataType.STRING, var0.id.toString());
                  }
               );
            var3.add(var4);

            for (Furniture611.Hit var6 : rotatedHits(visualType(var0), var0.yaw)) {
               double var7 = var6.x;
               double var9 = var6.z;
               Interaction var11 = (Interaction)var1.getWorld()
                  .spawn(
                     var1.clone().add(var7 * scale(var2), var6.y * scale(var2) + lift(var2) * scale(var2), var9 * scale(var2)), Interaction.class, var3x -> {
                        var3x.setPersistent(false);
                        var3x.setInvulnerable(true);
                        var3x.setInteractionWidth(var6.width * scale(var2));
                        var3x.setInteractionHeight(var6.height * scale(var2));
                        var3x.setResponsive(true);
                        var3x.getPersistentDataContainer().set(key("furniture-record"), PersistentDataType.STRING, var0.id.toString());
                        var3x.addScoreboardTag("tpod_furniture611");
                     }
                  );
               var3.add(var11);
            }

            visuals.put(var0.id, var3);
            light(var0);
         }
      }
   }

   static void despawn(UUID var0) {
      FurnitureSeats613.remove(var0);
      List var1 = visuals.remove(var0);
      if (var1 != null) {
         for (Entity var3 : var1) {
            var3.remove();
         }
      }
   }

   static void save() throws Exception {
      YamlConfiguration var0 = new YamlConfiguration();

      for (Furniture611.Placed var2 : placed.values()) {
         String var3 = "placed." + var2.id + ".";
         var0.set(var3 + "owner", var2.owner.toString());
         var0.set(var3 + "world", var2.world.toString());
         var0.set(var3 + "type", var2.type);
         var0.set(var3 + "x", var2.x);
         var0.set(var3 + "y", var2.y);
         var0.set(var3 + "z", var2.z);
         var0.set(var3 + "yaw", var2.yaw);
         var0.set(var3 + "exhibition", var2.exhibition);
         var0.set(var3 + "light", var2.level);
         var0.set(var3 + "corner", var2.corner);
         var0.set(var3 + "light-owned", var2.lit);
      }

      LuxuryAccounts582.atomic(var0, recordsPath);
   }

   static void place(Player var0, Block var1, Block var2, ItemStack var3) throws Exception {
      if (var1.getWorld().getName().toLowerCase(Locale.ROOT).startsWith("farmwelt")) {
         var0.sendMessage(SpecialRewards576.text("&cIn der Farmwelt kannst du keine Möbel platzieren."));
         SpecialRewards576.no(var0);
      } else {
         String var4 = kind(var3);
         Furniture611.Def var5 = catalog.get(var4);
         if (var5 != null
            && (
               var2.getType().isSolid()
                  || var2.getType().name().endsWith("_CARPET")
                  || var4.equals("japanese/flower_candle") && var2.getType() == Material.LILY_PAD
            )
            && (var1.getType().isAir() || var1.getType().name().endsWith("_CARPET"))
            && var0.getGameMode() != GameMode.SPECTATOR) {
            BlockFace var6 = var2.getFace(var1);
            if (var6 != null) {
               boolean var7 = wallType(var4) && var6 != BlockFace.UP && var6 != BlockFace.DOWN;
               boolean var8 = ceilingType(var4) && var6 == BlockFace.DOWN;
               if (!var4.equals("kitchen/extractor_hood") || var8) {
                  if (var6 == BlockFace.UP || var7 || var8) {
                     double var9 = var1.getY();
                     float var11 = Math.round((var0.getLocation().getYaw() + 180.0F) / 45.0F) * 45;
                     double var12 = var1.getX() + 0.5;
                     double var14 = var1.getZ() + 0.5;
                     if (var6 == BlockFace.UP && var2.getType().name().endsWith("_CARPET")) {
                        var9 = var2.getY() + 0.0625;
                     }

                     if (var6 == BlockFace.UP && var2.getType() == Material.LILY_PAD) {
                        var9 = var2.getY() + 0.015625;
                     }

                     if (var8) {
                        var9 = var2.getY() - (var5.height * verticalScale(var5) + lift(var5)) * scale(var5);
                     }

                     if (var7) {
                        var11 = switch (var6) {
                           case NORTH -> 0.0F;
                           case EAST -> 90.0F;
                           case SOUTH -> 180.0F;
                           case WEST -> 270.0F;
                           default -> var11;
                        };
                        if (wallCabinet(var5)) {
                           var11 = (var11 + 180.0F) % 360.0F;
                        }

                        List var16 = rotatedHits(var4, var11);
                        double var17 = var16.stream().mapToDouble(var0x -> var0x.x - var0x.width / 2.0F).min().orElse(-0.5) * scale(var5);
                        double var19 = var16.stream().mapToDouble(var0x -> var0x.x + var0x.width / 2.0F).max().orElse(0.5) * scale(var5);
                        double var21 = var16.stream().mapToDouble(var0x -> var0x.z - var0x.width / 2.0F).min().orElse(-0.5) * scale(var5);
                        double var23 = var16.stream().mapToDouble(var0x -> var0x.z + var0x.width / 2.0F).max().orElse(0.5) * scale(var5);
                        switch (var6) {
                           case NORTH:
                              var14 = var2.getZ() - var23 - 0.005;
                              break;
                           case EAST:
                              var12 = var2.getX() + 1 - var17 + 0.005;
                              break;
                           case SOUTH:
                              var14 = var2.getZ() + 1 - var21 + 0.005;
                              break;
                           case WEST:
                              var12 = var2.getX() - var19 - 0.005;
                        }
                     }

                     double var27 = var12;
                     double var18 = var9;
                     double var20 = var14;
                     boolean var22 = exhibition(var3);
                     if (!var22 || Features607.admin(var0)) {
                        if (!SpecialRewards576.plotWorld(var1.getWorld()) || OwnHolograms576.owned(var0, var1.getLocation()) || Features607.admin(var0)) {
                           if (!placed.values()
                              .stream()
                              .anyMatch(
                                 var7x -> var7x.world.equals(var1.getWorld().getUID())
                                    && Math.abs(var7x.x - var27) < 0.2
                                    && Math.abs(var7x.z - var20) < 0.2
                                    && Math.abs(var7x.y - var18) < 0.2
                              )) {
                              BlockState var28 = var1.getState();
                              if (ExpertSystems580.mayPlace(var0, var1, Material.BARRIER, var3, var2)) {
                                 var28.update(true, false);
                                 Furniture611.Placed var24 = new Furniture611.Placed();
                                 var24.id = UUID.randomUUID();
                                 var24.owner = var0.getUniqueId();
                                 var24.world = var1.getWorld().getUID();
                                 var24.type = var4;
                                 var24.x = var12;
                                 var24.y = var9;
                                 var24.z = var14;
                                 var24.yaw = var11;
                                 var24.exhibition = var22;
                                 placed.put(var24.id, var24);

                                 try {
                                    save();
                                    if (var0.getGameMode() != GameMode.CREATIVE) {
                                       SpecialRewards576.consume(var0);
                                    }

                                    var0.saveData();
                                    spawn(var24);
                                    save();
                                    var0.playSound(var24.at(), "block.wood.place", 0.7F, 1.0F);
                                 } catch (Exception var26) {
                                    placed.remove(var24.id);
                                    despawn(var24.id);
                                    throw var26;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   static void remove(Player var0, Furniture611.Placed var1) throws Exception {
      if (!var1.owner.equals(var0.getUniqueId()) && !Features607.admin(var0)) {
         SpecialRewards576.no(var0);
      } else if (!var1.exhibition || Features607.admin(var0)) {
         ItemStack var2 = item(var1.type, var1.exhibition);
         if (!Crates555.room(var0, List.of(var2))) {
            SpecialRewards576.no(var0);
         } else {
            placed.remove(var1.id);

            try {
               save();
            } catch (Exception var4) {
               placed.put(var1.id, var1);
               throw var4;
            }

            despawn(var1.id);
            var1.level = 0;
            light(var1);
            var0.getInventory().addItem(new ItemStack[]{var2});
            var0.saveData();
            SpecialRewards576.title(var0, label(catalog.get(var1.type)), "&7&oaufgesammelt...");
            var0.playSound(var0.getLocation(), "entity.item.pickup", 0.5F, 1.0F);
         }
      }
   }

   static Object editorAction(Player var0, Furniture611.Placed var1, boolean var2, boolean var3) throws Exception {
      Object var4 = ProxyGuard497.create(
         Class.forName("io.papermc.paper.registry.data.dialog.action.DialogActionCallback").getClassLoader(),
         new Class[]{Class.forName("io.papermc.paper.registry.data.dialog.action.DialogActionCallback")},
         (var4x, var5x, var6) -> {
            if (!var5x.getName().equals("accept")) {
               return PlayerSystems479.objectMethod(var4x, var5x, var6);
            }

            if (var6[1] instanceof Player var7 && var7.getUniqueId().equals(var0.getUniqueId())) {
               Float var10 = (Float)Vote552.call(var6[0], "getFloat", "light");
               Float var9 = (Float)Vote552.call(var6[0], "getFloat", "rotation");
               SpecialRewards576.later(() -> {
                  if (placed.get(var1.id) == var1 && (var1.owner.equals(var7.getUniqueId()) || Features607.admin(var7))) {
                     boolean var6x = var2;
                     if (var10 != null) {
                        var1.level = Math.max(0, Math.min(15, Math.round(var10)));
                     }

                     if (var9 != null) {
                        float var7x = Math.round(var9 / 45.0F) * 45;
                        if (var7x != var1.yaw) {
                           var6x = true;
                        }

                        var1.yaw = var7x;
                     }

                     if (var2) {
                        var1.corner = !var1.corner;
                     }

                     if (var6x) {
                        spawn(var1);
                     } else {
                        light(var1);
                     }

                     save();
                     if (!var3) {
                        adjust(var7, var1);
                     }
                  }
               });
            }

            return null;
         }
      );
      Object var5 = Vote552.stat("net.kyori.adventure.text.event.ClickCallback$Options", "builder");
      Vote552.call(var5, "uses", 1);
      Vote552.call(var5, "lifetime", Duration.ofMinutes(5L));
      return Vote552.stat("io.papermc.paper.registry.data.dialog.action.DialogAction", "customClick", var4, Vote552.call(var5, "build"));
   }

   static void adjust(Player var0, Furniture611.Placed var1) throws Exception {
      Object var2 = Vote552.stat(
         "io.papermc.paper.registry.data.dialog.ActionButton", "create", SpecialRewards576.text("Schließen"), null, 150, editorAction(var0, var1, false, true)
      );
      ArrayList var3 = new ArrayList();
      var3.add(
         Vote552.stat(
            "io.papermc.paper.registry.data.dialog.input.DialogInput",
            "numberRange",
            "light",
            200,
            SpecialRewards576.text("Lichtlevel"),
            "%s: %s",
            0.0F,
            15.0F,
            (float)var1.level,
            1.0F
         )
      );
      var3.add(
         Vote552.stat(
            "io.papermc.paper.registry.data.dialog.input.DialogInput",
            "numberRange",
            "rotation",
            200,
            SpecialRewards576.text("Rotation"),
            "%s: %s",
            0.0F,
            360.0F,
            var1.yaw == 360.0F ? 360.0F : (var1.yaw % 360.0F + 360.0F) % 360.0F,
            45.0F
         )
      );
      Object var4;
      if (var1.type.equals("gaming/rgb_straight")) {
         Object var5 = Vote552.stat(
            "io.papermc.paper.registry.data.dialog.ActionButton",
            "create",
            SpecialRewards576.text("Möbeltyp: " + (var1.corner ? rainbow("Ecke") : "&aStandard")),
            null,
            225,
            editorAction(var0, var1, true, false)
         );
         var4 = Vote552.stat("io.papermc.paper.registry.data.dialog.type.DialogType", "multiAction", List.of(var5), var2, 1);
      } else {
         var4 = Vote552.stat("io.papermc.paper.registry.data.dialog.type.DialogType", "notice", var2);
      }

      Settings536.showInputs(var0, label(catalog.get(var1.type)), List.of(), var4, var3);
   }

   static Furniture611.Placed find(Entity var0) {
      String var1 = (String)var0.getPersistentDataContainer().get(key("furniture-record"), PersistentDataType.STRING);
      return var1 == null ? null : placed.get(UUID.fromString(var1));
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void use(PlayerInteractEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND && var1.getAction().isRightClick() && var1.getClickedBlock() != null && !kind(var1.getItem()).isEmpty()) {
         var1.setCancelled(true);

         try {
            place(var1.getPlayer(), var1.getClickedBlock().getRelative(var1.getBlockFace()), var1.getClickedBlock(), var1.getItem().clone());
         } catch (Exception var3) {
            error(var3);
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void click(PlayerInteractEntityEvent var1) {
      Furniture611.Placed var2 = find(var1.getRightClicked());
      if (var2 != null) {
         var1.setCancelled(true);
         if (var1.getHand() == EquipmentSlot.HAND) {
            Player var3 = var1.getPlayer();

            try {
               if (var2.exhibition) {
                  var3.playSound(var3.getLocation(), "entity.villager.trade", 1.0F, 1.0F);
                  confirm(var3, var2.type);
                  return;
               }

               if ((!var3.isSneaking() || FurnitureSeats613.binType(var2.type)) && FurnitureSeats613.use(var3, var2, var1.getRightClicked().getLocation())) {
                  return;
               }

               if (!var2.owner.equals(var3.getUniqueId()) && !Features607.admin(var3)) {
                  return;
               }

               if (catalog.get(var2.type).light) {
                  adjust(var3, var2);
               }
            } catch (Exception var5) {
               error(var5);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void damage(EntityDamageByEntityEvent var1) {
      Furniture611.Placed var2 = find(var1.getEntity());
      if (var2 != null) {
         var1.setCancelled(true);
         if (var1.getDamager() instanceof Player var3) {
            try {
               remove(var3, var2);
            } catch (Exception var5) {
               error(var5);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void attack(PrePlayerAttackEntityEvent var1) {
      Furniture611.Placed var2 = find(var1.getAttacked());
      if (var2 != null) {
         var1.setCancelled(true);
         SpecialRewards576.later(() -> {
            if (placed.get(var2.id) == var2) {
               remove(var1.getPlayer(), var2);
            }
         });
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void menu(InventoryClickEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof Furniture611.Menu var2 && var1.getWhoClicked() instanceof Player var3) {
         var1.setCancelled(true);
         if (var2.owner.equals(var3.getUniqueId())
            && var1.getRawSlot() >= 0
            && var1.getRawSlot() < var2.inv.getSize()
            && var1.getClick() != ClickType.NUMBER_KEY
            && var1.getClick() != ClickType.DOUBLE_CLICK) {
            int var9 = var1.getRawSlot();

            try {
               if (var2.mode.equals("MAIN")) {
                  if (var9 >= 3 && var9 <= 5) {
                     return;
                  }

                  if (category(var9) == 0) {
                     clickSound(var3);
                     shop(var3, "", 0, false);
                  } else if (category(var9) == 1) {
                     shop(var3, "", 0, true);
                  } else if (var9 >= 46 && var9 <= 52) {
                     teleport(var3);
                  }
               } else if (var2.mode.equals("BUY")) {
                  if (var9 < 4) {
                     clickSound(var3);
                     var3.closeInventory();
                  } else if (var9 > 4) {
                     buy(var3, var2);
                  }
               } else if (var9 == 0) {
                  clickSound(var3);
                  main(var3);
               } else if (var9 == 49) {
                  clickSound(var3);
                  List var5 = families(var2.mode.equals("EVENT"));
                  int var6 = var5.indexOf(var2.family);
                  shop(var3, (String)var5.get(Math.floorMod(var6 + (var1.isRightClick() ? -1 : 1), var5.size())), 0, var2.mode.equals("EVENT"));
               } else if (var9 != 47 && var9 != 51) {
                  if (var2.actions.containsKey(var9)) {
                     clickSound(var3);
                     confirm(var3, var2.actions.get(var9));
                  }
               } else {
                  int var10 = var2.page + (var9 == 47 ? -1 : 1);
                  int var11 = Math.max(1, (selection(var2.family, var2.mode.equals("EVENT")).size() + 27) / 28);
                  if (var10 >= 0 && var10 < var11) {
                     clickSound(var3);
                     shop(var3, var2.family, var10, var2.mode.equals("EVENT"));
                  } else {
                     SpecialRewards576.no(var3);
                  }
               }
            } catch (Exception var7) {
               error(var7);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof Furniture611.Menu) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void held(PlayerItemHeldEvent var1) {
      for (ItemStack var5 : var1.getPlayer().getInventory().getStorageContents()) {
         refreshName(var5);
      }
   }

   static void refreshName(ItemStack var0) {
      String var1 = kind(var0);
      Furniture611.Def var2 = catalog.get(var1);
      if (var2 != null) {
         ItemMeta var3 = var0.getItemMeta();
         var3.displayName(SpecialRewards576.text(label(var2)));
         var0.setItemMeta(var3);
      }
   }

   static int removeOrphans() {
      int var0 = 0;

      for (World var2 : Bukkit.getWorlds()) {
         var0 += removeOrphans(var2.getEntities());
      }

      return var0;
   }

   static int removeOrphans(Collection<? extends Entity> var0) {
      int var1 = 0;
      Iterator var2 = var0.iterator();

      while (true) {
         Entity var3;
         while (true) {
            if (!var2.hasNext()) {
               return var1;
            }

            var3 = (Entity)var2.next();
            if (var3.getScoreboardTags().contains("tpod_furniture611") && (var3 instanceof Interaction || var3 instanceof ItemDisplay)) {
               String var4 = (String)var3.getPersistentDataContainer().get(key("furniture-record"), PersistentDataType.STRING);
               if (var4 == null) {
                  if (visuals.values().stream().anyMatch(var1x -> var1x.contains(var3))) {
                     continue;
                  }
                  break;
               } else {
                  try {
                     UUID var5 = UUID.fromString(var4);
                     if (!placed.containsKey(var5) || !visuals.getOrDefault(var5, List.of()).contains(var3)) {
                        break;
                     }
                  } catch (IllegalArgumentException var6) {
                     break;
                  }
               }
            }
         }

         var3.remove();
         var1++;
      }
   }

   @EventHandler
   public void loaded(ChunkLoadEvent var1) {
      Bukkit.getScheduler().runTask(plugin, () -> {
         if (var1.getChunk().isLoaded()) {
            removeOrphans(Arrays.asList(var1.getChunk().getEntities()));
         }
      });
   }

   static void refresh() {
      for (Furniture611.Placed var1 : placed.values()) {
         Location var2 = var1.at();
         if (var2 != null) {
            if (!var2.getWorld().isChunkLoaded(var2.getBlockX() >> 4, var2.getBlockZ() >> 4)) {
               despawn(var1.id);
            } else if (!visuals.containsKey(var1.id) || visuals.get(var1.id).stream().anyMatch(var0 -> !var0.isValid())) {
               spawn(var1);
            }
         }
      }
   }

   static void error(Exception var0) {
      plugin.getLogger().log(Level.WARNING, "Möbelsystem", var0);
   }

   static List<ItemStack> exhibitionKits() {
      ArrayList var0 = new ArrayList();
      ArrayList var1 = new ArrayList<>(catalog.values());

      for (byte var2 = 0; var2 < var1.size(); var2 += 27) {
         ItemStack var3 = new ItemStack(Material.PURPLE_SHULKER_BOX);
         BlockStateMeta var4 = (BlockStateMeta)var3.getItemMeta();
         ShulkerBox var5 = (ShulkerBox)var4.getBlockState();

         for (int var6 = 0; var6 < 27 && var2 + var6 < var1.size(); var6++) {
            var5.getInventory().setItem(var6, item(((Furniture611.Def)var1.get(var2 + var6)).id, false));
         }

         var4.setBlockState(var5);
         var4.displayName(SpecialRewards576.text("&#5645BC&lMöbelkiste &8[&7" + (var2 / 27 + 1) + "/" + (var1.size() + 26) / 27 + "&8]"));
         var4.lore(List.of(SpecialRewards576.text("&8► &7Normale Möbel zum Platzieren und Benutzen.")));
         var3.setItemMeta(var4);
         var0.add(var3);
      }

      return var0;
   }

   static void giveAll(Player var0) {
      if (!cfg.getBoolean("admin-giveall-enabled", true)) {
         var0.sendMessage(SpecialRewards576.text("&cDer Möbel-Giveall-Befehl ist deaktiviert."));
      } else {
         List var1 = exhibitionKits();
         if (!Crates555.room(var0, var1)) {
            var0.sendMessage(SpecialRewards576.text("&cDu benötigst " + var1.size() + " freie Inventarplätze für die Möbelkisten."));
            SpecialRewards576.no(var0);
         } else {
            var0.getInventory().addItem(var1.toArray(ItemStack[]::new));
            var0.saveData();
            var0.sendMessage(SpecialRewards576.text("&8► &aAlle " + catalog.size() + " Möbel wurden dir in &e" + var1.size() + " Shulkerkisten &agegeben."));
         }
      }
   }

   static float shipped618(String var0) {
      return switch (var0) {
         case "japanese/dragon_statue" -> 0.9F;
         case "city/excavator" -> 1.4F;
         case "bathroom/black_shower", "bathroom/white_shower" -> 1.25F;
         case "city/street_light" -> 2.1F;
         case "city/ship_container" -> 1.75F;
         case "city/fountain" -> 1.5F;
         case "city/pylons" -> 0.8F;
         case "countryhouse/wheel_barrow" -> 1.15F;
         case "gaming/mixel_box_controller", "gaming/mixel_station_controlller" -> 0.6F;
         case "bathroom/black_toilet_paper_stand", "bathroom/white_toilet_paper_stand" -> 0.5F;
         default -> 1.0F;
      };
   }

   static void migrateDefaults() {
      if (cfg.getInt("sign-size-version", 0) < 621) {
         for (String var1 : List.of("city.stop_sign", "city.construction_sign")) {
            String var2 = "items." + var1 + ".scale";
            if (Math.abs(cfg.getDouble(var2, 1.7) - 1.7) < 0.001) {
               cfg.set(var2, 1.5);
            }
         }

         cfg.set("sign-size-version", 621);
      }

      if (cfg.getInt("defaults-version", 0) < 618) {
         for (Furniture611.Def var17 : catalog.values()) {
            String var23 = "items." + var17.id.replace('/', '.');
            double var3 = cfg.getDouble(var23 + ".scale", oldScale(var17.id));
            if (!cfg.contains(var23 + ".scale") || Math.abs(var3 - oldScale(var17.id)) < 1.0E-4) {
               cfg.set(var23 + ".scale", referenceScale(var17));
            }
         }

         cfg.set("events-enabled", true);
         cfg.set("defaults-version", 618);
      }

      if (cfg.getInt("prices-version", 0) < 618) {
         for (Furniture611.Def var18 : catalog.values()) {
            if (var18.id.equals("city/palette_empty")
               || var18.id.equals("city/palette_stones")
               || var18.family.equals("kitchen") && (var18.id.startsWith("kitchen/element_") || var18.id.equals("kitchen/oven"))) {
               cfg.set("items." + var18.id.replace('/', '.') + ".price", var18.price);
            }
         }

         cfg.set("prices-version", 618);
      }

      if (cfg.getInt("adjustments-version", 0) < 619) {
         for (Furniture611.Def var19 : catalog.values()) {
            String var24 = "items." + var19.id.replace('/', '.') + ".scale";
            if (!cfg.contains(var24) || Math.abs(cfg.getDouble(var24, shipped618(var19.id)) - shipped618(var19.id)) < 1.0E-4) {
               cfg.set(var24, referenceScale(var19));
            }
         }

         String var13 = "items.summer.park_trash_can.price";
         if (cfg.getInt(var13, -1) < 0) {
            cfg.set(var13, 100);
         }

         cfg.set("adjustments-version", 619);
      }

      if (cfg.getInt("adjustments-version", 0) < 620) {
         for (Furniture611.Def var20 : catalog.values()) {
            String var25 = "items." + var20.id.replace('/', '.') + ".scale";

            double var27 = switch (var20.id) {
               case "city/excavator" -> 2.8;
               case "city/stop_sign", "city/construction_sign", "japanese/standing_lamp" -> 2.0;
               case "summer/park_street_lantern" -> 3.0;
               default -> referenceScale(var20);
            };
            if (Math.abs(cfg.getDouble(var25, var27) - var27) < 0.001) {
               cfg.set(var25, referenceScale(var20));
            }
         }

         cfg.set("items.summer.park_street_lantern.price", 100);

         for (Furniture611.Placed var21 : placed.values()) {
            if (var21.exhibition && catalog.get(var21.type) != null && catalog.get(var21.type).light) {
               var21.level = 15;
            }
         }

         cfg.set("adjustments-version", 620);
      }

      if (cfg.getInt("reference-prices-version", 0) < 620) {
         try (InputStream var16 = plugin.getResource("furniture620-reference.json")) {
            for (JsonElement var26 : JsonParser.parseReader(new InputStreamReader(var16, StandardCharsets.UTF_8)).getAsJsonArray()) {
               JsonObject var28 = var26.getAsJsonObject();
               String var4 = "items." + var28.get("id").getAsString().replace('/', '.') + ".price";
               int var29 = cfg.getInt(var4, -1);
               if (var29 < 0 || var29 == var28.get("previousPrice").getAsInt()) {
                  cfg.set(var4, var28.get("price").getAsInt());
               }
            }
         } catch (Exception var9) {
            throw new IllegalStateException(var9);
         }

         cfg.set("reference-prices-version", 620);
      }
   }

   static void install(JavaPlugin var0) {
      if (listener == null) {
         plugin = var0;

         try {
            recordsPath = var0.getDataFolder().toPath().resolve("furniture/placed.yml");
            Path var1 = var0.getDataFolder().toPath().resolve("furniture/config.yml");
            cfg = YamlConfiguration.loadConfiguration(var1.toFile());
            cfg.addDefault("events-enabled", false);
            cfg.addDefault("admin-giveall-enabled", true);
            cfg.addDefault("show-unpriced", false);
            cfg.addDefault("showroom.world", "Ikea");
            cfg.options().copyDefaults(true);
            LuxuryAccounts582.atomic(cfg, var1);

            try (InputStreamReader var2 = new InputStreamReader(var0.getResource("furniture611.json"), StandardCharsets.UTF_8)) {
               for (JsonElement var4 : JsonParser.parseReader(var2).getAsJsonArray()) {
                  JsonObject var5 = var4.getAsJsonObject();
                  Furniture611.Def var6 = new Furniture611.Def(
                     var5.get("id").getAsString(),
                     var5.get("name").getAsString(),
                     var5.get("family").getAsString(),
                     var5.get("price").getAsInt(),
                     var5.get("light").getAsBoolean(),
                     var5.get("width").getAsFloat(),
                     var5.get("height").getAsFloat(),
                     var5.get("minY").getAsFloat()
                  );
                  catalog.put(var6.id, var6);
                  if (var5.has("color")) {
                     cfg.set("items." + var6.id.replace('/', '.') + ".color", var5.get("color").getAsString());
                  }

                  ArrayList var7 = new ArrayList();

                  for (JsonElement var9 : var5.getAsJsonArray("hitboxes")) {
                     JsonArray var10 = var9.getAsJsonArray();
                     var7.add(
                        new Furniture611.Hit(
                           var10.get(0).getAsFloat(),
                           var10.get(1).getAsFloat(),
                           var10.get(2).getAsFloat(),
                           var10.get(3).getAsFloat(),
                           var10.get(4).getAsFloat()
                        )
                     );
                  }

                  hitboxes.put(var6.id, var7);
                  String var34 = "items." + var6.id.replace('/', '.') + ".scale";
                  if (cfg.getInt("reference-scales-version", 0) < 617
                     && referenceScale(var6) != 1.0F
                     && (!cfg.contains(var34) || Math.abs(cfg.getDouble(var34, 1.0) - 1.0) < 1.0E-4)) {
                     cfg.set(var34, referenceScale(var6));
                  }

                  cfg.addDefault("items." + var6.id.replace('/', '.') + ".price", var6.price);
                  if (var6.id.equals("plants/fruit_palm") && cfg.getInt("items.plants.fruit_palm.price", -1) < 0) {
                     cfg.set("items.plants.fruit_palm.price", 100);
                  }
               }
            }

            try (InputStream var17 = var0.getResource("furniture615-prices.json")) {
               if (var17 != null) {
                  for (JsonElement var21 : JsonParser.parseReader(new InputStreamReader(var17, StandardCharsets.UTF_8)).getAsJsonArray()) {
                     JsonObject var24 = var21.getAsJsonObject();
                     String var26 = "items." + var24.get("id").getAsString().replace('/', '.') + ".price";
                     int var30 = cfg.getInt(var26, -1);
                     if (var30 < 0 || var30 == var24.get("old").getAsInt()) {
                        cfg.set(var26, var24.get("price").getAsInt());
                     }
                  }
               }
            }

            migrateDefaults();
            if (!cfg.getBoolean("red-sofa-normal632", false)) {
               cfg.set("items.summer.red_sofa.price", 100);
               cfg.set("red-sofa-normal632", true);
            }

            cfg.set("reference-scales-version", 618);
            cfg.options().copyDefaults(true);
            LuxuryAccounts582.atomic(cfg, var1);
            YamlConfiguration var18 = YamlConfiguration.loadConfiguration(recordsPath.toFile());
            ConfigurationSection var20 = var18.getConfigurationSection("placed");
            if (var20 != null) {
               for (String var25 : var20.getKeys(false)) {
                  String var27 = "placed." + var25 + ".";
                  Furniture611.Placed var31 = new Furniture611.Placed();
                  var31.id = UUID.fromString(var25);
                  var31.owner = UUID.fromString(var18.getString(var27 + "owner"));
                  var31.world = UUID.fromString(var18.getString(var27 + "world"));
                  var31.type = var18.getString(var27 + "type");
                  if (var31.type.equals("plants/garden_table")) {
                     if (var18.getBoolean(var27 + "exhibition")) {
                        continue;
                     }

                     var31.type = "countryhouse/table";
                  }

                  var31.x = var18.getDouble(var27 + "x");
                  var31.y = var18.getDouble(var27 + "y");
                  var31.z = var18.getDouble(var27 + "z");
                  var31.yaw = (float)var18.getDouble(var27 + "yaw");
                  var31.exhibition = var18.getBoolean(var27 + "exhibition");
                  var31.level = var18.getInt(var27 + "light", 15);
                  var31.corner = var18.getBoolean(var27 + "corner", false);
                  var31.lit = var18.getBoolean(var27 + "light-owned");
                  placed.put(var31.id, var31);
               }
            }

            Pets608.cfg.addDefault("grinch-gift.minimum-coins", 250);
            Pets608.cfg.addDefault("grinch-gift.maximum-coins", 1000);
            long var23 = Pets608.cfg.getLong("grinch-gift.cooldown-hours", 24L);
            if (var23 != 168L) {
               ConfigurationSection var28 = LuxuryAccounts582.data.getConfigurationSection("players");
               if (var28 != null) {
                  for (String var35 : var28.getKeys(false)) {
                     String var37 = "players." + var35 + ".grinch-gift-next";
                     long var39 = LuxuryAccounts582.data.getLong(var37, 0L);
                     if (var39 > 0L) {
                        LuxuryAccounts582.data.set(var37, var39 + (168L - var23) * 3600000L);
                     }
                  }
               }

               LuxuryAccounts582.save();
            }

            Pets608.cfg.set("grinch-gift.cooldown-hours", 168);
            Pets608.cfg.options().copyDefaults(true);
            LuxuryAccounts582.atomic(Pets608.cfg, Pets608.config);
            FurnitureSeats613.install(var0);
            Sit614.install(var0);
            FurnitureLook612.start();
            listener = new Furniture611();
            Bukkit.getPluginManager().registerEvents(listener, var0);

            for (String var33 : List.of("furniture", "adminfurniture")) {
               PluginCommand var36 = var0.getCommand(var33);
               if (var36 == null) {
                  throw new IllegalStateException("Befehl fehlt: " + var33);
               }

               var36.setExecutor(
                  (var1x, var2x, var3, var4x) -> {
                     if (var1x instanceof Player var5x) {
                        if (var33.equals("furniture")) {
                           main(var5x);
                           return true;
                        } else if (!Features607.admin(var5x)) {
                           var5x.sendMessage(SpecialRewards576.text("&cDieser Befehl existiert nicht. Nutze /befehle."));
                           return true;
                        } else if (var4x.length == 1 && var4x[0].equalsIgnoreCase("giveall")) {
                           giveAll(var5x);
                           return true;
                        } else if (var4x.length >= 2 && Set.of("give", "display").contains(var4x[0]) && catalog.containsKey(var4x[1])) {
                           var5x.getInventory()
                              .addItem(new ItemStack[]{item(var4x[1], var4x[0].equals("display"))})
                              .values()
                              .forEach(var1xx -> var5x.getWorld().dropItemNaturally(var5x.getLocation(), var1xx));
                           var5x.saveData();
                           return true;
                        } else {
                           var5x.sendMessage(SpecialRewards576.text("&e/adminmöbel giveall oder /adminfurniture <give|display> <Möbel-ID>"));
                           return true;
                        }
                     } else {
                        return true;
                     }
                  }
               );
               var36.setTabCompleter(
                  (var1x, var2x, var3, var4x) -> var33.equals("adminfurniture") && Features607.admin(var1x)
                     ? (
                        var4x.length == 1
                           ? List.of("give", "display", "giveall")
                           : catalog.keySet().stream().filter(var1xx -> var1xx.startsWith(var4x[var4x.length - 1])).toList()
                     )
                     : List.of()
               );
               Bukkit.getCommandMap().getKnownCommands().put(var33, var36);

               for (String var40 : var36.getAliases()) {
                  Bukkit.getCommandMap().getKnownCommands().put(var40, var36);
               }

               var0.getConfig().set("rank-benefits.commands." + var33 + ".minimum-rank", var33.equals("furniture") ? "spieler" : "admin");
               var0.getConfig().set("rank-benefits.commands." + var33 + ".prepared-only", false);
               var0.getConfig().set("rank-benefits.commands." + var33 + ".aliases", var36.getAliases());
            }

            var0.saveConfig();
            Bukkit.getScheduler().runTaskTimer(var0, Furniture611::refresh, 20L, 40L);
            Bukkit.getScheduler().runTaskTimer(var0, BarrierView614::tick, 10L, 10L);
            removeOrphans();
            refresh();
         } catch (Exception var16) {
            var0.getLogger().log(Level.SEVERE, "Möbelsystem konnte nicht geladen werden", var16);
         }
      }
   }

   static void close() {
      Sit614.close();
      FurnitureSeats613.close();
      hitboxes.clear();
      sorting.clear();
      FurnitureLook612.close();

      for (UUID var1 : new ArrayList<>(visuals.keySet())) {
         despawn(var1);
      }

      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      placed.clear();
      catalog.clear();
      lights.clear();
      plugin = null;
   }

   record Def(String id, String name, String family, int price, boolean light, float width, float height, float minY) {
   }

   record Hit(float x, float y, float z, float width, float height) {
   }

   static class Menu implements InventoryHolder {
      Inventory inv;
      UUID owner;
      String mode;
      String family = "";
      int page;
      String item;
      boolean decided;
      Map<Integer, String> actions = new HashMap<>();

      Menu(Player var1, String var2) {
         this.owner = var1.getUniqueId();
         this.mode = var2;
      }

      public Inventory getInventory() {
         return this.inv;
      }
   }

   static class Placed {
      UUID id;
      UUID owner;
      UUID world;
      String type;
      double x;
      double y;
      double z;
      float yaw;
      boolean exhibition;
      boolean lit;
      boolean corner;
      int level = 15;

      Location at() {
         World var1 = Bukkit.getWorld(this.world);
         return var1 == null ? null : new Location(var1, this.x, this.y, this.z, this.yaw, 0.0F);
      }
   }
}
