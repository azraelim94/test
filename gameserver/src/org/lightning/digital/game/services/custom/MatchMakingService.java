/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.services.custom;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.events.models.EntryType;
import org.lightning.digital.game.engines.events.services.EventService;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.engines.events.templates.Point;
import org.lightning.digital.game.engines.instance.services.InstanceService;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.autogroup.EntryRequestType;
import org.lightning.digital.game.model.gameobjects.player.Language;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.model.team2.group.PlayerGroupService;
import org.lightning.digital.game.model.team2.virtual_team.RankedVirtualTeam;
import org.lightning.digital.game.services.custom.bg.BgService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.world.WorldMapInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.utils.Rnd;


/**
 * @author ViAl
 *
 */
public class MatchMakingService {
	
	private static final Logger log = LoggerFactory.getLogger("CUSTOM_EVENTS_LOG");
	
	/*
	 * максимальное время ожидания, по истечении которого премейд закинет против группы рандомов
	 */
	private static final long PREMADE_VS_RANDOM_RANKED_MAX_WAITING_TIME = 7 * 60 * 1000;
	/*
	 * максимальное время ожидания, через которое премейд закинет против премейда не подходящего по рангу
	 */
	private static final long PREMADE_VS_PREMADE_MAX_WAITING_TIME = 5 * 60 * 1000;
	/*
	 * максимальное время ожидания, через которое соло игрока закинет против соло игрока не подходящего по рангу
	 */
	private static final long SOLO_VS_SOLO_MAX_WAITING_TIME = 5 * 60 * 1000;
	
	private static final MatchMakingService instance = new MatchMakingService();
	/**
	 * Список всех ивентов на которые будет закидывать игроков, отсортированный по размеру команды
	 * Размер премейда / ивенты под размер
	 */
	private Map<Integer, List<CustomEvent>> randomEvents = new HashMap<Integer, List<CustomEvent>>();
	/**
	 * Список доступных для регистрации размеров команд
	 */
	private List<Integer> availableFormats = new ArrayList<Integer>();
	
	private CustomEvent activeEvent = null;

	/**
	 * Все зарегистированные игроки
	 */
	private CopyOnWriteArrayList<RankedVirtualTeam> teams = new CopyOnWriteArrayList<RankedVirtualTeam>();
	
	private MatchMakingService() {
		log.info("MatchMakingService: initializing ");
		initEvents();
		scheduleCheckTask();
		log.info("MatchMakingService: initialized ");
	}
	
	private void initEvents() {
		List<CustomEvent> soloEvents = new ArrayList<CustomEvent>();
		List<CustomEvent> duoEvents = new ArrayList<CustomEvent>();
		List<CustomEvent> trioEvents = new ArrayList<CustomEvent>();
		List<CustomEvent> quadraEvents = new ArrayList<CustomEvent>();
		List<CustomEvent> hexaEvents = new ArrayList<CustomEvent>();

		for(CustomEvent event : DataManager.CUSTOM_EVENTS_DATA.getCustomEvents()) {
			if(!event.isRankedEvent())
				continue;
			if(!event.getRegProperties().isMaxPlayersRequired())
				continue;
			int playersReq = event.getRegProperties().getPlayersRequired();
			int teamsReq = event.getRegProperties().getTeamsRequired();
			int playersPerTeam = playersReq / (teamsReq > 0 ? teamsReq : playersReq);
			switch(playersPerTeam) {
				case 1:
					log.info("Added "+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+" to solo queue");
					soloEvents.add(event);
					break;
				case 2:
					log.info("Added "+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+" to duo queue");
					duoEvents.add(event);
					break;
				case 3:
					log.info("Added "+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+" to trio queue");
					trioEvents.add(event);
					break;
				case 4:
					log.info("Added "+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+" to quadra queue");
					quadraEvents.add(event);
					break;
				case 6:
					log.info("Added "+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+" to hexa queue");
					hexaEvents.add(event);
					break;
			}
			this.randomEvents.put(1, soloEvents);
			this.randomEvents.put(2, duoEvents);
			this.randomEvents.put(3, trioEvents);
			this.randomEvents.put(4, quadraEvents);
			this.randomEvents.put(6, hexaEvents);
			this.availableFormats.addAll(this.randomEvents.keySet());
		}
	}
	
