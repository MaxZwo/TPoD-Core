package de.maxzwo.fahrstuhlsystem.util;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.ChatColor;

public final class ColorUtil {
   private ColorUtil() {
   }

   public static String color(String text) {
      return text == null ? "" : ChatColor.translateAlternateColorCodes('&', text);
   }

   public static List<String> color(List<String> lines) {
      List<String> result = new ArrayList<>();

      for (String line : lines) {
         result.add(color(line));
      }

      return result;
   }
}
