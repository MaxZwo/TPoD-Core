package de.maxzwo.tpodcore;

public final class RequestButtons488 {
   private RequestButtons488() {
   }

   private static Object action(String var0, String var1, String var2) throws Exception {
      Object var3 = RankCommands.component(var0);
      var3 = RankCommands.call(var3, "clickEvent", RankCommands.stat("net.kyori.adventure.text.event.ClickEvent", "runCommand", var1));
      return RankCommands.call(
         var3, "hoverEvent", RankCommands.stat("net.kyori.adventure.text.event.HoverEvent", "showText", RankCommands.component("§b§o" + var2))
      );
   }

   public static void sendTpa(Object var0) {
      if (var0 != null) {
         try {
            Object var1 = RankCommands.component("    §8»   ");
            var1 = RankCommands.call(var1, "append", action("§7<§aAnnehmen§7>", "/tpaccept", "Klicke hier, um die Teleportanfrage anzunehmen."));
            var1 = RankCommands.call(var1, "append", action("    §7<§cAblehnen§7>", "/tpdeny", "Klicke hier, um die Teleportanfrage abzulehnen."));
            RankCommands.call(var0, "sendMessage", var1);
         } catch (Exception var2) {
            PlayerSystems479.msg(var0, "&7<&aAnnehmen: /tpaccept&7>    <&cAblehnen: /tpdeny&7>");
         }
      }
   }
}
