package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;

public class TPoDCore289 extends TPoDCore288 {
   @Override
   public void onEnable() {
      super.onEnable();

      try {
         this.ensureSignDefaults();
         SignSystemIntegrated var1 = new SignSystemIntegrated(this);
         PluginCommand var2 = this.getCommand("sign");
         if (var2 != null) {
            var2.setExecutor(var1);
            var2.setTabCompleter(var1);
         }

         this.getLogger().info("[289] SignierungsSystem vollständig in TPoD-Core integriert.");
      } catch (Throwable var6) {
         this.getLogger()
            .warning("[289] SignierungsSystem konnte nicht vollständig initialisiert werden: " + var6.getClass().getSimpleName() + ": " + var6.getMessage());
      }

      try {
         PluginCommand var7 = this.getCommand("pay");
         if (var7 != null) {
            CommandExecutor var8 = var7.getExecutor();
            var7.setExecutor(new PayMinimumColorFix(var8));
         }

         this.getLogger().info("[289] /pay Mindestbetrag zeigt 5 Münzen jetzt gelb (&e).");
      } catch (Throwable var5) {
         this.getLogger().warning("[289] /pay Farbfix konnte nicht registriert werden: " + var5.getClass().getSimpleName());
      }

      try {
         this.applySign290Config();
         this.getLogger().info("[290] Sign-GUI, /sign flower, LuckPerms-Rangblumen und Montags-Reset aktiv.");
      } catch (Throwable var4) {
         this.getLogger()
            .warning("[290] Sign-Konfiguration konnte nicht vollständig aktualisiert werden: " + var4.getClass().getSimpleName() + ": " + var4.getMessage());
      }

      try {
         this.ensureTradeSaleAutoMessage291();
         this.getLogger().info("[291] AutoMessage für /handelschat ergänzt.");
      } catch (Throwable var3) {
         this.getLogger().warning("[291] Handelschat-AutoMessage konnte nicht ergänzt werden: " + var3.getClass().getSimpleName() + ": " + var3.getMessage());
      }
   }

