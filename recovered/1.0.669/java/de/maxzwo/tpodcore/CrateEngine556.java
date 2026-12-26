package de.maxzwo.tpodcore;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.SoundCategory;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public final class CrateEngine556 {
   static JavaPlugin plugin;
   static CrateStore555 store;
   static final Map<String, CrateEngine556.Type> types = new LinkedHashMap<>();
   static final NamespacedKey KEY = NamespacedKey.fromString("tpodcore:crate-key");

   public static void install(JavaPlugin var0, CrateStore555 var1) throws Exception {
      plugin = var0;
      store = var1;
      Path var2 = var0.getDataFolder().toPath().resolve("crates");
      Files.createDirectories(var2);
      Path var3 = var0.getDataFolder().toPath().getParent().resolve("PhoenixCrates");

      for (String var7 : Crates555.TYPES) {
         Path var8 = var2.resolve(var7 + ".yml");
         if (!Files.exists(var8)) {
            Path var9 = var3.resolve("crates").resolve(var7 + ".yml");
            if (Files.exists(var9)) {
               Path var10 = var0.getDataFolder().toPath().resolve("crate-migration-backup/crates");
               Files.createDirectories(var10);
               Files.copy(var9, var10.resolve(var7 + ".yml"), StandardCopyOption.REPLACE_EXISTING);
               convertLegacy(var9, var8, var7);
            } else {
               var0.saveResource("crates/" + var7 + ".yml", false);
            }
         }

         YamlConfiguration var11 = YamlConfiguration.loadConfiguration(var8.toFile());
         normalizeKeyRewards(var11, var8);
         CrateEngine556.Type var12 = new CrateEngine556.Type(var7, var11);
         types.put(var7, var12);
         if (var12.rewards.isEmpty()) {
            var0.getLogger().info("Crate " + var7 + ": noch keine Gewinne festgelegt; Schlüssel werden beim Öffnungsversuch nicht verbraucht.");
         }
      }

      importLegacy(var3.resolve("database.db"));
      migrateShop();
   }

   static void migrateShop() throws Exception {
      Object var0 = Vote552.config;
      boolean var1 = false;

      for (String var3 : List.of("normal-shop.items", "golden-shop.items")) {
         Object var4 = Vote552.call(var0, "getConfigurationSection", var3);
         if (var4 != null) {
            for (Object var6 : (Set)Vote552.call(var4, "getKeys", false)) {
               String var7 = var3 + "." + var6 + ".command";
               String var8 = Vote552.call(var0, "getString", var7, "").toString();
               String var9 = normalizeShop(var8);
               if (!var9.equals(var8)) {
                  Vote552.call(var0, "set", var7, var9);
                  var1 = true;
               }
            }
         }
      }

      if (var1) {
         Vote552.call(var0, "save", plugin.getDataFolder().toPath().resolve("vote-system.yml").toFile());
      }
   }

   static void normalizeKeyRewards(YamlConfiguration var0, Path var1) throws Exception {
      ConfigurationSection var2 = var0.getConfigurationSection("rewards");
      boolean var3 = false;
      if (var2 != null) {
         for (String var5 : var2.getKeys(false)) {
            ConfigurationSection var6 = var2.getConfigurationSection(var5 + ".keys");
            if (var6 != null && !var2.getBoolean(var5 + ".allow-multiple-keys", false)) {
               for (String var8 : var6.getKeys(false)) {
                  if (var6.getInt(var8) > 1) {
                     if (!var3) {
                        Path var9 = var1.getParent().getParent().resolve("crate-migration-backup/single-key569").resolve(var1.getFileName());
                        Files.createDirectories(var9.getParent());
                        if (!Files.exists(var9)) {
                           Files.copy(var1, var9);
                        }
                     }

                     var6.set(var8, 1);
                     var3 = true;
                  }
               }
            }
         }
      }

      if (var3) {
         var0.save(var1.toFile());
      }
   }

   static boolean virtualShop(String var0) {
      String[] var1 = var0.trim().split("\\s+");
      CrateEngine556.Type var2 = var1.length > 1 ? type(var1[1]) : null;
      return var2 != null && Set.of("Plot", "Prestige").contains(var2.id);
   }

   public static CrateEngine556.Type type(String var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = var0.replaceFirst("(?i)_crate$", "");
      return types.values().stream().filter(var1x -> var1x.id.equalsIgnoreCase(var1)).findFirst().orElse(null);
   }

   public static boolean available(String var0) {
      CrateEngine556.Type var1 = type(var0);
      return store != null && var1 != null && var1.enabled && !var1.rewards.isEmpty();
   }

   public static int keys(Player var0, Object var1) throws Exception {
      return store.keys(var0.getUniqueId(), ((CrateEngine556.Type)var1).id);
   }

   public static String physicalType(ItemStack var0) {
      if (var0 != null && !var0.getType().isAir() && var0.hasItemMeta()) {
         ItemMeta var1 = var0.getItemMeta();

         for (String var3 : List.of("tpodcore:crate-key", "phoenixcrates:key", "phoenixcrates:crate-type")) {
            String var4 = (String)var1.getPersistentDataContainer().get(NamespacedKey.fromString(var3), PersistentDataType.STRING);
            CrateEngine556.Type var5 = type(var4);
            if (var5 != null) {
               return var5.id;
            }
         }

         String var6 = var1.getAsString();
         Matcher var7 = Pattern.compile("(?:phoenixcrates:key|phoenixcrates:crate-type|crate-type)[\\\"']?\\s*[:=]\\s*[\\\"']?([A-Za-z_]+)").matcher(var6);

         while (var7.find()) {
            CrateEngine556.Type var8 = type(var7.group(1));
            if (var8 != null) {
               return var8.id;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static ItemStack physical(String var0, int var1) throws Exception {
      CrateEngine556.Type var2 = type(var0);
      if (var2 == null) {
         throw new IllegalArgumentException("Diese Crate existiert nicht.");
      }

      ItemStack var3 = Crates555.item(
         "TRIPWIRE_HOOK",
         " ",
         List.of(
            " &8• &fUm den Schlüssel einzulösen, klicke",
            "   &fmit &7&o*Rechtsklick* &fin die Luft.",
            "",
            " &bⓘ &7Du kannst ihn auch Einlösen,",
            "     &7indem du die &5Crate Kiste &7am",
            "     &e/spawn &7mit dem Schlüssel in",
            "     &7der Haupthand anklickst.",
            "",
            " &8• &fNach dem Einlösen des Schlüssels",
            "   &fkannst du diese Crate im &5/crate",
            "   &fMenü oder an der &5Spawn Crate",
            "   &föffnen."
         )
      );
      ItemMeta var4 = var3.getItemMeta();
      var4.displayName(CratePreview567.title(var2.id, var2.id + " Crate Schlüssel").decoration(TextDecoration.ITALIC, false));
      var4.getPersistentDataContainer().set(KEY, PersistentDataType.STRING, var2.id);
      var4.setEnchantmentGlintOverride(true);
      var3.setItemMeta(var4);
      var3.setAmount(var1);
      return var3;
   }

   public static void ensureKey(Player var0, CrateEngine556.Type var1) throws Exception {
      if (store.keys(var0.getUniqueId(), var1.id) <= 0) {
         for (int var2 = 0; var2 < var0.getInventory().getSize(); var2++) {
            ItemStack var3 = var0.getInventory().getItem(var2);
            if (var3 != null && var1.id.equals(physicalType(var3))) {
               ItemStack var4 = var3.clone();
               var3.setAmount(var3.getAmount() - 1);
               var0.getInventory().setItem(var2, var3.getAmount() == 0 ? null : var3);

               try {
                  var0.saveData();
                  store.changeKeys(var0.getUniqueId(), var1.id, 1, false);
                  return;
               } catch (Exception var6) {
                  var0.getInventory().setItem(var2, var4);
                  var0.saveData();
                  throw var6;
               }
            }
         }

         throw new IllegalArgumentException("Du hast keinen passenden Crate-Schlüssel.");
      }
   }

   public static void depositHand(Player var0, int var1) throws Exception {
      ItemStack var2 = var0.getInventory().getItem(var1);
      String var3 = physicalType(var2);
      if (var3 != null) {
         byte var4 = 1;
         ItemStack var5 = var2.clone();
         ItemStack var6 = var2.clone();
         var6.setAmount(var2.getAmount() - 1);
         var0.getInventory().setItem(var1, var6.getAmount() == 0 ? null : var6);

         try {
            var0.saveData();
            store.changeKeys(var0.getUniqueId(), var3, var4, false);
         } catch (Exception var8) {
            var0.getInventory().setItem(var1, var5);
            var0.saveData();
            throw var8;
         }

         var0.showTitle(Title.title(Crates555.text("&aSchlüssel eingelöst"), CratePreview567.crateTitle(var3)));
         if (MenuSkin557.active(var0)) {
            var0.playSound(var0.getLocation(), "tpod:crate.redeem", SoundCategory.PLAYERS, 0.85F, 1.0F);
         } else {
            var0.playSound(var0.getLocation(), "block.note_block.chime", 0.9F, 1.3F);
         }
      }
   }

   public static void give(UUID var0, String var1, int var2) throws Exception {
      CrateEngine556.Type var3 = type(var1);
      if (var3 != null && var2 > 0) {
         store.changeKeys(var0, var3.id, var2, false);
      } else {
         throw new IllegalArgumentException("Ungültige Crate oder Anzahl.");
      }
   }

   public static void give(Player var0, String var1, int var2) throws Exception {
      give(var0.getUniqueId(), var1, var2);
   }

   public static ItemStack shopKey(String var0) throws Exception {
      String[] var1 = var0.trim().split("\\s+");
      if (var1.length >= 2 && var1[0].equals("@crate")) {
         int var2 = var1.length > 2 ? Integer.parseInt(var1[2]) : 1;
         if (var2 >= 1 && var2 <= 64) {
            return physical(var1[1], var2);
         } else {
            throw new IllegalArgumentException("Ungültige Schlüsselanzahl");
         }
      } else {
         throw new IllegalArgumentException("Ungültiger Schlüssel");
      }
   }

   public static boolean shopRoom(Object var0, String var1) throws Exception {
      return virtualShop(var1) || Crates555.room((Player)var0, List.of(shopKey(var1)));
   }

   public static boolean giveShop(Object var0, String var1) throws Exception {
      Player var2 = (Player)var0;
      if (virtualShop(var1)) {
         String[] var4 = var1.trim().split("\\s+");
         give(var2, var4[1], var4.length > 2 ? Integer.parseInt(var4[2]) : 1);
         return true;
      }

      ItemStack var3 = shopKey(var1);
      if (!Crates555.room(var2, List.of(var3))) {
         return false;
      }

      if (!var2.getInventory().addItem(new ItemStack[]{var3}).isEmpty()) {
         throw new IllegalStateException("Schlüsselausgabe unvollständig");
      }

      var2.saveData();
      return true;
   }

   public static String normalizeShop(String var0) {
      String[] var1 = var0.trim().split("\\s+");
      if (var1.length >= 3 && Set.of("phoenixcrates", "pcrates", "pc").contains(var1[0].toLowerCase(Locale.ROOT)) && var1[1].equalsIgnoreCase("givekey")) {
         CrateEngine556.Type var2 = type(var1[2]);
         String var3 = var2 == null ? var1[2].replaceFirst("(?i)_crate$", "") : var2.id;
         return "@crate " + var3 + " " + (var1.length > 4 ? var1[4] : "1");
      } else {
         return var0;
      }
   }

   static ItemStack build(Object var0, YamlConfiguration var1) throws Exception {
      if (var0 instanceof ItemStack var9) {
         return var9.clone();
      } else {
         int var3 = 1;
         String var2;
         if (var0 instanceof ConfigurationSection var4) {
            var2 = var4.getString("material", "AIR");
            var3 = var4.getInt("amount", 1);
         } else if (var0 instanceof Map var5) {
            var2 = String.valueOf(var5.get("material"));
            if (var5.get("amount") instanceof Number var7) {
               var3 = var7.intValue();
            }
         } else {
            var2 = var0 == null ? "AIR" : var0.toString();
         }

         ItemStack var10;
         if (var2.startsWith("custom:")) {
            Object var11 = var1.get("items." + var2.substring(7));
            if (var11 instanceof ItemStack var14) {
               var10 = var14.clone();
            } else {
               if (!(var11 instanceof Map var13)) {
                  throw new IllegalArgumentException("Item fehlt: " + var2);
               }

               LinkedHashMap var8 = new LinkedHashMap();
               var13.forEach((var1x, var2x) -> var8.put(var1x.toString(), var2x));
               var10 = ItemStack.deserialize(var8);
            }
         } else {
            Material var12 = Material.matchMaterial(var2);
            if (var12 == null) {
               throw new IllegalArgumentException("Material fehlt: " + var2);
            }

            var10 = new ItemStack(var12);
         }

         var10.setAmount(Math.max(1, Math.min(64, var3)));
         return var10;
      }
   }

   public static List<ItemStack> winItems(Object var0) {
      ArrayList var1 = new ArrayList();

      for (ItemStack var3 : ((CrateEngine556.Reward)var0).items) {
         var1.add(var3.clone());
      }

      return ItemRender609.winnings(var1);
   }

   public static boolean canAward(Object var0) {
      CrateEngine556.Reward var1 = (CrateEngine556.Reward)var0;

      for (String var3 : var1.keys.keySet()) {
         if (type(var3) == null) {
            return false;
         }
      }

      for (String var8 : var1.commands) {
         if (!var8.startsWith("@luxury ")) {
            if (var8.startsWith("@currency ")) {
               String[] var9 = var8.split(" ");

               try {
                  if (var9.length != 3 || Double.parseDouble(var9[2]) <= 0.0 || Vote552.call(Vote552.call(plugin, "economy"), "currency", var9[1]) == null) {
                     return false;
                  }
               } catch (Exception var6) {
                  return false;
               }
            } else {
               String var4 = var8.replaceFirst("^[*/]", "").trim();
               if (var4.isEmpty() || Bukkit.getCommandMap().getCommand(var4.split("\\s+", 2)[0]) == null) {
                  return false;
               }
            }
         } else if (!Set.of("@luxury booster", "@luxury pet").contains(var8)) {
            return false;
         }
      }

      return true;
   }

   public static void award(Player var0, Object var1) throws Exception {
      CrateEngine556.Reward var2 = (CrateEngine556.Reward)var1;

      for (Entry var4 : var2.keys.entrySet()) {
         give(var0, (String)var4.getKey(), (Integer)var4.getValue());
      }

      if (var2.coins > 0.0) {
         Object var8 = Vote552.call(plugin, "economy");
         Vote552.call(var8, "deposit", var0.getUniqueId(), var0.getName(), "muenzen", var2.coins);
         Vote552.call(var8, "save");
      }

      HashMap var9 = var0.getInventory().addItem(winItems(var2).toArray(ItemStack[]::new));
      if (!var9.isEmpty()) {
         throw new IllegalStateException("Inventarplatz hat sich während der Ausgabe geändert.");
      }

      for (String var5 : var2.commands) {
         if (var5.startsWith("@luxury ")) {
            LuxuryAccounts582.award(var0, var5.substring(8));
         } else if (var5.startsWith("@currency ")) {
            String[] var6 = var5.split(" ");
            Object var7 = Vote552.call(plugin, "economy");
            if (Vote552.call(var7, "currency", var6[1]) == null) {
               throw new IllegalStateException("Währung fehlt: " + var6[1]);
            }

            Vote552.call(var7, "deposit", var0.getUniqueId(), var0.getName(), var6[1], Double.parseDouble(var6[2]));
            Vote552.call(var7, "save");
         } else {
            boolean var11 = var5.startsWith("*");
            String var12 = var5.replaceFirst("^[*/]", "").replace("%player%", var0.getName());
            if (!Bukkit.dispatchCommand((CommandSender)(var11 ? var0 : Bukkit.getConsoleSender()), var12)) {
               throw new IllegalStateException("Gewinnbefehl konnte nicht ausgeführt werden.");
            }
         }
      }

      var0.saveData();
   }

   static void importLegacy(Path var0) throws Exception {
      if (Files.exists(var0) && !store.marked("legacy-crates-import")) {
         Path var1 = plugin.getDataFolder().toPath().resolve("crate-migration-backup/database.db");
         Files.createDirectories(var1.getParent());
         Files.copy(var0, var1, StandardCopyOption.REPLACE_EXISTING);

         try (
            Connection var2 = DriverManager.getConnection("jdbc:sqlite:" + var0.toAbsolutePath().toUri() + "?mode=ro");
            Statement var3 = var2.createStatement();
            ResultSet var4 = var3.executeQuery("SELECT UniqueId,VirtualKeys,OpenedCratesAmount,CratesCooldown,RewardsWinAmount FROM pc_player_table");
         ) {
            store.db.setAutoCommit(false);

            try {
               while (var4.next()) {
                  UUID var5 = UUID.fromString(var4.getString(1));

                  for (Entry var7 : json(var4.getString(2)).entrySet()) {
                     CrateEngine556.Type var8 = type((String)var7.getKey());
                     if (var8 != null && (Long)var7.getValue() > 0L) {
                        store.changeKeys(var5, var8.id, Math.toIntExact((Long)var7.getValue()), false);
                     }
                  }

                  for (Entry var28 : json(var4.getString(3)).entrySet()) {
                     CrateEngine556.Type var30 = type((String)var28.getKey());
                     if (var30 != null) {
                        store.importStat(var5, var30.id, (Long)var28.getValue(), json(var4.getString(4)).getOrDefault(var28.getKey(), 0L));
                     }
                  }

                  for (Entry var29 : json(var4.getString(5)).entrySet()) {
                     store.importWin(var5, (String)var29.getKey(), (Long)var29.getValue());
                  }
               }

               store.mark("legacy-crates-import");
               store.db.commit();
            } catch (Exception var21) {
               store.db.rollback();
               throw var21;
            } finally {
               store.db.setAutoCommit(true);
            }
         }
      }
   }

   static Map<String, Long> json(String var0) {
      LinkedHashMap var1 = new LinkedHashMap();
      if (var0 == null) {
         return var1;
      }

      JsonElement var2 = JsonParser.parseString(var0);
      if (var2.isJsonObject()) {
         for (Entry var4 : var2.getAsJsonObject().entrySet()) {
            var1.put((String)var4.getKey(), ((JsonElement)var4.getValue()).getAsLong());
         }
      }

      return var1;
   }

   static String rarityOf(String var0, String var1) {
      return switch (var0) {
         case "mystisch" -> "MYSTISCH";
         case "gttlich", "gottlich" -> "GOETTLICH";
         case "legendr" -> "LEGENDAER";
         case "episch" -> "EPISCH";
         case "selten" -> "SELTEN";
         case "gewhnlich" -> "GEWOEHNLICH";
         default -> var1;
      };
   }

   static void convertLegacy(Path var0, Path var1, String var2) throws Exception {
      YamlConfiguration var3 = YamlConfiguration.loadConfiguration(var0.toFile());
      YamlConfiguration var4 = new YamlConfiguration();
      var4.set("name", var3.getString("display-name", var2 + " Crate"));
      var4.set("enabled", var3.getBoolean("enabled", true));
      var4.set("permission", var3.getBoolean("permission.required") ? var3.getString("permission.permission") : "");
      var4.set("cooldown-seconds", var3.getInt("open-cooldown"));
      var4.set("items", var3.getConfigurationSection("internal-storage.items"));
      ConfigurationSection var5 = var3.getConfigurationSection("rewards");
      String var6 = "GEWOEHNLICH";
      if (var5 != null) {
         for (String var8 : var5.getKeys(false)) {
            ConfigurationSection var9 = var5.getConfigurationSection(var8);
            String var10 = var9.getString("display-item.material", "AIR");
            String var11 = var10.replace("custom:", "");
            if (var9.getStringList("restricted-permissions").contains("Verboten")) {
               var6 = rarityOf(var11, var6);
            } else if (!var10.equalsIgnoreCase("AIR") && !Set.of("prestige_crate", "plot_crate").contains(var11) && !(var9.getDouble("percentage") <= 0.0)) {
               String var12 = "rewards." + var9.getString("identifier", var8);
               var4.set(var12 + ".rarity", var6);
               var4.set(var12 + ".weight", var9.getDouble("percentage"));
               var4.set(var12 + ".display", var9.getConfigurationSection("display-item"));
               double var13 = 0.0;
               Matcher var15 = Pattern.compile("ingamegeld__(\\d+)").matcher(var11);
               if (var15.find()) {
                  var13 = Double.parseDouble(var15.group(1));
               }

               var4.set(var12 + ".coins", var13);
               ArrayList var16 = new ArrayList();
               ConfigurationSection var17 = var9.getConfigurationSection("win-items");
               if (var17 != null && var13 == 0.0) {
                  for (String var19 : var17.getKeys(false)) {
                     ConfigurationSection var20 = var17.getConfigurationSection(var19);
                     String var21 = var20.getString("material", "");
                     Matcher var22 = Pattern.compile("custom:(beginner|expert|luxus|plot|prestige)_crate_schlssel", 2).matcher(var21);
                     if (var22.find()) {
                        String var23 = var22.group(1);
                        var23 = Character.toUpperCase(var23.charAt(0)) + var23.substring(1).toLowerCase(Locale.ROOT);
                        var4.set(var12 + ".keys." + var23, var4.getInt(var12 + ".keys." + var23) + var20.getInt("amount", 1));
                     } else {
                        var16.add(var20.getValues(false));
                     }
                  }
               }

               var4.set(var12 + ".items", var16);
               ArrayList var24 = new ArrayList();

               for (String var26 : var9.getStringList("win-commands")) {
                  if (!var26.matches("(?i)(geld|muenzen|münzen) give .*")) {
                     var24.add(var26);
                  }
               }

               var4.set(var12 + ".commands", var24);
               var4.set(var12 + ".permissions-deny", var9.getStringList("restricted-permissions"));
               var4.set(var12 + ".maximum-wins", var13 > 0.0 ? -1 : var9.getInt("win-limits", -1));
            }
         }
      }

      var4.save(var1.toFile());
   }

   public static class DisplayItem {
      final ItemStack item;

      DisplayItem(ItemStack var1) {
         this.item = var1;
      }

      public ItemStack build() {
         return this.item.clone();
      }

      public String getDisplayName() {
         return this.item.hasItemMeta() && this.item.getItemMeta().displayName() != null
            ? LegacyComponentSerializer.legacyAmpersand().serialize(this.item.getItemMeta().displayName())
            : this.item.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
      }
   }

   public static class Reward {
      final String id;
      final String rarity;
      final double weight;
      final double coins;
      final ItemStack display;
      final List<ItemStack> items = new ArrayList<>();
      final Map<String, Integer> keys = new LinkedHashMap<>();
      final List<String> commands;
      final List<String> deny;
      final int limit;

      Reward(String var1, ConfigurationSection var2, YamlConfiguration var3) throws Exception {
         this.id = var1;
         this.rarity = var2.getString("rarity", "GEWOEHNLICH").toUpperCase(Locale.ROOT).replace("Ö", "OE").replace("Ä", "AE");
         this.weight = var2.getDouble("weight", 1.0);
         this.coins = Math.max(0.0, var2.getDouble("coins", 0.0));
         this.display = CrateEngine556.build(var2.get("display"), var3);

         for (Map var5 : var2.getMapList("items")) {
            ItemStack var6 = CrateEngine556.build(var5, var3);
            if (!var6.getType().isAir()) {
               this.items.add(var6);
            }
         }

         ConfigurationSection var7 = var2.getConfigurationSection("keys");
         if (var7 != null) {
            for (String var9 : var7.getKeys(false)) {
               if (var7.getInt(var9) > 0) {
                  this.keys.put(var9, var2.getBoolean("allow-multiple-keys", false) ? Math.min(64, var7.getInt(var9)) : 1);
               }
            }
         }

         this.commands = var2.getStringList("commands");
         this.deny = var2.getStringList("permissions-deny");
         this.limit = var2.getInt("maximum-wins", -1);
      }

      public String getIdentifier() {
         return this.id;
      }

      public double getPercentage() {
         return this.weight;
      }

      public int getRequiredKeys() {
         return 1;
      }

      public int getWinLimits() {
         return this.limit;
      }

      public List<String> getWinCommands() {
         return this.commands;
      }

      public CrateEngine556.DisplayItem getDisplayItem() {
         return new CrateEngine556.DisplayItem(this.display);
      }

      public boolean isRestricted(Player var1) {
         return this.deny.stream().anyMatch(var1::hasPermission);
      }

      public String getRarity() {
         return this.rarity;
      }
   }

   public static class Type {
      final String id;
      final String name;
      final String permission;
      final boolean enabled;
      final int cooldown;
      final List<CrateEngine556.Reward> rewards = new ArrayList<>();
      final YamlConfiguration cfg;

      Type(String var1, YamlConfiguration var2) throws Exception {
         this.id = var1;
         this.cfg = var2;
         this.name = var2.getString("name", Crates555.color(var1) + var1 + " Crate");
         this.enabled = var2.getBoolean("enabled", true);
         this.permission = var2.getString("permission", "");
         this.cooldown = Math.max(0, var2.getInt("cooldown-seconds", 0));
         ConfigurationSection var3 = var2.getConfigurationSection("rewards");
         if (var3 != null) {
            for (String var5 : var3.getKeys(false)) {
               try {
                  CrateEngine556.Reward var6 = new CrateEngine556.Reward(var5, var3.getConfigurationSection(var5), var2);
                  if (var6.weight > 0.0
                     && Double.isFinite(var6.weight)
                     && !var6.display.getType().isAir()
                     && (!var6.items.isEmpty() || var6.coins > 0.0 || !var6.keys.isEmpty() || !var6.commands.isEmpty())) {
                     this.rewards.add(var6);
                  }
               } catch (Exception var7) {
                  CrateEngine556.plugin.getLogger().warning("Crate " + var1 + ", Gewinn " + var5 + ": " + var7.getMessage());
               }
            }
         }
      }

      public String getIdentifier() {
         return this.id;
      }

      public String getDisplayName() {
         return this.name;
      }

      public boolean isEnabled() {
         return this.enabled;
      }

      public boolean isPermissionRequired() {
         return !this.permission.isBlank();
      }

      public String getPermission() {
         return this.permission;
      }

      public List<CrateEngine556.Reward> getAvailableRewards() {
         return this.rewards;
      }

      public double getOpenMoneyCost() {
         return 0.0;
      }

      public int getOpenCooldownSeconds() {
         return this.cooldown;
      }
   }
}
