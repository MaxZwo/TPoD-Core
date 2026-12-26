package de.maxzwo.tpodcore;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public final class Nbt501 {
   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static Nbt501.Root read(byte[] var0) throws IOException {
      InputStream var1 = new ByteArrayInputStream(var0);
      if (var0.length > 1 && (var0[0] & 255) == 31 && (var0[1] & 255) == 139) {
         var1 = new GZIPInputStream(var1);
      }

      Throwable var2 = null;
      Object var3 = null;

      try {
         DataInputStream var4 = new DataInputStream(new BufferedInputStream(var1));

         Nbt501.Root var10000;
         try {
            int var5 = var4.readUnsignedByte();
            if (var5 != 10) {
               throw new IOException("Compound root required");
            }

            String var6 = var4.readUTF();
            var10000 = new Nbt501.Root(var6, readTag(var4, var5, 0));
         } finally {
            if (var4 != null) {
               var4.close();
            }
         }

         return var10000;
      } catch (Throwable var12) {
         if (var2 == null) {
            var2 = var12;
         } else if (var2 != var12) {
            var2.addSuppressed(var12);
         }

         throw var2;
      }
   }

   static int length(DataInputStream var0) throws IOException {
      int var1 = var0.readInt();
      if (var1 >= 0 && var1 <= 16777216) {
         return var1;
      } else {
         throw new IOException("NBT collection too large");
      }
   }

   static Nbt501.Tag readTag(DataInputStream var0, int var1, int var2) throws IOException {
      if (var2 > 128) {
         throw new IOException("NBT nesting too deep");
      }

      return new Nbt501.Tag(var1, switch (var1) {
         case 1 -> var0.readByte();
         case 2 -> var0.readShort();
         case 3 -> var0.readInt();
         case 4 -> var0.readLong();
         case 5 -> var0.readFloat();
         case 6 -> var0.readDouble();
         case 7 -> {
            byte[] var10 = new byte[length(var0)];
            var0.readFully(var10);
            yield var10;
         }
         case 8 -> var0.readUTF();
         case 9 -> {
            int var9 = var0.readUnsignedByte();
            int var13 = length(var0);
            if (var9 == 0 && var13 > 0) {
               throw new IOException("Invalid list");
            }

            ArrayList var14 = new ArrayList(var13);

            for (int var6 = 0; var6 < var13; var6++) {
               var14.add(readTag(var0, var9, var2 + 1));
            }

            yield new Nbt501.Seq(var9, var14);
         }
         case 10 -> {
            LinkedHashMap var8 = new LinkedHashMap();

            int var12;
            while ((var12 = var0.readUnsignedByte()) != 0) {
               String var5 = var0.readUTF();
               var8.put(var5, readTag(var0, var12, var2 + 1));
            }

            yield var8;
         }
         case 11 -> {
            int[] var7 = new int[length(var0)];

            for (int var11 = 0; var11 < var7.length; var11++) {
               var7[var11] = var0.readInt();
            }

            yield var7;
         }
         case 12 -> {
            long[] var3 = new long[length(var0)];

            for (int var4 = 0; var4 < var3.length; var4++) {
               var3[var4] = var0.readLong();
            }

            yield var3;
         }
         default -> throw new IOException("Unknown NBT type " + var1);
      });
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static byte[] write(Nbt501.Root var0) throws IOException {
      ByteArrayOutputStream var1 = new ByteArrayOutputStream();
      Throwable var2 = null;
      Object var3 = null;

      try {
         DataOutputStream var4 = new DataOutputStream(new GZIPOutputStream(var1));

         try {
            var4.writeByte(var0.tag.type);
            var4.writeUTF(var0.name);
            writeTag(var4, var0.tag);
         } finally {
            if (var4 != null) {
               var4.close();
            }
         }
      } catch (Throwable var10) {
         if (var2 == null) {
            var2 = var10;
         } else if (var2 != var10) {
            var2.addSuppressed(var10);
         }

         throw var2;
      }

      return var1.toByteArray();
   }

   public static Map<String, Nbt501.Tag> map(Nbt501.Tag var0) {
      if (var0.type != 10) {
         throw new IllegalArgumentException("Not compound");
      } else {
         return (Map<String, Nbt501.Tag>)var0.value;
      }
   }

   static void writeTag(DataOutputStream var0, Nbt501.Tag var1) throws IOException {
      Object var2 = var1.value;
      switch (var1.type) {
         case 1:
            var0.writeByte(((Number)var2).intValue());
            break;
         case 2:
            var0.writeShort(((Number)var2).intValue());
            break;
         case 3:
            var0.writeInt(((Number)var2).intValue());
            break;
         case 4:
            var0.writeLong(((Number)var2).longValue());
            break;
         case 5:
            var0.writeFloat(((Number)var2).floatValue());
            break;
         case 6:
            var0.writeDouble(((Number)var2).doubleValue());
            break;
         case 7:
            byte[] var12 = (byte[])var2;
            var0.writeInt(var12.length);
            var0.write(var12);
            break;
         case 8:
            var0.writeUTF((String)var2);
            break;
         case 9:
            Nbt501.Seq var11 = (Nbt501.Seq)var2;
            var0.writeByte(var11.type);
            var0.writeInt(var11.values.size());

            for (Nbt501.Tag var15 : var11.values) {
               writeTag(var0, var15);
            }
            break;
         case 10:
            for (Entry var10 : map(var1).entrySet()) {
               var0.writeByte(((Nbt501.Tag)var10.getValue()).type);
               var0.writeUTF((String)var10.getKey());
               writeTag(var0, (Nbt501.Tag)var10.getValue());
            }

            var0.writeByte(0);
            break;
         case 11:
            int[] var9 = (int[])var2;
            var0.writeInt(var9.length);
            int[] var18 = var9;
            int var17 = var9.length;

            for (int var5 = 0; var5 < var17; var5++) {
               int var13 = var18[var5];
               var0.writeInt(var13);
            }
            break;
         case 12:
            long[] var3 = (long[])var2;
            var0.writeInt(var3.length);
            long[] var8 = var3;
            int var7 = var3.length;

            for (int var6 = 0; var6 < var7; var6++) {
               long var4 = var8[var6];
               var0.writeLong(var4);
            }
            break;
         default:
            throw new IOException("Invalid tag");
      }
   }

   public record Root(String name, Nbt501.Tag tag) {
   }

   public record Seq(int type, List<Nbt501.Tag> values) {
   }

   public record Tag(int type, Object value) {
   }
}
