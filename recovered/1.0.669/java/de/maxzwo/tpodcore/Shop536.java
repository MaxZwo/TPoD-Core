package de.maxzwo.tpodcore;

import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.UUID;
import org.bukkit.inventory.ItemStack;

public final class Shop536 {
   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return var1.equals("isSimilar") && var0 instanceof ItemStack var3 && var2.length == 1 && var2[0] instanceof ItemStack var4
         ? ItemSafety604.same(var3, var4)
         : Settings503.call(var0, var1, var2);
   }

   static Object privateCall(Object var0, String var1, Object... var2) throws Exception {
      for (Class var3 = var0.getClass(); var3 != null; var3 = var3.getSuperclass()) {
         for (Method var7 : var3.getDeclaredMethods()) {
            if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length) {
               var7.setAccessible(true);

               try {
                  return var7.invoke(var0, var2);
               } catch (InvocationTargetException var9) {
                  throw new IllegalStateException(var9.getCause());
               }
            }
         }
      }

      throw new NoSuchMethodException(var1);
   }

   static Object module() {
      return UserShop535.module;
   }

   static Object shop() throws Exception {
      return c(module(), "getShopManager");
   }

   static Object signal() throws Exception {
      return c(module(), "getSignalSignManager");
   }

   static Object earnings() throws Exception {
      return c(module(), "getOfflineEarningsManager");
   }

   static Object eco() throws Exception {
      return c(module(), "getEconomy");
   }

   public static double price(String var0) {
      double var1 = Double.parseDouble(var0);
      if (Double.isFinite(var1) && !(var1 < 0.0)) {
         return var1;
      } else {
         throw new NumberFormatException("Ungültiger Preis");
      }
   }

   public static String number(double var0) {
      return new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.GERMANY)).format(var0);
   }

   public static double tax(double var0) {
      return BigDecimal.valueOf(var0).multiply(new BigDecimal("0.02")).setScale(2, RoundingMode.HALF_UP).doubleValue();
   }

   public static double net(double var0) {
      return BigDecimal.valueOf(var0).subtract(BigDecimal.valueOf(tax(var0))).doubleValue();
   }

   static void sound(Object var0, String var1, float var2) throws Exception {
      c(var0, "playSound", c(var0, "getLocation"), "minecraft:" + var1, 0.8F, var2);
   }

   static void ping(Object var0) throws Exception {
      sound(var0, "block.note_block.chime", 1.0F);
   }

   static void empty(Object var0) throws Exception {
      sound(var0, "block.glass.hit", 1.6F);
   }

   static void title(Object var0, String var1, String var2) throws Exception {
      c(var0, "sendTitle", Format532.legacy(var1), Format532.legacy(var2), 5, 45, 10);
   }

   static void poor(Object var0, double var1) throws Exception {
      sound(var0, "entity.villager.no", 1.0F);
      title(var0, "&cPreis: &e&o" + number(var1) + " ⛂", "&7&oDu hast nicht genügend Münzen!");
   }

   static void action(Object var0, String var1) throws Exception {
      c(var0, "sendActionBar", Format532.component(var1));
   }

   static String name(UUID var0) throws Exception {
      Object var1 = Settings503.stat("org.bukkit.Bukkit", "getOfflinePlayer", var0);
      Object var2 = c(var1, "getName");
      return var2 == null ? "Unbekannt" : var2.toString();
   }

   static String colored(UUID var0) throws Exception {
      Object var1 = Settings503.stat("org.bukkit.Bukkit", "getPlayer", var0);
      if (var1 != null) {
         return PlayerSystems479.simple(var1);
      }

      Object var2 = Settings503.stat("org.bukkit.Bukkit", "getOfflinePlayer", var0);
      String var3 = RankResolver314.resolve(var2);
      return RankColor446.color(var3) + name(var0);
   }

   static boolean air(Object var0) throws Exception {
      return var0 == null || c(var0, "getType").toString().equals("AIR");
   }

   static boolean sign(Object var0) {
      try {
         return Class.forName("org.bukkit.block.Sign").isInstance(var0);
      } catch (Exception var2) {
         return false;
      }
   }

   static Object cloneItem(Object var0, int var1) throws Exception {
      Object var2 = c(var0, "clone");
      c(var2, "setAmount", var1);
      return var2;
   }

   static Object inventory(Object var0) throws Exception {
      Object var1 = c(shop(), "getChestBelow", c(var0, "getBlock"));
      return var1 == null ? null : c(var1, "getBlockInventory");
   }

   static Object sample(Object var0) throws Exception {
      Object var1 = c(shop(), "getItemFrameAbove", c(var0, "getBlock"));
      return var1 == null ? null : c(var1, "getItem");
   }

   static int count(Object var0, Object var1) throws Exception {
      int var2 = 0;

      for (Object var6 : (Object[])c(var0, "getContents")) {
         if (!air(var6) && Boolean.TRUE.equals(c(var6, "isSimilar", var1))) {
            var2 += ((Number)c(var6, "getAmount")).intValue();
         }
      }

      return var2;
   }

   public static boolean working(Object var0, Object var1) {
      try {
         Object var2 = sample(var1);
         Object var3 = inventory(var1);
         Object var4 = c(var0, "getAmount", var1);
         return !air(var2) && var3 != null && var4 != null && count(var3, var2) >= ((Number)var4).intValue();
      } catch (Exception var5) {
         return false;
      }
   }

   public static void refreshShop(Object var0, Object var1) {
      try {
         UUID var2 = (UUID)c(var0, "getOwner", var1);
         Integer var3 = (Integer)c(var0, "getAmount", var1);
         Double var4 = (Double)c(var0, "getPrice", var1);
         if (var2 == null || var3 == null || var4 == null) {
            return;
         }

         String[] var5 = new String[]{
            working(var0, var1) ? "&8[&9Usershop&8]" : "&8[&cUsershop&8]", "&0" + name(var2), "&0" + var3 + " Stück", "&0" + number(var4) + " ⛂"
         };

         for (int var6 = 0; var6 < 4; var6++) {
            c(var1, "setLine", var6, Format532.legacy(var5[var6]));
         }

         c(var1, "update", true, false);
      } catch (Exception var7) {
         PlayerSystems479.error(var7);
      }
   }

   public static boolean canFit(Object var0, Object var1) {
      try {
         Object var2 = c(var0, "getInventory");
         int var3 = ((Number)c(var1, "getAmount")).intValue();
         int var4 = ((Number)c(var1, "getMaxStackSize")).intValue();

         try {
            var4 = Math.min(var4, ((Number)c(var2, "getMaxStackSize")).intValue());
         } catch (NoSuchMethodException var9) {
         }

         if (var3 >= 1 && var4 >= 1) {
            for (Object var8 : (Object[])c(var2, "getStorageContents")) {
               if (air(var8)) {
                  var3 -= var4;
               } else if (Boolean.TRUE.equals(c(var8, "isSimilar", var1))) {
                  var3 -= Math.max(0, var4 - ((Number)c(var8, "getAmount")).intValue());
               }

               if (var3 <= 0) {
                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      } catch (Exception var10) {
         PlayerSystems479.error(var10);
         return false;
      }
   }

   static boolean success(Object var0) throws Exception {
      return Boolean.TRUE.equals(c(var0, "transactionSuccess"));
   }

   public static void interactShop(Object var0, Object var1) {
      try {
         if (!c(var1, "getAction").toString().equals("RIGHT_CLICK_BLOCK")) {
            return;
         }

         try {
            Object var2 = c(var1, "getHand");
            if (var2 != null && !var2.toString().equals("HAND")) {
               return;
            }
         } catch (NoSuchMethodException var20) {
         }

         Object var22 = c(var1, "getClickedBlock");
         if (var22 == null) {
            return;
         }

         Object var3 = c(var22, "getState");
         Object var4 = shop();
         if (!sign(var3) || !Boolean.TRUE.equals(c(var4, "isUserShop", var3))) {
            return;
         }

         c(var1, "setCancelled", true);
         Object var5 = c(var1, "getPlayer");
         UUID var6 = (UUID)c(var4, "getOwner", var3);
         int var7 = ((Number)c(var4, "getAmount", var3)).intValue();
         double var8 = ((Number)c(var4, "getPrice", var3)).doubleValue();
         if (!Double.isFinite(var8) || var8 < 0.0 || var7 < 1 || var7 > 64) {
            return;
         }

         if (var6.equals(Staff523.id(var5))) {
            boolean var23 = working(var4, var3);
            if (!var23) {
               sound(var5, "entity.villager.no", 1.0F);
            }

            action(var5, var23 ? "&aDein Usershop funktioniert." : "&cDein Usershop ist gerade leer.");
            refreshShop(var4, var3);
            return;
         }

         Object var10 = sample(var3);
         Object var11 = inventory(var3);
         if (air(var10) || var11 == null || count(var11, var10) < var7) {
            sound(var5, "entity.villager.no", 1.0F);
            action(var5, "&cDieser Usershop ist gerade leer.");
            refreshShop(var4, var3);
            return;
         }

         Object var12 = cloneItem(var10, var7);
         if (!Boolean.TRUE.equals(c(var4, "canFit", var5, var12))) {
            sound(var5, "entity.villager.no", 1.0F);
            action(var5, "&cDu hast nicht genug Platz im Inventar.");
            return;
         }

         Object var13 = eco();
         if (((Number)c(var13, "getBalance", var5)).doubleValue() < var8) {
            poor(var5, var8);
            return;
         }

         if (!success(c(var13, "withdrawPlayer", var5, var8))) {
            poor(var5, var8);
            return;
         }

         Object var14 = Settings503.stat("org.bukkit.Bukkit", "getOfflinePlayer", var6);
         if (!success(c(var13, "depositPlayer", var14, var8))) {
            c(var13, "depositPlayer", var5, var8);
            action(var5, "&cDie Zahlung konnte nicht abgeschlossen werden.");
            return;
         }

         int var15 = var7;

         for (int var16 = 0; var16 < ((Number)c(var11, "getSize")).intValue() && var15 > 0; var16++) {
            Object var17 = c(var11, "getItem", var16);
            if (!air(var17) && Boolean.TRUE.equals(c(var17, "isSimilar", var10))) {
               int var18 = ((Number)c(var17, "getAmount")).intValue();
               int var19 = Math.min(var15, var18);
               if (var18 == var19) {
                  c(var11, "setItem", var16, null);
               } else {
                  c(var17, "setAmount", var18 - var19);
                  c(var11, "setItem", var16, var17);
               }

               var15 -= var19;
            }
         }

         Object var24 = Array.newInstance(Class.forName("org.bukkit.inventory.ItemStack"), 1);
         Array.set(var24, 0, var12);
         c(c(var5, "getInventory"), "addItem", var24);
         action(var5, "&aGekauft: &e" + var7 + " Stück &7– &e" + number(var8) + " ⛂");
         if (Boolean.TRUE.equals(c(var14, "isOnline"))) {
            Object var25 = c(var14, "getPlayer");
            if (var25 != null) {
               action(var25, "&aUsershop-Verkauf: &e" + var7 + " Stück &7– &e" + number(var8) + " ⛂");
            }
         } else {
            c(earnings(), "addOfflineUserShopEarnings", var6, var8);
         }

         refreshShop(var4, var3);
      } catch (Exception var21) {
         PlayerSystems479.error(var21);
      }
   }
}
