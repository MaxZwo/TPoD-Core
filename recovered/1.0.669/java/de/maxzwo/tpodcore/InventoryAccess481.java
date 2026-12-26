package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;

public final class InventoryAccess481 {
   private static boolean installed;
   private static final Map<UUID, InventoryAccess481.Editor> editors = new HashMap<>();
   private static final Map<UUID, InventoryAccess481.Chest> chests = new HashMap<>();

   private static int top(InventoryAccess481.Editor var0) {
      return var0.ender ? 27 : 45;
   }

   private static int count(InventoryAccess481.Editor var0) {
      return var0.ender ? 27 : 41;
   }

   private static Object targetInventory(InventoryAccess481.Editor var0) throws Exception {
      return call(var0.target, var0.ender ? "getEnderChest" : "getInventory");
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      return PlayerSystems479.call(var0, var1, var2);
   }

   private static Object stat(String var0, String var1, Object... var2) throws Exception {
      return PlayerSystems479.stat(var0, var1, var2);
   }

   private static UUID id(Object var0) throws Exception {
      return PlayerSystems479.id(var0);
   }

   private static void msg(Object var0, String var1) {
      PlayerSystems479.msg(var0, var1);
   }

   static boolean admin(Object var0) {
      return PlayerSystems479.rank(var0) >= 13;
   }

   public static void install(Object var0) throws Exception {
      if (!installed) {
         installed = true;

         for (String var1 : List.of("admininvsee", "enderchest", "adminenderchest")) {
            Object var3 = call(var0, "getCommand", var1);
            call(
               var3,
               "setExecutor",
               PlayerSystems479.proxy(
                  "org.bukkit.command.CommandExecutor",
                  (var1x, var2, var3x) -> var2.getName().equals("onCommand")
                     ? command(var3x[0], var1, (String[])var3x[3])
                     : PlayerSystems479.objectMethod(var1x, var2, var3x)
               )
            );
         }

         PlayerSystems479.event("org.bukkit.event.inventory.InventoryClickEvent", InventoryAccess481::click);
         PlayerSystems479.event("org.bukkit.event.inventory.InventoryDragEvent", InventoryAccess481::drag);
         PlayerSystems479.event("org.bukkit.event.inventory.InventoryCloseEvent", var0x -> {
            try {
               Object var1x = call(var0x, "getPlayer");
               Object var2 = call(var0x, "getInventory");
               InventoryAccess481.Editor var3x = editors.get(id(var1x));
               if (var3x != null && same(var2, var3x.inventory)) {
                  editors.remove(id(var1x));
                  if (var3x.ender) {
                     sound(var1x, false);
                  }
               }

               InventoryAccess481.Chest var4x = chests.get(id(var1x));
               if (var4x != null && same(var2, var4x.inventory)) {
                  chests.remove(id(var1x));
                  sound(var1x, false);
                  call(var4x.target, "saveData");
               }
            } catch (Exception var5) {
               PlayerSystems479.error(var5);
            }
         });
         PlayerSystems479.event("org.bukkit.event.player.PlayerQuitEvent", var0x -> {
            try {
               Object var1x = call(var0x, "getPlayer");

               for (InventoryAccess481.Editor var2 : new ArrayList<>(editors.values())) {
                  if (id(var1x).equals(id(var2.viewer)) || id(var1x).equals(id(var2.target))) {
                     close(var2);
                  }
               }

               for (InventoryAccess481.Chest var5 : new ArrayList<>(chests.values())) {
                  if (id(var1x).equals(id(var5.viewer)) || id(var1x).equals(id(var5.target))) {
                     call(var5.viewer, "closeInventory");
                  }
               }
            } catch (Exception var4x) {
               PlayerSystems479.error(var4x);
            }
         });
         PlayerSystems479.event(
            "org.bukkit.event.player.PlayerCommandSendEvent",
            var0x -> {
               try {
                  Object var1x = call(var0x, "getPlayer");
                  Collection var2 = (Collection)call(var0x, "getCommands");
                  var2.removeIf(
                     var1xx -> {
                        String var2x = var1xx.contains(":") ? var1xx.substring(var1xx.indexOf(58) + 1) : var1xx;
                        return Set.of("admininvsee", "admininventar", "adminenderchest", "adminec").contains(var2x) && !admin(var1x)
                           || Set.of("ec", "enderchest", "endertruhe").contains(var2x) && PlayerSystems479.rank(var1x) < RankRules485.minimum("enderchest", 1);
                     }
                  );
               } catch (Exception var3x) {
                  PlayerSystems479.error(var3x);
               }
            }
         );
         Object var4 = stat("org.bukkit.Bukkit", "getScheduler");
         Class.forName("org.bukkit.scheduler.BukkitScheduler")
            .getMethod("runTaskTimer", Class.forName("org.bukkit.plugin.Plugin"), Runnable.class, long.class, long.class)
            .invoke(var4, var0, InventoryAccess481::tick, 5L, 5L);
      }
   }

