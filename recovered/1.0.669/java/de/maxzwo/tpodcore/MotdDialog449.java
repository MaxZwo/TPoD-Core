package de.maxzwo.tpodcore;

import de.maxzwo.tpodcore.maintenance.MaintenanceExtras;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class MotdDialog449 {
   public static final String PREFIX = "&e⭐ &e&lT&b&lP&e&lo&b&lD #FFD700&lNETZWERK ";
   public static final String HEADER = "&e⭐ &e&lT&b&lP&e&lo&b&lD #FFD700&lNETZWERK &f&o[26.3-26.4.1] &e⭐";
   public static final String VOTE = "&eVote für &a&lTOLLE BELOHNUNGEN &8» &e/vote";
   private static final Map<UUID, MotdDialog449.PendingDelete> pendingDeletes = new HashMap<>();
   private static final long DELETE_DELAY = 750000000L;
   private static final long DELETE_WINDOW = 5000000000L;
   private static final String API = "io.papermc.paper.registry.data.dialog.";

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      return RankCommands.call(var0, var1, var2);
   }

   private static Object stat(String var0, String var1, Object... var2) throws Exception {
      return RankCommands.stat(var0, var1, var2);
   }

   private static Field field(Object var0, String var1) throws Exception {
      Field var2 = var0.getClass().getDeclaredField(var1);
      var2.setAccessible(true);
      return var2;
   }

   private static Object get(Object var0, String var1) throws Exception {
      return field(var0, var1).get(var0);
   }

   private static void set(Object var0, String var1, Object var2) throws Exception {
      field(var0, var1).set(var0, var2);
   }

   private static void save(Object var0) throws Exception {
      Properties var1 = new Properties();
      var1.setProperty("closed", String.valueOf(get(var0, "closed")));
      var1.setProperty("motd.line1", (String)get(var0, "line1"));
      var1.setProperty("motd.line2", (String)get(var0, "line2"));
      var1.setProperty("whitelist", String.join(",", (Set)get(var0, "whitelist")));
      write((File)get(var0, "state"), var1);
   }

   private static File presets(Object var0) throws Exception {
      return new File(((File)get(var0, "state")).getParentFile(), "motd-templates.properties");
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static Properties read(File var0) throws Exception {
      Properties var1 = new Properties();
      if (var0.isFile()) {
         Throwable var2 = null;
         Object var3 = null;

         try {
            FileInputStream var4 = new FileInputStream(var0);

            try {
               var1.load(var4);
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
      }

      return var1;
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static void write(File var0, Properties var1) throws Exception {
      var0.getParentFile().mkdirs();
      File var2 = new File(var0.getParentFile(), var0.getName() + ".tmp");
      Throwable var3 = null;
      Object var4 = null;

      try {
         FileOutputStream var5 = new FileOutputStream(var2);

         try {
            var1.store(var5, "TPoD MOTD");
         } finally {
            if (var5 != null) {
               var5.close();
            }
         }
      } catch (Throwable var11) {
         if (var3 == null) {
            var3 = var11;
         } else if (var3 != var11) {
            var3.addSuppressed(var11);
         }

         throw var3;
      }

      Files.move(var2.toPath(), var0.toPath(), StandardCopyOption.REPLACE_EXISTING);
   }

   public static void init(Object var0) {
      try {
         Properties var1 = read(presets(var0));
         set(var0, "line1", header(var0));
         if ("&eVote für &a&lTOLLE BELOHNUNGEN &8» &e/vote &e⭐".equals(get(var0, "line2"))
            || "&eVote für &a&lTOLLE BELOHNUNGEN &8» &e/VOTE".equals(get(var0, "line2"))
            || "&eVote für &a&lTOLLE BELOHNUNGEN &8» &e/Vote".equals(get(var0, "line2"))) {
            set(var0, "line2", "&eVote für &a&lTOLLE BELOHNUNGEN &8» &e/vote");
         }

         if (!"true".equals(var1.getProperty("initialized"))) {
            set(var0, "line2", "&eVote für &a&lTOLLE BELOHNUNGEN &8» &e/vote");
            save(var0);
            var1.setProperty("initialized", "true");
            write(presets(var0), var1);
         } else {
            save(var0);
         }
      } catch (Exception var2) {
         log(var0, var2);
      }
   }

   private static String version(Object var0) throws Exception {
      return ProtocolGate.range(read(presets(var0)).getProperty("version", "26.3-26.4.1"));
   }

   private static String header(Object var0) throws Exception {
      return "&e⭐ &e&lT&b&lP&e&lo&b&lD #FFD700&lNETZWERK &f&o[" + version(var0) + "] &e⭐";
   }

   private static void versionEditor(Object var0, Object var1) throws Exception {
      Object var2 = button(var0, var1, "&aSpeichern", "&7Versionsbereich der ersten Zeile ändern", var2x -> {
         String var3 = (String)call(var2x, "getText", "version");
         if (var3 != null) {
            var3 = var3.trim();
         }

         if (var3 != null && var3.length() <= 48 && var3.matches("[0-9A-Za-z][0-9A-Za-z. _+/-]*")) {
            Properties var4 = read(presets(var0));
            var4.setProperty("version", var3);
            write(presets(var0), var4);
            set(var0, "line1", header(var0));
            save(var0);
            msg(var1, "&8► &aDer MOTD-Versionsbereich wurde gespeichert.");
            menu(var0, var1, 0);
         } else {
            msg(var1, "&cBitte gib einen gültigen Versionsbereich ein, z. B. 26.3-26.4.1.");
            versionEditor(var0, var1);
         }
      });
      show(
         var1,
         "&e&lVersion ändern",
         List.of(body("&7Ändere den Text in den eckigen Klammern.\n&7Die Klammern werden automatisch ergänzt.")),
         List.of(input("version", "&eVersionsbereich", version(var0), 48)),
         List.of(var2),
         button(var0, var1, "&cAbbrechen", "&7Zurück zur Auswahl", var2x -> menu(var0, var1, 0))
      );
   }

   private static boolean allowed(Object var0) throws Exception {
      return Boolean.TRUE.equals(call(var0, "isOp"))
         || Boolean.TRUE.equals(call(var0, "hasPermission", "tpodcore.maintenance.admin"))
         || Boolean.TRUE.equals(call(var0, "hasPermission", "tpodcore.admin"));
   }

   private static void msg(Object var0, String var1) {
      try {
         call(var0, "sendMessage", var1.replace('&', '§'));
      } catch (Exception var2) {
      }
   }

   private static void log(Object var0, Exception var1) {
      try {
         ((Logger)call(get(var0, "plugin"), "getLogger")).log(Level.WARNING, "MOTD dialog: " + var1, var1);
      } catch (Exception var2) {
      }
   }

   public static boolean command(Object var0, String var1, Object var2, String[] var3) {
      if (!"adminmotd".equals(var1)) {
         return false;
      }

      try {
         if (!allowed(var2)) {
            msg(var2, "&cKeine Berechtigung.");
            return true;
         }

         if (!Class.forName("org.bukkit.entity.Player").isInstance(var2)) {
            msg(var2, "&cBitte öffne /adminmotd als Spieler im Spiel.");
            return true;
         }

         pendingDeletes.remove((UUID)call(var2, "getUniqueId"));
         menu(var0, var2, 0);
      } catch (Exception var5) {
         log(var0, var5);
         msg(var2, "&cDas MOTD-Menü konnte nicht geöffnet werden.");
      }

      return true;
   }

   public static List<String> tab(Object var0, String var1, Object var2, String[] var3) {
      return "adminmotd".equals(var1) ? Collections.emptyList() : MaintenanceExtras.tab(var0, var1, var2, var3);
   }

   private static Object component(String var0) throws Exception {
      return RankCommands.component(MotdColors469.render(var0));
   }

   private static Object button(Object var0, Object var1, String var2, String var3, MotdDialog449.Task var4) throws Exception {
      return button(var0, var1, var2, var3, 300, var4);
   }

   private static Object button(Object var0, Object var1, String var2, String var3, int var4, MotdDialog449.Task var5) throws Exception {
      Object var6 = null;
      if (var5 != null) {
         Object var7 = call(var1, "getUniqueId");
         Class var8 = Class.forName("io.papermc.paper.registry.data.dialog.action.DialogActionCallback");
         Object var9 = ProxyGuard497.create(var8.getClassLoader(), new Class[]{var8}, (var4x, var5x, var6x) -> {
            if (var5x.getName().equals("accept")) {
               Object var7x = var6x[0];
               Object var8x = var6x[1];
               if (Class.forName("org.bukkit.entity.Player").isInstance(var8x) && var7.equals(call(var8x, "getUniqueId"))) {
                  Runnable var9x = () -> {
                     try {
                        if (Boolean.TRUE.equals(call(var1, "isOnline")) && allowed(var1)) {
                           var5.run(var7x);
                        }
                     } catch (Exception var5xx) {
                        log(var0, var5xx);
                        msg(var1, "&cDie MOTD-Aktion konnte nicht ausgeführt werden.");
                     }
                  };
                  call(stat("org.bukkit.Bukkit", "getScheduler"), "runTask", get(var0, "plugin"), var9x);
                  return null;
               } else {
                  return null;
               }
            } else if (var5x.getName().equals("hashCode")) {
               return System.identityHashCode(var4x);
            } else if (var5x.getName().equals("equals")) {
               return var4x == var6x[0] ? true : false;
            } else {
               return var5x.getName().equals("toString") ? "TPoD MOTD callback" : null;
            }
         });
         Object var10 = stat("net.kyori.adventure.text.event.ClickCallback$Options", "builder");
         call(var10, "uses", 1);
         call(var10, "lifetime", Duration.ofMinutes(10L));
         var6 = stat("io.papermc.paper.registry.data.dialog.action.DialogAction", "customClick", var9, call(var10, "build"));
      }

      return stat("io.papermc.paper.registry.data.dialog.ActionButton", "create", component(var2), component(var3), var4, var6);
   }

   private static void show(Object var0, String var1, List<Object> var2, List<Object> var3, List<Object> var4, Object var5) throws Exception {
      showColumns(var0, var1, var2, var3, var4, var5, 1);
   }

   private static void showColumns(Object var0, String var1, List<Object> var2, List<Object> var3, List<Object> var4, Object var5, int var6) throws Exception {
      Enum var7 = Enum.valueOf((Class<Enum>)Class.forName("io.papermc.paper.registry.data.dialog.DialogBase$DialogAfterAction"), var6 == 2 ? "NONE" : "CLOSE");
      Object var8 = stat("io.papermc.paper.registry.data.dialog.DialogBase", "create", component(var1), null, true, false, var7, var2, var3);
      Object var9 = stat("io.papermc.paper.registry.data.dialog.type.DialogType", "multiAction", var4, var5, var6);
      Consumer var10 = var2x -> {
         try {
            Object var3x = call(var2x, "empty");
            call(var3x, "base", var8);
            call(var3x, "type", var9);
         } catch (Exception var4x) {
            throw new RuntimeException(var4x);
         }
      };
      call(var0, "showDialog", stat("io.papermc.paper.dialog.Dialog", "create", var10));
   }

   private static Object body(String var0) throws Exception {
      return stat("io.papermc.paper.registry.data.dialog.body.DialogBody", "plainMessage", component(var0), 400);
   }

   private static List<String> visibleIds(Properties var0) {
      List var1 = templateIds(var0);
      if (!Boolean.parseBoolean(var0.getProperty("vote.hidden", "false"))) {
         var1.add(0, "vote");
      }

      return var1;
   }

   private static void menu(Object var0, Object var1, int var2) throws Exception {
      Properties var3 = read(presets(var0));
      List var4 = visibleIds(var3);
      int var5 = Math.max(0, Math.min(var2, Math.max(0, (var4.size() - 1) / 6)));
      ArrayList var6 = new ArrayList();
      var6.add(button(var0, var1, "&eVersion ändern", "&7Versionsbereich bearbeiten", 220, var2x -> versionEditor(var0, var1)));
      var6.add(stat("io.papermc.paper.registry.data.dialog.ActionButton", "create", component(""), null, 1, null));
      int var7 = var5 * 6;
      int var8 = Math.min(var4.size(), var7 + 6);

      for (int var9 = var7; var9 < var8; var9++) {
         String var10 = (String)var4.get(var9);
         String var11 = var10.equals("vote") ? "&eVote für &a&lTOLLE BELOHNUNGEN &8» &e/vote" : var3.getProperty(var10 + ".text");
         String var12 = var10.equals("vote") ? "&e/vote" : "&b" + var3.getProperty(var10 + ".name", "Eigene MOTD");
         var6.add(button(var0, var1, var12, var11, 220, var3x -> activate(var0, var1, var11)));
         var6.add(button(var0, var1, "&c\ud83d\uddd1", "&cLöschen", 20, var4x -> trashClick(var0, var1, var10, var5)));
      }

      if (var5 > 0) {
         var6.add(button(var0, var1, "&7Vorherige Seite", "&7Zurückblättern", 220, var3x -> menu(var0, var1, var5 - 1)));
         var6.add(button(var0, var1, "&7◀", "&7Vorherige Seite", 20, var3x -> menu(var0, var1, var5 - 1)));
      }

      if (var8 < var4.size()) {
         var6.add(button(var0, var1, "&7Nächste Seite", "&7Weitere Vorlagen", 220, var3x -> menu(var0, var1, var5 + 1)));
         var6.add(button(var0, var1, "&7▶", "&7Nächste Seite", 20, var3x -> menu(var0, var1, var5 + 1)));
      }

      var6.add(button(var0, var1, "&aNeue MOTD erstellen", "&7Eigene zweite Zeile schreiben und speichern", 220, var2x -> editor(var0, var1)));
      var6.add(stat("io.papermc.paper.registry.data.dialog.ActionButton", "create", component(""), null, 1, null));
      showColumns(
         var1,
         "&e&lMOTD Verwalten",
         List.of(body("&7Feste erste Zeile:\n" + header(var0)), body("&7Aktuelle zweite Zeile:\n" + get(var0, "line2"))),
         List.of(),
         var6,
         button(var0, var1, "&cSchließen", "&7Menü schließen", 244, var1x -> {
            pendingDeletes.remove((UUID)call(var1, "getUniqueId"));
            call(var1, "closeDialog");
         }),
         2
      );
   }

   private static void trashClick(Object var0, Object var1, String var2, int var3) throws Exception {
      if (deleteReady((UUID)call(var1, "getUniqueId"), var2, System.nanoTime()) && deleteTemplate(var0, var2)) {
         msg(var1, "&8► &aDie MOTD-Vorlage wurde gelöscht.");
      }

      menu(var0, var1, var3);
   }

   private static List<String> templateIds(Properties var0) {
      ArrayList var1 = new ArrayList();

      for (String var2 : var0.stringPropertyNames()) {
         if (var2.startsWith("custom.") && var2.endsWith(".text")) {
            var1.add(var2.substring(0, var2.length() - 5));
         }
      }

      Collections.sort(var1);
      return var1;
   }

   private static String fallback(Properties var0) {
      if (!Boolean.parseBoolean(var0.getProperty("vote.hidden", "false"))) {
         return "&eVote für &a&lTOLLE BELOHNUNGEN &8» &e/vote";
      }

      List var1 = templateIds(var0);
      return var1.isEmpty() ? "" : var0.getProperty((String)var1.get(0) + ".text", "");
   }

   private static boolean deleteTemplate(Object var0, String var1) throws Exception {
      Properties var2 = read(presets(var0));
      String var3;
      if ("vote".equals(var1)) {
         if (Boolean.parseBoolean(var2.getProperty("vote.hidden", "false"))) {
            return false;
         }

         var3 = "&eVote für &a&lTOLLE BELOHNUNGEN &8» &e/vote";
         var2.setProperty("vote.hidden", "true");
      } else {
         if (var1 == null || !var1.startsWith("custom.") || !var2.containsKey(var1 + ".text")) {
            return false;
         }

         var3 = var2.getProperty(var1 + ".text");
         var2.remove(var1 + ".text");
         var2.remove(var1 + ".name");
      }

      write(presets(var0), var2);
      if (var3.equals(get(var0, "line2"))) {
         set(var0, "line1", header(var0));
         set(var0, "line2", fallback(var2));
         save(var0);
      }

      return true;
   }

   private static boolean deleteReady(UUID var0, String var1, long var2) {
      MotdDialog449.PendingDelete var4 = pendingDeletes.get(var0);
      if (var4 == null || !var4.id().equals(var1) || var2 - var4.time() > 5000000000L) {
         pendingDeletes.put(var0, new MotdDialog449.PendingDelete(var1, var2));
         return false;
      }

      if (var2 - var4.time() < 750000000L) {
         return false;
      }

      pendingDeletes.remove(var0);
      return true;
   }

   private static Object input(String var0, String var1, String var2, int var3) throws Exception {
      return stat("io.papermc.paper.registry.data.dialog.input.DialogInput", "text", var0, 400, component(var1), true, var2, var3, null);
   }

   private static void editor(Object var0, Object var1) throws Exception {
      Object var2 = button(
         var0,
         var1,
         "&aSpeichern und aktivieren",
         "&7Als Vorlage speichern und sofort verwenden",
         var2x -> {
            String var3 = (String)call(var2x, "getText", "name");
            String var4 = (String)call(var2x, "getText", "line2");
            if (var3 != null
               && !var3.isBlank()
               && var4 != null
               && !var4.isBlank()
               && var3.length() <= 48
               && var4.length() <= 256
               && !var4.contains("\n")
               && !var4.contains("\r")) {
               Properties var5 = read(presets(var0));
               String var6 = "custom." + UUID.randomUUID();
               var5.setProperty(var6 + ".name", var3.trim());
               var5.setProperty(var6 + ".text", var4.trim());
               write(presets(var0), var5);
               activate(var0, var1, var4.trim());
            } else {
               msg(var1, "&cBitte gib einen Namen und eine gültige zweite Zeile ein.");
               editor(var0, var1);
            }
         }
      );
      show(
         var1,
         "&6&lNeue MOTD erstellen",
         List.of(
            body("&7Die erste Zeile bleibt immer:\n" + header(var0)), body("&7Schreibe deine zweite Zeile.\n&7Farbcodes und Hexfarben werden unterstützt.")
         ),
         List.of(input("name", "&eName der Vorlage", "", 48), input("line2", "&eZweite MOTD-Zeile (mit Farbcodes)", "", 256)),
         List.of(var2),
         button(var0, var1, "&cAbbrechen", "&7Zurück zur Auswahl", var2x -> menu(var0, var1, 0))
      );
   }

   private static void activate(Object var0, Object var1, String var2) throws Exception {
      pendingDeletes.remove((UUID)call(var1, "getUniqueId"));
      Object var3 = get(var0, "line2");
      set(var0, "line1", header(var0));
      set(var0, "line2", var2);

      try {
         save(var0);
      } catch (Exception var5) {
         set(var0, "line2", var3);
         throw var5;
      }

      msg(var1, "&8► &aDie MOTD wurde gespeichert und aktiviert.");
      menu(var0, var1, 0);
   }

   private record PendingDelete(String id, long time) {
   }

   private interface Task {
      void run(Object var1) throws Exception;
   }
}
