package de.maxzwo.tpodcore;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.entity.Player;

final class PetAmbient610 {
   static final Map<UUID, Long> next = new HashMap<>();

   static void play(Player var0, String var1, long var2) {
      if (var2 >= next.getOrDefault(var0.getUniqueId(), 0L)) {
         next.put(var0.getUniqueId(), var2 + 900L + ThreadLocalRandom.current().nextInt(900));
         if (!var1.equals("mini_me") && Math.random() < 0.65) {
            PetAudio611.play(var0, var1, "ambient", "");
         }
      }
   }
}
