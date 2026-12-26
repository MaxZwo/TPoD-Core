package de.maxzwo.tpodcore;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.block.TileState;
import org.bukkit.entity.Item;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.profile.PlayerProfile;

public final class SpecialRewards576 implements Listener {
   static JavaPlugin plugin;
   static final NamespacedKey TYPE = new NamespacedKey("tpodcore", "special_reward");
   static final NamespacedKey CHARGES = new NamespacedKey("tpodcore", "repair_charges");
   static final NamespacedKey NONCE = new NamespacedKey("tpodcore", "reward_nonce");
   static final NamespacedKey PLACED = new NamespacedKey("tpodcore", "head_choice_item");
   static final String HEAD = "head_choice";
   static final String REPAIR = "repair_stone";
   static final String HOLO = "own_hologram";
   static final String HEAD_VALUE = "badc048a7ce78f7dad72a07da27d85c0916881e5522eeed1e3daf217a38c1a";
   static final String REPAIR_VALUE = "9b425aa3d94618a87dac9c94f377af6ca4984c07579674fad917f602b7bf235";
   static final Map<UUID, SpecialRewards576.RepairMenu> repairs = new HashMap<>();
   static final Map<UUID, UUID> fetching = new HashMap<>();
   static final Map<UUID, UUID> headRequests = new HashMap<>();
   static final Map<UUID, Long> warnings = new HashMap<>();
   static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder().character('&').hexColors().build();

   static Component text(String var0) {
      String[] var1 = new String[]{"g", "h", "i", "j", "p", "q", "s"};
      String[] var2 = new String[]{"0088FF", "85D344", "5A0CEC", "E8CE9B", "712E36", "FC5E1F", "6340A3"};

      for (int var3 = 0; var3 < var1.length; var3++) {
         var0 = var0.replaceAll("(?i)&" + var1[var3], "&#" + var2[var3]);
      }

      return CrateText570.plainCoin(
         LEGACY.deserialize("\u0000" + var0.replace('§', '&'))
            .replaceText((TextReplacementConfig)TextReplacementConfig.builder().matchLiteral("\u0000").replacement("").build())
            .decoration(TextDecoration.ITALIC, false)
      );
   }

   static void msg(Player var0, String var1) {
      var0.sendMessage(text(var1));
   }

   static void no(Player var0) {
      var0.playSound(var0.getLocation(), "entity.villager.no", 1.0F, 1.0F);
   }

   static void title(Player var0, String var1, String var2) {
      var0.showTitle(Title.title(text(var1), text(var2)));
   }

   static void headSound(Player var0) {
      var0.playSound(var0.getLocation(), "minecraft:block.stone.break", 1.0F, 1.0F);
   }

   static void later(SpecialRewards576.Task var0) {
      if (plugin != null && plugin.isEnabled()) {
         Bukkit.getScheduler().runTask(plugin, () -> {
            try {
               var0.run();
            } catch (Exception var2) {
               plugin.getLogger().log(Level.WARNING, "Spezialitem-Aktion fehlgeschlagen", var2);
            }
         });
      }
   }

   public static String kind(ItemStack var0) {
      return var0 != null && var0.hasItemMeta()
         ? (String)var0.getItemMeta().getPersistentDataContainer().getOrDefault(TYPE, PersistentDataType.STRING, "")
         : "";
   }

   static String nonce(ItemStack var0) {
      return var0 != null && var0.hasItemMeta()
         ? (String)var0.getItemMeta().getPersistentDataContainer().getOrDefault(NONCE, PersistentDataType.STRING, "")
         : "";
   }

   static int charges(ItemStack var0) {
      return var0 != null && var0.hasItemMeta()
         ? (Integer)var0.getItemMeta().getPersistentDataContainer().getOrDefault(CHARGES, PersistentDataType.INTEGER, 0)
         : 0;
   }

   static ItemStack decorate(ItemStack var0, String var1, List<String> var2) {
      ItemMeta var3 = var0.getItemMeta();
      var3.displayName(text(var1));
      var3.lore(var2.stream().map(SpecialRewards576::text).toList());
      var0.setItemMeta(var3);
      return var0;
   }

   static ItemStack item(Material var0, String var1, List<String> var2) {
      return decorate(new ItemStack(var0), var1, var2);
   }

   public static ItemStack create(String var0) throws Exception {
      return create(var0, 3);
   }

