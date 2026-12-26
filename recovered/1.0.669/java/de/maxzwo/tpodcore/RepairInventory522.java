package de.maxzwo.tpodcore;

public final class RepairInventory522 {
   public static boolean same(Object var0, Object var1) {
      if (var0 == var1) {
         return true;
      }

      if (var0 != null && var1 != null) {
         try {
            Object var2 = Settings503.call(var0, "getHolder");
            return var2 != null && var2 == Settings503.call(var1, "getHolder");
         } catch (Exception var3) {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void queue(Object var0, Repair517.Session var1, int var2) throws Exception {
      PlayerSystems479.later(() -> {
         try {
            if (!Boolean.TRUE.equals(Settings503.call(var0, "isOnline")) || Repair517.sessions.get(Settings503.id(var0)) != var1) {
               return;
            }

            Object var3 = Settings503.call(Settings503.call(var0, "getOpenInventory"), "getTopInventory");
            if (!same(var3, var1.inventory())) {
               return;
            }

            Repair517.repair(var0, var1, var2);
         } catch (Exception var4) {
            PlayerSystems479.error(var4);
            PlayerSystems479.msg(var0, "&cDie Reparatur konnte nicht ausgeführt werden. Bitte öffne /repair erneut.");
         }
      });
   }
}
