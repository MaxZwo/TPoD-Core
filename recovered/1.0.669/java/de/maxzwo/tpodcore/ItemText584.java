package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.format.Style.Merge.Strategy;
import net.kyori.adventure.text.format.TextDecoration.State;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class ItemText584 {
   public static void name(ItemMeta var0, Component var1) {
      var0.displayName(clean(var1));
   }

   public static Component clean(Component var0) {
      if (var0 == null) {
         return null;
      }

      ArrayList var1 = new ArrayList();
      flatten(decode(var0), Style.empty(), var1);
      return CrateNames609.rewrite(
         ((TextComponent)((TextComponent)((TextComponent)Component.empty().decoration(TextDecoration.OBFUSCATED, false)).decoration(TextDecoration.BOLD, false))
               .decoration(TextDecoration.ITALIC, false))
            .append((ComponentLike[])var1.toArray(Component[]::new))
      );
   }

   static void add(List<Component> var0, String var1, Style var2, boolean var3) {
      if (!var1.isEmpty()) {
         var0.add(
            Component.text(
               var1,
               var2.decoration(
                     TextDecoration.ITALIC, var2.decoration(TextDecoration.ITALIC) == State.NOT_SET ? State.FALSE : var2.decoration(TextDecoration.ITALIC)
                  )
                  .decoration(TextDecoration.OBFUSCATED, var3)
                  .decoration(
                     TextDecoration.BOLD,
                     var3 ? State.FALSE : (var2.decoration(TextDecoration.BOLD) == State.NOT_SET ? State.FALSE : var2.decoration(TextDecoration.BOLD))
                  )
            )
         );
      }
   }

   static void flatten(Component var0, Style var1, List<Component> var2) {
      Style var3 = var0.style().merge(var1, Strategy.IF_ABSENT_ON_TARGET);
      boolean var4 = var3.decoration(TextDecoration.OBFUSCATED) == State.TRUE;
      if (var0 instanceof TextComponent var5) {
         String var6 = var5.content();
         if (var4 && var6.strip().matches("[A-Za-z0-9]{1,3}")) {
            int var11 = var6.indexOf(var6.strip());
            int var8 = var11 + var6.strip().length();
            add(var2, var6.substring(0, var11), var3, false);
            add(var2, var6.strip().substring(0, 1), var3, true);
            add(var2, var6.substring(var8), var3, false);
         } else if (var4) {
            Matcher var7 = Pattern.compile("^(G{1,3}\\s+)?(.*?)(\\s+G{1,3})?$", 32).matcher(var6);
            if (var7.matches()) {
               if (var7.group(1) != null) {
                  add(var2, "G", var3, true);
                  add(var2, " ", var3, false);
               }

               add(var2, var7.group(2), var3, false);
               if (var7.group(3) != null) {
                  add(var2, " ", var3, false);
                  add(var2, "G", var3, true);
               }
            }
         } else {
            add(var2, var6, var3, false);
         }
      } else {
         var2.add(
            var0.children(List.of())
               .style(
                  var3.decoration(TextDecoration.OBFUSCATED, false)
                     .decoration(
                        TextDecoration.BOLD, var3.decoration(TextDecoration.BOLD) == State.NOT_SET ? State.FALSE : var3.decoration(TextDecoration.BOLD)
                     )
                     .decoration(
                        TextDecoration.ITALIC, var3.decoration(TextDecoration.ITALIC) == State.NOT_SET ? State.FALSE : var3.decoration(TextDecoration.ITALIC)
                     )
               )
         );
      }

      for (Component var10 : var0.children()) {
         flatten(var10, var3, var2);
      }
   }

   public static ItemStack soulbound(ItemStack var0) {
      if (var0 == null) {
         return null;
      }

      ItemMeta var1 = var0.getItemMeta();
      if (var1 != null) {
         var1.displayName(null);
         var0.setItemMeta(var1);
      }

      return var0;
   }

   static boolean magical(Component var0) {
      if (var0 == null) {
         return false;
      } else if (var0.hasDecoration(TextDecoration.OBFUSCATED)) {
         return true;
      } else if (var0 instanceof TextComponent var1 && var1.content().toLowerCase(Locale.ROOT).matches("(?s).*<(obf|obfuscated)>.*")) {
         return true;
      } else {
         for (Component var2 : var0.children()) {
            if (magical(var2)) {
               return true;
            }
         }

         return false;
      }
   }

   static Component decode(Component var0) {
      ArrayList var1 = new ArrayList();

      for (Component var3 : var0.children()) {
         var1.add(decode(var3));
      }

      if (var0 instanceof TextComponent var6) {
         String var7 = var6.content().toLowerCase(Locale.ROOT);
         if ((var7.contains("<obf>") || var7.contains("<obfuscated>")) && (var7.contains("<b>") || var7.contains("<bold>"))) {
            try {
               MiniMessage var4 = MiniMessage.builder()
                  .tags(TagResolver.resolver(new TagResolver[]{StandardTags.color(), StandardTags.decorations(), StandardTags.reset()}))
                  .build();
               return var4.deserialize(var6.content()).applyFallbackStyle(var0.style()).append((ComponentLike[])var1.toArray(Component[]::new));
            } catch (Exception var5) {
            }
         }
      }

      return var0.children(var1);
   }

   static ItemStack normalize(ItemStack var0) {
      if (var0 != null && var0.hasItemMeta()) {
         var0 = Utility615.fix(var0);
         ItemMeta var1 = var0.getItemMeta();
         if (var1.getPersistentDataContainer().has(new NamespacedKey("specialitems", "soulbound_book"), PersistentDataType.BYTE)
            && var1.lore() != null
            && var1.lore().size() == 1
            && var1.displayName() != null) {
            return soulbound(var0.clone());
         }

         boolean var2 = var1.getPersistentDataContainer()
            .getKeys()
            .stream()
            .anyMatch(var0x -> var0x.getNamespace().equals("specialitems") || var0x.getNamespace().equals("tpodcore"));
         boolean var3 = false;
         Component var4 = var1.displayName();
         if (var4 != null && (var2 || magical(var4) || CrateNames609.has(var4))) {
            Component var5 = clean(var4);
            if (!var5.equals(var4)) {
               var1.displayName(var5);
               var3 = true;
            }
         }

         Component var10 = var1.itemName();
         if (var10 != null && (magical(var10) || CrateNames609.has(var10))) {
            Component var6 = clean(var10);
            if (!var6.equals(var10)) {
               var1.itemName(var6);
               var3 = true;
            }
         }

         if (var1.lore() != null) {
            ArrayList var11 = new ArrayList();

            for (Component var8 : var1.lore()) {
               var11.add(
                  var1.getPersistentDataContainer().has(new NamespacedKey("tpodcore", "shop-bundle-lore"), PersistentDataType.BYTE)
                     ? var8
                     : CrateNames609.rewrite(var8)
               );
            }

            if (!var11.equals(var1.lore())) {
               var1.lore(var11);
               var3 = true;
            }
         }

         if (!var3) {
            return var0;
         }

         ItemStack var12 = var0.clone();
         var12.setItemMeta(var1);
         return var12;
      } else {
         return var0;
      }
   }

   static void inventory(Inventory var0) {
      for (int var1 = 0; var1 < var0.getSize(); var1++) {
         ItemStack var2 = var0.getItem(var1);
         ItemStack var3 = normalize(var2);
         if (var2 != var3) {
            var0.setItem(var1, var3);
         }
      }
   }
}
