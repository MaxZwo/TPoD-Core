package de.maxzwo.tpodcore;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;

public final class VoteMenus552 {
   static final String VOTED = "a26ec7cd3b6ae249997137c1b94867c66e97499da071bf50adfd37034132fa03";
   static final String HOW = "badc048a7ce78f7dad72a07da27d85c0916881e5522eeed1e3daf217a38c1a";
   static final String BONUS = "e444ebd4735286f5a7ef316ed7f19d26ca02a19ed16409f927e888f8642d6d";
   static final String GOLD = "61df49f3d3971adc6f024625a3ecc8a43878c301eb7efc099b68e3824944f";
   static final String NEXT = "d8aab6d9a0bdb07c135c97862e4edf3631943851efc545463d68e793ab45a3d3";
   static final String MISSED = "3e623211bda5dd5ab9e76030f86b1c4730b988726eef6a3ab28aa1c1f7d850";
   static final int[] PATH = new int[]{18, 27, 36, 45, 46, 47, 38, 29, 20, 11, 2, 3, 4, 13, 22, 31, 40, 49, 50, 51, 42, 33, 24, 15, 6, 7, 8, 17, 26, 35, 44};

   static Object item(String var0, String var1, List<String> var2) throws Exception {
      Object var3 = Vote552.core("Ui501", "item", var0.toUpperCase(Locale.ROOT), var1, var2);
      Object var4 = Vote552.call(var3, "getItemMeta");

      try {
         Enum var5 = Enum.valueOf((Class<Enum>)Vote552.cls("net.kyori.adventure.text.format.TextDecoration"), "ITALIC");
         Vote552.call(var4, "displayName", Vote552.call(Vote552.component(var1), "decoration", var5, false));
         ArrayList var6 = new ArrayList();

         for (String var8 : var2) {
            var6.add(Vote552.call(Vote552.component(var8), "decoration", var5, false));
         }

         Vote552.call(var4, "lore", var6);
         Vote552.call(var3, "setItemMeta", var4);
      } catch (NoSuchMethodException var9) {
      }

      return var3;
   }

   static boolean voteIcons() throws Exception {
      if (Boolean.TRUE.equals(Vote552.cfg("icons.enabled", true))
         && Boolean.TRUE.equals(Vote552.call(Vote552.call(Vote552.owner, "getConfig"), "get", "resource-pack.enabled", true))) {
         try (InputStream var0 = VoteMenus552.class.getResourceAsStream("/vote552-pack.sha1")) {
            if (var0 == null) {
               return false;
            }

            String var1 = new String(var0.readAllBytes(), StandardCharsets.UTF_8).trim();
            return var1.equalsIgnoreCase(Vote552.call(Vote552.call(Vote552.owner, "getConfig"), "getString", "resource-pack.sha1", "").toString().trim());
         }
      } else {
         return false;
      }
   }

   static Object modelItem(String var0, String var1, String var2, List<String> var3) throws Exception {
      boolean var4 = voteIcons();
      Object var5 = item(var4 ? "PAPER" : var0, var2, var3);
      if (var4) {
         Object var6 = Vote552.call(var5, "getItemMeta");
         Vote552.call(var6, "setItemModel", Vote552.stat("org.bukkit.NamespacedKey", "fromString", "minecraft:tpod/vote/" + var1));
         Vote552.call(var5, "setItemMeta", var6);
      }

      return var5;
   }

   static Object productItem(VoteMenus552.Product var0) throws Exception {
      if (var0.command.startsWith("@special ")) {
         return SpecialRewards576.shopItem(var0.command.substring(9).trim(), var0.cost);
      } else {
         return Set.of("Beginner_crate", "Expert_crate", "Luxus_crate", "Prestige_crate", "Plot_crate", "furniture_tokens").contains(var0.id)
            ? modelItem(var0.material, var0.id.toLowerCase(Locale.ROOT), productName(var0), productLore(var0))
            : item(var0.material, productName(var0), productLore(var0));
      }
   }

   static Object glow(Object var0) throws Exception {
      Object var1 = Vote552.call(var0, "getItemMeta");
      Vote552.call(var1, "setEnchantmentGlintOverride", true);
      Vote552.call(var0, "setItemMeta", var1);
      return var0;
   }

   static Object customHead(String var0, String var1, List<String> var2) throws Exception {
      Object var3 = Vote552.core("Ui501", "head", var0);
      Object var4 = Vote552.call(var3, "getItemMeta");
      Enum var5 = Enum.valueOf((Class<Enum>)Vote552.cls("net.kyori.adventure.text.format.TextDecoration"), "ITALIC");
      Vote552.call(var4, "displayName", Vote552.call(Vote552.component(var1), "decoration", var5, false));
      ArrayList var6 = new ArrayList();

      for (String var8 : var2) {
         var6.add(Vote552.call(Vote552.component(var8), "decoration", var5, false));
      }

      Vote552.call(var4, "lore", var6);
      Vote552.call(var3, "setItemMeta", var4);
      return var3;
   }