	private void scheduleCheckTask() {
		ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if(activeEvent == null) {
				//debug("no active event");
				return;
			}
			
			sortByPoints(teams);
			
			int playersRegistered = 0;
			for(RankedVirtualTeam team : teams)
				playersRegistered += team.size();
			
			log.info("Trying to matchmake opponets for event. Teams: "+teams.size()+", players: "+playersRegistered);
			
			int playersReq = activeEvent.getRegProperties().getPlayersRequired();
			int teamsReq = activeEvent.getRegProperties().getTeamsRequired();
			int playersPerTeam = playersReq / (teamsReq > 0 ? teamsReq : playersReq);

			if(playersPerTeam > 1) {
					excludeEmptyTeams();
					checkPremadeVersusPremadeRanked();
					excludeEmptyTeams();
					checkPremadeVersusPremadeNoRanked(true);
					excludeEmptyTeams();
					createPremadesFromRandoms(true);
					checkRandomsVsRandoms(true);
					excludeEmptyTeams();
					checkPremadeVersusRandomsNoRanked(true);
			}
			else {
					excludeEmptyTeams();
					checkSoloVsSoloRanked();
					excludeEmptyTeams();
					checkSoloVsSoloNonRanked(true);
			}
		}, 60 * 1000, 60 * 1000);
	}
	
	private void checkPremadeVersusPremadeRanked() {
		int playersReq = activeEvent.getRegProperties().getPlayersRequired();
		int teamsReq = activeEvent.getRegProperties().getTeamsRequired();
		int playersPerTeam = playersReq / (teamsReq > 0 ? teamsReq : playersReq);

		for(RankedVirtualTeam team1 : teams) {
			if(team1.size() == 0 || team1.premadeSize() < playersPerTeam)
				continue;
			List<RankedVirtualTeam> participants = new ArrayList<RankedVirtualTeam>();
			participants.add(team1);
			for(RankedVirtualTeam team2 : teams) {
				if(team2.size() == 0 || team2.premadeSize() < playersPerTeam)
					continue;
				if(team1.getLeader().getObjectId() == team2.getLeader().getObjectId())
					continue;
				if(team1.size() != team2.size())
					continue;
//				if(!LadderRankEnum.canMatchMake(team1.ladderRank(), team2.ladderRank()))
//					continue;
				participants.add(team2);
			}
			tryToStart2(participants);
		}
	}
	
	private void checkPremadeVersusPremadeNoRanked(boolean forced) {
		int playersReq = activeEvent.getRegProperties().getPlayersRequired();
		int teamsReq = activeEvent.getRegProperties().getTeamsRequired();
		int playersPerTeam = playersReq / (teamsReq > 0 ? teamsReq : playersReq);

		for(RankedVirtualTeam team1 : teams) {
			if(team1.size() == 0 || team1.premadeSize() < playersPerTeam)
				continue;
			if(!forced && System.currentTimeMillis() - team1.creationTime() < PREMADE_VS_PREMADE_MAX_WAITING_TIME)
				continue;
			List<RankedVirtualTeam> participants = new ArrayList<RankedVirtualTeam>();
			participants.add(team1);
			for(RankedVirtualTeam team2 : teams) {
				if(team1.size() == 0 || team1.premadeSize() < playersPerTeam)
					continue;
				if(team1.getLeader().getObjectId() == team2.getLeader().getObjectId())
					continue;
				if(!forced && System.currentTimeMillis() - team1.creationTime() < PREMADE_VS_PREMADE_MAX_WAITING_TIME)
					continue;
				if(team1.size() != team2.size())
					continue;
				participants.add(team2);
			}
			tryToStart2(participants);
		}
	}
	
	private void checkPremadeVersusRandomsNoRanked(boolean forced) {
		int playersReq = activeEvent.getRegProperties().getPlayersRequired();
		int teamsReq = activeEvent.getRegProperties().getTeamsRequired();
		int playersPerTeam = playersReq / (teamsReq > 0 ? teamsReq : playersReq);

		for(RankedVirtualTeam team1 : teams) {
			if(team1.size() < playersPerTeam)
				continue;
			if(!forced && System.currentTimeMillis() - team1.creationTime() < PREMADE_VS_RANDOM_RANKED_MAX_WAITING_TIME)
				continue;
			List<RankedVirtualTeam> participants = new ArrayList<RankedVirtualTeam>();
			participants.add(team1);
			for(RankedVirtualTeam team2 : teams) {
				if(team2.size() < playersPerTeam)
					continue;
				if(!forced && System.currentTimeMillis() - team2.creationTime() < PREMADE_VS_RANDOM_RANKED_MAX_WAITING_TIME)
					continue;
				if(team1.getLeader().getObjectId() == team2.getLeader().getObjectId())
					continue;
				if(team1.size() != team2.size())
					continue;
				participants.add(team2);
			}
			tryToStart2(participants);
		}
	}
	
	
	private void createPremadesFromRandoms(boolean forced) {
		int playersReq = activeEvent.getRegProperties().getPlayersRequired();
		int teamsReq = activeEvent.getRegProperties().getTeamsRequired();
		int playersPerTeam = playersReq / (teamsReq > 0 ? teamsReq : playersReq);
		
		debug("Create groups from randoms, playersPerTeam: "+playersPerTeam);

		for(RankedVirtualTeam team1 : teams) {
			if(team1.premadeSize() >= playersPerTeam || team1.size() == 0)
				continue;
			List<RankedVirtualTeam> participants = new ArrayList<RankedVirtualTeam>();
			participants.add(team1);
			for(RankedVirtualTeam team2 : teams) {
				if(team2.premadeSize() >= playersPerTeam || team2.size() == 0)
					continue;
				if(team1.getLeader().getObjectId() == team2.getLeader().getObjectId())
					continue;
				if(team1.premadeSize() >= playersPerTeam || team2.premadeSize() >= playersPerTeam)
					continue;
//				if(!forced && !LadderRankEnum.canMatchMake(team1.ladderRank(), team2.ladderRank()))
//					continue;
				if(playersPerTeam <= 6 && team1.hasClass(team2.getLeader().getPlayerClass()))
					continue;
				if(playersPerTeam <= 6 && team1.hasSupport() && team2.hasSupport())
					continue;
				if(team1.size() + team2.size() > playersPerTeam)
					continue;
				if(team1.size() >= playersPerTeam)
					break;
				if(activeEvent.getRegProperties().getEntryType() == EntryType.COMBO_RACE_RANKED) {
					if(team1.race() != team2.race())
						continue;
				}
				team1.merge(team2);
				participants.add(team2);
			}
		}
	}
	
	private void checkRandomsVsRandoms(boolean forced) {
		int playersReq = activeEvent.getRegProperties().getPlayersRequired();
		int teamsReq = activeEvent.getRegProperties().getTeamsRequired();
		int maxTeamSize = playersReq / (teamsReq > 0 ? teamsReq : playersReq);

		for(RankedVirtualTeam team1 : teams) {
			if(team1.isSoloPlayer() || team1.size() == 0)
				continue;
			if(team1.premadeSize() >= maxTeamSize)
				continue;
			List<RankedVirtualTeam> participants = new ArrayList<RankedVirtualTeam>();
			participants.add(team1);
			for(RankedVirtualTeam team2 : teams) {
				if(team2.isSoloPlayer() || team2.size() == 0)
					continue;
				if(team2.premadeSize() >= maxTeamSize)
					continue;
				if(team1.getLeader().getObjectId() == team2.getLeader().getObjectId())
					continue;
				if(team1.size() != team2.size())
					continue;
//				if(!forced && !LadderRankEnum.canMatchMake(team1.ladderRank(), team2.ladderRank()))
//					continue;
				participants.add(team2);
			}
			tryToStart2(participants);
		}
	}
	
	private void checkSoloVsSoloRanked() {
		for(RankedVirtualTeam team1 : teams) {
			if(!team1.isSoloPlayer() || team1.size() == 0)
				continue;
			if(team1.premadeSize() != 1)
				continue;
			List<RankedVirtualTeam> participants = new ArrayList<RankedVirtualTeam>();
			participants.add(team1);
			for(RankedVirtualTeam team2 : teams) {
				if(!team2.isSoloPlayer() || team2.size() == 0)
					continue;
				if(team2.premadeSize() != 1)
					continue;
				if(team1.getLeader().getObjectId() == team2.getLeader().getObjectId())
					continue;
				if(team1.size() != team2.size())
					continue;
//				if(!LadderRankEnum.canMatchMake(team1.ladderRank(), team2.ladderRank()))
//					continue;
				participants.add(team2);
			}
			tryToStart2(participants);
		}
	}
	
	private void checkSoloVsSoloNonRanked(boolean forced) {
		for(RankedVirtualTeam team1 : teams) {
			if(!team1.isSoloPlayer() || team1.size() == 0)
				continue;
			if(team1.premadeSize() != 1)
				continue;
			if(!forced && System.currentTimeMillis() - team1.creationTime() < SOLO_VS_SOLO_MAX_WAITING_TIME)
				continue;
			List<RankedVirtualTeam> participants = new ArrayList<RankedVirtualTeam>();
			participants.add(team1);
			for(RankedVirtualTeam team2 : teams) {
				if(!team2.isSoloPlayer() || team2.size() == 0)
					continue;
				if(team2.premadeSize() != 1)
					continue;
				if(!forced && System.currentTimeMillis() - team2.creationTime() < SOLO_VS_SOLO_MAX_WAITING_TIME)
					continue;
				if(team1.getLeader().getObjectId() == team2.getLeader().getObjectId())
					continue;
				if(team1.size() != team2.size())
					continue;
				participants.add(team2);
			}
			tryToStart2(participants);
		}
	}
	
	/**
	 * Попытка закинуть участников на любой из активных ивентов подходящего формата
	 * @param participants
	 */
	@SuppressWarnings("unused")
	private void tryToStart(List<RankedVirtualTeam> participants) {
		if(participants.size() == 0)
			return;
		List<CustomEvent> events = getEvents(participants.get(0).size());
		if(events == null)
			return;
		List<CustomEvent> readyToRun = new ArrayList<CustomEvent>();
		for (CustomEvent event : events) {
			EntryType entryType = event.getRegProperties().getEntryType();
			switch (entryType) {
				case COMBO_TVT_RANKED:
					if (canStartVirtualTeamEvent(participants, event))
						readyToRun.add(event);
					break;
				case COMBO_RACE_RANKED:
					if (canStartVirtualTeamRaceEvent(participants, event))
						readyToRun.add(event);
					break;
			}
		}
		if(readyToRun.size() == 0)
			return;
		CustomEvent randomEvent = readyToRun.get(Rnd.get(0, readyToRun.size() - 1));
		EntryType entryType = randomEvent.getRegProperties().getEntryType();
		switch (entryType) {
			case COMBO_TVT_RANKED:
				startVirtualTeamEvent(participants, randomEvent);
				break;
			case COMBO_RACE_RANKED:
				startVirtualTeamRaceEvent(participants, randomEvent);
				break;
		}
	}
	
	/**
	 * Попытка закинуть участников на активный ивент
	 * @param participants
	 */
	private void tryToStart2(List<RankedVirtualTeam> participants) {
		if(participants.size() == 0)
			return;
		if(activeEvent == null)
			return;
		EntryType entryType = activeEvent.getRegProperties().getEntryType();
		switch (entryType) {
			case COMBO_TVT_RANKED:
				if (canStartVirtualTeamEvent(participants, activeEvent))
					startVirtualTeamEvent(participants, activeEvent);
				break;
			case COMBO_RACE_RANKED:
				if (canStartVirtualTeamRaceEvent(participants, activeEvent))
					startVirtualTeamRaceEvent(participants, activeEvent);
				break;
		}
	}

	
	private List<CustomEvent> getEvents(int teamSize) {
		return this.randomEvents.get(teamSize);
	}
	
	private boolean canStartVirtualTeamEvent(List<RankedVirtualTeam> participants, CustomEvent event) {
		int playersReq = event.getRegProperties().getPlayersRequired();
		int teamsReq = event.getRegProperties().getTeamsRequired();
		int playersPerTeam = playersReq / (teamsReq > 0 ? teamsReq : playersReq);
		
		int teamsMatches = 0;
		for(RankedVirtualTeam team : participants) {
			if(event.getRegProperties().isMaxPlayersRequired()) {
				if(team.size() >= playersPerTeam)
					teamsMatches++;
			}
			else {
				if(team.size() >= 2)
					teamsMatches++;
			}
		}
		
		if(event.getRegProperties().isMaxPlayersRequired() == false && teamsMatches > 0) {
			return true;
		}
		else if(teamsMatches >= event.getRegProperties().getTeamsRequired()) {
			return true;
		}
		else {
			return false;
		}
	}
	
	private boolean canStartVirtualTeamRaceEvent(List<RankedVirtualTeam> participants, CustomEvent event) {
		int playersReq = event.getRegProperties().getPlayersRequired();
		int teamsReq = event.getRegProperties().getTeamsRequired();
		int playersPerTeam = playersReq / (teamsReq > 0 ? teamsReq : playersReq);
		
		int elyosTeamsMatches = 0;
		int asmosTeamsMatches = 0;
		for(RankedVirtualTeam team : participants) {
			if(team.size() >= playersPerTeam) {
				if(team.race() == Race.ELYOS)
					elyosTeamsMatches++;
				else
					asmosTeamsMatches++;
			}
		}
		boolean enoughElyos = elyosTeamsMatches >= event.getRegProperties().getTeamsRequired() / 2;
		boolean enoughAsmos = asmosTeamsMatches >= event.getRegProperties().getTeamsRequired() / 2;

		if(event.getRegProperties().isMaxPlayersRequired() == false && (elyosTeamsMatches > 0 || asmosTeamsMatches > 0)) {
			return true;
		}
		else if(enoughElyos && enoughAsmos) {
			return true;
		}
		else {
			return false;
		}
	}
	
	private void startVirtualTeamEvent(List<RankedVirtualTeam> potentialTeams, CustomEvent event) {
		int playersReq = event.getRegProperties().getPlayersRequired();
		int teamsReq = event.getRegProperties().getTeamsRequired();
		int playersPerTeam = playersReq / (teamsReq > 0 ? teamsReq : playersReq);
		
		List<RankedVirtualTeam> participants = new ArrayList<RankedVirtualTeam>();
		
		for(int i=0; i < potentialTeams.size(); i++) {
			RankedVirtualTeam participant = potentialTeams.get(i);
			if(event.getRegProperties().isMaxPlayersRequired() && participant.size() < playersPerTeam)
				continue;
			
			if(participants.size() < event.getRegProperties().getTeamsRequired()) {
				participants.add(participant);
			}
			else {
				break;
			}
		}
		teams.removeAll(participants);

		teleportPlayers(participants, event);
		
		participants.clear();
	}
	
	private void startVirtualTeamRaceEvent(List<RankedVirtualTeam> potentialTeams, CustomEvent event) {
		int teamsPerRaceRequired = event.getRegProperties().getTeamsRequired() / 2;
		int playersReq = event.getRegProperties().getPlayersRequired();
		int teamsReq = event.getRegProperties().getTeamsRequired();
		int playersPerTeam = playersReq / (teamsReq > 0 ? teamsReq : playersReq);
		int totalTeams = 0;
		
		List<RankedVirtualTeam> elyos = new ArrayList<RankedVirtualTeam>();
		List<RankedVirtualTeam> asmos = new ArrayList<RankedVirtualTeam>();
		
		for(int i=0; i < potentialTeams.size(); i++) {
			RankedVirtualTeam team = potentialTeams.get(i);
			if(event.getRegProperties().isMaxPlayersRequired() && team.size() < playersPerTeam)
				continue;
			
			if(team.race() == Race.ELYOS && elyos.size() < teamsPerRaceRequired) {
				elyos.add(team);
				totalTeams++;
			}
			else if(team.race() == Race.ASMODIANS && asmos.size() < teamsPerRaceRequired) {
				asmos.add(team);
				totalTeams++;
			}
			if(totalTeams >= event.getRegProperties().getTeamsRequired()) {
				break;
			}
		}
		teams.removeAll(elyos);
		teams.removeAll(asmos);

		List<RankedVirtualTeam> resultTeams = new ArrayList<RankedVirtualTeam>();
		resultTeams.addAll(elyos);
		resultTeams.addAll(asmos);

		teleportPlayers(resultTeams, event);
		
		resultTeams.clear();
		elyos.clear();
		asmos.clear();
	}
	
	private void teleportPlayers(List<RankedVirtualTeam> participants, CustomEvent event) {
		WorldMapInstance instance = null;
		if (event.isPermanentInstance()) {
			instance = event.getEventInstance();
			if(instance == null) {
				WorldMapInstance newInstance = EventService.getInstance().getNextAvailableEventInstance(event);
				event.setEventInstance(newInstance);
			}
		}
		else {
			instance = EventService.getInstance().getNextAvailableEventInstance(event);
		}
		
		int playersReq = event.getRegProperties().getPlayersRequired();
		int teamsReq = event.getRegProperties().getTeamsRequired();
		int playersPerTeam = playersReq / (teamsReq > 0 ? teamsReq : playersReq);
		
		if(playersPerTeam == 1) {
			for(RankedVirtualTeam vt : participants)
				vt.toPlayer();
		}
		else if(playersPerTeam >= 2 && playersPerTeam <= 6) {
			for(RankedVirtualTeam vt : participants)
				vt.toGroup();
		}
		else if(playersPerTeam > 6) {
			for(RankedVirtualTeam vt : participants)
				vt.toAlliance();
		}
		
		List<Point> templatePoints = event.getEntryPoints().getPoints();
		int pointsCounter = 0;
		int teamsCounter = 0;
		
		for(RankedVirtualTeam team : participants) {
			if(teamsCounter >= event.getRegProperties().getTeamsRequired())
				break;
			Point rndPoint = templatePoints.get(pointsCounter);
			if(pointsCounter >= templatePoints.size()) {
				pointsCounter = 0;
			}
			else {
				pointsCounter++;
			}
			
			int playersCounter = 0;
			for(Player player : team.getMembers()) {
				if(playersCounter >= playersPerTeam) {
					break;
				}
				if(event.getRegProperties().isSpawnPersonalRegistrator()) {
					BgService.getInstance().closeWaitWindow(player);
					BgService.getInstance().closeRegIcon(player);
				}
				InstanceService.registerPlayerWithInstance(instance, player);
				TeleportService2.teleportToEvent(player, event.getWorldId(), instance.getInstanceId(), rndPoint.getX(), rndPoint.getY(), rndPoint.getZ(), (byte) rndPoint.getH());
			  playersCounter++;
			}
			teamsCounter++;
		}
		for(RankedVirtualTeam team : participants) {
			team.clearMembers();
		}
	}
	
	public void startRegistration(CustomEvent event) {
			this.activeEvent = event;
	}
	
	public void closeRegistration(CustomEvent event) {		
		int playersRegistered = 0;
		for(RankedVirtualTeam team : teams)
			playersRegistered += team.size();
		
		log.info("Event \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\", id:"+event.getEventId()+",closed. Trying to FORCE matchmake opponets for event. Teams: "+teams.size()+", players: "+playersRegistered);
		
		sortByPoints(teams);
		
		int playersReq = activeEvent.getRegProperties().getPlayersRequired();
		int teamsReq = activeEvent.getRegProperties().getTeamsRequired();
		int playersPerTeam = playersReq / (teamsReq > 0 ? teamsReq : playersReq);

		if(playersPerTeam > 1) {
				excludeEmptyTeams();
				log.info("Trying to matchmake premade vs premade with rank condition");
				checkPremadeVersusPremadeRanked();
				excludeEmptyTeams();
				log.info("Trying to matchmake premade vs premade WITHOUT rank condition");
				checkPremadeVersusPremadeNoRanked(true);
				excludeEmptyTeams();
				log.info("Trying to create premades from random players WITHOUT rank condition");
				createPremadesFromRandoms(true);
				log.info("Trying to matchmake premades from randoms WITHOUT rank condition");
				checkRandomsVsRandoms(true);
				excludeEmptyTeams();
				log.info("Trying to matchmake premades vs randoms WITHOUT rank condition");
				checkPremadeVersusRandomsNoRanked(true);
		}
		else {
				excludeEmptyTeams();
				checkSoloVsSoloRanked();
				excludeEmptyTeams();
				checkSoloVsSoloNonRanked(true);
		}
		
		for(RankedVirtualTeam team : teams)
			team.onRegClose();
		teams.clear();
		this.activeEvent = null;
	}
	
	public void register(Player player) {
		if(!canRegister(player))
			return;
		if(player.isInTeam()) {
			for(Player p : player.getCurrentTeam().getOnlineMembers()) {
				cancelPrevRegistration(p);
				TranslationService.getInstance().sendMessage(p,
					"Ваша группа зарегистрирована на ивент \""+activeEvent.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\".",
					"Your party registered on event \""+activeEvent.getDescriptions().getDescription(Language.ENGLISH).getName()+"\".");
				BgService.getInstance().closeRegIcon(p);
				BgService.getInstance().openWaitWindow(p, EntryRequestType.GROUP_ENTRY.getId());
			}
		}
		else {
			cancelPrevRegistration(player);
			TranslationService.getInstance().sendMessage(player, 
				"Вы зарегистрированы на ивент \""+activeEvent.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\".",
				"You registered on event \""+activeEvent.getDescriptions().getDescription(Language.ENGLISH).getName()+"\".");
			BgService.getInstance().closeRegIcon(player);
			BgService.getInstance().openWaitWindow(player, EntryRequestType.NEW_GROUP_ENTRY.getId());
		}
	
		if(player.isInAlliance2())
			this.teams.add(new RankedVirtualTeam(player.getPlayerAlliance2()));
		else if(player.isInGroup2())
			this.teams.add(new RankedVirtualTeam(player.getPlayerGroup2()));
		else
			this.teams.add(new RankedVirtualTeam(player));
	}
	
	public void cancelRegister(Player player) {
		cancelPrevRegistration(player);
	}
	
	private boolean canRegister(Player player) {
		if(isRegistered(player)) {
			TranslationService.getInstance().sendMessage(player, "Вы уже зарегистрированы", "You already registered");
			return false;
		}
		if(player.isInTeam()) {
			if(player.getCurrentTeam().getLeaderObject().getObjectId() != player.getObjectId()) {
			  TranslationService.getInstance().sendMessage(player, "Для регистрации необходимо быть лидером группы",
				  "To register you have to be groupe leader.");
			  return false;
			}
			
			int playersRequired = activeEvent.getRegProperties().getPlayersRequired() / activeEvent.getRegProperties().getTeamsRequired();

		  if(player.getCurrentTeam().getMembers().size() > playersRequired) {
			  TranslationService.getInstance().sendMessage(player, "Для регистрации необходимо состоять в группе до "+playersRequired + " человек",
					  "To register you have to be in the group with max "+playersRequired + " members");
			  return false;
		  }
		  if(!this.availableFormats.contains(player.getCurrentTeam().getMembers().size())) {
			  TranslationService.getInstance().sendMessage(player, "Регистрация доступна для групп из 2,3,6 человек",
				  "To register you have to be in the group with 2,3,6 members");
			  return false;
		  }
		}
		return true;
	}
	
	private boolean isRegistered(Player player) {
		for(RankedVirtualTeam rvt : teams) {
			if(rvt.hasMember(player))
				return true;
		}
		return false;
	}
	
	private void cancelPrevRegistration(Player player) {
		for(RankedVirtualTeam team : teams)
			if(team.hasMember(player)) {
				if(player.isInTeam()) {
					 if(player.getCurrentTeam().getLeaderObject().getObjectId() == player.getObjectId()) {
						 if(player.isInAlliance2()) {
							 for(Player member : player.getCurrentTeam().getMembers()) {
								 if(!team.hasMember(member))
									 continue;
								team.removeMember(member);
								BgService.getInstance().closeWaitWindow(member);
								BgService.getInstance().showRegIcon(member);
							 }
						 }
						 else if(player.isInGroup2()) {
							for (Player member : player.getCurrentTeam().getMembers()) {
								if (!team.hasMember(member))
									continue;
								team.removeMember(member);
								BgService.getInstance().closeWaitWindow(member);
								BgService.getInstance().showRegIcon(member);
							}
						 }
						 else {
							 team.removeMember(player);
							 BgService.getInstance().closeWaitWindow(player);
							 BgService.getInstance().showRegIcon(player);
						 }
					 }
					 else {
						 team.removeMember(player);
						 BgService.getInstance().closeWaitWindow(player);
						 BgService.getInstance().showRegIcon(player);
					 }
				}
				else {
					team.removeMember(player);
					BgService.getInstance().closeWaitWindow(player);
					BgService.getInstance().showRegIcon(player);
				}
			}
	}
	
	private void excludeEmptyTeams() {
		List<RankedVirtualTeam> toRemove = new ArrayList<RankedVirtualTeam>();
		for(RankedVirtualTeam team : teams) {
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
	
	private void sortByPoints(List<RankedVirtualTeam> src) {
		try {
			ArrayList<RankedVirtualTeam> temp = new ArrayList<RankedVirtualTeam>(src.size());
			temp.addAll(src);
			Collections.sort(temp, pointsComparator);
			src.clear();
			src.addAll(temp);
			temp.clear();
			temp = null;
		}
		catch(Exception e) {
			log.error("Error while sorting players", e);
		}
	}
	
	public List<RankedVirtualTeam> sortByRank(List<RankedVirtualTeam> src) {
		Collections.sort(src);
		return src;
	}
	
	private static final Comparator<RankedVirtualTeam> pointsComparator=  new Comparator<RankedVirtualTeam>() {
		@Override
		public int compare(RankedVirtualTeam vt1, RankedVirtualTeam vt2) {
			return vt1.ladderPoints() - vt2.ladderPoints();
		}
	};
	
//	private static final Comparator<RankedVirtualTeam> rankComparator=  new Comparator<RankedVirtualTeam>() {
//		@Override
//		public int compare(RankedVirtualTeam vt1, RankedVirtualTeam vt2) {
//			return vt1.ladderRank().getId() - vt2.ladderRank().getId();
//		}
//	};
	
	public static void debug(Object msg) {
		System.out.println(msg);
	}
	
	public static MatchMakingService getInstance() {
		return instance;
	}

}
