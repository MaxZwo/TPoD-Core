package de.zwoyczyk.rtpsystem;

import de.zwoyczyk.rtpsystem.command.FarmweltCommand;
import de.zwoyczyk.rtpsystem.command.RtpSystemCommand;
import de.zwoyczyk.rtpsystem.gui.MenuListener;
import de.zwoyczyk.rtpsystem.gui.TeleportHolder;
import de.zwoyczyk.rtpsystem.gui.TeleportMenu;
import de.zwoyczyk.rtpsystem.placeholder.RtpPlaceholderExpansion;
import de.zwoyczyk.rtpsystem.service.DamageProtectionListener;
import de.zwoyczyk.rtpsystem.service.DataStore;
import de.zwoyczyk.rtpsystem.service.ExplorationService;
import de.zwoyczyk.rtpsystem.service.PortalListener;
import de.zwoyczyk.rtpsystem.service.RtpService;
import java.util.Objects;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;

public final class RtpSystemPlugin extends JavaPlugin {
   private DataStore dataStore;
   private RtpService rtpService;
   private ExplorationService explorationService;

   public void onEnable() {
      this.saveDefaultConfig();
      this.getConfig().options().copyDefaults(true);
      this.saveConfig();
      this.dataStore = new DataStore(this);
      this.explorationService = new ExplorationService(this);
      this.rtpService = new RtpService(this, this.dataStore);
      FarmweltCommand farmweltCommand = new FarmweltCommand(this);
      Objects.requireNonNull(this.getCommand("farmwelt")).setExecutor(farmweltCommand);
      Objects.requireNonNull(this.getCommand("freebuild")).setExecutor(farmweltCommand);
      RtpSystemCommand rtpSystemCommand = new RtpSystemCommand(this);
      Objects.requireNonNull(this.getCommand("rtpsystem")).setExecutor(rtpSystemCommand);
      Objects.requireNonNull(this.getCommand("rtpsystem")).setTabCompleter(rtpSystemCommand);
      this.getServer().getPluginManager().registerEvents(new MenuListener(this), this);
      this.getServer().getPluginManager().registerEvents(new DamageProtectionListener(this.rtpService), this);
      this.getServer().getPluginManager().registerEvents(new PortalListener(this), this);
      this.explorationService.start();
      this.rtpService.warmUpCaches();
      this.getServer().getScheduler().runTaskTimer(this, () -> {
         for (Player player : this.getServer().getOnlinePlayers()) {
            Inventory top = player.getOpenInventory().getTopInventory();
            if (top.getHolder() instanceof TeleportHolder holder) {
               TeleportMenu.refreshFreeTeleport(this, player, holder, top);
            }
         }
      }, 20L, 20L);
      if (this.getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
         new RtpPlaceholderExpansion(this).register();
         this.getLogger().info("PlaceholderAPI wurde erkannt und die RTP-Placeholder wurden registriert.");
      } else {
         this.getLogger().warning("PlaceholderAPI wurde nicht gefunden. Die RTP-Placeholder funktionieren deshalb nicht.");
      }

      this.getLogger().info("RTP-System wurde erfolgreich aktiviert!");
   }

   public void onDisable() {
      if (this.rtpService != null) {
         this.rtpService.releaseAllChunkTickets();
      }

      if (this.dataStore != null) {
         this.dataStore.save();
      }
   }

   public DataStore getDataStore() {
      return this.dataStore;
   }

   public RtpService getRtpService() {
      return this.rtpService;
   }

   public ExplorationService getExplorationService() {
      return this.explorationService;
   }
}
