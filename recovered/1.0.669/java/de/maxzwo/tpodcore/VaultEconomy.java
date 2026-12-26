package de.maxzwo.tpodcore;

import java.util.Collections;
import java.util.List;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import net.milkbowl.vault.economy.EconomyResponse.ResponseType;
import org.bukkit.OfflinePlayer;

public final class VaultEconomy implements Economy {
   private final TPoDCore plugin;

   public VaultEconomy(TPoDCore var1) {
      this.plugin = var1;
   }

   private double bal(OfflinePlayer var1) {
      return this.plugin.economy().balance(var1.getUniqueId(), var1.getName(), "muenzen");
   }

   private EconomyResponse ok(double var1, double var3, ResponseType var5, String var6) {
      return new EconomyResponse(var1, var3, var5, var6);
   }

   public boolean isEnabled() {
      return this.plugin.isEnabled();
   }

   public String getName() {
      return "TPoD-Core";
   }

   public boolean hasBankSupport() {
      return false;
   }

   public int fractionalDigits() {
      return 2;
   }

   public String format(double var1) {
      return this.plugin.economy().formatNumber(var1) + " ⛂";
   }

   public String currencyNamePlural() {
      return "Münzen";
   }

   public String currencyNameSingular() {
      return "Münze";
   }

   public boolean hasAccount(String var1) {
      return true;
   }

   public boolean hasAccount(OfflinePlayer var1) {
      return true;
   }

   public boolean hasAccount(String var1, String var2) {
      return true;
   }

   public boolean hasAccount(OfflinePlayer var1, String var2) {
      return true;
   }

   public double getBalance(String var1) {
      return this.bal(this.plugin.getServer().getOfflinePlayer(var1));
   }

   public double getBalance(OfflinePlayer var1) {
      return this.bal(var1);
   }

   public double getBalance(String var1, String var2) {
      return this.getBalance(var1);
   }

   public double getBalance(OfflinePlayer var1, String var2) {
      return this.getBalance(var1);
   }

   public boolean has(String var1, double var2) {
      return this.getBalance(var1) >= var2;
   }

   public boolean has(OfflinePlayer var1, double var2) {
      return this.getBalance(var1) >= var2;
   }

   public boolean has(String var1, String var2, double var3) {
      return this.has(var1, var3);
   }

   public boolean has(OfflinePlayer var1, String var2, double var3) {
      return this.has(var1, var3);
   }

   public EconomyResponse withdrawPlayer(String var1, double var2) {
      return this.withdrawPlayer(this.plugin.getServer().getOfflinePlayer(var1), var2);
   }

   public EconomyResponse withdrawPlayer(OfflinePlayer var1, double var2) {
      if (var2 < 0.0) {
         return this.ok(0.0, this.bal(var1), ResponseType.FAILURE, "Negativer Betrag");
      }

      boolean var4 = this.plugin.economy().withdraw(var1.getUniqueId(), var1.getName(), "muenzen", var2);
      return this.ok(var4 ? var2 : 0.0, this.bal(var1), var4 ? ResponseType.SUCCESS : ResponseType.FAILURE, var4 ? "" : "Nicht genug Münzen");
   }

   public EconomyResponse withdrawPlayer(String var1, String var2, double var3) {
      return this.withdrawPlayer(var1, var3);
   }

   public EconomyResponse withdrawPlayer(OfflinePlayer var1, String var2, double var3) {
      return this.withdrawPlayer(var1, var3);
   }

   public EconomyResponse depositPlayer(String var1, double var2) {
      return this.depositPlayer(this.plugin.getServer().getOfflinePlayer(var1), var2);
   }

   public EconomyResponse depositPlayer(OfflinePlayer var1, double var2) {
      this.plugin.economy().deposit(var1.getUniqueId(), var1.getName(), "muenzen", var2);
      return this.ok(var2, this.bal(var1), ResponseType.SUCCESS, "");
   }

   public EconomyResponse depositPlayer(String var1, String var2, double var3) {
      return this.depositPlayer(var1, var3);
   }

   public EconomyResponse depositPlayer(OfflinePlayer var1, String var2, double var3) {
      return this.depositPlayer(var1, var3);
   }

   public EconomyResponse createBank(String var1, String var2) {
      return this.ns();
   }

   public EconomyResponse createBank(String var1, OfflinePlayer var2) {
      return this.ns();
   }

   public EconomyResponse deleteBank(String var1) {
      return this.ns();
   }

   public EconomyResponse bankBalance(String var1) {
      return this.ns();
   }

   public EconomyResponse bankHas(String var1, double var2) {
      return this.ns();
   }

   public EconomyResponse bankWithdraw(String var1, double var2) {
      return this.ns();
   }

   public EconomyResponse bankDeposit(String var1, double var2) {
      return this.ns();
   }

   public EconomyResponse isBankOwner(String var1, String var2) {
      return this.ns();
   }

   public EconomyResponse isBankOwner(String var1, OfflinePlayer var2) {
      return this.ns();
   }

   public EconomyResponse isBankMember(String var1, String var2) {
      return this.ns();
   }

   public EconomyResponse isBankMember(String var1, OfflinePlayer var2) {
      return this.ns();
   }

   public List<String> getBanks() {
      return Collections.emptyList();
   }

   public boolean createPlayerAccount(String var1) {
      return true;
   }

   public boolean createPlayerAccount(OfflinePlayer var1) {
      return true;
   }

   public boolean createPlayerAccount(String var1, String var2) {
      return true;
   }

   public boolean createPlayerAccount(OfflinePlayer var1, String var2) {
      return true;
   }

   private EconomyResponse ns() {
      return this.ok(0.0, 0.0, ResponseType.NOT_IMPLEMENTED, "Banken werden nicht unterstützt");
   }
}
