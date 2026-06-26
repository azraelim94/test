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

import org.lightning.digital.game.configs.administration.AdminConfig;
import org.lightning.digital.game.engines.events.models.EventTeam;
import org.lightning.digital.game.engines.events.services.CustomEventsService;
import org.lightning.digital.game.engines.events.services.EventService;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.engines.events.templates.Point;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.TemporaryPlayerTeam;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.model.team2.virtual_team.VirtualTeam;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.custom.bg.BgService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
public class TeamBattlegrounRegistration extends EventRegistrations {

	@Override
	public boolean canRegister(Player player, CustomEvent event) {
		if (hasCoolDown(player, event)) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANNOT_MAKE_INSTANCE_COOL_TIME);
			return false;
		}
		if (!player.isInTeam()) {
			List<Player> playersRegistered = CustomEventsService.getInstance().getRegisteredPlayers()
					.get(event.getEventId());
			if (playersRegistered.contains(player)) {
				TranslationService.getInstance().sendMessage(player,
						"Вы уже зарегистрировались на участие в этом ивенте.", "You already registered on this event.");
				return false;
			}
			if (event.getRegProperties().isNoobEvent()) {
				if (!player.isNoob() && player.getAccessLevel() < AdminConfig.GM_LEVEL) {
					TranslationService.getInstance().sendMessage(player,
							"Вы не являетесь новичком. Перемещение невозможно.",
							"You're not in novice status. Can't register.");
					return false;
				}
			}
			return true; // for solo players
		}

		int playersRequired = event.getRegProperties().getPlayersRequired()
				/ event.getRegProperties().getTeamsRequired();

		if (player.isInAlliance2()) {
			List<PlayerAlliance> registeredAli = CustomEventsService.getInstance().getRegisteredAlliances()
					.get(event.getEventId());
			if (registeredAli.contains(player.getPlayerAlliance2())) {
				TranslationService.getInstance().sendMessage(player,
						"Ваш альянс уже зарегистрирован на участие в этом ивенте.",
						"Your alliance is already registered on this event.");
				return false;
			}

			if (player.getPlayerAlliance2().getLeaderObject().getObjectId() != player.getObjectId()) {
				TranslationService.getInstance().sendMessage(player, "Для регистрации необходимо быть лидером альянса.",
						"To register you have to be alliance leader.");
				return false;
			}
			if (player.getPlayerAlliance2().getMembers()
					.size() > playersRequired/* && event.getRegProperties().isMaxPlayersRequired() */) {
				TranslationService.getInstance().sendMessage(player,
						"Для регистрации необходимо состоять в альянсе до " + playersRequired + " человек.",
						"To register you have to be in the party with " + playersRequired + " members limit.");
				return false;
			}
			if (playersRequired <= 6) {
				TranslationService.getInstance().sendMessage(player,
						"Для регистрации необходимо состоять в группе до " + playersRequired
								+ " человек включительно, или соло.",
						"To register you have to be in the party with " + playersRequired + " members limit.");
				return false;
			}
			return checkMembers(player, player.getPlayerAlliance2(), event);
		} else if (player.isInGroup2()) {
			List<PlayerGroup> groupsRegistered = CustomEventsService.getInstance().getRegisteredGroups()
					.get(event.getEventId());
			if (groupsRegistered.contains(player.getPlayerGroup2())) {
				TranslationService.getInstance().sendMessage(player,
						"Ваша группа уже зарегистрирована на участие в этом ивенте.",
						"Your party is already registered on this event.");
				return false;
			}
			if (player.getPlayerGroup2().getLeaderObject().getObjectId() != player.getObjectId()) {
				TranslationService.getInstance().sendMessage(player, "Для регистрации необходимо быть лидером группы.",
						"To register you have to be group leader.");
				return false;
			}
			if (player.getPlayerGroup2().getMembers()
					.size() > playersRequired/* && event.getRegProperties().isMaxPlayersRequired() */) {
				TranslationService.getInstance().sendMessage(player,
						"Для регистрации необходимо состоять в группе до " + playersRequired + " человек.",
						"To register you have to be in the party with " + playersRequired + " members limit.");
				return false;
			}
			return checkMembers(player, player.getPlayerGroup2(), event);
		}
		return false;
	}

	@Override
	public boolean canStart(CustomEvent event) {
		List<PlayerAlliance> regAlliances = CustomEventsService.getInstance().getRegisteredAlliances()
				.get(event.getEventId());
		List<PlayerGroup> regGroups = CustomEventsService.getInstance().getRegisteredGroups().get(event.getEventId());
		List<VirtualTeam> regTeams = CustomEventsService.getInstance().getRegisteredTeams().get(event.getEventId());
		List<Player> regPlayers = CustomEventsService.getInstance().getRegisteredPlayers().get(event.getEventId());
		excludeEmptyAlliances(regAlliances);
		excludeEmptyGroups(regGroups);
		excludeEmptyTeams(regTeams);
		excludeOfflinePlayers(regPlayers);

		int playersPerTeam = event.getRegProperties().getPlayersRequired()
				/ event.getRegProperties().getTeamsRequired();

		List<VirtualTeam> teamsCopy = new ArrayList<VirtualTeam>(regTeams);
		for (VirtualTeam currTeam : teamsCopy) {
			if (currTeam.size() >= playersPerTeam)
				continue;
			if (currTeam.size() == 0)
				continue;

			List<VirtualTeam> teamsToRemove = new ArrayList<VirtualTeam>();
			for (VirtualTeam nextTeam : regTeams) {
				if (currTeam.getLeader().getObjectId() == nextTeam.getLeader().getObjectId())
					continue;
				if (currTeam.size() + nextTeam.size() > playersPerTeam)
					continue;
				if (currTeam.size() >= playersPerTeam)
					break;
				if (nextTeam.size() == 0)
					continue;
				currTeam.merge(nextTeam);
				teamsToRemove.add(nextTeam);
			}
			regTeams.removeAll(teamsToRemove);
			teamsToRemove.clear();
			teamsToRemove = null;
		}
		teamsCopy.clear();
		teamsCopy = null;

//		int readyCheck = event.increaseReadynessCheck();
		List<VirtualTeam> teams = CustomEventsService.getInstance().getRegisteredTeams().get(event.getEventId());
		int teamsMatches = 0;
		for (VirtualTeam team : teams) {
			if (event.getRegProperties().isMaxPlayersRequired()) {
				if (team.size() >= playersPerTeam)
					teamsMatches++;
			} else {
				if (team.size() >= 2)
					teamsMatches++;
			}
		}

//		if(!event.isPermanentInstance()) {
//			if(event.getRegProperties().isMaxPlayersRequired()) {
//				if(teamsMatches > 0 && teamsMatches < event.getRegProperties().getTeamsRequired()) {
//					if(readyCheck > 0 && readyCheck % 10 == 0) {
//						announceEnoughTvTPlayers(teamsMatches, event);
//					}
//				}
//			}
//		}

		if (event.getRegProperties().isMaxPlayersRequired() == false && teamsMatches > 0) {
			return true;
		} else if (teamsMatches >= event.getRegProperties().getTeamsRequired()) {
			return true;
		} else {
			return false;
		}
	}

	@Override
	public void start(CustomEvent event) {
		List<VirtualTeam> teams = CustomEventsService.getInstance().getRegisteredTeams().get(event.getEventId());
		List<VirtualTeam> participants = new ArrayList<VirtualTeam>();
		int playersPerTeam = event.getRegProperties().getPlayersRequired()
				/ event.getRegProperties().getTeamsRequired();

		for (int i = 0; i < teams.size(); i++) {
			VirtualTeam participant = teams.get(i);
			if (event.getRegProperties().isMaxPlayersRequired() && participant.size() < playersPerTeam)
				continue;

			if (participants.size() < event.getRegProperties().getTeamsRequired()) {
				participants.add(participant);
			} else {
				break;
			}
		}
		teams.removeAll(participants);

		WorldMapInstance instance = null;
		if (event.isPermanentInstance()) {
			instance = event.getEventInstance();
		} else {
			instance = EventService.getInstance().getNextAvailableEventInstance(event);
		}

		List<TemporaryPlayerTeam<?>> resultTeams = new ArrayList<TemporaryPlayerTeam<?>>();
		if (playersPerTeam >= 2 && playersPerTeam <= 6) {
			for (VirtualTeam vt : participants)
				resultTeams.add(vt.toGroup());
		} else if (playersPerTeam > 6) {
			for (VirtualTeam vt : participants)
				resultTeams.add(vt.toAlliance());
		}

		teleport(event, resultTeams, instance);
//		announceEventInstanceCreated(event);

		participants.clear();
		resultTeams.clear();
	}

	@Override
	public void teleport(CustomEvent event, List<TemporaryPlayerTeam<?>> participants, WorldMapInstance instance) {
		int teamsCounter = 0;
		int playersPerTeam = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		for(TemporaryPlayerTeam<?> team : participants) {
			if(teamsCounter >= event.getRegProperties().getTeamsRequired())
				break;
			
			Point point = event.getEntryPoints().getPoints().get(teamsCounter);
			int playersCounter = 0;
			for(Player player : team.getOnlineMembers()) {
				if(playersCounter >= playersPerTeam) {
					break;
				}
				
				switch(teamsCounter) {
					case 0:
						player.getEventSettings().setEventTeam(EventTeam.GREEN);
						break;
					case 1:
						player.getEventSettings().setEventTeam(EventTeam.BLUE);
						break;
				}
				
				if(hasCoolDown(player, event)) {
					PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANNOT_MAKE_INSTANCE_COOL_TIME);
					continue;
				}
				if(event.getRegProperties().isSpawnPersonalRegistrator()) {
					BgService.getInstance().closeWaitWindow(player);
					BgService.getInstance().closeRegIcon(player);
				}
				EventService.getInstance().registerPlayerWithEvent(instance, player);
				TeleportService2.teleportToEvent(player, event.getWorldId(), instance.getInstanceId(), point.getX(), point.getY(), point.getZ(), (byte) point.getH());
				CustomEventsService.getInstance().getRegisteredPlayers().get(event.getEventId()).remove(player);
				super.cooldownEvent(player, event);
			  playersCounter++;
			}
			teamsCounter++;
		}
	}

	private static final TeamBattlegrounRegistration instance = new TeamBattlegrounRegistration();

	public static TeamBattlegrounRegistration getInstance() {
		return instance;
	}
}
