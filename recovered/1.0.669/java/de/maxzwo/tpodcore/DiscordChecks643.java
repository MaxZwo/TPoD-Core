package de.maxzwo.tpodcore;

import github.scarsz.discordsrv.dependencies.jda.api.Permission;
import github.scarsz.discordsrv.dependencies.jda.api.entities.Guild;
import github.scarsz.discordsrv.dependencies.jda.api.entities.Member;
import github.scarsz.discordsrv.dependencies.jda.api.entities.Role;
import github.scarsz.discordsrv.dependencies.jda.api.entities.TextChannel;
import java.util.ArrayList;
import java.util.Map;
import java.util.Map.Entry;

final class DiscordChecks643 {
   static String verification(Guild var0, TextChannel var1, Role var2, String var3, String var4) {
      ArrayList var5 = new ArrayList();
      Member var6 = var0.getSelfMember();
      if (var1 == null) {
         var5.add("Verifizierungskanal " + var3 + " fehlt auf diesem Discord");
      }

      if (var2 == null) {
         var5.add("Verifiziert-Rolle " + var4 + " fehlt auf diesem Discord");
      } else if (var2.isPublicRole() || var2.isManaged()) {
         var5.add("Verifiziert muss eine normale eigene Rolle sein");
      } else if (!var6.canInteract(var2)) {
         var5.add("Bot-Rolle muss über Verifiziert stehen");
      }

      if (!var6.hasPermission(new Permission[]{Permission.MANAGE_ROLES})) {
         var5.add("Bot benötigt Rollen verwalten");
      }

      if (var1 != null) {
         for (Entry var8 : Map.of(
               Permission.VIEW_CHANNEL,
               "Kanal ansehen",
               Permission.MESSAGE_READ,
               "Nachrichtenverlauf anzeigen",
               Permission.MESSAGE_WRITE,
               "Nachrichten senden",
               Permission.MESSAGE_MANAGE,
               "Nachrichten verwalten",
               Permission.MESSAGE_EMBED_LINKS,
               "Links einbetten"
            )
            .entrySet()) {
            if (!var6.hasPermission(var1, new Permission[]{(Permission)var8.getKey()})) {
               var5.add("im Verifizierungskanal fehlt " + (String)var8.getValue());
            }
         }
      }

      return String.join("; ", var5);
   }
}
