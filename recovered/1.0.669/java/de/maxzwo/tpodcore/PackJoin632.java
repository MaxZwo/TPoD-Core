package de.maxzwo.tpodcore;

import io.papermc.paper.connection.PlayerConfigurationConnection;
import io.papermc.paper.event.connection.configuration.AsyncPlayerConnectionConfigureEvent;
import java.net.URI;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import net.kyori.adventure.resource.ResourcePackInfo;
import net.kyori.adventure.resource.ResourcePackInfoLike;
import net.kyori.adventure.resource.ResourcePackRequest;
import net.kyori.adventure.resource.ResourcePackStatus;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

final class PackJoin632 implements Listener {
   static JavaPlugin plugin;
   static PackJoin632 listener;
   static BukkitTask refresh;
   static volatile PackJoin632.Config config;
   static final Map<UUID, String> verified = new ConcurrentHashMap<>();
   static final Map<UUID, CompletableFuture<Boolean>> pending = new ConcurrentHashMap<>();

   static void snapshot() {
      FileConfiguration var0 = plugin.getConfig();
      config = new PackJoin632.Config(
         var0.getBoolean("resource-pack.enabled", true),
         var0.getString("resource-pack.url", ""),
         var0.getString("resource-pack.sha1", "").trim().toLowerCase(Locale.ROOT),
         ResourcePack490.prompt(),
         Math.max(15, Math.min(300, var0.getInt("resource-pack.join-timeout-seconds", 120)))
      );
   }

   static boolean success(ResourcePackStatus var0) {
      return var0 == ResourcePackStatus.SUCCESSFULLY_LOADED;
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void configure(AsyncPlayerConnectionConfigureEvent var1) {
      PlayerConfigurationConnection var2 = var1.getConnection();
      PackJoin632.Config var3 = config;
      if (var3 != null && var3.enabled()) {
         UUID var4 = var2.getProfile().getId();
         if (var4 == null) {
            var2.disconnect(Pets608.text("&cDein Spielerprofil konnte nicht geladen werden."));
         } else if (!Bedrock652.isBedrock(var4)) {
            verified.remove(var4);
            CompletableFuture var5 = new CompletableFuture();
            pending.put(var4, var5);

            try {
               URI var6 = URI.create(var3.url());
               if (!Set.of("https", "http").contains(var6.getScheme()) || !var3.hash().matches("[0-9a-f]{40}")) {
                  throw new IllegalArgumentException("Pack-URL/SHA1 ungültig");
               }

               ResourcePackInfo var7 = ResourcePackInfo.resourcePackInfo(ResourcePack490.PACK_ID, var6, var3.hash());
               ResourcePackRequest var8 = (ResourcePackRequest)ResourcePackRequest.resourcePackRequest()
                  .packs(var7, new ResourcePackInfoLike[0])
                  .required(true)
                  .prompt(Pets608.text(var3.prompt()))
                  .callback((var1x, var2x, var3x) -> {
                     if (var1x.equals(ResourcePack490.PACK_ID) && !var2x.intermediate()) {
                        var5.complete(success(var2x));
                     }
                  })
                  .build();
               var2.getAudience().sendResourcePacks(var8);
               if (Boolean.TRUE.equals(var5.get(var3.timeout(), TimeUnit.SECONDS)) && var2.isConnected()) {
                  verified.put(var4, var3.hash());
               } else if (var2.isConnected()) {
                  var2.disconnect(Pets608.text("&cDu musst das TPoD-Ressourcenpaket erfolgreich laden, um beizutreten."));
               }
            } catch (InterruptedException var13) {
               Thread.currentThread().interrupt();
               if (var2.isConnected()) {
                  var2.disconnect(Pets608.text("&cDer Beitritt wurde unterbrochen."));
               }
            } catch (Exception var14) {
               verified.remove(var4);
               if (var2.isConnected()) {
                  var2.disconnect(Pets608.text("&cDas Ressourcenpaket konnte nicht geladen werden. Bitte versuche es erneut."));
               }

               if (plugin != null) {
                  plugin.getLogger().warning("Ressourcenpaket vor Weltbeitritt: " + var14.getClass().getSimpleName());
               }
            } finally {
               pending.remove(var4, var5);
            }
         }
      }
   }

   static boolean alreadyLoaded(Object var0) {
      if (Bedrock652.player(var0)) {
         UUID var2 = ((Player)var0).getUniqueId();
         ResourcePack490.waiting.remove(var2);
         ResourcePack490.loaded.remove(var2);
         ResourcePack490.requestedHashes.remove(var2);
         return true;
      } else if (var0 instanceof Player var1 && config != null && config.enabled() && config.hash().equals(verified.get(var1.getUniqueId()))) {
         ResourcePack490.loaded.add(var1.getUniqueId());
         ResourcePack490.requestedHashes.put(var1.getUniqueId(), config.hash());
         ResourcePack490.waiting.remove(var1.getUniqueId());
         return true;
      } else {
         return false;
      }
   }

   @EventHandler(priority = EventPriority.LOWEST)
   public void join(PlayerJoinEvent var1) {
      alreadyLoaded(var1.getPlayer());
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      verified.remove(var1.getPlayer().getUniqueId());
      CompletableFuture var2 = pending.remove(var1.getPlayer().getUniqueId());
      if (var2 != null) {
         var2.complete(false);
      }
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      var0.getConfig().addDefault("resource-pack.join-timeout-seconds", 120);
      var0.getConfig().options().copyDefaults(true);
      var0.saveConfig();
      snapshot();
      listener = new PackJoin632();
      Bukkit.getPluginManager().registerEvents(listener, var0);
      refresh = Bukkit.getScheduler().runTaskTimer(var0, PackJoin632::snapshot, 20L, 20L);
   }

   static void close() {
      if (refresh != null) {
         refresh.cancel();
      }

      refresh = null;
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      pending.values().forEach(var0 -> var0.complete(false));
      pending.clear();
      verified.clear();
      config = null;
      plugin = null;
   }

   record Config(boolean enabled, String url, String hash, String prompt, int timeout) {
   }
}
