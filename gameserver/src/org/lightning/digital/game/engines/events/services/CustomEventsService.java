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
package org.lightning.digital.game.engines.events.services;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.lightning.digital.game.configs.administration.AdminConfig;
import org.lightning.digital.game.configs.main.PvpServerConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.events.models.EntryType;
import org.lightning.digital.game.engines.events.registration.ComboAllianceRegistrationType;
import org.lightning.digital.game.engines.events.registration.DeathmatchRegistrationType;
import org.lightning.digital.game.engines.events.registration.EventRegistrations;
import org.lightning.digital.game.engines.events.registration.MixFightGroupRegistrationType;
import org.lightning.digital.game.engines.events.registration.SingleRegistrationType;
import org.lightning.digital.game.engines.events.registration.TeamBattlegrounRegistration;
import org.lightning.digital.game.engines.events.tasks.EventRegistrationCloseTask;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.engines.events.templates.Point;
import org.lightning.digital.game.engines.events.templates.RegistratorSpawn;
import org.lightning.digital.game.engines.events.templates.Schedule;
import org.lightning.digital.game.engines.events.templates.Schedule.ScheduleType;
import org.lightning.digital.game.engines.spawn.SpawnEngine;
import org.lightning.digital.game.engines.spawn.models.VisibleObjectSpawner;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.autogroup.EntryRequestType;
import org.lightning.digital.game.model.gameobjects.AionObject;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Language;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team.legion.Legion;
import org.lightning.digital.game.model.team2.TeamType;
import org.lightning.digital.game.model.team2.TemporaryPlayerTeam;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.model.team2.group.PlayerGroupService;
import org.lightning.digital.game.model.team2.virtual_team.VirtualTeam;
import org.lightning.digital.game.model.templates.custom_events_schedule.EventsList;
import org.lightning.digital.game.model.templates.custom_events_schedule.ScheduleGroup2;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_ALLIANCE_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_GROUP_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.LegionService;
import org.lightning.digital.game.services.custom.ColoredMessagesService;
import org.lightning.digital.game.services.custom.MatchMakingService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.custom.bg.BgService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.Pair;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.WorldMapInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.services.CronService;
import com.aionemu.commons.utils.Rnd;


/**
 * @author ViAl
 *
 */
public class CustomEventsService {
	
	private static final Logger log = LoggerFactory.getLogger("CUSTOM_EVENTS_LOG");
	
	private Map<ScheduleType, List<Pair<CustomEvent,Schedule>>> randomRunEvents;
	/**
	 * Event id - player id
	 */
	private ConcurrentHashMap<Integer, List<Player>> registeredPlayers;
	/**
	 * Event id - PlayerGroup
	 */
	private ConcurrentHashMap<Integer, List<PlayerGroup>> registeredGroups;
	/**
	 * Event id - PlayerAlliance
	 */
	private ConcurrentHashMap<Integer, List<PlayerAlliance>> registeredAlliances;
	/**
	 * Event id - Legion
	 */
	private ConcurrentHashMap<Integer, List<Legion>> registeredLegions;
	/**
	 * Event id - VirtualTeam
	 */
	private ConcurrentHashMap<Integer, List<VirtualTeam>> registeredTeams;
	/**
	 * Event id - CustomEvent
	 */
	private ConcurrentHashMap<Integer, CustomEvent> activeEvents;
	
	/**
	 * ScheduleType - RegistrationCloseTask, for all tasks except SELF_EXPRESSION
	 * TODO: need to rework with Future<?>
	 */
	private ConcurrentHashMap<String, EventRegistrationCloseTask> regCloseTasks;
	
	public static final CustomEventsService getInstance() {
		return SingletonHolder.instance;
	}
	
	private CustomEventsService() {
		
		for(ScheduleGroup2 scheduleGroup : DataManager.CUSTOM_EVENTS_SCHEDULE_DATA.getScheduleGroups()) {
			for(EventsList eventsList : scheduleGroup.getList()) {
				Iterator<Integer> eventsIter = eventsList.getIds().iterator();
				while(eventsIter.hasNext()) {
					Integer eventId = eventsIter.next();
					CustomEvent event = DataManager.CUSTOM_EVENTS_DATA.getCustomEvent(eventId);
					if(event == null) {
						eventsIter.remove();
						continue;
					}
					if(!event.isEnabled()) {
						eventsIter.remove();
						event.setActiveSchedule(scheduleGroup);
						continue;
					}
					event.setActiveSchedule(scheduleGroup);
				}
			}
			log.info("Scheduled events start, events group: "+scheduleGroup.getName()+", cron:"+scheduleGroup.getCron());

			CronService.getInstance().schedule(() -> {
				int randomEventId = scheduleGroup.getRandomEvent();
				if(randomEventId == 0) {
					log.warn("Unable to launch random event! Event id 0! ScheduleGroup: "+scheduleGroup.getName());
					return;
				}
				
				log.warn("RND EVENT ID =" +  randomEventId);
				
				CustomEvent customEvent = DataManager.CUSTOM_EVENTS_DATA.getCustomEvent(randomEventId);
				openEventRegistration(customEvent, scheduleGroup);
			}, scheduleGroup.getCron());
		}
		
		this.randomRunEvents = new HashMap<ScheduleType, List<Pair<CustomEvent,Schedule>>>();
		this.activeEvents = new ConcurrentHashMap<Integer, CustomEvent>();
		for(ScheduleType queue : ScheduleType.values()) {
			this.randomRunEvents.put(queue, new ArrayList<Pair<CustomEvent,Schedule>>());
		}
		this.registeredPlayers = new ConcurrentHashMap<Integer, List<Player>>();
		this.registeredGroups = new ConcurrentHashMap<Integer, List<PlayerGroup>>();
		this.registeredAlliances = new ConcurrentHashMap<Integer, List<PlayerAlliance>>();
		this.registeredLegions = new ConcurrentHashMap<Integer, List<Legion>>();
		this.registeredTeams = new ConcurrentHashMap<Integer, List<VirtualTeam>>();
		this.regCloseTasks = new ConcurrentHashMap<String, EventRegistrationCloseTask>();
		
		for(final CustomEvent ce : DataManager.CUSTOM_EVENTS_DATA.getCustomEvents()) {
			if(!validateEvent(ce)) {
				continue;
			}
			
			switch(ce.getRegProperties().getEntryType()) {
				case GROUP:
				case RACE_GROUP:
				case MIX_FIGHT:
					this.registeredGroups.put(ce.getEventId(), new ArrayList<PlayerGroup>());
					break;
				case SINGLE:
				case AUTO_GROUP:
				case RACE_SINGLE:
				case RACE_AUTOGROUP:
				case DEATHMATCH:
					this.registeredPlayers.put(ce.getEventId(), new ArrayList<Player>());
					break;
				case ALLIANCE:
				case RACE_ALLIANCE:
					this.registeredAlliances.put(ce.getEventId(), new ArrayList<PlayerAlliance>());
					break;
				case LEGION:
					this.registeredLegions.put(ce.getEventId(), new ArrayList<Legion>());
					break;
				case COMBO_TVT:
				case COMBO_RACE:
				case COMBO_ALLIANCE:
				case TEAM_BATTLEGROUND:
					this.registeredPlayers.put(ce.getEventId(), new ArrayList<Player>());
					this.registeredGroups.put(ce.getEventId(), new ArrayList<PlayerGroup>());
					this.registeredAlliances.put(ce.getEventId(), new ArrayList<PlayerAlliance>());
					this.registeredTeams.put(ce.getEventId(), new ArrayList<VirtualTeam>());
					break;
				
			}
			if(!ce.isEnabled()) {
				continue;
			}
			
			if(ce.isRunAtStartup()) {
				openEventRegistration(ce, ce.getActiveSchedule());
			}
		}
		scheduleEventsCheckerTask();
	}
	
