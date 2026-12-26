package de.maxzwo.tpodcore;

import de.maxzwo.fahrstuhlsystem.command.FahrstuhlTabCompleter;
import de.maxzwo.fahrstuhlsystem.command.ReloadCommand;
import de.maxzwo.fahrstuhlsystem.elevator.ElevatorManager;
import de.maxzwo.fahrstuhlsystem.jumppad.JumpPadCreateListener;
import de.maxzwo.fahrstuhlsystem.jumppad.JumpPadGuiListener;
import de.maxzwo.fahrstuhlsystem.jumppad.JumpPadManager;
import de.maxzwo.fahrstuhlsystem.jumppad.JumpPadUseListener;
import de.maxzwo.fahrstuhlsystem.listener.ElevatorCreateListener;
import de.maxzwo.fahrstuhlsystem.listener.ElevatorGuiListener;
import de.maxzwo.fahrstuhlsystem.listener.ElevatorUseListener;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;

public class TPoDCore334 extends TPoDCore333 {
   private Economy fahrstuhlEconomy;
   private ElevatorManager elevatorManager;
   private JumpPadManager jumpPadManager;
   private final Map<UUID, Location> pendingJumpPads = new HashMap<>();

   @Override
   public void onEnable() {
      super.onEnable();
      this.migrate335Config();
      this.setupFahrstuhlEconomy();
      this.ensureElevatorDataFile();
      this.elevatorManager = new ElevatorManager(this);
      this.elevatorManager.load();
      this.jumpPadManager = new JumpPadManager(this);
      Bukkit.getPluginManager().registerEvents(new ElevatorCreateListener(this), this);
      Bukkit.getPluginManager().registerEvents(new ElevatorGuiListener(this), this);
      Bukkit.getPluginManager().registerEvents(new ElevatorUseListener(this), this);
      Bukkit.getPluginManager().registerEvents(new JumpPadCreateListener(this), this);
      Bukkit.getPluginManager().registerEvents(new JumpPadGuiListener(this), this);
      Bukkit.getPluginManager().registerEvents(new JumpPadUseListener(this), this);
      PluginCommand var1 = this.getCommand("fahrstuhl");
      if (var1 != null) {
         var1.setExecutor(new ReloadCommand(this));
         var1.setTabCompleter(new FahrstuhlTabCompleter());
      } else {
         this.getLogger().severe("Der Command 'fahrstuhl' wurde nicht in der plugin.yml gefunden!");
      }

      CooldownSystem352.start(this);
   }

   @Override
   public void onDisable() {
      if (this.elevatorManager != null) {
         this.elevatorManager.save();
      }

      this.pendingJumpPads.clear();
      super.onDisable();
   }

