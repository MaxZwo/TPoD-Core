package de.maxzwo.tpodcore.special.winter;

import de.maxzwo.tpodcore.ItemText584;
import de.maxzwo.tpodcore.TPoDCore419;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.FireworkEffect.Type;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.profile.PlayerTextures;

public class Winter20ItemFactory {
   private static final String WINTER_HEAD_TEXTURE = "http://textures.minecraft.net/texture/cf36d66767e908facbc972d86e9eaf2334e965832619eb4b01c65215b511fb5";
   private static final String NIKOLAUS_HEAD_TEXTURE = "http://textures.minecraft.net/texture/8a159236d7512bdb4326a24e14502167b76bcd85c041931c2194201b17f5e7";
   private final NamespacedKey winter20ItemKey = new NamespacedKey("specialitems", "winter20_item");
   private final NamespacedKey winter20ArmorKey = new NamespacedKey("specialitems", "winter20_armor");
   private final NamespacedKey winter20BowKey = new NamespacedKey("specialitems", "winter20_bow");
   private final NamespacedKey winter20ShovelKey = new NamespacedKey("specialitems", "winter20_shovel");
   private final NamespacedKey winter20NikolausKey = new NamespacedKey("specialitems", "winter20_nikolaus");
   private final NamespacedKey winter20LarsKey = new NamespacedKey("specialitems", "winter20_lars");

   public Winter20ItemFactory(TPoDCore419 plugin) {
   }

   public ItemStack createWinterHead() {
      ItemStack item = this.createHead("http://textures.minecraft.net/texture/cf36d66767e908facbc972d86e9eaf2334e965832619eb4b01c65215b511fb5");
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(meta, this.armorWinterName(((TextComponent)Component.text("Kopf").color(NamedTextColor.AQUA)).decorate(TextDecoration.BOLD)));
      meta.addEnchant(Enchantment.PROTECTION, 5, true);
      meta.addEnchant(Enchantment.UNBREAKING, 7, true);
      meta.addEnchant(Enchantment.MENDING, 1, true);
      this.addWinterArmorLore(meta);
      this.markWinterItem(meta, "head");
      this.markArmorPiece(meta, "head");
      item.setItemMeta(meta);
      return item;
   }

   public ItemStack createWinterCoat() {
      ItemStack item = new ItemStack(Material.LEATHER_CHESTPLATE);
      LeatherArmorMeta meta = (LeatherArmorMeta)item.getItemMeta();
      if (meta == null) {
         return item;
      }

      meta.setColor(Color.fromRGB(176, 46, 38));
      ItemText584.name(meta, this.armorWinterName(((TextComponent)Component.text("Mantel").color(NamedTextColor.AQUA)).decorate(TextDecoration.BOLD)));
      this.addWinterArmorEnchantments(meta);
      this.addWinterArmorLore(meta);
      this.markWinterItem(meta, "coat");
      this.markArmorPiece(meta, "coat");
      item.setItemMeta(meta);
      return item;
   }

   public ItemStack createWinterLeggings() {
      ItemStack item = new ItemStack(Material.LEATHER_LEGGINGS);
      LeatherArmorMeta meta = (LeatherArmorMeta)item.getItemMeta();
      if (meta == null) {
         return item;
      }

      meta.setColor(Color.fromRGB(176, 46, 38));
      ItemText584.name(meta, this.armorWinterName(((TextComponent)Component.text("Hose").color(NamedTextColor.AQUA)).decorate(TextDecoration.BOLD)));
      this.addWinterArmorEnchantments(meta);
      this.addWinterArmorLore(meta);
      this.markWinterItem(meta, "leggings");
      this.markArmorPiece(meta, "leggings");
      item.setItemMeta(meta);
      return item;
   }

