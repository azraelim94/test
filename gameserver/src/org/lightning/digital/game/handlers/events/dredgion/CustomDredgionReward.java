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
package org.lightning.digital.game.handlers.events.dredgion;

import org.apache.commons.lang3.mutable.MutableInt;
import org.lightning.digital.game.engines.events.models.EventTeam;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.instance.instancereward.InstanceReward;
import org.lightning.digital.game.model.instance.playerreward.DredgionPlayerReward;
import org.lightning.digital.game.services.teleport.TeleportService2;

import javolution.util.FastList;
/**
 * @author WeRn
 *
 */
public class CustomDredgionReward extends InstanceReward<DredgionPlayerReward> {

	private int winnerPoints;
	private int looserPoints;
	@SuppressWarnings("unused")
	private int drawPoins;
	private MutableInt blueTeamPoints = new MutableInt(0);
	private MutableInt redTeamPoints = new MutableInt(0);
	private EventTeam team;
	private FastList<DredgionRooms> dredgionRooms = new FastList<DredgionRooms>();

	public CustomDredgionReward(Integer mapId, int instanceId) {
		super(mapId, instanceId);
		winnerPoints = mapId == 300110000 ? 3000 : 4500;
		looserPoints = mapId == 300110000 ? 1500 : 2500;
		drawPoins = mapId == 300110000 ? 2250 : 3750;
		for (int i = 1; i < 15; i++) {
			dredgionRooms.add(new DredgionRooms(i));
		}
	}
	
	public void portToPosition(Player player) {
		switch(player.getEventSettings().getEventTeam()) {
			case GREEN:
				TeleportService2.teleportTo(player, mapId, instanceId, 400.741f, 166.713f, 432.290f);
				break;
			case BLUE:
				TeleportService2.teleportTo(player, mapId, instanceId, 570.468f, 166.897f, 432.28986f);
				break;
		}
	}

	/**
	 * 1 Primary Armory
	 * 2 Backup Armory
	 * 3 Gravity Control
	 * 4 Engine Room
	 * 5 Auxiliary Power
	 * 6 Weapons Deck
	 * 7 Lower Weapons Deck
	 * 8 Ready Room 1
	 * 9 Ready Room 2
	 * 10 Barracks
	 * 11 Logistics Managment
	 * 12 Logistics Storage
	 * 13 The Bridge
	 * 14 Captain's Room
	 */
	public class DredgionRooms {

		private int roomId;
		private int state = 0xFF;

		public DredgionRooms(int roomId) {
			this.roomId = roomId;
		}

		public int getRoomId() {
			return roomId;
		}

		public void captureRoom(EventTeam teamDregion) {
			state = teamDregion.equals(EventTeam.BLUE) ? 0x01 : 0x00;
		}

		public int getState() {
			return state;
		}
	}

	public FastList<DredgionRooms> getDredgionRooms() {
		return dredgionRooms;
	}

	public DredgionRooms getDredgionRoomById(int roomId) {
		for (DredgionRooms dredgionRoom : dredgionRooms) {
			if (dredgionRoom.getRoomId() == roomId) {
				return dredgionRoom;
			}
		}
		return null;
	}

	public MutableInt getPointsByTeam(EventTeam teamDregion) {
		switch (teamDregion) {
			case BLUE:
				return blueTeamPoints;
			case GREEN:
				return redTeamPoints;
		}
		return null;
	}
	
	public boolean getBossPoints() {
		if (blueTeamPoints.intValue() > 10000 || redTeamPoints.intValue() > 10000)
			return true;
		else
			return false;
	}

	public void addPointsByTeam(EventTeam teamDregion, int points) {
		MutableInt racePoints = getPointsByTeam(teamDregion);
		racePoints.add(points);
		if (racePoints.intValue() < 0) {
			racePoints.setValue(0);
		}
	}

	public int getLooserPoints() {
		return looserPoints;
	}

	public int getWinnerPoints() {
		return winnerPoints;
	}

	public void setWinningTeam(EventTeam teamDregion) {
		this.team = teamDregion;
	}

	public EventTeam getWinningTeam() {
		return this.team;
	}

	public EventTeam getWinningTeamByScore() {
		return blueTeamPoints.compareTo(redTeamPoints) > 0 ? EventTeam.BLUE : EventTeam.GREEN;
	}

	@Override
	public void clear() {
		super.clear();
		dredgionRooms.clear();
	}

}