   static Object arrow(boolean var0, String var1) throws Exception {
      Object var2 = item("PAPER", var1, List.of());
      Object var3 = Vote552.call(var2, "getItemMeta");
      Object var4 = Vote552.stat("org.bukkit.NamespacedKey", "fromString", "minecraft:tpod/gui/arrow_" + (var0 ? "right" : "left"));
      Vote552.call(var3, "setItemModel", var4);
      Vote552.call(var2, "setItemMeta", var3);
      return var2;
   }

   static Object glass(String var0) throws Exception {
      Object var1 = item(var0 + "_STAINED_GLASS_PANE", " ", List.of());

      try {
         Object var2 = Vote552.call(var1, "getItemMeta");
         Vote552.call(var2, "setHideTooltip", true);
         Vote552.call(var1, "setItemMeta", var2);
      } catch (NoSuchMethodException var3) {
      }

      return var1;
   }

   static Object head(Object var0, String var1, List<String> var2) throws Exception {
      Object var3 = item("PLAYER_HEAD", var1, var2);
      Object var4 = Vote552.call(var3, "getItemMeta");
      Vote552.call(var4, "setOwningPlayer", var0);
      Vote552.call(var3, "setItemMeta", var4);
      return var3;
   }

   static Object icon(boolean var0, String var1, List<String> var2) throws Exception {
      return Vote552.core("GuiSkin490", "icon", item(var0 ? "GREEN_DYE" : "RED_DYE", var1, var2), "Signals536", var0 ? 4 : 0);
   }

   static VoteMenus552.Session create(Object var0, int var1, String var2) throws Exception {
      Object[] var3 = new Object[]{null};
      Object var4 = Vote552.proxy("org.bukkit.inventory.InventoryHolder", (var1x, var2x, var3x) -> var2x.getName().equals("getInventory") ? var3[0] : null);
      if (var1 == 0) {
         Enum var5 = Enum.valueOf((Class<Enum>)Vote552.cls("org.bukkit.event.inventory.InventoryType"), "HOPPER");
         var3[0] = Vote552.stat("org.bukkit.Bukkit", "createInventory", var4, var5, Vote552.component(var2));
      } else {
         var3[0] = Vote552.stat("org.bukkit.Bukkit", "createInventory", var4, var1 * 9, Vote552.component(var2));
      }

      return new VoteMenus552.Session(var3[0], var4, new HashMap<>(), var1 == 0 ? 5 : var1 * 9, var2, LocalDate.now(Vote552.ZONE));
   }

   static void set(VoteMenus552.Session var0, int var1, Object var2, VoteMenus552.Action var3) throws Exception {
      Vote552.call(var0.inv, "setItem", var1, var2);
      if (var3 != null) {
         var0.actions.put(var1, var3);
      }
   }

   static void filler(VoteMenus552.Session var0, String var1, int var2, int var3) throws Exception {
      Object var4 = glass(var1);

      for (int var5 = var2; var5 < var3; var5++) {
         set(var0, var5, var4, null);
      }
   }

   static void show(Object var0, VoteMenus552.Session var1) throws Exception {
      Vote552.sessions.put(Vote552.id(var0), var1);
      Vote552.debug("open " + System.identityHashCode(var1.inv) + " / " + System.identityHashCode(var1.holder));

      try {
         Vote552.call(var0, "openInventory", var1.inv);
      } catch (Exception var3) {
         Vote552.sessions.remove(Vote552.id(var0), var1);
         throw var3;
      }
   }

   static void back(VoteMenus552.Session var0, Object var1, VoteMenus552.Action var2) throws Exception {
      set(var0, 0, item("SPRUCE_DOOR", "&cZurück zur Übersicht", List.of()), var2);
   }

   static List<String> statsLore(Object var0) throws Exception {
      int var1 = Vote552.normalMaximum();
      return new ArrayList<>(
         List.of(
            "&8► &fDeine Coins:",
            " &8• &bVotecoins: " + Vote552.points(var0) + (var1 > 0 ? " &8<&7max: &b" + var1 + "&8>" : ""),
            " &8• &6Goldene Votecoins: " + Vote552.store.gold(Vote552.id(var0)) + " &8<&7max: &6" + Vote552.cap() + "&8>",
            "",
            "&8► &fDu hast bereits &e" + Vote552.store.total(Vote552.id(var0), "all") + "x &ffür",
            "  &funser Netzwerk gevotet!",
            "    &eVielen Dank! ◕‿◕"
         )
      );
   }