   private void ensureSignDefaults() {
      this.setStringIfMissing("signsystem.messages.only-player", "&cDiesen Befehl kann nur ein Spieler benutzen.");
      this.setStringIfMissing("signsystem.messages.no-permission", "&cDu darfst keine normalen Items signieren.");
      this.setStringIfMissing("signsystem.messages.no-custom-permission", "&cDu darfst keinen eigenen Text setzen.");
      this.setStringIfMissing("signsystem.messages.no-item", "&cDu musst ein Item in der Hand halten.");
      this.setStringIfMissing("signsystem.messages.cooldown", "&cDu musst noch &e%seconds% Sekunden &cwarten.");
      this.setStringIfMissing("signsystem.messages.signed", "&aDein Item wurde erfolgreich signiert.");
      this.setStringIfMissing("signsystem.messages.already-signed", "&cDieses Item wurde bereits signiert.");
      this.setStringIfMissing("signsystem.messages.no-remove-permission", "&cDu darfst keine Signaturen entfernen.");
      this.setStringIfMissing("signsystem.messages.not-signed", "&cDieses Item ist nicht signiert.");
      this.setStringIfMissing("signsystem.messages.removed", "&aDie Signatur wurde entfernt.");
      this.setStringIfMissing("signsystem.messages.flower-remove-blocked", "&cBlumen können nicht rückgängig gemacht werden.");
      this.setStringIfMissing("signsystem.messages.no-flower-permission", "&cDein Rang kann keine Sign-Blume erstellen.");
      this.setStringIfMissing("signsystem.messages.flower-received", "&aDu hast %flower_name% &aerhalten.");
      this.setStringIfMissing("signsystem.messages.flower-inventory-full", "&eDein Inventar war voll. Die Blume wurde gedroppt.");
      this.setStringIfMissing("signsystem.messages.flower-cooldown", "&cDu musst noch &e%days%d %hours%h %minutes%m &cwarten.");
      this.setStringIfMissing("signsystem.messages.help-header", "&7----- &fSignierungsSystem &7-----");
      this.setStringIfMissing("signsystem.messages.help-sign", "&f/sign &7- Signiert das Item in deiner Hand");
      this.setStringIfMissing("signsystem.messages.help-sign-text", "&f/sign <text> &7- Signiert das Item mit eigenem Text");
      this.setStringIfMissing("signsystem.messages.help-flower", "&f/sign blume &7- Gibt dir deine Rang-Blume");
      this.setStringIfMissing("signsystem.messages.help-remove", "&f/sign remove &7- Entfernt normale Signaturen");
      if (this.getConfig().getLong("signsystem.sign.default-cooldown-seconds", -1L) < 0L) {
         this.getConfig().set("signsystem.sign.default-cooldown-seconds", 1200L);
      }

      if (this.getConfig().getString("signsystem.sign.custom-text.allow-color-codes") == null) {
         this.getConfig().set("signsystem.sign.custom-text.allow-color-codes", true);
      }

      if (this.getConfig().getLong("signsystem.flower-settings.cooldown-seconds", -1L) < 0L) {
         this.getConfig().set("signsystem.flower-settings.cooldown-seconds", 259200L);
      }

      this.ensureFlowerRank(
         "builder",
         "builder",
         "signsystem.flower.builder",
         "MANGROVE_PROPAGULE",
         "&2&lBuilder &c&lB&6&ll&e&lu&2&lm&a&le&3&ln&9&ls&1&lt&b&lr&5&la&d&lu&4&lß &r#FF6666❤"
      );
      this.ensureFlowerRank(
         "youtuber",
         "youtuber",
         "signsystem.flower.youtuber",
         "ROSE_BUSH",
         "&c&lYoutuber &c&lB&6&ll&e&lu&2&lm&a&le&3&ln&9&ls&1&lt&b&lr&5&la&d&lu&4&lß &r#FF6666❤"
      );
      this.ensureFlowerRank(
         "streamer", "streamer", "signsystem.flower.streamer", "LILAC", "&5&lStreamer &c&lB&6&ll&e&lu&2&lm&a&le&3&ln&9&ls&1&lt&b&lr&5&la&d&lu&4&lß &r#FF6666❤"
      );
      this.ensureFlowerRank(
         "jrsupporter",
         "jrsupporter",
         "signsystem.flower.jrsupporter",
         "DANDELION",
         "&e&lTeamler &c&lB&6&ll&e&lu&2&lm&a&le&3&ln&9&ls&1&lt&b&lr&5&la&d&lu&4&lß &r#FF6666❤"
      );
      this.ensureFlowerRank(
         "supporter",
         "supporter",
         "signsystem.flower.supporter",
         "DANDELION",
         "&e&lTeamler &c&lB&6&ll&e&lu&2&lm&a&le&3&ln&9&ls&1&lt&b&lr&5&la&d&lu&4&lß &r#FF6666❤"
      );
      this.ensureFlowerRank(
         "supporterplus",
         "supporter+",
         "signsystem.flower.supporterplus",
         "DANDELION",
         "&e&lTeamler &c&lB&6&ll&e&lu&2&lm&a&le&3&ln&9&ls&1&lt&b&lr&5&la&d&lu&4&lß &r#FF6666❤"
      );
      this.ensureFlowerRank(
         "moderator",
         "moderator",
         "signsystem.flower.moderator",
         "ALLIUM",
         "&5&lTeamler &c&lB&6&ll&e&lu&2&lm&a&le&3&ln&9&ls&1&lt&b&lr&5&la&d&lu&4&lß &r#FF6666❤"
      );
      this.ensureFlowerRank(
         "moderatorplus",
         "moderator+",
         "signsystem.flower.moderatorplus",
         "ALLIUM",
         "&5&lTeamler &c&lB&6&ll&e&lu&2&lm&a&le&3&ln&9&ls&1&lt&b&lr&5&la&d&lu&4&lß &r#FF6666❤"
      );
      this.ensureFlowerRank(
         "developer",
         "developer",
         "signsystem.flower.developer",
         "RED_TULIP",
         "&c&lTeamler &c&lB&6&ll&e&lu&2&lm&a&le&3&ln&9&ls&1&lt&b&lr&5&la&d&lu&4&lß &r#FF6666❤"
      );
      this.ensureFlowerRank(
         "admin", "admin", "signsystem.flower.admin", "RED_TULIP", "&c&lTeamler &c&lB&6&ll&e&lu&2&lm&a&le&3&ln&9&ls&1&lt&b&lr&5&la&d&lu&4&lß &r#FF6666❤"
      );
      this.ensureFlowerRank(
         "op", "op", "signsystem.flower.op", "ROSE_BUSH", "&3&lInhaber &c&lB&6&ll&e&lu&2&lm&a&le&3&ln&9&ls&1&lt&b&lr&5&la&d&lu&4&lß &r#FF6666❤"
      );
      this.saveConfig();
   }

