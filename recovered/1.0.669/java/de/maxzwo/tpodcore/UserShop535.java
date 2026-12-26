package de.maxzwo.tpodcore;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import org.bukkit.entity.Player;

public final class UserShop535 {
   static Object owner;
   static Object module;
   static boolean owned;

   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   public static boolean reloadAllowed(Object var0) {
      return !(var0 instanceof Player) || PlayerSystems479.rank(var0) >= 13;
   }

   public static void install(Object var0) {
      owner = var0;

      try {
         Object var1 = Settings503.stat("org.bukkit.Bukkit", "getScheduler");
         c(var1, "runTask", var0, (Runnable)() -> {
            try {
               start();
            } catch (Exception var1x) {
               PlayerSystems479.error(var1x);
            }
         });
      } catch (Exception var2) {
         PlayerSystems479.error(var2);
      }
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static void start() throws Exception {
      Object var0 = Settings503.stat("org.bukkit.Bukkit", "getPluginManager");
      module = c(var0, "getPlugin", "UserShop");
      if (module != null) {
         throw new IOException("Bitte die separate UserShop-JAR aus dem plugins-Ordner entfernen; UserShop wird von TPoD-Core gestartet.");
      }

      if (module == null) {
         File var1 = new File((File)c(owner, "getDataFolder"), "modules");
         Files.createDirectories(var1.toPath());
         File var2 = new File(var1, "usershop-integrated.jar");
         Throwable var3 = null;
         Object var4 = null;

         try {
            InputStream var5 = (InputStream)c(owner, "getResource", "modules/usershop-integrated.jar");

            try {
               if (var5 == null) {
                  throw new IOException("Usershop-Modul fehlt");
               }

               Path var6 = var1.toPath().resolve("usershop.tmp");
               Files.copy(var5, var6, StandardCopyOption.REPLACE_EXISTING);
               Files.move(var6, var2.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } finally {
               if (var5 != null) {
                  var5.close();
               }
            }
         } catch (Throwable var12) {
            if (var3 == null) {
               var3 = var12;
            } else if (var3 != var12) {
               var3.addSuppressed(var12);
            }

            throw var3;
         }

         module = c(var0, "loadPlugin", var2);
         if (module == null) {
            throw new IOException("Usershop-Modul konnte nicht geladen werden");
         }

         ModuleFolder538.bind(owner, module);
         owned = true;
         c(var0, "enablePlugin", module);
      }

      if (!Boolean.TRUE.equals(c(module, "isEnabled"))) {
         throw new IllegalStateException("UserShop ist nicht aktiviert; Vault-Anbindung prüfen");
      }

      ModuleFolder538.ready(owner, module);
      Systems517.command(owner, "usershop", UserShop535::command);
   }

   public static boolean command(Object var0, String[] var1) {
      try {
         if (var1.length == 1 && var1[0].equalsIgnoreCase("reload") && !reloadAllowed(var0)) {
            Format532.msg(var0, "&cDazu hast du keine Berechtigung!");
            return true;
         }

         if (module == null) {
            Format532.msg(var0, "&cDas UserShop-System ist momentan nicht verfügbar.");
            return true;
         }

         c(module, "onCommand", var0, c(owner, "getCommand", "usershop"), "usershop", var1);
      } catch (Exception var3) {
         PlayerSystems479.error(var3);
      }

      return true;
   }

   public static void shutdown() {
      try {
         if (owned && module != null && Boolean.TRUE.equals(c(module, "isEnabled"))) {
            c(Settings503.stat("org.bukkit.Bukkit", "getPluginManager"), "disablePlugin", module);
         }
      } catch (Exception var4) {
         PlayerSystems479.error(var4);
      } finally {
         module = null;
         owned = false;
      }
   }
}
