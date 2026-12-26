package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class TpaSystem168 {
   private final Object plugin;
   private final Map<UUID, TpaSystem168.Req> tpaRequests = new HashMap<>();
   private final Map<UUID, TpaSystem168.Req> tpahereRequests = new HashMap<>();
   private final List<Object> keep = new ArrayList<>();
   private static final long TIMEOUT = 60000L;

   private TpaSystem168(Object var1) {
      this.plugin = var1;
   }

   public static TpaSystem168 start(Object var0) throws Exception {
      TpaSystem168 var1 = new TpaSystem168(var0);
      var1.patchConfig();
      var1.bind("tpa", (var1x, var2) -> var1.request(var1x, var2, false));
      var1.bind("tpahere", (var1x, var2) -> var1.request(var1x, var2, true));
      var1.bind("tpaccept", (var1x, var2) -> var1.accept(var1x));
      var1.bind("tpdeny", (var1x, var2) -> var1.deny(var1x));
      var1.startExpiryTask();
      return var1;
   }

   public void reload() {
      try {
         this.patchConfig();
      } catch (Throwable var2) {
      }
   }

   private boolean request(Object var1, String[] var2, boolean var3) throws Exception {
      this.cleanupExpired(true);
      if (!this.isPlayer(var1)) {
         return true;
      }

      String var4 = var3 ? "commands.tpahere" : "commands.tpa";
      if (!this.hasPermission(var1, this.cfg(var4 + ".permission", var3 ? "tpodcore.tpahere" : "tpodcore.tpa"))) {
         return true;
      }

      if (this.isBlockedWorld(var1)) {
         Reflect168.send(var1, this.cfg(var4 + ".messages.not-citybuild", "&cDu bist aktuell nicht im CityBuild!"));
         return true;
      }

      if (var2 != null && var2.length >= 1) {
         Object var5 = this.playerByName(var2[0]);
         if (var5 != null && this.isOnline(var5)) {
            UUID var6 = Reflect168.uuid(var1);
            UUID var7 = Reflect168.uuid(var5);
            if (var6 == null || var7 == null) {
               return true;
            }

            if (var6.equals(var7)) {
               Reflect168.send(var1, this.cfg(var4 + ".messages.self", "&cDas ergibt doch kein Sinn.."));
               return true;
            }

            if (this.isBlockedWorld(var5)) {
               Reflect168.send(var1, this.cfg(var4 + ".messages.target-not-citybuild", "&cDer Spieler befindet sich aktuell nicht auf dem CityBuild!"));
               return true;
            }

            Map var8 = var3 ? this.tpahereRequests : this.tpaRequests;
            if (this.hasActiveFrom(var6, var3)) {
               Reflect168.send(var1, this.cfg(var4 + ".messages.cooldown", "&cDu hast bereits eine offene Teleportanfrage!"));
               return true;
            }

            TpaSystem168.Req var9 = (TpaSystem168.Req)var8.get(var7);
            if (var9 != null && !var9.expired()) {
               Reflect168.send(var1, this.cfg(var4 + ".messages.target-busy", "&cDieser Spieler hat bereits eine offene Teleportanfrage!"));
               return true;
            }

            if (var9 != null) {
               var8.remove(var7);
            }

            TpaSystem168.Req var10 = new TpaSystem168.Req(var6, var7, var3, System.currentTimeMillis());
            var8.put(var7, var10);
            String var11 = this.cfg(var4 + ".prefix", var3 ? "&8<&eTPAHERE&8>" : "&8<&eTPA&8>");
            String var12 = this.rankName(var5);
            String var13 = this.rankName(var1);
            String var14 = this.cfg(var4 + ".messages.sent", "%prefix% &eDu hast %target% &eeine Teleportanfrage gesendet.")
               .replace("%prefix%", var11)
               .replace("%target%", var12)
               .replace("%player%", var13);
            Reflect168.send(var1, var14);
            String var15 = var3
               ? "%prefix% &eDer Spieler %player% &8<%world%&8> &emöchte, dass du dich zu ihm teleportierst."
               : "%prefix% &eDer Spieler %player% &emöchte sich zu dir teleportieren.";
            String var16 = this.cfg(var4 + ".messages.received.line-1", var15)
               .replace("%prefix%", var11)
               .replace("%player%", var13)
               .replace("%target%", var12)
               .replace("%world%", this.worldDisplay(var1));
            Reflect168.send(var5, var16);
            this.sendButtons(var5, var4);
            return true;
         } else {
            Reflect168.send(var1, this.cfg(var4 + ".messages.offline", "&cDieser Spieler ist aktuell nicht online!"));
            return true;
         }
      } else {
         Reflect168.send(var1, this.cfg(var4 + ".messages.usage", var3 ? "&cBenutze: &7/tpahere <Spieler>" : "&cBenutze: &7/tpa <Spieler>"));
         return true;
      }
   }

   private boolean accept(Object var1) throws Exception {
      this.cleanupExpired(true);
      if (!this.isPlayer(var1)) {
         return true;
      } else {
         UUID var2 = Reflect168.uuid(var1);
         TpaSystem168.Req var3 = this.newest(var2);
         if (var3 == null) {
            Reflect168.send(var1, "&cDu hast aktuell keine offene Teleportanfrage!");
            return true;
         } else {
            this.remove(var3);
            Object var4 = this.playerByUuid(var3.requester);
            String var5 = var3.here ? "commands.tpahere" : "commands.tpa";
            String var6 = this.cfg(var5 + ".prefix", var3.here ? "&8<&eTPAHERE&8>" : "&8<&eTPA&8>");
            if (var4 == null || !this.isOnline(var4)) {
               Reflect168.send(var1, this.cfg(var5 + ".messages.offline", "&cDer Spieler ist nicht mehr online."));
               return true;
            } else if (!this.isBlockedWorld(var4) && !this.isBlockedWorld(var1)) {
               String var7 = this.rankName(var4);
               String var8 = this.rankName(var1);
               String var9 = this.cfg(var5 + ".messages.accepted-sender", "%prefix% %target% &ehat deine Teleportanfrage &eangenommen&e.")
                  .replace("%prefix%", var6)
                  .replace("%target%", var8)
                  .replace("%player%", var7);
               String var10 = this.cfg(var5 + ".messages.accepted-target", "%prefix% &eDu hast die Teleportanfrage von %player% &eangenommen&e.")
                  .replace("%prefix%", var6)
                  .replace("%target%", var8)
                  .replace("%player%", var7);
               Reflect168.send(var4, var9);
               Reflect168.send(var1, var10);
               Object var11 = var3.here ? var1 : var4;
               Object var12 = var3.here ? var4 : var1;
               Object var13 = Reflect168.call(var12, "getLocation");
               Reflect168.call(var11, "teleport", var13);
               return true;
            } else {
               Reflect168.send(var1, this.cfg(var5 + ".messages.cancelled", "%prefix% &cDie Teleportanfrage wurde abgebrochen.").replace("%prefix%", var6));
               return true;
            }
         }
      }
   }

   private boolean deny(Object var1) throws Exception {
      this.cleanupExpired(true);
      if (!this.isPlayer(var1)) {
         return true;
      }

      UUID var2 = Reflect168.uuid(var1);
      TpaSystem168.Req var3 = this.newest(var2);
      if (var3 == null) {
         Reflect168.send(var1, "&cDu hast aktuell keine offene Teleportanfrage!");
         return true;
      }

      this.remove(var3);
      Object var4 = this.playerByUuid(var3.requester);
      String var5 = var3.here ? "commands.tpahere" : "commands.tpa";
      String var6 = this.cfg(var5 + ".prefix", var3.here ? "&8<&eTPAHERE&8>" : "&8<&eTPA&8>");
      String var7 = this.rankName(var1);
      String var8 = var4 != null ? this.rankName(var4) : "Spieler";
      if (var4 != null && this.isOnline(var4)) {
         String var9 = this.cfg(var5 + ".messages.denied-sender", "%prefix% %target% &ehat deine Teleportanfrage &cabgelehnt&e.")
            .replace("%prefix%", var6)
            .replace("%target%", var7)
            .replace("%player%", var8);
         Reflect168.send(var4, var9);
      }

      String var10 = this.cfg(var5 + ".messages.denied-target", "%prefix% &eDu hast die Teleportanfrage von %player% &cabgelehnt&e.")
         .replace("%prefix%", var6)
         .replace("%target%", var7)
         .replace("%player%", var8);
      Reflect168.send(var1, var10);
      return true;
   }

   private TpaSystem168.Req newest(UUID var1) {
      TpaSystem168.Req var2 = this.tpaRequests.get(var1);
      TpaSystem168.Req var3 = this.tpahereRequests.get(var1);
      if (var2 != null && var2.expired()) {
         this.tpaRequests.remove(var1);
         var2 = null;
      }

      if (var3 != null && var3.expired()) {
         this.tpahereRequests.remove(var1);
         var3 = null;
      }

      if (var2 == null) {
         return var3;
      } else if (var3 == null) {
         return var2;
      } else {
         return var2.created >= var3.created ? var2 : var3;
      }
   }

   private void remove(TpaSystem168.Req var1) {
      (var1.here ? this.tpahereRequests : this.tpaRequests).remove(var1.target);
   }

   private boolean hasActiveFrom(UUID var1, boolean var2) {
      if (var1 == null) {
         return false;
      }

      long var3 = System.currentTimeMillis();

      for (TpaSystem168.Req var6 : (var2 ? this.tpahereRequests : this.tpaRequests).values()) {
         if (var1.equals(var6.requester) && var3 - var6.created < 60000L) {
            return true;
         }
      }

      return false;
   }

   private void cleanupExpired(boolean var1) {
      this.cleanupMap(this.tpaRequests, var1);
      this.cleanupMap(this.tpahereRequests, var1);
   }

   private void cleanupMap(Map<UUID, TpaSystem168.Req> var1, boolean var2) {
      long var3 = System.currentTimeMillis();
      Iterator var5 = var1.values().iterator();

      while (var5.hasNext()) {
         TpaSystem168.Req var6 = (TpaSystem168.Req)var5.next();
         if (var3 - var6.created >= 60000L) {
            var5.remove();
            if (var2) {
               try {
                  Object var7 = this.playerByUuid(var6.requester);
                  if (var7 != null && this.isOnline(var7)) {
                     String var8 = var6.here ? "commands.tpahere" : "commands.tpa";
                     String var9 = this.cfg(var8 + ".prefix", var6.here ? "&8<&eTPAHERE&8>" : "&8<&eTPA&8>");
                     Reflect168.send(var7, this.cfg(var8 + ".messages.expired", "%prefix% &cDie Teleportanfrage ist abgelaufen.").replace("%prefix%", var9));
                  }
               } catch (Throwable var10) {
               }
            }
         }
      }
   }

   private void startExpiryTask() throws Exception {
      ClassLoader var1 = this.plugin.getClass().getClassLoader();
      Class var2 = Class.forName("org.bukkit.Bukkit", true, var1);
      Object var3 = Reflect168.callStatic(var2, "getScheduler");
      Runnable var4 = () -> {
         try {
            this.cleanupExpired(true);
         } catch (Throwable var2x) {
         }
      };
      Object var5 = Reflect168.call(var3, "runTaskTimer", this.plugin, var4, 20L, 20L);
      this.keep.add(var4);
      this.keep.add(var5);
   }

   private void bind(String var1, TpaSystem168.Handler var2) throws Exception {
      Object var3 = Reflect168.call(this.plugin, "getCommand", var1);
      if (var3 != null) {
         ClassLoader var4 = this.plugin.getClass().getClassLoader();
         Class var5 = Class.forName("org.bukkit.command.CommandExecutor", true, var4);
         Object var6 = SafeProxy329.newProxyInstance(var4, new Class[]{var5}, (var2x, var3x, var4x) -> {
            String var5x = var3x.getName();
            if (var5x.equals("toString")) {
               return "TPoD-TPA-181-" + var1;
            }

            if (var5x.equals("hashCode")) {
               return System.identityHashCode(var2x);
            }

            if (var5x.equals("equals")) {
               return var2x == var4x[0];
            }

            if (!var5x.equals("onCommand")) {
               return null;
            }

            Object var6x = var4x[0];
            String[] var7 = var4x != null && var4x.length > 3 && var4x[3] instanceof String[] ? (String[])var4x[3] : new String[0];

            try {
               return var2.run(var6x, var7);
            } catch (Throwable var9) {
               return true;
            }
         });
         Reflect168.call(var3, "setExecutor", var6);
         this.keep.add(var6);
      }
   }

   private void sendButtons(Object var1, String var2) {
      try {
         ClassLoader var3 = this.plugin.getClass().getClassLoader();
         Class var4 = Class.forName("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer", true, var3);
         Object var5 = Reflect168.callStatic(var4, "legacySection");
         Class var6 = Class.forName("net.kyori.adventure.text.event.ClickEvent", true, var3);
         Class var7 = Class.forName("net.kyori.adventure.text.event.HoverEvent", true, var3);
         Object var8 = Reflect168.callStatic(var6, "runCommand", this.cfg(var2 + ".buttons.accept-command", "/tpaccept"));
         Object var9 = Reflect168.callStatic(var6, "runCommand", this.cfg(var2 + ".buttons.deny-command", "/tpdeny"));
         Object var10 = Reflect168.call(
            var5, "deserialize", Reflect168.color(this.cfg(var2 + ".buttons.hover-accept", "&b&oKlicke hier, um die Teleportanfrage anzunehmen."))
         );
         Object var11 = Reflect168.call(
            var5, "deserialize", Reflect168.color(this.cfg(var2 + ".buttons.hover-deny", "&b&oKlicke hier, um die Teleportanfrage abzulehnen."))
         );
         Object var12 = Reflect168.callStatic(var7, "showText", var10);
         Object var13 = Reflect168.callStatic(var7, "showText", var11);
         Object var14 = Reflect168.call(var5, "deserialize", Reflect168.color(this.cfg(var2 + ".buttons.prefix", "   &8» ")));
         Object var15 = Reflect168.call(var5, "deserialize", Reflect168.color(this.cfg(var2 + ".buttons.accept", "&8<&aANNEHMEN&8>")));
         Object var16 = Reflect168.call(var5, "deserialize", Reflect168.color(this.cfg(var2 + ".buttons.gap", " ")));
         Object var17 = Reflect168.call(var5, "deserialize", Reflect168.color(this.cfg(var2 + ".buttons.deny", "&8<&cABLEHNEN&8>")));
         var15 = Reflect168.call(var15, "clickEvent", var8);
         var15 = Reflect168.call(var15, "hoverEvent", var12);
         var17 = Reflect168.call(var17, "clickEvent", var9);
         var17 = Reflect168.call(var17, "hoverEvent", var13);
         Object var18 = Reflect168.call(var14, "append", var15);
         var18 = Reflect168.call(var18, "append", var16);
         var18 = Reflect168.call(var18, "append", var17);
         Reflect168.call(var1, "sendMessage", var18);
      } catch (Throwable var19) {
         Reflect168.send(var1, this.cfg(var2 + ".messages.received.line-2", "   &8» &8<&aANNEHMEN&8> &8<&cABLEHNEN&8>"));
      }
   }

   private void patchConfig() throws Exception {
      Object var1 = Reflect168.config(this.plugin);
      this.patch(var1, "commands.tpa.prefix", "&8<&eTPA&8>");
      this.patch(var1, "commands.tpa.permission", "tpodcore.tpa");
      this.patch(var1, "commands.tpa.messages.usage", "&cBenutze: &7/tpa <Spieler>");
      this.patch(var1, "commands.tpa.messages.not-citybuild", "&cDu bist aktuell nicht im CityBuild!");
      this.patch(var1, "commands.tpa.messages.offline", "&cDieser Spieler ist aktuell nicht online!");
      this.patch(var1, "commands.tpa.messages.self", "&cDas ergibt doch kein Sinn..");
      this.patch(var1, "commands.tpa.messages.target-not-citybuild", "&cDer Spieler befindet sich aktuell nicht auf dem CityBuild!");
      this.patch(var1, "commands.tpa.messages.cooldown", "&cDu hast bereits eine offene Teleportanfrage!");
      this.patch(var1, "commands.tpa.messages.target-busy", "&cDieser Spieler hat bereits eine offene Teleportanfrage!");
      this.patch(var1, "commands.tpa.messages.sent", "%prefix% &eDu hast %target% &eeine Teleportanfrage gesendet.");
      this.patch(var1, "commands.tpa.messages.received.line-1", "%prefix% &eDer Spieler %player% &emöchte sich zu dir teleportieren.");
      this.patch(var1, "commands.tpa.messages.received.line-2", "   &8» &8<&aANNEHMEN&8> &8<&cABLEHNEN&8>");
      this.patch(var1, "commands.tpa.messages.accepted-sender", "%prefix% %target% &ehat deine Teleportanfrage &eangenommen&e.");
      this.patch(var1, "commands.tpa.messages.accepted-target", "%prefix% &eDu hast die Teleportanfrage von %player% &eangenommen&e.");
      this.patch(var1, "commands.tpa.messages.denied-sender", "%prefix% %target% &ehat deine Teleportanfrage &cabgelehnt&e.");
      this.patch(var1, "commands.tpa.messages.denied-target", "%prefix% &eDu hast die Teleportanfrage von %player% &cabgelehnt&e.");
      this.patch(var1, "commands.tpa.messages.no-request", "&cDu hast aktuell keine offene Teleportanfrage!");
      this.patch(var1, "commands.tpa.messages.expired", "%prefix% &cDie Teleportanfrage ist abgelaufen.");
      this.patch(var1, "commands.tpa.messages.cancelled", "%prefix% &cDie Teleportanfrage wurde abgebrochen.");
      this.patch(var1, "commands.tpa.buttons.prefix", "   &8» ");
      this.patch(var1, "commands.tpa.buttons.gap", " ");
      this.patch(var1, "commands.tpa.buttons.accept", "&8<&aANNEHMEN&8>");
      this.patch(var1, "commands.tpa.buttons.deny", "&8<&cABLEHNEN&8>");
      this.patch(var1, "commands.tpa.buttons.hover-accept", "&b&oKlicke hier, um die Teleportanfrage anzunehmen.");
      this.patch(var1, "commands.tpa.buttons.hover-deny", "&b&oKlicke hier, um die Teleportanfrage abzulehnen.");
      this.patch(var1, "commands.tpa.buttons.accept-command", "/tpaccept");
      this.patch(var1, "commands.tpa.buttons.deny-command", "/tpdeny");
      this.patch(var1, "commands.tpahere.prefix", "&8<&eTPAHERE&8>");
      this.patch(var1, "commands.tpahere.permission", "tpodcore.tpahere");
      this.patch(var1, "commands.tpahere.messages.usage", "&cBenutze: &7/tpahere <Spieler>");
      this.patch(var1, "commands.tpahere.messages.not-citybuild", "&cDu bist aktuell nicht im CityBuild!");
      this.patch(var1, "commands.tpahere.messages.offline", "&cDieser Spieler ist aktuell nicht online!");
      this.patch(var1, "commands.tpahere.messages.self", "&cDas ergibt doch kein Sinn..");
      this.patch(var1, "commands.tpahere.messages.target-not-citybuild", "&cDer Spieler befindet sich aktuell nicht auf dem CityBuild!");
      this.patch(var1, "commands.tpahere.messages.cooldown", "&cDu hast bereits eine offene Teleportanfrage!");
      this.patch(var1, "commands.tpahere.messages.target-busy", "&cDieser Spieler hat bereits eine offene Teleportanfrage!");
      this.patch(var1, "commands.tpahere.messages.sent", "%prefix% &eDu hast %target% &eeine Teleportanfrage gesendet.");
      this.patch(
         var1, "commands.tpahere.messages.received.line-1", "%prefix% &eDer Spieler %player% &8<%world%&8> &emöchte, dass du dich zu ihm teleportierst."
      );
      this.patch(var1, "commands.tpahere.messages.received.line-2", "   &8» &8<&aANNEHMEN&8> &8<&cABLEHNEN&8>");
      this.patch(var1, "commands.tpahere.messages.accepted-sender", "%prefix% %target% &ehat deine Teleportanfrage &eangenommen&e.");
      this.patch(var1, "commands.tpahere.messages.accepted-target", "%prefix% &eDu hast die Teleportanfrage von %player% &eangenommen&e.");
      this.patch(var1, "commands.tpahere.messages.denied-sender", "%prefix% %target% &ehat deine Teleportanfrage &cabgelehnt&e.");
      this.patch(var1, "commands.tpahere.messages.denied-target", "%prefix% &eDu hast die Teleportanfrage von %player% &cabgelehnt&e.");
      this.patch(var1, "commands.tpahere.messages.no-request", "&cDu hast aktuell keine offene Teleportanfrage!");
      this.patch(var1, "commands.tpahere.messages.expired", "%prefix% &cDie Teleportanfrage ist abgelaufen.");
      this.patch(var1, "commands.tpahere.messages.cancelled", "%prefix% &cDie Teleportanfrage wurde abgebrochen.");
      this.patch(var1, "commands.tpahere.buttons.prefix", "   &8» ");
      this.patch(var1, "commands.tpahere.buttons.gap", " ");
      this.patch(var1, "commands.tpahere.buttons.accept", "&8<&aANNEHMEN&8>");
      this.patch(var1, "commands.tpahere.buttons.deny", "&8<&cABLEHNEN&8>");
      this.patch(var1, "commands.tpahere.buttons.hover-accept", "&b&oKlicke hier, um die Teleportanfrage anzunehmen.");
      this.patch(var1, "commands.tpahere.buttons.hover-deny", "&b&oKlicke hier, um die Teleportanfrage abzulehnen.");
      this.patch(var1, "commands.tpahere.buttons.accept-command", "/tpaccept");
      this.patch(var1, "commands.tpahere.buttons.deny-command", "/tpdeny");

      try {
         Reflect168.call(this.plugin, "saveConfig");
      } catch (Throwable var3) {
      }
   }

   private void patch(Object var1, String var2, Object var3) throws Exception {
      Reflect168.call(var1, "set", var2, var3);
   }

   private String cfg(String var1, String var2) {
      return Reflect168.cfg(this.plugin, var1, var2);
   }

   private String rankName(Object var1) {
      try {
         String var2 = AuctionRank168.color(var1);
         String var3 = Reflect168.name(var1);
         if (var2 != null && !var2.isBlank()) {
            return var2 + var3;
         }

         Object var4 = Reflect168.call(this.plugin, "rankColoredName", var1);
         return var4 != null && !String.valueOf(var4).isBlank() ? String.valueOf(var4) : "&f" + var3;
      } catch (Throwable var5) {
         return "&f" + Reflect168.name(var1);
      }
   }

   private String worldDisplay(Object var1) {
      try {
         Object var2 = Reflect168.call(var1, "getWorld");
         String var3 = String.valueOf(Reflect168.call(var2, "getName"));
         if (var3.equalsIgnoreCase("Lobby") || var3.equalsIgnoreCase("Ikea")) {
            return "&9Spawn";
         } else if (var3.equalsIgnoreCase("CBBIG")) {
            return "&ePlot Aqua Groß";
         } else if (var3.equalsIgnoreCase("CBSMALL")) {
            return "&2Plot Aqua Klein";
         } else if (var3.equalsIgnoreCase("Farmwelt")) {
            return "&eFarmwelt";
         } else if (var3.equalsIgnoreCase("Farmwelt_nether")) {
            return "&cNether";
         } else {
            return var3.equalsIgnoreCase("Farmwelt_the_end") ? "&5Ende" : "&e" + var3;
         }
      } catch (Throwable var4) {
         return "&eUnbekannt";
      }
   }

   private boolean isBlockedWorld(Object var1) {
      try {
         Object var2 = Reflect168.call(var1, "getWorld");
         String var3 = String.valueOf(Reflect168.call(var2, "getName"));
         return var3.equalsIgnoreCase("afk") || var3.equalsIgnoreCase("AFK");
      } catch (Throwable var4) {
         return false;
      }
   }

   private boolean hasPermission(Object var1, String var2) {
      if (var2 != null && !var2.isBlank()) {
         try {
            return Reflect168.bool(Reflect168.call(var1, "hasPermission", var2));
         } catch (Throwable var4) {
            return true;
         }
      } else {
         return true;
      }
   }

   private boolean isPlayer(Object var1) {
      if (var1 == null) {
         return false;
      }

      try {
         Class var2 = Class.forName("org.bukkit.entity.Player", true, this.plugin.getClass().getClassLoader());
         return var2.isInstance(var1);
      } catch (Throwable var3) {
         return var1.getClass().getName().endsWith("Player");
      }
   }

   private boolean isOnline(Object var1) {
      try {
         return Reflect168.bool(Reflect168.call(var1, "isOnline"));
      } catch (Throwable var3) {
         return false;
      }
   }

   private Object playerByName(String var1) {
      try {
         Class var2 = Class.forName("org.bukkit.Bukkit", true, this.plugin.getClass().getClassLoader());
         Object var3 = Reflect168.callStatic(var2, "getPlayerExact", var1);
         if (var3 == null) {
            var3 = Reflect168.callStatic(var2, "getPlayer", var1);
         }

         return var3;
      } catch (Throwable var4) {
         return null;
      }
   }

   private Object playerByUuid(UUID var1) {
      try {
         Class var2 = Class.forName("org.bukkit.Bukkit", true, this.plugin.getClass().getClassLoader());
         return Reflect168.callStatic(var2, "getPlayer", var1);
      } catch (Throwable var3) {
         return null;
      }
   }

   @FunctionalInterface
   interface Handler {
      boolean run(Object var1, String[] var2) throws Exception;
   }

   static final class Req {
      final UUID requester;
      final UUID target;
      final boolean here;
      final long created;

      Req(UUID var1, UUID var2, boolean var3, long var4) {
         this.requester = var1;
         this.target = var2;
         this.here = var3;
         this.created = var4;
      }

      boolean expired() {
         return System.currentTimeMillis() - this.created >= 60000L;
      }
   }
}
