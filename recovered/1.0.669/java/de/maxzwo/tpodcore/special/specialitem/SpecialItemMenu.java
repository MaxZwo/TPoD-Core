package de.maxzwo.tpodcore.special.specialitem;

import de.maxzwo.tpodcore.BeginnerSystems577;
import de.maxzwo.tpodcore.Catalog589;
import de.maxzwo.tpodcore.CrateCatalog584;
import de.maxzwo.tpodcore.ItemText584;
import de.maxzwo.tpodcore.SpecialRewards576;
import de.maxzwo.tpodcore.TPoDCore419;
import de.maxzwo.tpodcore.special.crate.CrateItemFactory;
import de.maxzwo.tpodcore.special.winter.Winter20ItemFactory;
import java.util.HashMap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class SpecialItemMenu implements Listener {
   private final TPoDCore419 plugin;
   private final LegacyComponentSerializer legacy = LegacyComponentSerializer.legacyAmpersand();
   private final MiniMessage miniMessage = MiniMessage.miniMessage();

   public SpecialItemMenu(TPoDCore419 plugin) {
      this.plugin = plugin;
   }

   public void openMainMenu(Player player) {
      this.openMenu(player, "valentinstag", 1);
   }

   public void openMenu(Player player, String category, int page) {
      if (page < 1) {
         page = 1;
      }

      if (page > CrateCatalog584.pages(category)) {
         page = CrateCatalog584.pages(category);
      }

      SpecialMenuHolder holder = new SpecialMenuHolder(category, page);
      Component title = this.miniMessage
         .deserialize("<bold><gradient:#ff0000:#ff7f00:#ffff00:#00ff00:#00ffff:#0000ff:#8b00ff>      Alle Event Items</gradient></bold>");
      Inventory inventory = Bukkit.createInventory(holder, 54, Catalog589.title(title, player, category, page));
      this.fillSecondRow(inventory);
      this.fillBottomRow(inventory);
      this.createCategories(inventory);
      this.createCategoryItems(inventory, category, page);
      this.createPageNavigation(inventory, page);
      player.openInventory(inventory);
   }

   private void createCategories(Inventory inventory) {
      inventory.setItem(0, this.createButton(Material.SPRUCE_DOOR, "&cInventar schließen"));
      inventory.setItem(1, this.createButton(Material.PINK_TULIP, "&d&lValentinstag Items"));
      inventory.setItem(2, this.createButton(Material.EGG, "&4&lO&c&ls&6&lt&e&le&a&lr&2&ln&6&l Items"));
      inventory.setItem(3, this.createButton(Material.CAKE, "&e&lJubiläum Items"));
      inventory.setItem(4, this.createButton(Material.SUNFLOWER, "&e&lSommer Items"));
      inventory.setItem(5, this.createButton(Material.CARVED_PUMPKIN, "&6&lHalloween Items"));
      inventory.setItem(6, this.createButton(Material.SNOWBALL, "&b&lWinter Items"));
      inventory.setItem(7, this.createButton(Material.CHEST, "&6&lCrate Items"));
      inventory.setItem(8, this.createButton(Material.COMMAND_BLOCK, "&5&lBuggy / Special"));
   }

   private void createCategoryItems(Inventory inventory, String category, int page) {
      if (category.equalsIgnoreCase("jubilaeum") && page == 1) {
         inventory.setItem(18, this.plugin.si573_getJubileeItemFactory().createPixelCake());
         SpecialRewards576.catalog(inventory, category, page);
         BeginnerSystems577.catalog(inventory, category, page);
      } else if (category.equalsIgnoreCase("winter") && page == 1) {
         Winter20ItemFactory winter = this.plugin.si573_getWinter20ItemFactory();
         inventory.setItem(18, winter.createWinterHead());
         inventory.setItem(19, winter.createWinterCoat());
         inventory.setItem(20, winter.createWinterLeggings());
         inventory.setItem(21, winter.createWinterBoots());
         inventory.setItem(22, winter.createXmasBow());
         inventory.setItem(23, winter.createSnowShovel());
         inventory.setItem(24, winter.createChristmasFirework());
         inventory.setItem(25, winter.createNikolausHead());
         inventory.setItem(26, winter.createCookieBox());
         inventory.setItem(27, winter.createMontysFood());
         inventory.setItem(28, winter.createLars());
         inventory.setItem(44, this.plugin.si573_getItemFactory().createWinterMagnet());
         SpecialRewards576.catalog(inventory, category, page);
         BeginnerSystems577.catalog(inventory, category, page);
      } else {
         if (category.equalsIgnoreCase("crate") && page == 1) {
            this.createCrateItems(inventory);
         }

         SpecialRewards576.catalog(inventory, category, page);
         BeginnerSystems577.catalog(inventory, category, page);
      }
   }

   private void createCrateItems(Inventory inventory) {
      CrateItemFactory crate = this.plugin.si573_getCrateItemFactory();
      inventory.setItem(18, crate.createDiamondHunter());
      inventory.setItem(19, crate.createHighHeels());
      inventory.setItem(20, crate.createDiamondGraeber9000());
      inventory.setItem(21, crate.createDiamondCap());
      inventory.setItem(22, crate.createTaucherhelm());
      inventory.setItem(23, crate.createBergstiefel());
      inventory.setItem(24, crate.createGluecksbringer());
      inventory.setItem(25, crate.createPoseidonsDreizack());
      inventory.setItem(26, this.plugin.si573_getUtilityItemFactory().createBarrierGlass());
      inventory.setItem(27, this.plugin.si573_getItemFactory().createEmeraldSword());
      inventory.setItem(28, this.plugin.si573_getItemFactory().createEmeraldPickaxe());
      inventory.setItem(29, this.plugin.si573_getItemFactory().createEmeraldAxe());
      inventory.setItem(30, this.plugin.si573_getItemFactory().createEmeraldHoe());
      inventory.setItem(31, this.plugin.si573_getItemFactory().createEmeraldFishingRod());
      inventory.setItem(32, this.plugin.si573_getItemFactory().createEmeraldBow());
      inventory.setItem(35, this.plugin.si573_getUtilityItemFactory().createLightDust());
      inventory.setItem(36, this.plugin.si573_getItemFactory().upgradeEmeraldToolToNetherite(this.plugin.si573_getItemFactory().createEmeraldSword()));
      inventory.setItem(37, this.plugin.si573_getItemFactory().upgradeEmeraldToolToNetherite(this.plugin.si573_getItemFactory().createEmeraldPickaxe()));
      inventory.setItem(38, this.plugin.si573_getItemFactory().upgradeEmeraldToolToNetherite(this.plugin.si573_getItemFactory().createEmeraldAxe()));
      inventory.setItem(39, this.plugin.si573_getItemFactory().upgradeEmeraldToolToNetherite(this.plugin.si573_getItemFactory().createEmeraldHoe()));
      inventory.setItem(43, this.plugin.si573_getItemFactory().createSoulboundBook());
      inventory.setItem(44, this.plugin.si573_getUtilityItemFactory().createItemFrameWand());
   }

   private void createPageNavigation(Inventory var1, int var2) {
      Catalog589.navigation(var1, var2);
   }

   @EventHandler
   public void onInventoryClick(InventoryClickEvent event) {
      if (!CrateCatalog584.handle(event)) {
         if (event.getWhoClicked() instanceof Player player) {
            if (event.getInventory().getHolder() instanceof SpecialMenuHolder holder) {
               event.setCancelled(true);
               int slot = event.getRawSlot();
               if (slot >= 0 && slot < 54) {
                  if (slot == 0) {
                     player.closeInventory();
                  } else if (slot == 1) {
                     this.openMenu(player, "valentinstag", 1);
                  } else if (slot == 2) {
                     this.openMenu(player, "ostern", 1);
                  } else if (slot == 3) {
                     this.openMenu(player, "jubilaeum", 1);
                  } else if (slot == 4) {
                     this.openMenu(player, "sommer", 1);
                  } else if (slot == 5) {
                     this.openMenu(player, "halloween", 1);
                  } else if (slot == 6) {
                     this.openMenu(player, "winter", 1);
                  } else if (slot == 7) {
                     this.openMenu(player, "crate", 1);
                  } else if (slot == 8) {
                     this.openMenu(player, "special", 1);
                  } else if (slot == 45 && holder.getPage() > 1) {
                     this.openMenu(player, holder.getCategory(), holder.getPage() - 1);
                  } else if (slot == 53 && holder.getPage() < CrateCatalog584.pages(event.getInventory())) {
                     this.openMenu(player, holder.getCategory(), holder.getPage() + 1);
                  } else if (holder.getCategory().equalsIgnoreCase("jubilaeum") && holder.getPage() == 1) {
                     ItemStack item = switch (slot) {
                        case 18 -> this.plugin.si573_getJubileeItemFactory().createPixelCake();
                        default -> null;
                     };
                     if (item != null) {
                        this.giveItem(player, item);
                     }
                  } else if (holder.getCategory().equalsIgnoreCase("winter") && holder.getPage() == 1) {
                     Winter20ItemFactory winter = this.plugin.si573_getWinter20ItemFactory();

                     ItemStack item = switch (slot) {
                        case 18 -> winter.createWinterHead();
                        case 19 -> winter.createWinterCoat();
                        case 20 -> winter.createWinterLeggings();
                        case 21 -> winter.createWinterBoots();
                        case 22 -> winter.createXmasBow();
                        case 23 -> winter.createSnowShovel();
                        case 24 -> winter.createChristmasFirework();
                        case 25 -> winter.createNikolausHead();
                        case 26 -> winter.createCookieBox();
                        case 27 -> winter.createMontysFood();
                        case 28 -> winter.createLars();
                        default -> null;
                        case 44 -> this.plugin.si573_getItemFactory().createWinterMagnet();
                     };
                     if (item != null) {
                        this.giveItem(player, item);
                     }
                  } else if (holder.getCategory().equalsIgnoreCase("crate") && holder.getPage() == 1) {
                     this.giveCrateItem(player, slot);
                  }
               }
            }
         }
      }
   }

   private void giveCrateItem(Player player, int slot) {
      CrateItemFactory crate = this.plugin.si573_getCrateItemFactory();

      ItemStack item = switch (slot) {
         case 18 -> crate.createDiamondHunter();
         case 19 -> crate.createHighHeels();
         case 20 -> crate.createDiamondGraeber9000();
         case 21 -> crate.createDiamondCap();
         case 22 -> crate.createTaucherhelm();
         case 23 -> crate.createBergstiefel();
         case 24 -> crate.createGluecksbringer();
         case 25 -> crate.createPoseidonsDreizack();
         case 26 -> this.plugin.si573_getUtilityItemFactory().createBarrierGlass();
         case 27 -> this.plugin.si573_getItemFactory().createEmeraldSword();
         case 28 -> this.plugin.si573_getItemFactory().createEmeraldPickaxe();
         case 29 -> this.plugin.si573_getItemFactory().createEmeraldAxe();
         case 30 -> this.plugin.si573_getItemFactory().createEmeraldHoe();
         case 31 -> this.plugin.si573_getItemFactory().createEmeraldFishingRod();
         case 32 -> this.plugin.si573_getItemFactory().createEmeraldBow();
         default -> null;
         case 35 -> this.plugin.si573_getUtilityItemFactory().createLightDust();
         case 36 -> this.plugin.si573_getItemFactory().upgradeEmeraldToolToNetherite(this.plugin.si573_getItemFactory().createEmeraldSword());
         case 37 -> this.plugin.si573_getItemFactory().upgradeEmeraldToolToNetherite(this.plugin.si573_getItemFactory().createEmeraldPickaxe());
         case 38 -> this.plugin.si573_getItemFactory().upgradeEmeraldToolToNetherite(this.plugin.si573_getItemFactory().createEmeraldAxe());
         case 39 -> this.plugin.si573_getItemFactory().upgradeEmeraldToolToNetherite(this.plugin.si573_getItemFactory().createEmeraldHoe());
         case 43 -> this.plugin.si573_getItemFactory().createSoulboundBook();
         case 44 -> this.plugin.si573_getUtilityItemFactory().createItemFrameWand();
      };
      if (item != null) {
         this.giveItem(player, item);
      }
   }

   private void giveItem(Player player, ItemStack item) {
      HashMap<Integer, ItemStack> leftovers = player.getInventory().addItem(new ItemStack[]{item});
      leftovers.values().forEach(leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover));
   }

   private ItemStack createButton(Material material, String name) {
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(meta, this.legacy.deserialize(name).decoration(TextDecoration.ITALIC, false));
      item.setItemMeta(meta);
      return item;
   }

   private void fillSecondRow(Inventory inventory) {
      for (int slot = 9; slot <= 17; slot++) {
         inventory.setItem(slot, this.createGlass());
      }
   }

   private void fillBottomRow(Inventory inventory) {
      for (int slot = 45; slot <= 53; slot++) {
         inventory.setItem(slot, this.createGlass());
      }
   }

   private ItemStack createGlass() {
      ItemStack item = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
      ItemMeta meta = item.getItemMeta();
      if (meta != null) {
         ItemText584.name(meta, Component.text(" "));
         item.setItemMeta(meta);
      }

      return item;
   }
}
