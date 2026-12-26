package de.maxzwo.befehleregeln.util;

import de.maxzwo.tpodcore.Ui501;
import org.bukkit.inventory.ItemStack;

public final class HeadUtil {
   private HeadUtil() {
   }

   public static ItemStack createHeadFromTextureUrl(String var0) {
      return (ItemStack)Ui501.head(var0);
   }
}
