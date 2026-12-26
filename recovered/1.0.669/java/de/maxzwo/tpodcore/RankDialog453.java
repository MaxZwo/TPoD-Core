package de.maxzwo.tpodcore;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class RankDialog453 {
   private static final String API = "io.papermc.paper.registry.data.dialog.";

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      return RankCommands.call(var0, var1, var2);
   }

   private static Object stat(String var0, String var1, Object... var2) throws Exception {
      return RankCommands.stat(var0, var1, var2);
   }

   private static Object text(String var0) throws Exception {
      return RankCommands.component(var0);
   }

   private static void log(Exception var0) {
      try {
         ((Logger)call(RankCommands.plugin, "getLogger")).log(Level.WARNING, "Rank dialog", var0);
      } catch (Exception var1) {
      }
   }

   public static void install(Object var0) {
      RankCommands.plugin = var0;

      try {
         Class var1 = Class.forName("org.bukkit.command.CommandExecutor");
         Object var2 = ProxyGuard497.create(var1.getClassLoader(), new Class[]{var1}, (var0x, var1x, var2x) -> {
            if (var1x.getName().equals("onCommand")) {
               Object var3x = var2x[0];
               String var4 = String.valueOf(call(var2x[1], "getName"));
               String[] var5x = (String[])var2x[3];

               try {
                  if (var4.equalsIgnoreCase("adminrank")) {
                     if (!RankCommands.allowed(var3x)) {
                        RankCommands.msg(var3x, "§cKeine Berechtigung!");
                        return true;
                     }

                     if (var5x.length == 0) {
                        RankCommands.msg(var3x, "§cBenutze: §7'/adminrang (Spieler)'");
                        return true;
                     }

                     show(var3x, var5x[0]);
                  } else {
                     RankCommands.msg(var3x, "§bDein Rang §8» " + RankCommands.rankText(RankCommands.group(var3x)));
                  }
               } catch (Exception var7) {
                  log(var7);
                  RankCommands.msg(var3x, "§cDie Rang-Funktion konnte nicht ausgeführt werden.");
               }

               return true;
            } else if (var1x.getName().equals("hashCode")) {
               return System.identityHashCode(var0x);
            } else if (var1x.getName().equals("equals")) {
               return var0x == var2x[0] ? true : false;
            } else {
               return var1x.getName().equals("toString") ? "TPoD Rank Dialog" : null;
            }
         });

         for (String var3 : List.of("rank", "adminrank")) {
            Object var5 = call(var0, "getCommand", var3);
            if (var5 != null) {
               call(var5, "setExecutor", var2);
            }
         }
      } catch (Exception var6) {
         log(var6);
      }
   }

   private static Object button(Object var0, String var1, String var2, RankDialog453.Task var3) throws Exception {
      Object var4 = null;
      if (var3 != null) {
         UUID var5 = (UUID)call(var0, "getUniqueId");
         Class var6 = Class.forName("io.papermc.paper.registry.data.dialog.action.DialogActionCallback");
         Object var7 = ProxyGuard497.create(var6.getClassLoader(), new Class[]{var6}, (var3x, var4x, var5x) -> {
            if (var4x.getName().equals("accept")) {
               Object var6x = var5x[1];
               if (Class.forName("org.bukkit.entity.Player").isInstance(var6x) && var5.equals(call(var6x, "getUniqueId"))) {
                  Runnable var7x = () -> {
                     try {
                        if (Boolean.TRUE.equals(call(var0, "isOnline"))) {
                           var3.run();
                        }
                     } catch (Exception var3xx) {
                        log(var3xx);
                        RankCommands.msg(var0, "§cDie Rang-Aktion konnte nicht ausgeführt werden.");
                     }
                  };
                  call(stat("org.bukkit.Bukkit", "getScheduler"), "runTask", RankCommands.plugin, var7x);
                  return null;
               } else {
                  return null;
               }
            } else if (var4x.getName().equals("hashCode")) {
               return System.identityHashCode(var3x);
            } else if (var4x.getName().equals("equals")) {
               return var3x == var5x[0] ? true : false;
            } else {
               return var4x.getName().equals("toString") ? "TPoD Rank Callback" : null;
            }
         });
         Object var8 = stat("net.kyori.adventure.text.event.ClickCallback$Options", "builder");
         call(var8, "uses", 1);
         call(var8, "lifetime", Duration.ofMinutes(10L));
         var4 = stat("io.papermc.paper.registry.data.dialog.action.DialogAction", "customClick", var7, call(var8, "build"));
      }

      return stat("io.papermc.paper.registry.data.dialog.ActionButton", "create", text(var1), text(var2), 150, var4);
   }

   public static void show(Object var0, String var1) throws Exception {
      if (!RankCommands.allowed(var0)) {
         RankCommands.msg(var0, "§cKeine Berechtigung!");
      } else if (!RankRestrictions451.blockShow(var0, var1)) {
         Object var2 = RankCommands.player(var1);
         if (var2 == null) {
            RankCommands.msg(var0, "§cDieser Spieler ist nicht online!");
         } else {
            String var3 = RankCommands.group(var2);
            if (RankCommands.protectedRank(var3)) {
               RankCommands.msg(var0, "§cDer §3Inhaber-Rang§c darf nicht verändert werden!");
            } else {
               UUID var4 = (UUID)call(var0, "getUniqueId");
               UUID var5 = (UUID)call(var2, "getUniqueId");
               RankCommands.sessions.put(var4, var5);
               ArrayList var6 = new ArrayList();

               for (String var7 : RankCommands.groups()) {
                  if (var7.equalsIgnoreCase(var3)) {
                     var6.add(button(var0, "§c§m" + RankCommands.display(var7), "§7Aktueller Rang", null));
                  } else {
                     var6.add(button(var0, RankCommands.rankText(var7), "§7§oDen Rang " + RankCommands.display(var7) + " setzen", () -> {
                        if (!RankCommands.allowed(var0)) {
                           RankCommands.msg(var0, "§cKeine Berechtigung!");
                        } else if (!var7.equalsIgnoreCase(RankCommands.group(var2))) {
                           RankCommands.apply(var0, new String[]{var5.toString(), var7});
                           if (!RankCommands.sessions.containsKey(var4)) {
                              call(var0, "closeDialog");
                           }
                        }
                     }));
                  }
               }

               Object var13 = button(var0, "§cSchließen", "§7Menü schließen", () -> {
                  RankCommands.sessions.remove(var4, var5);
                  call(var0, "closeDialog");
               });
               Enum var14 = Enum.valueOf((Class<Enum>)Class.forName("io.papermc.paper.registry.data.dialog.DialogBase$DialogAfterAction"), "NONE");
               Object var9 = stat(
                  "io.papermc.paper.registry.data.dialog.body.DialogBody", "plainMessage", text("§7Aktueller Rang: " + CurrentRankText.format(var3))
               );
               Object var10 = stat(
                  "io.papermc.paper.registry.data.dialog.DialogBase",
                  "create",
                  text("§7Rang von " + RankCommands.nameColor(var3) + var1 + " §7ändern"),
                  null,
                  true,
                  false,
                  var14,
                  List.of(var9),
                  List.of()
               );
               Object var11 = stat("io.papermc.paper.registry.data.dialog.type.DialogType", "multiAction", var6, var13, 3);
               Consumer var12 = var2x -> {
                  try {
                     Object var3x = call(var2x, "empty");
                     call(var3x, "base", var10);
                     call(var3x, "type", var11);
                  } catch (Exception var4x) {
                     throw new RuntimeException(var4x);
                  }
               };
               call(var0, "showDialog", stat("io.papermc.paper.dialog.Dialog", "create", var12));
            }
         }
      }
   }

   private interface Task {
      void run() throws Exception;
   }
}
