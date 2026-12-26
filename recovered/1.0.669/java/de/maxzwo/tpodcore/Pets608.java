package de.maxzwo.tpodcore;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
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
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class Pets608 implements Listener {
   static JavaPlugin plugin;
   static YamlConfiguration cfg;
   static Path config;
   static final LinkedHashMap<String, Pets608.Pet> pets = new LinkedHashMap<>();
   static final LinkedHashMap<String, Pets608.Effect> effects = new LinkedHashMap<>();
   static Pets608 listener;
   static BukkitTask timer;
   static int ticks;

   static Component text(String var0) {
      return SpecialRewards576.text(var0);
   }

   static String path(UUID var0) {
      return "players." + var0 + ".";
   }

   static String prefs(UUID var0) {
      return path(var0) + "pet-settings.";
   }

   static List<String> strings(JsonArray var0) {
      ArrayList var1 = new ArrayList();

      for (JsonElement var3 : var0) {
         var1.add(var3.getAsString());
      }

      return var1;
   }

   static Set<String> owned(UUID var0) {
      LinkedHashSet var1 = new LinkedHashSet();
      var1.add("mini_me");
      if (LuxuryAccounts582.data != null) {
         for (String var3 : LuxuryAccounts582.owned(var0)) {
            if (pets.containsKey(var3)) {
               var1.add(var3);
            }
         }
      }

      return var1;
   }

   static boolean unlocked(UUID var0, String var1) {
      return var1.equals("mini_me") || owned(var0).contains(var1);
   }

   static String selected(UUID var0) {
      return LuxuryAccounts582.data == null ? "" : LuxuryAccounts582.data.getString(path(var0) + "selected", "");
   }

   static String morph(UUID var0) {
      return LuxuryAccounts582.data == null ? "" : LuxuryAccounts582.data.getString(prefs(var0) + "morph", "");
   }

   static boolean eligible(Player var0) {
      return !var0.isDead()
         && !cfg.getStringList("disabled-worlds").stream().anyMatch(var1 -> var1.equalsIgnoreCase(var0.getWorld().getName()))
         && !Crates555.busy(var0)
         && var0.getGameMode() != GameMode.SPECTATOR
         && !Staff523.active(var0);
   }

   static void set(UUID var0, String var1, Object var2) throws Exception {
      String var3 = path(var0) + var1;
      Object var4 = LuxuryAccounts582.data.get(var3);
      LuxuryAccounts582.data.set(var3, var2);

      try {
         LuxuryAccounts582.save();
      } catch (Exception var6) {
         LuxuryAccounts582.data.set(var3, var4);
         throw var6;
      }
   }

   static void error(Player var0, Exception var1) {
      plugin.getLogger().log(Level.WARNING, "Haustiere", var1);
      var0.sendMessage(text("&cDie Haustier-Aktion konnte gerade nicht gespeichert werden."));
   }

   static void click(Player var0) {
      PetSounds609.click(var0);
   }

   static void no(Player var0) {
      SpecialRewards576.no(var0);
   }

   static String display(UUID var0, String var1) {
      return PetSkins609.display(var0, var1);
   }

   static String normalize(String var0) {
      String var1 = ChatColor.stripColor(Format532.legacy(var0))
         .toLowerCase(Locale.ROOT)
         .replace("ä", "a")
         .replace("ö", "o")
         .replace("ü", "u")
         .replaceAll("[^a-z0-9]", "");

      for (Pets608.Pet var3 : pets.values()) {
         if (var3.id.replace("_", "").equals(var1)
            || ChatColor.stripColor(Format532.legacy(var3.name)).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "").equals(var1)) {
            return var3.id;
         }
      }

      return "";
   }

   static boolean grant(UUID var0, String var1, String var2) throws Exception {
      if (var1.equals("mini_me")) {
         return false;
      }

      if (!pets.containsKey(var1)) {
         throw new IllegalArgumentException("Unbekanntes Haustier");
      }

      List var3 = LuxuryAccounts582.owned(var0);
      if (var3.contains(var1)) {
         return false;
      }

      String var4 = path(var0);
      Object var5 = LuxuryAccounts582.data.get(var4 + "pet-info." + var1);
      ArrayList var6 = new ArrayList(var3);
      var6.add(var1);
      LuxuryAccounts582.data.set(var4 + "pets", var6);
      LuxuryAccounts582.data.set(var4 + "pet-info." + var1 + ".obtained", System.currentTimeMillis());
      LuxuryAccounts582.data.set(var4 + "pet-info." + var1 + ".source", var2);

      try {
         LuxuryAccounts582.save();
         return true;
      } catch (Exception var8) {
         LuxuryAccounts582.data.set(var4 + "pets", var3);
         LuxuryAccounts582.data.set(var4 + "pet-info." + var1, var5);
         throw var8;
      }
   }

   static ItemStack icon(String var0) {
      if (var0.equals("mini_me")) {
         return MiniMe620.item(new UUID(0L, 0L), "steve");
      }

      ItemStack var1 = BeginnerItems577.named("PAPER", pets.get(var0).name);
      ItemMeta var2 = var1.getItemMeta();
      var2.setItemModel(NamespacedKey.minecraft("tpod/pets/" + var0));
      var1.setItemMeta(var2);
      return var1;
   }

   static ItemStack model(String var0, String var1, List<String> var2) {
      ItemStack var3 = BeginnerItems577.named("PAPER", var1, var2.toArray(String[]::new));
      ItemMeta var4 = var3.getItemMeta();
      var4.setItemModel(NamespacedKey.minecraft("tpod/gui/" + var0));
      var3.setItemMeta(var4);
      return var3;
   }

   static Component title(Player var0, String var1, int var2) {
      return MenuSkin557.active(var0) ? MenuSkin557.background(var2) : Component.text("       ").append(text("&8" + var1));
   }

   static String sourceLabel(String var0) {
      return !var0.equalsIgnoreCase("Administration") && !var0.equalsIgnoreCase("Admin") ? var0 : "Onlineshop";
   }

   static List<String> petLore(Player var0, Pets608.Pet var1, boolean var2) {
      ArrayList var3 = new ArrayList();

      for (String var5 : var1.description) {
         var3.add("&f" + var5);
      }

      if (!var1.effects.isEmpty()) {
         var3.add("");
         var3.add("&8[&e⭐&8] &bPassive Effekte:");

         for (String var8 : var1.effects) {
            var3.add("&8- " + effects.get(var8).name);
         }
      }

      var3.add("");
      if (!unlocked(var0.getUniqueId(), var1.id)) {
         var3.add("&8▸ &c&oNicht im Besitz!");
      } else if (var2) {
         long var7 = LuxuryAccounts582.data.getLong(path(var0.getUniqueId()) + "pet-info." + var1.id + ".obtained", 0L);
         var3.add(
            "&7Erhalten: &b&o"
               + (
                  var7 == 0L
                     ? "Bereits freigeschaltet"
                     : Instant.ofEpochMilli(var7).atZone(ZoneId.of("Europe/Berlin")).format(DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm 'Uhr'"))
               )
         );
         var3.add(" &8[&bⓘ&8] &b" + sourceLabel(LuxuryAccounts582.data.getString(path(var0.getUniqueId()) + "pet-info." + var1.id + ".source", "Übernommen")));
      }

      var3.add("");
      if (!unlocked(var0.getUniqueId(), var1.id)) {
         var3.add("&8[&bⓘ&8] &b&o*Rechtsklick* &7&ofür Vorschau");
      }

      if (unlocked(var0.getUniqueId(), var1.id)) {
         var3.add("&8▸ &7&oKlicke, für weitere Aktionen.");
      }

      return var3;
   }

   static ItemStack petIcon(Player var0, Pets608.Pet var1) {
      ItemStack var2 = var1.id.equals("mini_me") ? MiniMe620.item(var0.getUniqueId(), "steve") : icon(var1.id);
      ItemMeta var3 = var2.getItemMeta();
      var3.displayName(text(var1.name));
      var3.lore(petLore(var0, var1, true).stream().map(Pets608::text).toList());
      var3.setEnchantmentGlintOverride(false);
      var2.setItemMeta(var3);
      return var2;
   }

   static List<String> order(Player var0) {
      return new ArrayList<>(pets.keySet());
   }

   static void main(Player var0, int var1) {
      Pets608.Menu var2 = new Pets608.Menu(var0, "MAIN", "", var1);
      var2.inv = Bukkit.createInventory(var2, 54, title(var0, "HAUSTIERE", 61536));
      List var3 = order(var0);
      int var4 = (var3.size() + 34) / 35;
      var1 = Math.max(0, Math.min(var4 - 1, var1));

      for (int var5 = 0; var5 < 35 && var1 * 35 + var5 < var3.size(); var5++) {
         String var6 = (String)var3.get(var1 * 35 + var5);
         int var7 = var5 / 7 * 9 + 2 + var5 % 7;
         var2.inv.setItem(var7, petIcon(var0, pets.get(var6)));
         var2.actions.put(var7, var6);
      }

      String var15 = selected(var0.getUniqueId());
      String var16 = morph(var0.getUniqueId());
      var2.inv
         .setItem(
            0,
            pets.containsKey(var15)
               ? model(
                  "transparent_slot",
                  "&7Aktuell aktiv: " + display(var0.getUniqueId(), var15),
                  List.of("&8▸ &7Klicke, um das Haustier", "  &czu deaktivieren.")
               )
               : model("pet_spawn_off", "&cKein Haustier aktiv!", List.of())
         );
      if (pets.containsKey(var15)) {
         ItemStack var17 = PetSkins609.item(var0.getUniqueId(), var15, "");
         ItemMeta var8 = var17.getItemMeta();
         var8.displayName(text("&7Aktuell aktiv: " + display(var0.getUniqueId(), var15)));
         var8.lore(List.of(text("&8▸ &7Klicke, um das Haustier &czu deaktivieren.")));
         var17.setItemMeta(var8);
         var2.inv.setItem(0, var17);
      }

      var2.inv
         .setItem(
            9,
            model(
               var16.isEmpty() ? "pet_eye_off" : "pet_eye_on",
               var16.isEmpty() ? "&cKeine Haustier-Verwandlung aktiv!" : "&aHaustier-Verwandlung aktiv",
               List.of("&8▸ &7Klicke zum Deaktivieren.")
            )
         );
      if (pets.containsKey(var16)) {
         ItemStack var18 = PetSkins609.item(var0.getUniqueId(), var16, "");
         ItemMeta var20 = var18.getItemMeta();
         var20.displayName(text("&7Aktuelle Verwandlung: " + display(var0.getUniqueId(), var16)));
         var20.lore(List.of(text("&8► &7Klicke, um die Verwandlung &czu deaktivieren.")));
         var18.setItemMeta(var20);
         var2.inv.setItem(9, var18);
      }

      int var19 = PetPassives608.enabled(var0).size();
      ItemStack var21 = BeginnerItems577.named("BEACON", "&bPassive Effekte", "&8▸ &7Klicke, um deine passiven", "  &7Effekte anzusehen.");
      var21.setAmount(Math.max(1, Math.min(64, var19)));
      ItemMeta var9 = var21.getItemMeta();
      var9.setEnchantmentGlintOverride(true);
      ArrayList var10 = new ArrayList();
      var10.add(text("&7Aktuelle passive Effekte:"));

      for (String var12 : PetPassives608.enabled(var0)) {
         Pets608.Effect var13 = effects.get(var12);
         if (var13 != null) {
            var10.add(text("&8- " + var13.name + " &8(&7Level " + roman(PetPassives608.level(var0.getUniqueId(), var12)) + "&8)"));
         }
      }

      if (var10.size() == 1) {
         var10.add(text("&8- &7Keine aktiven Effekte"));
      }

      var9.lore(var10);
      var21.setItemMeta(var9);
      var2.inv.setItem(27, var21);
      var2.inv.setItem(48, model("transparent_slot", "&aHaustiere kaufen", List.of("&8▸ &fKlicke hier, um &aHaustiere", "  &fim Shop zu kaufen.")));
      var2.inv.setItem(49, model("transparent_slot", "&aHaustiere kaufen", List.of("&8▸ &fKlicke hier, um &aHaustiere", "  &fim Shop zu kaufen.")));

      for (int var23 : List.of(51, 52)) {
         var2.inv
            .setItem(
               var23,
               model("transparent_slot", "&bPassive Effekte", List.of("&8▸ &7Passive Effekte sind immer aktiv,", "  &7auch ohne ausgewähltes Haustier."))
            );
      }

      if (var1 > 0) {
         var2.inv.setItem(45, model("crate_arrow_left", "&8«", List.of()));
      }

      if (var1 + 1 < var4) {
         var2.inv.setItem(53, model("crate_arrow_right", "&8»", List.of()));
      }

      var0.openInventory(var2.inv);
   }

   static void details(Player var0, String var1) {
      Pets608.Pet var2 = pets.get(var1);
      if (var2 != null) {
         Pets608.Menu var3 = new Pets608.Menu(var0, "DETAIL", var1, 0);
         var3.inv = Bukkit.createInventory(var3, 27, title(var0, "HAUSTIER", 61537));
         var3.inv.setItem(0, model("back_arrow", "&cZurück zur Übersicht", List.of()));
         var3.inv.setItem(2, petIcon(var0, var2));
         boolean var4 = unlocked(var0.getUniqueId(), var1);
         var3.inv.setItem(3, PetSkins609.button(var0, var1));
         boolean var5 = LuxuryAccounts582.data.getStringList(prefs(var0.getUniqueId()) + "favorites").contains(var1);
         var3.inv
            .setItem(
               4,
               model(
                  var5 ? "pet_heart_on" : "pet_heart_off",
                  var5 ? "&cFavorisiertes Haustier!" : "&7Haustier favorisieren",
                  var4
                     ? List.of(
                        "&8▸ &fKlicke, um dieses Haustier",
                        var5 ? "  &fnicht mehr zu favorisieren." : "  &fzu favorisieren.",
                        "",
                        "&8[&bⓘ&8] &7&oBei jedem Weltenwechsel oder Betreten",
                        "  &7&ovon TPoD wird eines deiner",
                        "  &7&ofavorisierten Haustiere zufällig",
                        "  &7&ofür dich gespawnt."
                     )
                     : List.of("&cNicht im Besitz!")
               )
            );
         boolean var6 = selected(var0.getUniqueId()).equals(var1);
         boolean var7 = morph(var0.getUniqueId()).equals(var1);
         var3.inv
            .setItem(
               5,
               model(
                  var6 ? "pet_spawn_on" : "pet_spawn_off",
                  var6 ? "&cHaustier deaktivieren" : "&aHaustier aktivieren",
                  List.of(var4 ? "&8▸ &7Klicke, um das Haustier " + (var6 ? "&czu deaktivieren." : "&azu aktivieren.") : "&cNicht im Besitz!")
               )
            );
         ItemStack var8 = var3.inv.getItem(5);
         var8.setType(Material.SLIME_SPAWN_EGG);
         ItemMeta var9 = var8.getItemMeta();
         var9.setItemModel(null);
         var8.setItemMeta(var9);
         var3.inv
            .setItem(
               6,
               model(
                  var7 ? "pet_eye_on" : "pet_eye_off",
                  var7 ? "&cVerwandlung deaktivieren" : "&aAls Haustier verwandeln",
                  List.of(var4 ? "&8▸ &7Klicke, um die Verwandlung zu ändern." : "&cNicht im Besitz!")
               )
            );

         for (int var13 : List.of(12, 13, 14)) {
            var3.inv
               .setItem(
                  var13,
                  model(
                     "transparent_slot",
                     "&bPassive Effekte",
                     List.of("&8▸ &7Durch den Besitz erhältst du passive Effekte.", "  &7Sie sind auch ohne ausgewähltes Haustier aktiv.")
                  )
               );
         }

         for (int var12 = 0; var12 < var2.effects.size(); var12++) {
            ItemStack var14 = passiveItem(var0, effects.get(var2.effects.get(var12)));
            ItemMeta var10 = var14.getItemMeta();
            var10.setEnchantmentGlintOverride(false);
            var10.removeEnchant(Enchantment.UNBREAKING);
            var14.setItemMeta(var10);
            var3.inv.setItem(var12 == 0 ? 21 : 23, var14);
         }

         var0.openInventory(var3.inv);
      }
   }

   static String roman(int var0) {
      return var0 >= 1 && var0 <= 10 ? List.of("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X").get(var0 - 1) : String.valueOf(var0);
   }

   static ItemStack passiveItem(Player var0, Pets608.Effect var1) {
      return PassiveViews634.item(var0, var1);
   }

   static void passives(Player var0) {
      Pets608.Menu var1 = new Pets608.Menu(var0, "PASSIVES", "", 0);
      var1.inv = Bukkit.createInventory(var1, 54, title(var0, "HAUSTIERE PASSIVE", 61538));
      var1.inv.setItem(0, model("back_arrow", "&cZurück zur Übersicht", List.of()));

      for (int var3 : List.of(3, 4, 5)) {
         var1.inv
            .setItem(
               var3,
               model(
                  "transparent_slot",
                  "&bPassive Effekte",
                  List.of(
                     "&8► &fDurch den Besitz deiner Haustiere",
                     "  &ferhältst du passive Effekte.",
                     "&8► &fDie Effekte sind auch ohne",
                     "  &fausgewähltes Haustier aktiv."
                  )
               )
            );
      }

      int var6 = 0;

      for (Pets608.Effect var4 : effects.values()) {
         int var5 = 9 + var6++;
         var1.inv.setItem(var5, passiveItem(var0, var4));
         var1.actions.put(var5, var4.id);
      }

      var0.openInventory(var1.inv);
   }

   static void toggle(Player var0, String var1, boolean var2) throws Exception {
      if (!unlocked(var0.getUniqueId(), var1)) {
         no(var0);
      } else {
         String var3 = var2 ? morph(var0.getUniqueId()) : selected(var0.getUniqueId());
         boolean var4 = !var3.equals(var1);
         set(var0.getUniqueId(), var2 ? "pet-settings.morph" : "selected", var4 ? var1 : null);
         PetVisual608.clear(var0.getUniqueId());
         var0.closeInventory();
         if (var4) {
            PetAudio611.play(var0, var1, "spawn", "");
         }

         SpecialRewards576.title(
            var0, display(var0.getUniqueId(), var1), (var2 ? "&7Verwandlung " : "&7Haustier ") + (var4 ? "&a&oaktiviert" : "&c&odeaktiviert")
         );
         PetSounds609.toggle(var0, var4, var2);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void clicked(InventoryClickEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof Pets608.Menu var2 && var1.getWhoClicked() instanceof Player var3) {
         var1.setCancelled(true);
         if (var2.owner.equals(var3.getUniqueId())
            && var1.getRawSlot() >= 0
            && var1.getRawSlot() < var2.inv.getSize()
            && var1.getClick() != ClickType.NUMBER_KEY
            && var1.getClick() != ClickType.DOUBLE_CLICK) {
            int var10 = var1.getRawSlot();

            try {
               if (var2.mode.equals("MAIN")) {
                  String var5 = var2.actions.get(var10);
                  if (var5 != null) {
                     if (var1.isRightClick()) {
                        if (!unlocked(var3.getUniqueId(), var5)) {
                           PetVisual608.preview(var3, var5);
                        }
                     } else if (unlocked(var3.getUniqueId(), var5)) {
                        click(var3);
                        details(var3, var5);
                     }
                  } else if (var10 != 0 && var10 != 9) {
                     if (var10 == 27 || var10 == 51 || var10 == 52) {
                        click(var3);
                        passives(var3);
                     } else if (var10 == 48 || var10 == 49) {
                        PremiumShop621.open(var3, "pets", 0);
                     } else if (var10 == 45 || var10 == 53) {
                        click(var3);
                        main(var3, var2.page + (var10 == 45 ? -1 : 1));
                     }
                  } else {
                     String var6 = var10 == 0 ? selected(var3.getUniqueId()) : morph(var3.getUniqueId());
                     if (var6.isEmpty()) {
                        no(var3);
                        return;
                     }

                     toggle(var3, var6, var10 == 9);
                  }
               } else if (var2.mode.equals("PASSIVES")) {
                  if (var10 == 0) {
                     click(var3);
                     main(var3, 0);
                  } else if (var2.actions.containsKey(var10)) {
                     String var11 = var2.actions.get(var10);
                     if (PetPassives608.TOGGLES.contains(var11) && PetPassives608.integrated(var11) && PetPassives608.level(var3.getUniqueId(), var11) > 0) {
                        set(var3.getUniqueId(), "pet-settings.passives." + var11, !PetPassives608.toggled(var3.getUniqueId(), var11));
                        PetPassives608.reach(var3);
                        click(var3);
                        passives(var3);
                     }
                  }
               } else if (var10 == 0) {
                  click(var3);
                  main(var3, 0);
               } else if (var10 == 2) {
                  if (var1.isRightClick() && !unlocked(var3.getUniqueId(), var2.id)) {
                     PetVisual608.preview(var3, var2.id);
                  }
               } else if (var10 == 3) {
                  if (var2.id.equals("mini_me")) {
                     MiniMe620.cycle(var3, var1.isRightClick() ? -1 : 1);
                  } else if (PetSkins609.hasSkins(var2.id)) {
                     click(var3);
                     PetSkins609.menu(var3, var2.id);
                  } else {
                     no(var3);
                  }
               } else if (!unlocked(var3.getUniqueId(), var2.id)) {
                  no(var3);
               } else if (var10 == 4) {
                  ArrayList var12 = new ArrayList(LuxuryAccounts582.data.getStringList(prefs(var3.getUniqueId()) + "favorites"));
                  if (!var12.remove(var2.id)) {
                     var12.add(var2.id);
                  }

                  set(var3.getUniqueId(), "pet-settings.favorites", var12);
                  PetSounds609.favorite(var3, var12.contains(var2.id));
                  details(var3, var2.id);
               } else if (var10 == 5 || var10 == 6) {
                  toggle(var3, var2.id, var10 == 6);
               } else if (var10 == 21 || var10 == 23) {
                  int var13 = var10 == 21 ? 0 : 1;
                  Pets608.Pet var14 = pets.get(var2.id);
                  if (var13 < var14.effects.size()) {
                     String var7 = var14.effects.get(var13);
                     if (PetPassives608.TOGGLES.contains(var7) && PetPassives608.integrated(var7) && PetPassives608.level(var3.getUniqueId(), var7) > 0) {
                        set(var3.getUniqueId(), "pet-settings.passives." + var7, !PetPassives608.toggled(var3.getUniqueId(), var7));
                        PetPassives608.reach(var3);
                        click(var3);
                        details(var3, var2.id);
                     }
                  }
               } else if (var10 >= 12 && var10 <= 14) {
                  click(var3);
                  passives(var3);
               }
            } catch (Exception var8) {
               error(var3, var8);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof Pets608.Menu) {
         var1.setCancelled(true);
      }
   }

   static void randomFavorite(Player var0) {
      if (morph(var0.getUniqueId()).isEmpty()) {
         List var1 = LuxuryAccounts582.data
            .getStringList(prefs(var0.getUniqueId()) + "favorites")
            .stream()
            .filter(var1x -> pets.containsKey(var1x) && unlocked(var0.getUniqueId(), var1x))
            .toList();
         if (!var1.isEmpty()) {
            try {
               set(var0.getUniqueId(), "selected", var1.get(ThreadLocalRandom.current().nextInt(var1.size())));
            } catch (Exception var3) {
               error(var0, var3);
            }
         }
      }
   }

   @EventHandler
   public void join(PlayerJoinEvent var1) {
      randomFavorite(var1.getPlayer());
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      PetVisual608.clear(var1.getPlayer().getUniqueId());
   }

   @EventHandler
   public void world(PlayerChangedWorldEvent var1) {
      PetVisual608.clear(var1.getPlayer().getUniqueId());
      randomFavorite(var1.getPlayer());
   }

   @EventHandler
   public void visibility(PlayerCommandSendEvent var1) {
      if (!Features607.admin(var1.getPlayer())) {
         var1.getCommands().removeIf(var0 -> var0.substring(var0.lastIndexOf(58) + 1).equalsIgnoreCase("adminpet"));
      }
   }

   static boolean adminCommand(CommandSender var0, String[] var1) {
      if (!Features607.admin(var0)) {
         var0.sendMessage(text("&cDieser Befehl existiert nicht. Nutze /befehle."));
         return true;
      }

      if (var1.length >= 2 && var1[0].equalsIgnoreCase("give")) {
         Object var2;
         String var3;
         if (var1.length == 2 && var0 instanceof Player var4) {
            var2 = var4;
            var3 = var1[1];
         } else {
            if (var1.length != 3) {
               var0.sendMessage(text("&e/adminpet give [Spieler] <Haustier|all>"));
               return true;
            }

            Player var5 = Bukkit.getPlayerExact(var1[1]);
            var2 = var5 != null ? var5 : Bukkit.getOfflinePlayerIfCached(var1[1]);
            var3 = var1[2];
         }

         if (var2 != null && (var2.isOnline() || var2.hasPlayedBefore())) {
            try {
               int var8 = 0;
               if (var3.equalsIgnoreCase("all")) {
                  for (String var6 : pets.keySet()) {
                     if (!var6.equals("mini_me") && grant(var2.getUniqueId(), var6, "Administration")) {
                        var8++;
                     }
                  }
               } else {
                  String var9 = normalize(var3);
                  if (var9.isEmpty()) {
                     var0.sendMessage(text("&cDieses Haustier existiert nicht."));
                     return true;
                  }

                  if (grant(var2.getUniqueId(), var9, "Administration")) {
                     var8++;
                  }
               }

               var0.sendMessage(
                  text(
                     var8 == 0
                        ? "&cDas Haustier ist bereits freigeschaltet."
                        : "&8▸ &a" + var8 + " Haustier" + (var8 == 1 ? "" : "e") + " für &f" + var2.getName() + " &afreigeschaltet."
                  )
               );
            } catch (Exception var7) {
               plugin.getLogger().log(Level.WARNING, "Haustiere freischalten", var7);
               var0.sendMessage(text("&cDie Freischaltung konnte nicht gespeichert werden."));
            }

            return true;
         } else {
            var0.sendMessage(text("&cDiese Person war noch nie auf unserem Netzwerk."));
            return true;
         }
      } else {
         var0.sendMessage(text("&e/adminpet give [Spieler] <Haustier|all>"));
         return true;
      }
   }

   public static void install(JavaPlugin var0) {
      if (listener == null) {
         plugin = var0;

         try {
            config = var0.getDataFolder().toPath().resolve("pet-system.yml");
            cfg = YamlConfiguration.loadConfiguration(config.toFile());
            cfg.addDefault("shop-url", "https://shop.TPoD.net");
            cfg.addDefault("disabled-worlds", List.of("PVP"));
            cfg.addDefault("preview-seconds", 12);
            cfg.addDefault("ambient-sounds", true);
            cfg.addDefault("follow-distance", 1.6);
            cfg.options().copyDefaults(true);
            cfg.options()
               .setHeader(
                  List.of(
                     "Haustiere: Besitz bleibt in luxury-accounts.yml erhalten.",
                     "MiniMe ist freigeschaltet; seine Spezialfunktion folgt separat.",
                     "Job-, Quest-, Dungeon- und Event-Boni benötigen das jeweilige System und sind im Menü gekennzeichnet.",
                     "Kosmetik und passive Vorteile sind in den aufgeführten Welten pausiert."
                  )
               );
            LuxuryAccounts582.atomic(cfg, config);
            JsonObject var1 = JsonParser.parseReader(new InputStreamReader(var0.getResource("pets608.json"), StandardCharsets.UTF_8)).getAsJsonObject();

            for (Entry var3 : var1.getAsJsonObject("effects").entrySet()) {
               JsonObject var4 = ((JsonElement)var3.getValue()).getAsJsonObject();
               effects.put(
                  (String)var3.getKey(),
                  new Pets608.Effect(
                     (String)var3.getKey(),
                     var4.get("name").getAsString(),
                     var4.get("material").getAsString(),
                     strings(var4.getAsJsonArray("description")),
                     var4.get("dependency").getAsString()
                  )
               );
            }

            for (JsonElement var15 : var1.getAsJsonArray("pets")) {
               JsonObject var18 = var15.getAsJsonObject();
               JsonArray var5 = var18.getAsJsonArray("bounds");
               float var6 = var5.get(1).getAsJsonArray().get(0).getAsFloat();
               float var7 = var5.get(1).getAsJsonArray().get(1).getAsFloat();
               float var8 = (var5.get(0).getAsJsonArray().get(0).getAsFloat() + var5.get(0).getAsJsonArray().get(1).getAsFloat()) / 2.0F;
               float var9 = (var5.get(2).getAsJsonArray().get(0).getAsFloat() + var5.get(2).getAsJsonArray().get(1).getAsFloat()) / 2.0F;
               String var10 = var18.get("id").getAsString();
               pets.put(
                  var10,
                  new Pets608.Pet(
                     var10,
                     var18.get("name").getAsString(),
                     strings(var18.getAsJsonArray("description")),
                     strings(var18.getAsJsonArray("effects")),
                     var18.get("flying").getAsBoolean(),
                     var6,
                     Math.max(1.0F, var7 - var6),
                     var8,
                     var9
                  )
               );
            }

            PetVisual608.migrateProfiles();

            for (Pets608.Pet var16 : pets.values()) {
               cfg.addDefault("models." + var16.id() + ".height", (double)(PetVisual608.scale(var16, false) * var16.height() / 16.0F));
               cfg.addDefault("models." + var16.id() + ".morph-height", (double)(PetVisual608.scale(var16, true) * var16.height() / 16.0F));
            }

            cfg.options().copyDefaults(true);
            LuxuryAccounts582.atomic(cfg, config);
            PetSkins609.install(var1);
            MiniMe620.install();
            PremiumShop621.install(var0);
            WarningAdvice621.install(var0);

            for (String var17 : List.of("pet", "adminpet")) {
               PluginCommand var19 = var0.getCommand(var17);
               if (var19 == null) {
                  throw new IllegalStateException("Befehl fehlt: " + var17);
               }

               var19.setExecutor((var1x, var2, var3x, var4x) -> {
                  if (var17.equals("adminpet")) {
                     return adminCommand(var1x, var4x);
                  }

                  if (var1x instanceof Player var5x) {
                     main(var5x, 0);
                  }

                  return true;
               });
               var19.setTabCompleter((var1x, var2, var3x, var4x) -> {
                  if (var17.equals("adminpet") && Features607.admin(var1x)) {
                     String var5x = var4x.length == 0 ? "" : var4x[var4x.length - 1].toLowerCase(Locale.ROOT);
                     ArrayList var6x = new ArrayList();
                     if (var4x.length == 1) {
                        var6x.add("give");
                     } else if (var4x.length == 2) {
                        for (Player var8x : Bukkit.getOnlinePlayers()) {
                           var6x.add(var8x.getName());
                        }

                        var6x.addAll(pets.keySet());
                        var6x.add("all");
                     } else if (var4x.length == 3) {
                        var6x.addAll(pets.keySet());
                        var6x.add("all");
                     }

                     return var6x.stream().filter(var1xx -> var1xx.toLowerCase(Locale.ROOT).startsWith(var5x)).toList();
                  } else {
                     return List.of();
                  }
               });
               Bukkit.getCommandMap().getKnownCommands().put(var17, var19);

               for (String var22 : var19.getAliases()) {
                  Bukkit.getCommandMap().getKnownCommands().put(var22, var19);
               }

               String var21 = "rank-benefits.commands." + var17;
               var0.getConfig().set(var21 + ".minimum-rank", var17.equals("adminpet") ? "admin" : "spieler");
               var0.getConfig().set(var21 + ".prepared-only", false);
               var0.getConfig().set(var21 + ".command", "/" + var17);
               var0.getConfig().set(var21 + ".aliases", var19.getAliases());
            }

            var0.getConfig().set("rank-benefits.commands.pets", null);
            var0.saveConfig();
            listener = new Pets608();
            Bukkit.getPluginManager().registerEvents(listener, var0);
            FurnitureWelcome610.install(var0);
            Furniture611.install(var0);
            ChatMute611.install(var0);
            PetVisual608.install(var0);
            PetPassives608.install(var0);
            timer = Bukkit.getScheduler().runTaskTimer(var0, () -> {
               PetVisual608.tick();
               if (++ticks % 10 == 0) {
                  PetPassives608.tick();
               }
            }, 2L, 2L);
            var0.getLogger().info("Haustiere: " + (pets.size() - 1) + " Custom-Modelle, Vorschau, Verwandlung und Besitzverwaltung geladen.");
         } catch (Exception var11) {
            var0.getLogger().log(Level.SEVERE, "Haustiersystem konnte nicht geladen werden", var11);
         }
      }
   }

   public static void close() {
      PassiveViews634.definitions = null;
      MiniSkin625.close();
      CommandUpdate627.close();
      PetAudio611.blopSounds.clear();
      if (timer != null) {
         timer.cancel();
      }

      ChatMute611.close();
      Furniture611.close();
      FurnitureWelcome610.close();
      PremiumShop621.close();
      PetVisual608.close();
      PetPassives608.close();
      PetSkins609.close();
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      pets.clear();
      effects.clear();
      plugin = null;
   }

   record Effect(String id, String name, String material, List<String> description, String dependency) {
   }

   static class Menu implements InventoryHolder {
      Inventory inv;
      final UUID owner;
      final String mode;
      final String id;
      final int page;
      final Map<Integer, String> actions = new HashMap<>();

      Menu(Player var1, String var2, String var3, int var4) {
         this.owner = var1.getUniqueId();
         this.mode = var2;
         this.id = var3;
         this.page = var4;
      }

      public Inventory getInventory() {
         return this.inv;
      }
   }

   record Pet(String id, String name, List<String> description, List<String> effects, boolean flying, float minY, float height, float cx, float cz) {
   }
}
