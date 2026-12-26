package de.maxzwo.tpodcore;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.profile.PlayerTextures;

final class PremiumShop621 implements Listener {
   static JavaPlugin plugin;
   static PremiumShop621 listener;
   static YamlConfiguration cfg;
   static YamlConfiguration journal;
   static YamlConfiguration onlineOrders;
   static Path configPath;
   static Path journalPath;
   static final Map<String, JsonObject> products = new LinkedHashMap<>();
   static final Set<UUID> busy = new HashSet<>();
   static final List<String> CATS = List.of("ranks", "crates", "boosters", "pets", "bundles", "skins", "tokens");
   static final String[] LABELS = new String[]{
      "&eRÄNGE UND UPGRADES", "&5CRATES", "&dBOOSTER", "&bHAUSTIERE", "&6BÜNDEL", "&eITEM-SKINS", "&#5746BEMÖBELTOKENS"
   };
   static final String[] MATERIALS = new String[]{
      "NETHERITE_UPGRADE_SMITHING_TEMPLATE", "CHEST", "EXPERIENCE_BOTTLE", "PAPER", "CHEST", "ENCHANTED_BOOK", "PAPER"
   };
   static final String BUNDLE_HEAD = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMWFkNjNkZjhiODg4YzNlZGMyYjc1OTQ4MDkyODQ4ZjA3NDc0NDQ5OTQ1NTU1NDllZTUyOGNmOWQ4M2FmZGZlYSJ9fX0=";

   static Component text(String var0) {
      return Pets608.text(var0);
   }

   static String str(JsonObject var0, String var1) {
      return var0.has(var1) ? var0.get(var1).getAsString() : "";
   }

   static int num(JsonObject var0, String var1) {
      return var0.has(var1) ? var0.get(var1).getAsInt() : 0;
   }

   static boolean flag(JsonObject var0, String var1) {
      return var0.has(var1) && var0.get(var1).getAsBoolean();
   }

   static String money(double var0) {
      return Shop536.number(var0);
   }

   static EconomyService eco() {
      return ((TPoDCore)plugin).economy();
   }

   static void save() throws Exception {
      LuxuryAccounts582.atomic(journal, journalPath);
   }

   static void click(Player var0) {
      PetSounds609.click(var0);
   }

   static void no(Player var0) {
      Pets608.no(var0);
   }

   static int price(JsonObject var0) {
      return cfg.getInt("products." + str(var0, "id") + ".price", num(var0, "price"));
   }

   static boolean enabled(JsonObject var0) {
      return !flag(var0, "hidden") && !flag(var0, "blocked") && cfg.getBoolean("products." + str(var0, "id") + ".enabled", true) && price(var0) > 0;
   }

   static int tier(String var0) {
      return switch (var0.toLowerCase(Locale.ROOT)) {
         case "spieler", "default" -> 0;
         case "hero" -> 1;
         case "legend" -> 2;
         case "platin" -> 3;
         default -> 4;
      };
   }

   static String group(Player var0) {
      return RankResolver314.resolve(var0).toLowerCase(Locale.ROOT);
   }

   static List<String> orders(UUID var0) {
      ConfigurationSection var1 = journal.getConfigurationSection("orders");
      return var1 == null
         ? List.of()
         : var1.getKeys(false)
            .stream()
            .filter(var1x -> var0.toString().equals(journal.getString("orders." + var1x + ".player")))
            .sorted(Comparator.<String>comparingLong(var0x -> journal.getLong("orders." + var0x + ".time")).reversed())
            .toList();
   }

   static boolean pending(UUID var0) {
      return orders(var0).stream().anyMatch(var0x -> !journal.getString("orders." + var0x + ".status", "").equals("done"));
   }

   static boolean once(UUID var0, String var1) {
      return orders(var0).stream().anyMatch(var1x -> var1.equals(journal.getString("orders." + var1x + ".product")));
   }

   static Object lp() throws Exception {
      Plugin var0 = Bukkit.getPluginManager().getPlugin("LuckPerms");
      if (var0 != null && var0.isEnabled()) {
         return Class.forName("net.luckperms.api.LuckPermsProvider", true, var0.getClass().getClassLoader()).getMethod("get").invoke(null);
      } else {
         throw new IllegalStateException("LuckPerms fehlt");
      }
   }

   static boolean rankAvailable(String var0) {
      try {
         return Settings503.call(Settings503.call(lp(), "getGroupManager"), "getGroup", var0) != null;
      } catch (Exception var2) {
         return false;
      }
   }

   static String denied(Player var0, JsonObject var1) {
      if (!enabled(var1)) {
         return "&cDieser Artikel ist noch nicht verfügbar.";
      }

      if (!str(var1, "pet").isEmpty() && Pets608.unlocked(var0.getUniqueId(), str(var1, "pet"))) {
         return "&cDu besitzt dieses Haustier bereits!";
      }

      if (flag(var1, "once") && once(var0.getUniqueId(), str(var1, "id"))) {
         return "&cDu kannst diesen Artikel nicht erneut kaufen!";
      }

      String var2 = str(var1, "rank");
      String var3 = str(var1, "requires");
      if (!var2.isEmpty()) {
         if (tier(group(var0)) >= tier(var2)) {
            return "&cDu besitzt diesen oder einen höheren Rang bereits!";
         }

         if (!var3.isEmpty() && !group(var0).equals(var3)) {
            return "&cDieses Upgrade benötigt den Rang " + RankColor446.color(var3) + var3 + "&c.";
         }

         if (!rankAvailable(var2)) {
            return "&cDer Rang ist gerade nicht verfügbar.";
         }
      }

      return "";
   }

   static PremiumShop621.Menu menu(Player var0, String var1, int var2, String var3, int var4, String var5) {
      PremiumShop621.Menu var6 = new PremiumShop621.Menu();
      var6.owner = var0.getUniqueId();
      var6.category = var1;
      var6.page = var2;
      var6.mode = var3;
      var6.inv = Bukkit.createInventory(var6, var4, text(var5));
      return var6;
   }

