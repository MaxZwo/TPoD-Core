package de.maxzwo.tpodcore;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.Bukkit;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;

public final class VoteReceipt601 {
   static final Map<UUID, Integer> pending = new ConcurrentHashMap<>();

   public static int receive(VoteStore552 var0, UUID var1, String var2, String var3, String var4, long var5, int var7, int var8, int var9, long var10) throws Exception {
      int var12 = var0.gold(var1);
      int var13 = VoteAnnounce553.receive(var0, var1, var2, var3, var4, var5, var7, var8, var9, var10);
      int var14 = Math.max(0, var0.gold(var1) - var12);
      pending.remove(var1);
      if (var13 >= 0 && var14 > 0 && Bukkit.getPlayer(var1) != null) {
         pending.put(var1, var14);
      }

      return var13;
   }

   static String golden(int var0, int var1) {
      return " &6▸ &fDu hast &6&o"
         + var0
         + (var0 == 1 ? " goldenen Votecoin" : " goldene Votecoins")
         + " &ferhalten!\n  &8» &7&oDu besitzt nun &6&o"
         + var1
         + (var1 == 1 ? " goldenen Votecoin." : " goldene Votecoins.");
   }

   static Component compose(int var0, int var1, int var2, int var3) {
      String var4 = "\n &bVielen Dank für deinen Vote &#E97451"
         + ChatSmileysSystem170.replaceSmileys("<3")
         + "\n\n &b▸ &fDu hast &b&o"
         + var0
         + " Votecoins &ferhalten!\n  &8» &7&oDu besitzt nun &b&o"
         + var1
         + " Votecoins.\n\n";
      if (var2 > 0) {
         var4 = var4 + golden(var2, var3) + "\n\n";
      }

      Component var5 = SpecialRewards576.text("&5&o/vote shop")
         .clickEvent(ClickEvent.runCommand("/vote shop"))
         .hoverEvent(HoverEvent.showText(SpecialRewards576.text("&bKlicke, um den Vote-Shop zu öffnen.")));
      return SpecialRewards576.text(var4 + "&8▸ &fTausche deine &bVotecoins &fin \"").append(var5).append(SpecialRewards576.text("&f\" ein.\n"));
   }

   public static void receipt(Object var0, int var1) throws Exception {
      Player var2 = (Player)var0;
      int var3 = pending.getOrDefault(var2.getUniqueId(), 0);
      pending.remove(var2.getUniqueId());
      var2.sendMessage(compose(var1, Vote552.points(var2), var3, Vote552.store.gold(var2.getUniqueId())));
      if (MenuSkin557.active(var2)) {
         var2.playSound(var2.getLocation(), "tpod:vote.receipt", SoundCategory.PLAYERS, 0.85F, 1.0F);
      } else {
         var2.playSound(var2.getLocation(), "entity.player.levelup", 0.65F, 1.1F);
      }
   }

   public static String adminFormat(String var0) {
      Matcher var1 = Pattern.compile("Du hast &6(\\d+) goldene[r]? Votecoin[s]? &7erhalten\\.").matcher(var0);
      Matcher var2 = Pattern.compile("Neuer Stand: &6(\\d+)").matcher(var0);
      return var1.find() && var2.find() ? "\n" + golden(Integer.parseInt(var1.group(1)), Integer.parseInt(var2.group(1))) + "\n" : var0;
   }
}
