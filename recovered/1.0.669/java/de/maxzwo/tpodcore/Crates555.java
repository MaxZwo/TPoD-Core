package de.maxzwo.tpodcore;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.SoundCategory;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.entity.ItemDisplay.ItemDisplayTransform;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class Crates555 implements Listener {
   static BukkitTask recovery;
   static JavaPlugin plugin;
   static CrateStore555 data;
   static YamlConfiguration settings;
   static final Map<UUID, Crates555.Menu> menus = new HashMap<>();
   static final Map<UUID, Crates555.Animation> animations = new HashMap<>();
   static final Set<UUID> opening = new HashSet<>();
   static final String[] TYPES = new String[]{"Beginner", "Expert", "Luxus", "Plot", "Prestige"};
   static final String[] COLORS = new String[]{"&9", "&4", "&5", "&2", "&6"};
   static final int[] SLOTS = new int[]{9, 11, 13, 15, 17};
   static final NamespacedKey OPENING_HITBOX = NamespacedKey.fromString("tpodcore:crate-opening-hitbox");
   static final Map<UUID, Long> pickupNotices = new HashMap<>();
   static Player currentViewer;

   static Object type(String var0) {
      return CrateEngine556.type(var0);
   }

   static Component text(String var0) throws Exception {
      return CrateText570.plainCoin(((Component)Vote552.component(var0)).decoration(TextDecoration.ITALIC, false));
   }

   static void message(Player var0, String var1) throws Exception {
      var0.sendMessage(text(var1));
   }

   static void error(Player var0, Exception var1) {
      try {
         message(var0, "&c" + (var1.getMessage() == null ? "Das Crate-System ist gerade nicht verfügbar." : var1.getMessage()));
      } catch (Exception var3) {
      }

      no(var0);
   }

   static void no(Player var0) {
      var0.playSound(var0.getLocation(), "entity.villager.no", 1.0F, 1.0F);
   }

   static void previewSound(Player var0) {
      var0.playSound(var0.getLocation(), "block.shulker_box.open", 0.55F, 1.5F);
   }

   static void click(Player var0) {
      var0.playSound(var0.getLocation(), "ui.button.click", 0.35F, 0.8F);
   }

   static ItemStack item(String var0, String var1, List<String> var2) throws Exception {
      return (ItemStack)VoteMenus552.item(var0, var1, var2);
   }

   static void lore(ItemStack var0, List<String> var1) throws Exception {
      ItemMeta var2 = var0.getItemMeta();
      ArrayList var3 = new ArrayList();

      for (String var5 : var1) {
         var3.add(text(var5));
      }

      var2.lore(var3);
      var0.setItemMeta(var2);
   }

   static ItemStack model(String var0, String var1, List<String> var2, String var3) throws Exception {
      ItemStack var4 = item("PAPER", var1, var2);
      if ((!Set.of("gui/help", "gui/back_arrow", "gui/transparent_slot").contains(var0) || MenuSkin557.active(currentViewer))
         && Boolean.TRUE.equals(Vote552.core("ResourcePack490", "currentPack", currentViewer))) {
         ItemMeta var5 = var4.getItemMeta();
         var5.setItemModel(NamespacedKey.minecraft("tpod/" + var0));
         var4.setItemMeta(var5);
      } else {
         var4.setType(Material.valueOf(var3));
      }

      if (Set.of("gui/transparent_slot").contains(var0)) {
         ItemMeta var6 = var4.getItemMeta();
         var6.setHideTooltip(true);
         var4.setItemMeta(var6);
      }

      return var4;
   }

   static ItemStack pageArrow(boolean var0, boolean var1) throws Exception {
      String var2 = var0 ? "»" : "«";
      ItemStack var3 = item(MenuSkin557.active(currentViewer) ? "PAPER" : "ARROW", (var1 ? "&8" : "&c&m") + var2, List.of());
      ItemMeta var4 = var3.getItemMeta();
      if (MenuSkin557.active(currentViewer)) {
         var4.setItemModel(NamespacedKey.minecraft("tpod/gui/crate_arrow_" + (var0 ? "right" : "left") + (var1 ? "" : "_disabled")));
      }

      var4.setHideTooltip(false);
      var4.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ADDITIONAL_TOOLTIP});
      var3.setItemMeta(var4);
      return var3;
   }

   static boolean introParticles(int var0, int var1) {
      return var0 > 0 && var0 < var1 && var0 <= 12 && var0 % 4 == 0;
   }

   static Color particleColor(String var0) {
      return Color.fromRGB(switch (var0) {
         case "Expert" -> 14103861;
         case "Luxus" -> 11749592;
         case "Plot" -> 5879881;
         case "Prestige" -> 15642933;
         default -> 5016525;
      });
   }

   static boolean busy(Player var0) {
      return animations.containsKey(var0.getUniqueId()) || opening.contains(var0.getUniqueId());
   }

   static void itemNotice(Player var0, boolean var1) {
      long var2 = System.currentTimeMillis();
      if (var1 || var2 - pickupNotices.getOrDefault(var0.getUniqueId(), 0L) >= 750L) {
         if (!var1) {
            pickupNotices.put(var0.getUniqueId(), var2);
         }

         try {
            var0.sendActionBar(
               text(var1 ? "&cWährend einer Crate-Öffnung kannst du keine Items droppen!" : "&cWährend einer Crate-Öffnung kannst du keine Items aufheben!")
            );
         } catch (Exception var5) {
            plugin.getLogger().warning(var5.toString());
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drop(PlayerDropItemEvent var1) {
      if (busy(var1.getPlayer())) {
         var1.setCancelled(true);
         itemNotice(var1.getPlayer(), true);
         no(var1.getPlayer());
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void attemptPickup(PlayerAttemptPickupItemEvent var1) {
      if (busy(var1.getPlayer())) {
         var1.setCancelled(true);
         itemNotice(var1.getPlayer(), false);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void pickup(EntityPickupItemEvent var1) {
      if (var1.getEntity() instanceof Player var2 && busy(var2)) {
         var1.setCancelled(true);
         itemNotice(var2, false);
      }
   }

   static boolean openingHitbox(Entity var0) {
      return var0.getPersistentDataContainer().has(OPENING_HITBOX, PersistentDataType.STRING);
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void hitboxClick(PlayerInteractEntityEvent var1) {
      if (openingHitbox(var1.getRightClicked())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void hitboxClickAt(PlayerInteractAtEntityEvent var1) {
      if (openingHitbox(var1.getRightClicked())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void hitboxAttack(PrePlayerAttackEntityEvent var1) {
      if (openingHitbox(var1.getAttacked())) {
         var1.setCancelled(true);
      }
   }

   static ItemStack crateItem(Player var0, String var1, String var2, List<String> var3) throws Exception {
      currentViewer = var0;
      return model("vote/" + var1.toLowerCase(Locale.ROOT) + "_crate", var2, var3, "CHEST");
   }

   static String color(String var0) {
      for (int var1 = 0; var1 < TYPES.length; var1++) {
         if (TYPES[var1].equalsIgnoreCase(var0)) {
            return COLORS[var1];
         }
      }

      return "&d";
   }

   static int keys(Player var0, Object var1) throws Exception {
      return CrateEngine556.keys(var0, var1);
   }

   static List<Object> rewards(Player var0, Object var1) throws Exception {
      ArrayList var2 = new ArrayList();

      for (Object var4 : (List)Vote552.call(var1, "getAvailableRewards")) {
         if (!Boolean.TRUE.equals(Vote552.call(var4, "isRestricted", var0))) {
            double var5 = ((Number)Vote552.call(var4, "getPercentage")).doubleValue();
            if (var5 > 0.0 && Double.isFinite(var5) && ((Number)Vote552.call(var4, "getRequiredKeys")).intValue() <= 1) {
               int var7 = ((Number)Vote552.call(var4, "getWinLimits")).intValue();
               if (var7 < 0 || data.wins(var0.getUniqueId(), rewardId(var4)) < var7) {
                  var2.add(var4);
               }
            }
         }
      }

      return var2;
   }

   static Crates555.Menu create(Player var0, int var1, String var2) throws Exception {
      return create(var0, var1, text(var2));
   }

   static Crates555.Menu create(Player var0, int var1, Component var2) throws Exception {
      Inventory[] var3 = new Inventory[]{null};
      InventoryHolder var4 = () -> var3[0];
      var3[0] = Bukkit.createInventory(var4, var1 * 9, var2);
      return new Crates555.Menu(var3[0], new HashMap<>());
   }

   static void set(Crates555.Menu var0, int var1, ItemStack var2, Crates555.Choice var3) {
      var0.inv.setItem(var1, var2);
      if (var3 != null) {
         var0.actions.put(var1, var3);
      }
   }

   static boolean owns(Crates555.Menu var0, Inventory var1) {
      return var0.inv == var1 || var0.inv.getHolder() == var1.getHolder();
   }

   static void show(Player var0, Crates555.Menu var1) {
      var0.openInventory(var1.inv);
      menus.put(var0.getUniqueId(), var1);
   }

   public static void main(Player var0) throws Exception {
      if (animations.containsKey(var0.getUniqueId())) {
         no(var0);
      } else {
         Crates555.Menu var1 = create(var0, 4, MenuSkin557.main(var0));
         currentViewer = var0;

         for (int var2 = 0; var2 < TYPES.length; var2++) {
            String var3 = TYPES[var2];
            Object var4 = type(var3);
            int var5 = var4 == null ? 0 : keys(var0, var4);
            String var6 = var4 == null ? color(var3) + var3 + " Crate" : Vote552.call(var4, "getDisplayName").toString();
            List var7 = CratePreview567.overviewLore(var3, var5);
            if (var4 == null) {
               var7.add("&cDiese Crate ist noch nicht verfügbar.");
            } else if (((CrateEngine556.Type)var4).rewards.isEmpty()) {
               var7.add("&cGewinne sind noch nicht eingerichtet.");
            }

            ItemStack var8 = crateItem(var0, var3, var6, var7);
            ItemMeta var9 = var8.getItemMeta();
            var9.displayName(CratePreview567.crateTitle(var3).decoration(TextDecoration.ITALIC, false));
            var8.setItemMeta(var9);
            set(var1, SLOTS[var2], var8, var2x -> {
               if (var2x) {
                  previewSound(var0);
                  preview(var0, var3, 0);
               } else {
                  open(var0, var3);
               }
            });
         }

         boolean var10 = data.fast(var0.getUniqueId());
         currentViewer = var0;
         set(
            var1,
            27,
            model(
               "gui/filter",
               "&7Crate Öffnung",
               List.of(
                  "&8► &fStelle ein, ob Crateöffnungen",
                  "  &5episch &foder &eschnell &fablaufen sollen.",
                  "",
                  "&8• &7Mögliche Einstellungen:",
                  (var10 ? "  &8• &7" : "  &7► &5") + "Episch",
                  (var10 ? "  &7► &e" : "  &8• &7") + "Schnell"
               ),
               "ANVIL"
            ),
            var1x -> {
               data.fast(var0.getUniqueId(), !data.fast(var0.getUniqueId()));
               click(var0);
               main(var0);
            }
         );
         set(
            var1,
            31,
            model("gui/plus_button", "&aCrates kaufen", List.of("&8► &fKlicke hier, um den", "  &bOnline-Shop &fzu öffnen."), "EMERALD"),
            var1x -> CrateLinks558.shop(var0)
         );
         set(
            var1,
            35,
            model("gui/help", "&bWie funktionieren Crates?", List.of("&8► &fKlicke hier, um mehr", "  &füber &eCrates &fzu erfahren."), "BOOK"),
            var1x -> CrateLinks558.wiki(var0)
         );
         show(var0, var1);
      }
   }

   static ItemStack rewardItem(Object var0) throws Exception {
      return ((ItemStack)Vote552.call(Vote552.call(var0, "getDisplayItem"), "build")).clone();
   }

   static String rewardId(Object var0) throws Exception {
      return Vote552.call(var0, "getIdentifier").toString();
   }

   static String rewardName(Object var0) throws Exception {
      return GermanItems563.name(rewardItem(var0));
   }

   static boolean hasWishlist(String var0) {
      return var0.equalsIgnoreCase("Plot") || var0.equalsIgnoreCase("Prestige");
   }

   static int threshold(String var0) {
      return Math.max(1, settings.getInt("crates." + var0 + ".wishlist-after", 5));
   }

   public static void preview(Player var0, String var1, int var2) throws Exception {
      Object var3 = type(var1);
      if (var3 == null) {
         no(var0);
      } else {
         List var4 = rewards(var0, var3);
         int var5 = Math.max(Set.of("Plot", "Prestige").contains(var1) ? 1 : 2, (var4.size() + 35) / 36);
         int var6 = Math.max(0, Math.min(var2, var5 - 1));
         boolean var7 = hasWishlist(var1);
         Crates555.Menu var8 = create(var0, var7 ? 6 : 5, MenuSkin557.preview(var0, var1, var6, var7, data.progress(var0.getUniqueId(), var1), threshold(var1)));
         List var9 = var7 ? data.wishes(var0.getUniqueId(), var1) : List.of();

         for (int var10 = var6 * 36; var10 < Math.min(var4.size(), (var6 + 1) * 36); var10++) {
            Object var11 = var4.get(var10);
            String var12 = rewardId(var11);
            ItemStack var13 = CratePreview567.item(var0, (CrateEngine556.Reward)var11);
            List var14 = var13.getItemMeta().lore();
            ItemMeta var15 = var13.getItemMeta();
            ArrayList var16 = new ArrayList(var14 == null ? List.of() : var14);
            if (var7) {
               var16.add(Component.empty());
               var16.add(text(var9.contains(var12) ? "&a✓ Auf deiner Wunschliste" : "&eKlicke, um diesen Gewinn auszuwählen."));
            }

            var15.lore(var16);
            if (var9.contains(var12)) {
               var15.setEnchantmentGlintOverride(true);
            }

            var13.setItemMeta(var15);
            set(var8, var10 - var6 * 36, var13, !var7 ? null : var4x -> {
               try {
                  data.toggle(var0.getUniqueId(), var1, var12);
                  click(var0);
               } catch (IllegalArgumentException var6x) {
                  message(var0, "&c" + var6x.getMessage());
                  no(var0);
               }

               preview(var0, var1, var6);
            });
         }

         currentViewer = var0;
         set(var8, 36, model("gui/back_arrow", "&cZurück zur Übersicht", List.of(), "ARROW"), var1x -> {
            click(var0);
            main(var0);
         });
         set(var8, 39, pageArrow(false, var6 > 0), var6 > 0 ? var3x -> {
            click(var0);
            preview(var0, var1, var6 - 1);
         } : var1x -> no(var0));
         set(var8, 41, pageArrow(true, var6 + 1 < var5), var6 + 1 < var5 ? var3x -> {
            click(var0);
            preview(var0, var1, var6 + 1);
         } : var1x -> no(var0));
         set(var8, 40, model("gui/transparent_slot", "&eSeite " + (var6 + 1) + " &8/ &7" + var5, List.of(), "PAPER"), null);
         if (var7) {
            for (int var17 = 0; var17 < 3; var17++) {
               int var19 = 48 + var17;
               if (var17 < var9.size()) {
                  String var21 = (String)var9.get(var17);
                  Object var22 = var4.stream().filter(var1x -> {
                     try {
                        return rewardId(var1x).equals(var21);
                     } catch (Exception var3x) {
                        return false;
                     }
                  }).findFirst().orElse(null);
                  ItemStack var23 = var22 == null
                     ? item("BARRIER", "&cGewinn derzeit nicht verfügbar", List.of("&7Klicke, um ihn zu entfernen."))
                     : CratePreview567.item(var0, (CrateEngine556.Reward)var22);
                  if (var22 != null) {
                     ItemMeta var24 = var23.getItemMeta();
                     ArrayList var25 = new ArrayList(var24.lore() == null ? List.of() : var24.lore());
                     var25.add(Component.empty());
                     var25.add(text("&aDein Wunschgewinn"));
                     var25.add(text("&7Klicke, um ihn zu entfernen."));
                     var24.lore(var25);
                     var23.setItemMeta(var24);
                  }

                  set(var8, var19, var23, var4x -> {
                     data.toggle(var0.getUniqueId(), var1, var21);
                     preview(var0, var1, var6);
                  });
               } else {
                  set(var8, var19, item("BARRIER", "&7Freier Wunschlisten-Platz", List.of("&7Wähle oben einen Gewinn aus.")), null);
               }
            }

            int var18 = data.progress(var0.getUniqueId(), var1);
            int var20 = threshold(var1);
            currentViewer = var0;
            set(
               var8,
               51,
               model(
                  "gui/help",
                  "&bWas genau ist die Wunschliste?",
                  List.of(
                     "&8► &fÖffnest du insgesamt &a" + var20 + " " + var1 + " Crates&f,",
                     "  &ferhältst du in der nächsten",
                     "  " + color(var1) + var1 + " Crate &fsicher einen",
                     "  &fGewinn aus deiner &aWunschliste&f.",
                     "",
                     "&7Der Fortschritt wird zurückgesetzt,",
                     "&7sobald du einen Wunschgewinn erhältst.",
                     "",
                     "&8► &fFortschritt: &a" + Math.min(var18, var20) + "&8/&a" + var20
                  ),
                  "BOOK"
               ),
               null
            );
         }

         show(var0, var8);
      }
   }

   static Object choose(List<Object> var0, List<String> var1, int var2, int var3, Random var4) throws Exception {
      List var5 = new ArrayList();
      if (var2 >= var3) {
         for (Object var7 : var0) {
            if (var1.contains(rewardId(var7))) {
               var5.add(var7);
            }
         }
      }

      if (var5.isEmpty()) {
         var5 = var0;
      }

      if (var5.isEmpty()) {
         throw new IllegalStateException("Diese Crate hat gerade keine verfügbaren Gewinne.");
      }

      double var12 = 0.0;

      for (Object var9 : var5) {
         var12 += ((Number)Vote552.call(var9, "getPercentage")).doubleValue();
      }

      double var13 = var4.nextDouble() * var12;

      for (Object var11 : var5) {
         var13 -= ((Number)Vote552.call(var11, "getPercentage")).doubleValue();
         if (var13 < 0.0) {
            return var11;
         }
      }

      return var5.get(var5.size() - 1);
   }

   static boolean room(Player var0, List<ItemStack> var1) {
      ItemStack[] var2 = Arrays.stream(var0.getInventory().getStorageContents()).map(var0x -> var0x == null ? null : var0x.clone()).toArray(ItemStack[]::new);

      for (ItemStack var4 : var1) {
         int var5 = var4.getAmount();

         for (ItemStack var9 : var2) {
            if (var9 != null && var9.isSimilar(var4)) {
               int var10 = Math.min(var5, Math.max(0, var9.getMaxStackSize() - var9.getAmount()));
               var9.setAmount(var9.getAmount() + var10);
               var5 -= var10;
            }
         }

         for (int var11 = 0; var11 < var2.length && var5 > 0; var11++) {
            if (var2[var11] == null || var2[var11].getType().isAir()) {
               var2[var11] = var4.clone();
               int var12 = Math.min(var5, var4.getMaxStackSize());
               var2[var11].setAmount(var12);
               var5 -= var12;
            }
         }

         if (var5 > 0) {
            return false;
         }
      }

      return true;
   }

   static void missingKey(Player var0, String var1) throws Exception {
      Component var2 = text("\n&cDu besitzt keinen Schlüssel für die ")
         .append(CratePreview567.crateTitle(var1))
         .append(text("&c!\n &8[&bⓘ&8] &7&oSchlüssel für diese Crate sind erhältlich durch:"));

      for (String var4 : CratePreview567.overviewLore(var1, 0)) {
         if (var4.contains("shop")) {
            var2 = var2.append(Component.newline()).append(text(var4));
         }
      }

      var0.sendMessage(var2.append(Component.newline()));
   }

   public static void open(Player var0, String var1) throws Exception {
      UUID var2 = var0.getUniqueId();
      if (!animations.containsKey(var2)) {
         recover(var0);
      }

      if (!animations.containsKey(var2) && opening.add(var2)) {
         UUID var3 = null;

         try {
            if (data.outstanding(var2)) {
               message(var0, "&eDein letzter Crate-Gewinn ist noch nicht vollständig ausgegeben.");
               no(var0);
               return;
            }

            CrateEngine556.Type var4 = CrateEngine556.type(var1);
            if (var4 == null || !var4.enabled) {
               no(var0);
               return;
            }

            if (var4.isPermissionRequired() && !var0.hasPermission(var4.permission)) {
               message(var0, "&cDu kannst diese Crate nicht öffnen.");
               no(var0);
               return;
            }

            if (keys(var0, var4) >= 1) {
               if (data.cooldown(var2, var4.id) > System.currentTimeMillis()) {
                  message(var0, "&cDiese Crate hat noch eine Abklingzeit.");
                  no(var0);
                  return;
               }

               List var5 = rewards(var0, var4);
               List var6 = hasWishlist(var4.id) ? data.wishes(var2, var4.id) : List.of();
               Object var7 = choose(
                  var5,
                  var6,
                  hasWishlist(var4.id) ? data.progress(var2, var4.id) : 0,
                  hasWishlist(var4.id) ? threshold(var4.id) : Integer.MAX_VALUE,
                  ThreadLocalRandom.current()
               );
               if (!CrateEngine556.canAward(var7)) {
                  message(var0, "&cDieser Gewinn ist gerade nicht verfügbar. Dein Schlüssel bleibt erhalten.");
                  no(var0);
                  return;
               }

               if (!room(var0, CrateEngine556.winItems(var7))) {
                  message(var0, "&cDu hast nicht genügend Platz in deinem Inventar.");
                  no(var0);
                  return;
               }

               CrateEngine556.ensureKey(var0, var4);
               var3 = data.reserveKey(var2, var4.id, rewardId(var7), var6.contains(rewardId(var7)));
               if (var3 == null) {
                  no(var0);
                  return;
               }

               var0.closeInventory();
               Crates555.Animation var8 = new Crates555.Animation(var0, var4.id, var7, var5, data.fast(var2), var3, var6.contains(rewardId(var7)));
               animations.put(var2, var8);

               try {
                  var8.start();
               } catch (Exception var14) {
                  plugin.getLogger().log(Level.WARNING, "Crate-Animation konnte nicht gestartet werden; Gewinn bleibt zur späteren Ausgabe gespeichert", var14);
                  var8.finish(true);
               }

               return;
            }

            if (CrateSites558.targets.containsKey(var2)) {
               missingKey(var0, var1);
            }

            no(var0);
         } catch (Exception var15) {
            if (var3 != null) {
               plugin.getLogger().log(Level.SEVERE, "Crate-Ausgabe prüfen: " + var3 + " für " + var0.getName(), var15);
               message(var0, "&cBitte melde dich beim Team. Deine Crate-Ausgabe muss geprüft werden.");
               no(var0);
               return;
            }

            throw var15;
         } finally {
            opening.remove(var2);
         }
      } else {
         no(var0);
      }
   }

   static boolean deliver(Player var0, UUID var1, String var2, Object var3, boolean var4) throws Exception {
      if (!var0.isOnline()) {
         return false;
      }

      if (!room(var0, CrateEngine556.winItems(var3)) || !CrateEngine556.canAward(var3)) {
         data.waitForSpace(var1);
         return false;
      }

      if (!data.claim(var1)) {
         return false;
      }

      try {
         CrateEngine556.award(var0, var3);
         data.complete(var1, var0.getUniqueId(), var2, var4);
         CrateEngine556.Type var5 = CrateEngine556.type(var2);
         if (var5 != null && var5.cooldown > 0) {
            data.cooldown(var0.getUniqueId(), var2, System.currentTimeMillis() + var5.cooldown * 1000L);
         }

         return true;
      } catch (Exception var6) {
         plugin.getLogger().log(Level.SEVERE, "Crate-Ausgabe prüfen: " + var1 + " für " + var0.getName(), var6);
         message(var0, "&cBitte melde dich beim Team. Deine Crate-Ausgabe muss geprüft werden.");
         return false;
      }
   }

   static void recover(Player var0) {
      if (!animations.containsKey(var0.getUniqueId()) && !opening.contains(var0.getUniqueId())) {
         try {
            for (CrateStore555.Pending var2 : data.waiting(var0.getUniqueId())) {
               CrateEngine556.Type var3 = CrateEngine556.type(var2.crate());
               if (var3 != null) {
                  Object var4 = BeginnerCatalog577.find(var3, var2.reward());
                  if (var4 == null) {
                     var4 = ExpertCatalog580.historical(var3, var2.reward());
                  }

                  if (var4 == null) {
                     var4 = LuxuryCatalog582.historical(var3, var2.reward());
                  }

                  if (var4 != null && deliver(var0, var2.id(), var2.crate(), var4, var2.wished())) {
                     message(var0, "&8► &aDein ausstehender Crate-Gewinn wurde ausgegeben.");
                     break;
                  }
               }
            }
         } catch (Exception var5) {
            plugin.getLogger().log(Level.WARNING, "Ausstehender Crate-Gewinn", var5);
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void clicked(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player var2) {
         Crates555.Menu var6 = menus.get(var2.getUniqueId());
         if (var6 != null && owns(var6, var1.getView().getTopInventory())) {
            var1.setCancelled(true);
            int var4 = var1.getRawSlot();
            Crates555.Choice var5 = var6.actions.get(var4);
            if (var5 != null) {
               Bukkit.getScheduler().runTask(plugin, () -> {
                  if (var2.isOnline() && owns(var6, var2.getOpenInventory().getTopInventory())) {
                     try {
                        var5.run(var1.isRightClick());
                     } catch (Exception var5x) {
                        error(var2, var5x);
                     }
                  }
               });
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void dragged(InventoryDragEvent var1) {
      Crates555.Menu var2 = menus.get(var1.getWhoClicked().getUniqueId());
      if (var2 != null && owns(var2, var1.getView().getTopInventory())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void closed(InventoryCloseEvent var1) {
      Crates555.Menu var2 = menus.get(var1.getPlayer().getUniqueId());
      if (var2 != null && owns(var2, var1.getInventory())) {
         menus.remove(var1.getPlayer().getUniqueId());
      }
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      Crates555.Animation var2 = animations.get(var1.getPlayer().getUniqueId());
      if (var2 != null) {
         var2.finish(false);
      }

      menus.remove(var1.getPlayer().getUniqueId());
      opening.remove(var1.getPlayer().getUniqueId());
      pickupNotices.remove(var1.getPlayer().getUniqueId());
   }

   @EventHandler(priority = EventPriority.LOWEST)
   public void command(PlayerCommandPreprocessEvent var1) {
      String[] var2 = var1.getMessage().substring(1).trim().split("\\s+");
      String var3 = var2[0].toLowerCase(Locale.ROOT);
      var3 = var3.substring(var3.lastIndexOf(58) + 1);
      if (Set.of("crate", "crates").contains(var3)) {
         var1.setCancelled(true);

         try {
            if (var2.length == 3 && var2[1].equalsIgnoreCase("congratulate")) {
               CrateAnnounce556.congratulate(var1.getPlayer(), var2[2]);
               return;
            }

            if (var2.length == 1) {
               main(var1.getPlayer());
            } else if (var2.length == 3 && var2[1].equalsIgnoreCase("preview")) {
               String var4 = Arrays.stream(TYPES).filter(var1x -> var1x.equalsIgnoreCase(var2[2])).findFirst().orElse(null);
               if (var4 != null) {
                  previewSound(var1.getPlayer());
                  preview(var1.getPlayer(), var4, 0);
               } else {
                  message(var1.getPlayer(), "&cDiese Crate existiert nicht.");
               }
            } else {
               message(var1.getPlayer(), "&cBenutze: /crate");
            }
         } catch (Exception var5) {
            error(var1.getPlayer(), var5);
         }
      }
   }

   @EventHandler(priority = EventPriority.LOWEST)
   public void keyClick(PlayerInteractEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND
         && var1.getAction().isRightClick()
         && var1.getItem() != null
         && CrateEngine556.physicalType(var1.getItem()) != null) {
         var1.setCancelled(true);

         try {
            CrateEngine556.depositHand(var1.getPlayer(), var1.getPlayer().getInventory().getHeldItemSlot());
         } catch (Exception var3) {
            error(var1.getPlayer(), var3);
         }
      }
   }

   public static Set<String> hologramKeys(Set<String> var0) {
      LinkedHashSet var1 = new LinkedHashSet(var0);
      var1.removeIf(var0x -> var0x.equalsIgnoreCase("Top_Votes"));
      return var1;
   }

   public static void install(Object var0) {
      if (plugin == null) {
         try {
            plugin = (JavaPlugin)var0;
            Path var1 = plugin.getDataFolder().toPath().resolve("crate-system.yml");
            if (!Files.exists(var1)) {
               plugin.saveResource("crate-system.yml", false);
            }

            settings = YamlConfiguration.loadConfiguration(var1.toFile());
            settings.options()
               .setHeader(
                  List.of(
                     "TPoD-Core: Eigenständige Crates, Schlüssel, Gewinne und Wunschliste.",
                     "Kein zusätzliches Crate-Plugin erforderlich.",
                     "Gewinne: plugins/TPoD-Core/crates/<Name>.yml"
                  )
               );
            if (!settings.contains("links.wiki")) {
               settings.set("links.wiki", "");
            }

            if (!settings.contains("links.shop")) {
               settings.set("links.shop", "");
            }

            settings.save(var1.toFile());
            data = new CrateStore555(plugin.getDataFolder().toPath().resolve("crate-core.db"));
            CrateEngine556.install(plugin, data);
            CrateCommands556.install(plugin);
            MenuSkin557.install(plugin);
            CrateSites558.install();
            if (data.pending() > 0) {
               plugin.getLogger()
                  .warning("Ungeklärte Crate-Ausgaben in crate-core.db: " + data.pending() + ". Bitte prüfen; keine automatische doppelte Ausgabe.");
            }

            Bukkit.getPluginManager().registerEvents(new Crates555(), plugin);
            recovery = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
               for (Player var1x : Bukkit.getOnlinePlayers()) {
                  recover(var1x);
               }

               FurnitureBoard570.refresh();
            }, 40L, 40L);
            plugin.getCommand("crate").setExecutor((var0x, var1x, var2x, var3x) -> {
               if (var0x instanceof Player var4) {
                  try {
                     main(var4);
                  } catch (Exception var6) {
                     error(var4, var6);
                  }
               }

               return true;
            });
            plugin.getCommand("crate").setTabCompleter((var0x, var1x, var2x, var3x) -> List.of());
            FileConfiguration var2 = plugin.getConfig();
            var2.set("rank-benefits.commands.crate.minimum-rank", "spieler");
            var2.set("rank-benefits.commands.crate.prepared-only", false);
            var2.set("rank-benefits.commands.crate.aliases", List.of("crates"));
            plugin.saveConfig();
         } catch (Exception var3) {
            if (plugin != null) {
               plugin.getLogger().log(Level.SEVERE, "Crate-System konnte nicht gestartet werden", var3);
            }
         }
      }
   }

   public static void close() {
      if (recovery != null) {
         recovery.cancel();
      }

      recovery = null;

      for (Crates555.Animation var1 : new ArrayList<>(animations.values())) {
         var1.finish(false);
      }

      for (UUID var5 : new ArrayList<>(menus.keySet())) {
         Player var2 = Bukkit.getPlayer(var5);
         if (var2 != null) {
            var2.closeInventory();
         }
      }

      menus.clear();
      opening.clear();
      pickupNotices.clear();

      try {
         if (data != null) {
            data.close();
         }
      } catch (Exception var3) {
      }

      data = null;
      CrateSites558.close();
      MenuSkin557.close();
      CrateEngine556.store = null;
      CrateEngine556.types.clear();
      CrateAnnounce556.clear();
      FurnitureBoard570.clear();
      plugin = null;
   }

   static final class Animation {
      final Player p;
      final UUID job;
      final boolean wished;
      boolean delivered;
      Vector lastPlayer;
      final String id;
      final Object win;
      final List<Object> rewards;
      final boolean fast;
      final List<Entity> entities = new ArrayList<>();
      final List<Object> shuffleBag = new ArrayList<>();
      final int[] switches = new int[]{6, 14, 24, 33, 41, 49, 57, 65, 84, 96, 108, 124, 142};
      final int[] knocks = new int[]{14, 23, 31, 39, 46, 52, 57, 61, 64, 67, 70};
      BukkitTask task;
      ItemDisplay base;
      ItemDisplay prize;
      ItemDisplay head;
      Interaction headHitbox;
      TextDisplay label;
      final Set<UUID> viewers = new HashSet<>();
      Location origin;
      Location siteOrigin;
      float yaw;
      float scale;
      float modelHeight;
      float headYaw = Float.NaN;
      Quaternionf headRotation;
      int tick;
      int bagIndex;
      boolean announced;
      boolean finished;
      String lastReward = "";

      Animation(Player var1, String var2, Object var3, List<Object> var4, boolean var5, UUID var6, boolean var7) {
         this.p = var1;
         this.id = var2;
         this.win = var3;
         this.rewards = var4;
         this.fast = var5 && !var2.equalsIgnoreCase("Prestige");
         this.job = var6;
         this.wished = var7;
      }

      void start() throws Exception {
         this.siteOrigin = CrateSites558.takeOrigin(this.p.getUniqueId());
         this.lastPlayer = this.p.getLocation().toVector();
         this.yaw = this.p.getYaw();
         Vector var1 = this.p.getLocation().getDirection().setY(0);
         if (var1.lengthSquared() < 0.01) {
            var1 = new Vector(0, 0, 1);
         }

         this.origin = this.p.getLocation().add(var1.normalize().multiply(3.2)).add(0.0, 0.5, 0.0);
         this.origin.setYaw(0.0F);
         this.origin.setPitch(0.0F);

         try (InputStream var2 = Crates555.class.getResourceAsStream("/crate558-models.json")) {
            JsonObject var3 = JsonParser.parseReader(new InputStreamReader(var2)).getAsJsonObject().getAsJsonObject(this.id.toLowerCase(Locale.ROOT));
            this.scale = 0.58F / var3.get("width").getAsFloat();
            this.modelHeight = var3.get("height").getAsFloat() * this.scale;
         }

         this.base = this.part(this.origin, CrateSites558.worldItem(this.id, "closed"), ItemDisplayTransform.NONE);
         this.prize = this.part(this.origin.clone().add(0.0, 0.85, 0.0), null, ItemDisplayTransform.FIXED);
         this.label = (TextDisplay)this.origin.getWorld().spawn(this.origin.clone().add(0.0, 1.4125, 0.0), TextDisplay.class, var1x -> {
            var1x.setPersistent(false);
            var1x.setInvulnerable(true);
            var1x.setVisibleByDefault(false);
            var1x.setBillboard(Billboard.CENTER);
            var1x.setShadowed(true);
            var1x.setDefaultBackground(true);
            UiPolish628.transparent(var1x);
            var1x.setLineWidth(1024);
            var1x.setInterpolationDuration(3);
            var1x.setTeleportDuration(3);
            var1x.setTransformation(this.transform(new Vector3f(), new Quaternionf(), 0.8F));
         });
         this.track(this.label);
         this.updateViewers();
         this.openingPose();
         this.sound("intro");
         this.task = Bukkit.getScheduler().runTaskTimer(Crates555.plugin, () -> {
            try {
               this.tick();
            } catch (Exception | LinkageError var2x) {
               Crates555.plugin.getLogger().log(Level.WARNING, "Crate-Animation", var2x);
               this.finish(false);
            }
         }, 1L, 1L);
      }

      Transformation transform(Vector3f var1, Quaternionf var2, float var3) {
         return new Transformation(var1, var2, new Vector3f(var3), new Quaternionf());
      }

      ItemDisplay part(Location var1, ItemStack var2, ItemDisplayTransform var3) {
         ItemDisplay var4 = (ItemDisplay)var1.getWorld().spawn(var1, ItemDisplay.class, var1x -> {
            var1x.setPersistent(false);
            var1x.setInvulnerable(true);
            var1x.setVisibleByDefault(false);
            var1x.setInterpolationDuration(3);
            var1x.setTeleportDuration(3);
            var1x.setItemDisplayTransform(var3);
         });
         if (var2 != null) {
            var4.setItemStack(var2);
         }

         this.track(var4);
         return var4;
      }

      void track(Entity var1) {
         this.entities.add(var1);

         for (UUID var3 : this.viewers) {
            Player var4 = Bukkit.getPlayer(var3);
            if (var4 != null) {
               var4.showEntity(Crates555.plugin, var1);
            }
         }
      }

      void updateViewers() {
         HashSet var1 = new HashSet();

         for (Player var3 : Bukkit.getOnlinePlayers()) {
            if (var3.getWorld() == this.origin.getWorld() && var3.canSee(this.p) && var3.getLocation().distanceSquared(this.origin) < 4096.0) {
               var1.add(var3.getUniqueId());
               if (!this.viewers.contains(var3.getUniqueId())) {
                  for (Entity var5 : this.entities) {
                     if (var5.isValid()) {
                        var3.showEntity(Crates555.plugin, var5);
                     }
                  }
               }
            }
         }

         for (UUID var8 : this.viewers) {
            if (!var1.contains(var8)) {
               Player var9 = Bukkit.getPlayer(var8);
               if (var9 != null) {
                  for (Entity var6 : this.entities) {
                     if (var6.isValid()) {
                        var9.hideEntity(Crates555.plugin, var6);
                     }
                  }
               }
            }
         }

         this.viewers.clear();
         this.viewers.addAll(var1);
      }

      static Crates555.Animation.Cue cue(String var0) {
         return switch (var0) {
            case "intro" -> new Crates555.Animation.Cue("block.chest.open", 0.5F, 0.9F);
            case "pop" -> new Crates555.Animation.Cue("entity.generic.explode", 0.18F, 1.3F);
            case "reveal" -> new Crates555.Animation.Cue("block.note_block.chime", 1.0F, 1.2F);
            case "finish" -> new Crates555.Animation.Cue("block.fire.extinguish", 0.65F, 0.75F);
            case "wobble" -> new Crates555.Animation.Cue("block.note_block.hat", 0.28F, 0.85F);
            default -> new Crates555.Animation.Cue("block.note_block.hat", 0.22F, 1.1F);
         };
      }

      void sound(String var1) {
         if (this.p.isOnline()) {
            Crates555.Animation.Cue var2 = cue(var1);
            boolean var3 = MenuSkin557.active(this.p) && Set.of("intro", "roll", "wobble", "pop", "shuffle", "reveal", "finish").contains(var1);
            if (var3) {
               this.p.playSound(this.p, "tpod:crate." + var1, SoundCategory.PLAYERS, 1.6F, 1.0F);
            } else if (!var1.equals("intro") && !var1.equals("roll")) {
               this.p.playSound(this.p, var2.key, SoundCategory.PLAYERS, Math.min(1.6F, var2.volume * 1.9F), var2.pitch);
            }
         }
      }

      void stopTrack(String var1) {
         if (this.p.isOnline()) {
            this.p.stopSound("tpod:crate." + var1, SoundCategory.PLAYERS);
         }
      }

      int introTicks() {
         return this.fast ? 36 : 72;
      }

      void openingPose() {
         int var1 = this.fast ? 12 : 16;
         float var2 = Math.min(1.0F, (float)this.tick / var1);
         float var3 = 1.0F - (float)Math.pow(1.0F - var2, 3.0);
         float var4 = this.fast
            ? Math.max(0, this.tick - var1) * ((float) (Math.PI * 4) / (this.introTicks() - var1))
            : this.tick * 0.26F + this.tick * this.tick * 0.0025F;
         float var5 = (float)Math.sin(var4) * 0.12F;
         float var6 = (float)Math.sin(var4 * 0.7F) * 0.04F;
         Quaternionf var7 = new Quaternionf().rotateY(-((float)Math.toRadians(this.yaw)) + var6).rotateZ(var5);
         Vector3f var8 = new Vector3f(0.0F, this.modelHeight * 0.5F, 0.0F);
         Vector3f var9 = new Vector3f(var8).sub(var7.transform(new Vector3f(var8))).add(0.0F, -0.7F + 0.9F * var3, 0.0F);
         this.base.setInterpolationDelay(0);
         this.base.setTransformation(this.transform(var9, var7, this.scale));
      }

      void pedestal() throws Exception {
         this.base.remove();
         ItemStack var1 = (ItemStack)Vote552.core(
            "Ui501",
            "head",
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzFhZDJmOGEzYTk0M2RiODg3NGI4NzJlMjdhZGZmMmVkNmQ0M2M0Y2RiMGU5MDMxODI5NWRlYzMzNjBhYjQ1OCJ9fX0="
         );
         this.head = this.part(this.origin.clone().add(0.0, 0.45, 0.0), var1, ItemDisplayTransform.NONE);
         this.poseHead();
         this.headHitbox = (Interaction)this.origin.getWorld().spawn(this.origin.clone().add(0.0, 0.1, 0.0), Interaction.class, var1x -> {
            var1x.setPersistent(false);
            var1x.setInvulnerable(true);
            var1x.setVisibleByDefault(false);
            var1x.setResponsive(true);
            var1x.setInteractionWidth(0.7F);
            var1x.setInteractionHeight(0.7F);
            var1x.getPersistentDataContainer().set(Crates555.OPENING_HITBOX, PersistentDataType.STRING, this.p.getUniqueId().toString());
         });
         this.track(this.headHitbox);
      }

      void poseHead() {
         if (this.head != null && this.head.isValid() && (Float.isNaN(this.headYaw) || !(Math.abs(this.yaw - this.headYaw) < 0.05F))) {
            Quaternionf var1 = new Quaternionf().rotateY(-((float)Math.toRadians(this.yaw + 180.0F)));
            if (this.headRotation != null
               && var1.x * this.headRotation.x + var1.y * this.headRotation.y + var1.z * this.headRotation.z + var1.w * this.headRotation.w < 0.0F) {
               var1.mul(-1.0F);
            }

            this.headYaw = this.yaw;
            this.headRotation = new Quaternionf(var1);
            this.head.setInterpolationDelay(0);
            this.head.setTransformation(this.transform(new Vector3f(), var1, 1.4F));
         }
      }

      Object nextReward() throws Exception {
         if (this.bagIndex >= this.shuffleBag.size()) {
            this.shuffleBag.clear();
            this.shuffleBag.addAll(this.rewards);
            Collections.shuffle(this.shuffleBag);
            this.bagIndex = 0;
            if (this.shuffleBag.size() > 1 && Crates555.rewardId(this.shuffleBag.get(0)).equals(this.lastReward)) {
               Collections.swap(this.shuffleBag, 0, 1);
            }
         }

         Object var1 = this.shuffleBag.get(this.bagIndex++);
         this.lastReward = Crates555.rewardId(var1);
         return var1;
      }

      void posePrize() {
         if (this.prize != null && this.prize.getItemStack().getType() != Material.AIR) {
            float var1 = this.prize.getItemStack().getType().isBlock() ? 0.8F : 0.55F;
            this.prize.setInterpolationDelay(0);
            this.prize
               .setTransformation(
                  this.transform(
                     new Vector3f(0.0F, (float)Math.sin(this.tick * 0.08) * 0.018F, 0.0F),
                     new Quaternionf().rotateY(-((float)Math.toRadians(this.yaw)) + (this.tick - this.introTicks()) * 0.055F),
                     var1
                  )
               );
         }
      }

      void follow() {
         Location var1 = this.p.getLocation();
         Vector var2 = var1.getDirection().setY(0);
         if (var2.lengthSquared() < 0.01) {
            var2 = new Vector(0, 0, 1);
         }

         Location var3 = var1.clone().add(var2.normalize().multiply(3.2)).add(0.0, 0.5, 0.0);
         Vector var4 = var3.toVector().subtract(this.origin.toVector());
         this.yaw = this.yaw + (((var1.getYaw() - this.yaw) % 360.0F + 540.0F) % 360.0F - 180.0F);
         this.lastPlayer = var1.toVector();
         this.origin.add(var4);
         if (var4.lengthSquared() > 1.0E-6) {
            for (Entity var6 : this.entities) {
               if (var6.isValid()) {
                  var6.teleport(var6.getLocation().add(var4));
               }
            }
         }

         this.poseHead();
      }

      void showReward(Object var1, boolean var2) throws Exception {
         CrateEngine556.Reward var3 = (CrateEngine556.Reward)var1;
         ItemStack var4 = !var3.items.isEmpty() || !(var3.coins > 0.0) && var3.keys.isEmpty() ? Crates555.rewardItem(var1) : CratePreview567.item(this.p, var3);
         this.prize.setItemStack(var4);
         this.label
            .text(
               (var2 ? CratePresentation568.heading((CrateEngine556.Reward)var1).append(Component.newline()) : Component.empty())
                  .append(CratePresentation568.name((CrateEngine556.Reward)var1))
            );
         this.posePrize();
      }

      void tick() throws Exception {
         if (!this.finished) {
            this.tick++;
            if (this.p.isOnline() && this.p.getWorld() == this.origin.getWorld() && !(this.p.getLocation().distanceSquared(this.origin) > 1600.0)) {
               this.follow();
               if (this.tick % 5 == 0) {
                  this.updateViewers();
               }

               int var1 = this.introTicks();
               int var2 = this.fast ? var1 : 228;
               int var3 = this.fast ? var1 + 40 : 310;
               int var4 = this.tick - var1;
               if (this.id.equalsIgnoreCase("Prestige") && this.tick == var1 - 8) {
                  this.origin.getWorld().strikeLightningEffect(this.origin).setSilent(true);
               }

               if (this.tick < var1) {
                  this.openingPose();
                  if (this.fast && (this.tick == 15 || this.tick == 27)
                     || !this.fast && !MenuSkin557.active(this.p) && Arrays.binarySearch(this.knocks, this.tick) >= 0) {
                     this.sound("wobble");
                  }

                  if (Crates555.introParticles(this.tick, var1)) {
                     this.origin
                        .getWorld()
                        .spawnParticle(
                           Particle.ENTITY_EFFECT, this.origin.clone().add(0.0, 0.8, 0.0), 3, 0.32, 0.3, 0.32, 0.0, Crates555.particleColor(this.id)
                        );
                  }

                  if (this.tick % 8 == 0 && this.tick > var1 / 2) {
                     this.origin.getWorld().spawnParticle(Particle.FIREWORK, this.origin.clone().add(0.0, 0.8, 0.0), 1, 0.4, 0.35, 0.4, 0.01);
                  }
               }

               if (this.tick == var1) {
                  this.stopTrack("intro");
                  this.origin.getWorld().spawnParticle(Particle.EXPLOSION, this.origin.clone().add(0.0, 0.5, 0.0), 1);
                  if (this.fast || !MenuSkin557.active(this.p)) {
                     this.sound("pop");
                  }

                  this.pedestal();
                  if (!this.fast) {
                     this.sound("roll");
                  }
               }

               if (!this.fast && this.tick > var1 && this.tick < var2 && Arrays.binarySearch(this.switches, var4) >= 0) {
                  this.showReward(this.nextReward(), false);
                  if (!MenuSkin557.active(this.p)) {
                     this.sound("shuffle");
                  }
               }

               if (this.tick >= var1) {
                  this.posePrize();
               }

               if (this.tick == var2) {
                  this.stopTrack("roll");
                  this.showReward(this.win, true);
                  this.sound("reveal");
               }

               if (this.tick >= var3) {
                  this.origin.getWorld().spawnParticle(Particle.FLAME, this.origin, 8, 0.1, 0.25, 0.1, 0.005);
                  this.origin.getWorld().spawnParticle(Particle.SMOKE, this.origin, 14, 0.1, 0.25, 0.1, 0.005);
                  this.finish(true);
               }
            } else {
               this.finish(this.p.isOnline());
            }
         }
      }

      String rarityTitle(Object var1) {
         String var2 = ((CrateEngine556.Reward)var1).rarity;

         return switch (var2) {
            case "MYSTISCH" -> "&b&lMYSTISCHER GEWINN!";
            case "GOETTLICH" -> "&6&lGÖTTLICHER GEWINN!";
            case "LEGENDAER" -> "&6&lLEGENDÄRER GEWINN!";
            case "EPISCH" -> "&5&lEPISCHER GEWINN!";
            case "SELTEN" -> "&9&lSELTENER GEWINN!";
            default -> "&7&lGEWÖHNLICHER GEWINN!";
         };
      }

      void announce() {
         if (!this.announced) {
            this.announced = true;

            try {
               CrateAnnounce556.broadcast(this.p, (CrateEngine556.Reward)this.win);
            } catch (Exception var2) {
               Crates555.plugin.getLogger().log(Level.WARNING, "Crate-Gewinnmeldung", var2);
            }
         }
      }

      void finish(boolean var1) {
         if (!this.finished) {
            this.finished = true;
            this.stopTrack("intro");
            this.stopTrack("roll");
            if (var1 && !this.delivered) {
               try {
                  this.delivered = Crates555.deliver(this.p, this.job, this.id, this.win, this.wished);
               } catch (Exception var6) {
                  Crates555.plugin.getLogger().log(Level.SEVERE, "Crate-Ausgabe prüfen: " + this.job, var6);
               }
            }

            if (this.delivered) {
               this.sound("finish");
            }

            if (this.task != null) {
               this.task.cancel();
            }

            for (Entity var3 : this.entities) {
               var3.remove();
            }

            Crates555.animations.remove(this.p.getUniqueId());
            Crates555.pickupNotices.remove(this.p.getUniqueId());
            if (var1 && this.p.isOnline() && !this.delivered) {
               try {
                  if (Crates555.data.waiting(this.p.getUniqueId()).stream().anyMatch(var1x -> var1x.id().equals(this.job))) {
                     Crates555.message(this.p, "&eDein Crate-Gewinn wartet auf freien Inventarplatz und wird automatisch ausgegeben.");
                  }
               } catch (Exception var5) {
               }
            }

            if (var1 && this.delivered && this.p.isOnline()) {
               try {
                  String var7 = Crates555.rewardName(this.win);
                  this.p.showTitle(Title.title(Crates555.text("&bCrate Gewinn"), CratePresentation568.name((CrateEngine556.Reward)this.win)));
                  this.p.sendMessage(CrateAnnounce556.summary((CrateEngine556.Reward)this.win, this.id));
               } catch (Exception var4) {
                  Crates555.plugin.getLogger().warning(var4.toString());
               }
            }

            if (this.delivered) {
               this.announce();
            }
         }
      }

      record Cue(String key, float volume, float pitch) {
      }
   }

   interface Choice {
      void run(boolean var1) throws Exception;
   }

   record Menu(Inventory inv, Map<Integer, Crates555.Choice> actions) {
   }
}
