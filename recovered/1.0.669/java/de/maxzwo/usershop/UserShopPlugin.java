package de.maxzwo.usershop;

import de.maxzwo.tpodcore.UserShop535;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public final class UserShopPlugin extends JavaPlugin {
   private static UserShopPlugin instance;
   private Economy economy;
   private ShopManager shopManager;
   private OfflineEarningsManager offlineEarningsManager;
   private ShopUpdateTask shopUpdateTask;
   private SignalSignManager signalSignManager;
   private SignalSignListener signalSignListener;
   private LuckPermsHelper luckPermsHelper;

   public void onEnable() {
      instance = this;
      this.saveDefaultConfig();
      if (!this.setupEconomy()) {
         this.getLogger().severe("Vault oder Economy-Plugin fehlt!");
         this.getServer().getPluginManager().disablePlugin(this);
      } else {
         this.shopManager = new ShopManager(this);
         this.offlineEarningsManager = new OfflineEarningsManager(this);
         this.signalSignManager = new SignalSignManager(this);
         this.luckPermsHelper = new LuckPermsHelper();
         this.getServer().getPluginManager().registerEvents(new ShopListener(this, this.shopManager, this.offlineEarningsManager), this);
         this.getServer().getPluginManager().registerEvents(this.offlineEarningsManager, this);
         this.signalSignListener = new SignalSignListener(this, this.signalSignManager, this.luckPermsHelper);
         this.getServer().getPluginManager().registerEvents(this.signalSignListener, this);
         this.startUpdater();
         this.getLogger().info("UserShop wurde aktiviert!");
      }
   }

   public void onDisable() {
      if (this.offlineEarningsManager != null) {
         this.offlineEarningsManager.save();
      }

      if (this.shopUpdateTask != null) {
         this.shopUpdateTask.cancel();
      }

      if (this.signalSignManager != null) {
         this.signalSignManager.save();
      }

      this.getLogger().info("UserShop wurde deaktiviert!");
   }

   private void startUpdater() {
      boolean enabled = this.getConfig().getBoolean("updater.enabled", true);
      long interval = this.getConfig().getLong("updater.interval-ticks", 40L);
      if (enabled) {
         this.shopUpdateTask = new ShopUpdateTask(this.shopManager, this.signalSignManager);
         this.shopUpdateTask.runTaskTimer(this, 20L, Math.max(20L, interval));
      }
   }

   private boolean setupEconomy() {
      RegisteredServiceProvider<Economy> rsp = this.getServer().getServicesManager().getRegistration(Economy.class);
      if (rsp == null) {
         return false;
      }

      this.economy = (Economy)rsp.getProvider();
      return this.economy != null;
   }

   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      if (!command.getName().equalsIgnoreCase("usershop")) {
         return false;
      }

      if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
         String var10001 = "usershop.reload";
         if (!UserShop535.reloadAllowed(sender)) {
            sender.sendMessage(ChatColor.RED + "Dafür hast du keine Rechte.");
            return true;
         }

         this.reloadConfig();
         if (this.shopUpdateTask != null) {
            this.shopUpdateTask.cancel();
         }

         this.startUpdater();
         sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&aDie UserShop Config wurde neu geladen."));
         return true;
      } else {
         sender.sendMessage(ChatColor.YELLOW + "/usershop reload");
         return true;
      }
   }

   public static UserShopPlugin getInstance() {
      return instance;
   }

   public Economy getEconomy() {
      return this.economy;
   }

   public ShopManager getShopManager() {
      return this.shopManager;
   }

   public OfflineEarningsManager getOfflineEarningsManager() {
      return this.offlineEarningsManager;
   }

   public SignalSignManager getSignalSignManager() {
      return this.signalSignManager;
   }

   public LuckPermsHelper getLuckPermsHelper() {
      return this.luckPermsHelper;
   }
}
