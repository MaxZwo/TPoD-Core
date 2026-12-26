package de.zwoyczyk.rtpsystem.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public final class TextUtil {
   private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.legacyAmpersand();

   private TextUtil() {
   }

   public static Component text(String input) {
      if (input == null) {
         input = "";
      }

      return SERIALIZER.deserialize(input).decoration(TextDecoration.ITALIC, false);
   }

   public static String cooldownTime(long milliseconds) {
      long totalSeconds = Math.max(0L, (milliseconds + 999L) / 1000L);
      long minutes = totalSeconds / 60L;
      long seconds = totalSeconds % 60L;
      if (minutes == 1L) {
         return "1 Minute & " + seconds + " Sekunden";
      } else {
         return minutes > 1L ? minutes + " Minuten & " + seconds + " Sekunden" : seconds + " Sekunden";
      }
   }
}
