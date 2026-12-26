package de.maxzwo.tpodcore;

public final class CurrentRankText {
   private CurrentRankText() {
   }

   public static String format(String var0) {
      return RankCommands.nameColor(var0) + RankCommands.display(var0);
   }
}