   public static void main(Object var0) throws Exception {
      VoteMenus552.Session var1 = create(var0, 3, "          &b&lVOTE-SYSTEM");
      filler(var1, "LIGHT_BLUE", 9, 18);
      set(
         var1,
         2,
         item(
            "POWERED_RAIL",
            "&eVote-Fortschritt",
            List.of(
               "&8► &fVerschaffe dir einen Überblick",
               "  &füber die &eVote-Belohnungen&f.",
               "",
               "&8► &fJe nachdem, wie oft du im Monat",
               "  &bvotest&f, erhältst du abhängig",
               "  &fdavon an besonderen Tagen",
               "  &fextra &eBelohnungen&f."
            )
         ),
         () -> calendar(var0, YearMonth.now(ZoneId.of("Europe/Berlin")))
      );
      set(var1, 4, head(var0, "&bDeine Statistiken", statsLore(var0)), null);
      set(
         var1,
         6,
         modelItem(
            "GOLD_BLOCK",
            "shop",
            "&5Vote-Shop",
            List.of("&8► &fTausche hier deine &bVotecoins", "  &foder &6goldenen Votecoins &ffür", "  &fspezielle Belohnungen ein.")
         ),
         () -> overview(var0)
      );

      for (int var2 = 0; var2 < 2; var2++) {
         int var3 = var2;
         boolean var4 = Vote552.canVote(var0, var2);
         if (var4) {
            List var5 = List.of("&8► &bHeute noch nicht gevotet.", "", "&8• &7&oKlicke, um den Votelink im", "  &7&oChat anzeigen zu lassen.");
            set(var1, 21 + var2 * 2, glow(item("PAPER", "&b" + Vote552.siteName(var2), var5)), () -> {
               if (Vote552.canVote(var0, var3)) {
                  Vote552.link(var0, var3);
               } else {
                  main(var0);
               }
            });
         } else {
            set(
               var1,
               21 + var2 * 2,
               customHead(
                  "a26ec7cd3b6ae249997137c1b94867c66e97499da071bf50adfd37034132fa03", "&7" + Vote552.siteName(var2), List.of("&8► &a&oBereits gevotet!")
               ),
               null
            );
         }
      }

      set(
         var1,
         22,
         customHead(
            "badc048a7ce78f7dad72a07da27d85c0916881e5522eeed1e3daf217a38c1a",
            "&e&oSo kannst du voten..",
            List.of(
               "&8► &fDu kannst jeden Tag",
               "  &fauf &b2 Voteseiten &ffür",
               "  &funser Netzwerk abstimmen.",
               "",
               "&8► &fKlicke dazu auf eines der",
               "  &fbeiden &bPapiere&f, um den",
               "  &eVotelink &fder jeweiligen",
               "  &bVoteseite &fzu erhalten.",
               "",
               "&8► &7&oDirekte Ausgabe im Chat",
               "  &7&oder Votelinks: &b&o'/vote links'"
            )
         ),
         null
      );
      show(var0, var1);
   }

   static String duration(long var0) {
      var0 = Math.max(0L, var0);
      long var2 = var0 / 86400L;
      long var4 = var0 / 3600L % 24L;
      long var6 = var0 / 60L % 60L;
      long var8 = var0 % 60L;
      if (var2 > 0L) {
         return var2 + (var2 == 1L ? " Tag" : " Tage") + (var4 > 0L ? " " + var4 + (var4 == 1L ? " Stunde" : " Stunden") : "");
      } else if (var4 > 0L) {
         return var4 + (var4 == 1L ? " Stunde" : " Stunden") + (var6 > 0L ? " " + var6 + (var6 == 1L ? " Minute" : " Minuten") : "");
      } else {
         return var6 > 0L
            ? var6 + (var6 == 1L ? " Minute" : " Minuten") + (var8 > 0L ? " " + var8 + (var8 == 1L ? " Sekunde" : " Sekunden") : "")
            : var8 + (var8 == 1L ? " Sekunde" : " Sekunden");
      }
   }

   public static void statistics(Object var0) throws Exception {
      VoteMenus552.Session var1 = create(var0, 3, "        &bDeine Vote-Statistiken");
      filler(var1, "LIGHT_BLUE", 9, 18);
      back(var1, var0, () -> main(var0));
      set(var1, 4, head(var0, "&bDeine Statistiken", statsLore(var0)), null);
      set(
         var1,
         20,
         item(
            "CLOCK",
            "&eDeine Votes",
            List.of(
               "&7Heute: &e" + Vote552.store.total(Vote552.id(var0), "day"),
               "&7Diese Woche: &e" + Vote552.store.total(Vote552.id(var0), "week"),
               "&7Diesen Monat: &e" + Vote552.store.total(Vote552.id(var0), "month"),
               "&7Insgesamt: &e" + Vote552.store.total(Vote552.id(var0), "all")
            )
         ),
         null
      );
      set(
         var1,
         22,
         item("POWERED_RAIL", "&eDein Vote-Fortschritt", List.of("&8► &fKlicke, um den Kalender zu öffnen.")),
         () -> calendar(var0, YearMonth.now(ZoneId.of("Europe/Berlin")))
      );
      set(var1, 24, item("CHEST", "&dVote-Shops", List.of("&8► &fKlicke, um die Shops zu öffnen.")), () -> overview(var0));
      show(var0, var1);
   }

