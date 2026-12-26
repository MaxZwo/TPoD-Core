package de.zwoyczyk.rtpsystem.service;

import de.maxzwo.tpodcore.GuiSkin490;
import java.lang.reflect.Method;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;

public final class EconomyHook {
   private Object economy;
   private Method hasMethod;
   private Method withdrawMethod;

   public boolean setup() {
      try {
         if (!Bukkit.getPluginManager().isPluginEnabled("Vault")) {
            this.economy = null;
            return false;
         } else {
            Class<?> economyClass = Class.forName("net.milkbowl.vault.economy.Economy");
            RegisteredServiceProvider registration = Bukkit.getServicesManager().getRegistration(economyClass);
            if (registration == null) {
               this.economy = null;
               return false;
            } else {
               this.economy = registration.getProvider();
               this.hasMethod = economyClass.getMethod("has", OfflinePlayer.class, double.class);
               this.withdrawMethod = economyClass.getMethod("withdrawPlayer", OfflinePlayer.class, double.class);
               return true;
            }
         }
      } catch (Exception exception) {
         this.economy = null;
         return false;
      }
   }

   public boolean isAvailable() {
      return this.economy != null;
   }

   public boolean has(OfflinePlayer player, double amount) {
      if (!this.isAvailable()) {
         return false;
      }

      try {
         return (Boolean)GuiSkin490.invoke(this.hasMethod, this.economy, new Object[]{player, amount});
      } catch (Exception exception) {
         return false;
      }
   }

   public boolean withdraw(OfflinePlayer player, double amount) {
      if (!this.isAvailable()) {
         return false;
      }

      try {
         Object response = GuiSkin490.invoke(this.withdrawMethod, this.economy, new Object[]{player, amount});
         Method success = response.getClass().getMethod("transactionSuccess");
         return (Boolean)GuiSkin490.invoke(success, response, new Object[0]);
      } catch (Exception exception) {
         return false;
      }
   }
}
