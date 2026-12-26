package de.maxzwo.tpodcore;

import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import de.maxzwo.tpodcore.maintenance.MaintenanceExtras;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerLoginEvent.Result;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class ProtocolGate implements Listener {
   public static final String RANGE = "26.3-26.4.1";
   public static final String VERSION_LABEL = "Versionen 26.3 bis 26.4.1";
   public static final String REJECTION = "§cUnser Netzwerk akzeptiert deine Minecraft Version nicht!\n\n§cFolgende Versionen werden akzeptiert:\n§8» §7§oVersion 26.3 bis 26.4.1";

   public static boolean allowed(int var0) {
      return var0 >= 777 && var0 <= 779;
   }

   public static String range(String var0) {
      return var0.replaceAll("(?<![0-9])(?:1\\.21(?:\\.\\d+)?|26\\.[0123](?:\\.\\d+)?)\\s*[-–]\\s*26\\.\\d+(?:\\.\\d+)?", "26.3-26.4.1");
   }

   public static void install(JavaPlugin var0) {
      installPaperMessage(var0);
      Bukkit.getPluginManager().registerEvents(new ProtocolGate(), var0);
      Bukkit.getScheduler()
         .runTask(
            var0,
            () -> {
               Plugin var1 = Bukkit.getPluginManager().getPlugin("ViaVersion");
               if (var1 == null) {
                  var0.getLogger().warning("ViaVersion 5.13.1 oder neuer wird für 26.4.1 benötigt.");
               } else {
                  try {
                     Class var2 = Class.forName("com.viaversion.viaversion.api.Via", true, var1.getClass().getClassLoader());
                     Object var3 = var2.getMethod("getConfig").invoke(null);
                     Class var4 = Class.forName("com.viaversion.viaversion.api.configuration.Config", true, var1.getClass().getClassLoader());
                     Path var5 = var1.getDataFolder().toPath().resolve("config.yml");
                     YamlConfiguration var6 = YamlConfiguration.loadConfiguration(var5.toFile());
                     if (!var6.getStringList("block-versions").equals(List.of("<26.3", ">26.4.1"))
                        || !"§cUnser Netzwerk akzeptiert deine Minecraft Version nicht!\n\n§cFolgende Versionen werden akzeptiert:\n§8» §7§oVersion 26.3 bis 26.4.1"
                           .equals(var6.getString("block-disconnect-msg"))
                        || !var6.getIntegerList("block-protocols").isEmpty()) {
                        Path var7 = var5.resolveSibling("config.yml.before-tpod-version-range.bak");
                        if (Files.isRegularFile(var5) && !Files.exists(var7)) {
                           Files.copy(var5, var7);
                        }

                        var4.getMethod("set", String.class, Object.class).invoke(var3, "block-versions", List.of("<26.3", ">26.4.1"));
                        var4.getMethod("set", String.class, Object.class).invoke(var3, "block-protocols", List.of());
                        var4.getMethod("set", String.class, Object.class)
                           .invoke(
                              var3,
                              "block-disconnect-msg",
                              "§cUnser Netzwerk akzeptiert deine Minecraft Version nicht!\n\n§cFolgende Versionen werden akzeptiert:\n§8» §7§oVersion 26.3 bis 26.4.1"
                           );
                        var4.getMethod("save").invoke(var3);
                        var4.getMethod("reload").invoke(var3);
                     }

                     var0.getLogger().info("Java-Versionsbereich 26.3–26.4.1 eingerichtet. ViaVersion: " + var1.getDescription().getVersion());
                  } catch (Exception | LinkageError var8) {
                     var0.getLogger().warning("ViaVersion-Bereich konnte nicht automatisch gesetzt werden: " + var8);
                  }
               }
            }
         );
   }

   static void installPaperMessage(JavaPlugin var0) {
      try {
         Class var1 = Class.forName("org.spigotmc.SpigotConfig");
         var1.getField("outdatedClientMessage")
            .set(null, "§cUnser Netzwerk akzeptiert deine Minecraft Version nicht!\n\n§cFolgende Versionen werden akzeptiert:\n§8» §7§oVersion 26.3 bis 26.4.1");
         YamlConfiguration var2 = (YamlConfiguration)var1.getField("config").get(null);
         Field var3 = var1.getDeclaredField("CONFIG_FILE");
         var3.setAccessible(true);
         Path var4 = ((File)var3.get(null)).toPath();
         String var5 = "§cUnser Netzwerk akzeptiert deine Minecraft Version nicht!\n\n§cFolgende Versionen werden akzeptiert:\n§8» §7§oVersion 26.3 bis 26.4.1"
            .replace('§', '&');
         if (!var5.equals(var2.getString("messages.outdated-client"))) {
            YamlConfiguration var6 = new YamlConfiguration();
            var6.load(var4.toFile());
            Path var7 = var4.resolveSibling(var4.getFileName() + ".before-tpod-version-message.bak");
            if (!Files.exists(var7)) {
               Files.copy(var4, var7);
            }

            var6.set("messages.outdated-client", var5);
            Path var8 = Files.createTempFile(var4.toAbsolutePath().getParent(), "tpod-spigot-", ".yml");

            try {
               var6.save(var8.toFile());

               try {
                  Files.move(var8, var4, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
               } catch (AtomicMoveNotSupportedException var14) {
                  Files.move(var8, var4, StandardCopyOption.REPLACE_EXISTING);
               }
            } finally {
               Files.deleteIfExists(var8);
            }

            var2.set("messages.outdated-client", var5);
         }

         var0.getLogger().info("TPoD: Native Paper-Versionsmeldung aktiv.");
      } catch (Exception | LinkageError var16) {
         var0.getLogger().warning("Paper-Versionsmeldung konnte nicht vollständig gesetzt werden: " + var16);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void ping(PaperServerListPingEvent var1) {
      if (!MaintenanceExtras.restoreMaintenancePing(var1) && (var1.getProtocolVersion() != -1 || !"§cWARTUNGSARBEITEN".equals(var1.getVersion()))) {
         int var2 = var1.getClient().getProtocolVersion();
         var1.setVersion("Versionen 26.3 bis 26.4.1");
         var1.setProtocolVersion(allowed(var2) ? var2 : -1);
         var1.setMotd(range(var1.getMotd()));
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void login(PlayerLoginEvent var1) {
      if (var1.getResult() == Result.ALLOWED) {
         try {
            Plugin var2 = Bukkit.getPluginManager().getPlugin("ViaVersion");
            if (var2 == null) {
               return;
            }

            ClassLoader var3 = var2.getClass().getClassLoader();
            Class var4 = Class.forName("com.viaversion.viaversion.api.Via", true, var3);
            Class var5 = Class.forName("com.viaversion.viaversion.api.ViaAPI", true, var3);
            Object var6 = var4.getMethod("getAPI").invoke(null);
            if (!Boolean.TRUE.equals(var5.getMethod("isInjected", UUID.class).invoke(var6, var1.getPlayer().getUniqueId()))) {
               return;
            }

            int var7 = (Integer)var5.getMethod("getPlayerVersion", UUID.class).invoke(var6, var1.getPlayer().getUniqueId());
            if (!allowed(var7)) {
               var1.disallow(
                  Result.KICK_OTHER,
                  "§cUnser Netzwerk akzeptiert deine Minecraft Version nicht!\n\n§cFolgende Versionen werden akzeptiert:\n§8» §7§oVersion 26.3 bis 26.4.1"
               );
            }
         } catch (Exception | LinkageError var8) {
         }
      }
   }
}
