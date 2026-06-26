/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.engines.events.registration;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.engines.events.services.AccountEventCooldownService;
import org.lightning.digital.game.engines.events.services.EventCooldownListService;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Language;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.RequestResponseHandler;
import org.lightning.digital.game.model.team.legion.Legion;
import org.lightning.digital.game.model.team2.TemporaryPlayerTeam;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.model.team2.group.PlayerGroupService;
import org.lightning.digital.game.model.team2.virtual_team.VirtualTeam;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUESTION_WINDOW;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
public abstract class EventRegistrations {

	// private static final Logger log =
	// LoggerFactory.getLogger("EVENT_ENGINE_LOG");

	public abstract boolean canRegister(Player player, CustomEvent event);

	public abstract boolean canStart(CustomEvent event);

	public abstract void start(CustomEvent event);

	public abstract void teleport(CustomEvent event, List<TemporaryPlayerTeam<?>> participants, WorldMapInstance inst);

	public static boolean hasCoolDown(Player player, CustomEvent event) {
//		if (EventCooldownListService.getInstance().isCooldownEvent(player, event.getEventId())) {
//			long reuseTime = EventCooldownListService.getInstance().getEventCooldownTime(player, event.getEventId());
//			int hours = (int) ((reuseTime - System.currentTimeMillis()) / 1000 / 60 / 60);
//			int mins = (int) ((reuseTime - System.currentTimeMillis()) / 1000 / 60 % 60);
//			String[] args = {String.valueOf(hours), String.valueOf(mins)};
//			TranslationService.getInstance().sendFormtTranslationMessage(player, 100035, 2, args);
//			return true;
//		}
		switch(event.getCooldownSettings().getCooldownType()) {
			case PLAYER:
				if (EventCooldownListService.getInstance().isCooldownEvent(player, event.getEventId())) {
					long reuseTime = EventCooldownListService.getInstance().getEventCooldownTime(player, event.getEventId());
					int hours = (int) ((reuseTime - System.currentTimeMillis()) / 1000 / 60 / 60);
					int mins = (int) ((reuseTime - System.currentTimeMillis()) / 1000 / 60 % 60);
					String[] args = {String.valueOf(hours), String.valueOf(mins)};
					TranslationService.getInstance().sendFormtTranslationMessage(player, 100035, 2, args);
					return true;
				}
				else
					return false;
			case ACCOUNT:
				if (AccountEventCooldownService.getInstance().isCooldownEvent(player, event.getEventId())) {
					long reuseTime = AccountEventCooldownService.getInstance().getEventCooldownTime(player, event.getEventId());
					int hours = (int) ((reuseTime - System.currentTimeMillis()) / 1000 / 60 / 60);
					int mins = (int) ((reuseTime - System.currentTimeMillis()) / 1000 / 60 % 60);
					String[] args = {String.valueOf(hours), String.valueOf(mins)};
					TranslationService.getInstance().sendFormtTranslationMessage(player, 100035, 2, args);
					return true;
				}
				else
					return false;	
		}
	return false;
	}

	public void closeRegistrationEventPlayer(Player player, List<Player> groupsRegistered) {
		RequestResponseHandler responseHandler = new RequestResponseHandler(player) {
			public void acceptRequest(Creature requester, Player responder) {
				groupsRegistered.remove(player);
				TranslationService.getInstance().sendColorMessage(player, Color.CANCEL,
						"Вы отменили регистрацию на ивент.", "Your cancel registration to the event.");
				return;
			}

			public void denyRequest(Creature requester, Player responder) {
				TranslationService.getInstance().sendColorMessage(player, Color.CANCEL,
						"Ожидайте телепортации на ивент.", "Expect teleportation to the event.");
				return;
			}
		};
		boolean requested = player.getResponseRequester().putRequest(902247, responseHandler);
		if (requested) {
			if (player.getLanguage() == Language.RUSSIAN)
				PacketSendUtility.sendPacket(player,
						new SM_QUESTION_WINDOW(902247, 0, 0, "Желаете отменить регистрацию на ивент?"));
			else
				PacketSendUtility.sendPacket(player,
						new SM_QUESTION_WINDOW(902247, 0, 0, "Would you like to cancel registration for the event?"));
			return;
		}
	}

