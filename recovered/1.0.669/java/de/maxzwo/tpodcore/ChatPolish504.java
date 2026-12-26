package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.Arrays;

public final class ChatPolish504 {
   public static boolean arguments(Object var0, String[] var1, int var2) {
      return var1.length <= var2 || content(var0, String.join(" ", Arrays.copyOfRange(var1, var2, var1.length)));
   }

   public static boolean content(Object var0, String var1) {
      if (!Moderation511.canChat(var0)) {
         return false;
      }

      String var2 = var1 == null ? "" : var1;
      var2 = var2.replaceAll("\\ue000.\\ue001", "")
         .replaceAll("(?i)(?:[&§]x(?:[&§][0-9a-f]){6})|(?:[&§]#[0-9a-f]{6})|(?:[&§][0-9a-fk-orxghijpqs])", "")
         .replaceAll("[\\s\\p{Z}\\p{Cf}]", "");
      if (!var2.isEmpty() && !var2.matches("(?s).*[\\p{Cc}].*")) {
         return true;
      }

      PlayerSystems479.msg(
         var0, "&cDeine Nachricht konnte nicht abgeschickt werden, da du unerlaubte Sonderzeichen oder eine Nachricht ohne Inhalt abgesendet hast."
      );
      return false;
   }

   static boolean afk(Object var0) {
      try {
         return String.valueOf(Settings503.call(Settings503.call(var0, "getWorld"), "getName")).equalsIgnoreCase("afk");
      } catch (Exception var1) {
         return false;
      }
   }

   static Object prefix(Object var0) throws Exception {
      Object var1 = RankCommands.component(afk(var0) ? "§8<§c§lAFK-MSG§8> " : "§8<§e§lMSG§8> ");
      if (afk(var0)) {
         String var2 = "-/-";

         try {
            Method var3 = Class.forName("de.maxzwo.tpodcore.Patch270").getDeclaredMethod("afkDuration", Object.class);
            var3.setAccessible(true);
            var2 = String.valueOf(var3.invoke(null, var0));
         } catch (Exception var4) {
         }

         Object var5 = RankCommands.component("§b§oDer Spieler ist vermutlich AFK!\n§8[§b§lℹ§8] §7§oBefindet sich seit §e§o" + var2 + " §7§oauf dem AFK-Server");
         var1 = Settings503.call(var1, "hoverEvent", Settings503.stat("net.kyori.adventure.text.event.HoverEvent", "showText", var5));
      }

      return var1;
   }

   static String label(Object var0, Object var1) {
      if (RankBadges490.active(var0)) {
         try {
            return RankBadges490.badge(var1) + " §f" + Settings503.call(var1, "getName");
         } catch (Exception var2) {
         }
      }

      return TagPrefix320.format(var1);
   }

   public static void messagePair(Object var0, Object var1, String var2) {
      try {
         if (!content(var0, var2) || !Settings503.allowed(var0, var1, "msg", true)) {
            return;
         }

         String var3 = ProfileInfo472.render(Settings503.smileys(var0, var2));
         Object var4 = prefix(var1);
         var4 = Settings503.call(var4, "append", RankCommands.component("§7Du §8» " + label(var0, var1) + "§f: §f" + var3));
         Object var5 = prefix(var0);
         var5 = Settings503.call(var5, "append", RankCommands.component(label(var1, var0) + " §8» §7Dir§f: §f" + var3));
         Settings503.call(var0, "sendMessage", var4);
         Settings503.call(var1, "sendMessage", var5);
         Sounds505.notification(var1, "msg");
      } catch (Exception var6) {
         PlayerSystems479.error(var6);
      }
   }
}
