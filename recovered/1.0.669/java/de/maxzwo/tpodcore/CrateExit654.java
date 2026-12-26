package de.maxzwo.tpodcore;

import java.util.Map.Entry;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class CrateExit654 implements Listener {
   static CrateExit654 listener;
   static final ThreadLocal<Boolean> worldExit = ThreadLocal.withInitial(() -> false);

   public static boolean active() {
      return worldExit.get();
   }

   public static Component summary(CrateEngine556.Reward var0) throws Exception {
      Component var1 = Crates555.text("&cDu hast deine Crate-Öffnung abgebrochen. Dein Gewinn &c(")
         .append(CratePresentation568.name(var0).hoverEvent(var0.display.asHoverEvent()));

      for (int var2 = 1; var2 < var0.items.size(); var2++) {
         ItemStack var3 = var0.items.get(var2);
         Component var4 = var3.getItemMeta().displayName();
         if (var4 == null) {
            var4 = Crates555.text("&f" + GermanItems563.name(var3));
         }

         var1 = var1.append(Crates555.text("&c, ")).append(var4.hoverEvent(var3.asHoverEvent()));
         if (var3.getAmount() > 1) {
            var1 = var1.append(Crates555.text(" &7[" + var3.getAmount() + "x]"));
         }
      }

      if (!var0.items.isEmpty() && var0.coins > 0.0) {
         var1 = var1.append(Crates555.text("&c, &e" + CratePreview567.money(var0.coins) + " ⛂"));
      }

      if (!var0.items.isEmpty()) {
         for (Entry var6 : var0.keys.entrySet()) {
            var1 = var1.append(Crates555.text("&c, "))
               .append(CratePreview567.crateTitle((String)var6.getKey()))
               .append(Crates555.text(" &7[" + var6.getValue() + "x]"));
         }
      }

      return var1.append(Crates555.text("&c) wurde dir dennoch gutgeschrieben!"));
   }

   static void changed(Player var0) {
      Crates555.Animation var1 = Crates555.animations.get(var0.getUniqueId());
      if (var1 != null) {
         boolean var2 = active();
         worldExit.set(true);

         try {
            var1.finish(true);
         } finally {
            if (var2) {
               worldExit.set(true);
            } else {
               worldExit.remove();
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void changed(PlayerChangedWorldEvent var1) {
      changed(var1.getPlayer());
   }

   static void install(JavaPlugin var0) {
      listener = new CrateExit654();
      var0.getServer().getPluginManager().registerEvents(listener, var0);
   }

   static void close() {
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      worldExit.remove();
   }
}