   static ItemStack create(String var0, int var1) throws Exception {
      ItemStack var2 = switch (var0) {
         case "head_choice" -> (ItemStack)Ui501.head("badc048a7ce78f7dad72a07da27d85c0916881e5522eeed1e3daf217a38c1a");
         case "repair_stone" -> (ItemStack)Ui501.head("9b425aa3d94618a87dac9c94f377af6ca4984c07579674fad917f602b7bf235");
         case "own_hologram" -> new ItemStack(Material.ARMOR_STAND);
         default -> throw new IllegalArgumentException("Unbekanntes Spezialitem: " + var0);
      };
      if (var0.equals("head_choice")) {
         decorate(var2, "&f&kG &r&d&lSpielerkopf auswählen &f&kG", List.of("&8► &fMit diesem Item kannst du einen", "  &ebeliebigen Kopf &fauswählen."));
      }

      if (var0.equals("repair_stone")) {
         decorate(
            var2,
            "&6&lReparaturstein &8‹&e" + var1 + "/3&8›",
            List.of(
               "&8► &fUm den &6Reparaturstein &fzu verwenden,",
               "  &fklicke mit &7&o*Rechtsklick* &fin die Luft.",
               "",
               "&8• &fDieses Item erlaubt dir, &e3 beliebige",
               "  &cbeschädigte &fItems deiner Wahl",
               "  &fvollständig zu &freparieren."
            )
         );
      }

      if (var0.equals("own_hologram")) {
         decorate(
            var2,
            "&f&kG &r&e&lEigenes Hologramm &f&kG",
            List.of("&8► &fMit diesem Item kannst du ein", "  &eeigenes Hologramm &fauf deinem", "  &2Grundstück &fplatzieren.")
         );
      }

      ItemMeta var5 = var2.getItemMeta();
      var5.getPersistentDataContainer().set(TYPE, PersistentDataType.STRING, var0);
      if (var0.equals("repair_stone")) {
         var5.setMaxStackSize(64);
         var5.getPersistentDataContainer().set(CHARGES, PersistentDataType.INTEGER, var1);
         var5.getPersistentDataContainer().remove(NONCE);
      }

      if (var0.equals("head_choice")) {
         var5.setMaxStackSize(64);
      }

      if (var0.equals("own_hologram")) {
         var5.setMaxStackSize(64);
         var5.setEnchantmentGlintOverride(true);
      }

      var2.setItemMeta(var5);
      return var2;
   }

   static ItemStack withCharges(ItemStack var0, int var1) throws Exception {
      ItemStack var2 = create("repair_stone", var1);
      ItemMeta var3 = var2.getItemMeta();
      var3.getPersistentDataContainer().remove(NONCE);
      var2.setItemMeta(var3);
      return var2;
   }

   public static ItemStack shopItem(String var0, int var1) throws Exception {
      ItemStack var2 = create(var0);

      return switch (var0) {
         case "head_choice" -> decorate(
            var2,
            "&dSpielerkopf auswählen",
            List.of("&8► &fEin Item, mit dem man einen &dbeliebigen", "  &dSpielerkopf &fauswählen kann.", "", "&8► &fPreis: &b" + var1 + " Votecoins")
         );
         case "repair_stone" -> decorate(
            var2,
            "&6Reparaturstein",
            List.of(
               "&8► &fDieses Item erlaubt dir, &e3 beliebige",
               "  &cbeschädigte &fItems deiner Wahl",
               "  &fvollständig zu &freparieren.",
               "",
               "&8► &fPreis: &b" + var1 + " Votecoins"
            )
         );
         case "own_hologram" -> decorate(
            var2,
            "&eEigenes Hologramm",
            List.of(
               "&8► &fEin Item, mit dem man ein &eeigenes",
               "  &eHologramm &fauf sein &2Grundstück",
               "  &fplatzieren kann.",
               "",
               "&8► &fPreis: &b" + var1 + " Votecoins"
            )
         );
         default -> var2;
      };
   }

   public static boolean room(Player var0, String var1) throws Exception {
      ItemStack var2 = create(var1);

      for (ItemStack var6 : var0.getInventory().getStorageContents()) {
         if (var6 == null || var6.getType().isAir() || var6.isSimilar(var2) && var6.getAmount() < var6.getMaxStackSize()) {
            return true;
         }
      }

      return false;
   }

   public static boolean give(Player var0, String var1) throws Exception {
      return !room(var0, var1) ? false : var0.getInventory().addItem(new ItemStack[]{create(var1)}).isEmpty();
   }

