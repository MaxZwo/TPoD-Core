package de.maxzwo.tpodcore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class SnapshotRetention588 {
   static final Logger LOG = Logger.getLogger("TPoD-Core");

   static void journal(Path var0, Set<String> var1) throws IOException {
      WorldPaths574.safe(var0);
      if (Files.exists(var0, LinkOption.NOFOLLOW_LINKS)) {
         if (!Files.isRegularFile(var0, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Ungültiges Sicherungsjournal: " + var0);
         }

         String var2 = WorldSnapshotStore458.properties(var0).getProperty("state", "");
         if (!var1.contains(var2)) {
            throw new IOException("Sicherungsjournal ist nicht abgeschlossen: " + var0 + " (" + var2 + ")");
         }
      }
   }

   static List<Path> candidates(Path var0, Path var1) throws IOException {
      String var2 = var0.getFileName().toString();
      if (!Set.of("Ikea", "Lobby", "PVP").contains(var2)) {
         throw new IOException("Unbekannte Weltvorlage: " + var2);
      }

      WorldPaths574.safe(var0);
      WorldPaths574.safe(var1);
      Path var3 = var0.toAbsolutePath().normalize().getParent();
      if (!var1.toAbsolutePath().normalize().getParent().equals(var3)) {
         throw new IOException("Vorlagenordner stimmen nicht überein");
      }

      Set var4 = Set.of("committed", "recovered");
      journal(var0.resolveSibling("." + var2 + ".capture.properties"), var4);
      journal(var0.resolveSibling("." + var2 + ".paper26.capture.properties"), var4);
      String var5 = "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}";
      Pattern var6 = Pattern.compile(Pattern.quote(var2) + "(?:\\.paper26)?\\.(?:previous|new)-" + var5);
      ArrayList var7 = new ArrayList();

      try (Stream var8 = Files.list(var3)) {
         for (Path var10 : var8.toList()) {
            if (!var10.equals(var1) && !var10.toAbsolutePath().normalize().equals(var1.toAbsolutePath().normalize())) {
               boolean var11 = var1.getFileName().toString().equals(var2 + ".paper26") && var10.getFileName().toString().equals(var2);
               if (var11 || var6.matcher(var10.getFileName().toString()).matches()) {
                  WorldPaths574.safe(var10);
                  if (!Files.isDirectory(var10, LinkOption.NOFOLLOW_LINKS)) {
                     throw new IOException("Unerwarteter Sicherungspfad: " + var10);
                  }

                  var7.add(var10);
               }
            }
         }
      }

      return var7;
   }

   public static int clean(Path var0, Path var1, Path var2) throws IOException {
      WorldPaths574.safe(var0);
      journal(var0.getParent().resolve(".tpod-reset-backups").resolve(var0.getFileName()).resolve("transaction.properties"), Set.of("committed", "rolled-back"));
      SnapshotBridge574.verify(var2);
      List var3 = candidates(var1, var2);
      int var4 = 0;

      for (Path var6 : var3) {
         try {
            SnapshotCleanup563.delete(var6);
            var4++;
            LOG.info("Welt-Reset: Überflüssige Vorlage entfernt: " + var6.getFileName());
         } catch (IOException var8) {
            LOG.log(
               Level.WARNING,
               "Welt-Reset: Alte Vorlage konnte nicht vollständig entfernt werden und wird beim nächsten Start erneut geprüft: " + var6.getFileName(),
               var8
            );
         }
      }

      if (var4 > 0) {
         LOG.info("Welt-Reset: " + var2.getFileName() + " geprüft; " + var4 + " alte Vorlagen entfernt.");
      }

      return var4;
   }

   static void after(Path var0, Path var1, Path var2) {
      try {
         clean(var0, var1, var2);
      } catch (IOException var4) {
         LOG.log(
            Level.WARNING, "Welt-Reset: Automatische Bereinigung übersprungen; Sicherungen bleiben erhalten: " + var1.getFileName() + " – " + var4.getMessage()
         );
      }
   }
}
