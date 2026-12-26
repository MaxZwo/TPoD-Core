package de.maxzwo.tpodcore;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.lang.reflect.*;

/** Session-scoped staff chat and visibility. No player inventory/game-mode changes. */
public final class Staff523 {
    static Object plugin;
    static final Set<UUID> vanished=ConcurrentHashMap.newKeySet();
    static final Map<UUID,Object> labels=new HashMap<>();
    static boolean installed;
    static Object c(Object o,String m,Object...a) throws Exception {return Settings503.call(o,m,a);}
    static Object b(String m,Object...a) throws Exception {return Settings503.stat("org.bukkit.Bukkit",m,a);}
    static UUID id(Object p) {try{return p==null?null:PlayerSystems479.id(p);}catch(Exception e){return null;}}
    static boolean staff(Object p) {return p!=null&&PlayerSystems479.rank(p)>=7;}
    public static boolean active(Object p) {try{return p!=null&&vanished.contains(id(p));}catch(Exception e){return false;}}
    public static boolean hidden(Object viewer,Object target) {return active(target)&&!staff(viewer)&&!Objects.equals(id(viewer),id(target));}
    public static Object filter(Object result,Object viewer) {if(result instanceof Collection<?>){ArrayList<Object> out=new ArrayList<>();for(Object p:(Collection<?>)result)if(!hidden(viewer,p))out.add(p);return out;}return visible(result,viewer);}
    public static Object visible(Object target,Object viewer) {return hidden(viewer,target)?null:target;}
    public static String format(Object sender,String message) {return "&c&lTC &7► "+PlayerSystems479.simple(sender)+" &8» &r"+message;}
    static Collection<?> players() throws Exception {return (Collection<?>)b("getOnlinePlayers");}
    public static boolean chat(Object sender,String[] args) {
        if(!staff(sender)){PlayerSystems479.msg(sender,"&cDazu hast du keine Berechtigung!");return true;}
        if(args.length==0){PlayerSystems479.msg(sender,"&cVerwendung: /teamchat <Nachricht>");return true;}
        String body=String.join(" ",args).trim();
        if(body.isEmpty()){PlayerSystems479.msg(sender,"&cBitte gib eine Nachricht ein.");return true;}
        try {String text=format(sender,body);for(Object p:players())if(staff(p))PlayerSystems479.msg(p,text);}catch(Exception e){PlayerSystems479.error(e);}return true;
    }
    public static boolean command(Object p,String[] args) {
        if(!staff(p)){PlayerSystems479.msg(p,"&cDazu hast du keine Berechtigung!");return true;}
        if(args.length!=0){PlayerSystems479.msg(p,"&cVerwendung: /vanish");return true;}
        try {if(Stream532.blockVanish(p))return true;toggle(p,!active(p),true);}catch(Exception e){PlayerSystems479.error(e);PlayerSystems479.msg(p,"&cVanish konnte nicht umgeschaltet werden.");}return true;
    }
    static void notice(Object subject,boolean online) throws Exception {
        for(UUID uid:Friends481.friendsOf(id(subject))){Object viewer=b("getPlayer",uid);if(viewer==null||staff(viewer)||!Settings503.on(viewer,"friend-notices"))continue;
            PlayerSystems479.msg(viewer,"&8► "+(Settings503.on(viewer,"friend-chat")?FriendPresentation483.badge(viewer,subject):"")+PlayerSystems479.simple(subject)+(online?" &8» &aOnline":" &8» &cOffline"));
        }
    }
    static void metadata(Object p,boolean value) throws Exception {
        if(value){Class<?> pi=Class.forName("org.bukkit.plugin.Plugin");Object v=Class.forName("org.bukkit.metadata.FixedMetadataValue").getConstructor(pi,Object.class).newInstance(plugin,true);c(p,"setMetadata","vanished",v);}else c(p,"removeMetadata","vanished",plugin);
    }
    static void toggle(Object p,boolean value,boolean announce) throws Exception {
        if(value==active(p))return;
        if(value)vanished.add(id(p));else vanished.remove(id(p));
        metadata(p,value);Staff524.glow(p,value);
        if(value)clearTargets(p);else {if(Staff528.useLabel(p))label(p,players());else removeLabel(id(p));for(Object viewer:players())c(viewer,"showPlayer",plugin,p);}
        reconcile();ChatCompletions514.refresh();
        if(announce){notice(p,!value);Stream532.modeTitle(p,"vanish",value);}
    }
    static void clearTargets(Object p) throws Exception {
        Object world=c(p,"getWorld");for(Object entity:(Collection<?>)c(world,"getEntities")){
            if(!Class.forName("org.bukkit.entity.Mob").isInstance(entity))continue;
            Object t=c(entity,"getTarget");if(t!=null&&Objects.equals(id(t),id(p)))c(entity,"setTarget",new Object[]{null});
        }
    }
    static void removeLabel(UUID uid) {Staff525.remove(uid);Object d=labels.remove(uid);if(d!=null)try{Staff527.remove(d);c(d,"remove");}catch(Exception e){PlayerSystems479.error(e);}}
    @SuppressWarnings({"unchecked","rawtypes"})
    static void label(Object p,Collection<?> online) throws Exception {
        UUID uid=id(p);Object location=c(c(p,"getLocation"),"add",0.0,2.05,0.0);Object d=labels.get(uid);
        if(d!=null&&!Objects.equals(c(d,"getWorld"),c(p,"getWorld"))){removeLabel(uid);d=null;}
        if(d==null||!Boolean.TRUE.equals(c(d,"isValid"))){
            java.util.function.Consumer<Object> setup=display->{try {
                c(display,"setVisibleByDefault",false);c(display,"setPersistent",false);c(display,"setInvulnerable",true);c(display,"setGravity",false);
                Object billboard=Enum.valueOf((Class)Class.forName("org.bukkit.entity.Display$Billboard"),"CENTER");c(display,"setBillboard",billboard);
                c(display,"setDefaultBackground",false);Object color=Settings503.stat("org.bukkit.Color","fromARGB",0);c(display,"setBackgroundColor",color);c(display,"setShadowed",true);
                c(display,"text",Dialogs501.c(Staff525.text(p)));Staff525.setup(display);
            }catch(Exception e){throw new IllegalStateException(e);}};
            d=c(c(p,"getWorld"),"spawn",location,Class.forName("org.bukkit.entity.TextDisplay"),setup);labels.put(uid,d);
        }else c(d,"teleport",location);
        Staff525.attach(p,d,online);
    }
    public static void reconcile() {
        try {StaffNpc523.refresh();Staff524.refresh();MobLook525.refresh();Stream532.refresh();Collection<?> online=players();Set<UUID> live=new HashSet<>();for(Object p:online){live.add(id(p));if(!Staff528.useLabel(p))continue;
            if(active(p)&&!staff(p)){toggle(p,false,false);continue;}
            if(active(p))c(p,"setGlowing",false);
            if(active(p))for(Object viewer:online)if(hidden(viewer,p))c(viewer,"hidePlayer",plugin,p);else c(viewer,"showPlayer",plugin,p);
            label(p,online);
        }
        for(UUID uid:new HashSet<>(labels.keySet()))if(!live.contains(uid)||!Staff528.useLabel(b("getPlayer",uid)))removeLabel(uid);
        }catch(Exception e){PlayerSystems479.error(e);}
    }
    /** Gate legacy showPlayer calls too: AFK/tab refreshes must not unhide staff. */
    public static boolean blockShow(Object viewer,String method,Object[] args) {
        return method.equals("showPlayer")&&args!=null&&args.length==2&&hidden(viewer,args[1]);
    }
    public static boolean denied(Object sender,Object target,boolean inform) {if(!hidden(sender,target))return false;if(inform)PlayerSystems479.msg(sender,"&cDieser Spieler ist nicht online.");return true;}
    public static boolean presenceAllowed(Object event){try{Object p=c(event,"getPlayer");return !active(p);}catch(Exception e){return true;}}
    static void event(String type,java.util.function.Consumer<Object> consumer) throws Exception {PlayerSystems479.event(type,consumer);}
    public static void install(Object owner) throws Exception {
        if(installed)return;plugin=owner;
        Object config=c(owner,"getConfig");
        for(String name:List.of("teamchat","vanish")){c(config,"set","rank-benefits.commands."+name+".prepared-only",false);c(config,"set","rank-benefits.commands."+name+".minimum-rank","jrsupporter");}
        c(owner,"saveConfig");Systems517.command(owner,"teamchat",Staff523::chat);Systems517.command(owner,"vanish",Staff523::command);
        for(String name:List.of("teamchat","vanish")){Object cmd=c(owner,"getCommand",name);c(cmd,"setTabCompleter",PlayerSystems479.proxy("org.bukkit.command.TabCompleter",(o,m,a)->m.getName().equals("onTabComplete")?List.of():PlayerSystems479.objectMethod(o,m,a)));}
        event("org.bukkit.event.entity.EntityTargetLivingEntityEvent",e->{try{Object t=c(e,"getTarget");if(active(t)){c(e,"setCancelled",true);Object mob=c(e,"getEntity");if(Class.forName("org.bukkit.entity.Mob").isInstance(mob))c(mob,"setTarget",new Object[]{null});}}catch(Exception ex){PlayerSystems479.error(ex);}});
        event("org.bukkit.event.player.PlayerJoinEvent",e->{try{Object p=c(e,"getPlayer");for(Object target:players())if(hidden(p,target))c(p,"hidePlayer",plugin,target);PlayerSystems479.later(Staff523::reconcile);}catch(Exception ex){PlayerSystems479.error(ex);}});
        event("org.bukkit.event.player.PlayerQuitEvent",e->{try{Object p=c(e,"getPlayer");Staff524.quit(p);if(active(p)){c(e,"setQuitMessage",new Object[]{null});removeLabel(id(p));PlayerSystems479.later(()->vanished.remove(id(p)));}}catch(Exception ex){PlayerSystems479.error(ex);}});
        event("org.bukkit.event.player.PlayerChangedWorldEvent",e->{try{PlayerSystems479.later(Staff523::reconcile);}catch(Exception ex){PlayerSystems479.error(ex);}});
        event("org.bukkit.event.server.PluginDisableEvent",e->{try{if(c(e,"getPlugin")==plugin){StaffNpc523.stop();MobLook525.stop();for(UUID uid:new HashSet<>(labels.keySet()))removeLabel(uid);vanished.clear();}}catch(Exception ex){PlayerSystems479.error(ex);}});
        event("org.bukkit.event.player.PlayerCommandPreprocessEvent",e->{try{Object viewer=c(e,"getPlayer");if(staff(viewer))return;String[] a=c(e,"getMessage").toString().split("\\s+");String cmd=a[0].toLowerCase(Locale.ROOT).replaceFirst("^/","");if(cmd.contains(":"))cmd=cmd.substring(cmd.indexOf(':')+1);if(a.length>1&&Set.of("msg","tell","w","pay","tpa","tpahere","trade","handel","handeln","profil","profile","invsee","report").contains(cmd)){Object target=b("getPlayerExact",a[1]);if(hidden(viewer,target)){c(e,"setCancelled",true);PlayerSystems479.msg(viewer,"&cDieser Spieler ist nicht online.");}}}catch(Exception ex){PlayerSystems479.error(ex);}});
        event("org.bukkit.event.player.PlayerCommandSendEvent",e->{try{if(!staff(c(e,"getPlayer")))((Collection<?>)c(e,"getCommands")).removeIf(x->Set.of("vanish","v","teamchat","tc","tpod-core:vanish","tpod-core:v","tpod-core:teamchat","tpod-core:tc").contains(x.toString().toLowerCase(Locale.ROOT)));}catch(Exception ex){PlayerSystems479.error(ex);}});
        event("org.bukkit.event.server.TabCompleteEvent",e->{try{Object sender=c(e,"getSender");if(staff(sender))return;Set<String> hidden=new HashSet<>();for(Object p:players())if(hidden(sender,p))hidden.add(PlayerSystems479.name(p).toLowerCase(Locale.ROOT));((Collection<?>)c(e,"getCompletions")).removeIf(x->hidden.contains(x.toString().toLowerCase(Locale.ROOT)));}catch(Exception ex){PlayerSystems479.error(ex);}});
        // Bukkit hides vanished entities; conventional metadata also lets NPC plugins ignore them.
        Object scheduler=b("getScheduler");Class.forName("org.bukkit.scheduler.BukkitScheduler").getMethod("runTaskTimer",Class.forName("org.bukkit.plugin.Plugin"),Runnable.class,long.class,long.class).invoke(scheduler,owner,(Runnable)Staff523::reconcile,1L,5L);
        StaffNpc523.install(owner);Staff528.install();Stream532.install(owner);installed=true;
    }
}
