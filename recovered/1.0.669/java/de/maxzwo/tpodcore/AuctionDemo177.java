package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.List;

public final class AuctionDemo177 {
   private static Object plugin;
   private static final List<Object> keep = new ArrayList<>();
   private static boolean doneRuntime = false;

   private AuctionDemo177() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      Object var1 = Reflect168.config(var0);
      boolean var2 = false;

      try {
         var2 = Reflect168.bool(Reflect168.call(var1, "getBoolean", "internal.tests.auction-expiry-maxzwo-potato-177"));
      } catch (Throwable var6) {
      }

      if (!var2) {
         Class var3 = Class.forName("org.bukkit.Bukkit", true, var0.getClass().getClassLoader());
         Object var4 = Reflect168.callStatic(var3, "getScheduler");
         Runnable var5 = () -> tick();
         keep.add(var5);
         Reflect168.call(var4, "runTaskTimer", var0, var5, 20L, 40L);
      }
   }

   private static void tick() {
      if (!doneRuntime) {
         try {
            Class var0 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
            Object var1 = Reflect168.callStatic(var0, "getPlayerExact", "MaxZwo");
            if (var1 == null || !Reflect168.bool(Reflect168.call(var1, "isOnline"))) {
               return;
            }

            doneRuntime = true;
            send(var1);
            Object var2 = Reflect168.config(plugin);
            Reflect168.call(var2, "set", "internal.tests.auction-expiry-maxzwo-potato-177", true);
            Reflect168.call(plugin, "saveConfig");
            CoreSystems168.log("[177] Einmalige Auktions-Testnachricht an MaxZwo gesendet.");
         } catch (Throwable var3) {
            CoreSystems168.log("[177] Auktions-Testnachricht Fehler: " + CoreSystems168.root(var3));
         }
      }
   }

   private static void send(Object var0) throws Exception {
      Reflect168.send(var0, "&a&lEine deiner Auktionen ist ausgelaufen!");
      Reflect168.send(var0, "&8• &7Betroffene Auktion: &f64x Kartoffel");

      try {
         ClassLoader var1 = plugin.getClass().getClassLoader();
         Class var2 = Class.forName("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer", true, var1);
         Object var3 = Reflect168.callStatic(var2, "legacySection");
         Class var4 = Class.forName("net.kyori.adventure.text.event.ClickEvent", true, var1);
         Class var5 = Class.forName("net.kyori.adventure.text.event.HoverEvent", true, var1);
         Object var6 = Reflect168.call(var3, "deserialize", Reflect168.color("&bⓘ &7&oDas Item kannst du hier zurück holen &8» "));
         Object var7 = Reflect168.call(var3, "deserialize", Reflect168.color("&b&lHIER*"));
         Object var8 = Reflect168.callStatic(var4, "runCommand", "/auctionexpired");
         Object var9 = Reflect168.call(var3, "deserialize", Reflect168.color("&bKlicke hier, um deine Liste deiner verfallenen Auktionen aufzurufen."));
         Object var10 = Reflect168.callStatic(var5, "showText", var9);
         var7 = Reflect168.call(var7, "clickEvent", var8);
         var7 = Reflect168.call(var7, "hoverEvent", var10);
         Object var11 = Reflect168.call(var6, "append", var7);
         Reflect168.call(var0, "sendMessage", var11);
      } catch (Throwable var12) {
         Reflect168.send(var0, "&bⓘ &7&oDas Item kannst du hier zurück holen &8» &b&lHIER*");
      }
   }
}