   private static boolean command(Object var0, String var1, String[] var2) {
      try {
         if (!Class.forName("org.bukkit.entity.Player").isInstance(var0)) {
            msg(var0, "&cDieser Befehl ist nur im Spiel verfügbar.");
            return true;
         }

         boolean var3 = !var1.equals("enderchest");
         if (var3 ? !admin(var0) : PlayerSystems479.rank(var0) < RankRules485.minimum("enderchest", 1)) {
            PlayerSystems479.villager(var0);
            return true;
         }

         if (var2.length != (var3 ? 1 : 0)) {
            msg(var0, "&cBenutze: &7'/" + var1 + (var3 ? " Spielername" : "") + "'");
            return true;
         }

         Object var4 = var3 ? OfflineInventory501.resolve(var0, var2[0]) : var0;
         if (var4 == null) {
            return true;
         }

         if (var1.equals("admininvsee")) {
            if (!PlayerSystems479.blockOwnInventory(var0, var4)) {
               openEditor(var0, var4, false);
            }

            return true;
         }

         if (OfflineInventory501.offline(var4)) {
            openEditor(var0, var4, true);
            sound(var0, true);
            return true;
         }

         Object var5 = call(var4, "getEnderChest");
         InventoryAccess481.Chest var6 = new InventoryAccess481.Chest(var0, var4, var5, var3);
         call(var0, "openInventory", var5);
         chests.put(id(var0), var6);
         sound(var0, true);
      } catch (Exception var7) {
         PlayerSystems479.error(var7);
         msg(var0, "&cDas Inventar konnte nicht geöffnet werden.");
      }

      return true;
   }

   private static void sound(Object var0, boolean var1) throws Exception {
      call(var0, "playSound", call(var0, "getLocation"), var1 ? "minecraft:block.ender_chest.open" : "minecraft:block.ender_chest.close", 0.5F, 1.0F);
   }

   private static boolean same(Object var0, Object var1) {
      return var0 == var1 || var0 != null && var0.equals(var1);
   }

   private static Object cloneItem(Object var0) throws Exception {
      return var0 == null ? null : call(var0, "clone");
   }

   private static void openEditor(Object var0, Object var1, boolean var2) throws Exception {
      Object[] var3 = new Object[1];
      Object var4 = PlayerSystems479.proxy(
         "org.bukkit.inventory.InventoryHolder",
         (var1x, var2x, var3x) -> var2x.getName().equals("getInventory") ? var3[0] : PlayerSystems479.objectMethod(var1x, var2x, var3x)
      );
      Object var5 = stat(
         "org.bukkit.Bukkit",
         "createInventory",
         var4,
         var2 ? 27 : 45,
         RankCommands.component(PlayerSystems479.simple(var1) + (var2 ? "§8's Enderchest" : "§8's Inventar"))
      );
      var3[0] = var5;
      InventoryAccess481.Editor var6 = new InventoryAccess481.Editor(var0, var1, var5, var2);
      editors.put(id(var0), var6);
      refresh(var6);
      call(var0, "openInventory", var5);
   }

   private static void refresh(InventoryAccess481.Editor var0) throws Exception {
      Object[] var1 = (Object[])call(targetInventory(var0), "getContents");

      for (int var2 = 0; var2 < top(var0); var2++) {
         call(var0.inventory, "setItem", var2, var2 < var1.length ? cloneItem(var1[var2]) : null);
      }
   }

