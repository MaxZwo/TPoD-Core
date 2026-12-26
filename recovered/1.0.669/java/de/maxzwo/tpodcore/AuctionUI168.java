package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;

public final class AuctionUI168 {
   private AuctionUI168() {
   }

   public static void openCreateConfirm(Object var0, Object var1, Object var2) throws Exception {
      Object var3 = priv(var0, "hopperInventory", new Class[]{String.class}, "&8         Auktion erstellen?");
      Object var4 = priv(
         var0,
         "makeItem",
         new Class[]{String.class, String.class, List.class, boolean.class, int.class},
         "RED_DYE",
         "&cAuktion nicht erstellen",
         List.of(),
         false,
         1
      );
      priv(var0, "setItem", new Class[]{Object.class, int.class, Object.class}, var3, 0, var4);
      Object var5 = field(var2, "item");
      Object var6 = priv(var0, "cloneItem", new Class[]{Object.class}, var5);
      priv(var0, "setItem", new Class[]{Object.class, int.class, Object.class}, var3, 2, var6);
      long var7 = ((Number)field(var2, "price")).longValue();
      long var9 = ((Number)field(var2, "durationCost")).longValue();
      long var11 = ((Number)field(var2, "expires")).longValue();
      String var13 = String.valueOf(field(var2, "durationName"));
      String var14 = String.valueOf(field(var2, "category"));
      long var15 = Math.max(0L, Math.round(var7 * 0.02));
      String var17 = String.valueOf(priv(var0, "displayDate", new Class[]{long.class}, var11));
      String var18 = String.valueOf(priv(var0, "fmt", new Class[]{long.class}, var7));
      String var19 = String.valueOf(priv(var0, "fmt", new Class[]{long.class}, var15));
      String var20 = var9 <= 0L ? "&a&lKOSTENLOS" : "&e&o" + priv(var0, "fmt", new Class[]{long.class}, var9) + " ⛂";
      String var21 = category(var14);
      List var22 = List.of(
         "&8► &7Zusammenfassung der Auktion:",
         "&8• &fFestgelegter Preis: &e&o" + var18 + " ⛂",
         "&8» &c2% Server-Steuer bei Verkauf: &6&o" + var19 + " ⛂",
         "&8• &fKategorie: " + var21,
         "&8• &fDauer: &e" + var13 + " &8<&7" + var17 + "&8>",
         "",
         "&8► &aKlicke, um die Auktion für",
         "  " + var20 + " &azu erstellen."
      );
      Object var23 = priv(
         var0, "makeItem", new Class[]{String.class, String.class, List.class, boolean.class, int.class}, "LIME_DYE", "&aAuktion erstellen", var22, false, 1
      );
      priv(var0, "setItem", new Class[]{Object.class, int.class, Object.class}, var3, 4, var23);
      priv(var0, "openTrackedTransition", new Class[]{Object.class, Object.class, String.class}, var1, var3, "create-confirm");
   }

   private static String category(String var0) {
      return switch (var0.toLowerCase(Locale.ROOT)) {
         case "blocks" -> "&eBlöcke";
         case "food" -> "&cEssen";
         case "equipment" -> "&eAusrüstung";
         case "books" -> "&5Bücher";
         case "jobs" -> "&cJob Items";
         case "special" -> "&5Spezialitems";
         case "furniture" -> "#5645BCMöbel";
         default -> "&8Unsortiert";
      };
   }

   private static Object field(Object var0, String var1) throws Exception {
      Field var2 = var0.getClass().getDeclaredField(var1);
      var2.setAccessible(true);
      return var2.get(var0);
   }

   private static Object priv(Object var0, String var1, Class<?>[] var2, Object... var3) throws Exception {
      Method var4 = var0.getClass().getDeclaredMethod(var1, var2);
      var4.setAccessible(true);
      return GuiSkin490.invoke(var4, var0, var3);
   }
}
