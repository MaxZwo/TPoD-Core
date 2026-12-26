package de.maxzwo.tpodcore;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Properties;
import java.util.stream.Stream;

public final class SnapshotBridge574 {
   static Path modern(Path var0) {
      return var0.resolveSibling(var0.getFileName() + ".paper26");
   }

   public static boolean exists(Path var0) {
      return WorldSnapshotStore458.exists(var0) || WorldSnapshotStore458.exists(modern(var0));
   }

   public static void recoverSnapshot(Path var0) throws IOException {
      WorldSnapshotStore458.recoverSnapshot(var0);
      WorldSnapshotStore458.recoverSnapshot(modern(var0));
   }

   public static void capture(Path var0, Path var1) throws IOException {
      Path var2 = WorldPaths574.dimension(var0) ? modern(var1) : var1;
      WorldSnapshotStore458.capture(var0, var2);
      SnapshotRetention588.after(var0, var1, var2);
   }

   public static void restore(Path var0, Path var1) throws IOException {
      if (!WorldPaths574.dimension(var0)) {
         WorldSnapshotStore458.restore(var0, var1);
         SnapshotRetention588.after(var0, var1, var1);
      } else {
         Path var2 = modern(var1);
         WorldSnapshotStore458.recoverSnapshot(var2);
         label52:
         if (WorldSnapshotStore458.exists(var2)) {
            WorldSnapshotStore458.restore(var0, var2);
            SnapshotRetention588.after(var0, var1, var2);
         } else {
            if (Files.exists(var2)) {
               throw new IOException("Unvollständige Dimensionsvorlage wird nicht überschrieben: " + var2);
            }

            verify(var1);
            Path var3 = Files.createTempDirectory(var1.getParent(), ".migration26-");

            try {
               copy(var0.resolve("data"), var3.resolve("data"));

               for (String var5 : List.of("region", "entities", "poi")) {
                  copy(var1.resolve("content").resolve(var5), var3.resolve(var5));
               }

               WorldSnapshotStore458.capture(var3, var2);
               break label52;
            } finally {
               remove(var3);
            }
         }
      }
   }

   static void verify(Path var0) throws IOException {
      if (!WorldSnapshotStore458.exists(var0)) {
         throw new IOException("Alte Weltvorlage fehlt: " + var0);
      }

      Properties var1 = WorldSnapshotStore458.properties(var0.resolve("manifest.properties"));
      HashSet var2 = new HashSet();
      Path var3 = var0.resolve("content");
      WorldPaths574.safe(var3);

      try (Stream var4 = Files.walk(var3)) {
         for (Path var6 : var4.toList()) {
            WorldPaths574.safe(var6);
            if (!Files.isDirectory(var6)) {
               String var7 = var3.relativize(var6).toString().replace(File.separatorChar, '/');
               var2.add(var7);

               try {
                  MessageDigest var8 = MessageDigest.getInstance("SHA-256");

                  try (InputStream var9 = Files.newInputStream(var6)) {
                     byte[] var10 = new byte[65536];

                     int var11;
                     while ((var11 = var9.read(var10)) != -1) {
                        var8.update(var10, 0, var11);
                     }
                  }

                  if (!HexFormat.of().formatHex(var8.digest()).equals(var1.getProperty(var7))) {
                     throw new IOException("Alte Snapshot-Prüfsumme falsch: " + var7);
                  }
               } catch (NoSuchAlgorithmException var15) {
                  throw new IOException(var15);
               }
            }
         }
      }

      if (!var2.equals(var1.stringPropertyNames())) {
         throw new IOException("Alte Snapshot-Dateiliste stimmt nicht überein");
      }
   }

   static void copy(Path var0, Path var1) throws IOException {
      if (Files.exists(var0, LinkOption.NOFOLLOW_LINKS)) {
         WorldPaths574.safe(var0);

         try (Stream var2 = Files.walk(var0)) {
            for (Path var4 : var2.toList()) {
               WorldPaths574.safe(var4);
               Path var5 = var1.resolve(var0.relativize(var4));
               if (Files.isDirectory(var4)) {
                  Files.createDirectories(var5);
               } else {
                  if (!Files.isRegularFile(var4)) {
                     throw new IOException("Ungültige Weltdatei: " + var4);
                  }

                  Files.createDirectories(var5.getParent());
                  Files.copy(var4, var5);
               }
            }
         }
      }
   }

   static void remove(Path var0) throws IOException {
      if (Files.exists(var0, LinkOption.NOFOLLOW_LINKS)) {
         try (Stream var1 = Files.walk(var0)) {
            for (Path var3 : var1.sorted(Comparator.reverseOrder()).toList()) {
               Files.delete(var3);
            }
         }
      }
   }
}
