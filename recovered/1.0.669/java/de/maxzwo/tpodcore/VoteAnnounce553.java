package de.maxzwo.tpodcore;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;

public final class VoteAnnounce553 {
   public static int receive(VoteStore552 var0, UUID var1, String var2, String var3, String var4, long var5, int var7, int var8, int var9, long var10) throws Exception {
      int var12 = var0.receive(var1, var2, var3, var4, var5, var7, var8, var9, var10);
      if (var12 >= 0 && Instant.ofEpochMilli(var5).atZone(Vote552.ZONE).toLocalDate().equals(LocalDate.now(Vote552.ZONE))) {
         Vote552.safe(() -> announce(var1, var2));
      }

      return var12;
   }

   static boolean eligible(UUID var0, UUID var1, Set<String> var2) {
      return !var0.equals(var1) && !var2.containsAll(Vote552.SERVICES);
   }

   static Object message(String var0) throws Exception {
      Object var1 = Vote552.component(
         "\n&8[&b✦&8] &fVielen Dank an "
            + var0
            + " &ffür's &bVoten!\n     &fVote auch du für &bVotecoins&f, die du für\n     &etolle Items &fumtauschen kannst! &8» "
      );
      Object var2 = Vote552.component("&b“/VOTE”");
      var2 = Vote552.call(var2, "clickEvent", Vote552.stat("net.kyori.adventure.text.event.ClickEvent", "runCommand", "/vote links"));
      var2 = Vote552.call(
         var2, "hoverEvent", Vote552.stat("net.kyori.adventure.text.event.HoverEvent", "showText", Vote552.component("&bKlicke, um die Votelinks zu öffnen."))
      );
      return Vote552.call(Vote552.call(var1, "append", var2), "append", Vote552.component("\n"));
   }

   static void announce(UUID var0, String var1) throws Exception {
      Object var2 = Vote552.stat("org.bukkit.Bukkit", "getPlayer", var0);
      Object var3 = var2 == null ? Vote552.stat("org.bukkit.Bukkit", "getOfflinePlayer", var0) : var2;
      String var4 = Vote552.core("RankColor446", "color", Vote552.core("PlayerSystems479", "group", var3)).toString();
      Object var5 = message(var4 + var1);
      LocalDate var6 = LocalDate.now(Vote552.ZONE);

      for (Object var8 : (Collection)Vote552.stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
         if (eligible(Vote552.id(var8), var0, Vote552.store.sites(Vote552.id(var8), var6))
            && (var2 == null || Boolean.TRUE.equals(Vote552.call(var8, "canSee", var2)))) {
            Vote552.call(var8, "sendMessage", var5);
         }
      }
   }
}