   public static boolean plotWorld(World var0) {
      return var0 != null
         && (
            var0.getName().equalsIgnoreCase("CBBIG")
               || var0.getName().equalsIgnoreCase("CBSMALL")
               || var0.getKey().getKey().equalsIgnoreCase("cbbig")
               || var0.getKey().getKey().equalsIgnoreCase("cbsmall")
         );
   }

   static boolean farmWorld(World var0) {
      return var0 != null && var0.getName().toLowerCase(Locale.ROOT).startsWith("farmwelt");
   }

   static void utilityWarning(Player var0) {
      if (farmWorld(var0.getWorld())) {
         long var1 = System.currentTimeMillis();
         if (var1 - warnings.getOrDefault(var0.getUniqueId(), 0L) >= 300L) {
            warnings.put(var0.getUniqueId(), var1);
            var0.sendActionBar(text("&cDieses Item ist nur in der Plotwelt benutzbar!"));
            no(var0);
         }
      }
   }

   public static boolean allowUtility(PlayerInteractEvent var0) {
      if (var0.getAction() == Action.RIGHT_CLICK_BLOCK && !plotWorld(var0.getPlayer().getWorld()) && !Features607.admin(var0.getPlayer())) {
         String var1 = var0.getPlayer().getInventory().getItemInMainHand().getItemMeta() == null
            ? ""
            : (String)var0.getPlayer()
               .getInventory()
               .getItemInMainHand()
               .getItemMeta()
               .getPersistentDataContainer()
               .getOrDefault(new NamespacedKey("specialitems", "utility_type"), PersistentDataType.STRING, "");
         if (!Set.of("barrier", "light", "frame").contains(var1)) {
            return true;
         }

         var0.setCancelled(true);
         utilityWarning(var0.getPlayer());
         return false;
      } else {
         return true;
      }
   }

   public static boolean allowUtility(PlayerInteractEntityEvent var0) {
      if (!Features607.admin(var0.getPlayer()) && !plotWorld(var0.getPlayer().getWorld()) && var0.getRightClicked() instanceof ItemFrame) {
         ItemStack var1 = var0.getPlayer().getInventory().getItemInMainHand();
         String var2 = var1.hasItemMeta()
            ? (String)var1.getItemMeta()
               .getPersistentDataContainer()
               .getOrDefault(new NamespacedKey("specialitems", "utility_type"), PersistentDataType.STRING, "")
            : "";
         if (!var2.equals("frame")) {
            return true;
         }

         var0.setCancelled(true);
         utilityWarning(var0.getPlayer());
         return false;
      } else {
         return true;
      }
   }

   static boolean same(Player var0, ItemStack var1) {
      ItemStack var2 = var0.getInventory().getItemInMainHand();
      return var2 != null && var2.getAmount() > 0 && var2.isSimilar(var1);
   }

