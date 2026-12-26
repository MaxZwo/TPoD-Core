package de.maxzwo.tpodcore.maintenance;

import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import de.maxzwo.tpodcore.FriendChat482;
import de.maxzwo.tpodcore.GuiSkin490;
import de.maxzwo.tpodcore.MotdColors469;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.logging.Logger;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.event.server.ServerListPingEvent;

public final class MaintenanceExtras {
   private static final Map<PaperServerListPingEvent, String> CLOSED_PINGS = Collections.synchronizedMap(new WeakHashMap<>());

   private MaintenanceExtras() {
   }

   private static Object field(Object var0, String var1) {
      try {
         Field var2 = var0.getClass().getDeclaredField(var1);
         var2.setAccessible(true);
         return var2.get(var0);
      } catch (Exception var3) {
         return null;
      }
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);

      for (Method var6 : var0.getClass().getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length) {
            try {
               return GuiSkin490.invoke(var6, var0, var2);
            } catch (IllegalArgumentException var8) {
            }
         }
      }

      return null;
   }

   private static String color(String var0) {
      return MotdColors469.render(var0);
   }

   private static int pixel(String var0) {
      String var1 = color(var0).replaceAll("(?i)§x(§[0-9a-f]){6}", "").replaceAll("§[0-9a-fk-or]", "");
      byte var2 = 0;

      for (char var6 : var1.toCharArray()) {
         var2 += var6 == ' ' ? 4 : ("il.,:;!|'".indexOf(var6) >= 0 ? 2 : ("tIfk".indexOf(var6) >= 0 ? 4 : 6));
      }

      return var2;
   }

   private static String center(String var0) {
      return " ".repeat(Math.max(0, Math.min(75, (260 - pixel(var0)) / 8))) + var0;
   }

   private static String shiftLeft(String var0, int var1) {
      int var2 = 0;

      while (var2 < var1 && var2 < var0.length() && var0.charAt(var2) == ' ') {
         var2++;
      }

      return var0.substring(var2);
   }

   private static int maintenanceWidth(String var0) {
      String var1 = color(var0);
      boolean var2 = false;
      int var3 = 0;

      for (int var4 = 0; var4 < var1.length(); var4++) {
         char var6 = var1.charAt(var4);
         if (var6 == 167 && var4 + 1 < var1.length()) {
            char var7;
            if ((var7 = Character.toLowerCase(var1.charAt(++var4))) == 'l') {
               var2 = true;
            } else if ("0123456789abcdefrx".indexOf(var7) >= 0) {
               var2 = false;
            }
         } else {
            int var5 = var6 == ' '
               ? 4
               : (var6 == 9888 ? 9 : ("il.,:;!|'".indexOf(var6) >= 0 ? 2 : (var6 == 'I' || var6 == 't' ? 4 : (var6 != 'f' && var6 != 'k' ? 6 : 5))));
            var3 += var5 + (var2 ? 1 : 0);
         }
      }

      return var3;
   }

   private static String centerMaintenance(String var0) {
      return " ".repeat(Math.max(0, (260 - maintenanceWidth(var0)) / 8)) + var0;
   }

   public static String motd(Object var0) {
      boolean var1 = Boolean.TRUE.equals(field(var0, "closed"));
      if (var1) {
         return Boolean.TRUE.equals(field(var0, "counting"))
            ? centerMaintenance("&4⚠ &c&lTPoD NETZWERK &4⚠") + "\n" + centerMaintenance("&cDas Netzwerk startet gleich neu!")
            : centerMaintenance("&4⚠ &c&lTPoD NETZWERK &4⚠") + "\n" + centerMaintenance("&cWir sind aktuell in Wartung!");
      } else {
         return center(String.valueOf(field(var0, "line1"))) + "\n" + center(String.valueOf(field(var0, "line2")));
      }
   }

   public static String kick() {
      return color("&cDas Netzwerk startet im Moment neu!\n\n&7&oIn Kürze sollte das Netzwerk wieder online sein.");
   }

   public static String kickJoin(Object var0) {
      return Boolean.TRUE.equals(field(var0, "counting"))
         ? kick()
         : color(
            "&cAktuell befindet sich TPoD in Wartungen!\n\n&7Für weitere Informationen im Bezug auf die Wartungsarbeiten\n&7kannst du dich in unserem &bDiscord &7informieren.\n\n&7Einladungslink zu unserem Discord:\n&bdiscord.gg/udgwSGF26"
         );
   }

   public static List<String> tab(Object var0, String var1, Object var2, String[] var3) {
      try {
         if (!Boolean.TRUE.equals(call(var2, "hasPermission", "tpodcore.maintenance.admin")) && !Boolean.TRUE.equals(call(var2, "isOp"))) {
            return Collections.emptyList();
         }

         ArrayList var4 = new ArrayList();
         if (var3.length == 1) {
            if (var1.equals("adminserverneustart")) {
               var4.addAll(Arrays.asList("close", "open"));
            }

            if (var1.equals("adminwhitelist")) {
               var4.addAll(Arrays.asList("add", "remove", "list"));
            }

            if (var1.equals("adminmotd")) {
               var4.addAll(Arrays.asList("1", "2", "line1", "line2"));
            }
         } else if (var3.length == 2 && var1.equals("adminserverneustart") && var3[0].equalsIgnoreCase("close")) {
            for (int var8 = 1; var8 <= 15; var8++) {
               var4.add(Integer.toString(var8));
            }
         } else if (var3.length == 2 && var1.equals("adminwhitelist")) {
            for (Object var6 : (Collection)GuiSkin490.invoke(Class.forName("org.bukkit.Bukkit").getMethod("getOnlinePlayers"), null, new Object[0])) {
               var4.add(String.valueOf(call(var6, "getName")));
            }
         }

         String var9 = var3.length == 0 ? "" : var3[var3.length - 1].toLowerCase(Locale.ROOT);
         var4.removeIf(var1x -> !var1x.toLowerCase(Locale.ROOT).startsWith(var9));
         return var4;
      } catch (Exception var7) {
         return Collections.emptyList();
      }
   }

   private static void say(String var0) throws Exception {
      GuiSkin490.invoke(Class.forName("org.bukkit.Bukkit").getMethod("broadcastMessage", String.class), null, new Object[]{color(var0)});
   }

   public static boolean announced(int var0) {
      return var0 > 0 && (var0 % 60 == 0 || var0 == 30 || var0 <= 5);
   }

   public static void deliver(Object var0, int var1, Collection<?> var2, Consumer<String> var3) {
      if (announced(var1)) {
         MaintenanceGate.activate(var0, var1);
         String var4 = var1 >= 60 ? var1 / 60 + (var1 == 60 ? " Minute" : " Minuten") : var1 + (var1 == 1 ? " Sekunde" : " Sekunden");
         if (var1 == 30) {
            var3.accept(
               color(
                  " \n \n&c&lDas Netzwerk startet gleich neu!\n&8• &7&oBeim Neustart werden alle Daten extra gesichert!\n \n&8• &7&oAlle Spieler werden der Reihe nach in Kürze &c&ogekickt&7&o!\n \n "
               )
            );
         } else {
            var3.accept(color(" \n \n&c&lDas Netzwerk startet gleich neu!\n&cNeustart in: &e" + var4 + "\n \n "));
         }

         for (Object var6 : var2) {
            try {
               call(var6, "sendTitle", color("&c&lSERVER NEUSTART"), color("&7&oin &e&o" + var4), 0, 30, 10);
            } catch (Exception var9) {
            }

            if (var1 != 30) {
               try {
                  call(var6, "playSound", call(var6, "getLocation"), "minecraft:block.note_block.pling", 1.0F, 1.0F);
               } catch (Exception var8) {
               }
            }
         }
      }
   }

   public static void countdown(Object var0, int var1) {
      if (announced(var1)) {
         try {
            Collection var2 = (Collection)GuiSkin490.invoke(Class.forName("org.bukkit.Bukkit").getMethod("getOnlinePlayers"), null, new Object[0]);
            deliver(var0, var1, var2, var0x -> Bukkit.broadcast(LegacyComponentSerializer.legacySection().deserialize(var0x)));
         } catch (Exception var3) {
            Logger.getLogger("TPoD-Core").warning("Neustart-Ankündigung fehlgeschlagen: " + var3.getClass().getSimpleName());
         }
      }
   }

   public static void start(Object var0) {
      Object var1 = field(var0, "seconds");
      if (var1 instanceof Number) {
         countdown(var0, ((Number)var1).intValue());
      }
   }

   private static void applyClosed(PaperServerListPingEvent var0, String var1) {
      var0.setMotd(var1);
      var0.setProtocolVersion(-1);
      var0.setVersion("§cWARTUNGSARBEITEN");
      var0.setMaxPlayers(-1);
      var0.getListedPlayers().clear();
   }

   public static boolean restoreMaintenancePing(PaperServerListPingEvent var0) {
      String var1 = CLOSED_PINGS.get(var0);
      if (var1 == null) {
         return false;
      }

      applyClosed(var0, var1);
      return true;
   }

   public static void ping(Object var0, Object var1) {
      String var2 = color(motd(var0));
      if (var1 instanceof PaperServerListPingEvent var3) {
         if (Boolean.TRUE.equals(field(var0, "closed"))) {
            CLOSED_PINGS.put(var3, var2);
            applyClosed(var3, var2);
         } else {
            CLOSED_PINGS.remove(var3);
            var3.setMotd(var2);
         }
      } else if (var1 instanceof ServerListPingEvent var4) {
         var4.setMotd(var2);
      }
   }
}
