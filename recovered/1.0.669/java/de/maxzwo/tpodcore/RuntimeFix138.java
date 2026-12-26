package de.maxzwo.tpodcore;

import java.lang.reflect.Method;

public final class RuntimeFix138 {
   private RuntimeFix138() {
   }

   public static void start(Object var0) {
      invoke(var0, "de.maxzwo.tpodcore.AuctionRank168", "setPlugin", var0);
      String[] var1 = new String[]{"de.maxzwo.tpodcore.CoreSystems168", "de.maxzwo.tpodcore.ConfigPatch173", "de.maxzwo.tpodcore.ConfigPatch174"};

      for (String var5 : var1) {
         start(var0, var5);
      }

      invoke(var0, "de.maxzwo.tpodcore.CoreSystems168", "reload");
      String[] var7 = new String[]{
         "de.maxzwo.tpodcore.ChatSmileysSystem170",
         "de.maxzwo.tpodcore.BefehleSystem171",
         "de.maxzwo.tpodcore.AfkTabSystem171",
         "de.maxzwo.tpodcore.LobbyShowcaseSystem173",
         "de.maxzwo.tpodcore.LobbyShowcaseGlass180",
         "de.maxzwo.tpodcore.GameModeCommandFix174",
         "de.maxzwo.tpodcore.PlayerCollision180",
         "de.maxzwo.tpodcore.AuctionExpiredFlow178",
         "de.maxzwo.tpodcore.AuctionExpiredFix181",
         "de.maxzwo.tpodcore.AuctionOwnCount181",
         "de.maxzwo.tpodcore.AuctionDemo180",
         "de.maxzwo.tpodcore.ConfigPatch184",
         "de.maxzwo.tpodcore.AuctionSearchChatGuard184",
         "de.maxzwo.tpodcore.LobbyAuctionShowcases184",
         "de.maxzwo.tpodcore.AuctionSearchFix185",
         "de.maxzwo.tpodcore.AuctionGlowFix185",
         "de.maxzwo.tpodcore.AuctionOwnLive189",
         "de.maxzwo.tpodcore.LobbyShowcaseItem189",
         "de.maxzwo.tpodcore.HologramLayout211",
         "de.maxzwo.tpodcore.PlotweltMenu208",
         "de.maxzwo.tpodcore.RuntimeFix228"
      };

      for (String var6 : var7) {
         start(var0, var6);
      }
   }

   private static void start(Object var0, String var1) {
      invoke(var0, var1, "start", var0);
   }

   private static void invoke(Object var0, String var1, String var2, Object... var3) {
      try {
         Class var4 = Class.forName(var1, true, var0.getClass().getClassLoader());
         Method var5 = null;

         for (Method var9 : var4.getDeclaredMethods()) {
            if (var9.getName().equals(var2) && var9.getParameterCount() == var3.length) {
               var5 = var9;
               break;
            }
         }

         if (var5 == null) {
            throw new NoSuchMethodException(var1 + "." + var2);
         }

         var5.setAccessible(true);
         GuiSkin490.invoke(var5, null, var3);
      } catch (Throwable var10) {
         log(var0, "[138] " + var1 + "." + var2 + ": " + root(var10));
      }
   }

   private static void log(Object var0, String var1) {
      try {
         Object var2 = GuiSkin490.invoke(var0.getClass().getMethod("getLogger"), var0, new Object[0]);
         GuiSkin490.invoke(var2.getClass().getMethod("info", String.class), var2, new Object[]{var1});
      } catch (Throwable var3) {
      }
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null) {
         var1 = var1.getCause();
      }

      return var1.getClass().getSimpleName() + ": " + var1.getMessage();
   }
}
