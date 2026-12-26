package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;

public class TPoDCore332 extends TPoDCore289 {
   private SelectionVisualizer332 selectionVisualizer;

   @Override
   public void onEnable() {
      super.onEnable();

      try {
         Object var1 = GuiSkin490.invoke(this.getClass().getMethod("getConfig"), this, new Object[0]);
         Method var2 = var1.getClass().getMethod("set", String.class, Object.class);
         GuiSkin490.invoke(var2, var1, new Object[]{"signsystem.gui.success-subtitle", "&e&oItem erfolgreich signiert!"});
         GuiSkin490.invoke(var2, var1, new Object[]{"signsystem.gui.success-sound", "minecraft:ui.cartography_table.take_result"});
         GuiSkin490.invoke(var2, var1, new Object[]{"signsystem.flower-success.subtitle", "&e&oBlume erfolgreich erstellt!"});
         GuiSkin490.invoke(var2, var1, new Object[]{"signsystem.flower-success.sound", "minecraft:ui.cartography_table.take_result"});
         GuiSkin490.invoke(this.getClass().getMethod("saveConfig"), this, new Object[0]);
      } catch (Throwable var4) {
         this.getLogger().warning("[332] 1.0.331 Sign-Patch konnte nicht angewendet werden: " + var4.getClass().getSimpleName() + ": " + var4.getMessage());
      }

      try {
         PluginCommand var5 = this.getCommand("skull");
         if (var5 != null) {
            var5.setExecutor(new SkullCommand310(this));
         }

         this.getLogger().info("[310] /skull, /kopf und /head aktiviert.");
      } catch (Throwable var3) {
         this.getLogger().warning("[332] Skull-Patch konnte nicht geladen werden: " + var3.getClass().getSimpleName() + ": " + var3.getMessage());
      }

      Patch314.start(this);
      RuntimeAdjust316.start(this);
      RuntimeAdjust317.start(this);
      this.selectionVisualizer = new SelectionVisualizer332(this);
      this.selectionVisualizer.start();
      this.getLogger().info("[332] FAWE/WorldEdit Auswahl-Markierung aktiviert.");
   }

   @Override
   public void onDisable() {
      if (this.selectionVisualizer != null) {
         this.selectionVisualizer.stop();
         this.selectionVisualizer = null;
      }

      super.onDisable();
   }

   @Override
   public String rankColoredName(Player var1) {
      return TagPrefix320.format(var1);
   }
}