   private static boolean empty(Object var0) throws Exception {
      return var0 == null || String.valueOf(call(var0, "getType")).equals("AIR") || ((Number)call(var0, "getAmount")).intValue() == 0;
   }

   private static boolean valid(InventoryAccess481.Editor var0) throws Exception {
      return editors.get(id(var0.viewer)) == var0
         && same(call(call(var0.viewer, "getOpenInventory"), "getTopInventory"), var0.inventory)
         && admin(var0.viewer)
         && OfflineInventory501.usable(var0.target)
         && !PlayerSystems479.samePlayer(var0.viewer, var0.target);
   }

   private static int bottomSlot(InventoryAccess481.Editor var0, int var1) {
      int var2 = var1 - top(var0);
      return var2 >= 0 && var2 < 27 ? var2 + 9 : (var2 >= 27 && var2 < 36 ? var2 - 27 : -1);
   }

   private static int amount(Object var0) throws Exception {
      return empty(var0) ? 0 : ((Number)call(var0, "getAmount")).intValue();
   }

   private static boolean similar(Object var0, Object var1) throws Exception {
      return !empty(var0) && !empty(var1) && Boolean.TRUE.equals(call(var0, "isSimilar", var1));
   }

   private static boolean equalStack(Object var0, Object var1) throws Exception {
      return empty(var0) && empty(var1) || similar(var0, var1) && amount(var0) == amount(var1);
   }

   private static Object sized(Object var0, int var1) throws Exception {
      if (var1 <= 0) {
         return null;
      }

      Object var2 = cloneItem(var0);
      call(var2, "setAmount", var1);
      return var2;
   }

   private static Object[] snapshot(Object var0) throws Exception {
      Object[] var1 = (Object[])call(var0, "getContents");
      Object[] var2 = new Object[41];

      for (int var3 = 0; var3 < Math.min(41, var1.length); var3++) {
         var2[var3] = cloneItem(var1[var3]);
      }

      return var2;
   }

   private static int insert(Object[] var0, Object var1, int var2, int[] var3) throws Exception {
      int var4 = var2;
      int var5 = ((Number)call(var1, "getMaxStackSize")).intValue();

      for (int var6 = 0; var6 < 2; var6++) {
         int[] var10 = var3;
         int var9 = var3.length;

         for (int var8 = 0; var8 < var9; var8++) {
            int var7 = var10[var8];
            Object var11 = var0[var7];
            if (var6 == 0 ? similar(var11, var1) : empty(var11)) {
               int var12 = amount(var11);
               int var13 = Math.min(var4, Math.max(0, var5 - var12));
               if (var13 > 0) {
                  var0[var7] = sized(var1, var12 + var13);
                  var4 -= var13;
               }

               if (var4 == 0) {
                  return 0;
               }
            }
         }
      }

      return var4;
   }

   private static int[] targetSlots(InventoryAccess481.Editor var0) {
      int[] var1 = new int[var0.ender ? 27 : 36];
      int var2 = 0;

      while (var2 < var1.length) {
         var1[var2] = var2++;
      }

      return var1;
   }

   private static int[] slots(boolean var0) {
      int[] var1 = new int[36];

      for (int var2 = 0; var2 < 36; var2++) {
         var1[var2] = var0 ? (var2 < 9 ? 8 - var2 : 44 - var2) : var2;
      }

      return var1;
   }

