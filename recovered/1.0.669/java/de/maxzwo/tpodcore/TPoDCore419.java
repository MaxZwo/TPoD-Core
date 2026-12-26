package de.maxzwo.tpodcore;

import de.maxzwo.tpodcore.maintenance.Maintenance;
import de.maxzwo.tpodcore.special.crate.CrateItemFactory;
import de.maxzwo.tpodcore.special.emerald.EmeraldConverterCommand;
import de.maxzwo.tpodcore.special.emerald.EmeraldConverterMenu;
import de.maxzwo.tpodcore.special.emerald.EmeraldToolListener;
import de.maxzwo.tpodcore.special.enchanter.EnchanterMenu;
import de.maxzwo.tpodcore.special.enchanter.EnchanterMenuCommand;
import de.maxzwo.tpodcore.special.general.SpecialHeadListener;
import de.maxzwo.tpodcore.special.general.ValuableItemListener;
import de.maxzwo.tpodcore.special.jubilaeum.JubileeItemFactory;
import de.maxzwo.tpodcore.special.jubilaeum.JubileeListener;
import de.maxzwo.tpodcore.special.soulbound.SoulboundListener;
import de.maxzwo.tpodcore.special.specialitem.SpecialItemCommand;
import de.maxzwo.tpodcore.special.specialitem.SpecialItemFactory;
import de.maxzwo.tpodcore.special.specialitem.SpecialItemMenu;
import de.maxzwo.tpodcore.special.utility.UtilityChargeMenu;
import de.maxzwo.tpodcore.special.utility.UtilityInfoMenu;
import de.maxzwo.tpodcore.special.utility.UtilityItemFactory;
import de.maxzwo.tpodcore.special.utility.UtilityItemListener;
import de.maxzwo.tpodcore.special.utility.UtilityMainMenu;
import de.maxzwo.tpodcore.special.winter.Winter20ItemFactory;
import de.maxzwo.tpodcore.special.winter.Winter20Listener;
import de.maxzwo.tpodcore.special.winter.WinterMagnetListener;
import org.bukkit.command.PluginCommand;

public class TPoDCore419 extends TPoDCore402 {
   private static TPoDCore419 si573_instance;
   private SpecialItemFactory si573_itemFactory;
   private Winter20ItemFactory si573_winter20ItemFactory;
   private UtilityItemFactory si573_utilityItemFactory;
   private JubileeItemFactory si573_jubileeItemFactory;
   private CrateItemFactory si573_crateItemFactory;
   private SpecialItemMenu si573_itemMenu;
   private EnchanterMenu si573_enchanterMenu;
   private EmeraldConverterMenu si573_emeraldConverterMenu;
   private UtilityMainMenu si573_utilityMainMenu;
   private UtilityInfoMenu si573_utilityInfoMenu;
   private UtilityChargeMenu si573_utilityChargeMenu;
   private Winter20Listener si573_winter20Listener;

   @Override
   public void onEnable() {
      Shutdown574.start();
      super.onEnable();
      Maintenance.install(this);
      RankCommands.install(this);
      WorldReset458.install(this);
      Profile471.install(this);
      Playtime472.install(this);
      PlayerSystems479.install(this);
      ResourcePack490.install(this);
      CommandNames499.install(this);
      Runtime501.install(this);
      UserShop535.install(this);
      Fixes536.install(this);
      Fixes537.install(this);
      Vote552.install(this);
      SuggestHover553.install(this);
      Crates555.install(this);
      SpecialSystems573.install(this);
      SpecialRewards576.install(this);
      BeginnerSystems577.install(this);
      DeathInsurance590.install(this);
      PvpCombat598.install(this);
      ItemSafety604.install(this);
      Notices605.install(this);
      Features607.install(this);
      Pets608.install(this);
      ItemRender609.install(this);
      ProtocolGate.install(this);
   }

   public void onLoad() {
      DiscordRepair654.prepare(this);
      super.onLoad();
      WorldReset458.beforeWorlds(this);
   }

   @Override
   public void onDisable() {
      ItemRender609.close();
      Pets608.close();
      Features607.shutdown();
      ItemSafety604.close();
      PvpCombat598.close();
      DeathInsurance590.close();
      BeginnerSystems577.close();
      SpecialRewards576.close();
      Shutdown574.begin();
      SpecialSystems573.close();
      Pulse537.shutdown();
      UserShop535.shutdown();
      Trade479.shutdown();
      Playtime472.shutdown();
      super.onDisable();
      Vote552.close();
      SuggestHover553.close();
      Crates555.close();
      Shutdown574.finish(this);
   }

