package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

public final class ChatSmileysSystem170 {
   private static Object plugin;
   private static Object executorProxy;
   private static final List<Object> KEEP = new ArrayList<>();
   private static boolean signListenerRegistered;
   private static final Pattern COINS = Pattern.compile("(?iu)(?<!\\p{L})münzen(?!\\p{L})");

   private ChatSmileysSystem170() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      bindCommand();
      if (!signListenerRegistered) {
         registerSignListener();
         signListenerRegistered = true;
      }
   }

   static String replaceSmileys(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         String var1 = replaceBase(var0);
         return COINS.matcher(var1).replaceAll("⛂");
      } else {
         return var0;
      }
   }

   private static String replaceSmileysForSign(String var0) {
      return var0 != null && !var0.isEmpty() ? replaceBase(var0) : var0;
   }

   private static String replaceBase(String var0) {
      String var1 = var0;
      String[][] var2 = new String[][]{
         {":-)", "◕‿◕"},
         {";-)", "◕‿◕"},
         {":)", "◕‿◕"},
         {";)", "◕‿◕"},
         {":-(", "◕︵◕"},
         {";-(", "◕︵◕"},
         {":(", "◕︵◕"},
         {";(", "◕︵◕"},
         {"o.O", "⊙_◉"},
         {"O.o", "◉_⊙"},
         {"^^", "^‿^"},
         {">>", "»"},
         {"<<", "«"},
         {"<3", "❤"},
         {",/", "✔"},
         {"><", "✖"}
      };

      for (String[] var6 : var2) {
         var1 = var1.replace(var6[0], var6[1]);
      }

      return var1;
   }

   private static void bindCommand() throws Exception {
      Object var0 = Reflect168.call(plugin, "getCommand", "chatsmileys");
      if (var0 != null) {
         ClassLoader var1 = plugin.getClass().getClassLoader();
         Class var2 = Class.forName("org.bukkit.command.CommandExecutor", true, var1);
         executorProxy = SafeProxy329.newProxyInstance(var1, new Class[]{var2}, (var0x, var1x, var2x) -> {
            String var3 = var1x.getName();
            if (var3.equals("toString")) {
               return "TPoD-ChatSmileys-183";
            } else if (var3.equals("hashCode")) {
               return System.identityHashCode(var0x);
            } else if (var3.equals("equals")) {
               return var0x == var2x[0];
            } else if (!var3.equals("onCommand")) {
               return null;
            } else {
               Object var4 = var2x[0];
               if (!isPlayer(var4)) {
                  Reflect168.send(var4, "&cDieser Befehl kann nur als Spieler benutzt werden.");
                  return Boolean.TRUE;
               } else {
                  openBook(var4);
                  return Boolean.TRUE;
               }
            }
         });
         Reflect168.call(var0, "setExecutor", executorProxy);
         KEEP.add(executorProxy);
      }
   }

   private static void registerSignListener() throws Exception {
      ClassLoader var0 = plugin.getClass().getClassLoader();
      Class var1 = Class.forName("org.bukkit.event.Listener", true, var0);
      Class var2 = Class.forName("org.bukkit.plugin.EventExecutor", true, var0);
      Class var3 = Class.forName("org.bukkit.event.block.SignChangeEvent", true, var0);
      Class var4 = Class.forName("org.bukkit.event.EventPriority", true, var0);
      Enum var5 = Enum.valueOf(var4.asSubclass(Enum.class), "HIGHEST");
      Object var6 = SafeProxy329.newProxyInstance(var0, new Class[]{var1}, (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x, "TPoD-SignSmileys-183"));
      Object var7 = SafeProxy329.newProxyInstance(var0, new Class[]{var2}, (var0x, var1x, var2x) -> {
         if (var1x.getName().equals("execute")) {
            try {
               applyToSign(var2x[1]);
            } catch (Throwable var4x) {
            }

            return null;
         } else {
            return objectMethod(var0x, var1x, var2x, "TPoD-SignSmileysExecutor-183");
         }
      });
      Class var8 = Class.forName("org.bukkit.Bukkit", true, var0);
      Object var9 = Reflect168.callStatic(var8, "getPluginManager");
      Reflect168.call(var9, "registerEvent", var3, var6, var5, var7, plugin, Boolean.FALSE);
      KEEP.add(var6);
      KEEP.add(var7);
   }

   private static void applyToSign(Object var0) throws Exception {
      for (int var1 = 0; var1 < 4; var1++) {
         try {
            Object var2 = Reflect168.call(var0, "getLine", var1);
            String var3 = var2 == null ? "" : String.valueOf(var2);
            String var4 = replaceSmileysForSign(var3);
            if (!Objects.equals(var3, var4)) {
               Reflect168.call(var0, "setLine", var1, var4);
            }
         } catch (Throwable var5) {
         }
      }
   }

   private static String bookLine(String var0, String var1) {
      int var2 = var0.codePointCount(0, var0.length());
      int var3 = Math.max(1, 6 - var2) + 2;
      if ("◕‿◕".equals(var0)) {
         var3++;
      }

      return "§0" + var0 + " ".repeat(var3) + "► " + var1;
   }

   private static void openBook(Object var0) throws Exception {
      ClassLoader var1 = plugin.getClass().getClassLoader();
      Class var2 = Class.forName("org.bukkit.Material", true, var1);
      Enum var3 = Enum.valueOf(var2.asSubclass(Enum.class), "WRITTEN_BOOK");
      Class var4 = Class.forName("org.bukkit.inventory.ItemStack", true, var1);
      Object var5 = var4.getConstructor(var2).newInstance(var3);
      Object var6 = Reflect168.call(var5, "getItemMeta");
      Reflect168.call(var6, "setTitle", "Chat Smileys");
      Reflect168.call(var6, "setAuthor", "Server");
      String var7 = String.join(
         "\n",
         "§9§lChat Smileys",
         "",
         "§0Smiley | Eingabe",
         bookLine("❤", "<3"),
         bookLine("✔", ",/"),
         bookLine("✖", "><"),
         bookLine("◕‿◕", ":) ;) :-) ;-)"),
         bookLine("◕︵◕", ":( ;( :-( ;-("),
         bookLine("⊙_◉", "o.O"),
         bookLine("◉_⊙", "O.o"),
         bookLine("^‿^", "^^"),
         bookLine("»", ">>"),
         bookLine("«", "<<")
      );
      Reflect168.call(var6, "addPage", new String[]{var7});
      Reflect168.call(var5, "setItemMeta", var6);
      Reflect168.call(var0, "openBook", var5);
   }

   private static boolean isPlayer(Object var0) {
      if (var0 == null) {
         return false;
      }

      try {
         Class var1 = Class.forName("org.bukkit.entity.Player", true, plugin.getClass().getClassLoader());
         return var1.isInstance(var0);
      } catch (Throwable var2) {
         return var0.getClass().getName().endsWith("Player");
      }
   }

   private static Object objectMethod(Object var0, Method var1, Object[] var2, String var3) {
      switch (var1.getName()) {
         case "toString":
            return var3;
         case "hashCode":
            return System.identityHashCode(var0);
         case "equals":
            return var0 == (var2 == null ? null : var2[0]);
         default:
            return null;
      }
   }
}