	public void closeRegistrationEventGroup(Player player, List<PlayerGroup> groupsRegistered) {
		RequestResponseHandler responseHandler = new RequestResponseHandler(player) {
			public void acceptRequest(Creature requester, Player responder) {
				groupsRegistered.remove(player.getPlayerGroup2());
				TranslationService.getInstance().sendColorMessage(player, Color.CANCEL,
						"Вы отменили регистрацию на ивент.", "Your cancel registration to the event.");
				return;
			}

			public void denyRequest(Creature requester, Player responder) {
				TranslationService.getInstance().sendColorMessage(player, Color.CANCEL,
						"Ожидайте телепортации на ивент.", "Expect teleportation to the event.");
				return;
			}
		};
		boolean requested = player.getResponseRequester().putRequest(902247, responseHandler);
		if (requested) {
			if (player.getLanguage() == Language.RUSSIAN)
				PacketSendUtility.sendPacket(player,
						new SM_QUESTION_WINDOW(902247, 0, 0, "Желаете отменить регистрацию на ивент?"));
			else
				PacketSendUtility.sendPacket(player,
						new SM_QUESTION_WINDOW(902247, 0, 0, "Would you like to cancel registration for the event?"));
			return;
		}
	}

	public void closeRegistrationEventAlliance(Player player, List<PlayerAlliance> groupsRegistered) {
		RequestResponseHandler responseHandler = new RequestResponseHandler(player) {
			public void acceptRequest(Creature requester, Player responder) {
				groupsRegistered.remove(player.getPlayerAlliance2());
				TranslationService.getInstance().sendColorMessage(player, Color.CANCEL,
						"Вы отменили регистрацию на ивент.", "Your cancel registration to the event.");
				return;
			}

			public void denyRequest(Creature requester, Player responder) {
				TranslationService.getInstance().sendColorMessage(player, Color.CANCEL,
						"Ожидайте телепортации на ивент.", "Expect teleportation to the event.");
				return;
			}
		};
		boolean requested = player.getResponseRequester().putRequest(902247, responseHandler);
		if (requested) {
			if (player.getLanguage() == Language.RUSSIAN)
				PacketSendUtility.sendPacket(player,
						new SM_QUESTION_WINDOW(902247, 0, 0, "Желаете отменить регистрацию на ивент?"));
			else
				PacketSendUtility.sendPacket(player,
						new SM_QUESTION_WINDOW(902247, 0, 0, "Would you like to cancel registration for the event?"));
			return;
		}
	}

	public void closeRegistrationEventLegion(Player player, List<Legion> legionRegistered) {
		RequestResponseHandler responseHandler = new RequestResponseHandler(player) {
			public void acceptRequest(Creature requester, Player responder) {
				legionRegistered.remove(player.getLegion());
				TranslationService.getInstance().sendColorMessage(player, Color.CANCEL,
						"Вы отменили регистрацию на ивент.", "Your cancel registration to the event.");
				return;
			}

			public void denyRequest(Creature requester, Player responder) {
				TranslationService.getInstance().sendColorMessage(player, Color.CANCEL,
						"Ожидайте телепортации на ивент.", "Expect teleportation to the event.");
				return;
			}
		};
		boolean requested = player.getResponseRequester().putRequest(902247, responseHandler);
		if (requested) {
			if (player.getLanguage() == Language.RUSSIAN)
				PacketSendUtility.sendPacket(player,
						new SM_QUESTION_WINDOW(902247, 0, 0, "Желаете отменить регистрацию на ивент?"));
			else
				PacketSendUtility.sendPacket(player,
						new SM_QUESTION_WINDOW(902247, 0, 0, "Would you like to cancel registration for the event?"));
			return;
		}
	}
	
	public void excludeEmptyAlliances(List<PlayerAlliance> teams) {
		List<PlayerAlliance> toRemove = new ArrayList<PlayerAlliance>();
		for(PlayerAlliance team : teams) {
			for(Player member : team.getMembers()) {
				if(!member.isOnline()) {
					PlayerAllianceService.removePlayer(member);
				}
			}
			if(team.getMembers().size() == 0)
				toRemove.add(team);
		}
		teams.removeAll(toRemove);
		toRemove.clear();
		toRemove = null;
	}
	