   public void si573_onEnable() {
      si573_instance = this;
      SpecialSystems573.saveDefaultConfig(this);
      this.si573_itemFactory = new SpecialItemFactory(this);
      this.si573_winter20ItemFactory = new Winter20ItemFactory(this);
      this.si573_utilityItemFactory = new UtilityItemFactory(this);
      this.si573_jubileeItemFactory = new JubileeItemFactory(this);
      this.si573_crateItemFactory = new CrateItemFactory(this);
      this.si573_itemMenu = new SpecialItemMenu(this);
      this.si573_enchanterMenu = new EnchanterMenu(this);
      this.si573_emeraldConverterMenu = new EmeraldConverterMenu(this);
      this.si573_utilityMainMenu = new UtilityMainMenu(this);
      this.si573_utilityInfoMenu = new UtilityInfoMenu(this);
      this.si573_utilityChargeMenu = new UtilityChargeMenu(this);
      PluginCommand specialItemCommand = SpecialSystems573.getCommand(this, "specialitem");
      if (specialItemCommand != null) {
         SpecialItemCommand command = new SpecialItemCommand(this);
         specialItemCommand.setExecutor(command);
         specialItemCommand.setTabCompleter(command);
      } else {
         this.getLogger().severe("Der Command /specialitem fehlt in der plugin.yml!");
      }

      PluginCommand enchanterCommand = SpecialSystems573.getCommand(this, "verzauberermenü");
      if (enchanterCommand != null) {
         enchanterCommand.setExecutor(new EnchanterMenuCommand(this));
      }

      PluginCommand emeraldCommand = SpecialSystems573.getCommand(this, "smaragdgrünumwandler");
      if (emeraldCommand != null) {
         emeraldCommand.setExecutor(new EmeraldConverterCommand(this));
      }

      SpecialSystems573.registerEvents(this.getServer().getPluginManager(), this.si573_itemMenu, this);
      SpecialSystems573.registerEvents(this.getServer().getPluginManager(), new SoulboundListener(this), this);
      SpecialSystems573.registerEvents(this.getServer().getPluginManager(), this.si573_enchanterMenu, this);
      SpecialSystems573.registerEvents(this.getServer().getPluginManager(), new EmeraldToolListener(this), this);
      SpecialSystems573.registerEvents(this.getServer().getPluginManager(), this.si573_emeraldConverterMenu, this);
      SpecialSystems573.registerEvents(this.getServer().getPluginManager(), new WinterMagnetListener(this), this);
      this.si573_winter20Listener = new Winter20Listener(this);
      SpecialSystems573.registerEvents(this.getServer().getPluginManager(), this.si573_winter20Listener, this);
      SpecialSystems573.registerEvents(this.getServer().getPluginManager(), new JubileeListener(this), this);
      SpecialSystems573.registerEvents(this.getServer().getPluginManager(), new SpecialHeadListener(this), this);
      SpecialSystems573.registerEvents(this.getServer().getPluginManager(), new ValuableItemListener(this), this);
      SpecialSystems573.registerEvents(this.getServer().getPluginManager(), new UtilityItemListener(this), this);
      SpecialSystems573.registerEvents(this.getServer().getPluginManager(), this.si573_utilityMainMenu, this);
      SpecialSystems573.registerEvents(this.getServer().getPluginManager(), this.si573_utilityInfoMenu, this);
      SpecialSystems573.registerEvents(this.getServer().getPluginManager(), this.si573_utilityChargeMenu, this);
      this.getLogger().info("==========================================");
      this.getLogger().info("SpecialItems wurde aktiviert!");
      this.getLogger().info("Minecraft-Version: " + this.getServer().getMinecraftVersion());
      this.getLogger().info("Winter-System geladen.");
      this.getLogger().info("Jubiläums-System geladen.");
      this.getLogger().info("Utility-System geladen.");
      this.getLogger().info("Crate-Item-System geladen.");
      this.getLogger().info("SpecialHead-System geladen.");
      this.getLogger().info("==========================================");
   }

   public void si573_onDisable() {
      if (this.si573_winter20Listener != null) {
         this.si573_winter20Listener.removeAllSnowmen();
      }

      this.getLogger().info("SpecialItems wurde deaktiviert.");
      si573_instance = null;
   }

   public static TPoDCore419 si573_getInstance() {
      return si573_instance;
   }

   public SpecialItemFactory si573_getItemFactory() {
      return this.si573_itemFactory;
   }

   public Winter20ItemFactory si573_getWinter20ItemFactory() {
      return this.si573_winter20ItemFactory;
   }

   public UtilityItemFactory si573_getUtilityItemFactory() {
      return this.si573_utilityItemFactory;
   }

   public JubileeItemFactory si573_getJubileeItemFactory() {
      return this.si573_jubileeItemFactory;
   }

   public CrateItemFactory si573_getCrateItemFactory() {
      return this.si573_crateItemFactory;
   }

   public SpecialItemMenu si573_getItemMenu() {
      return this.si573_itemMenu;
   }

   public EnchanterMenu si573_getEnchanterMenu() {
      return this.si573_enchanterMenu;
   }

   public EmeraldConverterMenu si573_getEmeraldConverterMenu() {
      return this.si573_emeraldConverterMenu;
   }

   public UtilityMainMenu si573_getUtilityMainMenu() {
      return this.si573_utilityMainMenu;
   }

   public UtilityInfoMenu si573_getUtilityInfoMenu() {
      return this.si573_utilityInfoMenu;
   }

   public UtilityChargeMenu si573_getUtilityChargeMenu() {
      return this.si573_utilityChargeMenu;
   }

   public Winter20Listener si573_getWinter20Listener() {
      return this.si573_winter20Listener;
   }
}
