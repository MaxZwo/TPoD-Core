package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class Patch314 {
   private Patch314() {
   }

   public static void start(Object var0) {
      try {
         Object var1 = call(var0, "getConfig");
         patchAutoMessages(var1);
         set(var1, "config-version", 59);

         try {
            call(var0, "saveConfig");
         } catch (Throwable var6) {
         }
      } catch (Throwable var7) {
         log(var0, "[315] Config-Patch: " + root(var7));
      }

      try {
         AuctionSystem168.start(var0);
         log(var0, "[315] Auction167/168 wieder als aktives Auktionssystem gesetzt.");
      } catch (Throwable var5) {
         log(var0, "[315] Auction: " + root(var5));
      }

      try {
         ChatColors249.start(var0);
      } catch (Throwable var4) {
         log(var0, "[315] ChatColors: " + root(var4));
      }

      try {
         ChatSystem169.start(var0);
      } catch (Throwable var3) {
         log(var0, "[315] ChatSystem: " + root(var3));
      }

      log(var0, "[315] Rang/Chat/Auction/AutoMessage/Spawn-Fixes geladen.");
   }

   private static void patchAutoMessages(Object var0) {
      try {
         if (!(call(var0, "getStringList", "systems.automessages.messages") instanceof List var2)) {
            return;
         }

         ArrayList var3 = new ArrayList();
         boolean var4 = false;

         for (Object var6 : var2) {
            String var7 = String.valueOf(var6)
               .replace("esetztes Grundstück", "besetztes Grundstück")
               .replace("esetzte Grundstück", "besetztes Grundstück")
               .replace("besetzte Grundstück", "besetztes Grundstück")
               .replace("Belohnugen", "Belohnungen")
               .replace("Belonungen", "Belohnungen")
               .replace("midnest", "mindestens")
               .replace("mindestes", "mindestens");
            if (var7.contains("/plot check")) {
               var7 = "&a⌂ &8| &fDu möchtest ein &bbesetztes Grundstück &fübernehmen? Prüfe, ob du es beanspruchen kannst &8» &a/plot check";
               var4 = true;
            }

            var3.add(var7);
         }

         if (!var4) {
            var3.add(0, "&a⌂ &8| &fDu möchtest ein &bbesetztes Grundstück &fübernehmen? Prüfe, ob du es beanspruchen kannst &8» &a/plot check");
         }

         set(var0, "systems.automessages.messages", var3);
      } catch (Throwable var8) {
      }
   }

   private static void set(Object var0, String var1, Object var2) throws Exception {
      call(var0, "set", var1, var2);
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = null;

      for (Method var7 : var0.getClass().getMethods()) {
         if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length) {
            var3 = var7;
            break;
         }
      }

      if (var3 == null) {
         for (Class var10 = var0.getClass(); var10 != null && var3 == null; var10 = var10.getSuperclass()) {
            for (Method var8 : var10.getDeclaredMethods()) {
               if (var8.getName().equals(var1) && var8.getParameterCount() == var2.length) {
                  var3 = var8;
                  break;
               }
            }
         }
      }

      if (var3 == null) {
         throw new NoSuchMethodException(var1);
      }

      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static void log(Object var0, String var1) {
      try {
         Object var2 = call(var0, "getLogger");
         call(var2, "info", var1);
      } catch (Throwable var3) {
      }
   }

   private static String root(Throwable var0) {
      while (var0.getCause() != null) {
         var0 = var0.getCause();
      }

      return var0.getClass().getSimpleName() + ": " + var0.getMessage();
   }
}
