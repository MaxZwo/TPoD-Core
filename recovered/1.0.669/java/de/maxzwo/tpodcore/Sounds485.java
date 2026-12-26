package de.maxzwo.tpodcore;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class Sounds485 {
   private static final Map<UUID, Long> cancelled = new ConcurrentHashMap<>();

   public static void play(Object var0, String var1) {
      String var10000;
      label45: {
         String var3 = var1;
         switch (var1.hashCode()) {
            case -1367724422:
               if (var3.equals("cancel")) {
                  var10000 = "minecraft:entity.villager.no";
                  break label45;
               }
               break;
            case -1335458389:
               if (var3.equals("delete")) {
                  var10000 = "minecraft:entity.generic.burn";
                  break label45;
               }
               break;
            case 3417674:
               if (var3.equals("open")) {
                  var10000 = "minecraft:block.chest.open";
                  break label45;
               }
               break;
            case 3433103:
               if (var3.equals("page")) {
                  var10000 = "minecraft:entity.item.pickup";
                  break label45;
               }
         }

         var10000 = "minecraft:ui.button.click";
      }

      String var2 = var10000;

      try {
         RankCommands.call(
            var0,
            "playSound",
            RankCommands.call(var0, "getLocation"),
            var1.equals("delete") ? var2 : RankRules485.text("sounds." + var1, var2),
            var1.equals("click") ? 0.45F : 1.0F,
            1.0F
         );
      } catch (Exception var4) {
      }
   }

   public static void notice(Object var0, Object var1) {
      try {
         String var2;
         if (var1 instanceof String var3) {
            var2 = var3;
         } else {
            var2 = String.valueOf(
               RankCommands.call(RankCommands.stat("net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer", "plainText"), "serialize", var1)
            );
         }

         var2 = var2.replaceAll("(?i)§[0-9a-fk-orx]", "").toLowerCase(Locale.GERMAN);
         if (var2.contains(" » ")) {
            return;
         }

         if (!var2.contains("abgebrochen") && !var2.contains("abgelehnt")) {
            return;
         }

         UUID var4 = (UUID)RankCommands.call(var0, "getUniqueId");
         long var5 = System.nanoTime();
         long var7 = cancelled.getOrDefault(var4, 0L);
         if (var5 - var7 < 150000000L) {
            return;
         }

         cancelled.put(var4, var5);
         play(var0, "cancel");
      } catch (Exception var9) {
      }
   }
}