   static void rewards(Object var0) throws Exception {
      VoteMenus552.Session var1 = create(var0, 3, "          &eVote-Belohnungen");
      back(var1, var0, () -> main(var0));
      filler(var1, "YELLOW", 9, 18);
      set(
         var1,
         3,
         item(
            "NETHER_STAR",
            "&bVotecoins",
            List.of(
               "&7Pro bestätigtem Vote erhältst du",
               "&b2 Votecoins&7.",
               "",
               "&7Jeder 7. Vote-Tag: &b8 pro Vote&7.",
               "&7Pausentage setzen nichts zurück.",
               "",
               "&7Mit diesen Coins kannst du im",
               "&bVotecoins-Shop &7einkaufen."
            )
         ),
         () -> shop(var0, false, 0)
      );
      List var2 = Vote552.bonus() > 0
         ? List.of(
            "&7Wenn du am selben Tag auf beiden",
            "&7Vote-Seiten votest, erhältst du",
            "&6" + Vote552.bonus() + " goldene Votecoins&7.",
            "",
            "&7Maximaler Kontostand: &6" + Vote552.cap()
         )
         : List.of("&7Goldene Votecoins sind besondere", "&7Coins für den goldenen Vote-Shop.", "", "&7Aktuell ist kein täglicher Bonus aktiv.");
      set(var1, 5, item("GOLD_INGOT", "&6Goldene Votecoins", var2), () -> shop(var0, true, 0));
      show(var0, var1);
   }

   public static void overview(Object var0) throws Exception {
      VoteMenus552.Session var1 = create(var0, 2, "   &5&lVOTE-SHOPS ÜBERSICHT");
      back(var1, var0, () -> main(var0));
      filler(var1, "PURPLE", 9, 18);
      set(
         var1,
         3,
         item(
            "NETHER_STAR",
            "&bVotecoins Shop",
            List.of(
               "&8► &fIn diesem Shop kannst du",
               "  &fdeine &bVotecoins &fin Items",
               "  &fumwandeln.",
               "",
               "&8► &fWährung: &bVotecoins",
               "  &7&o(Du hast " + Vote552.points(var0) + " Votecoins)",
               "",
               "&8• &7&oKlicke, um die Items dieses",
               "  &7&oShops aufzulisten."
            )
         ),
         () -> shop(var0, false, 0)
      );
      set(
         var1,
         5,
         item(
            "GOLD_INGOT",
            "&6Goldene Votecoins Shop",
            List.of(
               "&8► &fIn diesem Shop kannst du",
               "  &fdeine &6goldenen Votecoins",
               "  &fin Items umwandeln.",
               "",
               "&8► &fWährung: &6goldene Votecoins",
               "  &7&o(Du hast " + Vote552.store.gold(Vote552.id(var0)) + " goldene Votecoins)",
               "",
               "&8• &7&oKlicke, um die Items dieses",
               "  &7&oShops aufzulisten."
            )
         ),
         () -> shop(var0, true, 0)
      );
      show(var0, var1);
   }

   static List<VoteMenus552.Product> products(Object var0, boolean var1) throws Exception {
      ArrayList var2 = new ArrayList();
      String var3 = var1 ? "golden-shop.items" : "normal-shop.items";
      Object var4 = Vote552.call(Vote552.config, "getConfigurationSection", var3);
      if (var4 == null) {
         return var2;
      }

      for (Object var6 : (Set)Vote552.call(var4, "getKeys", false)) {
         String var7 = var3 + "." + var6 + ".";
         if (Boolean.TRUE.equals(Vote552.cfg(var7 + "enabled", false))) {
            int var8 = Vote552.number(var7 + "cost", 0, 1000000);
            String var9 = CrateEngine556.normalizeShop(Vote552.cfg(var7 + "command", "").toString().strip());
            if (var8 > 0 && !var9.isEmpty()) {
               var2.add(
                  new VoteMenus552.Product(
                     var6.toString(), "", Vote552.cfg(var7 + "name", var6).toString(), Vote552.cfg(var7 + "material", "CHEST").toString(), var8, var1, var9
                  )
               );
            }
         }
      }

      var2.sort(Comparator.comparingInt(var0x -> {
         return switch (var0x.id.toLowerCase(Locale.ROOT)) {
            case "beginner_crate" -> 0;
            case "expert_crate" -> 1;
            case "luxus_crate" -> 2;
            case "head_choice" -> 3;
            case "repair_stone" -> 4;
            case "own_hologram" -> 5;
            default -> 6;
         };
      }));
      return var2;
   }

   static String cost(VoteMenus552.Product var0) {
      return (var0.gold ? "&6" : "&b")
         + var0.cost
         + (var0.gold ? (var0.cost == 1 ? " goldener Votecoin" : " goldene Votecoins") : (var0.cost == 1 ? " Votecoin" : " Votecoins"));
   }

