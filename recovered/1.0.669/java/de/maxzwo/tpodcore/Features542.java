package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.List;

public final class Features542 {
   static boolean installed;

   public static String friendLabel(Object var0) {
      return "Deine Freunde hervorheben " + (ResourcePack490.currentPack(var0) ? "&f\ue2f0&r" : "&e♥&r");
   }

   public static void support(Object var0) throws Exception {
      String var1 = Ui501.cfg("features.discord-url", "https://discord.gg/udgwSGF26");
      Object var2 = Settings503.stat(
         "io.papermc.paper.registry.data.dialog.action.DialogAction",
         "staticAction",
         Settings503.stat("net.kyori.adventure.text.event.ClickEvent", "openUrl", var1)
      );
      List var3 = List.of(
         Dialogs501.body("&eDu benötigst Hilfe?", 560),
         Dialogs501.body("&fBei Fragen oder Problemen kannst du jederzeit ein &eTeam-Mitglied\n&fprivat per &e/msg &fanschreiben.", 560),
         Dialogs501.body(
            "&fFür ausführlichere Anliegen empfehlen wir dir, ein &eSupport-Ticket\n&fauf unserem &9Discord &fzu erstellen. Dort kann sich unser Team in\n&fRuhe um dein Anliegen kümmern.",
            560
         ),
         Dialogs501.body("&7Bitte beschreibe dein Anliegen möglichst genau, damit wir dir\n&7schnellstmöglich helfen können.", 560)
      );
      Object var4 = Settings503.stat(
         "io.papermc.paper.registry.data.dialog.type.DialogType",
         "multiAction",
         List.of(Dialogs501.button("&f➜ &9Zum Discord", 240, var2)),
         Dialogs501.button("Verstanden", 240, null),
         1
      );
      Settings536.showInputs(var0, "", var3, var4, List.of());
   }

   public static boolean command(Object var0, String[] var1) {
      try {
         if (!Class.forName("org.bukkit.entity.Player").isInstance(var0)) {
            Format532.msg(var0, "&cDieser Befehl kann nur im Spiel verwendet werden.");
            return true;
         }

         support(var0);
      } catch (Exception var3) {
         PlayerSystems479.error(var3);
      }

      return true;
   }

   public static void install(Object var0) throws Exception {
      if (!installed) {
         Moderation542.schema();
         Systems517.command(var0, "support", Features542::command);
         Object var1 = Settings503.call(var0, "getCommand", "support");
         if (var1 != null) {
            Settings503.call(
               var1,
               "setTabCompleter",
               PlayerSystems479.proxy(
                  "org.bukkit.command.TabCompleter",
                  (var0x, var1x, var2x) -> var1x.getName().equals("onTabComplete") ? List.of() : PlayerSystems479.objectMethod(var0x, var1x, var2x)
               )
            );
         }

         Object var2 = Settings503.call(var0, "getConfig");
         Settings503.call(var2, "set", "rank-benefits.commands.support.minimum-rank", "spieler");
         Settings503.call(var2, "set", "rank-benefits.commands.support.prepared-only", false);
         Settings503.call(var0, "saveConfig");
         installed = true;
      }
   }

   public static boolean allow(Object var0) {
      return Settings503.automessage(var0);
   }

   public static void legacyAuto(Object var0, String var1) throws Exception {
      if (allow(var0)) {
         Settings503.call(var0, "sendMessage", var1);
      }
   }

   public static void runtimeAuto(Object var0, String var1) throws Exception {
      if (allow(var0)) {
         Method var2 = Class.forName("de.maxzwo.tpodcore.RuntimeFix238").getDeclaredMethod("send", Object.class, String.class);
         var2.setAccessible(true);
         var2.invoke(null, var0, var1);
      }
   }
}
