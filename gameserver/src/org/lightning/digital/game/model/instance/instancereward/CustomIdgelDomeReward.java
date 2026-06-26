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
package org.lightning.digital.game.model.instance.instancereward;

import org.apache.commons.lang3.mutable.MutableInt;
import org.lightning.digital.game.engines.events.models.EventTeam;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.instance.playerreward.IdgelDomePlayerReward;
import org.lightning.digital.game.services.teleport.TeleportService2;

/**
 * @author WeRn
 *
 */
public class CustomIdgelDomeReward extends InstanceReward<IdgelDomePlayerReward> {

	private MutableInt greenTeamPoints = new MutableInt(0);
	private MutableInt blueTeamPoins = new MutableInt(0);
	private EventTeam teamType;
	public final static int winningPoints = 5600;
	public final static int looserPoints = 1120;


	public CustomIdgelDomeReward(Integer mapId, int instanceId) {
		super(mapId, instanceId);
	}

	public IdgelDomePlayerReward[] getPlayersByTeam(EventTeam team) {
		int index = 0;
		IdgelDomePlayerReward[] players = new IdgelDomePlayerReward[12];
		for (IdgelDomePlayerReward reward : instanceRewards) {
			if (reward.getTeam().equals(team)) {
				players[index] = reward;
				index++;
			}
		}
		return players;
	}

	@Override
	public IdgelDomePlayerReward getPlayerReward(Integer object) {
		return (IdgelDomePlayerReward) super.getPlayerReward(object);
	}

	public MutableInt getPointsByTeam(EventTeam team) {
		switch (team) {
			case BLUE:
				return blueTeamPoins;
			case GREEN:
				return greenTeamPoints;
		}
		return null;
	}

	public void addPointsByTeam(EventTeam type, int points) {
		MutableInt racePoints = getPointsByTeam(type);
		if (racePoints != null) {
			racePoints.add(points);
			if (racePoints.intValue() < 0) {
				racePoints.setValue(0);
			}
		}
		
	}

	public void setWinningTeam(EventTeam type) {
		this.teamType = type;
	}

	public EventTeam getWinningTeam() {
		return teamType;
	}

	public EventTeam getWinningTeamByScore() {
		return greenTeamPoints.compareTo(blueTeamPoins) > 0 ? EventTeam.GREEN : EventTeam.BLUE;
	}
	
	public MutableInt getGreenTeamScore() {
		return greenTeamPoints;
	}
	
	public MutableInt getBlueTeamScore() {
		return blueTeamPoins;
	}

	public void portToPosition(Player player, EventTeam type) {
		switch(type) {
			case GREEN:
				TeleportService2.teleportTo(player, mapId, instanceId, 259.3971f, 169.18243f, 79.430855f);
				break;
			case BLUE:
				TeleportService2.teleportTo(player, mapId, instanceId, 269.76874f, 348.35953f, 79.44365f);
				break;
		}
	}
}
