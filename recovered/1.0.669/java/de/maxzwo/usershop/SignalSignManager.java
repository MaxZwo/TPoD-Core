package de.maxzwo.usershop;

import de.maxzwo.tpodcore.Pulse537;
import de.maxzwo.tpodcore.Shop536;
import de.maxzwo.tpodcore.Signals536;
import java.io.File;
import java.io.IOException;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Sign;
import org.bukkit.block.data.type.WallSign;
import org.bukkit.block.sign.Side;
import org.bukkit.block.sign.SignSide;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class SignalSignManager {
   private final UserShopPlugin plugin;
   private final NamespacedKey ownerKey;
   private final NamespacedKey cooldownKey;
   private final NamespacedKey priceKey;
   private final NamespacedKey signalKey;
   private final File file;
   private final YamlConfiguration yaml;

   public SignalSignManager(UserShopPlugin plugin) {
      this.plugin = plugin;
      this.ownerKey = new NamespacedKey(plugin, "signal_owner");
      this.cooldownKey = new NamespacedKey(plugin, "signal_cooldown");
      this.priceKey = new NamespacedKey(plugin, "signal_price");
      this.signalKey = new NamespacedKey(plugin, "signal_sign");
      this.file = new File(plugin.getDataFolder(), "signal-cooldowns.yml");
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

   public void save() {
      try {
         this.yaml.save(this.file);
      } catch (IOException e) {
         e.printStackTrace();
      }
   }

   public boolean isSignalSign(Sign sign) {
      return sign.getPersistentDataContainer().has(this.signalKey, PersistentDataType.INTEGER);
   }

   public void createSignalSign(Sign sign, UUID owner, int cooldown, double price) {
      PersistentDataContainer pdc = sign.getPersistentDataContainer();
      pdc.set(this.signalKey, PersistentDataType.INTEGER, 1);
      pdc.set(this.ownerKey, PersistentDataType.STRING, owner.toString());
      pdc.set(this.cooldownKey, PersistentDataType.INTEGER, cooldown);
      pdc.set(this.priceKey, PersistentDataType.DOUBLE, price);
      sign.update(true);
      this.refreshSign(sign);
   }

   public UUID getOwner(Sign sign) {
      String owner = (String)sign.getPersistentDataContainer().get(this.ownerKey, PersistentDataType.STRING);
      return owner == null ? null : UUID.fromString(owner);
   }

   public Integer getCooldown(Sign sign) {
      return (Integer)sign.getPersistentDataContainer().get(this.cooldownKey, PersistentDataType.INTEGER);
   }

   public Double getPrice(Sign sign) {
      return (Double)sign.getPersistentDataContainer().get(this.priceKey, PersistentDataType.DOUBLE);
   }

   public boolean isReady(Sign sign) {
      return this.getRemainingCooldown(sign) <= 0L;
   }

   public long getRemainingCooldown(Sign sign) {
      String key = this.locationKey(sign.getLocation());
      long readyAt = this.yaml.getLong("cooldowns." + key, 0L);
      long now = System.currentTimeMillis();
      if (readyAt <= now) {
         return 0L;
      }

      long diff = readyAt - now;
      return diff / 1000L + (diff % 1000L == 0L ? 0L : 1L);
   }

   public void setCooldown(Sign sign, int seconds) {
      long readyAt = System.currentTimeMillis() + seconds * 1000L;
      this.yaml.set("cooldowns." + this.locationKey(sign.getLocation()), readyAt);
      this.save();
   }

   public void refreshSign(Sign sign) {
      Double price = this.getPrice(sign);
      if (price == null) {
         Signals536.refreshed(sign);
      } else {
         boolean ready = this.isReady(sign);
         String line2 = ready
            ? this.plugin.getConfig().getString("signalsign.sign.line2-ready", "&8[&2Signal&8]")
            : this.plugin.getConfig().getString("signalsign.sign.line2-cooldown", "&8[&cSignal&8]");
         String line3;
         if (price <= 0.0) {
            line3 = this.plugin.getConfig().getString("signalsign.sign.free-line", "&a&oKostenlos");
         } else {
            line3 = this.plugin.getConfig().getString("signalsign.sign.price-line", "&e%price% ⛂").replace("%price%", this.format(price));
         }

         SignSide side = sign.getSide(Side.FRONT);
         side.line(0, this.color(""));
         side.line(1, this.color(line2));
         side.line(2, this.color(line3));
         side.line(3, this.color(""));
         sign.update(true, false);
         Signals536.refreshed(sign);
      }
   }

   public boolean trigger(Sign var1, Player var2, boolean var3) {
      return Signals536.trigger(this, var1, var2, var3);
   }

   public boolean hasValidOutput(Sign var1) {
      return Pulse537.valid(var1);
   }

   private boolean pulseRedstone(Sign var1) {
      return Pulse537.pulse(var1);
   }

   private Block getOutputBlock(Sign sign) {
      Block signBlock = sign.getBlock();
      if (signBlock.getBlockData() instanceof WallSign wallSign) {
         BlockFace var7 = wallSign.getFacing().getOppositeFace();
         Block attachedBlock = signBlock.getRelative(var7);
         Block outputBlock = attachedBlock.getRelative(var7);
         if (!attachedBlock.getType().isSolid()) {
            return null;
         } else {
            return !outputBlock.getType().isAir() ? null : outputBlock;
         }
      } else {
         return null;
      }
   }

   private String locationKey(Location location) {
      World world = location.getWorld();
      String worldName = world == null ? "world" : world.getName();
      return worldName + "_" + location.getBlockX() + "_" + location.getBlockY() + "_" + location.getBlockZ();
   }

   public String format(double var1) {
      return Shop536.number(var1);
   }

   public String colorString(String text) {
      return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
   }

   public Component color(String text) {
      return LegacyComponentSerializer.legacyAmpersand().deserialize(text == null ? "" : text);
   }

   public String ownerName(Sign sign) {
      UUID ownerUuid = this.getOwner(sign);
      return ownerUuid == null ? "&7Unbekannt" : this.plugin.getLuckPermsHelper().getDisplayName(ownerUuid);
   }
}
