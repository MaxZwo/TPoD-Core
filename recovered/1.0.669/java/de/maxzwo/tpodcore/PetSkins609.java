package de.maxzwo.tpodcore;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

final class PetSkins609 implements Listener {
   static Pets608.Pet cyber;
   static PetSkins609 listener;

   static String selected(UUID var0, String var1) {
      if (var1.equals("mini_me")) {
         return MiniMe620.selected(var0);
      } else if (var1.equals("crab") && Pets608.unlocked(var0, var1)) {
         return LuxuryAccounts582.data.getString(Pets608.prefs(var0) + "skins.crab", "").equals("crab_scifi") ? "crab_scifi" : "";
      } else {
         return "";
      }
   }

   static String variant(UUID var0, String var1, String var2) {
      if (var1.equals("mini_me")) {
         return MiniMe620.variant(var0, var2);
      } else if (!var1.equals("crab")) {
         return "";
      } else if (var2.equals("normal")) {
         return "";
      } else {
         return var2.equals("crab_scifi") ? "crab_scifi" : selected(var0, var1);
      }
   }

   static Pets608.Pet spec(UUID var0, String var1, String var2) {
      return variant(var0, var1, var2).equals("crab_scifi") ? cyber : Pets608.pets.get(var1);
   }

   static String display(UUID var0, String var1) {
      return spec(var0, var1, "").name();
   }

   static String label(PetVisual608.Body var0) {
      return var0.skin.equals("crab_scifi") ? cyber.name() : Pets608.pets.get(var0.id).name();
   }

   static boolean hasSkins(String var0) {
      return var0.equals("crab") || var0.equals("mini_me");
   }

   static ItemStack item(UUID var0, String var1, String var2) {
      if (var1.equals("mini_me")) {
         return MiniMe620.item(var0, var2);
      }

      if (!variant(var0, var1, var2).equals("crab_scifi")) {
         return Pets608.icon(var1);
      }

      ItemStack var3 = BeginnerItems577.named("PAPER", cyber.name());
      ItemMeta var4 = var3.getItemMeta();
      var4.setItemModel(NamespacedKey.minecraft("tpod/pets/crab_scifi"));
      var3.setItemMeta(var4);
      return var3;
   }

   static ItemStack button(Player var0, String var1) {
      if (var1.equals("mini_me")) {
         String var9 = MiniMe620.selected(var0.getUniqueId());
         ItemStack var10 = var9.equals("steve") ? BeginnerItems577.named("PAPER", " ") : MiniMe620.item(var0.getUniqueId(), var9);
         ItemMeta var4 = var10.getItemMeta();
         if (var9.equals("steve")) {
            var4.setItemModel(NamespacedKey.minecraft("tpod/pets/skin_scroll"));
         }

         var4.displayName(Pets608.text("&7Ausgewählter Skin: " + (var9.equals("steve") ? "&bStandard" : MiniSkin625.color(var9) + MiniSkin625.name(var9))));
         ArrayList var5 = new ArrayList();

         for (String var7 : MiniMe620.SKINS) {
            if (!var7.equals("steve")) {
               boolean var8 = MiniSkin625.owned(var0.getUniqueId(), var7);
               var5.add(
                  ((TextComponent)((TextComponent)Component.empty().append(Pets608.text(" &8• "))).append(MiniMe620.face(var7)))
                     .append(Pets608.text(" " + MiniSkin625.color(var7) + MiniSkin625.name(var7) + (var8 ? "" : " &7&o(Nicht im Besitz!)")))
               );
            }
         }

         var4.lore(var5);
         var4.setEnchantmentGlintOverride(false);
         var10.setItemMeta(var4);
         return var10;
      } else {
         if (!hasSkins(var1)) {
            return BeginnerItems577.named("BARRIER", "&cKeine Skins vorhanden");
         }

         ItemStack var2 = item(var0.getUniqueId(), var1, "crab_scifi");
         ItemMeta var3 = var2.getItemMeta();
         var3.displayName(Pets608.text("&bHaustier-Skins"));
         var3.lore(List.of(Pets608.text("&8▸ &7Klicke, um die Skins von"), Pets608.text("  &cCrusty &7anzusehen.")));
         var2.setItemMeta(var3);
         return var2;
      }
   }

   static void menu(Player var0, String var1) {
      if (var1.equals("mini_me")) {
         MiniMe620.menu(var0);
      } else {
         PetSkins609.Menu var2 = new PetSkins609.Menu(var0, var1);
         var2.inv = Bukkit.createInventory(var2, 27, MenuSkin557.label(Pets608.text("&8Haustier-Skins")));
         var2.inv.setItem(0, Pets608.model("crate_arrow_left", "&cZurück zum Haustier", List.of()));

         for (int var4 : List.of(11, 15)) {
            String var5 = var4 == 11 ? "normal" : "crab_scifi";
            ItemStack var6 = item(var0.getUniqueId(), var1, var5);
            ItemMeta var7 = var6.getItemMeta();
            String var8 = var4 == 11 ? Pets608.pets.get(var1).name() : cyber.name();
            var7.displayName(Pets608.text(var8));
            ArrayList var9 = new ArrayList();
            var9.add("&8▸ &7Ein Skin von &cCrusty&7.");
            var9.add("");
            if (!Pets608.unlocked(var0.getUniqueId(), var1)) {
               var9.add("&cCrusty ist noch nicht freigeschaltet!");
            } else if (selected(var0.getUniqueId(), var1).equals(var4 == 11 ? "" : "crab_scifi")) {
               var9.add("&aAktuell ausgewählt.");
            } else {
               var9.add("&8▸ &7Klicke, um diesen Skin auszuwählen.");
            }

            var9.add("");
            var9.add("&8[&bⓘ&8] &b&o*Rechtsklick* &7&ofür Vorschau");
            var7.lore(var9.stream().map(Pets608::text).toList());
            var6.setItemMeta(var7);
            var2.inv.setItem(var4, var6);
         }

         var0.openInventory(var2.inv);
      }
   }