   static List<String> productLore(VoteMenus552.Product var0) throws Exception {
      String var1 = (var0.gold ? "golden-shop.items." : "normal-shop.items.") + var0.id + ".lore";
      ArrayList var2 = new ArrayList((List)Vote552.call(Vote552.config, "getStringList", var1));
      if (var0.id.equals("furniture_tokens")) {
         var2.replaceAll(var0x -> var0x.replace("&9", tokenColor()));
      }

      if (var2.isEmpty() && !var0.gold && Set.of("Beginner_crate", "Expert_crate", "Luxus_crate").contains(var0.id)) {
         var2.addAll(List.of("&8► &fEin Crate-Schlüssel, den man", "  &fbei &b/crate &feinlösen kann!"));
      }

      if (!var2.isEmpty()) {
         var2.add("");
      }

      var2.add("&8► &fPreis: " + cost(var0));
      return var2;
   }

   static String tokenColor() {
      return "#5645BC";
   }

   static String productName(VoteMenus552.Product var0) {
      if (var0.command.startsWith("@crate ")) {
         String[] var1 = var0.command.trim().split("\\s+");
         CrateEngine556.Type var2 = var1.length > 1 ? CrateEngine556.type(var1[1]) : null;
         if (var2 != null) {
            boolean var3 = !Set.of("Plot", "Prestige").contains(var2.id);
            return LegacyComponentSerializer.builder()
               .character('&')
               .hexColors()
               .build()
               .serialize(CratePreview567.title(var2.id, var2.id + " Crate" + (var3 ? " Schlüssel" : "")));
         }
      }

      if (var0.id.equals("furniture_tokens")) {
         return tokenColor() + "500 Möbeltokens";
      } else {
         return !var0.gold
               && Set.of("Beginner_crate", "Expert_crate", "Luxus_crate").contains(var0.id)
               && !var0.name.toLowerCase(Locale.ROOT).contains("schlüssel")
            ? var0.name + " Schlüssel"
            : var0.name;
      }
   }

   public static void shop(Object var0, boolean var1, int var2) throws Exception {
      List var3 = products(var0, var1);
      int var4 = var1 ? 27 : 7;
      int var5 = Math.max(1, (var3.size() + var4 - 1) / var4);
      int var6 = Math.max(0, Math.min(var2, var5 - 1));
      int var7 = var1 ? Vote552.store.gold(Vote552.id(var0)) : Vote552.points(var0);
      String var8 = (var1 ? "&6Goldene Votecoins Shop" : "&bVotecoins Shop") + " &8<" + (var7 == 0 ? "&c" : "&8") + var7 + "&8>";
      VoteMenus552.Session var9 = create(var0, var1 ? 6 : 3, var8);
      back(var9, var0, () -> overview(var0));
      filler(var9, var1 ? "ORANGE" : "CYAN", 9, 18);
      set(var9, 3, item("NETHER_STAR", "&bVotecoins Shop", shopLore(var0, false)), () -> shop(var0, false, 0));
      set(var9, 5, item("GOLD_INGOT", "&6Goldene Votecoins Shop", shopLore(var0, true)), () -> shop(var0, true, 0));
      if (var6 > 0) {
         set(var9, var1 ? 45 : 7, arrow(false, "&eVorherige Seite"), () -> shop(var0, var1, var6 - 1));
      }

      if (var6 + 1 < var5) {
         set(var9, var1 ? 53 : 8, arrow(true, "&eNächste Seite"), () -> shop(var0, var1, var6 + 1));
      }

      int var10 = Math.min(var4, var3.size() - var6 * var4);

      for (int var11 = 0; var11 < var10; var11++) {
         VoteMenus552.Product var12 = (VoteMenus552.Product)var3.get(var6 * var4 + var11);
         int var13 = var1 ? Vote552.number("golden-shop.items." + var12.id + ".slot", 18 + var11, 53) : 19 + var11;
         set(var9, var13, productItem(var12), () -> {
            if (var12.gold) {
               confirm(var0, var12, var6);
            } else {
               purchase(var0, var12, var6);
            }
         });
      }

      if (var3.isEmpty()) {
         set(
            var9, var1 ? 31 : 22, item("BARRIER", "&7Keine Artikel verfügbar", List.of("&7Die Belohnungen für diesen Shop", "&7werden noch festgelegt.")), null
         );
      }

      show(var0, var9);
   }

   static List<String> shopLore(Object var0, boolean var1) throws Exception {
      return List.of(
         "&8► &fIn diesem Shop kannst du",
         var1 ? "  &fdeine &6goldenen Votecoins" : "  &fdeine &bVotecoins &fin Items",
         var1 ? "  &fin Items umwandeln." : "  &fumwandeln.",
         "",
         "&8► &fWährung: " + (var1 ? "&6goldene Votecoins" : "&bVotecoins"),
         "  &7&o(Du hast " + (var1 ? Vote552.store.gold(Vote552.id(var0)) : Vote552.points(var0)) + (var1 ? " goldene Votecoins)" : " Votecoins)"),
         "",
         "&8• &7&oKlicke, um die Items dieses",
         "  &7&oShops aufzulisten."
      );
   }

