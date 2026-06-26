/*
 * This file is part of aion-lightning <aion-lightning.org>.
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.instance.instancereward;

import org.apache.commons.lang3.mutable.MutableInt;
import org.lightning.digital.game.engines.events.models.EventTeam;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.instance.playerreward.IdgelDomePlayerReward;
import org.lightning.digital.game.services.teleport.TeleportService2;

/**
 *
 * @author WeRn
 */
public class IdgelDomeReward extends InstanceReward<IdgelDomePlayerReward> {

	private MutableInt bluePoints = new MutableInt(0), greenPoints = new MutableInt(0);
	private MutableInt blueKills = new MutableInt(0), greenKills = new MutableInt(0);
	private final static float[][] positions;
	private int teamPosition;
	public final static int winningPoints = 5600;
	public final static int looserPoints = 1120;

	static {
		positions = new float[2][];
		positions[1] = new float[] { 259.3971f, 169.18243f, 79.430855f, 45 }; // asmodians
		positions[0] = new float[] { 269.76874f, 348.35953f, 79.44365f, 105 }; // elyos
	}

	public IdgelDomeReward(Integer mapId, int instanceId) {
		super(mapId, instanceId);
	}

	public IdgelDomePlayerReward[] getPlayersByTean(EventTeam team) {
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
		case GREEN:
			return greenPoints;
		case BLUE:
			return bluePoints;
		}
		return null;
	}

	public EventTeam getWinningTean() {
		return greenPoints.intValue() >= bluePoints.intValue() ? EventTeam.GREEN : EventTeam.BLUE;
	}

	public MutableInt getKillsByRace(EventTeam team) {
		switch (team) {
		case GREEN:
			return greenKills;
		case BLUE:
			return blueKills;
		}
		return null;
	}

	public void addPointsByTean(EventTeam team, int points) {
		MutableInt teanPoints = getPointsByTeam(team);
		teanPoints.add(points);
		if (teanPoints.intValue() < 0) {
			teanPoints.setValue(0);
		}
	}

	public MutableInt getBluesKills() {
		return blueKills;
	}

	public MutableInt getGreenKills() {
		return greenKills;
	}

	public MutableInt getBluePoint() {
		return bluePoints;
	}

	public MutableInt getGreenPoints() {
		return greenPoints;
	}

	public int getTeamPosition() {
		return teamPosition;
	}

	public void portToPosition(Player player) {
		switch (player.getEventSettings().getEventTeam()) {
		case GREEN:
			teleport(player, positions[0]);
			break;
		case BLUE:
			teleport(player, positions[1]);
			break;
		}
	}

	public void teleport(Player player, float[] coordinates) {
		TeleportService2.teleportTo(player, mapId, instanceId, coordinates[0], coordinates[1], coordinates[2],
				(byte) coordinates[3]);
	}

}
