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
package org.lightning.digital.game.engines.events.tasks;

import java.util.List;

import org.lightning.digital.game.engines.events.services.CustomEventsService;
import org.lightning.digital.game.engines.events.services.EventService;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Language;
import org.lightning.digital.game.model.team2.TeamType;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.model.team2.virtual_team.VirtualTeam;
import org.lightning.digital.game.model.templates.custom_events_schedule.ScheduleGroup2;
import org.lightning.digital.game.network.aion.serverpackets.SM_ALLIANCE_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_GROUP_INFO;
import org.lightning.digital.game.services.custom.MatchMakingService;
import org.lightning.digital.game.services.custom.bg.BgService;

/**
 * @author WeRn
 *
 */
public class EventRegistrationCloseTask implements Runnable {

	private CustomEvent event;
	private ScheduleGroup2 schedule;
	private List<VisibleObject> portals;
	private boolean isRegClosed = false;
	
	public EventRegistrationCloseTask(CustomEvent event, ScheduleGroup2 schedule, List<VisibleObject> portals) {
		this.event = event;
		this.portals = portals;
		this.schedule = schedule;
	}
	
	@Override
	public void run() {
		closeRegistration();
	}
	
	public CustomEvent getCustomEvent() {
		return event;
	}
	
	public void closeRegistration() {
		if(isRegClosed)
			return;
		try {
			LoggerManager.info("Closed registartion on event \""+event.getDescriptions().getDescription(Language.RUSSIAN).getName()+"\", id:"+event.getEventId(), LoggerType.EVENT_SYSTEM);
			if(CustomEventsService.getInstance().getRegisteredPlayers().containsKey(event.getEventId()))
				CustomEventsService.getInstance().getRegisteredPlayers().get(event.getEventId()).clear();
			if(CustomEventsService.getInstance().getRegisteredGroups().containsKey(event.getEventId())) {
				List<PlayerGroup> groups = CustomEventsService.getInstance().getRegisteredGroups().get(event.getEventId());
				for(PlayerGroup pg : groups) {
					if(pg.getTeamType() != TeamType.GROUP) {
						pg.setTeamType(TeamType.GROUP);
						pg.sendPacket(new SM_GROUP_INFO(pg));
					}
				}
				groups.clear();
			}
			if(CustomEventsService.getInstance().getRegisteredAlliances().containsKey(event.getEventId())) {
				List<PlayerAlliance> alliances = CustomEventsService.getInstance().getRegisteredAlliances().get(event.getEventId());
				for(PlayerAlliance pa : alliances) {
					if(pa.getTeamType() != TeamType.ALLIANCE) {
						pa.setTeamType(TeamType.ALLIANCE);
						pa.sendPacket(new SM_ALLIANCE_INFO(pa));
					}
				}
				alliances.clear();
			}
			if(CustomEventsService.getInstance().getRegisteredTeams().containsKey(event.getEventId())) {
				List<VirtualTeam> teams = CustomEventsService.getInstance().getRegisteredTeams().get(event.getEventId());
				for(VirtualTeam team : teams)
					team.onRegClose();
				teams.clear();
			}

			if(CustomEventsService.getInstance().getRegisteredLegions().containsKey(event.getEventId()))
				CustomEventsService.getInstance().getRegisteredLegions().get(event.getEventId()).clear();
			
			 for (VisibleObject portal: portals)
				 portal.getController().onDelete();
			 
			 if (event.isPermanentInstance()) {
				 EventService.getInstance().destroyInstance(event.getEventInstance());
				 event.setEventInstance(null);
			 }
			 
			 if(event.isRankedEvent()) {
				 MatchMakingService.getInstance().closeRegistration(event);
			 }
			 
			 if(event.getRegProperties().isSpawnPersonalRegistrator()) {
				 BgService.getInstance().closeRegistration(event);
			 }
			 
			 CustomEventsService.getInstance().getActiveEvents().remove(event.getEventId());
			 portals.clear();
			 portals = null;
			 isRegClosed = true;
		}
		catch(Exception e) {
			LoggerManager.error("Error while closing registration on event! " + e, LoggerType.EVENT_SYSTEM);
		}

	}

	/**
	 * @return the schedule
	 */
	public ScheduleGroup2 getSchedule() {
		return schedule;
	}
}
