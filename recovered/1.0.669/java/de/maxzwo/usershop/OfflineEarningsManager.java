package de.maxzwo.usershop;

import de.maxzwo.tpodcore.Shop536;
import java.io.File;
import java.io.IOException;
import java.util.UUID;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class OfflineEarningsManager implements Listener {
   private final UserShopPlugin plugin;
   private final File file;
   private final YamlConfiguration yaml;

   public OfflineEarningsManager(UserShopPlugin plugin) {
      this.plugin = plugin;
      this.file = new File(plugin.getDataFolder(), "offline-earnings.yml");
      if (!plugin.getDataFolder().exists()) {
         plugin.getDataFolder().mkdirs();
      }

      if (!this.file.exists()) {
         try {
            this.file.createNewFile();
         } catch (IOException e) {
            e.printStackTrace();
         }
      }

      this.yaml = YamlConfiguration.loadConfiguration(this.file);
   }

   public void addOfflineUserShopEarnings(UUID uuid, double amount) {
      this.add("usershop", uuid, amount);
   }

   public void addOfflineSignalSignEarnings(UUID uuid, double amount) {
      this.add("signalsign", uuid, amount);
   }

   private void add(String type, UUID uuid, double amount) {
      String amountPath = "players." + uuid + "." + type + ".amount";
      String countPath = "players." + uuid + "." + type + ".count";
      double oldAmount = this.yaml.getDouble(amountPath, 0.0);
      int oldCount = this.yaml.getInt(countPath, 0);
      this.yaml.set(amountPath, oldAmount + amount);
      this.yaml.set(countPath, oldCount + 1);
      this.save();
   }

   public double getAmount(UUID uuid, String type) {
      return this.yaml.getDouble("players." + uuid + "." + type + ".amount", 0.0);
   }

   public int getCount(UUID uuid, String type) {
      return this.yaml.getInt("players." + uuid + "." + type + ".count", 0);
   }

   public void clearType(UUID uuid, String type) {
      this.yaml.set("players." + uuid + "." + type, null);
      this.save();
   }

   public void save() {
      try {
         this.yaml.save(this.file);
      } catch (IOException e) {
         e.printStackTrace();
      }
   }

   @EventHandler
   public void onJoin(PlayerJoinEvent event) {
      Player player = event.getPlayer();
      UUID uuid = player.getUniqueId();
      this.sendBlock(player, "offline-earnings.usershop", this.getAmount(uuid, "usershop"), this.getCount(uuid, "usershop"));
      this.sendBlock(player, "offline-earnings.signalsign", this.getAmount(uuid, "signalsign"), this.getCount(uuid, "signalsign"));
   }

   private void sendBlock(Player player, String path, double amount, int count) {
      if (this.plugin.getConfig().getBoolean(path + ".enabled", true)) {
         if (!(amount <= 0.0)) {
            player.sendMessage(" ");
            player.sendMessage(this.color(this.plugin.getConfig().getString(path + ".title")));
            player.sendMessage(this.color(this.plugin.getConfig().getString(path + ".line1")));
            player.sendMessage(this.color(this.plugin.getConfig().getString(path + ".line2").replace("%count%", String.valueOf(count))));
            player.sendMessage(this.color(this.plugin.getConfig().getString(path + ".line3").replace("%amount%", this.format(amount))));
            player.sendMessage(" ");
            player.sendMessage(this.color(this.plugin.getConfig().getString(path + ".line4")));
            player.sendMessage(this.color(this.plugin.getConfig().getString(path + ".line5")));
            player.sendMessage(" ");
            player.sendMessage(" ");
            String type = path.endsWith("usershop") ? "usershop" : "signalsign";
            this.clearType(player.getUniqueId(), type);
         }
      }
   }

   private String format(double var1) {
      return Shop536.number(var1);
   }

   private String color(String text) {
      return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
   }
}