   private static void click(Object var0) {
      try {
         Object var1 = call(var0, "getWhoClicked");
         InventoryAccess481.Editor var2 = editors.get(id(var1));
         if (var2 == null || !same(call(call(var0, "getView"), "getTopInventory"), var2.inventory)) {
            return;
         }

         int var3 = ((Number)call(var0, "getRawSlot")).intValue();
         String var4 = String.valueOf(call(var0, "getClick"));
         if (var3 >= top(var2) && var3 < top(var2) + 36 && (var4.equals("LEFT") || var4.equals("RIGHT"))) {
            return;
         }

         call(var0, "setCancelled", true);
         if (var3 < 0 || var3 >= top(var2) + 36 || var3 >= count(var2) && var3 < top(var2)) {
            return;
         }

         int var5 = var4.equals("NUMBER_KEY") ? ((Number)call(var0, "getHotbarButton")).intValue() : -1;
         PlayerSystems479.later(() -> {
            try {
               if (!valid(var2)) {
                  close(var2);
                  return;
               }

               InventoryAccess481.Change var5x;
               label112: {
                  int var6x;
                  Object[] var7;
                  label117: {
                     var5x = new InventoryAccess481.Change(var2);
                     var6x = var3 < top(var2) ? var3 : bottomSlot(var2, var3);
                     var7 = var3 < top(var2) ? var5x.targetItems : var5x.viewerItems;
                     String var8 = var4;
                     switch (var4.hashCode()) {
                        case -1846654524:
                           if (!var8.equals("SHIFT_LEFT")) {
                              return;
                           }
                           break label117;
                        case -1406054433:
                           if (!var8.equals("SHIFT_RIGHT")) {
                              return;
                           }
                           break label117;
                        case -815458414:
                           if (!var8.equals("SWAP_OFFHAND")) {
                              return;
                           }
                           break;
                        case 2332679:
                           if (var8.equals("LEFT")) {
                              return;
                           }

                           return;
                        case 77974012:
                           if (var8.equals("RIGHT")) {
                              return;
                           }

                           return;
                        case 94196809:
                           if (!var8.equals("NUMBER_KEY")) {
                              return;
                           }
                           break;
                        case 312590202:
                           if (var8.equals("DOUBLE_CLICK")) {
                              collect(var5x);
                              break label112;
                           }

                           return;
                        default:
                           return;
                     }

                     int var9 = var4.equals("SWAP_OFFHAND") ? 40 : var5;
                     if (var9 >= 0 && (var9 <= 8 || var9 == 40)) {
                        Object var10 = var7[var6x];
                        var7[var6x] = var5x.viewerItems[var9];
                        var5x.viewerItems[var9] = var10;
                        break label112;
                     }

                     return;
                  }

                  Object var14 = var7[var6x];
                  if (empty(var14)) {
                     return;
                  }

                  Object[] var15 = var3 < top(var2) ? var5x.viewerItems : var5x.targetItems;
                  int var11 = insert(var15, var14, amount(var14), var3 < top(var2) ? slots(true) : targetSlots(var2));
                  var7[var6x] = sized(var14, var11);
               }

               var5x.commit();
               refresh(var2);
            } catch (Exception var13) {
               PlayerSystems479.error(var13);
               msg(var1, "&cDie Inventaraktion konnte nicht ausgeführt werden.");

               try {
                  if (OfflineInventory501.offline(var2.target)) {
                     close(var2);
                  } else {
                     refresh(var2);
                  }
               } catch (Exception var12) {
               }
            }
         });
      } catch (Exception var6) {
         PlayerSystems479.error(var6);
      }
   }

   private static void basic(InventoryAccess481.Change var0, Object[] var1, int var2, boolean var3) throws Exception {
      Object var4 = var1[var2];
      Object var5 = var0.cursor;
      if (empty(var5)) {
         if (empty(var4)) {
            return;
         }

         int var6 = var3 ? (amount(var4) + 1) / 2 : amount(var4);
         var0.cursor = sized(var4, var6);
         var1[var2] = sized(var4, amount(var4) - var6);
      } else if (empty(var4)) {
         int var8 = var3 ? 1 : amount(var5);
         var1[var2] = sized(var5, var8);
         var0.cursor = sized(var5, amount(var5) - var8);
      } else if (similar(var4, var5)) {
         int var9 = ((Number)call(var4, "getMaxStackSize")).intValue();
         int var7 = Math.min(var3 ? 1 : amount(var5), Math.max(0, var9 - amount(var4)));
         var1[var2] = sized(var4, amount(var4) + var7);
         var0.cursor = sized(var5, amount(var5) - var7);
      } else {
         var1[var2] = var5;
         var0.cursor = var4;
      }
   }