   public ItemStack createWinterBoots() {
      ItemStack item = new ItemStack(Material.LEATHER_BOOTS);
      LeatherArmorMeta meta = (LeatherArmorMeta)item.getItemMeta();
      if (meta == null) {
         return item;
      }

      meta.setColor(Color.fromRGB(33, 29, 29));
      ItemText584.name(meta, this.armorWinterName(((TextComponent)Component.text("Stiefel").color(NamedTextColor.AQUA)).decorate(TextDecoration.BOLD)));
      this.addWinterArmorEnchantments(meta);
      this.addWinterArmorLore(meta);
      this.markWinterItem(meta, "boots");
      this.markArmorPiece(meta, "boots");
      item.setItemMeta(meta);
      return item;
   }

   public ItemStack createXmasBow() {
      ItemStack item = new ItemStack(Material.BOW);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(
         meta,
         this.normalWinterName(
            ((TextComponent)((TextComponent)Component.text("X-Mas ").color(NamedTextColor.DARK_RED)).decorate(TextDecoration.BOLD))
               .append(((TextComponent)Component.text("bogen").color(NamedTextColor.AQUA)).decorate(TextDecoration.BOLD))
         )
      );
      meta.addEnchant(Enchantment.INFINITY, 3, true);
      List<Component> lore = new ArrayList<>();
      lore.add(Component.empty());
      lore.add(
         ((TextComponent)Component.text("✦ ").color(NamedTextColor.GRAY))
            .append(((TextComponent)Component.text("Sorgt für eine Bescherung.").color(NamedTextColor.RED)).decoration(TextDecoration.ITALIC, true))
      );
      lore.add(Component.empty());
      lore.add(
         ((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("► ").color(NamedTextColor.DARK_GRAY))
                     .append(Component.text("Verschießt ").color(NamedTextColor.WHITE)))
                  .append(this.christmasWord()))
               .append(Component.text(" Partikel!").color(NamedTextColor.RED)))
            .decoration(TextDecoration.ITALIC, false)
      );
      meta.lore(lore);
      this.markWinterItem(meta, "xmas_bow");
      meta.getPersistentDataContainer().set(this.winter20BowKey, PersistentDataType.BYTE, (byte)1);
      item.setItemMeta(meta);
      return item;
   }

   public ItemStack createSnowShovel() {
      ItemStack item = new ItemStack(Material.IRON_SHOVEL);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(meta, this.normalWinterName(((TextComponent)Component.text("Schneeschaufel").color(NamedTextColor.AQUA)).decorate(TextDecoration.BOLD)));
      meta.addEnchant(Enchantment.FORTUNE, 2, true);
      meta.addEnchant(Enchantment.UNBREAKING, 2, true);
      List<Component> lore = new ArrayList<>();
      lore.add(Component.empty());
      lore.add(
         ((TextComponent)((TextComponent)Component.text("► ").color(NamedTextColor.DARK_GRAY))
               .append(Component.text("Diese Schaufel baut").color(NamedTextColor.WHITE)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(((TextComponent)Component.text("  in einem größeren Bereich").color(NamedTextColor.WHITE)).decoration(TextDecoration.ITALIC, false));
      lore.add(((TextComponent)Component.text("  automatisch Schnee ab").color(NamedTextColor.WHITE)).decoration(TextDecoration.ITALIC, false));
      meta.lore(lore);
      this.markWinterItem(meta, "snow_shovel");
      meta.getPersistentDataContainer().set(this.winter20ShovelKey, PersistentDataType.BYTE, (byte)1);
      item.setItemMeta(meta);
      return item;
   }

   public ItemStack createChristmasFirework() {
      ItemStack item = new ItemStack(Material.FIREWORK_ROCKET, 32);
      FireworkMeta meta = (FireworkMeta)item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(
         meta,
         this.normalWinterName(
            ((TextComponent)((TextComponent)Component.text("Weihnachts ").color(NamedTextColor.RED)).decorate(TextDecoration.BOLD))
               .append(((TextComponent)Component.text("Knaller").color(NamedTextColor.YELLOW)).decorate(TextDecoration.BOLD))
         )
      );
      meta.setPower(2);
      Color customFade = Color.fromRGB(176, 46, 38);
      FireworkEffect effect = FireworkEffect.builder()
         .with(Type.BALL_LARGE)
         .withColor(new Color[]{Color.RED, Color.ORANGE})
         .withFade(new Color[]{Color.GREEN, customFade})
         .trail(true)
         .flicker(true)
         .build();
      meta.clearEffects();
      meta.addEffect(effect);
      this.markWinterItem(meta, "firework");
      item.setItemMeta(meta);
      return item;
   }

   public ItemStack createNikolausHead() {
      ItemStack item = this.createHead("http://textures.minecraft.net/texture/8a159236d7512bdb4326a24e14502167b76bcd85c041931c2194201b17f5e7");
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(
         meta,
         this.normalWinterName(
            ((TextComponent)((TextComponent)Component.text("Nikolaus ").color(NamedTextColor.DARK_RED)).decorate(TextDecoration.BOLD))
               .append(((TextComponent)Component.text("Kopf").color(NamedTextColor.RED)).decorate(TextDecoration.BOLD))
         )
      );
      meta.addEnchant(Enchantment.FROST_WALKER, 5, true);
      List<Component> lore = new ArrayList<>();
      lore.add(Component.empty());
      lore.add(
         ((TextComponent)Component.text("✦ ").color(NamedTextColor.GRAY))
            .append(((TextComponent)Component.text("Vergesst nicht den Stiefel").color(NamedTextColor.RED)).decoration(TextDecoration.ITALIC, true))
      );
      lore.add(((TextComponent)Component.text("   vor der Haustür!").color(NamedTextColor.RED)).decoration(TextDecoration.ITALIC, true));
      lore.add(Component.empty());
      lore.add(
         ((TextComponent)((TextComponent)Component.text("► ").color(NamedTextColor.DARK_GRAY))
               .append(Component.text("Dieser spezielle Kopf").color(NamedTextColor.WHITE)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(
         ((TextComponent)((TextComponent)((TextComponent)Component.text("  hinterlässt ").color(NamedTextColor.WHITE))
                  .append(Component.text("Schnee").color(NamedTextColor.AQUA)))
               .append(Component.text(" Partikel!").color(NamedTextColor.WHITE)))
            .decoration(TextDecoration.ITALIC, false)
      );
      meta.lore(lore);
      this.markWinterItem(meta, "nikolaus_head");
      meta.getPersistentDataContainer().set(this.winter20NikolausKey, PersistentDataType.BYTE, (byte)1);
      item.setItemMeta(meta);
      return item;
   }

   public ItemStack createCookieBox() {
      ItemStack item = new ItemStack(Material.RED_SHULKER_BOX);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(
         meta,
         ((TextComponent)((TextComponent)Component.text("Keksdose").color(TextColor.color(16750848))).decorate(TextDecoration.BOLD))
            .decoration(TextDecoration.ITALIC, false)
      );
      this.markWinterItem(meta, "cookie_box");
      item.setItemMeta(meta);
      return item;
   }

   public ItemStack createMontysFood() {
      ItemStack item = new ItemStack(Material.COOKED_SALMON, 16);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(
         meta,
         ((TextComponent)((TextComponent)((TextComponent)Component.text("Monty's ").color(NamedTextColor.DARK_AQUA)).decorate(TextDecoration.BOLD))
               .append(((TextComponent)Component.text("Futter").color(NamedTextColor.YELLOW)).decorate(TextDecoration.BOLD)))
            .decoration(TextDecoration.ITALIC, false)
      );
      this.markWinterItem(meta, "montys_food");
      item.setItemMeta(meta);
      return item;
   }

   public ItemStack createLars() {
      ItemStack item = new ItemStack(Material.POLAR_BEAR_SPAWN_EGG);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(
         meta,
         ((TextComponent)((TextComponent)Component.text("Lars, der kleine Eisbär").color(NamedTextColor.AQUA)).decoration(TextDecoration.BOLD, false))
            .decoration(TextDecoration.ITALIC, false)
      );
      this.markWinterItem(meta, "lars");
      meta.getPersistentDataContainer().set(this.winter20LarsKey, PersistentDataType.BYTE, (byte)1);
      item.setItemMeta(meta);
      return item;
   }

   private void addWinterArmorEnchantments(ItemMeta meta) {
      meta.addEnchant(Enchantment.PROTECTION, 5, true);
      meta.addEnchant(Enchantment.UNBREAKING, 7, true);
      meta.addEnchant(Enchantment.MENDING, 1, true);
   }

   private void addWinterArmorLore(ItemMeta meta) {
      List<Component> lore = new ArrayList<>();
      lore.add(Component.empty());
      lore.add(
         ((TextComponent)((TextComponent)((TextComponent)Component.text("♦ ").color(NamedTextColor.GRAY))
                  .append(((TextComponent)Component.text("Beschwört eine ").color(TextColor.color(16753920))).decoration(TextDecoration.ITALIC, true)))
               .append(((TextComponent)Component.text("kalte").color(NamedTextColor.AQUA)).decoration(TextDecoration.ITALIC, true)))
            .append(((TextComponent)Component.text(" Kreatur...").color(TextColor.color(16753920))).decoration(TextDecoration.ITALIC, true))
      );
      lore.add(((TextComponent)Component.text("» Dieses Set hat coole").color(NamedTextColor.GRAY)).decoration(TextDecoration.ITALIC, true));
      lore.add(((TextComponent)Component.text("  Kräfte und spawnt deinen").color(NamedTextColor.GRAY)).decoration(TextDecoration.ITALIC, true));
      lore.add(((TextComponent)Component.text("  eigenen Schneemann").color(NamedTextColor.WHITE)).decoration(TextDecoration.ITALIC, true));
      lore.add(((TextComponent)Component.text("  (durch längeres Schleichen)").color(NamedTextColor.AQUA)).decoration(TextDecoration.ITALIC, true));
      meta.lore(lore);
   }

   private Component armorWinterName(Component itemName) {
      return ((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text(
                                          "GG "
                                       )
                                       .color(NamedTextColor.RED))
                                    .decorate(TextDecoration.OBFUSCATED))
                                 .decoration(TextDecoration.BOLD, false))
                              .decoration(TextDecoration.ITALIC, false))
                           .append(
                              ((TextComponent)((TextComponent)Component.text("[").color(NamedTextColor.WHITE)).decorate(TextDecoration.BOLD))
                                 .decoration(TextDecoration.OBFUSCATED, false)
                           ))
                        .append(
                           ((TextComponent)((TextComponent)Component.text("Winter ").color(NamedTextColor.AQUA)).decorate(TextDecoration.BOLD))
                              .decoration(TextDecoration.OBFUSCATED, false)
                        ))
                     .append(
                        ((TextComponent)((TextComponent)Component.text("'20").color(NamedTextColor.RED)).decorate(TextDecoration.BOLD))
                           .decoration(TextDecoration.OBFUSCATED, false)
                     ))
                  .append(
                     ((TextComponent)((TextComponent)Component.text("] ").color(NamedTextColor.WHITE)).decorate(TextDecoration.BOLD))
                        .decoration(TextDecoration.OBFUSCATED, false)
                  ))
               .append(itemName.decoration(TextDecoration.OBFUSCATED, false)))
            .append(
               ((TextComponent)((TextComponent)((TextComponent)Component.text(" GG").color(NamedTextColor.RED)).decorate(TextDecoration.OBFUSCATED))
                     .decoration(TextDecoration.BOLD, false))
                  .decoration(TextDecoration.ITALIC, false)
            ))
         .decoration(TextDecoration.ITALIC, false);
   }

   private Component normalWinterName(Component itemName) {
      return ((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("[").color(NamedTextColor.WHITE))
                        .decorate(TextDecoration.BOLD))
                     .append(((TextComponent)Component.text("Winter ").color(NamedTextColor.AQUA)).decorate(TextDecoration.BOLD)))
                  .append(((TextComponent)Component.text("'20").color(NamedTextColor.RED)).decorate(TextDecoration.BOLD)))
               .append(((TextComponent)Component.text("] ").color(NamedTextColor.WHITE)).decorate(TextDecoration.BOLD)))
            .append(itemName))
         .decoration(TextDecoration.ITALIC, false);
   }

   private Component christmasWord() {
      return ((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text(
                                       "W"
                                    )
                                    .color(NamedTextColor.RED))
                                 .append(Component.text("e").color(NamedTextColor.GREEN)))
                              .append(Component.text("i").color(NamedTextColor.RED)))
                           .append(Component.text("h").color(NamedTextColor.GREEN)))
                        .append(Component.text("n").color(NamedTextColor.RED)))
                     .append(Component.text("a").color(NamedTextColor.GREEN)))
                  .append(Component.text("c").color(NamedTextColor.RED)))
               .append(Component.text("h").color(NamedTextColor.GREEN)))
            .append(Component.text("t").color(NamedTextColor.RED)))
         .append(Component.text("s").color(NamedTextColor.GREEN));
   }

   private ItemStack createHead(String textureUrl) {
      ItemStack item = new ItemStack(Material.PLAYER_HEAD);
      SkullMeta meta = (SkullMeta)item.getItemMeta();
      if (meta == null) {
         return item;
      }

      try {
         UUID profileUuid = UUID.nameUUIDFromBytes(textureUrl.getBytes(StandardCharsets.UTF_8));
         PlayerProfile profile = Bukkit.createPlayerProfile(profileUuid);
         PlayerTextures textures = profile.getTextures();
         textures.setSkin(new URL(textureUrl));
         profile.setTextures(textures);
         meta.setOwnerProfile(profile);
      } catch (MalformedURLException exception) {
         exception.printStackTrace();
      }

      item.setItemMeta(meta);
      return item;
   }

   private void markWinterItem(ItemMeta meta, String type) {
      meta.getPersistentDataContainer().set(this.winter20ItemKey, PersistentDataType.STRING, type);
   }

   private void markArmorPiece(ItemMeta meta, String type) {
      meta.getPersistentDataContainer().set(this.winter20ArmorKey, PersistentDataType.STRING, type);
   }

   public boolean isWinter20Item(ItemStack item) {
      return this.getWinter20Type(item) != null;
   }

   public String getWinter20Type(ItemStack item) {
      if (item != null && !item.getType().isAir()) {
         ItemMeta meta = item.getItemMeta();
         return meta == null ? null : (String)meta.getPersistentDataContainer().get(this.winter20ItemKey, PersistentDataType.STRING);
      } else {
         return null;
      }
   }

   public boolean isArmorPiece(ItemStack item, String type) {
      if (item != null && !item.getType().isAir()) {
         ItemMeta meta = item.getItemMeta();
         if (meta == null) {
            return false;
         }

         String value = (String)meta.getPersistentDataContainer().get(this.winter20ArmorKey, PersistentDataType.STRING);
         return type.equalsIgnoreCase(value);
      } else {
         return false;
      }
   }

   public boolean isXmasBow(ItemStack item) {
      return this.hasByteKey(item, this.winter20BowKey);
   }

   public boolean isSnowShovel(ItemStack item) {
      return this.hasByteKey(item, this.winter20ShovelKey);
   }

   public boolean isNikolausHead(ItemStack item) {
      return this.hasByteKey(item, this.winter20NikolausKey);
   }

   public boolean isLarsEgg(ItemStack item) {
      return this.hasByteKey(item, this.winter20LarsKey);
   }

   private boolean hasByteKey(ItemStack item, NamespacedKey key) {
      if (item != null && !item.getType().isAir()) {
         ItemMeta meta = item.getItemMeta();
         return meta == null ? false : meta.getPersistentDataContainer().has(key, PersistentDataType.BYTE);
      } else {
         return false;
      }
   }
}
