package de.maxzwo.tpodcore;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.logging.Logger;

public final class ModuleFolder538 {
   static final String MARKER = "migration-complete.txt";

   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   static Field field(Object var0, String var1) throws Exception {
      for (Class var2 = var0.getClass(); var2 != null; var2 = var2.getSuperclass()) {
         if (var2.getName().equals("org.bukkit.plugin.java.JavaPlugin")) {
            Field var3 = var2.getDeclaredField(var1);
            if (Modifier.isFinal(var3.getModifiers())) {
               throw new IOException("Der UserShop-Datenordner kann mit dieser Serverversion nicht umgestellt werden.");
            }

            var3.setAccessible(true);
            return var3;
         }
      }

      throw new IOException("UserShop ist kein JavaPlugin.");
   }

   static Path target(Object var0) throws Exception {
      return ((File)c(var0, "getDataFolder")).toPath().toAbsolutePath().normalize().resolve("usershop");
   }

   static void copy(Path var0, Path var1) throws IOException {
      if (!Files.isSymbolicLink(var0) && !Files.isSymbolicLink(var1)) {
         Files.createDirectories(var1.getParent());
         if (Files.exists(var1)) {
            if (!Files.isRegularFile(var1) || Files.mismatch(var0, var1) != -1L) {
               throw new IOException(
                  "UserShop-Migration: Unterschiedliche Dateien unter " + var0 + " und " + var1 + ". Die Originaldaten wurden nicht verändert."
               );
            }
         } else {
            Path var2 = Files.createTempFile(var1.getParent(), "usershop-migration-", ".tmp");

            try {
               Files.copy(var0, var2, StandardCopyOption.REPLACE_EXISTING);
               if (Files.mismatch(var0, var2) != -1L) {
                  throw new IOException("UserShop-Migration: Dateiprüfung fehlgeschlagen: " + var0);
               }

               Files.move(var2, var1);
            } finally {
               Files.deleteIfExists(var2);
            }
         }
      } else {
         throw new IOException("UserShop-Migration: Verknüpfungen werden nicht übernommen: " + var0);
      }
   }

   public static int migrate(Path var0, List<Path> var1) throws IOException {
      var0 = var0.toAbsolutePath().normalize();
      if (Files.isSymbolicLink(var0)) {
         throw new IOException("UserShop-Ziel darf keine Verknüpfung sein.");
      }

      Files.createDirectories(var0);
      if (Files.isRegularFile(var0.resolve("migration-complete.txt"))) {
         return 0;
      }

      final int[] var2 = new int[1];
      final Path var3 = var0;

      for (Path var4 : new LinkedHashSet(var1)) {
         final Path var6 = var4.toAbsolutePath().normalize();
         if (!var6.equals(var3) && Files.exists(var6)) {
            if (!Files.isSymbolicLink(var6) && Files.isDirectory(var6)) {
               if (!var6.startsWith(var3) && !var3.startsWith(var6)) {
                  Files.walkFileTree(var6, new SimpleFileVisitor<Path>() {
                     public FileVisitResult preVisitDirectory(Path var1, BasicFileAttributes var2x) throws IOException {
                        Path var3x = var3.resolve(var6.relativize(var1));
                        if (Files.isSymbolicLink(var3x)) {
                           throw new IOException("UserShop-Ziel enthält eine Verknüpfung.");
                        }

                        Files.createDirectories(var3x);
                        return FileVisitResult.CONTINUE;
                     }

                     public FileVisitResult visitFile(Path var1, BasicFileAttributes var2x) throws IOException {
                        if (var2x.isRegularFile() && !var2x.isSymbolicLink()) {
                           Path var3x = var6.relativize(var1);
                           if (var3x.toString().equals("migration-complete.txt")) {
                              return FileVisitResult.CONTINUE;
                           }

                           ModuleFolder538.copy(var1, var3.resolve(var3x));
                           var2[0]++;
                           return FileVisitResult.CONTINUE;
                        } else {
                           throw new IOException("Ungültige UserShop-Datei: " + var1);
                        }
                     }
                  });
                  continue;
               }

               throw new IOException("Die UserShop-Ordner dürfen nicht ineinander verschachtelt sein.");
            }

            throw new IOException("Ungültiger UserShop-Datenordner: " + var6);
         }
      }

      return var2[0];
   }

