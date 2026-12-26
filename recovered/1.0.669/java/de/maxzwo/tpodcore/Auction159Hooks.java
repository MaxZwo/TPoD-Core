package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Auction159Hooks {
   private Auction159Hooks() {
   }

   private static Object field(Object var0, String var1) {
      try {
         Field var2 = var0.getClass().getDeclaredField(var1);
         var2.setAccessible(true);
         return var2.get(var0);
      } catch (Throwable var3) {
         return null;
      }
   }

   private static Object invoke(Object var0, String var1, Object... var2) {
      var2 = FriendChat482.before(var0, var1, var2);

      try {
         for (Method var6 : var0.getClass().getMethods()) {
            if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length) {
               var6.setAccessible(true);
               return GuiSkin490.invoke(var6, var0, var2);
            }
         }
      } catch (Throwable var8) {
      }

      try {
         for (Method var13 : var0.getClass().getDeclaredMethods()) {
            if (var13.getName().equals(var1) && var13.getParameterCount() == var2.length) {
               var13.setAccessible(true);
               return GuiSkin490.invoke(var13, var0, var2);
            }
         }
      } catch (Throwable var7) {
      }

      return null;
   }

   private static Object invokeDeclared(Object var0, String var1, Object... var2) {
      var2 = FriendChat482.before(var0, var1, var2);

      try {
         for (Method var6 : var0.getClass().getDeclaredMethods()) {
            if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length) {
               var6.setAccessible(true);
               return GuiSkin490.invoke(var6, var0, var2);
            }
         }
      } catch (Throwable var7) {
      }

      return null;
   }

   private static Object cfg(Object var0) {
      Object var1 = field(var0, "plugin");
      return var1 == null ? null : invoke(var1, "getConfig");
   }

   private static int getInt(Object var0, String var1, int var2) {
      Object var3 = invoke(var0, "getInt", var1, var2);
      return var3 instanceof Number ? ((Number)var3).intValue() : var2;
   }

   private static String getStr(Object var0, String var1, String var2) {
      Object var3 = invoke(var0, "getString", var1, var2);
      return var3 == null ? var2 : String.valueOf(var3);
   }

   private static void set(Object var0, String var1, Object var2) {
      invoke(var0, "set", var1, var2);
   }

   private static Map<Object, Object> map(Object var0, String var1) {
      Object var2 = field(var0, var1);
      return var2 instanceof Map ? (Map)var2 : null;
   }

   private static Object uuid(Object var0) {
      return invoke(var0, "getUniqueId");
   }

   private static void sound(Object var0, Object var1, String var2, String var3, float var4, float var5) {
      try {
         Object var6 = cfg(var0);
         String var7 = getStr(var6, "auction.sounds." + var2 + ".sound", var3);
         double var8 = Double.parseDouble(
            String.valueOf(Optional.ofNullable(invoke(var6, "getDouble", "auction.sounds." + var2 + ".volume", (double)var4)).orElse((double)var4))
         );
         double var10 = Double.parseDouble(
            String.valueOf(Optional.ofNullable(invoke(var6, "getDouble", "auction.sounds." + var2 + ".pitch", (double)var5)).orElse((double)var5))
         );
         Class var12 = Class.forName("org.bukkit.Sound", true, var1.getClass().getClassLoader());
         Enum var13 = Enum.valueOf(var12.asSubclass(Enum.class), var7);
         Object var14 = invoke(var1, "getLocation");

         for (Method var18 : var1.getClass().getMethods()) {
            if (var18.getName().equals("playSound") && var18.getParameterCount() == 4) {
               GuiSkin490.invoke(var18, var1, new Object[]{var14, var13, (float)var8, (float)var10});
               break;
            }
         }
      } catch (Throwable var19) {
      }
   }

   private static void click(Object var0, Object var1) {
      sound(var0, var1, "click", "BLOCK_WOODEN_BUTTON_CLICK_ON", 0.16F, 1.0F);
   }

   private static void selected(Object var0, Object var1) {
      sound(var0, var1, "selected", "ENTITY_VILLAGER_NO", 0.28F, 1.65F);
   }

   private static void call(Object var0, String var1, Object... var2) {
      invokeDeclared(var0, var1, var2);
   }

   private static int slot(Object var0, String var1, String var2, int var3) {
      return getInt(var0, var1 + var2 + ".Slot", var3);
   }

   public static void migrate(Object var0) {
      try {
         Object var1 = cfg(var0);
         if (var1 == null) {
            return;
         }

         set(var1, "auction.menus.open-all.items.food.Title", "&cEssen &8<&c%count% Auktionen&8>");
         set(var1, "auction.menus.open-all.items.sort.Item", "ANVIL");
         set(var1, "auction.menus.open-main.glass.material", "ORANGE_STAINED_GLASS_PANE");
         set(var1, "auction.menus.open-all.glass.material", "ORANGE_STAINED_GLASS_PANE");
         set(var1, "auction.menus.open-history.glass.material", "ORANGE_STAINED_GLASS_PANE");
         set(var1, "auction.menus.open-own.glass.active", "LIGHT_BLUE_STAINED_GLASS_PANE");
         set(var1, "auction.menus.open-own.glass.expired", "YELLOW_STAINED_GLASS_PANE");
         set(var1, "auction.menus.open-own.glass.sold", "LIME_STAINED_GLASS_PANE");
         set(var1, "auction.menus.open-own.glass.deleted", "RED_STAINED_GLASS_PANE");
         set(var1, "auction.sounds.click.sound", "BLOCK_WOODEN_BUTTON_CLICK_ON");
         set(var1, "auction.sounds.click.volume", 0.16);
         set(var1, "auction.sounds.click.pitch", 1.0);
         set(var1, "auction.sounds.selected.sound", "ENTITY_VILLAGER_NO");
         set(var1, "auction.sounds.selected.volume", 0.28);
         set(var1, "auction.sounds.selected.pitch", 1.65);
         set(var1, "auction.sounds.upgrade.sound", "BLOCK_NOTE_BLOCK_PLING");
         set(var1, "auction.sounds.upgrade.volume", 0.5);
         set(var1, "auction.sounds.upgrade.pitch", 1.6);
         set(var1, "auction.menus.open-own.items.active.Lore", List.of("&8► &fHier sind alle deine Auktionen,", "   &fdie im Moment noch laufen."));
         set(var1, "auction.menus.open-own.items.expired.Lore", List.of("&8► &fHier sind alle deine Auktionen,", "   &fdie abgelaufen sind."));
         set(var1, "auction.menus.open-own.items.sold.Lore", List.of("&8► &fHier sind alle deine Auktionen,", "   &fdie gekauft wurden."));
         set(var1, "auction.menus.open-own.items.deleted.Lore", List.of("&8► &fHier sind alle deine Auktionen,", "   &fdie von Teamlern gelöscht wurden."));
         set(var1, "config-version", 29);
         Object var2 = field(var0, "plugin");
         if (var2 != null) {
            invoke(var2, "saveConfig");
         }
      } catch (Throwable var3) {
      }
   }

   public static boolean handleClick(Object var0, Object var1, Object var2, Object var3, String var4, int var5) {
      try {
         Object var6 = cfg(var0);
         if (var6 == null) {
            return true;
         }

         if ("main".equals(var4)) {
            String var19 = "auction.menus.open-main.items.";
            if (var5 == slot(var6, var19, "all-auctions", 2)) {
               click(var0, var2);
               Map var22 = map(var0, "sortMode");
               if (var22 != null) {
                  var22.put(uuid(var2), 0);
               }

               call(var0, "openAll", var2, "unsorted", 1);
            } else if (var5 == slot(var6, var19, "own-auctions", 4)) {
               click(var0, var2);
               call(var0, "openOwn", var2, "active");
            } else if (var5 == slot(var6, var19, "history", 6)) {
               click(var0, var2);
               call(var0, "openHistory", var2);
            } else if (var5 == slot(var6, var19, "buy-slot", 23)) {
               click(var0, var2);
               call(var0, "openSlotBuy", var2);
            }

            return true;
         }

         if ("slotbuy".equals(var4)) {
            String var18 = "auction.menus.open-slot-purchase.items.";
            if (var5 == slot(var6, var18, "cancel", 0)) {
               click(var0, var2);
               call(var0, "openMain", var2);
            } else if (var5 == slot(var6, var18, "buy", 4)) {
               click(var0, var2);
               call(var0, "buySlot", var2);
            }

            return true;
         }

         if ("own".equals(var4)) {
            String var17 = "auction.menus.open-own.items.";
            if (var5 == slot(var6, var17, "back", 0)) {
               click(var0, var2);
               call(var0, "openMain", var2);
               return true;
            }

            String[] var21 = new String[]{"active", "expired", "sold", "deleted"};
            int[] var23 = new int[]{2, 3, 5, 6};
            Map var24 = map(var0, "ownState");
            String var25 = var24 == null ? "active" : String.valueOf(var24.getOrDefault(uuid(var2), "active"));

            for (int var29 = 0; var29 < var21.length; var29++) {
               if (var5 == slot(var6, var17, var21[var29], var23[var29])) {
                  if (var21[var29].equals(var25)) {
                     selected(var0, var2);
                  } else {
                     click(var0, var2);
                     call(var0, "openOwn", var2, var21[var29]);
                  }

                  return true;
               }
            }

            return true;
         }

         if ("history".equals(var4)) {
            if (var5 == getInt(var6, "auction.menus.open-history.items.back.Slot", 0)) {
               click(var0, var2);
               call(var0, "openMain", var2);
            }

            return true;
         }

         if ("all".equals(var4)) {
            String var7 = "auction.menus.open-all.items.";
            if (var5 == slot(var6, var7, "back", 0)) {
               click(var0, var2);
               Map var20 = map(var0, "sortMode");
               if (var20 != null) {
                  var20.remove(uuid(var2));
               }

               call(var0, "openMain", var2);
               return true;
            }

            String[] var8 = new String[]{"unsorted", "blocks", "food", "equipment", "books", "jobs", "special", "furniture"};
            int[] var9 = new int[]{1, 2, 3, 4, 5, 6, 7, 8};
            Map var10 = map(var0, "allCategory");
            String var11 = var10 == null ? "unsorted" : String.valueOf(var10.getOrDefault(uuid(var2), "unsorted"));

            for (int var12 = 0; var12 < var8.length; var12++) {
               if (var5 == slot(var6, var7, var8[var12], var9[var12])) {
                  if (var8[var12].equals(var11)) {
                     selected(var0, var2);
                  } else {
                     click(var0, var2);
                     call(var0, "openAll", var2, var8[var12], 1);
                  }

                  return true;
               }
            }

            if (var5 == slot(var6, var7, "sort", 50)) {
               click(var0, var2);
               Map var28 = map(var0, "sortMode");
               int var31 = 0;
               if (var28 != null) {
                  Object var14 = var28.getOrDefault(uuid(var2), 0);
                  if (var14 instanceof Number) {
                     var31 = ((Number)var14).intValue();
                  }

                  var31 = (var31 + 1) % 4;
                  var28.put(uuid(var2), var31);
               }

               int var33 = 1;
               Map var15 = map(var0, "allPage");
               if (var15 != null && var15.get(uuid(var2)) instanceof Number) {
                  var33 = ((Number)var15.get(uuid(var2))).intValue();
               }

               call(var0, "openAll", var2, var11, var33);
               return true;
            }

            if (var5 == slot(var6, var7, "previous", 45) && invoke(var3, "getItem", var5) != null) {
               click(var0, var2);
               int var27 = 1;
               Map var30 = map(var0, "allPage");
               if (var30 != null && var30.get(uuid(var2)) instanceof Number) {
                  var27 = ((Number)var30.get(uuid(var2))).intValue();
               }

               call(var0, "openAll", var2, var11, Math.max(1, var27 - 1));
               return true;
            }

            if (var5 == slot(var6, var7, "next", 53) && invoke(var3, "getItem", var5) != null) {
               click(var0, var2);
               int var26 = 1;
               Map var13 = map(var0, "allPage");
               if (var13 != null && var13.get(uuid(var2)) instanceof Number) {
                  var26 = ((Number)var13.get(uuid(var2))).intValue();
               }

               call(var0, "openAll", var2, var11, var26 + 1);
               return true;
            }

            if (var5 == slot(var6, var7, "search", 48)) {
               click(var0, var2);
               call(var0, "openOriginalSearch", var2);
               return true;
            }

            return true;
         }
      } catch (Throwable var16) {
      }

      return true;
   }

   public static void prepareAll(Object var0, Object var1, String var2, int var3) {
      Object var4 = cfg(var0);
      if (var4 != null) {
         String var5;
         String var6;
         String var7;
         switch (var2) {
            case "blocks":
               var5 = "Blöcke";
               var6 = "&e";
               var7 = "&e";
               break;
            case "food":
               var5 = "Essen";
               var6 = "&c";
               var7 = "&c";
               break;
            case "equipment":
               var5 = "Ausrüstung";
               var6 = "&e";
               var7 = "&e";
               break;
            case "books":
               var5 = "Bücher";
               var6 = "&5";
               var7 = "&e";
               break;
            case "jobs":
               var5 = "Job Items";
               var6 = "&c";
               var7 = "&e";
               break;
            case "special":
               var5 = "Spezialitems";
               var6 = "&5";
               var7 = "&e";
               break;
            case "furniture":
               var5 = "Möbel";
               var6 = "#5645BC";
               var7 = "&e";
               break;
            default:
               var5 = "Unsortiert";
               var6 = "&8";
               var7 = "&e";
         }

         set(
            var4,
            "auction.menus.open-all.Title",
            "&6Auktionen &8| " + var6 + var5 + " &8<&" + ("&c".equals(var7) ? "c" : "e") + Math.max(0, var3) + " Auktionen&8>"
         );
      }
   }

   public static void decorate(Object var0, Object var1, Object var2, String var3, String var4) {
      try {
         Object var5 = cfg(var0);
         if (var5 == null) {
            return;
         }

         String var6 = "ORANGE_STAINED_GLASS_PANE";
         if ("own".equals(var3)) {
            if ("active".equals(var4)) {
               var6 = getStr(var5, "auction.menus.open-own.glass.active", "LIGHT_BLUE_STAINED_GLASS_PANE");
            } else if ("expired".equals(var4)) {
               var6 = getStr(var5, "auction.menus.open-own.glass.expired", "YELLOW_STAINED_GLASS_PANE");
            } else if ("sold".equals(var4)) {
               var6 = getStr(var5, "auction.menus.open-own.glass.sold", "LIME_STAINED_GLASS_PANE");
            } else {
               var6 = getStr(var5, "auction.menus.open-own.glass.deleted", "RED_STAINED_GLASS_PANE");
            }
         } else {
            var6 = getStr(
               var5,
               "auction.menus." + ("all".equals(var3) ? "open-all" : ("history".equals(var3) ? "open-history" : "open-main")) + ".glass.material",
               "ORANGE_STAINED_GLASS_PANE"
            );
         }

         ClassLoader var7 = var2.getClass().getClassLoader();
         Class var8 = Class.forName("org.bukkit.Material", true, var7);
         Enum var9 = Enum.valueOf(var8.asSubclass(Enum.class), var6);
         Method var10 = null;

         for (Method var14 : var0.getClass().getDeclaredMethods()) {
            if (var14.getName().equals("item") && var14.getParameterCount() == 5) {
               var14.setAccessible(true);
               var10 = var14;
               break;
            }
         }

         if (var10 == null) {
            return;
         }

         Object var17 = GuiSkin490.invoke(var10, var0, new Object[]{var9, " ", Collections.emptyList(), false, 1});

         for (int var18 = 9; var18 <= 17; var18++) {
            invoke(var2, "setItem", var18, var17);
         }
      } catch (Throwable var15) {
      }
   }

   public static String rankColor(Object var0) {
      try {
         Class var1 = Class.forName("net.luckperms.api.LuckPermsProvider", true, var0.getClass().getClassLoader());
         Object var2 = GuiSkin490.invoke(var1.getMethod("get"), null, new Object[0]);
         Object var3 = invoke(var2, "getUserManager");
         Object var4 = invoke(var3, "getUser", invoke(var0, "getUniqueId"));
         if (var4 == null) {
            return "&7";
         }

         Object var5 = invoke(var4, "getCachedData");
         Object var6 = invoke(var5, "getMetaData");
         Object var7 = invoke(var6, "getPrefix");
         String var8 = var7 == null ? "" : String.valueOf(var7).replace('§', '&');
         String var9 = "&7";

         for (int var10 = 0; var10 + 1 < var8.length(); var10++) {
            if (var8.charAt(var10) == '&') {
               char var11 = Character.toLowerCase(var8.charAt(var10 + 1));
               if ("0123456789abcdef".indexOf(var11) >= 0) {
                  String var12 = "&" + var11;
                  var9 = var12;
                  if (var11 != '7' && var11 != '8' && var11 != 'f') {
                     return var12;
                  }
               }
            }
         }

         return var9;
      } catch (Throwable var13) {
         return "&7";
      }
   }
}
