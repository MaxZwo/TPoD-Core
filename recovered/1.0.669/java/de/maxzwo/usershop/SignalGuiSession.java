package de.maxzwo.usershop;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.block.Sign;

public class SignalGuiSession {
   private static final Map<UUID, Sign> OPEN_SIGNS = new HashMap<>();

   public static void put(UUID uuid, Sign sign) {
      OPEN_SIGNS.put(uuid, sign);
   }

   public static Sign get(UUID uuid) {
      return OPEN_SIGNS.get(uuid);
   }

   public static void remove(UUID uuid) {
      OPEN_SIGNS.remove(uuid);
   }
}
