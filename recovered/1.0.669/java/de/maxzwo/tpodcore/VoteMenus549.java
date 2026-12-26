package de.maxzwo.tpodcore;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class VoteMenus549 {
   static final int[] PATH = new int[]{18, 27, 36, 45, 46, 47, 38, 29, 20, 11, 2, 3, 4, 13, 22, 31, 40, 49, 50, 51, 42, 33, 24, 15, 6, 7, 8, 17, 26, 35, 44};

   static Object item(String var0, String var1, List<String> var2) throws Exception {
      Object var3 = Vote549.core("Ui501", "item", var0.toUpperCase(Locale.ROOT), var1, var2);
      Object var4 = Vote549.call(var3, "getItemMeta");

      try {
         Enum var5 = Enum.valueOf((Class<Enum>)Vote549.cls("net.kyori.adventure.text.format.TextDecoration"), "ITALIC");
         Vote549.call(var4, "displayName", Vote549.call(Vote549.component(var1), "decoration", var5, false));
         ArrayList var6 = new ArrayList();

         for (String var8 : var2) {
            var6.add(Vote549.call(Vote549.component(var8), "decoration", var5, false));
         }

         Vote549.call(var4, "lore", var6);
         Vote549.call(var3, "setItemMeta", var4);
      } catch (NoSuchMethodException var9) {
      }

      return var3;
   }

   static boolean voteIcons() throws Exception {
      if (Boolean.TRUE.equals(Vote549.cfg("icons.enabled", true))
         && Boolean.TRUE.equals(Vote549.call(Vote549.call(Vote549.owner, "getConfig"), "get", "resource-pack.enabled", true))) {
         try (InputStream var0 = VoteMenus549.class.getResourceAsStream("/vote549-pack.sha1")) {
            if (var0 == null) {
               return false;
            }

            String var1 = new String(var0.readAllBytes(), StandardCharsets.UTF_8).trim();
            return var1.equalsIgnoreCase(Vote549.call(Vote549.call(Vote549.owner, "getConfig"), "getString", "resource-pack.sha1", "").toString().trim());
         }
      } else {
         return false;
      }
   }

   static Object modelItem(String var0, String var1, String var2, List<String> var3) throws Exception {
      boolean var4 = voteIcons();
      Object var5 = item(var4 ? "PAPER" : var0, var2, var3);
      if (var4) {
         Object var6 = Vote549.call(var5, "getItemMeta");
         Vote549.call(var6, "setItemModel", Vote549.stat("org.bukkit.NamespacedKey", "fromString", "minecraft:tpod/vote/" + var1));
         Vote549.call(var5, "setItemMeta", var6);
      }

      return var5;
   }

   static Object productItem(VoteMenus549.Product var0) throws Exception {
      return !var0.gold && Set.of("Beginner_crate", "Expert_crate", "Luxus_crate").contains(var0.id)
         ? modelItem(var0.material, var0.id.toLowerCase(Locale.ROOT), productName(var0), productLore(var0))
         : item(var0.material, productName(var0), productLore(var0));
   }

   static Object arrow(boolean var0, String var1) throws Exception {
      Object var2 = item("PAPER", var1, List.of());
      Object var3 = Vote549.call(var2, "getItemMeta");
      Object var4 = Vote549.stat("org.bukkit.NamespacedKey", "fromString", "minecraft:tpod/gui/arrow_" + (var0 ? "right" : "left"));
      Vote549.call(var3, "setItemModel", var4);
      Vote549.call(var2, "setItemMeta", var3);
      return var2;
   }

   static Object glass(String var0) throws Exception {
      Object var1 = item(var0 + "_STAINED_GLASS_PANE", " ", List.of());

      try {
         Object var2 = Vote549.call(var1, "getItemMeta");
         Vote549.call(var2, "setHideTooltip", true);
         Vote549.call(var1, "setItemMeta", var2);
      } catch (NoSuchMethodException var3) {
      }

      return var1;
   }

   static Object head(Object var0, String var1, List<String> var2) throws Exception {
      Object var3 = item("PLAYER_HEAD", var1, var2);
      Object var4 = Vote549.call(var3, "getItemMeta");
      Vote549.call(var4, "setOwningPlayer", var0);
      Vote549.call(var3, "setItemMeta", var4);
      return var3;
   }

   static Object icon(boolean var0, String var1, List<String> var2) throws Exception {
      return Vote549.core("GuiSkin490", "icon", item(var0 ? "GREEN_DYE" : "RED_DYE", var1, var2), "Signals536", var0 ? 4 : 0);
   }

   static VoteMenus549.Session create(Object var0, int var1, String var2) throws Exception {
      Object[] var3 = new Object[]{null};
      Object var4 = Vote549.proxy("org.bukkit.inventory.InventoryHolder", (var1x, var2x, var3x) -> var2x.getName().equals("getInventory") ? var3[0] : null);
      if (var1 == 0) {
         Enum var5 = Enum.valueOf((Class<Enum>)Vote549.cls("org.bukkit.event.inventory.InventoryType"), "HOPPER");
         var3[0] = Vote549.stat("org.bukkit.Bukkit", "createInventory", var4, var5, Vote549.component(var2));
      } else {
         var3[0] = Vote549.stat("org.bukkit.Bukkit", "createInventory", var4, var1 * 9, Vote549.component(var2));
      }

      return new VoteMenus549.Session(var3[0], var4, new HashMap<>(), var1 == 0 ? 5 : var1 * 9);
   }

   static void set(VoteMenus549.Session var0, int var1, Object var2, VoteMenus549.Action var3) throws Exception {
      Vote549.call(var0.inv, "setItem", var1, var2);
      if (var3 != null) {
         var0.actions.put(var1, var3);
      }
   }

   static void filler(VoteMenus549.Session var0, String var1, int var2, int var3) throws Exception {
      Object var4 = glass(var1);

      for (int var5 = var2; var5 < var3; var5++) {
         set(var0, var5, var4, null);
      }
   }

   static void show(Object var0, VoteMenus549.Session var1) throws Exception {
      Vote549.sessions.put(Vote549.id(var0), var1);
      Vote549.debug("open " + System.identityHashCode(var1.inv) + " / " + System.identityHashCode(var1.holder));

      try {
         Vote549.call(var0, "openInventory", var1.inv);
      } catch (Exception var3) {
         Vote549.sessions.remove(Vote549.id(var0), var1);
         throw var3;
      }
   }

   static void back(VoteMenus549.Session var0, Object var1, VoteMenus549.Action var2) throws Exception {
      set(var0, 0, item("SPRUCE_DOOR", "&cZurück zur Übersicht", List.of()), var2);
   }

   static List<String> statsLore(Object var0) throws Exception {
      int var1 = Vote549.normalMaximum();
      return new ArrayList<>(
         List.of(
            "&8► &fDeine Coins:",
            " &8• &bVotecoins: " + Vote549.points(var0) + (var1 > 0 ? " &8<&7max: &b" + var1 + "&8>" : ""),
            " &8• &6Goldene Votecoins: " + Vote549.store.gold(Vote549.id(var0)) + " &8<&7max: &6" + Vote549.cap() + "&8>",
            "",
            "&8► &fDu hast bereits &e" + Vote549.store.total(Vote549.id(var0), "all") + "× &ffür",
            "  &funser Netzwerk gevotet!",
            "    &eVielen Dank! ◕‿◕"
         )
      );
   }

   public static void main(Object var0) throws Exception {
      VoteMenus549.Session var1 = create(var0, 3, "          &b&lVOTE-SYSTEM");
      filler(var1, "GRAY", 0, 27);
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
      set(var1, 4, head(var0, "&bDeine Statistiken", statsLore(var0)), () -> statistics(var0));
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
         boolean var4 = Vote549.canVote(var0, var2);
         ArrayList var5 = new ArrayList<>(
            List.of(
               var4 ? "&8► &bHeute noch nicht gevotet." : "&8► &aDu hast bereits gevotet.",
               "",
               "&8• &7&oKlicke, um den Votelink im",
               "  &7&oChat anzeigen zu lassen."
            )
         );
         if (!var4) {
            var5.add("&7Erneut möglich in: &e" + duration(Vote549.nextVote(var0, var2)));
         }

         set(var1, 21 + var2 * 2, item("PAPER", "&b" + Vote549.siteName(var2), var5), () -> Vote549.link(var0, var3));
      }

      set(
         var1,
         22,
         item(
            "CHEST",
            "&eDeine Vote-Belohnungen",
            List.of(
               "&8► &fHeute: &b" + Vote549.rewardToday(var0) + " Votecoins pro Vote",
               "&8► &fJeder 7. Vote-Tag: &b8 pro Vote",
               "",
               "&7&oKlicke für weitere Informationen."
            )
         ),
         () -> rewards(var0)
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
      VoteMenus549.Session var1 = create(var0, 3, "        &bDeine Vote-Statistiken");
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
               "&7Heute: &e" + Vote549.store.total(Vote549.id(var0), "day"),
               "&7Diese Woche: &e" + Vote549.store.total(Vote549.id(var0), "week"),
               "&7Diesen Monat: &e" + Vote549.store.total(Vote549.id(var0), "month"),
               "&7Insgesamt: &e" + Vote549.store.total(Vote549.id(var0), "all")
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
      VoteMenus549.Session var1 = create(var0, 3, "          &eVote-Belohnungen");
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
      List var2 = Vote549.bonus() > 0
         ? List.of(
            "&7Wenn du am selben Tag auf beiden",
            "&7Vote-Seiten votest, erhältst du",
            "&6" + Vote549.bonus() + " goldene Votecoins&7.",
            "",
            "&7Maximaler Kontostand: &6" + Vote549.cap()
         )
         : List.of("&7Goldene Votecoins sind besondere", "&7Coins für den goldenen Vote-Shop.", "", "&7Aktuell ist kein täglicher Bonus aktiv.");
      set(var1, 5, item("GOLD_INGOT", "&6Goldene Votecoins", var2), () -> shop(var0, true, 0));
      show(var0, var1);
   }

   public static void overview(Object var0) throws Exception {
      VoteMenus549.Session var1 = create(var0, 2, "    &d&lVOTE-SHOPS ÜBERSICHT");
      back(var1, var0, () -> main(var0));
      filler(var1, "GRAY", 1, 9);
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
               "  &7&o(Du hast " + Vote549.points(var0) + " Votecoins)",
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
               "  &7&o(Du hast " + Vote549.store.gold(Vote549.id(var0)) + " goldene Votecoins)",
               "",
               "&8• &7&oKlicke, um die Items dieses",
               "  &7&oShops aufzulisten."
            )
         ),
         () -> shop(var0, true, 0)
      );
      show(var0, var1);
   }

   static List<VoteMenus549.Product> products(Object var0, boolean var1) throws Exception {
      ArrayList var2 = new ArrayList();
      String var3 = var1 ? "golden-shop.items" : "normal-shop.items";
      Object var4 = Vote549.call(Vote549.config, "getConfigurationSection", var3);
      if (var4 == null) {
         return var2;
      }

      for (Object var6 : (Set)Vote549.call(var4, "getKeys", false)) {
         String var7 = var3 + "." + var6 + ".";
         if (Boolean.TRUE.equals(Vote549.cfg(var7 + "enabled", false))) {
            int var8 = Vote549.number(var7 + "cost", 0, 1000000);
            String var9 = Vote549.cfg(var7 + "command", "").toString().strip();
            if (var8 > 0 && !var9.isEmpty()) {
               var2.add(
                  new VoteMenus549.Product(
                     var6.toString(), "", Vote549.cfg(var7 + "name", var6).toString(), Vote549.cfg(var7 + "material", "CHEST").toString(), var8, var1, var9
                  )
               );
            }
         }
      }

      return var2;
   }

   static String cost(VoteMenus549.Product var0) {
      return (var0.gold ? "&6" : "&b") + var0.cost + (var0.gold ? " goldene Votecoins" : " Votecoins");
   }

   static List<String> productLore(VoteMenus549.Product var0) throws Exception {
      String var1 = (var0.gold ? "golden-shop.items." : "normal-shop.items.") + var0.id + ".lore";
      ArrayList var2 = new ArrayList((List)Vote549.call(Vote549.config, "getStringList", var1));
      if (var2.isEmpty() && !var0.gold && Set.of("Beginner_crate", "Expert_crate", "Luxus_crate").contains(var0.id)) {
         var2.addAll(List.of("&8► &fEin Crate-Schlüssel, den man", "  &fbei &b/crate &feinlösen kann!"));
      }

      if (!var2.isEmpty()) {
         var2.add("");
      }

      var2.add("&8► &fPreis: " + cost(var0));
      return var2;
   }

   static String productName(VoteMenus549.Product var0) {
      return !var0.gold
            && Set.of("Beginner_crate", "Expert_crate", "Luxus_crate").contains(var0.id)
            && !var0.name.toLowerCase(Locale.ROOT).contains("schlüssel")
         ? var0.name + " Schlüssel"
         : var0.name;
   }

   public static void shop(Object var0, boolean var1, int var2) throws Exception {
      List var3 = products(var0, var1);
      int var4 = var1 ? 27 : 7;
      int var5 = Math.max(1, (var3.size() + var4 - 1) / var4);
      int var6 = Math.max(0, Math.min(var2, var5 - 1));
      int var7 = var1 ? Vote549.store.gold(Vote549.id(var0)) : Vote549.points(var0);
      String var8 = (var1 ? "&6Goldene Votecoins Shop" : "&bVotecoins Shop") + " &8<" + (var7 == 0 ? "&c" : "&a") + var7 + "&8>";
      VoteMenus549.Session var9 = create(var0, var1 ? 6 : 3, var8);
      filler(var9, "GRAY", 0, var9.size);
      back(var9, var0, () -> overview(var0));
      filler(var9, var1 ? "ORANGE" : "LIGHT_BLUE", 9, 18);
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
         VoteMenus549.Product var12 = (VoteMenus549.Product)var3.get(var6 * var4 + var11);
         int var13 = var1 ? 18 + var11 : 19 + var11;
         set(var9, var13, productItem(var12), () -> confirm(var0, var12, var6));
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
         "  &7&o(Du hast " + (var1 ? Vote549.store.gold(Vote549.id(var0)) : Vote549.points(var0)) + (var1 ? " goldene Votecoins)" : " Votecoins)"),
         "",
         "&8• &7&oKlicke, um die Items dieses",
         "  &7&oShops aufzulisten."
      );
   }

   static boolean commandExists(String var0) throws Exception {
      String var1 = var0.strip().replaceFirst("^/", "").split("\\s+", 2)[0];
      return !var1.isEmpty() && Vote549.call(Vote549.call(Vote549.stat("org.bukkit.Bukkit", "getServer"), "getCommandMap"), "getCommand", var1) != null;
   }

   static void confirm(Object var0, VoteMenus549.Product var1, int var2) throws Exception {
      if (var1.gold && Vote549.store.gold(Vote549.id(var0)) < var1.cost || !var1.gold && Vote549.points(var0) < var1.cost) {
         Vote549.msg(var0, "&cDu hast nicht genügend " + (var1.gold ? "goldene Votecoins" : "Votecoins") + "!");
         Vote549.no(var0);
      } else {
         VoteMenus549.Session var3 = create(var0, 0, "       &6Kauf bestätigen?");
         filler(var3, "PURPLE", 0, 5);
         set(var3, 0, icon(false, "&cAbbrechen", List.of()), () -> {
            Vote549.no(var0);
            shop(var0, var1.gold, var2);
         });
         set(var3, 2, productItem(var1), null);
         set(var3, 4, icon(true, "&aKaufen", List.of("&8► &fKlicke, um den Kauf zu bestätigen.")), () -> purchase(var0, var1, var2));
         show(var0, var3);
      }
   }

   static void purchase(Object var0, VoteMenus549.Product var1, int var2) throws Exception {
      if (!Vote549.ready(var0)) {
         Vote549.call(var0, "closeInventory");
      } else {
         UUID var3 = Vote549.id(var0);
         if (Vote549.busy.add(var3)) {
            try {
               List var4 = products(var0, var1.gold);
               VoteMenus549.Product var5 = var4.stream()
                  .filter(var1x -> var1x.id.equals(var1.id) && var1x.category.equals(var1.category))
                  .findFirst()
                  .orElse(null);
               if (var5 == null) {
                  Vote549.msg(var0, "&cDieser Artikel ist gerade nicht verfügbar.");
                  Vote549.no(var0);
                  shop(var0, var1.gold, var2);
               } else if (var5.cost != var1.cost || !var5.command.equals(var1.command)) {
                  Vote549.msg(var0, "&eDas Angebot hat sich geändert. Bitte bestätige den Kauf erneut.");
                  confirm(var0, var5, var2);
               } else if (!commandExists(var5.command)) {
                  Vote549.msg(var0, "&cDiese Belohnung ist gerade nicht verfügbar.");
                  Vote549.no(var0);
                  shop(var0, var5.gold, var2);
               } else {
                  UUID var6 = Vote549.store.reserveCore(var3, var5.id, var5.cost, var5.gold);
                  if (var6 == null) {
                     Vote549.msg(var0, "&cDu hast nicht genügend " + (var5.gold ? "goldene Votecoins" : "Votecoins") + "!");
                     Vote549.no(var0);
                     shop(var0, var5.gold, var2);
                  } else {
                     boolean var7;
                     try {
                        var7 = Boolean.TRUE
                           .equals(
                              Vote549.stat(
                                 "org.bukkit.Bukkit",
                                 "dispatchCommand",
                                 Vote549.stat("org.bukkit.Bukkit", "getConsoleSender"),
                                 var5.command.replace("%player%", Vote549.call(var0, "getName").toString()).replaceFirst("^/", "")
                              )
                           );
                     } catch (Exception var12) {
                        Vote549.log(var12);
                        Vote549.msg(var0, "&cDer Kauf konnte nicht vollständig geprüft werden. Bitte melde dich beim Team.");
                        Vote549.no(var0);
                        shop(var0, var5.gold, var2);
                        return;
                     }

                     Vote549.store.finishCore(var6, var7);
                     if (var7) {
                        Vote549.msg(var0, "&8► &aDu hast " + var5.name + " &afür " + cost(var5) + " &agekauft.");
                     } else {
                        Vote549.msg(var0, "&cDie Belohnung konnte nicht ausgegeben werden. Deine Coins wurden zurückgebucht.");
                        Vote549.no(var0);
                     }

                     shop(var0, var5.gold, var2);
                  }
               }
            } finally {
               Vote549.busy.remove(var3);
            }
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

   public static void calendar(Object var0, YearMonth var1) throws Exception {
      YearMonth var2 = YearMonth.now(Vote549.ZONE);
      if (!var1.isBefore(var2.minusMonths(24L)) && !var1.isAfter(var2.plusMonths(1L))) {
         VoteMenus549.Session var3 = create(var0, 6, "       &eVote-Fortschritt");
         filler(var3, "GRAY", 0, 54);
         back(var3, var0, () -> main(var0));
         if (var1.isAfter(var2.minusMonths(24L))) {
            set(var3, 9, arrow(false, "&eVorheriger Vote-Monat"), () -> calendar(var0, var1.minusMonths(1L)));
         }

         set(var3, 53, arrow(true, "&eNächster Vote-Monat"), () -> {
            if (var1.isBefore(var2.plusMonths(1L))) {
               calendar(var0, var1.plusMonths(1L));
            } else {
               Vote549.no(var0);
            }
         });
         LocalDate var4 = LocalDate.now(Vote549.ZONE);
         LocalDate var5 = Vote549.store.started();

         for (int var6 = 1; var6 <= var1.lengthOfMonth(); var6++) {
            LocalDate var7 = var1.atDay(var6);
            Set var8 = Vote549.votes(var0, var7);
            boolean var9 = var7.isAfter(var4);
            boolean var10 = var7.equals(var4);
            boolean var11 = var7.isBefore(var5) && var8.size() < 2;
            String var12 = (var9 || var10 ? "&e" : (var8.isEmpty() ? "&c" : (var8.size() == 2 ? "&a" : "&6")))
               + var7.format(DateTimeFormatter.ofPattern("d. MMMM", Locale.GERMAN));
            ArrayList var13 = new ArrayList();
            if (!var9) {
               if (var11) {
                  var13.add("&8► &7Keine vollständigen Vote-Daten vorhanden.");
               } else if (var8.isEmpty() && !var10) {
                  var13.add("&8► &cNicht gevotet!");
               } else {
                  var13.add("&8► &fDeine Votes: &b" + var8.size() + "&8/&b2");

                  for (int var14 = 0; var14 < 2; var14++) {
                     var13.add("  " + (var8.contains(Vote549.service(var14)) ? "&a✔ " : "&c✖ ") + Vote549.siteName(var14));
                  }
               }
            }

            if (var9 || var10) {
               if (!var13.isEmpty()) {
                  var13.add("");
               }

               var13.add("&8► &fBelohnung:");
               var13.add("  &8► &b" + (var10 ? Vote549.rewardToday(var0) : 2) + " Votecoins &fpro Vote");
               if (var9) {
                  var13.add("");
                  var13.add("&7Jeder 7. tatsächliche Vote-Tag:");
                  var13.add("&b8 Votecoins &7pro Vote.");
               }
            }

            String var16 = var10
               ? "PLAYER_HEAD"
               : (var9 ? "RAIL" : (var8.size() == 2 ? "LIME_CONCRETE" : (var8.isEmpty() ? "RED_CONCRETE" : "ORANGE_CONCRETE")));
            Object var15 = var10 ? head(var0, var12, var13) : item(var16, var12, var13);
            set(var3, PATH[var6 - 1], var15, null);
         }

         show(var0, var3);
      }
   }

   static boolean owns(Object var0, VoteMenus549.Session var1) throws Exception {
      return var1 != null && (Vote549.call(var0, "getHolder") == var1.holder || Objects.equals(var0, var1.inv));
   }

   public static void clickEvent(Object var0) {
      Vote549.safe(
         () -> {
            Object var1 = Vote549.call(var0, "getWhoClicked");
            VoteMenus549.Session var2 = Vote549.sessions.get(Vote549.id(var1));
            Object var3 = Vote549.call(Vote549.call(var0, "getView"), "getTopInventory");
            Vote549.debug(
               "click slot="
                  + Vote549.call(var0, "getRawSlot")
                  + " top="
                  + System.identityHashCode(var3)
                  + " session="
                  + (var2 == null ? "none" : System.identityHashCode(var2.inv))
                  + " owns="
                  + owns(var3, var2)
            );
            if (owns(var3, var2)) {
               Vote549.call(var0, "setCancelled", true);
               int var4 = ((Number)Vote549.call(var0, "getRawSlot")).intValue();
               String var5 = Vote549.call(var0, "getClick").toString();
               if (var4 >= 0 && var4 < var2.size && Set.of("LEFT", "RIGHT").contains(var5)) {
                  VoteMenus549.Action var6 = var2.actions.remove(var4);
                  if (var6 != null) {
                     Vote549.safe(() -> Vote549.click(var1));
                     Vote549.later(() -> Vote549.safe(() -> {
                        if (Vote549.sessions.get(Vote549.id(var1)) == var2) {
                           try {
                              var6.run();
                              if (Vote549.sessions.get(Vote549.id(var1)) == var2) {
                                 var2.actions.put(var4, var6);
                              }
                           } catch (Exception var5x) {
                              Vote549.log(var5x);
                              Vote549.msg(var1, "&cDie Aktion konnte nicht ausgeführt werden. Bitte versuche es erneut.");
                              Vote549.call(var1, "closeInventory");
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
      Vote549.safe(() -> {
         Object var1 = Vote549.call(var0, "getWhoClicked");
         if (owns(Vote549.call(Vote549.call(var0, "getView"), "getTopInventory"), Vote549.sessions.get(Vote549.id(var1)))) {
            Vote549.call(var0, "setCancelled", true);
         }
      });
   }

   public static void closeEvent(Object var0) {
      Vote549.safe(
         () -> {
            Object var1 = Vote549.call(var0, "getPlayer");
            VoteMenus549.Session var2 = Vote549.sessions.get(Vote549.id(var1));
            Vote549.debug(
               "close inv="
                  + System.identityHashCode(Vote549.call(var0, "getInventory"))
                  + " session="
                  + (var2 == null ? "none" : System.identityHashCode(var2.inv))
                  + " owns="
                  + owns(Vote549.call(var0, "getInventory"), var2)
            );
            if (owns(Vote549.call(var0, "getInventory"), var2)) {
               Vote549.sessions.remove(Vote549.id(var1), var2);
            }
         }
      );
   }

   interface Action {
      void run() throws Exception;
   }

   record Product(String id, String category, String name, String material, int cost, boolean gold, String command) {
   }

   record Session(Object inv, Object holder, Map<Integer, VoteMenus549.Action> actions, int size) {
   }
}
