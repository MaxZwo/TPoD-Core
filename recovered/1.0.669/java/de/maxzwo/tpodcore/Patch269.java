package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class Patch269 {
   private static volatile Object plugin;
   private static final Map<UUID, UUID> LAST_MSG = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> AFK_SINCE = new ConcurrentHashMap<>();

   private Patch269() {
   }

   public static void start(Object var0) {
      plugin = var0;

      try {
         SchedulerCompat.runTaskLater(var0, Patch269::installMsgCommands, 40L);
      } catch (Throwable var3) {
      }

      try {
         SchedulerCompat.runTaskTimer(var0, Patch269::pollAfk, 20L, 20L);
      } catch (Throwable var2) {
      }

      info("[269] Rangprefixe für Chat/MSG + AFK-MSG Hover aktiv.");
   }

   public static String displayName(Object var0) {
      if (var0 == null) {
         return "Spieler";
      }

      try {
         String var1 = primaryGroup(var0).toLowerCase(Locale.ROOT).replace(" ", "");

         String var2 = switch (var1) {
            case "op", "op" -> "&3Inhaber&f &7| &f";
            case "admin" -> "&cAdmin&f &7| &f";
            case "developer" -> "&cDeveloper&f &7| &f";
            case "moderator+", "moderatorplus" -> "&5Moderator&d+&f &7| &f";
            case "moderator" -> "&5Moderator&f &7| &f";
            case "supporter+", "supporterplus" -> "&eSupporter&6+&f &7| &f";
            case "supporter" -> "&eSupporter&f &7| &f";
            case "jrsupporter" -> "&6Jr&eSupporter&f &7| &f";
            case "builder" -> "#85D344Builder&f &7|  &f";
            case "youtuber" -> "&cYou&ftuber&f &7| &f";
            case "streamer" -> "#6340A3Streamer&f &7| &f";
            case "platin" -> "&bPlatin&f &7| &f";
            case "legend" -> "&aLegend&f &7| &f";
            case "hero" -> "&dHero&f &7| &f";
            case "default" -> "&7Spieler&f &7| &f";
            default -> "";
         };
         String var7 = String.valueOf(invokeCompatible(plugin, "tabRankColor", var0));
         if ("null".equals(var7)) {
            var7 = "§f";
         }

         String var8 = String.valueOf(invokeCompatible(var0, "getName"));
         return color(var2) + var7 + var8;
      } catch (Throwable var6) {
         try {
            return String.valueOf(invokeCompatible(var0, "getName"));
         } catch (Throwable var5) {
            return "Spieler";
         }
      }
   }

   private static String primaryGroup(Object var0) throws Exception {
      return Patch359Helper.resolvedPrimaryGroup(var0);
   }

   private static void installMsgCommands() {
      try {
         setExecutor("msg", Patch269::handleMsg);
      } catch (Throwable var3) {
         log("msg", var3);
      }

      try {
         setExecutor("reply", Patch269::handleReply);
      } catch (Throwable var2) {
         log("reply", var2);
      }

      try {
         setExecutor("r", Patch269::handleReply);
      } catch (Throwable var1) {
      }
   }

   private static void setExecutor(String var0, Patch269.Cmd var1) throws Exception {
      Object var2 = invokeCompatible(plugin, "getCommand", var0);
      if (var2 != null) {
         Class var3 = Class.forName("org.bukkit.command.CommandExecutor");
         Object var4 = SafeProxy329.newProxyInstance(var3.getClassLoader(), new Class[]{var3}, (var2x, var3x, var4x) -> {
            if ("onCommand".equals(var3x.getName())) {
               Object var5 = var4x[0];
               String[] var6 = (String[])var4x[3];

               try {
                  return var1.run(var5, var6);
               } catch (Throwable var8) {
                  log("command-" + var0, var8);
                  return true;
               }
            } else if ("toString".equals(var3x.getName())) {
               return "TPoDCore269-" + var0;
            } else if ("hashCode".equals(var3x.getName())) {
               return System.identityHashCode(var2x);
            } else {
               return "equals".equals(var3x.getName()) ? var2x == var4x[0] : null;
            }
         });
         invokeCompatible(var2, "setExecutor", var4);
      }
   }

   private static boolean handleMsg(Object var0, String[] var1) throws Exception {
      if (!ChatPolish504.arguments(var0, var1, 1)) {
         return true;
      } else if (!isPlayer(var0)) {
         return true;
      } else if (var1.length < 2) {
         sendLegacy(var0, "&cBenutze: &7/msg <Spieler> <Nachricht>");
         return true;
      } else {
         Object var2 = getPlayerExact(var1[0]);
         if (var2 == null) {
            sendLegacy(var0, "&cDieser Spieler ist nicht online!");
            return true;
         } else {
            String var3 = String.join(" ", Arrays.copyOfRange(var1, 1, var1.length));
            UUID var4 = uuid(var0);
            UUID var5 = uuid(var2);
            LAST_MSG.put(var4, var5);
            LAST_MSG.put(var5, var4);
            deliverPair(var0, var2, var3);
            return true;
         }
      }
   }

   private static boolean handleReply(Object var0, String[] var1) throws Exception {
      if (!ChatPolish504.arguments(var0, var1, 0)) {
         return true;
      } else if (!isPlayer(var0)) {
         return true;
      } else if (var1.length < 1) {
         sendLegacy(var0, "&cBenutze: &7/r <Nachricht>");
         return true;
      } else {
         UUID var2 = LAST_MSG.get(uuid(var0));
         if (var2 == null) {
            sendLegacy(var0, "&cDu hast niemanden, dem du antworten kannst!");
            return true;
         } else {
            Object var3 = getPlayer(var2);
            if (var3 == null) {
               sendLegacy(var0, "&cDieser Spieler ist nicht online!");
               return true;
            } else {
               String var4 = String.join(" ", var1);
               LAST_MSG.put(uuid(var0), uuid(var3));
               LAST_MSG.put(uuid(var3), uuid(var0));
               deliverPair(var0, var3, var4);
               return true;
            }
         }
      }
   }

   private static void deliverPair(Object var0, Object var1, String var2) throws Exception {
      MsgFormat325.deliverPair(var0, var1, var2);
   }

   private static void sendMsgLine(Object var0, Object var1, String var2, boolean var3) {
      Patch270.sendMsgLine(var0, var1, var2, var3);
   }

   private static String duration(long var0) {
      long var2 = Math.max(0L, var0 / 1000L);
      if (var2 < 60L) {
         return var2 + (var2 == 1L ? " Sekunde" : " Sekunden");
      }

      long var4 = var2 / 60L;
      if (var4 < 60L) {
         return var4 + (var4 == 1L ? " Minute" : " Minuten");
      }

      long var6 = var4 / 60L;
      return var6 + (var6 == 1L ? " Stunde" : " Stunden");
   }

   private static void pollAfk() {
      try {
         long var0 = System.currentTimeMillis();
         HashSet var2 = new HashSet();

         for (Object var4 : onlinePlayers()) {
            UUID var5 = uuid(var4);
            var2.add(var5);
            if (isAfk(var4)) {
               AFK_SINCE.putIfAbsent(var5, var0);
            } else {
               AFK_SINCE.remove(var5);
            }
         }

         AFK_SINCE.keySet().retainAll(var2);
      } catch (Throwable var6) {
      }
   }

   private static boolean isAfk(Object var0) {
      try {
         Object var1 = invokeCompatible(var0, "getWorld");
         return "afk".equalsIgnoreCase(String.valueOf(invokeCompatible(var1, "getName")));
      } catch (Throwable var2) {
         return false;
      }
   }

   private static boolean isPlayer(Object var0) {
      try {
         return Class.forName("org.bukkit.entity.Player").isInstance(var0);
      } catch (Throwable var2) {
         return false;
      }
   }

   private static UUID uuid(Object var0) throws Exception {
      return (UUID)invokeCompatible(var0, "getUniqueId");
   }

   private static Object getPlayerExact(String var0) throws Exception {
      Class var1 = Class.forName("org.bukkit.Bukkit");
      return invokeStaticCompatible(var1, "getPlayerExact", var0);
   }

   private static Object getPlayer(UUID var0) throws Exception {
      Class var1 = Class.forName("org.bukkit.Bukkit");
      return invokeStaticCompatible(var1, "getPlayer", var0);
   }

   private static Collection<?> onlinePlayers() throws Exception {
      return (Collection<?>)invokeStaticCompatible(Class.forName("org.bukkit.Bukkit"), "getOnlinePlayers");
   }

   public static void sendMini(Object var0, String var1) throws Exception {
      Class var2 = Class.forName("net.kyori.adventure.text.minimessage.MiniMessage");
      Object var3 = GuiSkin490.invoke(var2.getMethod("miniMessage"), null, new Object[0]);
      Class var4 = Class.forName("net.kyori.adventure.text.Component");
      Object var5 = GuiSkin490.invoke(var2.getMethod("deserialize", String.class), var3, new Object[]{var1});
      Class var6 = Class.forName("net.kyori.adventure.audience.Audience");
      GuiSkin490.invoke(var6.getMethod("sendMessage", var4), var0, new Object[]{var5});
   }

   private static String legacyToMini(String var0) {
      if (var0 == null) {
         return "";
      }

      StringBuilder var1 = new StringBuilder();

      for (int var2 = 0; var2 < var0.length(); var2++) {
         char var3 = var0.charAt(var2);
         if (var3 == 167 && var2 + 1 < var0.length()) {
            char var4 = Character.toLowerCase(var0.charAt(++var2));
            if (var4 == 'x' && var2 + 12 < var0.length()) {
               StringBuilder var5 = new StringBuilder("#");
               boolean var6 = true;

               for (int var7 = 0; var7 < 6; var7++) {
                  if (var2 + 2 >= var0.length() || var0.charAt(var2 + 1) != 167) {
                     var6 = false;
                     break;
                  }

                  var5.append(var0.charAt(var2 + 2));
                  var2 += 2;
               }

               if (var6) {
                  var1.append("<").append(var5).append(">");
                  continue;
               }
            }

            String var8 = colorTag(var4);
            if (var8 != null) {
               var1.append(var8);
            }
         } else {
            if (var3 == '<' || var3 == '>' || var3 == '\\') {
               var1.append('\\');
            }

            var1.append(var3);
         }
      }

      return var1.toString();
   }

   private static String colorTag(char var0) {
      switch (var0) {
         case '0':
            return "<black>";
         case '1':
            return "<dark_blue>";
         case '2':
            return "<dark_green>";
         case '3':
            return "<dark_aqua>";
         case '4':
            return "<dark_red>";
         case '5':
            return "<dark_purple>";
         case '6':
            return "<gold>";
         case '7':
            return "<gray>";
         case '8':
            return "<dark_gray>";
         case '9':
            return "<blue>";
         case ':':
         case ';':
         case '<':
         case '=':
         case '>':
         case '?':
         case '@':
         case 'A':
         case 'B':
         case 'C':
         case 'D':
         case 'E':
         case 'F':
         case 'G':
         case 'H':
         case 'I':
         case 'J':
         case 'K':
         case 'L':
         case 'M':
         case 'N':
         case 'O':
         case 'P':
         case 'Q':
         case 'R':
         case 'S':
         case 'T':
         case 'U':
         case 'V':
         case 'W':
         case 'X':
         case 'Y':
         case 'Z':
         case '[':
         case '\\':
         case ']':
         case '^':
         case '_':
         case '`':
         case 'g':
         case 'h':
         case 'i':
         case 'j':
         case 'k':
         case 'p':
         case 'q':
         default:
            return null;
         case 'a':
            return "<green>";
         case 'b':
            return "<aqua>";
         case 'c':
            return "<red>";
         case 'd':
            return "<light_purple>";
         case 'e':
            return "<yellow>";
         case 'f':
            return "<white>";
         case 'l':
            return "<bold>";
         case 'm':
            return "<strikethrough>";
         case 'n':
            return "<underlined>";
         case 'o':
            return "<italic>";
         case 'r':
            return "<reset>";
      }
   }

   private static String escapeMini(String var0) {
      return var0 == null ? "" : var0.replace("\\", "\\\\").replace("<", "\\<").replace(">", "\\>");
   }

   private static String color(String var0) {
      if (var0 == null) {
         return "";
      }

      StringBuilder var1 = new StringBuilder();
      int var2 = 0;

      while (var2 < var0.length()) {
         if (var0.charAt(var2) == '#' && var2 + 7 <= var0.length()) {
            String var3 = var0.substring(var2 + 1, var2 + 7);
            if (var3.matches("[0-9A-Fa-f]{6}")) {
               var1.append('§').append('x');

               for (char var7 : var3.toCharArray()) {
                  var1.append('§').append(var7);
               }

               var2 += 7;
               continue;
            }
         }

         if (var2 + 1 < var0.length() && var0.charAt(var2) == '&') {
            var1.append('§').append(var0.charAt(var2 + 1));
            var2 += 2;
         } else {
            var1.append(var0.charAt(var2++));
         }
      }

      return var1.toString();
   }

   private static void sendLegacy(Object var0, String var1) {
      try {
         invokeCompatible(var0, "sendMessage", color(var1));
      } catch (Throwable var3) {
      }
   }

   private static Object invokeStaticCompatible(Class<?> var0, String var1, Object... var2) throws Exception {
      Method var3 = findCompatible(var0, var1, var2);
      return GuiSkin490.invoke(var3, null, var2);
   }

   private static Object invokeCompatible(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = findCompatible(var0.getClass(), var1, var2);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static Method findCompatible(Class<?> var0, String var1, Object[] var2) throws NoSuchMethodException {
      for (Method var6 : var0.getMethods()) {
         if (var6.getName().equals(var1) && compatible(var6.getParameterTypes(), var2)) {
            return var6;
         }
      }

      for (Method var10 : var0.getDeclaredMethods()) {
         if (var10.getName().equals(var1) && compatible(var10.getParameterTypes(), var2)) {
            var10.setAccessible(true);
            return var10;
         }
      }

      throw new NoSuchMethodException(var0.getName() + "." + var1);
   }

   private static boolean compatible(Class<?>[] var0, Object[] var1) {
      if (var0.length != var1.length) {
         return false;
      }

      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] != null) {
            Class var3 = wrap(var0[var2]);
            if (!var3.isAssignableFrom(var1[var2].getClass())) {
               return false;
            }
         }
      }

      return true;
   }

   private static Class<?> wrap(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == double.class) {
         return Double.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else {
         return var0 == char.class ? Character.class : var0;
      }
   }

   private static void info(String var0) {
      try {
         Object var1 = invokeCompatible(plugin, "getLogger");
         invokeCompatible(var1, "info", var0);
      } catch (Throwable var2) {
      }
   }

   private static void log(String var0, Throwable var1) {
      try {
         Object var2 = invokeCompatible(plugin, "getLogger");
         invokeCompatible(var2, "warning", "[269] " + var0 + ": " + root(var1));
      } catch (Throwable var3) {
      }
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null && var1.getCause() != var1) {
         var1 = var1.getCause();
      }

      return var1.getClass().getSimpleName() + ": " + var1.getMessage();
   }

   private interface Cmd {
      boolean run(Object var1, String[] var2) throws Exception;
   }
}
