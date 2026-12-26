package de.maxzwo.tpodcore;

import java.io.IOException;
import java.io.InputStream;

final class RuntimeFix238$LegacyLoader extends ClassLoader {
   private final String prefix;

   RuntimeFix238$LegacyLoader(ClassLoader var1, String var2) {
      super(var1);
      this.prefix = var2;
   }

   @Override
   protected Class<?> loadClass(String var1, boolean var2) throws ClassNotFoundException {
      synchronized (this.getClassLoadingLock(var1)) {
         Class var4 = this.findLoadedClass(var1);
         if (var4 == null) {
            if (!var1.equals(this.prefix) && !var1.startsWith(this.prefix + "$")) {
               var4 = super.loadClass(var1, false);
            } else {
               try {
                  var4 = this.findClass(var1);
               } catch (ClassNotFoundException var7) {
                  var4 = super.loadClass(var1, false);
               }
            }
         }

         if (var2) {
            this.resolveClass(var4);
         }

         return var4;
      }
   }

   @Override
   protected Class<?> findClass(String var1) throws ClassNotFoundException {
      String var2 = "/legacy/" + var1.substring(var1.lastIndexOf(46) + 1) + ".clazz";

      try (InputStream var3 = RuntimeFix238.class.getResourceAsStream(var2)) {
         if (var3 == null) {
            throw new ClassNotFoundException(var1);
         }

         byte[] var4 = var3.readAllBytes();
         return this.defineClass(var1, var4, 0, var4.length);
      } catch (IOException var8) {
         throw new ClassNotFoundException(var1, var8);
      }
   }
}
