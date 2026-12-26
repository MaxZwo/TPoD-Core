package de.maxzwo.tpodcore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;

public final class PetAudio611 {
   static final Map<UUID, Long> blopSounds = new HashMap<>();

   static String sound(String var0, String var1, String var2) {
      String var3 = switch (var0) {
         case "honey" -> var2.equals("interact") ? "entity.bee.pollinate" : "entity.bee.loop";
         case "tico" -> "entity.parrot.ambient";
         case "easter_rabbit" -> "entity.rabbit.ambient";
         case "calestia", "rudolf" -> "entity.horse.ambient";
         case "sky" -> "entity.wolf.ambient";
         default -> "";
      };
      if (!var3.isEmpty()) {
         return var3;
      }

      String var6 = var1.equals("crab_scifi") ? "crab_scifi" : (var0.equals("honey") ? "bee" : var0);
      return "tpod:pet." + var6 + "." + var2;
   }

   static boolean hear(Player var0, Player var1) {
      try {
         String var2 = Settings503.get(var0, "pet-sound");
         return !var2.equals("false") && (!var2.equals("own") || var0.getUniqueId().equals(var1.getUniqueId()));
      } catch (Exception var3) {
         return true;
      }
   }

   static void play(Player var0, String var1, String var2, String var3) {
      if (var1.equals("mr_blop") && var2.equals("interact")) {
         long var4 = System.currentTimeMillis();
         if (var4 < blopSounds.getOrDefault(var0.getUniqueId(), 0L)) {
            return;
         }

         blopSounds.put(var0.getUniqueId(), var4 + 2800L);
      }

      String var10 = sound(var1, var3.isEmpty() ? PetSkins609.selected(var0.getUniqueId(), var1) : var3, var2);
      PetVisual608.Body var5 = PetVisual608.previews.get(var0.getUniqueId());
      boolean var6 = var5 != null && var5.id.equals(var1);
      Location var7 = var6
         ? var5.item.getLocation()
         : (PetVisual608.followers.containsKey(var0.getUniqueId()) ? PetVisual608.followers.get(var0.getUniqueId()).item.getLocation() : var0.getLocation());

      for (Player var9 : var6 ? List.of(var0) : var0.getWorld().getPlayers()) {
         if (var9.getLocation().distanceSquared(var0.getLocation()) < 576.0 && hear(var9, var0)) {
            var9.playSound(
               var7,
               var10,
               SoundCategory.NEUTRAL,
               var2.equals("ambient") ? 0.35F : (var1.equals("mr_blop") ? 0.85F : 0.6F),
               var1.equals("calestia") ? 1.35F : 1.0F
            );
            if (var1.equals("calestia")) {
               var9.playSound(var7, "block.amethyst_block.chime", SoundCategory.NEUTRAL, 0.16F, 1.6F);
            }
         }
      }
   }

   public static boolean suppressGlow(Object var0, String var1) {
      if (var1.equals("glow") && var0 instanceof Player var2 && PetVisual608.morphs.containsKey(var2.getUniqueId())) {
         var2.setGlowing(false);
         return true;
      } else {
         return false;
      }
   }
}
