package de.maxzwo.tpodcore;

import java.util.HashSet;
import java.util.Set;

final class DiscordRoles640 {
   static DiscordRoles640.Delta plan(Set<String> var0, Set<String> var1, Set<String> var2) {
      HashSet var3 = new HashSet(var2);
      var3.retainAll(var1);
      var3.removeAll(var0);
      HashSet var4 = new HashSet(var0);
      var4.retainAll(var1);
      var4.removeAll(var2);
      return new DiscordRoles640.Delta(Set.copyOf(var3), Set.copyOf(var4));
   }

   record Delta(Set<String> add, Set<String> remove) {
   }
}
