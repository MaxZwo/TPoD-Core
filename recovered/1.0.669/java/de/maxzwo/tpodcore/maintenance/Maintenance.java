package de.maxzwo.tpodcore.maintenance;

import de.maxzwo.tpodcore.FriendChat482;
import de.maxzwo.tpodcore.GuiSkin490;
import de.maxzwo.tpodcore.MotdDialog449;
import de.maxzwo.tpodcore.ProxyGuard497;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.function.Consumer;

public final class Maintenance {
   private final Object plugin;
   private final ClassLoader loader;
   private final Set<String> whitelist = new HashSet<>();
   private boolean closed = false;
   private boolean counting = false;
   private int seconds = 0;
   private String line1 = "&b&lTPoD &8» &fMinecraft Netzwerk";
   private String line2 = "&7Willkommen auf unserem Netzwerk!";
   private final File state;

   private Maintenance(Object var1) throws Exception {
      this.plugin = var1;
      this.loader = var1.getClass().getClassLoader();
      this.state = new File((File)call(var1, "getDataFolder"), "maintenance.properties");
      this.load();
      MotdDialog449.init(this);
   }

   private Class<?> cls(String var1) throws Exception {
      return Class.forName(var1, true, this.loader);
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);

      for (Method var6 : var0.getClass().getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length) {
            try {
               return GuiSkin490.invoke(var6, var0, var2);
            } catch (IllegalArgumentException var8) {
            }
         }
      }

      throw new NoSuchMethodException(var1);
   }

   private Object bukkit(String var1, Object... var2) throws Exception {
      Class var3 = this.cls("org.bukkit.Bukkit");

      for (Method var7 : var3.getMethods()) {
         if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length) {
            try {
               return GuiSkin490.invoke(var7, null, var2);
            } catch (IllegalArgumentException var9) {
            }
         }
      }

      throw new NoSuchMethodException(var1);
   }

   private String color(String var1) {
      return var1.replace('&', '§');
   }

   private void load() {
      try {
         Properties var1 = new Properties();
         if (this.state.isFile()) {
            try (FileInputStream var2 = new FileInputStream(this.state)) {
               var1.load(var2);
            }
         }

         this.closed = Boolean.parseBoolean(var1.getProperty("closed", "false"));
         this.line1 = var1.getProperty("motd.line1", this.line1);
         this.line2 = var1.getProperty("motd.line2", this.line2);
         String var10 = var1.getProperty("whitelist", "");

         for (String var6 : var10.split(",")) {
            if (!var6.isBlank()) {
               this.whitelist.add(var6.toLowerCase(Locale.ROOT));
            }
         }
      } catch (Exception var9) {
      }
   }

   private void save() {
      try {
         this.state.getParentFile().mkdirs();
         Properties var1 = new Properties();
         var1.setProperty("closed", String.valueOf(this.closed));
         var1.setProperty("motd.line1", this.line1);
         var1.setProperty("motd.line2", this.line2);
         var1.setProperty("whitelist", String.join(",", this.whitelist));

         try (FileOutputStream var2 = new FileOutputStream(this.state)) {
            var1.store(var2, "TPoD-Core maintenance");
         }
      } catch (Exception var7) {
         var7.printStackTrace();
      }
   }

   private boolean allowed(Object var1) {
      try {
         if ((Boolean)call(var1, "hasPermission", "tpodcore.maintenance.bypass")) {
            return true;
         }

         if ((Boolean)call(var1, "hasPermission", "group.inhaber")) {
            return true;
         }

         Object var2 = call(var1, "getName");
         return this.isInhaber(var1) ? true : this.whitelist.contains(String.valueOf(var2).toLowerCase(Locale.ROOT));
      } catch (Exception var3) {
         return false;
      }
   }

   private boolean isInhaber(Object var1) {
      try {
         Class var2 = this.cls("net.luckperms.api.LuckPermsProvider");
         Object var3 = GuiSkin490.invoke(var2.getMethod("get"), null, new Object[0]);
         Object var4 = call(var3, "getUserManager");
         Object var5 = call(var1, "getUniqueId");
         Object var6 = call(var4, "getUser", var5);
         return var6 != null && "inhaber".equalsIgnoreCase(String.valueOf(call(var6, "getPrimaryGroup")));
      } catch (Exception var7) {
         return false;
      }
   }

   private String kick() {
      return MaintenanceExtras.kick();
   }

   private void eject() {
      try {
         for (Object var2 : (Collection)this.bukkit("getOnlinePlayers")) {
            if (!this.allowed(var2)) {
               call(var2, "kickPlayer", this.kick());
            }
         }
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   private void tick() {
      if (this.counting) {
         this.seconds--;
         MaintenanceExtras.countdown(this, this.seconds);
         if (this.seconds == 30) {
            String var10001 = "";
         }

         if (this.seconds <= 0) {
            this.counting = false;
            this.closed = true;
            this.save();
            this.eject();
         }
      }
   }

   private void broadcast(String var1) {
      try {
         this.bukkit("broadcastMessage", this.color(var1));
      } catch (Exception var3) {
      }
   }

   private void message(Object var1, String var2) {
      try {
         call(var1, "sendMessage", this.color(var2));
      } catch (Exception var4) {
      }
   }

   private boolean admin(Object var1) {
      try {
         return (Boolean)call(var1, "hasPermission", "tpodcore.maintenance.admin") || (Boolean)call(var1, "isOp");
      } catch (Exception var3) {
         return false;
      }
   }

   private void command(String var1, Object var2, String[] var3) {
      if (!MotdDialog449.command(this, var1, var2, var3)) {
         if (!this.admin(var2)) {
            this.message(var2, "&cKeine Berechtigung.");
         } else if (var1.equals("adminserverneustart")) {
            if (var3.length == 1 && var3[0].equalsIgnoreCase("open")) {
               this.counting = false;
               this.closed = false;
               this.save();
               this.message(var2, "&aWartungsmodus deaktiviert.");
            } else {
               if (var3.length == 2 && var3[0].equalsIgnoreCase("close")) {
                  try {
                     int var7 = Integer.parseInt(var3[1]);
                     if (var7 >= 1 && var7 <= 15) {
                        this.seconds = var7 * 60;
                        this.counting = true;
                        MaintenanceExtras.start(this);
                        this.message(var2, "&aWartungs-Countdown gestartet: &e" + var7 + " Minute(n)&a.");
                        return;
                     }

                     throw new NumberFormatException();
                  } catch (NumberFormatException var5) {
                  }
               }

               this.message(var2, "&c/adminserverneustart close <1-15> &7oder &c/adminserverneustart open");
            }
         } else if (var1.equals("adminwhitelist")) {
            if (var3.length == 1 && var3[0].equalsIgnoreCase("list")) {
               this.message(var2, "&eAdmin-Whitelist: &f" + String.join(", ", this.whitelist));
            } else {
               if (var3.length == 2) {
                  String var6 = var3[1].toLowerCase(Locale.ROOT);
                  if (var3[0].equalsIgnoreCase("add")) {
                     this.whitelist.add(var6);
                     this.save();
                     this.message(var2, "&aHinzugefuegt: &e" + var6);
                     return;
                  }

                  if (var3[0].equalsIgnoreCase("remove")) {
                     this.whitelist.remove(var6);
                     this.save();
                     this.message(var2, "&cEntfernt: &e" + var6);
                     return;
                  }
               }

               this.message(var2, "&c/adminwhitelist <add|remove|list> [Spieler]");
            }
         } else {
            if (var1.equals("adminmotd")) {
               if (var3.length >= 2 && (var3[0].equals("1") || var3[0].equals("2"))) {
                  String var4 = String.join(" ", Arrays.copyOfRange(var3, 1, var3.length));
                  if (var3[0].equals("1")) {
                     this.line1 = var4;
                  } else {
                     this.line2 = var4;
                  }

                  this.save();
                  this.message(var2, "&aMOTD-Zeile " + var3[0] + " aktualisiert.");
                  return;
               }

               this.message(var2, "&e/adminmotd 1 <Text> &7oder &e/adminmotd 2 <Text>");
            }
         }
      }
   }

   private Object proxy(String var1, InvocationHandler var2) throws Exception {
      return ProxyGuard497.create(this.loader, new Class[]{this.cls(var1)}, var2);
   }

   private void registerCommand(String var1) throws Exception {
      Object var2 = call(this.plugin, "getCommand", var1);
      if (var2 != null) {
         Object var3 = this.proxy("org.bukkit.command.CommandExecutor", (var2x, var3x, var4) -> {
            if (var3x.getName().equals("onCommand")) {
               this.command(var1, var4[0], (String[])var4[3]);
               return true;
            } else {
               return var3x.getName().equals("onTabComplete") ? MotdDialog449.tab(this, var1, var4[0], (String[])var4[3]) : null;
            }
         });
         call(var2, "setExecutor", var3);
         call(var2, "setTabCompleter", this.proxy("org.bukkit.command.TabCompleter", (var2x, var3x, var4) -> {
            if (var3x.getName().equals("onCommand")) {
               this.command(var1, var4[0], (String[])var4[3]);
               return true;
            } else {
               return var3x.getName().equals("onTabComplete") ? MotdDialog449.tab(this, var1, var4[0], (String[])var4[3]) : null;
            }
         }));
      }
   }

   private void registerEvent(String var1, Consumer<Object> var2) throws Exception {
      Object var3 = this.bukkit("getPluginManager");
      Object var4 = this.proxy("org.bukkit.event.Listener", (var0, var1x, var2x) -> null);
      Object var5 = this.proxy("org.bukkit.plugin.EventExecutor", (var1x, var2x, var3x) -> {
         if (var2x.getName().equals("execute")) {
            var2.accept(var3x[1]);
         }

         return null;
      });
      Class var6 = this.cls("org.bukkit.event.EventPriority");
      Enum var7 = Enum.valueOf(var6, "NORMAL");
      Method var8 = var3.getClass()
         .getMethod(
            "registerEvent",
            Class.class,
            this.cls("org.bukkit.event.Listener"),
            var6,
            this.cls("org.bukkit.plugin.EventExecutor"),
            this.cls("org.bukkit.plugin.Plugin"),
            boolean.class
         );
      GuiSkin490.invoke(var8, var3, new Object[]{this.cls(var1), var4, var7, var5, this.plugin, false});
   }

   private void ping(Object var1) {
      MaintenanceExtras.ping(this, var1);
   }

   private void join(Object var1) {
      if (!MaintenanceGate.blockJoin(this, var1)) {
         if (this.closed) {
            try {
               Object var2 = call(var1, "getPlayer");
               if (this.allowed(var2)) {
                  return;
               }

               Class var3 = this.cls("org.bukkit.event.player.PlayerLoginEvent$Result");
               Enum var4 = Enum.valueOf(var3, "KICK_OTHER");
               call(var1, "disallow", var4, MaintenanceExtras.kickJoin(this));
            } catch (Exception var5) {
               var5.printStackTrace();
            }
         }
      }
   }

   public static void install(Object var0) {
      try {
         Maintenance var1 = new Maintenance(var0);
         var1.registerCommand("adminserverneustart");
         var1.registerCommand("adminwhitelist");
         var1.registerCommand("adminmotd");
         var1.registerEvent("org.bukkit.event.server.ServerListPingEvent", var1::ping);
         var1.registerEvent("org.bukkit.event.player.PlayerLoginEvent", var1::join);
         Object var2 = var1.bukkit("getScheduler");
         call(var2, "runTaskTimer", var0, var1::tick, 20L, 20L);
         if (var1.closed) {
            var1.eject();
         }
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }
}