   private static void collect(InventoryAccess481.Change var0) throws Exception {
      if (!empty(var0.cursor)) {
         int var1 = ((Number)call(var0.cursor, "getMaxStackSize")).intValue();
         int var2 = amount(var0.cursor);

         for (int var3 = 0; var3 < 2; var3++) {
            Object[][] var7;
            int var6 = (var7 = new Object[][]{var0.targetItems, var0.viewerItems}).length;

            for (int var5 = 0; var5 < var6; var5++) {
               Object[] var4 = var7[var5];

               for (int var8 = 0; var8 < (var4 == var0.targetItems ? count(var0.edit) : 36) && var2 < var1; var8++) {
                  Object var9 = var4[var8];
                  if (similar(var9, var0.cursor) && (var3 != 0 || amount(var9) != var1) && (var3 != 1 || amount(var9) >= var1)) {
                     int var10 = Math.min(var1 - var2, amount(var9));
                     var2 += var10;
                     var4[var8] = sized(var9, amount(var9) - var10);
                  }
               }
            }
         }

         var0.cursor = sized(var0.cursor, var2);
      }
   }

   private static void drag(Object var0) {
      try {
         Object var1 = call(var0, "getWhoClicked");
         InventoryAccess481.Editor var2 = editors.get(id(var1));
         if (var2 == null || !same(call(call(var0, "getView"), "getTopInventory"), var2.inventory)) {
            return;
         }

         Set var3 = (Set)call(var0, "getRawSlots");
         if (var3.stream().noneMatch(var1x -> var1x < top(var2))) {
            return;
         }

         call(var0, "setCancelled", true);
         Object var4 = cloneItem(call(var0, "getOldCursor"));
         Map var5 = (Map)call(var0, "getNewItems");
         LinkedHashMap var6 = new LinkedHashMap();
         LinkedHashMap var7 = new LinkedHashMap();

         for (Entry var8 : var5.entrySet()) {
            int var10 = (Integer)var8.getKey();
            if (var10 < 0 || var10 >= top(var2) + 36 || var10 >= count(var2) && var10 < top(var2)) {
               return;
            }

            var6.put(var10, cloneItem(var8.getValue()));
            var7.put(
               var10,
               cloneItem(var10 < top(var2) ? call(var2.inventory, "getItem", var10) : call(call(var1, "getInventory"), "getItem", bottomSlot(var2, var10)))
            );
         }

         PlayerSystems479.later(() -> {
            try {
               if (!valid(var2)) {
                  close(var2);
                  return;
               }

               InventoryAccess481.Change var5x = new InventoryAccess481.Change(var2);
               if (!equalStack(var5x.cursor, var4)) {
                  return;
               }

               int var6x = 0;

               for (Entry var7x : var6.entrySet()) {
                  int var9 = (Integer)var7x.getKey();
                  int var10x = var9 < top(var2) ? var9 : bottomSlot(var2, var9);
                  Object[] var11x = var9 < top(var2) ? var5x.targetItems : var5x.viewerItems;
                  Object var12 = var7x.getValue();
                  Object var13 = var11x[var10x];
                  if (equalStack(var13, var7.get(var9)) && similar(var12, var5x.cursor) && (empty(var13) || similar(var13, var12))) {
                     int var14 = amount(var12) - amount(var13);
                     int var15 = ((Number)call(var12, "getMaxStackSize")).intValue();
                     if (var14 >= 0 && amount(var12) <= var15) {
                        var6x += var14;
                        if (var6x > amount(var5x.cursor)) {
                           return;
                        }

                        var11x[var10x] = var12;
                        continue;
                     }

                     return;
                  }

                  return;
               }

               var5x.cursor = sized(var5x.cursor, amount(var5x.cursor) - var6x);
               var5x.commit();
               refresh(var2);
            } catch (Exception var17) {
               PlayerSystems479.error(var17);
               msg(var1, "&cDie Inventaraktion konnte nicht ausgeführt werden.");

               try {
                  if (OfflineInventory501.offline(var2.target)) {
                     close(var2);
                  } else {
                     refresh(var2);
                  }
               } catch (Exception var16) {
               }
            }
         });
      } catch (Exception var11) {
         PlayerSystems479.error(var11);
      }
   }

   private static void close(InventoryAccess481.Editor var0) throws Exception {
      editors.remove(id(var0.viewer));
      if (same(call(call(var0.viewer, "getOpenInventory"), "getTopInventory"), var0.inventory)) {
         call(var0.viewer, "closeInventory");
      }
   }

