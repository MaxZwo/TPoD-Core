package de.maxzwo.tpodcore;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

final class SignSystemIntegrated implements CommandExecutor, TabCompleter, Listener {
   private static final String ROOT = "signsystem.";
   private static final Pattern HEX = Pattern.compile("#([A-Fa-f0-9]{6})");
   private static final ZoneId SERVER_ZONE = ZoneId.of("Europe/Berlin");
   private static final String RAINBOW_BOUQUET = "&c&lB&6&ll&e&lu&2&lm&a&le&3&ln&9&ls&1&lt&b&lr&5&la&d&lu&4&lß &r#FF6666❤";
   private final JavaPlugin plugin;
   private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
   private final Map<UUID, Long> signCooldowns = new HashMap<>();
   private final Map<UUID, Long> flowerWeeks = new HashMap<>();
   private final Map<UUID, String> openConfirmMenus = new HashMap<>();
   private final NamespacedKey signedKey = new NamespacedKey("signierungssystem", "signed_item");
   private final NamespacedKey flowerKey = new NamespacedKey("signierungssystem", "flower_item");
   private final File flowerFile;

   SignSystemIntegrated(JavaPlugin var1) {
      this.plugin = var1;
      this.flowerFile = new File(var1.getDataFolder(), "flower-cooldowns.yml");
      this.loadFlowerCooldowns();
      var1.getServer().getPluginManager().registerEvents(this, var1);
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player var5)) {
         var1.sendMessage(FriendChat482.string(var1, color(this.msg("only-player", "&cDiesen Befehl kann nur ein Spieler benutzen."))));
         return true;
      } else {
         if (var4.length == 1 && var4[0].equalsIgnoreCase("help")) {
            this.sendHelp(var5);
            return true;
         }

         if (var4.length == 1 && var4[0].equalsIgnoreCase("flower") && this.canUseFlower(var5)) {
            return this.handleFlower(var5);
         }

         if (var4.length == 1 && var4[0].equalsIgnoreCase("blume")) {
            var5.sendMessage(FriendChat482.string(var5, color("&cBitte benutze &e/sign flower&c.")));
            return true;
         }

         if (!var5.hasPermission("group.op") && !var5.hasPermission("signsystem.use")) {
            var5.sendMessage(FriendChat482.string(var5, color(this.msg("no-permission", "&cDu darfst keine Items signieren."))));
            return true;
         }

         ItemStack var6 = var5.getInventory().getItemInMainHand();
         if (var6 == null || (Material)GuiSkin490.material(var6) == Material.AIR) {
            var5.sendMessage(FriendChat482.string(var5, color(this.msg("no-item", "&cDu musst ein Item in der Hand halten."))));
            return true;
         }

         if (var4.length == 1 && var4[0].equalsIgnoreCase("remove")) {
            return this.handleRemove(var5, var6);
         }

         if (var6.getAmount() > 1) {
            var5.sendMessage(FriendChat482.string(var5, color("&cDas Item in deiner Hand darf maximal eine &7Anzahl von 1 &chaben!")));
            return true;
         }

         if (this.isSigned(var6)) {
            var5.sendMessage(FriendChat482.string(var5, color(this.msg("already-signed", "&cDieses Item ist bereits signiert."))));
            return true;
         }

         if (hasSpecialDescription(var6)) {
            var5.sendMessage(FriendChat482.string(var5, color("&cDieses Item kann nicht signiert werden, da es eine besondere Beschreibung hat.")));
            return true;
         }

         long var7 = this.remainingSignCooldown(var5);
         if (var7 > 0L) {
            var5.sendMessage(
               FriendChat482.string(
                  var5, color(this.msg("cooldown", "&cDu kannst erst in &7&o%time% &cwieder ein Item signieren.").replace("%time%", this.formatDuration(var7)))
               )
            );
            return true;
         }

         String var9 = "";
         if (var4.length > 0) {
            if (!var5.hasPermission("signsystem.customtext")) {
               var5.sendMessage(FriendChat482.string(var5, color(this.msg("no-custom-permission", "&cDu darfst keinen eigenen Text setzen."))));
               return true;
            }

            var9 = String.join(" ", var4);
            boolean var10 = this.plugin.getConfig().getBoolean("signsystem.sign.custom-text.allow-color-codes", true);
            if (!var10 || !var5.hasPermission("signsystem.color")) {
               var9 = var9.replace("&", "");
            }
         }

         this.openConfirmMenu(var5, var9);
         return true;
      }
   }

   private void openConfirmMenu(Player var1, String var2) {
      SignSystemIntegrated.SignConfirmHolder var3 = new SignSystemIntegrated.SignConfirmHolder(var1.getUniqueId(), var2);
      Inventory var4 = Bukkit.createInventory(var3, InventoryType.HOPPER, color(" ".repeat(8) + "&8 Item signieren?"));
      var3.inventory = var4;
      ItemStack var5 = new ItemStack(Material.RED_DYE);
      ItemMeta var6 = var5.getItemMeta();
      if (var6 != null) {
         var6.setDisplayName(color(this.plugin.getConfig().getString("signsystem.gui.cancel-name", "&cItem nicht signieren")));
         var5.setItemMeta(var6);
      }

      GuiSkin490.setSignItem(var4, 0, var5);
      ItemStack var7 = var1.getInventory().getItemInMainHand().clone();
      this.signItem(var1, var7, var2);
      GuiSkin490.setSignItem(var4, 2, var7);
      ItemStack var8 = new ItemStack(Material.LIME_DYE);
      ItemMeta var9 = var8.getItemMeta();
      if (var9 != null) {
         var9.setDisplayName(color(this.plugin.getConfig().getString("signsystem.gui.confirm-name", "&aItem signieren")));
         List var10 = this.plugin.getConfig().getStringList("signsystem.gui.confirm-lore");
         if (var10.isEmpty()) {
            var10 = Arrays.asList("&8► &7&oKlicke, um das Item", "  &7&ozu signieren.");
         }

         ArrayList var11 = new ArrayList();

         for (String var13 : var10) {
            var11.add(color(var13));
         }

         var9.setLore(var11);
         var8.setItemMeta(var9);
      }

      GuiSkin490.setSignItem(var4, 4, var8);
      this.openConfirmMenus.put(var1.getUniqueId(), var2 == null ? "" : var2);
      openInventoryCompat(var1, var4);
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
   public void onInventoryClick(InventoryClickEvent var1) {
      Inventory var2 = var1.getView().getTopInventory();
      if (invokeNoArgs(var1, "getWhoClicked") instanceof Player var4) {
         SignSystemIntegrated.SignConfirmHolder var5 = var2.getHolder() instanceof SignSystemIntegrated.SignConfirmHolder
            ? (SignSystemIntegrated.SignConfirmHolder)var2.getHolder()
            : null;
         if (var5 != null) {
            var1.setCancelled(true);
            if (var4.getUniqueId().equals(var5.playerId)) {
               String var6 = var5.customText;
               if (var1.getRawSlot() == 0) {
                  this.openConfirmMenus.remove(var4.getUniqueId());
                  var4.closeInventory();
               } else if (var1.getRawSlot() == 4) {
                  ItemStack var7 = var4.getInventory().getItemInMainHand();
                  if (var7 == null || (Material)GuiSkin490.material(var7) == Material.AIR) {
                     var4.closeInventory();
                     var4.sendMessage(FriendChat482.string(var4, color(this.msg("no-item", "&cDu musst ein Item in der Hand halten."))));
                  } else if (this.isSigned(var7)) {
                     var4.closeInventory();
                     var4.sendMessage(FriendChat482.string(var4, color(this.msg("already-signed", "&cDieses Item ist bereits signiert."))));
                  } else if (hasSpecialDescription(var7)) {
                     var4.closeInventory();
                     var4.sendMessage(FriendChat482.string(var4, color("&cDieses Item kann nicht signiert werden, da es eine besondere Beschreibung hat.")));
                  } else {
                     long var8 = this.remainingSignCooldown(var4);
                     if (var8 > 0L) {
                        var4.closeInventory();
                        var4.sendMessage(
                           FriendChat482.string(
                              var4,
                              color(
                                 this.msg("cooldown", "&cDu kannst erst in &7&o%time% &cwieder ein Item signieren.")
                                    .replace("%time%", this.formatDuration(var8))
                              )
                           )
                        );
                     } else {
                        this.signItem(var4, var7, var6);
                        this.markSignCooldown(var4);
                        this.openConfirmMenus.remove(var4.getUniqueId());
                        var4.closeInventory();
                        var4.sendTitle(
                           color(this.plugin.getConfig().getString("signsystem.gui.success-title", "&a✔")),
                           color(this.plugin.getConfig().getString("signsystem.gui.success-subtitle", "&e&oItem erfolgreich signiert")),
                           10,
                           40,
                           10
                        );

                        try {
                           var4.playSound(var4.getLocation(), "minecraft:ui.cartography_table.take_result", 1.0F, 1.0F);
                        } catch (Throwable var11) {
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
   public void onInventoryDrag(InventoryDragEvent var1) {
      Inventory var2 = var1.getView().getTopInventory();
      if (var2.getHolder() instanceof SignSystemIntegrated.SignConfirmHolder) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
   public void onFlowerPlace(BlockPlaceEvent var1) {
      try {
         if (!(invokeNoArgs(var1, "getItemInHand") instanceof ItemStack var3)) {
            return;
         }

         if (!this.isFlower(var3)) {
            return;
         }

         invokeOneArg(var1, "setCancelled", boolean.class, true);
         if (!(invokeNoArgs(var1, "getPlayer") instanceof Player var5)) {
            return;
         }

         sendActionBar(var5, color("&cDerartige Blumen können nicht platziert werden!"));

         try {
            var5.playSound(var5.getLocation(), "entity.villager.no", 1.0F, 1.0F);
         } catch (Throwable var7) {
         }
      } catch (Throwable var8) {
      }
   }

   private static void openInventoryCompat(Player var0, Inventory var1) {
      try {
         for (Method var5 : var0.getClass().getMethods()) {
            if (var5.getName().equals("openInventory") && var5.getParameterCount() == 1) {
               Class var6 = var5.getParameterTypes()[0];
               if (var6.isAssignableFrom(var1.getClass()) || var6.getName().equals("org.bukkit.inventory.Inventory")) {
                  GuiSkin490.invoke(var5, var0, new Object[]{var1});
                  return;
               }
            }
         }

         throw new NoSuchMethodException("openInventory(Inventory)");
      } catch (Throwable var7) {
         throw new RuntimeException("Sign-Menü konnte nicht geöffnet werden", var7);
      }
   }

   private static Object invokeNoArgs(Object var0, String var1) {
      try {
         return GuiSkin490.invoke(var0.getClass().getMethod(var1), var0, new Object[0]);
      } catch (Throwable var3) {
         return null;
      }
   }

   private static void invokeOneArg(Object var0, String var1, Class<?> var2, Object var3) {
      try {
         GuiSkin490.invoke(var0.getClass().getMethod(var1, var2), var0, new Object[]{var3});
      } catch (Throwable var5) {
      }
   }

   private static boolean isOp(Player var0) {
      if (var0.hasPermission("group.op")) {
         return true;
      }

      try {
         Object var1 = GuiSkin490.invoke(var0.getClass().getMethod("isOp"), var0, new Object[0]);
         return var1 instanceof Boolean && (Boolean)var1;
      } catch (Throwable var2) {
         return false;
      }
   }

   private static void sendActionBar(Player var0, String var1) {
      try {
         Class var2 = Class.forName("net.kyori.adventure.text.Component");
         Object var3 = GuiSkin490.invoke(var2.getMethod("text", String.class), null, new Object[]{var1});
         GuiSkin490.invoke(var0.getClass().getMethod("sendActionBar", var2), var0, new Object[]{var3});
      } catch (Throwable var5) {
         try {
            GuiSkin490.invoke(var0.getClass().getMethod("sendActionBar", String.class), var0, new Object[]{var1});
         } catch (Throwable var4) {
         }
      }
   }

   private boolean canUseFlower(Player var1) {
      return FlowerEligibility414.allowed(var1);
   }

   private boolean handleFlower(Player var1) {
      if (!this.canUseFlower(var1)) {
         var1.sendMessage(FriendChat482.string(var1, color(this.msg("no-flower-permission", "&cDu darfst keine Rang-Blume erstellen."))));
         return true;
      }

      SignSystemIntegrated.FlowerReward var2 = this.getFlowerReward(var1);
      if (var2 == null) {
         return true;
      }

      long var3 = this.secondsUntilNextFlower(var1);
      if (var3 > 0L && !isOp(var1) && !var1.hasPermission("tpodcore.internal.flower.weekly.op-only")) {
         var1.sendMessage(
            FriendChat482.string(
               var1,
               color(this.msg("flower-cooldown", "&cDu kannst erst in &7&o%time% &cwieder eine Blume erstellen.").replace("%time%", this.formatDuration(var3)))
            )
         );
         return true;
      }

      ItemStack var5 = this.createFlowerItem(var1, var2);
      PlayerInventory var6 = var1.getInventory();
      if (var6.firstEmpty() < 0) {
         var1.getWorld().dropItemNaturally(var1.getLocation(), var5);
         var1.sendMessage(FriendChat482.string(var1, color(this.msg("flower-inventory-full", "&eDein Inventar war voll. Die Blume wurde gedroppt."))));
      } else {
         var6.addItem(new ItemStack[]{var5});
      }

      this.markFlowerClaim(var1);
      var1.sendTitle(
         color(this.plugin.getConfig().getString("signsystem.flower-success.title", "&a✔")),
         color(this.plugin.getConfig().getString("signsystem.flower-success.subtitle", "&e&oBlume erfolgreich erstellt")),
         10,
         40,
         10
      );

      try {
         var1.playSound(var1.getLocation(), "minecraft:ui.cartography_table.take_result", 1.0F, 1.0F);
      } catch (Throwable var8) {
      }

      return true;
   }

   private SignSystemIntegrated.FlowerReward getFlowerReward(Player var1) {
      return (SignSystemIntegrated.FlowerReward)ModifyStatus413.flower(this, var1);
   }

   private SignSystemIntegrated.FlowerReward getConfiguredFlowerReward(String var1) {
      if (var1 != null && !var1.isBlank()) {
         ConfigurationSection var2 = this.plugin.getConfig().getConfigurationSection("signsystem.flower-ranks");
         if (var2 == null) {
            return null;
         }

         for (String var4 : var2.getKeys(false)) {
            String var5 = "signsystem.flower-ranks." + var4 + ".";
            String var6 = this.plugin.getConfig().getString(var5 + "group", "");
            boolean var7 = var6.equalsIgnoreCase(var1);
            if (!var7) {
               for (String var10 : this.plugin.getConfig().getStringList(var5 + "aliases")) {
                  if (var10.equalsIgnoreCase(var1)) {
                     var7 = true;
                     break;
                  }
               }
            }

            if (var7) {
               Material var11 = Material.matchMaterial(this.plugin.getConfig().getString(var5 + "material", "DANDELION").toUpperCase(Locale.ROOT));
               if (var11 == null) {
                  var11 = Material.DANDELION;
               }

               String var12 = this.plugin.getConfig().getString(var5 + "display-name", "&fBlumenstrauß");
               return new SignSystemIntegrated.FlowerReward(var12, var11);
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private String resolveFlowerRankFallback(Player var1, String var2) {
      if (var2 != null) {
         String var3 = var2.toLowerCase(Locale.ROOT);
         if (var3.equals("op") || var3.equals("op")) {
            return "op";
         }

         if (var3.equals("streamer")) {
            return "streamer";
         }

         if (var3.equals("builder")) {
            return "builder";
         }

         if (var3.equals("youtuber")) {
            return "youtuber";
         }

         if (var3.equals("jrsupporter") || var3.equals("jrsupporter+")) {
            return "jrsupporter";
         }

         if (var3.equals("supporter+")) {
            return "supporterplus";
         }

         if (var3.equals("supporter")) {
            return "supporter";
         }

         if (var3.equals("moderator+")) {
            return "moderatorplus";
         }

         if (var3.equals("moderator")) {
            return "moderator";
         }

         if (var3.equals("developer")) {
            return "developer";
         }

         if (var3.equals("admin")) {
            return "admin";
         }
      }

      if (var1.hasPermission("signsystem.flower.op") || var1.hasPermission("group.op") || var1.hasPermission("group.op")) {
         return "op";
      } else if (var1.hasPermission("signsystem.flower.streamer") || var1.hasPermission("group.streamer")) {
         return "streamer";
      } else if (var1.hasPermission("signsystem.flower.builder") || var1.hasPermission("group.builder")) {
         return "builder";
      } else if (var1.hasPermission("signsystem.flower.youtuber") || var1.hasPermission("group.youtuber")) {
         return "youtuber";
      } else if (var1.hasPermission("signsystem.flower.jrsupporter") || var1.hasPermission("group.jrsupporter")) {
         return "jrsupporter";
      } else if (var1.hasPermission("signsystem.flower.supporterplus") || var1.hasPermission("group.supporter+")) {
         return "supporterplus";
      } else if (var1.hasPermission("signsystem.flower.supporter") || var1.hasPermission("group.supporter")) {
         return "supporter";
      } else if (var1.hasPermission("signsystem.flower.moderatorplus") || var1.hasPermission("group.moderator+")) {
         return "moderatorplus";
      } else if (var1.hasPermission("signsystem.flower.moderator") || var1.hasPermission("group.moderator")) {
         return "moderator";
      } else if (var1.hasPermission("signsystem.flower.developer") || var1.hasPermission("group.developer")) {
         return "developer";
      } else {
         return !var1.hasPermission("signsystem.flower.admin") && !var1.hasPermission("group.admin") ? null : "admin";
      }
   }

   private ItemStack createFlowerItem(Player var1, SignSystemIntegrated.FlowerReward var2) {
      ItemStack var3 = new ItemStack(var2.material);
      ItemMeta var4 = var3.getItemMeta();
      if (var4 == null) {
         return var3;
      }

      String var5 = LocalDate.now(SERVER_ZONE).format(this.formatter);
      String var6 = this.getColoredPlayerName(var1);
      var4.setDisplayName(color(var2.displayName));
      ArrayList var7 = new ArrayList();
      var7.add(color("&7► &fSigniert von " + var6));
      var7.add(color("  &fam &7" + var5));
      var4.setLore(var7);
      var4.getPersistentDataContainer().set(this.signedKey, PersistentDataType.STRING, "true");
      var4.getPersistentDataContainer().set(this.flowerKey, PersistentDataType.STRING, "true");
      var3.setItemMeta(var4);
      return var3;
   }

   private boolean handleRemove(Player var1, ItemStack var2) {
      if (!var1.hasPermission("signsystem.remove")) {
         var1.sendMessage(FriendChat482.string(var1, color(this.msg("no-remove-permission", "&cDu darfst keine Signaturen entfernen."))));
         return true;
      }

      if (!this.isSigned(var2)) {
         var1.sendMessage(FriendChat482.string(var1, color(this.msg("not-signed", "&cDieses Item ist nicht signiert."))));
         return true;
      }

      if (this.isFlower(var2)) {
         var1.sendMessage(FriendChat482.string(var1, color(this.msg("flower-remove-blocked", "&cBlumen können nicht rückgängig gemacht werden."))));
         return true;
      }

      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.setLore(null);
         var3.getPersistentDataContainer().remove(this.signedKey);
         var2.setItemMeta(var3);
      }

      var1.sendMessage(FriendChat482.string(var1, color(this.msg("removed", "&aDie Signatur wurde entfernt."))));
      return true;
   }

   private long remainingSignCooldown(Player var1) {
      if (!isOp(var1) && !var1.hasPermission("signsystem.cooldown.bypass")) {
         long var2 = this.getDynamicCooldown(var1);
         Long var4 = this.signCooldowns.get(var1.getUniqueId());
         if (var4 == null) {
            return 0L;
         }

         long var5 = (System.currentTimeMillis() - var4) / 1000L;
         return Math.max(0L, var2 - var5);
      } else {
         return 0L;
      }
   }

   private void markSignCooldown(Player var1) {
      if (!isOp(var1) && !var1.hasPermission("signsystem.cooldown.bypass")) {
         this.signCooldowns.put(var1.getUniqueId(), System.currentTimeMillis());
         CooldownNotifier314.schedule(this.plugin, var1, "/sign", this.getDynamicCooldown(var1));
      }
   }

   private long secondsUntilNextFlower(Player var1) {
      return Patch404Helper.flowerRemaining(this, var1);
   }

   private void markFlowerClaim(Player var1) {
      if (!isOp(var1) && !var1.hasPermission("tpodcore.internal.flower.weekly.op-only")) {
         this.flowerWeeks.put(var1.getUniqueId(), this.currentMondayEpochDay());
         this.saveFlowerCooldowns();
         CooldownNotifier314.scheduleNextMonday(this.plugin, var1, "/sign flower");
      } else {
         CooldownNotifier314.scheduleNextMonday(this.plugin, var1, "/sign flower");
      }
   }

   private long currentMondayEpochDay() {
      return LocalDate.now(SERVER_ZONE).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toEpochDay();
   }

   private long getDynamicCooldown(Player var1) {
      return Patch404Helper.signCooldown(this, var1);
   }

   private long parseTime(String var1) {
      try {
         if (var1.endsWith("s")) {
            return Long.parseLong(var1.substring(0, var1.length() - 1));
         }

         if (var1.endsWith("m")) {
            return Long.parseLong(var1.substring(0, var1.length() - 1)) * 60L;
         }

         if (var1.endsWith("h")) {
            return Long.parseLong(var1.substring(0, var1.length() - 1)) * 3600L;
         }

         if (var1.endsWith("d")) {
            return Long.parseLong(var1.substring(0, var1.length() - 1)) * 86400L;
         }
      } catch (NumberFormatException var3) {
      }

      return -1L;
   }

   private String formatDuration(long var1) {
      return TimeFormat486.format(var1);
   }

   private void signItem(Player var1, ItemStack var2, String var3) {
      ItemMeta var4 = var2.getItemMeta();
      if (var4 != null) {
         ArrayList var5 = new ArrayList();
         var5.add(color("&7► &fSigniert von " + this.getColoredPlayerName(var1)));
         var5.add(color("  &fam &7" + LocalDate.now(SERVER_ZONE).format(this.formatter)));
         if (var3 != null && !var3.isBlank()) {
            var5.add("");
            var5.add(SignColor418.render("&7~ " + Patch416Helper.formatCustom(var3)));
         }

         var4.setLore(var5);
         var4.getPersistentDataContainer().set(this.signedKey, PersistentDataType.STRING, "true");
         var2.setItemMeta(var4);
      }
   }

   private boolean isSigned(ItemStack var1) {
      ItemMeta var2 = var1.getItemMeta();
      if (var2 == null) {
         return false;
      }

      String var3 = (String)var2.getPersistentDataContainer().get(this.signedKey, PersistentDataType.STRING);
      return var3 != null && var3.equalsIgnoreCase("true");
   }

   private boolean isFlower(ItemStack var1) {
      ItemMeta var2 = var1.getItemMeta();
      if (var2 == null) {
         return false;
      }

      String var3 = (String)var2.getPersistentDataContainer().get(this.flowerKey, PersistentDataType.STRING);
      return var3 != null && var3.equalsIgnoreCase("true");
   }

   private static boolean hasSpecialDescription(ItemStack var0) {
      if (var0 == null) {
         return false;
      }

      ItemMeta var1 = var0.getItemMeta();
      return var1 != null && var1.hasLore() && var1.getLore() != null && !var1.getLore().isEmpty();
   }

   private String getColoredPlayerName(Player var1) {
      String var2 = this.getLuckPermsPrefix(var1);
      String var3 = this.lastColorCode(var2 == null ? "" : var2);
      return var3 + var1.getName();
   }

   private String getLuckPermsPrefix(Player var1) {
      try {
         Class var2 = Class.forName("net.luckperms.api.LuckPerms");
         RegisteredServiceProvider var3 = Bukkit.getServicesManager().getRegistration(var2);
         if (var3 == null) {
            return "";
         }

         Object var4 = var3.getProvider();
         Object var5 = GuiSkin490.invoke(var4.getClass().getMethod("getPlayerAdapter", Class.class), var4, new Object[]{Player.class});
         Object var6 = GuiSkin490.invoke(var5.getClass().getMethod("getUser", Object.class), var5, new Object[]{var1});
         if (var6 == null) {
            return "";
         }

         Object var7 = GuiSkin490.invoke(var6.getClass().getMethod("getCachedData"), var6, new Object[0]);
         Object var8 = GuiSkin490.invoke(var7.getClass().getMethod("getMetaData"), var7, new Object[0]);
         Object var9 = GuiSkin490.invoke(var8.getClass().getMethod("getPrefix"), var8, new Object[0]);
         return var9 == null ? "" : var9.toString();
      } catch (Throwable var10) {
         return "";
      }
   }

   private String getPrimaryGroup(Player var1) {
      try {
         Class var2 = Class.forName("net.luckperms.api.LuckPerms");
         RegisteredServiceProvider var3 = Bukkit.getServicesManager().getRegistration(var2);
         if (var3 == null) {
            return null;
         }

         Object var4 = var3.getProvider();

         try {
            Object var5 = GuiSkin490.invoke(var4.getClass().getMethod("getUserManager"), var4, new Object[0]);
            Object var6 = GuiSkin490.invoke(var5.getClass().getMethod("getUser", UUID.class), var5, new Object[]{var1.getUniqueId()});
            if (var6 != null) {
               Object var7 = GuiSkin490.invoke(var6.getClass().getMethod("getPrimaryGroup"), var6, new Object[0]);
               if (var7 != null && !var7.toString().isBlank()) {
                  return var7.toString();
               }
            }
         } catch (Throwable var8) {
         }

         Object var10 = GuiSkin490.invoke(var4.getClass().getMethod("getPlayerAdapter", Class.class), var4, new Object[]{Player.class});
         Object var11 = GuiSkin490.invoke(var10.getClass().getMethod("getUser", Object.class), var10, new Object[]{var1});
         if (var11 == null) {
            return null;
         }

         Object var12 = GuiSkin490.invoke(var11.getClass().getMethod("getPrimaryGroup"), var11, new Object[0]);
         return var12 == null ? null : var12.toString();
      } catch (Throwable var9) {
         return null;
      }
   }

   private String lastColorCode(String var1) {
      String var2 = "";
      Matcher var3 = HEX.matcher(var1);

      while (var3.find()) {
         var2 = "#" + var3.group(1);
      }

      for (int var4 = 0; var4 < var1.length() - 1; var4++) {
         char var5 = var1.charAt(var4);
         char var6 = Character.toLowerCase(var1.charAt(var4 + 1));
         if ((var5 == '&' || var5 == 167) && (var6 >= '0' && var6 <= '9' || var6 >= 'a' && var6 <= 'f')) {
            var2 = "&" + var6;
         }
      }

      return var2;
   }

   private String msg(String var1, String var2) {
      return this.plugin.getConfig().getString("signsystem.messages." + var1, var2);
   }

   private void sendHelp(Player var1) {
      var1.sendMessage(FriendChat482.string(var1, color(this.msg("help-header", "&7----- &fSignierungsSystem &7-----"))));
      if (var1.hasPermission("signsystem.use")) {
         var1.sendMessage(FriendChat482.string(var1, color(this.msg("help-sign", "&f/sign &7- Öffnet das Signier-Menü"))));
         if (var1.hasPermission("signsystem.customtext")) {
            var1.sendMessage(FriendChat482.string(var1, color(this.msg("help-sign-text", "&f/sign <Text> &7- Öffnet das Signier-Menü mit eigenem Text"))));
         }
      }

      if (var1.hasPermission("signsystem.flower")) {
         var1.sendMessage(FriendChat482.string(var1, color(this.msg("help-flower", "&f/sign flower &7- Gibt dir deine Rang-Blume"))));
      }

      if (var1.hasPermission("signsystem.remove")) {
         var1.sendMessage(FriendChat482.string(var1, color(this.msg("help-remove", "&f/sign remove &7- Entfernt normale Signaturen"))));
      }
   }

   public List<String> onTabComplete(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var1 instanceof Player && var4.length == 1) {
         Player var5 = (Player)var1;
         ArrayList var6 = new ArrayList();
         var6.add("help");
         if (this.canUseFlower(var5)) {
            var6.add("flower");
         }

         if (var5.hasPermission("signsystem.remove")) {
            var6.add("remove");
         }

         String var7 = var4[0].toLowerCase(Locale.ROOT);
         var6.removeIf(var1x -> !var1x.startsWith(var7));
         return var6;
      } else {
         return Collections.emptyList();
      }
   }

   private void loadFlowerCooldowns() {
      if (this.flowerFile.exists()) {
         try {
            for (String var2 : Files.readAllLines(this.flowerFile.toPath(), StandardCharsets.UTF_8)) {
               var2 = var2.trim();
               if (!var2.isEmpty() && !var2.startsWith("#") && var2.contains(":")) {
                  int var3 = var2.indexOf(58);
                  UUID var4 = UUID.fromString(var2.substring(0, var3).trim());
                  long var5 = Long.parseLong(var2.substring(var3 + 1).trim());
                  if (var5 > 1000000000L) {
                     LocalDate var7 = Instant.ofEpochMilli(var5).atZone(SERVER_ZONE).toLocalDate();
                     var5 = var7.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toEpochDay();
                  }

                  this.flowerWeeks.put(var4, var5);
               }
            }
         } catch (Throwable var8) {
            this.plugin.getLogger().warning("[SignSystem] Blumen-Cooldowns konnten nicht geladen werden.");
         }
      }
   }

   private void saveFlowerCooldowns() {
      try {
         if (!this.plugin.getDataFolder().exists()) {
            this.plugin.getDataFolder().mkdirs();
         }

         ArrayList var1 = new ArrayList();
         var1.add("# SignierungsSystem: Epoch-Day des Montags, in dessen Woche die Blume erstellt wurde");

         for (Entry var3 : this.flowerWeeks.entrySet()) {
            var1.add(((UUID)var3.getKey()).toString() + ": " + var3.getValue());
         }

         Files.write(this.flowerFile.toPath(), var1, StandardCharsets.UTF_8);
      } catch (Throwable var4) {
         this.plugin.getLogger().warning("[SignSystem] Blumen-Cooldowns konnten nicht gespeichert werden.");
      }
   }

   private static String color(String var0) {
      if (var0 == null) {
         return "";
      }

      var0 = var0.replace("&s", "#6340A3").replace("&S", "#6340A3").replace("&h", "#85D344").replace("&H", "#85D344");
      Matcher var1 = HEX.matcher(var0);
      StringBuffer var2 = new StringBuffer();

      while (var1.find()) {
         String var3 = var1.group(1);
         StringBuilder var4 = new StringBuilder("§x");

         for (char var8 : var3.toCharArray()) {
            var4.append('§').append(var8);
         }

         var1.appendReplacement(var2, Matcher.quoteReplacement(var4.toString()));
      }

      var1.appendTail(var2);
      return ChatColor.translateAlternateColorCodes('&', var2.toString());
   }

   private static final class FlowerReward {
      final String displayName;
      final Material material;

      FlowerReward(String var1, Material var2) {
         this.displayName = var1;
         this.material = var2;
      }
   }

   private static final class SignConfirmHolder implements InventoryHolder {
      final UUID playerId;
      final String customText;
      Inventory inventory;

      SignConfirmHolder(UUID var1, String var2) {
         this.playerId = var1;
         this.customText = var2 == null ? "" : var2;
      }

      public Inventory getInventory() {
         return this.inventory;
      }
   }
}