   static void consume(Player var0) {
      ItemStack var1 = var0.getInventory().getItemInMainHand();
      if (var1.getAmount() == 1) {
         var0.getInventory().setItemInMainHand(null);
      } else {
         var1 = var1.clone();
         var1.setAmount(var1.getAmount() - 1);
         var0.getInventory().setItemInMainHand(var1);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void use(PlayerInteractEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND) {
         String var2 = kind(var1.getItem());
         if (!var2.isEmpty() && var1.getAction().isRightClick()) {
            Player var3 = var1.getPlayer();

            try {
               if (var2.equals("head_choice") && var1.getAction() == Action.RIGHT_CLICK_AIR) {
                  var1.setCancelled(true);
                  headDialog(var3, var1.getItem().clone(), "");
               } else if (var2.equals("repair_stone")) {
                  var1.setCancelled(true);
                  if (var1.getAction() == Action.RIGHT_CLICK_AIR) {
                     openRepair(var3);
                  }
               } else if (var2.equals("own_hologram")) {
                  var1.setCancelled(true);
                  if (!plotWorld(var3.getWorld())) {
                     if (farmWorld(var3.getWorld())) {
                        msg(var3, "&cDu kannst eigene Hologramme nur in den Grundstückswelten setzen!");
                        no(var3);
                     }

                     return;
                  }

                  if (var1.getClickedBlock() != null && var1.getBlockFace() == BlockFace.UP) {
                     OwnHolograms576.placeDialog(var3, var1.getClickedBlock().getLocation().add(0.5, 2.15, 0.5), var1.getItem().clone());
                  }
               }
            } catch (Exception var5) {
               plugin.getLogger().log(Level.WARNING, "Spezialitem konnte nicht verwendet werden", var5);
               no(var3);
            }
         }
      }
   }

   static void headDialog(Player var0, ItemStack var1, String var2) throws Exception {
      if (same(var0, var1)) {
         UUID var3 = UUID.randomUUID();
         headRequests.put(var0.getUniqueId(), var3);
         RewardDialog576.open(var0, "&dSpielerkopf wählen", var2, 16, var3x -> {
            String var4 = var3x.trim();
            if (var4.isEmpty()) {
               headRequests.remove(var0.getUniqueId(), var3);
            } else if (same(var0, var1)) {
               if (!var4.matches("[A-Za-z0-9_]{3,16}")) {
                  invalidHead(var0);
               } else if (var3.equals(headRequests.get(var0.getUniqueId()))) {
                  fetching.put(var0.getUniqueId(), var3);
                  PlayerProfile var5 = Bukkit.createPlayerProfile(var4);
                  Player var6 = Bukkit.getPlayerExact(var4);
                  if (var6 != null) {
                     fetching.remove(var0.getUniqueId(), var3);
                     deliverHead(var0, var1, var6.getPlayerProfile());
                  } else {
                     var5.update().orTimeout(10L, TimeUnit.SECONDS).whenComplete((var4x, var5x) -> later(() -> {
                        if (fetching.remove(var0.getUniqueId(), var3) && var3.equals(headRequests.get(var0.getUniqueId()))) {
                           if (var0.isOnline() && same(var0, var1)) {
                              if (var5x != null) {
                                 msg(var0, "&cDer Spielerkopf konnte gerade nicht geladen werden. Bitte versuche es erneut.");
                                 no(var0);
                              } else if (var4x != null && var4x.getUniqueId() != null && var4x.getName() != null && var4x.getName().equalsIgnoreCase(var4)) {
                                 deliverHead(var0, var1, var4x);
                              } else {
                                 invalidHead(var0);
                              }
                           }
                        }
                     }));
                  }
               }
            }
         });
      }
   }

   static void invalidHead(Player var0) {
      msg(var0, "&cDer angegebene Spielername ist kein valider Minecraft-Java-Name!");
      no(var0);
   }

   static void deliverHead(Player var0, ItemStack var1, PlayerProfile var2) {
      if (same(var0, var1)) {
         ItemStack var3 = new ItemStack(Material.PLAYER_HEAD);
         SkullMeta var4 = (SkullMeta)var3.getItemMeta();
         var4.setOwnerProfile(var2);
         var4.displayName(text("&e" + var2.getName() + "'s Kopf"));
         var3.setItemMeta(var4);
         ItemStack var5 = var0.getInventory().getItemInMainHand();
         if (var5.getAmount() == 1) {
            var0.getInventory().setItemInMainHand(var3);
         } else {
            if (var0.getInventory().firstEmpty() < 0) {
               msg(var0, "&cDu hast nicht genügend Platz in deinem Inventar.");
               no(var0);
               return;
            }

            consume(var0);
            var0.getInventory().addItem(new ItemStack[]{var3});
         }

         headSound(var0);
         title(var0, "&a✔", "&7&oKopf erhalten: &e" + var2.getName());
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void blockPlace(BlockPlaceEvent var1) {
      String var2 = kind(var1.getItemInHand());
      if (!var2.equals("repair_stone") && !var2.equals("own_hologram")) {
         if (var2.equals("head_choice") && var1.getBlockPlaced().getState() instanceof TileState var3) {
            ItemStack var5 = var1.getItemInHand().clone();
            var5.setAmount(1);
            var3.getPersistentDataContainer().set(PLACED, PersistentDataType.BYTE_ARRAY, var5.serializeAsBytes());
            var3.update(true, false);
         }
      } else {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void blockDrop(BlockDropItemEvent var1) {
      if (var1.getBlockState() instanceof TileState var2) {
         byte[] var7 = (byte[])var2.getPersistentDataContainer().get(PLACED, PersistentDataType.BYTE_ARRAY);
         if (var7 != null) {
            ItemStack var4 = ItemStack.deserializeBytes(var7);
            if (kind(var4).equals("head_choice")) {
               List var5 = var1.getItems();
               if (!var5.isEmpty()) {
                  ((Item)var5.get(0)).setItemStack(var4);

                  for (int var6 = var5.size() - 1; var6 > 0; var6--) {
                     ((Item)var5.get(var6)).remove();
                     var5.remove(var6);
                  }
               }
            }
         }
      }
   }

   static void openRepair(Player var0) throws Exception {
      ItemStack var1 = var0.getInventory().getItemInMainHand();
      if (kind(var1).equals("repair_stone") && charges(var1) >= 1) {
         if (var1.getAmount() > 1) {
            msg(var0, "&cDu darfst nur einen &6Reparaturstein &cin der Hand halten, um ihn benutzen zu können.");
            no(var0);
         } else {
            SpecialRewards576.RepairMenu var2 = new SpecialRewards576.RepairMenu(var0, nonce(var1));
            var2.inv = Bukkit.createInventory(var2, InventoryType.HOPPER, text("    &6&lItem reparieren..."));
            renderRepair(var2, charges(var1));
            repairs.put(var0.getUniqueId(), var2);
            var0.openInventory(var2.inv);
         }
      }
   }

   static void renderRepair(SpecialRewards576.RepairMenu var0, int var1) {
      for (int var5 : new int[]{0, 4}) {
         ItemStack var6 = item(Material.ORANGE_STAINED_GLASS_PANE, " ", List.of());
         ItemMeta var7 = var6.getItemMeta();
         var7.setHideTooltip(true);
         var6.setItemMeta(var7);
         var0.inv.setItem(var5, var6);
      }

      for (int var11 : new int[]{1, 3}) {
         ItemStack var12 = item(Material.RED_STAINED_GLASS_PANE, " ", List.of());
         ItemMeta var13 = var12.getItemMeta();
         var13.setHideTooltip(true);
         var12.setItemMeta(var13);
         var0.inv.setItem(var11, var12);
      }

      var0.inv
         .setItem(
            2,
            item(
               var1 == 3 ? Material.ANVIL : (var1 == 2 ? Material.CHIPPED_ANVIL : Material.DAMAGED_ANVIL),
               "&6Itemablage",
               List.of(
                  "&8► &fLege hier das &cbeschädigte Item", "  &fhinein, welches du &6reparieren", "  &fmöchtest.", "", "&8• &7Übrige Reparaturen: &e&l" + var1
               )
            )
         );
   }

   static boolean repairable(ItemStack var0) {
      return var0 != null
         && var0.getAmount() == 1
         && var0.getType().getMaxDurability() > 0
         && var0.getItemMeta() instanceof Damageable var1
         && var1.getDamage() > 0;
   }

   static ItemStack repaired(ItemStack var0) {
      ItemStack var1 = var0.clone();
      Damageable var2 = (Damageable)var1.getItemMeta();
      var2.setDamage(0);
      var1.setItemMeta(var2);
      return var1;
   }

   static boolean repair(Player var0, SpecialRewards576.RepairMenu var1, ItemStack var2, Consumer<ItemStack> var3) throws Exception {
      ItemStack var4 = var0.getInventory().getItemInMainHand();
      int var5 = charges(var4);
      if (!kind(var4).equals("repair_stone") || var4.getAmount() != 1 || !nonce(var4).equals(var1.nonce) || var5 < 1) {
         var0.closeInventory();
         return false;
      }

      if (var2 == null || var2.getType().isAir()) {
         return false;
      }

      if (!repairable(var2)) {
         msg(var0, "&cDieses Item kann nicht repariert werden!");
         no(var0);
         return false;
      }

      ItemStack var6 = repaired(var2);
      if (var5 > 1) {
         var0.getInventory().setItemInMainHand(withCharges(var4, var5 - 1));
      } else {
         consume(var0);
      }

      var3.accept(var6);
      var0.playSound(var0.getLocation(), var5 == 1 ? "block.anvil.destroy" : "block.anvil.use", 1.0F, 1.0F);
      if (var5 == 1) {
         var0.closeInventory();
         title(var0, "&6&lReparaturstein", "&8► &c&oAbgenutzt");
      } else {
         renderRepair(var1, var5 - 1);
      }

      return true;
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void click(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player var2) {
         Inventory var9 = var1.getView().getTopInventory();
         if (var9.getHolder() instanceof SpecialRewards576.RepairMenu var10) {
            try {
               int var12 = var1.getRawSlot();
               if (var12 < 5) {
                  var1.setCancelled(true);
                  if (var12 == 2) {
                     repair(var2, var10, var1.getCursor(), var2::setItemOnCursor);
                  }

                  return;
               }

               if (var1.getClick() == ClickType.NUMBER_KEY || var1.getClick() == ClickType.SWAP_OFFHAND || var1.getClick() == ClickType.DOUBLE_CLICK) {
                  var1.setCancelled(true);
                  return;
               }

               if (kind(var1.getCurrentItem()).equals("repair_stone")) {
                  var1.setCancelled(true);
                  return;
               }

               if (var1.isShiftClick()) {
                  var1.setCancelled(true);
                  if (var1.getClickedInventory() == var2.getInventory()) {
                     repair(var2, var10, var1.getCurrentItem(), var1::setCurrentItem);
                  }
               }
            } catch (Exception var8) {
               var1.setCancelled(true);
               plugin.getLogger().log(Level.WARNING, "Reparaturstein", var8);
            }
         } else {
            if (var9.getHolder() != null && var9.getHolder().getClass().getName().equals("de.maxzwo.tpodcore.special.specialitem.SpecialMenuHolder")) {
               try {
                  String var4 = Vote552.call(var9.getHolder(), "getCategory").toString();
                  int var11 = ((Number)Vote552.call(var9.getHolder(), "getPage")).intValue();
                  String var6 = catalogId(var4, var11, var1.getRawSlot());
                  if (var6 != null) {
                     var1.setCancelled(true);
                     if (SpecialSystems573.catalogPermission(var2, "")) {
                        later(() -> {
                           if (!give(var2, var6)) {
                              no(var2);
                           }
                        });
                     }
                  }
               } catch (Exception var7) {
                  plugin.getLogger().log(Level.WARNING, "Spezialitem-Katalog", var7);
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof SpecialRewards576.RepairMenu var2) {
         if (var1.getRawSlots().stream().anyMatch(var0 -> var0 < 5)) {
            var1.setCancelled(true);
            if (var1.getRawSlots().equals(Set.of(2)) && var1.getWhoClicked() instanceof Player var5) {
               ItemStack var6 = var1.getOldCursor().clone();
               later(
                  () -> {
                     if (var5.getOpenInventory().getTopInventory() == var2.inv
                        && var5.getItemOnCursor().isSimilar(var6)
                        && var5.getItemOnCursor().getAmount() == var6.getAmount()) {
                        repair(var5, var2, var6, var5::setItemOnCursor);
                     }
                  }
               );
            }
         }
      }
   }

   @EventHandler
   public void closed(InventoryCloseEvent var1) {
      if (var1.getInventory().getHolder() instanceof SpecialRewards576.RepairMenu var2) {
         repairs.remove(var1.getPlayer().getUniqueId(), var2);
      }
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      UUID var2 = var1.getPlayer().getUniqueId();
      repairs.remove(var2);
      RewardDialog576.sessions.remove(var2);
      warnings.remove(var2);
      fetching.remove(var2);
      headRequests.remove(var2);
   }

   static String catalogId(String var0, int var1, int var2) {
      return null;
   }

   public static void catalog(Inventory var0, String var1, int var2) {
      if (var2 == 1) {
         for (int var3 = 18; var3 < 45; var3++) {
            String var4 = catalogId(var1, var2, var3);
            if (var4 != null) {
               try {
                  var0.setItem(var3, create(var4));
               } catch (Exception var6) {
                  plugin.getLogger().log(Level.WARNING, "Spezialitem-Vorschau", var6);
               }
            }
         }
      }
   }

   public static void install(JavaPlugin var0) {
      if (plugin == null) {
         plugin = var0;
         Bukkit.getPluginManager().registerEvents(new SpecialRewards576(), var0);
         OwnHolograms576.install(var0);
         var0.getLogger().info("Kopf-Auswahl, Reparaturstein und eigene Hologramme geladen.");
      }
   }

   public static void close() {
      if (plugin != null) {
         for (Player var1 : Bukkit.getOnlinePlayers()) {
            if (var1.getOpenInventory().getTopInventory().getHolder() instanceof SpecialRewards576.RepairMenu) {
               var1.closeInventory();
            }
         }

         OwnHolograms576.close();
         repairs.clear();
         fetching.clear();
         headRequests.clear();
         warnings.clear();
         RewardDialog576.sessions.clear();
         plugin = null;
      }
   }

   static class RepairMenu implements InventoryHolder {
      final UUID player;
      final String nonce;
      Inventory inv;

      RepairMenu(Player var1, String var2) {
         this.player = var1.getUniqueId();
         this.nonce = var2;
      }

      public Inventory getInventory() {
         return this.inv;
      }
   }

   interface Task {
      void run() throws Exception;
   }
}