   public static void bind(Object var0, Object var1) throws Exception {
      if (Boolean.TRUE.equals(c(var1, "isEnabled"))) {
         throw new IOException("Der UserShop-Datenordner kann nur vor dem Aktivieren umgestellt werden.");
      }

      Field var2 = field(var1, "dataFolder");
      Field var3 = field(var1, "configFile");
      Field var4 = field(var1, "newConfig");
      Path var5 = target(var0);
      Path var6 = ((File)c(var0, "getDataFolder")).toPath().toAbsolutePath().normalize();
      Path var7 = ((File)c(var1, "getDataFolder")).toPath().toAbsolutePath().normalize();
      ArrayList var8 = new ArrayList();
      if (var6.getParent() != null) {
         var8.add(var6.getParent().resolve("UserShop"));
      }

      var8.add(var7);
      if (!Files.isRegularFile(var5.resolve("migration-complete.txt"))) {
         Path var9 = var6.getParent() == null ? var7 : var6.getParent().resolve("UserShop");
         boolean var10 = Files.isRegularFile(var7.resolve("config.yml"))
            || Files.isRegularFile(var7.resolve("offline-earnings.yml"))
            || Files.isRegularFile(var7.resolve("signal-cooldowns.yml"));
         Path var11 = !var10 && Files.isDirectory(var9) ? var9 : var7;
         migrate(var5, List.of(var11));

         for (Path var12 : new LinkedHashSet(var8)) {
            if (!var12.equals(var11) && !var12.equals(var5) && Files.isDirectory(var12)) {
               String var14 = HexFormat.of()
                  .formatHex(MessageDigest.getInstance("SHA-256").digest(var12.toString().getBytes(StandardCharsets.UTF_8)))
                  .substring(0, 12);
               migrate(var5.resolve("legacy-backup").resolve(var14), List.of(var12));
            }
         }
      }

      var2.set(var1, var5.toFile());
      var3.set(var1, var5.resolve("config.yml").toFile());
      var4.set(var1, null);
      if (!((File)c(var1, "getDataFolder")).toPath().toAbsolutePath().normalize().equals(var5)) {
         throw new IOException("UserShop-Datenordner konnte nicht umgestellt werden.");
      }
   }

   public static void ready(Object var0, Object var1) throws Exception {
      Path var2 = target(var0);
      if (Boolean.TRUE.equals(c(var1, "isEnabled"))
         && ((File)c(var1, "getDataFolder")).toPath().toAbsolutePath().normalize().equals(var2)
         && c(var1, "getOfflineEarningsManager") != null
         && c(var1, "getSignalSignManager") != null) {
         Path var3 = var2.resolve("migration-complete.txt");
         if (!Files.exists(var3)) {
            Path var4 = Files.createTempFile(var2, "migration-status-", ".tmp");

            try {
               Files.writeString(var4, "UserShop-Datenordner aktiv seit " + Instant.now() + "\nAlle weiteren Schreibzugriffe erfolgen in diesem Ordner.\n");
               Files.move(var4, var3);
            } finally {
               Files.deleteIfExists(var4);
            }
         }

         ((Logger)c(var0, "getLogger")).info("UserShop-Daten aktiv unter TPoD-Core/usershop. Der alte Ordner plugins/UserShop wird nicht mehr verwendet.");
      } else {
         throw new IOException("UserShop konnte im neuen Datenordner nicht vollständig gestartet werden.");
      }
   }
}
