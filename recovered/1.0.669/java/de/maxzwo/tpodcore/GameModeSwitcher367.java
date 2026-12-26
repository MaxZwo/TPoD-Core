package de.maxzwo.tpodcore;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.PacketType.Play.Client;
import com.comphenix.protocol.PacketType.Play.Server;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.EnumWrappers.NativeGameMode;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class GameModeSwitcher367 extends PacketAdapter {
   private static volatile GameModeSwitcher367 instance;
   private final Plugin plugin;
   private final ProtocolManager manager;

   private GameModeSwitcher367(Plugin var1) {
      super(var1, new PacketType[]{Server.ENTITY_STATUS, Client.CHANGE_GAME_MODE});
      this.plugin = var1;
      this.manager = ProtocolLibrary.getProtocolManager();
   }

   public static void start(Object var0) {
      if (instance == null) {
         try {
            Plugin var1 = (Plugin)var0;
            GameModeSwitcher367 var2 = new GameModeSwitcher367(var1);
            instance = var2;
            var2.manager.addPacketListener(var2);
            var1.getServer().getPluginManager().registerEvents(new PermissionGuard377(var1), var1);
            var1.getServer().getScheduler().runTaskTimer(var1, () -> {
               for (Player var3x : var1.getServer().getOnlinePlayers()) {
                  var2.update(var3x);
               }
            }, 10L, 20L);
            LogBridge380.OUT.println("[TPoD-Core] [377] F3+F4 Bridge aktiv: nur Spieler mit Gamemode-Recht erhalten Client-Freigabe.");
         } catch (Throwable var3) {
            LogBridge380.OUT.println("[TPoD-Core] [377] F3+F4 Bridge konnte nicht starten: " + var3.getClass().getSimpleName() + ": " + var3.getMessage());
         }
      }
   }

   private boolean canUseGamemode(Player var1) {
      if (var1 == null) {
         return false;
      }

      if (var1.isOp()) {
         return true;
      }

      if (!var1.hasPermission("minecraft.command.gamemode")
         && !var1.hasPermission("tpod.gamemode")
         && !var1.hasPermission("tpodcore.gamemode")
         && !var1.hasPermission("tpodcore.admin")
         && !var1.hasPermission("tpodcore.all")) {
         try {
            String var2 = RankResolver314.resolve(var1);
            return "admin".equalsIgnoreCase(var2) || "op".equalsIgnoreCase(var2);
         } catch (Throwable var3) {
            return false;
         }
      } else {
         return true;
      }
   }

   private byte desiredStatus(Player var1) {
      return (byte)(this.canUseGamemode(var1) ? 28 : 24);
   }

   private void update(Player var1) {
      try {
         PacketContainer var2 = new PacketContainer(Server.ENTITY_STATUS);
         var2.getIntegers().write(0, var1.getEntityId());
         var2.getBytes().write(0, this.desiredStatus(var1));
         this.manager.sendServerPacket(var1, var2, false);
      } catch (Throwable var3) {
      }
   }

   public void onPacketSending(PacketEvent var1) {
      if (var1.getPacketType() == Server.ENTITY_STATUS && !var1.isPlayerTemporary()) {
         try {
            Player var2 = var1.getPlayer();
            if (var2 == null) {
               return;
            }

            Integer var3 = (Integer)var1.getPacket().getIntegers().read(0);
            if (var3 == null || var3 != var2.getEntityId()) {
               return;
            }

            Byte var4 = (Byte)var1.getPacket().getBytes().read(0);
            if (var4 == null || var4 < 24 || var4 > 28) {
               return;
            }

            var1.getPacket().getBytes().write(0, this.desiredStatus(var2));
         } catch (Throwable var5) {
         }
      }
   }

   public void onPacketReceiving(PacketEvent var1) {
      if (var1.getPacketType() == Client.CHANGE_GAME_MODE && !var1.isPlayerTemporary()) {
         try {
            Player var2 = var1.getPlayer();
            if (var2 == null || !this.canUseGamemode(var2)) {
               return;
            }

            NativeGameMode var3 = (NativeGameMode)var1.getPacket().getGameModes().read(0);
            if (var3 == null) {
               return;
            }

            GameMode var4 = var3.toBukkit();
            if (var4 == null) {
               return;
            }

            var1.setCancelled(true);
            this.plugin.getServer().getScheduler().runTask(this.plugin, () -> {
               if (var2.isOnline() && this.canUseGamemode(var2)) {
                  var2.setGameMode(var4);
               }
            });
         } catch (Throwable var5) {
            LogBridge380.OUT.println("[TPoD-Core] [377] F3+F4 Auswahlfehler: " + var5.getClass().getSimpleName() + ": " + var5.getMessage());
         }
      }
   }
}
