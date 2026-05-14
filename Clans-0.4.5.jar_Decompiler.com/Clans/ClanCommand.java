package Clans;

import Clans.AddonHandler.AddonAPI;
import Clans.AddonHandler.CustomAddonHook;
import Clans.Events.ClanAcceptEvent;
import Clans.Events.ClanBaseEvent;
import Clans.Events.ClanCreateEvent;
import Clans.Events.ClanDeleteEvent;
import Clans.Events.ClanInviteEvent;
import Clans.Events.ClanKickEvent;
import Clans.Events.ClanLeaveEvent;
import Clans.Events.ClanSetBaseEvent;
import PlaceholderAPIHook.ClipPlaceholder;
import PlaceholderAPIHook.MaximvdwPlaceholder;
import VaultHook.DepositHandler;
import java.util.ArrayList;
import java.util.List;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.ClickEvent.Action;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ClanCommand implements CommandExecutor {
   private List<ClanInvite> invites = new ArrayList();
   private ClanConfiguration clanConfiguration = new ClanConfiguration();

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      if (!(sender instanceof Player)) {
         sender.sendMessage(Main.getPlugin().getPrefix() + " §cThis is not a console command!");
         return false;
      } else {
         Player player = (Player)sender;
         if (cmd.getName().equalsIgnoreCase("clan")) {
            if (!this.clanConfiguration.isWorldSupported(player.getWorld().getName())) {
               player.sendMessage(this.clanConfiguration.getMessages().getMessage("SpecificWorlds.FailedText"));
               return false;
            }

            if (args.length == 0) {
               if (this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanCreate"))) {
                  player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.DisplayCreate"));
               }

               if (this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanInvite"))) {
                  player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.DisplayInvite"));
               }

               if (this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanAccept"))) {
                  player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.DisplayAccept"));
               }

               if (this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanKick"))) {
                  player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.DisplayKick"));
               }

               if (this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanStats"))) {
                  player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.DisplayStats"));
               }

               if (this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanTopStats"))) {
                  player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.DisplayTopStats"));
               }

               if (this.clanConfiguration.isBaseTeleportEnabled()) {
                  if (this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanBase"))) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.DisplayBase"));
                  }

                  if (this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanSetBase"))) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.DisplaySetBase"));
                  }
               }

               if (this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanLeave"))) {
                  player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.DisplayLeave"));
               }

               if (this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanDelete"))) {
                  player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.DisplayDelete"));
               }

               if (this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanList"))) {
                  player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.DisplayList"));
               }

               if (this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClansReload"))) {
                  player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.Reload"));
               }
            }

            for(CustomAddonHook addonHook : AddonAPI.getAddons().values()) {
               addonHook.onCommand(sender, cmd, label, args);
            }

            if (args.length == 1) {
               if (args[0].equalsIgnoreCase("reload") && this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClansReload"))) {
                  player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageReload"));
                  this.clanConfiguration = new ClanConfiguration();
                  Main.getPlugin().setClanConfiguration(this.clanConfiguration);
                  ClientListener.setClanConfiguration(this.clanConfiguration);
                  ClipPlaceholder.setClanConfiguration(this.clanConfiguration);
                  MaximvdwPlaceholder.setClanConfiguration(this.clanConfiguration);
                  player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageReloadComplete"));
               }

               if (args[0].equalsIgnoreCase("stats")) {
                  if (!this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanTopStats"))) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.NoPermission"));
                     return false;
                  }

                  int id = 1;

                  for(String clan : this.clanConfiguration.getTopStats()) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageTopStats").replace("%id%", String.valueOf(id)).replace("%clan%", this.clanConfiguration.getPrefix(clan)).replace("%kills%", String.valueOf(this.clanConfiguration.getClanKills(clan))));
                     ++id;
                  }
               }

               if (this.clanConfiguration.isBaseTeleportEnabled()) {
                  if (args[0].equalsIgnoreCase("base")) {
                     if (!this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanBase"))) {
                        player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.NoPermission"));
                        return false;
                     }

                     String clan = this.clanConfiguration.getClan(player);
                     if (clan != null) {
                        if (this.clanConfiguration.getClanBase(clan) != null) {
                           if (this.clanConfiguration.getBaseTeleportCooldown() > 0) {
                              if (this.clanConfiguration.isBaseTeleportMoveEnabled()) {
                                 boolean detected = ClientListener.detectBaseTeleport(player);
                                 if (detected) {
                                    player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageBaseDelayMove").replace("%delay%", String.valueOf(this.clanConfiguration.getBaseTeleportCooldown())));
                                 } else {
                                    player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageBaseAlreadyQueued"));
                                 }
                              } else {
                                 boolean detected = ClientListener.detectBaseTeleport(player);
                                 if (detected) {
                                    player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageBaseDelayMove").replace("%delay%", String.valueOf(this.clanConfiguration.getBaseTeleportCooldown())));
                                 } else {
                                    player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageBaseAlreadyQueued"));
                                 }
                              }
                           } else {
                              Location clanBase = this.clanConfiguration.getClanBase(clan);
                              Bukkit.getPluginManager().callEvent(new ClanBaseEvent(player, clanBase, clan));
                              player.teleport(clanBase);
                              player.sendMessage(this.clanConfiguration.getMessages().getMessage("Actions.MessageBaseTeleported"));
                           }
                        } else {
                           player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageNoClanBase"));
                        }
                     } else {
                        player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageNoClan"));
                     }
                  }

                  if (args[0].equalsIgnoreCase("setbase")) {
                     if (!this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanSetBase"))) {
                        player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.NoPermission"));
                        return false;
                     }

                     String clan = this.clanConfiguration.getClan(player);
                     if (clan != null) {
                        if (this.clanConfiguration.getClanOwner(clan).equals(this.clanConfiguration.isOnlineMode() ? player.getUniqueId().toString() : player.getName())) {
                           if (this.clanConfiguration.getSetBaseCooldown() > 0) {
                              if (this.clanConfiguration.isSetBaseEnabled()) {
                                 boolean detected = ClientListener.detectSetBase(player);
                                 if (detected) {
                                    this.clanConfiguration.setBase(clan, player.getLocation());
                                    Bukkit.getPluginManager().callEvent(new ClanSetBaseEvent(player, player.getLocation(), clan));
                                    player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageSetBase"));
                                 } else {
                                    player.sendMessage(this.clanConfiguration.getMessages().getMessage("Actions.MessageSetBaseFailed"));
                                 }
                              } else {
                                 boolean detected = ClientListener.detectSetBase(player);
                                 if (detected) {
                                    this.clanConfiguration.setBase(clan, player.getLocation());
                                    Bukkit.getPluginManager().callEvent(new ClanSetBaseEvent(player, player.getLocation(), clan));
                                    player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageSetBase"));
                                 } else {
                                    player.sendMessage(this.clanConfiguration.getMessages().getMessage("Actions.MessageSetBaseFailed"));
                                 }
                              }
                           } else {
                              this.clanConfiguration.setBase(clan, player.getLocation());
                              Bukkit.getPluginManager().callEvent(new ClanSetBaseEvent(player, player.getLocation(), clan));
                              player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageSetBase"));
                           }
                        } else {
                           player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageSetBaseFailed"));
                        }
                     } else {
                        player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageNoClan"));
                     }
                  }
               }

               if (args[0].equalsIgnoreCase("delete")) {
                  if (!this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanDelete"))) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.NoPermission"));
                     return false;
                  }

                  String clan = this.clanConfiguration.getClan(player);
                  if (clan != null) {
                     if (this.clanConfiguration.getClanOwner(this.clanConfiguration.getClan(player)).equals(this.clanConfiguration.isOnlineMode() ? player.getUniqueId().toString() : player.getName())) {
                        this.clanConfiguration.removeClan(clan);
                        Bukkit.getPluginManager().callEvent(new ClanDeleteEvent(player, clan));
                        this.clanConfiguration.playSound(player, "ClanLeave");
                        player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageDeleteClan").replace("%clan%", clan));
                     } else {
                        player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageDeleteClanFailed"));
                     }
                  } else {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageNoClan"));
                  }
               }

               if (args[0].equalsIgnoreCase("list")) {
                  if (!this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanList"))) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.NoPermission"));
                     return false;
                  }

                  String clan = this.clanConfiguration.getClan(player);
                  if (clan != null) {
                     player.sendMessage(Main.getPlugin().getPrefix() + this.clanConfiguration.getClanMembers(clan));
                  } else {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageNoClan"));
                  }
               }

               if (args[0].equalsIgnoreCase("leave")) {
                  if (!this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanLeave"))) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.NoPermission"));
                     return false;
                  }

                  String clan = this.clanConfiguration.getClan(player);
                  if (clan != null) {
                     boolean removed = this.clanConfiguration.removeClient(clan, player.getName());
                     if (!removed) {
                        if (this.clanConfiguration.getClanOwner(this.clanConfiguration.getClan(player)).equals(this.clanConfiguration.isOnlineMode() ? player.getUniqueId().toString() : player.getName())) {
                           player.performCommand("clan delete");
                           Bukkit.getPluginManager().callEvent(new ClanLeaveEvent(player, clan));
                           Bukkit.getPluginManager().callEvent(new ClanDeleteEvent(player, clan));
                        } else {
                           player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageNoClan"));
                        }
                     } else {
                        this.clanConfiguration.playSound(player, "ClanLeave");
                        Bukkit.getPluginManager().callEvent(new ClanLeaveEvent(player, clan));
                        player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageLeaveClan"));
                     }
                  }
               }
            }

            if (args.length >= 2) {
               if (args[0].equalsIgnoreCase("create")) {
                  if (!this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanCreate"))) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.NoPermission"));
                     return false;
                  }

                  String name = args[1];
                  if (Main.getPlugin().getClanConfiguration().getBlacklistedNames().contains(name.toLowerCase())) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageClanNameBlacklisted"));
                     return false;
                  }

                  if (name.toCharArray().length > this.clanConfiguration.getClanNameLength()) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageTooLongClanName").replace("%length%", String.valueOf(this.clanConfiguration.getClanNameLength())));
                     return false;
                  }

                  if (this.clanConfiguration.getClan(player) != null) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageAlreadyInClan"));
                     return false;
                  }

                  boolean exists = this.clanConfiguration.exists(name);
                  boolean hasClan = this.clanConfiguration.getClan(player) != null;
                  if (exists || hasClan) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageCreateFailedExist").replace("%clan%", name));
                  }

                  if (!this.clanConfiguration.getClanNameMatcher().equals("") && !name.matches(this.clanConfiguration.getClanNameMatcher())) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageCreateNameMatcherTriggered"));
                     return false;
                  }

                  if (DepositHandler.depositPlayer(player)) {
                     boolean created = this.clanConfiguration.createClan(name, player);
                     if (!created) {
                        player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageCreateFailedExist").replace("%clan%", name));
                     } else {
                        this.clanConfiguration.playSound(player, "ClanEnter");
                        Bukkit.getPluginManager().callEvent(new ClanCreateEvent(player, name));
                        player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageCreateClanSuccess").replace("%clan%", name));
                     }
                  }
               }

               if (args[0].equalsIgnoreCase("invite")) {
                  if (!this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanInvite"))) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.NoPermission"));
                     return false;
                  }

                  String name = args[1];
                  Player client = Bukkit.getPlayerExact(name);
                  if (this.clanConfiguration.getClan(player) == null) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageNoClan"));
                  } else if (!this.clanConfiguration.getClanOwner(this.clanConfiguration.getClan(player)).equals(this.clanConfiguration.isOnlineMode() ? player.getUniqueId().toString() : player.getName())) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageNoClanOwner"));
                  } else if (client == null) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageInviteOffline").replace("%name%", name));
                  } else if (this.clanConfiguration.getClan(client) != null) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageInviteFailed").replace("%name%", name));
                  } else {
                     for(ClanInvite clanInvite : this.invites) {
                        if (clanInvite.getReceiver().getName().equals(name) && clanInvite.getSender().equals(player)) {
                           player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageInviteAlreadyReceived").replace("%name%", name));
                           return false;
                        }
                     }

                     if (this.clanConfiguration.isClanLimitEnabled() && this.clanConfiguration.getClanSize(this.clanConfiguration.getClan(player)) >= this.clanConfiguration.getClanLimit()) {
                        player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageInviteClanLimitReached"));
                        return false;
                     }

                     this.invites.add(new ClanInvite(player, client));
                     Bukkit.getPluginManager().callEvent(new ClanInviteEvent(player, client, this.clanConfiguration.getClan(player)));
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageInviteSendClan").replace("%name%", client.getName()));
                     this.sendClickableMessage(client, this.clanConfiguration.getMessages().getMessage("Commands.MessageInviteSendOwner").replace("%name%", player.getName()).replace("%clan%", this.clanConfiguration.getClan(player)), "/clan accept " + player.getName());
                  }
               }

               if (args[0].equalsIgnoreCase("accept")) {
                  if (!this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanAccept"))) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.NoPermission"));
                     return false;
                  }

                  String name = args[1];
                  ClanInvite invitation = null;

                  for(ClanInvite clanInvite : this.invites) {
                     if (clanInvite.getSender().getName().equals(name) && clanInvite.getReceiver().equals(player)) {
                        invitation = clanInvite;
                     }
                  }

                  if (invitation != null) {
                     if (this.clanConfiguration.getClan(player) != null) {
                        player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageAlreadyInClan"));
                        return false;
                     }

                     if (this.clanConfiguration.getClan(invitation.getSender()) != null) {
                        if (this.clanConfiguration.isClanLimitEnabled() && this.clanConfiguration.getClanSize(this.clanConfiguration.getClan(invitation.getSender())) >= this.clanConfiguration.getClanLimit()) {
                           player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageInviteClanLimitReached"));
                           return false;
                        }

                        if (invitation.getSender().isOnline()) {
                           invitation.getSender().sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageAcceptClanInvite").replace("%name%", invitation.getReceiver().getName()));
                        }

                        this.invites.remove(invitation);
                        boolean invited = this.clanConfiguration.addClient(this.clanConfiguration.getClan(invitation.getSender()), player);
                        if (invited) {
                           Bukkit.getPluginManager().callEvent(new ClanAcceptEvent(player, this.clanConfiguration.getClan(invitation.getSender())));
                           this.clanConfiguration.playSound(player, "ClanEnter");
                           player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageAcceptClanPlayer").replace("%clan%", this.clanConfiguration.getClan(player)));
                        } else {
                           player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageAcceptError"));
                        }
                     } else {
                        player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageAcceptFailed").replace("%name%", invitation.getSender().getName()));
                     }

                     return false;
                  }

                  player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageAcceptNoInvite").replace("%name%", name));
               }

               if (args[0].equalsIgnoreCase("kick")) {
                  if (!this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanKick"))) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.NoPermission"));
                     return false;
                  }

                  String name = args[1];
                  Player client = Bukkit.getPlayerExact(name);
                  String clan = this.clanConfiguration.getClan(player);
                  if (clan != null) {
                     if (this.clanConfiguration.getClanOwner(clan).equals(this.clanConfiguration.isOnlineMode() ? player.getUniqueId().toString() : player.getName())) {
                        boolean removed = this.clanConfiguration.removeClient(clan, name);
                        if (removed) {
                           if (client != null) {
                              client.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageKickSuccess").replace("%name%", player.getName()).replace("%clan%", this.clanConfiguration.getClan(player)));
                           }

                           player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageKickRemoved").replace("%name%", name));
                           String id = this.clanConfiguration.isOnlineMode() ? this.clanConfiguration.getUUID(name) : name;
                           if (id != null) {
                              Bukkit.getPluginManager().callEvent(new ClanKickEvent(player, id, clan));
                           }
                        } else {
                           player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageKickFailed").replace("%name%", name));
                        }
                     } else {
                        player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageNoClanOwner"));
                     }
                  } else {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageNoClan"));
                  }
               }

               if (args[0].equalsIgnoreCase("stats")) {
                  if (!this.clanConfiguration.hasPermission(player, this.clanConfiguration.getPermission("PermissionClanStats"))) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.NoPermission"));
                     return false;
                  }

                  String name = args[1];
                  if (this.clanConfiguration.getClan(name) != null) {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageStatsHeader"));
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageStatsSpace"));
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageStatsClanName").replace("%clan%", this.clanConfiguration.getPrefix(name)));
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageStatsClanKills").replace("%kills%", String.valueOf(this.clanConfiguration.getClanKills(name))));
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageStatsClanMembers").replace("%members%", this.clanConfiguration.getClanMembers(name)));
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageStatsSpace"));
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageStatsFooter"));
                  } else {
                     player.sendMessage(this.clanConfiguration.getMessages().getMessage("Commands.MessageNoClanExist"));
                  }
               }
            }
         }

         return false;
      }
   }

   private void sendClickableMessage(Player player, String displayedMessage, String command) {
      BaseComponent[] components = TextComponent.fromLegacyText(displayedMessage);
      ClickEvent clickEvent = new ClickEvent(Action.RUN_COMMAND, command);

      for(BaseComponent component : components) {
         component.setClickEvent(clickEvent);
      }

      player.spigot().sendMessage(components);
   }
}