	public void excludeEmptyGroups(List<PlayerGroup> teams) {
		List<PlayerGroup> toRemove = new ArrayList<PlayerGroup>();
		for(PlayerGroup team : teams) {
			for(Player member : team.getMembers()) {
				if(!member.isOnline()) {
					PlayerGroupService.removePlayer(member);
				}
			}
			if(team.getMembers().size() == 0) {
				toRemove.add(team);
			}
		}
		teams.removeAll(toRemove);
		toRemove.clear();
		toRemove = null;
	}
	
	public void excludeEmptyTeams(List<VirtualTeam> teams) {
		List<VirtualTeam> toRemove = new ArrayList<VirtualTeam>();
		for(VirtualTeam team : teams) {
			List<Player> membersToRemove = new ArrayList<Player>();
			for(Player member : team.getMembers()) {
				if(!member.isOnline()) {
					PlayerGroupService.removePlayer(member);
					PlayerAllianceService.removePlayer(member);
					membersToRemove.add(member);
				}
			}
			if(!membersToRemove.isEmpty()) {
				team.removeMembers(membersToRemove);
				membersToRemove.clear();
			}
			
			if(team.size() == 0) {
				toRemove.add(team);
			}
		}
		teams.removeAll(toRemove);
		toRemove.clear();
		toRemove = null;
	}
	
	public void excludeOfflinePlayers(List<Player> players) {
		List<Player> toRemove = new ArrayList<Player>();
		for(Player player : players) {
			if(!player.isOnline())
				toRemove.add(player);
		}
		players.removeAll(toRemove);
		toRemove.clear();
		toRemove = null;
	}
	
	public boolean isAllowedClass(Player player, CustomEvent event) {
		if(event.getAllowedClasses() == null)
			return true;
		for(PlayerClass pc : event.getAllowedClasses()) {
			if(pc.equals(PlayerClass.ALL))
				return true;
			if(player.getPlayerClass().equals(pc))
				return true;
		}
		return false;
	}
	
	/**
	 * custom for mix fight mostly
	 */
	public static boolean isUniqueProfession(PlayerClass pc) {
	   switch(pc) {
		   case GLADIATOR:
		   case TEMPLAR:
				return true;
		   default:
			   return false;
	   }
	}
	
