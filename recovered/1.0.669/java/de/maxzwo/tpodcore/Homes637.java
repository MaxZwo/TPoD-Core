package de.maxzwo.tpodcore;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

final class Homes637 implements Listener {
   static JavaPlugin plugin;
   static YamlConfiguration data;
   static Path file;
   static Homes637 listener;
   static final String INFO = "3327009cd471884115203860c1daf6d825c0845f8a528c6ef6bd24eb86b4b38b";
   static final String ALL = "cf40942f364f6cbceffcf1151796410286a48b1aeba77243e218026c09cd1";
   static final String FARM = "253ba96adce020d5b119e45f222f18c9e322566eaa3ee495ff60eeec8b83c57b";
   static final String SMALL = "cf7cdeefc6d37fecab676c584bf620832aaaac85375e9fcbff27372492d69f";
   static final String BIG = "9f6bb3ad8daf0c1499b5e46dcf4176c834543553a1a818009e7675e896295e1a";

   static Component text(String var0) {
      return Pets608.text(var0);
   }

   static String root(UUID var0) {
      return "players." + var0 + ".";
   }

   static String key(UUID var0, String var1) {
      return root(var0) + "homes." + var1 + ".";
   }

   static int rankSlots(String var0) {
      return switch (var0.toLowerCase(Locale.ROOT).replace("+", "plus").replaceAll("[^a-z]", "")) {
         case "spieler", "default" -> 8;
         case "hero" -> 10;
         case "legend" -> 25;
         case "platin", "streamer", "builder", "youtuber" -> 35;
         case "op", "xx", "jrsup", "juniorsupporter", "jrsupporter", "jrsupport", "supporter", "supporterplus", "moderator", "moderatorplus", "developer", "admin", "inhaber", "owner" -> 45;
         default -> 8;
      };
   }

   static int bonus(UUID var0, String var1) {
      return Math.max(0, Math.min(1000, data.getInt(root(var0) + "slots." + var1, 0)));
   }

   static int limit(Player var0) {
      return rankSlots(RankResolver314.resolve(var0)) + bonus(var0.getUniqueId(), "coins") + bonus(var0.getUniqueId(), "quests");
   }

