package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class ReloadSystem168 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();

   private ReloadSystem168() {
   }

   public static void start(Object var0) throws Exception {
      plugin = var0;
      bind();
   }

   private static void bind() throws Exception {
      Object var0 = Reflect168.call(plugin, "getCommand", "tpodcore");
      if (var0 != null) {
         ClassLoader var1 = plugin.getClass().getClassLoader();
         Class var2 = Class.forName("org.bukkit.command.CommandExecutor", true, var1);
         Object var3 = SafeProxy329.newProxyInstance(var1, new Class[]{var2}, (var0x, var1x, var2x) -> {
            if (!var1x.getName().equals("onCommand")) {
               return false;
            } else {
               Object var3x = var2x[0];
               Object var4 = var2x[1];
               String var5 = String.valueOf(var2x[2]);
               String[] var6 = (String[])var2x[3];
               if (var6.length > 0 && var6[0].equalsIgnoreCase("reload")) {
                  reload(var3x);
                  return true;
               } else {
                  return Reflect168.call(plugin, "onCommand", var3x, var4, var5, var6);
               }
            }
         });
         KEEP.add(var3);
         Reflect168.call(var0, "setExecutor", var3);
      }
   }

   private static void reload(Object var0) {
      try {
         if (!Reflect168.bool(Reflect168.call(var0, "hasPermission", "tpodcore.reload"))) {
            Reflect168.send(var0, "&cDazu hast du keine Berechtigung.");
            return;
         }

         Reflect168.call(plugin, "reloadConfig");
         callPrivate(plugin, "reloadMessages");

         for (String var4 : new String[]{"economy", "holograms", "portals", "befehleRegeln"}) {
            try {
               Object var5 = Reflect168.field(plugin, var4);
               if (var5 != null) {
                  Reflect168.call(var5, "reload");
               }
            } catch (Throwable var8) {
            }
         }

         try {
            CoreCommandRestore167.start(plugin);
         } catch (Throwable var7) {
         }

         CoreSystems168.reload();

         try {
            bind();
         } catch (Throwable var6) {
         }

         Reflect168.send(var0, "&aTPoD-Core wurde vollständig neu geladen.");
         CoreSystems168.log("/tpodcore reload: Config + Economy + Hologramme + Portale + Befehle + TPA + Auction-Konfig neu geladen.");
      } catch (Throwable var9) {
         Reflect168.send(var0, "&cReload fehlgeschlagen: &7" + CoreSystems168.root(var9));
      }
   }

   private static Object callPrivate(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);

      for (Class var3 = var0.getClass(); var3 != null; var3 = var3.getSuperclass()) {
         for (Method var7 : var3.getDeclaredMethods()) {
            if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length) {
               var7.setAccessible(true);
               return GuiSkin490.invoke(var7, var0, var2);
            }
         }
      }

      return null;
   }
}