   private void migrate335Config() {
      FileConfiguration var1 = this.getConfig();
      ArrayList var2 = new ArrayList(var1.getStringList("befehle-regeln.automessages.messages"));

      for (int var3 = 0; var3 < var2.size(); var3++) {
         String var4 = (String)var2.get(var3);
         if (var4 != null && var4.contains("/booster")) {
            var4 = var4.replace("&fLevel gemeinsam", "&fLevelt gemeinsam");
            var4 = var4.replace("&fLevelt gemeinsam schneller in deinen &dJobs", "&fLevelt gemeinsam schneller in euren &dJobs");
            var2.set(var3, var4);
         }
      }

      var1.set("befehle-regeln.automessages.messages", var2);
      var1.set("fahrstuhl-system.settings.allowed-worlds", Arrays.asList("CBBIG", "CBSMALL", "Builder_Welt"));
      var1.set("fahrstuhl-system.gui.title", "&8        Aufzug erstellen?");
      var1.set("fahrstuhl-system.gui.filler-enabled", false);
      var1.set("fahrstuhl-system.gui.cancel-item.slot", 1);
      var1.set("fahrstuhl-system.gui.cancel-item.material", "RED_DYE");
      var1.set("fahrstuhl-system.gui.cancel-item.name", "&cAufzug nicht erstellen");
      var1.set("fahrstuhl-system.gui.cancel-item.lore", List.of());
      var1.set("fahrstuhl-system.gui.center-item.slot", 3);
      var1.set("fahrstuhl-system.gui.center-item.material", "HEAVY_WEIGHTED_PRESSURE_PLATE");
      var1.set("fahrstuhl-system.gui.center-item.name", "&5Plot Aufzug");
      var1.set("fahrstuhl-system.gui.center-item.lore", List.of());
      var1.set("fahrstuhl-system.gui.confirm-item.slot", 5);
      var1.set("fahrstuhl-system.gui.confirm-item.material", "LIME_DYE");
      var1.set("fahrstuhl-system.gui.confirm-item.name", "&aAufzug erstellen");
      var1.set("fahrstuhl-system.gui.confirm-item.lore", Arrays.asList("&8► &fKlicke hier, um den", "  &fAufzug zu erstellen.", "", "&8• &fPreis: &e500 ⛂"));
      var1.set("fahrstuhl-system.jumppads.gui.title", "&8        JumpPad erstellen?");
      var1.set("fahrstuhl-system.jumppads.gui.cancel-name", "&cJumpPad nicht erstellen");
      var1.set("fahrstuhl-system.jumppads.gui.center-name", "&6JumpPad");
      var1.set("fahrstuhl-system.jumppads.gui.confirm-name", "&aJumpPad erstellen");
      var1.set("fahrstuhl-system.jumppads.messages.no-permission", "&cDafür hast du keine Rechte.");
      var1.set("fahrstuhl-system.jumppads.settings.upward-power", 0.42);
      var1.set("fahrstuhl-system.jumppads.settings.jump-forward-power", 0.1);
      var1.set("fahrstuhl-system.jumppads.settings.jump-upward-power", 1.25);
      var1.set("fahrstuhl-system.jumppads.sounds.launch", "ENTITY_ENDER_DRAGON_FLAP");
      var1.set("fahrstuhl-system.jumppads.sounds.launch-pitch", 1.0);
      var1.set("fahrstuhl-system.titles.up", "&a&l▲");
      var1.set("fahrstuhl-system.titles.down", "&c&l▼");
      var1.set("fahrstuhl-system.titles.use-subtitle", "&7&oAufzug benutzt...");
      var1.set("fahrstuhl-system.titles.created", "&5✔");
      var1.set("fahrstuhl-system.titles.created-subtitle", "&7&oAufzug erstellt!");
      var1.set("fahrstuhl-system.jumppads.titles.created", "&5✔");
      var1.set("fahrstuhl-system.jumppads.titles.created-subtitle", "&7&oJumpPad erstellt!");
      var1.set("fahrstuhl-system.sounds.arrive", "BLOCK_AMETHYST_BLOCK_CHIME");
      var1.set("fahrstuhl-system.sounds.pitch-arrive", 1.55);
      this.saveConfig();
      var1.set("befehle-regeln.automessages.min-minutes", 8);
      var1.set("befehle-regeln.automessages.max-minutes", 15);
      var1.set("fahrstuhl-system.gui.title", "&8         Aufzug erstellen?");
      var1.set("fahrstuhl-system.titles.up", "&a&l▲");
      var1.set("fahrstuhl-system.titles.down", "&c&l▼");
      var1.set("fahrstuhl-system.titles.use-subtitle", "&7&oAufzug benutzt...");
      var1.set("fahrstuhl-system.settings.cooldown-seconds", 0.26);
      var1.set("fahrstuhl-system.sounds.travel-1", "ENTITY_BAT_TAKEOFF");
      var1.set("fahrstuhl-system.jumppads.sounds.launch", "ENTITY_ENDER_DRAGON_FLAP");
      this.saveConfig();
   }

   private void setupFahrstuhlEconomy() {
      try {
         Class var1 = Class.forName("org.bukkit.Bukkit");
         Object var2 = GuiSkin490.invoke(var1.getMethod("getServicesManager"), null, new Object[0]);
         Object var3 = GuiSkin490.invoke(var2.getClass().getMethod("getRegistration", Class.class), var2, new Object[]{Economy.class});
         if (var3 != null) {
            Object var4 = GuiSkin490.invoke(var3.getClass().getMethod("getProvider"), var3, new Object[0]);
            this.fahrstuhlEconomy = (Economy)var4;
         }
      } catch (Throwable var5) {
         this.fahrstuhlEconomy = null;
      }

      if (this.fahrstuhlEconomy == null) {
         this.getLogger().warning("Fahrstuhl-System: Kein Economy-System über Vault gefunden.");
      }
   }

   private void ensureElevatorDataFile() {
      try {
         File var1 = this.getDataFolder();
         if (!var1.exists()) {
            var1.mkdirs();
         }

         File var2 = new File(var1, "elevators.yml");
         if (var2.exists()) {
            return;
         }

         try (InputStream var3 = this.getClass().getClassLoader().getResourceAsStream("elevators.yml")) {
            if (var3 != null) {
               Files.copy(var3, var2.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
         }
      } catch (Throwable var8) {
         this.getLogger().warning("Fahrstuhl-System: elevators.yml konnte nicht vorbereitet werden: " + var8.getMessage());
      }
   }

   public Economy getEconomy() {
      return this.fahrstuhlEconomy;
   }

   public ElevatorManager getElevatorManager() {
      return this.elevatorManager;
   }

   public JumpPadManager getJumpPadManager() {
      return this.jumpPadManager;
   }

   public Map<UUID, Location> getPendingJumpPads() {
      return this.pendingJumpPads;
   }
}
