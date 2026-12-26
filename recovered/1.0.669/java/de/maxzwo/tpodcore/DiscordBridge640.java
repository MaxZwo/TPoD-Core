package de.maxzwo.tpodcore;

import github.scarsz.discordsrv.DiscordSRV;
import github.scarsz.discordsrv.api.Subscribe;
import github.scarsz.discordsrv.api.events.AccountLinkedEvent;
import github.scarsz.discordsrv.api.events.AccountUnlinkedEvent;
import github.scarsz.discordsrv.dependencies.jda.api.EmbedBuilder;
import github.scarsz.discordsrv.dependencies.jda.api.JDA;
import github.scarsz.discordsrv.dependencies.jda.api.Permission;
import github.scarsz.discordsrv.dependencies.jda.api.entities.Category;
import github.scarsz.discordsrv.dependencies.jda.api.entities.Guild;
import github.scarsz.discordsrv.dependencies.jda.api.entities.IPermissionHolder;
import github.scarsz.discordsrv.dependencies.jda.api.entities.Member;
import github.scarsz.discordsrv.dependencies.jda.api.entities.Message;
import github.scarsz.discordsrv.dependencies.jda.api.entities.MessageEmbed;
import github.scarsz.discordsrv.dependencies.jda.api.entities.PermissionOverride;
import github.scarsz.discordsrv.dependencies.jda.api.entities.Role;
import github.scarsz.discordsrv.dependencies.jda.api.entities.TextChannel;
import github.scarsz.discordsrv.dependencies.jda.api.events.RawGatewayEvent;
import github.scarsz.discordsrv.dependencies.jda.api.events.guild.member.GuildMemberJoinEvent;
import github.scarsz.discordsrv.dependencies.jda.api.events.message.guild.GuildMessageReceivedEvent;
import github.scarsz.discordsrv.dependencies.jda.api.exceptions.ErrorResponseException;
import github.scarsz.discordsrv.dependencies.jda.api.hooks.ListenerAdapter;
import github.scarsz.discordsrv.dependencies.jda.api.interactions.components.Button;
import github.scarsz.discordsrv.dependencies.jda.api.interactions.components.Component;
import github.scarsz.discordsrv.dependencies.jda.api.requests.ErrorResponse;
import github.scarsz.discordsrv.dependencies.jda.api.requests.restaction.ChannelAction;
import github.scarsz.discordsrv.dependencies.jda.api.requests.restaction.MessageAction;
import github.scarsz.discordsrv.objects.managers.AccountLinkManager;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

