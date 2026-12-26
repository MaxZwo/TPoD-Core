package de.maxzwo.tpodcore;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class TPoDCore288 extends TPoDCore implements Listener {
   @Override
   public void onEnable() {
      super.onEnable();
      Patch288.apply(this);

      try {
         this.reloadMessagesForModule();
      } catch (Throwable var1) {
      }

      this.getLogger().info("[314] /spawn bleibt fest auf Lobby 0.5 64 0.5; kein Join-Zwangsteleport.");
   }

   @EventHandler
   public void onJoin288(PlayerJoinEvent var1) {
   }

   private void saveConfigReflective() {
      try {
         GuiSkin490.invoke(this.getClass().getMethod("saveConfig"), this, new Object[0]);
      } catch (Throwable var2) {
      }
   }
}