   static String worldKind(String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT);
      if (var1.equals("cbsmall") || var1.startsWith("cbsmall_")) {
         return "small";
      } else if (!var1.equals("cbbig") && !var1.startsWith("cbbig_")) {
         return var1.startsWith("farmwelt") ? "farm" : "";
      } else {
         return "big";
      }
   }

   static boolean allowed(World var0) {
      return var0 != null && !worldKind(var0.getName()).isEmpty();
   }

   static boolean valid(String var0) {
      return var0 != null && var0.matches("[\\p{L}\\p{N}_-]{1,24}");
   }

   static List<Homes637.Home> homes(UUID var0) {
      ArrayList var1 = new ArrayList();
      ConfigurationSection var2 = data.getConfigurationSection(root(var0) + "homes");
      if (var2 == null) {
         return var1;
      }

      for (String var4 : var2.getKeys(false)) {
         try {
            String var5 = key(var0, var4);
            var1.add(
               new Homes637.Home(
                  var4,
                  data.getString(var5 + "name"),
                  data.getString(var5 + "world"),
                  UUID.fromString(data.getString(var5 + "world-id")),
                  data.getDouble(var5 + "x"),
                  data.getDouble(var5 + "y"),
                  data.getDouble(var5 + "z"),
                  (float)data.getDouble(var5 + "yaw"),
                  (float)data.getDouble(var5 + "pitch"),
                  data.getString(var5 + "color", "&e"),
                  data.getString(var5 + "item", ""),
                  data.getLong(var5 + "revision")
               )
            );
         } catch (Exception var6) {
            plugin.getLogger().warning("Ungültiger Home-Datensatz: " + var0 + "/" + var4);
         }
      }

      var1.sort(Comparator.comparing(Homes637.Home::name, String.CASE_INSENSITIVE_ORDER));
      return var1;
   }

   static Homes637.Home find(UUID var0, String var1) {
      return homes(var0).stream().filter(var1x -> var1x.name.equalsIgnoreCase(var1)).findFirst().orElse(null);
   }

   static Homes637.Home byId(UUID var0, String var1) {
      return homes(var0).stream().filter(var1x -> var1x.id.equals(var1)).findFirst().orElse(null);
   }

   static void change(Runnable var0) throws Exception {
      String var1 = data.saveToString();
      var0.run();

      try {
         LuxuryAccounts582.atomic(data, file);
      } catch (Exception var3) {
         data.loadFromString(var1);
         throw var3;
      }
   }

   static void bonus(UUID var0, String var1, int var2) throws Exception {
      if (Set.of("coins", "quests").contains(var1) && var2 >= 0 && var2 <= 1000) {
         change(() -> data.set(root(var0) + "slots." + var1, var2));
      } else {
         throw new IllegalArgumentException("Home-Slots");
      }
   }

   static void saveHome(Player var0, String var1, Location var2, Homes637.Home var3) throws Exception {
      if (valid(var1) && allowed(var2.getWorld())) {
         if (var3 == null && homes(var0.getUniqueId()).size() >= limit(var0)) {
            no(var0, "&cDu hast bereits alle deine Home-Slots belegt!");
         } else {
            String var4 = var3 == null ? UUID.randomUUID().toString() : var3.id;
            String var5 = key(var0.getUniqueId(), var4);
            change(() -> {
               data.set(var5 + "name", var1);
               data.set(var5 + "world", var2.getWorld().getName());
               data.set(var5 + "world-id", var2.getWorld().getUID().toString());
               data.set(var5 + "x", var2.getX());
               data.set(var5 + "y", var2.getY());
               data.set(var5 + "z", var2.getZ());
               data.set(var5 + "yaw", var2.getYaw());
               data.set(var5 + "pitch", var2.getPitch());
               data.set(var5 + "revision", System.nanoTime());
               if (var3 == null) {
                  data.set("created." + var4, System.currentTimeMillis());
               }

               if (var3 == null) {
                  data.set(var5 + "color", "&e");
               }
            });
            var0.sendMessage(text(" &8► &aErfolgreich ein neues Home gesetzt &8» &e" + var1));
         }
      } else {
         throw new IllegalArgumentException("Home-Position oder Name");
      }
   }

   static void set(Player var0, String var1) throws Exception {
      if (!valid(var1)) {
         no(var0, "&cDer Home-Name muss 1–24 Buchstaben, Zahlen, _ oder - enthalten!");
      } else if (!allowed(var0.getWorld())) {
         no(var0, "&cIn dieser Welt kannst du kein Home setzen!");
      } else {
         Homes637.Home var2 = find(var0.getUniqueId(), var1);
         Location var3 = var0.getLocation().clone();
         if (var2 == null) {
            saveHome(var0, var1, var3, null);
         } else {
            var0.sendMessage(
               text("\n &8► &aBestätige, um dein Home &e" + var2.name + " &awirklich zu überschreiben.\n    &8[")
                  .append(
                     text("&a&lBESTÄTIGEN")
                        .hoverEvent(HoverEvent.showText(text("&b&oKlicke, um dein Home zu überschreiben")))
                        .clickEvent(ClickEvent.runCommand("/sethome " + var2.name + " confirm"))
                  )
                  .append(text("&8]\n"))
            );
         }
      }
   }

   static void no(Player var0, String var1) {
      var0.sendMessage(text(var1));
      Pets608.no(var0);
   }

   static String category(int var0) {
      return switch (var0) {
         case 1 -> "Farmwelten";
         case 2 -> "Kleine Plotwelten";
         case 3 -> "Große Plotwelten";
         default -> "Alle Welten";
      };
   }

   static ItemStack head(String var0, String var1, List<String> var2) {
      try {
         return PremiumShop621.head(
            Base64.getEncoder()
               .encodeToString(("{\"textures\":{\"SKIN\":{\"url\":\"http://textures.minecraft.net/texture/" + var0 + "\"}}}").getBytes(StandardCharsets.UTF_8)),
            var1,
            var2
         );
      } catch (Exception var4) {
         throw new IllegalStateException(var4);
      }
   }

   static ItemStack homeItem(Homes637.Home var0) {
      ItemStack var1 = null;
      if (!var0.item.isEmpty()) {
         try {
            var1 = ItemStack.deserializeBytes(Base64.getDecoder().decode(var0.item));
         } catch (Exception var6) {
         }
      }

      if (var1 == null) {
         String var2 = worldKind(var0.world);
         if (!var2.equals("farm")
            || !var0.world.toLowerCase(Locale.ROOT).contains("end")
               && (Bukkit.getWorld(var0.worldId) == null || Bukkit.getWorld(var0.worldId).getEnvironment() != Environment.THE_END)) {
            if (!var2.equals("small") && !var2.equals("big")) {
               try {
                  var1 = Navigation627.icon(var0.world.toLowerCase(Locale.ROOT).contains("nether") ? "nether" : "overworld");
               } catch (Exception var5) {
                  var1 = new ItemStack(Material.GRASS_BLOCK);
               }
            } else {
               var1 = head(
                  var2.equals("small")
                     ? "cf7cdeefc6d37fecab676c584bf620832aaaac85375e9fcbff27372492d69f"
                     : "9f6bb3ad8daf0c1499b5e46dcf4176c834543553a1a818009e7675e896295e1a",
                  " ",
                  List.of()
               );
            }
         } else {
            var1 = new ItemStack(Material.END_PORTAL_FRAME);
         }
      }

      var1 = var1.asOne();
      ItemMeta var8 = var1.getItemMeta();
      var8.displayName(text(var0.color + var0.name));

      var8.lore(
         List.of(
            text(" &8• &fWelt: &e" + switch (worldKind(var0.world)) {
               case "small" -> "Kleine Plotwelt";
               case "big" -> "Große Plotwelt";
               default -> var0.world;
            }),
            text(
               " &8• &fErstellt: &7&o"
                  + Instant.ofEpochMilli(created(var0)).atZone(ZoneId.of("Europe/Berlin")).format(DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm 'Uhr'"))
            ),
            text(""),
            text(" &8• &7&o*Linksklick* zum &eTeleportieren"),
            text(" &8• &7&o*Rechtsklick* zum &6Bearbeiten")
         )
      );
      var8.setEnchantmentGlintOverride(false);
      var8.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ADDITIONAL_TOOLTIP});
      var1.setItemMeta(var8);
      return var1;
   }

   static long created(Homes637.Home var0) {
      return data.getLong("created." + var0.id, System.currentTimeMillis());
   }

   static Homes637.Menu menu(Player var0, String var1, String var2, int var3, String var4) {
      Homes637.Menu var5 = new Homes637.Menu();
      var5.owner = var0.getUniqueId();
      var5.mode = var1;
      var5.id = var2;
      var5.inv = Bukkit.createInventory(var5, var3, text(var4));
      return var5;
   }

   static ItemStack named(String var0, String var1, String... var2) {
      return BeginnerItems577.named(var0, var1, var2);
   }

   static void glass(Homes637.Menu var0, int var1, int var2) {
      for (int var3 = var1; var3 < var2; var3++) {
         ItemStack var4 = named("YELLOW_STAINED_GLASS_PANE", " ");
         UiPolish628.clean(var4);
         var0.inv.setItem(var3, var4);
      }
   }

   static void open(Player var0, int var1, int var2) {
      List var3 = homes(var0.getUniqueId());
      List var4 = var3.stream().filter(var1x -> var1 == 0 || worldKind(var1x.world).equals(var1 == 1 ? "farm" : (var1 == 2 ? "small" : "big"))).toList();
      int var5 = Math.max(1, (var4.size() + 35) / 36);
      Homes637.Menu var6 = menu(var0, "MAIN", "", 54, "&eHomes &8| " + category(var1) + (var1 == 0 ? " &8<" + var3.size() + "/" + limit(var0) + ">" : ""));
      var6.filter = var1;
      var6.page = Math.max(0, Math.min(var2, var5 - 1));

      for (int var7 = 0; var7 < 36 && var6.page * 36 + var7 < var4.size(); var7++) {
         Homes637.Home var8 = (Homes637.Home)var4.get(var6.page * 36 + var7);
         var6.inv.setItem(var7, homeItem(var8));
         var6.actions.put(var7, var8.id);
      }

      if (var4.isEmpty()) {
         var6.inv.setItem(13, named("BARRIER", "&cIn dieser Welt hast du kein Home."));
      }

      glass(var6, 36, 45);
      var6.inv
         .setItem(
            48,
            head(
               "3327009cd471884115203860c1daf6d825c0845f8a528c6ef6bd24eb86b4b38b",
               "&eHome Anzahl Information",
               List.of(
                  " &8► &fHier siehst du, wie sich deine",
                  "   &e" + limit(var0) + " Home-Slots &fzusammensetzen.",
                  "",
                  " &8► &7&oHome-Slots durch..",
                  "  &8• &dRang&f: &7" + rankSlots(RankResolver314.resolve(var0)),
                  "  &8• &eMünzen&f: &7" + bonus(var0.getUniqueId(), "coins"),
                  "  &8• &6Quests&f: &7" + bonus(var0.getUniqueId(), "quests")
               )
            )
         );
      ArrayList var9 = new ArrayList();

      for (int var10 = 0; var10 < 4; var10++) {
         var9.add(
            " "
               + (var10 == var1 ? "&7► &b" : "&8• &7")
               + List.of("allen Welten", "den Farmwelten", "den kleinen Plotwelten", "den großen Plotwelten").get(var10)
         );
      }

      var6.inv
         .setItem(
            50,
            named(
               "BEACON",
               "&bWeiteren Home-Slot kaufen",
               " &8• &fKlicke hier, um einen weiteren",
               "   &bHome-Slot &fzu kaufen.",
               "",
               " &8• &fDu kannst dann insgesamt",
               "   &b" + (limit(var0) + 1) + " Homes &fsetzen.",
               "",
               " &8• &7Preis: &e&o" + Shop536.number(slotPrice(var0)) + " ⛀"
            )
         );
      var6.inv
         .setItem(
            49,
            head(
               List.of(
                     "cf40942f364f6cbceffcf1151796410286a48b1aeba77243e218026c09cd1",
                     "253ba96adce020d5b119e45f222f18c9e322566eaa3ee495ff60eeec8b83c57b",
                     "cf7cdeefc6d37fecab676c584bf620832aaaac85375e9fcbff27372492d69f",
                     "9f6bb3ad8daf0c1499b5e46dcf4176c834543553a1a818009e7675e896295e1a"
                  )
                  .get(var1),
               "&eZeige nur Homes von..",
               var9
            )
         );
      if (var6.page > 0) {
         var6.inv.setItem(45, Pets608.model("crate_arrow_left", "&eVorherige Seite", List.of()));
      }

      if (var6.page + 1 < var5) {
         var6.inv.setItem(53, Pets608.model("crate_arrow_right", "&eNächste Seite", List.of()));
      }

      var0.openInventory(var6.inv);
   }

   static long slotPrice(Player var0) {
      return 20000L + 10000L * bonus(var0.getUniqueId(), "coins");
   }

   static void buyMenu(Player var0) {
      Homes637.Menu var1 = menu(var0, "BUY", "", 9, "&8Weiteren Home-Slot kaufen?");

      for (int var2 = 0; var2 < 9; var2++) {
         if (var2 != 4) {
            var1.inv
               .setItem(
                  var2,
                  Pets608.model(
                     var2 == 2 ? "decline_flat" : (var2 == 6 ? "confirm_flat" : "transparent_slot"),
                     var2 < 4 ? "&cAbbrechen" : "&aHome-Slot kaufen",
                     List.of(" &8► &7Preis: &e" + Shop536.number(slotPrice(var0)) + " ⛀")
                  )
               );
         }
      }

      var1.inv
         .setItem(
            4,
            named(
               "BEACON",
               "&bWeiteren Home-Slot kaufen",
               " &8• &fKlicke hier, um einen weiteren",
               "   &bHome-Slot &fzu kaufen.",
               "",
               " &8• &fDu kannst dann insgesamt",
               "   &b" + (limit(var0) + 1) + " Homes &fsetzen.",
               "",
               " &8• &7Preis: &e&o" + Shop536.number(slotPrice(var0)) + " ⛀"
            )
         );
      var0.openInventory(var1.inv);
   }

   static void buy(Player var0) throws Exception {
      int var1 = bonus(var0.getUniqueId(), "coins");
      if (var1 >= 1000) {
         Pets608.no(var0);
      } else {
         Object var2 = Vote552.call(plugin, "economy");
         long var3 = slotPrice(var0);
         Object var5 = Vote552.call(var2, "withdraw", var0.getUniqueId(), var0.getName(), "muenzen", (double)var3);
         if (Boolean.FALSE.equals(var5)) {
            Pets608.no(var0);
         } else {
            try {
               bonus(var0.getUniqueId(), "coins", var1 + 1);
               Vote552.call(var2, "save");
            } catch (Exception var7) {
               Vote552.call(var2, "deposit", var0.getUniqueId(), var0.getName(), "muenzen", (double)var3);
               Vote552.call(var2, "save");
               throw var7;
            }

            var0.closeInventory();
            SpecialRewards576.title(var0, "&a✔", "&7&oWeiteren Home-Slot gekauft");
            var0.playSound(var0.getLocation(), "entity.player.levelup", 1.0F, 1.0F);
         }
      }
   }

   static void edit(Player var0, Homes637.Home var1) {
      Homes637.Menu var2 = menu(var0, "EDIT", var1.id, 27, var1.color + var1.name + " &8bearbeiten");
      var2.revision = var1.revision;
      var2.inv.setItem(0, named("SPRUCE_DOOR", "&cZurück zur Übersicht"));
      var2.inv.setItem(4, homeItem(var1));
      var2.inv.setItem(8, named("LAVA_BUCKET", "&cHome löschen", " &8► &fKlicke hier, um das", "   &fHome zu löschen."));
      glass(var2, 9, 18);
      var2.inv.setItem(20, named("NAME_TAG", "&6Namen ändern", " &8► &fKlicke hier, um den Namen", "   &fdes Homes anzupassen."));
      var2.inv
         .setItem(
            22,
            named(
               "PAINTING",
               "&6Anzeigeitem anpassen",
               " &8► &fKlicke hier, um das aktuelle",
               "   &6Anzeigeitem &fdes Homes zu ändern.",
               "",
               " &8• &7&o*Linksklick* um dein aktuelles",
               "        &eHanditem &7&ozu setzen."
            )
         );
      var2.inv.setItem(24, colorItem(var1.color, "&5Namen Farbe ändern", List.of(" &8► &fKlicke hier, um die Farbe", "   &fdes Namens zu ändern.")));
      var0.openInventory(var2.inv);
   }

   static void deleteMenu(Player var0, Homes637.Home var1) {
      Homes637.Menu var2 = menu(var0, "DELETE", var1.id, 9, "&8Home löschen?");
      var2.revision = var1.revision;

      for (int var3 = 0; var3 < 9; var3++) {
         if (var3 != 4) {
            var2.inv
               .setItem(
                  var3,
                  Pets608.model(
                     var3 == 2 ? "decline_flat" : (var3 == 6 ? "confirm_flat" : "transparent_slot"), var3 < 4 ? "&cAbbrechen" : "&aHome löschen", List.of()
                  )
               );
            var2.actions.put(var3, var3 < 4 ? "cancel" : "delete");
         }
      }

      var2.inv.setItem(4, homeItem(var1));
      MenuSkin557.confirm(var0, var2.inv);
      var0.openInventory(var2.inv);
   }

   static void remove(Player var0, Homes637.Home var1) throws Exception {
      change(() -> data.set(root(var0.getUniqueId()) + "homes." + var1.id, null));
      var0.closeInventory();
      var0.playSound(var0.getLocation(), "block.fire.extinguish", 1.0F, 1.0F);
   }

   static void teleport(Player var0, Homes637.Home var1) {
      if (!Navigation627.blocked(var0)) {
         Location var2 = var1.location();
         if (var2 == null) {
            no(var0, "&cDie Welt dieses Homes ist aktuell nicht erreichbar!");
         } else if (!allowed(var2.getWorld())) {
            no(var0, "&cDieses Home liegt nicht in einer erlaubten Welt!");
         } else {
            var0.closeInventory();
            var0.teleportAsync(var2, TeleportCause.COMMAND).thenAccept(var2x -> {
               if (plugin != null && plugin.isEnabled()) {
                  Bukkit.getScheduler().runTask(plugin, () -> {
                     if (var0.isOnline() && var2x) {
                        var0.playSound(var0.getLocation(), "entity.enderman.teleport", 1.0F, 1.0F);
                        SpecialRewards576.title(var0, "&eHome", "&8► " + var1.color + var1.name);
                     }
                  });
               }
            });
         }
      }
   }

   static void rename(Player var0, Homes637.Home var1, String var2) throws Exception {
      if (!valid(var2)) {
         no(var0, "&cDieser Home-Name ist ungültig!");
      } else {
         Homes637.Home var3 = find(var0.getUniqueId(), var2);
         if (var3 != null && !var3.id.equals(var1.id)) {
            no(var0, "&cDu hast bereits ein Home mit diesem Namen!");
         } else {
            change(() -> {
               data.set(key(var0.getUniqueId(), var1.id) + "name", var2);
               data.set(key(var0.getUniqueId(), var1.id) + "revision", System.nanoTime());
            });
            edit(var0, byId(var0.getUniqueId(), var1.id));
         }
      }
   }

   static void renameDialog(Player var0, Homes637.Home var1) throws Exception {
      Class var2 = Class.forName("io.papermc.paper.registry.data.dialog.action.DialogActionCallback");
      Object var3 = ProxyGuard497.create(var2.getClassLoader(), new Class[]{var2}, (var2x, var3x, var4x) -> {
         if (var3x.getName().equals("accept")) {
            if (var4x[1] instanceof Player var5x && var5x.getUniqueId().equals(var0.getUniqueId())) {
               String var7x = (String)Vote552.call(var4x[0], "getText", "name");
               SpecialRewards576.later(() -> {
                  Homes637.Home var3xx = byId(var5x.getUniqueId(), var1.id);
                  if (var3xx != null && var3xx.revision == var1.revision) {
                     rename(var5x, var3xx, var7x);
                  }
               });
            }

            return null;
         } else {
            return PlayerSystems479.objectMethod(var2x, var3x, var4x);
         }
      });
      Object var4 = Vote552.stat("net.kyori.adventure.text.event.ClickCallback$Options", "builder");
      Vote552.call(var4, "uses", 1);
      Vote552.call(var4, "lifetime", Duration.ofMinutes(2L));
      Object var5 = Vote552.stat("io.papermc.paper.registry.data.dialog.action.DialogAction", "customClick", var3, Vote552.call(var4, "build"));
      Object var6 = Vote552.stat("io.papermc.paper.registry.data.dialog.ActionButton", "create", text("&aBestätigen"), null, 150, var5);
      Object var7 = Vote552.stat("io.papermc.paper.registry.data.dialog.type.DialogType", "notice", var6);
      Object var8 = Vote552.stat("io.papermc.paper.registry.data.dialog.input.DialogInput", "text", "name", 300, text("Eingabe"), true, var1.name, 24, null);
      var0.closeInventory();
      Settings536.showInputs(var0, "Namen ändern", List.of(), var7, List.of(var8));
   }

   static List<String> colors() {
      return List.of("&0", "&1", "&2", "&3", "&4", "&5", "&6", "&7", "&8", "&9", "&a", "&b", "&c", "&d", "&e", "&f", "&g", "&h", "&i", "&j", "&p", "&q", "&s");
   }

   static boolean canColor(Player var0, String var1) {
      if (var1.equals("&e")) {
         return true;
      }

      int var2 = PlayerSystems479.rank(var0);
      if (var1.equals("&s")) {
         return var2 >= 4;
      }

      ConfigurationSection var3 = plugin.getConfig().getConfigurationSection("befehle-regeln.chatcolors.items");
      if (var3 != null) {
         for (String var5 : var3.getKeys(false)) {
            if (var1.equals(var3.getString(var5 + ".code"))) {
               String var6 = var3.getString(var5 + ".permission", "");
               if (!var6.isEmpty() && var0.hasPermission(var6)) {
                  return true;
               }

               String var7 = ChatColor.stripColor(Format532.legacy(var3.getString(var5 + ".apply-text", "Hero"))).toLowerCase(Locale.ROOT);
               return var2 >= (var7.contains("streamer") ? 4 : (var7.contains("platin") ? 3 : (var7.contains("legend") ? 2 : 1)));
            }
         }
      }

      return var2 >= 1;
   }

   static ItemStack colorItem(String var0, String var1, List<String> var2) {
      ItemStack var3 = named("PAPER", var1, var2.toArray(String[]::new));
      ItemMeta var4 = var3.getItemMeta();
      var4.setItemModel(NamespacedKey.minecraft("tpod/home_colors/" + var0.substring(1)));
      var4.setHideTooltip(false);
      var3.setItemMeta(var4);
      return var3;
   }

   static void colors(Player var0, Homes637.Home var1) {
      Homes637.Menu var2 = menu(var0, "COLOR", var1.id, 45, var1.color + var1.name + " &8Farbe");
      var2.revision = var1.revision;
      var2.inv.setItem(0, named("SPRUCE_DOOR", "&cZurück"));
      var2.inv.setItem(3, homeItem(var1));
      var2.inv.setItem(5, colorItem(var1.color, "&5Namen Farbe ändern", List.of()));
      glass(var2, 9, 18);
      int var3 = 18;

      for (String var5 : colors()) {
         if (var3 >= 45) {
            break;
         }

         boolean var6 = canColor(var0, var5);
         var2.inv
            .setItem(
               var3,
               colorItem(
                  var5,
                  var5 + "Farbe auswählen",
                  List.of(var6 ? " &8► &7Klicke, um diese Farbe zu verwenden." : "&cDiese Farbe ist für deinen Rang nicht verfügbar.")
               )
            );
         var2.actions.put(var3++, var5);
      }

      var0.openInventory(var2.inv);
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void click(InventoryClickEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof Homes637.Menu var2) {
         var1.setCancelled(true);
         if (var1.getWhoClicked() instanceof Player var9
            && var2.owner.equals(var9.getUniqueId())
            && var1.getRawSlot() >= 0
            && var1.getRawSlot() < var2.inv.getSize()
            && Set.of(ClickType.LEFT, ClickType.RIGHT).contains(var1.getClick())) {
            int var10 = var1.getRawSlot();

            try {
               if (var2.mode.equals("BUY")) {
                  if (var10 > 4 && !var2.decided) {
                     var2.decided = true;
                     buy(var9);
                  } else if (var10 < 4) {
                     open(var9, 0, 0);
                  }

                  return;
               }

               if (var2.mode.equals("MAIN")) {
                  if (var10 == 50) {
                     buyMenu(var9);
                  } else if (var10 == 49) {
                     Pets608.click(var9);
                     open(var9, Math.floorMod(var2.filter + (var1.isRightClick() ? -1 : 1), 4), 0);
                  } else if (var10 != 45 && var10 != 53) {
                     if (var2.actions.containsKey(var10)) {
                        Homes637.Home var11 = byId(var9.getUniqueId(), var2.actions.get(var10));
                        if (var11 != null) {
                           if (var1.isRightClick()) {
                              edit(var9, var11);
                           } else {
                              teleport(var9, var11);
                           }
                        }
                     }
                  } else {
                     open(var9, var2.filter, var2.page + (var10 == 45 ? -1 : 1));
                  }

                  return;
               }

               Homes637.Home var5 = byId(var9.getUniqueId(), var2.id);
               if (var5 == null || var5.revision != var2.revision) {
                  open(var9, 0, 0);
                  return;
               }

               if (var2.mode.equals("DELETE")) {
                  if (var2.actions.getOrDefault(var10, "").equals("delete")) {
                     remove(var9, var5);
                  } else if (var10 < 4) {
                     edit(var9, var5);
                  }
               } else if (var2.mode.equals("COLOR")) {
                  if (var10 == 0) {
                     edit(var9, var5);
                  } else if (var2.actions.containsKey(var10)) {
                     String var6 = var2.actions.get(var10);
                     if (!canColor(var9, var6)) {
                        Pets608.no(var9);
                        return;
                     }

                     change(() -> {
                        data.set(key(var9.getUniqueId(), var5.id) + "color", var6);
                        data.set(key(var9.getUniqueId(), var5.id) + "revision", System.nanoTime());
                     });
                     var9.closeInventory();
                     var9.playSound(var9.getLocation(), "block.anvil.use", 1.0F, 1.0F);
                     SpecialRewards576.title(var9, var6 + "✔", "&7&oNamenfarbe angepasst!");
                  }
               } else if (var10 == 0) {
                  open(var9, 0, 0);
               } else if (var10 == 8) {
                  deleteMenu(var9, var5);
               } else if (var10 == 20) {
                  renameDialog(var9, var5);
               } else if (var10 == 24) {
                  colors(var9, var5);
               } else if (var10 == 22) {
                  ItemStack var12 = var9.getInventory().getItemInMainHand();
                  if (var12.getType().isAir()) {
                     Pets608.no(var9);
                     return;
                  }

                  String var7 = Base64.getEncoder().encodeToString(var12.asOne().serializeAsBytes());
                  if (var7.length() > 350000) {
                     Pets608.no(var9);
                     return;
                  }

                  change(() -> {
                     data.set(key(var9.getUniqueId(), var5.id) + "item", var7);
                     data.set(key(var9.getUniqueId(), var5.id) + "revision", System.nanoTime());
                  });
                  edit(var9, byId(var9.getUniqueId(), var5.id));
               }
            } catch (Exception var8) {
               CommandUpdate627.error(var9, var8);
            }
         }
      }
   }

   @EventHandler
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof Homes637.Menu) {
         var1.setCancelled(true);
      }
   }

   static boolean run(Player var0, String var1, String[] var2) throws Exception {
      if (!var1.equals("home") && !var1.equals("homes") && !var1.equals("homelist")) {
         if (var1.equals("sethome") && var2.length == 2 && var2[1].equalsIgnoreCase("confirm")) {
            Homes637.Home var5 = find(var0.getUniqueId(), var2[0]);
            if (valid(var2[0]) && allowed(var0.getWorld())) {
               saveHome(var0, var2[0], var0.getLocation().clone(), var5);
            } else {
               no(var0, "&cIn dieser Welt kannst du kein Home setzen oder der Name ist ungültig!");
            }
         } else if (var2.length != 1) {
            var0.sendMessage(text("&cBenutze: &7/" + var1 + " <Name>"));
         } else if (var1.equals("sethome")) {
            set(var0, var2[0]);
         } else {
            Homes637.Home var4 = find(var0.getUniqueId(), var2[0]);
            if (var4 == null) {
               no(var0, "&cDu hast kein Home mit diesem Namen!");
            } else {
               deleteMenu(var0, var4);
            }
         }
      } else if (var2.length == 0) {
         open(var0, 0, 0);
      } else {
         Homes637.Home var3 = find(var0.getUniqueId(), var2[0]);
         if (var3 == null) {
            no(var0, "&cDu hast kein Home mit diesem Namen!");
         } else {
            teleport(var0, var3);
         }
      }

      return true;
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void command(PlayerCommandPreprocessEvent var1) {
      String[] var2 = var1.getMessage().substring(1).split(" +");
      String var3 = CommandUpdate627.root(var2[0]);
      if (Set.of("home", "homes", "homelist", "sethome", "delhome").contains(var3)) {
         var1.setCancelled(true);

         try {
            run(var1.getPlayer(), var3, Arrays.copyOfRange(var2, 1, var2.length));
         } catch (Exception var5) {
            CommandUpdate627.error(var1.getPlayer(), var5);
         }
      }
   }

   static void bind() {
      for (String var1 : List.of("home", "sethome", "delhome")) {
         PluginCommand var2 = plugin.getCommand(var1);
         if (var2 == null) {
            throw new IllegalStateException(var1);
         }

         var2.setPermission(null);
         var2.setExecutor((var1x, var2x, var3, var4x) -> {
            if (var1x instanceof Player var5x) {
               try {
                  return run(var5x, var1, var4x);
               } catch (Exception var7) {
                  CommandUpdate627.error(var5x, var7);
               }
            }

            return true;
         });
         var2.setTabCompleter(
            (var1x, var2x, var3, var4x) -> var1x instanceof Player var5x && var4x.length == 1 && !var1.equals("sethome")
               ? homes(var5x.getUniqueId())
                  .stream()
                  .map(Homes637.Home::name)
                  .filter(var1xx -> var1xx.toLowerCase(Locale.ROOT).startsWith(var4x[0].toLowerCase(Locale.ROOT)))
                  .toList()
               : List.of()
         );

         for (String var4 : var1.equals("home") ? List.of("home", "homes", "homelist") : List.of(var1)) {
            Bukkit.getCommandMap().getKnownCommands().put(var4, var2);
            Bukkit.getCommandMap().getKnownCommands().put("tpod-core:" + var4, var2);
         }

         String var5 = "rank-benefits.commands." + var1;
         plugin.getConfig().set(var5 + ".minimum-rank", "spieler");
         plugin.getConfig().set(var5 + ".prepared-only", false);
         plugin.getConfig().set(var5 + ".aliases", var1.equals("home") ? List.of("homes", "homelist") : List.of());
      }

      plugin.getConfig().set("rank-benefits.commands.homes.prepared-only", true);
      plugin.saveConfig();
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      file = var0.getDataFolder().toPath().resolve("homes.yml");
      data = YamlConfiguration.loadConfiguration(file.toFile());
      listener = new Homes637();
      Bukkit.getPluginManager().registerEvents(listener, var0);
      bind();
   }

   static void close() {
      for (Player var1 : Bukkit.getOnlinePlayers()) {
         if (var1.getOpenInventory().getTopInventory().getHolder() instanceof Homes637.Menu) {
            var1.closeInventory();
         }
      }

      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      plugin = null;
   }

   record Home(
      String id, String name, String world, UUID worldId, double x, double y, double z, float yaw, float pitch, String color, String item, long revision
   ) {
      Location location() {
         World var1 = Bukkit.getWorld(this.worldId);
         return var1 == null ? null : new Location(var1, this.x, this.y, this.z, this.yaw, this.pitch);
      }
   }

   static class Menu implements InventoryHolder {
      Inventory inv;
      UUID owner;
      String mode;
      String id = "";
      int filter;
      int page;
      long revision;
      boolean decided;
      Map<Integer, String> actions = new HashMap<>();

      public Inventory getInventory() {
         return this.inv;
      }
   }
}