   static void choose(Player var0, String var1, String var2) throws Exception {
      if (hasSkins(var1) && Pets608.unlocked(var0.getUniqueId(), var1)) {
         Pets608.set(var0.getUniqueId(), "pet-settings.skins." + var1, var2.equals("normal") ? null : "crab_scifi");
         PetVisual608.clear(var0.getUniqueId());
         PetSounds609.click(var0);
         Pets608.details(var0, var1);
      } else {
         Pets608.no(var0);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void click(InventoryClickEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof PetSkins609.Menu var2 && var1.getWhoClicked() instanceof Player var3) {
         var1.setCancelled(true);
         if (var2.owner.equals(var3.getUniqueId())
            && var1.getRawSlot() >= 0
            && var1.getClick() != ClickType.NUMBER_KEY
            && var1.getClick() != ClickType.DOUBLE_CLICK) {
            try {
               if (var1.getRawSlot() == 0) {
                  PetSounds609.click(var3);
                  Pets608.details(var3, var2.base);
               } else if (var1.getRawSlot() == 11 || var1.getRawSlot() == 15) {
                  String var7 = var1.getRawSlot() == 11 ? "normal" : "crab_scifi";
                  if (var1.isRightClick()) {
                     if (!Pets608.unlocked(var3.getUniqueId(), var2.base)) {
                        PetVisual608.preview(var3, var2.base, var7);
                     }
                  } else {
                     choose(var3, var2.base, var7);
                  }
               }
            } catch (Exception var5) {
               Pets608.error(var3, var5);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof PetSkins609.Menu) {
         var1.setCancelled(true);
      }
   }

   static void install(JsonObject var0) throws Exception {
      JsonObject var1 = var0.getAsJsonArray("skins").get(0).getAsJsonObject();
      JsonArray var2 = var1.getAsJsonArray("bounds");
      float var3 = var2.get(1).getAsJsonArray().get(0).getAsFloat();
      float var4 = var2.get(1).getAsJsonArray().get(1).getAsFloat();
      float var5 = (var2.get(0).getAsJsonArray().get(0).getAsFloat() + var2.get(0).getAsJsonArray().get(1).getAsFloat()) / 2.0F;
      float var6 = (var2.get(2).getAsJsonArray().get(0).getAsFloat() + var2.get(2).getAsJsonArray().get(1).getAsFloat()) / 2.0F;
      cyber = new Pets608.Pet(
         "crab_scifi", "&bCyber Crust", Pets608.strings(var1.getAsJsonArray("description")), List.of(), false, var3, Math.max(1.0F, var4 - var3), var5, var6
      );
      migrate();
      listener = new PetSkins609();
      Bukkit.getPluginManager().registerEvents(listener, Pets608.plugin);
   }

   static void migrate() throws Exception {
      YamlConfiguration var0 = LuxuryAccounts582.data;
      ConfigurationSection var1 = var0.getConfigurationSection("players");
      boolean var2 = false;
      if (var1 != null) {
         for (String var4 : var1.getKeys(false)) {
            String var5 = "players." + var4 + ".";
            List var6 = var0.getStringList(var5 + "pets");
            boolean var7 = var6.contains("crab_scifi");
            if (var7) {
               if (!var6.contains("crab") && var0.getConfigurationSection(var5 + "pet-info.crab_scifi") != null) {
                  var0.createSection(var5 + "pet-info.crab", var0.getConfigurationSection(var5 + "pet-info.crab_scifi").getValues(true));
               }

               LinkedHashSet var8 = new LinkedHashSet(var6);
               var8.remove("crab_scifi");
               var8.add("crab");
               var0.set(var5 + "pets", new ArrayList(var8));
               var0.set(var5 + "pet-settings.skins.crab", "crab_scifi");
               var2 = true;
            }

            for (String var9 : List.of("selected", "pet-settings.morph")) {
               if (var0.getString(var5 + var9, "").equals("crab_scifi")) {
                  var0.set(var5 + var9, "crab");
                  var0.set(var5 + "pet-settings.skins.crab", "crab_scifi");
                  var2 = true;
               }
            }

            ArrayList var11 = new ArrayList(var0.getStringList(var5 + "pet-settings.favorites"));
            if (var11.remove("crab_scifi")) {
               if (!var11.contains("crab")) {
                  var11.add("crab");
               }

               var0.set(var5 + "pet-settings.favorites", var11);
               var2 = true;
            }
         }
      }

      if (var2) {
         LuxuryAccounts582.save();
      }
   }

   static void close() {
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      cyber = null;
   }

   static class Menu implements InventoryHolder {
      Inventory inv;
      final UUID owner;
      final String base;

      Menu(Player var1, String var2) {
         this.owner = var1.getUniqueId();
         this.base = var2;
      }

      public Inventory getInventory() {
         return this.inv;
      }
   }
}
