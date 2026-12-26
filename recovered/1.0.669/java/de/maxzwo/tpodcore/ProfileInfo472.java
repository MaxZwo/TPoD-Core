package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;

public final class ProfileInfo472 {
   private ProfileInfo472() {
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      return RankCommands.call(var0, var1, var2);
   }

   static String render(String var0) {
      return String.join(" & ", Arrays.stream(var0.split(" & ", -1)).map(MotdColors469::render).toList());
   }

   private static List<String> colors(List<String> var0) {
      return var0.stream().map(var0x -> (String)(var0x.isEmpty() ? var0x : " " + var0x)).map(ProfileInfo472::render).toList();
   }

   static List<String> headLore(Object var0, String var1, String var2) throws Exception {
      String var3 = "&7Offline";
      if (Boolean.TRUE.equals(call(var0, "isOnline"))) {
         String var4 = String.valueOf(call(call(var0, "getWorld"), "getName"));
         var3 = currentWorld(var4);
      }

      return colors(List.of("&8▸ &7Rang: " + var2 + RankCommands.display(var1), "", "&8▸ &7Aktueller Server:", "  &8• " + var3));
   }

   static String currentWorld(String var0) {
      String var1;
      switch (var1 = var0.toLowerCase(Locale.ROOT)) {
         case "bau-welt":
         case "world_the_end":
         case "bauwelt":
         case "builder_welt":
         case "world":
         case "world_nether":
            return "&6Bau-Welt";
         case "survivalwelt_the_end":
         case "farmwelt_the_end":
            return "#E6DDACEnde";
         case "afk":
            return "&bAFK";
         case "pvp":
            return "&cPVP";
         case "ikea":
         case "lobby":
            return "&9Spawn";
         case "cbbig":
            return "&ePlot Aqua Groß";
         case "cbsmall":
            return "&2Plot Aqua Klein";
         case "farmwelt":
            return "&aFarmwelt";
         case "survivalwelt":
            return "&aSurvival";
         case "survivalwelt_nether":
         case "farmwelt_nether":
            return "&cNether";
      }

      return var0.toLowerCase(Locale.ROOT).startsWith("event") ? "&bEvent" : "&7" + WorldAlias.display(var0);
   }

   static void clocks(Object var0, Object var1, String var2, String var3) throws Exception {
      Playtime472.Snapshot var4 = Playtime472.snapshot(var1);
      ArrayList var5 = new ArrayList();
      var5.add("&8• &7Globale Spielzeit:");
      var5.add("  &8• " + (var4.total < 1000L ? "&7&o" : "&a&o") + Playtime472.duration(var4.total));
      var5.add("");
      var5.add("&8▸ &7Detaillierte Aufstellung:");

      for (Entry var6 : var4.areas.entrySet()) {
         var5.add(
            "  &8• "
               + Playtime472.areaLabel((String)var6.getKey())
               + " &8» "
               + (var6.getValue() < 1000L ? "&7&o" : "&e&o")
               + Playtime472.duration((Long)var6.getValue())
         );
      }

      var5.add("");
      var5.add("&8▸ &7Registriert seit:");
      var5.add("  &8• &b&o" + Playtime472.date(var4.first));
      List var13 = colors(var5);
      int[] var10;
      int var9 = (var10 = new int[]{2}).length;

      for (int var8 = 0; var8 < var9; var8++) {
         int var14 = var10[var8];
         Object var11 = call(var0, "getItem", var14);
         Object var12 = call(var11, "getItemMeta");
         call(var12, "setDisplayName", var2 + var3 + "§7's Spielzeit");
         call(var12, "setLore", var13);
         call(var11, "setItemMeta", var12);
         call(var0, "setItem", var14, var11);
      }
   }
}
