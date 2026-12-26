/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.maxzwo.tpodcore.CrateEngine556
 *  de.maxzwo.tpodcore.CrateEngine556$Type
 *  de.maxzwo.tpodcore.ItemText584
 *  de.maxzwo.tpodcore.LuxuryAccounts582
 *  de.maxzwo.tpodcore.Pets608
 *  de.maxzwo.tpodcore.PremiumShop621
 *  de.maxzwo.tpodcore.ProxyGuard497
 *  de.maxzwo.tpodcore.Settings503
 *  de.maxzwo.tpodcore.SpecialRewards576
 *  net.kyori.adventure.key.Key
 *  net.kyori.adventure.text.Component
 *  net.kyori.adventure.text.TextComponent
 *  net.kyori.adventure.text.format.TextDecoration
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.NamespacedKey
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event$Result
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.HandlerList
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.inventory.EquipmentSlot
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.persistence.PersistentDataType
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package de.maxzwo.tpodcore;

import de.maxzwo.tpodcore.CrateEngine556;
import de.maxzwo.tpodcore.ItemText584;
import de.maxzwo.tpodcore.LuxuryAccounts582;
import de.maxzwo.tpodcore.MiniMe620;
import de.maxzwo.tpodcore.Pets608;
import de.maxzwo.tpodcore.PremiumShop621;
import de.maxzwo.tpodcore.ProxyGuard497;
import de.maxzwo.tpodcore.Settings503;
import de.maxzwo.tpodcore.SpecialRewards576;
import java.io.File;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class MiniSkin625
implements Listener {
    static final String ID = "minime_skin_choice";
    static final List<String> CHOICES = List.of("jotebu", "maxzwo", "bella1904");
    static JavaPlugin plugin;
    static MiniSkin625 listener;
    static Path path;
    static YamlConfiguration data;
    static final Map<UUID, Session> sessions;

    static String root(UUID uUID) {
        return "players." + String.valueOf(uUID) + ".unlocked";
    }

    static String pending(UUID uUID) {
        return "pending." + String.valueOf(uUID) + ".";
    }

    static boolean owned(UUID uUID, String string) {
        return string.equals("steve") || CHOICES.contains(string) && data != null && data.getStringList(MiniSkin625.root(uUID)).contains(string);
    }

    static String name(String string) {
        return switch (string) {
            case "bella1904" -> "Bella1904";
            case "jotebu" -> "Jotebu";
            case "maxzwo" -> "MaxZwo";
            default -> "Steve";
        };
    }

    static String color(String string) {
        return string.equals("bella1904") ? "&c" : "&3";
    }

    static void save() throws Exception {
        LuxuryAccounts582.atomic((YamlConfiguration)data, (Path)path);
    }

    static ItemStack item() {
        ItemStack itemStack = new ItemStack(Material.PAPER);
        ItemMeta itemMeta = itemStack.getItemMeta();
        Component component = Pets608.text((String)"&f&kI&r ").append(PremiumShop621.text((String)PremiumShop621.gradient((String)"MiniMe Skin Auswahl", (int)0xFFAA33, (int)16738816)).decorate(TextDecoration.BOLD)).append(Pets608.text((String)" &f&kI&r"));
        ItemText584.name((ItemMeta)itemMeta, (Component)component);
        itemMeta.lore(List.of(Pets608.text((String)"&8\u25ba &fMit diesem Item kannst du einen"), Pets608.text((String)"  &bMiniMe Skin &fausw\u00e4hlen.")));
        itemMeta.setItemModel(NamespacedKey.minecraft((String)"tpod/special/mini_skin_choice"));
        itemMeta.getPersistentDataContainer().set(SpecialRewards576.TYPE, PersistentDataType.STRING, (Object)ID);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    static boolean voucher(ItemStack itemStack) {
        return itemStack != null && !itemStack.getType().isAir() && itemStack.getAmount() > 0 && ID.equals(SpecialRewards576.kind((ItemStack)itemStack));
    }

    public static List<String> extendCatalog(List<String> list) {
        ArrayList<String> arrayList = new ArrayList<String>();
        boolean bl = false;
        List<String> list2 = List.of("high_heels", ID, "shadow_lance");
        for (String string : list) {
            if (list2.contains(string)) {
                if (bl) continue;
                for (String string2 : list2) {
                    if (!string2.equals(ID) && !list.contains(string2)) continue;
                    arrayList.add(string2);
                }
                bl = true;
                continue;
            }
            arrayList.add(string);
        }
        if (!bl) {
            arrayList.add(ID);
        }
        return List.copyOf(arrayList);
    }

    static Session begin(Player player, int n) {
        if (data.contains("pending." + String.valueOf(player.getUniqueId()))) {
            Pets608.no((Player)player);
            return null;
        }
        ItemStack itemStack = player.getInventory().getItem(n);
        if (!MiniSkin625.voucher(itemStack)) {
            return null;
        }
        Session session = new Session(UUID.randomUUID(), n, itemStack.asOne(), System.currentTimeMillis() + 300000L);
        sessions.put(player.getUniqueId(), session);
        return session;
    }

    static Component choiceLabel(String string, boolean bl) {
        Component component = MiniMe620.face(string);
        return ((TextComponent)((TextComponent)((TextComponent)Component.empty().font(Key.key((String)"minecraft:default"))).append(component)).append((Component)Component.space())).append(Pets608.text((String)(MiniSkin625.color(string) + MiniSkin625.name(string))));
    }

    static Object dialog(Player player, Session session) throws Exception {
        Object object2;
        ArrayList<Object> arrayList = new ArrayList<Object>();
        for (String object22 : CHOICES) {
            boolean object7 = MiniSkin625.owned(player.getUniqueId(), object22);
            object2 = MiniMe620.face(object22);
            Component component = MiniSkin625.choiceLabel(object22, object7);
            Object object4 = null;
            if (!object7) {
                Class<?> clazz = Class.forName("io.papermc.paper.registry.data.dialog.action.DialogActionCallback");
                Object object5 = ProxyGuard497.create((ClassLoader)clazz.getClassLoader(), (Class[])new Class[]{clazz}, (object, method, objectArray) -> {
                    if (method.getName().equals("accept")) {
                        Player player2;
                        Object object2;
                        if (plugin != null && plugin.isEnabled() && (object2 = objectArray[1]) instanceof Player && (player2 = (Player)object2).getUniqueId().equals(player.getUniqueId())) {
                            SpecialRewards576.later(() -> MiniSkin625.redeem(player2, session.token(), object22));
                        }
                        return null;
                    }
                    return switch (method.getName()) {
                        case "hashCode" -> System.identityHashCode(object);
                        case "equals" -> object == objectArray[0];
                        default -> "TPoD MiniMe skin selection";
                    };
                });
                Object object6 = Settings503.stat((String)"net.kyori.adventure.text.event.ClickCallback$Options", (String)"builder", (Object[])new Object[0]);
                Settings503.call((Object)object6, (String)"uses", (Object[])new Object[]{1});
                Settings503.call((Object)object6, (String)"lifetime", (Object[])new Object[]{Duration.ofMinutes(5L)});
                object4 = Settings503.stat((String)"io.papermc.paper.registry.data.dialog.action.DialogAction", (String)"customClick", (Object[])new Object[]{object5, Settings503.call((Object)object6, (String)"build", (Object[])new Object[0])});
            }
            arrayList.add(Settings503.stat((String)"io.papermc.paper.registry.data.dialog.ActionButton", (String)"create", (Object[])new Object[]{component, Pets608.text((String)(object7 ? "&cBereits freigeschaltet" : "&bKlicke, um diesen MiniMe-Skin freizuschalten.")), 220, object4}));
        }
        Iterator<String> iterator = Enum.valueOf(Class.forName("io.papermc.paper.registry.data.dialog.DialogBase$DialogAfterAction"), "CLOSE");
        Object object7 = Settings503.stat((String)"io.papermc.paper.registry.data.dialog.DialogBase", (String)"create", (Object[])new Object[]{Pets608.text((String)"&fW\u00e4hle einen Skin aus..."), null, true, false, iterator, List.of(), List.of()});
        Object object8 = Settings503.stat((String)"io.papermc.paper.registry.data.dialog.type.DialogType", (String)"multiAction", (Object[])new Object[]{arrayList, Settings503.stat((String)"io.papermc.paper.registry.data.dialog.ActionButton", (String)"create", (Object[])new Object[]{Pets608.text((String)"&7Abbrechen"), Pets608.text((String)"&7Auswahl schlie\u00dfen."), 150, null}), 2});
        object2 = object3 -> {
            try {
                Object object4 = Settings503.call((Object)object3, (String)"empty", (Object[])new Object[0]);
                Settings503.call((Object)object4, (String)"base", (Object[])new Object[]{object22});
                Settings503.call((Object)object4, (String)"type", (Object[])new Object[]{object7});
            }
            catch (Exception exception) {
                throw new IllegalStateException(exception);
            }
        };
        return Settings503.stat((String)"io.papermc.paper.dialog.Dialog", (String)"create", (Object[])new Object[]{object2});
    }

    static void open(Player player, int n) throws Exception {
        Session session = MiniSkin625.begin(player, n);
        if (session != null) {
            Settings503.call((Object)player, (String)"showDialog", (Object[])new Object[]{MiniSkin625.dialog(player, session)});
        }
    }

    static boolean redeem(Player player, UUID uUID, String string) throws Exception {
        Session session = sessions.get(player.getUniqueId());
        if (!(session != null && session.token().equals(uUID) && session.until() >= System.currentTimeMillis() && player.isOnline() && CHOICES.contains(string))) {
            return false;
        }
        if (MiniSkin625.owned(player.getUniqueId(), string)) {
            Pets608.no((Player)player);
            return false;
        }
        ItemStack itemStack = player.getInventory().getItem(session.slot());
        if (!MiniSkin625.voucher(itemStack) || !itemStack.isSimilar(session.sample())) {
            sessions.remove(player.getUniqueId(), session);
            Pets608.no((Player)player);
            return false;
        }
        if (data.contains("pending." + String.valueOf(player.getUniqueId()))) {
            return false;
        }
        sessions.remove(player.getUniqueId(), session);
        String string2 = MiniSkin625.pending(player.getUniqueId());
        data.set(string2 + "skin", (Object)string);
        data.set(string2 + "slot", (Object)session.slot());
        data.set(string2 + "before-amount", (Object)itemStack.getAmount());
        data.set(string2 + "sample", (Object)session.sample());
        try {
            MiniSkin625.save();
        }
        catch (Exception exception) {
            data.set("pending." + String.valueOf(player.getUniqueId()), null);
            throw exception;
        }
        MiniSkin625.finish(player, true);
        return true;
    }

    static void finish(Player player, boolean bl) throws Exception {
        ArrayList arrayList;
        ArrayList<String> arrayList2;
        boolean bl2;
        ItemStack itemStack;
        UUID uUID = player.getUniqueId();
        String string = MiniSkin625.pending(uUID);
        String string2 = data.getString(string + "skin", "");
        if (!CHOICES.contains(string2)) {
            throw new IllegalStateException("Ung\u00fcltige MiniMe-Freischaltung");
        }
        int n = data.getInt(string + "slot", -1);
        int n2 = data.getInt(string + "before-amount", 0);
        ItemStack itemStack2 = data.getItemStack(string + "sample");
        ItemStack itemStack3 = itemStack = n >= 0 && n <= 40 ? player.getInventory().getItem(n) : null;
        if (itemStack2 == null || n2 < 1 || n < 0 || n > 40) {
            throw new IllegalStateException("Unvollst\u00e4ndige MiniMe-Freischaltung");
        }
        boolean bl3 = bl2 = itemStack != null && itemStack.isSimilar(itemStack2);
        if (bl2 && itemStack.getAmount() == n2) {
            player.getInventory().setItem(n, n2 == 1 ? null : itemStack.asQuantity(n2 - 1));
            player.saveData();
        } else if (!(n2 == 1 && (itemStack == null || itemStack.getType().isAir()) || bl2 && itemStack.getAmount() == n2 - 1)) {
            throw new IllegalStateException("MiniMe-Gutschein wurde w\u00e4hrend einer offenen Freischaltung ver\u00e4ndert");
        }
        if (!MiniSkin625.owned(uUID, string2) && LuxuryAccounts582.data.getString(Pets608.prefs((UUID)uUID) + "skins.mini_me", "steve").equals(string2)) {
            Pets608.set((UUID)uUID, (String)"pet-settings.skins.mini_me", (Object)"steve");
        }
        if (!(arrayList2 = new ArrayList<String>(arrayList = new ArrayList(data.getStringList(MiniSkin625.root(uUID))))).contains(string2)) {
            arrayList2.add(string2);
        }
        Map map = data.getConfigurationSection("pending." + String.valueOf(uUID)).getValues(false);
        data.set(MiniSkin625.root(uUID), arrayList2);
        data.set("pending." + String.valueOf(uUID), null);
        try {
            MiniSkin625.save();
        }
        catch (Exception exception) {
            data.set(MiniSkin625.root(uUID), arrayList);
            data.createSection("pending." + String.valueOf(uUID), map);
            throw exception;
        }
        if (bl && player.isOnline()) {
            player.playSound(player.getLocation(), "entity.player.levelup", 0.85f, 1.0f);
            SpecialRewards576.title((Player)player, (String)"&a\u2714", (String)("&aMiniMe-Skin freigeschaltet! &8\u00bb " + MiniSkin625.color(string2) + MiniSkin625.name(string2)));
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void use(PlayerInteractEvent playerInteractEvent) {
        if (!playerInteractEvent.getAction().isRightClick() || playerInteractEvent.getHand() != EquipmentSlot.HAND || !MiniSkin625.voucher(playerInteractEvent.getItem())) {
            return;
        }
        playerInteractEvent.setCancelled(true);
        playerInteractEvent.setUseInteractedBlock(Event.Result.DENY);
        try {
            MiniSkin625.open(playerInteractEvent.getPlayer(), playerInteractEvent.getPlayer().getInventory().getHeldItemSlot());
        }
        catch (Exception exception) {
            plugin.getLogger().log(Level.WARNING, "MiniMe Skin Auswahl", exception);
            Pets608.no((Player)playerInteractEvent.getPlayer());
        }
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void join(PlayerJoinEvent playerJoinEvent) {
        if (!data.contains("pending." + String.valueOf(playerJoinEvent.getPlayer().getUniqueId()))) {
            return;
        }
        Bukkit.getScheduler().runTask((Plugin)plugin, () -> {
            try {
                MiniSkin625.finish(playerJoinEvent.getPlayer(), true);
            }
            catch (Exception exception) {
                plugin.getLogger().log(Level.WARNING, "Offene MiniMe-Freischaltung " + String.valueOf(playerJoinEvent.getPlayer().getUniqueId()), exception);
            }
        });
    }

    @EventHandler
    public void quit(PlayerQuitEvent playerQuitEvent) {
        sessions.remove(playerQuitEvent.getPlayer().getUniqueId());
    }

    static Object plain(Object object3) {
        if (object3 instanceof ConfigurationSection) {
            ConfigurationSection configurationSection = (ConfigurationSection)object3;
            LinkedHashMap<String, Object> linkedHashMap = new LinkedHashMap<String, Object>();
            for (String string : configurationSection.getKeys(false)) {
                linkedHashMap.put(string, MiniSkin625.plain(configurationSection.get(string)));
            }
            return linkedHashMap;
        }
        if (object3 instanceof Map) {
            Map map = (Map)object3;
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            map.forEach((object, object2) -> linkedHashMap.put(object.toString(), MiniSkin625.plain(object2)));
            return linkedHashMap;
        }
        return object3;
    }

    static void migrateCrate() throws Exception {
        ConfigurationSection configurationSection;
        CrateEngine556.Type type = CrateEngine556.type((String)"Expert");
        if (type == null) {
            throw new IllegalStateException("Expert-Crate fehlt");
        }
        YamlConfiguration yamlConfiguration = type.cfg;
        yamlConfiguration.set("items.minime_skin_choice", (Object)MiniSkin625.item());
        String string2 = "tpod_minime_skin_choice";
        if (!yamlConfiguration.contains("rewards." + string2)) {
            configurationSection = new LinkedHashMap();
            configurationSection.put("rarity", "MYSTISCH");
            configurationSection.put("weight", type.rewards.stream().filter(reward -> reward.rarity.equals("MYSTISCH")).mapToDouble(reward -> reward.weight).findFirst().orElse(10.0));
            configurationSection.put("display", Map.of("material", "custom:minime_skin_choice", "amount", 1));
            configurationSection.put("items", List.of(Map.of("material", "custom:minime_skin_choice", "amount", 1)));
            configurationSection.put("coins", 0);
            configurationSection.put("keys", Map.of());
            configurationSection.put("commands", List.of());
            configurationSection.put("permissions-deny", List.of());
            configurationSection.put("maximum-wins", -1);
            yamlConfiguration.createSection("rewards." + string2, (Map)configurationSection);
        }
        configurationSection = yamlConfiguration.getConfigurationSection("rewards");
        ArrayList arrayList = new ArrayList(configurationSection.getKeys(false));
        String string3 = arrayList.stream().filter(string -> string.contains("high_heels")).findFirst().orElse(null);
        String string4 = arrayList.stream().filter(string -> string.contains("shadow_lance")).findFirst().orElse(null);
        HashSet<String> hashSet = new HashSet<String>(List.of(string2));
        if (string3 != null) {
            hashSet.add(string3);
        }
        if (string4 != null) {
            hashSet.add(string4);
        }
        LinkedHashMap<String, Object> linkedHashMap = new LinkedHashMap<String, Object>();
        boolean bl = false;
        for (String string5 : arrayList) {
            if (hashSet.contains(string5)) continue;
            linkedHashMap.put(string5, MiniSkin625.plain(configurationSection.get(string5)));
            if (!string5.contains("disco_leggings")) continue;
            if (string3 != null) {
                linkedHashMap.put(string3, MiniSkin625.plain(configurationSection.get(string3)));
            }
            linkedHashMap.put(string2, MiniSkin625.plain(configurationSection.get(string2)));
            if (string4 != null) {
                linkedHashMap.put(string4, MiniSkin625.plain(configurationSection.get(string4)));
            }
            bl = true;
        }
        if (!bl) {
            if (string3 != null) {
                linkedHashMap.put(string3, MiniSkin625.plain(configurationSection.get(string3)));
            }
            linkedHashMap.put(string2, MiniSkin625.plain(configurationSection.get(string2)));
            if (string4 != null) {
                linkedHashMap.put(string4, MiniSkin625.plain(configurationSection.get(string4)));
            }
        }
        yamlConfiguration.set("rewards", null);
        yamlConfiguration.createSection("rewards", linkedHashMap);
        LuxuryAccounts582.atomic((YamlConfiguration)yamlConfiguration, (Path)plugin.getDataFolder().toPath().resolve("crates/Expert.yml"));
        CrateEngine556.types.put(type.id, new CrateEngine556.Type(type.id, yamlConfiguration));
    }

    static void close() {
        sessions.clear();
        if (listener != null) {
            HandlerList.unregisterAll((Listener)listener);
        }
        listener = null;
        data = null;
        plugin = null;
    }

    static void install(JavaPlugin javaPlugin) throws Exception {
        if (listener != null) {
            return;
        }
        plugin = javaPlugin;
        path = javaPlugin.getDataFolder().toPath().resolve("minime-skins.yml");
        data = YamlConfiguration.loadConfiguration((File)path.toFile());
        data.options().setHeader(List.of("MiniMe: Standard-Steve ist immer frei. Weitere Skins werden mit einem Crate-Auswahlitem freigeschaltet.", "Offene Freischaltungen werden beim n\u00e4chsten Beitritt wieder aufgenommen."));
        data.set("version", (Object)1);
        MiniSkin625.save();
        MiniSkin625.migrateCrate();
        listener = new MiniSkin625();
        Bukkit.getPluginManager().registerEvents((Listener)listener, (Plugin)javaPlugin);
    }

    static {
        sessions = new HashMap<UUID, Session>();
    }

    record Session(UUID token, int slot, ItemStack sample, long until) {
    }
}