   static boolean commandExists(String var0) throws Exception {
      if (var0.startsWith("@special ")) {
         return Set.of("head_choice", "repair_stone", "own_hologram").contains(var0.substring(9).trim());
      }

      if (var0.startsWith("@crate ")) {
         String[] var2 = var0.split("\\s+");
         return var2.length >= 2 && CrateEngine556.available(var2[1]);
      }

      if (var0.startsWith("@tokens ")) {
         return true;
      }

      String var1 = var0.strip().replaceFirst("^/", "").split("\\s+", 2)[0];
      return !var1.isEmpty() && Vote552.call(Vote552.call(Vote552.stat("org.bukkit.Bukkit", "getServer"), "getCommandMap"), "getCommand", var1) != null;
   }

   static void confirm(Object var0, VoteMenus552.Product var1, int var2) throws Exception {
      if ((!var1.gold || Vote552.store.gold(Vote552.id(var0)) >= var1.cost) && (var1.gold || Vote552.points(var0) >= var1.cost)) {
         VoteMenus552.Session var3 = create(var0, 0, "          &8Artikel kaufen?");
         set(var3, 0, icon(false, "&cKauf abbrechen", List.of()), () -> shop(var0, var1.gold, var2));
         set(var3, 2, productItem(var1), null);
         set(var3, 4, icon(true, "&aArtikel kaufen", List.of("&8► &fKostet: " + cost(var1))), () -> purchase(var0, var1, var2));
         show(var0, var3);
      } else {
         Vote552.reject(var0);
      }
   }

   static void purchase(Object var0, VoteMenus552.Product var1, int var2) throws Exception {
      if (!Vote552.ready(var0)) {
         Vote552.call(var0, "closeInventory");
      } else {
         UUID var3 = Vote552.id(var0);
         if (Vote552.busy.add(var3)) {
            try {
               List var4 = products(var0, var1.gold);
               VoteMenus552.Product var5 = var4.stream()
                  .filter(var1x -> var1x.id.equals(var1.id) && var1x.category.equals(var1.category))
                  .findFirst()
                  .orElse(null);
               if (var5 == null) {
                  Vote552.msg(var0, "&cDieser Artikel ist gerade nicht verfügbar.");
                  Vote552.no(var0);
                  shop(var0, var1.gold, var2);
                  return;
               }

               if (var5.cost != var1.cost || !var5.command.equals(var1.command)) {
                  Vote552.msg(var0, "&eDas Angebot hat sich geändert. Bitte bestätige den Kauf erneut.");
                  if (var5.gold) {
                     confirm(var0, var5, var2);
                  } else {
                     shop(var0, false, var2);
                  }

                  return;
               }

               if (var5.gold && Vote552.store.gold(Vote552.id(var0)) < var5.cost || !var5.gold && Vote552.points(var0) < var5.cost) {
                  Vote552.reject(var0);
                  shop(var0, var5.gold, var2);
                  return;
               }

               if (!commandExists(var5.command)) {
                  Vote552.msg(var0, "&cDiese Belohnung ist gerade nicht verfügbar.");
                  Vote552.no(var0);
                  shop(var0, var5.gold, var2);
                  return;
               }

               if (var5.command.startsWith("@special ") && !SpecialRewards576.room((Player)var0, var5.command.substring(9).trim())) {
                  Vote552.no(var0);
                  Vote552.msg(var0, "&cDu hast nicht genügend Platz in deinem Inventar.");
                  return;
               }

               if (!var5.command.startsWith("@crate ") || CrateEngine556.shopRoom(var0, var5.command)) {
                  UUID var6 = Vote552.store.reserveCore(var3, var5.id, var5.cost, var5.gold);
                  if (var6 == null) {
                     Vote552.reject(var0);
                     shop(var0, var5.gold, var2);
                     return;
                  }

                  boolean var7;
                  try {
                     if (var5.command.startsWith("@special ")) {
                        var7 = SpecialRewards576.give((Player)var0, var5.command.substring(9).trim());
                     } else if (var5.command.startsWith("@crate ")) {
                        var7 = CrateEngine556.giveShop(var0, var5.command);
                     } else if (var5.command.startsWith("@tokens ")) {
                        int var8 = Integer.parseInt(var5.command.substring(8).trim());
                        Object var9 = Vote552.call(Vote552.owner, "economy");
                        Vote552.call(var9, "deposit", var3, Vote552.call(var0, "getName").toString(), "moebeltokens", (double)var8);
                        Vote552.call(var9, "save");
                        var7 = true;
                     } else {
                        var7 = Boolean.TRUE
                           .equals(
                              Vote552.stat(
                                 "org.bukkit.Bukkit",
                                 "dispatchCommand",
                                 Vote552.stat("org.bukkit.Bukkit", "getConsoleSender"),
                                 var5.command.replace("%player%", Vote552.call(var0, "getName").toString()).replaceFirst("^/", "")
                              )
                           );
                     }
                  } catch (Exception var13) {
                     Vote552.log(var13);
                     Vote552.msg(var0, "&cDer Kauf konnte nicht vollständig geprüft werden. Bitte melde dich beim Team.");
                     Vote552.no(var0);
                     shop(var0, var5.gold, var2);
                     return;
                  }

                  Vote552.store.finishCore(var6, var7);
                  if (var7) {
                     Vote552.purchased(var0, productName(var5));
                  } else {
                     Vote552.msg(var0, "&cDie Belohnung konnte nicht ausgegeben werden. Deine Coins wurden zurückgebucht.");
                     Vote552.no(var0);
                  }

                  shop(var0, var5.gold, var2);
                  return;
               }

               Vote552.no(var0);
               Vote552.msg(var0, "&cDu hast nicht genügend Platz in deinem Inventar.");
            } finally {
               Vote552.busy.remove(var3);
            }
         }
      }
   }