final class DiscordBridge640 extends ListenerAdapter implements Discord640.Bridge {
   final ExecutorService worker = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1x = new Thread(var0, "TPoD-Discord");
      var1x.setDaemon(true);
      return var1x;
   });
   final String guildId;
   final String channelId;
   final String verifiedId;
   final String ticketChannelId;
   final String ticketCategoryId;
   final Map<String, String> roles;
   final List<String> supportIds;
   final Set<String> teamIds;
   final boolean ticketsEnabled;
   final Path statePath;
   final YamlConfiguration state;
   volatile Map<UUID, String> links = Map.of();
   volatile Guild guild;
   volatile boolean closed;
   JDA attached;
   final DiscordGate650 gate = new DiscordGate650(this);
   final DiscordPanels641 panels = new DiscordPanels641(this);
   final DiscordCommunity644 community = new DiscordCommunity644(this);
   final Map<String, Long> attempts = new HashMap<>();
   long lastWarning;
   final AtomicBoolean refreshQueued = new AtomicBoolean();
   final ScheduledExecutorService pulse = Executors.newSingleThreadScheduledExecutor(var0 -> {
      Thread var1x = new Thread(var0, "TPoD-Discord-Pulse");
      var1x.setDaemon(true);
      return var1x;
   });

   DiscordBridge640() {
      YamlConfiguration var1 = Discord640.config;
      this.guildId = var1.getString("guild-id", "");
      this.channelId = var1.getString("verification-channel-id", "");
      this.verifiedId = var1.getString("verified-role-id", "");
      this.ticketChannelId = var1.getString("tickets.channel-id", "");
      this.ticketCategoryId = var1.getString("tickets.category-id", "");
      this.supportIds = List.copyOf(var1.getStringList("tickets.support-role-ids"));
      this.ticketsEnabled = var1.getBoolean("tickets.enabled");
      HashMap var2 = new HashMap();
      ConfigurationSection var3 = var1.getConfigurationSection("rank-roles");
      if (var3 != null) {
         for (String var5 : var3.getKeys(false)) {
            String var6 = var3.getString(var5, "");
            if (!var6.isBlank()) {
               var2.put(Discord640.rank(var5), var6);
            }
         }
      }

      this.roles = Map.copyOf(var2);
      this.teamIds = Discord640.config.getBoolean("tickets.use-team-ranks", true) ? DiscordAccess642.teamRoles(this.roles) : Set.of();
      this.statePath = Discord640.plugin.getDataFolder().toPath().resolve("discord-state.yml");
      this.state = YamlConfiguration.loadConfiguration(this.statePath.toFile());
      DiscordSRV.api.subscribe(this);
      this.pulse.scheduleAtFixedRate(() -> {
         if (!this.closed) {
            this.refresh(Map.copyOf(Discord640.rankCache));
         }
      }, 1L, 10L, TimeUnit.SECONDS);
   }

   AccountLinkManager manager() {
      return DiscordSRV.getPlugin().getAccountLinkManager();
   }

   @Override
   public boolean ready() {
      return !this.closed && this.guild != null && DiscordSRV.isReady && this.manager() != null;
   }

   @Override
   public String linked(UUID var1) {
      return this.links.get(var1);
   }

   Member member(String var1) {
      Member var2 = this.guild.getMemberById(var1);
      if (var2 != null) {
         return var2;
      }

      try {
         return (Member)this.guild.retrieveMemberById(var1).complete();
      } catch (ErrorResponseException var4) {
         if (var4.getErrorResponse() == ErrorResponse.UNKNOWN_MEMBER) {
            return null;
         } else {
            throw var4;
         }
      }
   }

   @Override
   public Set<UUID> linkedPlayers() {
      return Set.copyOf(this.links.keySet());
   }

   void submit(Runnable var1) {
      if (!this.closed) {
         try {
            this.worker.execute(() -> {
               if (!this.closed) {
                  try {
                     var1.run();
                  } catch (Throwable var3x) {
                     this.warn("Discord-Aktion fehlgeschlagen (" + var3x.getClass().getSimpleName() + "). Bot-Berechtigungen und Rollenposition prüfen.");
                  }
               }
            });
         } catch (RejectedExecutionException var3) {
         }
      }
   }

   void warn(String var1) {
      long var2 = System.currentTimeMillis();
      if (var2 - this.lastWarning > 30000L) {
         this.lastWarning = var2;
         if (Discord640.plugin != null) {
            Discord640.plugin.getLogger().warning(var1);
         }
      }
   }

   void save() {
      try {
         LuxuryAccounts582.atomic(this.state, this.statePath);
      } catch (Exception var2) {
         throw new IllegalStateException("Discord-Status konnte nicht gespeichert werden", var2);
      }
   }

   void snapshot() {
      HashMap var1 = new HashMap();
      this.manager().getLinkedAccounts().forEach((var1x, var2) -> var1.put(var2, var1x));
      this.links = Map.copyOf(var1);
   }

   @Override
   public void refresh(Map<UUID, String> var1) {
      if (!this.closed && this.refreshQueued.compareAndSet(false, true)) {
         this.submit(
            () -> {
               try {
                  JDA var2 = DiscordSRV.getPlugin().getJda();
                  if (DiscordSRV.isReady && var2 != null && this.manager() != null) {
                     if (this.attached != var2) {
                        if (this.attached != null) {
                           this.attached.removeEventListener(new Object[]{this});
                        }

                        var2.addEventListener(new Object[]{this});
                        this.attached = var2;

                        try {
                           this.panels.attach(var2);
                        } catch (Exception var20) {
                           this.warn("Ticket-Formulare konnten für diese DiscordSRV-Version nicht aktiviert werden.");
                        }
                     }

                     Guild var3 = this.guildId.matches("[0-9]{15,22}") ? var2.getGuildById(this.guildId) : null;
                     if (var3 == null) {
                        this.guild = null;
                        this.warn("TPoD Discord: guild-id fehlt oder der Bot ist nicht Mitglied dieses Servers.");
                     } else {
                        TextChannel var4 = this.channelId.matches("[0-9]{15,22}") ? var3.getTextChannelById(this.channelId) : null;
                        Role var5 = this.verifiedId.matches("[0-9]{15,22}") ? var3.getRoleById(this.verifiedId) : null;
                        String var6 = DiscordChecks643.verification(var3, var4, var5, this.channelId, this.verifiedId);
                        if (!var6.isEmpty()) {
                           this.guild = null;
                           this.warn("TPoD Discord: " + var6);
                        } else if (new HashSet<>(this.roles.values()).size() != this.roles.size()
                           || this.roles.containsValue(this.verifiedId)
                           || this.roles
                              .values()
                              .stream()
                              .anyMatch(
                                 var1xx -> !var1xx.matches("[0-9]{15,22}")
                                    || var3.getRoleById(var1xx) == null
                                    || var3.getRoleById(var1xx).isManaged()
                                    || var3.getRoleById(var1xx).isPublicRole()
                                    || !var3.getSelfMember().canInteract(var3.getRoleById(var1xx))
                              )) {
                           this.guild = null;
                           this.warn("TPoD Discord: Rangrollen müssen verschieden, vorhanden und unter der Bot-Rolle sein.");
                        } else if (DiscordSRV.config().getBoolean("MinecraftDiscordAccountLinkedUsePM")
                           || !DiscordSRV.config().getString("MinecraftDiscordAccountLinkedRoleNameToAddUserTo").isBlank()
                           || !DiscordSRV.getPlugin().getGroupSynchronizables().isEmpty()
                           || DiscordSRV.getPlugin().getDestinationTextChannelForGameChannelName("link") != null) {
                           this.guild = null;
                           this.warn(
                              "TPoD Discord: In DiscordSRV UsePM ausschalten, LinkedRoleName leeren und GroupRoleSynchronizationGroupsAndRolesToSync auf {} setzen und Channels.link entfernen (siehe Anleitung)."
                           );
                        } else if (this.supportIds
                           .stream()
                           .anyMatch(
                              var2x -> !var2x.matches("[0-9]{15,22}")
                                 || var3.getRoleById(var2x) == null
                                 || var3.getRoleById(var2x).isManaged()
                                 || var3.getRoleById(var2x).isPublicRole()
                                 || !var3.getSelfMember().canInteract(var3.getRoleById(var2x))
                                 || this.roles.containsValue(var2x) && !this.teamIds.contains(var2x)
                                 || this.verifiedId.equals(var2x)
                           )) {
                           this.guild = null;
                           this.warn("TPoD Discord: Ticket-Supportrollen müssen gültige Teamrollen oder separate Supportrollen unter der Bot-Rolle sein.");
                        } else {
                           this.guild = var3;

                           for (Entry var8 : Discord640.nameCache.entrySet()) {
                              if (!((String)var8.getValue()).equals(this.state.getString("names646." + var8.getKey()))) {
                                 this.state.set("names646." + var8.getKey(), var8.getValue());
                                 this.save();
                              }
                           }

                           if (Discord640.config.getBoolean("permissions.manage-verification-channel", true)) {
                              try {
                                 this.verificationPermissions(var4);
                              } catch (Exception var21) {
                                 this.guild = null;
                                 this.warn(
                                    "TPoD Discord: Kanalrechte konnten nicht eingerichtet werden ("
                                       + var21.getClass().getSimpleName()
                                       + "). Dem Bot fehlt möglicherweise Rechte verwalten im Verifizierungskanal."
                                 );
                                 return;
                              }
                           }

                           this.snapshot();
                           boolean var23 = false;

                           for (Entry var9 : var1.entrySet()) {
                              String var10 = "ranks." + var9.getKey();
                              if (!((String)var9.getValue()).equals(this.state.getString(var10))) {
                                 this.state.set(var10, var9.getValue());
                                 var23 = true;
                              }
                           }

                           if (var23) {
                              this.save();
                           }

                           for (Entry var27 : this.links.entrySet()) {
                              try {
                                 Member var29 = this.member((String)var27.getValue());
                                 if (var29 != null) {
                                    this.sync(var29);
                                 }
                              } catch (Exception var19) {
                                 this.warn(
                                    "TPoD Discord-Rang für "
                                       + (String)var27.getValue()
                                       + " konnte nicht abgeglichen werden ("
                                       + DiscordSync647.error(var19)
                                       + ")."
                                 );
                              }
                           }

                           DiscordSync647.hoist(this);
                           this.reconcileTickets();
                           this.panels.refresh();
                           this.community.refresh();

                           try {
                              this.gate.refresh();
                           } catch (Exception var18) {
                              this.gate
                                 .notice(
                                    "fetch:" + DiscordSync647.error(var18),
                                    "TPoD Verifizierung: Kanalliste konnte nicht abgesichert werden (" + DiscordSync647.error(var18) + ")."
                                 );
                           }

                           ConfigurationSection var26 = this.state.getConfigurationSection("pending-revoke");
                           if (var26 != null) {
                              for (String var30 : new ArrayList(var26.getKeys(false))) {
                                 Member var11 = var3.getMemberById(var30);
                                 if (this.manager().getUuid(var30) != null) {
                                    this.state.set("pending-revoke." + var30, null);
                                    this.save();
                                    if (var11 != null) {
                                       this.sync(var11);
                                    }
                                 } else if (var11 != null) {
                                    this.revoke(var11);
                                 }
                              }
                           }
                        }
                     }
                  }
               } finally {
                  this.refreshQueued.set(false);
               }
            }
         );
      }
   }

   Set<String> ticketTeamIds() {
      HashSet var1 = new HashSet<>(this.teamIds);
      var1.addAll(this.supportIds);
      return var1;
   }

   void verificationPermissions(TextChannel var1) {
      long var2 = Permission.VIEW_CHANNEL.getRawValue();
      long var4 = Permission.MESSAGE_WRITE.getRawValue();
      long var6 = Permission.MESSAGE_READ.getRawValue();
      this.channelOverride(
         var1, this.guild.getSelfMember(), var2 | var4 | var6 | Permission.MESSAGE_MANAGE.getRawValue() | Permission.MESSAGE_EMBED_LINKS.getRawValue(), 0L
      );
      this.channelOverride(var1, this.guild.getPublicRole(), var2 | var4 | var6, 0L);

      for (Role var9 : this.managed(this.guild)) {
         this.channelOverride(var1, var9, 0L, var2 | var4 | var6);
      }
   }

   void channelOverride(TextChannel var1, IPermissionHolder var2, long var3, long var5) {
      if (var2 != null) {
         PermissionOverride var7 = var1.getPermissionOverride(var2);
         long var8 = var7 == null ? 0L : var7.getAllowedRaw();
         long var10 = var7 == null ? 0L : var7.getDeniedRaw();
         DiscordAccess642.Bits var12 = DiscordAccess642.override(var8, var10, var3, var5);
         if (var8 != var12.allow() || var10 != var12.deny()) {
            String var13 = "permission-backup642." + this.guildId + "." + var1.getId() + "." + (var2 instanceof Member ? "members." : "roles.") + var2.getId();
            if (!this.state.contains(var13 + ".existed")) {
               this.state.set(var13 + ".existed", var7 != null);
               this.state.set(var13 + ".allow", Long.toUnsignedString(var8));
               this.state.set(var13 + ".deny", Long.toUnsignedString(var10));
               this.save();
            }

            var1.upsertPermissionOverride(var2)
               .setPermissions(var12.allow(), var12.deny())
               .reason("TPoD: Verifizierung nur für unverifizierte Mitglieder")
               .complete();
         }
      }
   }

   void reconcileTickets() {
      if (this.ticketsEnabled) {
         ConfigurationSection var1 = this.state.getConfigurationSection("tickets");
         if (var1 != null) {
            Set var2 = this.ticketTeamIds();
            long var3 = Permission.getRaw(
               new Permission[]{
                  Permission.VIEW_CHANNEL, Permission.MESSAGE_READ, Permission.MESSAGE_WRITE, Permission.MESSAGE_ATTACH_FILES, Permission.MESSAGE_EMBED_LINKS
               }
            );

            for (String var6 : new ArrayList(var1.getKeys(false))) {
               if (var1.contains(var6 + ".owner")) {
                  TextChannel var7 = this.guild.getTextChannelById(var6);
                  if (var7 != null) {
                     for (String var9 : var1.getStringList(var6 + ".support-role-ids")) {
                        if (!var2.contains(var9)) {
                           Role var10 = this.guild.getRoleById(var9);
                           if (var10 != null) {
                              this.channelOverride(var7, var10, 0L, Permission.VIEW_CHANNEL.getRawValue());
                           }
                        }
                     }

                     for (String var13 : var2) {
                        Role var14 = this.guild.getRoleById(var13);
                        if (var14 != null) {
                           this.channelOverride(var7, var14, var3, 0L);
                        }
                     }

                     HashSet var12 = new HashSet(var1.getStringList(var6 + ".support-role-ids"));
                     if (!var12.equals(var2)) {
                        this.state.set("tickets." + var6 + ".support-role-ids", new ArrayList(new TreeSet(var2)));
                        this.save();
                     }
                  }
               }
            }
         }
      }
   }

   Set<Role> managed(Guild var1) {
      HashSet var2 = new HashSet();

      for (String var4 : this.supportIds) {
         Role var5 = var1.getRoleById(var4);
         if (var5 != null && !var5.isPublicRole() && !var5.isManaged()) {
            var2.add(var5);
         }
      }

      Role var7 = var1.getRoleById(this.verifiedId);
      if (var7 != null) {
         var2.add(var7);
      }

      for (String var9 : this.roles.values()) {
         Role var6 = var1.getRoleById(var9);
         if (var6 != null) {
            var2.add(var6);
         }
      }

      return var2;
   }

   void sync(Member var1) {
      if (this.ready() && var1.getGuild().getId().equals(this.guildId) && !var1.getUser().isBot()) {
         UUID var2 = this.manager().getUuid(var1.getId());
         HashSet var3 = new HashSet();
         if (var2 != null) {
            Role var4 = this.guild.getRoleById(this.verifiedId);
            if (var4 != null) {
               var3.add(var4);
            }

            String var5 = Discord640.rank(this.state.getString("ranks." + var2, "spieler"));
            if (this.ticketsEnabled) {
               for (String var7 : DiscordAccess642.extraSupport(var5, this.roles, this.supportIds)) {
                  Role var8 = this.guild.getRoleById(var7);
                  if (var8 != null && !var8.isPublicRole() && !var8.isManaged()) {
                     var3.add(var8);
                  }
               }
            }

            String var14 = this.roles.get(var5);
            if (var14 != null && this.guild.getRoleById(var14) != null) {
               var3.add(this.guild.getRoleById(var14));
            }
         }

         HashSet var12 = new HashSet();
         HashSet var13 = new HashSet();
         HashSet var15 = new HashSet();

         for (Role var20 : var1.getRoles()) {
            var12.add(var20.getId());
         }

         for (Role var21 : this.managed(this.guild)) {
            var13.add(var21.getId());
         }

         for (Role var22 : var3) {
            var15.add(var22.getId());
         }

         DiscordRoles640.Delta var19 = DiscordRoles640.plan(var12, var13, var15);
         ArrayList var23 = new ArrayList();
         ArrayList var9 = new ArrayList();

         for (String var11 : var19.add()) {
            var23.add(this.guild.getRoleById(var11));
         }

         for (String var27 : var19.remove()) {
            var9.add(this.guild.getRoleById(var27));
         }

         for (Role var28 : var23) {
            this.guild.addRoleToMember(var1, var28).reason("TPoD Minecraft-Verifizierung und Rang").complete();
         }

         for (Role var29 : var9) {
            this.guild.removeRoleFromMember(var1, var29).reason("TPoD Minecraft-Rang aktualisiert").complete();
         }
      }
   }

   void revoke(Member var1) {
      ConfigurationSection var2 = this.state.getConfigurationSection("tickets");
      if (var2 != null) {
         for (String var4 : new ArrayList(var2.getKeys(false))) {
            if (var1.getId().equals(var2.getString(var4 + ".owner")) && !var2.getBoolean(var4 + ".closed")) {
               TextChannel var5 = this.guild.getTextChannelById(var4);
               if (var5 != null) {
                  var5.getManager()
                     .putMemberPermissionOverride(var1.getIdLong(), 0L, Permission.getRaw(new Permission[]{Permission.VIEW_CHANNEL, Permission.MESSAGE_WRITE}))
                     .reason("TPoD Unverify: Ticketzugriff entfernt")
                     .complete();
               }

               this.state.set("tickets." + var4 + ".closed", true);
               this.save();
            }
         }
      }

      Set var6 = this.managed(this.guild);
      var6.retainAll(var1.getRoles());
      if (!var6.isEmpty()) {
         this.guild.modifyMemberRoles(var1, List.of(), var6).reason("TPoD Verifizierung aufgehoben").complete();
      }

      this.state.set("pending-revoke." + var1.getId(), null);
      this.save();
   }

   @Override
   public void unlink(UUID var1) {
      this.submit(() -> {
         if (!this.ready()) {
            Discord640.tell(var1, "&cDer Discord-Bot ist gerade nicht verbunden.");
         } else {
            String var2 = this.manager().getDiscordId(var1);
            if (var2 == null) {
               Discord640.tell(var1, "&cDu bist auf unserem Discord nicht verifiziert.");
            } else {
               try {
                  Member var3;
                  try {
                     var3 = (Member)this.guild.retrieveMemberById(var2).complete();
                  } catch (ErrorResponseException var5) {
                     if (var5.getErrorResponse() != ErrorResponse.UNKNOWN_MEMBER) {
                        throw var5;
                     }

                     var3 = null;
                  }

                  if (var3 != null) {
                     this.revoke(var3);
                  }

                  this.manager().unlink(var1);
                  this.manager().save();
                  this.snapshot();
                  Discord640.tell(var1, "&8» &aDu hast deine Discord Verlinkung erfolgreich gelöscht!");
               } catch (Exception var6) {
                  Discord640.tell(var1, "&cDie Verknüpfung konnte nicht vollständig aufgehoben werden. Bitte informiere das Team.");
                  this.warn("Discord-Unverify fehlgeschlagen: " + var6.getClass().getSimpleName());
               }
            }
         }
      });
   }

   public void onGuildMessageReceived(GuildMessageReceivedEvent var1) {
      if (!var1.getAuthor().isBot() && !var1.isWebhookMessage() && var1.getGuild().getId().equals(this.guildId)) {
         String var2 = var1.getChannel().getId();
         String var3 = var1.getMessage().getContentRaw().trim();
         if (var2.equals(this.channelId)) {
            this.submit(() -> this.verify(var1, var3));
         } else {
            if (this.ticketsEnabled && (var2.equals(this.ticketChannelId) && var3.equalsIgnoreCase("!ticket") || var3.equalsIgnoreCase("!close"))) {
               this.submit(() -> this.ticket(var1, var3));
            }
         }
      }
   }

   void reply(TextChannel var1, String var2) {
      ((MessageAction)var1.sendMessage(var2).allowedMentions(List.of())).queue(null, var1x -> this.warn("Discord-Nachricht konnte nicht gesendet werden."));
   }

   void verify(GuildMessageReceivedEvent var1, String var2) {
      if (this.ready() && var1.getMember() != null) {
         String var3 = var1.getAuthor().getId();
         long var4 = System.currentTimeMillis();
         Long var6 = this.attempts.put(var3, var4);
         if (this.attempts.size() > 5000) {
            this.attempts.entrySet().removeIf(var2x -> var4 - var2x.getValue() > 60000L);
         }

         try {
            var1.getMessage().delete().complete();
         } catch (Exception var10) {
            this.warn("Verifizierungscodes konnten nicht gelöscht werden. Dem Bot fehlt Nachrichten verwalten.");
            return;
         }

         if (var6 == null || var4 - var6 >= 3000L) {
            if (var2.matches("(?i)[A-HJ-NP-Z2-9]{5}")) {
               Discord640.Code var7 = Discord640.codes.peek(var2, var4);
               if (var7 != null) {
                  if (this.manager().getUuid(var3) == null && this.manager().getDiscordId(var7.owner()) == null) {
                     try {
                        this.manager().link(var3, var7.owner());
                        this.manager().save();
                        Discord640.codes.remove(var7.owner());
                        this.snapshot();
                        String var8 = Discord640.rankCache.getOrDefault(var7.owner(), "spieler");
                        this.state.set("ranks." + var7.owner(), var8);
                        this.save();
                        this.sync(var1.getMember());
                        Discord640.tell(
                           var7.owner(),
                           "&8» &a&oDu hast dich erfolgreich verifiziert! ☺\n&8» &7Verlinkte Discord-Identität: &e"
                              + DiscordCommunity644.identity(var1.getAuthor().getAsTag())
                        );
                     } catch (Exception var9) {
                        this.snapshot();
                        Discord640.tell(
                           var7.owner(),
                           "&cDie Discord-Verknüpfung oder Rollenvergabe konnte nicht vollständig abgeschlossen werden. Bitte informiere das Team."
                        );
                        this.warn("Discord-Verifizierung fehlgeschlagen: " + var9.getClass().getSimpleName());
                     }
                  }
               }
            }
         }
      }
   }

   boolean support(Member var1) {
      return var1 != null && var1.getRoles().stream().anyMatch(var1x -> this.teamIds.contains(var1x.getId()) || this.supportIds.contains(var1x.getId()));
   }

   void ticket(GuildMessageReceivedEvent var1, String var2) {
      if (this.ready() && this.ticketsEnabled && var1.getMember() != null) {
         try {
            if (var2.equalsIgnoreCase("!close")) {
               this.reply(var1.getChannel(), this.closeTicket(var1.getMember(), var1.getChannel()));
            } else if (var1.getChannel().getId().equals(this.ticketChannelId)) {
               this.reply(
                  var1.getChannel(),
                  "Bitte nutze den Button „Klicke, um ein Ticket zu erstellen“ im Ticket-Panel. Dort kannst du dein Anliegen direkt beschreiben."
               );
            }
         } catch (Exception var4) {
            this.reply(var1.getChannel(), "Das Ticket konnte nicht vollständig bearbeitet werden. Bitte informiere das Team.");
            this.warn("Discord Ticket: " + var4.getClass().getSimpleName());
         }
      }
   }

   String closeTicket(Member var1, TextChannel var2) {
      if (var2 == null) {
         return "Dieses Ticket ist nicht mehr erreichbar.";
      }

      String var3 = "tickets." + var2.getId();
      String var4 = this.state.getString(var3 + ".owner");
      if (var4 != null && (var4.equals(var1.getId()) || this.support(var1))) {
         if (this.state.getBoolean(var3 + ".closed")) {
            return "Dieses Ticket ist bereits geschlossen.";
         }

         var2.getManager()
            .putMemberPermissionOverride(Long.parseLong(var4), 0L, Permission.getRaw(new Permission[]{Permission.VIEW_CHANNEL, Permission.MESSAGE_WRITE}))
            .setName("geschlossen-" + this.state.getString(var3 + ".number", var2.getId()))
            .reason("TPoD Ticket geschlossen")
            .complete();
         this.state.set(var3 + ".closed", true);
         this.save();
         this.reply(var2, "\ud83d\udd12 Ticket geschlossen. Der Verlauf bleibt für das Team erhalten.");
         return "Dein Ticket wurde geschlossen.";
      } else {
         return "Du darfst dieses Ticket nicht schließen.";
      }
   }

   String openTicket(Member var1, String var2) {
      if (!this.ready()
         || !this.ticketsEnabled
         || var1 == null
         || !var1.getGuild().getId().equals(this.guildId)
         || this.manager().getUuid(var1.getId()) == null) {
         return "Bitte verifiziere dich zuerst in Minecraft mit /discord verify.";
      }

      if (var2 != null && var2.trim().length() >= 50 && var2.length() <= 2000) {
         ConfigurationSection var3 = this.state.getConfigurationSection("tickets");
         if (var3 != null) {
            for (String var5 : var3.getKeys(false)) {
               if (var1.getId().equals(var3.getString(var5 + ".owner")) && !var3.getBoolean(var5 + ".closed") && this.guild.getTextChannelById(var5) != null) {
                  return "Du hast bereits ein offenes Ticket: <#" + var5 + ">.";
               }
            }
         }

         Category var16 = this.ticketCategoryId.matches("[0-9]{15,22}") ? this.guild.getCategoryById(this.ticketCategoryId) : null;
         ArrayList var17 = new ArrayList();

         for (String var7 : this.ticketTeamIds()) {
            Role var8 = this.guild.getRoleById(var7);
            if (var8 != null && !var8.isPublicRole() && !var8.getId().equals(this.verifiedId)) {
               var17.add(var8);
            }
         }

         if (var16 != null && !var17.isEmpty()) {
            long var18 = DiscordCommunity644.nextTicket(this.state);
            ChannelAction var19 = this.guild
               .createTextChannel(Long.toString(var18), var16)
               .clearPermissionOverrides()
               .addPermissionOverride(this.guild.getPublicRole(), List.of(), List.of(Permission.VIEW_CHANNEL));
            long var9 = Permission.getRaw(
               new Permission[]{
                  Permission.VIEW_CHANNEL, Permission.MESSAGE_READ, Permission.MESSAGE_WRITE, Permission.MESSAGE_ATTACH_FILES, Permission.MESSAGE_EMBED_LINKS
               }
            );
            var19.addMemberPermissionOverride(var1.getIdLong(), var9, 0L)
               .addMemberPermissionOverride(this.guild.getSelfMember().getIdLong(), var9 | Permission.MANAGE_CHANNEL.getRawValue(), 0L);

            for (Role var12 : var17) {
               var19.addPermissionOverride(var12, var9, 0L);
            }

            TextChannel var20 = (TextChannel)var19.reason("TPoD privates Support-Ticket").complete();
            String var21 = "tickets." + var20.getId();
            this.state.set("ticket-sequence644", var18);
            this.state.set(var21 + ".number", var18);
            this.state.set(var21 + ".owner", var1.getId());
            this.state.set(var21 + ".closed", false);
            this.state.set(var21 + ".support-role-ids", new ArrayList<>(new TreeSet<>(this.ticketTeamIds())));

            try {
               this.save();
            } catch (Exception var15) {
               this.warn("Ticket erstellt, aber Zuordnung konnte nicht gespeichert werden. Kanal-ID: " + var20.getId());
               throw var15;
            }

            MessageEmbed var13 = new EmbedBuilder()
               .setColor(16763904)
               .setAuthor("TPoD Support", null, this.guild.getSelfMember().getUser().getEffectiveAvatarUrl())
               .setTitle("Ticket #" + var18)
               .setDescription(
                  "**Anliegen:**\n" + var2 + "\n\nUnser Team kümmert sich so bald wie möglich um dein Anliegen. Zum Schließen nutze den Button unten."
               )
               .build();
            Message var14 = (Message)((MessageAction)var20.sendMessageEmbeds(var13, new MessageEmbed[0]).allowedMentions(List.of()))
               .setActionRow(new Component[]{Button.danger("tpod:ticket:close641", "\ud83d\udd12 Ticket schließen")})
               .complete();
            this.state.set(var21 + ".close-message", var14.getId());
            this.save();
            return "Dein privates Ticket wurde erstellt: <#" + var20.getId() + ">.";
         } else {
            return "Das Ticketsystem ist noch nicht vollständig eingerichtet.";
         }
      } else {
         return "Bitte beschreibe dein Anliegen mit 50–2.000 Zeichen.";
      }
   }

   public void onRawGateway(RawGatewayEvent var1) {
      this.panels.event(var1);
      this.community.control.event(var1);
   }

   public void onGuildMemberJoin(GuildMemberJoinEvent var1) {
      if (var1.getGuild().getId().equals(this.guildId)) {
         this.submit(() -> {
            if (this.ready()) {
               this.sync(var1.getMember());
            }
         });
      }
   }

   @Subscribe
   public void linked(AccountLinkedEvent var1) {
      this.submit(() -> {
         if (this.ready()) {
            this.snapshot();
            Member var2 = this.guild.getMemberById(var1.getUser().getId());
            if (var2 != null) {
               this.sync(var2);
            }
         }
      });
   }

   @Subscribe
   public void unlinked(AccountUnlinkedEvent var1) {
      String var2 = var1.getDiscordId();
      this.submit(() -> {
         this.state.set("pending-revoke." + var2, true);
         this.save();
         if (this.ready()) {
            this.snapshot();
            Member var2x = this.guild.getMemberById(var2);
            if (var2x != null) {
               if (this.manager().getUuid(var2) == null) {
                  this.revoke(var2x);
               } else {
                  this.state.set("pending-revoke." + var2, null);
                  this.save();
                  this.sync(var2x);
               }
            }
         }
      });
   }

   @Override
   public void close() {
      this.closed = true;
      this.pulse.shutdownNow();
      this.panels.close();
      DiscordSRV.api.unsubscribe(this);
      if (this.attached != null) {
         this.attached.removeEventListener(new Object[]{this});
      }

      this.worker.shutdownNow();
      this.guild = null;
   }
}
