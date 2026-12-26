package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.TabCompleteEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.plugin.Plugin;

public final class PermissionGuard377 implements Listener {
   private final Plugin plugin;
   private final Map<PermissionGuard377.UUIDKey, PermissionAttachment> chatColorAttachments = new HashMap<>();
   private static final List<String> ORDER_LOW_TO_HIGH = List.of(
      "spieler",
      "hero",
      "legend",
      "platin",
      "streamer",
      "youtuber",
      "builder",
      "jrsupporter",
      "supporter",
      "supporter+",
      "moderator",
      "moderator+",
      "developer",
      "admin",
      "op"
   );
   private static final Set<String> DEFAULT_FLOWER_RANKS = Set.of(
      "streamer", "youtuber", "builder", "jrsupporter", "supporter", "supporter+", "moderator", "moderator+", "developer", "admin", "op"
   );
   private static final String[] STANDARD_CHAT_CODES = new String[]{
      "0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "a", "b", "c", "d", "e", "f", "l", "m", "n", "o", "r"
   };

   public PermissionGuard377(Plugin var1) {
      this.plugin = var1;
      PermissionGuard377.Holder.PLUGIN = var1;

      try {
         var1.getServer().getScheduler().runTaskTimer(var1, () -> {
            for (Player var3x : var1.getServer().getOnlinePlayers()) {
               this.updateRankChatColorPermissions(var3x);
               this.sanitizeOpenInventory(var3x);
            }
         }, 2L, 20L);
      } catch (Throwable var3) {
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void onCommand(PlayerCommandPreprocessEvent var1) {
      String var2 = var1.getMessage();
      if (var2 != null) {
         String var3 = var2.trim().toLowerCase(Locale.ROOT);
         Player var4 = var1.getPlayer();
         if (!var3.equals("/fly") && !var3.startsWith("/fly ") && !var3.equals("/fl") && !var3.startsWith("/fl ")) {
            String var7 = rank(var4);
            if (var3.equals("/sign") || var3.startsWith("/sign ") || var3.equals("/signieren") || var3.startsWith("/signieren ")) {
               boolean var6 = var3.equals("/sign flower")
                  || var3.startsWith("/sign flower ")
                  || var3.equals("/signieren flower")
                  || var3.startsWith("/signieren flower ");
               if (var6) {
                  if (!this.flowerEligible(var4, var7)) {
                     var1.setCancelled(true);
                  }

                  return;
               }

               if (!atLeast(var7, "legend") && !var4.isOp()) {
                  var1.setCancelled(true);
                  return;
               }
            }

            if (isHeadCommand(var3) && !atLeast(var7, "legend") && !var4.isOp()) {
               var1.setCancelled(true);
            }
         } else {
            boolean var5 = var4.isOp() || var4.hasPermission("tpodcore.fly") || var4.hasPermission("tpodcore.admin") || var4.hasPermission("tpodcore.all");
            if (!var5) {
               var1.setCancelled(true);
               clearActionBar(var4);
            }
         }
      }
   }

   @EventHandler
   public void onCommands(PlayerCommandSendEvent var1) {
      Player var2 = var1.getPlayer();
      String var3 = rank(var2);
      Collection var4 = var1.getCommands();
      if (!atLeast(var3, "legend") && !var2.isOp()) {
         var4.remove("sign");
         var4.remove("signieren");
         var4.remove("skull");
         var4.remove("kopf");
         var4.remove("head");
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void onTab(TabCompleteEvent var1) {
      if (var1.getSender() instanceof Player var2) {
         String var6 = var1.getBuffer();
         if (var6 != null) {
            String var4 = var6.toLowerCase(Locale.ROOT);
            String var5 = rank(var2);
            if ((var4.startsWith("/sign ") || var4.startsWith("/signieren ")) && !this.flowerEligible(var2, var5)) {
               var1.getCompletions().removeIf(var0 -> var0.equalsIgnoreCase("flower") || var0.equalsIgnoreCase("blume"));
            }

            if (!atLeast(var5, "legend")
               && !var2.isOp()
               && (
                  var4.startsWith("/sign")
                     || var4.startsWith("/signieren")
                     || var4.startsWith("/head")
                     || var4.startsWith("/kopf")
                     || var4.startsWith("/skull")
               )) {
               var1.getCompletions().clear();
            }
         }
      }
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent var1) {
      Patch416Helper.onQuit(var1);
      Player var2 = var1.getPlayer();
      this.chatColorAttachments.remove(new PermissionGuard377.UUIDKey(var2));
   }

   private void updateRankChatColorPermissions(Player var1) {
      try {
         PermissionGuard377.UUIDKey var2 = new PermissionGuard377.UUIDKey(var1);
         PermissionAttachment var3 = this.chatColorAttachments.get(var2);
         if (var3 == null) {
            var3 = var1.addAttachment(this.plugin);
            this.chatColorAttachments.put(var2, var3);
         }

         String var4 = rank(var1);
         boolean var5 = var1.isOp() || atLeast(var4, "hero");

         for (String var9 : STANDARD_CHAT_CODES) {
            var3.setPermission("tpodcore.chatcolor." + var9, var5);
         }

         var3.setPermission("tpodcore.chatcolor.g", var1.isOp() || atLeast(var4, "hero"));
         var3.setPermission("tpodcore.chatcolor.h", var1.isOp() || atLeast(var4, "legend"));
         var3.setPermission("tpodcore.chatcolor.i", var1.isOp() || atLeast(var4, "legend"));
         var3.setPermission("tpodcore.chatcolor.j", var1.isOp() || atLeast(var4, "legend"));
         var3.setPermission("tpodcore.chatcolor.p", var1.isOp() || atLeast(var4, "platin"));
         var3.setPermission("tpodcore.chatcolor.q", var1.isOp() || atLeast(var4, "platin"));
      } catch (Throwable var10) {
      }
   }

   private void sanitizeOpenInventory(Player var1) {
      try {
         InventoryView var2 = var1.getOpenInventory();
         if (var2 == null) {
            return;
         }

         String var3 = strip(var2.getTitle()).trim().toLowerCase(Locale.ROOT);
         Inventory var4 = var2.getTopInventory();
         if (var4 == null) {
            return;
         }

         if (var3.contains("cooldowns")) {
            this.filterCooldownInventory(var1, var4);
         } else if (var3.contains("chatfarben")) {
            this.ensureAllSpecialChatColorsVisible(var1, var4);
         }
      } catch (Throwable var5) {
      }
   }

   private void filterCooldownInventory(Player var1, Inventory var2) {
      String var3 = rank(var1);
      boolean var4 = var1.isOp() || atLeast(var3, "legend");
      boolean var5 = this.flowerEligible(var1, var3);
      boolean var6 = var1.isOp() || atLeast(var3, "legend");
      boolean var7 = var1.isOp() || atLeast(var3, "platin");
      ArrayList var8 = new ArrayList();

      for (int var9 = 0; var9 < var2.getSize(); var9++) {
         ItemStack var10 = var2.getItem(var9);
         if (var10 != null) {
            String var11 = displayName(var10).toLowerCase(Locale.ROOT);
            boolean var12 = true;
            if (var11.equals("/sign")) {
               var12 = var4;
            } else if (var11.equals("/sign flower")) {
               var12 = var5;
            } else if (var11.equals("/kopf") || var11.equals("/head") || var11.equals("/skull")) {
               var12 = var6;
            } else if (var11.equals("/kopfvalue") || var11.equals("/headvalue") || var11.equals("/skullvalue")) {
               var12 = var7;
            }

            if (var12) {
               var8.add(var10);
            }
         }
      }

      for (int var13 = 0; var13 < var2.getSize(); var13++) {
         var2.setItem(var13, null);
      }

      for (int var14 = 0; var14 < var8.size() && var14 < var2.getSize(); var14++) {
         var2.setItem(var14, (ItemStack)var8.get(var14));
      }
   }

   private void ensureAllSpecialChatColorsVisible(Player var1, Inventory var2) {
      try {
         Object var3 = GuiSkin490.invoke(this.plugin.getClass().getMethod("getConfig"), this.plugin, new Object[0]);
         Method var4 = ChatColors249.class.getDeclaredMethod("addConfiguredItem", Object.class, Object.class, Object.class, String.class, boolean.class);
         var4.setAccessible(true);

         for (String var6 : List.of("g", "h", "i", "j", "p", "q", "s")) {
            try {
               GuiSkin490.invoke(var4, null, new Object[]{var3, var2, var1, var6, true});
            } catch (Throwable var8) {
            }
         }
      } catch (Throwable var9) {
      }
   }

   private boolean flowerEligible(Player var1, String var2) {
      if (var1.hasPermission("group.op")) {
         return true;
      }

      if ("jrsupporter".equalsIgnoreCase(var2)) {
         return false;
      }

      if (var1.isOp()) {
         return true;
      }

      try {
         Object var3 = GuiSkin490.invoke(this.plugin.getClass().getMethod("getConfig"), this.plugin, new Object[0]);
         Method var4 = var3.getClass().getMethod("getStringList", String.class);
         if (GuiSkin490.invoke(var4, var3, new Object[]{"cooldowns.sign-flower.eligible-ranks"}) instanceof List var6 && !var6.isEmpty()) {
            for (Object var8 : var6) {
               if (var8 != null && var2.equalsIgnoreCase(String.valueOf(var8))) {
                  return true;
               }
            }

            return false;
         }
      } catch (Throwable var9) {
      }

      return DEFAULT_FLOWER_RANKS.contains(var2);
   }

   private static String rank(Player var0) {
      if (var0.hasPermission("group.op")) {
         return "op";
      }

      try {
         String var1 = RankResolver314.resolve(var0);
         if (var1 == null) {
            return "spieler";
         }

         var1 = var1.toLowerCase(Locale.ROOT).trim();
         if (var1.equals("op")) {
            var1 = "op";
         }

         if (var1.equals("jr-sup")) {
            var1 = "jrsupporter";
         }

         return var1;
      } catch (Throwable var2) {
         return "spieler";
      }
   }

   private static boolean atLeast(String var0, String var1) {
      int var2 = ORDER_LOW_TO_HIGH.indexOf(var0);
      int var3 = ORDER_LOW_TO_HIGH.indexOf(var1);
      return var2 >= 0 && var3 >= 0 && var2 >= var3;
   }

   private static boolean isHeadCommand(String var0) {
      return var0.equals("/head")
         || var0.startsWith("/head ")
         || var0.equals("/kopf")
         || var0.startsWith("/kopf ")
         || var0.equals("/skull")
         || var0.startsWith("/skull ");
   }

   private static String displayName(ItemStack var0) {
      try {
         ItemMeta var1 = var0.getItemMeta();
         return var1 != null && var1.hasDisplayName() ? strip(var1.getDisplayName()).trim() : "";
      } catch (Throwable var2) {
         return "";
      }
   }

   private static String strip(String var0) {
      return var0 == null ? "" : var0.replaceAll("(?i)§[0-9A-FK-ORX]", "");
   }

   private static void clearActionBar(Player var0) {
      try {
         for (long var1 = 1L; var1 <= 4L; var1++) {
            Plugin var3 = PermissionGuard377.Holder.PLUGIN;
            if (var3 != null) {
               var3.getServer().getScheduler().runTaskLater(var3, () -> var0.sendActionBar(""), var1);
            }
         }
      } catch (Throwable var5) {
         try {
            var0.sendActionBar("");
         } catch (Throwable var4) {
         }
      }
   }

   private static final class Holder {
      static Plugin PLUGIN;
   }

   private static final class UUIDKey {
      final String value;

      UUIDKey(Player var1) {
         this.value = var1.getName().toLowerCase(Locale.ROOT);
      }

      @Override
      public boolean equals(Object var1) {
         return var1 instanceof PermissionGuard377.UUIDKey var2 && this.value.equals(var2.value);
      }

      @Override
      public int hashCode() {
         return this.value.hashCode();
      }
   }
}
