package de.maxzwo.tpodcore;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GermanText499 {
   private static final Map<String, String> WORDS = Map.ofEntries(
      Map.entry("fuer", "für"),
      Map.entry("zurueck", "zurück"),
      Map.entry("bestaetigen", "bestätigen"),
      Map.entry("bestaetigt", "bestätigt"),
      Map.entry("bestaetigung", "Bestätigung"),
      Map.entry("bestaetigungen", "Bestätigungen"),
      Map.entry("oeffnen", "öffnen"),
      Map.entry("geoeffnet", "geöffnet"),
      Map.entry("oeffnet", "öffnet"),
      Map.entry("schliessen", "schließen"),
      Map.entry("waehlen", "wählen"),
      Map.entry("gewaehlt", "gewählt"),
      Map.entry("auswaehlen", "auswählen"),
      Map.entry("naechste", "nächste"),
      Map.entry("naechsten", "nächsten"),
      Map.entry("gueltig", "gültig"),
      Map.entry("ungueltig", "ungültig"),
      Map.entry("ungueltige", "ungültige"),
      Map.entry("ungueltiger", "ungültiger"),
      Map.entry("verfuegbar", "verfügbar"),
      Map.entry("verfuegbaren", "verfügbaren"),
      Map.entry("loeschen", "löschen"),
      Map.entry("geloescht", "gelöscht"),
      Map.entry("muenzen", "Münzen"),
      Map.entry("adminmuenzen", "adminmünzen"),
      Map.entry("adminmoebeltokens", "adminmöbeltokens"),
      Map.entry("moebeltokens", "Möbeltokens"),
      Map.entry("koennen", "können"),
      Map.entry("kannst", "kannst"),
      Map.entry("moechtest", "möchtest"),
      Map.entry("moeglich", "möglich"),
      Map.entry("benoetigst", "benötigst"),
      Map.entry("benoetigt", "benötigt"),
      Map.entry("ueber", "über"),
      Map.entry("ueberweisen", "überweisen"),
      Map.entry("ueberweisung", "Überweisung"),
      Map.entry("uebertragen", "übertragen"),
      Map.entry("aendern", "ändern"),
      Map.entry("geaendert", "geändert"),
      Map.entry("aenderung", "Änderung"),
      Map.entry("enthaelt", "enthält"),
      Map.entry("groesser", "größer"),
      Map.entry("groessere", "größere"),
      Map.entry("groesste", "größte"),
      Map.entry("groesse", "Größe"),
      Map.entry("hoeher", "höher"),
      Map.entry("hoehe", "Höhe"),
      Map.entry("zusaetzlich", "zusätzlich"),
      Map.entry("spaeter", "später"),
      Map.entry("waehrend", "während"),
      Map.entry("ausgefuehrt", "ausgeführt"),
      Map.entry("hinzugefuegt", "hinzugefügt"),
      Map.entry("unterstuetzt", "unterstützt"),
      Map.entry("ueberall", "überall"),
      Map.entry("pruefen", "prüfen"),
      Map.entry("geprueft", "geprüft"),
      Map.entry("wuensche", "Wünsche"),
      Map.entry("schluessel", "Schlüssel")
   );
   private static final Pattern TOKEN = Pattern.compile("(?<![\\p{L}])((?:[&§][0-9A-FK-ORXa-fk-orx])*)([A-Za-z]+)(?![\\p{L}])");

   public static String text(String var0) {
      if (var0 == null) {
         return null;
      }

      Matcher var1 = TOKEN.matcher(var0);
      StringBuffer var2 = new StringBuffer();

      while (var1.find()) {
         String var3 = var1.group(1);
         String var4 = var1.group(2);
         String var5 = var4.toLowerCase(Locale.ROOT);
         String var6 = WORDS.get(var5);
         if (var6 != null) {
            if (var5.equals("muenzen")) {
               var6 = "münzen";
            }

            if (var4.equals(var4.toUpperCase(Locale.ROOT))) {
               var6 = var6.toUpperCase(Locale.ROOT);
            } else if (Character.isUpperCase(var4.charAt(0))) {
               var6 = Character.toUpperCase(var6.charAt(0)) + var6.substring(1);
            } else {
               var6 = Character.toLowerCase(var6.charAt(0)) + var6.substring(1);
            }

            var1.appendReplacement(var2, Matcher.quoteReplacement(var3 + var6));
         }
      }

      var1.appendTail(var2);
      return var2.toString();
   }

   public static boolean visibleLiteral(String var0) {
      return !var0.contains("http://")
         && !var0.contains("https://")
         && (
            var0.contains(" ")
               || var0.contains("\n")
               || var0.contains("§")
               || var0.contains("&")
               || var0.startsWith("/")
               || !var0.isEmpty() && Character.isUpperCase(var0.charAt(0)) && WORDS.containsKey(var0.toLowerCase(Locale.ROOT))
         );
   }
}