   private void ensureFlowerRank(String var1, String var2, String var3, String var4, String var5) {
      String var6 = "signsystem.flower-ranks." + var1 + ".";
      this.setStringIfMissing(var6 + "group", var2);
      this.setStringIfMissing(var6 + "permission", var3);
      this.setStringIfMissing(var6 + "material", var4);
      this.setStringIfMissing(var6 + "display-name", var5);
   }

   private void setStringIfMissing(String var1, String var2) {
      if (this.getConfig().getString(var1) == null) {
         this.getConfig().set(var1, var2);
      }
   }

   private void applySign290Config() {
      this.getConfig().set("signsystem.messages.cooldown", "&cDu kannst erst in &7&o%time% &cwieder ein Item signieren.");
      this.getConfig().set("signsystem.messages.signed", "&e&oItem erfolgreich signiert");
      this.getConfig().set("signsystem.messages.no-flower-permission", "&cDu darfst keine Rang-Blume erstellen.");
      this.getConfig().set("signsystem.messages.no-flower-rank", "&cFür deinen aktuellen LuckPerms-Rang ist keine Blume hinterlegt.");
      this.getConfig().set("signsystem.messages.flower-cooldown", "&cDu kannst erst in &7&o%time% &cwieder eine Blume erstellen.");
      this.getConfig().set("signsystem.messages.help-sign", "&f/sign &7- Öffnet das Signier-Menü");
      this.getConfig().set("signsystem.messages.help-sign-text", "&f/sign <Text> &7- Öffnet das Signier-Menü mit eigenem Text");
      this.getConfig().set("signsystem.messages.help-flower", "&f/sign flower &7- Gibt dir deine Rang-Blume");
      this.getConfig().set("signsystem.flower-settings.reset", "MONDAY_00_00");
      this.getConfig().set("signsystem.flower-settings.timezone", "Europe/Berlin");
      this.getConfig().set("signsystem.gui.title", "        &8Item signieren");
      this.getConfig().set("signsystem.gui.cancel-name", "&cItem nicht signieren");
      this.getConfig().set("signsystem.gui.confirm-name", "&aItem signieren");
      this.getConfig().set("signsystem.gui.confirm-lore", Arrays.asList("&8► &7&oKlicke, um das Item", "  &7&ozu signieren."));
      this.getConfig().set("signsystem.gui.success-title", "&a✔");
      this.getConfig().set("signsystem.gui.success-subtitle", "&e&oItem erfolgreich signiert");
      this.getConfig().set("signsystem.gui.success-sound", "minecraft:item.book.page_turn");
      this.getConfig().set("signsystem.flower-ranks.op", null);
      this.setRank290("op", "op", Arrays.asList("op"), "BLUE_ORCHID", "&3&lTeamler " + this.bouquet290());
      this.setRank290("streamer", "streamer", null, "PINK_TULIP", "&s&lStreamer " + this.bouquet290());
      this.setRank290("builder", "builder", null, "LILY_OF_THE_VALLEY", "&h&lBuilder " + this.bouquet290());
      String[] var1 = new String[]{
         "builder", "youtuber", "streamer", "jrsupporter", "supporter", "supporterplus", "moderator", "moderatorplus", "developer", "admin", "op", "op"
      };

      for (String var5 : var1) {
         this.getConfig().set("signsystem.flower-ranks." + var5 + ".permission", null);
      }

      this.saveConfig();
   }

   private void setRank290(String var1, String var2, List<String> var3, String var4, String var5) {
      String var6 = "signsystem.flower-ranks." + var1 + ".";
      this.getConfig().set(var6 + "group", var2);
      this.getConfig().set(var6 + "aliases", var3);
      this.getConfig().set(var6 + "material", var4);
      this.getConfig().set(var6 + "display-name", var5);
   }

   private String bouquet290() {
      return "&c&lB&6&ll&e&lu&2&lm&a&le&3&ln&9&ls&1&lt&b&lr&5&la&d&lu&4&lß &r#FF6666❤";
   }

   private void ensureTradeSaleAutoMessage291() {
      ArrayList var1 = new ArrayList(this.getConfig().getStringList("systems.automessages.messages"));
      if (!var1.contains("&6✉ &8| &fDu möchtest &6Items &foder ein Grundstück verkaufen? Finde Käufer im &6Handelschat &8» &6/handelschat")) {
         var1.add("&6✉ &8| &fDu möchtest &6Items &foder ein Grundstück verkaufen? Finde Käufer im &6Handelschat &8» &6/handelschat");
         this.getConfig().set("systems.automessages.messages", var1);
         this.saveConfig();
      }
   }
}