	public boolean checkMembers(Player leader, TemporaryPlayerTeam<?> team, CustomEvent event) {
		for (Player member : team.getMembers()) {
			if (hasCoolDown(member, event)) {
				TranslationService.getInstance().sendMessage(leader, member.getName() + " имеет откат. Перемещение невозможно.",
						member.getName() + " has cooldown. Can't register.");
				return false;
			}
			if(!isAllowedClass(member, event)) {
				TranslationService.getInstance().sendMessage(leader, member.getName() + " не подходит по классу. Допустимые классы:"+event.aClasses+". Перемещение невозможно.",
						member.getName() + " is in restricted classes list. Allowed classes:"+event.aClasses+". Can't register.");
				return false;
			}
			if (event.getRegProperties().isNoobEvent()) {
				if (!member.isNoob() && leader.getAccessLevel() == 0) {
					TranslationService.getInstance().sendMessage(leader, member.getName() + " не является новичком. Перемещение невозможно.",
							member.getName() + " is not in novice status. Can't register.");
					return false;
				}
			}
			if(event.getRegProperties().isNoNoobPlayer() && member.isNoob()) {
				TranslationService.getInstance().sendMessage(leader, member.getName() + " является новичком. Перемещение невозможно.",
						member.getName() + " is in novice status. Can't register.");
				return false;
			}
			if(member.getLevel() < event.getRegProperties().getMinLevel()) {
				TranslationService.getInstance().sendMessage(leader, "Минимальный уровень: "+event.getRegProperties().getMinLevel()+". Игрок "+member.getName()+" не проходит по уровню.",
						"Minimum level: "+event.getRegProperties().getMinLevel()+". Player "+member.getName()+" doesn't match this criteria.");
				return false;
			}
			if(member.getLevel() > event.getRegProperties().getMaxLevel()) {
				TranslationService.getInstance().sendMessage(leader, "Максимальный уровень: "+event.getRegProperties().getMaxLevel()+". Игрок "+member.getName()+" не проходит по уровню.",
						"Maximum level: "+event.getRegProperties().getMaxLevel()+". Player "+member.getName()+" doesn't match this criteria.");
				return false;
			}
			//Ban on repeating classes
			if(event.getRegProperties().isNoSameClasses()) {
				for(Player m : leader.getCurrentTeam().getMembers()) {
					if(member.getObjectId() != m.getObjectId() && member.getPlayerClass() == m.getPlayerClass()) {
						TranslationService.getInstance().sendMessage(leader, 
								"На данном ивенте запрещены повторяющиеся классы. Повторяется: " + member.getPlayerClass(),
								"No duplicate classes on this event. Duplicate class: " + member.getPlayerClass());
						return false;
					}
				}
			}
			if(event.getRegProperties().isNoSameProfessions()) {
				for(Player m : leader.getCurrentTeam().getMembers()) {
					if(member.getObjectId() != m.getObjectId()) {
						if(isUniqueProfession(member.getPlayerClass()) && isUniqueProfession(m.getPlayerClass())) {
							TranslationService.getInstance().sendMessage(leader, 
									"На данном ивенте запрещены повторяющиеся профессии. Повторяется: " + member.getPlayerClass(),
									"No duplicate classes on this event. Duplicate class: " + member.getPlayerClass());
							return false;
						}
					}
				}
			}
			PlayerClass[] uniqueClasses = event.getRegProperties().getUniqueClasses();
			for(PlayerClass pc : uniqueClasses) {
				int match = 0;
				for(Player m : leader.getCurrentTeam().getMembers()) {
					if(m.getPlayerClass() == pc)
						match++;
					if(match > 1) {
						TranslationService.getInstance().sendMessage(leader, 
								"На данном ивенте запрещен повтор следующего класса: " +m.getPlayerClass(),
								"No more than one player of next class allowed on this event: "+m.getPlayerClass());
						return false;
					}
				}
			}
			if(event.getRegProperties().isNoSameClassesCustom()) {
				for(Player m : leader.getCurrentTeam().getMembers()) {
					if((member.getObjectId() != m.getObjectId() && member.getPlayerClass() == PlayerClass.GLADIATOR && m.getPlayerClass() == PlayerClass.TEMPLAR) ||
						member.getObjectId() != m.getObjectId() && member.getPlayerClass() == PlayerClass.GLADIATOR && m.getPlayerClass() == PlayerClass.RIDER ||
						member.getObjectId() != m.getObjectId() && member.getPlayerClass() == PlayerClass.RIDER && m.getPlayerClass() == PlayerClass.TEMPLAR) {
						TranslationService.getInstance().sendColorMessage(leader, Color.ERROR,
								"Для регистрации, необходимо чтобы в группе был лишь один из этих классов: Гладиатор, Страж, Пилот",
								"To register, it is necessary that the group has only one of these classes: Gladiator, Templar, Rider");
						return false;
					}
				}
			}
			
		}
		return true;
	}
	
	public boolean checkCooldown(Player player, CustomEvent event) {
		if (hasCoolDown(player, event)) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANNOT_MAKE_INSTANCE_COOL_TIME);
			return true;
		}
		return false;
	}

	public static void cooldownEvent(Player player, CustomEvent event) {
		long useDelay = event.getCooldownSettings().getCooldownTime();
		if (useDelay > 0) {
			switch (event.getCooldownSettings().getCooldownType()) {
				case PLAYER:
					EventCooldownListService.getInstance().addEventCooldown(player, event.getEventId(),
							System.currentTimeMillis() + (useDelay * 60 * 1000));
					break;
				case ACCOUNT:
					AccountEventCooldownService.getInstance().addEventCooldown(player, event.getEventId(),
							System.currentTimeMillis() + (useDelay * 60 * 1000));
					break;
				}
		}
	}
}
