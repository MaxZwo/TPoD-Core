package de.maxzwo.tpodcore;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class WarningAdvice621 {
   static final Map<String, List<String>> TIPS = new LinkedHashMap<>();
   static final Set<Long> shown = new HashSet<>();

   static String key(String var0) {
      String var1 = ChatColor.stripColor(Format532.legacy(var0)).toLowerCase(Locale.ROOT);

      for (String var3 : TIPS.keySet()) {
         if (var1.contains(var3)) {
            return var3;
         }
      }

      return "default";
   }

   public static List<String> advice(String var0) {
      String var1 = key(var0);
      FileConfiguration var2 = Pets608.plugin.getConfig();
      List var3 = var2.getStringList("moderation.warning-advice." + var1);
      return var3.isEmpty()
         ? TIPS.getOrDefault(
            var1,
            List.of(
               "Achte auf unsere &e/regeln &7und ändere das beanstandete Verhalten.", "Wenn du Fragen hast, kannst du dich über &e/support &7an uns wenden."
            )
         )
         : var3;
   }

   static void install(JavaPlugin var0) {
      for (Entry var2 : TIPS.entrySet()) {
         var0.getConfig().addDefault("moderation.warning-advice." + (String)var2.getKey(), var2.getValue());
      }

      var0.getConfig().options().copyDefaults(true);
      var0.saveConfig();
   }

   public static void extra(Object var0, ModerationStore511.Penalty var1) throws Exception {
      if (var1.type().equals("WARN") && var0 instanceof Player var2 && shown.add(var1.id())) {
         String var3 = ModerationRules511.display(var1);
         StringBuilder var4 = new StringBuilder("\n&8[&c!&8] &c&lDu wurdest von einem Team-Mitglied ermahnt!\n&8• &7Grund der Ermahnung: &c")
            .append(var3)
            .append("\n\n&8[&bⓘ&8] &eWas kannst du anders machen?\n");

         for (String var6 : advice(var3)) {
            var4.append(" &7").append(var6).append('\n');
         }

         var2.sendMessage(SpecialRewards576.text(var4.toString()));
      }
   }

   static {
      TIPS.put("spam", List.of("Vermeide es, deine Nachrichten unnötig oft zu wiederholen", "und trage dazu bei, den Chat sauber zu halten."));
      TIPS.put(
         "werbung", List.of("Verzichte auf unerlaubte Werbung für andere Server oder Angebote.", "Nutze nur die ausdrücklich erlaubten Werbemöglichkeiten.")
      );
      TIPS.put(
         "beleidigung",
         List.of("Bleibe respektvoll und verzichte auf beleidigende Nachrichten.", "Kläre Streit sachlich oder bitte das Team um Unterstützung.")
      );
      TIPS.put(
         "provokation", List.of("Provoziere andere Spieler nicht und vermeide Streit.", "Lass andere in Ruhe und trage zu einem freundlichen Umgang bei.")
      );
      TIPS.put("obsz", List.of("Verzichte auf obszöne und unangemessene Inhalte.", "Achte darauf, dass deine Nachrichten für alle geeignet sind."));
      TIPS.put(
         "diskrimin",
         List.of("Respektiere alle Menschen und verzichte auf diskriminierende Aussagen.", "Herkunft, Identität oder Glauben sind kein Grund für Ausgrenzung.")
      );
      TIPS.put(
         "hacking", List.of("Entferne unerlaubte Modifikationen und nutze einen erlaubten Client.", "Spiele fair und beachte die Regeln für Hilfsprogramme.")
      );
      TIPS.put("bug", List.of("Nutze Fehler nicht aus. Melde sie stattdessen über /bug.", "So hilfst du, unser Netzwerk fair und sicher zu halten."));
      TIPS.put("betrug", List.of("Halte Absprachen ein und täusche keine anderen Spieler.", "Nutze sichere Handelsfunktionen wie /trade."));
      TIPS.put("spielerfalle", List.of("Baue keine unerlaubten Fallen für andere Spieler.", "Gib ihnen die Möglichkeit, sich sicher zu bewegen."));
      TIPS.put("multiaccount", List.of("Beachte unsere Regeln zur Nutzung mehrerer Accounts.", "Frage bei Unklarheiten beim Support nach."));
      TIPS.put(
         "support", List.of("Nutze den Support für echte Anliegen und mache wahrheitsgemäße Angaben.", "Gehe respektvoll mit der Zeit der Teammitglieder um.")
      );
      TIPS.put("afk", List.of("Verzichte auf AFK-Farming und automatisierte Farmmethoden.", "Informiere dich in /regeln über erlaubte Farmen."));
      TIPS.put(
         "caps", List.of("Vermeide Nachrichten, die hauptsächlich aus Großbuchstaben bestehen.", "Schreibe lesbar und nimm Rücksicht auf andere Spieler.")
      );
   }
}