   private static void tick() {
      for (InventoryAccess481.Editor var0 : new ArrayList<>(editors.values())) {
         try {
            if (!admin(var0.viewer) || !OfflineInventory501.usable(var0.target) || !Boolean.TRUE.equals(call(var0.viewer, "isOnline"))) {
               close(var0);
            } else if (!same(call(call(var0.viewer, "getOpenInventory"), "getTopInventory"), var0.inventory)) {
               editors.remove(id(var0.viewer));
            } else {
               refresh(var0);
            }
         } catch (Exception var4) {
            PlayerSystems479.error(var4);
         }
      }

      for (InventoryAccess481.Chest var5 : new ArrayList<>(chests.values())) {
         try {
            if (var5.admin ? !admin(var5.viewer) : PlayerSystems479.rank(var5.viewer) < RankRules485.minimum("enderchest", 1)) {
               call(var5.viewer, "closeInventory");
            }
         } catch (Exception var3) {
            PlayerSystems479.error(var3);
         }
      }
   }

   private static final class Change {
      final InventoryAccess481.Editor edit;
      final Object target;
      final Object viewer;
      final Object[] oldTarget;
      final Object[] oldViewer;
      final Object[] targetItems;
      final Object[] viewerItems;
      final Object oldCursor;
      Object cursor;

      Change(InventoryAccess481.Editor var1) throws Exception {
         this.edit = var1;
         this.target = InventoryAccess481.targetInventory(var1);
         this.viewer = InventoryAccess481.call(var1.viewer, "getInventory");
         this.oldTarget = InventoryAccess481.snapshot(this.target);
         this.oldViewer = InventoryAccess481.snapshot(this.viewer);
         this.targetItems = (Object[])this.oldTarget.clone();
         this.viewerItems = (Object[])this.oldViewer.clone();
         this.oldCursor = InventoryAccess481.cloneItem(InventoryAccess481.call(var1.viewer, "getItemOnCursor"));
         this.cursor = InventoryAccess481.cloneItem(this.oldCursor);
      }

      void commit() throws Exception {
         ArrayList var1 = new ArrayList();
         boolean var2 = false;

         try {
            Object[][] var3 = new Object[][]{this.oldTarget, this.oldViewer};
            Object[][] var12 = new Object[][]{this.targetItems, this.viewerItems};
            Object[] var13 = new Object[]{this.target, this.viewer};

            for (int var6 = 0; var6 < 2; var6++) {
               for (int var7 = 0; var7 < (var6 == 0 ? InventoryAccess481.count(this.edit) : 41); var7++) {
                  if (!InventoryAccess481.equalStack(var3[var6][var7], var12[var6][var7])) {
                     var1.add(new int[]{var6, var7});
                     InventoryAccess481.call(var13[var6], "setItem", var7, InventoryAccess481.cloneItem(var12[var6][var7]));
                  }
               }
            }

            if (!InventoryAccess481.equalStack(this.oldCursor, this.cursor)) {
               var2 = true;
               InventoryAccess481.call(this.edit.viewer, "setItemOnCursor", InventoryAccess481.cloneItem(this.cursor));
            }

            InventoryAccess481.call(this.edit.target, "saveData");
         } catch (Exception var11) {
            for (int var4 = var1.size() - 1; var4 >= 0; var4--) {
               int[] var5 = (int[])var1.get(var4);

               try {
                  InventoryAccess481.call(
                     var5[0] == 0 ? this.target : this.viewer,
                     "setItem",
                     var5[1],
                     InventoryAccess481.cloneItem(var5[0] == 0 ? this.oldTarget[var5[1]] : this.oldViewer[var5[1]])
                  );
               } catch (Exception var9) {
                  PlayerSystems479.error(var9);
               }
            }

            if (var2) {
               try {
                  InventoryAccess481.call(this.edit.viewer, "setItemOnCursor", this.oldCursor);
               } catch (Exception var8) {
                  PlayerSystems479.error(var8);
               }
            }

            throw var11;
         }

         try {
            InventoryAccess481.call(this.edit.viewer, "saveData");
         } catch (Exception var10) {
            PlayerSystems479.error(var10);
         }
      }
   }

   private record Chest(Object viewer, Object target, Object inventory, boolean admin) {
   }

   private record Editor(Object viewer, Object target, Object inventory, boolean ender) {
   }
}
