package de.maxzwo.tpodcore;

import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

public final class EconomyService {
   private final TPoDCore plugin;
   private final File economyFile;
   private final File dataFile;
   private YamlConfiguration cfg;
   private YamlConfiguration data;
   private final Map<String, EconomyService.CurrencyDef> currencies = new LinkedHashMap<>();
   private final DecimalFormat decimalFormat;

   public EconomyService(TPoDCore var1) {
      this.plugin = var1;
      this.economyFile = new File(var1.getDataFolder(), "economy.yml");
      this.dataFile = new File(var1.getDataFolder(), "balances.yml");
      DecimalFormatSymbols var2 = DecimalFormatSymbols.getInstance(Locale.GERMANY);
      this.decimalFormat = new DecimalFormat("#,##0.##", var2);
      this.decimalFormat.setGroupingUsed(true);
      this.reload();
   }

   public synchronized void reload() {
      this.cfg = YamlConfiguration.loadConfiguration(this.economyFile);
      this.data = YamlConfiguration.loadConfiguration(this.dataFile);
      this.currencies.clear();
      ConfigurationSection var1 = this.cfg.getConfigurationSection("currencies");
      if (var1 != null) {
         for (String var3 : var1.getKeys(false)) {
            String var4 = "currencies." + var3 + ".";
            this.currencies
               .put(
                  var3.toLowerCase(Locale.ROOT),
                  new EconomyService.CurrencyDef(
                     var3.toLowerCase(Locale.ROOT),
                     this.cfg.getString(var4 + "name", var3),
                     this.cfg.getString(var4 + "symbol", ""),
                     this.cfg.getDouble(var4 + "start-balance", 0.0),
                     this.cfg.getBoolean(var4 + "decimals", false),
                     this.cfg.getBoolean(var4 + "transfer-enabled", false),
                     this.cfg.getDouble(var4 + "transfer-minimum", 0.0)
                  )
               );
         }
      }
   }

   public EconomyService.CurrencyDef currency(String var1) {
      if (var1 == null) {
         return null;
      }

      String var2 = var1.toLowerCase(Locale.ROOT).replace('_', '-');
      if (var2.equals("moebel-tokens") || var2.equals("moebeltoken") || var2.equals("moebel-token")) {
         var2 = "moebeltokens";
      }

      if (var2.equals("tptaler") || var2.equals("tp-taler")) {
         var2 = "tp-taler";
      }

      if (var2.equals("coins") || var2.equals("coin") || var2.equals("money")) {
         var2 = "muenzen";
      }

      return this.currencies.get(var2);
   }

   private String path(UUID var1, String var2) {
      return "players." + var1 + ".balances." + var2;
   }

   private String namePath(UUID var1) {
      return "players." + var1 + ".name";
   }

   private synchronized void ensure(UUID var1, String var2) {
      if (var2 != null && !var2.isBlank()) {
         this.data.set(this.namePath(var1), var2);
      }

      for (EconomyService.CurrencyDef var4 : this.currencies.values()) {
         String var5 = this.path(var1, var4.id());
         if (!this.data.contains(var5)) {
            this.data.set(var5, var4.startBalance());
         }
      }
   }

   public synchronized double balance(UUID var1, String var2, String var3) {
      EconomyService.CurrencyDef var4 = this.currency(var3);
      if (var4 == null) {
         return 0.0;
      }

      this.ensure(var1, var2);
      return this.data.getDouble(this.path(var1, var4.id()), var4.startBalance());
   }

   public synchronized void set(UUID var1, String var2, String var3, double var4) {
      EconomyService.CurrencyDef var6 = this.currency(var3);
      if (var6 != null) {
         this.ensure(var1, var2);
         double var7 = var6.decimals() ? Math.max(0.0, Math.round(var4 * 100.0) / 100.0) : Math.max(0.0, Math.floor(var4));
         this.data.set(this.path(var1, var6.id()), var7);
         this.save();
      }
   }

   public synchronized void deposit(UUID var1, String var2, String var3, double var4) {
      if (!(var4 < 0.0)) {
         this.set(var1, var2, var3, this.balance(var1, var2, var3) + var4);
      }
   }

   public synchronized boolean withdraw(UUID var1, String var2, String var3, double var4) {
      if (var4 < 0.0) {
         return false;
      }

      double var6 = this.balance(var1, var2, var3);
      if (var6 + 1.0E-9 < var4) {
         return false;
      }

      this.set(var1, var2, var3, var6 - var4);
      return true;
   }

   public String formatNumber(double var1) {
      synchronized (this.decimalFormat) {
         return this.decimalFormat.format(var1);
      }
   }

   public String formatCurrency(UUID var1, String var2, String var3, boolean var4) {
      EconomyService.CurrencyDef var5 = this.currency(var3);
      if (var5 == null) {
         return "0";
      }

      String var6 = this.formatNumber(this.balance(var1, var2, var5.id()));
      return var4 && !var5.symbol().isBlank() ? var6 + " " + var5.symbol() : var6;
   }

   public synchronized void save() {
      try {
         this.data.save(this.dataFile);
      } catch (IOException var2) {
         this.plugin.getLogger().warning("balances.yml konnte nicht gespeichert werden: " + var2.getMessage());
      }
   }

   public Set<String> currencyIds() {
      return Collections.unmodifiableSet(this.currencies.keySet());
   }

   public record CurrencyDef(String id, String name, String symbol, double startBalance, boolean decimals, boolean transferEnabled, double transferMinimum) {
   }
}