	private void scheduleEventsCheckerTask() {
		ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			for(CustomEvent event : activeEvents.values()) {
				switch(event.getRegProperties().getEntryType()) {
					case DEATHMATCH:
						while (DeathmatchRegistrationType.getInstance().canStart(event)) {
							DeathmatchRegistrationType.getInstance().start(event);
							event.updateAvgStartTime();
						}
						break;
					case SINGLE:
						while (SingleRegistrationType.getInstance().canStart(event)) {
							SingleRegistrationType.getInstance().start(event);
							event.updateAvgStartTime();
						}
						break;
					case GROUP:
						while (canStartGroupEvent(event)) {
							startGroupEvent(event);
							event.updateAvgStartTime();
						}
						break;
					case AUTO_GROUP:
						while (canStartEvent(event)) {
							startAutoGroupEvent(event);
							event.updateAvgStartTime();
						}
						break;
					case ALLIANCE:
						while (canStartAllianceEvent(event)) {
							startAllianceEvent(event);
							event.updateAvgStartTime();
						}
						break;
					case LEGION:
						while (canStartLegionEvent(event)) {
							startLegionEvent(event);
							event.updateAvgStartTime();
						}
						break;
					case RACE_SINGLE:
						while (canStartSingleRaceEvent(event)) {
							startSingleRaceEvent(event);
							event.updateAvgStartTime();
						}
						break;
					case RACE_ALLIANCE:
						while (canStartAllianceRaceEvent(event)) {
							startAllianceRaceEvent(event);
							event.updateAvgStartTime();
						}
						break;
					case RACE_GROUP:
						while (canStartGroupRaceEvent(event)) {
							startGroupRaceEvent(event);
							event.updateAvgStartTime();
						}
						break;
					case RACE_AUTOGROUP:
						while(canStartRaceAutoGroupEvent(event)) {
							startRaceAutoGroupEvent(event);
							event.updateAvgStartTime();
						}
						break;
					case COMBO_TVT:
						while (canStartComboTvTEvent2(event)) {
							int playersPerTeam = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
							if(playersPerTeam >= 2) {
								startVirtualTeamEvent(event);
							}
							else { //solo
								startSingleEvent(event);
							}
							event.updateAvgStartTime();
						}
						break;
					case COMBO_RACE:
						while (canStartComboRaceEvent2(event)) {
							int playersPerTeam = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
							if(playersPerTeam >= 2) {
								startVirtualTeamRaceEvent(event);
							}
							else { //solo
								startSingleEvent(event);
							}
							event.updateAvgStartTime();
						}
					case COMBO_ALLIANCE:
						while (ComboAllianceRegistrationType.getInstance().canStart(event)) {
							ComboAllianceRegistrationType.getInstance().start(event);
							event.updateAvgStartTime();
						}
					case MIX_FIGHT:
						while (MixFightGroupRegistrationType.getInstance().canStart(event)) {
							MixFightGroupRegistrationType.getInstance().start(event);
							event.updateAvgStartTime();
						}
						break;
					case TEAM_BATTLEGROUND:
						while (canStartComboTvTEvent2(event)) {
							TeamBattlegrounRegistration.getInstance().start(event);
							event.updateAvgStartTime();
						}
						break;
				}
			}
		}, 3 * 1000, 3 * 1000);
	}
	
	public void openEventRegistration(CustomEvent event, ScheduleGroup2 schedule) {
		if (schedule == null)
			return;
		log.info("Opened registration on event \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\", id:"+event.getEventId()+", schedule:"+schedule.getName()+", cron:"+schedule.getCron() +", duration:"+schedule.getDuration());
		announceWorld(event);
		event.setActiveSchedule(schedule);
		
		 List<VisibleObject> portals = new ArrayList<VisibleObject>();
		    if(event.getRegProperties().isSpawnCommonRegistrator()) {
		    	List<RegistratorSpawn> spawns = event.getRegistrators().getSpawns();
		    	if(spawns != null) {
		    		for(RegistratorSpawn spawn : spawns) {
		    			if (spawn.getEventId() == 0) {
		    				VisibleObject portal = spawnRegistrator(event, spawn.getNpcId(), spawn.getWorldId(), 1, spawn.getX(), spawn.getY(), spawn.getZ(), (byte) spawn.getH(), null);
		    				despawnDoubleRegistrator(event, portal);
		    				portals.add(portal);
		    			}
		    			else {
		    				CustomEvent mainEvent = DataManager.CUSTOM_EVENTS_DATA.getCustomEvent(spawn.getEventId());
		    				if (mainEvent != null) {
		    					VisibleObject portal = spawnRegistrator(event, spawn.getNpcId(), mainEvent.getWorldId(), mainEvent.getEventInstance().getInstanceId(), spawn.getX(), spawn.getY(), spawn.getZ(), (byte) spawn.getH(), null);
		            			portals.add(portal);
		    				}
		    			}
		    		}
		    	}
		    }
		    
		    scheduleRegistrationClose(event, schedule, portals);
		    if(event.getRegProperties().isCloseOtherEvents()) {
					for(EventRegistrationCloseTask  task : this.regCloseTasks.values()) {
						if(task.getCustomEvent() == null)
							continue;
						if(task.getCustomEvent().getRegProperties() == null)
							continue;
						if(task.getCustomEvent().getRegProperties().isNoobEvent())
							continue;
						task.closeRegistration();
					}
		    }
		    
		    if(event.isRankedEvent()) {
		    	MatchMakingService.getInstance().startRegistration(event);
		    }
		    
				if (event.getRegProperties().isSpawnPersonalRegistrator()) {
					BgService.getInstance().startRegistration(event);
				}
				
			if (event.isPermanentInstance()) {
				WorldMapInstance newInstance = EventService.getInstance().getNextAvailableEventInstance(event);
				event.setEventInstance(newInstance);
			}
			this.activeEvents.put(event.getEventId(), event);
	}
	
	private void scheduleRegistrationClose(CustomEvent event, ScheduleGroup2 schedule, List<VisibleObject> portals) {
		EventRegistrationCloseTask closeTask = new EventRegistrationCloseTask(event, schedule, portals);
		ThreadPoolManager.getInstance().schedule(closeTask, schedule.getDuration() * 60 * 1000);
		String scheduleType = schedule.getName();
			if (this.regCloseTasks.containsKey(scheduleType)) {
				EventRegistrationCloseTask oldTask = this.regCloseTasks.get(schedule.getName());
				oldTask.closeRegistration();
			}
			this.regCloseTasks.put(scheduleType, closeTask);
	}
  
	private boolean validateEvent(CustomEvent event) {
		if(event.getRegProperties().getEntryType() == EntryType.AUTO_GROUP) {
			int playersRequired = event.getRegProperties().getPlayersRequired();
			int groupsRequired = event.getRegProperties().getTeamsRequired();
			if(playersRequired % groupsRequired != 0) {
				log.info("Event id:"+event.getEventId()+", name:"+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+" (GROUP), was skipped, wrong players or groups count declared.");
				return false;
			}
			if(event.getEntryPoints().getPoints().size() < groupsRequired) {
				log.info("Event id:"+event.getEventId()+", name:"+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+" (GROUP), was skipped, it haven't enough entry points. Groups required:"+groupsRequired+", points size:"+event.getEntryPoints().getPoints().size());
				return false;
			}
		}
		return true;
	}
	
	private VisibleObject spawnRegistrator(CustomEvent loc, int npcId, int worldId, int instanceId, float x, float y, float z, byte heading, Creature creator) {
		SpawnTemplate spawn = SpawnEngine.addNewSingleTimeSpawn(worldId, npcId, x, y, z, heading);
		VisibleObject registrator = VisibleObjectSpawner.spawnEventRegistrator(loc, spawn, instanceId, creator);
		return registrator;
	}
	
	/**
	 * Удаляет порталы установленные там же, где запускаемые ивент(дабл спавны)
	 * @param eventPortal
	 */
	private void despawnDoubleRegistrator(CustomEvent event, VisibleObject eventPortal) {
		try{
			for(Npc npc : eventPortal.getPosition().getWorldMapInstance().getNpcs()) {
				if(MathUtil.getDistance(npc, eventPortal) <= 0.5f && npc.getObjectId() != eventPortal.getObjectId())
				{
					log.info("Double event gate spawn found! Event id: "+event.getEventId());
					npc.getController().onDelete();
				}
			}
		}
		catch(Exception e) {
			log.error("Error while despawning double event gate!", e);
		}
		
	}
	
	private void announceWorld(CustomEvent event) {
		if(!event.getRegProperties().isGlobalAnnounce())
			return;
		boolean russianEmpty = event.getDescriptions().getDescription(Language.RUSSIAN).getAnnounce().isEmpty();
		boolean englishEmpty = event.getDescriptions().getDescription(Language.ENGLISH).getAnnounce().isEmpty();
		boolean chinaEmpty = event.getDescriptions().getDescription(Language.CHINA).getAnnounce().isEmpty();
		if(russianEmpty && englishEmpty && chinaEmpty)
			return;
		Iterator<Player> iter = World.getInstance().getPlayersIterator();
		while (iter.hasNext()) {
			Player p = iter.next();
			/*if(event.isRankedEvent()) {
				TranslationService.sendBrightYellowMessageOnCenter(p, "Запущен ивент: Random BattleGround",
					"Event started: Random BattleGround");
			}
			else {*/
				TranslationService.getInstance().sendBrightYellowMessageOnCenter(p, 
						event.getDescriptions().getDescription(Language.RUSSIAN).getAnnounce(),
						event.getDescriptions().getDescription(Language.ENGLISH).getAnnounce(),
						event.getDescriptions().getDescription(Language.CHINA).getAnnounce());			
			//}
		}
	}
	
	public void registerPlayer(Player player, CustomEvent event) {
		if (player.isInPrison()) {
			TranslationService.getInstance().sendTranslationMessage(player, 100038);
			return;
		}
		if (player.getEventSettings().isBandit() || player.getEventSettings().isOutcast()) {
			TranslationService.getInstance().sendTranslationMessage(player, 100040);
			return;
		}
		
		switch(event.getRegProperties().getEntryType()) {
			case GROUP:
				if(canRegisterGroup(player, event)) {
					List<PlayerGroup> groupsRegistered = this.registeredGroups.get(event.getEventId());
					groupsRegistered.add(player.getPlayerGroup2());
					for(Player p : player.getPlayerGroup2().getOnlineMembers())
					{
						TranslationService.getInstance().sendMessage(p, 
								"Ваша группа зарегистрирована на ивент \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\".",
								"Your party registered on event \""+event.getDescriptions().getDescription(Language.ENGLISH).getName()+"\".");
						/*if(event.getRegProperties().isMaxPlayersRequired()) {
							TranslationService.sendMessage(p, 
									"Среднее время ожидания в очереди: "+event.getAvgStartTime()+".",
									"Average waiting time in the queue: "+event.getAvgStartTime()+".");
						}*/
						if(event.getRegProperties().isSpawnPersonalRegistrator()) {
							BgService.getInstance().closeRegIcon(p);
							BgService.getInstance().openWaitWindow(p, EntryRequestType.GROUP_ENTRY.getId());
						}
					}
					announceRegistration(player.getPlayerGroup2(), event);
				}
				break;
			case SINGLE:
				if(SingleRegistrationType.getInstance().canRegister(player, event)) {
					cancelPreviousSoloRegistrations(player);
					List<Player> playersRegistered = this.registeredPlayers.get(event.getEventId());
					playersRegistered.add(player);
					TranslationService.getInstance().sendMessage(player, 
							"Вы зарегистрированы на ивент \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\".",
							"You registered on event \""+event.getDescriptions().getDescription(Language.ENGLISH).getName()+"\".");
					if(event.getRegProperties().isSpawnPersonalRegistrator()) {
						BgService.getInstance().closeRegIcon(player);
						BgService.getInstance().openWaitWindow(player, EntryRequestType.NEW_GROUP_ENTRY.getId());
					}
					announceRegistration(player, event);
				}
				break;
			case DEATHMATCH:
				if(DeathmatchRegistrationType.getInstance().canRegister(player, event)) {
					cancelPreviousSoloRegistrations(player);
					List<Player> playersRegistered = this.registeredPlayers.get(event.getEventId());
					playersRegistered.add(player);
					TranslationService.getInstance().sendMessage(player, 
							"Вы зарегистрированы на ивент \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\".",
							"You registered on event \""+event.getDescriptions().getDescription(Language.ENGLISH).getName()+"\".");
					if(event.getRegProperties().isSpawnPersonalRegistrator()) {
						BgService.getInstance().closeRegIcon(player);
						BgService.getInstance().openWaitWindow(player, EntryRequestType.NEW_GROUP_ENTRY.getId());
					}
					announceRegistration(player, event);
				}
				break;
			case AUTO_GROUP:
			case RACE_AUTOGROUP:
				if(canRegisterPlayer(player, event)) {
					cancelPreviousSoloRegistrations(player);
					List<Player> playersRegistered = this.registeredPlayers.get(event.getEventId());
					if (player.isInGroup2()) {
						for (Player member : player.getCurrentTeam().getOnlineMembers())
							playersRegistered.add(member);
					}
					else {
						playersRegistered.add(player);
					}
					
					TranslationService.getInstance().sendMessage(player, 
							"Вы зарегистрированы на ивент \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\".",
							"You registered on event \""+event.getDescriptions().getDescription(Language.ENGLISH).getName()+"\".");
					/*if(event.getRegProperties().isMaxPlayersRequired()) {
						TranslationService.sendMessage(player, 
								"Среднее время ожидания в очереди: "+event.getAvgStartTime()+".",
								"Average waiting time in the queue: "+event.getAvgStartTime()+".");
					}*/
					if(event.getRegProperties().isSpawnPersonalRegistrator()) {
						BgService.getInstance().closeRegIcon(player);
						BgService.getInstance().openWaitWindow(player, EntryRequestType.NEW_GROUP_ENTRY.getId());
					}
					announceRegistration(player, event);
				}
				break;
			case ALLIANCE:
			case RACE_ALLIANCE:
				if(canRegisterAlliance(player, event)) {
					List<PlayerAlliance> registeredAli = this.registeredAlliances.get(event.getEventId());
					registeredAli.add(player.getPlayerAlliance2());
					for(Player p : player.getPlayerAlliance2().getOnlineMembers()) {
						TranslationService.getInstance().sendMessage(p, 
								"Ваша группа зарегистрирована на ивент \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\".",
								"Your party registered on event \""+event.getDescriptions().getDescription(Language.ENGLISH).getName()+"\".");
						/*if(event.getRegProperties().isMaxPlayersRequired()) {
							TranslationService.sendMessage(p, 
									"Среднее время ожидания в очереди: "+event.getAvgStartTime()+".",
									"Average waiting time in the queue: "+event.getAvgStartTime()+".");
						}*/
						if(event.getRegProperties().isSpawnPersonalRegistrator()) {
							BgService.getInstance().closeRegIcon(p);
							BgService.getInstance().openWaitWindow(p, EntryRequestType.GROUP_ENTRY.getId());
						}
					}
					announceRegistration(player.getPlayerAlliance2(), event);
				}
				break;
			case RACE_GROUP:
				if(canRegisterGroup(player, event)) {
					List<PlayerGroup> registeredAli = this.registeredGroups.get(event.getEventId());
					registeredAli.add(player.getPlayerGroup2());
					for(Player p : player.getPlayerGroup2().getOnlineMembers()) {
						TranslationService.getInstance().sendMessage(p, 
								"Ваша группа зарегистрирована на ивент \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\".",
								"Your party registered on event \""+event.getDescriptions().getDescription(Language.ENGLISH).getName()+"\".");
						/*if(event.getRegProperties().isMaxPlayersRequired()) {
							TranslationService.sendMessage(p, 
									"Среднее время ожидания в очереди: "+event.getAvgStartTime()+".",
									"Average waiting time in the queue: "+event.getAvgStartTime()+".");
						}*/
						if(event.getRegProperties().isSpawnPersonalRegistrator()) {
							BgService.getInstance().closeRegIcon(p);
							BgService.getInstance().openWaitWindow(p, EntryRequestType.GROUP_ENTRY.getId());
						}
					}
					announceRegistration(player.getPlayerGroup2(), event);
				}
				break;
			case LEGION:
				if(canRegisterLegion(player, event)) {
					List<Legion> legionsRegistered = this.registeredLegions.get(event.getEventId());
					legionsRegistered.add(player.getLegion());
					for(Player p : player.getLegion().getOnlineLegionMembers()) {
						TranslationService.getInstance().sendMessage(p, 
								"Ваш легион зарегистрирован на ивент \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\".",
								"You legion registered on event \""+event.getDescriptions().getDescription(Language.ENGLISH).getName()+"\".");
						/*if(event.getRegProperties().isMaxPlayersRequired()) {
							TranslationService.sendMessage(p, 
									"Среднее время ожидания в очереди: "+event.getAvgStartTime()+".",
									"Average waiting time in the queue: "+event.getAvgStartTime()+".");
						}*/
						if(event.getRegProperties().isSpawnPersonalRegistrator()) {
							BgService.getInstance().closeRegIcon(p);
							BgService.getInstance().openWaitWindow(p, EntryRequestType.GROUP_ENTRY.getId());
						}
					}
				}
				break;
			case RACE_SINGLE:
				if(canRegisterRacePlayer(player, event)) {
					cancelPreviousSoloRegistrations(player);
					List<Player> playersRegistered = this.registeredPlayers.get(event.getEventId());
					playersRegistered.add(player);
					TranslationService.getInstance().sendMessage(player, 
							"Вы зарегистрированы на ивент \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\".",
							"You registered on event \""+event.getDescriptions().getDescription(Language.ENGLISH).getName()+"\".");
					/*if(event.getRegProperties().isMaxPlayersRequired()) {
						TranslationService.sendMessage(player, 
								"Среднее время ожидания в очереди: "+event.getAvgStartTime()+".",
								"Average waiting time in the queue: "+event.getAvgStartTime()+".");
					}*/
					if(event.getRegProperties().isSpawnPersonalRegistrator()) {
						BgService.getInstance().closeRegIcon(player);
						BgService.getInstance().openWaitWindow(player, EntryRequestType.NEW_GROUP_ENTRY.getId());
					}
					announceRegistration(player, event);
				}
				break;
			case COMBO_TVT:
			case COMBO_RACE:
				if(canRegisterCombo(player, event)) {
					
					if(player.isInTeam()) {
						for(Player p : player.getCurrentTeam().getOnlineMembers())
						{
							cancelPreviousSoloRegistrations(p);
							TranslationService.getInstance().sendMessage(p,
									"Ваша группа зарегистрирована на ивент \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\".",
									"Your party registered on event \""+event.getDescriptions().getDescription(Language.ENGLISH).getName()+"\".");
							/*if(event.getRegProperties().isMaxPlayersRequired()) {
								TranslationService.sendMessage(p, 
										"Среднее время ожидания в очереди: "+event.getAvgStartTime()+".",
										"Average waiting time in the queue: "+event.getAvgStartTime()+".");
							}*/
							if(event.getRegProperties().isSpawnPersonalRegistrator()) {
								BgService.getInstance().closeRegIcon(p);
								BgService.getInstance().openWaitWindow(p, EntryRequestType.GROUP_ENTRY.getId());
							}
						}
					}
					else {
						cancelPreviousSoloRegistrations(player);
						TranslationService.getInstance().sendMessage(player, 
								"Вы зарегистрированы на ивент \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\".",
								"You registered on event \""+event.getDescriptions().getDescription(Language.ENGLISH).getName()+"\".");
						/*if(event.getRegProperties().isMaxPlayersRequired()) {
							TranslationService.sendMessage(player, 
									"Среднее время ожидания в очереди: "+event.getAvgStartTime()+".",
									"Average waiting time in the queue: "+event.getAvgStartTime()+".");
						}*/
						if(event.getRegProperties().isSpawnPersonalRegistrator()) {
							BgService.getInstance().closeRegIcon(player);
							BgService.getInstance().openWaitWindow(player, EntryRequestType.NEW_GROUP_ENTRY.getId());
						}
					}
				
					if(player.isInAlliance2()) {
						this.registeredAlliances.get(event.getEventId()).add(player.getPlayerAlliance2());
						this.registeredTeams.get(event.getEventId()).add(new VirtualTeam(event, player.getPlayerAlliance2()));
						announceRegistration(player.getPlayerAlliance2(), event);
					}
					else if(player.isInGroup2()) {
						this.registeredGroups.get(event.getEventId()).add(player.getPlayerGroup2());
						this.registeredTeams.get(event.getEventId()).add(new VirtualTeam(event, player.getPlayerGroup2()));
						announceRegistration(player.getPlayerGroup2(), event);
					}
					else {
						this.registeredPlayers.get(event.getEventId()).add(player);
						this.registeredTeams.get(event.getEventId()).add(new VirtualTeam(event, player));
						announceRegistration(player, event);
					}
				}
				break;
			case COMBO_TVT_RANKED:
			case COMBO_RACE_RANKED:
				MatchMakingService.getInstance().register(player);
				break;
			case TEAM_BATTLEGROUND:
				if(TeamBattlegrounRegistration.getInstance().canRegister(player, event)) {
					if(player.isInTeam()) {
						for(Player p : player.getCurrentTeam().getOnlineMembers()) {
							cancelPreviousSoloRegistrations(p);
							TranslationService.getInstance().sendMessage(p,
									"Ваша группа зарегистрирована на ивент \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\".",
									"Your party registered on event \""+event.getDescriptions().getDescription(Language.ENGLISH).getName()+"\".");
							/*if(event.getRegProperties().isMaxPlayersRequired()) {
								TranslationService.sendMessage(p, 
										"Среднее время ожидания в очереди: "+event.getAvgStartTime()+".",
										"Average waiting time in the queue: "+event.getAvgStartTime()+".");
							}*/
							if(event.getRegProperties().isSpawnPersonalRegistrator()) {
								BgService.getInstance().closeRegIcon(p);
								BgService.getInstance().openWaitWindow(p, EntryRequestType.GROUP_ENTRY.getId());
							}
						}
					}
					else {
						cancelPreviousSoloRegistrations(player);
						TranslationService.getInstance().sendMessage(player, 
								"Вы зарегистрированы на ивент \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\".",
								"You registered on event \""+event.getDescriptions().getDescription(Language.ENGLISH).getName()+"\".");
						/*if(event.getRegProperties().isMaxPlayersRequired()) {
							TranslationService.sendMessage(player, 
									"Среднее время ожидания в очереди: "+event.getAvgStartTime()+".",
									"Average waiting time in the queue: "+event.getAvgStartTime()+".");
						}*/
						if(event.getRegProperties().isSpawnPersonalRegistrator()) {
							BgService.getInstance().closeRegIcon(player);
							BgService.getInstance().openWaitWindow(player, EntryRequestType.NEW_GROUP_ENTRY.getId());
						}
					}
				
					if(player.isInAlliance2()) {
						this.registeredAlliances.get(event.getEventId()).add(player.getPlayerAlliance2());
						this.registeredTeams.get(event.getEventId()).add(new VirtualTeam(event, player.getPlayerAlliance2()));
						announceRegistration(player.getPlayerAlliance2(), event);
					}
					else if(player.isInGroup2()) {
						this.registeredGroups.get(event.getEventId()).add(player.getPlayerGroup2());
						this.registeredTeams.get(event.getEventId()).add(new VirtualTeam(event, player.getPlayerGroup2()));
						announceRegistration(player.getPlayerGroup2(), event);
					}
					else {
						this.registeredPlayers.get(event.getEventId()).add(player);
						this.registeredTeams.get(event.getEventId()).add(new VirtualTeam(event, player));
						announceRegistration(player, event);
					}
				}
				break;
			case MIX_FIGHT:
				if(MixFightGroupRegistrationType.getInstance().canRegister(player, event)) {
					List<PlayerGroup> groupsRegistered = this.registeredGroups.get(event.getEventId());
					groupsRegistered.add(player.getPlayerGroup2());
					for(Player p : player.getPlayerGroup2().getOnlineMembers()) {
						TranslationService.getInstance().sendColorMessage(p, Color.INFO, 
								"Ваша группа зарегистрирована на ивент \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\".",
								"Your party registered on event \""+event.getDescriptions().getDescription(Language.ENGLISH).getName()+"\".");
					}
				}
				break;
			case COMBO_ALLIANCE:
				if(ComboAllianceRegistrationType.getInstance().canRegister(player, event)) {
					if(player.isInTeam()) {
						for(Player p : player.getCurrentTeam().getOnlineMembers()) {
							cancelPreviousSoloRegistrations(p);
							TranslationService.getInstance().sendMessage(p,
									"Ваша группа зарегистрирована на ивент \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\".",
									"Your party registered on event \""+event.getDescriptions().getDescription(Language.ENGLISH).getName()+"\".");
							if(event.getRegProperties().isSpawnPersonalRegistrator()) {
								BgService.getInstance().closeRegIcon(p);
								BgService.getInstance().openWaitWindow(p, EntryRequestType.GROUP_ENTRY.getId());
							}
						}
					}
					else {
						cancelPreviousSoloRegistrations(player);
						TranslationService.getInstance().sendMessage(player, 
								"Вы зарегистрированы на ивент \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\".",
								"You registered on event \""+event.getDescriptions().getDescription(Language.ENGLISH).getName()+"\".");
						if(event.getRegProperties().isSpawnPersonalRegistrator()) {
							BgService.getInstance().closeRegIcon(player);
							BgService.getInstance().openWaitWindow(player, EntryRequestType.NEW_GROUP_ENTRY.getId());
						}
					}
				
					if(player.isInAlliance2()) {
						this.registeredAlliances.get(event.getEventId()).add(player.getPlayerAlliance2());
						this.registeredTeams.get(event.getEventId()).add(new VirtualTeam(event, player.getPlayerAlliance2()));
						announceRegistration(player.getPlayerAlliance2(), event);
					}
					else if(player.isInGroup2()) {
						this.registeredGroups.get(event.getEventId()).add(player.getPlayerGroup2());
						this.registeredTeams.get(event.getEventId()).add(new VirtualTeam(event, player.getPlayerGroup2()));
						announceRegistration(player.getPlayerGroup2(), event);
					}
					else {
						this.registeredPlayers.get(event.getEventId()).add(player);
						this.registeredTeams.get(event.getEventId()).add(new VirtualTeam(event, player));
						announceRegistration(player, event);
					}
				}
				break;
		}
	}
	
	private void announceRegistration(AionObject obj, CustomEvent event) {
		try {
			if(!event.getRegProperties().isGlobalAnnounce())
				return;
			if(!PvpServerConfig.ANNOUNCE_REGISTRATION_ON_EVENT)
				return;
			String eventNameRu = event.getDescriptions().getDescription(Language.RUSSIAN).getName();
			String eventNameEn = event.getDescriptions().getDescription(Language.ENGLISH).getName();
			if(obj instanceof Player) {
				Player player = (Player) obj;
				if(player.getVarInt("partisan_mode") == 1) {
					TranslationService.getInstance().sendMessage(player, "Включен режим партизана. Анонсы о ваших регистрациях отключены.");
					return;
				}
				broadcastRegistration("Игрок зарегистрировался на ивент "+eventNameRu,
						"Player registered on event "+eventNameEn);
			}
			else if(obj instanceof PlayerGroup) {
				PlayerGroup pg = (PlayerGroup) obj;
				if(pg.getLeaderObject().getVarInt("partisan_mode") == 1) {
					for(Player member : pg.getOnlineMembers())
						TranslationService.getInstance().sendMessage(member, "У лидера группы включен режим партизана. Анонсы о ваших регистрациях отключены.");
					return;
				}
				broadcastRegistration("Группа из "+pg.getOnlineMembers().size()+" человек зарегистрировалась на ивент "+eventNameRu,
						"Group with "+pg.getOnlineMembers().size()+" members registered on event "+eventNameEn);
			}
			else if(obj instanceof PlayerAlliance){
				PlayerAlliance pa = (PlayerAlliance) obj;
				if(pa.getLeaderObject().getVarInt("partisan_mode") == 1) {
					for(Player member : pa.getOnlineMembers())
						TranslationService.getInstance().sendMessage(member, "У лидера альянса включен режим партизана. Анонсы о ваших регистрациях отключены.");
					return;
				}
				broadcastRegistration("Альянс из "+pa.getOnlineMembers().size()+" человек зарегистрировался на ивент "+eventNameRu,
						"Alliance with "+pa.getOnlineMembers().size()+" members registered on event "+eventNameEn);
			}
		}
		catch(Exception e) {
			log.error("Error while announce registration!", e);
		}
	}
	
	private void broadcastRegistration(String messageRu, String messageEn) {
		String colorMsgRu = ColoredMessagesService.getColoredText(messageRu, 0f, 0.5f, 0.8f);
		String colorMsgEn = ColoredMessagesService.getColoredText(messageEn, 0f, 0.5f, 0.8f);
		for(Player player : World.getInstance().getAllPlayers()) {
			//if(InstanceType.isInEventInstance(player))
			//	continue;
			TranslationService.getInstance().sendMessage(player, colorMsgRu, colorMsgEn);
		}
	}
	
	public void cancelPreviousSoloRegistrations(Player player) {
		for(List<Player> players : this.registeredPlayers.values()) {
			if(players.contains(player))
				players.remove(player);
		}
		for(List<VirtualTeam> teams : this.registeredTeams.values()) {
			for(VirtualTeam team : teams)
				if(team.hasMember(player)) {
					if(player.isInTeam()) {
						 if(player.getCurrentTeam().getLeaderObject().getObjectId() == player.getObjectId()) {
							 if(player.isInAlliance2() && this.registeredAlliances.containsKey(team.getEvent().getEventId())) {
								 List<PlayerAlliance> pa = this.registeredAlliances.get(team.getEvent().getEventId());
								 if(pa.contains(player.getPlayerAlliance2())) {
									 pa.remove(player.getPlayerAlliance2());
									 for(Player member : player.getCurrentTeam().getMembers()) {
										 if(!team.hasMember(member))
											 continue;
										 team.removeMember(member);
											if(team.getEvent().getRegProperties().isSpawnPersonalRegistrator()) {
												BgService.getInstance().closeWaitWindow(member);
												BgService.getInstance().showRegIcon(member);
											}
									 }
								 }
							 }
							 else if(player.isInGroup2() && this.registeredGroups.containsKey(team.getEvent().getEventId())) {
								 List<PlayerGroup> pg = this.registeredGroups.get(team.getEvent().getEventId());
								 if(pg.contains(player.getPlayerGroup2())) {
									 pg.remove(player.getPlayerGroup2());
									 for(Player member : player.getCurrentTeam().getMembers()) {
										 if(!team.hasMember(member))
											 continue;
										 team.removeMember(member);
											if(team.getEvent().getRegProperties().isSpawnPersonalRegistrator()) {
												BgService.getInstance().closeWaitWindow(member);
												BgService.getInstance().showRegIcon(member);
											}
									 }
								 }
							 }
							 else {
								 team.removeMember(player);
									if(team.getEvent().getRegProperties().isSpawnPersonalRegistrator()) {
										BgService.getInstance().closeWaitWindow(player);
										BgService.getInstance().showRegIcon(player);
									}
							 }
						 }
						 else {
							 team.removeMember(player);
								if(team.getEvent().getRegProperties().isSpawnPersonalRegistrator()) {
									BgService.getInstance().closeWaitWindow(player);
									BgService.getInstance().showRegIcon(player);
								}
						 }
					}
					else {
						team.removeMember(player);
						if(team.getEvent().getRegProperties().isSpawnPersonalRegistrator()) {
							BgService.getInstance().closeWaitWindow(player);
							BgService.getInstance().showRegIcon(player);
						}
					}
				}
		}
	}
	
	private boolean canRegisterGroup(Player player, CustomEvent event) {
		int playersRequired = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		if(!player.isInGroup2()) {
			TranslationService.getInstance().sendMessage(player, "Для регистрации необходимо состоять в группе из "+playersRequired + " человек.",
					"To register you have to be in the party with at least "+playersRequired + " members.");
			return false;
		}
		if(player.getPlayerGroup2().getLeaderObject().getObjectId() != player.getObjectId()) {
			TranslationService.getInstance().sendMessage(player, "Для регистрации необходимо быть лидером группы.",
					"To register you have to be party leader.");
			return false;
		}
		if (event.getRegProperties().isNoobEvent()) {
			if (!player.isNoob() && player.getAccessLevel() < AdminConfig.GM_LEVEL) {
				TranslationService.getInstance().sendMessage(player, "Вход возможен только в статусе новичка.",
						"Entrance allowed only in novice status.");
				return false;
			}
		}
		if(player.getPlayerGroup2().getOnlineMembers().size() < playersRequired && event.getRegProperties().isMaxPlayersRequired()) {
			TranslationService.getInstance().sendMessage(player, "Для регистрации необходимо состоять в группе из "+playersRequired + " человек.",
					"To register you have to be in the party with at least "+playersRequired + " members.");
			return false;
		}
		if (EventRegistrations.hasCoolDown(player, event)) {
		    PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANNOT_MAKE_INSTANCE_COOL_TIME);
		    return false;
		}
		
		List<PlayerGroup> groupsRegistered = this.registeredGroups.get(event.getEventId());
	  
		if(groupsRegistered.contains(player.getPlayerGroup2())) {
			TranslationService.getInstance().sendMessage(player, "Ваша группа уже зарегистрирована на участие в этом ивенте.",
					"Your party is already registered on this event.");
			return false;
		}
		for (Player member : player.getPlayerGroup2().getMembers()) {
			if (EventRegistrations.hasCoolDown(player, event)) {
				TranslationService.getInstance().sendMessage(player, member.getName() + " имеет откат. Перемещение невозможно.",
						member.getName() + " has cooldown. Can't register.");
				return false;
			}
			if(!isAllowedClass(member, event)) {
				TranslationService.getInstance().sendMessage(player, member.getName() + " не подходит по классу. Допустимые классы:"+event.aClasses+". Перемещение невозможно.",
						member.getName() + " is in restricted classes list. Allowed classes:"+event.aClasses+". Can't register.");
				return false;
			}
			if (event.getRegProperties().isNoobEvent()) {
				if (!member.isNoob() && player.getAccessLevel() == 0) {
					TranslationService.getInstance().sendMessage(player, member.getName() + " не является новичком. Перемещение невозможно.",
							member.getName() + " is not in novice status. Can't register.");
					return false;
				}
			}
			if(event.getRegProperties().isNoNoobPlayer() && member.isNoob()) {
				TranslationService.getInstance().sendMessage(player, member.getName() + " является новичком. Перемещение невозможно.",
						member.getName() + " is in novice status. Can't register.");
				return false;
			}
			if(member.getLevel() < event.getRegProperties().getMinLevel()) {
				TranslationService.getInstance().sendMessage(player, "Минимальный уровень: "+event.getRegProperties().getMinLevel()+". Игрок "+member.getName()+" не проходит по уровню.",
						"Minimum level: "+event.getRegProperties().getMinLevel()+". Player "+member.getName()+" doesn't match this criteria.");
				return false;
			}
			if(member.getLevel() > event.getRegProperties().getMaxLevel()) {
				TranslationService.getInstance().sendMessage(player, "Максимальный уровень: "+event.getRegProperties().getMaxLevel()+". Игрок "+member.getName()+" не проходит по уровню.",
						"Maximum level: "+event.getRegProperties().getMaxLevel()+". Player "+member.getName()+" doesn't match this criteria.");
				return false;
			}
			if(event.getRegProperties().isNoSameClasses()) {
				for(Player m : player.getPlayerGroup2().getMembers()) {
					if(member.getObjectId() != m.getObjectId() && member.getPlayerClass() == m.getPlayerClass()) {
						TranslationService.getInstance().sendMessage(player, "На данном ивенте запрещены повторяющиеся классы. Повторяется: "+member.getPlayerClass(),
								"No duplicate classes on this event. Duplicate class: "+member.getPlayerClass());
						return false;
					}
				}
			}
			if(event.getRegProperties().isNoSameProfessions()) {
				for(Player m : player.getPlayerGroup2().getMembers()) {
					if(member.getObjectId() != m.getObjectId()) {
						if(isUniqueProfession(member.getPlayerClass()) && isUniqueProfession(m.getPlayerClass())) {
							TranslationService.getInstance().sendMessage(player, "На данном ивенте запрещены повторяющиеся профессии. Повторяется: "+member.getPlayerClass(),
									"No duplicate classes on this event. Duplicate class: "+member.getPlayerClass());
							return false;
						}
					}
				}
			}
			PlayerClass[] uniqueClasses = event.getRegProperties().getUniqueClasses();
			for(PlayerClass pc : uniqueClasses) {
				int match = 0;
				for(Player m : player.getPlayerGroup2().getMembers()) {
					if(m.getPlayerClass() == pc)
						match++;
					if(match > 1) {
						TranslationService.getInstance().sendMessage(player, "На данном ивенте запрещен повтор следующего класса: " +m.getPlayerClass(),
								"No more than one player of next class allowed on this event: "+m.getPlayerClass());
						return false;
					}
				}
			}
		}
		return true;
	}
	
	private boolean canRegisterAlliance(Player player, CustomEvent event) {
		int playersRequired = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		if(!player.isInAlliance2()) {
			TranslationService.getInstance().sendMessage(player, "Для регистрации необходимо состоять в альянсе из "+playersRequired + " человек.",
					"To register you have to be in the alliance with at least "+playersRequired + " members.");
			return false;
		}
		if(player.getPlayerAlliance2().getLeaderObject().getObjectId() != player.getObjectId()) {
			TranslationService.getInstance().sendMessage(player, "Для регистрации необходимо быть лидером альянса.",
					"To register you have to be alliance leader.");
			return false;
		}
		if(player.getPlayerAlliance2().getOnlineMembers().size() < playersRequired && event.getRegProperties().isMaxPlayersRequired()) {
			TranslationService.getInstance().sendMessage(player, "Для регистрации необходимо состоять в альянсе из "+playersRequired + " человек.",
					"To register you have to be in the alliance with at least "+playersRequired + " members.");
			return false;
		}
	  if (EventRegistrations.hasCoolDown(player, event)) {
	    PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANNOT_MAKE_INSTANCE_COOL_TIME);
	    return false;
	  }
	  List<PlayerAlliance> registeredAli = this.registeredAlliances.get(event.getEventId());
		if(registeredAli.contains(player.getPlayerAlliance2())) {
			TranslationService.getInstance().sendMessage(player, "Ваш альянс уже зарегистрирован на участие в этом ивенте.",
					"Your alliance is already registered on this event.");
			return false;
		}
		for (Player member : player.getPlayerAlliance2().getMembers()) {
			if (EventRegistrations.hasCoolDown(player, event)) {
				TranslationService.getInstance().sendMessage(player, member.getName() + " имеет откат. Перемещение невозможно.",
						member.getName() + " has cooldown. Can't register.");
				return false;
			}
			if(!isAllowedClass(member, event)) {
				TranslationService.getInstance().sendMessage(player, member.getName() + " не подходит по классу. Допустимые классы:"+event.aClasses+". Перемещение невозможно",
						member.getName() + " is in restricted classes list. Allowed classes:"+event.aClasses+". Can't register.");
				return false;
			}
		}
		return true;
	}
	
	private boolean canRegisterLegion(Player player, CustomEvent event) {
		if(!player.isLegionMember()) {
			TranslationService.getInstance().sendMessage(player, "Зарегистрироваться могут только члены легионов.",
					"Only legion members can register on this event.");
			return false;
		}
		Legion legion = player.getLegion();
		List<Legion> registeredLegs = this.registeredLegions.get(event.getEventId());
		if(registeredLegs.contains(legion)) {
			TranslationService.getInstance().sendMessage(player, "Ваш легион уже зарегистрирован на участие в этом ивенте.",
					"Your legion is already registered on this event.");
			return false;
		}
		boolean isBrigadeGeneral = LegionService.getInstance().getLegionBGeneral(legion.getLegionId()) == player.getObjectId();
		boolean isCenturion = LegionService.getInstance().hasCenturionPermission(legion, player);
		if(!isBrigadeGeneral && !isCenturion) {
			TranslationService.getInstance().sendMessage(player, "Зарегистрировать легион может только легат или центурион.",
					"Only brigade general or centurion can register legion.");
			return false;
		}
		return true;
	}
	
	private boolean canRegisterPlayer(Player player, CustomEvent event) {
		List<Player> playersRegistered = this.registeredPlayers.get(event.getEventId());
		if (playersRegistered.contains(player)) {
			TranslationService.getInstance().sendMessage(player, "Вы уже зарегистрировались на участие в этом ивенте.",
					"You already registered on this event.");
			return false;
		}
		if (event.getRegProperties().isNoobEvent()) {
			if (!player.isNoob()) {
				TranslationService.getInstance().sendMessage(player, "Вход возможен только в статусе новичка",
						"Entrance allowed only for players in novice status.");
				return false;
			}
		}
		if (event.getRegProperties().getTollPrice() != 0) {
//			if (player.getPlayerAccount().getToll() < event.getRegProperties().getTollPrice()) {
//				TranslationService.getInstance().sendMessage(player, "Для регистрации необходимо "+event.getRegProperties().getTollPrice()+" Toll.",
//						"To register you need to have "+event.getRegProperties().getTollPrice()+" credits.");
//				return false;
//			}
			return false;
		}
		if (event.getRegProperties().getRequiredItemId() != 0) {
			if (player.getInventory().getItemCountByItemId(event.getRegProperties().getRequiredItemId()) == 0) {
				TranslationService.getInstance().sendMessage(player, "Для регистрации необходим предмет [item: "+event.getRegProperties().getRequiredItemId()+"].",
						"To register you need to have [item: "+event.getRegProperties().getRequiredItemId()+"].");
				return false;
			}
			else {
				player.getInventory().decreaseByItemId(event.getRegProperties().getRequiredItemId(), 1);
			}
		}
		if (event.getRegProperties().getRaceBalanceValue() != 0 && player.getRace() == Race.ELYOS) {
			if (event.getEventInstance().getElyPlayersInside().size() - event.getEventInstance().getAsmoPlayersInside().size() > event.getRegProperties().getRaceBalanceValue()) {
				TranslationService.getInstance().sendMessage(player, 
						"Вход невозможен до тех пор пока Элийцев больше на " + event.getRegProperties().getRaceBalanceValue() +  " человек."
								  + "\nЭлийцев внутри: " + event.getEventInstance().getElyPlayersInside().size() 
								  + "\nАсмодиан внутри: " + event.getEventInstance().getAsmoPlayersInside().size(),
						"Entrance is not allowed while elyos count is bigger on " + event.getRegProperties().getRaceBalanceValue() +  " players."
										  + "\nЭлийцев внутри: " + event.getEventInstance().getElyPlayersInside().size() 
										  + "\nАсмодиан внутри: " + event.getEventInstance().getAsmoPlayersInside().size());
				return false;
			}
		}
		if (event.getRegProperties().getRaceBalanceValue() != 0 && player.getRace() == Race.ASMODIANS) {
			if (event.getEventInstance().getAsmoPlayersInside().size() - event.getEventInstance().getElyPlayersInside().size() > event.getRegProperties().getRaceBalanceValue()) {
				TranslationService.getInstance().sendMessage(player, 
						"Вход невозможен до тех пор пока Асмодиан больше на " + event.getRegProperties().getRaceBalanceValue() +  "человек."
								  + "\nЭлийцев внутри: " + event.getEventInstance().getElyPlayersInside().size() 
								  + "\nАсмодиан внутри: " + event.getEventInstance().getAsmoPlayersInside().size(),
						"Entrance is not allowed while asmodians count is bigger on " + event.getRegProperties().getRaceBalanceValue() +  "человек."
								  + "\nЭлийцев внутри: " + event.getEventInstance().getElyPlayersInside().size() 
								  + "\nАсмодиан внутри: " + event.getEventInstance().getAsmoPlayersInside().size());
			}
		}
		if (event.getRegProperties().getElyPlayersSize() != 0 && player.getRace() == Race.ELYOS) {
			if (event.getEventInstance().getElyPlayersInside().size() > event.getRegProperties().getElyPlayersSize()) {
				TranslationService.getInstance().sendMessage(player, "Свободных мест нет.",
						"No free places.");
				return false;
			}
		}
		if (event.getRegProperties().getPlayerTeamSize() != 0) {
			if (player.isInTeam() && player.getCurrentTeam().size() > event.getRegProperties().getPlayerTeamSize()) {
				TranslationService.getInstance().sendMessage(player, "Вход возможен в команде до " + event.getRegProperties().getPlayerTeamSize() + " человек.",
						"Entrance allowed for teams not bigger than " + event.getRegProperties().getPlayerTeamSize() + " players.");
				return false;
			}
		}
		if (event.getRegProperties().getAsmoPlayersSize() != 0 && player.getRace() == Race.ASMODIANS) {
			if (event.getEventInstance().getAsmoPlayersInside().size() > event.getRegProperties().getAsmoPlayersSize()) {
				TranslationService.getInstance().sendMessage(player, "Свободных мест нет.",
						"No free places.");
				return false;
			}
		}
		if (EventRegistrations.hasCoolDown(player, event)) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANNOT_MAKE_INSTANCE_COOL_TIME);
			return false;
		}
		if(!isAllowedClass(player, event)) {
			TranslationService.getInstance().sendMessage(player, "Вы не подходите по классу. Допустимые классы:"+event.aClasses+". Перемещение невозможно.",
					"Your class is in restricted classes list. Allowed classes:"+event.aClasses+". Can't register.");
			return false;
		}
		if(event.getRegProperties().isNoNoobPlayer() && player.isNoob()) {
			TranslationService.getInstance().sendMessage(player, "К сожалению в данном ивенте запрещено участие новичков.",
					"Sorry, but no novice players on this event.");
			return false;
		}
		if(player.getLevel() < event.getRegProperties().getMinLevel()) {
			TranslationService.getInstance().sendMessage(player, "Минимальный уровень: "+event.getRegProperties().getMinLevel()+". Вы не проходите по уровню.",
					"Minimum level: "+event.getRegProperties().getMinLevel()+". You doesn't matches this criteria.");
			return false;
		}
		if(player.getLevel() > event.getRegProperties().getMaxLevel()) {
			TranslationService.getInstance().sendMessage(player, "Максимальный уровень: "+event.getRegProperties().getMaxLevel()+". Вы не проходите по уровню.",
					"Maximum level: "+event.getRegProperties().getMaxLevel()+". You doesn't matches this criteria.");
			return false;
		}
		if(event.getRegProperties().isNoSameClasses() && player.isInGroup2()) {
			for(Player member : player.getPlayerGroup2().getMembers()) {
				if(member.getObjectId() != player.getObjectId() && member.getPlayerClass() == player.getPlayerClass()) {
					TranslationService.getInstance().sendMessage(player, "На данном ивенте запрещены повторяющиеся классы. Повторяется: "+member.getPlayerClass(),
							"No duplicate classes on this event. Duplicate class: "+member.getPlayerClass());
					return false;
				}
			}
		}
		if(event.getRegProperties().isNoSameClasses() && player.isInAlliance2()) {
			for(Player member : player.getPlayerAlliance2().getMembers()) {
				if(member.getObjectId() != player.getObjectId() && member.getPlayerClass() == player.getPlayerClass()) {
					TranslationService.getInstance().sendMessage(player, "На данном ивенте запрещены повторяющиеся классы. Повторяется: "+member.getPlayerClass(),
							"No duplicate classes on this event. Duplicate class: "+member.getPlayerClass());
					return false;
				}
			}
		}
		if(event.getRegProperties().isNoSameProfessions() && player.isInGroup2()) {
			for(Player m : player.getPlayerGroup2().getMembers()) {
				if(player.getObjectId() != m.getObjectId()) {
					if(isUniqueProfession(player.getPlayerClass()) && isUniqueProfession(m.getPlayerClass())) {
						TranslationService.getInstance().sendMessage(player, "На данном ивенте запрещены повторяющиеся профессии. Повторяется: "+PlayerClass.getStartingClassFor(player.getPlayerClass()),
								"No duplicate classes on this event. Duplicate class: "+PlayerClass.getStartingClassFor(player.getPlayerClass()));
						return false;
					}
				}
			}
		}
		if(event.getRegProperties().isNoSameProfessions() && player.isInAlliance2()) {
			for(Player m : player.getPlayerAlliance2().getMembers()) {
				if(player.getObjectId() != m.getObjectId()) {
					if(isUniqueProfession(player.getPlayerClass()) && isUniqueProfession(m.getPlayerClass())) {
						TranslationService.getInstance().sendMessage(player, "На данном ивенте запрещены повторяющиеся профессии. Повторяется: "+player.getPlayerClass(),
								"No duplicate classes on this event. Duplicate class: "+player.getPlayerClass());
						return false;
					}
				}
			}
		}
		if(player.isInGroup2()) {
			PlayerClass[] uniqueClasses = event.getRegProperties().getUniqueClasses();
			int match = 0;
			for(PlayerClass pc : uniqueClasses) {
				for(Player m : player.getPlayerGroup2().getMembers()) {
					if(m.getPlayerClass() == pc)
						match++;
					if(match > 1) {
						TranslationService.getInstance().sendMessage(player, "На данном ивенте запрещен повтор следующих классов: " +event.getRegProperties().uClasses,
								"No more than one player of next classes allowed on this event: "+event.getRegProperties().uClasses);
						return false;
					}
				}
			}
		}
		if(player.isInAlliance2()) {
			PlayerClass[] uniqueClasses = event.getRegProperties().getUniqueClasses();
			int match = 0;
			for(PlayerClass pc : uniqueClasses) {
				for(Player m : player.getPlayerAlliance2().getMembers()) {
					if(m.getPlayerClass() == pc)
						match++;
					if(match > 1) {
						TranslationService.getInstance().sendMessage(player, "На данном ивенте запрещен повтор следующих классов: " +event.getRegProperties().uClasses,
								"No more than one player of next classes allowed on this event: "+event.getRegProperties().uClasses);
						return false;
					}
				}
			}
		}
		if(player.isInAlliance2()) {
			if(player.getPlayerAlliance2().getTeamType() == TeamType.AUTO_GROUP) {
				TranslationService.getInstance().sendMessage(player, "Ваш альянс уже зарегистрирован на участие в командном ивенте. Ожидайте начала.",
						"Your alliance already registered on team event. Wait for event start.");
				return false;
			}
		}
		return true;
	}
	
	private boolean canRegisterRacePlayer(Player player, CustomEvent event) {
		if (player.isInTeam()) {
			for(Player member : player.getCurrentTeam().getMembers()) {
				if(member.getRace() != player.getRace())
					TranslationService.getInstance().sendMessage(player, "Новозможно зарегистрироваться с персонажем противоположной расы в команде",
						"Cannot register other race player in team");
				return false;
			}
		}
		return canRegisterPlayer(player, event);
	}
	
	private boolean canRegisterCombo(Player player, CustomEvent event) {
		if (EventRegistrations.hasCoolDown(player, event)) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANNOT_MAKE_INSTANCE_COOL_TIME);
			return false;
		}
		if(!player.isInTeam()) {
			List<Player> playersRegistered = this.registeredPlayers.get(event.getEventId());
			if (playersRegistered.contains(player)) {
				TranslationService.getInstance().sendMessage(player, "Вы уже зарегистрировались на участие в этом ивенте.",
						"You already registered on this event.");
				return false;
			}
			if (event.getRegProperties().isNoobEvent()) {
				if (!player.isNoob() && player.getAccessLevel() < AdminConfig.GM_LEVEL) {
					TranslationService.getInstance().sendMessage(player, "Вы не являетесь новичком. Перемещение невозможно.",
							"You're not in novice status. Can't register.");
					return false;
				}
			}
			return true; //for solo players
		}
		
		int playersRequired = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		
		if(player.isInAlliance2()) {
		  List<PlayerAlliance> registeredAli = this.registeredAlliances.get(event.getEventId());
		  if(registeredAli.contains(player.getPlayerAlliance2())) {
			  TranslationService.getInstance().sendMessage(player, "Ваш альянс уже зарегистрирован на участие в этом ивенте.",
					  "Your alliance is already registered on this event.");
			  return false;
		  }
		  
		  if(player.getPlayerAlliance2().getLeaderObject().getObjectId() != player.getObjectId()) {
			  TranslationService.getInstance().sendMessage(player, "Для регистрации необходимо быть лидером альянса.",
					  "To register you have to be alliance leader.");
			  return false;
		  }
		  if(player.getPlayerAlliance2().getMembers().size() > playersRequired/* && event.getRegProperties().isMaxPlayersRequired()*/) {
			  TranslationService.getInstance().sendMessage(player, "Для регистрации необходимо состоять в альянсе до "+playersRequired + " человек.",
					  "To register you have to be in the party with "+playersRequired + " members limit.");
			  return false;
		  }
		  if(playersRequired <= 6) {
			  TranslationService.getInstance().sendMessage(player, "Для регистрации необходимо состоять в группе до "+playersRequired + " человек включительно, или соло.",
					  "To register you have to be in the party with "+playersRequired + " members limit.");
			  return false;
		  }
		  return checkMembers(player, player.getPlayerAlliance2(), event);
		}
		else if(player.isInGroup2()) {
			List<PlayerGroup> groupsRegistered = this.registeredGroups.get(event.getEventId());
			if(groupsRegistered.contains(player.getPlayerGroup2())) {
				TranslationService.getInstance().sendMessage(player, "Ваша группа уже зарегистрирована на участие в этом ивенте.",
						"Your party is already registered on this event.");
				return false;
			}
			if(player.getPlayerGroup2().getLeaderObject().getObjectId() != player.getObjectId()) {
				TranslationService.getInstance().sendMessage(player, "Для регистрации необходимо быть лидером группы.",
						"To register you have to be group leader.");
				return false;
			}
			if(player.getPlayerGroup2().getMembers().size() > playersRequired/* && event.getRegProperties().isMaxPlayersRequired()*/) {
				TranslationService.getInstance().sendMessage(player, "Для регистрации необходимо состоять в группе до "+playersRequired + " человек.",
						"To register you have to be in the party with "+playersRequired + " members limit.");
				return false;
			}
			return checkMembers(player, player.getPlayerGroup2(), event);
		}
		return false;
	}
	
	private boolean checkMembers(Player leader, TemporaryPlayerTeam<?> team, CustomEvent event) {
		for (Player member : team.getMembers()) {
			if (EventRegistrations.hasCoolDown(leader, event)) {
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
			if(event.getRegProperties().isNoSameClasses()) {
				for(Player m : leader.getCurrentTeam().getMembers()) {
					if(member.getObjectId() != m.getObjectId() && member.getPlayerClass() == m.getPlayerClass()) {
						TranslationService.getInstance().sendMessage(leader, "На данном ивенте запрещены повторяющиеся классы. Повторяется: "+member.getPlayerClass(),
								"No duplicate classes on this event. Duplicate class: "+member.getPlayerClass());
						return false;
					}
				}
			}
			if(event.getRegProperties().isNoSameProfessions()) {
				for(Player m : leader.getCurrentTeam().getMembers()) {
					if(member.getObjectId() != m.getObjectId()) {
						if(isUniqueProfession(member.getPlayerClass()) && isUniqueProfession(m.getPlayerClass())) {
							TranslationService.getInstance().sendMessage(leader, "На данном ивенте запрещены повторяющиеся профессии. Повторяется: "+member.getPlayerClass(),
									"No duplicate classes on this event. Duplicate class: "+member.getPlayerClass());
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
						TranslationService.getInstance().sendMessage(leader, "На данном ивенте запрещен повтор следующего класса: " +m.getPlayerClass(),
								"No more than one player of next class allowed on this event: "+m.getPlayerClass());
						return false;
					}
				}
			}
		}
		return true;
	}
	
	/**
	 * Used for AUTO_GROUP and SINGLE events
	 * @param event
	 * @return
	 */
	private boolean canStartEvent(CustomEvent event) {
		List<Player> playersRegistered = this.registeredPlayers.get(event.getEventId());
		List<Player> offlinePlayers = new ArrayList<Player>();
		int onlinePlayersCount = 0;
		for (Player p : playersRegistered) {
			if (p.isOnline()) {
				onlinePlayersCount++;
			}
			else {
				offlinePlayers.add(p);
			}
		}
		playersRegistered.removeAll(offlinePlayers);
		offlinePlayers.clear();
		if(event.getRegProperties().isMaxPlayersRequired() == false && onlinePlayersCount > 0) {
			return true;
		}
		else if (onlinePlayersCount >= event.getRegProperties().getPlayersRequired()) {
			return true;
		}
		else {
			return false;
		}
	}
	
	/**
	 * Used for RACE_SINGLE events
	 * @param event
	 * @return
	 */
	private boolean canStartSingleRaceEvent(CustomEvent event) {
		List<Player> playersRegistered = this.registeredPlayers.get(event.getEventId());
		List<Player> offlinePlayers = new ArrayList<Player>();
		int asmosCount = 0, elyosCount = 0;
		for (Player p : playersRegistered) {
			if (p.isOnline()) {
				if(p.getRace() == Race.ELYOS)
					elyosCount++;
				else
					asmosCount++;
			}
			else {
				offlinePlayers.add(p);
			}
		}
		playersRegistered.removeAll(offlinePlayers);
		offlinePlayers.clear();
		boolean enoughElyos = elyosCount >= event.getRegProperties().getPlayersRequired() / 2;
		boolean enoughAsmos = asmosCount >= event.getRegProperties().getPlayersRequired() / 2;
		if(event.getRegProperties().isMaxPlayersRequired() == false && (elyosCount > 0 || asmosCount > 0)) {
			return true;
		}
		else if (enoughElyos && enoughAsmos) {
			return true;
		}
		else {
			return false;
		}
	}
	
	/**
	 * Used for RACE_AUTOGROUP events
	 * @param event
	 * @return
	 */
	private boolean canStartRaceAutoGroupEvent(CustomEvent event) {
		List<Player> playersRegistered = this.registeredPlayers.get(event.getEventId());
		List<Player> offlinePlayers = new ArrayList<Player>();
		int asmosCount = 0, elyosCount = 0;
		for (Player p : playersRegistered) {
			if (p.isOnline()) {
				if(p.getRace() == Race.ELYOS)
					elyosCount++;
				else
					asmosCount++;
			}
			else {
				offlinePlayers.add(p);
			}
		}
		playersRegistered.removeAll(offlinePlayers);
		offlinePlayers.clear();
		boolean enoughElyos = elyosCount >= event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		boolean enoughAsmos = asmosCount >= event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		if(event.getRegProperties().isMaxPlayersRequired() == false && (elyosCount > 0 || asmosCount > 0)) {
			return true;
		}
		else if (enoughElyos && enoughAsmos) {
			return true;
		}
		else {
			return false;
		}
	}
	
	/**
	 * Used for GROUP events.
	 * @param event
	 * @return
	 */
	private boolean canStartGroupEvent(CustomEvent event) {
		int playersPerGroup = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		List<PlayerGroup> groups = this.registeredGroups.get(event.getEventId());
		int groupMatches = 0;
		for(PlayerGroup pg : groups) {
			if(event.getRegProperties().isMaxPlayersRequired()) {
				if(pg.getOnlineMembers().size() >= playersPerGroup)
					groupMatches++;
			}
			else {
				if(pg.getOnlineMembers().size() >= 2)
					groupMatches++;
			}
		}
		if(event.getRegProperties().isMaxPlayersRequired() == false && groupMatches > 0) {
			return true;
		}
		else if(groupMatches >= event.getRegProperties().getTeamsRequired()) {
			return true;
		}
		else {
			return false;
		}
	}
	
	/**
	 * Used for ALLIANCE events.
	 * @param event
	 * @return
	 */
	private boolean canStartAllianceEvent(CustomEvent event) {
		int playersPerAlliance = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		List<PlayerAlliance> alliances = this.registeredAlliances.get(event.getEventId());
		int allianceMatches = 0;
		for(PlayerAlliance pa : alliances) {
			if(event.getRegProperties().isMaxPlayersRequired()) {
				if(pa.getOnlineMembers().size() >= playersPerAlliance)
					allianceMatches++;
			}
			else {
				if(pa.getOnlineMembers().size() >= 2)
					allianceMatches++;
			}
		}
		if(event.getRegProperties().isMaxPlayersRequired() == false && allianceMatches > 0) {
			return true;
		}
		else if(allianceMatches >= event.getRegProperties().getTeamsRequired()) {
			return true;
		}
		else {
			return false;
		}
	}
	
	/**
	 * Used for RACE_ALLIANCE events.
	 * @param event
	 * @return
	 */
	private boolean canStartAllianceRaceEvent(CustomEvent event) {
		int playersPerAlliance = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		List<PlayerAlliance> alliances = this.registeredAlliances.get(event.getEventId());
		int elyosAllianceMatches = 0;
		int asmosAllianceMatches = 0;
		for(PlayerAlliance pa : alliances) {
			if(pa.getOnlineMembers().size() >= playersPerAlliance) {
				if(pa.getRace() == Race.ELYOS)
					elyosAllianceMatches++;
				else
					asmosAllianceMatches++;
			}
		}
		boolean enoughElyos = elyosAllianceMatches >= event.getRegProperties().getTeamsRequired() / 2;
		boolean enoughAsmos = asmosAllianceMatches >= event.getRegProperties().getTeamsRequired() / 2;
		if(event.getRegProperties().isMaxPlayersRequired() == false && (elyosAllianceMatches > 0 || asmosAllianceMatches > 0)) {
			return true;
		}
		else if(enoughElyos && enoughAsmos) {
			return true;
		}
		else {
			return false;
		}
	}
	
	/**
	 * Used for RACE_ALLIANCE events.
	 * @param event
	 * @return
	 */
	private boolean canStartGroupRaceEvent(CustomEvent event) {
		int playersPerGroup = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		List<PlayerGroup> groups = this.registeredGroups.get(event.getEventId());
		int elyosGroupMatches = 0;
		int asmosGroupMatches = 0;
		for(PlayerGroup pg : groups) {
			if(pg.getOnlineMembers().size() >= playersPerGroup) {
				if(pg.getRace() == Race.ELYOS)
					elyosGroupMatches++;
				else
					asmosGroupMatches++;
			}
		}
		boolean enoughElyos = elyosGroupMatches >= event.getRegProperties().getTeamsRequired() / 2;
		boolean enoughAsmos = asmosGroupMatches >= event.getRegProperties().getTeamsRequired() / 2;
		if(event.getRegProperties().isMaxPlayersRequired() == false && (elyosGroupMatches > 0 || asmosGroupMatches > 0)) {
			return true;
		}
		else if(enoughElyos && enoughAsmos) {
			return true;
		}
		else {
			return false;
		}
	}
	
	private boolean canStartLegionEvent(CustomEvent event) {
		//int playersPerAlliance = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getGroupsRequired();
		List<Legion> legions = this.registeredLegions.get(event.getEventId());
		int legionsMatches = 0;
		for(Legion legion : legions) {
			if(legion.getOnlineLegionMembers().size() >= 1)
				legionsMatches++;
			//if(legion.getOnlineLegionMembers().size() >= playersPerAlliance)
			//	legionsMatches++;
		}
		if(event.getRegProperties().isMaxPlayersRequired() == false && legionsMatches > 0) {
			return true;
		}
		else if(legionsMatches >= event.getRegProperties().getTeamsRequired()) {
			return true;
		}
		else {
			return false;
		}
	}
	
	/**
	 * Used for Combo TvT events.
	 * @param event
	 * @return
	 */
	private boolean canStartComboTvTEvent2(CustomEvent event) {
		List<PlayerAlliance> regAlliances = this.registeredAlliances.get(event.getEventId());
		List<PlayerGroup> regGroups = this.registeredGroups.get(event.getEventId());
		List<VirtualTeam> regTeams = this.registeredTeams.get(event.getEventId());
		List<Player> regPlayers = this.registeredPlayers.get(event.getEventId());
		excludeEmptyAlliances(regAlliances);
		excludeEmptyGroups(regGroups);
		excludeEmptyTeams(regTeams);
		excludeOfflinePlayers(regPlayers);
		
		int playersPerTeam = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		
		List<VirtualTeam> teamsCopy = new ArrayList<VirtualTeam>(regTeams);
		for(VirtualTeam currTeam : teamsCopy) {
			if(currTeam.size() >= playersPerTeam)
				continue;
			if(currTeam.size() == 0)
				continue;

			List<VirtualTeam> teamsToRemove = new ArrayList<VirtualTeam>();
			for(VirtualTeam nextTeam : regTeams) {
				if(currTeam.getLeader().getObjectId() == nextTeam.getLeader().getObjectId())
					continue;
				if(currTeam.size() + nextTeam.size() > playersPerTeam)
					continue;
				if(currTeam.size() >= playersPerTeam)
					break;
				if(nextTeam.size() == 0)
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
		
		if(playersPerTeam >= 2) { //group or alliance
			return canStartVirtualTeamEvent(event);
		}
		else { //solo
			return canStartEvent(event);
		}
	}
	
	/**
	 * Used for Combo TvT events.
	 * @param event
	 * @return
	 */
	private boolean canStartComboRaceEvent2(CustomEvent event) {
		List<PlayerAlliance> regAlliances = this.registeredAlliances.get(event.getEventId());
		List<PlayerGroup> regGroups = this.registeredGroups.get(event.getEventId());
		List<VirtualTeam> regTeams = this.registeredTeams.get(event.getEventId());
		List<Player> regPlayers = this.registeredPlayers.get(event.getEventId());
		excludeEmptyAlliances(regAlliances);
		excludeEmptyGroups(regGroups);
		excludeEmptyTeams(regTeams);
		excludeOfflinePlayers(regPlayers);
		
		int playersPerTeam = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		
		List<VirtualTeam> teamsCopy = new ArrayList<VirtualTeam>(regTeams);
		for(VirtualTeam currTeam : teamsCopy) {
			if(currTeam.size() >= playersPerTeam)
				continue;
			if(currTeam.size() == 0)
				continue;
			List<VirtualTeam> teamsToRemove = new ArrayList<VirtualTeam>();
			for(VirtualTeam nextTeam : regTeams) {
				if(currTeam.getLeader().getObjectId() == nextTeam.getLeader().getObjectId())
					continue;
				if(currTeam.size() + nextTeam.size() > playersPerTeam)
					continue;
				if(currTeam.size() >= playersPerTeam)
					break;
				if(currTeam.race() != nextTeam.race())
					continue;
				if(nextTeam.size() == 0)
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
		
		if(playersPerTeam >= 2) { //group or alliance
			return canStartVirtualTeamRaceEvent(event);
		}
		else { //solo
			return canStartEvent(event);
		}
	}	
	
	private boolean canStartVirtualTeamEvent(CustomEvent event) {
		int readyCheck = event.increaseReadynessCheck();
		int playersPerTeam = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		List<VirtualTeam> teams = this.registeredTeams.get(event.getEventId());
		int teamsMatches = 0;
		for(VirtualTeam team : teams) {
			if(event.getRegProperties().isMaxPlayersRequired()) {
				if(team.size() >= playersPerTeam)
					teamsMatches++;
			}
			else {
				if(team.size() >= 2)
					teamsMatches++;
			}
		}
		
		if(!event.isPermanentInstance()) {
			if(event.getRegProperties().isMaxPlayersRequired()) {
				if(teamsMatches > 0 && teamsMatches < event.getRegProperties().getTeamsRequired()) {
					if(readyCheck > 0 && readyCheck % 10 == 0) {
						announceEnoughTvTPlayers(teamsMatches, event);
					}
				}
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
	
	private void announceEnoughTvTPlayers(int teams, CustomEvent event) {
		try {
			if(!PvpServerConfig.ANNOUNCE_EVENT_READINESS)
				return;
			String message = null;
			String eventName = event.getDescriptions().getDescription(Language.RUSSIAN).getName();
			message = ColoredMessagesService.getColoredText("На ивент "+eventName+" зарегистрировалось команд: "+teams+" Осталось команд: "+(event.getRegProperties().getTeamsRequired() - teams)+" Регистрируемся!", 0, 1, 1);

			Iterator<Player> iter = World.getInstance().getPlayersIterator();
			while (iter.hasNext()) {
				Player p = iter.next();
				TranslationService.getInstance().sendBrightYellowMessage(p, message);
			}
		}
		catch(Exception e) {
			log.error("", e);
		}
	}
	
	private boolean canStartVirtualTeamRaceEvent(CustomEvent event) {
		int readyCheck = event.increaseReadynessCheck();
		int playersPerTeam = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		List<VirtualTeam> teams = this.registeredTeams.get(event.getEventId());
		int elyosAllianceMatches = 0;
		int asmosAllianceMatches = 0;
		for(VirtualTeam team : teams) {
			if(team.size() >= playersPerTeam) {
				if(team.race() == Race.ELYOS)
					elyosAllianceMatches++;
				else
					asmosAllianceMatches++;
			}
		}
		boolean enoughElyos = elyosAllianceMatches >= event.getRegProperties().getTeamsRequired() / 2;
		boolean enoughAsmos = asmosAllianceMatches >= event.getRegProperties().getTeamsRequired() / 2;
		
		if(!event.isPermanentInstance()) {
			if(readyCheck > 0 && readyCheck % 15 == 0) {
				if(enoughElyos && !enoughAsmos) {
					announceEnoughRacePlayers(Race.ELYOS, event);
				}
				else if(enoughAsmos && ! enoughElyos) {
					announceEnoughRacePlayers(Race.ASMODIANS, event);
				}
			}
		}

		if(event.getRegProperties().isMaxPlayersRequired() == false && (elyosAllianceMatches > 0 || asmosAllianceMatches > 0)) {
			return true;
		}
		else if(enoughElyos && enoughAsmos) {
			return true;
		}
		else {
			return false;
		}
	}
	
	private void announceEnoughRacePlayers(Race race, CustomEvent event) {
		try {
			if(!PvpServerConfig.ANNOUNCE_EVENT_READINESS)
				return;
			String message = null;
			if(race == Race.ELYOS)
				message = ColoredMessagesService.getColoredText("На ивент "+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+" зарегистрировалось нужное количество элийцев. АСМОДИАНЕ, РЕГИСТРИРУЕМСЯ!", 0, 1, 1);
			else
				message = ColoredMessagesService.getColoredText("На ивент "+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+" зарегистрировалось нужное количество асмодиан. ЭЛИЙЦЫ, РЕГИСТРИРУЕМСЯ!", 0, 1, 1);

			Iterator<Player> iter = World.getInstance().getPlayersIterator();
			while (iter.hasNext()) {
				Player p = iter.next();
				TranslationService.getInstance().sendBrightYellowMessage(p, message);
			}
		}
		catch(Exception e) {
			log.error("", e);
		}
	}
	
	private void excludeEmptyAlliances(List<PlayerAlliance> teams) {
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
	
	private void excludeEmptyGroups(List<PlayerGroup> teams) {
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
	
	private void excludeEmptyTeams(List<VirtualTeam> teams) {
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
	
	private void excludeOfflinePlayers(List<Player> players) {
		List<Player> toRemove = new ArrayList<Player>();
		for(Player player : players) {
			if(!player.isOnline())
				toRemove.add(player);
		}
		players.removeAll(toRemove);
		toRemove.clear();
		toRemove = null;
	}
	
	private void startSingleEvent(CustomEvent event) {
		List<Player> playersRegistered = this.registeredPlayers.get(event.getEventId());
		List<Player> participants = new ArrayList<Player>();
		for(int i=0; i<playersRegistered.size(); i++) {
			if(participants.size() < event.getRegProperties().getPlayersRequired()) {
				Player participant = playersRegistered.get(i);
				participants.add(participant);
			}
			else {
				break;
			}
		}
		playersRegistered.removeAll(participants);
		WorldMapInstance instance = null;
		if (event.isPermanentInstance()) {
			instance = event.getEventInstance();
		}
		else {
			instance = EventService.getInstance().getNextAvailableEventInstance(event);
		}
		teleportSinglePlayers(event, participants, instance);
		participants.clear();
	}
	
	private void startSingleRaceEvent(CustomEvent event) {
		List<Player> playersRegistered = this.registeredPlayers.get(event.getEventId());
		List<Player> participantsElyos = new ArrayList<Player>();
		List<Player> participantsAsmos = new ArrayList<Player>();
		int playersPerRaceRequired = event.getRegProperties().getPlayersRequired() / 2;
		int totalPlayers = 0;
		for(int i=0; i<playersRegistered.size(); i++) {
			Player participant = playersRegistered.get(i);
			if(participant.getRace() == Race.ELYOS && participantsElyos.size() < playersPerRaceRequired) {
					participantsElyos.add(participant);
					totalPlayers++;
			}
			else if(participant.getRace() == Race.ASMODIANS && participantsAsmos.size() < playersPerRaceRequired) {
				participantsAsmos.add(participant);
				totalPlayers++;
			}
			if(totalPlayers >= event.getRegProperties().getPlayersRequired()) {
				break;
			}
		}
		playersRegistered.removeAll(participantsElyos);
		playersRegistered.removeAll(participantsAsmos);
		WorldMapInstance instance = null;
		if (event.isPermanentInstance()) {
			instance = event.getEventInstance();
		}
		else {
			instance = EventService.getInstance().getNextAvailableEventInstance(event);
		}
		teleportSinglePlayers(event, participantsElyos, instance);
		teleportSinglePlayers(event, participantsAsmos, instance);
		participantsElyos.clear();
		participantsAsmos.clear();
	}
	
	private void startGroupEvent(CustomEvent event) {
		List<PlayerGroup> groups = this.registeredGroups.get(event.getEventId());
		List<PlayerGroup> participants = new ArrayList<PlayerGroup>();
		int playersPerTeam = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		
		for(int i=0; i<groups.size(); i++) {
			PlayerGroup participant = groups.get(i);
			if(event.getRegProperties().isMaxPlayersRequired() && participant.getOnlineMembers().size() < playersPerTeam)
				continue;
			
			if(participants.size() < event.getRegProperties().getTeamsRequired()) {
				participants.add(participant);
			}
			else {
				break;
			}
		}
		groups.removeAll(participants);
		WorldMapInstance instance = null;
		if (event.isPermanentInstance()) {
			instance = event.getEventInstance();
		}
		else {
			instance = EventService.getInstance().getNextAvailableEventInstance(event);
		}
		List<Point> templatePoints = event.getEntryPoints().getPoints();
		
		int pointsCounter = 0;
		int groupsCounter = 0;
		int playersPerGroup = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		for(PlayerGroup pg : participants) {
			if(groupsCounter >= event.getRegProperties().getTeamsRequired())
				break;
			
			Point rndPoint = templatePoints.get(pointsCounter);
			if(pointsCounter >= templatePoints.size()) {
				pointsCounter = 0;
			}
			else {
				pointsCounter++;
			}
			int playersCounter = 0;
			
			for(Player player : pg.getOnlineMembers()) {
				if(playersCounter >= playersPerGroup) {
					break;
				}
				if(EventRegistrations.hasCoolDown(player, event)) {
					PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANNOT_MAKE_INSTANCE_COOL_TIME);
					continue;
				}
				EventService.getInstance().registerPlayerWithEvent(instance, player);
				TeleportService2.teleportToEvent(player, event.getWorldId(), instance.getInstanceId(), rndPoint.getX(), rndPoint.getY(), rndPoint.getZ(), (byte) rndPoint.getH());
				EventRegistrations.cooldownEvent(player, event);
			  playersCounter++;
			}
			groupsCounter++;
		}
		participants.clear();
	}
	
	private void startAllianceEvent(CustomEvent event) {
		List<PlayerAlliance> alliances = this.registeredAlliances.get(event.getEventId());
		List<PlayerAlliance> participants = new ArrayList<PlayerAlliance>();
		int playersPerTeam = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		
		for(int i=0; i < alliances.size(); i++) {
			PlayerAlliance alliance = alliances.get(i);
			if(event.getRegProperties().isMaxPlayersRequired() && alliance.getOnlineMembers().size() < playersPerTeam)
				continue;
			
			if(participants.size() < event.getRegProperties().getTeamsRequired()) {
				participants.add(alliance);
			}
			else {
				break;
			}
		}
		alliances.removeAll(participants);
		WorldMapInstance instance = null;
		if (event.isPermanentInstance()) {
			instance = event.getEventInstance();
		}
		else {
			instance = EventService.getInstance().getNextAvailableEventInstance(event);
		}
		teleportAlliancePlayers(event, participants, instance);
		participants.clear();
	}
	
	private void startAllianceRaceEvent(CustomEvent event) {
		List<PlayerAlliance> alliances = this.registeredAlliances.get(event.getEventId());
		List<PlayerAlliance> elyos = new ArrayList<PlayerAlliance>();
		List<PlayerAlliance> asmos = new ArrayList<PlayerAlliance>();
		int teamsPerRaceRequired = event.getRegProperties().getTeamsRequired() / 2;
		int playersPerTeam = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		
		int totalTeams = 0;
		for(int i=0; i < alliances.size(); i++) {
			PlayerAlliance alliance = alliances.get(i);
			if(event.getRegProperties().isMaxPlayersRequired() && alliance.getOnlineMembers().size() < playersPerTeam)
				continue;
			if(alliance.getRace() == Race.ELYOS && elyos.size() < teamsPerRaceRequired) {
				elyos.add(alliance);
				totalTeams++;
			}
			else if(alliance.getRace() == Race.ASMODIANS && asmos.size() < teamsPerRaceRequired) {
				asmos.add(alliance);
				totalTeams++;
			}
			if(totalTeams >= event.getRegProperties().getTeamsRequired()) {
				break;
			}
		}
		alliances.removeAll(elyos);
		alliances.removeAll(asmos);
		WorldMapInstance instance = null;
		if (event.isPermanentInstance()) {
			instance = event.getEventInstance();
		}
		else {
			instance = EventService.getInstance().getNextAvailableEventInstance(event);
		}
		List<PlayerAlliance> resultAlliances = new ArrayList<PlayerAlliance>();
		resultAlliances.addAll(elyos);
		resultAlliances.addAll(asmos);
		teleportAlliancePlayers(event, resultAlliances, instance);
		resultAlliances.clear();
		elyos.clear();
		asmos.clear();
	}
	
	private void startGroupRaceEvent(CustomEvent event) {
		List<PlayerGroup> groups = this.registeredGroups.get(event.getEventId());
		List<PlayerGroup> elyos = new ArrayList<PlayerGroup>();
		List<PlayerGroup> asmos = new ArrayList<PlayerGroup>();
		int teamsPerRaceRequired = event.getRegProperties().getTeamsRequired() / 2;
		int playersPerTeam = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();

		int totalTeams = 0;
		for(int i=0; i < groups.size(); i++) {
			PlayerGroup group = groups.get(i);
			if(event.getRegProperties().isMaxPlayersRequired() && group.getOnlineMembers().size() < playersPerTeam)
				continue;
			
			if(group.getRace() == Race.ELYOS && elyos.size() < teamsPerRaceRequired) {
				elyos.add(group);
				totalTeams++;
			}
			else if(group.getRace() == Race.ASMODIANS && asmos.size() < teamsPerRaceRequired) {
				asmos.add(group);
				totalTeams++;
			}
			if(totalTeams >= event.getRegProperties().getTeamsRequired()) {
				break;
			}
		}
		groups.removeAll(elyos);
		groups.removeAll(asmos);
		WorldMapInstance instance = null;
		if (event.isPermanentInstance()) {
			instance = event.getEventInstance();
		}
		else {
			instance = EventService.getInstance().getNextAvailableEventInstance(event);
		}
		List<PlayerGroup> resultGroups = new ArrayList<PlayerGroup>();
		resultGroups.addAll(elyos);
		resultGroups.addAll(asmos);
		teleportGroupsPlayers(event, resultGroups, instance);
		resultGroups.clear();
		elyos.clear();
		asmos.clear();
	}
	
	private void startLegionEvent(CustomEvent event) {
		List<Legion> legions = this.registeredLegions.get(event.getEventId());
		List<Legion> participants = new ArrayList<Legion>();
		for(int i=0; i < legions.size(); i++) {
			if(participants.size() < event.getRegProperties().getTeamsRequired()) {
				Legion participant = legions.get(i);
				participants.add(participant);
			}
			else {
				break;
			}
		}
		legions.removeAll(participants);
		WorldMapInstance instance = null;
		if (event.isPermanentInstance()) {
			instance = event.getEventInstance();
		}
		else {
			instance = EventService.getInstance().getNextAvailableEventInstance(event);
		}
		List<Point> templatePoints = event.getEntryPoints().getPoints();
		
		int pointsCounter = 0;
		int legionsCounter = 0;
		//int playersPerAlliance = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getGroupsRequired();
		for(Legion legion : participants) {
			if(legionsCounter >= event.getRegProperties().getTeamsRequired())
				break;
			Point rndPoint = templatePoints.get(pointsCounter);
			if(pointsCounter >= templatePoints.size()) {
				pointsCounter = 0;
			}
			else {
				pointsCounter++;
			}
			//int playersCounter = 0;
			for(Player player : legion.getOnlineLegionMembers()) {
				//if(playersCounter >= playersPerAlliance) {
				//	break;
				//}
				EventService.getInstance().registerPlayerWithEvent(instance, player);
				TeleportService2.teleportToEvent(player, event.getWorldId(), instance.getInstanceId(), rndPoint.getX(), rndPoint.getY(), rndPoint.getZ(), (byte) rndPoint.getH());
			  //playersCounter++;
			}
			legionsCounter++;
		}
		participants.clear();
	}
	
	private void startAutoGroupEvent(CustomEvent event) {
		List<Player> playersRegistered = this.registeredPlayers.get(event.getEventId());
		List<Player> participants = new ArrayList<Player>();
		for(int i=0; i<playersRegistered.size(); i++) {
			if(participants.size() < event.getRegProperties().getPlayersRequired()) {
				Player participant = playersRegistered.get(i);
				participants.add(participant);
			}
			else {
				break;
			}
		}
		playersRegistered.removeAll(participants);
		
		for(Player player : participants) {
			if(event.getRegProperties().isRemoveGroup()) {
				if (player.isInGroup2()) {
					PlayerGroupService.removePlayer(player);
				}
				else if (player.isInAlliance2()) {
					PlayerAllianceService.removePlayer(player);
				}
			}
		}
		
		WorldMapInstance instance = null;
		if (event.isPermanentInstance()) {
			instance = event.getEventInstance();
		}
		else {
			instance = EventService.getInstance().getNextAvailableEventInstance(event);
		}
		List<Point> templatePoints = event.getEntryPoints().getPoints();

		List<PlayerGroup> groupsRegistered = buildGroups(participants, event);
		
		int pointsCounter = 0;
		for(PlayerGroup pg : groupsRegistered) {
			Point rndPoint = templatePoints.get(pointsCounter);
			if(pointsCounter >= templatePoints.size()) {
				pointsCounter = 0;
			}
			else {
				pointsCounter++;
			}
			for(Player player : pg.getOnlineMembers()) {
				EventService.getInstance().registerPlayerWithEvent(instance, player);
				TeleportService2.teleportToEvent(player, event.getWorldId(), instance.getInstanceId(), rndPoint.getX(), rndPoint.getY(), rndPoint.getZ(), (byte) rndPoint.getH());
				EventRegistrations.cooldownEvent(player, event);
			}
		}
		participants.clear();
	}
	
	private void startRaceAutoGroupEvent(CustomEvent event) {
		List<Player> playersRegistered = this.registeredPlayers.get(event.getEventId());
		List<Player> participantsElyos = new ArrayList<Player>();
		List<Player> participantsAsmos = new ArrayList<Player>();
		int playersPerRaceRequired = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		int totalPlayers = 0;
		for(int i=0; i<playersRegistered.size(); i++) {
			Player participant = playersRegistered.get(i);
			boolean enoughElyos = participantsElyos.size() >= playersPerRaceRequired;
			boolean enoughAsmos = participantsAsmos.size() >= playersPerRaceRequired;
			if(participant.getRace() == Race.ELYOS && !enoughElyos) {
					participantsElyos.add(participant);
					totalPlayers++;
			}
			else if(participant.getRace() == Race.ASMODIANS && !enoughAsmos) {
				participantsAsmos.add(participant);
				totalPlayers++;
			}
			if(totalPlayers >= event.getRegProperties().getPlayersRequired() && enoughAsmos && enoughElyos) {
				break;
			}
		}
		
		playersRegistered.removeAll(participantsAsmos);
		playersRegistered.removeAll(participantsElyos);
		
		for(Player player : participantsElyos) {
			if(event.getRegProperties().isRemoveGroup()) {
				if (player.isInGroup2()) {
					PlayerGroupService.removePlayer(player);
				}
				else if (player.isInAlliance2()) {
					PlayerAllianceService.removePlayer(player);
				}
			}
		}
		
		for(Player player : participantsAsmos) {
			if(event.getRegProperties().isRemoveGroup()) {
				if (player.isInGroup2()) {
					PlayerGroupService.removePlayer(player);
				}
				else if (player.isInAlliance2()) {
					PlayerAllianceService.removePlayer(player);
				}
			}
		}
		
		WorldMapInstance instance = null;
		if (event.isPermanentInstance()) {
			instance = event.getEventInstance();
		}
		else {
			instance = EventService.getInstance().getNextAvailableEventInstance(event);
		}
		List<Point> templatePoints = event.getEntryPoints().getPoints();

		List<PlayerGroup> groupsRegistered = new ArrayList<PlayerGroup>();
		List<PlayerGroup> asmosGroups = buildRaceGroups(participantsAsmos, event);
		List<PlayerGroup> elyosGroups = buildRaceGroups(participantsElyos, event);
		groupsRegistered.addAll(asmosGroups);
		groupsRegistered.addAll(elyosGroups);

		int pointsCounter = 0;
		for(PlayerGroup pg : groupsRegistered) {
			Point rndPoint = templatePoints.get(pointsCounter);
			if(pointsCounter >= templatePoints.size()) {
				pointsCounter = 0;
			}
			else {
				pointsCounter++;
			}
			for(Player player : pg.getOnlineMembers()) {
				EventService.getInstance().registerPlayerWithEvent(instance, player);
				TeleportService2.teleportToEvent(player, event.getWorldId(), instance.getInstanceId(), rndPoint.getX(), rndPoint.getY(), rndPoint.getZ(), (byte) rndPoint.getH());
				EventRegistrations.cooldownEvent(player, event);
			}
		}
		groupsRegistered.clear();
		asmosGroups.clear();
		elyosGroups.clear();
		participantsElyos.clear();
		participantsAsmos.clear();
	}
	
	private void startVirtualTeamEvent(CustomEvent event) {
		List<VirtualTeam> teams = this.registeredTeams.get(event.getEventId());
		List<VirtualTeam> participants = new ArrayList<VirtualTeam>();
		int playersPerTeam = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		
		for(int i=0; i<teams.size(); i++) {
			VirtualTeam participant = teams.get(i);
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
		
		WorldMapInstance instance = null;
		if (event.isPermanentInstance()) {
			instance = event.getEventInstance();
		}
		else {
			instance = EventService.getInstance().getNextAvailableEventInstance(event);
		}
		
		List<TemporaryPlayerTeam<?>> resultTeams = new ArrayList<TemporaryPlayerTeam<?>>();
		if(playersPerTeam >= 2 && playersPerTeam <= 6) {
			for(VirtualTeam vt : participants)
				resultTeams.add(vt.toGroup());
		}
		else if(playersPerTeam > 6) {
			for(VirtualTeam vt : participants)
				resultTeams.add(vt.toAlliance());
		}

		teleportTeamPlayers(event, resultTeams, instance);
		announceEventInstanceCreated(event);
		
		participants.clear();
		resultTeams.clear();
	}
	
	private void startVirtualTeamRaceEvent(CustomEvent event) {
		List<VirtualTeam> teams = this.registeredTeams.get(event.getEventId());
		List<VirtualTeam> elyos = new ArrayList<VirtualTeam>();
		List<VirtualTeam> asmos = new ArrayList<VirtualTeam>();
		
		int teamsPerRaceRequired = event.getRegProperties().getTeamsRequired() / 2;
		int playersPerTeam = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		int totalTeams = 0;
		
		for(int i=0; i < teams.size(); i++) {
			VirtualTeam team = teams.get(i);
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
		
		WorldMapInstance instance = null;
		if (event.isPermanentInstance()) {
			instance = event.getEventInstance();
		}
		else {
			instance = EventService.getInstance().getNextAvailableEventInstance(event);
		}

		List<TemporaryPlayerTeam<?>> resultTeams = new ArrayList<TemporaryPlayerTeam<?>>();
		if(playersPerTeam >= 2 && playersPerTeam <= 6) {
			for(VirtualTeam vt : elyos)
				resultTeams.add(vt.toGroup());
			for(VirtualTeam vt : asmos)
				resultTeams.add(vt.toGroup());
		}
		else if(playersPerTeam > 6) {
			for(VirtualTeam vt : elyos)
				resultTeams.add(vt.toAlliance());
			for(VirtualTeam vt : asmos)
				resultTeams.add(vt.toAlliance());
		}

		teleportTeamPlayers(event, resultTeams, instance);
		announceEventInstanceCreated(event);
		
		resultTeams.clear();
		elyos.clear();
		asmos.clear();
		resultTeams.clear();
	}
	
	private void announceEventInstanceCreated(CustomEvent event) {
		try {
			if(!PvpServerConfig.ANNOUNCE_EVENT_READINESS)
				return;
			int teamsReq = event.getRegProperties().getTeamsRequired();
			int playersReq = event.getRegProperties().getPlayersRequired();
			if(teamsReq == 1 || event.isPermanentInstance()) //farm instances or mix fight
				return;
			String eventNameRu = event.getDescriptions().getDescription(Language.RUSSIAN).getName();
			String messageRu = ColoredMessagesService.getColoredText(teamsReq+" команды(игроков: "+playersReq+") телепортированы на ивент "+eventNameRu, 0, 1, 1);
			String eventNameEn = event.getDescriptions().getDescription(Language.ENGLISH).getName();
			String messageEn = ColoredMessagesService.getColoredText(teamsReq+" teams(players: "+playersReq+") teleported on event "+eventNameEn, 0, 1, 1);

			Iterator<Player> iter = World.getInstance().getPlayersIterator();
			while (iter.hasNext()) {
				Player p = iter.next();
				TranslationService.getInstance().sendBrightYellowMessage(p, messageRu, messageEn);
			}
		}
		catch(Exception e) {
			log.error("", e);
		}
	}
	
	private List<PlayerGroup> buildGroups(List<Player> participants, CustomEvent event) {
		int groupsCount = event.getRegProperties().getTeamsRequired();
		int playersCount = event.getRegProperties().getPlayersRequired() / groupsCount;
		Collections.shuffle(participants);
		List<PlayerGroup> newGroups = new ArrayList<PlayerGroup>();
		for(int i = 0; i < groupsCount; i++) {
			PlayerGroup group = PlayerGroupService.createGroup(participants.get(0), participants.get(1), TeamType.AUTO_GROUP, 0);
			participants.remove(0);
			participants.remove(0);
			Iterator<Player> playersIterator = participants.iterator();
			while(playersIterator.hasNext() && group.size() < playersCount) {
				Player player = playersIterator.next();
				PlayerGroupService.addPlayer(group, player);
				playersIterator.remove();
			}
			newGroups.add(group);
		}
		return newGroups;
	}
	
	private List<PlayerGroup> buildRaceGroups(List<Player> participants, CustomEvent event) {
		int groupsCount = event.getRegProperties().getTeamsRequired() / 2;
		int playersCount = event.getRegProperties().getPlayersRequired() / groupsCount;
		List<PlayerGroup> newGroups = new ArrayList<PlayerGroup>();
		for(int i = 0; i < groupsCount; i++) {
			PlayerGroup group = PlayerGroupService.createGroup(participants.get(0), participants.get(1), TeamType.AUTO_GROUP, 0);
			//FIXME group.setLootGroupRules(new LootGroupRules(LootRuleType.FREEFORALL, 0, 0, 0, 0, 0, 0, 0));
			participants.remove(0);
			participants.remove(0);
			Iterator<Player> playersIterator = participants.iterator();
			while(playersIterator.hasNext() && group.size() < playersCount) {
				Player player = playersIterator.next();
				PlayerGroupService.addPlayer(group, player);
				playersIterator.remove();
			}
			newGroups.add(group);
		}
		return newGroups;
	}
	
	private void teleportSinglePlayers(CustomEvent event, List<Player> participants, WorldMapInstance instance) {
		List<Point> templatePoints = event.getEntryPoints().getPoints();
		int counter = Rnd.get(0, templatePoints.size() - 1);
		for(Player player : participants) {
			Point rndPoint = templatePoints.get(counter);
			if(counter >= templatePoints.size() - 1) {
				counter = 0;
			}
			else {
				counter++;
			}
			if(event.getRegProperties().isRemoveGroup()) {
				if (player.isInGroup2()) {
					PlayerGroupService.removePlayer(player);
				}
				else if (player.isInAlliance2()) {
					PlayerAllianceService.removePlayer(player);
				}
			}
			if(event.getRegProperties().isSpawnPersonalRegistrator()) {
				BgService.getInstance().closeWaitWindow(player);
				BgService.getInstance().closeRegIcon(player);
			}
			EventService.getInstance().registerPlayerWithEvent(instance, player);
			TeleportService2.teleportToEvent(player, event.getWorldId(), instance.getInstanceId(), rndPoint.getX(), rndPoint.getY(), rndPoint.getZ(), (byte) rndPoint.getH());
			EventRegistrations.cooldownEvent(player, event);
		}
	}
		
	private void teleportAlliancePlayers(CustomEvent event, List<PlayerAlliance> participants, WorldMapInstance instance) {
		List<Point> templatePoints = event.getEntryPoints().getPoints();
		int pointsCounter = 0;
		int groupsCounter = 0;
		int playersPerAlliance = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		for(PlayerAlliance pa : participants) {
			if(groupsCounter >= event.getRegProperties().getTeamsRequired())
				break;
			Point rndPoint = templatePoints.get(pointsCounter);
			if(pointsCounter >= templatePoints.size()) {
				pointsCounter = 0;
			}
			else {
				pointsCounter++;
			}
			
			if(pa.getTeamType() != TeamType.ALLIANCE) {
				pa.setTeamType(TeamType.ALLIANCE);
				pa.sendPacket(new SM_ALLIANCE_INFO(pa));
			}
			
			int playersCounter = 0;
			for(Player player : pa.getOnlineMembers()) {
				if(playersCounter >= playersPerAlliance) {
					break;
				}
				if(EventRegistrations.hasCoolDown(player, event)) {
					PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANNOT_MAKE_INSTANCE_COOL_TIME);
					continue;
				}
				if(event.getRegProperties().isSpawnPersonalRegistrator()) {
					BgService.getInstance().closeWaitWindow(player);
					BgService.getInstance().closeRegIcon(player);
				}
				EventService.getInstance().registerPlayerWithEvent(instance, player);
				TeleportService2.teleportToEvent(player, event.getWorldId(), instance.getInstanceId(), rndPoint.getX(), rndPoint.getY(), rndPoint.getZ(), (byte) rndPoint.getH());
				EventRegistrations.cooldownEvent(player, event);
				playersCounter++;
			}
			groupsCounter++;
		}
	}
	
	private void teleportGroupsPlayers(CustomEvent event, List<PlayerGroup> participants, WorldMapInstance instance) {
		List<Point> templatePoints = event.getEntryPoints().getPoints();
		int pointsCounter = 0;
		int groupsCounter = 0;
		int playersPerAlliance = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		for(PlayerGroup pg : participants) {
			if(groupsCounter >= event.getRegProperties().getTeamsRequired())
				break;
			Point rndPoint = templatePoints.get(pointsCounter);
			if(pointsCounter >= templatePoints.size()) {
				pointsCounter = 0;
			}
			else {
				pointsCounter++;
			}
			
			if(pg.getTeamType() != TeamType.GROUP) {
				pg.setTeamType(TeamType.GROUP);
				pg.sendPacket(new SM_GROUP_INFO(pg));
			}
			
			int playersCounter = 0;
			for(Player player : pg.getOnlineMembers()) {
				if(playersCounter >= playersPerAlliance) {
					break;
				}
				if(EventRegistrations.hasCoolDown(player, event)) {
					PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANNOT_MAKE_INSTANCE_COOL_TIME);
					continue;
				}
				if(event.getRegProperties().isSpawnPersonalRegistrator()) {
					BgService.getInstance().closeWaitWindow(player);
					BgService.getInstance().closeRegIcon(player);
				}
				EventService.getInstance().registerPlayerWithEvent(instance, player);
				TeleportService2.teleportToEvent(player, event.getWorldId(), instance.getInstanceId(), rndPoint.getX(), rndPoint.getY(), rndPoint.getZ(), (byte) rndPoint.getH());
				EventRegistrations.cooldownEvent(player, event);
			  playersCounter++;
			}
			groupsCounter++;
		}
	}
	
	private void teleportTeamPlayers(CustomEvent event, List<TemporaryPlayerTeam<?>> participants, WorldMapInstance instance) {
		List<Point> templatePoints = event.getEntryPoints().getPoints();
		int pointsCounter = 0;
		int teamsCounter = 0;
		int playersPerTeam = event.getRegProperties().getPlayersRequired() / event.getRegProperties().getTeamsRequired();
		List<Player> soloPlayers = this.registeredPlayers.get(event.getEventId());
		for(TemporaryPlayerTeam<?> team : participants) {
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
			for(Player player : team.getOnlineMembers()) {
				if(playersCounter >= playersPerTeam) {
					break;
				}
				if(EventRegistrations.hasCoolDown(player, event)) {
					PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANNOT_MAKE_INSTANCE_COOL_TIME);
					continue;
				}
				if(event.getRegProperties().isSpawnPersonalRegistrator()) {
					BgService.getInstance().closeWaitWindow(player);
					BgService.getInstance().closeRegIcon(player);
				}
				EventService.getInstance().registerPlayerWithEvent(instance, player);
				TeleportService2.teleportToEvent(player, event.getWorldId(), instance.getInstanceId(), rndPoint.getX(), rndPoint.getY(), rndPoint.getZ(), (byte) rndPoint.getH());
				soloPlayers.remove(player);
				EventRegistrations.cooldownEvent(player, event);
			  playersCounter++;
			}
			teamsCounter++;
		}
	}
	
	private boolean isAllowedClass(Player player, CustomEvent event) {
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

	private static class SingletonHolder {
		protected static final CustomEventsService instance = new CustomEventsService();
	}
	
	public static void debug(Object o) {
		System.err.println(o);
	}

	public Map<ScheduleType, List<Pair<CustomEvent, Schedule>>> getRandomRunEvents() {
		return randomRunEvents;
	}

	public ConcurrentHashMap<Integer, List<Player>> getRegisteredPlayers() {
		return registeredPlayers;
	}

	public ConcurrentHashMap<Integer, List<PlayerGroup>> getRegisteredGroups() {
		return registeredGroups;
	}

	public ConcurrentHashMap<Integer, List<PlayerAlliance>> getRegisteredAlliances() {
		return registeredAlliances;
	}

	public ConcurrentHashMap<Integer, List<Legion>> getRegisteredLegions() {
		return registeredLegions;
	}

	public ConcurrentHashMap<Integer, List<VirtualTeam>> getRegisteredTeams() {
		return registeredTeams;
	}

	public ConcurrentHashMap<Integer, CustomEvent> getActiveEvents() {
		return activeEvents;
	}

	public ConcurrentHashMap<String, EventRegistrationCloseTask> getRegCloseTasks() {
		return regCloseTasks;
	}
	
	
}
