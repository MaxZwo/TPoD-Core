package de.maxzwo.tpodcore;

public final class Layout519 {
   public static Object component(String var0) throws Exception {
      if (var0.startsWith("&f") && var0.contains("\n&7")) {
         String var1 = var0.substring(2, var0.indexOf(10)).stripTrailing();
         var0 = "&f" + var1 + " ".repeat(Math.max(0, (200 - CommandBook481.pixelWidth(var1) + 3) / 4));
      }

      return Dialogs501.c(var0);
   }

   public static Object body(String var0) throws Exception {
      return Dialogs501.body(var0, 320);
   }

   public static Object inventory(String var0, String var1, Object[] var2) throws Exception {
      Object var4;
      if (var0.equals("org.bukkit.Bukkit") && var1.equals("createInventory") && var2.length == 3 && (var4 = var2[1]) instanceof Integer) {
         Integer var3 = (Integer)var4;
         if (var3 == 9) {
            var2 = (Object[])var2.clone();
            Enum var5 = Enum.valueOf((Class<Enum>)Class.forName("org.bukkit.event.inventory.InventoryType"), "HOPPER");
            var2[1] = var5;
            Object[] var6 = new Object[1];
            var2[0] = PlayerSystems479.proxy(
               "org.bukkit.inventory.InventoryHolder",
               (var1x, var2x, var3x) -> var2x.getName().equals("getInventory") ? var6[0] : PlayerSystems479.objectMethod(var1x, var2x, var3x)
            );
            var6[0] = Settings503.stat(var0, var1, var2);
            return var6[0];
         }
      }

      return Settings503.stat(var0, var1, var2);
   }
}
