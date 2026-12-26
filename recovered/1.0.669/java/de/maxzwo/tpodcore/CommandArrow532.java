package de.maxzwo.tpodcore;

public final class CommandArrow532 {
   public static Object row(CommandBook481.Entry var0) throws Exception {
      int var1 = Math.max(0, Math.min(PlayerSystems479.RANKS.size() - 1, CommandBook481.minimum(var0.command())));
      String var2 = PlayerSystems479.RANKS.get(var1);
      Object var3 = Format532.component((var1 == 4 ? "&s" : (var1 == 6 ? "&h" : (var1 == 7 ? "&e" : var0.color()))) + "►");
      Object var4 = Settings503.stat(
         "net.kyori.adventure.text.event.HoverEvent",
         "showText",
         Format532.component(
            var1 == 7
               ? "&6Jr&eSupporter"
               : (var1 == 9 ? "&eSupporter&6+" : (var1 == 11 ? "&5Moderator&d+" : RankColor446.color(var2) + RankCommands.display(var2)))
         )
      );
      var3 = Settings503.call(var3, "hoverEvent", var4);
      Object var5 = Settings503.call(Format532.component(""), "append", var3);
      return Settings503.call(var5, "append", Format532.component(" &0&o/" + var0.display()));
   }
}
