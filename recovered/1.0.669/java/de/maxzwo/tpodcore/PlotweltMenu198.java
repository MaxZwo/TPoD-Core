package de.maxzwo.tpodcore;

import de.maxzwo.befehleregeln.util.HeadUtil;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

public final class PlotweltMenu198 implements Listener, CommandExecutor {
   private static final String INFO_HEAD = "eyJ0ZXh0dHVyZXMiOnsic0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9iYWRjMDQ4YTdjZTc4ZjdkYWQ3MmEwN2RhMjdkODVjMDkxNjg4MWU1NTIyZWVlZDFlM2RhZjIxN2EzOGMxYSJ9fX0=";
   private static final String PLOT_HEAD = "eyJ0ZXh0dHVyZXMiOnsic0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9jZjdjZGVlZmM2ZDM3ZmVjYWI2NzZjNTg0YmY2MjA4MzJhYWFjODUzNzVlOWZjYmZmMjczNzI0OTJkNjlmIn19fQ==";
   private static final String TITLE = "        §8Wähle eine Plotwelt...";
   private static JavaPlugin plugin;
   private static PlotweltMenu198 instance;

   private PlotweltMenu198() {
   }

   public static void start(Object var0) {
      try {
         if (!(var0 instanceof JavaPlugin var1)) {
            throw new IllegalArgumentException("Plugin ist kein JavaPlugin");
         }

         plugin = var1;
         instance = new PlotweltMenu198();
         if (plugin.getCommand("plotwelt") != null) {
            plugin.getCommand("plotwelt").setExecutor(instance);
         }

         Bukkit.getPluginManager().registerEvents(instance, plugin);
         patchPlotPortals();
         log("[198] Plotwelt-Menü aktiv (direkter Bukkit-Listener, Lore-Fix).");
      } catch (Throwable var2) {
         log("[198] Start fehlgeschlagen: " + root(var2));
      }
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var1 instanceof Player var5) {
         try {
            openMenu(var5);
         } catch (Throwable var7) {
            String var9 = FriendChat482.string(var1, "§cDas Plotwelt-Menü konnte nicht geöffnet werden.");
            String var8 = "§cDas Plotwelt-Menü konnte nicht geöffnet werden.";
            var1.sendMessage(var9);
            log("[198] openMenu: " + root(var7));
         }

         return true;
      } else {
         String var10003 = FriendChat482.string(var1, "§cDieser Befehl kann nur als Spieler benutzt werden.");
         String var10002 = "§cDieser Befehl kann nur als Spieler benutzt werden.";
         var1.sendMessage(var10003);
         return true;
      }
   }

   private boolean ours(InventoryView var1) {
      if (var1 == null) {
         return false;
      }

      try {
         Inventory var2 = var1.getTopInventory();
         if (var2 != null && var2.getHolder() instanceof PlotweltMenu198.PlotHolder) {
            return true;
         }
      } catch (Throwable var3) {
      }

      try {
         String var5 = var1.getTitle();
         return var5 != null && var5.contains("Wähle eine Plotwelt...");
      } catch (Throwable var4) {
         return false;
      }
   }

   @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
   public void onClickLowest(InventoryClickEvent var1) {
      if (this.ours(var1.getView())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
   public void onClickHighest(InventoryClickEvent var1) {
      if (this.ours(var1.getView())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = false)
   public void onClickMonitor(InventoryClickEvent var1) {
      if (this.ours(var1.getView())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
   public void onCreativeLowest(InventoryCreativeEvent var1) {
      if (this.ours(var1.getView())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = false)
   public void onCreativeMonitor(InventoryCreativeEvent var1) {
      if (this.ours(var1.getView())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
   public void onDragLowest(InventoryDragEvent var1) {
      if (this.ours(var1.getView())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = false)
   public void onDragMonitor(InventoryDragEvent var1) {
      if (this.ours(var1.getView())) {
         var1.setCancelled(true);
      }
   }

   private static void openMenu(Player var0) {
      PlotweltMenu198.PlotHolder var1 = new PlotweltMenu198.PlotHolder();
      Inventory var2 = Bukkit.createInventory(var1, 45, "        §8Wähle eine Plotwelt...");
      var1.inventory = var2;
      ItemStack var3 = infoHead(
         "§aKleine Plotwelten",
         Arrays.asList(
            "§8• §fGröße der Grundstücke:",
            "§8  ▸ §e§o30x30 Blöcke",
            "§8• §fPreis pro Grundstück:",
            "§8  ▸ §e§o25.000 ⛂",
            "§8• §fPreis pro Merge:",
            "§8  ▸ §e§o5.000 ⛂",
            "§8• §fPreis pro Unmerge:",
            "§8  ▸ §a§o0 ⛂",
            "§8• §fMerge Limit:",
            "§8  ▸ §a§o30 Plots"
         )
      );
      ItemStack var4 = infoHead(
         "§eGroße Plotwelten",
         Arrays.asList(
            "§8• §fGröße der Grundstücke:",
            "§8  ▸ §e§o60x60 Blöcke",
            "§8• §fPreis pro Grundstück:",
            "§8  ▸ §e§o100.000 ⛂",
            "§8• §fPreis pro Merge:",
            "§8  ▸ §e§o20.000 ⛂",
            "§8• §fPreis pro Unmerge:",
            "§8  ▸ §a§o0 ⛂",
            "§8• §fMerge Limit:",
            "§8  ▸ §a§o30 Plots"
         )
      );
      ItemStack var5 = simple(Material.GREEN_STAINED_GLASS_PANE, "§r", true);
      ItemStack var6 = textured(
         "eyJ0ZXh0dHVyZXMiOnsic0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9jZjdjZGVlZmM2ZDM3ZmVjYWI2NzZjNTg0YmY2MjA4MzJhYWFjODUzNzVlOWZjYmZmMjczNzI0OTJkNjlmIn19fQ==",
         null,
         Collections.emptyList(),
         true
      );
      ItemStack var7 = simple(Material.PLAYER_HEAD, "§r", true);
      var2.setItem(9, var3);
      var2.setItem(10, var5.clone());

      for (int var8 = 11; var8 <= 14; var8++) {
         var2.setItem(var8, var6.clone());
      }

      for (int var9 = 18; var9 <= 26; var9++) {
         var2.setItem(var9, var5.clone());
      }

      var2.setItem(27, var4);
      var2.setItem(28, var5.clone());

      for (int var10 = 29; var10 <= 32; var10++) {
         var2.setItem(var10, var7.clone());
      }

      var0.openInventory(var2);
   }

   private static ItemStack infoHead(String var0, List<String> var1) {
      ItemStack var2 = textured(
         "eyJ0ZXh0dHVyZXMiOnsic0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9iYWRjMDQ4YTdjZTc4ZjdkYWQ3MmEwN2RhMjdkODVjMDkxNjg4MWU1NTIyZWVlZDFlM2RhZjIxN2EzOGMxYSJ9fX0=",
         var0,
         var1,
         false
      );
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.setDisplayName(var0);
         var3.setLore(new ArrayList(var1));
         setHideTooltip(var3, false);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private static ItemStack textured(String var0, String var1, List<String> var2, boolean var3) {
      String var4 = decodeTextureUrl(var0);
      ItemStack var5 = HeadUtil.createHeadFromTextureUrl(var4);
      ItemMeta var6 = var5.getItemMeta();
      if (var6 != null) {
         if (var1 != null) {
            var6.setDisplayName(var1);
         }

         if (var2 != null && !var2.isEmpty()) {
            var6.setLore(new ArrayList(var2));
         }

         setHideTooltip(var6, var3);
         var5.setItemMeta(var6);
      }

      return var5;
   }

   private static ItemStack simple(Material var0, String var1, boolean var2) {
      ItemStack var3 = new ItemStack(var0);
      ItemMeta var4 = var3.getItemMeta();
      if (var4 != null) {
         if (var1 != null) {
            var4.setDisplayName(var1);
         }

         setHideTooltip(var4, var2);
         var3.setItemMeta(var4);
      }

      return (ItemStack)GuiSkin490.icon(var3, "de/maxzwo/tpodcore/PlotweltMenu198", -1);
   }

   private static void setHideTooltip(ItemMeta var0, boolean var1) {
      try {
         GuiSkin490.invoke(var0.getClass().getMethod("setHideTooltip", boolean.class), var0, new Object[]{var1});
      } catch (Throwable var3) {
      }
   }

   private static String decodeTextureUrl(String var0) {
      try {
         String var1 = new String(Base64.getDecoder().decode(var0), StandardCharsets.UTF_8);
         int var2 = var1.indexOf("\"url\":\"");
         if (var2 < 0) {
            return "";
         }

         var2 += 7;
         int var3 = var1.indexOf(34, var2);
         if (var3 < 0) {
            return "";
         }

         String var4 = var1.substring(var2, var3);
         return var4.replace("texttures.minecraft.net", "textures.minecraft.net")
            .replace("/textture/", "/texture/")
            .replace("http://textures.minecraft.net/", "https://textures.minecraft.net/");
      } catch (Throwable var5) {
         return "";
      }
   }

   private static void patchPlotPortals() {
      try {
         File var0 = new File(plugin.getDataFolder(), "portals.yml");
         if (var0.isFile()) {
            String var1 = Files.readString(var0.toPath(), StandardCharsets.UTF_8);
            String var2 = var1.replace("zmenu open zmenu:CBMenu", "plotwelt");
            if (!var2.equals(var1)) {
               Files.writeString(var0.toPath(), var2, StandardCharsets.UTF_8);
            }
         }

         Field var4 = findField(plugin.getClass(), "portals");
         if (var4 != null) {
            var4.setAccessible(true);
            Object var5 = var4.get(plugin);
            if (var5 != null) {
               GuiSkin490.invoke(var5.getClass().getMethod("reload"), var5, new Object[0]);
            }
         }
      } catch (Throwable var3) {
         log("[198] Portal-Patch: " + root(var3));
      }
   }

   private static Field findField(Class<?> var0, String var1) {
      for (Class var2 = var0; var2 != null; var2 = var2.getSuperclass()) {
         try {
            return var2.getDeclaredField(var1);
         } catch (NoSuchFieldException var4) {
         }
      }

      return null;
   }

   private static void log(String var0) {
      try {
         Logger var1 = plugin == null ? Logger.getLogger("TPoD-Core") : plugin.getLogger();
         var1.info(var0);
      } catch (Throwable var2) {
      }
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null && var1.getCause() != var1) {
         var1 = var1.getCause();
      }

      return String.valueOf(var1);
   }

   private static final class PlotHolder implements InventoryHolder {
      private Inventory inventory;

      public Inventory getInventory() {
         return this.inventory;
      }
   }
}