   static void refresh(Object var0) throws Exception {
      VoteMenus552.Session var1 = Vote552.sessions.get(Vote552.id(var0));
      if (var1 != null) {
         if (var1.title.contains("VOTE-SYSTEM")) {
            main(var0);
         } else if (var1.title.contains("VOTE-FORTSCHRITT")) {
            calendar(var0, YearMonth.now(Vote552.ZONE));
         }
      }
   }

   static int daySlot(YearMonth var0, int var1) {
      if (var1 >= 1 && var1 <= var0.lengthOfMonth()) {
         return PATH[var1 - 1];
      } else {
         throw new IllegalArgumentException("Ungültiger Tag");
      }
   }

   static int projectedOrdinal(Object var0, LocalDate var1) throws Exception {
      LocalDate var2 = LocalDate.now(Vote552.ZONE);
      return YearMonth.from(var2).equals(YearMonth.from(var1))
         ? Vote552.store.streak(Vote552.id(var0), var2, true) + (int)ChronoUnit.DAYS.between(var2, var1)
         : var1.getDayOfMonth();
   }

   static List<String> linksLore(Object var0, LocalDate var1) throws Exception {
      Set var2 = Vote552.votes(var0, var1);
      if (Vote552.store.revived(Vote552.id(var0), var1)) {
         var2 = Vote552.SERVICES;
      }

      return List.of(
         "&8► " + (var2.contains(Vote552.service(0)) ? "&a" : "&c") + Vote552.siteName(0),
         "&8► " + (var2.contains(Vote552.service(1)) ? "&a" : "&c") + Vote552.siteName(1)
      );
   }

   public static void calendar(Object var0, YearMonth var1) throws Exception {
      YearMonth var2 = YearMonth.now(Vote552.ZONE);
      VoteMenus552.Session var3 = create(var0, 6, "       &e&lVOTE-FORTSCHRITT");
      filler(var3, "GRAY", 0, 54);
      back(var3, var0, () -> main(var0));
      set(
         var3,
         53,
         customHead(
            "d8aab6d9a0bdb07c135c97862e4edf3631943851efc545463d68e793ab45a3d3",
            "&eNächster Vote-Monat",
            List.of(
               "&8► &fIm kommenden Monat setzt",
               "  &fsich der &eVote-Fortschritt",
               "  &fzurück und du kannst dir",
               "  &fdie &eBelohnungen &ferneut",
               "  &fdurch das &bVoten &fabholen."
            )
         ),
         null
      );
      LocalDate var4 = LocalDate.now(Vote552.ZONE);

      for (int var5 = 1; var5 <= var2.lengthOfMonth(); var5++) {
         LocalDate var6 = var2.atDay(var5);
         Set var7 = Vote552.votes(var0, var6);
         boolean var8 = var6.equals(var4);
         boolean var9 = var6.isAfter(var4);
         boolean var10 = Vote552.store.tracked(Vote552.id(var0), var6);
         int var11 = var8
            ? Vote552.store.streak(Vote552.id(var0), var6, true)
            : (var9 ? projectedOrdinal(var0, var6) : Vote552.store.streak(Vote552.id(var0), var6, false));
         int var12 = var11 > 0 && var11 % 7 == 0 ? 8 : 2;
         boolean var13 = var11 == 25;
         String var14 = var6.format(DateTimeFormatter.ofPattern("d. MMMM", Locale.GERMAN));
         Object var15;
         if (var8) {
            ArrayList var16 = new ArrayList<>(List.of("&8• &fBelohnung:", "  &8► &b" + var12 + " Votecoins &fpro Vote", ""));
            var16.addAll(linksLore(var0, var6));
            if (var13 && Vote552.store.monthGold(Vote552.id(var0), var2) == 0) {
               goldLore(var16);
            }

            var15 = head(var0, "&eAktueller Tag", var16);
         } else if (var9 || var7.isEmpty() && !var10) {
            if (!var9) {
               var15 = customHead("3e623211bda5dd5ab9e76030f86b1c4730b988726eef6a3ab28aa1c1f7d850", "&c" + var14, List.of("&8► &cNicht gevotet!"));
            } else {
               ArrayList var17 = new ArrayList<>(List.of("&8• &fBelohnung:", "  &8► &b" + var12 + " Votecoins &fpro Vote"));
               if (var13) {
                  goldLore(var17);
               }

               var15 = var13
                  ? customHead("61df49f3d3971adc6f024625a3ecc8a43878c301eb7efc099b68e3824944f", "&6" + var14, var17)
                  : (
                     var12 == 8
                        ? customHead("e444ebd4735286f5a7ef316ed7f19d26ca02a19ed16409f927e888f8642d6d", "&e" + var14, var17)
                        : item("RAIL", "&e" + var14, var17)
                  );
            }
         } else {
            var15 = item("POWERED_RAIL", "&a" + var14 + " &8<&a&oGevotet&8>", linksLore(var0, var6));
         }

         set(var3, PATH[var5 - 1], var15, null);
      }

      show(var0, var3);
   }

