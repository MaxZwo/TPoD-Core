package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class AuctionSearchDialog451 {
   private static final String API = "io.papermc.paper.registry.data.dialog.";

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      return RankCommands.call(var0, var1, var2);
   }

   private static Object stat(String var0, String var1, Object... var2) throws Exception {
      return RankCommands.stat(var0, var1, var2);
   }

   private static Object component(String var0) throws Exception {
      return RankCommands.component(var0.replace('&', '§'));
   }

   private static Object field(Object var0, String var1) throws Exception {
      Field var2 = var0.getClass().getDeclaredField(var1);
      var2.setAccessible(true);
      return var2.get(var0);
   }

   private static Object invoke(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method[] var6;
      int var5 = (var6 = var0.getClass().getDeclaredMethods()).length;

      for (int var4 = 0; var4 < var5; var4++) {
         Method var3 = var6[var4];
         if (var3.getName().equals(var1) && var3.getParameterCount() == var2.length) {
            var3.setAccessible(true);

            try {
               return GuiSkin490.invoke(var3, var0, var2);
            } catch (IllegalArgumentException var7) {
            }
         }
      }

      throw new NoSuchMethodException(var1);
   }

   private static void fail(Object var0, Object var1, Exception var2) {
      try {
         ((Logger)call(field(var0, "plugin"), "getLogger")).log(Level.WARNING, "Auction search dialog", var2);
      } catch (Exception var3) {
      }

      RankCommands.msg(var1, "§cDie Auktionssuche konnte nicht geöffnet werden.");
   }

   private static void schedule(Object var0, Object var1, AuctionSearchDialog451.Task var2, Object var3) throws Exception {
      Runnable var4 = () -> {
         try {
            if (Boolean.TRUE.equals(call(var1, "isOnline"))) {
               var2.accept(var3);
            }
         } catch (Exception var5) {
            fail(var0, var1, var5);
         }
      };
      call(stat("org.bukkit.Bukkit", "getScheduler"), "runTask", field(var0, "plugin"), var4);
   }

   public static String normalize(String var0) {
      return var0 == null
         ? ""
         : var0.replaceAll("(?i)[&§]x(?:[&§][0-9a-f]){6}", "").replaceAll("(?i)&#[0-9a-f]{6}|#[0-9a-f]{6}", "").replaceAll("(?i)[&§][0-9a-fk-orx]", "").trim();
   }

   public static void open(Object var0, Object var1) {
      try {
         UUID var2 = (UUID)call(var1, "getUniqueId");
         ((Set)field(var0, "searching")).remove(var2);
         ((Map)field(var0, "menu")).remove(var2);
         ((Set)field(var0, "suppressClose")).add(var2);
         call(var1, "closeInventory");
         schedule(var0, var1, var2x -> show(var0, var1, "", null), null);
      } catch (Exception var3) {
         fail(var0, var1, var3);
      }
   }

   private static Object button(Object var0, Object var1, String var2, AuctionSearchDialog451.Task var3) throws Exception {
      UUID var4 = (UUID)call(var1, "getUniqueId");
      Class var5 = Class.forName("io.papermc.paper.registry.data.dialog.action.DialogActionCallback");
      Object var6 = ProxyGuard497.create(var5.getClassLoader(), new Class[]{var5}, (var4x, var5x, var6x) -> {
         if (var5x.getName().equals("accept")) {
            Object var7x = var6x[1];
            if (Class.forName("org.bukkit.entity.Player").isInstance(var7x) && var4.equals(call(var7x, "getUniqueId"))) {
               schedule(var0, var1, var3, var6x[0]);
            }

            return null;
         } else if (var5x.getName().equals("hashCode")) {
            return System.identityHashCode(var4x);
         } else if (var5x.getName().equals("equals")) {
            return var4x == var6x[0] ? true : false;
         } else {
            return var5x.getName().equals("toString") ? "TPoD auction search callback" : null;
         }
      });
      Object var7 = stat("net.kyori.adventure.text.event.ClickCallback$Options", "builder");
      call(var7, "uses", 1);
      call(var7, "lifetime", Duration.ofMinutes(10L));
      Object var8 = stat("io.papermc.paper.registry.data.dialog.action.DialogAction", "customClick", var6, call(var7, "build"));
      return stat("io.papermc.paper.registry.data.dialog.ActionButton", "create", component(var2), null, 220, var8);
   }

   private static void show(Object var0, Object var1, String var2, String var3) throws Exception {
      ArrayList var4 = new ArrayList();
      var4.add(
         stat("io.papermc.paper.registry.data.dialog.body.DialogBody", "plainMessage", component("&bℹ &7&oFarbcodes werden bei der Suche ignoriert."), 400)
      );
      if (var3 != null) {
         var4.add(stat("io.papermc.paper.registry.data.dialog.body.DialogBody", "plainMessage", component(var3), 400));
      }

      Object var5 = stat(
         "io.papermc.paper.registry.data.dialog.input.DialogInput", "text", "itemname", 220, component("&f&oItemname..."), true, var2, 128, null
      );
      Object var6 = button(var0, var1, "&eItem suchen", var2x -> {
         String var3x = (String)call(var2x, "getText", "itemname");
         String var4x = normalize(var3x);
         if (var3x != null && var3x.length() <= 128 && var4x.codePointCount(0, var4x.length()) >= 3 && !var4x.contains("\n") && !var4x.contains("\r")) {
            invoke(var0, "openAll", var1, "unsorted", 1, var4x);
         } else {
            show(var0, var1, var3x == null ? "" : var3x.substring(0, Math.min(128, var3x.length())), "&cBitte gib mindestens 3 Zeichen ein.");
         }
      });
      Object var7 = button(var0, var1, "&7Abbrechen", var2x -> invoke(var0, "openAll", var1, "unsorted", 1, null));
      Enum var8 = Enum.valueOf((Class<Enum>)Class.forName("io.papermc.paper.registry.data.dialog.DialogBase$DialogAfterAction"), "CLOSE");
      Object var9 = stat(
         "io.papermc.paper.registry.data.dialog.DialogBase", "create", component("&6Gebe einen Itemnamen ein"), null, true, false, var8, var4, List.of(var5)
      );
      Object var10 = stat("io.papermc.paper.registry.data.dialog.type.DialogType", "multiAction", List.of(var6), var7, 1);
      Consumer var11 = var2x -> {
         try {
            Object var3x = call(var2x, "empty");
            call(var3x, "base", var9);
            call(var3x, "type", var10);
         } catch (Exception var4x) {
            throw new RuntimeException(var4x);
         }
      };
      call(var1, "showDialog", stat("io.papermc.paper.dialog.Dialog", "create", var11));
   }

   private interface Task {
      void accept(Object var1) throws Exception;
   }
}
