package de.maxzwo.tpodcore;

import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import org.bukkit.entity.Player;

final class GrinchGift614 {
   static String remaining(long var0) {
      long var2 = Math.max(1L, var0 / 1000L);
      long var4 = Math.max(1L, (var2 + 59L) / 60L);
      long var6 = var2 / 86400L;
      long var8 = var2 / 3600L % 24L;
      long var10 = var4 % 60L;
      if (var6 > 0L) {
         return var6 + (var6 == 1L ? " Tag" : " Tagen") + (var8 > 0L ? " und " + var8 + (var8 == 1L ? " Stunde" : " Stunden") : "");
      } else {
         return var8 > 0L
            ? var8 + (var8 == 1L ? " Stunde" : " Stunden") + (var10 > 0L ? " und " + var10 + (var10 == 1L ? " Minute" : " Minuten") : "")
            : var10 + (var10 == 1L ? " Minute" : " Minuten");
      }
   }

   static String path(UUID var0) {
      return Pets608.path(var0) + "grinch-gift-next";
   }

   static boolean give(Player var0, PetVisual608.Body var1) {
      if (PetVisual608.previews.containsKey(var0.getUniqueId())) {
         return true;
      }

      if (var1.id.equals("grinchy") && !var1.preview && !var1.morph && Pets608.unlocked(var0.getUniqueId(), "grinchy") && Pets608.eligible(var0)) {
         long var2 = System.currentTimeMillis();
         long var4 = LuxuryAccounts582.data.getLong(path(var0.getUniqueId()), 0L);
         if (var4 > var2) {
            var0.sendMessage(Pets608.text("&cGrinchys Geschenk ist erst wieder in &e" + remaining(var4 - var2) + " &cverfügbar!"));
            return true;
         }

         try {
            double var6 = Math.max(0.0, Pets608.cfg.getDouble("grinch-gift.minimum-coins", 250.0));
            double var8 = Math.max(var6, Pets608.cfg.getDouble("grinch-gift.maximum-coins", 1000.0));
            double var10 = Math.round((var6 + (var8 - var6) * ThreadLocalRandom.current().nextDouble()) * 100.0) / 100.0;
            long var12 = 168L;
            LuxuryAccounts582.data.set(path(var0.getUniqueId()), var2 + var12 * 3600000L);
            LuxuryAccounts582.save();
            Object var14 = Vote552.call(Pets608.plugin, "economy");
            Vote552.call(var14, "deposit", var0.getUniqueId(), var0.getName(), "muenzen", var10);
            Vote552.call(var14, "save");
            SpecialRewards576.title(var0, "&cG&6r&ei&an&2c&ah&2y&as Geschenk:", "&e+" + String.format(Locale.GERMANY, "%.2f", var10) + " ⛂");
            var0.playSound(var0.getLocation(), "tpod:pet.grinchy_gift", 0.7F, 1.0F);
            return true;
         } catch (Exception var15) {
            Pets608.plugin.getLogger().log(Level.WARNING, "Grinchys Geschenk konnte nicht vollständig ausgezahlt werden", var15);
            var0.sendMessage(Pets608.text("&cDas Geschenk konnte nicht ausgezahlt werden. Bitte melde dich beim Team."));
            return true;
         }
      } else {
         return false;
      }
   }
}
