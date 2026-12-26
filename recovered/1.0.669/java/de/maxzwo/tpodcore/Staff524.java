package de.maxzwo.tpodcore;

import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class Staff524 {
   public static final String SHA = "5b240472b008f837e519e0a9865be18f635757e1";
   public static final String MARK = "%tpod_vanish%";
   static final Map<UUID, Boolean> restoreExternal = new HashMap<>();
   static Object api;
   static boolean registered;

   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   public static boolean pack(Object var0) {
      return Pack550.currentPack(var0);
   }

   public static boolean currentPack(Object var0) {
      return Pack550.currentPack(var0);
   }

   public static String label(Object var0) {
      return pack(var0) ? "&f\ue326" : "&8&lVANISH";
   }

   public static boolean on(Object var0, String var1) {
      return Settings503.on(var0, var1) && (!var1.equals("glow") || !Staff523.active(var0));
   }

   public static void glow(Object var0, boolean var1) throws Exception {
      UUID var2 = Staff523.id(var0);
      if (var1) {
         restoreExternal.put(var2, Boolean.TRUE.equals(c(var0, "isGlowing")) && !Settings503.on(var0, "glow"));
         PlayerEffects503.power(var0, "glow", false);
         c(var0, "setGlowing", false);
      } else {
         PlayerEffects503.power(var0, "glow", false);
         if (Boolean.TRUE.equals(restoreExternal.remove(var2))) {
            c(var0, "setGlowing", true);
         }
      }
   }

   public static String suffix(Object var0) {
      try {
         Object var1 = Settings503.stat("org.bukkit.Bukkit", "getPlayer", c(var0, "getUniqueId"));
         return Staff523.active(var1) ? " " + label(var1).replace('&', '§') + "§r" : "";
      } catch (Exception var2) {
         return "";
      }
   }

   public static void refresh() {
      if (TabReady574.ready()) {
         try {
            Object var0 = c(Settings503.stat("org.bukkit.Bukkit", "getPluginManager"), "getPlugin", "TAB");
            if (var0 == null || !Boolean.TRUE.equals(c(var0, "isEnabled"))) {
               return;
            }

            Object var1 = Class.forName("me.neznamy.tab.api.TabAPI", true, var0.getClass().getClassLoader()).getMethod("getInstance").invoke(null);
            if (var1 == null) {
               return;
            }

            if (var1 != api) {
               api = var1;
               registered = false;
            }

            if (!registered) {
               c(c(api, "getPlaceholderManager"), "registerPlayerPlaceholder", "%tpod_vanish%", 250, Staff524::suffix);
               registered = true;
            }

            Object var2 = c(api, "getTabListFormatManager");

            for (Object var4 : Staff523.players()) {
               Object var5 = c(api, "getPlayer", Staff523.id(var4));
               if (var5 != null) {
                  try {
                     Object var6 = c(var2, "getCustomSuffix", var5);
                     String var7 = var6 == null ? "" : var6.toString();
                     if (!var7.contains("%tpod_vanish%")) {
                        if (var6 == null) {
                           try {
                              var6 = c(var2, "getOriginalRawSuffix", var5);
                           } catch (Exception var9) {
                              var6 = c(var2, "getOriginalSuffix", var5);
                           }

                           var7 = var6 == null ? "" : var6.toString();
                        }

                        c(var2, "setSuffix", var5, var7 + "%tpod_vanish%");
                     }
                  } catch (Exception var10) {
                     if (!loading(var10)) {
                        PlayerSystems479.error(var10);
                     }
                  }
               }
            }
         } catch (Exception var11) {
            if (!TabReady574.unavailable(var11)) {
               PlayerSystems479.error(var11);
            }
         }
      }
   }

   static boolean loading(Throwable var0) {
      Set var1 = Collections.newSetFromMap(new IdentityHashMap());

      for (Throwable var2 = var0; var2 != null && var1.add(var2); var2 = var2.getCause()) {
         if (var2 instanceof IllegalStateException && "This player is not loaded yet. Try again later".equals(var2.getMessage())) {
            return true;
         }
      }

      return false;
   }

   public static void quit(Object var0) {
      restoreExternal.remove(Staff523.id(var0));
   }
}