   static void goldLore(List<String> var0) {
      var0.addAll(List.of("", "&8&m──── &6&lEXTRA &8&m────", "&fBeim Erreichen dieses Tages", "&ferhältst du beim &b1. Vote&f:", "&8► &61 goldener Votecoin"));
   }

   static boolean owns(Object var0, VoteMenus552.Session var1) throws Exception {
      return var1 != null && (Vote552.call(var0, "getHolder") == var1.holder || Objects.equals(var0, var1.inv));
   }

   public static void clickEvent(Object var0) {
      Vote552.safe(
         () -> {
            Object var1 = Vote552.call(var0, "getWhoClicked");
            VoteMenus552.Session var2 = Vote552.sessions.get(Vote552.id(var1));
            Object var3 = Vote552.call(Vote552.call(var0, "getView"), "getTopInventory");
            Vote552.debug(
               "click slot="
                  + Vote552.call(var0, "getRawSlot")
                  + " top="
                  + System.identityHashCode(var3)
                  + " session="
                  + (var2 == null ? "none" : System.identityHashCode(var2.inv))
                  + " owns="
                  + owns(var3, var2)
            );
            if (owns(var3, var2)) {
               Vote552.call(var0, "setCancelled", true);
               int var4 = ((Number)Vote552.call(var0, "getRawSlot")).intValue();
               String var5 = Vote552.call(var0, "getClick").toString();
               if (var4 >= 0 && var4 < var2.size && Set.of("LEFT", "RIGHT").contains(var5)) {
                  VoteMenus552.Action var6 = var2.actions.remove(var4);
                  if (var6 != null) {
                     Vote552.later(() -> Vote552.safe(() -> {
                        if (Vote552.sessions.get(Vote552.id(var1)) == var2) {
                           try {
                              var6.run();
                              if (Vote552.sessions.get(Vote552.id(var1)) == var2) {
                                 var2.actions.put(var4, var6);
                              }
                           } catch (Exception var5x) {
                              Vote552.log(var5x);
                              Vote552.msg(var1, "&cDie Aktion konnte nicht ausgeführt werden. Bitte versuche es erneut.");
                              Vote552.call(var1, "closeInventory");
                           }
                        }
                     }));
                  }
               }
            }
         }
      );
   }

   public static void dragEvent(Object var0) {
      Vote552.safe(() -> {
         Object var1 = Vote552.call(var0, "getWhoClicked");
         if (owns(Vote552.call(Vote552.call(var0, "getView"), "getTopInventory"), Vote552.sessions.get(Vote552.id(var1)))) {
            Vote552.call(var0, "setCancelled", true);
         }
      });
   }

   public static void closeEvent(Object var0) {
      Vote552.safe(
         () -> {
            Object var1 = Vote552.call(var0, "getPlayer");
            VoteMenus552.Session var2 = Vote552.sessions.get(Vote552.id(var1));
            Vote552.debug(
               "close inv="
                  + System.identityHashCode(Vote552.call(var0, "getInventory"))
                  + " session="
                  + (var2 == null ? "none" : System.identityHashCode(var2.inv))
                  + " owns="
                  + owns(Vote552.call(var0, "getInventory"), var2)
            );
            if (owns(Vote552.call(var0, "getInventory"), var2)) {
               Vote552.sessions.remove(Vote552.id(var1), var2);
            }
         }
      );
   }

   interface Action {
      void run() throws Exception;
   }

   record Product(String id, String category, String name, String material, int cost, boolean gold, String command) {
   }

   record Session(Object inv, Object holder, Map<Integer, VoteMenus552.Action> actions, int size, String title, LocalDate date) {
   }
}