   static ItemStack item(String var0, String var1, List<String> var2) {
      return BeginnerItems577.named(var0, var1, var2.toArray(String[]::new));
   }

   static ItemStack icon(Player var0, JsonObject var1, boolean var2) throws Exception {
      String var3 = str(var1, "pet");
      String var4 = str(var1, "crate");
      ItemStack var5;
      if (!var3.isEmpty()) {
         var5 = Pets608.icon(var3);
      } else if (!var4.isEmpty()) {
         var5 = Crates555.crateItem(var0, var4, str(var1, "name"), List.of());
         var5.setAmount(Math.max(1, Math.min(64, num(var1, "count"))));
      } else if (num(var1, "tokens") > 0) {
         var5 = BeginnerItems577.currency("moebeltokens", num(var1, "tokens"));
      } else if (!str(var1, "head").isEmpty()) {
         var5 = head(str(var1, "head"), str(var1, "name"), List.of());
      } else {
         var5 = item(str(var1, "material"), str(var1, "name"), List.of());
      }

      ItemMeta var6 = var5.getItemMeta();
      if (str(var1, "category").equals("bundles")) {
         var6.getPersistentDataContainer().set(new NamespacedKey("tpodcore", "shop-bundle-lore"), PersistentDataType.BYTE, (byte)1);
      }

      var6.displayName(var4.isEmpty() ? text(str(var1, "name")) : crateName(var4, num(var1, "count"), false));
      if (!str(var1, "requires").isEmpty()) {
         String var7 = str(var1, "requires");
         String var8 = str(var1, "rank");
         var6.displayName(
            text(
               RankColor446.color(var7)
                  + Character.toUpperCase(var7.charAt(0))
                  + var7.substring(1)
                  + " &8» "
                  + RankColor446.color(var8)
                  + Character.toUpperCase(var8.charAt(0))
                  + var8.substring(1)
            )
         );
      }

      ArrayList var10 = new ArrayList();
      if (!str(var1, "rank").isEmpty() && str(var1, "requires").isEmpty()) {
         var10.addAll(benefits(str(var1, "rank")));
      } else if (var1.has("lore")) {
         for (JsonElement var9 : var1.getAsJsonArray("lore")) {
            var10.add(var9.getAsString());
         }
      }

      if (var2) {
         var10.add("");
         var10.add(" &8• &7Preis: &e" + money(price(var1)) + " TP-Taler");
         var10.add("");
         if (flag(var1, "once")) {
            var10.add(" &8[&b&lℹ&8] &7Dieser Artikel kann nur &61x &7pro");
            var10.add("       &7Spieler gekauft werden!");
            var10.add("");
         }

         String var12 = denied(var0, var1);
         if (var12.contains("besitzt") && !str(var1, "rank").isEmpty()) {
            var10.addAll(List.of("&c► Du kannst diesen Artikel", "  &cnicht kaufen!", "", "&c► Du besitzt diesen Artikel bereits!"));
         } else {
            var10.add(
               !var12.isEmpty()
                  ? var12
                  : (
                     eco().balance(var0.getUniqueId(), var0.getName(), "tp-taler") < price(var1)
                        ? " &8[&c&l!&8] &cDu hast nicht genug Taler!"
                        : "&8► &7&oKlicke, um diesen Artikel zu kaufen."
                  )
            );
         }

         if (!var3.isEmpty() && !var12.contains("besitzt")) {
            var10.add("");
            var10.add(" &8[&bℹ&8] &b&o*Rechtsklick* &7&ofür Vorschau");
         }
      }

      var6.lore(var10.stream().map(var1x -> str(var1, "category").equals("bundles") ? loreLine(var1x) : text(var1x)).toList());
      var6.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS});
      var5.setItemMeta(var6);
      return var5;
   }

   static Component loreLine(String var0) {
      Matcher var1 = Pattern.compile("(\\d+) (Beginner|Expert|Luxus|Plot|Prestige) Crates?").matcher(var0);
      return !var1.find()
         ? text(var0)
         : text(var0.substring(0, var1.start()))
            .append(
               ((TextComponent)Component.text(var1.group(), NamedTextColor.WHITE).decoration(TextDecoration.BOLD, false))
                  .decoration(TextDecoration.ITALIC, false)
            )
            .append(text(var0.substring(var1.end())));
   }

   static List<JsonObject> list(String var0, String var1) {
      return products.values()
         .stream()
         .filter(var0x -> !flag(var0x, "hidden"))
         .filter(var1x -> str(var1x, "category").equals(var0))
         .filter(var1x -> var1.isEmpty() || str(var1x, "crate").equals(var1))
         .toList();
   }

   static void open(Player var0, String var1, int var2) {
      open(var0, var1, var2, "");
   }

   static String gradient(String var0, int var1, int var2) {
      StringBuilder var3 = new StringBuilder();

      for (int var4 = 0; var4 < var0.length(); var4++) {
         double var5 = var0.length() < 2 ? 0.0 : (double)var4 / (var0.length() - 1);
         int var7 = (int)((var1 >> 16 & 0xFF) * (1.0 - var5) + (var2 >> 16 & 0xFF) * var5);
         int var8 = (int)((var1 >> 8 & 0xFF) * (1.0 - var5) + (var2 >> 8 & 0xFF) * var5);
         int var9 = (int)((var1 & 0xFF) * (1.0 - var5) + (var2 & 0xFF) * var5);
         var3.append(String.format("&#%02X%02X%02X", var7, var8, var9)).append(var0.charAt(var4));
      }

      return var3.toString();
   }

   static String boldGradient(String var0, int var1, int var2) {
      return gradient(var0, var1, var2).replaceAll("(&#[0-9A-Fa-f]{6})", "$1&l");
   }

   static Component crateName(String var0, int var1, boolean var2) {
      String var3 = var2 ? (var0 + " CRATES").toUpperCase(Locale.ROOT) : var1 + " " + var0 + " Crate" + (var1 == 1 ? "" : "s");
      Component var4 = CratePreview567.title(var0, var3);
      return var2 ? var4.decorate(TextDecoration.BOLD) : var4;
   }

   static ItemStack head(String var0, String var1, List<String> var2) throws Exception {
      ItemStack var3 = item("PLAYER_HEAD", var1, var2);
      SkullMeta var4 = (SkullMeta)var3.getItemMeta();
      PlayerProfile var5 = Bukkit.createPlayerProfile(UUID.nameUUIDFromBytes(var0.getBytes(StandardCharsets.UTF_8)));
      String var6 = JsonParser.parseString(new String(Base64.getDecoder().decode(var0), StandardCharsets.UTF_8))
         .getAsJsonObject()
         .getAsJsonObject("textures")
         .getAsJsonObject("SKIN")
         .get("url")
         .getAsString();
      PlayerTextures var7 = var5.getTextures();
      var7.setSkin(URI.create(var6).toURL());
      var5.setTextures(var7);
      var4.setOwnerProfile(var5);
      var3.setItemMeta(var4);
      return var3;
   }

   static String historyName() {
      return gradient("Kaufhistorie", 3518622, 886240);
   }

   static String ordersName() {
      return gradient("Bestellübersicht", 7320636, 2542873);
   }

   static ItemStack historyIcon() {
      ItemStack var0 = item(
         "GLOBE_BANNER_PATTERN", historyName(), List.of(" &8► &7Klicke hier, um zu sehen was", "   &7du mit deinen &eTP-Talern", "   &7bereits gekauft hast.")
      );
      ItemMeta var1 = var0.getItemMeta();
      var1.setItemModel(null);
      var0.setItemMeta(var1);
      return var0;
   }

   static ItemStack talers(Player var0) {
      ItemStack var1 = item(
         "PAPER",
         "&6Deine TP-Taler: "
            + (eco().balance(var0.getUniqueId(), var0.getName(), "tp-taler") == 0.0 ? "&c" : "&e")
            + money(eco().balance(var0.getUniqueId(), var0.getName(), "tp-taler")),
         List.of("&8► &eTP-Taler sind in unserem", "  &eOnlineshop kaufbar.", "", "&8[&b&lℹ&8] &7&oKlicke für den Link!")
      );
      ItemMeta var2 = var1.getItemMeta();
      var2.setItemModel(NamespacedKey.minecraft("tpod/special/tp_taler"));
      var1.setItemMeta(var2);
      return var1;
   }

   static ItemStack nav(String var0) {
      return Pets608.model(var0.startsWith("&cZurück") ? "back_arrow" : "crate_arrow_left", var0, List.of());
   }

   static void panes(PremiumShop621.Menu var0, Material var1) {
      for (int var3 : List.of(9, 36)) {
         for (int var4 = 0; var4 < 9; var4++) {
            var0.inv.setItem(var3 + var4, item(var1.name(), " ", List.of()));
         }
      }
   }

   static void open(Player var0, String var1, int var2, String var3) {
      try {
         if (!CATS.contains(var1) || var1.equals("skins")) {
            var1 = "ranks";
         }

         PremiumShop621.Menu var4 = menu(var0, var1, 0, "SHOP", 54, "          " + boldGradient("TP-TALER SHOP", 16242007, 14326546));
         var4.inv = Bukkit.createInventory(var4, 54, MenuSkin557.label(text(boldGradient("TP-TALER SHOP", 16242007, 14326546))));
         var4.filter = var3;
         panes(var4, Material.BLACK_STAINED_GLASS_PANE);

         for (int var5 = 0; var5 < CATS.size(); var5++) {
            if (var5 != 5) {
               ItemStack var6 = item(MATERIALS[var5], LABELS[var5], List.of());
               if (var5 == 1) {
                  var6 = Crates555.crateItem(var0, "Beginner", LABELS[var5], List.of());
               }

               if (var5 == 3) {
                  var6 = Pets608.icon("mini_monty");
               }

               if (var5 == 6) {
                  var6 = BeginnerItems577.currency("moebeltokens", 250);
               }

               if (var5 == 4) {
                  var6 = head(
                     "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMWFkNjNkZjhiODg4YzNlZGMyYjc1OTQ4MDkyODQ4ZjA3NDc0NDQ5OTQ1NTU1NDllZTUyOGNmOWQ4M2FmZGZlYSJ9fX0=",
                     LABELS[var5],
                     List.of()
                  );
               }

               if (var5 == 5) {
                  var6.setType(Material.PAPER);
                  ItemMeta var7 = var6.getItemMeta();
                  var7.setItemModel(NamespacedKey.minecraft("tpod/vote/shop"));
                  var6.setItemMeta(var7);
               }

               ItemMeta var16 = var6.getItemMeta();
               var16.displayName(
                  text(
                     var5 == 4
                        ? boldGradient("BÜNDEL", 11561013, 12417041)
                        : (
                           var5 == 1
                              ? boldGradient("CRATES", 10636763, 6827174)
                              : (var5 == 2 ? boldGradient("BOOSTER", 9381772, 14090419) : LABELS[var5].replaceAll("(&#[0-9A-Fa-f]{6}|&[0-9a-f])", "$1&l"))
                        )
                  )
               );
               var16.lore(
                  var5 == 4
                     ? List.of(
                        text(" &8► &fHier findest du unterschiedliche"),
                        text("   &fBündel, deren Vielfalt für jeden"),
                        text("   &fvielversprechend ist."),
                        text(""),
                        text(" &8► &7&oKlicke, um diese Kategorie"),
                        text("   &7&oauszuwählen.")
                     )
                     : (
                        var5 == 1
                           ? List.of(
                              text(" &8► &fHier findest du unterschiedliche"),
                              text("   &fCrates, welche alle möglichen"),
                              text("   &fItems für dich bereithalten."),
                              text(""),
                              text(" &8► &7&oKlicke, um diese Kategorie"),
                              text("   &7&oauszuwählen.")
                           )
                           : (
                              var5 == 2
                                 ? List.of(
                                    text(" &8► &fHier findest du die CityBuild Booster."),
                                    text("   &fMit ihnen können alle fliegen oder"),
                                    text("   &fihre Jobs schneller leveln.")
                                 )
                                 : List.of(text(" &8► &7&oKlicke, um diese Kategorie anzusehen."))
                           )
                     )
               );
               if (var5 == 2) {
                  var16.addEnchant(Enchantment.UNBREAKING, 1, true);
                  var16.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
                  var16.setEnchantmentGlintOverride(true);
               }

               var6.setItemMeta(var16);
               int var8 = var5 == 6 ? 5 : var5;
               var4.inv.setItem(var8, var6);
               var4.actions.put(var8, "cat:" + CATS.get(var5));
               if (var1.equals(CATS.get(var5))) {
                  var4.inv.setItem(9 + var8, item("RED_STAINED_GLASS_PANE", " ", List.of()));
               }
            }
         }

         var4.inv.setItem(8, item("GUNPOWDER", "&bTemporäre Angebote", List.of("&7Aktuell keine Angebote vorhanden.")));
         var4.actions.put(8, "emptyoffers");
         if (var1.equals("offers")) {
            var4.inv.setItem(17, item("RED_STAINED_GLASS_PANE", " ", List.of()));
         }

         if (var1.equals("crates") && var3.isEmpty()) {
            byte var13 = 19;

            for (String var18 : List.of("Beginner", "Expert", "Luxus", "Plot")) {
               ItemStack var20 = Crates555.crateItem(var0, var18, var18, List.of());
               ItemMeta var21 = var20.getItemMeta();
               var21.displayName(crateName(var18, 0, true));
               var21.lore(List.of(text("&8► &7&oKlicke, um alle Angebote von"), text("  &7&odiesem Artikel zu sehen.")));
               var20.setItemMeta(var21);
               var4.inv.setItem(var13, var20);
               var4.actions.put(Integer.valueOf(var13), "crate:" + var18);
               var13 += 2;
            }
         } else if (var1.equals("offers")) {
            var4.inv.setItem(22, item("BARRIER", "&cKeine temporären Angebote", List.of()));
         } else if (var1.equals("skins")) {
            var4.inv.setItem(22, item("ENCHANTED_BOOK", "&eItem-Skins", List.of("&cAktuell keine Item-Skins verfügbar.")));
            var4.actions.put(22, "unavailable:Aktuell keine Item-Skins verfügbar.");
         } else {
            List var12 = list(var1, var3);
            int[] var14 = var1.equals("ranks")
               ? new int[]{20, 22, 24, 29, 31}
               : (
                  var1.equals("pets")
                     ? new int[]{20, 22, 24, 28, 30, 32, 34}
                     : (var1.equals("tokens") ? new int[]{19, 21, 23, 25} : new int[]{20, 22, 24, 28, 30, 32, 29, 31, 33})
               );
            int var17 = var14.length;
            int var19 = Math.max(1, (var12.size() + var17 - 1) / var17);
            var4.page = Math.max(0, Math.min(var19 - 1, var2));

            for (int var9 = 0; var9 < var17 && var4.page * var17 + var9 < var12.size(); var9++) {
               JsonObject var10 = (JsonObject)var12.get(var4.page * var17 + var9);
               var4.inv.setItem(var14[var9], icon(var0, var10, true));
               var4.actions.put(var14[var9], "product:" + str(var10, "id"));
            }

            if (var4.page > 0) {
               var4.inv.setItem(45, nav("&7Vorherige Seite"));
               var4.actions.put(45, "page:-1");
            }

            if (var4.page + 1 < var19) {
               var4.inv.setItem(53, Pets608.model("crate_arrow_right", "&7Nächste Seite", List.of()));
               var4.actions.put(53, "page:1");
            }
         }

         if (!var3.isEmpty()) {
            var4.inv.setItem(18, nav("&cZurück"));
            var4.actions.put(18, "cat:crates");
         }

         var4.inv.setItem(48, historyIcon());
         var4.actions.put(48, "history");
         var4.inv.setItem(49, talers(var0));
         var4.actions.put(49, "link");
         var4.inv
            .setItem(
               50,
               head(
                  "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjFiYzlkNDJiMDA0MWU4Zjk1Y2I5YjI2NjI4ZmRhZjUwY2QwZTM2ZjdiYjlkNmIzYTRkMmFmMzk0OWRhOTdkNiJ9fX0=",
                  "&aFreunde beschenken",
                  List.of("&cDiese Funktion ist noch nicht verfügbar.")
               )
            );
         var4.actions.put(50, "unavailable:Diese Funktion ist noch nicht verfügbar.");
         var0.openInventory(var4.inv);
      } catch (Exception var11) {
         error(var0, var11);
      }
   }

   static List<String> benefits(String var0) {
      ArrayList var1 = new ArrayList();
      var1.add("&a&l+ &fPermanente Laufzeit");
      if (var0.equals("legend")) {
         var1.add("&a&l+ &fHero-Rechte inklusive");
      } else if (var0.equals("platin")) {
         var1.add("&a&l+ &fLegend-Rechte inklusive");
      }

      if (var0.equals("legend")) {
         var1.add("&a&l+ &fMobile Gebrauchsblöcke (/wb, /ec, ...)");
      }

      ConfigurationSection var2 = plugin.getConfig().getConfigurationSection("rank-benefits.commands");
      Set var3 = Set.of("workbench", "anvil", "stonecutter", "smithingtable", "enderchest", "wb", "ec");
      if (var2 != null) {
         for (String var5 : new TreeSet(var2.getKeys(false))) {
            String var6 = var2.getString(var5 + ".minimum-rank", "spieler");
            if (tier(var6) == tier(var0) && tier(var6) > 0 && tier(var6) <= 3 && !var2.getBoolean(var5 + ".prepared-only", false) && !var3.contains(var5)) {
               var1.add("&a&l+ &f/" + var5);
            }
         }
      }

      return var1;
   }

   static void benefits(Player var0, String var1) {
      PremiumShop621.Menu var2 = menu(var0, "ranks", 0, "BENEFITS", 27, "       &8Rangfunktionen");
      var2.inv.setItem(13, item("BOOK", RankColor446.color(var1) + var1, benefits(var1)));
      var2.inv.setItem(22, Pets608.model("crate_arrow_left", "&cZurück zur Übersicht", List.of()));
      var2.actions.put(22, "cat:ranks");
      var0.openInventory(var2.inv);
   }

   static boolean confirm(Player var0, JsonObject var1) throws Exception {
      String var2 = denied(var0, var1);
      if (!var2.isEmpty()) {
         no(var0);
         return false;
      }

      if (pending(var0.getUniqueId())) {
         var0.sendMessage(text("&cEin vorheriger Kauf wird noch geprüft."));
         no(var0);
         return false;
      }

      if (eco().balance(var0.getUniqueId(), var0.getName(), "tp-taler") < price(var1)) {
         no(var0);
         return false;
      }

      PremiumShop621.Menu var3 = menu(var0, str(var1, "category"), 0, "CONFIRM", 9, "       &8Artikel kaufen?");
      var3.product = str(var1, "id");
      var3.quote = price(var1);
      var3.inv = Bukkit.createInventory(var3, 9, MenuSkin557.centered(var0, "Artikel kaufen?"));

      for (int var4 = 0; var4 < 9; var4++) {
         if (var4 != 4) {
            var3.inv
               .setItem(
                  var4,
                  Pets608.model(
                     var4 == 2 ? "decline_flat" : (var4 == 6 ? "confirm_flat" : "transparent_slot"),
                     var4 < 4 ? "&cKauf abbrechen" : "&7► &aArtikel kaufen",
                     var4 < 4 ? List.of() : List.of("&8► &7Preis: &e" + money(var3.quote) + " TP-Taler")
                  )
               );
            var3.actions.put(var4, var4 < 4 ? "cancel" : "buy");
         }
      }

      var3.inv.setItem(4, icon(var0, var1, false));
      MenuSkin557.confirm(var0, var3.inv);
      var0.openInventory(var3.inv);
      return true;
   }

   static void history(Player var0, int var1) {
      try {
         List var2 = orders(var0.getUniqueId()).stream().filter(var0x -> journal.getString("orders." + var0x + ".status", "").equals("done")).toList();
         int var3 = Math.max(1, (var2.size() + 17) / 18);
         PremiumShop621.Menu var4 = menu(var0, "ranks", Math.max(0, Math.min(var3 - 1, var1)), "HISTORY", 54, "          " + historyName());
         var4.inv = Bukkit.createInventory(var4, 54, MenuSkin557.label(text(historyName())));

         for (int var5 = 9; var5 < 18; var5++) {
            var4.inv.setItem(var5, item("LIGHT_BLUE_STAINED_GLASS_PANE", " ", List.of()));
         }

         for (int var12 = 36; var12 < 45; var12++) {
            var4.inv.setItem(var12, item("LIGHT_BLUE_STAINED_GLASS_PANE", " ", List.of()));
         }

         var4.inv.setItem(0, Pets608.model("back_arrow", "&cZurück", List.of()));
         var4.actions.put(0, "cat:ranks");
         var4.inv.setItem(4, historyIcon());
         var4.inv
            .setItem(
               8,
               item(
                  "KNOWLEDGE_BOOK",
                  ordersName(),
                  List.of("&8► &7Klicke hier, um auf eine", "  &7Übersicht deiner Bestellungen", "  &7in unserem &aOnlineshop &7zu gelangen.")
               )
            );
         var4.actions.put(8, "orders");

         for (int var13 = 0; var13 < 18 && var4.page * 18 + var13 < var2.size(); var13++) {
            String var6 = "orders." + (String)var2.get(var4.page * 18 + var13) + ".";
            String var7 = Instant.ofEpochMilli(journal.getLong(var6 + "time"))
               .atZone(ZoneId.of("Europe/Berlin"))
               .format(DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm 'Uhr'"));
            JsonObject var8 = products.get(journal.getString(var6 + "product", ""));
            ItemStack var9 = var8 == null ? item("PAPER", journal.getString(var6 + "name", "Artikel"), List.of()) : icon(var0, var8, false);
            ItemMeta var10 = var9.getItemMeta();
            var10.lore(
               List.of(text("&8• &7Bezahlt: &c" + money(journal.getDouble(var6 + "price")) + " TP-Taler"), text(""), text("&8[&b&lℹ&8] &7Gekauft: &b&o" + var7))
            );
            var9.setItemMeta(var10);
            var4.inv.setItem(18 + var13, var9);
         }

         if (var2.isEmpty()) {
            var4.inv.setItem(22, item("BARRIER", "&cNoch keine Käufe vorhanden", List.of()));
         }

         if (var4.page > 0) {
            var4.inv.setItem(45, nav("&eZur " + var4.page + ". Seite"));
            var4.actions.put(45, "historypage:-1");
         }

         if (var4.page + 1 < var3) {
            var4.inv.setItem(53, Pets608.model("crate_arrow_right", "&eZur " + (var4.page + 2) + ". Seite", List.of()));
            var4.actions.put(53, "historypage:1");
         }

         var0.openInventory(var4.inv);
      } catch (Exception var11) {
         error(var0, var11);
      }
   }

   static void orderYears(Player var0) {
      int var1 = ZonedDateTime.now(ZoneId.of("Europe/Berlin")).getYear();
      PremiumShop621.Menu var2 = menu(var0, "ranks", 0, "ORDERS", 27, "       " + ordersName());
      var2.inv = Bukkit.createInventory(var2, 27, MenuSkin557.label(text(ordersName())));
      var2.inv.setItem(0, Pets608.model("back_arrow", "&cZurück", List.of()));
      var2.actions.put(0, "history");
      var2.inv.setItem(4, item("KNOWLEDGE_BOOK", ordersName(), List.of()));

      for (int var3 = 9; var3 < 18; var3++) {
         var2.inv.setItem(var3, item("LIME_STAINED_GLASS_PANE", " ", List.of()));
      }

      for (int var5 = 2026; var5 <= var1 && var5 < 2035; var5++) {
         List var4 = onlineOrders.getStringList("players." + var0.getUniqueId() + "." + var5);
         var2.inv
            .setItem(
               18 + var5 - 2026,
               item(
                  var4.isEmpty() ? "GUNPOWDER" : "CLOCK",
                  (var4.isEmpty() ? "&c&m" : "&e") + "Bestellungen in " + var5,
                  var4.isEmpty()
                     ? List.of("&8► &7Du hast in " + var5 + " nichts in", "  &7unserem Onlineshop gekauft.")
                     : List.of("&8► &7Klicke, um deine Bestellungen zu sehen.")
               )
            );
         var2.actions.put(18 + var5 - 2026, "year:" + var5);
      }

      var0.openInventory(var2.inv);
   }

   static boolean showYear(Player var0, int var1) {
      List var2 = onlineOrders.getStringList("players." + var0.getUniqueId() + "." + var1);
      if (var2.isEmpty()) {
         no(var0);
         return false;
      }

      var0.closeInventory();
      var0.sendMessage(text("&8► &eBestellungen in " + var1 + ":"));

      for (String var4 : var2) {
         var0.sendMessage(text("  &8[&7" + (var2.indexOf(var4) + 1) + "&8] &f" + var4));
      }

      return true;
   }

   static void snapshot(String var0, String var1, double var2, double var4) {
      journal.set(var0 + "before." + var1, var2);
      journal.set(var0 + "after." + var1, var4);
   }

   static void purchase(Player var0, JsonObject var1, int var2) throws Exception {
      UUID var3 = var0.getUniqueId();
      if (busy.add(var3)) {
         try {
            String var4 = denied(var0, var1);
            if (!var4.isEmpty() || pending(var3)) {
               no(var0);
               return;
            }

            if (var2 != price(var1)) {
               var0.sendMessage(text("&eDas Angebot hat sich geändert. Bitte bestätige den Kauf erneut."));
               return;
            }

            double var5 = eco().balance(var3, var0.getName(), "tp-taler");
            if (!(var5 < var2)) {
               String var7 = UUID.randomUUID().toString();
               String var8 = "orders." + var7 + ".";
               journal.set(var8 + "player", var3.toString());
               journal.set(var8 + "product", str(var1, "id"));
               journal.set(var8 + "name", str(var1, "name"));
               journal.set(var8 + "price", var2);
               journal.set(var8 + "time", System.currentTimeMillis());
               journal.set(var8 + "status", "pending");
               snapshot(var8, "tp-taler", var5, var5 - var2);

               for (String var10 : List.of("tokens", "coins")) {
                  if (num(var1, var10) > 0) {
                     String var11 = var10.equals("tokens") ? "moebeltokens" : "muenzen";
                     double var12 = eco().balance(var3, var0.getName(), var11);
                     snapshot(var8, var11, var12, var12 + num(var1, var10));
                  }
               }

               LinkedHashMap var19 = new LinkedHashMap();
               if (var1.has("keys")) {
                  for (Entry var22 : var1.getAsJsonObject("keys").entrySet()) {
                     var19.put((String)var22.getKey(), ((JsonElement)var22.getValue()).getAsInt());
                  }
               }

               if (!str(var1, "crate").isEmpty()) {
                  var19.put(str(var1, "crate"), num(var1, "count"));
               }

               for (Entry var23 : var19.entrySet()) {
                  int var24 = Crates555.data.keys(var3, (String)var23.getKey());
                  snapshot(var8, "keys." + (String)var23.getKey(), var24, Math.addExact(var24, (Integer)var23.getValue()));
               }

               if (var1.has("deferred")) {
                  journal.set(var8 + "deferred", Pets608.strings(var1.getAsJsonArray("deferred")));
               }

               try {
                  save();
               } catch (Exception var17) {
                  journal.set("orders." + var7, null);
                  throw var17;
               }

               resume(var0, var7, true);
               return;
            }

            no(var0);
         } finally {
            busy.remove(var3);
         }
      }
   }

   static void accountTarget(Player var0, String var1, String var2) throws Exception {
      if (journal.contains(var1 + "after." + var2)) {
         double var3 = journal.getDouble(var1 + "before." + var2);
         double var5 = journal.getDouble(var1 + "after." + var2);
         double var7 = eco().balance(var0.getUniqueId(), var0.getName(), var2);
         if (!(Math.abs(var7 - var5) < 1.0E-5)) {
            if (Math.abs(var7 - var3) > 1.0E-5) {
               throw new IllegalStateException("Konto bei offenem Kauf geändert: " + var2);
            }

            eco().set(var0.getUniqueId(), var0.getName(), var2, var5);
            eco().save();
         }
      }
   }

   static void resume(Player var0, String var1, boolean var2) throws Exception {
      String var3 = "orders." + var1 + ".";
      if (!journal.getString(var3 + "status", "").equals("done")) {
         JsonObject var4 = products.get(journal.getString(var3 + "product"));
         if (var4 == null) {
            throw new IllegalStateException("Offenes Produkt fehlt");
         }

         accountTarget(var0, var3, "tp-taler");

         for (String var6 : List.of("moebeltokens", "muenzen")) {
            accountTarget(var0, var3, var6);
         }

         ConfigurationSection var11 = journal.getConfigurationSection(var3 + "after.keys");
         if (var11 != null) {
            for (String var7 : var11.getKeys(false)) {
               int var8 = journal.getInt(var3 + "before.keys." + var7);
               int var9 = var11.getInt(var7);
               int var10 = Crates555.data.keys(var0.getUniqueId(), var7);
               if (var10 != var9) {
                  if (var10 != var8) {
                     throw new IllegalStateException("Schlüsselstand bei offenem Kauf geändert");
                  }

                  Crates555.data.changeKeys(var0.getUniqueId(), var7, var9, true);
               }
            }
         }

         String var13 = str(var4, "pet");
         if (!var13.isEmpty() && !Pets608.unlocked(var0.getUniqueId(), var13)) {
            Pets608.grant(var0.getUniqueId(), var13, "/shop");
         }

         if (!str(var4, "rank").isEmpty()) {
            grantRank(var0, str(var4, "rank")).whenComplete((var3x, var4x) -> Bukkit.getScheduler().runTask(plugin, () -> {
               if (var4x != null) {
                  plugin.getLogger().log(Level.WARNING, "Offener Rangkauf " + var1, var4x);
                  if (var0.isOnline()) {
                     var0.sendMessage(text("&cDer Rangkauf wird noch geprüft. Bitte melde dich beim Team."));
                  }
               } else {
                  try {
                     complete(var0, var1, var2);
                  } catch (Exception var5) {
                     error(var0, var5);
                  }
               }
            }));
         } else {
            complete(var0, var1, var2);
         }
      }
   }

   static CompletableFuture<?> grantRank(Player var0, String var1) throws Exception {
      Object var2 = Settings503.call(lp(), "getUserManager");
      Object var3 = Settings503.call(var2, "getUser", var0.getUniqueId());
      if (var3 == null) {
         throw new IllegalStateException("LuckPerms-Spieler nicht geladen");
      }

      Object var4 = Settings503.call(var3, "data");
      Class var5 = Class.forName(
         "net.luckperms.api.node.types.InheritanceNode", true, Bukkit.getPluginManager().getPlugin("LuckPerms").getClass().getClassLoader()
      );
      Object var6 = var5.getMethod("builder", String.class).invoke(null, var1);
      Settings503.call(var4, "add", Settings503.call(var6, "build"));
      Settings503.call(var3, "setPrimaryGroup", var1);
      return (CompletableFuture<?>)Settings503.call(var2, "saveUser", var3);
   }

   static void complete(Player var0, String var1, boolean var2) throws Exception {
      String var3 = "orders." + var1 + ".";
      if (!journal.getString(var3 + "status", "").equals("done")) {
         journal.set(var3 + "status", "done");

         try {
            save();
         } catch (Exception var6) {
            journal.set(var3 + "status", "pending");
            throw var6;
         }

         if (var2 && var0.isOnline()) {
            var0.closeInventory();
            String var4 = journal.getString(var3 + "name", "Artikel");
            JsonObject var5 = products.get(journal.getString(var3 + "product", ""));
            if (var5 != null && !str(var5, "crate").isEmpty()) {
               var4 = LegacyComponentSerializer.builder()
                  .character('&')
                  .hexColors()
                  .build()
                  .serialize(crateName(str(var5, "crate"), num(var5, "count"), false));
            }

            SpecialRewards576.title(var0, "&eArtikel gekauft!", "&8► " + var4);
            var0.sendMessage(text("&8► &eArtikel im TP-Taler-Shop gekauft &8» " + var4));
            var0.playSound(var0.getLocation(), "entity.player.levelup", 0.85F, 1.0F);
         }
      }
   }

   static void error(Player var0, Exception var1) {
      plugin.getLogger().log(Level.WARNING, "TP-Taler-Shop", var1);
      if (var0.isOnline()) {
         var0.sendMessage(text("&cDer Kauf konnte nicht abgeschlossen werden. Bitte melde dich beim Team; kaufe den Artikel nicht erneut."));
         no(var0);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void clicked(InventoryClickEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof PremiumShop621.Menu var2) {
         var1.setCancelled(true);
         if (var1.getWhoClicked() instanceof Player var7
            && var7.getUniqueId().equals(var2.owner)
            && !var2.used
            && var1.getRawSlot() >= 0
            && var1.getRawSlot() < var2.inv.getSize()
            && var1.getClick() != ClickType.DOUBLE_CLICK
            && var1.getClick() != ClickType.NUMBER_KEY) {
            String var8 = var2.actions.get(var1.getRawSlot());
            if (var8 != null) {
               try {
                  if (var8.startsWith("cat:")) {
                     click(var7);
                     open(var7, var8.substring(4), 0);
                  } else if (var8.equals("emptyoffers")) {
                     no(var7);
                  } else if (var8.startsWith("crate:")) {
                     click(var7);
                     open(var7, "crates", 0, var8.substring(6));
                  } else if (var8.startsWith("product:")) {
                     JsonObject var5 = products.get(var8.substring(8));
                     if (var1.isRightClick() && !str(var5, "pet").isEmpty()) {
                        PetVisual608.preview(var7, str(var5, "pet"));
                        return;
                     }

                     if (confirm(var7, var5)) {
                        click(var7);
                     }
                  } else if (var8.equals("cancel")) {
                     var2.used = true;
                     click(var7);
                     open(var7, var2.category, 0);
                  } else if (var8.equals("buy")) {
                     var2.used = true;
                     purchase(var7, products.get(var2.product), var2.quote);
                  } else if (var8.equals("history")) {
                     click(var7);
                     history(var7, 0);
                  } else if (var8.equals("orders")) {
                     click(var7);
                     orderYears(var7);
                  } else if (var8.startsWith("year:")) {
                     if (showYear(var7, Integer.parseInt(var8.substring(5)))) {
                        click(var7);
                     }
                  } else if (var8.startsWith("historypage:")) {
                     click(var7);
                     history(var7, var2.page + Integer.parseInt(var8.substring(12)));
                  } else if (var8.startsWith("page:")) {
                     click(var7);
                     open(var7, var2.category, var2.page + Integer.parseInt(var8.substring(5)), var2.filter);
                  } else if (var8.startsWith("benefits:")) {
                     click(var7);
                     benefits(var7, var8.substring(9));
                  } else if (var8.startsWith("unavailable:")) {
                     no(var7);
                     var7.sendMessage(text("&c" + var8.substring(12)));
                  } else if (var8.equals("link")) {
                     String var9 = cfg.getString("online-shop-url", "https://shop.TPoD.net");
                     var7.closeInventory();
                     var7.playSound(var7.getLocation(), "minecraft:ui.cartography_table.take_result", 1.0F, 1.0F);
                     var7.sendMessage(text("&2Onlineshop &8» &e" + var9));
                     var7.sendMessage(
                        text("&aKlicke ")
                           .append(
                              text("&a&nHIER").clickEvent(ClickEvent.openUrl(var9)).hoverEvent(HoverEvent.showText(text("&bKlicke, um den Shop zu öffnen.")))
                           )
                           .append(text(" &aum zu den Angeboten zu gelangen."))
                     );
                  }
               } catch (Exception var6) {
                  error(var7, var6);
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof PremiumShop621.Menu) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void join(PlayerJoinEvent var1) {
      Player var2 = var1.getPlayer();
      Bukkit.getScheduler().runTaskLater(plugin, () -> {
         for (String var2x : orders(var2.getUniqueId())) {
            if (!journal.getString("orders." + var2x + ".status", "").equals("done")) {
               try {
                  resume(var2, var2x, true);
               } catch (Exception var4) {
                  error(var2, var4);
               }
            }
         }
      }, 40L);
   }

   static void install(JavaPlugin var0) throws Exception {
      if (listener == null) {
         plugin = var0;
         configPath = var0.getDataFolder().toPath().resolve("shop-system.yml");
         journalPath = var0.getDataFolder().toPath().resolve("shop/purchases.yml");
         cfg = YamlConfiguration.loadConfiguration(configPath.toFile());
         journal = YamlConfiguration.loadConfiguration(journalPath.toFile());
         onlineOrders = YamlConfiguration.loadConfiguration(var0.getDataFolder().toPath().resolve("shop/online-orders.yml").toFile());
         migratePrices();

         try (InputStream var1 = var0.getResource("shop621-defaults.json")) {
            for (JsonElement var3 : JsonParser.parseReader(new InputStreamReader(var1, StandardCharsets.UTF_8)).getAsJsonArray()) {
               JsonObject var4 = var3.getAsJsonObject();
               String var5 = str(var4, "id");
               products.put(var5, var4);
               cfg.addDefault("products." + var5 + ".price", num(var4, "price"));
               cfg.addDefault("products." + var5 + ".enabled", !flag(var4, "blocked"));
            }
         }

         cfg.addDefault("online-shop-url", "https://shop.TPoD.net");
         cfg.options().copyDefaults(true);
         cfg.options()
            .setHeader(
               List.of(
                  "TPoD TP-Taler-Shop. Alle Preise in TP-Talern.",
                  "Nicht im Clip lesbare Einzelpreise sind konfigurierbare Startwerte.",
                  "Booster bleiben gesperrt, bis das System fertig ist.",
                  "Ausstehende Starter-Bestandteile sind im Kaufjournal unter deferred gespeichert."
               )
            );
         LuxuryAccounts582.atomic(cfg, configPath);
         PluginCommand var8 = var0.getCommand("store");
         if (var8 == null) {
            throw new IllegalStateException("/store fehlt");
         }

         var8.setExecutor((var0x, var1x, var2, var3x) -> {
            if (var0x instanceof Player var4x) {
               open(var4x, "ranks", 0);
            }

            return true;
         });
         var8.setTabCompleter((var0x, var1x, var2, var3x) -> List.of());

         for (String var10 : List.of("store", "shop")) {
            Bukkit.getCommandMap().getKnownCommands().put(var10, var8);
         }

         var0.getConfig().set("rank-benefits.commands.shop", null);
         var0.getConfig().set("rank-benefits.commands.store.minimum-rank", "spieler");
         var0.getConfig().set("rank-benefits.commands.store.prepared-only", false);
         Convenience624.install(var0);
         CommandUpdate627.install(var0);
         var0.saveConfig();
         listener = new PremiumShop621();
         Bukkit.getPluginManager().registerEvents(listener, var0);
      }
   }

   static void migratePrices() throws Exception {
      if (cfg.getInt("catalog-version", 0) < 623) {
         try (InputStream var0 = plugin.getResource("shop621-old.json")) {
            if (var0 != null) {
               HashMap var1 = new HashMap();

               for (JsonElement var3 : JsonParser.parseReader(new InputStreamReader(var0, StandardCharsets.UTF_8)).getAsJsonArray()) {
                  JsonObject var4 = var3.getAsJsonObject();
                  var1.put(str(var4, "id"), num(var4, "price"));
               }

               try (InputStream var12 = plugin.getResource("shop621-defaults.json")) {
                  for (JsonElement var14 : JsonParser.parseReader(new InputStreamReader(var12, StandardCharsets.UTF_8)).getAsJsonArray()) {
                     JsonObject var5 = var14.getAsJsonObject();
                     String var6 = str(var5, "id");
                     String var7 = "products." + var6 + ".price";
                     if (var1.containsKey(var6) && cfg.contains(var7) && cfg.getInt(var7) == (Integer)var1.get(var6)) {
                        cfg.set(var7, num(var5, "price"));
                     }
                  }
               }
            }
         }

         cfg.set("catalog-version", 623);
      }
   }

   static void close() {
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      products.clear();
      busy.clear();
   }

   static class Menu implements InventoryHolder {
      Inventory inv;
      UUID owner;
      String category;
      String filter = "";
      String mode = "SHOP";
      String product = "";
      int page;
      int quote;
      boolean used;
      final Map<Integer, String> actions = new HashMap<>();

      public Inventory getInventory() {
         return this.inv;
      }
   }
}
