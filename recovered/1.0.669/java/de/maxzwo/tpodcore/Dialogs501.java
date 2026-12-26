package de.maxzwo.tpodcore;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

public final class Dialogs501 {
   static final String API = "io.papermc.paper.registry.data.dialog.";

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return Ui501.call(var0, var1, var2);
   }

   static Object stat(String var0, String var1, Object... var2) throws Exception {
      return Ui501.stat(var0, var1, var2);
   }

   static Object c(String var0) throws Exception {
      return Ui501.component(var0);
   }

   static Object action(Object var0, Runnable var1) throws Exception {
      UUID var2 = (UUID)call(var0, "getUniqueId");
      Object var3 = PlayerSystems479.proxy("io.papermc.paper.registry.data.dialog.action.DialogActionCallback", (var2x, var3x, var4x) -> {
         if (var3x.getName().equals("accept")) {
            if (var2.equals(call(var4x[1], "getUniqueId"))) {
               PlayerSystems479.later(var1);
            }

            return null;
         } else {
            return PlayerSystems479.objectMethod(var2x, var3x, var4x);
         }
      });
      Object var4 = stat("net.kyori.adventure.text.event.ClickCallback$Options", "builder");
      call(var4, "uses", 1);
      call(var4, "lifetime", Duration.ofMinutes(5L));
      return stat("io.papermc.paper.registry.data.dialog.action.DialogAction", "customClick", var3, call(var4, "build"));
   }

   static Object button(String var0, int var1, Object var2) throws Exception {
      return stat("io.papermc.paper.registry.data.dialog.ActionButton", "create", c(var0), null, var1, var2);
   }

   static void show(Object var0, String var1, List<Object> var2, Object var3) throws Exception {
      showInputs(var0, var1, var2, var3, List.of());
   }

   static void showInputs(Object var0, String var1, List<Object> var2, Object var3, List<Object> var4) throws Exception {
      Settings536.showInputs(var0, var1, var2, var3, var4);
   }

   static Object body(String var0, int var1) throws Exception {
      return stat("io.papermc.paper.registry.data.dialog.body.DialogBody", "plainMessage", c(var0), var1);
   }

   public static void bug(Object var0) throws Exception {
      String var1 = Ui501.cfg("features.discord-url", "https://discord.gg/udgwSGF26");
      Object var2 = stat(
         "io.papermc.paper.registry.data.dialog.action.DialogAction", "staticAction", stat("net.kyori.adventure.text.event.ClickEvent", "openUrl", var1)
      );
      List var3 = List.of(
         body("&eDu hast einen Fehler gefunden?\n&fOder eine Funktion läuft nicht so, wie sie soll?", 560),
         body(
            "&fBitte melde den Fehler in einem &eSupport-Ticket &fauf unserem &9Discord\n&foder kontaktiere ein &eTeam-Mitglied &fprivat per &e/msg &foder über &9Discord&f.",
            560
         ),
         body("&7Wir sind stets bemüht, TPoD möglichst fehlerfrei zu halten und\n&7gemeldete Probleme schnellstmöglich zu beheben.", 560),
         body(
            "&fHandelt es sich um einen &cschwerwiegenden Fehler&f, melde diesen\n&fbitte &cumgehend &fund teile ihn &cnicht &föffentlich. Je schneller wir davon\n&ferfahren, desto schneller können wir reagieren.",
            560
         ),
         body("&x&2&E&8&B&3&CFür die Meldung schwerwiegender Fehler zeigen wir uns\nselbstverständlich auch mit einer kleinen Belohnung erkenntlich. ◕‿◕", 560)
      );
      Object var4 = stat(
         "io.papermc.paper.registry.data.dialog.type.DialogType",
         "multiAction",
         List.of(button("&f➜ &9Zum Discord", 250, var2)),
         button("&fVerstanden", 250, null),
         1
      );
      show(var0, "", var3, var4);
   }

   public static void settings(Object var0) throws Exception {
      SettingsMenu503.show(var0, "Deine Einstellungen");
   }
}
