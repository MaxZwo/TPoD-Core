package de.maxzwo.tpodcore;

import java.util.List;

public final class Cooldowns519 {
   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   static Object item(String var0, String var1, List<String> var2, boolean var3) throws Exception {
      Object var4 = Ui501.item(var0, var1, var2);
      Object var5 = call(var4, "getItemMeta");
      call(var5, "setEnchantmentGlintOverride", var3);
      call(var4, "setItemMeta", var5);
      return var4;
   }

   public static void repair(Object var0, Object var1) {
      try {
         if (!Repair517.allowedSilent(var0)) {
            return;
         }

         int var2 = Math.min(9, ((Number)call(var1, "getSize")).intValue());

         for (int var3 = 0; var3 < var2; var3++) {
            if (call(var1, "getItem", var3) == null) {
               long var4 = Repair517.remaining(var0);
               call(
                  var1,
                  "setItem",
                  var3,
                  item(
                     "ANVIL",
                     "&bKostenlos ein Item reparieren",
                     List.of(
                        " &8▸ &fDu kannst ein beliebiges Item",
                        "   &fin deiner Hand mit &e/repair",
                        "   &bkostenlos &freparieren.",
                        "",
                        var4 == 0L ? " &8▸ &a&oVerfügbar" : " &8▸ &cVerfügbar in: &7&o" + Feed505.format(var4)
                     ),
                     var4 == 0L
                  )
               );
               return;
            }
         }
      } catch (Exception var6) {
         PlayerSystems479.error(var6);
      }
   }

   public static void feed(Object var0, Object var1) {
      try {
         if (PlayerSystems479.rank(var0) >= 1) {
            int var2 = Math.min(9, ((Number)call(var1, "getSize")).intValue());

            for (int var3 = 0; var3 < var2; var3++) {
               if (call(var1, "getItem", var3) == null) {
                  long var4 = Feed505.remaining(var0);
                  call(
                     var1,
                     "setItem",
                     var3,
                     item(
                        "COOKED_BEEF",
                        "&6/feed",
                        List.of(
                           " &8▸ &fHiermit kannst du",
                           "   &fdeine Hungerbalken",
                           "   &fkomplett auffüllen.",
                           "",
                           var4 == 0L ? " &8▸ &a&oVerfügbar" : " &8▸ &cVerfügbar in: &7&o" + Feed505.format(var4)
                        ),
                        var4 == 0L
                     )
                  );
                  return;
               }
            }
         }
      } catch (Exception var9) {
         PlayerSystems479.error(var9);
      } finally {
         Repair517.decorate(var0, var1);
      }
   }
}
